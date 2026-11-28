package cz.ulitka.snowclient.config;

import java.util.List;

/** Global client settings (Settings page). */
public final class Prefs {
    public static final FloatSetting menuScale = new FloatSetting("menuScale", "GUI Scale", 1.0f, 0.6f, 1.4f, 0.05f, 2, "x");
    public static final ChoiceSetting theme = new ChoiceSetting("theme", "Theme", 0, "Cyan", "Ice Blue", "Aurora", "Violet");
    public static final BoolSetting animations = new BoolSetting("animations", "Animations", true);
    public static final FloatSetting animSpeed = new FloatSetting("animSpeed", "Animation Speed", 1.0f, 0.5f, 2.0f, 0.1f, 1, "x");

    public static final List<Setting<?>> ALL = List.of(menuScale, theme, animations, animSpeed);

    private Prefs() {}
}
