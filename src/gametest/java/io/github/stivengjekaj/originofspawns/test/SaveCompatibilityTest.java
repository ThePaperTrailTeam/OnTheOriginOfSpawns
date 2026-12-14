package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.notebook.BeagleNotebookItem;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;

/**
 * Loads a player that version 0.7.0-alpha saved, with a Beagle Notebook in the inventory. The data is in the format of
 * the codecs of the tag v0.7.0-alpha: the attachments "originofspawns:player" and "originofspawns:discovered", and an
 * item with no components, because the notebook components came in 0.8.0-alpha.
 */
public class SaveCompatibilityTest {
	static final String ZOMBIE_TANK = "family.originofspawns.zombie.tank";
	static final String ZOMBIE_STALKER = "family.originofspawns.zombie.stalker";

	/** A player of 0.7.0-alpha. Fabric keeps the attachments under the key "fabric:attachments". */
	static final String PLAYER_0_7_0 = """
			{
				"fabric:attachments": {
					"originofspawns:player": {
						inherited: "originofspawns:masons_reach",
						inherited_use: 120.5d,
						inherited_tier: 2,
						school: "darwin",
						open_slots: 3,
						slots: [{perk: "originofspawns:thick_hide", growth: 0L}, {}, {}],
						second_family: "originofspawns:warriors",
						known_genes: ["originofspawns:cinder"],
						play_ticks: 72000L,
						notes: {records: {"originofspawns:struggle_for_existence": 1200L}, observed: {"minecraft:zombie": ["hot"]}}
					},
					"originofspawns:discovered": {known: ["%s"], seen: ["%s"]}
				},
				Inventory: [{Slot: 0b, id: "originofspawns:beagle_notebook", count: 1}]
			}
			""".formatted(ZOMBIE_TANK, ZOMBIE_STALKER);

	@GameTest
	public void aPlayerOfVersion070LoadsWithItsDataAndItsNotebook(GameTestHelper helper) throws Exception {
		ServerPlayer player = PlayerPerksTest.player(helper);
		CompoundTag tag = TagParser.parseCompoundFully(PLAYER_0_7_0);
		try (ProblemReporter.ScopedCollector problems = new ProblemReporter.ScopedCollector(() -> "0.7.0 player",
				io.github.stivengjekaj.originofspawns.OriginOfSpawns.LOGGER)) {
			player.load(TagValueInput.create(problems, helper.getLevel().registryAccess(), tag));
			helper.assertTrue(problems.isEmpty(), "the load reports no problem: " + problems.getTreeReport());
		}

		PlayerEvolution data = PlayerEvolution.of(player);
		helper.assertValueEqual(data.inherited.map(Object::toString).orElse(""), "originofspawns:masons_reach",
				"the inherited gene");
		helper.assertValueEqual(data.inheritedTier, 2, "the tier of the inherited gene");
		helper.assertValueEqual(data.school.orElseThrow(), PlayerEvolution.School.DARWIN, "the school");
		helper.assertValueEqual(data.openSlots, 3, "the open slots");
		helper.assertValueEqual(data.slots.getFirst().perk().map(Object::toString).orElse(""),
				"originofspawns:thick_hide", "the perk in the first slot");
		helper.assertValueEqual(data.secondFamily.map(Object::toString).orElse(""), "originofspawns:warriors",
				"the second family");
		helper.assertTrue(data.knownGenes.contains(PlayerPerksTest.id("cinder")), "the known gene");
		helper.assertTrue(data.notes.observed().containsKey(net.minecraft.resources.Identifier.withDefaultNamespace("zombie")),
				"the observed species");
		var found = player.getAttached(ModAttachments.DISCOVERED);
		helper.assertTrue(found != null && found.contains(ZOMBIE_TANK), "the known family");
		helper.assertTrue(found.seen().contains(ZOMBIE_STALKER), "the seen family");

		ItemStack notebook = player.getInventory().getItem(0);
		helper.assertTrue(notebook.is(ModItems.BEAGLE_NOTEBOOK), "the notebook is in the first slot");
		helper.assertTrue(notebook.get(ModComponents.NOTEBOOK_OWNER) == null, "an old notebook has no owner");
		BeagleNotebookItem.open(player, notebook);
		var owner = notebook.get(ModComponents.NOTEBOOK_OWNER);
		helper.assertTrue(owner != null && owner.id().equals(player.getUUID()), "the first open makes the player the owner");
		var pages = notebook.get(ModComponents.NOTEBOOK_PAGES);
		helper.assertTrue(pages != null && pages.families().contains(ZOMBIE_TANK)
				&& pages.genes().contains(PlayerPerksTest.id("cinder")), "the notebook gets the pages of the player");
		helper.assertTrue(player.getAttached(ModAttachments.DISCOVERED).contains(ZOMBIE_TANK),
				"the player keeps the known family");
		helper.succeed();
	}
}
