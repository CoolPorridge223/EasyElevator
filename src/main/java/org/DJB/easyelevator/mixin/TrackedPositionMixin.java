package org.DJB.easyelevator.mixin;

import net.minecraft.world.entity.Entity;
import java.util.Optional;
import net.minecraft.world.phys.Vec3;
import org.DJB.easyelevator.entity.AbstractCabinEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 仅在首帧之后阻止原版的量化位置覆盖双精度地板高度，保留无坐标的旋转更新。 */
@Mixin(Entity.class)
public abstract class TrackedPositionMixin {
    @Inject(method = "moveOrInterpolateTo(Ljava/util/Optional;Ljava/util/Optional;Ljava/util/Optional;)V",
            at = @At("HEAD"), cancellable = true)
    private void easyelevator$keepMotionFrame(Optional<Vec3> path, Optional<Float> yaw, Optional<Float> pitch,
                                             CallbackInfo ci) {
        if (path.isPresent() && (Object) this instanceof AbstractCabinEntity cabin
                && cabin.level().isClientSide() && cabin.clientMotionControlled()) ci.cancel();
    }
}
