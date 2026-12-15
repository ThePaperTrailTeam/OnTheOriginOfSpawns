package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.FrogspawnBlock;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Gives each tadpole that hatches the parents of its frogspawn, adds the extra tadpoles of the nest, and forgets the
 * nest after the hatch.
 */
@Mixin(FrogspawnBlock.class)
public abstract class FrogspawnBlockMixin {
	@ModifyExpressionValue(method = "spawnTadpoles", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/util/RandomSource;nextInt(II)I"))
	private int originofspawns$extraTadpoles(int count, ServerLevel level, BlockPos pos, RandomSource random) {
		return count + GeneFarm.extraHatch(level, pos);
	}

	@WrapOperation(method = "spawnTadpoles", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean originofspawns$hatch(ServerLevel level, Entity baby, Operation<Boolean> original, ServerLevel ignored,
			BlockPos pos, RandomSource random) {
		GeneFarm.onHatch(level, pos, baby);
		boolean added = original.call(level, baby);
		GeneFarm.afterHatch(baby);
		return added;
	}

	@Inject(method = "spawnTadpoles", at = @At("TAIL"))
	private void originofspawns$forgetHatched(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo info) {
		GeneFarm.forgetNest(level, pos);
	}
}
