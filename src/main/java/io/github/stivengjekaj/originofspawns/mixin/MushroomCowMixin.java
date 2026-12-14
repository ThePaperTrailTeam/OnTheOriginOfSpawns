package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets the milk genes act when a player fills a bowl at a mooshroom.
 */
@Mixin(MushroomCow.class)
public abstract class MushroomCowMixin {
	/**
	 * A mooshroom in its milk cooldown gives no stew.
	 */
	@Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
	private void originofspawns$stewCooldown(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> info) {
		MushroomCow cow = (MushroomCow) (Object) this;
		if (player.getItemInHand(hand).is(Items.BOWL) && !cow.isBaby() && GeneFarm.milkBlocked(cow)) {
			info.setReturnValue(InteractionResult.PASS);
		}
	}

	@WrapOperation(method = "mobInteract", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/item/ItemUtils;createFilledResult(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/item/ItemStack;"))
	private ItemStack originofspawns$stew(ItemStack empty, Player player, ItemStack filled, boolean limitCreative,
			Operation<ItemStack> original) {
		return original.call(empty, player, GeneFarm.milk((MushroomCow) (Object) this, player, empty, filled), limitCreative);
	}
}
