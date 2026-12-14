package io.github.stivengjekaj.originofspawns.notebook;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Extinctions;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The split day of each family: the first in-game day that a mob of the family spawns in a category. The key of a
 * family is the translation key of its name, so pure, minor, and hybrid families each have their own day. The world
 * saves the days in {@code data/originofspawns/split_days.dat}.
 */
public final class SplitDays extends SavedData {
	private record Line(Extinctions.Key key, Map<String, Long> days) {
		static final Codec<Line> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Extinctions.Key.CODEC.fieldOf("key").forGetter(Line::key),
				Codec.unboundedMap(Codec.STRING, Codec.LONG).fieldOf("days").forGetter(Line::days)
		).apply(instance, Line::new));
	}

	public static final Codec<SplitDays> CODEC = Line.CODEC.listOf().optionalFieldOf("lines", List.of()).codec()
			.xmap(SplitDays::new, data -> data.lines.entrySet().stream()
					.map(entry -> new Line(entry.getKey(), entry.getValue())).toList());

	public static final SavedDataType<SplitDays> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("split_days"), SplitDays::new, CODEC, null);

	private final Map<Extinctions.Key, Map<String, Long>> lines = new HashMap<>();

	public SplitDays() {
	}

	private SplitDays(List<Line> lines) {
		lines.forEach(line -> this.lines.put(line.key(), new HashMap<>(line.days())));
	}

	public static SplitDays get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/**
	 * Records the day for the family, if the family has no day in the category yet.
	 *
	 * @return true if this is the split of the family
	 */
	public boolean record(Identifier species, BiomeCategory category, String family, long day) {
		Map<String, Long> days = lines.computeIfAbsent(new Extinctions.Key(species, category), key -> new HashMap<>());
		if (days.containsKey(family)) {
			return false;
		}
		days.put(family, day);
		setDirty();
		return true;
	}

	/**
	 * Returns the split day of each family of the species in the category.
	 */
	public Map<String, Long> days(Identifier species, BiomeCategory category) {
		return Map.copyOf(lines.getOrDefault(new Extinctions.Key(species, category), Map.of()));
	}
}
