package io.github.stivengjekaj.originofspawns.fossil;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Adds the fossil beds to the biomes of their tags: deserts and badlands, beaches, and rivers.
 */
public final class FossilBeds {
	private FossilBeds() {
	}

	public static void register() {
		FossilBedFeature.register();
		for (String kind : new String[] {"desert", "beach", "river"}) {
			BiomeModifications.addFeature(BiomeSelectors.tag(TagKey.create(Registries.BIOME,
					OriginOfSpawns.id("has_fossil_bed/" + kind))), GenerationStep.Decoration.UNDERGROUND_DECORATION,
					ResourceKey.create(Registries.PLACED_FEATURE, OriginOfSpawns.id("fossil_bed_" + kind)));
		}
	}
}
