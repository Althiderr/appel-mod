package de.althiderfps;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.item.ItemEntity;

public class AlthiderFps implements ClientModInitializer {
    /** Deko und Items weiter weg als 24 Blöcke werden nicht gezeichnet. Spieler, Mobs und Crystals immer. */
    private static final double FAR = 24.0 * 24.0;

    public static Config config = new Config();
    static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("althiderfps", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.althiderfps.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_F9, category));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.consumeClick()) {
                mc.setScreen(new MenuScreen());
            }
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("althiderfps", "hud"),
                (graphics, tickCounter) -> drawHud(graphics));
    }

    public static boolean hide(Entity e, double camX, double camY, double camZ) {
        return config.hideFarDecoration
                && (e instanceof ItemEntity || e instanceof ExperienceOrb || e instanceof ArmorStand
                        || e instanceof ItemFrame || e instanceof Painting)
                && e.distanceToSqr(camX, camY, camZ) > FAR;
    }

    private static void drawHud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !config.showFps && !config.showPing) {
            return;
        }
        String text = config.showFps ? mc.getFps() + " FPS" : "";
        if (config.showPing && mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) {
                text += (text.isEmpty() ? "" : "  ") + info.getLatency() + " ms";
            }
        }
        if (!text.isEmpty()) {
            g.fill(4, 4, 12 + mc.font.width(text), 18, 0xA0101218);
            g.drawString(mc.font, text, 8, 7, 0xFFF2F4FA, false);
        }
    }
}
