package cz.ulitka.snowclient.hud;

import cz.ulitka.snowclient.client.ClientHooks;
import cz.ulitka.snowclient.client.Gfx;
import cz.ulitka.snowclient.config.BoolSetting;
import cz.ulitka.snowclient.module.Category;
import cz.ulitka.snowclient.ui.Anim;
import cz.ulitka.snowclient.ui.Colors;
import cz.ulitka.snowclient.ui.FrameTimer;

public final class KeystrokesHud extends HudModule {
    private static final int KEY = 22, GAP = 3, W = 3 * KEY + 2 * GAP;

    public final BoolSetting showMouse = add(new BoolSetting("mouse", "Mouse Buttons", true));
    public final BoolSetting showSpace = add(new BoolSetting("space", "Space Bar", true));
    public final BoolSetting showCps = add(new BoolSetting("cps", "CPS On Mouse", true));

    private final float[] anim = new float[7];
    private final FrameTimer timer = new FrameTimer();
    private float dt;

    public KeystrokesHud() {
        super("keystrokes", "Keystrokes", "WASD, Space and mouse buttons with animated presses.",
            Category.HUD, 0.01f, 0.45f, false, "Pressed Color", 0x00D4FF);
    }

    @Override protected int[] size(Gfx g) {
        int h = KEY + GAP + KEY;
        if (showMouse.on()) h += GAP + KEY;
        if (showSpace.on()) h += GAP + 12;
        return new int[] {W, h};
    }

    @Override protected void content(Gfx g) {
        dt = timer.dt();
        key(g, ClientHooks.KEY_W, KEY + GAP, 0, KEY, KEY, "W", null);
        int y = KEY + GAP;
        key(g, ClientHooks.KEY_A, 0, y, KEY, KEY, "A", null);
        key(g, ClientHooks.KEY_S, KEY + GAP, y, KEY, KEY, "S", null);
        key(g, ClientHooks.KEY_D, 2 * (KEY + GAP), y, KEY, KEY, "D", null);
        y += KEY + GAP;
        if (showMouse.on()) {
            int lw = (W - GAP) / 2, rw = W - GAP - lw;
            key(g, ClientHooks.KEY_LMB, 0, y, lw, KEY, "LMB", showCps.on() ? Integer.toString(CpsTracker.left()) : null);
            key(g, ClientHooks.KEY_RMB, lw + GAP, y, rw, KEY, "RMB", showCps.on() ? Integer.toString(CpsTracker.right()) : null);
            y += KEY + GAP;
        }
        if (showSpace.on()) {
            key(g, ClientHooks.KEY_SPACE, 0, y, W, 12, null, null);
        }
    }

    private void key(Gfx g, int idx, int x, int y, int w, int h, String label, String sub) {
        boolean down = ClientHooks.keyDown(idx);
        anim[idx] = Anim.step(anim[idx], down ? 1f : 0f, dt * 1.6f);
        float t = anim[idx];
        int idle = Colors.a(0x0B1428, Math.round(Math.max(0.35f, bgOpacity.f()) * 255));
        int pressed = Colors.a(accent(), 235);
        g.round(x, y, w, h, 4, Colors.lerp(idle, pressed, t));
        int fg = Colors.lerp(text(), 0xFF0A1226, t);
        if (label == null) {                                   // space bar: a small bar glyph
            g.round(x + w / 2f - 9, y + h / 2f - 1, 18, 2, 1, fg);
            return;
        }
        if (sub == null) {
            g.textCentered(label, x + w / 2f, y + (h - 8) / 2f, fg, false, 1f);
        } else {
            g.textCentered(label, x + w / 2f, y + 3.5f, fg, false, 1f);
            g.textCentered(sub, x + w / 2f, y + 13, Colors.lerp(accent(), 0xFF0A1226, t), false, 0.85f);
        }
    }
}
