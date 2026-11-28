package cz.ulitka.snowclient.client;

import com.mojang.blaze3d.platform.InputConstants;
import cz.ulitka.snowclient.SnowClient;
import cz.ulitka.snowclient.config.Config;
import cz.ulitka.snowclient.hud.CpsTracker;
import cz.ulitka.snowclient.hud.HudModule;
import cz.ulitka.snowclient.module.Modules;
import cz.ulitka.snowclient.snow.SnowRenderer;
import cz.ulitka.snowclient.ui.MenuUi;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;

/**
 * Everything that reads Minecraft state (FPS, ping, position, keys) or hooks Fabric events.
 * The rest of the mod only calls the small static methods below.
 */
public final class ClientHooks {
    public static final int KEY_W = 0, KEY_A = 1, KEY_S = 2, KEY_D = 3, KEY_SPACE = 4, KEY_LMB = 5, KEY_RMB = 6;

    private static KeyMapping openMenu;
    private static boolean applied;
    private static final SnowRenderer SNOW = new SnowRenderer();

    private ClientHooks() {}

    public static void init() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(SnowClient.ID, "main"));
        openMenu = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.snowclient.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(ClientHooks::tick);

        // Snow sits under the normal HUD so it never covers the hotbar or chat.
        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR,
            Identifier.fromNamespaceAndPath(SnowClient.ID, "snow"), (graphics, delta) -> {
                if (!Modules.SNOW.enabled()) return;
                Gfx.HUD.begin(graphics);
                SNOW.render(Gfx.HUD, guiWidth(), guiHeight());
            });

        // HUD modules are drawn above everything else in the HUD.
        HudElementRegistry.attachElementAfter(VanillaHudElements.SUBTITLES,
            Identifier.fromNamespaceAndPath(SnowClient.ID, "hud"), (graphics, delta) -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.screen instanceof BaseScreen) return;      // the HUD editor draws them itself
                CpsTracker.poll();
                Gfx g = Gfx.HUD.begin(graphics);
                int sw = guiWidth(), sh = guiHeight();
                for (HudModule h : Modules.hud()) {
                    if (h.enabled()) h.render(g, sw, sh);
                }
            });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> Boost.onWorldChange());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> Boost.onWorldChange());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Config.save());
    }

    private static void tick(Minecraft mc) {
        if (!applied && mc.options != null) {
            applied = true;
            Boost.apply();
        }
        Config.tick();
        CpsTracker.poll();
        while (openMenu.consumeClick()) {
            if (mc.level != null && mc.screen == null) mc.setScreen(new BaseScreen(new MenuUi()));
        }
    }

    // ---- state readers ---------------------------------------------------------------------

    public static int guiWidth() { return Minecraft.getInstance().getWindow().getGuiScaledWidth(); }
    public static int guiHeight() { return Minecraft.getInstance().getWindow().getGuiScaledHeight(); }

    public static int fps() { return Minecraft.getInstance().getFps(); }

    /** Latency in ms, or -1 when unknown. */
    public static int ping() {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener c = mc.getConnection();
        if (c == null || mc.player == null) return -1;
        var info = c.getPlayerInfo(mc.player.getUUID());
        return info == null ? -1 : info.getLatency();
    }

    /** {x, y, z} of the local player, or null outside a world. */
    public static double[] position() {
        LocalPlayer p = Minecraft.getInstance().player;
        return p == null ? null : new double[] {p.getX(), p.getY(), p.getZ()};
    }

    public static boolean keyDown(int which) {
        var o = Minecraft.getInstance().options;
        if (o == null) return false;
        return switch (which) {
            case KEY_W -> o.keyUp.isDown();
            case KEY_A -> o.keyLeft.isDown();
            case KEY_S -> o.keyDown.isDown();
            case KEY_D -> o.keyRight.isDown();
            case KEY_SPACE -> o.keyJump.isDown();
            case KEY_LMB -> o.keyAttack.isDown();
            case KEY_RMB -> o.keyUse.isDown();
            default -> false;
        };
    }
}
