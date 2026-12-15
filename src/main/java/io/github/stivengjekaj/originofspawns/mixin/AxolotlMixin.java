package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.world.entity.animal.axolotl.Axolotl;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Lets the play dead genes of an axolotl change how often and how long it plays dead.
 */
@Mixin(Axolotl.class)
public abstract class AxolotlMixin {
	@ModifyExpressionValue(method = "hurtServer", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 0))
	private int originofspawns$playDeadRate(int roll) {
		return GeneBehaviors.playDeadRoll((Axolotl) (Object) this, roll);
	}

	@ModifyConstant(method = "hurtServer", constant = @Constant(intValue = 200))
	private int originofspawns$playDeadTime(int ticks) {
		return GeneBehaviors.playDeadTicks((Axolotl) (Object) this, ticks);
	}
}
