package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.fossil.FossilItem;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Checks the lost state of each fossil in the payment slots at the moment of the trade, before the offers test it.
 */
@Mixin(MerchantContainer.class)
public abstract class MerchantContainerMixin {
	@Shadow
	@Final
	private Merchant merchant;

	@Inject(method = "updateSellItem", at = @At("HEAD"))
	private void originofspawns$checkLost(CallbackInfo info) {
		if (!(merchant instanceof Entity entity) || !(entity.level() instanceof ServerLevel level)) {
			return;
		}
		MerchantContainer container = (MerchantContainer) (Object) this;
		for (int slot = 0; slot < 2; slot++) {
			ItemStack stack = container.getItem(slot);
			if (stack.is(ModItems.FOSSIL)) {
				FossilItem.checkLost(level.getServer(), stack);
			}
		}
	}
}
