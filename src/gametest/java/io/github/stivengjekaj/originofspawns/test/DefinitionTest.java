package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.definition.Perk;
import io.github.stivengjekaj.originofspawns.definition.Pressure;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EntityTypes;

/**
 * Reads the definitions in the data pack of the test mod.
 */
public class DefinitionTest {
	private static final String NAMESPACE = "originofspawns_test";

	@GameTest
	public void modGenesNameFamiliesThatExist(GameTestHelper helper) {
		var genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		var families = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.FAMILY);
		int checked = 0;
		for (var entry : genes.entrySet()) {
			Identifier id = entry.getKey().identifier();
			if (!id.getNamespace().equals("originofspawns")) {
				continue;
			}
			Gene gene = entry.getValue();
			helper.assertTrue(families.containsKey(gene.family()), id + " names the family " + gene.family());
			gene.subFamily().ifPresent(sub -> helper.assertTrue(families.containsKey(sub), id + " names the sub " + sub));
			checked++;
		}
		helper.assertTrue(checked > 0, "the mod has genes");
		helper.succeed();
	}

	@GameTest
	public void modGenesCounterPressuresThatExist(GameTestHelper helper) {
		var genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		var pressures = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.PRESSURE);
		int checked = 0;
		for (var entry : genes.entrySet()) {
			Identifier id = entry.getKey().identifier();
			if (!id.getNamespace().equals("originofspawns")) {
				continue;
			}
			ResourceKey<Pressure> counters = entry.getValue().counters();
			helper.assertTrue(pressures.containsKey(counters), id + " counters the pressure " + counters.identifier());
			checked++;
		}
		helper.assertTrue(checked > 0, "the mod has genes");
		helper.succeed();
	}

	/**
	 * Each gene and each family of the mod has a name that no other gene or family has. A name with an "s" at the end
	 * counts as the same name, so "Sinkhole" and "Sinkholes" clash.
	 */
	@GameTest
	public void modNamesAreUnique(GameTestHelper helper) {
		JsonObject lang;
		try (var reader = new java.io.InputStreamReader(DefinitionTest.class.getResourceAsStream(
				"/assets/originofspawns/lang/en_us.json"), java.nio.charset.StandardCharsets.UTF_8)) {
			lang = JsonParser.parseReader(reader).getAsJsonObject();
		} catch (java.io.IOException exception) {
			throw new AssertionError("Cannot read the names of the mod", exception);
		}
		java.util.Map<String, String> seen = new java.util.HashMap<>();
		int checked = 0;
		for (var entry : lang.entrySet()) {
			String key = entry.getKey();
			if (!key.startsWith("gene.originofspawns.") && !key.startsWith("family.originofspawns.")) {
				continue;
			}
			// The text of a family tier is a description, not a name. Two tiers can have the same text.
			if (key.matches(".*\\.tier[0-9]+\\.(buff|debuff)")) {
				continue;
			}
			String name = entry.getValue().getAsString().toLowerCase(java.util.Locale.ROOT).replaceAll("s$", "");
			String other = seen.putIfAbsent(name, key);
			helper.assertTrue(other == null, key + " has the same name as " + other);
			checked++;
		}
		helper.assertTrue(checked > 0, "the mod has names");
		helper.succeed();
	}

	@GameTest
	public void pressureReadsDamageTag(GameTestHelper helper) {
		Pressure pressure = get(helper, ModRegistries.PRESSURE, "test_heat");
		helper.assertValueEqual(pressure.damageTypes(), Optional.of(DamageTypeTags.IS_FIRE), "damage types");
		helper.succeed();
	}

	@GameTest
	public void geneReadsAllFields(GameTestHelper helper) {
		Gene gene = get(helper, ModRegistries.GENE, "test_heat_skin");
		helper.assertTrue(carries(gene, EntityTypes.ZOMBIE), "zombie carries the gene");
		helper.assertTrue(carries(gene, EntityTypes.HUSK), "husk carries the gene");
		helper.assertFalse(carries(gene, EntityTypes.SKELETON), "skeleton carries the gene");
		helper.assertValueEqual(gene.counters(), key(ModRegistries.PRESSURE, "test_heat"), "counters");
		helper.assertValueEqual(gene.family(), Identifier.fromNamespaceAndPath(NAMESPACE, "stalker"), "family");
		helper.assertValueEqual(gene.subFamily(), Optional.of(Identifier.fromNamespaceAndPath(NAMESPACE, "predator")),
				"sub family");
		helper.assertValueEqual(gene.mutationRate(), 0.5F, "mutation rate");
		helper.assertValueEqual(gene.selectionRate(), Gene.DEFAULT_SELECTION_RATE, "default selection rate");
		helper.assertValueEqual(gene.decayRate(), 0.01F, "default decay rate");
		helper.assertValueEqual(gene.gains(), List.of(
				new GeneEffect.DamageTaken(DamageTypeTags.IS_FIRE, 0.0F),
				new GeneEffect.IgniteTarget(0.2F, 4.0F)), "gains");
		helper.assertValueEqual(gene.downsides(), List.of(
				new GeneEffect.AttributeChange(Attributes.MAX_HEALTH, -4.0, AttributeModifier.Operation.ADD_VALUE),
				new GeneEffect.WaterDamage(1.0F, 20),
				new GeneEffect.AirLoss(2)), "downsides");
		helper.succeed();
	}

	@GameTest
	public void perkReadsIncompatiblePerks(GameTestHelper helper) {
		Perk left = get(helper, ModRegistries.PERK, "test_left");
		Perk right = get(helper, ModRegistries.PERK, "test_right");
		helper.assertValueEqual(left.xpCost(), 5, "xp cost");
		helper.assertValueEqual(left.incompatibleWith(), List.of(key(ModRegistries.PERK, "test_right")),
				"incompatible perks");
		helper.assertValueEqual(right.incompatibleWith(), List.of(), "default incompatible perks");
		helper.succeed();
	}

	@GameTest
	public void perkReadsGainsCostsAndPressure(GameTestHelper helper) {
		Perk tough = get(helper, ModRegistries.PERK, "test_tough");
		helper.assertValueEqual(tough.gains().size(), 1, "one gain");
		helper.assertValueEqual(tough.costs(), List.of(new GeneEffect.AttributeChange(Attributes.MOVEMENT_SPEED, -0.1,
				AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)), "the cost");
		helper.assertValueEqual(tough.pressure().map(key -> key.identifier().getPath()), java.util.Optional.of("melee"), "the pressure");
		helper.succeed();
	}

	@GameTest
	public void playerFamilyAndInheritedGeneRead(GameTestHelper helper) {
		var family = get(helper, ModRegistries.PLAYER_FAMILY, "test_builders");
		helper.assertValueEqual(family.activity(), io.github.stivengjekaj.originofspawns.definition.PlayerActivity.PLACE, "activity");
		helper.assertValueEqual(family.tier(2).gains(), List.of(new GeneEffect.AttributeChange(Attributes.BLOCK_INTERACTION_RANGE, 1.0,
				AttributeModifier.Operation.ADD_VALUE)), "tier 2 gain");
		var gene = get(helper, ModRegistries.INHERITED_GENE, "test_reach");
		helper.assertValueEqual(gene.family(), key(ModRegistries.PLAYER_FAMILY, "test_builders"), "family");
		helper.assertValueEqual(gene.tierFor(9.0), 1, "tier 1 under 10 uses");
		helper.assertValueEqual(gene.tierFor(10.0), 2, "tier 2 at 10 uses");
		helper.assertValueEqual(gene.tierFor(80.0), 3, "tier 3 at 80 uses");
		helper.succeed();
	}

	@GameTest
	public void unknownEffectTypeIsAnError(GameTestHelper helper) {
		JsonObject json = JsonParser.parseString("{\"type\": \"no_such_effect\"}").getAsJsonObject();
		DataResult<GeneEffect> result = GeneEffect.CODEC.parse(JsonOps.INSTANCE, json);
		helper.assertTrue(result.error().isPresent(), "the result is an error");
		helper.assertTrue(result.error().get().message().contains("no_such_effect"), "the error names the type");
		helper.succeed();
	}

	@GameTest
	public void mutationRateDefaultsToALowValue(GameTestHelper helper) {
		JsonObject json = JsonParser.parseString(
				"{\"species\": \"minecraft:zombie\", \"counters\": \"originofspawns_test:test_heat\","
						+ " \"family\": \"originofspawns_test:tank\"}").getAsJsonObject();
		Gene gene = Gene.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, helper.getLevel().registryAccess()), json)
				.getOrThrow();
		helper.assertValueEqual(gene.mutationRate(), 0.003F, "default mutation rate");
		helper.succeed();
	}

	private static boolean carries(Gene gene, EntityType<?> type) {
		return gene.species().stream().anyMatch(holder -> holder.value() == type);
	}

	private static <T> ResourceKey<T> key(ResourceKey<Registry<T>> registry, String path) {
		return ResourceKey.create(registry, Identifier.fromNamespaceAndPath(NAMESPACE, path));
	}

	private static <T> T get(GameTestHelper helper, ResourceKey<Registry<T>> registry, String path) {
		T value = helper.getLevel().registryAccess().lookupOrThrow(registry).getValue(key(registry, path));
		if (value == null) {
			throw helper.assertionException("Registry %s has no entry %s", registry.identifier(), path);
		}
		return value;
	}
}
