package com.moigferdsrte.zoomout.network;

import com.moigferdsrte.zoomout.Zoomout;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public record ServerboundZoomingStatePayload(boolean zooming) implements CustomPacketPayload {
    public static final Type<ServerboundZoomingStatePayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(Zoomout.MOD_ID, "set_zooming")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundZoomingStatePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL,
            ServerboundZoomingStatePayload::zooming,
            ServerboundZoomingStatePayload::new
    );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
