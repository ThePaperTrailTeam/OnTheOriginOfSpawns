package io.github.stivengjekaj.originofspawns.fossil;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.LocalPool;
import io.github.stivengjekaj.originofspawns.evolution.LocalPools;
import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.BeakPools;
import io.github.stivengjekaj.originofspawns.finch.BeakShares;
import io.github.stivengjekaj.originofspawns.finch.FeatherColor;
import io.github.stivengjekaj.originofspawns.registry.ModEntities;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;

/**
 * Makes the entries of the fossil record: each 5 days at dawn, when a species goes extinct, and when a mass
 * extinction strikes.
 */
public final class FossilRecords {
	/** A gene of the typical mob is at this frequency or more. */
	public static final float TYPICAL_FREQUENCY = 0.1F;
	/** The typical mob has at most this many genes. */
	public static final int TYPICAL_GENES = 5;
	/** The record makes a Common entry each this many days. */
	public static final int COMMON_DAYS = 5;
	/** The categories of the finch pools. */
	public static final List<BiomeCategory> FINCH_CATEGORIES = List.of(BiomeCategory.TEMPERATE, BiomeCategory.HOT,
			BiomeCategory.COLD, BiomeCategory.WET);

	private FossilRecords() {
	}

	public static Identifier finchId() {
		return BuiltInRegistries.ENTITY_TYPE.getKey(ModEntities.FINCH);
	}

	/**
	 * Returns the typical mob of a pool: the 5 genes with the highest frequency from the genes at 10% or more, and the
	 * family of these genes.
	 */
	public static FossilEntry typical(Registry<Gene> registry, Identifier species, Map<Identifier, Float> pool, long day,
			FossilKind kind) {
		List<Identifier> genes = pool.entrySet().stream().filter(entry -> entry.getValue() >= TYPICAL_FREQUENCY)
				.sorted(Map.Entry.<Identifier, Float>comparingByValue().reversed().thenComparing(entry -> entry.getKey().toString()))
				.limit(TYPICAL_GENES).map(Map.Entry::getKey).toList();
		EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(species);
		FamilyResult family = genes.isEmpty() || type == null ? FamilyResult.NEUTRAL
				: Evolution.familyOf(registry, type, genes, pool);
		return new FossilEntry(day, kind, genes, family);
	}

	/**
	 * Returns the typical finch of a beak pool: the beak with the highest share. The pools keep no colors, so the
	 * color is Brown, a common color of the finch.
	 */
	public static FossilEntry typicalFinch(BeakShares shares, long day, FossilKind kind, FeatherColor color) {
		Beak top = java.util.Arrays.stream(Beak.values()).max(Comparator.comparingDouble(shares::share)).orElse(Beak.GROUND);
		return new FossilEntry(day, kind, List.of(), FamilyResult.NEUTRAL, Optional.of(top), Optional.of(color));
	}

	/**
	 * Returns the most common feather color of the living finches of each place: a category or an isle. A place with
	 * no finch in the loaded world has no color here, and its entry takes Brown, the most common color at a spawn.
	 */
	public static Map<String, FeatherColor> commonColors(MinecraftServer server) {
		Map<String, List<FeatherColor>> colors = new java.util.HashMap<>();
		for (net.minecraft.server.level.ServerLevel level : server.getAllLevels()) {
			for (var finch : level.getEntities(io.github.stivengjekaj.originofspawns.registry.ModEntities.FINCH,
					net.minecraft.world.entity.Entity::isAlive)) {
				colors.computeIfAbsent(FossilPicker.place(level, finch.blockPosition()), key -> new java.util.ArrayList<>())
						.add(finch.color());
			}
		}
		Map<String, FeatherColor> common = new java.util.HashMap<>();
		colors.forEach((place, list) -> common.put(place, mostCommon(list)));
		return common;
	}

	/**
	 * Returns the most common color of the list. A tie goes to the color that comes first. An empty list gives Brown.
	 */
	public static FeatherColor mostCommon(java.util.Collection<FeatherColor> colors) {
		java.util.EnumMap<FeatherColor, Integer> counts = new java.util.EnumMap<>(FeatherColor.class);
		colors.forEach(color -> counts.merge(color, 1, Integer::sum));
		FeatherColor best = FeatherColor.BROWN;
		int most = 0;
		for (FeatherColor color : FeatherColor.values()) {
			int count = counts.getOrDefault(color, 0);
			if (count > most) {
				best = color;
				most = count;
			}
		}
		return best;
	}

	private static FeatherColor color(Map<String, FeatherColor> colors, String place) {
		return colors.getOrDefault(place, FeatherColor.BROWN);
	}

	/**
	 * Adds the entries of a dawn: a first entry for each pool with no line yet, and a Common entry for each pool on
	 * each 5th day. The isles of the Galapagos get a Common entry on each 5th day, and no first entry.
	 */
	public static void daily(MinecraftServer server, long day) {
		FossilRecord record = FossilRecord.get(server);
		Registry<Gene> registry = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		GenePools pools = GenePools.get(server);
		boolean fifth = day % COMMON_DAYS == 0;
		for (Map.Entry<Identifier, Set<BiomeCategory>> species : pools.pools().entrySet()) {
			for (BiomeCategory category : species.getValue()) {
				String place = category.getSerializedName();
				if (fifth || record.entries(species.getKey(), place).isEmpty()) {
					addOnce(record, species.getKey(), place, typical(registry, species.getKey(),
							pools.pool(species.getKey(), category), day, FossilKind.COMMON));
				}
			}
		}
		BeakPools beaks = BeakPools.get(server);
		Map<String, FeatherColor> colors = commonColors(server);
		for (BiomeCategory category : FINCH_CATEGORIES) {
			String place = category.getSerializedName();
			if (fifth || record.entries(finchId(), place).isEmpty()) {
				addOnce(record, finchId(), place, typicalFinch(beaks.category(category), day, FossilKind.COMMON,
						color(colors, place)));
			}
		}
		if (!fifth) {
			return;
		}
		for (LocalPool pool : LocalPools.get(server).pools()) {
			pool.state().isle().ifPresent(isle -> addOnce(record, pool.species(), isle, typical(registry, pool.species(),
					pool.genes().frequencies(), day, FossilKind.COMMON)));
		}
		beaks.isles().forEach((isle, pool) -> addOnce(record, finchId(), isle,
				typicalFinch(pool.shares(), day, FossilKind.COMMON, color(colors, isle))));
	}

	private static void addOnce(FossilRecord record, Identifier species, String place, FossilEntry entry) {
		List<FossilEntry> entries = record.entries(species, place);
		if (!entries.isEmpty() && entries.getLast().day() == entry.day() && entries.getLast().kind() == entry.kind()) {
			return;
		}
		record.add(species, place, entry);
	}

	/**
	 * Adds the Last entry of a species that goes extinct in a category: its pool on that day.
	 */
	public static void last(MinecraftServer server, Identifier species, BiomeCategory category, long day) {
		Registry<Gene> registry = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		FossilEntry entry = species.equals(finchId())
				? typicalFinch(BeakPools.get(server).category(category), day, FossilKind.LAST,
						color(commonColors(server), category.getSerializedName()))
				: typical(registry, species, GenePools.get(server).pool(species, category), day, FossilKind.LAST);
		FossilRecord.get(server).add(species, category.getSerializedName(), entry);
	}

	/**
	 * Adds a Boundary entry for each species of a category that a mass extinction strikes. It runs before the
	 * pools go back to their base, so the entries keep the world that ends.
	 */
	public static void boundary(MinecraftServer server, BiomeCategory category, long day) {
		Registry<Gene> registry = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		GenePools pools = GenePools.get(server);
		FossilRecord record = FossilRecord.get(server);
		String place = category.getSerializedName();
		for (Map.Entry<Identifier, Set<BiomeCategory>> species : pools.pools().entrySet()) {
			if (species.getValue().contains(category)) {
				addOnce(record, species.getKey(), place, typical(registry, species.getKey(),
						pools.pool(species.getKey(), category), day, FossilKind.BOUNDARY));
			}
		}
		if (FINCH_CATEGORIES.contains(category)) {
			addOnce(record, finchId(), place, typicalFinch(BeakPools.get(server).category(category), day, FossilKind.BOUNDARY,
					color(commonColors(server), place)));
		}
	}
}
