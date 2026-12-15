package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets the flee range genes change when a mob runs from the mobs and the players that it avoids.
 */
@Mixin(AvoidEntityGoal.class)
public abstract class AvoidEntityGoalMixin<T extends LivingEntity> {
	@Shadow
	@Final
	protected PathfinderMob mob;

	@Shadow
	@Final
	protected Class<T> avoidClass;

	@Shadow
	@Final
	protected float maxDist;

	@Shadow
	protected T toAvoid;

	@Inject(method = "canUse", at = @At("RETURN"), cancellable = true)
	private void originofspawns$fleeRange(CallbackInfoReturnable<Boolean> info) {
		if (info.getReturnValueZ() && toAvoid != null && !GeneBehaviors.flees(mob, avoidClass, maxDist, toAvoid)) {
			toAvoid = null;
			info.setReturnValue(false);
		}
	}
}
