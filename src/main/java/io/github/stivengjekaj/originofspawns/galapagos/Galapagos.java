package io.github.stivengjekaj.originofspawns.galapagos;

import java.util.Optional;

import io.github.stivengjekaj.originofspawns.finch.FinchPlaces;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/**
 * Finds the isle of a Galapagos at a place.
 */
public final class Galapagos {
	/** The local pool of an isle reaches this many blocks past its edge. */
	public static final int POOL_MARGIN = 8;

	private Galapagos() {
	}

	public static void register() {
		FinchPlaces.setIsleFinder((level, pos) -> isleAt(level, pos, POOL_MARGIN)
				.map(isle -> new FinchPlaces.IsleRef(isle.isleId(), isle.kind())));
	}

	/**
	 * Returns the start of the Galapagos whose box holds the place, or empty.
	 */
	public static Optional<StructureStart> startAt(ServerLevel level, BlockPos pos) {
		Structure structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValue(ModStructures.GALAPAGOS_KEY);
		if (structure == null || !level.isLoaded(pos)) {
			return Optional.empty();
		}
		StructureStart start = level.structureManager().getStructureAt(pos, structure);
		return start.isValid() ? Optional.of(start) : Optional.empty();
	}

	/**
	 * Returns the isle whose area, with the margin past its edge, holds the column of the place.
	 */
	public static Optional<IslePiece> isleAt(ServerLevel level, BlockPos pos, int margin) {
		return startAt(level, pos).flatMap(start -> {
			IslePiece best = null;
			double nearest = Double.MAX_VALUE;
			for (StructurePiece piece : start.getPieces()) {
				if (piece instanceof IslePiece isle && isle.shape().holds(pos.getX(), pos.getZ(), margin)) {
					double distance = Math.hypot(pos.getX() - isle.shape().centerX(), pos.getZ() - isle.shape().centerZ());
					if (distance < nearest) {
						nearest = distance;
						best = isle;
					}
				}
			}
			return Optional.ofNullable(best);
		});
	}
}
