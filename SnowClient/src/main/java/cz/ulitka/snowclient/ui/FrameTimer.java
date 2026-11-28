package cz.ulitka.snowclient.ui;

/** Seconds elapsed since the previous call (clamped, so lag spikes don't teleport animations). */
public final class FrameTimer {
    private long last;

    public float dt() {
        long now = System.nanoTime();
        float d = last == 0 ? 0.016f : (now - last) / 1_000_000_000f;
        last = now;
        return Math.max(0f, Math.min(0.05f, d));
    }
}
