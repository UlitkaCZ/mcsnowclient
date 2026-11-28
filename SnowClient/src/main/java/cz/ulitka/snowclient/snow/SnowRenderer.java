package cz.ulitka.snowclient.snow;

import cz.ulitka.snowclient.client.Gfx;
import cz.ulitka.snowclient.module.Modules;
import cz.ulitka.snowclient.module.SnowModeModule;
import cz.ulitka.snowclient.ui.FrameTimer;
import java.util.Random;

/**
 * Client-side snowfall drawn as a screen overlay. It never touches the world, the server or
 * the weather, so only the local player sees it and it works in clear weather.
 */
public final class SnowRenderer {
    private static final int MAX = 1500;
    private static final int BASE_COUNT = 260;

    private final float[] x = new float[MAX], y = new float[MAX], depth = new float[MAX];
    private final float[] phase = new float[MAX], sway = new float[MAX];
    private final Random rng = new Random();
    private final FrameTimer timer = new FrameTimer();
    private int count;

    private void spawn(int i, boolean anywhere) {
        x[i] = rng.nextFloat();
        y[i] = anywhere ? rng.nextFloat() : -0.02f - rng.nextFloat() * 0.05f;
        depth[i] = 0.25f + rng.nextFloat() * 0.75f;       // 0.25 far .. 1.0 near (parallax)
        phase[i] = rng.nextFloat() * 6.2832f;
        sway[i] = 6f + rng.nextFloat() * 14f;
    }

    public void render(Gfx g, int sw, int sh) {
        SnowModeModule m = Modules.SNOW;
        float dt = timer.dt();

        int target = Math.max(0, Math.min(MAX, Math.round(BASE_COUNT * m.intensity.f())));
        while (count < target) spawn(count++, true);
        count = Math.min(count, target);

        float size = m.size.f(), speed = m.speed.f(), wind = m.wind.f(), opacity = m.opacity.f();
        int rgb = m.color.rgb();

        for (int i = 0; i < count; i++) {
            float d = depth[i];
            phase[i] += dt * (0.7f + d);
            float vx = wind * 60f * (0.4f + d) + (float) Math.sin(phase[i]) * sway[i] * d;
            float vy = (45f + 95f * d) * speed;
            x[i] += vx * dt / sw;
            y[i] += vy * dt / sh;
            if (x[i] > 1.02f) x[i] -= 1.04f;
            if (x[i] < -0.02f) x[i] += 1.04f;
            if (y[i] > 1.02f) spawn(i, false);

            float px = x[i] * sw, py = y[i] * sh;
            int s = Math.max(1, Math.round(size * (0.4f + 0.7f * d)));
            int a = Math.round(255 * opacity * (0.3f + 0.7f * d));
            int col = (a << 24) | rgb;
            if (s <= 2) {
                g.fill(px, py, s, s, col);
            } else {
                g.fill(px + 1, py, s - 2, s, col);          // plus-shaped soft flake
                g.fill(px, py + 1, s, s - 2, col);
                if (s >= 5) g.fill(px + s / 2f - 0.5f, py - 1, 1, s + 2, (a / 3 << 24) | rgb);
            }
        }
    }
}
