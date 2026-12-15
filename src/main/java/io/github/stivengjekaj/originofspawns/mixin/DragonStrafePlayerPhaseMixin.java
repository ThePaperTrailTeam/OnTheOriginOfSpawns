package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneBoss;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonStrafePlayerPhase;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The strafe genes of the ender dragon make it shoot more fireballs in each strafe, with a small spread.
 */
@Mixin(DragonStrafePlayerPhase.class)
public abstract class DragonStrafePlayerPhaseMixin extends AbstractDragonPhaseInstance {
	protected DragonStrafePlayerPhaseMixin(EnderDragon dragon) {
		super(dragon);
	}

	@WrapOperation(method = "doServerTick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean originofspawns$volley(ServerLevel level, Entity entity, Operation<Boolean> original) {
		boolean added = original.call(level, entity);
		int extra = GeneBoss.strafeFireballs(dragon) - 1;
		if (entity instanceof DragonFireball fireball && extra > 0) {
			Vec3 direction = fireball.getDeltaMovement().normalize();
			for (int i = 0; i < extra; i++) {
				Vec3 spread = direction.add(dragon.getRandom().triangle(0.0, 0.2), dragon.getRandom().triangle(0.0, 0.1),
						dragon.getRandom().triangle(0.0, 0.2)).normalize();
				DragonFireball more = new DragonFireball(level, dragon, spread);
				more.snapTo(fireball.getX(), fireball.getY(), fireball.getZ(), 0.0F, 0.0F);
				original.call(level, more);
			}
		}
		return added;
	}
}
