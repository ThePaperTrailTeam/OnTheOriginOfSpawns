package io.github.stivengjekaj.originofspawns.test;

import java.util.Map;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Extinctions;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.notebook.PoolHistory;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;

/**
 * Checks the data of the notebook over time: the daily history of the pools, the split days, and the predictions.
 */
public class NotebookHistoryTest {
	static final Identifier ZOMBIE = Identifier.withDefaultNamespace("zombie");
	static final Identifier CINDER = PlayerPerksTest.id("cinder");

	@GameTest
	public void theHistoryKeepsOneSampleOfEachPoolForEachOfTheLastSixtyDays(GameTestHelper helper) {
		GenePools pools = new GenePools();
		Extinctions extinctions = new Extinctions();
		PoolHistory history = new PoolHistory();
		for (long day = 1; day <= 65; day++) {
			pools.setFrequency(ZOMBIE, BiomeCategory.HOT, CINDER, day / 100.0F);
			pools.setFrequency(ZOMBIE, BiomeCategory.HOT, PlayerPerksTest.id("trace"), 0.0005F);
			history.record(pools, extinctions, day);
		}
		history.record(pools, extinctions, 65);
		var samples = history.samples(ZOMBIE, BiomeCategory.HOT);
		helper.assertValueEqual(samples.size(), PoolHistory.DAYS, "60 days, and one sample for each day");
		helper.assertValueEqual(samples.getFirst().day(), 6L, "the oldest day is 60 days ago");
		helper.assertValueEqual(samples.getLast().frequencies(), Map.of(CINDER, 0.65F), "a tiny frequency is not saved");
		Extinctions.Key cold = new Extinctions.Key(ZOMBIE, BiomeCategory.COLD);
		extinctions.makeExtinct(cold, 70L);
		history.record(pools, extinctions, 66);
		helper.assertTrue(history.samples(ZOMBIE, BiomeCategory.COLD).getLast().extinct(), "the extinct day is in the history");
		helper.assertTrue(!history.samples(ZOMBIE, BiomeCategory.HOT).getLast().extinct(), "a living pool is not extinct");
		var ops = net.minecraft.nbt.NbtOps.INSTANCE;
		PoolHistory loaded = PoolHistory.CODEC.parse(ops, PoolHistory.CODEC.encodeStart(ops, history).getOrThrow()).getOrThrow();
		helper.assertValueEqual(loaded.samples(ZOMBIE, BiomeCategory.HOT), history.samples(ZOMBIE, BiomeCategory.HOT),
				"the history survives a save");
		helper.assertValueEqual(loaded.samples(ZOMBIE, BiomeCategory.COLD), history.samples(ZOMBIE, BiomeCategory.COLD),
				"the extinct days survive a save");
		helper.succeed();
	}

	@GameTest
	public void aFamilySplitsOnTheFirstDayThatItsMobSpawnsInTheCategory(GameTestHelper helper) {
		var splits = new io.github.stivengjekaj.originofspawns.notebook.SplitDays();
		String predator = "family.originofspawns.zombie.predator";
		helper.assertTrue(splits.record(ZOMBIE, BiomeCategory.HOT, predator, 4L), "the first mob of the family");
		helper.assertTrue(!splits.record(ZOMBIE, BiomeCategory.HOT, predator, 9L), "a later mob does not change the day");
		splits.record(ZOMBIE, BiomeCategory.COLD, predator, 7L);
		splits.record(ZOMBIE, BiomeCategory.HOT, predator + ".and.tank", 12L);
		helper.assertValueEqual(splits.days(ZOMBIE, BiomeCategory.HOT), Map.of(predator, 4L, predator + ".and.tank", 12L),
				"each family has its own day in the category");
		helper.assertValueEqual(splits.days(ZOMBIE, BiomeCategory.COLD), Map.of(predator, 7L), "each category has its own days");
		var ops = net.minecraft.nbt.NbtOps.INSTANCE;
		var codec = io.github.stivengjekaj.originofspawns.notebook.SplitDays.CODEC;
		var loaded = codec.parse(ops, codec.encodeStart(ops, splits).getOrThrow()).getOrThrow();
		helper.assertValueEqual(loaded.days(ZOMBIE, BiomeCategory.HOT), splits.days(ZOMBIE, BiomeCategory.HOT),
				"the days survive a save");
		helper.succeed();
	}
}
