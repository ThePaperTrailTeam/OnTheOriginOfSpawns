package io.github.stivengjekaj.originofspawns.galapagos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.LocalPool;
import io.github.stivengjekaj.originofspawns.evolution.LocalPools;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;

/**
 * Starts the local pools of the isles of the Galapagos. A pool starts when the first mob of its species spawns or dies
 * on the isle. It starts from the category pool, with 3 random genes raised to 40%.
 */
public final class IslePools {
	/** The genes that a new isle pool raises. */
	public static final int RAISED_GENES = 3;
	/** The frequency of the raised genes. */
	public static final float RAISED_TO = 0.4F;

	private IslePools() {
	}

	/**
	 * Starts the pool of the species on the isle at the place, when the place is on an isle and the pool does not
	 * exist yet.
	 *
	 * @return the pool of the isle, or empty when the place is on no isle
	 */
	public static Optional<LocalPool> ensure(ServerLevel level, Identifier species, EntityType<?> type, BlockPos pos) {
		Optional<IslePiece> isle = Galapagos.isleAt(level, pos, Galapagos.POOL_MARGIN);
		// The pool scope global has no local pools. The zombies and the spiders of an isle use the global pool.
		if (isle.isEmpty() || io.github.stivengjekaj.originofspawns.evolution.PoolScopes.isGlobal(level.getServer())) {
			return Optional.empty();
		}
		LocalPools locals = LocalPools.get(level.getServer());
		Optional<LocalPool> existing = locals.isle(species, isle.get().isleId());
		if (existing.isPresent()) {
			return existing;
		}
		var registry = level.registryAccess().lookupOrThrow(ModRegistries.GENE);
		List<Identifier> genes = new ArrayList<>();
		Evolution.genesOf(registry, type).forEach(entry -> genes.add(entry.getKey().identifier()));
		BiomeCategory category = BiomeCategory.of(level.getBiome(pos));
		GenePools pools = GenePools.get(level.getServer());
		Map<Identifier, Float> table = new HashMap<>(pools.pool(species, category));
		RandomSource random = RandomSource.create(isle.get().isleId().hashCode() * 31L + species.hashCode());
		Collections.shuffle(genes, new java.util.Random(random.nextLong()));
		for (Identifier gene : genes.subList(0, Math.min(RAISED_GENES, genes.size()))) {
			table.merge(gene, RAISED_TO, Math::max);
		}
		IsleShape shape = isle.get().shape();
		LocalPool pool = locals.start(species, category, level.dimension(), new BlockPos(shape.centerX(), pos.getY(),
				shape.centerZ()), table, Evolution.today(level.getServer()), LocalPool.State.isle(isle.get().isleId()), pools);
		pool.setRadius(shape.maxRadius() + Galapagos.POOL_MARGIN);
		locals.changed();
		return Optional.of(pool);
	}
}
