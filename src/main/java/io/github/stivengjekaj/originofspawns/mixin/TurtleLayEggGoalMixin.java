package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Records the parents of the eggs that a turtle lays, and lets its nest genes change the nest.
 */
@Mixin(targets = "net.minecraft.world.entity.animal.turtle.Turtle$TurtleLayEggGoal")
public abstract class TurtleLayEggGoalMixin {
	@Shadow
	@Final
	private Turtle turtle;

	@WrapOperation(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
	private boolean originofspawns$layEggs(Level level, BlockPos pos, BlockState state, Operation<Boolean> original) {
		boolean placed = original.call(level, pos, state);
		if (placed) {
			GeneFarm.onEggsLaid(turtle, pos);
		}
		return placed;
	}

	@org.spongepowered.asm.mixin.injection.ModifyConstant(method = "tick",
			constant = @org.spongepowered.asm.mixin.injection.Constant(intValue = 200))
	private int originofspawns$nestTime(int ticks) {
		return GeneFarm.nestTicks(turtle, ticks);
	}
}
