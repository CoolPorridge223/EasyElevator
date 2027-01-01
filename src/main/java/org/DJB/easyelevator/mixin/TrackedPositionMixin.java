package org.DJB.easyelevator.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PositionPath;
import org.DJB.easyelevator.entity.AbstractCabinEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.3 的普通实体使用 NO_OP 插值器，收到追踪包后会直接 setPos，根本不经过
 * lerpPositionAndRotationStep。收到首个双精度样本后，只允许 CabinMotion 同步推进地板与人。
 */
@Mixin(Entity.class)
public abstract class TrackedPositionMixin {
    @Inject(method = "moveOrInterpolateTo(Lnet/minecraft/world/entity/PositionPath;FFZ)V",
            at = @At("HEAD"), cancellable = true)
    private void easyelevator$keepMotionFrame(PositionPath path, float yaw, float pitch, boolean rotate,
                                             CallbackInfo ci) {
        if (path != null && (Object) this instanceof AbstractCabinEntity cabin
                && cabin.level().isClientSide() && cabin.clientMotionControlled()) ci.cancel();
    }
}
