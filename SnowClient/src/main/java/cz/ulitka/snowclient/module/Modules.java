package cz.ulitka.snowclient.module;

import cz.ulitka.snowclient.hud.CoordsHud;
import cz.ulitka.snowclient.hud.CpsHud;
import cz.ulitka.snowclient.hud.FpsHud;
import cz.ulitka.snowclient.hud.HudModule;
import cz.ulitka.snowclient.hud.KeystrokesHud;
import cz.ulitka.snowclient.hud.PingHud;
import cz.ulitka.snowclient.hud.WatermarkHud;
import java.util.ArrayList;
import java.util.List;

/** Registry of every SnowClient module. */
public final class Modules {
    public static final List<Module> ALL = new ArrayList<>();

    public static final FpsHud FPS = reg(new FpsHud());
    public static final CpsHud CPS = reg(new CpsHud());
    public static final KeystrokesHud KEYSTROKES = reg(new KeystrokesHud());
    public static final PingHud PING = reg(new PingHud());
    public static final CoordsHud COORDS = reg(new CoordsHud());
    public static final FpsBoostModule BOOST = reg(new FpsBoostModule());
    public static final SnowModeModule SNOW = reg(new SnowModeModule());
    public static final WatermarkHud WATERMARK = reg(new WatermarkHud());

    private Modules() {}

    private static <M extends Module> M reg(M m) { ALL.add(m); return m; }

    /** Forces class initialisation. */
    public static void init() { }

    public static List<HudModule> hud() {
        List<HudModule> out = new ArrayList<>();
        for (Module m : ALL) if (m instanceof HudModule h) out.add(h);
        return out;
    }

    public static List<Module> in(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : ALL) if (m.category == c) out.add(m);
        return out;
    }
}
