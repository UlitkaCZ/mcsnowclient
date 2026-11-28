package cz.ulitka.snowclient.hud;

import cz.ulitka.snowclient.client.ClientHooks;

public final class FpsHud extends TextHud {
    public FpsHud() { super("fps", "FPS Counter", "Shows your current frames per second.", 0.01f, 0.02f); }
    @Override protected String label() { return "FPS"; }
    @Override protected String value() { return Integer.toString(ClientHooks.fps()); }
}
