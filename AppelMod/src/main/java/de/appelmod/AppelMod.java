package de.appelmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;

/** Läuft auf Server und Client. Der Server schickt beim Beitreten die Freigabe. */
public class AppelMod implements ModInitializer {
    public static final String MOD_ID = "appelmod";

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(AllowPayload.ID, AllowPayload.CODEC);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayNetworking.send(handler.player, new AllowPayload(true));
            if (server.isDedicatedServer()) {
                handler.player.sendSystemMessage(Component.literal(
                        "[AppelMod] Auf diesem Server sind PvP-Makros erlaubt und aktiv."));
            }
        });
    }
}
