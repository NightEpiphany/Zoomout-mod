package com.moigferdsrte.zoomout.client;

import java.util.UUID;

import net.minecraft.world.entity.HumanoidArm;

public interface ZoomoutPlayerRenderState {
    UUID zoomout$getPlayerId();

    void zoomout$setPlayerId(UUID playerId);

    HumanoidArm zoomout$getMainArm();

    void zoomout$setMainArm(HumanoidArm mainArm);
}
