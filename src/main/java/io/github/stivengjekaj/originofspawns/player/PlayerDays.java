package io.github.stivengjekaj.originofspawns.player;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;

import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The day of now for the daily pressure of the players, and what each player did in it. The world saves it in
 * {@code data/originofspawns/player_days.dat}, so a server stop loses nothing.
 */
public final class PlayerDays extends SavedData {
	/**
	 * What one player did in the day of now: the seconds in each biome category, and its pressures with their
	 * weights.
	 */
	public record Day(Map<BiomeCategory, Integer> seconds, Map<Identifier, Float> pressures) {
		public static final Codec<Day> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.unboundedMap(BiomeCategory.CODEC, Codec.INT).optionalFieldOf("seconds", Map.of()).forGetter(Day::seconds),
				Codec.unboundedMap(Identifier.CODEC, Codec.FLOAT).optionalFieldOf("pressures", Map.of())
						.forGetter(Day::pressures)
		).apply(instance, (seconds, pressures) -> new Day(new EnumMap<>(seconds.isEmpty()
				? Map.of(BiomeCategory.TEMPERATE, 0) : seconds), new HashMap<>(pressures))));
	}

	public static final Codec<PlayerDays> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.LONG.optionalFieldOf("day", -1L).forGetter(data -> data.day),
			Codec.unboundedMap(UUIDUtil.STRING_CODEC, Day.CODEC).optionalFieldOf("players", Map.of())
					.forGetter(data -> data.players)
	).apply(instance, PlayerDays::new));

	public static final SavedDataType<PlayerDays> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("player_days"), PlayerDays::new, CODEC, null);

	private long day = -1L;
	private final Map<UUID, Day> players = new HashMap<>();

	public PlayerDays() {
	}

	private PlayerDays(long day, Map<UUID, Day> players) {
		this.day = day;
		this.players.putAll(players);
	}

	public static PlayerDays get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public long day() {
		return day;
	}

	public void setDay(long day) {
		this.day = day;
		setDirty();
	}

	/**
	 * Returns the record of the player for the day of now, and makes one if it has none.
	 */
	public Day player(UUID player) {
		setDirty();
		return players.computeIfAbsent(player, id -> new Day(new EnumMap<>(BiomeCategory.class), new HashMap<>()));
	}

	public Map<UUID, Day> players() {
		return players;
	}

	public void clear() {
		players.clear();
		setDirty();
	}
}
