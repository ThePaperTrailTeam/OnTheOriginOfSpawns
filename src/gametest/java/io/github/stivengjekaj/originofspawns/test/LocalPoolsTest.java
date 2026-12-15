package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.definition.DeathContext;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.LocalPool;
import io.github.stivengjekaj.originofspawns.evolution.LocalPools;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.Level;

/**
 * Tests the local pools: their place, their cap, their end, and the deaths and the spawns in them.
 */
public class LocalPoolsTest {
	private static final Identifier SPECIES = Identifier.fromNamespaceAndPath("originofspawns_test", "species");
	private static final Identifier GENE = Identifier.fromNamespaceAndPath("originofspawns_test", "gene");
	private static final LocalPool.State PLAIN = new LocalPool.State(0, Optional.empty(), 0);

	@GameTest
	public void aLocalPoolHoldsTheColumnInItsRadius(GameTestHelper helper) {
		LocalPools pools = new LocalPools();
		LocalPool pool = pools.start(SPECIES, BiomeCategory.HOT, Level.OVERWORLD, new BlockPos(100, 64, 100), Map.of(GENE, 0.5F),
				0L, PLAIN, new GenePools());
		helper.assertValueEqual(pool.radius(), 48, "a local pool starts at 48 blocks");
		helper.assertTrue(pool.contains(Level.OVERWORLD, new BlockPos(140, -20, 100)), "a cave under the radius is in the pool");
		helper.assertFalse(pool.contains(Level.OVERWORLD, new BlockPos(149, 64, 100)), "a place out of the radius is not");
		helper.assertFalse(pool.contains(Level.NETHER, new BlockPos(100, 64, 100)), "another dimension is not");
		pool.setRadius(1000);
		helper.assertValueEqual(pool.radius(), 256, "the radius grows to 256 at most");
		helper.assertTrue(pools.at(SPECIES, Level.OVERWORLD, new BlockPos(300, 64, 100)).isPresent(), "the pool holds its place");
		helper.assertTrue(pools.at(Identifier.withDefaultNamespace("zombie"), Level.OVERWORLD, new BlockPos(100, 64, 100))
				.isEmpty(), "another species has no pool there");
		helper.succeed();
	}

	@GameTest
	public void theNinthPoolEndsThePoolWithTheFewestDeaths(GameTestHelper helper) {
		LocalPools pools = new LocalPools();
		GenePools category = new GenePools();
		category.setFrequency(SPECIES, BiomeCategory.HOT, GENE, 0.0F);
		for (int i = 0; i < 8; i++) {
			LocalPool pool = pools.start(SPECIES, BiomeCategory.HOT, Level.OVERWORLD, new BlockPos(i * 1000, 64, 0),
					Map.of(GENE, 1.0F), 0L, PLAIN, category);
			for (int death = 0; death < (i == 3 ? 1 : 5); death++) {
				pool.count(5L, List.of());
			}
		}
		pools.start(SPECIES, BiomeCategory.HOT, Level.OVERWORLD, new BlockPos(9000, 64, 0), Map.of(), 6L, PLAIN, category);
		helper.assertValueEqual(pools.pools(SPECIES).size(), 8, "a species has 8 local pools at most");
		helper.assertTrue(pools.at(SPECIES, Level.OVERWORLD, new BlockPos(3000, 64, 0)).isEmpty(),
				"the pool with the fewest deaths ends");
		helper.assertTrue(Math.abs(category.frequency(SPECIES, BiomeCategory.HOT, GENE) - GenePools.FLOW_RATE) < 1.0E-6F,
				"its genes flow back into the category pool");
		helper.succeed();
	}

	@GameTest
	public void aPoolWithNoDeathsFor20DaysEndsAndTheOthersDecay(GameTestHelper helper) {
		LocalPools pools = new LocalPools();
		GenePools category = new GenePools();
		LocalPool idle = pools.start(SPECIES, BiomeCategory.COLD, Level.OVERWORLD, BlockPos.ZERO, Map.of(GENE, 0.5F), 0L,
				PLAIN, category);
		LocalPool busy = pools.start(SPECIES, BiomeCategory.COLD, Level.OVERWORLD, new BlockPos(1000, 0, 0),
				Map.of(GENE, 0.5F), 0L, PLAIN, category);
		busy.count(15L, List.of());
		helper.assertTrue(pools.daily(19L, category, id -> 0.1).isEmpty(), "19 days with no deaths is not enough");
		helper.assertValueEqual(pools.daily(20L, category, id -> 0.1), List.of(idle), "20 days with no deaths end the pool");
		helper.assertTrue(Math.abs(busy.genes().frequency(GENE) - 0.5F * 0.9F * 0.9F) < 1.0E-6F, "a local pool decays each day");
		helper.succeed();
	}

	@GameTest
	public void aZombieInALocalPoolTakesItsGenesAndItsDeathCountsThere(GameTestHelper helper) {
		var level = helper.getLevel();
		Identifier zombie = Identifier.withDefaultNamespace("zombie");
		Identifier heatSkin = Identifier.fromNamespaceAndPath("originofspawns_test", "test_heat_skin");
		BlockPos center = helper.absolutePos(new BlockPos(3, 1, 3));
		LocalPools pools = LocalPools.get(level.getServer());
		LocalPool pool = pools.start(zombie, BiomeCategory.of(level.getBiome(center)), level.dimension(), center,
				Map.of(heatSkin, 1.0F), 0L, PLAIN, GenePools.get(level.getServer()));
		// A small radius keeps the pool out of the other tests.
		pool.setRadius(3);
		try {
			var mob = EntityTypes.ZOMBIE.create(level, EntitySpawnReason.TRIGGERED);
			mob.snapTo(helper.absoluteVec(net.minecraft.world.phys.Vec3.atBottomCenterOf(new BlockPos(3, 1, 3))), 0.0F, 0.0F);
			Evolution.rollGenes(mob, level);
			CarriedGenes genes = mob.getAttached(ModAttachments.GENES);
			helper.assertTrue(genes != null && genes.genes().contains(heatSkin), "the zombie takes the gene of the local pool");
			pool.genes().setFrequency(heatSkin, 0.5F);
			Evolution.selectAt(level, EntityTypes.ZOMBIE, center, new DeathContext(level.damageSources().inFire(),
					java.util.Set.of()), false, true);
			helper.assertTrue(pool.genes().frequency(heatSkin) > 0.5F, "a fire death in the pool raises the gene there");
			helper.assertValueEqual(pool.count("all", level.getServer().overworld().getGameTime() / 24000L, 1), 1,
					"the pool counts the death");
			helper.assertTrue(pool.pressures(level.getServer().overworld().getGameTime() / 24000L, 1)
					.containsKey("originofspawns_test:test_heat"), "the pool counts the pressure of the death");
		} finally {
			pools.end(pool, GenePools.get(level.getServer()), false);
		}
		helper.succeed();
	}
}
