package cz.ulitka.snowclient.client;

import cz.ulitka.snowclient.config.Config;
import cz.ulitka.snowclient.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Bridges Minecraft's Screen events to the Minecraft-free {@link Ui} implementations. */
public final class BaseScreen extends Screen {
    private Ui ui;

    public BaseScreen(Ui ui) {
        super(Component.literal("SnowClient"));
        this.ui = ui;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        ui.render(Gfx.SCREEN.begin(graphics), this.width, this.height, mouseX, mouseY);
        swap();
        if (ui.closed()) realClose();
    }

    private void swap() {
        Ui next = ui.takeNext();
        if (next != null) ui = next;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        boolean r = ui.click((float) event.x(), (float) event.y(), event.button());
        swap();
        return r || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        ui.release((float) event.x(), (float) event.y(), event.button());
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        ui.drag((float) event.x(), (float) event.y());
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return ui.scroll((float) x, (float) y, (float) scrollY) || super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (ui.key(event.key())) return true;
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return ui.chr(new String(Character.toChars(event.codepoint()))) || super.charTyped(event);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() {
        if (ui.beginClose()) realClose();
    }

    private void realClose() {
        Config.save();
        super.onClose();
    }
}
