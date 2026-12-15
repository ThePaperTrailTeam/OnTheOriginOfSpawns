package io.github.stivengjekaj.originofspawns.evolution;

import java.util.Map;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.definition.Gene;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/**
 * The mimic genes. A mimic gene copies the look or the sound of a more dangerous mob. It acts only while the real mob
 * lives in the same category, and it falls each day in a category where the real mob is extinct.
 */
public final class Mimicry {
	/** The fall of a mimic gene at each dawn where its real mob is extinct, as a frequency. */
	public static final float DAILY_FALL = 0.01F;

	private Mimicry() {
	}

	/**
	 * Returns true if the real mob of the gene lives in the category: the pool of one of its real mobs there is not
	 * extinct. A gene that mimics nothing is always true.
	 */
	public static boolean realLives(Gene gene, Extinctions extinctions, BiomeCategory category) {
		if (gene.mimics().isEmpty()) {
			return true;
		}
		return gene.mimics().get().stream().anyMatch(holder -> !extinctions.isExtinct(
				new Extinctions.Key(BuiltInRegistries.ENTITY_TYPE.getKey(holder.value()), category)));
	}

	/**
	 * Returns true if the gene acts on the entity now. On the client, each gene acts.
	 */
	public static boolean acts(Gene gene, Entity entity) {
		if (gene.mimics().isEmpty() || !(entity.level() instanceof ServerLevel level)) {
			return true;
		}
		return realLives(gene, Extinctions.get(level.getServer()), BiomeCategory.of(level.getBiome(entity.blockPosition())));
	}

	/**
	 * The dawn step: each mimic gene falls by 1 point in each pool of a category where all its real mobs are extinct.
	 */
	public static void daily(MinecraftServer server, Registry<Gene> genes, GenePools pools) {
		daily(Extinctions.get(server), genes, pools);
	}

	/**
	 * The dawn step with the extinctions of the caller. The tests use it.
	 */
	public static void daily(Extinctions extinctions, Registry<Gene> genes, GenePools pools) {
		Map<Identifier, Set<BiomeCategory>> all = pools.pools();
		for (var entry : genes.entrySet()) {
			Gene gene = entry.getValue();
			if (gene.mimics().isEmpty()) {
				continue;
			}
			Identifier id = entry.getKey().identifier();
			for (var holder : gene.species()) {
				Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(holder.value());
				for (BiomeCategory category : all.getOrDefault(species, Set.of())) {
					if (!realLives(gene, extinctions, category)) {
						pools.setFrequency(species, category, id, Math.max(0.0F, pools.frequency(species, category, id) - DAILY_FALL));
					}
				}
			}
		}
	}
}
