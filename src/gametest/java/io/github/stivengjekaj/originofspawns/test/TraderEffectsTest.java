package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.evolution.GeneTrader;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;

/**
 * Tests the effects of the wandering trader genes.
 */
public class TraderEffectsTest {
	/**
	 * Makes a wandering trader with the test genes and no AI.
	 */
	static WanderingTrader trader(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.WANDERING_TRADER, pos, genes);
	}

	@GameTest(maxTicks = 200)
	public void aMarketTraderSellsCheaplyHasRareGoodsAndLeavesSooner(GameTestHelper helper) {
		WanderingTrader trader = trader(helper, new BlockPos(3, 1, 3), "test_trader_market");
		var offers = trader.getOffers();
		helper.assertTrue(offers.stream().anyMatch(offer -> offer.getResult().is(Items.NAUTILUS_SHELL)
				&& offer.getBaseCostA().getCount() == 8), "a rare trade");
		helper.assertTrue(offers.stream().anyMatch(offer -> offer.getResult().is(Items.FILLED_MAP)
				&& offer.getCostB().is(Items.COMPASS)), "a biome map trade");
		for (MerchantOffer offer : offers) {
			int base = offer.getItemCostA().count();
			if (base >= 2) {
				helper.assertValueEqual(offer.getSpecialPriceDiff(), Math.round(base * -0.5F),
						"the price is half for " + offer.getResult());
			}
		}
		trader.setDespawnDelay(48000);
		helper.assertTrue(GeneTrader.shortenStay(trader), "the stay gets shorter");
		helper.assertValueEqual(trader.getDespawnDelay(), 48000 - 600 * 20, "10 minutes sooner");
		helper.assertFalse(GeneTrader.shortenStay(trader), "only one time");
		helper.succeed();
	}
}
