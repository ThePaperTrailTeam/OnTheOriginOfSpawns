package io.github.stivengjekaj.originofspawns.test;

import java.util.List;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.evolution.Hybrids;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.biome.Biomes;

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
		clearGenes(level, zombie);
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
		clearGenes(level, full);
		full.setAttached(ModAttachments.GENES, Evolution.carry(level, full, five));
		GeneEffects.applyAttributes(full, GeneEffects.sources(level.registryAccess(), full.getAttached(ModAttachments.GENES)));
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

	@GameTest
	public void aRealBorderOfTwoBiomesMakesHybrids(GameTestHelper helper) {
		var level = helper.getLevel();
		BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
		BlockPos point = pos.offset(Hybrids.BORDER_DISTANCE, 0, 0);
		var biomes = level.registryAccess().lookupOrThrow(Registries.BIOME);
		BiomeCategory own = BiomeCategory.of(level.getBiome(pos));
		var other = biomes.getOrThrow(own == BiomeCategory.HOT ? Biomes.SNOWY_PLAINS : Biomes.DESERT);
		BiomeCategory expected = BiomeCategory.of(other);
		helper.assertTrue(expected != own, "the second biome has another category");
		helper.assertTrue(Hybrids.border(level, pos).isEmpty(), "with one biome, no border");
		helper.assertValueEqual(countHybrids(level, pos), 0, "with no border, no hybrid");
		// The fill needs loaded chunks. The test fills and restores the biome in the same tick, so no other test sees it.
		level.getChunk(point);
		var before = level.getBiome(point);
		BlockPos from = point.offset(-4, -4, -4);
		BlockPos to = point.offset(4, 4, 4);
		try {
			helper.assertTrue(FillBiomeCommand.fill(level, from, to, other).left().isPresent(), "the biome fill works");
			helper.assertValueEqual(BiomeCategory.of(level.getBiome(pos)), own, "the biome at the mob stays");
			helper.assertValueEqual(Hybrids.border(level, pos).orElse(null), expected, "the border finds the second biome");
			int hybrids = countHybrids(level, pos);
			helper.assertTrue(hybrids > 0, "a spawn in the border makes hybrids: " + hybrids + " of " + SPAWNS);
			helper.assertTrue(hybrids < SPAWNS / 4, "only some spawns are hybrids: " + hybrids + " of " + SPAWNS);
		} finally {
			FillBiomeCommand.fill(level, from, to, before);
		}
		helper.succeed();
	}

	/**
	 * Removes the attribute changes of the genes that the mob rolled when it spawned. A test then sets other genes, and
	 * the old changes must not stay on the mob.
	 */
	static void clearGenes(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Mob mob) {
		CarriedGenes old = mob.getAttached(ModAttachments.GENES);
		if (old != null) {
			GeneEffects.removeAttributes(mob, GeneEffects.sources(level.registryAccess(), old));
		}
	}

	private static final int SPAWNS = 300;

	/**
	 * Makes new zombies at the place, through the real spawn path of hybrids, and counts the hybrids.
	 */
	private static int countHybrids(net.minecraft.server.level.ServerLevel level, BlockPos pos) {
		int hybrids = 0;
		for (int i = 0; i < SPAWNS; i++) {
			var zombie = EntityTypes.ZOMBIE.create(level, net.minecraft.world.entity.EntitySpawnReason.NATURAL);
			zombie.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(pos));
			zombie.setAttached(ModAttachments.GENES, new CarriedGenes(List.of()));
			Hybrids.onSpawn(zombie, level);
			if (zombie.hasAttached(ModAttachments.HYBRID)) {
				hybrids++;
			}
			zombie.discard();
		}
		return hybrids;
	}
}
