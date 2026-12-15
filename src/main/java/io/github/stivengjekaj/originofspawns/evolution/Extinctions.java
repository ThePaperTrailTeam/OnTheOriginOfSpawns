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
 * The kills of players for each species in each biome category, and the extinct species. The world saves them in
 * {@code data/originofspawns/extinctions.dat}.
 */
public final class Extinctions extends SavedData {
	/**
	 * A species in a biome category.
	 */
	public record Key(Identifier species, BiomeCategory category) {
		public static final Codec<Key> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("species").forGetter(Key::species),
				BiomeCategory.CODEC.fieldOf("category").forGetter(Key::category)
		).apply(instance, Key::new));
	}

	/**
	 * The kills of one day.
	 */
	public record DayKills(Key key, long day, int kills) {
		public static final Codec<DayKills> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Key.CODEC.fieldOf("key").forGetter(DayKills::key),
				Codec.LONG.fieldOf("day").forGetter(DayKills::day),
				Codec.INT.fieldOf("kills").forGetter(DayKills::kills)
		).apply(instance, DayKills::new));
	}

	/**
	 * An extinct species, and the day when it comes back.
	 */
	public record Extinct(Key key, long until) {
		public static final Codec<Extinct> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Key.CODEC.fieldOf("key").forGetter(Extinct::key),
				Codec.LONG.fieldOf("until").forGetter(Extinct::until)
		).apply(instance, Extinct::new));
	}

	public static final Codec<Extinctions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			DayKills.CODEC.listOf().optionalFieldOf("kills", List.of()).forGetter(data -> data.kills),
			Extinct.CODEC.listOf().optionalFieldOf("extinct", List.of()).forGetter(data -> data.extinct),
			Key.CODEC.listOf().optionalFieldOf("warned", List.of()).forGetter(data -> data.warned)
	).apply(instance, Extinctions::new));

	public static final SavedDataType<Extinctions> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("extinctions"), Extinctions::new, CODEC, null);

	/**
	 * The number of days that a kill counts.
	 */
	public static final int COUNT_DAYS = 3;

	private final List<DayKills> kills = new ArrayList<>();
	private final List<Extinct> extinct = new ArrayList<>();
	private final List<Key> warned = new ArrayList<>();

	public Extinctions() {
	}

	private Extinctions(List<DayKills> kills, List<Extinct> extinct, List<Key> warned) {
		this.kills.addAll(kills);
		this.extinct.addAll(extinct);
		this.warned.addAll(warned);
	}

	public static Extinctions get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/**
	 * Counts one kill on the day, and forgets the kills of the days before the last {@link #COUNT_DAYS} days.
	 *
	 * @return the kills of the species in the category in the last {@link #COUNT_DAYS} days
	 */
	public int addKill(Key key, long day) {
		forgetBefore(day - COUNT_DAYS + 1);
		int index = -1;
		for (int i = 0; i < kills.size(); i++) {
			if (kills.get(i).key().equals(key) && kills.get(i).day() == day) {
				index = i;
			}
		}
		if (index < 0) {
			kills.add(new DayKills(key, day, 1));
		} else {
			kills.set(index, new DayKills(key, day, kills.get(index).kills() + 1));
		}
		setDirty();
		return kills(key, day);
	}

	/**
	 * Returns the kills of the species in the category in the last {@link #COUNT_DAYS} days.
	 */
	public int kills(Key key, long day) {
		return kills.stream().filter(entry -> entry.key().equals(key) && entry.day() > day - COUNT_DAYS
				&& entry.day() <= day).mapToInt(DayKills::kills).sum();
	}

	private void forgetBefore(long day) {
		if (kills.removeIf(entry -> entry.day() < day)) {
			setDirty();
		}
	}

	/**
	 * Marks the warning for the species in the category.
	 *
	 * @return true if the players did not get the warning yet
	 */
	public boolean warn(Key key) {
		if (warned.contains(key)) {
			return false;
		}
		warned.add(key);
		setDirty();
		return true;
	}

	/**
	 * Forgets the kills of the species in the category, for example at the start of a bottleneck.
	 */
	public void resetKills(Key key) {
		if (kills.removeIf(entry -> entry.key().equals(key))) {
			setDirty();
		}
	}

	public boolean isExtinct(Key key) {
		return extinct.stream().anyMatch(entry -> entry.key().equals(key));
	}

	public List<Extinct> extinct() {
		return List.copyOf(extinct);
	}

	/**
	 * Makes the species extinct in the category until the day. Its kills and its warning go away.
	 */
	public void makeExtinct(Key key, long until) {
		extinct.removeIf(entry -> entry.key().equals(key));
		extinct.add(new Extinct(key, until));
		kills.removeIf(entry -> entry.key().equals(key));
		warned.remove(key);
		setDirty();
	}

	/**
	 * Ends the extinction of the species in the category now, with no return step.
	 */
	public void lift(Key key) {
		if (extinct.removeIf(entry -> entry.key().equals(key))) {
			setDirty();
		}
	}

	/**
	 * Ends each extinction whose day came, and forgets the old kills and the warnings with no kills.
	 *
	 * @return the species that come back now
	 */
	public List<Key> endBefore(long day) {
		forgetBefore(day - COUNT_DAYS + 1);
		List<Key> ended = new ArrayList<>();
		for (Extinct entry : List.copyOf(extinct)) {
			if (entry.until() <= day) {
				extinct.remove(entry);
				ended.add(entry.key());
				setDirty();
			}
		}
		if (warned.removeIf(key -> kills(key, day) == 0)) {
			setDirty();
		}
		return ended;
	}

	/**
	 * Forgets the kill counts, after a change of the pool scope. The extinct species stay extinct.
	 */
	public void resetCounts() {
		kills.clear();
		warned.clear();
		setDirty();
	}
}
