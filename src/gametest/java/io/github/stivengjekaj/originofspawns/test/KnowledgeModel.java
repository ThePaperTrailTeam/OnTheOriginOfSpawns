package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GeneRoller;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerKnowledge;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;
import io.github.stivengjekaj.originofspawns.society.FieldNotesItem;

import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;

/**
 * A model of the knowledge of a player over hours of normal play. It calls the real code of the knowledge: the
 * percentage, the field notes, and the rare field notes, on a test player. The play is a model, and its numbers are the
 * constants of this class.
 *
 * <p>Each hour is 3 game days. In each hour the player kills mobs, sees more mobs, reads field notes, and sequences
 * fossils. The player meets more species over time: the first nights, the wild and the farm, the villages and the
 * sea, the Nether, the far biomes, and at last the End and the bosses. The pools fill over time: a mob of day d rolls
 * its genes from a pool between the empty pool of a new world and the pool of a 100-day balance run.
 */
final class KnowledgeModel {
	/** The game days of one hour of play. */
	static final int DAYS_PER_HOUR = 3;
	/** The kills of mobs with genes in each hour. */
	static final int KILLS_PER_HOUR = 34;
	/** The mobs with genes that the player sees long enough to note in each hour, other than the kills. */
	static final int SIGHTINGS_PER_HOUR = 40;
	/** The field notes that the player reads in each hour, from the naturalist trades and the loot, from hour 2. */
	static final float NOTES_PER_HOUR = 0.5F;
	static final int NOTES_FROM_HOUR = 2;
	/** The rare field notes in each hour, from the curator and the desk rewards, from hour 8. */
	static final float RARE_NOTES_PER_HOUR = 0.1F;
	static final int RARE_NOTES_FROM_HOUR = 8;
	/** The fossils and the specimen jars that the player sequences in each hour, from hour 6. */
	static final float SEQUENCES_PER_HOUR = 0.4F;
	static final int SEQUENCES_FROM_HOUR = 6;
	/** The days of the balance run whose pool is the full pool. */
	static final int FULL_POOL_DAY = 100;

	/** The hour when the player first meets each group of species. A species with genes in no group comes at hour 20. */
	static final Map<Integer, List<String>> MEETS = Map.of(
			0, List.of("zombie", "skeleton", "spider", "creeper", "cow", "pig", "sheep", "chicken"),
			1, List.of("horse", "donkey", "rabbit", "wolf", "fox", "bee", "llama", "cat", "drowned", "husk", "stray", "slime",
					"enderman", "witch", "bat", "squid", "cod", "salmon"),
			3, List.of("pillager", "vindicator", "villager", "wandering_trader", "iron_golem", "goat", "polar_bear", "panda",
					"parrot", "turtle", "dolphin", "axolotl", "frog", "tropical_fish", "pufferfish", "glow_squid", "camel",
					"armadillo", "sniffer", "mooshroom", "ocelot", "bogged", "cave_spider", "silverfish", "phantom", "mule",
					"zombie_villager", "tadpole"),
			5, List.of("piglin", "zombified_piglin", "hoglin", "blaze", "ghast", "magma_cube", "wither_skeleton", "strider",
					"piglin_brute", "zoglin"),
			10, List.of("guardian", "elder_guardian", "evoker", "ravager", "breeze", "creaking", "parched", "camel_husk",
					"skeleton_horse", "zombie_horse", "nautilus", "zombie_nautilus", "sulfur_cube", "allay", "endermite"));
	static final int LATE_HOUR = 20;

	private final ServerPlayer player;
	private final Registry<Gene> genes;
	private final Map<EntityType<?>, Integer> meets = new HashMap<>();
	private final Map<EntityType<?>, Map<Identifier, Float>> fullPools = new HashMap<>();
	private final RandomSource random;

	KnowledgeModel(GameTestHelper helper, long seed) {
		this.player = PlayerPerksTest.player(helper);
		this.genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		this.random = RandomSource.create(seed);
		Map<String, Integer> hours = new HashMap<>();
		MEETS.forEach((hour, names) -> names.forEach(name -> hours.put(name, hour)));
		var simulation = new BalanceSimulation(helper.getLevel(), player);
		long runSeed = seed;
		for (EntityType<?> type : simulation.species()) {
			Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
			if (!id.getNamespace().equals("minecraft") && !id.getNamespace().equals("originofspawns")) {
				continue;
			}
			meets.put(type, hours.getOrDefault(id.getPath(), LATE_HOUR));
			fullPools.put(type, simulation.run(type, BiomeCategory.TEMPERATE, BalanceSimulation.Profile.MELEE,
					BalanceSimulation.KILLS_PER_DAY, runSeed++).finalPool());
		}
		player.setAttached(ModAttachments.DISCOVERED, DiscoveredFamilies.NONE);
		PlayerEvolution data = PlayerEvolution.of(player);
		data.knownGenes.clear();
		data.save(player);
	}

	private List<EntityType<?>> met(int hour) {
		List<EntityType<?>> list = new ArrayList<>();
		meets.forEach((type, from) -> {
			if (from <= hour) {
				list.add(type);
			}
		});
		list.sort(java.util.Comparator.comparing(type -> BuiltInRegistries.ENTITY_TYPE.getKey(type).toString()));
		return list;
	}

	/**
	 * Rolls a mob of the species on the day: each gene at its frequency in a pool that fills from the empty pool of a
	 * new world to the full pool, or at its mutation rate.
	 */
	private List<Identifier> roll(EntityType<?> type, int day) {
		float fill = Math.min(1.0F, (float) day / FULL_POOL_DAY);
		Map<Identifier, Float> full = fullPools.getOrDefault(type, Map.of());
		List<GeneRoller.Candidate> candidates = new ArrayList<>();
		for (var entry : Evolution.genesOf(genes, type)) {
			Identifier id = entry.getKey().identifier();
			candidates.add(new GeneRoller.Candidate(id, full.getOrDefault(id, 0.0F) * fill, entry.getValue().mutationRate()));
		}
		return GeneRoller.roll(candidates, random);
	}

	private String familyKey(EntityType<?> type, List<Identifier> rolled) {
		return Evolution.familyOf(genes, type, rolled, Map.of()).translationKey();
	}

	private static int count(float perHour) {
		return (int) perHour;
	}

	/**
	 * Plays the hours and returns the knowledge in per mille at the end of each hour, from hour 1.
	 */
	List<Integer> play(int hours) {
		List<Integer> percents = new ArrayList<>();
		float notes = 0.0F;
		float rare = 0.0F;
		float sequences = 0.0F;
		for (int hour = 0; hour < hours; hour++) {
			int day = hour * DAYS_PER_HOUR;
			List<EntityType<?>> species = met(hour);
			for (int i = 0; i < KILLS_PER_HOUR; i++) {
				EntityType<?> type = species.get(random.nextInt(species.size()));
				List<Identifier> rolled = roll(type, day);
				// A kill teaches the family and the genes of the mob, as Discovery does.
				DiscoveredFamilies found = player.getAttachedOrElse(ModAttachments.DISCOVERED, DiscoveredFamilies.NONE);
				player.setAttached(ModAttachments.DISCOVERED, found.with(Set.of(familyKey(type, rolled))));
				PlayerKnowledge.learnGenes(player, rolled);
			}
			for (int i = 0; i < SIGHTINGS_PER_HOUR; i++) {
				EntityType<?> type = species.get(random.nextInt(species.size()));
				String key = familyKey(type, roll(type, day));
				DiscoveredFamilies found = player.getAttachedOrElse(ModAttachments.DISCOVERED, DiscoveredFamilies.NONE);
				if (!found.contains(key)) {
					player.setAttached(ModAttachments.DISCOVERED, found.withSeen(key));
				}
			}
			if (hour >= NOTES_FROM_HOUR) {
				notes += NOTES_PER_HOUR;
				for (; notes >= 1.0F; notes -= 1.0F) {
					FieldNotesItem.read(player, random);
				}
			}
			if (hour >= RARE_NOTES_FROM_HOUR) {
				rare += RARE_NOTES_PER_HOUR;
				for (; rare >= 1.0F; rare -= 1.0F) {
					FieldNotesItem.readRare(player, random);
				}
			}
			if (hour >= SEQUENCES_FROM_HOUR) {
				sequences += SEQUENCES_PER_HOUR;
				for (; sequences >= 1.0F; sequences -= 1.0F) {
					// A sequence reads the genes of one fossil or jar of a species that the player met.
					EntityType<?> type = species.get(random.nextInt(species.size()));
					PlayerKnowledge.learnGenes(player, roll(type, day));
				}
			}
			percents.add(PlayerKnowledge.perMille(player));
		}
		return percents;
	}
}
