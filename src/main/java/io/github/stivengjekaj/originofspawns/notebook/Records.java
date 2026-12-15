package io.github.stivengjekaj.originofspawns.notebook;

import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

/**
 * The records of a player: the advancements of the tab "On the Origin of Spawns". Each record keeps the in-game day
 * when the player got it, for the Records chapter of the notebook.
 */
public final class Records {
	public static final String VARIATION_UNDER_NATURE = "variation_under_nature";
	public static final String STRUGGLE_FOR_EXISTENCE = "struggle_for_existence";
	public static final String NATURAL_SELECTION = "natural_selection";
	public static final String LAWS_OF_VARIATION = "laws_of_variation";
	public static final String DIFFICULTIES_ON_THEORY = "difficulties_on_theory";
	public static final String INSTINCT = "instinct";
	public static final String HYBRIDISM = "hybridism";
	public static final String GEOLOGICAL_SUCCESSION = "geological_succession";
	public static final String GEOGRAPHICAL_DISTRIBUTION = "geographical_distribution";
	public static final String MUTUAL_AFFINITIES = "mutual_affinities";
	public static final String MORPHOLOGY = "morphology";
	public static final String EXTINCTION = "extinction";
	public static final String RECAPITULATION = "recapitulation_and_conclusion";
	/**
	 * The record of a mob with a pure family in a radiating category. It is not a chapter of the book, so it is not in
	 * {@link #ALL}.
	 */
	public static final String ENDLESS_FORMS = "endless_forms";

	/**
	 * The records in the order of the book.
	 */
	public static final List<String> ALL = List.of(VARIATION_UNDER_NATURE, STRUGGLE_FOR_EXISTENCE, NATURAL_SELECTION,
			LAWS_OF_VARIATION, DIFFICULTIES_ON_THEORY, INSTINCT, HYBRIDISM, GEOLOGICAL_SUCCESSION,
			GEOGRAPHICAL_DISTRIBUTION, MUTUAL_AFFINITIES, MORPHOLOGY, EXTINCTION, RECAPITULATION);

	/**
	 * The frequency of a gene in a pool where the player plays that gives Natural Selection.
	 */
	public static final float SELECTED = 0.5F;
	/**
	 * The known hybrid families that give Hybridism.
	 */
	public static final int HYBRIDS = 10;
	/**
	 * The knowledge percentage that gives Recapitulation and Conclusion.
	 */
	public static final int FULL_KNOWLEDGE = 90;
	private static final int CHECK_TICKS = 200;

	public static final RecordTrigger TRIGGER =
			Registry.register(BuiltInRegistries.TRIGGER_TYPES, OriginOfSpawns.id("record"), new RecordTrigger());

	private Records() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % CHECK_TICKS == 0) {
				for (ServerPlayer player : server.getPlayerList().getPlayers()) {
					checkSelection(player);
				}
			}
		});
	}

	/**
	 * Gives the player a record. The first time, it keeps the in-game day. The trigger fires each time, so that an
	 * advancement that a command took away comes back.
	 */
	public static void grant(ServerPlayer player, String record) {
		PlayerEvolution data = PlayerEvolution.of(player);
		if (!data.notes.records().containsKey(record)) {
			Map<String, Long> records = new HashMap<>(data.notes.records());
			records.put(record, Evolution.today(player.level().getServer()));
			data.notes = new PlayerEvolution.Notes(records, data.notes.observed());
			data.save(player);
		}
		TRIGGER.trigger(player, record);
	}

	/**
	 * Gives the record to each player online.
	 */
	public static void grantAll(MinecraftServer server, String record) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			grant(player, record);
		}
	}

	/**
	 * Records that the player observed the species of the mob in the category of its biome. A species that the player
	 * observed in all six categories gives Geographical Distribution.
	 */
	public static void observe(ServerPlayer player, Mob mob) {
		observe(player, BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()),
				BiomeCategory.of(mob.level().getBiome(mob.blockPosition())));
	}

	/**
	 * Records that the player observed the species in the category.
	 */
	public static void observe(ServerPlayer player, Identifier species, BiomeCategory biomes) {
		String category = biomes.getSerializedName();
		PlayerEvolution data = PlayerEvolution.of(player);
		List<String> categories = data.notes.observed().getOrDefault(species, List.of());
		if (!categories.contains(category)) {
			Map<Identifier, List<String>> observed = new HashMap<>(data.notes.observed());
			List<String> more = new ArrayList<>(categories);
			more.add(category);
			observed.put(species, List.copyOf(more));
			data.notes = new PlayerEvolution.Notes(data.notes.records(), observed);
			data.save(player);
			categories = more;
		}
		if (Set.copyOf(categories).size() >= BiomeCategory.values().length) {
			grant(player, GEOGRAPHICAL_DISTRIBUTION);
		}
	}

	/**
	 * Gives the records of the known hybrid families: one for the first, and one for 10.
	 */
	public static void checkHybrids(ServerPlayer player) {
		DiscoveredFamilies found = player.getAttachedOrElse(ModAttachments.DISCOVERED, DiscoveredFamilies.NONE);
		long hybrids = found.keys().stream().filter(key -> key.contains(".and.")).count();
		if (hybrids >= 1) {
			grant(player, LAWS_OF_VARIATION);
		}
		if (hybrids >= HYBRIDS) {
			grant(player, HYBRIDISM);
		}
	}

	/**
	 * Gives Natural Selection when a gene is at 50% or more in a pool of the category where the player is.
	 */
	public static void checkSelection(ServerPlayer player) {
		if (PlayerEvolution.of(player).notes.records().containsKey(NATURAL_SELECTION) || player.isSpectator()) {
			return;
		}
		BiomeCategory category = BiomeCategory.of(player.level().getBiome(player.blockPosition()));
		GenePools pools = GenePools.get(player.level().getServer());
		for (Map.Entry<Identifier, Set<BiomeCategory>> entry : pools.pools().entrySet()) {
			if (entry.getValue().contains(category) && pools.pool(entry.getKey(), category).values().stream()
					.anyMatch(frequency -> frequency >= SELECTED)) {
				grant(player, NATURAL_SELECTION);
				return;
			}
		}
	}
}
