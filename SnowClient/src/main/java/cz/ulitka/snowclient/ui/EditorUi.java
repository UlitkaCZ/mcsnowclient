package cz.ulitka.snowclient.ui;

import cz.ulitka.snowclient.client.Gfx;
import cz.ulitka.snowclient.hud.HudModule;
import cz.ulitka.snowclient.module.Modules;
import java.util.List;

/** HUD editor: drag modules, toggle visibility, change scale / colours. */
public final class EditorUi implements Ui {
    private final Ui back;
    private final Ctx c = new Ctx();
    private final FrameTimer timer = new FrameTimer();
    private HudModule selected, dragMod;
    private float dx, dy, open;
    private int sw, sh;
    private boolean snapX, snapY;
    private Hits.Hit dragging;
    private Ui next;

    public EditorUi(Ui back) { this.back = back; }

    @Override
    public void render(Gfx g, int sw, int sh, float mx, float my) {
        this.sw = sw; this.sh = sh;
        float dt = timer.dt();
        c.dt = dt; c.g = g; c.mx = mx; c.my = my;
        c.hits.clear();
        open = Anim.step(open, 1f, dt);

        g.alpha(open);
        g.fill(0, 0, sw, sh, 0x66030810);
        if (dragMod != null) {
            if (snapX) g.fill(sw / 2f, 0, 1, sh, Colors.a(Theme.accent(), 0x80));
            if (snapY) g.fill(0, sh / 2f, sw, 1, Colors.a(Theme.accent(), 0x80));
        }
        g.alpha(1f);

        List<HudModule> hud = Modules.hud();
        for (HudModule h : hud) if (h.enabled()) h.render(g, sw, sh);
        for (HudModule h : hud) {
            if (!h.enabled()) continue;
            boolean hov = c.hover(h.boundsX(), h.boundsY(), h.boundsW(), h.boundsH());
            int col = h == selected ? Theme.accent() : Colors.a(Theme.accent(), hov ? 0xB0 : 0x55);
            g.outline(h.boundsX() - 2, h.boundsY() - 2, h.boundsW() + 4, h.boundsH() + 4, col);
        }

        chips(g, hud);
        bottomPanel(g);
    }

    private void chips(Gfx g, List<HudModule> hud) {
        float total = -6;
        for (HudModule h : hud) total += g.width(h.name) + 18 + 6;
        float x = (sw - total) / 2f, y = 10;
        for (HudModule h : hud) {
            float w = g.width(h.name) + 18;
            boolean hov = c.hover(x, y, w, 20);
            float t = c.anim(List.of(h, "chip"), h.enabled() ? 1f : 0f);
            int fill = Colors.lerp(Theme.PANEL, Colors.a(Theme.accent(), 0x55), t);
            if (hov) fill = Colors.lerp(fill, 0xFFFFFFFF, 0.1f);
            g.roundBorder(x, y, w, 20, 6, fill, Colors.lerp(Theme.DIM, Theme.accent(), t));
            g.text(h.name, x + 9, y + 6, Colors.lerp(Theme.SUB, Theme.TEXT, t), false, 1f);
            c.hits.add(x, y, w, 20, () -> {
                h.toggle();
                if (!h.enabled() && selected == h) selected = null;
            });
            x += w + 6;
        }
    }

    private void bottomPanel(Gfx g) {
        float pw = 320, px = (sw - pw) / 2f;
        float bw = (pw - 36) / 2f;
        if (selected != null) {
            float ph = 38 + SettingRows.height(selected.scale) + SettingRows.height(selected.textColor)
                + SettingRows.height(selected.background) + 36;
            float py = sh - ph - 14;
            g.roundBorder(px, py, pw, ph, 9, Theme.PANEL, Theme.BORDER);
            c.hits.add(px, py, pw, ph, () -> { });
            g.text(selected.name, px + 14, py + 10, Theme.accent(), true, 1.1f);
            g.text("arrow keys nudge by 1px", px + pw - 14 - g.width("arrow keys nudge by 1px") * 0.8f, py + 12, Theme.SUB, false, 0.8f);
            float ry = py + 30;
            ry += SettingRows.draw(c, selected.scale, px + 14, ry, pw - 28);
            ry += SettingRows.draw(c, selected.textColor, px + 14, ry, pw - 28);
            ry += SettingRows.draw(c, selected.background, px + 14, ry, pw - 28);
            button(g, "Reset Position", px + 14, py + ph - 30, bw, 20, () -> selected.resetPosition());
            button(g, "Done", px + 22 + bw, py + ph - 30, bw, 20, () -> next = back);
        } else {
            float ph = 62, py = sh - ph - 14;
            g.roundBorder(px, py, pw, ph, 9, Theme.PANEL, Theme.BORDER);
            c.hits.add(px, py, pw, ph, () -> { });
            g.textCentered("Drag a module to move it - click it to edit", sw / 2f, py + 10, Theme.TEXT, false, 1f);
            g.textCentered("Use the chips on top to show or hide modules", sw / 2f, py + 22, Theme.SUB, false, 0.9f);
            button(g, "Done", px + (pw - 120) / 2f, py + ph - 26, 120, 18, () -> next = back);
        }
    }

    private void button(Gfx g, String label, float x, float y, float w, float h, Runnable action) {
        boolean hov = c.hover(x, y, w, h);
        float t = c.anim(List.of(label, x, y, "btn"), hov ? 1f : 0f);
        g.roundBorder(x, y, w, h, 6, Colors.lerp(Theme.CARD, Theme.CARD_HOVER, t), Colors.lerp(Theme.DIM, Theme.accent(), t));
        g.textCentered(label, x + w / 2f, y + (h - 8) / 2f, Theme.TEXT, false, 1f);
        c.hits.add(x, y, w, h, action);
    }

    @Override
    public boolean click(float x, float y, int button) {
        if (button != 0) return false;
        Hits.Hit h = c.hits.at(x, y);
        if (h != null) {
            if (h.click != null) h.click.run();
            if (h.drag != null) { dragging = h; h.drag.drag(x, y); }
            return true;
        }
        List<HudModule> l = Modules.hud();
        for (int i = l.size() - 1; i >= 0; i--) {
            HudModule m = l.get(i);
            if (m.enabled() && x >= m.boundsX() && x < m.boundsX() + m.boundsW()
                && y >= m.boundsY() && y < m.boundsY() + m.boundsH()) {
                selected = m;
                dragMod = m;
                dx = x - m.boundsX();
                dy = y - m.boundsY();
                return true;
            }
        }
        selected = null;
        return true;
    }

    @Override
    public void drag(float x, float y) {
        if (dragging != null && dragging.drag != null) { dragging.drag.drag(x, y); return; }
        if (dragMod == null) return;
        float w = dragMod.boundsW(), h = dragMod.boundsH();
        float nx = x - dx, ny = y - dy;
        snapX = snapY = false;
        if (Math.abs(nx + w / 2f - sw / 2f) < 5) { nx = sw / 2f - w / 2f; snapX = true; }
        if (Math.abs(ny + h / 2f - sh / 2f) < 5) { ny = sh / 2f - h / 2f; snapY = true; }
        if (Math.abs(nx) < 5) nx = 0;
        if (Math.abs(nx + w - sw) < 5) nx = sw - w;
        if (Math.abs(ny) < 5) ny = 0;
        if (Math.abs(ny + h - sh) < 5) ny = sh - h;
        dragMod.moveTo(nx, ny);
    }

    @Override
    public void release(float x, float y, int button) {
        dragging = null;
        dragMod = null;
        snapX = snapY = false;
    }

    @Override public boolean scroll(float x, float y, float amount) { return false; }

    @Override
    public boolean key(int key) {
        if (selected == null) return false;
        float x = selected.boundsX(), y = selected.boundsY();
        switch (key) {
            case 262 -> selected.moveTo(x + 1, y);
            case 263 -> selected.moveTo(x - 1, y);
            case 264 -> selected.moveTo(x, y + 1);
            case 265 -> selected.moveTo(x, y - 1);
            default -> { return false; }
        }
        return true;
    }

    @Override public boolean chr(String text) { return false; }
    @Override public boolean beginClose() { return true; }
    @Override public boolean closed() { return false; }

    @Override
    public Ui takeNext() {
        Ui n = next;
        next = null;
        return n;
    }
}
