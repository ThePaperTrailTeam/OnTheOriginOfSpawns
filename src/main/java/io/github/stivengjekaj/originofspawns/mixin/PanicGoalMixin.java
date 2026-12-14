package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets the panic genes change how long a mob panics.
 */
@Mixin(PanicGoal.class)
public abstract class PanicGoalMixin {
	@Shadow
	@Final
	protected PathfinderMob mob;

	@Inject(method = "shouldPanic", at = @At("RETURN"), cancellable = true)
	private void originofspawns$panicTime(CallbackInfoReturnable<Boolean> info) {
		if (!mob.level().isClientSide()) {
			info.setReturnValue(GeneFarm.shouldPanic(mob, info.getReturnValueZ()));
		}
	}
}
