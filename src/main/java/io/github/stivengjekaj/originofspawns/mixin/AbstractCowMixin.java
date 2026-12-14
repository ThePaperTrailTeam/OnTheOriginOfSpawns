package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets the milk genes act when a player milks a cow or a mooshroom with a bucket.
 */
@Mixin(AbstractCow.class)
public abstract class AbstractCowMixin {
	/**
	 * A cow in its milk cooldown gives no milk.
	 */
	@Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
	private void originofspawns$milkCooldown(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> info) {
		AbstractCow cow = (AbstractCow) (Object) this;
		if (player.getItemInHand(hand).is(Items.BUCKET) && !cow.isBaby() && GeneFarm.milkBlocked(cow)) {
			info.setReturnValue(InteractionResult.PASS);
		}
	}

	@WrapOperation(method = "mobInteract", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/item/ItemUtils;createFilledResult(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"))
	private ItemStack originofspawns$milk(ItemStack empty, Player player, ItemStack filled, Operation<ItemStack> original) {
		return original.call(empty, player, GeneFarm.milk((AbstractCow) (Object) this, player, empty, filled));
	}
}
