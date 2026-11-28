package cz.ulitka.snowclient.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class ChoiceSetting extends Setting<Integer> {
    public final String[] options;

    public ChoiceSetting(String key, String label, int def, String... options) {
        super(key, label, def);
        this.options = options;
    }

    public String current() { return options[value]; }
    public void next() { set((value + 1) % options.length); }
    public void prev() { set((value + options.length - 1) % options.length); }

    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement e) {
        value = Math.max(0, Math.min(options.length - 1, e.getAsInt()));
    }
}
