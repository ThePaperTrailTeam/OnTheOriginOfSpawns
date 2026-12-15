package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.world.entity.animal.axolotl.Axolotl;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Lets the play dead genes of an axolotl change how often and how long it plays dead, the support genes change what it
 * gives to a player, and the dry rate genes change how fast it dries out.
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

	@com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method = "applySupportingEffects", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/player/Player;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean originofspawns$supportRegen(net.minecraft.world.entity.player.Player player,
			net.minecraft.world.effect.MobEffectInstance effect, net.minecraft.world.entity.Entity source,
			com.llamalad7.mixinextras.injector.wrapoperation.Operation<Boolean> original) {
		boolean added = original.call(player, GeneBehaviors.supportRegen((Axolotl) (Object) this, effect), source);
		GeneBehaviors.supportEffects((Axolotl) (Object) this, player);
		return added;
	}

	@org.spongepowered.asm.mixin.injection.ModifyArg(method = "handleAirSupply", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/axolotl/Axolotl;setAirSupply(I)V", ordinal = 0))
	private int originofspawns$dryRate(int air) {
		return GeneBehaviors.dryAir((Axolotl) (Object) this, air);
	}
}
