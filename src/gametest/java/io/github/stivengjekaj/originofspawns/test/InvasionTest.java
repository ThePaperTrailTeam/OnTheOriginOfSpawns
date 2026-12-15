package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.Invasions;
import io.github.stivengjekaj.originofspawns.evolution.LocalPool;
import io.github.stivengjekaj.originofspawns.evolution.LocalPools;
import io.github.stivengjekaj.originofspawns.evolution.PopulationEvents;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

/**
 * Tests the invasion: the score, the growth and the shrink of the radius, the fail, and the win.
 */
public class InvasionTest {
	private static final Identifier ZOMBIE = Identifier.withDefaultNamespace("zombie");
	private static final Identifier HEAT_SKIN = Identifier.fromNamespaceAndPath("originofspawns_test", "test_heat_skin");
	private static final Identifier CHASER = Identifier.fromNamespaceAndPath("originofspawns_test", "test_chaser");
	private static final String HEAT = "originofspawns_test:test_heat";

	private static LocalPool invader(LocalPools locals, GenePools pools) {
		return locals.start(ZOMBIE, BiomeCategory.HOT, Level.OVERWORLD, BlockPos.ZERO, Map.of(HEAT_SKIN, 0.8F), 0L,
				new LocalPool.State(3, Optional.of(BiomeCategory.COLD), 0), pools);
	}

	@GameTest
	public void theInvaderGrowsWhenItsGenesCounterThePlaceBetter(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		var genes = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		LocalPools locals = new LocalPools();
		GenePools pools = new GenePools();
		PopulationEvents events = new PopulationEvents();
		pools.setFrequency(ZOMBIE, BiomeCategory.HOT, HEAT_SKIN, 0.3F);
		LocalPool pool = invader(locals, pools);
		helper.assertValueEqual(Invasions.compete(server, locals, pools, events, genes, pool, 1L), Invasions.Result.NONE,
				"no deaths in 3 days, no change");
		pool.count(2L, List.of(HEAT));
		helper.assertValueEqual(Invasions.compete(server, locals, pools, events, genes, pool, 2L), Invasions.Result.GROW,
				"0.8 against 0.3: the invader grows");
		helper.assertValueEqual(pool.radius(), 64, "by 16 blocks");
		pools.setFrequency(ZOMBIE, BiomeCategory.HOT, HEAT_SKIN, 0.9F);
		helper.assertValueEqual(Invasions.compete(server, locals, pools, events, genes, pool, 3L), Invasions.Result.SHRINK,
				"0.8 against 0.9: the invader shrinks");
		helper.assertValueEqual(Invasions.score(Map.of(HEAT_SKIN, 0.6F, CHASER, 0.3F), java.util.Set.of(HEAT), genes), 0.6F,
				"only the genes that counter a main pressure score");
		pool.setRadius(16);
		helper.assertValueEqual(Invasions.compete(server, locals, pools, events, genes, pool, 4L), Invasions.Result.FAIL,
				"at a radius of 0 the invasion fails");
		helper.assertTrue(locals.pools().isEmpty(), "the pool ends");
		helper.succeed();
	}

	@GameTest
	public void anInvaderThatHoldsTheFullRadiusForTenDaysWins(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		var genes = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		LocalPools locals = new LocalPools();
		GenePools pools = new GenePools();
		PopulationEvents events = new PopulationEvents();
		pools.setFrequency(ZOMBIE, BiomeCategory.HOT, HEAT_SKIN, 0.2F);
		pools.setFrequency(ZOMBIE, BiomeCategory.HOT, CHASER, 0.4F);
		LocalPool pool = invader(locals, pools);
		pool.setRadius(256);
		Invasions.Result result = Invasions.Result.NONE;
		int days = 0;
		for (long day = 1L; day <= 20L && result != Invasions.Result.WIN; day++) {
			pool.count(day, List.of(HEAT));
			result = Invasions.compete(server, locals, pools, events, genes, pool, day);
			days++;
		}
		helper.assertValueEqual(days, 10, "the invader wins after 10 days at 256 blocks");
		helper.assertValueEqual(pools.frequency(ZOMBIE, BiomeCategory.HOT, HEAT_SKIN), 0.5F, "the pool is the mean: 0.8 and 0.2");
		helper.assertValueEqual(pools.frequency(ZOMBIE, BiomeCategory.HOT, CHASER), 0.2F, "0.4 and 0");
		helper.assertFalse(events.canWin(ZOMBIE, BiomeCategory.HOT, 30L, Invasions.WIN_COOLDOWN_DAYS), "no second win in 30 days");
		LocalPool next = invader(locals, pools);
		next.setRadius(256);
		next.setState(new LocalPool.State(3, Optional.of(BiomeCategory.COLD), 20));
		next.count(31L, List.of(HEAT));
		helper.assertValueEqual(Invasions.compete(server, locals, pools, events, genes, next, 31L), Invasions.Result.GROW,
				"an invader that cannot win stays at 256 blocks and goes on");
		helper.succeed();
	}
}
