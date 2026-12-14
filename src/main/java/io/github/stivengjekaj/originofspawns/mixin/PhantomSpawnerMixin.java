package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import io.github.stivengjekaj.originofspawns.evolution.Extinction;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.minecraft.world.level.material.FluidState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stops the phantoms of a player that does not sleep where the phantom is extinct. The phantom spawner has its own
 * spawn code, so the vanilla spawn rules do not reach it.
 */
@Mixin(PhantomSpawner.class)
public abstract class PhantomSpawnerMixin {
	@WrapOperation(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/NaturalSpawner;isValidEmptySpawnBlock(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/world/entity/EntityType;)Z"))
	private boolean originofspawns$extinct(BlockGetter getter, BlockPos pos, BlockState state, FluidState fluid,
			EntityType<?> type, Operation<Boolean> original, @Local(argsOnly = true) ServerLevel level) {
		return !Extinction.blocksSpawn(level, type, EntitySpawnReason.NATURAL, pos)
				&& original.call(getter, pos, state, fluid, type);
	}
}
