package cz.ulitka.snowclient.module;

import cz.ulitka.snowclient.config.ColorSetting;
import cz.ulitka.snowclient.config.FloatSetting;

/** Settings of the client-side snow overlay. Rendering lives in SnowRenderer. */
public final class SnowModeModule extends Module {
    public final FloatSetting intensity = add(new FloatSetting("intensity", "Intensity", 1.0f, 0.1f, 3.0f, 0.1f, 1, "x"));
    public final FloatSetting size = add(new FloatSetting("size", "Particle Size", 3.0f, 1.0f, 8.0f, 0.5f, 1, "px"));
    public final FloatSetting speed = add(new FloatSetting("speed", "Fall Speed", 1.0f, 0.3f, 2.5f, 0.1f, 1, "x"));
    public final FloatSetting wind = add(new FloatSetting("wind", "Wind", 0.2f, -1.0f, 1.0f, 0.05f, 2, ""));
    public final FloatSetting opacity = add(new FloatSetting("opacity", "Opacity", 0.85f, 0.2f, 1.0f, 0.05f, 2, ""));
    public final ColorSetting color = add(new ColorSetting("color", "Snow Color", 0xFFFFFF));

    public SnowModeModule() {
        super("snow_mode", "Snow Mode",
            "Client-side snowfall that only you can see, even in clear weather.",
            Category.VISUALS, false);
    }
}
