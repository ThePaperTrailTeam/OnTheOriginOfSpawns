package io.github.stivengjekaj.originofspawns.evolution;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.notebook.WorldHistory;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;

/**
 * Genetic drift: a small population changes by chance, with no pressure. A pool of a category with few deaths drifts a
 * little each day, and a local pool drifts each day by more.
 */
public final class Drift {
	/** A category pool with fewer deaths than this in 3 days drifts. */
	public static final int FEW_DEATHS = 15;
	/** The largest step of a category pool, as a frequency. */
	public static final float CATEGORY_STEP = 0.01F;
	/** The largest step of a local pool, as a frequency. */
	public static final float LOCAL_STEP = 0.02F;
	/** The chance that a gene at 0 moves up. */
	public static final float FROM_ZERO = 0.1F;
	/** A gene that drift alone takes past this frequency gets a line in the world history. */
	public static final float COMMON = 0.25F;

	private Drift() {
	}

	/**
	 * Returns the random source of a pool on a day, from the world seed, the species, the pool, and the day. Thus, a
	 * run can repeat.
	 */
	public static RandomSource random(long seed, PopulationEvents.PoolRef pool, long day) {
		long hash = seed;
		hash = hash * 31L + pool.species().hashCode();
		hash = hash * 31L + pool.category().ordinal();
		hash = hash * 31L + pool.local();
		hash = hash * 31L + day;
		// The mix spreads near hashes apart, so the days do not start with near values.
		hash ^= hash >>> 33;
		hash *= 0xff51afd7ed558ccdL;
		hash ^= hash >>> 33;
		hash *= 0xc4ceb9fe1a85ec53L;
		hash ^= hash >>> 33;
		return RandomSource.create(hash);
	}

	/**
	 * Moves each gene of the table by a random amount up to the step. A gene at 0 moves up only with a chance of
	 * {@link #FROM_ZERO}.
	 *
	 * @return the genes that the drift took past {@link #COMMON}
	 */
	public static List<Identifier> drift(Map<Identifier, Float> table, Set<Identifier> genes, float step,
			RandomSource random, BiConsumer<Identifier, Float> set) {
		Set<Identifier> all = new HashSet<>(table.keySet());
		all.addAll(genes);
		List<Identifier> sorted = all.stream().sorted().toList();
		List<Identifier> common = new java.util.ArrayList<>();
		for (Identifier gene : sorted) {
			float before = table.getOrDefault(gene, 0.0F);
			float amount = (random.nextFloat() * 2.0F - 1.0F) * step;
			float after;
			if (before <= 0.0F) {
				after = random.nextFloat() < FROM_ZERO ? Math.abs(amount) : 0.0F;
			} else {
				after = Math.max(0.0F, Math.min(1.0F, before + amount));
			}
			if (after != before) {
				set.accept(gene, after);
			}
			if (before < COMMON && after >= COMMON) {
				common.add(gene);
			}
		}
		return common;
	}

	/**
	 * Runs the drift of one day: each category pool with few deaths, and each local pool.
	 */
	public static void daily(MinecraftServer server, GenePools pools, LocalPools locals, PopulationEvents events, long day) {
		Registry<Gene> registry = server.registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE);
		long seed = server.overworld().getSeed();
		for (Map.Entry<Identifier, java.util.Set<BiomeCategory>> entry : pools.pools().entrySet()) {
			Identifier species = entry.getKey();
			Set<Identifier> genes = speciesGenes(registry, species);
			for (BiomeCategory category : entry.getValue()) {
				PopulationEvents.PoolRef ref = PopulationEvents.PoolRef.of(species, category);
				if (events.deaths(ref, day - 1L) >= FEW_DEATHS) {
					continue;
				}
				float step = CATEGORY_STEP * (events.bottleneck(ref, day).isPresent() ? 2.0F : 1.0F);
				List<Identifier> common = drift(pools.pool(species, category), genes, step, random(seed, ref, day),
						(gene, frequency) -> pools.setFrequency(species, category, gene, frequency));
				events.markDrift(ref, day);
				record(server, ref, Optional.empty(), common, day);
			}
		}
		for (LocalPool pool : locals.pools()) {
			PopulationEvents.PoolRef ref = PopulationEvents.PoolRef.of(pool);
			float step = LOCAL_STEP * pool.speed() * (events.bottleneck(ref, day).isPresent() ? 2.0F : 1.0F);
			List<Identifier> common = drift(Map.copyOf(pool.genes().frequencies()), speciesGenes(registry, pool.species()),
					step, random(seed, ref, day), pool.genes()::setFrequency);
			events.markDrift(ref, day);
			record(server, ref, Optional.of(pool), common, day);
		}
		locals.changed();
	}

	private static Set<Identifier> speciesGenes(Registry<Gene> registry, Identifier species) {
		return BuiltInRegistries.ENTITY_TYPE.getOptional(species)
				.map(type -> Set.copyOf(Evolution.genesOf(registry, type).stream().map(entry -> entry.getKey().identifier()).toList()))
				.orElse(Set.of());
	}

	private static void record(MinecraftServer server, PopulationEvents.PoolRef ref, Optional<LocalPool> local,
			List<Identifier> common, long day) {
		for (Identifier gene : common) {
			WorldHistory.get(server).add(day, "drift", "drift", Optional.of(ref.species()), Optional.of(ref.category()),
					Bottlenecks.names(List.of(gene)), Extinction.plural(ref.species()), Bottlenecks.place(ref, local));
		}
	}
}
