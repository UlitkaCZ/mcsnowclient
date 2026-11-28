package cz.ulitka.snowclient.ui;

import cz.ulitka.snowclient.config.Prefs;

public final class Anim {
    private Anim() {}

    /** Exponential smoothing towards target. Snaps instantly when animations are disabled. */
    public static float step(float cur, float target, float dt) {
        if (!Prefs.animations.on()) return target;
        float speed = 14f * Prefs.animSpeed.f();
        float v = cur + (target - cur) * (1f - (float) Math.exp(-speed * dt));
        return Math.abs(target - v) < 0.002f ? target : v;
    }

    public static float ease(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return 1f - (1f - t) * (1f - t) * (1f - t);
    }
}
