package cz.ulitka.snowclient.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import cz.ulitka.snowclient.SnowClient;
import cz.ulitka.snowclient.client.Boost;
import cz.ulitka.snowclient.module.Module;
import cz.ulitka.snowclient.module.Modules;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Loads / saves config/snowclient.json. */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static boolean loading;
    private static boolean dirty;
    private static long dirtyAt;

    private Config() {}

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("snowclient.json"); }

    public static boolean isLoading() { return loading; }

    public static void markDirty() {
        if (loading) return;
        dirty = true;
        dirtyAt = System.currentTimeMillis();
    }

    /** Called every client tick: writes the file shortly after the last change. */
    public static void tick() {
        if (dirty && System.currentTimeMillis() - dirtyAt > 1500) save();
    }

    public static void load() {
        loading = true;
        try {
            Path f = file();
            if (!Files.exists(f)) return;
            JsonObject root = JsonParser.parseString(Files.readString(f)).getAsJsonObject();
            JsonObject prefs = obj(root, "prefs");
            if (prefs != null) {
                for (Setting<?> s : Prefs.ALL) read(s, prefs);
            }
            JsonObject mods = obj(root, "modules");
            if (mods != null) {
                for (Module m : Modules.ALL) {
                    JsonObject mo = obj(mods, m.id);
                    if (mo != null) m.fromJson(mo);
                }
            }
            JsonObject bb = obj(root, "boostBackup");
            if (bb != null) Boost.backup = bb;
        } catch (Exception e) {
            SnowClient.LOG.warn("Could not read snowclient.json, using defaults", e);
        } finally {
            loading = false;
        }
    }

    public static synchronized void save() {
        dirty = false;
        try {
            JsonObject root = new JsonObject();
            JsonObject prefs = new JsonObject();
            for (Setting<?> s : Prefs.ALL) prefs.add(s.key, s.toJson());
            root.add("prefs", prefs);
            JsonObject mods = new JsonObject();
            for (Module m : Modules.ALL) mods.add(m.id, m.toJson());
            root.add("modules", mods);
            root.add("boostBackup", Boost.backup);
            Files.writeString(file(), GSON.toJson(root));
        } catch (IOException e) {
            SnowClient.LOG.warn("Could not save snowclient.json", e);
        }
    }

    /** Settings page "Reset" button. */
    public static void resetAll() {
        for (Setting<?> s : Prefs.ALL) s.reset();
        for (Module m : Modules.ALL) {
            m.resetSettings();
            m.setEnabled(m.defaultEnabled);
        }
        Boost.apply();
        save();
    }

    private static void read(Setting<?> s, JsonObject from) {
        JsonElement e = from.get(s.key);
        if (e == null) return;
        try { s.fromJson(e); } catch (Exception ignored) { }
    }

    private static JsonObject obj(JsonObject o, String k) {
        JsonElement e = o.get(k);
        return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
    }
}
