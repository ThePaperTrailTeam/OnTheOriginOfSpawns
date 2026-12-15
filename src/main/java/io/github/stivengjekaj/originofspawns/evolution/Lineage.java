package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.Boss;
import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.definition.Pressure;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModGameRules;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The lineage of the bosses of the world. Each defeat of a boss raises its level by one, to its highest level. A boss
 * spawns with as many genes as its level. The gamerule {@code originofspawns:boss_lineage} turns lineage off.
 */
public final class Lineage extends SavedData {
	/**
	 * One fight that the boss lost.
	 *
	 * @param level the lineage level of the boss in the fight
	 * @param world the world gene of the boss in the fight, if it had one
	 */
	public record Fight(Identifier boss, long day, int level, List<Identifier> genes, Optional<Identifier> world) {
		public static final Codec<Fight> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("boss").forGetter(Fight::boss),
				Codec.LONG.fieldOf("day").forGetter(Fight::day),
				Codec.INT.fieldOf("level").forGetter(Fight::level),
				Identifier.CODEC.listOf().fieldOf("genes").forGetter(Fight::genes),
				Identifier.CODEC.optionalFieldOf("world").forGetter(Fight::world)
		).apply(instance, Fight::new));
	}

	public static final Codec<Lineage> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.unboundedMap(Identifier.CODEC, Codec.INT).optionalFieldOf("levels", Map.of()).forGetter(data -> data.levels),
			Fight.CODEC.listOf().optionalFieldOf("fights", List.of()).forGetter(data -> data.fights)
	).apply(instance, Lineage::new));

	public static final SavedDataType<Lineage> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("lineage"), Lineage::new, CODEC, null);

	/** A boss gene that counters the strongest pressure of the feeder pools is this many times more likely, plus one. */
	public static final float STRONGEST_BONUS = 4.0F;

	private final Map<Identifier, Integer> levels = new HashMap<>();
	private final List<Fight> fights = new ArrayList<>();

	public Lineage() {
	}

	private Lineage(Map<Identifier, Integer> levels, List<Fight> fights) {
		this.levels.putAll(levels);
		this.fights.addAll(fights);
	}

	public static Lineage get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public static boolean enabled(MinecraftServer server) {
		return server.overworld().getGameRules().get(ModGameRules.BOSS_LINEAGE);
	}

	/**
	 * Returns the boss definition of the entity type, if it has one.
	 */
	public static Optional<Boss> bossOf(MinecraftServer server, EntityType<?> type) {
		return server.registryAccess().lookupOrThrow(ModRegistries.BOSS).stream()
				.filter(boss -> boss.entity() == type).findFirst();
	}

	public int level(EntityType<?> boss) {
		return levels.getOrDefault(BuiltInRegistries.ENTITY_TYPE.getKey(boss), 0);
	}

	public void setLevel(EntityType<?> boss, int level) {
		levels.put(BuiltInRegistries.ENTITY_TYPE.getKey(boss), level);
		setDirty();
	}

	/**
	 * Returns the fights that the boss lost, the oldest first.
	 */
	public List<Fight> fights(EntityType<?> boss) {
		Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(boss);
		return fights.stream().filter(fight -> fight.boss().equals(id)).toList();
	}

	/**
	 * Gives a new boss its genes: as many as its lineage level, or none when lineage is off. A wither or a dragon also
	 * takes its world gene.
	 */
	public static void onSpawn(Mob mob, ServerLevel level, Boss boss) {
		MinecraftServer server = level.getServer();
		int count = enabled(server) ? get(server).level(boss.entity()) : 0;
		List<Identifier> genes = WorldGenes.addWorldGene(mob, level, pickGenes(server, boss, count, mob.getRandom()));
		CarriedGenes carried = Evolution.carry(level, mob, genes);
		mob.setAttached(ModAttachments.GENES, carried);
		GeneEffects.applyAttributes(mob, GeneEffects.sources(level.registryAccess(), carried));
	}

	/**
	 * Records the defeat of a boss and raises its level, when lineage is on.
	 */
	public static void onDefeat(Mob mob, ServerLevel level, Boss boss) {
		MinecraftServer server = level.getServer();
		if (!enabled(server)) {
			return;
		}
		Lineage lineage = get(server);
		int now = lineage.level(boss.entity());
		CarriedGenes carried = mob.getAttached(ModAttachments.GENES);
		lineage.fights.add(new Fight(BuiltInRegistries.ENTITY_TYPE.getKey(boss.entity()),
				Evolution.today(server), now,
				carried == null ? List.of() : List.copyOf(carried.genes()),
				Optional.ofNullable(mob.getAttached(WorldGenes.WORLD_GENE))));
		lineage.setLevel(boss.entity(), Math.min(boss.maxLevel(), now + 1));
	}

	/**
	 * Picks the genes of a boss. Each gene of the boss has the weight 1, plus {@link #STRONGEST_BONUS} times the
	 * strength of its pressure in the feeder pools, as a part of the strongest pressure. The strength of a pressure is
	 * the sum of the frequencies of the feeder genes that counter it.
	 */
	public static List<Identifier> pickGenes(MinecraftServer server, Boss boss, int count, RandomSource random) {
		Registry<Gene> registry = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		Map<ResourceKey<Pressure>, Double> strength = strength(server, boss, registry);
		double strongest = strength.values().stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
		Map<Identifier, Double> weights = new HashMap<>();
		for (var entry : Evolution.genesOf(registry, boss.entity())) {
			double part = strongest > 0.0 ? strength.getOrDefault(entry.getValue().counters(), 0.0) / strongest : 0.0;
			weights.put(entry.getKey().identifier(), 1.0 + STRONGEST_BONUS * part);
		}
		List<Identifier> picked = new ArrayList<>();
		while (picked.size() < count && !weights.isEmpty()) {
			List<Identifier> ids = weights.keySet().stream().sorted().toList();
			double roll = random.nextDouble() * weights.values().stream().mapToDouble(Double::doubleValue).sum();
			Identifier choice = ids.getLast();
			for (Identifier id : ids) {
				roll -= weights.get(id);
				if (roll < 0.0) {
					choice = id;
					break;
				}
			}
			picked.add(choice);
			weights.remove(choice);
		}
		return picked;
	}

	/**
	 * Returns the strength of each pressure in the feeder pools.
	 */
	public static Map<ResourceKey<Pressure>, Double> strength(MinecraftServer server, Boss boss, Registry<Gene> registry) {
		GenePools pools = GenePools.get(server);
		Map<ResourceKey<Pressure>, Double> strength = new HashMap<>();
		for (EntityType<?> feeder : boss.feeders()) {
			Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(feeder);
			for (BiomeCategory category : boss.category().map(List::of).orElse(List.of(BiomeCategory.values()))) {
				for (var entry : Evolution.genesOf(registry, feeder)) {
					float frequency = pools.frequency(species, category, entry.getKey().identifier());
					if (frequency > 0.0F) {
						strength.merge(entry.getValue().counters(), (double) frequency, Double::sum);
					}
				}
			}
		}
		return strength;
	}
}
