package cz.ulitka.snowclient.module;

public enum Category {
    HUD("HUD"),
    PERFORMANCE("Performance"),
    VISUALS("Visuals"),
    MISC("Miscellaneous");

    public final String title;
    Category(String title) { this.title = title; }
}
