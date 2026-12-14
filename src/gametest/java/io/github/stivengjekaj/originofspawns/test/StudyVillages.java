package io.github.stivengjekaj.originofspawns.test;

import java.util.Optional;

import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.society.Studies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pools.LegacySinglePoolElement;

/**
 * Makes villages with the real village structures, as the world generation does, but in any biome.
 */
final class StudyVillages {
	private StudyVillages() {
	}

	/**
	 * Makes the pieces of a village of the type in the chunk, and places no block.
	 */
	static StructureStart generate(ServerLevel level, String type, ChunkPos chunk) {
		var structures = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
		var structure = structures.getOrThrow(ResourceKey.create(Registries.STRUCTURE,
				Identifier.withDefaultNamespace("village_" + type)));
		var source = level.getChunkSource();
		var generator = source.getGenerator();
		return structure.value().generate(structure, level.dimension(), level.registryAccess(), generator,
				generator.getBiomeSource(), source.randomState().createClimateSampler(SamplerContext.EMPTY_UNCACHED), source.randomState(),
				level.getStructureTemplateManager(), level.getSeed(), chunk, 0, level, biome -> true);
	}

	/**
	 * Returns the box of the study in the village, if the village has a study.
	 */
	static Optional<BoundingBox> study(StructureStart start, String type) {
		Identifier template = Studies.template(type);
		return start.getPieces().stream()
				.filter(piece -> piece instanceof PoolElementStructurePiece pool
						&& pool.getElement() instanceof LegacySinglePoolElement element
						&& element.getTemplateLocation().equals(template))
				.map(piece -> piece.getBoundingBox()).findFirst();
	}

	/**
	 * Places all the pieces of the village in the world, as the command /place structure does.
	 */
	static void place(ServerLevel level, StructureStart start) {
		BoundingBox box = start.getBoundingBox();
		int minX = SectionPos.blockToSectionCoord(box.minX());
		int minZ = SectionPos.blockToSectionCoord(box.minZ());
		int maxX = SectionPos.blockToSectionCoord(box.maxX());
		int maxZ = SectionPos.blockToSectionCoord(box.maxZ());
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				ChunkPos chunk = new ChunkPos(x, z);
				level.getChunk(x, z);
				start.placeInChunk(level, level.structureManager(), level.getChunkSource().getGenerator(),
						level.getRandom(), new BoundingBox(chunk.getMinBlockX(), level.getMinY(), chunk.getMinBlockZ(),
								chunk.getMaxBlockX(), level.getMaxY(), chunk.getMaxBlockZ()), chunk);
			}
		}
	}

	/**
	 * Returns the desk in the box.
	 */
	static Optional<BlockPos> desk(ServerLevel level, BoundingBox box) {
		return BlockPos.betweenClosedStream(box).filter(pos -> level.getBlockState(pos).is(ModBlocks.DESK))
				.map(BlockPos::immutable).findFirst();
	}
}
