package cz.ulitka.snowclient.hud;

import cz.ulitka.snowclient.client.ClientHooks;
import cz.ulitka.snowclient.config.BoolSetting;

public final class PingHud extends TextHud {
    public final BoolSetting colorByLatency = add(new BoolSetting("latencyColor", "Color By Latency", true));

    public PingHud() { super("ping", "Ping Counter", "Shows your latency to the server.", 0.01f, 0.12f); }

    @Override protected String label() { return "PING"; }

    @Override protected String value() {
        int p = ClientHooks.ping();
        return p < 0 ? "-- ms" : p + " ms";
    }

    @Override protected int valueColor() {
        int p = ClientHooks.ping();
        if (!colorByLatency.on() || p < 0) return text();
        if (p < 60) return 0xFF5CFF8A;
        if (p < 150) return 0xFFFFE95C;
        return 0xFFFF5C7A;
    }
}
