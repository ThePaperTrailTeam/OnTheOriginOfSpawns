package io.github.stivengjekaj.originofspawns.fossil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The fossil record of a world: for each species and each place, the entries of its past. A place is a biome
 * category, by its name, or an isle of a Galapagos, by its id. The world saves it in
 * {@code data/originofspawns/fossil_record.dat}.
 */
public final class FossilRecord extends SavedData {
	/**
	 * The entries of one species in one place.
	 */
	public record Line(Identifier species, String place, List<FossilEntry> entries) {
		public static final Codec<Line> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("species").forGetter(Line::species),
				Codec.STRING.fieldOf("place").forGetter(Line::place),
				FossilEntry.CODEC.listOf().fieldOf("entries").forGetter(Line::entries)
		).apply(instance, Line::new));
	}

	public static final Codec<FossilRecord> CODEC = Line.CODEC.listOf().xmap(FossilRecord::new, FossilRecord::lines);
	public static final SavedDataType<FossilRecord> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("fossil_record"), FossilRecord::new, CODEC, null);

	/** The most entries of one species in one place. */
	public static final int MAX_ENTRIES = 40;

	private final Map<String, Line> lines = new HashMap<>();

	public FossilRecord() {
	}

	private FossilRecord(List<Line> loaded) {
		for (Line line : loaded) {
			lines.put(key(line.species(), line.place()), new Line(line.species(), line.place(), new ArrayList<>(line.entries())));
		}
	}

	public static FossilRecord get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	private static String key(Identifier species, String place) {
		return species + "|" + place;
	}

	private List<Line> lines() {
		return List.copyOf(lines.values());
	}

	/**
	 * Returns the entries of the species in the place, the oldest first.
	 */
	public List<FossilEntry> entries(Identifier species, String place) {
		Line line = lines.get(key(species, place));
		return line == null ? List.of() : List.copyOf(line.entries());
	}

	/**
	 * Returns the species with at least one entry in the place.
	 */
	public List<Identifier> species(String place) {
		return lines.values().stream().filter(line -> line.place().equals(place) && !line.entries().isEmpty())
				.map(Line::species).sorted().toList();
	}

	/**
	 * Adds an entry. When the line has 40 entries, the second oldest Common entry goes, so the first entry and each
	 * Last and Boundary entry stay.
	 */
	public void add(Identifier species, String place, FossilEntry entry) {
		Line line = lines.computeIfAbsent(key(species, place), key -> new Line(species, place, new ArrayList<>()));
		List<FossilEntry> entries = line.entries();
		entries.add(entry);
		entries.sort(java.util.Comparator.comparingLong(FossilEntry::day));
		while (entries.size() > MAX_ENTRIES) {
			int remove = -1;
			for (int i = 1; i < entries.size(); i++) {
				if (entries.get(i).kind() == FossilKind.COMMON) {
					remove = i;
					break;
				}
			}
			if (remove < 0) {
				break;
			}
			entries.remove(remove);
		}
		setDirty();
	}
}
