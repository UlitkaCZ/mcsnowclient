package cz.ulitka.snowclient.hud;

import cz.ulitka.snowclient.client.ClientHooks;
import java.util.ArrayDeque;

/** Counts mouse button presses (rising edges) in a sliding one-second window. */
public final class CpsTracker {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
    private static boolean prevL, prevR;

    private CpsTracker() {}

    /** Called every frame and every tick. */
    public static void poll() {
        long now = System.currentTimeMillis();
        boolean l = ClientHooks.keyDown(ClientHooks.KEY_LMB);
        boolean r = ClientHooks.keyDown(ClientHooks.KEY_RMB);
        if (l && !prevL) LEFT.addLast(now);
        if (r && !prevR) RIGHT.addLast(now);
        prevL = l;
        prevR = r;
        purge(LEFT, now);
        purge(RIGHT, now);
    }

    private static void purge(ArrayDeque<Long> q, long now) {
        while (!q.isEmpty() && now - q.peekFirst() > 1000) q.removeFirst();
    }

    public static int left() { return LEFT.size(); }
    public static int right() { return RIGHT.size(); }
}
