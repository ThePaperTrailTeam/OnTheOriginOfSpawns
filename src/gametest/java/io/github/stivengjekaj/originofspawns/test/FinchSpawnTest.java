package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.registry.ModEntities;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;

/**
 * Checks where flocks of finches spawn: in their biomes, on grass, sand, and leaves, in the light.
 */
public class FinchSpawnTest {
	private static boolean spawns(GameTestHelper helper, String biome) {
		var registry = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
		Biome value = registry.getValueOrThrow(ResourceKey.create(Registries.BIOME, Identifier.withDefaultNamespace(biome)));
		var spawns = value.getAttributes().applyModifier(net.minecraft.world.attribute.EnvironmentAttributes.NATURAL_MOB_SPAWNS,
				net.minecraft.world.level.biome.MobSpawnSettings.EMPTY);
		return spawns.getMobsToSpawn(MobCategory.CREATURE).unwrap().stream()
				.anyMatch(entry -> entry.value().type() == ModEntities.FINCH);
	}

	@GameTest
	public void flocksSpawnInTheBiomesOfTheFinch(GameTestHelper helper) {
		for (String biome : java.util.List.of("plains", "forest", "savanna", "jungle", "windswept_hills", "desert", "badlands",
				"eroded_badlands", "wooded_badlands", "stony_peaks", "pale_garden")) {
			helper.assertTrue(spawns(helper, biome), "finches spawn in " + biome);
		}
		for (String biome : java.util.List.of("deep_ocean", "snowy_plains")) {
			helper.assertFalse(spawns(helper, biome), "finches do not spawn in " + biome);
		}
		helper.succeed();
	}

	@GameTest
	public void aFinchSpawnsOnGrassSandAndLeavesInTheLight(GameTestHelper helper) {
		var level = helper.getLevel();
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.GRASS_BLOCK);
		helper.setBlock(new BlockPos(3, 1, 1), Blocks.OAK_LEAVES);
		helper.setBlock(new BlockPos(5, 1, 1), Blocks.STONE);
		helper.setBlock(new BlockPos(1, 1, 3), Blocks.SAND);
		BlockPos grass = helper.absolutePos(new BlockPos(1, 2, 1));
		boolean light = level.getRawBrightness(grass, 0) > 8;
		helper.assertValueEqual(SpawnPlacements.checkSpawnRules(ModEntities.FINCH, level, EntitySpawnReason.NATURAL, grass,
				level.getRandom()), light, "on grass in the light");
		helper.assertValueEqual(SpawnPlacements.checkSpawnRules(ModEntities.FINCH, level, EntitySpawnReason.NATURAL,
				helper.absolutePos(new BlockPos(3, 2, 1)), level.getRandom()), light, "on leaves in the light");
		helper.assertValueEqual(SpawnPlacements.checkSpawnRules(ModEntities.FINCH, level, EntitySpawnReason.NATURAL,
				helper.absolutePos(new BlockPos(1, 2, 3)), level.getRandom()), light, "on sand in the light");
		helper.assertFalse(SpawnPlacements.checkSpawnRules(ModEntities.FINCH, level, EntitySpawnReason.NATURAL,
				helper.absolutePos(new BlockPos(5, 2, 1)), level.getRandom()), "never on stone");
		helper.succeed();
	}
}
