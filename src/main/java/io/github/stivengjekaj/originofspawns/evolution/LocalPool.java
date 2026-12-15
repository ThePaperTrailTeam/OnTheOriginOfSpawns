package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * A pool of one species in one place: a center, a radius, and its own gene table. A mob of the species that spawns in
 * the radius takes its genes from it, and a death in the radius counts in it.
 */
public final class LocalPool {
	/**
	 * The deaths of the pool on one day, by pressure. The key "all" holds all deaths, and "player" the player kills.
	 */
	public record Day(long day, Map<String, Integer> counts) {
		public static final Codec<Day> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.LONG.fieldOf("day").forGetter(Day::day),
				Codec.unboundedMap(Codec.STRING, Codec.INT).fieldOf("counts").forGetter(Day::counts)
		).apply(instance, (day, counts) -> new Day(day, new HashMap<>(counts))));
	}

	/**
	 * The state of the pool that the events change.
	 *
	 * @param founders the number of founders, or 0 for a pool that did not start from founders
	 * @param invaderFrom the category of the pool of the founders, when the pool is an invasion
	 * @param fullRadiusDays the days in a row with the largest radius, for an invasion
	 * @param trend the last change of the radius of an invasion: 1 for growing, -1 for shrinking, 0 for none
	 */
	public record State(int founders, Optional<BiomeCategory> invaderFrom, int fullRadiusDays, int trend,
			Optional<String> isle) {
		public static final Codec<State> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.INT.optionalFieldOf("founders", 0).forGetter(State::founders),
				BiomeCategory.CODEC.optionalFieldOf("invader_from").forGetter(State::invaderFrom),
				Codec.INT.optionalFieldOf("full_radius_days", 0).forGetter(State::fullRadiusDays),
				Codec.INT.optionalFieldOf("trend", 0).forGetter(State::trend),
				Codec.STRING.optionalFieldOf("isle").forGetter(State::isle)
		).apply(instance, State::new));

		public State(int founders, Optional<BiomeCategory> invaderFrom, int fullRadiusDays, int trend) {
			this(founders, invaderFrom, fullRadiusDays, trend, Optional.empty());
		}

		public State(int founders, Optional<BiomeCategory> invaderFrom, int fullRadiusDays) {
			this(founders, invaderFrom, fullRadiusDays, 0);
		}

		/**
		 * Returns the state of the local pool of an isle of a Galapagos.
		 */
		public static State isle(String isle) {
			return new State(0, Optional.empty(), 0, 0, Optional.of(isle));
		}
	}

	/** The local pool of an isle of a Galapagos evolves this many times faster. */
	public static final float ISLE_SPEED = 3.0F;

	/**
	 * Returns true for the local pool of an isle of a Galapagos. It evolves 3 times faster, it does not end, and it
	 * does not count against the most pools of a species.
	 */
	public boolean isle() {
		return state.isle().isPresent();
	}

	/**
	 * Returns the speed of the pool: 3 for an isle of a Galapagos, 1 for the other pools.
	 */
	public float speed() {
		return isle() ? ISLE_SPEED : 1.0F;
	}

	public static final Codec<LocalPool> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.fieldOf("id").forGetter(LocalPool::id),
			Identifier.CODEC.fieldOf("species").forGetter(LocalPool::species),
			BiomeCategory.CODEC.fieldOf("category").forGetter(LocalPool::category),
			Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(LocalPool::dimension),
			BlockPos.CODEC.fieldOf("center").forGetter(LocalPool::center),
			Codec.INT.fieldOf("radius").forGetter(LocalPool::radius),
			GenePool.CODEC.fieldOf("genes").forGetter(LocalPool::genes),
			Codec.LONG.fieldOf("start_day").forGetter(LocalPool::startDay),
			Codec.LONG.fieldOf("last_death_day").forGetter(LocalPool::lastDeathDay),
			Day.CODEC.listOf().optionalFieldOf("days", List.of()).forGetter(pool -> pool.days),
			State.CODEC.optionalFieldOf("state", new State(0, Optional.empty(), 0, 0)).forGetter(LocalPool::state)
	).apply(instance, LocalPool::new));

	/** The radius of a new local pool, in blocks. */
	public static final int START_RADIUS = 48;
	/** The largest radius of a local pool, in blocks. */
	public static final int MAX_RADIUS = 256;
	/** The days that the pool keeps its death counts. */
	public static final int KEPT_DAYS = 10;

	private final int id;
	private final Identifier species;
	private final BiomeCategory category;
	private final ResourceKey<Level> dimension;
	private final BlockPos center;
	private int radius;
	private final GenePool genes;
	private final long startDay;
	private long lastDeathDay;
	private final List<Day> days;
	private State state;

	public LocalPool(int id, Identifier species, BiomeCategory category, ResourceKey<Level> dimension, BlockPos center,
			int radius, GenePool genes, long startDay, long lastDeathDay, List<Day> days, State state) {
		this.id = id;
		this.species = species;
		this.category = category;
		this.dimension = dimension;
		this.center = center.immutable();
		this.radius = radius;
		this.genes = genes;
		this.startDay = startDay;
		this.lastDeathDay = lastDeathDay;
		this.days = new ArrayList<>(days);
		this.state = state;
	}

	public int id() {
		return id;
	}

	public Identifier species() {
		return species;
	}

	public BiomeCategory category() {
		return category;
	}

	public ResourceKey<Level> dimension() {
		return dimension;
	}

	public BlockPos center() {
		return center;
	}

	public int radius() {
		return radius;
	}

	public void setRadius(int radius) {
		this.radius = Math.max(0, Math.min(MAX_RADIUS, radius));
	}

	public GenePool genes() {
		return genes;
	}

	public long startDay() {
		return startDay;
	}

	public long lastDeathDay() {
		return lastDeathDay;
	}

	public State state() {
		return state;
	}

	public void setState(State state) {
		this.state = state;
	}

	/**
	 * Returns true if the place is in the radius of the pool, in the same dimension. The check is in the horizontal
	 * plane, so a cave under the center is in the pool.
	 */
	public boolean contains(ResourceKey<Level> dimension, BlockPos pos) {
		if (!this.dimension.equals(dimension) || radius <= 0) {
			return false;
		}
		long dx = pos.getX() - center.getX();
		long dz = pos.getZ() - center.getZ();
		return dx * dx + dz * dz <= (long) radius * radius;
	}

	/**
	 * Counts a death on the day, for each key: "all", the ids of the matched pressures, and "player" for a kill of a
	 * player.
	 */
	public void count(long day, List<String> keys) {
		lastDeathDay = Math.max(lastDeathDay, day);
		Day today = days.isEmpty() || days.getLast().day() != day ? null : days.getLast();
		if (today == null) {
			today = new Day(day, new HashMap<>());
			days.add(today);
		}
		today.counts().merge("all", 1, Integer::sum);
		for (String key : keys) {
			today.counts().merge(key, 1, Integer::sum);
		}
		days.removeIf(each -> each.day() <= day - KEPT_DAYS);
	}

	/**
	 * Forgets all counts of the key, for example the player kills at the start of a bottleneck.
	 */
	public void reset(String key) {
		days.forEach(day -> day.counts().remove(key));
	}

	/**
	 * Returns the count of the key in the last days before and with the day.
	 */
	public int count(String key, long day, int lastDays) {
		int total = 0;
		for (Day each : days) {
			if (each.day() > day - lastDays && each.day() <= day) {
				total += each.counts().getOrDefault(key, 0);
			}
		}
		return total;
	}

	/**
	 * Returns the deaths of each pressure in the last days before and with the day. The keys "all" and "player" are
	 * not in the result.
	 */
	public Map<String, Integer> pressures(long day, int lastDays) {
		Map<String, Integer> result = new HashMap<>();
		for (Day each : days) {
			if (each.day() > day - lastDays && each.day() <= day) {
				each.counts().forEach((key, count) -> {
					if (!key.equals("all") && !key.equals("player")) {
						result.merge(key, count, Integer::sum);
					}
				});
			}
		}
		return result;
	}
}
