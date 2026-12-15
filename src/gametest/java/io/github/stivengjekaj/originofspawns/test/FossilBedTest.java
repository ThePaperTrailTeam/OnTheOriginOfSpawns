package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.fossil.FossilBedFeature;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;

/**
 * Checks the fossil beds: a bed block goes only into sand with a solid block on each side, it holds the fossil bed
 * table, and the desert has its beds.
 */
public class FossilBedTest {
	@GameTest
	public void aBedBlockGoesOnlyInSandThatIsClosedOnEachSide(GameTestHelper helper) {
		for (BlockPos pos : BlockPos.betweenClosed(1, 1, 1, 5, 5, 5)) {
			helper.setBlock(pos, Blocks.SAND);
		}
		var level = helper.getLevel();
		var sand = HolderSet.direct(Blocks.SAND.builtInRegistryHolder(), Blocks.SANDSTONE.builtInRegistryHolder());
		BlockPos inside = helper.absolutePos(new BlockPos(3, 3, 3));
		helper.assertTrue(FossilBedFeature.place(level, inside, Blocks.SUSPICIOUS_SAND.defaultBlockState(), sand, 5L),
				"a closed sand block takes the bed");
		helper.assertTrue(level.getBlockState(inside).is(Blocks.SUSPICIOUS_SAND), "it is suspicious sand");
		var entity = (BrushableBlockEntity) level.getBlockEntity(inside);
		var tag = entity.saveWithoutMetadata(level.registryAccess());
		helper.assertValueEqual(tag.getStringOr("LootTable", ""), FossilBedFeature.TABLE.identifier().toString(),
				"with the fossil bed table");
		BlockPos edge = helper.absolutePos(new BlockPos(3, 5, 3));
		helper.assertFalse(FossilBedFeature.place(level, edge, Blocks.SUSPICIOUS_SAND.defaultBlockState(), sand, 5L),
				"a block with air above does not take it");
		helper.succeed();
	}

	@GameTest
	public void theDesertHasItsFossilBeds(GameTestHelper helper) {
		var registries = helper.getLevel().registryAccess();
		var placed = registries.lookupOrThrow(Registries.PLACED_FEATURE)
				.getOrThrow(ResourceKey.create(Registries.PLACED_FEATURE, OriginOfSpawns.id("fossil_bed_desert")));
		var desert = registries.lookupOrThrow(Registries.BIOME).getValueOrThrow(ResourceKey.create(Registries.BIOME,
				Identifier.withDefaultNamespace("desert")));
		helper.assertTrue(desert.getGenerationSettings().features().stream().anyMatch(step -> step.contains(placed)),
				"the desert places the fossil beds");
		var plains = registries.lookupOrThrow(Registries.BIOME).getValueOrThrow(ResourceKey.create(Registries.BIOME,
				Identifier.withDefaultNamespace("plains")));
		helper.assertFalse(plains.getGenerationSettings().features().stream().anyMatch(step -> step.contains(placed)),
				"the plains do not");
		helper.succeed();
	}
}
