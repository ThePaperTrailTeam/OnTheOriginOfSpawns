package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.player.PlayerPerks;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The food value and the raw meat effects change the food that a player gets.
 */
@Mixin(FoodProperties.class)
public abstract class FoodPropertiesMixin {
	@WrapOperation(method = "onConsume", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/food/FoodData;eat(Lnet/minecraft/world/food/FoodProperties;)V"))
	private void originofspawns$food(FoodData data, FoodProperties food, Operation<Void> original,
			@Local(argsOnly = true) LivingEntity user, @Local(argsOnly = true) ItemStack stack) {
		original.call(data, user instanceof Player player ? PlayerPerks.food(player, stack, food) : food);
	}
}
