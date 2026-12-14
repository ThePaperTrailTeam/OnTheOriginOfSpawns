package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModItems;
import io.github.stivengjekaj.originofspawns.society.Naturalist;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;

/**
 * Checks the Naturalist profession, its job site, and its trades by level.
 */
public class NaturalistTest {
	@GameTest
	public void theDeskIsTheJobSiteOfTheNaturalist(GameTestHelper helper) {
		var poi = PoiTypes.forState(ModBlocks.DESK.defaultBlockState());
		helper.assertTrue(poi.isPresent() && poi.get().is(Naturalist.DESK_POI), "the desk is a point of interest");
		var profession = BuiltInRegistries.VILLAGER_PROFESSION.getOrThrow(Naturalist.KEY).value();
		helper.assertTrue(profession.acquirableJobSite().test(poi.get()), "a villager can take the desk as its job");
		helper.succeed();
	}

	@GameTest
	public void eachLevelOfTheNaturalistHasItsTrades(GameTestHelper helper) {
		check(helper, 1, Set.of(Items.ROTTEN_FLESH, Items.BONE), ModItems.BEAGLE_NOTEBOOK);
		check(helper, 2, Set.of(Items.SPIDER_EYE, Items.STRING), Items.SPYGLASS);
		check(helper, 3, Set.of(Items.GUNPOWDER, Items.ENDER_PEARL), ModItems.FIELD_NOTES);
		check(helper, 4, Set.of(Items.BLAZE_ROD, Items.PHANTOM_MEMBRANE), ModItems.DESK);
		check(helper, 5, Set.of(Items.SHULKER_SHELL), ModItems.RARE_FIELD_NOTES);
		helper.succeed();
	}

	private static void check(GameTestHelper helper, int level, Set<Item> buys, Item sells) {
		Villager villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(1, 2, 1));
		villager.setVillagerData(villager.getVillagerData()
				.withProfession(helper.getLevel().registryAccess(), Naturalist.KEY).withLevel(level));
		List<MerchantOffer> offers = villager.getOffers();
		Set<Item> bought = offers.stream().filter(o -> o.getResult().is(Items.EMERALD))
				.map(o -> o.getCostA().getItem()).collect(Collectors.toSet());
		helper.assertTrue(bought.equals(buys), "level " + level + " buys " + buys + ", not " + bought);
		helper.assertTrue(offers.stream().anyMatch(o -> o.getResult().is(sells) && o.getCostA().is(Items.EMERALD)),
				"level " + level + " sells " + sells);
		villager.discard();
	}
}
