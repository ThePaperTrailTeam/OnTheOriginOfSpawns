package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.notebook.PoolHistory;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The vestigial genes of each pool. A gene that was at 30% or more in the last 60 days and falls under 5% becomes
 * vestigial for 30 days. A mob of the pool can show it as a faded mark with no effect, and the gene rises 2 times faster
 * under its own pressure. The world saves them in {@code data/originofspawns/vestigial_genes.dat}.
 */
public final class VestigialGenes extends SavedData {
	/** The highest frequency in the last 60 days that a vestigial gene needs. */
	public static final float PEAK = 0.3F;
	/** A gene under this frequency becomes vestigial. */
	public static final float LOW = 0.05F;
	/** A vestigial gene at this frequency or more is a normal gene again. */
	public static final float BACK = 0.15F;
	/** The days that a gene stays vestigial. */
	public static final long DAYS = 30L;
	/** The selection multiplier of a vestigial gene under its own pressure. */
	public static final float SELECTION_MULTIPLIER = 2.0F;
	/** The chance that a new mob of the pool shows each vestigial gene. */
	public static final float SHOW_CHANCE = 0.25F;
	/** The chance that a bred baby shows a vestigial gene that a parent shows. */
	public static final float INHERIT_CHANCE = 0.5F;

	/**
	 * A vestigial gene in a pool, with the day of its end.
	 */
	public record Entry(Identifier species, BiomeCategory category, Identifier gene, long end) {
		public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("species").forGetter(Entry::species),
				BiomeCategory.CODEC.fieldOf("category").forGetter(Entry::category),
				Identifier.CODEC.fieldOf("gene").forGetter(Entry::gene),
				Codec.LONG.fieldOf("end").forGetter(Entry::end)
		).apply(instance, Entry::new));
	}

	public static final Codec<VestigialGenes> CODEC = Entry.CODEC.listOf().optionalFieldOf("genes", List.of()).codec()
			.xmap(VestigialGenes::new, genes -> genes.entries);

	public static final SavedDataType<VestigialGenes> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("vestigial_genes"), VestigialGenes::new, CODEC, null);

	private final List<Entry> entries = new ArrayList<>();

	public VestigialGenes() {
	}

	private VestigialGenes(List<Entry> entries) {
		this.entries.addAll(entries);
	}

	public static VestigialGenes get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/**
	 * Returns the vestigial genes of a pool.
	 */
	public List<Identifier> of(Identifier species, BiomeCategory category) {
		return entries.stream().filter(entry -> entry.species().equals(species) && entry.category() == category)
				.map(Entry::gene).sorted().toList();
	}

	/**
	 * Returns the entries of all pools, for the notebook.
	 */
	public List<Entry> entries() {
		return List.copyOf(entries);
	}

	public boolean isVestigial(Identifier species, BiomeCategory category, Identifier gene) {
		return entries.stream().anyMatch(entry -> entry.species().equals(species) && entry.category() == category
				&& entry.gene().equals(gene));
	}

	/**
	 * Makes the gene vestigial in the pool until the day.
	 */
	public void mark(Identifier species, BiomeCategory category, Identifier gene, long end) {
		entries.removeIf(entry -> entry.species().equals(species) && entry.category() == category && entry.gene().equals(gene));
		entries.add(new Entry(species, category, gene, end));
		setDirty();
	}

	/**
	 * The dawn step. A vestigial gene ends after its 30 days, or when it is back at 15%. A gene becomes vestigial when it
	 * falls under 5% today, it was at 5% or more yesterday, and its highest frequency in the history is 30% or more.
	 * The history has the samples of the last 60 days, up to yesterday.
	 */
	public void daily(GenePools pools, PoolHistory history, long day) {
		entries.removeIf(entry -> day >= entry.end()
				|| pools.frequency(entry.species(), entry.category(), entry.gene()) >= BACK);
		Map<Identifier, Set<BiomeCategory>> all = pools.pools();
		for (Map.Entry<Identifier, Set<BiomeCategory>> species : all.entrySet()) {
			for (BiomeCategory category : species.getValue()) {
				List<PoolHistory.Sample> samples = history.samples(species.getKey(), category);
				if (samples.isEmpty()) {
					continue;
				}
				Map<Identifier, Float> peak = new HashMap<>();
				samples.forEach(sample -> sample.frequencies().forEach((gene, value) -> peak.merge(gene, value, Math::max)));
				Map<Identifier, Float> yesterday = samples.getLast().frequencies();
				for (Map.Entry<Identifier, Float> entry : peak.entrySet()) {
					Identifier gene = entry.getKey();
					float now = pools.frequency(species.getKey(), category, gene);
					if (entry.getValue() >= PEAK && now < LOW && yesterday.getOrDefault(gene, 0.0F) >= LOW) {
						mark(species.getKey(), category, gene, day + DAYS);
					}
				}
			}
		}
		setDirty();
	}

	/**
	 * Returns the vestigial genes that a new mob of the pool shows: each one with a chance of 25%.
	 */
	public List<Identifier> roll(Identifier species, BiomeCategory category, List<Identifier> carried, RandomSource random) {
		List<Identifier> shown = new ArrayList<>();
		for (Identifier gene : of(species, category)) {
			if (!carried.contains(gene) && random.nextFloat() < SHOW_CHANCE) {
				shown.add(gene);
			}
		}
		return shown;
	}

	/**
	 * Returns the vestigial genes that a bred baby shows: each one that a parent shows, with a chance of 50%.
	 */
	public static List<Identifier> inherit(List<Identifier> first, List<Identifier> second, List<Identifier> carried,
			RandomSource random) {
		java.util.Set<Identifier> parents = new java.util.TreeSet<>(first);
		parents.addAll(second);
		List<Identifier> shown = new ArrayList<>();
		for (Identifier gene : parents) {
			if (!carried.contains(gene) && random.nextFloat() < INHERIT_CHANCE) {
				shown.add(gene);
			}
		}
		return shown;
	}

	/**
	 * Returns the selection factor of a gene in the pool: 2 for a vestigial gene, inside the cap of the event
	 * multipliers, and 1 for another gene.
	 *
	 * @param events the selection multiplier of the events in the pool
	 */
	public float factor(Identifier species, BiomeCategory category, Identifier gene, float events) {
		if (!isVestigial(species, category, gene) || events <= 0.0F) {
			return 1.0F;
		}
		return Math.min(events * SELECTION_MULTIPLIER, PopulationEvents.MAX_SELECTION) / events;
	}
}
