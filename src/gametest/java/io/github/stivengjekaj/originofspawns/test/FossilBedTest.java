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

	@GameTest
	public void aVanillaFossilGetsGravelWithTheOldestFossils(GameTestHelper helper) {
		var level = helper.getLevel();
		for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(6, 7, 6))) {
			helper.setBlock(pos, Blocks.STONE);
		}
		BlockPos center = helper.absolutePos(new BlockPos(3, 4, 3));
		var bones = net.minecraft.world.level.levelgen.structure.BoundingBox.fromCorners(center, center);
		var allowed = net.minecraft.world.level.levelgen.structure.BoundingBox.fromCorners(
				helper.absolutePos(new BlockPos(1, 2, 1)), helper.absolutePos(new BlockPos(5, 6, 5)));
		int placed = io.github.stivengjekaj.originofspawns.fossil.OldFossilBeds.around(level, bones, allowed,
				net.minecraft.util.RandomSource.create(4L));
		helper.assertTrue(placed >= 2 && placed <= 4, "2 to 4 blocks of gravel, not " + placed);
		int found = 0;
		for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(1, 2, 1), new BlockPos(5, 6, 5))) {
			if (helper.getBlockState(pos).is(Blocks.SUSPICIOUS_GRAVEL)) {
				found++;
				var entity = (BrushableBlockEntity) helper.getBlockEntity(pos, BrushableBlockEntity.class);
				helper.assertValueEqual(entity.saveWithoutMetadata(level.registryAccess()).getStringOr("LootTable", ""),
						"originofspawns:archaeology/old_fossil_bed", "the gravel has the table of the oldest fossils");
			}
		}
		helper.assertValueEqual(found, placed, "the gravel is round the bones");
		var entries = new java.util.ArrayList<io.github.stivengjekaj.originofspawns.fossil.FossilEntry>();
		for (long day = 0; day < 9; day++) {
			entries.add(new io.github.stivengjekaj.originofspawns.fossil.FossilEntry(day,
					io.github.stivengjekaj.originofspawns.fossil.FossilKind.COMMON, java.util.List.of(),
					io.github.stivengjekaj.originofspawns.evolution.FamilyResult.NEUTRAL, java.util.Optional.empty(),
					java.util.Optional.empty()));
		}
		var random = net.minecraft.util.RandomSource.create(9L);
		for (int roll = 0; roll < 200; roll++) {
			long day = io.github.stivengjekaj.originofspawns.fossil.FossilPicker.pickEntry(entries,
					io.github.stivengjekaj.originofspawns.fossil.FossilPicker.OLDEST, random).orElseThrow().day();
			helper.assertTrue(day < 3, "only the oldest third, not day " + day);
		}
		helper.succeed();
	}
}
