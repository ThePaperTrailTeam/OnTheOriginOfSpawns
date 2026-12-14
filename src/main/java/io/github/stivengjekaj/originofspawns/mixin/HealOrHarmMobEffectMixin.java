package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.player.PlayerPerks;

import net.minecraft.world.entity.LivingEntity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The potion healing effects of a player change the health that the instant health effect gives it.
 */
@Mixin(targets = "net.minecraft.world.effect.HealOrHarmMobEffect")
public abstract class HealOrHarmMobEffectMixin {
	@WrapOperation(method = {"applyEffectTick", "applyInstantaneousEffect"}, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;heal(F)V"))
	private void originofspawns$potionHealing(LivingEntity mob, float amount, Operation<Void> original) {
		original.call(mob, amount * (float) PlayerPerks.product(mob, GeneEffect.PotionHealing.class,
				effect -> ((GeneEffect.PotionHealing) effect).multiplier()));
	}
}
