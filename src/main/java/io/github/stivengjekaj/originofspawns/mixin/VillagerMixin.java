package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneVillager;
import io.github.stivengjekaj.originofspawns.evolution.LivingEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerPerks;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The trade penalty effects of a player raise the prices of the trades of a villager.
 * A villager finds its family again when its profession changes and when it grows up, because the profession gives
 * points to a family.
 */
@Mixin(Villager.class)
public abstract class VillagerMixin {
	@Unique
	private boolean originofspawns$professionChanged;

	@Inject(method = "setVillagerData", at = @At("HEAD"), cancellable = true)
	private void originofspawns$checkProfession(VillagerData data, CallbackInfo info) {
		Villager villager = (Villager) (Object) this;
		if (GeneVillager.keepsProfession(villager, data)) {
			info.cancel();
			return;
		}
		originofspawns$professionChanged = !villager.getVillagerData().profession().equals(data.profession());
	}

	@Inject(method = "setVillagerData", at = @At("TAIL"))
	private void originofspawns$professionFamily(VillagerData data, CallbackInfo info) {
		if (originofspawns$professionChanged) {
			originofspawns$professionChanged = false;
			originofspawns$findFamilyAgain();
		}
	}

	@Inject(method = "ageBoundaryReached", at = @At("TAIL"))
	private void originofspawns$adultFamily(CallbackInfo info) {
		originofspawns$findFamilyAgain();
	}

	@Unique
	private void originofspawns$findFamilyAgain() {
		Villager villager = (Villager) (Object) this;
		if (villager.level() instanceof ServerLevel level) {
			LivingEvolution.findFamilyAgain(villager, level);
		}
	}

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

	@Inject(method = "updateSpecialPrices", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/npc/villager/Villager;getTradingPlayer()Lnet/minecraft/world/entity/player/Player;"))
	private void originofspawns$genePrices(Player player, CallbackInfo info) {
		GeneVillager.onSpecialPrices((Villager) (Object) this, player);
	}

	@Inject(method = "mobInteract", at = @At("HEAD"))
	private void originofspawns$strangeTales(Player player, InteractionHand hand,
			CallbackInfoReturnable<InteractionResult> info) {
		Villager villager = (Villager) (Object) this;
		if (villager.level() instanceof ServerLevel level && !villager.isBaby()) {
			GeneVillager.onTalk(villager, level);
		}
	}

	@Unique
	private int originofspawns$offersBefore;

	@Inject(method = "updateTrades", at = @At("HEAD"))
	private void originofspawns$countOffers(ServerLevel level, CallbackInfo info) {
		originofspawns$offersBefore = ((Villager) (Object) this).getOffers().size();
	}

	@Inject(method = "updateTrades", at = @At("TAIL"))
	private void originofspawns$geneOffers(ServerLevel level, CallbackInfo info) {
		Villager villager = (Villager) (Object) this;
		var trades = villager.getVillagerData().profession().value().getTrades(villager.getVillagerData().level());
		if (trades == null) {
			return;
		}
		GeneVillager.onNewOffers(villager, level, originofspawns$offersBefore, () -> {
			MerchantOffers extra = new MerchantOffers();
			((AbstractVillagerInvoker) villager).originofspawns$addOffersFromTradeSet(level, extra, trades);
			return extra;
		});
	}

	@Inject(method = "updateTrades", at = @At("TAIL"))
	private void originofspawns$curatorOffers(ServerLevel level, CallbackInfo info) {
		Villager villager = (Villager) (Object) this;
		if (io.github.stivengjekaj.originofspawns.museum.Curators.isCurator(villager)) {
			io.github.stivengjekaj.originofspawns.museum.Curators.addOffers(villager, level, villager.getVillagerData().level());
		}
	}

	@Inject(method = "customServerAiStep", at = @At("TAIL"))
	private void originofspawns$curatorCase(ServerLevel level, CallbackInfo info) {
		io.github.stivengjekaj.originofspawns.museum.Curators.tick((Villager) (Object) this, level);
	}

	@Inject(method = "releaseAllPois", at = @At("TAIL"))
	private void originofspawns$releaseCase(CallbackInfo info) {
		Villager villager = (Villager) (Object) this;
		if (villager.level() instanceof ServerLevel level) {
			io.github.stivengjekaj.originofspawns.museum.Curators.release(villager, level);
		}
	}

	@Inject(method = "getTypeName", at = @At("HEAD"), cancellable = true)
	private void originofspawns$curatorName(CallbackInfoReturnable<net.minecraft.network.chat.Component> info) {
		Villager villager = (Villager) (Object) this;
		if (io.github.stivengjekaj.originofspawns.museum.Curators.isCurator(villager)) {
			info.setReturnValue(io.github.stivengjekaj.originofspawns.museum.Curators.name());
		}
	}

	@ModifyConstant(method = {"allowedToRestock", "catchUpDemand"}, constant = @Constant(intValue = 2))
	private int originofspawns$restocks(int vanilla) {
		Villager self = (Villager) (Object) this;
		return io.github.stivengjekaj.originofspawns.evolution.Parasites.restocks(self, GeneVillager.restocksPerDay(self, vanilla));
	}
}
