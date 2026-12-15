package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The state of the population events of a world: bottlenecks, radiations, and the times of the mass extinctions. The
 * world saves it in {@code data/originofspawns/population_events.dat}.
 */
public final class PopulationEvents extends SavedData {
	/**
	 * A pool: the pool of a species in a category, or a local pool when {@code local} is more than 0.
	 */
	public record PoolRef(Identifier species, BiomeCategory category, int local) {
		public static final Codec<PoolRef> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("species").forGetter(PoolRef::species),
				BiomeCategory.CODEC.fieldOf("category").forGetter(PoolRef::category),
				Codec.INT.optionalFieldOf("local", 0).forGetter(PoolRef::local)
		).apply(instance, PoolRef::new));

		public static PoolRef of(LocalPool pool) {
			return new PoolRef(pool.species(), pool.category(), pool.id());
		}

		public static PoolRef of(Identifier species, BiomeCategory category) {
			return new PoolRef(species, category, 0);
		}
	}

	/**
	 * A timer of an event in a pool. The event runs before {@code end}, and it cannot start again before
	 * {@code cooldownEnd}.
	 */
	public record Timer(PoolRef pool, long end, long cooldownEnd) {
		public static final Codec<Timer> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				PoolRef.CODEC.fieldOf("pool").forGetter(Timer::pool),
				Codec.LONG.fieldOf("end").forGetter(Timer::end),
				Codec.LONG.fieldOf("cooldown_end").forGetter(Timer::cooldownEnd)
		).apply(instance, Timer::new));
	}

	/**
	 * The founder pools of a species on one day.
	 */
	public record FounderDay(Identifier species, long day, int count) {
		public static final Codec<FounderDay> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("species").forGetter(FounderDay::species),
				Codec.LONG.fieldOf("day").forGetter(FounderDay::day),
				Codec.INT.fieldOf("count").forGetter(FounderDay::count)
		).apply(instance, FounderDay::new));
	}

	/**
	 * The win of an invasion of a species in a category.
	 */
	public record Win(Identifier species, BiomeCategory category, long day) {
		public static final Codec<Win> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("species").forGetter(Win::species),
				BiomeCategory.CODEC.fieldOf("category").forGetter(Win::category),
				Codec.LONG.fieldOf("day").forGetter(Win::day)
		).apply(instance, Win::new));
	}

	/**
	 * A count of a pool on one day: its deaths, or 1 for a day on which it drifted.
	 */
	public record DayCount(PoolRef pool, long day, int count) {
		public static final Codec<DayCount> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				PoolRef.CODEC.fieldOf("pool").forGetter(DayCount::pool),
				Codec.LONG.fieldOf("day").forGetter(DayCount::day),
				Codec.INT.fieldOf("count").forGetter(DayCount::count)
		).apply(instance, DayCount::new));
	}

	/** The days that the deaths and the drift days stay. */
	public static final int KEPT_DAYS = 3;

	public static final Codec<PopulationEvents> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Timer.CODEC.listOf().optionalFieldOf("bottlenecks", List.of()).forGetter(events -> events.bottlenecks),
			Codec.unboundedMap(BiomeCategory.CODEC, Codec.LONG).optionalFieldOf("radiations", Map.of())
					.forGetter(events -> events.radiations),
			Codec.LONG.optionalFieldOf("last_mass_extinction", -1L).forGetter(events -> events.lastMassExtinction),
			Codec.LONG.optionalFieldOf("last_wither_extinction", -1L).forGetter(events -> events.lastWitherExtinction),
			FounderDay.CODEC.listOf().optionalFieldOf("founder_days", List.of()).forGetter(events -> events.founderDays),
			Win.CODEC.listOf().optionalFieldOf("invasion_wins", List.of()).forGetter(events -> events.wins),
			DayCount.CODEC.listOf().optionalFieldOf("deaths", List.of()).forGetter(events -> events.deaths),
			DayCount.CODEC.listOf().optionalFieldOf("drift_days", List.of()).forGetter(events -> events.driftDays),
			Codec.unboundedMap(Identifier.CODEC, Codec.unboundedMap(BiomeCategory.CODEC,
					Codec.unboundedMap(Identifier.CODEC, Codec.FLOAT))).optionalFieldOf("base_genes").forGetter(events -> events.base),
			Codec.unboundedMap(BiomeCategory.CODEC, Codec.LONG).optionalFieldOf("half_spawn", Map.of())
					.forGetter(events -> events.halfSpawn),
			Codec.unboundedMap(BiomeCategory.CODEC, Codec.STRING.listOf()).optionalFieldOf("radiation_families", Map.of())
					.forGetter(events -> events.radiationFamilies)
	).apply(instance, PopulationEvents::new));

	public static final SavedDataType<PopulationEvents> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("population_events"), PopulationEvents::new, CODEC, null);

	/** The most that the events multiply selection. */
	public static final float MAX_SELECTION = 3.0F;
	/** The most that the events multiply mutation. */
	public static final float MAX_MUTATION = 4.0F;
	/** The selection multiplier in a bottleneck. */
	public static final float BOTTLENECK_SELECTION = 2.0F;
	/** The selection multiplier in a radiating category. */
	public static final float RADIATION_SELECTION = 3.0F;
	/** The mutation multiplier in a radiating category. */
	public static final float RADIATION_MUTATION = 4.0F;

	private final List<Timer> bottlenecks = new ArrayList<>();
	private final Map<BiomeCategory, Long> radiations = new EnumMap<>(BiomeCategory.class);
	private long lastMassExtinction = -1L;
	private long lastWitherExtinction = -1L;
	private final List<FounderDay> founderDays = new ArrayList<>();
	private final List<Win> wins = new ArrayList<>();
	private final List<DayCount> deaths = new ArrayList<>();
	private final List<DayCount> driftDays = new ArrayList<>();
	private Optional<Map<Identifier, Map<BiomeCategory, Map<Identifier, Float>>>> base = Optional.empty();
	private final Map<BiomeCategory, Long> halfSpawn = new EnumMap<>(BiomeCategory.class);
	private final Map<BiomeCategory, List<String>> radiationFamilies = new EnumMap<>(BiomeCategory.class);

	public PopulationEvents() {
	}

	private PopulationEvents(List<Timer> bottlenecks, Map<BiomeCategory, Long> radiations, long lastMassExtinction,
			long lastWitherExtinction, List<FounderDay> founderDays, List<Win> wins, List<DayCount> deaths,
			List<DayCount> driftDays, Optional<Map<Identifier, Map<BiomeCategory, Map<Identifier, Float>>>> base,
			Map<BiomeCategory, Long> halfSpawn, Map<BiomeCategory, List<String>> radiationFamilies) {
		this.base = base;
		this.halfSpawn.putAll(halfSpawn);
		this.radiationFamilies.putAll(radiationFamilies);
		this.deaths.addAll(deaths);
		this.driftDays.addAll(driftDays);
		this.founderDays.addAll(founderDays);
		this.wins.addAll(wins);
		this.bottlenecks.addAll(bottlenecks);
		this.radiations.putAll(radiations);
		this.lastMassExtinction = lastMassExtinction;
		this.lastWitherExtinction = lastWitherExtinction;
	}

	public static PopulationEvents get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/**
	 * Returns the timer of the bottleneck of the pool, while the bottleneck runs on the day.
	 */
	public Optional<Timer> bottleneck(PoolRef pool, long day) {
		return bottlenecks.stream().filter(timer -> timer.pool().equals(pool) && timer.end() > day).findFirst();
	}

	/**
	 * Starts a bottleneck in the pool, unless one runs or its cooldown runs.
	 *
	 * @return true if the bottleneck starts
	 */
	public boolean startBottleneck(PoolRef pool, long day, int days, int cooldownDays, boolean ignoreCooldown) {
		Optional<Timer> old = bottlenecks.stream().filter(timer -> timer.pool().equals(pool)).findFirst();
		if (old.isPresent() && (old.get().end() > day || !ignoreCooldown && old.get().cooldownEnd() > day)) {
			return false;
		}
		old.ifPresent(bottlenecks::remove);
		bottlenecks.add(new Timer(pool, day + days, day + days + cooldownDays));
		setDirty();
		return true;
	}

	/**
	 * Ends the bottleneck of the pool now, for example at a mass extinction. Its cooldown stays.
	 */
	public void endBottleneck(PoolRef pool, long day) {
		for (Timer timer : List.copyOf(bottlenecks)) {
			if (timer.pool().equals(pool) && timer.end() > day) {
				bottlenecks.set(bottlenecks.indexOf(timer), new Timer(pool, day, timer.cooldownEnd()));
				setDirty();
			}
		}
	}

	/**
	 * Returns the bottlenecks whose last day was the day before, so that their end message can go out. It also
	 * forgets the timers whose cooldown is over.
	 */
	public List<PoolRef> bottlenecksEndingOn(long day) {
		List<PoolRef> ended = bottlenecks.stream().filter(timer -> timer.end() == day).map(Timer::pool).toList();
		if (bottlenecks.removeIf(timer -> timer.cooldownEnd() <= day && timer.end() <= day)) {
			setDirty();
		}
		return ended;
	}

	/**
	 * Returns the founder pools of the species on the day.
	 */
	public int founders(Identifier species, long day) {
		return founderDays.stream().filter(entry -> entry.species().equals(species) && entry.day() == day)
				.mapToInt(FounderDay::count).sum();
	}

	/**
	 * Counts a founder pool of the species on the day, and forgets the days before.
	 */
	public void countFounders(Identifier species, long day) {
		int count = founders(species, day);
		founderDays.removeIf(entry -> entry.day() < day || entry.species().equals(species));
		founderDays.add(new FounderDay(species, day, count + 1));
		setDirty();
	}

	/**
	 * Returns true if an invasion of the species can win in the category: no win there in the last days.
	 */
	public boolean canWin(Identifier species, BiomeCategory category, long day, int cooldownDays) {
		return wins.stream().noneMatch(win -> win.species().equals(species) && win.category() == category
				&& day - win.day() < cooldownDays);
	}

	public void markWin(Identifier species, BiomeCategory category, long day) {
		wins.removeIf(win -> win.species().equals(species) && win.category() == category);
		wins.add(new Win(species, category, day));
		setDirty();
	}

	/**
	 * Counts a death in the pool on the day.
	 */
	public void countDeath(PoolRef pool, long day) {
		deaths.removeIf(entry -> entry.day() <= day - KEPT_DAYS);
		int index = -1;
		for (int i = 0; i < deaths.size(); i++) {
			if (deaths.get(i).pool().equals(pool) && deaths.get(i).day() == day) {
				index = i;
			}
		}
		if (index < 0) {
			deaths.add(new DayCount(pool, day, 1));
		} else {
			deaths.set(index, new DayCount(pool, day, deaths.get(index).count() + 1));
		}
		setDirty();
	}

	/**
	 * Returns the deaths of the pool in the {@link #KEPT_DAYS} days before and with the day.
	 */
	public int deaths(PoolRef pool, long day) {
		return deaths.stream().filter(entry -> entry.pool().equals(pool) && entry.day() > day - KEPT_DAYS
				&& entry.day() <= day).mapToInt(DayCount::count).sum();
	}

	/**
	 * Marks that the pool drifted on the day.
	 */
	public void markDrift(PoolRef pool, long day) {
		driftDays.removeIf(entry -> entry.day() <= day - KEPT_DAYS || entry.pool().equals(pool) && entry.day() == day);
		driftDays.add(new DayCount(pool, day, 1));
		setDirty();
	}

	/**
	 * Returns true if the pool drifted on 2 or more of the {@link #KEPT_DAYS} days before and with the day.
	 */
	public boolean drifting(PoolRef pool, long day) {
		return driftDays.stream().filter(entry -> entry.pool().equals(pool) && entry.day() > day - KEPT_DAYS
				&& entry.day() <= day).count() >= 2L;
	}

	/**
	 * Keeps the gene tables of the pools as the base genes, one time. A mass extinction resets the pools to them.
	 */
	public void recordBase(GenePools pools) {
		if (base.isPresent()) {
			return;
		}
		Map<Identifier, Map<BiomeCategory, Map<Identifier, Float>>> tables = new java.util.HashMap<>();
		pools.pools().forEach((species, categories) -> categories.forEach(category -> tables
				.computeIfAbsent(species, key -> new EnumMap<>(BiomeCategory.class))
				.put(category, Map.copyOf(pools.pool(species, category)))));
		base = Optional.of(tables);
		setDirty();
	}

	/**
	 * Returns the base genes of the pool of the species in the category. A pool with no base has none.
	 */
	public Map<Identifier, Float> base(Identifier species, BiomeCategory category) {
		return base.map(tables -> tables.getOrDefault(species, Map.of()).getOrDefault(category, Map.of())).orElse(Map.of());
	}

	public boolean hasBase() {
		return base.isPresent();
	}

	/**
	 * Returns true if the species of the category spawn at half the rate on the day.
	 */
	public boolean halfSpawn(BiomeCategory category, long day) {
		return halfSpawn.getOrDefault(category, -1L) > day;
	}

	public void startHalfSpawn(BiomeCategory category, long end) {
		halfSpawn.put(category, end);
		setDirty();
	}

	/**
	 * Counts a pure family that a mob of a radiating category carries.
	 */
	public void countRadiationFamily(BiomeCategory category, String family) {
		List<String> families = new ArrayList<>(radiationFamilies.getOrDefault(category, List.of()));
		if (!families.contains(family)) {
			families.add(family);
			radiationFamilies.put(category, List.copyOf(families));
			setDirty();
		}
	}

	/**
	 * Returns the pure families of the radiation of the category, and forgets them.
	 */
	public List<String> takeRadiationFamilies(BiomeCategory category) {
		List<String> families = radiationFamilies.remove(category);
		setDirty();
		return families == null ? List.of() : families;
	}

	public boolean radiating(BiomeCategory category, long day) {
		return radiations.getOrDefault(category, -1L) > day;
	}

	public long radiationEnd(BiomeCategory category) {
		return radiations.getOrDefault(category, -1L);
	}

	public void startRadiation(BiomeCategory category, long end) {
		radiations.put(category, end);
		radiationFamilies.remove(category);
		setDirty();
	}

	public long lastMassExtinction() {
		return lastMassExtinction;
	}

	public long lastWitherExtinction() {
		return lastWitherExtinction;
	}

	public void markMassExtinction(long day, boolean wither) {
		lastMassExtinction = day;
		if (wither) {
			lastWitherExtinction = day;
		}
		setDirty();
	}

	/**
	 * Returns the multiplier of selection in the pool on the day: 2 in a bottleneck, 3 in a radiating category, and
	 * {@link #MAX_SELECTION} at most.
	 */
	/** The selection multiplier of the Red Queen state for all pools. It counts in the cap of 3. */
	private static volatile float globalSelection = 1.0F;

	public static void setGlobalSelection(float multiplier) {
		globalSelection = multiplier;
	}

	public static float globalSelection() {
		return globalSelection;
	}

	public float selectionMultiplier(PoolRef pool, long day) {
		float result = globalSelection;
		if (bottleneck(pool, day).isPresent()) {
			result *= BOTTLENECK_SELECTION;
		}
		if (radiating(pool.category(), day)) {
			result *= RADIATION_SELECTION;
		}
		return Math.min(result, MAX_SELECTION);
	}

	/**
	 * Returns the multiplier of mutation in the pool on the day: 0 in a bottleneck, 4 in a radiating category, and
	 * {@link #MAX_MUTATION} at most.
	 */
	public float mutationMultiplier(PoolRef pool, long day) {
		float result = 1.0F;
		if (bottleneck(pool, day).isPresent()) {
			result = 0.0F;
		}
		if (radiating(pool.category(), day)) {
			result *= RADIATION_MUTATION;
		}
		return Math.min(result, MAX_MUTATION);
	}

	/**
	 * Forgets the counts and the timers of the events, after a change of the pool scope: the deaths, the drift days,
	 * the founder days, the invasion wins, and the bottleneck and radiation timers.
	 */
	public void resetCounts() {
		bottlenecks.clear();
		radiations.clear();
		founderDays.clear();
		wins.clear();
		deaths.clear();
		driftDays.clear();
		setDirty();
	}
}
