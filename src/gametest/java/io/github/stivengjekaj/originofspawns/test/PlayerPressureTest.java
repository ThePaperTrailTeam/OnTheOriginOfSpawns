package io.github.stivengjekaj.originofspawns.test;

import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.definition.Pressure;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerPressure;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * Checks the daily pressure of the players on the mobs: the classes and the perks raise the genes that counter them.
 */
public class PlayerPressureTest {
	static ResourceKey<Pressure> pressure(String name) {
		return ResourceKey.create(ModRegistries.PRESSURE, PlayerPerksTest.id(name));
	}

	@GameTest
	public void theClassesAndThePerksOfAPlayerAreItsPressures(GameTestHelper helper) {
		PlayerEvolution data = new PlayerEvolution();
		data.inherited = Optional.of(PlayerPerksTest.id("masons_reach"));
		data.secondFamily = Optional.of(PlayerPerksTest.id("warriors"));
		data.slots.set(0, new PlayerEvolution.Slot(Optional.of(PlayerPerksTest.id("thick_hide")), 0L));
		data.slots.set(1, new PlayerEvolution.Slot(Optional.of(PlayerPerksTest.id("night_eyes")), 0L));
		var pressures = PlayerPressure.pressures(data, helper.getLevel().registryAccess());
		helper.assertValueEqual(pressures, Map.of(pressure("projectile"), 3.0F, pressure("melee"), 2.0F,
				pressure("night"), 1.0F), "Fabers 3 times, Warriors and thick hide 1 time each, night eyes 1 time");
		helper.succeed();
	}

	@GameTest
	public void aPressureRaisesTheGenesThatCounterItInTheCategory(GameTestHelper helper) {
		var level = helper.getLevel();
		var genes = level.registryAccess().lookupOrThrow(ModRegistries.GENE);
		Map.Entry<ResourceKey<Gene>, Gene> melee = genes.entrySet().stream()
				.filter(entry -> entry.getValue().counters().equals(pressure("melee"))).findFirst().orElseThrow();
		Map.Entry<ResourceKey<Gene>, Gene> other = genes.entrySet().stream()
				.filter(entry -> entry.getValue().counters().equals(pressure("fire"))).findFirst().orElseThrow();
		Identifier meleeSpecies = BuiltInRegistries.ENTITY_TYPE.getKey(melee.getValue().species().get(0).value());
		Identifier otherSpecies = BuiltInRegistries.ENTITY_TYPE.getKey(other.getValue().species().get(0).value());
		GenePools pools = GenePools.get(level.getServer());
		Identifier meleeId = melee.getKey().identifier();
		Identifier otherId = other.getKey().identifier();
		float meleeBefore = pools.frequency(meleeSpecies, BiomeCategory.END, meleeId);
		float otherBefore = pools.frequency(otherSpecies, BiomeCategory.END, otherId);
		PlayerPressure.apply(level, BiomeCategory.END, Map.of(pressure("melee"), 3.0F));
		helper.assertTrue(pools.frequency(meleeSpecies, BiomeCategory.END, meleeId) > meleeBefore,
				"the gene that counters melee rises");
		helper.assertValueEqual(pools.frequency(otherSpecies, BiomeCategory.END, otherId), otherBefore,
				"a gene that counters another pressure stays");
		helper.succeed();
	}
}
