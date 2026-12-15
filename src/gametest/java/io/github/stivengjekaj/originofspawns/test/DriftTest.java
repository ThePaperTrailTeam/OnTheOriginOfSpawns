package io.github.stivengjekaj.originofspawns.test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Drift;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.LocalPools;
import io.github.stivengjekaj.originofspawns.evolution.PopulationEvents;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;

/**
 * Tests the genetic drift: the size of a step, the genes at 0, the repeat of a run, and the pools that drift.
 */
public class DriftTest {
	private static final Identifier SPECIES = Identifier.fromNamespaceAndPath("originofspawns_test", "drift_species");

	private static Identifier gene(String name) {
		return Identifier.fromNamespaceAndPath("originofspawns_test", name);
	}

	@GameTest
	public void eachGeneMovesByOnePointAtMostAndAGeneAtZeroSeldomRises(GameTestHelper helper) {
		var ref = PopulationEvents.PoolRef.of(SPECIES, BiomeCategory.HOT);
		int rose = 0;
		for (long day = 0L; day < 1000L; day++) {
			Map<Identifier, Float> table = new HashMap<>(Map.of(gene("a"), 0.5F));
			Drift.drift(Map.copyOf(table), Set.of(gene("zero")), Drift.CATEGORY_STEP, Drift.random(7L, ref, day), table::put);
			helper.assertTrue(Math.abs(table.get(gene("a")) - 0.5F) <= Drift.CATEGORY_STEP + 1.0E-6F, "a step of 1 point at most");
			if (table.getOrDefault(gene("zero"), 0.0F) > 0.0F) {
				rose++;
			}
		}
		helper.assertTrue(rose > 50 && rose < 150, "a gene at 0 rises on about 1 day in 10: " + rose);
		helper.succeed();
	}

	@GameTest
	public void theSameSeedRepeatsTheRun(GameTestHelper helper) {
		var ref = PopulationEvents.PoolRef.of(SPECIES, BiomeCategory.COLD);
		Map<Identifier, Float> first = new HashMap<>(Map.of(gene("a"), 0.5F, gene("b"), 0.2F));
		Map<Identifier, Float> second = new HashMap<>(first);
		Drift.drift(Map.copyOf(first), Set.of(), Drift.LOCAL_STEP, Drift.random(9L, ref, 4L), first::put);
		Drift.drift(Map.copyOf(second), Set.of(), Drift.LOCAL_STEP, Drift.random(9L, ref, 4L), second::put);
		helper.assertValueEqual(first, second, "the same seed, pool, and day give the same drift");
		Map<Identifier, Float> edge = new HashMap<>(Map.of(gene("a"), 0.245F));
		boolean crossed = false;
		for (long day = 0L; day < 50L && !crossed; day++) {
			Map<Identifier, Float> table = new HashMap<>(edge);
			crossed = Drift.drift(Map.copyOf(table), Set.of(), Drift.LOCAL_STEP, Drift.random(1L, ref, day), table::put)
					.equals(List.of(gene("a")));
		}
		helper.assertTrue(crossed, "a gene that drift takes past 25% comes back for the world history");
		helper.succeed();
	}

	@GameTest
	public void aPoolWithFewDeathsDriftsAndABusyPoolDoesNot(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		GenePools pools = new GenePools();
		pools.setFrequency(SPECIES, BiomeCategory.WET, gene("a"), 0.5F);
		pools.setFrequency(SPECIES, BiomeCategory.HOT, gene("a"), 0.5F);
		PopulationEvents events = new PopulationEvents();
		var busy = PopulationEvents.PoolRef.of(SPECIES, BiomeCategory.HOT);
		for (int i = 0; i < Drift.FEW_DEATHS; i++) {
			events.countDeath(busy, 9L);
		}
		Drift.daily(server, pools, new LocalPools(), events, 10L);
		helper.assertValueEqual(pools.frequency(SPECIES, BiomeCategory.HOT, gene("a")), 0.5F, "15 deaths in 3 days: no drift");
		var quiet = PopulationEvents.PoolRef.of(SPECIES, BiomeCategory.WET);
		helper.assertFalse(events.drifting(quiet, 10L), "one day of drift is not yet drifting");
		Drift.daily(server, pools, new LocalPools(), events, 11L);
		helper.assertTrue(events.drifting(quiet, 11L), "2 days of drift in 3 days: the pool is drifting");
		helper.assertFalse(events.drifting(busy, 11L), "the busy pool is not");
		helper.succeed();
	}
}
