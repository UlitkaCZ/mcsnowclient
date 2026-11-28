package cz.ulitka.snowclient.module;

import cz.ulitka.snowclient.client.Boost;
import cz.ulitka.snowclient.config.BoolSetting;

/** Real performance options applied to vanilla settings; originals are restored when switched off. */
public final class FpsBoostModule extends Module {
    public final BoolSetting reduceParticles;
    public final BoolSetting noClouds;
    public final BoolSetting entityDistance;
    public final BoolSetting fastBiomeBlend;
    public final BoolSetting noEntityShadows;
    public final BoolSetting cleanMemory;

    public FpsBoostModule() {
        super("fps_boost", "FPS Boost",
            "Lowers expensive vanilla visual settings and restores them when off.",
            Category.PERFORMANCE, false);
        reduceParticles = add(new BoolSetting("particles", "Minimal Particles", true));
        noClouds = add(new BoolSetting("clouds", "Disable Clouds", true));
        entityDistance = add(new BoolSetting("entityDistance", "Entity Distance 50%", true));
        fastBiomeBlend = add(new BoolSetting("biomeBlend", "Fast Biome Blend", true));
        noEntityShadows = add(new BoolSetting("shadows", "No Entity Shadows", true));
        cleanMemory = add(new BoolSetting("cleanMemory", "Free Memory on World Change", true));
        for (var s : settings) s.onChange(Boost::apply);
        onToggle(Boost::apply);
    }
}
