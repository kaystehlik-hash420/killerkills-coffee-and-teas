package com.killerkill.coffeeteas.network;

import com.killerkill.coffeeteas.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ModMarkerPayload() implements CustomPacketPayload {
    public static final Type<ModMarkerPayload> TYPE = new Type<>(Constants.id("present"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ModMarkerPayload> CODEC = StreamCodec.unit(new ModMarkerPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
