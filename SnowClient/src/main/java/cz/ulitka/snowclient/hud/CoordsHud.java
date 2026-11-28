package cz.ulitka.snowclient.hud;

import cz.ulitka.snowclient.client.ClientHooks;
import cz.ulitka.snowclient.client.Gfx;
import cz.ulitka.snowclient.config.FloatSetting;
import cz.ulitka.snowclient.module.Category;
import java.util.Locale;

public final class CoordsHud extends HudModule {
    public final FloatSetting decimals = add(new FloatSetting("decimals", "Decimals", 1f, 0f, 3f, 1f, 0, ""));

    public CoordsHud() {
        super("coords", "Coordinates", "Shows your X, Y and Z position.", Category.HUD, 0.01f, 0.17f,
            true, "Axis Color", 0x00D4FF);
    }

    private String[] values() {
        double[] p = ClientHooks.position();
        int d = Math.round(decimals.f());
        String f = "%." + d + "f";
        if (p == null) return new String[] {"-", "-", "-"};
        return new String[] {String.format(Locale.ROOT, f, p[0]), String.format(Locale.ROOT, f, p[1]), String.format(Locale.ROOT, f, p[2])};
    }

    @Override protected int[] size(Gfx g) {
        int w = 0;
        for (String v : values()) w = Math.max(w, g.width(v));
        return new int[] {6 + g.width("X") + 6 + w + 6, 6 + 3 * 11 - 2 + 5};
    }

    @Override protected void content(Gfx g) {
        String[] axes = {"X", "Y", "Z"};
        String[] v = values();
        for (int i = 0; i < 3; i++) {
            float y = 5 + i * 11;
            g.text(axes[i], 6, y, accent(), true, 1f);
            g.text(v[i], 6 + g.width("X") + 6, y, text(), true, 1f);
        }
    }
}
