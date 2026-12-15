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
 * Gives each turtle that hatches the parents of its nest, forgets the nest when its eggs are gone, and lets the nest
 * genes guard the eggs and change their hatch time.
 */
@Mixin(TurtleEggBlock.class)
public abstract class TurtleEggBlockMixin {
	@WrapOperation(method = "randomTick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean originofspawns$hatch(ServerLevel level, Entity baby, Operation<Boolean> original, BlockState state,
			ServerLevel ignored, BlockPos pos, RandomSource random) {
		GeneFarm.onHatch(level, pos, baby);
		boolean added = original.call(level, baby);
		GeneFarm.afterHatch(baby);
		return added;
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

	@org.spongepowered.asm.mixin.injection.Inject(method = "canDestroyEgg", at = @At("RETURN"), cancellable = true)
	private void originofspawns$guardNest(ServerLevel level, BlockPos pos, Entity entity,
			org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> info) {
		if (info.getReturnValueZ() && GeneFarm.nestGuarded(level, pos, entity)) {
			info.setReturnValue(false);
		}
	}

	@WrapOperation(method = "randomTick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/TurtleEggBlock;shouldUpdateHatchLevel(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z"))
	private boolean originofspawns$hatchRate(TurtleEggBlock block, net.minecraft.world.level.Level level, BlockPos pos,
			Operation<Boolean> original) {
		if (original.call(block, level, pos)) {
			return true;
		}
		// A hatch rate of 2 gives a second roll each time.
		float rate = level instanceof ServerLevel server ? GeneFarm.hatchRate(server, pos) : 1.0F;
		for (float extra = rate - 1.0F; extra > 0.0F; extra -= 1.0F) {
			if (level.getRandom().nextFloat() < extra && original.call(block, level, pos)) {
				return true;
			}
		}
		return false;
	}
}
