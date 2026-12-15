package io.github.stivengjekaj.originofspawns.test;

import java.util.Map;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.definition.Pressure;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * Checks the other pressures of a gene, the kin pressure of the crowd genes, and the display flag.
 */
public class GeneCountersTest {
	private static ResourceKey<Pressure> pressure(String namespace, String path) {
		return ResourceKey.create(ModRegistries.PRESSURE, Identifier.fromNamespaceAndPath(namespace, path));
	}

	@GameTest
	public void aGeneAlsoCountersItsOtherPressures(GameTestHelper helper) {
		Gene gene = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE)
				.getValue(Identifier.fromNamespaceAndPath("originofspawns_test", "test_also_counter"));
		helper.assertTrue(gene.display(), "the gene is a display gene");
		helper.assertTrue(gene.counters(pressure("originofspawns_test", "test_heat")), "its main pressure");
		helper.assertTrue(gene.counters(pressure("originofspawns", "fire")), "its other pressure");
		helper.assertFalse(gene.counters(pressure("originofspawns", "melee")), "not another pressure");
		helper.assertValueEqual(gene.weightIn(Map.of(pressure("originofspawns", "fire"), 0.5F,
				pressure("originofspawns", "melee"), 2.0F)), 0.5F, "the weight of the pressure that it counters");
		helper.assertTrue(gene.weightIn(Map.of(pressure("originofspawns", "melee"), 1.0F)) == null,
				"no weight for a pressure that it does not counter");
		helper.succeed();
	}

	@GameTest
	public void aCrowdGeneAlsoCountersKin(GameTestHelper helper) {
		var genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		Gene crowd = genes.stream().filter(gene -> gene.counters().equals(Gene.CROWD)).findFirst().orElseThrow();
		helper.assertTrue(crowd.counters(Gene.KIN), "a crowd gene counters kin");
		Gene other = genes.stream().filter(gene -> !gene.counters(Gene.CROWD)).findFirst().orElseThrow();
		helper.assertFalse(other.counters(Gene.KIN), "another gene does not counter kin");
		helper.succeed();
	}

	@GameTest
	public void eachSpeciesHasTwoOrThreeDisplayGenes(GameTestHelper helper) {
		Map<net.minecraft.world.entity.EntityType<?>, Integer> counts = new java.util.HashMap<>();
		for (var entry : helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE).entrySet()) {
			if (!entry.getKey().identifier().getNamespace().equals("originofspawns")) {
				continue;
			}
			for (var holder : entry.getValue().species()) {
				counts.merge(holder.value(), entry.getValue().display() ? 1 : 0, Integer::sum);
			}
		}
		java.util.List<String> wrong = counts.entrySet().stream().filter(entry -> entry.getValue() < 2 || entry.getValue() > 3)
				.map(entry -> net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entry.getKey()).getPath()
						+ " " + entry.getValue()).sorted().toList();
		helper.assertTrue(wrong.isEmpty(), "species with no 2 or 3 display genes: " + wrong);
		helper.succeed();
	}
}
