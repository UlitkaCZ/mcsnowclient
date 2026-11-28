package cz.ulitka.snowclient.hud;

import cz.ulitka.snowclient.SnowClient;
import cz.ulitka.snowclient.client.Gfx;
import cz.ulitka.snowclient.module.Category;
import cz.ulitka.snowclient.ui.Logo;
import cz.ulitka.snowclient.ui.Theme;

public final class WatermarkHud extends HudModule {
    public WatermarkHud() {
        super("watermark", "Watermark", "Small SnowClient logo and version on screen.", Category.MISC,
            0.86f, 0.02f, true, "Name Color", 0x00D4FF);
    }

    private String ver() { return "v" + SnowClient.VERSION; }

    @Override protected int[] size(Gfx g) {
        return new int[] {26 + g.width("SnowClient") + 6 + g.width(ver()) + 6, 20};
    }

    @Override protected void content(Gfx g) {
        Logo.draw(g, 12, 10, 7, accent(), Theme.accent2());
        g.text("SnowClient", 24, 6, text(), true, 1f);
        g.text(ver(), 24 + g.width("SnowClient") + 6, 6, accent(), true, 1f);
    }
}
