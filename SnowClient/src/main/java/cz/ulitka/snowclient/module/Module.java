package cz.ulitka.snowclient.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import cz.ulitka.snowclient.config.Config;
import cz.ulitka.snowclient.config.Setting;
import java.util.ArrayList;
import java.util.List;

/** A toggleable SnowClient feature with its own settings. */
public class Module {
    public final String id, name, desc;
    public final Category category;
    public final boolean defaultEnabled;
    public final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;
    private Runnable toggleListener;

    public Module(String id, String name, String desc, Category category, boolean defaultEnabled) {
        this.id = id; this.name = name; this.desc = desc; this.category = category;
        this.defaultEnabled = defaultEnabled;
        this.enabled = defaultEnabled;
    }

    protected <S extends Setting<?>> S add(S s) { settings.add(s); return s; }

    protected void onToggle(Runnable r) { toggleListener = r; }

    public boolean enabled() { return enabled; }

    public void setEnabled(boolean b) {
        if (enabled == b) return;
        enabled = b;
        if (Config.isLoading()) return;
        Config.markDirty();
        if (toggleListener != null) toggleListener.run();
    }

    public void toggle() { setEnabled(!enabled); }

    public boolean hasVisibleSettings() {
        for (Setting<?> s : settings) if (!s.hidden()) return true;
        return false;
    }

    public void resetSettings() {
        for (Setting<?> s : settings) s.reset();
    }

    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("enabled", enabled);
        JsonObject st = new JsonObject();
        for (Setting<?> s : settings) st.add(s.key, s.toJson());
        o.add("settings", st);
        return o;
    }

    public void fromJson(JsonObject o) {
        JsonElement en = o.get("enabled");
        if (en != null) { try { enabled = en.getAsBoolean(); } catch (Exception ignored) { } }
        JsonElement st = o.get("settings");
        if (st != null && st.isJsonObject()) {
            JsonObject so = st.getAsJsonObject();
            for (Setting<?> s : settings) {
                JsonElement e = so.get(s.key);
                if (e == null) continue;
                try { s.fromJson(e); } catch (Exception ignored) { }
            }
        }
    }
}
