package cz.ulitka.snowclient.client;

import com.google.gson.JsonObject;
import cz.ulitka.snowclient.module.FpsBoostModule;
import cz.ulitka.snowclient.module.Modules;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.ParticleStatus;

/**
 * FPS Boost: lowers real vanilla options while the module is on, and restores the player's own
 * values when it is switched off. Original values are kept in the config so a crash can't lose them.
 */
public final class Boost {
    /** Original vanilla values, persisted in snowclient.json. */
    public static JsonObject backup = new JsonObject();

    private Boost() {}

    public static void apply() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) return;
        Options o = mc.options;
        FpsBoostModule m = Modules.BOOST;
        boolean on = m.enabled();

        if (on && m.reduceParticles.on()) {
            keep("particles", o.particles().get().name());
            o.particles().set(ParticleStatus.MINIMAL);
        } else if (backup.has("particles")) {
            o.particles().set(ParticleStatus.valueOf(take("particles")));
        }

        if (on && m.noClouds.on()) {
            keep("clouds", o.cloudStatus().get().name());
            o.cloudStatus().set(CloudStatus.OFF);
        } else if (backup.has("clouds")) {
            o.cloudStatus().set(CloudStatus.valueOf(take("clouds")));
        }

        if (on && m.entityDistance.on()) {
            keep("entityDistance", String.valueOf(o.entityDistanceScaling().get()));
            o.entityDistanceScaling().set(0.5);
        } else if (backup.has("entityDistance")) {
            o.entityDistanceScaling().set(Double.parseDouble(take("entityDistance")));
        }

        if (on && m.fastBiomeBlend.on()) {
            keep("biomeBlend", String.valueOf(o.biomeBlendRadius().get()));
            o.biomeBlendRadius().set(0);
        } else if (backup.has("biomeBlend")) {
            o.biomeBlendRadius().set(Integer.parseInt(take("biomeBlend")));
        }

        if (on && m.noEntityShadows.on()) {
            keep("shadows", String.valueOf(o.entityShadows().get()));
            o.entityShadows().set(false);
        } else if (backup.has("shadows")) {
            o.entityShadows().set(Boolean.parseBoolean(take("shadows")));
        }
    }

    /** Called when joining / leaving a world. */
    public static void onWorldChange() {
        if (Modules.BOOST.enabled() && Modules.BOOST.cleanMemory.on()) System.gc();
    }

    private static void keep(String key, String value) {
        if (!backup.has(key)) backup.addProperty(key, value);
    }

    private static String take(String key) {
        String v = backup.get(key).getAsString();
        backup.remove(key);
        return v;
    }
}
