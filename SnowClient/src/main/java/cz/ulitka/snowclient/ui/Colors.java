package cz.ulitka.snowclient.ui;

public final class Colors {
    private Colors() {}

    /** Replace alpha channel (0-255) of an RGB/ARGB colour. */
    public static int a(int c, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (c & 0xFFFFFF);
    }

    public static int mulA(int c, float m) {
        return a(c, Math.round((c >>> 24) * m));
    }

    public static int lerp(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = Math.round(((a >>> 24) & 255) + (((b >>> 24) & 255) - ((a >>> 24) & 255)) * t);
        int r = Math.round(((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
        int g = Math.round(((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
        int bl = Math.round((a & 255) + ((b & 255) - (a & 255)) * t);
        return (aa << 24) | (r << 16) | (g << 8) | bl;
    }
}
