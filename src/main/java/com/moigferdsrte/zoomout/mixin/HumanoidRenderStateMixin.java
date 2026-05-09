package com.moigferdsrte.zoomout.mixin;

import java.util.UUID;

import com.moigferdsrte.zoomout.client.ZoomoutPlayerRenderState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(EnvType.CLIENT)
@Mixin(HumanoidRenderState.class)
public class HumanoidRenderStateMixin implements ZoomoutPlayerRenderState {
    @Unique
    private UUID zoomout$playerId;
    @Unique
    private HumanoidArm zoomout$mainArm = HumanoidArm.RIGHT;

    @Override
    public UUID zoomout$getPlayerId() {
        return zoomout$playerId;
    }

    @Override
    public void zoomout$setPlayerId(UUID playerId) {
        this.zoomout$playerId = playerId;
    }

    @Override
    public HumanoidArm zoomout$getMainArm() {
        return zoomout$mainArm;
    }

    @Override
    public void zoomout$setMainArm(HumanoidArm mainArm) {
        this.zoomout$mainArm = mainArm;
    }
}
