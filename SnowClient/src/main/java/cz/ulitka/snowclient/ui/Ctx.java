package cz.ulitka.snowclient.ui;

import cz.ulitka.snowclient.client.Gfx;
import java.util.HashMap;
import java.util.Map;

/** Per-frame drawing context shared by widgets. Coordinates are in the UI's own space. */
public final class Ctx {
    public Gfx g;
    public float mx, my, dt;
    public final Hits hits = new Hits();
    private final Map<Object, Float> anims = new HashMap<>();

    public boolean hover(float x, float y, float w, float h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    /** Smoothly animated value keyed by any object; first call starts at the target. */
    public float anim(Object key, float target) {
        Float cur = anims.get(key);
        float v = cur == null ? target : Anim.step(cur, target, dt);
        anims.put(key, v);
        return v;
    }

    /** Same, but a brand-new key starts at {@code from} (used for fade-in effects). */
    public float animFrom(Object key, float from, float target) {
        Float cur = anims.get(key);
        float v = Anim.step(cur == null ? from : cur, target, dt);
        anims.put(key, v);
        return v;
    }

    public void forget(Object key) { anims.remove(key); }
}
