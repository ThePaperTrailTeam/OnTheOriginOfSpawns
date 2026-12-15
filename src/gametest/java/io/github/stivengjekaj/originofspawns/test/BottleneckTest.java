package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Bottlenecks;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.evolution.Extinctions;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.LocalPool;
import io.github.stivengjekaj.originofspawns.evolution.LocalPools;
import io.github.stivengjekaj.originofspawns.evolution.PopulationEvents;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

/**
 * Tests the bottleneck: its triggers, its narrow gene table, its multipliers, its fragile extinction, and its
 * cooldown.
 */
public class BottleneckTest {
	private static final Identifier SPECIES = Identifier.fromNamespaceAndPath("originofspawns_test", "bottleneck_species");

	private static Identifier gene(String name) {
		return Identifier.fromNamespaceAndPath("originofspawns_test", name);
	}

	@GameTest
	public void theThreeCommonGenesStayAndTheOthersFallToHalf(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		GenePools pools = new GenePools();
		pools.setFrequency(SPECIES, BiomeCategory.HOT, gene("a"), 0.6F);
		pools.setFrequency(SPECIES, BiomeCategory.HOT, gene("b"), 0.5F);
		pools.setFrequency(SPECIES, BiomeCategory.HOT, gene("c"), 0.4F);
		pools.setFrequency(SPECIES, BiomeCategory.HOT, gene("d"), 0.3F);
		PopulationEvents events = new PopulationEvents();
		var ref = PopulationEvents.PoolRef.of(SPECIES, BiomeCategory.HOT);
		helper.assertTrue(Bottlenecks.start(server, events, pools, new LocalPools(), ref, 10L, false), "the bottleneck starts");
		helper.assertValueEqual(pools.frequency(SPECIES, BiomeCategory.HOT, gene("a")), 0.6F, "a common gene keeps its frequency");
		helper.assertValueEqual(pools.frequency(SPECIES, BiomeCategory.HOT, gene("c")), 0.4F, "the third gene too");
		helper.assertValueEqual(pools.frequency(SPECIES, BiomeCategory.HOT, gene("d")), 0.15F, "another gene falls to half");
		helper.assertFalse(Bottlenecks.start(server, events, pools, new LocalPools(), ref, 12L, false), "no second bottleneck");
		helper.assertValueEqual(pools.frequency(SPECIES, BiomeCategory.HOT, gene("d")), 0.15F, "the genes fall one time");
		helper.assertValueEqual(events.bottleneck(ref, 14L).map(PopulationEvents.Timer::end), Optional.of(15L), "it runs 5 days");
		helper.assertTrue(events.bottleneck(ref, 15L).isEmpty(), "it ends on day 15");
		helper.assertValueEqual(events.bottlenecksEndingOn(15L), List.of(ref), "the end message comes on day 15");
		helper.assertFalse(Bottlenecks.start(server, events, pools, new LocalPools(), ref, 24L, false), "a cooldown of 10 days");
		helper.assertTrue(Bottlenecks.start(server, events, pools, new LocalPools(), ref, 25L, false), "a new one after it");
		helper.succeed();
	}

	@GameTest
	public void aBottleneckDoublesSelectionAndStopsMutation(GameTestHelper helper) {
		PopulationEvents events = new PopulationEvents();
		var ref = PopulationEvents.PoolRef.of(SPECIES, BiomeCategory.COLD);
		helper.assertValueEqual(events.selectionMultiplier(ref, 5L), 1.0F, "no event");
		events.startBottleneck(ref, 5L, 5, 10, false);
		helper.assertValueEqual(events.selectionMultiplier(ref, 5L), 2.0F, "selection is two times stronger");
		helper.assertValueEqual(events.mutationMultiplier(ref, 5L), 0.0F, "mutation stops");
		events.startRadiation(BiomeCategory.COLD, 20L);
		helper.assertValueEqual(events.selectionMultiplier(ref, 5L), 3.0F, "with a radiation, selection is 3 times at most");
		helper.assertValueEqual(events.mutationMultiplier(ref, 5L), 0.0F, "mutation still stops");
		helper.assertValueEqual(events.mutationMultiplier(ref, 12L), 4.0F, "after the bottleneck, the radiation makes mutation 4 times stronger");
		helper.succeed();
	}

	@GameTest
	public void the225thKillStartsABottleneckAnd150MoreMakeTheSpeciesExtinct(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		Extinctions data = new Extinctions();
		PopulationEvents events = new PopulationEvents();
		var key = new Extinctions.Key(SPECIES, BiomeCategory.WET);
		for (int i = 1; i < Extinction.WARNING_KILLS; i++) {
			Extinction.count(server, data, events, new GenePools(), key, 30L);
		}
		helper.assertValueEqual(Extinction.count(server, data, events, new GenePools(), key, 30L), Extinction.Result.BOTTLENECK,
				"the bottleneck message replaces the warning");
		helper.assertValueEqual(data.kills(key, 30L), 0, "the kills count again from the start");
		for (int i = 1; i < Bottlenecks.EXTINCT_KILLS; i++) {
			helper.assertValueEqual(Extinction.count(server, data, events, new GenePools(), key, 31L), Extinction.Result.COUNTED, "kill " + i);
		}
		helper.assertValueEqual(Extinction.count(server, data, events, new GenePools(), key, 31L), Extinction.Result.EXTINCT,
				"150 kills make the species extinct in a bottleneck");
		helper.assertTrue(events.bottleneck(PopulationEvents.PoolRef.of(SPECIES, BiomeCategory.WET), 31L).isEmpty(),
				"the extinction ends the bottleneck");
		helper.succeed();
	}

	@GameTest
	public void sixtyKillsInALocalPoolStartABottleneckAndFortyMoreEndThePool(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		LocalPools locals = new LocalPools();
		GenePools pools = new GenePools();
		PopulationEvents events = new PopulationEvents();
		LocalPool pool = locals.start(SPECIES, BiomeCategory.HOT, Level.OVERWORLD, BlockPos.ZERO, Map.of(gene("a"), 0.5F), 0L,
				new LocalPool.State(0, Optional.empty(), 0), pools);
		for (int i = 0; i < Bottlenecks.LOCAL_KILLS; i++) {
			pool.count(3L, List.of("player"));
			Bottlenecks.onLocalKill(server, events, pools, locals, pool, 3L);
		}
		helper.assertTrue(events.bottleneck(PopulationEvents.PoolRef.of(pool), 3L).isPresent(), "60 kills start a bottleneck");
		helper.assertValueEqual(pool.count("player", 3L, 3), 0, "the kills count again from the start");
		boolean ended = false;
		for (int i = 0; i < Bottlenecks.LOCAL_EXTINCT_KILLS; i++) {
			pool.count(4L, List.of("player"));
			ended = Bottlenecks.onLocalKill(server, events, pools, locals, pool, 4L);
		}
		helper.assertTrue(ended, "40 kills in the bottleneck end the local pool");
		helper.assertTrue(locals.pools().isEmpty(), "the pool is gone");
		helper.succeed();
	}
}
