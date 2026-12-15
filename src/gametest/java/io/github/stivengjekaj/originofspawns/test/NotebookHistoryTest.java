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

	static PoolHistory.Sample sample(long day, float cinder, float bound) {
		return new PoolHistory.Sample(day, Map.of(CINDER, cinder, PlayerPerksTest.id("bound"), bound), false);
	}

	static String text(net.minecraft.network.chat.Component component) {
		var contents = (net.minecraft.network.chat.contents.TranslatableContents) component.getContents();
		return contents.getKey();
	}

	@GameTest
	public void aPredictionNamesThePressureOfTheGeneThatRoseTheMostInThreeDays(GameTestHelper helper) {
		java.util.function.Function<Identifier, java.util.Optional<Identifier>> pressure =
				gene -> java.util.Optional.of(gene.equals(CINDER) ? PlayerPerksTest.id("fire") : PlayerPerksTest.id("fall"));
		var rising = java.util.List.of(sample(1, 0.10F, 0.40F), sample(5, 0.20F, 0.41F), sample(6, 0.25F, 0.42F),
				sample(8, 0.30F, 0.43F));
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.notebook.Predictions.rising(rising),
				java.util.Optional.of(CINDER), "cinder rose 10% from day 5 to day 8");
		var change = io.github.stivengjekaj.originofspawns.notebook.Predictions.of(ZOMBIE, BiomeCategory.HOT, rising,
				false, false, pressure);
		helper.assertValueEqual(text(change), "prediction.originofspawns.change", "a change");
		helper.assertValueEqual(change.getString(), "In the hot biomes, the zombies move toward: resist fire.",
				"the text names the pressure");
		float half = io.github.stivengjekaj.originofspawns.notebook.Predictions.MIN_RISE / 2.0F;
		var stable = java.util.List.of(sample(5, 0.20F, 0.40F), sample(8, 0.20F + half, 0.40F + half));
		helper.assertValueEqual(text(io.github.stivengjekaj.originofspawns.notebook.Predictions.of(ZOMBIE, BiomeCategory.HOT,
				stable, false, false, pressure)), "prediction.originofspawns.stable", "a rise under the minimum is stable");
		helper.assertValueEqual(text(io.github.stivengjekaj.originofspawns.notebook.Predictions.of(ZOMBIE, BiomeCategory.HOT,
				rising, false, true, pressure)), "message.originofspawns.rare", "a rare species");
		helper.assertValueEqual(text(io.github.stivengjekaj.originofspawns.notebook.Predictions.of(ZOMBIE, BiomeCategory.HOT,
				rising, true, true, pressure)), "message.originofspawns.extinct", "an extinct species");
		helper.assertValueEqual(text(io.github.stivengjekaj.originofspawns.notebook.Predictions.of(ZOMBIE, BiomeCategory.HOT,
				java.util.List.of(), false, false, pressure)), "prediction.originofspawns.stable", "no history is stable");
		helper.assertValueEqual(text(io.github.stivengjekaj.originofspawns.notebook.Predictions.of(ZOMBIE, BiomeCategory.HOT,
				stable, false, false, true, pressure)), "prediction.originofspawns.drifting",
				"a pool that drifts with no rise of 1 point is drifting");
		helper.assertValueEqual(text(io.github.stivengjekaj.originofspawns.notebook.Predictions.of(ZOMBIE, BiomeCategory.HOT,
				rising, false, false, true, pressure)), "prediction.originofspawns.change",
				"a rise of more than 1 point by selection is a change, also in a drift");
		helper.succeed();
	}

	@GameTest
	public void theChartHasTheFiveTopGenesOfNowAndFillsAMissingDay(GameTestHelper helper) {
		GenePools pools = new GenePools();
		for (int i = 0; i < 7; i++) {
			pools.setFrequency(ZOMBIE, BiomeCategory.HOT, PlayerPerksTest.id("gene" + i), i / 10.0F);
		}
		var samples = java.util.List.of(new PoolHistory.Sample(3, Map.of(PlayerPerksTest.id("gene6"), 0.2F), false),
				new PoolHistory.Sample(4, Map.of(PlayerPerksTest.id("gene6"), 0.4F), true),
				new PoolHistory.Sample(6, Map.of(PlayerPerksTest.id("gene6"), 0.6F), false));
		var history = io.github.stivengjekaj.originofspawns.notebook.NotebookPages.history(ZOMBIE, BiomeCategory.HOT, pools,
				samples);
		helper.assertValueEqual(history.genes(), java.util.List.of(PlayerPerksTest.id("gene6"), PlayerPerksTest.id("gene5"),
				PlayerPerksTest.id("gene4"), PlayerPerksTest.id("gene3"), PlayerPerksTest.id("gene2")),
				"the 5 genes with the highest frequency now");
		helper.assertValueEqual(history.firstDay(), 3L, "the chart starts at the first sample");
		helper.assertValueEqual(history.days(), 4, "days 3 to 6");
		helper.assertValueEqual(history.value(0, 2), 0.4F, "day 5 takes the values of day 4");
		helper.assertValueEqual(history.extinct(), java.util.List.of(false, true, true, false), "the extinct days");
		helper.assertValueEqual(history.value(1, 3), 0.0F, "a gene with no sample is 0");
		helper.succeed();
	}
}
