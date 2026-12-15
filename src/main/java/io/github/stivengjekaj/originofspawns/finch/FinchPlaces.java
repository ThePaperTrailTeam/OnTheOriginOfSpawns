package io.github.stivengjekaj.originofspawns.finch;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.galapagos.IsleKind;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * Finds the beak pool and the fitting beaks of a place. A place on an isle of a Galapagos uses the pool of the isle.
 * Another place uses the pool of its biome category.
 */
public final class FinchPlaces {
	/**
	 * An isle of a Galapagos: its id in the beak pools and its kind.
	 */
	public record IsleRef(String id, IsleKind kind) {
	}

	/**
	 * Finds the isle at a place. The Galapagos sets it, so that this class does not depend on the structure.
	 */
	public interface IsleFinder {
		Optional<IsleRef> at(ServerLevel level, BlockPos pos);
	}

	private static IsleFinder finder = (level, pos) -> Optional.empty();

	private FinchPlaces() {
	}

	public static void setIsleFinder(IsleFinder isleFinder) {
		finder = isleFinder;
	}

	public static IsleFinder isleFinder() {
		return finder;
	}

	public static Optional<IsleRef> isle(ServerLevel level, BlockPos pos) {
		return finder.at(level, pos);
	}

	/**
	 * Returns the beak pool of the place.
	 */
	public static BeakShares pool(ServerLevel level, BlockPos pos) {
		BeakPools pools = BeakPools.get(level.getServer());
		return isle(level, pos).map(isle -> pools.isle(isle.id(), isle.kind()))
				.orElseGet(() -> pools.category(BiomeCategory.of(level.getBiome(pos))));
	}

	/**
	 * Returns the beaks that fit the place.
	 */
	public static List<Beak> fitting(ServerLevel level, BlockPos pos) {
		Optional<IsleRef> isle = isle(level, pos);
		if (isle.isPresent()) {
			return Arrays.stream(Beak.values()).filter(beak -> beak.fits(isle.get().kind())).toList();
		}
		var biome = level.getBiome(pos);
		return Arrays.stream(Beak.values()).filter(beak -> beak.fits(biome)).toList();
	}

	/**
	 * Returns the speed of the pool of the place: 3 times faster on the Galapagos.
	 */
	public static float speedMultiplier(ServerLevel level, BlockPos pos) {
		return isle(level, pos).isPresent() ? BeakPools.ISLE_SPEED : 1.0F;
	}
}
