package io.github.stivengjekaj.originofspawns.test;

import java.util.List;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneTrader;
import io.github.stivengjekaj.originofspawns.mixin.AbstractHorseInvoker;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.equine.TraderLlama;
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

	@GameTest
	public void aCaravanTraderHasStrongLlamasAndHides(GameTestHelper helper) {
		var level = helper.getLevel();
		WanderingTrader trader = trader(helper, new BlockPos(3, 1, 3), "test_trader_caravan");
		helper.assertValueEqual(GeneTrader.extraLlamas(trader, level, new GeneEffect.ExtraLlama(1, 4)), 1, "one llama");
		helper.assertValueEqual(GeneTrader.extraLlamas(trader, level, new GeneEffect.ExtraLlama(1, 4)), 0,
				"only one time");
		List<TraderLlama> llamas = GeneTrader.llamas(trader);
		helper.assertValueEqual(llamas.size(), 1, "the llama is on a lead");
		TraderLlama llama = llamas.getFirst();
		helper.assertTrue(llama.hasChest(), "the llama has a chest");
		helper.assertTrue(!((AbstractHorseInvoker) llama).originofspawns$inventory().getItem(1).isEmpty(),
				"the chest holds goods");
		float health = llama.getMaxHealth();
		GeneTrader.packHealth(llama, new GeneEffect.PackHealth(1.5F));
		helper.assertValueEqual(llama.getMaxHealth(), health * 1.5F, "50% more health");
		helper.assertValueEqual(GeneTrader.spitBonus(llama), 2.0F, "the spit does 2 more damage");

		helper.assertFalse(GeneTrader.veil(trader, level, new GeneEffect.Veil(8.0F, true, 180.0F)), "no hostile mob");
		HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(6, 1, 3));
		helper.assertTrue(GeneTrader.veil(trader, level, new GeneEffect.Veil(8.0F, true, 180.0F)), "a zombie is near");
		helper.assertTrue(trader.hasEffect(MobEffects.INVISIBILITY) && trader.hasEffect(MobEffects.SPEED),
				"invisible and fast");
		GeneTrader.everySecond(trader, level);
		helper.assertTrue(llama.hasEffect(MobEffects.INVISIBILITY), "the llama is invisible too");

		WanderingTrader hurt = trader(helper, new BlockPos(1, 1, 6), "test_trader_caravan");
		helper.assertTrue(GeneTrader.veilOnHurt(hurt, level, new GeneEffect.VeilOnHurt(120.0F)), "it drinks when hurt");
		helper.assertFalse(GeneTrader.veilOnHurt(hurt, level, new GeneEffect.VeilOnHurt(120.0F)), "a cooldown");
		helper.succeed();
	}
}
