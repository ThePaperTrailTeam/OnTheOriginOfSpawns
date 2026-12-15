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
		// The wreck is 53 blocks high, so its box can reach the terrain and the sea of the test world. The box starts
		// empty, so that each block in it comes from the template.
		for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
			level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
		}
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
	public void theSternOfTheWreckLooksToTheBeach(GameTestHelper helper) {
		helper.assertValueEqual(GalapagosLayout.facing(Math.PI / 2.0), Rotation.NONE, "the layout turns +z to the beach");
		// The stern is at +x in the template.
		BlockPos stern = new BlockPos(1, 0, 0);
		double[] angles = {0.0, Math.PI / 2.0, Math.PI, -Math.PI / 2.0};
		BlockPos[] beaches = {new BlockPos(1, 0, 0), new BlockPos(0, 0, 1), new BlockPos(-1, 0, 0), new BlockPos(0, 0, -1)};
		for (int i = 0; i < angles.length; i++) {
			helper.assertValueEqual(StructureTemplate.transform(stern, Mirror.NONE, BeagleStructure.sternFacing(angles[i]),
					BlockPos.ZERO), beaches[i], "the stern turns to a beach at " + beaches[i]);
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 400)
	public void theWreckLiesUnderTheSeaWithItsFourChests(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos center = helper.absolutePos(BlockPos.ZERO).offset(0, 20, -3000);
		// A flat floor with 7 blocks of water: row 16 of the template stands on the floor.
		int floor = center.getY() + BeagleStructure.FLOOR_ROW;
		int sea = floor + BeagleStructure.DEPTH;
		var piece = new GalapagosTemplatePiece(level.getStructureTemplateManager(), BeagleStructure.WRECK, center,
				floor - BeagleStructure.FLOOR_ROW, Rotation.CLOCKWISE_90, sea);
		place(level, piece, center);
		BoundingBox box = piece.getBoundingBox();
		helper.assertValueEqual(box.minY() + BeagleStructure.FLOOR_ROW, floor, "row 16 stands on the floor");
		int above = 0;
		boolean captainDry = false;
		boolean supplyWet = false;
		List<String> tables = new ArrayList<>();
		int water = 0;
		int captain = 0;
		for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
			if (level.getBlockState(pos).is(Blocks.WATER)) {
				water++;
				if (pos.getY() >= sea) {
					above++;
				}
			}
			if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container && container.getLootTable() != null) {
				String table = container.getLootTable().identifier().toString();
				tables.add(table);
				boolean wet = level.getBlockState(pos).getValueOrElse(
						net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false);
				if (table.equals("originofspawns:chests/beagle_captain")) {
					captain++;
					captainDry = !wet;
				}
				if (table.equals("originofspawns:chests/beagle_supply") && wet && pos.getY() < sea) {
					supplyWet = true;
				}
			}
		}
		helper.assertValueEqual(tables.size(), 4, "4 chests: " + tables);
		helper.assertValueEqual(captain, 1, "one captain's chest");
		helper.assertTrue(tables.contains("originofspawns:chests/beagle_map"), "the map chest");
		helper.assertValueEqual(tables.stream().filter("originofspawns:chests/beagle_supply"::equals).count(), 2L,
				"2 supply chests");
		helper.assertTrue(water > 100, "the template keeps its water: " + water);
		helper.assertTrue(captainDry, "the captain's chest is dry");
		helper.assertTrue(supplyWet, "the supply chest of the fore hold is under the water");
		helper.assertValueEqual(above, 0, "no water of the template stands over the sea level");
		helper.assertTrue(level.registryAccess().lookupOrThrow(Registries.STRUCTURE).containsKey(ModStructures.BEAGLE_KEY),
				"the data pack has the Beagle");
		helper.succeed();
	}

	@GameTest
	public void theWreckRestsOnTheFloorAtMostSevenBlocksUnderTheSea(GameTestHelper helper) {
		var templates = helper.getLevel().getStructureTemplateManager();
		int sea = 63;
		int row = BeagleStructure.FLOOR_ROW;
		helper.assertValueEqual(BeagleStructure.restY(templates, (x, z) -> sea - 4, 0, 0, sea, Rotation.NONE), sea - 4 - row,
				"in 4 blocks of water, row 16 stands on the floor and the rows under it go into the sand");
		helper.assertValueEqual(BeagleStructure.restY(templates, (x, z) -> sea - 12, 0, 0, sea, Rotation.NONE),
				sea - BeagleStructure.DEPTH - row, "in deep water the floor row goes no deeper than 7 blocks");
		// The hull meets the floor at template x 18 to 23. A floor 3 blocks higher under x 23 lifts the wreck.
		int high = 23 - io.github.stivengjekaj.originofspawns.galapagos.GalapagosTemplatePiece.pivot(templates,
				BeagleStructure.WRECK).getX();
		helper.assertValueEqual(BeagleStructure.restY(templates, (x, z) -> sea - 9 + (x >= high ? 3 : 0), 0, 0, sea,
				Rotation.NONE), sea - 6 - row, "on a slope the floor row rests on the highest floor under the hull");
		helper.succeed();
	}

	@GameTest(maxTicks = 400)
	public void aWreckInShallowWaterPoursNoWaterAboveTheSea(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos center = helper.absolutePos(BlockPos.ZERO).offset(0, 20, -3400);
		// The test sea is 4 blocks over the floor row, as in the shallowest water of a wreck.
		int sea = center.getY() + BeagleStructure.FLOOR_ROW + BeagleStructure.MIN_WATER;
		var piece = new GalapagosTemplatePiece(level.getStructureTemplateManager(), BeagleStructure.WRECK, center,
				center.getY(), Rotation.NONE, sea);
		place(level, piece, center);
		BoundingBox box = piece.getBoundingBox();
		int above = 0;
		int below = 0;
		List<String> where = new ArrayList<>();
		for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
			if (level.getBlockState(pos).is(Blocks.WATER)) {
				if (pos.getY() >= sea) {
					above++;
					if (where.size() < 6) {
						where.add((pos.getX() - box.minX()) + "," + (pos.getY() - box.minY()) + "," + (pos.getZ() - box.minZ())
								+ " " + level.getBlockState(pos));
					}
				} else {
					below++;
				}
			}
		}
		helper.assertTrue(above == 0, "no water of the wreck at or above the sea level: " + above + " at " + where);
		helper.assertTrue(below > 20, "the wreck keeps its water under the sea: " + below);
		helper.succeed();
	}
}
