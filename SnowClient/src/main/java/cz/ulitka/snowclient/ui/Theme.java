package cz.ulitka.snowclient.ui;

import cz.ulitka.snowclient.config.Prefs;

/** Dark navy base with light-blue / cyan accents. */
public final class Theme {
    private static final int[] ACCENT = {0xFF00D4FF, 0xFF7FC8FF, 0xFF5CFFC8, 0xFFA08CFF};
    private static final int[] ACCENT2 = {0xFF3A7BFF, 0xFF4F8BFF, 0xFF2EA6FF, 0xFF5A6BFF};

    public static final int BG = 0xFF0A1226;
    public static final int PANEL = 0xFF0F1A36;
    public static final int CARD = 0xFF14224A;
    public static final int CARD_HOVER = 0xFF1B2C5E;
    public static final int BORDER = 0xFF1F3A7A;
    public static final int TEXT = 0xFFEAF6FF;
    public static final int SUB = 0xFF8AA4CC;
    public static final int DIM = 0xFF2A3B6A;
    public static final int DANGER = 0xFFFF5C7A;

    private Theme() {}

    public static int accent() { return ACCENT[Prefs.theme.get()]; }
    public static int accent2() { return ACCENT2[Prefs.theme.get()]; }
}
