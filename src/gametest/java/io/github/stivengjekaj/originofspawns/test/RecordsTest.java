package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.notebook.Records;
import io.github.stivengjekaj.originofspawns.player.PlayerActionPayload;
import io.github.stivengjekaj.originofspawns.player.PlayerActions;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;

/**
 * Checks the advancements of the tab "On the Origin of Spawns" and their triggers.
 */
public class RecordsTest {
	static boolean done(ServerPlayer player, String name) {
		var holder = player.level().getServer().getAdvancements().get(PlayerPerksTest.id(name));
		return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
	}

	@GameTest
	public void theTabHasItsRootAndThirteenRecords(GameTestHelper helper) {
		var advancements = helper.getLevel().getServer().getAdvancements();
		helper.assertTrue(advancements.get(PlayerPerksTest.id("root")) != null, "the root loads");
		for (String name : Records.ALL) {
			var holder = advancements.get(PlayerPerksTest.id(name));
			helper.assertTrue(holder != null, "the advancement " + name + " loads");
			helper.assertTrue(holder.value().display().isPresent(), name + " shows in the tab");
		}
		helper.assertValueEqual(Records.ALL.size(), 13, "13 records, with Morphology");
		helper.succeed();
	}

	@GameTest
	public void aRecordGivesItsAdvancementAndKeepsItsDay(GameTestHelper helper) {
		ServerPlayer player = PlayerPerksTest.player(helper);
		helper.assertTrue(!done(player, Records.INSTINCT), "no record at the start");
		PlayerActions.handle(player, new PlayerActionPayload(PlayerActionPayload.Action.INHERITED, 0,
				"originofspawns:green_thumb"));
		helper.assertTrue(done(player, Records.INSTINCT), "the pick of the inherited gene gives Instinct");
		long day = Evolution.today(helper.getLevel().getServer());
		helper.assertValueEqual(PlayerEvolution.of(player).notes.records().get(Records.INSTINCT), day, "the day of the record");
		helper.succeed();
	}

	@GameTest
	public void hybridsAndSixCategoriesGiveTheirRecords(GameTestHelper helper) {
		ServerPlayer player = PlayerPerksTest.player(helper);
		player.setAttached(ModAttachments.DISCOVERED, new DiscoveredFamilies(
				Set.of("family.originofspawns.zombie.horde.and.tank"), Set.of()));
		Records.checkHybrids(player);
		helper.assertTrue(done(player, Records.LAWS_OF_VARIATION), "one hybrid gives Laws of Variation");
		helper.assertTrue(!done(player, Records.HYBRIDISM), "one hybrid is not 10");
		Set<String> hybrids = new java.util.HashSet<>();
		for (int i = 0; i < Records.HYBRIDS; i++) {
			hybrids.add("family.originofspawns.test" + i + ".a.and.b");
		}
		player.setAttached(ModAttachments.DISCOVERED, new DiscoveredFamilies(hybrids, Set.of()));
		Records.checkHybrids(player);
		helper.assertTrue(done(player, Records.HYBRIDISM), "10 hybrids give Hybridism");
		Identifier zombie = Identifier.withDefaultNamespace("zombie");
		for (BiomeCategory category : BiomeCategory.values()) {
			helper.assertTrue(!done(player, Records.GEOGRAPHICAL_DISTRIBUTION), "not before all six");
			Records.observe(player, zombie, category);
		}
		helper.assertTrue(done(player, Records.GEOGRAPHICAL_DISTRIBUTION), "the zombie in all six categories");
		helper.succeed();
	}

	@GameTest
	public void aKillerWithAGeneAgainstAPerkGivesDifficultiesOnTheory(GameTestHelper helper) {
		ServerPlayer player = PlayerPerksTest.player(helper);
		PlayerPerksTest.give(player, "thick_hide");
		var genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		Identifier melee = genes.entrySet().stream()
				.filter(entry -> entry.getValue().carriedBy(EntityTypes.ZOMBIE)
						&& entry.getValue().counters().identifier().equals(PlayerPerksTest.id("melee")))
				.findFirst().orElseThrow().getKey().identifier();
		Identifier other = genes.entrySet().stream()
				.filter(entry -> entry.getValue().carriedBy(EntityTypes.ZOMBIE)
						&& !entry.getValue().counters().identifier().equals(PlayerPerksTest.id("melee")))
				.findFirst().orElseThrow().getKey().identifier();
		var zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
		zombie.setAttached(ModAttachments.GENES, new CarriedGenes(List.of(other), FamilyResult.NEUTRAL));
		helper.assertTrue(!Evolution.countersPerks(player, zombie), "a gene against another pressure");
		zombie.setAttached(ModAttachments.GENES, new CarriedGenes(List.of(melee), FamilyResult.NEUTRAL));
		helper.assertTrue(Evolution.countersPerks(player, zombie), "a gene against melee, the pressure of thick hide");
		zombie.discard();
		helper.succeed();
	}
}
