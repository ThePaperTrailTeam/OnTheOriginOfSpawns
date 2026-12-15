package io.github.stivengjekaj.originofspawns.test;

import java.util.Map;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.notebook.BeagleNotebookItem;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.notebook.NotebookCopy;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPayload;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Checks the Beagle Notebook item: its owner, the copy of the pages, the merge, and the read-only mode.
 */
public class NotebookItemTest {
	static final String PREDATOR = "family.originofspawns.zombie.predator";
	static final String TANK = "family.originofspawns.zombie.tank";
	static final Identifier CINDER = PlayerPerksTest.id("cinder");
	static final Identifier ZOMBIE = Identifier.withDefaultNamespace("zombie");

	@GameTest
	public void theFirstPlayerOwnsTheNotebookAndItCarriesTheirPages(GameTestHelper helper) {
		ServerPlayer owner = PlayerPerksTest.player(helper);
		owner.setAttached(ModAttachments.DISCOVERED, new DiscoveredFamilies(Set.of(PREDATOR), Set.of(TANK)));
		PlayerEvolution data = PlayerEvolution.of(owner);
		data.knownGenes.add(CINDER);
		data.save(owner);
		ItemStack notebook = new ItemStack(ModItems.BEAGLE_NOTEBOOK);
		NotebookPayload payload = BeagleNotebookItem.open(owner, notebook);
		helper.assertTrue(payload.readOnly().isEmpty(), "the owner reads and writes");
		helper.assertValueEqual(notebook.get(ModComponents.NOTEBOOK_OWNER).id(), owner.getUUID(), "the first player owns it");
		NotebookCopy pages = notebook.get(ModComponents.NOTEBOOK_PAGES);
		helper.assertTrue(pages.families().contains(PREDATOR) && pages.families().seen().contains(TANK)
				&& pages.genes().contains(CINDER), "the item carries the pages of its owner");
		helper.succeed();
	}

	@GameTest
	public void theOwnerGetsThePagesOfTheItemAndAnotherPlayerOnlyReads(GameTestHelper helper) {
		ServerPlayer owner = PlayerPerksTest.player(helper);
		ServerPlayer reader = PlayerPerksTest.player(helper);
		ItemStack notebook = new ItemStack(ModItems.BEAGLE_NOTEBOOK);
		BeagleNotebookItem.open(owner, notebook);
		// A share wrote pages to the item while its owner was away.
		notebook.set(ModComponents.NOTEBOOK_PAGES, new NotebookCopy(new DiscoveredFamilies(Set.of(TANK), Set.of(PREDATOR)),
				Set.of(CINDER), Map.of(ZOMBIE, Set.of("hot"))));
		NotebookPayload payload = BeagleNotebookItem.open(reader, notebook);
		helper.assertTrue(payload.readOnly().isPresent(), "another player reads only");
		helper.assertValueEqual(payload.readOnly().get().owner(), owner.getName().getString(), "the reader sees the owner");
		helper.assertTrue(reader.getAttachedOrElse(ModAttachments.DISCOVERED, DiscoveredFamilies.NONE).keys().isEmpty()
				&& PlayerEvolution.of(reader).knownGenes.isEmpty(), "the reader learns nothing");
		BeagleNotebookItem.open(owner, notebook);
		DiscoveredFamilies found = owner.getAttachedOrElse(ModAttachments.DISCOVERED, DiscoveredFamilies.NONE);
		helper.assertTrue(found.contains(TANK) && found.seen().contains(PREDATOR), "the owner gets the families of the item");
		helper.assertTrue(PlayerEvolution.of(owner).knownGenes.contains(CINDER), "the owner gets the genes of the item");
		helper.assertTrue(PlayerEvolution.of(owner).notes.observed().containsKey(ZOMBIE), "and the observed species");
		helper.succeed();
	}

	@GameTest
	public void aKnownFamilyInOneCopyMakesTheSeenFamilyOfTheOtherKnown(GameTestHelper helper) {
		NotebookCopy a = new NotebookCopy(new DiscoveredFamilies(Set.of(), Set.of(PREDATOR)), Set.of(), Map.of());
		NotebookCopy b = new NotebookCopy(new DiscoveredFamilies(Set.of(PREDATOR, TANK), Set.of()), Set.of(CINDER),
				Map.of(ZOMBIE, Set.of("hot", "cold")));
		helper.assertValueEqual(a.newPages(b), 5, "2 known families, 1 gene, and 2 observations are new for a");
		helper.assertValueEqual(b.newPages(a), 0, "a seen family is not new for a copy that knows it");
		NotebookCopy merged = a.merge(b);
		helper.assertTrue(merged.families().contains(PREDATOR) && merged.families().seen().isEmpty(),
				"seen and known give known");
		var ops = net.minecraft.nbt.NbtOps.INSTANCE;
		helper.assertValueEqual(NotebookCopy.CODEC.parse(ops, NotebookCopy.CODEC.encodeStart(ops, merged).getOrThrow())
				.getOrThrow(), merged, "the copy survives a save");
		helper.succeed();
	}

	@GameTest
	public void aShareGivesTheNamedLinesOfTheOtherBreeders(GameTestHelper helper) {
		var line = new NotebookCopy.SharedLine(java.util.UUID.randomUUID(), "Oakmane", "Alex");
		NotebookCopy a = new NotebookCopy(DiscoveredFamilies.NONE, Set.of(), Map.of());
		NotebookCopy b = new NotebookCopy(DiscoveredFamilies.NONE, Set.of(), Map.of(), Set.of(line));
		helper.assertValueEqual(a.newPages(b), 1, "a line of another breeder is a new page");
		helper.assertValueEqual(a.merge(b).lines(), Set.of(line), "the share gives the line, with its breeder");
		var ops = net.minecraft.nbt.NbtOps.INSTANCE;
		helper.assertValueEqual(NotebookCopy.CODEC.parse(ops, NotebookCopy.CODEC.encodeStart(ops, b).getOrThrow())
				.getOrThrow().lines(), Set.of(line), "the line survives a save");
		helper.succeed();
	}
}
