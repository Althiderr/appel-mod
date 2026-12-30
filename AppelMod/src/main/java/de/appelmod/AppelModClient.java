package de.appelmod;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class AppelModClient implements ClientModInitializer {
    public static Config config;
    /**
     * Freigabe ohne Mod auf dem Server: Ein Admin gibt einmal "/team add appelmod" ein.
     * Teams schickt Minecraft von selbst an alle Spieler, und nur Admins können sie anlegen.
     */
    private static final String ALLOW_TEAM = "appelmod";
    /** True, wenn der Server (oder die eigene Welt) selbst AppelMod hat. */
    private static volatile boolean allowed = false;

    static KeyMapping guiKey;
    static KeyMapping anchorKey;
    static KeyMapping crystalKey;

    private final AnchorMacro anchor = new AnchorMacro();
    private final CrystalMacro crystal = new CrystalMacro();

    public static boolean isAllowed() {
        Minecraft mc = Minecraft.getInstance();
        return allowed || mc.level != null && mc.level.getScoreboard().getPlayerTeam(ALLOW_TEAM) != null;
    }

    /** Freigabe vom Server und Hauptschalter im Menü. */
    public static boolean isActive() {
        return isAllowed() && config.enabled;
    }

    @Override
    public void onInitializeClient() {
        config = Config.load();

        ClientPlayNetworking.registerGlobalReceiver(AllowPayload.ID,
                (payload, context) -> allowed = payload.allowed());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> allowed = false);

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(AppelMod.MOD_ID, "main"));
        guiKey = key("gui", InputConstants.KEY_RSHIFT, category);
        anchorKey = key("anchor", InputConstants.KEY_G, category);
        crystalKey = key("crystal", InputConstants.KEY_H, category);

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (isActive() && config.invTotem && screen instanceof InventoryScreen) {
                InvTotem.refill(client);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null || !client.player.isAlive()) {
                anchor.reset();
                crystal.reset();
                return;
            }
            while (guiKey.consumeClick()) {
                client.setScreen(new SettingsScreen());
            }
            boolean anchorPressed = pressed(anchorKey);
            boolean crystalPressed = pressed(crystalKey);

            if (!isAllowed()) {
                anchor.reset();
                crystal.reset();
                if (anchorPressed || crystalPressed) {
                    message(client, "Gesperrt: Ein Admin muss erst /team add appelmod eingeben.");
                }
                return;
            }
            if (client.screen != null || !config.enabled) {
                anchor.stop(client);
                crystal.stop(client);
                return;
            }
            boolean idle = !anchor.isRunning() && !crystal.isRunning();
            if (idle && anchorPressed && config.anchorMacro) {
                anchor.start(client);
            } else if (idle && crystalPressed && config.crystalMacro) {
                crystal.start(client);
            }
            anchor.tick(client);
            crystal.tick(client);
        });
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.appelmod." + name, InputConstants.Type.KEYSYM, code, category));
    }

    private static boolean pressed(KeyMapping key) {
        boolean result = false;
        while (key.consumeClick()) {
            result = true;
        }
        return result;
    }

    static void message(Minecraft mc, String text) {
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal(text), true);
        }
    }
}
