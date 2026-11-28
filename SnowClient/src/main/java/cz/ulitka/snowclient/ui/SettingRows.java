package cz.ulitka.snowclient.ui;

import cz.ulitka.snowclient.client.Gfx;
import cz.ulitka.snowclient.config.BoolSetting;
import cz.ulitka.snowclient.config.ChoiceSetting;
import cz.ulitka.snowclient.config.ColorSetting;
import cz.ulitka.snowclient.config.FloatSetting;
import cz.ulitka.snowclient.config.Setting;
import java.util.List;

/** Draws one setting as an interactive row and registers its hit regions. */
public final class SettingRows {
    private SettingRows() {}

    public static int height(Setting<?> s) {
        if (s instanceof ColorSetting) return 34;
        if (s instanceof FloatSetting) return 24;
        return 22;
    }

    public static int draw(Ctx c, Setting<?> s, float x, float y, float w) {
        return draw(c, s, s.label, x, y, w);
    }

    public static int draw(Ctx c, Setting<?> s, String label, float x, float y, float w) {
        Gfx g = c.g;
        int h = height(s);
        if (s instanceof BoolSetting b) {
            g.text(label, x, y + 7, Theme.TEXT, false, 1f);
            toggle(c, b, x + w - 30, y + 4, 30, 14);
            c.hits.add(x, y, w, h, b::toggle);
        } else if (s instanceof FloatSetting f) {
            g.text(label, x, y + 8, Theme.TEXT, false, 1f);
            float tx = x + 92, tw = w - 92 - 46;
            slider(c, f, tx, y + 10, tw);
            g.text(f.format(), x + w - g.width(f.format()), y + 8, Theme.SUB, false, 1f);
            c.hits.add(tx - 4, y + 3, tw + 8, 18, null, (mx, my) -> f.setFraction((mx - tx) / tw));
        } else if (s instanceof ChoiceSetting ch) {
            g.text(label, x, y + 7, Theme.TEXT, false, 1f);
            float bw = 96, bx = x + w - bw;
            boolean hov = c.hover(bx, y + 2, bw, 18);
            float t = c.anim(List.of(ch, "hov"), hov ? 1 : 0);
            g.round(bx, y + 2, bw, 18, 5, Colors.lerp(Theme.CARD, Theme.CARD_HOVER, t));
            String v = "< " + ch.current() + " >";
            g.text(v, bx + (bw - g.width(v)) / 2f, y + 7, Theme.accent(), false, 1f);
            c.hits.add(bx, y + 2, bw, 18, ch::next);
        } else if (s instanceof ColorSetting col) {
            g.text(label, x, y + 2, Theme.TEXT, false, 1f);
            int n = ColorSetting.PRESETS.length;
            float sz = 14, gap = (w - n * sz) / (n - 1);
            for (int i = 0; i < n; i++) {
                float sx = x + i * (sz + gap), sy = y + 15;
                int rgb = ColorSetting.PRESETS[i];
                boolean sel = rgb == col.rgb();
                float t = c.anim(List.of(col, i), sel ? 1 : 0);
                if (t > 0.01f) g.round(sx - 2, sy - 2, sz + 4, sz + 4, 5, Colors.a(Theme.accent(), Math.round(255 * t)));
                g.round(sx, sy, sz, sz, 4, 0xFF000000 | rgb);
                final int fr = rgb;
                c.hits.add(sx - 1, sy - 1, sz + 2, sz + 2, () -> col.set(fr));
            }
        }
        return h;
    }

    public static void toggle(Ctx c, BoolSetting b, float x, float y, float w, float h) {
        toggleVisual(c, b, b.on(), x, y, w, h);
    }

    public static void toggleVisual(Ctx c, Object key, boolean on, float x, float y, float w, float h) {
        Gfx g = c.g;
        float t = c.anim(List.of(key, "sw"), on ? 1 : 0);
        g.round(x, y, w, h, (int) (h / 2), Colors.lerp(Theme.DIM, Theme.accent(), t));
        float kx = x + 2 + t * (w - h);
        g.round(kx, y + 2, h - 4, h - 4, (int) ((h - 4) / 2), Colors.lerp(0xFF8AA4CC, 0xFFFFFFFF, t));
    }

    public static void slider(Ctx c, FloatSetting f, float x, float y, float w) {
        Gfx g = c.g;
        float t = c.anim(List.of(f, "sl"), f.fraction());
        g.round(x, y, w, 4, 2, Theme.DIM);
        g.round(x, y, Math.max(4, w * t), 4, 2, Theme.accent());
        float kx = x + w * t;
        g.round(kx - 4, y - 2, 8, 8, 4, 0xFFFFFFFF);
    }
}
