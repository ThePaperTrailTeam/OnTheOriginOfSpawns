package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.ToDoubleFunction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * All local pools of a world. The world saves them in {@code data/originofspawns/local_pools.dat}.
 */
public final class LocalPools extends SavedData {
	public static final Codec<LocalPools> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			LocalPool.CODEC.listOf().fieldOf("pools").forGetter(pools -> pools.pools),
			Codec.INT.optionalFieldOf("next_id", 1).forGetter(pools -> pools.nextId)
	).apply(instance, LocalPools::new));

	public static final SavedDataType<LocalPools> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("local_pools"), LocalPools::new, CODEC, null);

	/** The most local pools of one species in a world. */
	public static final int MAX_POOLS = 8;
	/** A local pool with no deaths for this many days ends. */
	public static final int IDLE_DAYS = 20;

	private final List<LocalPool> pools = new ArrayList<>();
	private int nextId = 1;

	public LocalPools() {
	}

	private LocalPools(List<LocalPool> pools, int nextId) {
		this.pools.addAll(pools);
		this.nextId = nextId;
	}

	public static LocalPools get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public List<LocalPool> pools() {
		return List.copyOf(pools);
	}

	public List<LocalPool> pools(Identifier species) {
		return pools.stream().filter(pool -> pool.species().equals(species)).toList();
	}

	public Optional<LocalPool> byId(int id) {
		return pools.stream().filter(pool -> pool.id() == id).findFirst();
	}

	/**
	 * Returns the local pool of the species at the place: the pool with the nearest center among the pools that
	 * hold the place.
	 */
	public Optional<LocalPool> at(Identifier species, ResourceKey<Level> dimension, BlockPos pos) {
		return pools.stream().filter(pool -> pool.species().equals(species) && pool.contains(dimension, pos))
				.min(Comparator.comparingDouble(pool -> pool.center().distSqr(pos)));
	}

	/**
	 * Starts a local pool. When the species has {@link #MAX_POOLS} pools, the pool with the fewest deaths in the last
	 * 10 days ends first, and its genes flow back.
	 */
	public LocalPool start(Identifier species, BiomeCategory category, ResourceKey<Level> dimension, BlockPos center,
			Map<Identifier, Float> genes, long day, LocalPool.State state, GenePools categoryPools) {
		// The pools of the Galapagos do not count against the most pools of a species.
		List<LocalPool> own = pools(species).stream().filter(pool -> !pool.isle()).toList();
		if (state.isle().isEmpty() && own.size() >= MAX_POOLS) {
			own.stream().min(Comparator.comparingInt(pool -> pool.count("all", day, LocalPool.KEPT_DAYS)))
					.ifPresent(pool -> end(pool, categoryPools, true));
		}
		GenePool table = new GenePool();
		genes.forEach(table::setFrequency);
		LocalPool pool = new LocalPool(nextId++, species, category, dimension, center, LocalPool.START_RADIUS, table, day,
				day, List.of(), state);
		pools.add(pool);
		setDirty();
		return pool;
	}

	/**
	 * Ends the pool. With {@code flowBack}, its genes flow into the category pool one step, as gene flow does.
	 */
	public void end(LocalPool pool, GenePools categoryPools, boolean flowBack) {
		if (!pools.remove(pool)) {
			return;
		}
		if (flowBack) {
			Map<Identifier, Float> category = categoryPools.pool(pool.species(), pool.category());
			java.util.Set<Identifier> genes = new java.util.HashSet<>(category.keySet());
			genes.addAll(pool.genes().frequencies().keySet());
			for (Identifier gene : genes) {
				float own = category.getOrDefault(gene, 0.0F);
				float local = pool.genes().frequency(gene);
				categoryPools.setFrequency(pool.species(), pool.category(), gene, own + GenePools.FLOW_RATE * (local - own));
			}
		}
		setDirty();
	}

	/**
	 * Runs the daily work of the local pools: each pool decays, and a pool with no deaths for {@link #IDLE_DAYS} days
	 * ends. A pool of a Galapagos decays 3 times as strongly, and it does not end.
	 *
	 * @return the pools that ended
	 */
	public List<LocalPool> daily(long day, GenePools categoryPools, ToDoubleFunction<Identifier> decayRate) {
		List<LocalPool> ended = new ArrayList<>();
		for (LocalPool pool : List.copyOf(pools)) {
			if (!pool.isle() && day - pool.lastDeathDay() >= IDLE_DAYS) {
				end(pool, categoryPools, true);
				ended.add(pool);
				continue;
			}
			for (Map.Entry<Identifier, Float> entry : Map.copyOf(pool.genes().frequencies()).entrySet()) {
				pool.genes().setFrequency(entry.getKey(),
						(float) (entry.getValue() * Math.max(0.0, 1.0 - decayRate.applyAsDouble(entry.getKey()) * pool.speed())));
			}
		}
		setDirty();
		return ended;
	}

	/**
	 * Returns the local pool of the species on the isle of a Galapagos.
	 */
	public Optional<LocalPool> isle(Identifier species, String isle) {
		return pools.stream().filter(pool -> pool.species().equals(species) && pool.state().isle().filter(isle::equals)
				.isPresent()).findFirst();
	}

	/**
	 * Marks the data as changed, after a change of a pool.
	 */
	public void changed() {
		setDirty();
	}
}
