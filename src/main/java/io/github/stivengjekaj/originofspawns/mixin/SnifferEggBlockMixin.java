package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SnifferEggBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Gives a snifflet the parents of its egg, lets the hatch rate of the nest change the hatch time, and forgets the nest
 * after the hatch.
 */
@Mixin(SnifferEggBlock.class)
public abstract class SnifferEggBlockMixin {
	@WrapOperation(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean originofspawns$hatch(ServerLevel level, Entity baby, Operation<Boolean> original, BlockState state,
			ServerLevel ignored, BlockPos pos, RandomSource random) {
		GeneFarm.onHatch(level, pos, baby);
		return original.call(level, baby);
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void originofspawns$forgetHatched(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
			CallbackInfo info) {
		GeneFarm.forgetNest(level, pos);
	}

	@WrapOperation(method = "onPlace", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"))
	private void originofspawns$hatchRate(Level level, BlockPos pos, net.minecraft.world.level.block.Block block, int delay,
			Operation<Void> original) {
		original.call(level, pos, block, level instanceof ServerLevel server ? GeneFarm.hatchStageDelay(server, pos, delay) : delay);
	}
}
