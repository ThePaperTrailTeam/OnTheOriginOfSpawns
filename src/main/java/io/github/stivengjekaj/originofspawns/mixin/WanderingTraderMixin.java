package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneTrader;
import io.github.stivengjekaj.originofspawns.evolution.Social;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.TradeSets;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the genes of a wandering trader change its trades and its stay, and counts a full stay in a protected village
 * for social selection.
 */
@Mixin(WanderingTrader.class)
public abstract class WanderingTraderMixin {
	@Unique
	private int originofspawns$offersBefore;

	@Inject(method = "updateTrades", at = @At("HEAD"))
	private void originofspawns$countOffers(ServerLevel level, CallbackInfo info) {
		originofspawns$offersBefore = ((WanderingTrader) (Object) this).getOffers().size();
	}

	@Inject(method = "updateTrades", at = @At("TAIL"))
	private void originofspawns$geneOffers(ServerLevel level, CallbackInfo info) {
		WanderingTrader trader = (WanderingTrader) (Object) this;
		AbstractVillagerInvoker invoker = (AbstractVillagerInvoker) trader;
		GeneTrader.onNewOffers(trader, level, originofspawns$offersBefore, () -> {
			MerchantOffers extra = new MerchantOffers();
			invoker.originofspawns$addOffersFromTradeSet(level, extra, TradeSets.WANDERING_TRADER_COMMON);
			return extra;
		}, () -> {
			MerchantOffers extra = new MerchantOffers();
			invoker.originofspawns$addOffersFromTradeSet(level, extra, TradeSets.WANDERING_TRADER_BUYING);
			return extra;
		});
	}

	@Inject(method = "aiStep", at = @At("TAIL"))
	private void originofspawns$shortenStay(CallbackInfo info) {
		WanderingTrader trader = (WanderingTrader) (Object) this;
		if (!trader.level().isClientSide()) {
			GeneTrader.shortenStay(trader);
		}
	}

	@Inject(method = "maybeDespawn", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/npc/wanderingtrader/WanderingTrader;discard()V"))
	private void originofspawns$fullStay(CallbackInfo info) {
		Social.onTraderLeave((WanderingTrader) (Object) this);
	}
}
