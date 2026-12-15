package io.github.stivengjekaj.originofspawns.evolution;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.ToDoubleFunction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * All gene pools of a world. The world saves them in {@code data/originofspawns/gene_pools.dat}.
 */
public final class GenePools extends SavedData {
	public static final Codec<GenePools> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.unboundedMap(Identifier.CODEC, Codec.unboundedMap(BiomeCategory.CODEC, GenePool.CODEC))
					.fieldOf("species")
					.forGetter(pools -> pools.species),
			Codec.LONG.optionalFieldOf("last_decay_day", -1L).forGetter(pools -> pools.lastDecayDay),
			Codec.LONG.optionalFieldOf("day", -1L).forGetter(pools -> pools.day),
			Codec.LONG.optionalFieldOf("clock_day", -1L).forGetter(pools -> pools.clockDay),
			Codec.LONG.optionalFieldOf("frozen_ticks", 0L).forGetter(pools -> pools.frozenTicks)
	).apply(instance, GenePools::new));

	public static final SavedDataType<GenePools> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("gene_pools"), GenePools::new, CODEC, null);

	private final Map<Identifier, Map<BiomeCategory, GenePool>> species = new HashMap<>();
	private long lastDecayDay = -1L;
	private long day = -1L;
	private long clockDay = -1L;
	private long frozenTicks;

	public GenePools() {
	}

	private GenePools(Map<Identifier, Map<BiomeCategory, GenePool>> species, long lastDecayDay, long day,
			long clockDay, long frozenTicks) {
		species.forEach((id, pools) -> this.species.put(id, new EnumMap<>(pools)));
		this.lastDecayDay = lastDecayDay;
		// A save from before the day count starts the count at its last decay day.
		this.day = day >= 0L ? day : lastDecayDay;
		this.clockDay = clockDay;
		this.frozenTicks = frozenTicks;
	}

	public static GenePools get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/**
	 * Returns the pool of a species in a category. The result is empty if the pool does not exist.
	 */
	public Map<Identifier, Float> pool(Identifier speciesId, BiomeCategory category) {
		Map<BiomeCategory, GenePool> pools = species.get(speciesId);
		if (pools == null || !pools.containsKey(category)) {
			return Map.of();
		}
		return pools.get(category).frequencies();
	}

	/**
	 * Returns true if the species has a pool in the category.
	 */
	public boolean hasPool(Identifier speciesId, BiomeCategory category) {
		Map<BiomeCategory, GenePool> pools = species.get(speciesId);
		return pools != null && pools.containsKey(category);
	}

	/**
	 * Makes the pool of the species in the category a copy of its pool in another category.
	 */
	public void copyPool(Identifier speciesId, BiomeCategory from, BiomeCategory to) {
		Map<Identifier, Float> source = Map.copyOf(pool(speciesId, from));
		GenePool copy = new GenePool();
		source.forEach(copy::setFrequency);
		species.computeIfAbsent(speciesId, id -> new EnumMap<>(BiomeCategory.class)).put(to, copy);
		setDirty();
	}

	/**
	 * Returns the species that have a pool, and the categories of their pools.
	 */
	public Map<Identifier, java.util.Set<BiomeCategory>> pools() {
		Map<Identifier, java.util.Set<BiomeCategory>> result = new HashMap<>();
		species.forEach((id, pools) -> result.put(id, java.util.Set.copyOf(pools.keySet())));
		return result;
	}

	public float frequency(Identifier speciesId, BiomeCategory category, Identifier gene) {
		return pool(speciesId, category).getOrDefault(gene, 0.0F);
	}

	public void setFrequency(Identifier speciesId, BiomeCategory category, Identifier gene, float frequency) {
		species.computeIfAbsent(speciesId, id -> new EnumMap<>(BiomeCategory.class))
				.computeIfAbsent(category, c -> new GenePool())
				.setFrequency(gene, frequency);
		setDirty();
	}

	/**
	 * Raises a gene after a death that counts for its pressure. The rise is a part of the distance to 100%.
	 */
	public void select(Identifier speciesId, BiomeCategory category, Identifier gene, float rate) {
		if (rate <= 0.0F) {
			return;
		}
		rate = Math.min(rate, 1.0F);
		float frequency = frequency(speciesId, category, gene);
		setFrequency(speciesId, category, gene, frequency + rate * (1.0F - frequency));
	}

	/**
	 * Lowers a gene by one step: the reverse of {@link #select}. The gene loses the rise that one death of its pressure
	 * gives, and it stops at 0.
	 */
	public void unselect(Identifier speciesId, BiomeCategory category, Identifier gene, float rate) {
		if (rate <= 0.0F) {
			return;
		}
		rate = Math.min(rate, 1.0F);
		float frequency = frequency(speciesId, category, gene);
		setFrequency(speciesId, category, gene, Math.max(0.0F, frequency - rate * (1.0F - frequency)));
	}

	/**
	 * The part of the way to the frequency of a neighbor pool that each gene moves in one day.
	 */
	public static final float FLOW_RATE = 0.02F;

	/**
	 * The most days that the decay and the gene flow run one by one. More days decay at once, with no more flow.
	 */
	private static final int MAX_FLOW_DAYS = 365;

	/**
	 * Lowers each frequency, and lets the genes flow between neighbor pools, for each day from the last decay to
	 * {@code day}. The first call only records the day.
	 *
	 * @param decayRate the decay rate of each gene
	 */
	public void decayTo(long day, ToDoubleFunction<Identifier> decayRate) {
		if (lastDecayDay < 0L) {
			lastDecayDay = day;
			setDirty();
			return;
		}
		long days = day - lastDecayDay;
		if (days <= 0L) {
			return;
		}
		long steps = Math.min(days, MAX_FLOW_DAYS);
		for (long i = 0; i < steps; i++) {
			decay(decayRate, 1L);
			flow();
		}
		if (days > steps) {
			decay(decayRate, days - steps);
		}
		lastDecayDay = day;
		setDirty();
	}

	private void decay(ToDoubleFunction<Identifier> decayRate, long days) {
		for (Map<BiomeCategory, GenePool> pools : species.values()) {
			for (GenePool pool : pools.values()) {
				for (Map.Entry<Identifier, Float> entry : Map.copyOf(pool.frequencies()).entrySet()) {
					double kept = Math.pow(1.0 - decayRate.applyAsDouble(entry.getKey()), days);
					pool.setFrequency(entry.getKey(), (float) (entry.getValue() * kept));
				}
			}
		}
	}

	/**
	 * Moves each gene in each pool {@link #FLOW_RATE} of the way to its frequency in each neighbor pool of the same
	 * species, for one day. All pools change from the values before the flow. A pool that does not exist takes no
	 * part: the species has no population there yet.
	 */
	public void flow() {
		for (Map<BiomeCategory, GenePool> pools : species.values()) {
			Map<BiomeCategory, Map<Identifier, Float>> before = new EnumMap<>(BiomeCategory.class);
			pools.forEach((category, pool) -> before.put(category, Map.copyOf(pool.frequencies())));
			for (Map.Entry<BiomeCategory, GenePool> entry : pools.entrySet()) {
				Map<Identifier, Float> own = before.get(entry.getKey());
				Map<Identifier, Float> changed = new HashMap<>(own);
				for (BiomeCategory neighbor : entry.getKey().neighbors()) {
					Map<Identifier, Float> other = before.get(neighbor);
					if (other == null) {
						continue;
					}
					java.util.Set<Identifier> genes = new java.util.HashSet<>(own.keySet());
					genes.addAll(other.keySet());
					for (Identifier gene : genes) {
						float gap = other.getOrDefault(gene, 0.0F) - own.getOrDefault(gene, 0.0F);
						changed.merge(gene, FLOW_RATE * gap, Float::sum);
					}
				}
				changed.forEach(entry.getValue()::setFrequency);
			}
		}
		setDirty();
	}

	public long lastDecayDay() {
		return lastDecayDay;
	}

	/**
	 * Returns the number of the day of the evolution. The number goes up by one at each dawn, and never goes back.
	 * The value is -1 before the first dawn of the world.
	 */
	public long day() {
		return day;
	}

	/**
	 * Returns the overworld clock day of the last dawn, or -1 before the first dawn.
	 */
	public long clockDay() {
		return clockDay;
	}

	/**
	 * Records a dawn: the day of the evolution and the clock day that it belongs to.
	 */
	public void dawn(long day, long clockDay) {
		this.day = day;
		this.clockDay = clockDay;
		setDirty();
	}

	/**
	 * Returns the server ticks since the last day that the frozen clock started. The count goes up only while the
	 * gamerule {@code advance_time} is false.
	 */
	public long frozenTicks() {
		return frozenTicks;
	}

	public void setFrozenTicks(long ticks) {
		frozenTicks = ticks;
		setDirty();
	}
}
