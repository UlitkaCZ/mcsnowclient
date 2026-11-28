package cz.ulitka.snowclient.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** RGB colour (no alpha) chosen from a shared preset palette. */
public final class ColorSetting extends Setting<Integer> {
    public static final int[] PRESETS = {
        0xFFFFFF, 0x00D4FF, 0x7FC8FF, 0x5CFFC8, 0x6BFF6B,
        0xFFE95C, 0xFFA040, 0xFF5C7A, 0xFF7AD9, 0xA08CFF
    };

    public ColorSetting(String key, String label, int rgb) { super(key, label, rgb & 0xFFFFFF); }

    public int rgb() { return value; }
    public int argb() { return 0xFF000000 | value; }

    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement e) { value = e.getAsInt() & 0xFFFFFF; }
}
