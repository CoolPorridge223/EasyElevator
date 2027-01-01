package org.DJB.easyelevator.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.DJB.easyelevator.entity.AbstractCabinEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 仅当碰撞计算仍允许玩家下落时，复核当前脚印内的轿厢支撑面。
 * 原版或优化模组已拦住的位移保持原样，不干预水平行走、跳跃或其它实体。
 */
@Mixin(Entity.class)
public abstract class PlayerDescentMixin {
    @Inject(method = "adjustMovementForCollisions(Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/Vec3d;", at = @At("RETURN"), cancellable = true)
    private void easyelevator$clipDescent(Vec3d requested, CallbackInfoReturnable<Vec3d> cir) {
        if (!((Object) this instanceof PlayerEntity player)) return;
        Vec3d result = cir.getReturnValue();
        if (result.y >= 0 || player.isSpectator() || player.hasVehicle()) return;

        double dy = result.y;
        for (var cabin : player.getEntityWorld().getEntitiesByClass(AbstractCabinEntity.class,
                player.getBoundingBox().stretch(0, dy, 0), c -> !c.isRemoved())) {
            dy = cabin.clipDescent(player, dy);
        }
        if (dy != result.y) cir.setReturnValue(new Vec3d(result.x, dy, result.z));
    }
}
