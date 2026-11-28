package cz.ulitka.snowclient.ui;

import cz.ulitka.snowclient.SnowClient;
import cz.ulitka.snowclient.client.Gfx;
import cz.ulitka.snowclient.config.Config;
import cz.ulitka.snowclient.config.Prefs;
import cz.ulitka.snowclient.config.Setting;
import cz.ulitka.snowclient.module.Category;
import cz.ulitka.snowclient.module.Module;
import cz.ulitka.snowclient.module.Modules;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The SnowClient Mod Menu (opened with Right Shift). */
public final class MenuUi implements Ui {
    static final int W = 560, H = 340, SIDE = 128, DW = 270;
    private static final String[] NAV = {"HUD", "Performance", "Visuals", "Miscellaneous", "Settings"};

    private final Ctx c = new Ctx();
    private final FrameTimer timer = new FrameTimer();

    private float open, pageT = 1f, drawerT, navY = -1f;
    private boolean closing, finished;
    private int page;
    private Module drawer, drawerLast;
    private String query = "";
    private boolean searchFocus;
    private int scroll;
    private long resetArmedAt;
    private Ui next;
    private Hits.Hit dragging;
    private float ox, oy, sc = 1f;

    // ---------------------------------------------------------------- render

    @Override
    public void render(Gfx g, int sw, int sh, float rmx, float rmy) {
        float dt = timer.dt();
        c.dt = dt;
        c.g = g;
        open = Anim.step(open, closing ? 0f : 1f, dt);
        if (closing && open <= 0.01f) finished = true;

        sc = Math.min(Prefs.menuScale.f(), Math.min((sw - 16f) / W, (sh - 16f) / H));
        ox = (sw - W * sc) / 2f;
        oy = (sh - H * sc) / 2f;
        c.mx = (rmx - ox) / sc;
        c.my = (rmy - oy) / sc;
        c.hits.clear();

        g.alpha(open);
        g.fill(0, 0, sw, sh, 0x99030810);
        float s = sc * (0.94f + 0.06f * open);
        g.push(sw / 2f - W * s / 2f, sh / 2f - H * s / 2f, s);
        window(g, dt);
        g.pop();
        g.alpha(1f);
    }

    private void window(Gfx g, float dt) {
        g.roundBorder(0, 0, W, H, 10, Theme.BG, Theme.BORDER);
        sidebar(g, dt);

        boolean search = !query.isEmpty();
        float cx = SIDE + 14, cy = 48, cw = W - cx - 14, ch = H - cy - 14;

        g.text(search ? "Search" : NAV[page], cx, 16, Theme.TEXT, true, 1.4f);
        searchBox(g);

        pageT = Anim.step(pageT, 1f, dt);
        float base = g.alpha();
        g.alpha(base * pageT);
        if (page == 4 && !search) settingsPage(g, cx, cy, cw, ch);
        else moduleList(g, cx, cy, cw, ch);
        g.alpha(base);

        drawer(g, dt);
    }

    private void sidebar(Gfx g, float dt) {
        g.round(1, 1, SIDE, H - 2, 9, Theme.PANEL);
        g.fill(SIDE - 9, 1, 10, H - 2, Theme.PANEL);
        g.fill(SIDE + 1, 14, 1, H - 28, Colors.a(Theme.BORDER, 0x90));

        Logo.draw(g, 24, 28, 11, Theme.accent(), Theme.accent2());
        g.text("SNOW", 42, 19, Theme.TEXT, true, 1.1f);
        g.text("CLIENT", 42 + g.width("SNOW") * 1.1f, 19, Theme.accent(), true, 1.1f);
        g.text(SnowClient.VERSION + " by " + SnowClient.AUTHOR, 42, 31, Theme.SUB, false, 0.8f);

        boolean search = !query.isEmpty();
        float target = 60 + page * 28 + (page == 4 ? 12 : 0);
        navY = navY < 0 ? target : Anim.step(navY, target, dt);
        if (!search) {
            g.round(10, navY, SIDE - 20, 24, 6, Colors.a(Theme.accent(), 0x2E));
            g.round(10, navY + 5, 3, 14, 1, Theme.accent());
        }
        for (int i = 0; i < NAV.length; i++) {
            final int idx = i;
            float y = 60 + i * 28 + (i == 4 ? 12 : 0);
            boolean sel = !search && page == i;
            boolean hov = c.hover(10, y, SIDE - 20, 24);
            float t = c.anim(NAV[i], sel ? 1f : hov ? 0.6f : 0f);
            g.text(NAV[i], 22, y + 8, Colors.lerp(Theme.SUB, Theme.TEXT, t), false, 1f);
            c.hits.add(10, y, SIDE - 20, 24, () -> {
                page = idx; query = ""; scroll = 0; pageT = 0f; drawer = null; searchFocus = false;
            });
        }
        g.fill(18, 60 + 4 * 28 + 5, SIDE - 36, 1, Colors.a(Theme.BORDER, 0x90));
        g.text("Right Shift to close", 16, H - 22, Theme.DIM, false, 0.8f);
    }

    private void searchBox(Gfx g) {
        float x = W - 14 - 190, y = 12, w = 190, h = 22;
        float ft = c.anim("searchFocus", searchFocus ? 1f : 0f);
        g.roundBorder(x, y, w, h, 6, Theme.PANEL, Colors.lerp(Theme.DIM, Theme.accent(), ft));
        boolean empty = query.isEmpty();
        g.text(g.ellipsize(empty ? "Search modules..." : query, w - 24, 1f), x + 8, y + 7,
            empty ? Theme.SUB : Theme.TEXT, false, 1f);
        if (searchFocus && (System.currentTimeMillis() / 500) % 2 == 0) {
            float cx = x + 8 + (empty ? 0 : Math.min(g.width(query), w - 24));
            g.fill(cx + 1, y + 5, 1, 12, Theme.TEXT);
        }
        c.hits.add(x, y, w, h, () -> searchFocus = true);
    }

    // ---------------------------------------------------------------- module list

    private List<Module> visibleModules() {
        if (query.isEmpty()) return Modules.in(Category.values()[page]);
        String q = query.toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module m : Modules.ALL) {
            if (m.name.toLowerCase(Locale.ROOT).contains(q) || m.desc.toLowerCase(Locale.ROOT).contains(q)
                || m.category.title.toLowerCase(Locale.ROOT).contains(q)) out.add(m);
        }
        return out;
    }

    private void moduleList(Gfx g, float cx, float cy, float cw, float ch) {
        List<Module> list = visibleModules();
        if (list.isEmpty()) {
            g.textCentered("No modules found", cx + cw / 2f, cy + 40, Theme.SUB, false, 1f);
            return;
        }
        int per = 50;
        int visible = Math.max(1, (int) (ch / per));
        int maxScroll = Math.max(0, list.size() - visible);
        scroll = Math.max(0, Math.min(maxScroll, scroll));
        boolean blocked = drawerT > 0.05f;
        boolean showCat = !query.isEmpty();
        float slide = (1f - Anim.ease(pageT)) * 10f;
        for (int i = 0; i < visible && scroll + i < list.size(); i++) {
            row(g, list.get(scroll + i), cx, cy + i * per + slide, cw, blocked, showCat);
        }
        if (maxScroll > 0) {
            g.textCentered("Scroll for more (" + (scroll + 1) + "/" + (maxScroll + 1) + ")", cx + cw / 2f, cy + ch - 6,
                Theme.SUB, false, 0.8f);
        }
    }

    private void row(Gfx g, Module m, float x, float y, float w, boolean blocked, boolean showCat) {
        float h = 44;
        boolean hov = !blocked && c.hover(x, y, w, h);
        float ht = c.anim(List.of(m, "hov"), hov ? 1f : 0f);
        g.round(x, y, w, h, 8, Colors.lerp(Theme.CARD, Theme.CARD_HOVER, ht));
        float en = c.anim(List.of(m, "en"), m.enabled() ? 1f : 0f);
        if (en > 0.01f) g.round(x, y + 9, 3, 26, 1, Colors.a(Theme.accent(), Math.round(255 * en)));

        g.text(m.name, x + 14, y + 9, Theme.TEXT, false, 1f);
        if (showCat) g.text(m.category.title, x + 14 + g.width(m.name) + 6, y + 10.5f, Theme.accent(), false, 0.75f);

        boolean opt = m.hasVisibleSettings();
        float tx = x + w - 14 - 30;
        float optX = tx - 12 - 52;
        float textMax = (opt ? optX : tx) - 12 - (x + 14);
        g.text(g.ellipsize(m.desc, textMax, 0.85f), x + 14, y + 25, Theme.SUB, false, 0.85f);

        SettingRows.toggleVisual(c, m, m.enabled(), tx, y + 15, 30, 14);
        c.hits.add(x, y, w, h, m::toggle);
        if (opt) {
            float by = y + 13;
            boolean bh = !blocked && c.hover(optX, by, 52, 18);
            float t = c.anim(List.of(m, "opt"), bh ? 1f : 0f);
            g.roundBorder(optX, by, 52, 18, 5, Colors.lerp(Theme.PANEL, Theme.CARD_HOVER, t),
                Colors.lerp(Theme.DIM, Theme.accent(), t));
            g.textCentered("Options", optX + 26, by + 5.5f, Theme.TEXT, false, 0.9f);
            c.hits.add(optX, by, 52, 18, () -> drawer = m);
        }
    }

    // ---------------------------------------------------------------- module settings drawer

    private void drawer(Gfx g, float dt) {
        drawerT = Anim.step(drawerT, drawer != null ? 1f : 0f, dt);
        if (drawer != null) drawerLast = drawer;
        else if (drawerT <= 0.01f) drawerLast = null;
        Module dm = drawer != null ? drawer : drawerLast;
        if (dm == null || drawerT <= 0.01f) return;

        if (drawer != null) c.hits.add(SIDE + 2, 40, W - SIDE - 2, H - 40, () -> drawer = null);

        float x = W - 14 - DW + (1f - Anim.ease(drawerT)) * (DW + 24), y = 44, h = H - 44 - 12;
        float base = g.alpha();
        g.alpha(base * Math.min(1f, drawerT * 1.5f));
        g.round(x - 3, y - 3, DW + 6, h + 6, 11, 0x55000000);
        g.roundBorder(x, y, DW, h, 9, Theme.PANEL, Theme.BORDER);
        c.hits.add(x, y, DW, h, () -> { });

        g.text(dm.name, x + 12, y + 9, Theme.TEXT, true, 1.1f);
        float bx = x + DW - 28, by = y + 6;
        boolean cb = c.hover(bx, by, 18, 18);
        float ct = c.anim("drawerClose", cb ? 1f : 0f);
        g.round(bx, by, 18, 18, 5, Colors.lerp(Theme.CARD, Theme.DANGER, ct * 0.8f));
        g.textCentered("x", bx + 9, by + 5, Theme.TEXT, false, 1f);
        c.hits.add(bx, by, 18, 18, () -> drawer = null);
        g.fill(x + 10, y + 28, DW - 20, 1, Colors.a(Theme.BORDER, 0x90));

        float ry = y + 36;
        for (Setting<?> s : dm.settings) {
            if (s.hidden()) continue;
            ry += SettingRows.draw(c, s, x + 12, ry, DW - 24);
        }
        button(g, "Reset Module", x + 12, y + h - 30, DW - 24, 20, Theme.CARD, "reset" + dm.id, dm::resetSettings);
        g.alpha(base);
    }

    private void button(Gfx g, String label, float x, float y, float w, float h, int color, Object key, Runnable action) {
        boolean hov = c.hover(x, y, w, h);
        float t = c.anim(List.of(key, "btn"), hov ? 1f : 0f);
        g.roundBorder(x, y, w, h, 6, Colors.lerp(color, Colors.lerp(color, 0xFFFFFFFF, 0.12f), t),
            Colors.lerp(Theme.DIM, Theme.accent(), t));
        g.textCentered(label, x + w / 2f, y + (h - 8) / 2f, Theme.TEXT, false, 1f);
        c.hits.add(x, y, w, h, action);
    }

    // ---------------------------------------------------------------- settings page

    private void settingsPage(Gfx g, float cx, float cy, float cw, float ch) {
        boolean blocked = drawerT > 0.05f;
        g.round(cx, cy, cw, ch, 8, Theme.PANEL);
        float x = cx + 16, w = cw - 32, y = cy + 8;

        y += slot(Prefs.menuScale, null, x, y, w);
        y += slot(Prefs.theme, null, x, y, w);
        y += slot(Prefs.animations, null, x, y, w);
        y += slot(Prefs.animSpeed, null, x, y, w);
        y += slot(Modules.SNOW.intensity, "Snow Intensity", x, y, w);
        g.fill(x, y + 2, w, 1, Colors.a(Theme.BORDER, 0x90));
        y += 8;

        g.text("HUD Editor", x, y + 7, Theme.TEXT, false, 1f);
        g.text("Drag, scale and show or hide HUD modules", x, y + 19, Theme.SUB, false, 0.8f);
        if (!blocked) {
            float bw = 70, bx = x + w - bw;
            boolean hov = c.hover(bx, y + 6, bw, 22);
            float t = c.anim("editorBtn", hov ? 1f : 0f);
            g.round(bx, y + 6, bw, 22, 6, Colors.lerp(Colors.a(Theme.accent(), 0xC0), Theme.accent(), t));
            g.textCentered("Open", bx + bw / 2f, y + 13, 0xFF0A1226, false, 1f);
            c.hits.add(bx, y + 6, bw, 22, () -> next = new EditorUi(this));
        }
        y += 38;

        boolean armed = System.currentTimeMillis() - resetArmedAt < 3000;
        g.text("Reset Settings", x, y + 7, Theme.TEXT, false, 1f);
        g.text("Restore every module and setting to its default", x, y + 19, Theme.SUB, false, 0.8f);
        if (!blocked) {
            float bw = armed ? 128 : 70, bx = x + w - bw;
            boolean hov = c.hover(bx, y + 6, bw, 22);
            float t = c.anim("resetBtn", hov ? 1f : 0f);
            g.round(bx, y + 6, bw, 22, 6, Colors.lerp(Colors.a(Theme.DANGER, 0xB0), Theme.DANGER, armed ? 1f : t));
            g.textCentered(armed ? "Click to confirm" : "Reset", bx + bw / 2f, y + 13, 0xFFFFFFFF, false, 1f);
            c.hits.add(bx, y + 6, bw, 22, () -> {
                if (System.currentTimeMillis() - resetArmedAt < 3000) {
                    resetArmedAt = 0;
                    Config.resetAll();
                } else {
                    resetArmedAt = System.currentTimeMillis();
                }
            });
        }
    }

    private int slot(Setting<?> s, String label, float x, float y, float w) {
        int slot = 32;
        int h = SettingRows.height(s);
        SettingRows.draw(c, s, label == null ? s.label : label, x, y + (slot - h) / 2f, w);
        return slot;
    }

    // ---------------------------------------------------------------- input

    @Override
    public boolean click(float x, float y, int button) {
        if (button != 0) return false;
        float vx = (x - ox) / sc, vy = (y - oy) / sc;
        searchFocus = false;
        Hits.Hit h = c.hits.at(vx, vy);
        if (h != null) {
            if (h.click != null) h.click.run();
            if (h.drag != null) { dragging = h; h.drag.drag(vx, vy); }
            return true;
        }
        return vx >= 0 && vy >= 0 && vx < W && vy < H;
    }

    @Override public void release(float x, float y, int button) { dragging = null; }

    @Override
    public void drag(float x, float y) {
        if (dragging != null && dragging.drag != null) dragging.drag.drag((x - ox) / sc, (y - oy) / sc);
    }

    @Override
    public boolean scroll(float x, float y, float amount) {
        if (drawer != null || amount == 0) return false;
        scroll -= (int) Math.signum(amount);
        return true;
    }

    @Override
    public boolean key(int key) {
        if (key == 256) {                                       // Esc
            if (searchFocus && !query.isEmpty()) { query = ""; return true; }
            if (drawer != null) { drawer = null; return true; }
            return false;
        }
        if (searchFocus && key == 259 && !query.isEmpty()) {    // Backspace
            query = query.substring(0, query.length() - 1);
            scroll = 0;
            return true;
        }
        return searchFocus;
    }

    @Override
    public boolean chr(String text) {
        if (!searchFocus || text.isEmpty() || Character.isISOControl(text.codePointAt(0))) return false;
        if (query.length() < 22) query += text;
        scroll = 0;
        drawer = null;
        return true;
    }

    @Override
    public boolean beginClose() {
        if (!Prefs.animations.on()) return true;
        closing = true;
        return false;
    }

    @Override public boolean closed() { return finished; }

    @Override
    public Ui takeNext() {
        Ui n = next;
        next = null;
        return n;
    }
}
