package io.github.stivengjekaj.originofspawns.test;

import java.nio.file.Files;
import java.nio.file.Path;

import io.github.stivengjekaj.originofspawns.config.ServerOptions;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.BeakPools;
import io.github.stivengjekaj.originofspawns.galapagos.IsleKind;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;

/**
 * Checks the pool scope with pools of its own: the merge into one global pool with the weights of the deaths, the
 * one pool for each category, the split back with the saved copy, the finch beak pools, and the option file.
 */
public class PoolScopeTest {
	private static final Identifier SPECIES = Identifier.fromNamespaceAndPath("originofspawns_test", "scope_mob");
	private static final Identifier GENE = Identifier.fromNamespaceAndPath("originofspawns_test", "scope_gene");

	private static boolean near(float a, float b) {
		return Math.abs(a - b) < 1.0E-4F;
	}

	@GameTest
	public void theCategoryPoolsMergeWithTheWeightsOfTheirDeaths(GameTestHelper helper) {
		GenePools pools = new GenePools();
		pools.setFrequency(SPECIES, BiomeCategory.TEMPERATE, GENE, 0.2F);
		pools.setFrequency(SPECIES, BiomeCategory.HOT, GENE, 0.8F);
		// The temperate pool has 0 deaths (weight 1), the hot pool 2 deaths (weight 3).
		int merged = pools.toGlobal((species, category) -> category == BiomeCategory.HOT ? 3.0 : 1.0);
		helper.assertValueEqual(merged, 1, "1 species merged");
		helper.assertTrue(pools.isGlobal(), "the scope is global");
		float global = pools.frequency(SPECIES, BiomeCategory.COLD, GENE);
		helper.assertTrue(near(global, 0.65F), "the weighted mean is 0.65, not " + global);
		helper.assertTrue(pools.hasPool(SPECIES, BiomeCategory.NETHER), "each category uses the one pool");
		pools.setFrequency(SPECIES, BiomeCategory.NETHER, GENE, 0.5F);
		helper.assertTrue(near(pools.frequency(SPECIES, BiomeCategory.TEMPERATE, GENE), 0.5F),
				"a change in the Nether is a change in the overworld");
		helper.assertTrue(pools.pools().get(SPECIES).contains(BiomeCategory.NETHER), "the pool lists the Nether");
		pools.flow();
		helper.assertTrue(near(pools.frequency(SPECIES, BiomeCategory.HOT, GENE), 0.5F), "no gene flow in global");
		helper.succeed();
	}

	@GameTest
	public void theSplitUsesTheMeanOfTheSavedCopyAndTheGlobalPool(GameTestHelper helper) {
		GenePools pools = new GenePools();
		pools.setFrequency(SPECIES, BiomeCategory.TEMPERATE, GENE, 0.2F);
		pools.toGlobal((species, category) -> 1.0);
		pools.setFrequency(SPECIES, BiomeCategory.NETHER, GENE, 0.6F);
		helper.assertValueEqual(pools.toPerCategory(), 1, "1 species split");
		helper.assertFalse(pools.isGlobal(), "the scope is per category");
		helper.assertTrue(near(pools.frequency(SPECIES, BiomeCategory.TEMPERATE, GENE), 0.4F),
				"a category with a saved copy takes the mean: 0.4");
		helper.assertTrue(near(pools.frequency(SPECIES, BiomeCategory.NETHER, GENE), 0.6F),
				"a category with no saved copy takes the global pool");
		helper.succeed();
	}

	@GameTest
	public void theFinchBeakPoolsMergeAndTheIslesStay(GameTestHelper helper) {
		BeakPools beaks = new BeakPools();
		float isleVampire = beaks.isle("test_isle", IsleKind.ROCK).share(Beak.VAMPIRE);
		float hot = BeakPools.start(BiomeCategory.HOT).share(Beak.CACTUS);
		float cold = BeakPools.start(BiomeCategory.COLD).share(Beak.CACTUS);
		// Only the hot and the cold categories count.
		beaks.toGlobal(category -> category == BiomeCategory.HOT || category == BiomeCategory.COLD ? 1.0 : 0.0);
		helper.assertTrue(beaks.isGlobal(), "the beak pools are global");
		helper.assertTrue(beaks.category(BiomeCategory.WET) == beaks.category(BiomeCategory.END),
				"each category uses the one beak pool");
		helper.assertTrue(near(beaks.category(BiomeCategory.WET).share(Beak.CACTUS), (hot + cold) / 2.0F),
				"the global cactus share is the mean of hot and cold");
		helper.assertTrue(near(beaks.isle("test_isle", IsleKind.ROCK).share(Beak.VAMPIRE), isleVampire),
				"the isle pool keeps its Vampire Beak");
		beaks.daily();
		helper.assertTrue(beaks.isle("test_isle").isPresent(), "the isle pool stays after a day");
		beaks.toPerCategory();
		helper.assertFalse(beaks.isGlobal(), "the beak pools split again");
		helper.succeed();
	}

	@GameTest
	public void theOptionFileSetsTheScope(GameTestHelper helper) throws Exception {
		Path file = Files.createTempFile("originofspawns", ".properties");
		Path before = ServerOptions.file();
		try {
			ServerOptions.useFile(file);
			Files.writeString(file, "pool_scope=global\n");
			helper.assertValueEqual(ServerOptions.poolScope(), ServerOptions.PoolScope.GLOBAL, "global");
			Files.writeString(file, "pool_scope=everywhere\n");
			helper.assertValueEqual(ServerOptions.poolScope(), ServerOptions.PoolScope.PER_CATEGORY,
					"a wrong value gives per_category");
			ServerOptions.setPoolScope(ServerOptions.PoolScope.GLOBAL);
			helper.assertValueEqual(ServerOptions.poolScope(), ServerOptions.PoolScope.GLOBAL, "the file keeps the change");
		} finally {
			ServerOptions.useFile(before);
			Files.deleteIfExists(file);
		}
		helper.succeed();
	}
}
