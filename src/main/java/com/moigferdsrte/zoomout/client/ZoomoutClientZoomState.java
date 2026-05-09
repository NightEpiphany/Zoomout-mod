package com.moigferdsrte.zoomout.client;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.moigferdsrte.zoomout.network.ClientboundZoomingStatePayload;
import com.moigferdsrte.zoomout.network.ServerboundZoomingStatePayload;
import dev.isxander.zoomify.Zoomify;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

public final class ZoomoutClientZoomState {
    private static final Map<UUID, Boolean> REMOTE_ZOOMING_PLAYERS = new ConcurrentHashMap<>();
    private static boolean lastLocalZooming;

    private ZoomoutClientZoomState() {
    }

    public static void registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(ClientboundZoomingStatePayload.TYPE, (payload, context) -> {
            UUID playerId = parsePlayerId(payload.playerId());
            if (playerId == null) {
                return;
            }

            if (payload.zooming()) {
                REMOTE_ZOOMING_PLAYERS.put(playerId, true);
            } else {
                REMOTE_ZOOMING_PLAYERS.remove(playerId);
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            REMOTE_ZOOMING_PLAYERS.clear();
            lastLocalZooming = false;
        });

        ClientTickEvents.END_CLIENT_TICK.register(ZoomoutClientZoomState::syncLocalZoomingState);
    }

    public static boolean isZooming(UUID playerId) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null && client.player.getUUID().equals(playerId)) {
            return Zoomify.INSTANCE.getZooming();
        }

        return REMOTE_ZOOMING_PLAYERS.getOrDefault(playerId, false);
    }

    private static void syncLocalZoomingState(Minecraft client) {
        if (client.player == null || client.getConnection() == null) {
            return;
        }

        boolean zooming = Zoomify.INSTANCE.getZooming();
        if (zooming == lastLocalZooming) {
            return;
        }

        lastLocalZooming = zooming;
        // 服务端未安装本模组时仍保留本地第三人称动作，不发送未知 payload。
        if (ClientPlayNetworking.canSend(ServerboundZoomingStatePayload.TYPE)) {
            ClientPlayNetworking.send(new ServerboundZoomingStatePayload(zooming));
        }
    }

    private static UUID parsePlayerId(String playerId) {
        try {
            return UUID.fromString(playerId);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
