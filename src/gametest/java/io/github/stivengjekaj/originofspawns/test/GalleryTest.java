package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilItem;
import io.github.stivengjekaj.originofspawns.fossil.FossilKind;
import io.github.stivengjekaj.originofspawns.museum.Curators;
import io.github.stivengjekaj.originofspawns.museum.DisplayCaseBlockEntity;
import io.github.stivengjekaj.originofspawns.museum.Galleries;
import io.github.stivengjekaj.originofspawns.notebook.WorldHistory;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.society.Naturalist;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;

/**
 * Checks the sets of a gallery: fossils of one species and one place with 3 major families make a full set. A full set
 * gives the record to a player near, a line in the world history, and a master trade at the master level.
 */
public class GalleryTest {
	private static ItemStack fossil(String family) {
		return FossilItem.of(new FossilData(Identifier.withDefaultNamespace("zombie"), "hot", 3L, FossilKind.COMMON, List.of(),
				new FamilyResult(FamilyResult.Kind.MAJOR, Optional.of(Identifier.fromNamespaceAndPath("originofspawns_test",
						family)), Optional.empty()), Optional.empty(), Optional.empty(), false, false));
	}

	private static DisplayCaseBlockEntity display(GameTestHelper helper, BlockPos pos) {
		helper.setBlock(pos, ModBlocks.DISPLAY_CASE);
		return (DisplayCaseBlockEntity) helper.getBlockEntity(pos, DisplayCaseBlockEntity.class);
	}

	@GameTest
	public void threeFamiliesMakeAFullSet(GameTestHelper helper) {
		var level = helper.getLevel();
		BlockPos site = new BlockPos(1, 1, 1);
		display(helper, site);
		Villager curator = helper.spawn(EntityTypes.VILLAGER, new BlockPos(1, 1, 3));
		curator.setNoAi(true);
		var professions = level.registryAccess().lookupOrThrow(Registries.VILLAGER_PROFESSION);
		curator.setVillagerData(curator.getVillagerData().withProfession(professions.getOrThrow(Naturalist.KEY)).withLevel(5));
		curator.setAttached(Curators.CASE, helper.absolutePos(site));
		var player = helper.makeMockServerPlayerInLevel();
		player.snapTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(2.5, 1.0, 2.5)), 0.0F, 0.0F);
		int history = WorldHistory.get(level.getServer()).entries().size();
		display(helper, new BlockPos(3, 1, 1)).setItem(fossil("gallery_a"));
		display(helper, new BlockPos(5, 1, 1)).setItem(fossil("gallery_b"));
		display(helper, new BlockPos(7, 1, 1)).setItem(fossil("gallery_b"));
		helper.assertTrue(Galleries.fullSets(level, helper.absolutePos(site)).isEmpty(), "2 families are not a set");
		helper.assertFalse(PlayerEvolution.of(player).notes.records().containsKey(Galleries.RECORD), "no record yet");
		display(helper, new BlockPos(1, 1, 5)).setItem(fossil("gallery_c"));
		helper.assertValueEqual(Galleries.fullSets(level, helper.absolutePos(site)).size(), 1, "3 families make a set");
		helper.assertTrue(PlayerEvolution.of(player).notes.records().containsKey(Galleries.RECORD), "the player near gets the record");
		helper.assertTrue(WorldHistory.get(level.getServer()).entries().size() > history, "the world history gets a line");
		helper.assertTrue(curator.getOffers().stream().anyMatch(offer ->
				Identifier.withDefaultNamespace("zombie").equals(offer.getResult().get(ModComponents.NOTES_SPECIES))),
				"the master curator sells rare field notes of the zombie");
		helper.succeed();
	}
}
