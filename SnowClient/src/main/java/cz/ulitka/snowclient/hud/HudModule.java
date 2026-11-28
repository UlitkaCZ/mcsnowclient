package cz.ulitka.snowclient.hud;

import cz.ulitka.snowclient.client.ClientHooks;
import cz.ulitka.snowclient.client.Gfx;
import cz.ulitka.snowclient.config.BoolSetting;
import cz.ulitka.snowclient.config.ColorSetting;
import cz.ulitka.snowclient.config.FloatSetting;
import cz.ulitka.snowclient.module.Category;
import cz.ulitka.snowclient.module.Module;
import cz.ulitka.snowclient.ui.Colors;

/** A module that draws a movable, scalable panel on the HUD. */
public abstract class HudModule extends Module {
    public final FloatSetting posX, posY;
    public final FloatSetting scale, bgOpacity;
    public final BoolSetting background;
    public final ColorSetting textColor, accentColor;

    /** Screen-space bounds from the last render (already scaled). */
    private float bx, by, bw = 60, bh = 16;
    private final float defX, defY;

    protected HudModule(String id, String name, String desc, Category cat, float defX, float defY,
                        boolean bgDefault, String accentLabel, int accentDefault) {
        super(id, name, desc, cat, false);
        this.defX = defX;
        this.defY = defY;
        posX = add(new FloatSetting("x", "X", defX, 0f, 1f, 0f, 3, ""));
        posY = add(new FloatSetting("y", "Y", defY, 0f, 1f, 0f, 3, ""));
        posX.hide();
        posY.hide();
        scale = add(new FloatSetting("scale", "Scale", 1.0f, 0.5f, 2.5f, 0.05f, 2, "x"));
        background = add(new BoolSetting("background", "Background", bgDefault));
        bgOpacity = add(new FloatSetting("bgOpacity", "Bg Opacity", 0.55f, 0.0f, 1.0f, 0.05f, 2, ""));
        textColor = add(new ColorSetting("textColor", "Text Color", 0xFFFFFF));
        accentColor = add(new ColorSetting("accentColor", accentLabel, accentDefault));
    }

    /** Content size in unscaled pixels. */
    protected abstract int[] size(Gfx g);

    /** Draw content at (0,0); the panel background is already drawn. */
    protected abstract void content(Gfx g);

    public final void render(Gfx g, int sw, int sh) {
        int[] s = size(g);
        int w = s[0], h = s[1];
        float sc = scale.f();
        float x = Math.max(0, Math.min(sw - w * sc, posX.f() * sw));
        float y = Math.max(0, Math.min(sh - h * sc, posY.f() * sh));
        bx = x; by = y; bw = w * sc; bh = h * sc;
        g.push(x, y, sc);
        if (background.on()) g.round(0, 0, w, h, 4, Colors.a(0x0B1428, Math.round(bgOpacity.f() * 255)));
        content(g);
        g.pop();
    }

    public float boundsX() { return bx; }
    public float boundsY() { return by; }
    public float boundsW() { return bw; }
    public float boundsH() { return bh; }

    /** Move so the top-left corner sits at the given screen position. */
    public void moveTo(float x, float y) {
        int sw = ClientHooks.guiWidth(), sh = ClientHooks.guiHeight();
        posX.set(Math.max(0f, Math.min(1f, x / sw)));
        posY.set(Math.max(0f, Math.min(1f, y / sh)));
    }

    public void resetPosition() {
        posX.set(defX);
        posY.set(defY);
    }

    protected int text() { return textColor.argb(); }
    protected int accent() { return accentColor.argb(); }
}
