package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneAnger;

import net.minecraft.world.entity.Mob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets the fight back gene change the call of a hurt panda. In vanilla, only the aggressive pandas answer the call.
 */
@Mixin(targets = "net.minecraft.world.entity.animal.panda.Panda$PandaHurtByTargetGoal")
public abstract class PandaHurtByTargetGoalMixin {
	/**
	 * A panda with a fight back gene answers the call. A panda with a fight back gene also calls each panda near it,
	 * with any personality.
	 */
	@WrapOperation(method = "alertOther", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Mob;isAggressive()Z"))
	private boolean originofspawns$answersCall(Mob other, Operation<Boolean> original) {
		return original.call(other) || GeneAnger.fightsBack(other)
				|| GeneAnger.fightsBack(((TargetGoalAccessor) this).originofspawns$mob());
	}
}
