package io.github.stivengjekaj.originofspawns.test;

import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.LocalPool;
import io.github.stivengjekaj.originofspawns.evolution.LocalPools;
import io.github.stivengjekaj.originofspawns.finch.FinchPlaces;
import io.github.stivengjekaj.originofspawns.galapagos.Galapagos;
import io.github.stivengjekaj.originofspawns.galapagos.GalapagosLayout;
import io.github.stivengjekaj.originofspawns.galapagos.IsleKind;
import io.github.stivengjekaj.originofspawns.galapagos.IslePiece;
import io.github.stivengjekaj.originofspawns.galapagos.IslePools;
import io.github.stivengjekaj.originofspawns.galapagos.ModStructures;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;

/**
 * Checks the local pools of the isles of the Galapagos: they do not count against the most pools of a species, they
 * do not end, they decay 3 times as strongly, and the first mob on an isle starts the pool of its species there.
 */
public class IslePoolsTest {
	private static final Identifier ZOMBIE = Identifier.withDefaultNamespace("zombie");

	/**
	 * Plans a Galapagos at the place and puts its start in the chunks, as the world does when it makes the structure.
	 * The test places no block.
	 */
	static GalapagosLayout attach(ServerLevel level, BlockPos center, long seed) {
		ChunkPos start = ChunkPos.containing(center);
		GalapagosLayout layout = GalapagosLayout.plan(RandomSource.create(seed), start, center.getX(), center.getZ(),
				center.getY(), new GalapagosLayout.Ground() {
					@Override
					public int floor(int x, int z) {
						return center.getY() - 20;
					}

					@Override
					public boolean ocean(int x, int z) {
						return true;
					}
				}, level.getStructureTemplateManager());
		var structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValueOrThrow(ModStructures.GALAPAGOS_KEY);
		StructureStart structureStart = new StructureStart(structure, start, 0, new PiecesContainer(layout.pieces()));
		level.getChunk(start.x(), start.z()).setStartForStructure(structure, structureStart);
		BoundingBox box = structureStart.getBoundingBox();
		for (int x = SectionPos.blockToSectionCoord(box.minX()); x <= SectionPos.blockToSectionCoord(box.maxX()); x++) {
			for (int z = SectionPos.blockToSectionCoord(box.minZ()); z <= SectionPos.blockToSectionCoord(box.maxZ()); z++) {
				level.getChunk(x, z).addReferenceForStructure(structure, start.pack());
			}
		}
		return layout;
	}

	@GameTest
	public void theIslePoolsDoNotCountAgainstTheCap(GameTestHelper helper) {
		LocalPools locals = new LocalPools();
		GenePools pools = new GenePools();
		LocalPool.State plain = new LocalPool.State(0, Optional.empty(), 0);
		for (int each = 0; each < LocalPools.MAX_POOLS; each++) {
			locals.start(ZOMBIE, BiomeCategory.TEMPERATE, Level.OVERWORLD, new BlockPos(each * 500, 64, 0), Map.of(), 1L,
					plain, pools);
		}
		LocalPool isle = locals.start(ZOMBIE, BiomeCategory.TEMPERATE, Level.OVERWORLD, new BlockPos(0, 64, 9000), Map.of(),
				1L, LocalPool.State.isle("test_isle"), pools);
		helper.assertValueEqual(locals.pools(ZOMBIE).size(), LocalPools.MAX_POOLS + 1, "the isle pool is one more");
		locals.start(ZOMBIE, BiomeCategory.TEMPERATE, Level.OVERWORLD, new BlockPos(0, 64, -9000), Map.of(), 1L, plain, pools);
		helper.assertTrue(locals.pools(ZOMBIE).contains(isle), "a new plain pool ends a plain pool, not the isle pool");
		helper.assertValueEqual(locals.pools(ZOMBIE).size(), LocalPools.MAX_POOLS + 1, "still 8 plain pools and the isle");
		helper.succeed();
	}

	@GameTest
	public void anIslePoolDecaysThreeTimesAsStronglyAndDoesNotEnd(GameTestHelper helper) {
		LocalPools locals = new LocalPools();
		GenePools pools = new GenePools();
		Identifier gene = Identifier.fromNamespaceAndPath("originofspawns_test", "test_decay");
		LocalPool isle = locals.start(ZOMBIE, BiomeCategory.TEMPERATE, Level.OVERWORLD, BlockPos.ZERO, Map.of(gene, 0.5F), 1L,
				LocalPool.State.isle("test_isle"), pools);
		LocalPool plain = locals.start(ZOMBIE, BiomeCategory.TEMPERATE, Level.OVERWORLD, new BlockPos(2000, 0, 0),
				Map.of(gene, 0.5F), 1L, new LocalPool.State(0, Optional.empty(), 0), pools);
		locals.daily(2L, pools, id -> 0.01);
		helper.assertTrue(Math.abs(isle.genes().frequency(gene) - 0.5F * 0.97F) < 1.0E-5F, "the isle decays by 3%");
		helper.assertTrue(Math.abs(plain.genes().frequency(gene) - 0.5F * 0.99F) < 1.0E-5F, "a plain pool by 1%");
		locals.daily(1L + LocalPools.IDLE_DAYS + 5L, pools, id -> 0.0);
		helper.assertTrue(locals.pools().contains(isle), "the isle pool does not end with no deaths");
		helper.assertFalse(locals.pools().contains(plain), "the plain pool ends");
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void theFirstMobOnAnIsleStartsItsPool(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos center = helper.absolutePos(BlockPos.ZERO).offset(-4000, 30, 0);
		GalapagosLayout layout = attach(level, center, 21L);
		IslePiece rock = layout.pieces().stream().filter(piece -> piece instanceof IslePiece isle && isle.kind() == IsleKind.ROCK)
				.map(IslePiece.class::cast).findFirst().orElseThrow();
		BlockPos onRock = new BlockPos(rock.shape().centerX(), center.getY() + 4, rock.shape().centerZ());
		helper.assertValueEqual(Galapagos.isleAt(level, onRock, Galapagos.POOL_MARGIN).map(IslePiece::isleId),
				Optional.of(rock.isleId()), "the finder finds the rock isle");
		helper.assertValueEqual(FinchPlaces.isle(level, onRock).map(FinchPlaces.IsleRef::kind), Optional.of(IsleKind.ROCK),
				"the finches see the rock isle");
		BlockPos sea = new BlockPos(center.getX() + 200, center.getY(), center.getZ() + 200);
		helper.assertTrue(Galapagos.isleAt(level, sea, Galapagos.POOL_MARGIN).isEmpty(), "the open sea is no isle");
		LocalPools locals = LocalPools.get(level.getServer());
		helper.assertTrue(locals.isle(ZOMBIE, rock.isleId()).isEmpty(), "no pool before the first zombie");
		LocalPool pool = IslePools.ensure(level, ZOMBIE, EntityTypes.ZOMBIE, onRock).orElseThrow();
		try {
			helper.assertTrue(pool.isle(), "the pool belongs to the isle");
			helper.assertValueEqual(pool.radius(), rock.shape().maxRadius() + Galapagos.POOL_MARGIN,
					"the radius is the isle and 8 blocks more");
			long raised = pool.genes().frequencies().values().stream().filter(value -> value >= IslePools.RAISED_TO - 1.0E-6F)
					.count();
			helper.assertTrue(raised >= IslePools.RAISED_GENES, "3 genes start at 40%: " + raised);
			helper.assertTrue(IslePools.ensure(level, ZOMBIE, EntityTypes.ZOMBIE, onRock).orElseThrow() == pool,
					"the second zombie uses the same pool");
		} finally {
			locals.end(pool, GenePools.get(level.getServer()), false);
		}
		helper.succeed();
	}
}
