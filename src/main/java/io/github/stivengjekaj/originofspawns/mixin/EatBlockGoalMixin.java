package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets the graze genes change how often a mob eats grass, and the grass around the block that it eats.
 */
@Mixin(EatBlockGoal.class)
public abstract class EatBlockGoalMixin {
	@Shadow
	@Final
	private Mob mob;

	@WrapOperation(method = "canUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
	private int originofspawns$grazeRate(RandomSource random, int bound, Operation<Integer> original) {
		return original.call(random, GeneFarm.grazeBound(mob, bound));
	}

	@WrapOperation(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
	private boolean originofspawns$strip(Level level, BlockPos pos, BlockState state, int flags, Operation<Boolean> original) {
		boolean set = original.call(level, pos, state, flags);
		GeneFarm.stripGrass(mob, level, pos);
		return set;
	}
}
