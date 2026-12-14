package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.player.PlayerPerks;

import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The trade penalty effects of a player raise the prices of the trades of a villager.
 */
@Mixin(Villager.class)
public abstract class VillagerMixin {
	@Inject(method = "updateSpecialPrices", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/npc/villager/Villager;getTradingPlayer()Lnet/minecraft/world/entity/player/Player;"))
	private void originofspawns$tradePenalty(Player player, CallbackInfo info) {
		double multiplier = PlayerPerks.product(player, GeneEffect.TradePenalty.class,
				effect -> ((GeneEffect.TradePenalty) effect).multiplier());
		if (multiplier <= 1.0) {
			return;
		}
		for (MerchantOffer offer : ((Villager) (Object) this).getOffers()) {
			offer.addToSpecialPriceDiff((int) Math.ceil(offer.getBaseCostA().getCount() * (multiplier - 1.0)));
		}
	}
}
