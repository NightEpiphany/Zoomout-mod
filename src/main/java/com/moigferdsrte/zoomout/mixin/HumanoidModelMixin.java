package com.moigferdsrte.zoomout.mixin;

import com.moigferdsrte.zoomout.client.ZoomoutClientZoomState;
import com.moigferdsrte.zoomout.client.ZoomoutPlayerRenderState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends HumanoidRenderState> extends EntityModel<T> {

    @Shadow
    @Final
    public ModelPart rightArm;

    @Shadow
    @Final
    public ModelPart leftArm;

    @Shadow
    @Final
    public ModelPart head;

    protected HumanoidModelMixin(ModelPart modelPart) {
        super(modelPart);
    }

    @Inject(method = "poseRightArm", at = @At("HEAD"), cancellable = true)
    public void poseRightArm(T state, CallbackInfo ci) {
        if (shouldPoseZoomingArm(state, HumanoidArm.RIGHT)) {
            poseRightZoomingArm();
            ci.cancel();
        }
    }

    @Inject(method = "poseLeftArm", at = @At("HEAD"), cancellable = true)
    public void poseLeftArm(T state, CallbackInfo ci) {
        if (shouldPoseZoomingArm(state, HumanoidArm.LEFT)) {
            poseLeftZoomingArm();
            ci.cancel();
        }
    }

    @Unique
    private boolean shouldPoseZoomingArm(T state, HumanoidArm arm) {
        if (!(state instanceof ZoomoutPlayerRenderState zoomoutState)) {
            return false;
        }

        return zoomoutState.zoomout$getPlayerId() != null
                && zoomoutState.zoomout$getMainArm() == arm
                && ZoomoutClientZoomState.isZooming(zoomoutState.zoomout$getPlayerId());
    }

    @Unique
    private void poseRightZoomingArm() {
        rightArm.xRot = -Mth.PI * 0.82f;
        rightArm.zRot = Mth.PI * 0.10265f;
    }

    @Unique
    private void poseLeftZoomingArm() {
        leftArm.xRot = -Mth.PI * 0.82f;
        leftArm.zRot = -Mth.PI * 0.10265f;
    }
}
