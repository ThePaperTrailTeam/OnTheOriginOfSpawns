package io.github.stivengjekaj.originofspawns.notebook;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Extinctions;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The daily history of the gene pools: one sample of each pool for each in-game day, for the last 60 days. A sample
 * also tells if the species was extinct in the category that day. The world saves it in
 * {@code data/originofspawns/pool_history.dat}.
 */
public final class PoolHistory extends SavedData {
	/**
	 * The number of days that the history keeps.
	 */
	public static final int DAYS = 60;
	/**
	 * A frequency under this value is not saved. It is 0 in the chart.
	 */
	public static final float MIN_FREQUENCY = 0.001F;

	/**
	 * The pool of one species in one category on one day.
	 */
	public record Sample(long day, Map<Identifier, Float> frequencies, boolean extinct) {
		public static final Codec<Sample> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.LONG.fieldOf("day").forGetter(Sample::day),
				Codec.unboundedMap(Identifier.CODEC, Codec.FLOAT).optionalFieldOf("genes", Map.of())
						.forGetter(Sample::frequencies),
				Codec.BOOL.optionalFieldOf("extinct", false).forGetter(Sample::extinct)
		).apply(instance, Sample::new));
	}

	private record Line(Extinctions.Key key, List<Sample> samples) {
		static final Codec<Line> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Extinctions.Key.CODEC.fieldOf("key").forGetter(Line::key),
				Sample.CODEC.listOf().fieldOf("samples").forGetter(Line::samples)
		).apply(instance, Line::new));
	}

	public static final Codec<PoolHistory> CODEC = Line.CODEC.listOf().optionalFieldOf("lines", List.of()).codec()
			.xmap(PoolHistory::new, history -> history.lines.entrySet().stream()
					.map(entry -> new Line(entry.getKey(), entry.getValue())).toList());

	public static final SavedDataType<PoolHistory> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("pool_history"), PoolHistory::new, CODEC, null);

	private final Map<Extinctions.Key, List<Sample>> lines = new HashMap<>();

	public PoolHistory() {
	}

	private PoolHistory(List<Line> lines) {
		lines.forEach(line -> this.lines.put(line.key(), new ArrayList<>(line.samples())));
	}

	public static PoolHistory get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/**
	 * Returns the samples of a species in a category, the oldest first.
	 */
	public List<Sample> samples(Identifier species, BiomeCategory category) {
		return List.copyOf(lines.getOrDefault(new Extinctions.Key(species, category), List.of()));
	}

	/**
	 * Takes the sample of the day of each pool, and of each extinct species. A second sample of the same day takes the
	 * place of the first. The samples older than 60 days go.
	 */
	public void record(GenePools pools, Extinctions extinctions, long day) {
		Map<Extinctions.Key, Boolean> keys = new HashMap<>();
		pools.pools().forEach((species, categories) -> categories
				.forEach(category -> keys.put(new Extinctions.Key(species, category), false)));
		extinctions.extinct().forEach(extinct -> keys.put(extinct.key(), true));
		for (Map.Entry<Extinctions.Key, Boolean> entry : keys.entrySet()) {
			Extinctions.Key key = entry.getKey();
			Map<Identifier, Float> frequencies = new HashMap<>();
			pools.pool(key.species(), key.category()).forEach((gene, frequency) -> {
				if (frequency >= MIN_FREQUENCY) {
					frequencies.put(gene, frequency);
				}
			});
			List<Sample> samples = lines.computeIfAbsent(key, ignored -> new ArrayList<>());
			samples.removeIf(sample -> sample.day() == day);
			samples.add(new Sample(day, Map.copyOf(frequencies), entry.getValue()));
		}
		Set<Extinctions.Key> empty = new java.util.HashSet<>();
		lines.forEach((key, samples) -> {
			samples.removeIf(sample -> sample.day() <= day - DAYS);
			if (samples.isEmpty()) {
				empty.add(key);
			}
		});
		empty.forEach(lines::remove);
		setDirty();
	}
}
