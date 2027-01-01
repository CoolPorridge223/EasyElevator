package org.DJB.easyelevator.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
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
    @Inject(method = "collide(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;", at = @At("RETURN"), cancellable = true)
    private void easyelevator$clipDescent(Vec3 requested, CallbackInfoReturnable<Vec3> cir) {
        if (!((Object) this instanceof Player player)) return;
        Vec3 result = cir.getReturnValue();
        if (result.y >= 0 || player.isSpectator() || player.isPassenger()) return;

        double dy = result.y;
        for (var cabin : player.level().getEntitiesOfClass(AbstractCabinEntity.class,
                player.getBoundingBox().expandTowards(0, dy, 0), c -> !c.isRemoved())) {
            dy = cabin.clipDescent(player, dy);
        }
        if (dy != result.y) cir.setReturnValue(new Vec3(result.x, dy, result.z));
    }
}
