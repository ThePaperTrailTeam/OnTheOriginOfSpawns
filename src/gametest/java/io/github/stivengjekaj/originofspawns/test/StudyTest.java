package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.society.Studies;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.structure.pools.LegacySinglePoolElement;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

/**
 * Checks that the study is in the house pool of each village type, and the loot of its chest.
 */
public class StudyTest {
	/** With 150 villages, a rate of one in three is outside 0.2 to 0.5 less than once in 1000 runs. */
	private static final int VILLAGES = 150;

	@GameTest(maxTicks = 400)
	public void aboutOneVillageInThreeHasAStudy(GameTestHelper helper) {
		List<String> rates = new ArrayList<>();
		for (String type : Studies.TYPES) {
			int villages = 0;
			int studies = 0;
			for (int i = 0; villages < VILLAGES && i < VILLAGES * 3; i++) {
				var start = StudyVillages.generate(helper.getLevel(), type, new ChunkPos(1000 + i * 40, 1000));
				if (!start.isValid()) {
					continue;
				}
				villages++;
				if (StudyVillages.study(start, type).isPresent()) {
					studies++;
				}
			}
			double rate = (double) studies / villages;
			rates.add(type + " " + studies + "/" + villages);
			helper.assertTrue(rate > 0.2 && rate < 0.5, type + ": " + studies + " of " + villages + " villages have a study");
		}
		OriginOfSpawns.LOGGER.info("Villages with a study: {}", String.join(", ", rates));
		helper.succeed();
	}
	@GameTest
	public void eachVillageTypeCanPlaceAStudy(GameTestHelper helper) {
		var pools = helper.getLevel().registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
		for (String type : Studies.TYPES) {
			var pool = pools.getValue(Studies.pool(type));
			helper.assertTrue(pool != null, "the house pool of " + type + " exists");
			long studies = pool.getShuffledTemplates(helper.getLevel().getRandom()).stream()
					.filter(e -> e instanceof LegacySinglePoolElement single
							&& single.getTemplateLocation().equals(Studies.template(type)))
					.count();
			long museums = pool.getShuffledTemplates(helper.getLevel().getRandom()).stream()
					.filter(e -> e instanceof LegacySinglePoolElement single
							&& single.getTemplateLocation().equals(io.github.stivengjekaj.originofspawns.museum.Museums.template(type)))
					.count();
			// The museum joins the pool after the study, so the study weight comes from the pool without the museum.
			int others = pool.size() - (int) studies - (int) museums;
			int weight = Studies.weight(Studies.chance(type), others);
			helper.assertTrue(studies == weight, type + " has the study " + studies + " times, not " + weight);
		}
		helper.succeed();
	}

	@GameTest
	public void theWeightGivesTheChanceForEachPick(GameTestHelper helper) {
		helper.assertValueEqual(Studies.weight(0.03, 97), 3, "a chance of 0.03 in a pool of 97");
		helper.assertValueEqual(Studies.weight(0.2, 72), 18, "a chance of 0.2 in a pool of 72");
		helper.assertValueEqual(Studies.weight(0.01, 1), 1, "the weight is at least 1");
		helper.succeed();
	}

	@GameTest
	public void theChestOfTheStudyHasPaperABookAndASpyglass(GameTestHelper helper) {
		var table = helper.getLevel().getServer().reloadableRegistries().getLootTable(ResourceKey.create(
				Registries.LOOT_TABLE, OriginOfSpawns.id("chests/village/study")));
		var params = new LootParams.Builder(helper.getLevel()).create(LootContextParamSets.EMPTY);
		Set<Item> items = new HashSet<>();
		for (ItemStack stack : table.getRandomItems(params)) {
			items.add(stack.getItem());
		}
		helper.assertTrue(items.equals(Set.of(Items.PAPER, Items.BOOK, Items.SPYGLASS)), "the chest has " + items);
		helper.succeed();
	}
}
