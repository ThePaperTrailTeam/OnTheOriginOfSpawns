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
}
