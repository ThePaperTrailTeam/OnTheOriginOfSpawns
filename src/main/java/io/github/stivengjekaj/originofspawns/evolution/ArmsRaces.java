package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.notebook.WorldHistory;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The arms races of the world. The mod counts the mob kills of each pair of a killer species and a prey species in
 * the category of the prey death, for the last 3 days. A pair with 20 kills starts a race. In a race, the killer genes
 * and the prey genes against predators rise faster. The world saves the races in
 * {@code data/originofspawns/arms_races.dat}.
 */
public final class ArmsRaces extends SavedData {
	/** The days that the kill count of a pair holds. */
	public static final int DAYS = 3;
	/** The kills of a pair in {@link #DAYS} days that start a race. */
	public static final int START_KILLS = 20;
	/** A race ends at dawn when the kills of its pair fall under this count. */
	public static final int END_KILLS = 5;
	/** The days after the end of a race before its pair can start a race again. */
	public static final int COOLDOWN_DAYS = 5;
	/** The most races at one time. */
	public static final int MAX_RACES = 10;
	/** The days that an ended race stays in the notebook. */
	public static final int KEPT_DAYS = 30;
	/** The rise of each killer gene at a mob kill, as a part of the selection step. */
	public static final float KILLER_STEP = 0.25F;
	/**
	 * The rise of each killer gene at a mob kill of a pair in a race, as a part of the selection step. A killer gene
	 * rises only when the killer carries it, and a prey gene rises at each predator death. So the killer step is
	 * larger, and the two sides adapt at about the same speed. The wolf and skeleton run swings at this value.
	 */
	public static final float RACE_KILLER_STEP = 3.0F;
	/** The selection multiplier of a predator death of the prey in a race. */
	public static final float RACE_PREY_MULTIPLIER = 2.0F;
	/** The killer genes that the lead looks at. */
	public static final int LEAD_GENES = 3;

	private static final ResourceKey<net.minecraft.core.Registry<Gene>> GENES = ModRegistries.GENE;
	private static final ResourceKey<io.github.stivengjekaj.originofspawns.definition.Pressure> PREDATOR =
			ResourceKey.create(ModRegistries.PRESSURE, OriginOfSpawns.id("predator"));

	/**
	 * A pair of a killer species and a prey species in the category of the prey death.
	 */
	public record Pair(Identifier killer, Identifier prey, BiomeCategory category) {
		public static final Codec<Pair> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("killer").forGetter(Pair::killer),
				Identifier.CODEC.fieldOf("prey").forGetter(Pair::prey),
				BiomeCategory.CODEC.fieldOf("category").forGetter(Pair::category)
		).apply(instance, Pair::new));
	}

	/**
	 * The kills of a pair on one day.
	 */
	public record Count(Pair pair, long day, int kills) {
		public static final Codec<Count> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Pair.CODEC.fieldOf("pair").forGetter(Count::pair),
				Codec.LONG.fieldOf("day").forGetter(Count::day),
				Codec.INT.fieldOf("kills").forGetter(Count::kills)
		).apply(instance, Count::new));
	}

	/**
	 * A race. An active race has an end of -1.
	 *
	 * @param killerStart the frequencies of the killer genes in the category on the day of the start
	 * @param preyStart the frequencies of the prey genes in the category on the day of the start
	 * @param leads the lead of each day of the race, from -100 to 100
	 */
	public record Race(Pair pair, long start, long end, Map<Identifier, Float> killerStart, Map<Identifier, Float> preyStart,
			List<Integer> leads) {
		public static final Codec<Race> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Pair.CODEC.fieldOf("pair").forGetter(Race::pair),
				Codec.LONG.fieldOf("start").forGetter(Race::start),
				Codec.LONG.optionalFieldOf("end", -1L).forGetter(Race::end),
				Codec.unboundedMap(Identifier.CODEC, Codec.FLOAT).optionalFieldOf("killer_start", Map.of())
						.forGetter(Race::killerStart),
				Codec.unboundedMap(Identifier.CODEC, Codec.FLOAT).optionalFieldOf("prey_start", Map.of())
						.forGetter(Race::preyStart),
				Codec.INT.listOf().optionalFieldOf("leads", List.of()).forGetter(Race::leads)
		).apply(instance, Race::new));

		public boolean active() {
			return end < 0L;
		}

		/**
		 * Returns the lead of the last day, or 0 before the first dawn of the race.
		 */
		public int lead() {
			return leads.isEmpty() ? 0 : leads.getLast();
		}

		Race withLead(int lead) {
			List<Integer> all = new ArrayList<>(leads);
			all.add(lead);
			return new Race(pair, start, end, killerStart, preyStart, List.copyOf(all));
		}

		Race ended(long day) {
			return new Race(pair, start, day, killerStart, preyStart, leads);
		}
	}

	/**
	 * A pair that cannot start a race until the day.
	 */
	public record Cooldown(Pair pair, long until) {
		public static final Codec<Cooldown> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Pair.CODEC.fieldOf("pair").forGetter(Cooldown::pair),
				Codec.LONG.fieldOf("until").forGetter(Cooldown::until)
		).apply(instance, Cooldown::new));
	}

	public static final Codec<ArmsRaces> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Count.CODEC.listOf().optionalFieldOf("counts", List.of()).forGetter(races -> races.counts),
			Race.CODEC.listOf().optionalFieldOf("races", List.of()).forGetter(races -> races.races),
			Cooldown.CODEC.listOf().optionalFieldOf("cooldowns", List.of()).forGetter(races -> races.cooldowns)
	).apply(instance, ArmsRaces::new));

	public static final SavedDataType<ArmsRaces> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("arms_races"), ArmsRaces::new, CODEC, null);

	private final List<Count> counts = new ArrayList<>();
	private final List<Race> races = new ArrayList<>();
	private final List<Cooldown> cooldowns = new ArrayList<>();

	public ArmsRaces() {
	}

	private ArmsRaces(List<Count> counts, List<Race> races, List<Cooldown> cooldowns) {
		this.counts.addAll(counts);
		this.races.addAll(races);
		this.cooldowns.addAll(cooldowns);
	}

	public static ArmsRaces get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/**
	 * Returns the kills of the pair in the last {@link #DAYS} days, up to the day.
	 */
	public int kills(Pair pair, long day) {
		return counts.stream().filter(count -> count.pair().equals(pair) && count.day() > day - DAYS && count.day() <= day)
				.mapToInt(Count::kills).sum();
	}

	/**
	 * Returns the active race of the pair, if there is one.
	 */
	public Optional<Race> active(Pair pair) {
		return races.stream().filter(race -> race.active() && race.pair().equals(pair)).findFirst();
	}

	/**
	 * Returns the active races and the races that ended in the last {@link #KEPT_DAYS} days.
	 */
	public List<Race> races() {
		return List.copyOf(races);
	}

	/**
	 * Counts a mob kill of the pair, and starts a race when the pair reaches {@link #START_KILLS}.
	 *
	 * @return the race that was active or started, if there is one
	 */
	public Optional<Race> onKill(MinecraftServer server, GenePools pools, Pair pair, long day) {
		int index = -1;
		for (int i = 0; i < counts.size(); i++) {
			if (counts.get(i).pair().equals(pair) && counts.get(i).day() == day) {
				index = i;
			}
		}
		if (index < 0) {
			counts.add(new Count(pair, day, 1));
		} else {
			Count count = counts.get(index);
			counts.set(index, new Count(pair, day, count.kills() + 1));
		}
		setDirty();
		Optional<Race> active = active(pair);
		if (active.isPresent() || kills(pair, day) < START_KILLS
				|| cooldowns.stream().anyMatch(cooldown -> cooldown.pair().equals(pair) && day < cooldown.until())) {
			return active;
		}
		List<Race> running = races.stream().filter(Race::active).toList();
		if (running.size() >= MAX_RACES) {
			// The race with the lowest count ends. A tie ends the older race.
			running.stream().min(Comparator.<Race>comparingInt(race -> kills(race.pair(), day))
					.thenComparingLong(Race::start)).ifPresent(race -> end(server, race, day));
		}
		Race race = new Race(pair, day, -1L, Map.copyOf(pools.pool(pair.killer(), pair.category())),
				Map.copyOf(pools.pool(pair.prey(), pair.category())), List.of());
		races.add(race);
		server.getPlayerList().broadcastSystemMessage(Component.translatable("message.originofspawns.event.arms_race.start",
				Extinction.biomes(pair.category()), Extinction.plural(pair.killer()), Extinction.plural(pair.prey())), false);
		WorldHistory.get(server).add(day, "arms_race", "arms_race_start", Optional.of(pair.killer()),
				Optional.of(pair.category()), Extinction.biomes(pair.category()), Extinction.plural(pair.killer()),
				Extinction.plural(pair.prey()));
		return Optional.of(race);
	}

	private void end(MinecraftServer server, Race race, long day) {
		races.set(races.indexOf(race), race.ended(day));
		cooldowns.add(new Cooldown(race.pair(), day + COOLDOWN_DAYS));
		server.getPlayerList().broadcastSystemMessage(Component.translatable("message.originofspawns.event.arms_race.end",
				Extinction.biomes(race.pair().category()), Extinction.plural(race.pair().killer()),
				Extinction.plural(race.pair().prey())), false);
		WorldHistory.get(server).add(day, "arms_race", "arms_race_end", Optional.of(race.pair().killer()),
				Optional.of(race.pair().category()), Extinction.biomes(race.pair().category()),
				Extinction.plural(race.pair().killer()), Extinction.plural(race.pair().prey()));
		setDirty();
	}

	/**
	 * The dawn step: the old counts go, the races with few kills end, and each active race adds the lead of the day.
	 */
	public void daily(MinecraftServer server, GenePools pools, long day) {
		Registry<Gene> genes = server.registryAccess().lookupOrThrow(GENES);
		counts.removeIf(count -> count.day() <= day - DAYS);
		cooldowns.removeIf(cooldown -> cooldown.until() <= day);
		races.removeIf(race -> !race.active() && race.end() < day - KEPT_DAYS);
		for (Race race : List.copyOf(races)) {
			if (!race.active()) {
				continue;
			}
			if (kills(race.pair(), day) < END_KILLS) {
				end(server, race, day);
				continue;
			}
			races.set(races.indexOf(race), race.withLead(lead(genes, pools, race)));
		}
		setDirty();
	}

	/** The smallest start share for the relative rise. A gene that starts under it counts from it. */
	public static final float RISE_FLOOR = 0.01F;

	/**
	 * Returns the rise of a gene since the start of the race, relative to its start share: (now - start) / start. A
	 * fall counts as 0. A start under {@link #RISE_FLOOR} counts as the floor.
	 */
	public static float relativeRise(float now, float start) {
		return Math.max(0.0F, now - start) / Math.max(start, RISE_FLOOR);
	}

	/**
	 * Returns the lead of the race: 100 x (K - P) / (K + P). The race is about who adapts faster, so each side counts
	 * the relative rise of its genes since the start. K is the mean relative rise of the {@link #LEAD_GENES} killer
	 * genes that rose the most. P is the mean relative rise of the prey genes that counter predators.
	 */
	public static int lead(Registry<Gene> genes, GenePools pools, Race race) {
		Pair pair = race.pair();
		Map<Identifier, Float> killer = pools.pool(pair.killer(), pair.category());
		float k = (float) killer.entrySet().stream()
				.mapToDouble(entry -> relativeRise(entry.getValue(), race.killerStart().getOrDefault(entry.getKey(), 0.0F)))
				.boxed().sorted(Comparator.reverseOrder()).limit(LEAD_GENES).mapToDouble(Double::doubleValue)
				.average().orElse(0.0);
		List<Float> counters = new ArrayList<>();
		for (var entry : genes.entrySet()) {
			Gene gene = entry.getValue();
			if (gene.counters(PREDATOR) && gene.species().stream().anyMatch(holder ->
					net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(holder.value()).equals(pair.prey()))) {
				Identifier id = entry.getKey().identifier();
				counters.add(relativeRise(pools.frequency(pair.prey(), pair.category(), id),
						race.preyStart().getOrDefault(id, 0.0F)));
			}
		}
		float p = counters.isEmpty() ? 0.0F : (float) counters.stream().mapToDouble(Float::doubleValue).average().orElse(0.0);
		return k + p <= 0.0F ? 0 : Math.round(100.0F * (k - p) / (k + p));
	}

	/**
	 * Returns the killer genes that the lead looks at: the {@link #LEAD_GENES} genes with the most relative rise since
	 * the start of the race.
	 */
	public static List<Identifier> leadGenes(GenePools pools, Race race) {
		Map<Identifier, Float> killer = pools.pool(race.pair().killer(), race.pair().category());
		Map<Identifier, Float> rise = new HashMap<>();
		killer.forEach((gene, value) -> rise.put(gene, relativeRise(value, race.killerStart().getOrDefault(gene, 0.0F))));
		return rise.entrySet().stream().sorted(Map.Entry.<Identifier, Float>comparingByValue().reversed()
				.thenComparing(entry -> entry.getKey().toString())).limit(LEAD_GENES).map(Map.Entry::getKey).toList();
	}
}
