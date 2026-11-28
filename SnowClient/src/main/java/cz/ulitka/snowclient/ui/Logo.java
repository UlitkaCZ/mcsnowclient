package cz.ulitka.snowclient.ui;

import cz.ulitka.snowclient.client.Gfx;

/** The SnowClient snowflake, drawn procedurally. */
public final class Logo {
    private Logo() {}

    public static void draw(Gfx g, float cx, float cy, float r, int main, int branch) {
        int th = r >= 14 ? 2 : 1;
        for (int k = 0; k < 3; k++) {
            double a = Math.PI / 3 * k + Math.PI / 2;
            float dx = (float) Math.cos(a) * r, dy = (float) Math.sin(a) * r;
            g.line(cx - dx, cy - dy, cx + dx, cy + dy, th + 1, main);
            for (int s = -1; s <= 1; s += 2) {
                float bx = cx + s * dx * 0.55f, by = cy + s * dy * 0.55f;
                for (int off = -1; off <= 1; off += 2) {
                    double a2 = a + off * Math.PI / 3.2;
                    float ex = bx + (float) (s * Math.cos(a2) * r * 0.38);
                    float ey = by + (float) (s * Math.sin(a2) * r * 0.38);
                    g.line(bx, by, ex, ey, th, branch);
                }
            }
        }
        g.round(cx - 2, cy - 2, 4, 4, 2, Theme.TEXT);
    }
}
