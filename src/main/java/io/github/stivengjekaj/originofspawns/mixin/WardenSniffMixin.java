package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import io.github.stivengjekaj.originofspawns.evolution.GeneBoss;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.warden.TryToSniff;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The sniff genes of a warden make the time between two sniffs shorter.
 */
@Mixin(TryToSniff.class)
public abstract class WardenSniffMixin {
	@ModifyExpressionValue(method = "lambda$create$2", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/util/valueproviders/IntProvider;sample(Lnet/minecraft/util/RandomSource;)I"))
	private static int originofspawns$sniffCooldown(int vanilla, @Local(argsOnly = true) LivingEntity body) {
		return GeneBoss.sniffCooldown(body, vanilla);
	}
}
