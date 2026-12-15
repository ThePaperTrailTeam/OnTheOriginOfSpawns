package io.github.stivengjekaj.originofspawns.test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.WorldGenes;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;

/**
 * Checks the world gene of the wither and the dragon: the gene that counters the strongest pressure of the death log,
 * the minimum of 50 deaths, the next pressure when the boss has the gene, the 7 days of the log, and the boss bar name.
 */
public class WorldGenesTest {
	@GameTest
	public void theWorldGeneCountersTheStrongestPressure(GameTestHelper helper) {
		var registry = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		var pressures = WorldGenes.pressures(registry, EntityTypes.WITHER);
		helper.assertTrue(pressures.size() >= 2, "the wither list has pressures: " + pressures);
		String first = pressures.get(0).identifier().toString();
		String second = pressures.get(1).identifier().toString();
		Map<String, Float> sums = new HashMap<>();
		sums.put(first, 10.0F);
		sums.put(second, 30.0F);
		helper.assertTrue(WorldGenes.pick(registry, EntityTypes.WITHER, sums, List.of()).isEmpty(),
				"40 weighted deaths give no world gene");
		sums.put(second, 60.0F);
		var picked = WorldGenes.pick(registry, EntityTypes.WITHER, sums, List.of()).orElseThrow();
		helper.assertValueEqual(picked.getValue().identifier().toString(), second, "the strongest pressure wins");
		helper.assertValueEqual(registry.getValue(picked.getKey()).counters().identifier().toString(), second,
				"the gene counters that pressure");
		var next = WorldGenes.pick(registry, EntityTypes.WITHER, sums, List.of(picked.getKey())).orElseThrow();
		helper.assertTrue(!next.getKey().equals(picked.getKey()), "a boss that has the gene takes another gene");
		helper.succeed();
	}

	@GameTest
	public void theLogKeepsSevenDays(GameTestHelper helper) {
		WorldGenes log = new WorldGenes();
		log.add(1L, "originofspawns:melee", 5.0F);
		log.add(8L, "originofspawns:melee", 2.0F);
		helper.assertValueEqual(log.sums(7L).get("originofspawns:melee"), 5.0F, "day 1 counts on day 7");
		helper.assertValueEqual(log.sums(8L).get("originofspawns:melee"), 2.0F, "day 1 is out of the 7 days on day 8");
		helper.succeed();
	}

	@GameTest
	public void theBossBarNamesTheGenesWithTheWorldGeneLast(GameTestHelper helper) {
		var registry = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		List<Identifier> genes = Evolution.genesOf(registry, EntityTypes.WITHER).stream()
				.map(entry -> entry.getKey().identifier()).sorted().limit(5).toList();
		var wither = helper.spawn(EntityTypes.WITHER, new net.minecraft.core.BlockPos(1, 2, 1));
		wither.setNoAi(true);
		wither.setAttached(ModAttachments.GENES, new CarriedGenes(genes));
		wither.setAttached(WorldGenes.WORLD_GENE, genes.get(4));
		String name = WorldGenes.barName(wither, Component.literal("Wither")).getString();
		helper.assertTrue(name.startsWith("Wither: "), "the name of the boss first: " + name);
		helper.assertTrue(name.contains(io.github.stivengjekaj.originofspawns.evolution.MobInfo.geneName(genes.get(4)).getString()),
				"the world gene shows: " + name);
		helper.assertTrue(name.endsWith(" +2"), "2 lineage genes, the world gene, and +2: " + name);
		wither.setAttached(ModAttachments.GENES, new CarriedGenes(List.of()));
		helper.assertValueEqual(WorldGenes.barName(wither, Component.literal("Wither")).getString(), "Wither",
				"a boss with no genes shows its vanilla name");
		wither.discard();
		helper.succeed();
	}
}
