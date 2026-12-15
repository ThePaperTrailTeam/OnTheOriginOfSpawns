package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Gives each turtle that hatches the parents of its nest, and forgets the nest when its eggs are gone.
 */
@Mixin(TurtleEggBlock.class)
public abstract class TurtleEggBlockMixin {
	@WrapOperation(method = "randomTick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean originofspawns$hatch(ServerLevel level, Entity baby, Operation<Boolean> original, BlockState state,
			ServerLevel ignored, BlockPos pos, RandomSource random) {
		GeneFarm.onHatch(level, pos, baby);
		return original.call(level, baby);
	}

	@Inject(method = "randomTick", at = @At("TAIL"))
	private void originofspawns$forgetHatched(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
			CallbackInfo info) {
		GeneFarm.forgetNest(level, pos);
	}

	@Inject(method = "decreaseEggs", at = @At("TAIL"))
	private void originofspawns$forgetBroken(net.minecraft.world.level.Level level, BlockPos pos, BlockState state,
			CallbackInfo info) {
		if (level instanceof ServerLevel server) {
			GeneFarm.forgetNest(server, pos);
		}
	}
}
