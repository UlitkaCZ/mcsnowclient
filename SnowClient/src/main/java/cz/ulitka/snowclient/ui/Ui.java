package cz.ulitka.snowclient.ui;

import cz.ulitka.snowclient.client.Gfx;

/** A screen's content, free of any Minecraft types. Coordinates are GUI-scaled pixels. */
public interface Ui {
    void render(Gfx g, int sw, int sh, float mx, float my);
    boolean click(float mx, float my, int button);
    void release(float mx, float my, int button);
    void drag(float mx, float my);
    boolean scroll(float mx, float my, float amount);
    /** @return true if the key was consumed (Esc returns false so the screen can close). */
    boolean key(int key);
    boolean chr(String text);
    /** Start closing. @return true if the screen can close immediately. */
    boolean beginClose();
    /** True once a closing animation has finished. */
    boolean closed();
    /** Another Ui to switch to (menu <-> HUD editor), or null. */
    Ui takeNext();
}
