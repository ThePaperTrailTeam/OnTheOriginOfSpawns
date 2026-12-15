package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the berry genes of a fox act when it eats from a sweet berry bush.
 */
@Mixin(Fox.FoxEatBerriesGoal.class)
public abstract class FoxEatBerriesGoalMixin extends MoveToBlockGoal {
	private FoxEatBerriesGoalMixin(PathfinderMob mob, double speedModifier, int searchRange) {
		super(mob, speedModifier, searchRange);
	}

	@Inject(method = "pickSweetBerries", at = @At("TAIL"))
	private void originofspawns$berryGenes(BlockState state, CallbackInfo info) {
		GeneFarm.onBerriesPicked(mob, blockPos);
	}
}
