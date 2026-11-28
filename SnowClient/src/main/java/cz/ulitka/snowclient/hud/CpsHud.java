package cz.ulitka.snowclient.hud;

import cz.ulitka.snowclient.config.BoolSetting;

public final class CpsHud extends TextHud {
    public final BoolSetting showLeft = add(new BoolSetting("left", "Left CPS", true));
    public final BoolSetting showRight = add(new BoolSetting("right", "Right CPS", true));

    public CpsHud() { super("cps", "CPS Counter", "Left and right clicks per second, in real time.", 0.01f, 0.07f); }

    @Override protected String label() { return "CPS"; }

    @Override protected String value() {
        boolean l = showLeft.on(), r = showRight.on();
        if (l && r) return CpsTracker.left() + " | " + CpsTracker.right();
        if (l) return Integer.toString(CpsTracker.left());
        if (r) return Integer.toString(CpsTracker.right());
        return "-";
    }
}
