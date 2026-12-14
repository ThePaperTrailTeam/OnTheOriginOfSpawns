package io.github.stivengjekaj.originofspawns.test;

import java.util.List;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.GameType;

public class SelectionTest {
	private static final Identifier SPECIES = Identifier.fromNamespaceAndPath("originofspawns_test", "species");
	private static final Identifier GENE = Identifier.fromNamespaceAndPath("originofspawns_test", "gene");
	private static final Identifier ZOMBIE = Identifier.withDefaultNamespace("zombie");
	private static final Identifier HEAT_SKIN = Identifier.fromNamespaceAndPath("originofspawns_test", "test_heat_skin");
	private static final Identifier CHASER = Identifier.fromNamespaceAndPath("originofspawns_test", "test_chaser");

	@GameTest
	public void eachDeathRaisesThePartOfTheGap(GameTestHelper helper) {
		GenePools pools = new GenePools();
		pools.select(SPECIES, BiomeCategory.HOT, GENE, 0.02F);
		helper.assertValueEqual(pools.frequency(SPECIES, BiomeCategory.HOT, GENE), 0.02F, "after one death");
		for (int i = 1; i < 50; i++) {
			pools.select(SPECIES, BiomeCategory.HOT, GENE, 0.02F);
		}
		float expected = (float) (1.0 - Math.pow(0.98, 50));
		helper.assertTrue(Math.abs(pools.frequency(SPECIES, BiomeCategory.HOT, GENE) - expected) < 0.0001F,
				"after 50 deaths, expected about " + expected);
		helper.succeed();
	}

	@GameTest
	public void decayLowersEachDay(GameTestHelper helper) {
		GenePools pools = new GenePools();
		pools.setFrequency(SPECIES, BiomeCategory.COLD, GENE, 0.5F);
		pools.decayTo(10L, id -> 0.01);
		helper.assertValueEqual(pools.frequency(SPECIES, BiomeCategory.COLD, GENE), 0.5F, "the first call only records");
		pools.decayTo(13L, id -> 0.01);
		float expected = (float) (0.5 * Math.pow(0.99, 3));
		helper.assertTrue(Math.abs(pools.frequency(SPECIES, BiomeCategory.COLD, GENE) - expected) < 0.0001F,
				"after 3 days, expected about " + expected);
		pools.decayTo(13L, id -> 0.01);
		helper.assertTrue(Math.abs(pools.frequency(SPECIES, BiomeCategory.COLD, GENE) - expected) < 0.0001F,
				"the same day does not decay again");
		helper.succeed();
	}

	@GameTest
	public void theDifficultySetsTheSpeedOfEvolution(GameTestHelper helper) {
		var speed = (java.util.function.BiFunction<net.minecraft.world.Difficulty, Integer, Float>)
				io.github.stivengjekaj.originofspawns.evolution.Evolution::speed;
		helper.assertValueEqual(speed.apply(net.minecraft.world.Difficulty.PEACEFUL, -1), 0.0F, "no evolution on Peaceful");
		helper.assertValueEqual(speed.apply(net.minecraft.world.Difficulty.EASY, -1), 0.5F, "half speed on Easy");
		helper.assertValueEqual(speed.apply(net.minecraft.world.Difficulty.NORMAL, -1), 1.0F, "full speed on Normal");
		helper.assertValueEqual(speed.apply(net.minecraft.world.Difficulty.HARD, -1), 1.5F, "1.5 times on Hard");
		helper.assertValueEqual(speed.apply(net.minecraft.world.Difficulty.PEACEFUL, 200), 2.0F, "the gamerule overrides");
		helper.assertValueEqual(speed.apply(net.minecraft.world.Difficulty.HARD, 0), 0.0F, "a gamerule of 0 stops it");
		helper.succeed();
	}

	@GameTest
	public void theEvolutionSpeedGameruleChangesEachSelection(GameTestHelper helper) {
		var rules = helper.getLevel().getGameRules();
		var server = helper.getLevel().getServer();
		var rule = io.github.stivengjekaj.originofspawns.registry.ModGameRules.EVOLUTION_SPEED;
		int before = rules.get(rule);
		GenePools pools = GenePools.get(server);
		BlockPos pos = new BlockPos(1, 1, 1);
		BiomeCategory category = BiomeCategory.of(helper.getLevel().getBiome(helper.absolutePos(pos)));
		try {
			rules.set(rule, 0, server);
			float heat = pools.frequency(ZOMBIE, category, HEAT_SKIN);
			plainZombie(helper, pos).hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
			helper.assertValueEqual(pools.frequency(ZOMBIE, category, HEAT_SKIN), heat, "no selection at speed 0");
			rules.set(rule, 200, server);
			plainZombie(helper, new BlockPos(3, 1, 3)).hurtServer(helper.getLevel(),
					helper.getLevel().damageSources().inFire(), 1000.0F);
			float expected = heat + 2.0F * rate(helper, HEAT_SKIN) * (1.0F - heat);
			helper.assertTrue(Math.abs(pools.frequency(ZOMBIE, category, HEAT_SKIN) - expected) < 0.0001F,
					"two times the rise at 200 percent");
		} finally {
			rules.set(rule, before, server);
		}
		helper.succeed();
	}

	@GameTest
	public void genesFlowBetweenNeighborPoolsEachDay(GameTestHelper helper) {
		Identifier other = Identifier.fromNamespaceAndPath("originofspawns_test", "other_gene");
		GenePools pools = new GenePools();
		pools.setFrequency(SPECIES, BiomeCategory.HOT, GENE, 1.0F);
		pools.setFrequency(SPECIES, BiomeCategory.TEMPERATE, other, 0.5F);
		pools.setFrequency(SPECIES, BiomeCategory.NETHER, other, 0.0F);
		pools.setFrequency(SPECIES, BiomeCategory.END, GENE, 0.25F);
		pools.decayTo(1L, id -> 0.0);
		pools.decayTo(2L, id -> 0.0);
		// Hot has two neighbor pools here: temperate and nether. Cold and wet do not exist, so they take no part.
		helper.assertTrue(Math.abs(pools.frequency(SPECIES, BiomeCategory.HOT, GENE) - 0.96F) < 0.0001F,
				"the hot gene moves 2% to the 0 of each of its two neighbors");
		helper.assertTrue(Math.abs(pools.frequency(SPECIES, BiomeCategory.TEMPERATE, GENE) - 0.02F) < 0.0001F,
				"the temperate pool gets 2% of the hot gene");
		helper.assertTrue(Math.abs(pools.frequency(SPECIES, BiomeCategory.NETHER, GENE) - 0.02F) < 0.0001F,
				"the nether pool gets 2% of the hot gene");
		helper.assertTrue(Math.abs(pools.frequency(SPECIES, BiomeCategory.HOT, other) - 0.01F) < 0.0001F,
				"the hot pool gets 2% of the temperate gene");
		helper.assertValueEqual(pools.frequency(SPECIES, BiomeCategory.END, GENE), 0.25F, "the End evolves alone");
		helper.assertValueEqual(pools.frequency(SPECIES, BiomeCategory.TEMPERATE, other), 0.49F, "it moves 2% to 0 in the hot pool");
		helper.succeed();
	}

	@GameTest
	public void theNeighborTableIsTheTableOfTheDesign(GameTestHelper helper) {
		helper.assertValueEqual(BiomeCategory.TEMPERATE.neighbors(), List.of(BiomeCategory.HOT, BiomeCategory.COLD, BiomeCategory.WET), "temperate");
		helper.assertValueEqual(BiomeCategory.HOT.neighbors(), List.of(BiomeCategory.TEMPERATE, BiomeCategory.WET, BiomeCategory.NETHER), "hot");
		helper.assertValueEqual(BiomeCategory.COLD.neighbors(), List.of(BiomeCategory.TEMPERATE, BiomeCategory.WET), "cold");
		helper.assertValueEqual(BiomeCategory.WET.neighbors(), List.of(BiomeCategory.TEMPERATE, BiomeCategory.HOT, BiomeCategory.COLD), "wet");
		helper.assertValueEqual(BiomeCategory.NETHER.neighbors(), List.of(BiomeCategory.HOT), "nether");
		helper.assertValueEqual(BiomeCategory.END.neighbors(), List.of(), "end");
		for (BiomeCategory category : BiomeCategory.values()) {
			for (BiomeCategory neighbor : category.neighbors()) {
				helper.assertTrue(neighbor.neighbors().contains(category), category + " and " + neighbor + " are neighbors both ways");
			}
		}
		helper.succeed();
	}

	@GameTest
	public void fireDeathRaisesTheFireGene(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 1, 1);
		Zombie zombie = plainZombie(helper, pos);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = BiomeCategory.of(helper.getLevel().getBiome(helper.absolutePos(pos)));
		float heatBefore = pools.frequency(ZOMBIE, category, HEAT_SKIN);
		float chaserBefore = pools.frequency(ZOMBIE, category, CHASER);

		zombie.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);

		helper.assertTrue(zombie.isDeadOrDying(), "the zombie died");
		helper.assertValueEqual(pools.frequency(ZOMBIE, category, HEAT_SKIN), heatBefore + rate(helper, HEAT_SKIN) * (1.0F - heatBefore),
				"fire gene");
		helper.assertValueEqual(pools.frequency(ZOMBIE, category, CHASER), chaserBefore, "unreached gene");
		helper.succeed();
	}

	@GameTest
	public void unreachedDeathRaisesTheChaseGene(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 1, 1);
		Zombie zombie = plainZombie(helper, pos);
		zombie.setTarget(helper.makeMockPlayer(GameType.SURVIVAL));
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = BiomeCategory.of(helper.getLevel().getBiome(helper.absolutePos(pos)));
		float chaserBefore = pools.frequency(ZOMBIE, category, CHASER);

		zombie.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1000.0F);

		helper.assertTrue(zombie.isDeadOrDying(), "the zombie died");
		helper.assertValueEqual(pools.frequency(ZOMBIE, category, CHASER), chaserBefore + rate(helper, CHASER) * (1.0F - chaserBefore),
				"unreached gene");
		helper.succeed();
	}

	private static Zombie plainZombie(GameTestHelper helper, BlockPos pos) {
		Zombie zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, pos);
		zombie.setAttached(ModAttachments.GENES, new CarriedGenes(List.of()));
		return zombie;
	}

	/**
	 * Returns the selection rate of the gene in the registry.
	 */
	static float rate(GameTestHelper helper, Identifier gene) {
		return helper.getLevel().registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE)
				.getValue(gene).selectionRate();
	}
}
