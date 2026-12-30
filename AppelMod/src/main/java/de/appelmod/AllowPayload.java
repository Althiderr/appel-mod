package de.appelmod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record AllowPayload(boolean allowed) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<AllowPayload> ID =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(AppelMod.MOD_ID, "allow"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AllowPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, AllowPayload::allowed, AllowPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
