package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Applies the throw rate, the throw range, and the keep distance genes to the ranged attack of a mob, for example the
 * trident of the drowned and the spit of the llama.
 */
@Mixin(RangedAttackGoal.class)
public abstract class RangedAttackGoalMixin {
	@Shadow
	@Final
	private Mob mob;

	@Shadow
	private LivingEntity target;

	@Shadow
	@Final
	private double speedModifier;

	@ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;floor(F)I"))
	private int originofspawns$throwRateAfterAttack(int ticks) {
		return GeneBehaviors.scaleThrowInterval(mob, ticks);
	}

	@ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;floor(D)I"))
	private int originofspawns$throwRateAtStart(int ticks) {
		return GeneBehaviors.scaleThrowInterval(mob, ticks);
	}

	@ModifyExpressionValue(method = "tick", at = @At(value = "FIELD",
			target = "Lnet/minecraft/world/entity/ai/goal/RangedAttackGoal;attackRadiusSqr:F"))
	private float originofspawns$throwRangeSquared(float radiusSquared) {
		float multiplier = GeneBehaviors.throwRangeMultiplier(mob, target);
		return radiusSquared * multiplier * multiplier;
	}

	@ModifyExpressionValue(method = "tick", at = @At(value = "FIELD",
			target = "Lnet/minecraft/world/entity/ai/goal/RangedAttackGoal;attackRadius:F"))
	private float originofspawns$throwRange(float radius) {
		return radius * GeneBehaviors.throwRangeMultiplier(mob, target);
	}

	@WrapOperation(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;stop()V"))
	private void originofspawns$keepDistanceWhenStill(PathNavigation navigation, Operation<Void> original) {
		if (!originofspawns$walkBack()) {
			original.call(navigation);
		}
	}

	@WrapOperation(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;moveTo(Lnet/minecraft/world/entity/Entity;D)Z"))
	private boolean originofspawns$keepDistanceWhenNear(PathNavigation navigation, Entity entity, double speed,
			Operation<Boolean> original) {
		return originofspawns$walkBack() || original.call(navigation, entity, speed);
	}

	/**
	 * Makes a mob with a keep distance gene walk away from its target when the target is too near. The mob still
	 * looks at the target and attacks it.
	 *
	 * @return true if the mob walks back, so the vanilla goal must not move it
	 */
	@Unique
	private boolean originofspawns$walkBack() {
		if (target == null || !(mob instanceof PathfinderMob pathfinder) || !GeneBehaviors.keepsDistance(mob)) {
			return false;
		}
		if (!mob.getNavigation().isDone()) {
			return true;
		}
		// The mob first tries to walk straight away from the target, and then to a random place away from it.
		Vec3 back = new Vec3(mob.getX() - target.getX(), 0.0, mob.getZ() - target.getZ()).normalize();
		for (int blocks = 6; blocks >= 2; blocks -= 2) {
			Vec3 point = mob.position().add(back.scale(blocks));
			if (mob.getNavigation().moveTo(point.x, point.y, point.z, speedModifier)) {
				return true;
			}
		}
		Vec3 away = DefaultRandomPos.getPosAway(pathfinder, 8, 4, target.position());
		if (away != null) {
			mob.getNavigation().moveTo(away.x, away.y, away.z, speedModifier);
		}
		return true;
	}
}
