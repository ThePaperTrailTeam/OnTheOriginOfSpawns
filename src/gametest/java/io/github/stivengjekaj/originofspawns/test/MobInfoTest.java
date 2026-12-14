package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult.Kind;
import io.github.stivengjekaj.originofspawns.evolution.MobInfo;
import io.github.stivengjekaj.originofspawns.evolution.MobInfoMode;
import io.github.stivengjekaj.originofspawns.notebook.Knowledge;
import io.github.stivengjekaj.originofspawns.registry.ModItems;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Makes the text of the mob info panel from genes and a family.
 */
public class MobInfoTest {
	private static final Identifier STALKER_GENE = Identifier.fromNamespaceAndPath("originofspawns_test", "test_heat_skin");
	private static final Identifier TEST_GENE = Identifier.fromNamespaceAndPath("originofspawns_test", "test_hunt");
	private static final Identifier TEST = Identifier.fromNamespaceAndPath("originofspawns_test", "test");
	private static final Identifier PREDATOR = Identifier.fromNamespaceAndPath("originofspawns_test", "predator");

	@GameTest
	public void dominantGenesComeFirst(GameTestHelper helper) {
		MobInfo info = info(helper, new FamilyResult(Kind.MAJOR, Optional.of(TEST), Optional.empty()));
		helper.assertValueEqual(info.genes().getFirst().gene(), TEST_GENE, "the first gene");
		helper.assertTrue(info.genes().getFirst().dominant(), "the gene of the family is dominant");
		helper.assertFalse(info.genes().get(1).dominant(), "the other gene is not dominant");
		helper.assertTrue(info.kind().isPresent(), "a major family has a kind");
		helper.succeed();
	}

	@GameTest
	public void aSubTagMakesAGeneDominant(GameTestHelper helper) {
		MobInfo info = info(helper, new FamilyResult(Kind.MAJOR, Optional.of(PREDATOR), Optional.empty()));
		helper.assertValueEqual(info.genes().getFirst().gene(), STALKER_GENE, "the first gene");
		helper.assertTrue(info.genes().getFirst().dominant(), "the sub tag counts");
		helper.succeed();
	}

	@GameTest
	public void aNeutralMobHasNoKind(GameTestHelper helper) {
		MobInfo info = info(helper, FamilyResult.NEUTRAL);
		helper.assertTrue(info.kind().isEmpty(), "no kind");
		helper.assertFalse(info.genes().stream().anyMatch(MobInfo.Line::dominant), "no dominant genes");
		helper.assertTrue(info.family().getContents() instanceof TranslatableContents contents
				&& contents.getKey().equals("family.originofspawns.neutral"), "the neutral name");
		helper.succeed();
	}

	@GameTest
	public void anUnknownGeneIsNotDominant(GameTestHelper helper) {
		Identifier unknown = Identifier.fromNamespaceAndPath("originofspawns_test", "no_such_gene");
		MobInfo info = MobInfo.of(new CarriedGenes(List.of(unknown),
				new FamilyResult(Kind.MAJOR, Optional.of(TEST), Optional.empty())), id -> Optional.empty());
		helper.assertFalse(info.genes().getFirst().dominant(), "not dominant");
		helper.succeed();
	}

	@GameTest
	public void theInfoShowsOnlyWhatThePlayerKnows(GameTestHelper helper) {
		var genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		CarriedGenes carried = new CarriedGenes(List.of(STALKER_GENE, TEST_GENE),
				new FamilyResult(Kind.MAJOR, Optional.of(TEST), Optional.empty()));
		MobInfo unknown = MobInfo.of(carried, genes::getOptional, Knowledge.NONE);
		helper.assertValueEqual(unknown.family().getString(), "???", "an unknown family");
		helper.assertTrue(unknown.kind().isEmpty(), "no kind for an unknown family");
		helper.assertTrue(unknown.genes().stream().allMatch(MobInfoTest::isUnknownGene), "hidden genes");
		MobInfo seen = MobInfo.of(carried, genes::getOptional, Knowledge.SEEN);
		helper.assertTrue(seen.family().getContents() instanceof TranslatableContents, "a seen family shows its name");
		helper.assertTrue(seen.genes().stream().allMatch(MobInfoTest::isUnknownGene), "seen genes stay hidden");
		helper.assertValueEqual(seen.genes().size(), 2, "one line for each gene");
		helper.succeed();
	}

	@GameTest
	public void aGeneThatTheNotebookHasNotRecordedIsUnknown(GameTestHelper helper) {
		var genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		CarriedGenes carried = new CarriedGenes(List.of(STALKER_GENE, TEST_GENE),
				new FamilyResult(Kind.MAJOR, Optional.of(TEST), Optional.empty()));
		MobInfo info = MobInfo.of(carried, genes::getOptional, Knowledge.KNOWN, STALKER_GENE::equals);
		helper.assertTrue(info.family().getContents() instanceof TranslatableContents, "a known family shows its name");
		helper.assertTrue(info.kind().isPresent(), "a known family shows its kind");
		MobInfo.Line known = info.genes().stream().filter(line -> line.gene().equals(STALKER_GENE)).findFirst().orElseThrow();
		MobInfo.Line unknown = info.genes().stream().filter(line -> line.gene().equals(TEST_GENE)).findFirst().orElseThrow();
		helper.assertFalse(isUnknownGene(known), "a recorded gene shows its name");
		helper.assertTrue(isUnknownGene(unknown), "a gene that is not recorded shows unknown gene");
		helper.assertFalse(unknown.dominant(), "an unknown gene does not show that it is dominant");
		MobInfo none = MobInfo.of(carried, genes::getOptional, Knowledge.KNOWN, gene -> false);
		helper.assertTrue(none.genes().stream().allMatch(MobInfoTest::isUnknownGene), "no recorded gene, no names");
		helper.assertValueEqual(none.genes().size(), 2, "one line for each gene");
		helper.succeed();
	}

	@GameTest
	public void theModeTurnsThePanelOffOrAsksForTheNotebook(GameTestHelper helper) {
		helper.assertTrue(MobInfoMode.ALWAYS.visible(false), "always shows without the notebook");
		helper.assertTrue(MobInfoMode.ALWAYS.visible(true), "always shows with the notebook");
		helper.assertFalse(MobInfoMode.NOTEBOOK.visible(false), "notebook mode hides without the notebook");
		helper.assertTrue(MobInfoMode.NOTEBOOK.visible(true), "notebook mode shows with the notebook");
		helper.assertFalse(MobInfoMode.OFF.visible(false), "off hides without the notebook");
		helper.assertFalse(MobInfoMode.OFF.visible(true), "off hides with the notebook");
		helper.assertValueEqual(MobInfoMode.ALWAYS.next(), MobInfoMode.NOTEBOOK, "always, then notebook");
		helper.assertValueEqual(MobInfoMode.NOTEBOOK.next(), MobInfoMode.OFF, "notebook, then off");
		helper.assertValueEqual(MobInfoMode.OFF.next(), MobInfoMode.ALWAYS, "off, then always");
		for (MobInfoMode mode : MobInfoMode.values()) {
			helper.assertValueEqual(MobInfoMode.byId(mode.id()), mode, "the name of " + mode);
		}
		helper.assertValueEqual(MobInfoMode.byId(" off "), MobInfoMode.OFF, "spaces around the name");
		helper.assertValueEqual(MobInfoMode.byId("bad"), MobInfoMode.ALWAYS, "a bad name");
		helper.assertValueEqual(MobInfoMode.byId(null), MobInfoMode.ALWAYS, "no name");
		helper.succeed();
	}

	@GameTest
	public void theNotebookCountsInEitherHand(GameTestHelper helper) {
		Player player = PlayerPerksTest.player(helper);
		helper.assertFalse(MobInfo.holdsNotebook(player), "empty hands");
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOOK));
		helper.assertFalse(MobInfo.holdsNotebook(player), "a book is not the notebook");
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.BEAGLE_NOTEBOOK));
		helper.assertTrue(MobInfo.holdsNotebook(player), "the notebook in the off hand");
		player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BEAGLE_NOTEBOOK));
		helper.assertTrue(MobInfo.holdsNotebook(player), "the notebook in the main hand");
		helper.succeed();
	}

	private static boolean isUnknownGene(MobInfo.Line line) {
		return line.name().getContents() instanceof TranslatableContents contents
				&& contents.getKey().equals("mob_info.originofspawns.unknown_gene");
	}

	private static MobInfo info(GameTestHelper helper, FamilyResult family) {
		var genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		return MobInfo.of(new CarriedGenes(List.of(STALKER_GENE, TEST_GENE), family), genes::getOptional);
	}
}
