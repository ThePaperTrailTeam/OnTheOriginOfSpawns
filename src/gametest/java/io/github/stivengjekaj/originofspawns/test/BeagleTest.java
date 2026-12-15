package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.List;

import io.github.stivengjekaj.originofspawns.galapagos.BeagleStructure;
import io.github.stivengjekaj.originofspawns.galapagos.GalapagosLayout;
import io.github.stivengjekaj.originofspawns.galapagos.GalapagosTemplatePiece;
import io.github.stivengjekaj.originofspawns.galapagos.ModStructures;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * Checks the Beagle: the wreck keeps its water, its air, and all its hull, it rests on the floor at most 7 blocks under
 * the sea, its deck looks to the beach, and its 4 chests have their loot tables.
 */
public class BeagleTest {
	/**
	 * Places a piece in all the chunks of its box, as the world does.
	 */
	static void place(ServerLevel level, GalapagosTemplatePiece piece, BlockPos reference) {
		BoundingBox box = piece.getBoundingBox();
		for (int chunkX = box.minX() >> 4; chunkX <= box.maxX() >> 4; chunkX++) {
			for (int chunkZ = box.minZ() >> 4; chunkZ <= box.maxZ() >> 4; chunkZ++) {
				ChunkPos chunk = new ChunkPos(chunkX, chunkZ);
				level.getChunk(chunkX, chunkZ);
				piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(),
						new BoundingBox(chunk.getMinBlockX(), level.getMinY(), chunk.getMinBlockZ(), chunk.getMaxBlockX(),
								level.getMaxY(), chunk.getMaxBlockZ()), chunk, reference);
			}
		}
	}

	@GameTest
	public void theDeckOfTheWreckLooksToTheBeach(GameTestHelper helper) {
		helper.assertValueEqual(GalapagosLayout.facing(Math.PI / 2.0), Rotation.NONE, "a beach to +z keeps the template");
		helper.assertValueEqual(GalapagosLayout.facing(-Math.PI / 2.0), Rotation.CLOCKWISE_180, "a beach to -z");
		BlockPos front = new BlockPos(0, 0, 1);
		helper.assertValueEqual(StructureTemplate.transform(front, Mirror.NONE, GalapagosLayout.facing(0.0), BlockPos.ZERO),
				new BlockPos(1, 0, 0), "the front turns to a beach at +x");
		helper.assertValueEqual(StructureTemplate.transform(front, Mirror.NONE, GalapagosLayout.facing(Math.PI), BlockPos.ZERO),
				new BlockPos(-1, 0, 0), "the front turns to a beach at -x");
		helper.succeed();
	}

	@GameTest(maxTicks = 400)
	public void theWreckLiesUnderTheSeaWithItsFourChests(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos center = helper.absolutePos(BlockPos.ZERO).offset(0, 20, -3000);
		int sea = center.getY() + BeagleStructure.DEPTH;
		var piece = new GalapagosTemplatePiece(level.getStructureTemplateManager(), BeagleStructure.WRECK, center,
				sea - BeagleStructure.DEPTH, Rotation.CLOCKWISE_90, sea);
		place(level, piece, center);
		BoundingBox box = piece.getBoundingBox();
		helper.assertValueEqual(box.minY(), sea - BeagleStructure.DEPTH, "the bottom row is 7 blocks under the sea");
		List<String> tables = new ArrayList<>();
		int water = 0;
		int captain = 0;
		for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
			if (level.getBlockState(pos).is(Blocks.WATER)) {
				water++;
			}
			if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container && container.getLootTable() != null) {
				String table = container.getLootTable().identifier().toString();
				tables.add(table);
				if (table.equals("originofspawns:chests/beagle_captain")) {
					captain++;
				}
			}
		}
		helper.assertValueEqual(tables.size(), 4, "4 chests: " + tables);
		helper.assertValueEqual(captain, 1, "one captain's chest");
		helper.assertTrue(tables.contains("originofspawns:chests/beagle_map"), "the map chest");
		helper.assertValueEqual(tables.stream().filter("originofspawns:chests/beagle_supply"::equals).count(), 2L,
				"2 supply chests");
		helper.assertTrue(water > 100, "the template keeps its water: " + water);
		helper.assertTrue(level.registryAccess().lookupOrThrow(Registries.STRUCTURE).containsKey(ModStructures.BEAGLE_KEY),
				"the data pack has the Beagle");
		helper.succeed();
	}

	@GameTest
	public void theWreckRestsOnTheFloorAtMostSevenBlocksUnderTheSea(GameTestHelper helper) {
		var templates = helper.getLevel().getStructureTemplateManager();
		int sea = 63;
		helper.assertValueEqual(BeagleStructure.restY(templates, (x, z) -> sea - 4, 0, 0, sea, Rotation.NONE), sea - 4,
				"in 4 blocks of water the hull rests on the floor, not in it");
		helper.assertValueEqual(BeagleStructure.restY(templates, (x, z) -> sea - 12, 0, 0, sea, Rotation.NONE),
				sea - BeagleStructure.DEPTH, "in deep water the hull goes no deeper than 7 blocks");
		helper.assertValueEqual(BeagleStructure.restY(templates, (x, z) -> sea - 9 + (x > 10 ? 3 : 0), 0, 0, sea,
				Rotation.NONE), sea - 6, "on a slope the hull rests on the highest floor under it");
		helper.succeed();
	}

	@GameTest(maxTicks = 400)
	public void aWreckInShallowWaterPoursNoWaterAboveTheSea(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos center = helper.absolutePos(BlockPos.ZERO).offset(0, 20, -3400);
		// The test sea is 4 blocks over the bottom row, as in shallow water.
		int sea = center.getY() + 4;
		var piece = new GalapagosTemplatePiece(level.getStructureTemplateManager(), BeagleStructure.WRECK, center,
				center.getY(), Rotation.NONE, sea);
		place(level, piece, center);
		BoundingBox box = piece.getBoundingBox();
		int above = 0;
		int below = 0;
		for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
			if (level.getBlockState(pos).is(Blocks.WATER)) {
				if (pos.getY() >= sea) {
					above++;
				} else {
					below++;
				}
			}
		}
		helper.assertValueEqual(above, 0, "no water of the wreck at or above the sea level");
		helper.assertTrue(below > 20, "the wreck keeps its water under the sea: " + below);
		helper.succeed();
	}
}
