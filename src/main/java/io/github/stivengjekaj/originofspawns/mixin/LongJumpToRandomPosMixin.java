package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import io.github.stivengjekaj.originofspawns.evolution.GeneGoats;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.LongJumpToRandomPos;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A goat with a higher jump also looks for the place of its long jump farther away. The vanilla long jump already
 * uses the jump strength of the goat for its speed.
 */
@Mixin(LongJumpToRandomPos.class)
public abstract class LongJumpToRandomPosMixin<E extends Mob> {
	@ModifyExpressionValue(method = "start(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Mob;J)V",
			at = {
					@At(value = "FIELD", target = "Lnet/minecraft/world/entity/ai/behavior/LongJumpToRandomPos;maxLongJumpHeight:I"),
					@At(value = "FIELD", target = "Lnet/minecraft/world/entity/ai/behavior/LongJumpToRandomPos;maxLongJumpWidth:I")
			})
	private int originofspawns$jumpReach(int blocks, @Local(argsOnly = true) Mob body) {
		return GeneGoats.jumpReach(body, blocks);
	}
}
