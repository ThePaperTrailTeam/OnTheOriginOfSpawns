package io.github.stivengjekaj.originofspawns.test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.DeathContext;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.Seasons;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;

/**
 * Checks the seasons: the extra pressure of each season in each category, the names of the seasons, and the weight
 * 0.5 of a season count.
 */
public class SeasonsTest {
	private static final Identifier COLD = OriginOfSpawns.id("cold");
	private static final Identifier HEAT = OriginOfSpawns.id("heat");
	private static final Identifier DRY = OriginOfSpawns.id("dry");

	private static Optional<Seasons.Season> season(String name, boolean dry) {
		return Optional.of(new Seasons.Season(name, dry, "Serene Seasons"));
	}

	@GameTest
	public void eachSeasonAddsItsPressureInItsCategories(GameTestHelper helper) {
		helper.assertValueEqual(Seasons.pressures(season("winter", false), BiomeCategory.TEMPERATE), List.of(COLD),
				"winter adds cold in the temperate biomes");
		helper.assertValueEqual(Seasons.pressures(season("winter", false), BiomeCategory.COLD), List.of(COLD),
				"winter adds cold in the cold biomes");
		helper.assertValueEqual(Seasons.pressures(season("winter", false), BiomeCategory.HOT), List.of(),
				"winter adds nothing in the hot biomes");
		helper.assertValueEqual(Seasons.pressures(season("summer", false), BiomeCategory.TEMPERATE), List.of(HEAT),
				"summer adds heat in the temperate biomes");
		helper.assertValueEqual(Seasons.pressures(season("summer", true), BiomeCategory.HOT), List.of(HEAT, DRY),
				"summer in the dry season adds heat and dry in the hot biomes");
		helper.assertValueEqual(Seasons.pressures(season("spring", false), BiomeCategory.TEMPERATE), List.of(),
				"spring adds nothing");
		helper.assertValueEqual(Seasons.pressures(season("winter", false), BiomeCategory.NETHER), List.of(),
				"the Nether has no season");
		helper.assertValueEqual(Seasons.pressures(Optional.empty(), BiomeCategory.TEMPERATE), List.of(),
				"no season mod adds nothing");
		helper.assertValueEqual(Seasons.name("FALL"), "autumn", "Fabric Seasons FALL is autumn");
		helper.succeed();
	}

	@GameTest
	public void aSeasonCountHasHalfTheWeightOfARealCount(GameTestHelper helper) {
		var access = helper.getLevel().registryAccess();
		Identifier coldGene = Evolution.genesOf(access.lookupOrThrow(ModRegistries.GENE), EntityTypes.ZOMBIE).stream()
				.filter(entry -> entry.getValue().counters().identifier().equals(COLD)).map(entry -> entry.getKey().identifier())
				.findFirst().orElseThrow();
		// A death that matches no pressure: only the season counts.
		DeathContext nothing = new DeathContext(helper.getLevel().damageSources().generic(), Set.of());
		Map<Identifier, Float> once = new HashMap<>();
		Evolution.select(access, EntityTypes.ZOMBIE, nothing, 1.0F, once::put, List.of());
		helper.assertFalse(once.containsKey(coldGene), "with no season, the cold gene does not rise");
		Evolution.select(access, EntityTypes.ZOMBIE, nothing, 1.0F, once::put, List.of(COLD));
		Map<Identifier, Float> twice = new HashMap<>();
		Evolution.select(access, EntityTypes.ZOMBIE, nothing, 1.0F, twice::put, List.of(COLD, COLD));
		helper.assertTrue(once.containsKey(coldGene), "in winter, the cold gene rises");
		helper.assertTrue(Math.abs(once.get(coldGene) / twice.get(coldGene) - 0.5F) < 1.0E-4F,
				"one season count is half of a full count");
		helper.succeed();
	}
}
