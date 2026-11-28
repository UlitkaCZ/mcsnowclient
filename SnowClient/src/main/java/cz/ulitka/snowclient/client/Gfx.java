package cz.ulitka.snowclient.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Thin drawing adapter. EVERY call into Minecraft's GUI rendering goes through this class,
 * so a change in Minecraft's rendering API only needs fixing here (and in BaseScreen / ClientHooks).
 */
public final class Gfx {
    public static final Gfx HUD = new Gfx();
    public static final Gfx SCREEN = new Gfx();

    private GuiGraphicsExtractor g;
    private float alpha = 1f;

    public Gfx begin(GuiGraphicsExtractor graphics) {
        this.g = graphics;
        this.alpha = 1f;
        return this;
    }

    private Font font() { return Minecraft.getInstance().font; }

    public float alpha() { return alpha; }
    public void alpha(float a) { alpha = Math.max(0f, Math.min(1f, a)); }

    private int c(int argb) {
        int a = Math.round((argb >>> 24) * alpha);
        a = Math.max(0, Math.min(255, a));
        return (a << 24) | (argb & 0xFFFFFF);
    }

    // ---- transform -------------------------------------------------------------------------

    public void push(float tx, float ty, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(tx, ty);
        g.pose().scale(scale, scale);
    }

    public void pop() { g.pose().popMatrix(); }

    // ---- shapes ----------------------------------------------------------------------------

    private void raw(int x, int y, int w, int h, int argb) {
        if (w <= 0 || h <= 0 || (argb >>> 24) == 0) return;
        g.fill(x, y, x + w, y + h, argb);
    }

    public void fill(float x, float y, float w, float h, int argb) {
        int ix = Math.round(x), iy = Math.round(y);
        raw(ix, iy, Math.round(x + w) - ix, Math.round(y + h) - iy, c(argb));
    }

    /** Filled rounded rectangle (scan-line strips). */
    public void round(float fx, float fy, float fw, float fh, int r, int argb) {
        int x = Math.round(fx), y = Math.round(fy);
        int w = Math.round(fx + fw) - x, h = Math.round(fy + fh) - y;
        int col = c(argb);
        r = Math.min(r, Math.min(w, h) / 2);
        if (r <= 0) { raw(x, y, w, h, col); return; }
        raw(x, y + r, w, h - 2 * r, col);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * (double) r - dy * dy));
            raw(x + inset, y + i, w - 2 * inset, 1, col);
            raw(x + inset, y + h - 1 - i, w - 2 * inset, 1, col);
        }
    }

    /** Rounded rectangle with a 1px border. */
    public void roundBorder(float x, float y, float w, float h, int r, int fill, int border) {
        round(x, y, w, h, r, border);
        round(x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fill);
    }

    public void outline(float x, float y, float w, float h, int argb) {
        fill(x, y, w, 1, argb);
        fill(x, y + h - 1, w, 1, argb);
        fill(x, y, 1, h, argb);
        fill(x + w - 1, y, 1, h, argb);
    }

    public void line(float x1, float y1, float x2, float y2, int thickness, int argb) {
        float dx = x2 - x1, dy = y2 - y1;
        int steps = Math.max(1, (int) Math.ceil(Math.max(Math.abs(dx), Math.abs(dy))));
        for (int i = 0; i <= steps; i++) {
            float t = i / (float) steps;
            fill(x1 + dx * t - thickness / 2f, y1 + dy * t - thickness / 2f, thickness, thickness, argb);
        }
    }

    // ---- text ------------------------------------------------------------------------------

    public int width(String s) { return font().width(s); }

    public int lineHeight() { return 9; }

    public void text(String s, float x, float y, int argb, boolean shadow, float scale) {
        int col = c(argb);
        if ((col >>> 24) <= 3) return;           // vanilla treats tiny alpha as opaque
        if (scale == 1f) {
            g.text(font(), s, Math.round(x), Math.round(y), col, shadow);
        } else {
            push(x, y, scale);
            g.text(font(), s, 0, 0, col, shadow);
            pop();
        }
    }

    public void textCentered(String s, float cx, float y, int argb, boolean shadow, float scale) {
        text(s, cx - width(s) * scale / 2f, y, argb, shadow, scale);
    }

    public String ellipsize(String s, float maxWidth, float scale) {
        if (width(s) * scale <= maxWidth) return s;
        String t = s;
        while (t.length() > 1 && width(t + "...") * scale > maxWidth) t = t.substring(0, t.length() - 1);
        return t + "...";
    }
}
