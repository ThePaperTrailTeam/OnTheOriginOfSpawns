package io.github.stivengjekaj.originofspawns.evolution;

import java.util.List;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/**
 * The gene effects of the wandering trader: its trades, its stay, its llamas, and its veil.
 */
public final class GeneTrader {
	/**
	 * The farthest that a biome map searches, in blocks.
	 */
	public static final int BIOME_MAP_RADIUS = 3200;

	private GeneTrader() {
	}

	/**
	 * Changes the new trades of the trader by its genes, and adds its extra trades. A trader keeps its prices, so the
	 * price genes act one time, here.
	 *
	 * @param from the index of the first new trade
	 * @param extra makes a list of new trades from the trade lists of the trader
	 * @param buying makes a list of new trades from the list of goods that the trader buys
	 */
	public static void onNewOffers(WanderingTrader trader, ServerLevel level, int from,
			java.util.function.Supplier<MerchantOffers> extra, java.util.function.Supplier<MerchantOffers> buying) {
		MerchantOffers offers = trader.getOffers();
		GeneVillager.onNewOffers(trader, level, from, extra);
		for (GeneEffect.ExtraBuy buy : GeneVillager.effects(trader, GeneEffect.ExtraBuy.class)) {
			int added = 0;
			for (MerchantOffer offer : buying.get()) {
				if (added >= buy.count()) {
					break;
				}
				boolean known = offers.stream().anyMatch(old -> old.getBaseCostA().is(offer.getBaseCostA().getItem()));
				if (!known) {
					offers.add(offer);
					added++;
				}
			}
			for (int i = from; i < offers.size(); i++) {
				ItemStack result = offers.get(i).getResult();
				if (result.is(Items.EMERALD)) {
					result.setCount(Math.min(result.getMaxStackSize(), result.getCount() + buy.extraPay()));
				}
			}
		}
		for (GeneEffect effect : GeneEffects.of(trader).toList()) {
			if (effect instanceof GeneEffect.RareTrade rare && rare.items().size() > 0) {
				Holder<net.minecraft.world.item.Item> item = rare.items().get(trader.getRandom().nextInt(rare.items().size()));
				offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, rare.price()), new ItemStack(item), 1, 1, 0.05F));
			} else if (effect instanceof GeneEffect.BiomeMapTrade map) {
				ItemStack stack = biomeMap(trader, level, map);
				if (!stack.isEmpty()) {
					offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, map.price()), java.util.Optional.of(
							new ItemCost(Items.COMPASS)), stack, 1, 5, 0.2F));
				}
			}
		}
		List<GeneEffect.TradePrice> prices = GeneVillager.effects(trader, GeneEffect.TradePrice.class);
		for (int i = from; i < offers.size(); i++) {
			MerchantOffer offer = offers.get(i);
			offer.addToSpecialPriceDiff(GeneVillager.priceDiff(offer, prices, List.of(), List.of(), 0, 0));
		}
	}

	/**
	 * Makes a map to the nearest biome of the tag, or an empty stack if no such biome is near.
	 */
	public static ItemStack biomeMap(WanderingTrader trader, ServerLevel level, GeneEffect.BiomeMapTrade map) {
		var found = level.findClosestBiome3d(biome -> biome.is(map.biomes()), trader.blockPosition(), BIOME_MAP_RADIUS,
				64, 64);
		if (found == null) {
			return ItemStack.EMPTY;
		}
		BlockPos pos = found.getFirst();
		ItemStack stack = MapItem.create(level, pos.getX(), pos.getZ(), (byte) 2, true, true);
		MapItem.renderBiomePreviewMap(level, stack);
		MapItemSavedData.addTargetDecoration(stack, pos, "+", MapDecorationTypes.RED_X);
		return stack;
	}

	/**
	 * Shortens the stay of a trader one time, by its leave sooner genes. A trader with no stay time stays.
	 *
	 * @return true if the stay changed
	 */
	public static boolean shortenStay(WanderingTrader trader) {
		if (trader.hasAttached(ModAttachments.STAY_SHORTENED) || trader.getDespawnDelay() <= 0) {
			return false;
		}
		int seconds = GeneVillager.effects(trader, GeneEffect.LeaveSooner.class).stream()
				.mapToInt(GeneEffect.LeaveSooner::seconds).sum();
		trader.setAttached(ModAttachments.STAY_SHORTENED, true);
		if (seconds <= 0) {
			return false;
		}
		trader.setDespawnDelay(Math.max(1, trader.getDespawnDelay() - seconds * 20));
		return true;
	}
}
