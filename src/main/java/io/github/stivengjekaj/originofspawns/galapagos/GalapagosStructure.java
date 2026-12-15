package io.github.stivengjekaj.originofspawns.galapagos;

import java.util.Optional;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * The Galapagos: a group of 3 to 5 small isles in a deep ocean, 1,000 blocks or more from the world spawn.
 */
public class GalapagosStructure extends Structure {
	public static final MapCodec<GalapagosStructure> CODEC = simpleCodec(GalapagosStructure::new);
	/** The center of a Galapagos is at least this far from the world spawn, near the origin of the world. */
	public static final int MIN_SPAWN_DISTANCE = 1000;

	public GalapagosStructure(StructureSettings settings) {
		super(settings);
	}

	@Override
	public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		ChunkPos chunk = context.chunkPos();
		int x = chunk.getMiddleBlockX();
		int z = chunk.getMiddleBlockZ();
		if ((long) x * x + (long) z * z < (long) MIN_SPAWN_DISTANCE * MIN_SPAWN_DISTANCE) {
			return Optional.empty();
		}
		int sea = context.chunkGenerator().getSeaLevel();
		GalapagosLayout.Ground ground = new GalapagosLayout.Ground() {
			@Override
			public int floor(int blockX, int blockZ) {
				return context.chunkGenerator().getBaseHeight(blockX, blockZ, Heightmap.Types.OCEAN_FLOOR_WG,
						context.heightAccessor(), context.randomState());
			}

			@Override
			public boolean ocean(int blockX, int blockZ) {
				return context.biomeResolver().getNoiseBiome(QuartPos.fromBlock(blockX), QuartPos.fromBlock(sea),
						QuartPos.fromBlock(blockZ)).is(BiomeTags.IS_OCEAN);
			}
		};
		GalapagosLayout layout = GalapagosLayout.plan(context.random(), chunk, x, z, sea, ground,
				context.structureTemplateManager());
		if (layout == null) {
			return Optional.empty();
		}
		return Optional.of(new GenerationStub(new BlockPos(x, sea, z), layout::addPieces));
	}

	@Override
	public StructureType<?> type() {
		return ModStructures.GALAPAGOS;
	}
}
