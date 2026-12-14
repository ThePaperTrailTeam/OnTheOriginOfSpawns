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
		float fabers = weight(helper, "fabers");
		float warriors = weight(helper, "warriors");
		helper.assertValueEqual(pressures, Map.of(pressure("projectile"), 3.0F * fabers,
				pressure("melee"), warriors + perkWeight(helper, "thick_hide"), pressure("night"),
				perkWeight(helper, "night_eyes")),
				"Fabers 3 times, Warriors and thick hide 1 time each, night eyes 1 time, with the class weights");
		helper.succeed();
	}

	static float weight(GameTestHelper helper, String family) {
		return helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.PLAYER_FAMILY)
				.getValue(PlayerPerksTest.id(family)).pressureWeight();
	}

	static float perkWeight(GameTestHelper helper, String perk) {
		return helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.PERK)
				.getValue(PlayerPerksTest.id(perk)).pressureWeight();
	}

	@GameTest
	public void aPerkHasAPressureWeightOfOneUnlessItsDataGivesOne(GameTestHelper helper) {
		var ops = com.mojang.serialization.JsonOps.INSTANCE;
		var codec = io.github.stivengjekaj.originofspawns.definition.Perk.CODEC;
		var plain = com.google.gson.JsonParser.parseString("{\"xp_cost\": 5, \"pressure\": \"originofspawns:night\"}");
		var weighted = com.google.gson.JsonParser.parseString(
				"{\"xp_cost\": 5, \"pressure\": \"originofspawns:night\", \"pressure_weight\": 4}");
		helper.assertValueEqual(codec.parse(ops, plain).getOrThrow().pressureWeight(), 1.0F, "the default weight");
		helper.assertValueEqual(codec.parse(ops, weighted).getOrThrow().pressureWeight(), 4.0F, "the weight of the data");
		helper.succeed();
	}

	@GameTest
	public void aClassHasAPressureWeightOfOneUnlessItsDataGivesOne(GameTestHelper helper) {
		String tiers = "\"tiers\": [{}, {}]";
		var plain = com.google.gson.JsonParser.parseString(
				"{\"activity\": \"fight\", \"pressure\": \"originofspawns:melee\", " + tiers + "}");
		var weighted = com.google.gson.JsonParser.parseString(
				"{\"activity\": \"fight\", \"pressure\": \"originofspawns:melee\", \"pressure_weight\": 0.5, "
						+ tiers + "}");
		var ops = com.mojang.serialization.JsonOps.INSTANCE;
		var codec = io.github.stivengjekaj.originofspawns.definition.PlayerFamily.CODEC;
		helper.assertValueEqual(codec.parse(ops, plain).getOrThrow().pressureWeight(), 1.0F, "the default weight");
		helper.assertValueEqual(codec.parse(ops, weighted).getOrThrow().pressureWeight(), 0.5F, "the weight of the data");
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

	@GameTest
	public void theDayOfNowSurvivesASaveAndItsEndRaisesTheGenes(GameTestHelper helper) {
		var level = helper.getLevel();
		var server = level.getServer();
		var days = io.github.stivengjekaj.originofspawns.player.PlayerDays.get(server);
		java.util.UUID player = java.util.UUID.randomUUID();
		var record = days.player(player);
		record.seconds().put(BiomeCategory.END, 600);
		record.seconds().put(BiomeCategory.HOT, 20);
		record.pressures().put(PlayerPerksTest.id("melee"), 3.0F);
		var codec = io.github.stivengjekaj.originofspawns.player.PlayerDays.CODEC;
		var ops = net.minecraft.nbt.NbtOps.INSTANCE;
		var loaded = codec.parse(ops, codec.encodeStart(ops, days).getOrThrow()).getOrThrow();
		helper.assertValueEqual(loaded.day(), days.day(), "the day survives a save");
		helper.assertValueEqual(loaded.players().get(player).seconds().get(BiomeCategory.END), 600, "the seconds survive");
		helper.assertValueEqual(loaded.players().get(player).pressures(), java.util.Map.of(PlayerPerksTest.id("melee"), 3.0F),
				"the pressures survive");
		var genes = level.registryAccess().lookupOrThrow(ModRegistries.GENE);
		var melee = genes.entrySet().stream()
				.filter(entry -> entry.getValue().counters().equals(pressure("melee"))).findFirst().orElseThrow();
		Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(melee.getValue().species().get(0).value());
		GenePools pools = GenePools.get(server);
		float before = pools.frequency(species, BiomeCategory.END, melee.getKey().identifier());
		PlayerPressure.endDay(server);
		helper.assertTrue(pools.frequency(species, BiomeCategory.END, melee.getKey().identifier()) > before,
				"the end of the day raises the gene in the category of the most time");
		helper.assertTrue(days.players().isEmpty(), "a new day starts empty");
		helper.succeed();
	}
}
