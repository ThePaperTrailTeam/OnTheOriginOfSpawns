package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.player.PlayerPerks;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps the item that an entity eats while its consume effects act. The effects of a player use it.
 */
@Mixin(Consumable.class)
public abstract class ConsumableMixin {
	@Inject(method = "onConsume", at = @At("HEAD"))
	private void originofspawns$startEating(Level level, LivingEntity user, ItemStack stack,
			CallbackInfoReturnable<ItemStack> info) {
		PlayerPerks.EATING.set(stack.copy());
	}

	@Inject(method = "onConsume", at = @At("RETURN"))
	private void originofspawns$endEating(Level level, LivingEntity user, ItemStack stack,
			CallbackInfoReturnable<ItemStack> info) {
		PlayerPerks.EATING.remove();
	}
}
