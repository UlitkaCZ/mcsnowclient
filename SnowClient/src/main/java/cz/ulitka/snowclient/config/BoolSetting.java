package cz.ulitka.snowclient.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class BoolSetting extends Setting<Boolean> {
    public BoolSetting(String key, String label, boolean def) { super(key, label, def); }

    public boolean on() { return value; }
    public void toggle() { set(!value); }

    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement e) { value = e.getAsBoolean(); }
}
