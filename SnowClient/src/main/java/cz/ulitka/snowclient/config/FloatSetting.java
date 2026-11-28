package cz.ulitka.snowclient.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Locale;

public final class FloatSetting extends Setting<Float> {
    public final float min, max, step;
    public final int decimals;
    public final String unit;

    public FloatSetting(String key, String label, float def, float min, float max, float step, int decimals, String unit) {
        super(key, label, def);
        this.min = min; this.max = max; this.step = step; this.decimals = decimals; this.unit = unit;
    }

    private float snap(float v) {
        v = Math.max(min, Math.min(max, v));
        if (step > 0) v = Math.round((v - min) / step) * step + min;
        v = Math.max(min, Math.min(max, v));
        return Math.round(v * 10000f) / 10000f;
    }

    @Override public void set(Float v) { super.set(snap(v)); }

    public float f() { return value; }
    public float fraction() { return (value - min) / (max - min); }
    public void setFraction(float f) { set(min + Math.max(0f, Math.min(1f, f)) * (max - min)); }

    public String format() {
        return String.format(Locale.ROOT, "%." + decimals + "f", value) + unit;
    }

    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement e) { value = snap(e.getAsFloat()); }
}
