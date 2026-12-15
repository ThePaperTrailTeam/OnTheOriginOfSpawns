package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The deaths of each pool for the last 3 days, and how many of them had a parasite. The notebook shows the share of
 * the mobs with a parasite from these counts. The world saves them in {@code data/originofspawns/parasite_counts.dat}.
 */
public final class ParasiteCounts extends SavedData {
	/** The days that the counts hold. */
	public static final int DAYS = 3;

	/**
	 * The deaths of one pool on one day.
	 */
	public record Count(Identifier species, BiomeCategory category, long day, int deaths, int infected) {
		public static final Codec<Count> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("species").forGetter(Count::species),
				BiomeCategory.CODEC.fieldOf("category").forGetter(Count::category),
				Codec.LONG.fieldOf("day").forGetter(Count::day),
				Codec.INT.fieldOf("deaths").forGetter(Count::deaths),
				Codec.INT.fieldOf("infected").forGetter(Count::infected)
		).apply(instance, Count::new));
	}

	public static final Codec<ParasiteCounts> CODEC = Count.CODEC.listOf().optionalFieldOf("counts", List.of()).codec()
			.xmap(ParasiteCounts::new, counts -> counts.counts);

	public static final SavedDataType<ParasiteCounts> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("parasite_counts"), ParasiteCounts::new, CODEC, null);

	private final List<Count> counts = new ArrayList<>();

	public ParasiteCounts() {
	}

	private ParasiteCounts(List<Count> counts) {
		this.counts.addAll(counts);
	}

	public static ParasiteCounts get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/**
	 * Counts one death of the pool, with or without a parasite.
	 */
	public void count(Identifier species, BiomeCategory category, long day, boolean infected) {
		counts.removeIf(count -> count.day() <= day - DAYS);
		for (int i = 0; i < counts.size(); i++) {
			Count count = counts.get(i);
			if (count.species().equals(species) && count.category() == category && count.day() == day) {
				counts.set(i, new Count(species, category, day, count.deaths() + 1, count.infected() + (infected ? 1 : 0)));
				setDirty();
				return;
			}
		}
		counts.add(new Count(species, category, day, 1, infected ? 1 : 0));
		setDirty();
	}

	/**
	 * Returns the part of the deaths of the pool in the last 3 days that had a parasite, or 0 with no death.
	 */
	public float share(Identifier species, BiomeCategory category, long day) {
		int deaths = 0;
		int infected = 0;
		for (Count count : counts) {
			if (count.species().equals(species) && count.category() == category && count.day() > day - DAYS) {
				deaths += count.deaths();
				infected += count.infected();
			}
		}
		return deaths == 0 ? 0.0F : (float) infected / deaths;
	}
}
