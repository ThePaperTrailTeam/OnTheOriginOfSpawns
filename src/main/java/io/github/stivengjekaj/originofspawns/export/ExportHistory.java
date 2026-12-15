package io.github.stivengjekaj.originofspawns.export;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.ArmsRaces;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.LocalPool;
import io.github.stivengjekaj.originofspawns.evolution.LocalPools;
import io.github.stivengjekaj.originofspawns.evolution.RedQueen;
import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.BeakPools;
import io.github.stivengjekaj.originofspawns.finch.BeakShares;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The history of the world for the export, from the day that this version first loads the world. It keeps one sample
 * of each pool each day for the last 100 days, one sample each 7 days for the older days, and the first sample of
 * each pool always. It also keeps the Red Queen meter and the lead of each arms race with the same thinning. A local
 * pool keeps its samples after it ends.
 */
public final class ExportHistory extends SavedData {
	/** The days with one sample each day. */
	public static final int DAILY_DAYS = 100;
	/** The older days keep a sample on the days that divide by this number. */
	public static final int STEP = 7;

	/**
	 * The samples of one pool.
	 *
	 * @param species the species of the pool
	 * @param place "global", the name of a biome category, or "local:<id>"
	 * @param category the category of the pool
	 * @param samples the frequencies of each gene on each day
	 */
	public record Line(Identifier species, String place, BiomeCategory category,
			Map<Long, Map<Identifier, Float>> samples) {
		static final Codec<Map<Long, Map<Identifier, Float>>> SAMPLES_CODEC = Codec.unboundedMap(Codec.STRING,
				Codec.unboundedMap(Identifier.CODEC, Codec.FLOAT)).xmap(map -> {
					Map<Long, Map<Identifier, Float>> days = new TreeMap<>();
					map.forEach((day, frequencies) -> days.put(Long.parseLong(day), new HashMap<>(frequencies)));
					return days;
				}, days -> {
					Map<String, Map<Identifier, Float>> map = new HashMap<>();
					days.forEach((day, frequencies) -> map.put(String.valueOf(day), frequencies));
					return map;
				});

		public static final Codec<Line> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("species").forGetter(Line::species),
				Codec.STRING.fieldOf("place").forGetter(Line::place),
				BiomeCategory.CODEC.fieldOf("category").forGetter(Line::category),
				SAMPLES_CODEC.fieldOf("samples").forGetter(Line::samples)
		).apply(instance, Line::new));

		String key() {
			return species + "|" + place;
		}
	}

	/**
	 * Returns a copy that the worker thread of the export can read while the server changes this history.
	 */
	public ExportHistory copy() {
		return new ExportHistory(List.copyOf(lines.values()), List.copyOf(races.values()), meter, firstDay);
	}

	/**
	 * One arms race, with the lead of each day.
	 */
	public record Race(Identifier killer, Identifier prey, BiomeCategory category, long start, long end,
			Map<Long, Integer> leads) {
		static final Codec<Map<Long, Integer>> LEADS_CODEC = Codec.unboundedMap(Codec.STRING, Codec.INT).xmap(map -> {
			Map<Long, Integer> days = new TreeMap<>();
			map.forEach((day, lead) -> days.put(Long.parseLong(day), lead));
			return days;
		}, days -> {
			Map<String, Integer> map = new HashMap<>();
			days.forEach((day, lead) -> map.put(String.valueOf(day), lead));
			return map;
		});

		public static final Codec<Race> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("killer").forGetter(Race::killer),
				Identifier.CODEC.fieldOf("prey").forGetter(Race::prey),
				BiomeCategory.CODEC.fieldOf("category").forGetter(Race::category),
				Codec.LONG.fieldOf("start").forGetter(Race::start),
				Codec.LONG.fieldOf("end").forGetter(Race::end),
				LEADS_CODEC.fieldOf("leads").forGetter(Race::leads)
		).apply(instance, Race::new));

		String key() {
			return killer + "|" + prey + "|" + category.getSerializedName() + "|" + start;
		}
	}

	public static final Codec<ExportHistory> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Line.CODEC.listOf().optionalFieldOf("lines", List.of()).forGetter(history -> List.copyOf(history.lines.values())),
			Race.CODEC.listOf().optionalFieldOf("races", List.of()).forGetter(history -> List.copyOf(history.races.values())),
			Race.LEADS_CODEC.xmap(map -> {
				Map<Long, Float> meter = new TreeMap<>();
				map.forEach((day, value) -> meter.put(day, value / 100.0F));
				return meter;
			}, meter -> {
				Map<Long, Integer> map = new TreeMap<>();
				meter.forEach((day, value) -> map.put(day, Math.round(value * 100.0F)));
				return map;
			}).optionalFieldOf("meter", Map.of()).forGetter(history -> history.meter),
			Codec.LONG.optionalFieldOf("first_day", -1L).forGetter(history -> history.firstDay)
	).apply(instance, ExportHistory::new));

	public static final SavedDataType<ExportHistory> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("export_history"), ExportHistory::new, CODEC, null);

	private final Map<String, Line> lines = new HashMap<>();
	private final Map<String, Race> races = new HashMap<>();
	private final Map<Long, Float> meter = new TreeMap<>();
	private long firstDay = -1L;

	public ExportHistory() {
	}

	private ExportHistory(List<Line> lines, List<Race> races, Map<Long, Float> meter, long firstDay) {
		lines.forEach(line -> this.lines.put(line.key(), new Line(line.species(), line.place(), line.category(),
				new TreeMap<>(line.samples()))));
		races.forEach(race -> this.races.put(race.key(), new Race(race.killer(), race.prey(), race.category(),
				race.start(), race.end(), new TreeMap<>(race.leads()))));
		this.meter.putAll(meter);
		this.firstDay = firstDay;
	}

	public static ExportHistory get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public List<Line> lines() {
		return List.copyOf(lines.values());
	}

	public List<Race> races() {
		return List.copyOf(races.values());
	}

	public Map<Long, Float> meter() {
		return Map.copyOf(meter);
	}

	/**
	 * Returns the first day of the history: the day this version first recorded the world, or -1.
	 */
	public long firstDay() {
		return firstDay;
	}

	/**
	 * Returns true if a sample of the day stays: a day of the last 100 days, a day that divides by 7, or the first
	 * sample of a line.
	 */
	public static boolean keeps(long day, long today, boolean first) {
		return first || day > today - DAILY_DAYS || day % STEP == 0L;
	}

	/**
	 * Takes the sample of the day of each pool, the Red Queen meter, and the lead of each arms race, and thins the old
	 * samples.
	 */
	public void record(MinecraftServer server, long day) {
		if (firstDay < 0L) {
			firstDay = day;
		}
		GenePools pools = GenePools.get(server);
		pools.pools().forEach((species, categories) -> {
			if (pools.isGlobal()) {
				BiomeCategory any = categories.iterator().next();
				sample(species, "global", any, pools.pool(species, any), day);
				return;
			}
			for (BiomeCategory category : categories) {
				sample(species, category.getSerializedName(), category, pools.pool(species, category), day);
			}
		});
		for (LocalPool local : LocalPools.get(server).pools()) {
			sample(local.species(), "local:" + local.id(), local.category(), local.genes().frequencies(), day);
		}
		sampleBeaks(server, day);
		RedQueen queen = RedQueen.get(server);
		if (!queen.history().isEmpty()) {
			meter.put(day, queen.meter());
		}
		for (ArmsRaces.Race race : ArmsRaces.get(server).races()) {
			Race kept = races.computeIfAbsent(new Race(race.pair().killer(), race.pair().prey(), race.pair().category(),
					race.start(), race.end(), new TreeMap<>()).key(), key -> new Race(race.pair().killer(),
							race.pair().prey(), race.pair().category(), race.start(), race.end(), new TreeMap<>()));
			// The race has one lead for each of its days, from its start.
			for (int i = 0; i < race.leads().size(); i++) {
				kept.leads().put(race.start() + i, race.leads().get(i));
			}
			races.put(kept.key(), new Race(kept.killer(), kept.prey(), kept.category(), kept.start(), race.end(),
					kept.leads()));
		}
		thin(day);
		setDirty();
	}

	/** The species of the beak pools. */
	public static final Identifier FINCH = OriginOfSpawns.id("finch");
	/** The start of the place of a category beak pool: "beak:hot", or "beak:global" in the scope global. */
	public static final String BEAK_PLACE = "beak:";
	/** The start of the place of an isle beak pool: "isle:cactus:<isle id>". */
	public static final String ISLE_PLACE = "isle:";

	/**
	 * Returns the id under which a sample keeps the share of a beak: {@code originofspawns:beak/<beak>}.
	 */
	public static Identifier beakId(Beak beak) {
		return OriginOfSpawns.id("beak/" + beak.getSerializedName());
	}

	/**
	 * Returns true if the place is a beak pool of the finch.
	 */
	public static boolean isBeakPlace(String place) {
		return place.startsWith(BEAK_PLACE) || place.startsWith(ISLE_PLACE);
	}

	private static Map<Identifier, Float> shares(BeakShares shares) {
		Map<Identifier, Float> map = new HashMap<>();
		shares.asMap().forEach((beak, share) -> map.put(beakId(beak), share));
		return map;
	}

	/**
	 * Takes the sample of each beak pool of the finch: the category pools, or the one global pool, and the pool of
	 * each isle. An isle line stays after the isle is gone.
	 */
	private void sampleBeaks(MinecraftServer server, long day) {
		BeakPools beaks = BeakPools.get(server);
		if (beaks.global().isPresent()) {
			sample(FINCH, BEAK_PLACE + "global", BiomeCategory.TEMPERATE, shares(beaks.global().get()), day);
		} else {
			beaks.categories().forEach((category, shares) ->
					sample(FINCH, BEAK_PLACE + category.getSerializedName(), category, shares(shares), day));
		}
		// The Galapagos isles lie in the warm ocean, so their lines have the category hot.
		beaks.isles().forEach((id, isle) -> sample(FINCH, ISLE_PLACE + isle.kind().getSerializedName() + ":" + id,
				BiomeCategory.HOT, shares(isle.shares()), day));
	}

	/**
	 * Adds the sample of one pool on the day. Frequencies under 0.1% do not count.
	 */
	public void sample(Identifier species, String place, BiomeCategory category, Map<Identifier, Float> frequencies,
			long day) {
		Line line = lines.computeIfAbsent(species + "|" + place,
				key -> new Line(species, place, category, new TreeMap<>()));
		Map<Identifier, Float> kept = new HashMap<>();
		frequencies.forEach((gene, frequency) -> {
			if (frequency >= 0.001F) {
				kept.put(gene, frequency);
			}
		});
		line.samples().put(day, kept);
		setDirty();
	}

	/**
	 * Removes the samples, the meter values, and the leads that the thinning does not keep.
	 */
	public void thin(long today) {
		for (Line line : lines.values()) {
			long first = line.samples().isEmpty() ? -1L : ((TreeMap<Long, Map<Identifier, Float>>) line.samples()).firstKey();
			line.samples().keySet().removeIf(day -> !keeps(day, today, day == first));
		}
		long firstMeter = meter.isEmpty() ? -1L : ((TreeMap<Long, Float>) meter).firstKey();
		meter.keySet().removeIf(day -> !keeps(day, today, day == firstMeter));
		for (Race race : races.values()) {
			race.leads().keySet().removeIf(day -> !keeps(day, today, day == race.start()));
		}
	}

	/**
	 * Returns the lines of the species, in the order of their places.
	 */
	public List<Line> lines(Identifier species) {
		List<Line> own = new ArrayList<>(lines.values().stream().filter(line -> line.species().equals(species)).toList());
		own.sort(java.util.Comparator.comparing(Line::place));
		return own;
	}
}
