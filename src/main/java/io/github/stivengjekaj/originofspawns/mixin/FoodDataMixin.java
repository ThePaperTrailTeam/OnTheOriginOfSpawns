package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.player.PlayerPerks;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * The natural healing and the saturation effects of a player.
 */
@Mixin(FoodData.class)
public abstract class FoodDataMixin {
	/**
	 * A saturation rate under 1 gives each loss of saturation a chance not to occur.
	 */
	@WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F"))
	private float originofspawns$saturationRate(float lowered, float zero, Operation<Float> original,
			@Local(argsOnly = true) ServerPlayer player) {
		double rate = PlayerPerks.product(player, GeneEffect.SaturationRate.class,
				effect -> ((GeneEffect.SaturationRate) effect).multiplier());
		if (rate < 1.0 && player.getRandom().nextDouble() >= rate) {
			return lowered + 1.0F;
		}
		return original.call(lowered, zero);
	}

	@ModifyConstant(method = "tick", constant = @Constant(intValue = 10))
	private int originofspawns$fastHealInterval(int interval, @Local(argsOnly = true) ServerPlayer player) {
		return Math.max(1, (int) Math.round(interval / healSpeed(player)));
	}

	@ModifyConstant(method = "tick", constant = @Constant(intValue = 80, ordinal = 0))
	private int originofspawns$healInterval(int interval, @Local(argsOnly = true) ServerPlayer player) {
		return Math.max(1, (int) Math.round(interval / healSpeed(player)));
	}

	@ModifyArg(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/food/FoodData;addExhaustion(F)V"))
	private float originofspawns$healHunger(float amount, @Local(argsOnly = true) ServerPlayer player) {
		return (float) (amount * PlayerPerks.product(player, GeneEffect.NaturalHealing.class,
				effect -> ((GeneEffect.NaturalHealing) effect).hunger()));
	}

	private static double healSpeed(ServerPlayer player) {
		return PlayerPerks.product(player, GeneEffect.NaturalHealing.class,
				effect -> ((GeneEffect.NaturalHealing) effect).speed());
	}
}
