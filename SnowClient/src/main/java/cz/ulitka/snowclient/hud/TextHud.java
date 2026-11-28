package cz.ulitka.snowclient.hud;

import cz.ulitka.snowclient.client.Gfx;
import cz.ulitka.snowclient.module.Category;

/** "LABEL value" pill. */
public abstract class TextHud extends HudModule {
    protected TextHud(String id, String name, String desc, float x, float y) {
        super(id, name, desc, Category.HUD, x, y, true, "Label Color", 0x00D4FF);
    }

    protected abstract String label();
    protected abstract String value();
    protected int valueColor() { return text(); }

    @Override protected int[] size(Gfx g) {
        return new int[] {6 + g.width(label()) + 5 + g.width(value()) + 6, 17};
    }

    @Override protected void content(Gfx g) {
        String l = label();
        g.text(l, 6, 4.5f, accent(), true, 1f);
        g.text(value(), 6 + g.width(l) + 5, 4.5f, valueColor(), true, 1f);
    }
}
