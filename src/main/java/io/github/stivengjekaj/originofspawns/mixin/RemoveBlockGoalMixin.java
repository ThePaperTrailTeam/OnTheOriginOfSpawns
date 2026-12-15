package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.level.LevelReader;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Stops a mob from going to break a guarded nest, as a zombie goes to break turtle eggs.
 */
@Mixin(RemoveBlockGoal.class)
public abstract class RemoveBlockGoalMixin {
	@Shadow
	@Final
	private Mob removerMob;

	@Inject(method = "isValidTarget", at = @At("RETURN"), cancellable = true)
	private void originofspawns$guardNest(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> info) {
		if (info.getReturnValueZ() && level instanceof ServerLevel server && GeneFarm.nestGuarded(server, pos, removerMob)) {
			info.setReturnValue(false);
		}
	}
}
