package io.github.stivengjekaj.originofspawns.notebook;

import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The history of the world: each extinction, return, and population event, with its day. The world saves it in
 * {@code data/originofspawns/world_history.dat}. The World history chapter of the notebook shows it.
 */
public final class WorldHistory extends SavedData {
	/** The prefix of the notebook keys of the history. */
	public static final String KEYS = "screen.originofspawns.notebook.world_history.";
	/** The key of the place of a local pool: "the land near %s, %s, %s". */
	public static final String KEYS_PLACE_NEAR = "screen.originofspawns.notebook.place.near";

	/**
	 * One entry of the history.
	 *
	 * @param kind the kind of the entry, for example "bottleneck". The key {@code world_history.kind.<kind>} names it
	 * @param species the species of the entry, if it has one
	 * @param category the category of the entry, if it has one
	 * @param text the full text of the entry
	 */
	public record Entry(long day, String kind, Optional<Identifier> species, Optional<BiomeCategory> category,
			Component text) {
		public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.LONG.fieldOf("day").forGetter(Entry::day),
				Codec.STRING.fieldOf("kind").forGetter(Entry::kind),
				Identifier.CODEC.optionalFieldOf("species").forGetter(Entry::species),
				BiomeCategory.CODEC.optionalFieldOf("category").forGetter(Entry::category),
				ComponentSerialization.CODEC.fieldOf("text").forGetter(Entry::text)
		).apply(instance, Entry::new));
	}

	public static final Codec<WorldHistory> CODEC = Entry.CODEC.listOf().fieldOf("entries").codec()
			.xmap(WorldHistory::new, history -> history.entries);

	public static final SavedDataType<WorldHistory> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("world_history"), WorldHistory::new, CODEC, null);

	private final List<Entry> entries = new ArrayList<>();

	public WorldHistory() {
	}

	private WorldHistory(List<Entry> entries) {
		this.entries.addAll(entries);
	}

	public static WorldHistory get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/**
	 * Returns the entries, oldest first.
	 */
	public List<Entry> entries() {
		return List.copyOf(entries);
	}

	/**
	 * Adds an entry. Its text is the key {@code world_history.entry.<key>}, with the day first and then the values.
	 */
	public Entry add(long day, String kind, String key, Optional<Identifier> species, Optional<BiomeCategory> category,
			Object... values) {
		Object[] all = new Object[values.length + 1];
		all[0] = day;
		System.arraycopy(values, 0, all, 1, values.length);
		Entry entry = new Entry(day, kind, species, category, Component.translatable(KEYS + "entry." + key, all));
		entries.add(entry);
		setDirty();
		return entry;
	}

	/**
	 * Adds an entry to the history of the world of the server.
	 */
	public static Entry record(MinecraftServer server, String kind, String key, Optional<Identifier> species,
			Optional<BiomeCategory> category, Object... values) {
		return get(server).add(Evolution.today(server), kind, key, species, category, values);
	}
}
