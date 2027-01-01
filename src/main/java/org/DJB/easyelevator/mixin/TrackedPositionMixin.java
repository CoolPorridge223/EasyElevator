package org.DJB.easyelevator.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.DJB.easyelevator.entity.AbstractCabinEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 首帧到达后，轿厢与乘客由 CabinMotion 一起推进。 */
@Mixin(Entity.class)
public abstract class TrackedPositionMixin {
    @Inject(method = "updateTrackedPositionAndAngles(Lnet/minecraft/util/math/Vec3d;FF)V",
            at = @At("HEAD"), cancellable = true)
    private void easyelevator$keepFrame(Vec3d pos, float yaw, float pitch, CallbackInfo ci) {
        if ((Object) this instanceof AbstractCabinEntity cabin && cabin.getWorld().isClient()
                && cabin.clientMotionControlled()) ci.cancel();
    }
}
