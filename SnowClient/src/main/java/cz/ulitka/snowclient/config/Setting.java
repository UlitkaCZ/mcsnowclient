package cz.ulitka.snowclient.config;

import com.google.gson.JsonElement;
import java.util.Objects;

/** Base class of every persisted, user-editable value. */
public abstract class Setting<T> {
    public final String key;
    public final String label;
    public final T def;
    protected T value;
    private boolean hidden;
    private Runnable listener;

    protected Setting(String key, String label, T def) {
        this.key = key;
        this.label = label;
        this.def = def;
        this.value = def;
    }

    public T get() { return value; }

    public void set(T v) {
        if (Objects.equals(value, v)) return;
        value = v;
        changed();
    }

    protected void changed() {
        if (Config.isLoading()) return;
        Config.markDirty();
        if (listener != null) listener.run();
    }

    public void reset() { set(def); }

    public Setting<T> hide() { hidden = true; return this; }
    public boolean hidden() { return hidden; }

    public Setting<T> onChange(Runnable r) { listener = r; return this; }

    public abstract JsonElement toJson();
    public abstract void fromJson(JsonElement e);
}
