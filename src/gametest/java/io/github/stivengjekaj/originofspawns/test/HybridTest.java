package io.github.stivengjekaj.originofspawns.test;

import java.util.List;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.Hybrids;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

/**
 * Checks the hybrids of border biomes: the kin groups, and the gene of a kin species.
 */
public class HybridTest {
	@GameTest
	public void theKinGroupsOfTheDataLoad(GameTestHelper helper) {
		var level = helper.getLevel();
		helper.assertTrue(Hybrids.kinOf(level, EntityTypes.ZOMBIE).containsAll(List.of(EntityTypes.HUSK, EntityTypes.DROWNED)),
				"the zombie is kin of the husk and the drowned");
		helper.assertTrue(Hybrids.kinOf(level, EntityTypes.STRAY).containsAll(List.of(EntityTypes.SKELETON, EntityTypes.BOGGED,
				EntityTypes.PARCHED)), "the stray is kin of the other skeletons");
		helper.assertValueEqual(Hybrids.kinOf(level, EntityTypes.SPIDER), List.<EntityType<?>>of(EntityTypes.CAVE_SPIDER),
				"the spider is kin of the cave spider");
		helper.assertValueEqual(Hybrids.kinOf(level, EntityTypes.HOGLIN), List.<EntityType<?>>of(EntityTypes.ZOGLIN),
				"the hoglin is kin of the zoglin");
		helper.assertValueEqual(Hybrids.kinOf(level, EntityTypes.COW), List.<EntityType<?>>of(EntityTypes.MOOSHROOM),
				"the cow is kin of the mooshroom");
		helper.assertTrue(Hybrids.kinOf(level, EntityTypes.CREEPER).isEmpty(), "the creeper has no kin");
		helper.succeed();
	}

	@GameTest
	public void aHybridTakesOneGeneOfAKinSpeciesAndKeepsFiveGenesAtMost(GameTestHelper helper) {
		var level = helper.getLevel();
		var registry = level.registryAccess().lookupOrThrow(ModRegistries.GENE);
		var zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 1, 2));
		zombie.setAttached(ModAttachments.GENES, new CarriedGenes(List.of()));
		helper.assertTrue(Hybrids.makeHybrid(zombie, level, BiomeCategory.HOT, RandomSource.create(3L)), "the zombie is a hybrid");
		Identifier kin = zombie.getAttached(ModAttachments.HYBRID);
		helper.assertTrue(kin != null && (kin.getPath().equals("husk") || kin.getPath().equals("drowned")),
				"the hybrid names a kin species: " + kin);
		List<Identifier> genes = zombie.getAttached(ModAttachments.GENES).genes();
		helper.assertValueEqual(genes.size(), 1, "the hybrid has one new gene");
		helper.assertTrue(registry.getValue(genes.getFirst()).carriedBy(BuiltInRegistries.ENTITY_TYPE.getValue(kin)),
				"the gene comes from the kin species");

		var full = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(4, 1, 2));
		List<Identifier> five = Evolution.genesOf(registry, EntityTypes.ZOMBIE).stream()
				.map(entry -> entry.getKey().identifier()).filter(id -> !id.getPath().startsWith("test_")).sorted().limit(5).toList();
		full.setAttached(ModAttachments.GENES, Evolution.carry(level, full, five));
		Hybrids.makeHybrid(full, level, BiomeCategory.HOT, RandomSource.create(4L));
		List<Identifier> after = full.getAttached(ModAttachments.GENES).genes();
		helper.assertValueEqual(after.size(), 5, "the hybrid keeps 5 genes");
		helper.assertTrue(after.subList(0, 4).equals(five.subList(0, 4)), "the new gene takes the place of the last gene");
		helper.succeed();
	}

	@GameTest
	public void aSpeciesWithNoKinIsNeverAHybrid(GameTestHelper helper) {
		var creeper = helper.spawnWithNoFreeWill(EntityTypes.CREEPER, new BlockPos(2, 1, 2));
		creeper.setAttached(ModAttachments.GENES, new CarriedGenes(List.of()));
		helper.assertFalse(Hybrids.makeHybrid(creeper, helper.getLevel(), BiomeCategory.HOT, RandomSource.create(1L)),
				"a creeper has no kin species");
		helper.assertFalse(creeper.hasAttached(ModAttachments.HYBRID), "and no hybrid mark");
		helper.succeed();
	}
}
