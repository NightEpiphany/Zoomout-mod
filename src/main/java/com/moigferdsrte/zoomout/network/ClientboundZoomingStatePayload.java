package com.moigferdsrte.zoomout.network;

import com.moigferdsrte.zoomout.Zoomout;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public record ClientboundZoomingStatePayload(String playerId, boolean zooming) implements CustomPacketPayload {
    public static final Type<ClientboundZoomingStatePayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(Zoomout.MOD_ID, "zooming_state")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundZoomingStatePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            ClientboundZoomingStatePayload::playerId,
            ByteBufCodecs.BOOL,
            ClientboundZoomingStatePayload::zooming,
            ClientboundZoomingStatePayload::new
    );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
