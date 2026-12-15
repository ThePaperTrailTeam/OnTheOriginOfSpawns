package io.github.stivengjekaj.originofspawns.test;

import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.LocalPool;
import io.github.stivengjekaj.originofspawns.evolution.LocalPools;
import io.github.stivengjekaj.originofspawns.evolution.MassExtinctions;
import io.github.stivengjekaj.originofspawns.evolution.PopulationEvents;
import io.github.stivengjekaj.originofspawns.notebook.WorldHistory;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

/**
 * Tests the mass extinction and the radiation after it.
 */
public class MassExtinctionTest {
	private static final Identifier SPECIES = Identifier.fromNamespaceAndPath("originofspawns_test", "mass_species");
	private static final Identifier GENE = Identifier.fromNamespaceAndPath("originofspawns_test", "gene");

	@GameTest
	public void aMassExtinctionResetsTheCategoryAndStartsARadiation(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		GenePools pools = new GenePools();
		LocalPools locals = new LocalPools();
		PopulationEvents events = new PopulationEvents();
		pools.setFrequency(SPECIES, BiomeCategory.HOT, GENE, 0.1F);
		pools.setFrequency(SPECIES, BiomeCategory.COLD, GENE, 0.6F);
		events.recordBase(pools);
		pools.setFrequency(SPECIES, BiomeCategory.HOT, GENE, 0.7F);
		var hot = PopulationEvents.PoolRef.of(SPECIES, BiomeCategory.HOT);
		events.startBottleneck(hot, 40L, 5, 10, false);
		var state = new LocalPool.State(0, Optional.empty(), 0);
		locals.start(SPECIES, BiomeCategory.HOT, Level.OVERWORLD, BlockPos.ZERO, Map.of(GENE, 0.9F), 40L, state, pools);
		LocalPool cold = locals.start(SPECIES, BiomeCategory.COLD, Level.OVERWORLD, new BlockPos(1000, 0, 0), Map.of(), 40L,
				state, pools);
		helper.assertValueEqual(MassExtinctions.strike(server, events, pools, locals, BiomeCategory.HOT, 42L, false), 1,
				"one species of the hot biomes loses its adaptations");
		helper.assertValueEqual(pools.frequency(SPECIES, BiomeCategory.HOT, GENE), 0.1F, "the pool goes back to its base genes");
		helper.assertValueEqual(pools.frequency(SPECIES, BiomeCategory.COLD, GENE), 0.6F, "another category keeps its pool");
		helper.assertValueEqual(locals.pools(), java.util.List.of(cold), "the local pools of the category end");
		helper.assertTrue(events.bottleneck(hot, 42L).isEmpty(), "the bottleneck ends");
		helper.assertTrue(events.radiating(BiomeCategory.HOT, 56L), "the radiation runs 15 days");
		helper.assertFalse(events.radiating(BiomeCategory.HOT, 57L), "and ends on day 57");
		helper.assertTrue(events.halfSpawn(BiomeCategory.HOT, 42L), "half the spawns for 1 day");
		helper.assertFalse(events.halfSpawn(BiomeCategory.HOT, 43L), "then the spawns are full");
		helper.assertValueEqual(events.selectionMultiplier(hot, 45L), 3.0F, "selection is three times stronger");
		helper.assertValueEqual(events.mutationMultiplier(hot, 45L), 4.0F, "mutation is four times stronger");
		events.countRadiationFamily(BiomeCategory.HOT, "family.test.a");
		events.countRadiationFamily(BiomeCategory.HOT, "family.test.a");
		events.countRadiationFamily(BiomeCategory.HOT, "family.test.b");
		MassExtinctions.daily(server, events, 57L);
		var last = WorldHistory.get(server).entries().getLast();
		helper.assertValueEqual(last.kind(), "radiation", "the end of the radiation is in the history");
		var args = ((net.minecraft.network.chat.contents.TranslatableContents) last.text().getContents()).getArgs();
		helper.assertValueEqual(args[args.length - 1], 2, "2 families reached tier 3 in the radiation");
		helper.succeed();
	}

	@GameTest
	public void noRandomMassExtinctionBeforeDay30OrInTheCooldown(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		PopulationEvents events = new PopulationEvents();
		for (long day = 0L; day < MassExtinctions.GRACE_DAYS; day++) {
			helper.assertTrue(MassExtinctions.daily(server, events, day).isEmpty(), "no mass extinction on day " + day);
		}
		events.markMassExtinction(200L, false);
		for (long day = 200L; day < 300L; day++) {
			helper.assertTrue(MassExtinctions.daily(server, events, day).isEmpty(), "the cooldown on day " + day);
		}
		events.markMassExtinction(300L, true);
		helper.assertValueEqual(events.lastWitherExtinction(), 300L, "a wither mass extinction keeps its own day");
		helper.succeed();
	}
}
