package com.moigferdsrte.zoomout.network;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class ZoomoutNetworking {
    private static final Map<UUID, Boolean> SERVER_ZOOMING_PLAYERS = new ConcurrentHashMap<>();

    private ZoomoutNetworking() {
    }

    public static void registerCommon() {
        PayloadTypeRegistry.serverboundPlay().register(ServerboundZoomingStatePayload.TYPE, ServerboundZoomingStatePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ClientboundZoomingStatePayload.TYPE, ClientboundZoomingStatePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ServerboundZoomingStatePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            UUID playerId = player.getUUID();
            boolean changed = SERVER_ZOOMING_PLAYERS.getOrDefault(playerId, false) != payload.zooming();

            if (payload.zooming()) {
                SERVER_ZOOMING_PLAYERS.put(playerId, true);
            } else {
                SERVER_ZOOMING_PLAYERS.remove(playerId);
            }

            if (changed) {
                broadcast(player, payload.zooming());
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, _, _) -> {
            if (!ServerPlayNetworking.canSend(handler.player, ClientboundZoomingStatePayload.TYPE)) {
                return;
            }

            for (Map.Entry<UUID, Boolean> entry : SERVER_ZOOMING_PLAYERS.entrySet()) {
                if (entry.getValue()) {
                    ServerPlayNetworking.send(handler.player, new ClientboundZoomingStatePayload(entry.getKey().toString(), true));
                }
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, _) -> {
            UUID playerId = handler.player.getUUID();
            if (SERVER_ZOOMING_PLAYERS.remove(playerId) != null) {
                broadcast(handler.player, false);
            }
        });
    }

    private static void broadcast(ServerPlayer player, boolean zooming) {
        ClientboundZoomingStatePayload payload = new ClientboundZoomingStatePayload(player.getUUID().toString(), zooming);
        for (ServerPlayer trackingPlayer : PlayerLookup.level(player.level())) {
            if (ServerPlayNetworking.canSend(trackingPlayer, ClientboundZoomingStatePayload.TYPE)) {
                ServerPlayNetworking.send(trackingPlayer, payload);
            }
        }
    }
}
