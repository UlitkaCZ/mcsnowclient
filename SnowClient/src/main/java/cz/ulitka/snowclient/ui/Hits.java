package cz.ulitka.snowclient.ui;

import java.util.ArrayList;
import java.util.List;

/** Immediate-mode hit regions. Regions added later sit on top of earlier ones. */
public final class Hits {
    public interface Drag { void drag(float x, float y); }

    public static final class Hit {
        public final float x, y, w, h;
        public final Runnable click;
        public final Drag drag;

        Hit(float x, float y, float w, float h, Runnable click, Drag drag) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.click = click; this.drag = drag;
        }

        public boolean contains(float px, float py) { return px >= x && py >= y && px < x + w && py < y + h; }
    }

    private final List<Hit> list = new ArrayList<>();

    public void clear() { list.clear(); }

    public void add(float x, float y, float w, float h, Runnable click) { list.add(new Hit(x, y, w, h, click, null)); }

    public void add(float x, float y, float w, float h, Runnable click, Drag drag) { list.add(new Hit(x, y, w, h, click, drag)); }

    public Hit at(float px, float py) {
        for (int i = list.size() - 1; i >= 0; i--) {
            Hit h = list.get(i);
            if (h.contains(px, py)) return h;
        }
        return null;
    }
}
