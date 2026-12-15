package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The Red Queen meter: one value for the world, from -100 (the mobs lead) to +100 (the players lead). At each dawn it
 * moves 25% of the way to the target of the last 3 days. A state of 3 dawns at -60 or less, or at +60 or more, makes
 * selection weaker or stronger in all pools.
 */
public final class RedQueen extends SavedData {
	public static final int DAYS = 3;
	public static final int HISTORY_DAYS = 30;
	/** A player with this much play in the last 3 days is active: 1 hour. */
	public static final long ACTIVE_TICKS = 72_000L;
	public static final float STEP = 0.25F;
	public static final float START = 60.0F;
	public static final float END = 40.0F;
	public static final int STREAK = 3;
	public static final float MOBS_LEAD_SELECTION = 0.75F;
	public static final float PLAYERS_LEAD_SELECTION = 1.25F;
	/** The perk share divides the mean of the filled slots by 8, as the design says: "Perks 5 of 8". */
	public static final float PERK_DIVISOR = 8.0F;

	public enum State implements StringRepresentable {
		EVEN, MOBS_LEAD, PLAYERS_LEAD;

		public static final Codec<State> CODEC = StringRepresentable.fromEnum(State::values);

		@Override
		public String getSerializedName() {
			return name().toLowerCase(java.util.Locale.ROOT);
		}

		public float selection() {
			return switch (this) {
				case EVEN -> 1.0F;
				case MOBS_LEAD -> MOBS_LEAD_SELECTION;
				case PLAYERS_LEAD -> PLAYERS_LEAD_SELECTION;
			};
		}
	}

	/** The counts of one day. */
	public static final class Day {
		float strongKills;
		float allKills;
		Map<String, Integer> pressureKills = new HashMap<>();
		int playerDeaths;
		Map<UUID, Long> playTicks = new HashMap<>();
		Set<String> pools = new HashSet<>();

		static final Codec<Day> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("strong_kills", 0.0F).forGetter(day -> day.strongKills),
				Codec.FLOAT.optionalFieldOf("all_kills", 0.0F).forGetter(day -> day.allKills),
				Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("pressure_kills", Map.of())
						.forGetter(day -> day.pressureKills),
				Codec.INT.optionalFieldOf("player_deaths", 0).forGetter(day -> day.playerDeaths),
				Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.LONG).optionalFieldOf("play_ticks", Map.of())
						.forGetter(day -> day.playTicks),
				Codec.STRING.listOf().optionalFieldOf("pools", List.of()).forGetter(day -> List.copyOf(day.pools))
		).apply(instance, (strong, all, pressures, deaths, play, pools) -> {
			Day day = new Day();
			day.strongKills = strong;
			day.allKills = all;
			day.pressureKills = new HashMap<>(pressures);
			day.playerDeaths = deaths;
			day.playTicks = new HashMap<>(play);
			day.pools = new HashSet<>(pools);
			return day;
		}));
	}

	/** The 4 inputs of a dawn, from 0 to 1, and the target. */
	public record Inputs(float kills, float perks, float genes, float deaths, float target, int active,
			String mainPressure) {
	}

	public static final Codec<RedQueen> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.unboundedMap(Codec.STRING, Day.CODEC).optionalFieldOf("days", Map.of()).forGetter(data -> data.days),
			Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.INT).optionalFieldOf("perk_slots", Map.of())
					.forGetter(data -> data.perkSlots),
			Codec.FLOAT.optionalFieldOf("meter", 0.0F).forGetter(data -> data.meter),
			Codec.FLOAT.listOf().optionalFieldOf("history", List.of()).forGetter(data -> data.history),
			Codec.INT.optionalFieldOf("low_streak", 0).forGetter(data -> data.lowStreak),
			Codec.INT.optionalFieldOf("high_streak", 0).forGetter(data -> data.highStreak),
			State.CODEC.optionalFieldOf("state", State.EVEN).forGetter(data -> data.state),
			State.CODEC.listOf().optionalFieldOf("state_history", List.of()).forGetter(data -> data.stateHistory)
	).apply(instance, RedQueen::new));

	public static final SavedDataType<RedQueen> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("red_queen"), RedQueen::new, CODEC, null);

	private final Map<String, Day> days = new HashMap<>();
	/** The filled perk slots of each player, the last time the player played. */
	private final Map<UUID, Integer> perkSlots = new HashMap<>();
	private float meter;
	private final List<Float> history = new ArrayList<>();
	private int lowStreak;
	private int highStreak;
	private State state = State.EVEN;
	/** The state after each value of the history. */
	private final List<State> stateHistory = new ArrayList<>();
	private Inputs last = new Inputs(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0, "");

	public RedQueen() {
	}

	private RedQueen(Map<String, Day> days, Map<UUID, Integer> perkSlots, float meter, List<Float> history, int lowStreak,
			int highStreak, State state, List<State> stateHistory) {
		this.days.putAll(days);
		this.perkSlots.putAll(perkSlots);
		this.meter = meter;
		this.history.addAll(history);
		this.lowStreak = lowStreak;
		this.highStreak = highStreak;
		this.state = state;
		this.stateHistory.addAll(stateHistory);
	}

	public static RedQueen get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public static void register() {
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(server ->
				PopulationEvents.setGlobalSelection(get(server).state.selection()));
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server ->
				PopulationEvents.setGlobalSelection(1.0F));
	}

	public float meter() {
		return meter;
	}

	public State state() {
		return state;
	}

	public List<Float> history() {
		return List.copyOf(history);
	}

	/**
	 * Returns the state after each value of the history. An old world has no states for its first values, so the list
	 * can be shorter than the history. Its last entry is the state of the last value.
	 */
	public List<State> stateHistory() {
		return List.copyOf(stateHistory);
	}

	public Inputs lastInputs() {
		return last;
	}

	private Day day(long day) {
		setDirty();
		return days.computeIfAbsent(String.valueOf(day), key -> new Day());
	}

	/**
	 * Counts a kill by a player of a mob with genes. A mob with a tier 2 family counts 1 strong kill, and a mob with a
	 * tier 3 family counts 2. All kills count with 2 for a tier 3 kill.
	 */
	public static void onPlayerKill(MinecraftServer server, LivingEntity victim) {
		CarriedGenes genes = victim.getAttached(ModAttachments.GENES);
		if (genes == null) {
			return;
		}
		get(server).countKill(Evolution.today(server), genes.family().kind().firstTier());
	}

	public void countKill(long today, int tier) {
		Day day = day(today);
		day.allKills += tier >= 3 ? 2.0F : 1.0F;
		if (tier >= 3) {
			day.strongKills += 2.0F;
		} else if (tier == 2) {
			day.strongKills += 1.0F;
		}
	}

	/**
	 * Counts the pressures of a kill by a player, and the pool of each death.
	 */
	public static void onDeath(MinecraftServer server, String pool, List<String> pressures, boolean playerKill) {
		get(server).countDeath(Evolution.today(server), pool, pressures, playerKill);
	}

	public void countDeath(long today, String pool, List<String> pressures, boolean playerKill) {
		Day day = day(today);
		day.pools.add(pool);
		if (playerKill) {
			pressures.forEach(pressure -> day.pressureKills.merge(pressure, 1, Integer::sum));
		}
	}

	public static void onPlayerDeath(MinecraftServer server) {
		get(server).countPlayerDeath(Evolution.today(server));
	}

	public void countPlayerDeath(long today) {
		day(today).playerDeaths++;
	}

	/**
	 * Counts one second of play of the player, and keeps the count of its filled perk slots.
	 */
	public static void playSecond(ServerPlayer player, PlayerEvolution data) {
		MinecraftServer server = player.level().getServer();
		int filled = (int) data.slots.stream().filter(slot -> slot.perk().isPresent()).count();
		get(server).countPlay(Evolution.today(server), player.getUUID(), 20L, filled);
	}

	public void countPlay(long today, UUID player, long ticks, int filledSlots) {
		day(today).playTicks.merge(player, ticks, Long::sum);
		perkSlots.put(player, filledSlots);
	}

	/**
	 * Finds the 4 inputs from the last 3 days up to the day.
	 */
	public Inputs inputs(MinecraftServer server, long today) {
		float strong = 0.0F;
		float all = 0.0F;
		int deaths = 0;
		Map<String, Integer> pressures = new HashMap<>();
		Map<UUID, Long> play = new HashMap<>();
		Set<String> pools = new HashSet<>();
		for (long one = today - DAYS + 1; one <= today; one++) {
			Day day = days.get(String.valueOf(one));
			if (day == null) {
				continue;
			}
			strong += day.strongKills;
			all += day.allKills;
			deaths += day.playerDeaths;
			day.pressureKills.forEach((pressure, count) -> pressures.merge(pressure, count, Integer::sum));
			day.playTicks.forEach((player, ticks) -> play.merge(player, ticks, Long::sum));
			pools.addAll(day.pools);
		}
		List<UUID> active = play.entrySet().stream().filter(entry -> entry.getValue() >= ACTIVE_TICKS)
				.map(Map.Entry::getKey).toList();
		if (active.isEmpty()) {
			return new Inputs(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0, "");
		}
		float kills = all > 0.0F ? strong / all : 0.0F;
		float perks = (float) active.stream().mapToInt(player -> perkSlots.getOrDefault(player, 0)).average().orElse(0.0)
				/ PERK_DIVISOR;
		// The main damage: the pressure with the most player kills. A tie takes the id that comes first.
		String main = "";
		int most = 0;
		for (String pressure : pressures.keySet().stream().sorted().toList()) {
			if (pressures.get(pressure) > most) {
				main = pressure;
				most = pressures.get(pressure);
			}
		}
		float genes = main.isEmpty() || pools.isEmpty() ? 0.0F : geneShare(server, Identifier.parse(main), pools);
		float death = deaths + 3.0F * active.size() > 0 ? deaths / (deaths + 3.0F * active.size()) : 0.0F;
		float player = 0.7F * kills + 0.3F * perks;
		float mob = 0.7F * genes + 0.3F * death;
		return new Inputs(kills, perks, genes, death, 100.0F * (player - mob), active.size(), main);
	}

	/**
	 * Returns the mean over the pools of the sum of the frequencies of the genes that counter the pressure, at most 1.
	 */
	private static float geneShare(MinecraftServer server, Identifier pressure, Set<String> pools) {
		var registry = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		GenePools genePools = GenePools.get(server);
		LocalPools locals = LocalPools.get(server);
		double sum = 0.0;
		int count = 0;
		for (String pool : pools) {
			Map<Identifier, Float> frequencies = frequencies(genePools, locals, pool);
			if (frequencies == null) {
				continue;
			}
			double share = 0.0;
			for (Map.Entry<Identifier, Float> entry : frequencies.entrySet()) {
				Gene gene = registry.getValue(entry.getKey());
				if (gene != null && gene.counters().identifier().equals(pressure)) {
					share += entry.getValue();
				}
			}
			sum += Math.min(1.0, share);
			count++;
		}
		return count == 0 ? 0.0F : (float) (sum / count);
	}

	private static Map<Identifier, Float> frequencies(GenePools genePools, LocalPools locals, String pool) {
		String[] parts = pool.split("\\|");
		if (parts[0].equals("local")) {
			return locals.byId(Integer.parseInt(parts[1])).map(local -> local.genes().frequencies()).orElse(null);
		}
		return BiomeCategory.byName(parts[1]).map(category -> genePools.pool(Identifier.parse(parts[0]), category))
				.orElse(null);
	}

	public static String poolKey(Identifier species, BiomeCategory category) {
		return species + "|" + category.getSerializedName();
	}

	public static String localKey(int id) {
		return "local|" + id;
	}

	/**
	 * Moves the meter at dawn, keeps its history, and starts or ends a state with a message to all players.
	 */
	public static void dawn(MinecraftServer server, long today) {
		RedQueen queen = get(server);
		// The dawn of a new day closes the day before. The inputs are the last 3 full days.
		queen.last = queen.inputs(server, today - 1);
		State before = queen.state;
		queen.step(queen.last.target());
		queen.days.keySet().removeIf(day -> Long.parseLong(day) < today - DAYS - 1);
		queen.setDirty();
		PopulationEvents.setGlobalSelection(queen.state.selection());
		if (queen.state != before) {
			String key = switch (queen.state) {
				case MOBS_LEAD -> "message.originofspawns.red_queen.mobs_lead";
				case PLAYERS_LEAD -> "message.originofspawns.red_queen.players_lead";
				case EVEN -> "message.originofspawns.red_queen.even";
			};
			server.getPlayerList().broadcastSystemMessage(Component.translatable(key), false);
		}
	}

	/**
	 * Moves the meter 25% of the way to the target, and counts the streaks of the states.
	 */
	public void step(float target) {
		meter += STEP * (target - meter);
		history.add(meter);
		while (history.size() > HISTORY_DAYS) {
			history.removeFirst();
		}
		lowStreak = meter <= -START ? lowStreak + 1 : 0;
		highStreak = meter >= START ? highStreak + 1 : 0;
		if (state == State.MOBS_LEAD && meter > -END || state == State.PLAYERS_LEAD && meter < END) {
			state = State.EVEN;
		}
		if (state == State.EVEN && lowStreak >= STREAK) {
			state = State.MOBS_LEAD;
		} else if (state == State.EVEN && highStreak >= STREAK) {
			state = State.PLAYERS_LEAD;
		}
		stateHistory.add(state);
		while (stateHistory.size() > HISTORY_DAYS) {
			stateHistory.removeFirst();
		}
		setDirty();
	}
}
