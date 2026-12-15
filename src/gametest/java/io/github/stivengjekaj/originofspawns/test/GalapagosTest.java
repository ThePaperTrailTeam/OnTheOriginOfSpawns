package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.List;

import io.github.stivengjekaj.originofspawns.galapagos.GalapagosLayout;
import io.github.stivengjekaj.originofspawns.galapagos.GalapagosTemplatePiece;
import io.github.stivengjekaj.originofspawns.galapagos.IsleKind;
import io.github.stivengjekaj.originofspawns.galapagos.IslePiece;
import io.github.stivengjekaj.originofspawns.galapagos.IsleShape;
import io.github.stivengjekaj.originofspawns.galapagos.ModStructures;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

/**
 * Checks the Galapagos: the plan of its isles, the shape of an isle, and the camp with its chests.
 */
public class GalapagosTest {
	private static final GalapagosLayout.Ground OCEAN = new GalapagosLayout.Ground() {
		@Override
		public int floor(int x, int z) {
			return 40;
		}

		@Override
		public boolean ocean(int x, int z) {
			return true;
		}
	};

	private static List<IslePiece> isles(GalapagosLayout layout) {
		List<IslePiece> isles = new ArrayList<>();
		for (StructurePiece piece : layout.pieces()) {
			if (piece instanceof IslePiece isle) {
				isles.add(isle);
			}
		}
		return isles;
	}

	@GameTest
	public void aGalapagosNearACoastStillHasThreeToFiveIsles(GameTestHelper helper) {
		var templates = helper.getLevel().getStructureTemplateManager();
		// Land covers the east part of the place, from 40 blocks east of the center.
		var coast = new GalapagosLayout.Ground() {
			@Override
			public int floor(int x, int z) {
				return 40;
			}

			@Override
			public boolean ocean(int x, int z) {
				return x < 1608 + 40;
			}
		};
		int groups = 0;
		for (long seed = 1L; seed <= 300L; seed++) {
			GalapagosLayout layout = GalapagosLayout.plan(RandomSource.create(seed), new ChunkPos(100, 100), 1608, 1608, 63,
					coast, templates);
			if (layout == null) {
				continue;
			}
			groups++;
			int count = isles(layout).size();
			helper.assertTrue(count >= 3 && count <= 5, "seed " + seed + ": 3 to 5 isles, not " + count);
		}
		helper.assertTrue(groups >= 270, "an isle on land tries again, so most groups generate: " + groups + " of 300");
		helper.succeed();
	}

	@GameTest
	public void eachGalapagosHasAMainIslandARockIsleAndWaterBetweenTheIsles(GameTestHelper helper) {
		var templates = helper.getLevel().getStructureTemplateManager();
		for (long seed = 1L; seed <= 200L; seed++) {
			GalapagosLayout layout = GalapagosLayout.plan(RandomSource.create(seed), new ChunkPos(100, 100), 1608, 1608, 63,
					OCEAN, templates);
			helper.assertTrue(layout != null, "an ocean always gives a Galapagos");
			List<IslePiece> isles = isles(layout);
			helper.assertTrue(isles.size() >= 3 && isles.size() <= 5, "3 to 5 isles, not " + isles.size());
			helper.assertValueEqual(isles.stream().filter(isle -> isle.kind() == IsleKind.MAIN).count(), 1L, "one main island");
			helper.assertTrue(isles.stream().anyMatch(isle -> isle.kind() == IsleKind.ROCK), "a rock isle, for the vampire finch");
			for (int a = 0; a < isles.size(); a++) {
				IsleShape one = isles.get(a).shape();
				helper.assertTrue(Math.hypot(one.centerX() - 1608, one.centerZ() - 1608) + one.maxRadius()
						<= GalapagosLayout.MAX_REACH + 1, "seed " + seed + ": the isle stays in the square of 160 blocks");
				for (int b = a + 1; b < isles.size(); b++) {
					IsleShape two = isles.get(b).shape();
					double gap = Math.hypot(one.centerX() - two.centerX(), one.centerZ() - two.centerZ())
							- one.maxRadius() - two.maxRadius();
					helper.assertTrue(gap >= GalapagosLayout.WATER_GAP - 1, "seed " + seed + ": 12 blocks of water between "
							+ one.kind() + " and " + two.kind() + ", not " + gap);
				}
			}
			helper.assertTrue(layout.pieces().stream().anyMatch(piece -> piece instanceof GalapagosTemplatePiece camp
					&& camp.templateName().equals(GalapagosLayout.CAMP.toString())), "the main island has the camp");
		}
		helper.succeed();
	}

	@GameTest
	public void noGalapagosGrowsOutOfTheOcean(GameTestHelper helper) {
		var land = new GalapagosLayout.Ground() {
			@Override
			public int floor(int x, int z) {
				return 70;
			}

			@Override
			public boolean ocean(int x, int z) {
				return false;
			}
		};
		helper.assertTrue(GalapagosLayout.plan(RandomSource.create(3L), new ChunkPos(100, 100), 1608, 1608, 63, land,
				helper.getLevel().getStructureTemplateManager()) == null, "no Galapagos on land");
		helper.succeed();
	}

	@GameTest
	public void anIsleRisesFromTheBeachToItsTop(GameTestHelper helper) {
		IsleShape main = new IsleShape(IsleKind.MAIN, 0, 0, 22, 16, 3, 5L, Float.NaN, null);
		float top = main.heightAt(0, 0);
		helper.assertTrue(top >= 14.0F && top <= 18.0F, "the main island is 14 to 20 blocks high: " + top);
		float edge = main.edge(0.0);
		helper.assertTrue(main.heightAt((int) (edge - 1.0F), 0) <= 1.5F, "the beach is at the sea level: "
				+ main.heightAt((int) (edge - 1.0F), 0));
		helper.assertTrue(main.heightAt((int) (edge + 8.0F), 0) < 0.0F, "out from the edge the ground is under the sea");
		float half = main.heightAt((int) (edge * 0.75F), 0);
		helper.assertTrue(half < 8.0F, "the slope is gentle near the beach: " + half);
		IsleShape rock = new IsleShape(IsleKind.ROCK, 0, 0, 10, 10, 2, 7L, 0.0F, null);
		float cliff = rock.heightAt((int) (rock.edge(0.0) - 1.0F), 0);
		helper.assertTrue(cliff >= 4.0F, "the rock isle has a cliff of 4 blocks or more on one side: " + cliff);
		helper.succeed();
	}

	@GameTest(maxTicks = 400)
	public void theCampStandsOnTheMainIslandWithItsChests(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos base = helper.absolutePos(new BlockPos(0, 0, 0)).offset(3000, 0, 0);
		int sea = base.getY() + 30;
		var ground = new GalapagosLayout.Ground() {
			@Override
			public int floor(int x, int z) {
				return base.getY();
			}

			@Override
			public boolean ocean(int x, int z) {
				return true;
			}
		};
		GalapagosLayout layout = GalapagosLayout.plan(RandomSource.create(11L), ChunkPos.containing(base), base.getX(), base.getZ(),
				sea, ground, level.getStructureTemplateManager());
		GalapagosTemplatePiece camp = (GalapagosTemplatePiece) layout.pieces().stream()
				.filter(piece -> piece instanceof GalapagosTemplatePiece each && each.templateName().equals(GalapagosLayout.CAMP.toString()))
				.findFirst().orElseThrow();
		IslePiece main = isles(layout).stream().filter(isle -> isle.kind() == IsleKind.MAIN).findFirst().orElseThrow();
		BoundingBox box = camp.getBoundingBox();
		for (int chunkX = box.minX() >> 4; chunkX <= box.maxX() >> 4; chunkX++) {
			for (int chunkZ = box.minZ() >> 4; chunkZ <= box.maxZ() >> 4; chunkZ++) {
				ChunkPos chunk = new ChunkPos(chunkX, chunkZ);
				level.getChunk(chunkX, chunkZ);
				BoundingBox chunkBox = new BoundingBox(chunk.getMinBlockX(), level.getMinY(), chunk.getMinBlockZ(),
						chunk.getMaxBlockX(), level.getMaxY(), chunk.getMaxBlockZ());
				main.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(),
						chunkBox, chunk, base);
				camp.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(),
						chunkBox, chunk, base);
			}
		}
		List<String> tables = new ArrayList<>();
		for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
			if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container && container.getLootTable() != null) {
				tables.add(container.getLootTable().identifier().toString());
			}
		}
		helper.assertTrue(tables.contains("originofspawns:chests/galapagos_camp"), "the chest of field notes: " + tables);
		helper.assertTrue(tables.contains("originofspawns:chests/galapagos_supplies"), "the barrel of supplies: " + tables);
		BlockPos under = new BlockPos(box.getCenter().getX(), box.minY() - 1, box.getCenter().getZ());
		helper.assertFalse(level.getBlockState(under).isAir() || level.getBlockState(under).is(Blocks.WATER),
				"the camp stands on the ground of the isle: " + level.getBlockState(under));
		helper.assertTrue(level.registryAccess().lookupOrThrow(Registries.STRUCTURE).containsKey(ModStructures.GALAPAGOS_KEY),
				"the data pack has the Galapagos");
		helper.succeed();
	}

	@GameTest(maxTicks = 400)
	public void eachIsleGetsOneOrTwoFlocksOfFinches(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos base = helper.absolutePos(new BlockPos(0, 0, 0)).offset(0, 0, 3000);
		int sea = base.getY() + 30;
		var ground = new GalapagosLayout.Ground() {
			@Override
			public int floor(int x, int z) {
				return base.getY();
			}

			@Override
			public boolean ocean(int x, int z) {
				return true;
			}
		};
		GalapagosLayout layout = GalapagosLayout.plan(RandomSource.create(5L), ChunkPos.containing(base), base.getX(),
				base.getZ(), sea, ground, level.getStructureTemplateManager());
		IslePiece rock = isles(layout).stream().filter(isle -> isle.kind() == IsleKind.ROCK).findFirst().orElseThrow();
		BoundingBox box = rock.getBoundingBox();
		for (int chunkX = box.minX() >> 4; chunkX <= box.maxX() >> 4; chunkX++) {
			for (int chunkZ = box.minZ() >> 4; chunkZ <= box.maxZ() >> 4; chunkZ++) {
				ChunkPos chunk = new ChunkPos(chunkX, chunkZ);
				level.getChunk(chunkX, chunkZ);
				rock.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(),
						new BoundingBox(chunk.getMinBlockX(), level.getMinY(), chunk.getMinBlockZ(), chunk.getMaxBlockX(),
								level.getMaxY(), chunk.getMaxBlockZ()), chunk, base);
			}
		}
		var finches = level.getEntitiesOfClass(io.github.stivengjekaj.originofspawns.finch.Finch.class,
				new net.minecraft.world.phys.AABB(box.minX(), box.minY(), box.minZ(), box.maxX() + 1, box.maxY() + 1, box.maxZ() + 1));
		int flocks = rock.flocks().size();
		try {
			helper.assertTrue(flocks >= 1 && flocks <= 2, "1 or 2 flocks: " + flocks);
			helper.assertTrue(finches.size() >= 3 * flocks && finches.size() <= 6 * flocks,
					"3 to 6 finches in each flock: " + finches.size() + " in " + flocks);
			BlockPos top = new BlockPos(rock.shape().centerX(), IslePiece.topY(sea, rock.shape().heightAt(rock.shape().centerX(),
					rock.shape().centerZ())), rock.shape().centerZ());
			helper.assertFalse(level.getBlockState(top).isAir(), "the top of the rock isle is ground");
			long beds = BlockPos.betweenClosedStream(box).filter(pos -> level.getBlockState(pos).is(Blocks.SUSPICIOUS_SAND)).count();
			helper.assertTrue(beds >= 1 && beds <= 3, "the isle has a fossil bed of 1 to 3 blocks: " + beds);
			helper.assertTrue(top.getY() >= sea + 6, "the rock isle stands high over the sea: " + (top.getY() - sea)
					+ ", height " + rock.shape().height() + ", land " + rock.shape().heightAt(rock.shape().centerX(),
					rock.shape().centerZ()) + ", radius " + rock.shape().radius() + ", cliff " + rock.shape().cliffAngle());
		} finally {
			finches.forEach(net.minecraft.world.entity.Entity::discard);
		}
		helper.succeed();
	}
}
