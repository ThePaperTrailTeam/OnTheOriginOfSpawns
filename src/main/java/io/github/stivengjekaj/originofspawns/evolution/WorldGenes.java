package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.mojang.serialization.Codec;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.definition.Pressure;
import io.github.stivengjekaj.originofspawns.registry.ModGameRules;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The world gene of the wither and the ender dragon: the gene of its list that counters the pressure with the most
 * weighted deaths of all pools in the last {@link #DAYS} days. The death log keeps one sum for each pressure of the 2
 * boss lists and each day.
 */
public final class WorldGenes extends SavedData {
	public static final int DAYS = 7;
	/** A world gene needs this many weighted deaths of the listed pressures in the last 7 days. */
	public static final float MIN_DEATHS = 50.0F;
	public static final double MESSAGE_RANGE = 128.0;

	/** The world gene of a boss, for the boss bar. */
	public static final AttachmentType<Identifier> WORLD_GENE = AttachmentRegistry.create(OriginOfSpawns.id("world_gene"),
			builder -> builder.persistent(Identifier.CODEC).syncWith(Identifier.STREAM_CODEC, AttachmentSyncPredicate.all()));

	public static final Codec<WorldGenes> CODEC = Codec.unboundedMap(Codec.STRING,
			Codec.unboundedMap(Codec.STRING, Codec.FLOAT)).xmap(WorldGenes::new, data -> data.log)
			.fieldOf("log").codec();
	public static final SavedDataType<WorldGenes> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("boss_death_log"), WorldGenes::new, CODEC, null);

	/** The weighted deaths by day (as a string) and by pressure id. */
	private final Map<String, Map<String, Float>> log = new HashMap<>();

	public WorldGenes() {
	}

	private WorldGenes(Map<String, Map<String, Float>> log) {
		log.forEach((day, sums) -> this.log.put(day, new HashMap<>(sums)));
	}

	public static WorldGenes get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public static void register() {
	}

	public static boolean enabled(MinecraftServer server) {
		return server.overworld().getGameRules().get(ModGameRules.BOSS_WORLD_GENE);
	}

	public static boolean readsWorld(EntityType<?> type) {
		return type == EntityTypes.WITHER || type == EntityTypes.ENDER_DRAGON;
	}

	/**
	 * Returns the pressures of the gene list of a boss, in the order of its gene table.
	 */
	public static List<ResourceKey<Pressure>> pressures(net.minecraft.core.Registry<Gene> registry, EntityType<?> boss) {
		Set<ResourceKey<Pressure>> pressures = new LinkedHashSet<>();
		for (var entry : Evolution.genesOf(registry, boss)) {
			pressures.add(entry.getValue().counters());
		}
		return List.copyOf(pressures);
	}

	/**
	 * Adds a death to the log: its weight for each matched pressure of the 2 boss lists.
	 */
	public static void record(MinecraftServer server, Identifier species, List<Map.Entry<ResourceKey<Pressure>, Pressure>> matched,
			long day) {
		var registry = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		Set<ResourceKey<Pressure>> listed = new java.util.HashSet<>(pressures(registry, EntityTypes.WITHER));
		listed.addAll(pressures(registry, EntityTypes.ENDER_DRAGON));
		WorldGenes data = get(server);
		boolean changed = false;
		for (var entry : matched) {
			if (listed.contains(entry.getKey())) {
				data.add(day, entry.getKey().identifier().toString(), entry.getValue().weightFor(species));
				changed = true;
			}
		}
		if (changed) {
			data.forget(day);
		}
	}

	public void add(long day, String pressure, float weight) {
		log.computeIfAbsent(String.valueOf(day), key -> new HashMap<>()).merge(pressure, weight, Float::sum);
		setDirty();
	}

	private void forget(long today) {
		if (log.keySet().removeIf(day -> Long.parseLong(day) <= today - DAYS)) {
			setDirty();
		}
	}

	/**
	 * Returns the weighted deaths of each pressure in the last 7 days up to today.
	 */
	public Map<String, Float> sums(long today) {
		Map<String, Float> sums = new HashMap<>();
		log.forEach((day, values) -> {
			long one = Long.parseLong(day);
			if (one > today - DAYS && one <= today) {
				values.forEach((pressure, weight) -> sums.merge(pressure, weight, Float::sum));
			}
		});
		return sums;
	}

	/**
	 * Returns the world gene of the boss: the gene that counters the strongest listed pressure, skipping a gene that the
	 * boss has. Empty with fewer than {@link #MIN_DEATHS} weighted deaths.
	 *
	 * @return the gene and its pressure
	 */
	public static Optional<Map.Entry<Identifier, ResourceKey<Pressure>>> pick(net.minecraft.core.Registry<Gene> registry,
			EntityType<?> boss, Map<String, Float> sums, List<Identifier> has) {
		List<ResourceKey<Pressure>> order = pressures(registry, boss);
		float total = 0.0F;
		for (ResourceKey<Pressure> pressure : order) {
			total += sums.getOrDefault(pressure.identifier().toString(), 0.0F);
		}
		if (total < MIN_DEATHS) {
			return Optional.empty();
		}
		List<ResourceKey<Pressure>> ranked = new ArrayList<>(order);
		// A stable sort keeps the order of the gene table for a tie.
		ranked.sort((a, b) -> Float.compare(sums.getOrDefault(b.identifier().toString(), 0.0F),
				sums.getOrDefault(a.identifier().toString(), 0.0F)));
		for (ResourceKey<Pressure> pressure : ranked) {
			if (sums.getOrDefault(pressure.identifier().toString(), 0.0F) <= 0.0F) {
				break;
			}
			for (var entry : Evolution.genesOf(registry, boss)) {
				Identifier gene = entry.getKey().identifier();
				if (entry.getValue().counters().equals(pressure) && !has.contains(gene)) {
					return Optional.of(Map.entry(gene, pressure));
				}
			}
		}
		return Optional.empty();
	}

	/**
	 * Gives a new wither or dragon its world gene on top of its lineage genes, and tells the players near.
	 *
	 * @return the genes with the world gene last
	 */
	public static List<Identifier> addWorldGene(Mob mob, ServerLevel level, List<Identifier> genes) {
		MinecraftServer server = level.getServer();
		if (!readsWorld(mob.getType()) || !enabled(server)) {
			return genes;
		}
		if (mob.getType() == EntityTypes.ENDER_DRAGON && level.getDragonFight() != null
				&& !level.getDragonFight().hasPreviouslyKilledDragon()) {
			// The first dragon spawns before the players reach the End. It has no genes at all.
			return genes;
		}
		var registry = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		var picked = pick(registry, mob.getType(), get(server).sums(Evolution.today(server)), genes);
		if (picked.isEmpty()) {
			return genes;
		}
		List<Identifier> all = new ArrayList<>(genes);
		all.add(picked.get().getKey());
		mob.setAttached(WORLD_GENE, picked.get().getKey());
		String boss = mob.getType() == EntityTypes.WITHER ? "wither" : "dragon";
		Component message = Component.translatable("message.originofspawns.world_gene." + boss,
				cause(picked.get().getValue().identifier()),
				MobInfo.geneName(picked.get().getKey()));
		for (ServerPlayer player : level.players()) {
			if (player.distanceToSqr(mob) <= MESSAGE_RANGE * MESSAGE_RANGE) {
				player.sendSystemMessage(message);
			}
		}
		return all;
	}

	/**
	 * Returns the boss bar name: the name of the boss and its genes. With more than 3 genes, the bar shows 2 lineage
	 * genes and the world gene, and "+N" for the rest. The world gene is last, in gold.
	 */
	public static Component barName(Mob mob, Component base) {
		CarriedGenes carried = mob.getAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.GENES);
		if (carried == null || carried.genes().isEmpty()) {
			return base;
		}
		Identifier world = mob.getAttached(WORLD_GENE);
		List<Identifier> lineage = carried.genes().stream().filter(gene -> !gene.equals(world)).toList();
		int lineageShown = world == null ? Math.min(3, lineage.size()) : Math.min(2, lineage.size());
		if (world != null && lineage.size() <= 2) {
			lineageShown = lineage.size();
		}
		var name = Component.empty().append(base).append(": ");
		for (int i = 0; i < lineageShown; i++) {
			if (i > 0) {
				name.append(", ");
			}
			name.append(MobInfo.geneName(lineage.get(i)));
		}
		if (world != null) {
			if (lineageShown > 0) {
				name.append(", ");
			}
			name.append(MobInfo.geneName(world).copy().withStyle(net.minecraft.ChatFormatting.GOLD));
		}
		int hidden = carried.genes().size() - lineageShown - (world == null ? 0 : 1);
		if (hidden > 0) {
			name.append(" +" + hidden);
		}
		return name;
	}

	public static Identifier id(EntityType<?> type) {
		return BuiltInRegistries.ENTITY_TYPE.getKey(type);
	}

	/**
	 * Returns the cause text of a pressure: "from arrows", "in groups". A pressure with no cause text in the language
	 * file uses its id with spaces.
	 */
	public static Component cause(Identifier pressure) {
		return Component.translatableWithFallback("pressure." + pressure.getNamespace() + "." + pressure.getPath() + ".cause",
				pressure.getPath().replace('_', ' '));
	}
}
