package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * Checks the notebook of C. Darwin: a player reads it and keeps it, and it does not become the notebook of the player.
 */
public class VoyageNotebookTest {
	@GameTest
	public void aPlayerReadsDarwinsNotebookAndItStaysHis(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		ItemStack notebook = new ItemStack(ModItems.BEAGLE_NOTEBOOK);
		notebook.set(ModComponents.VOYAGE_AUTHOR, "C. Darwin");
		player.setItemInHand(InteractionHand.MAIN_HAND, notebook);
		var result = notebook.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
		helper.assertTrue(result.consumesAction(), "the player opens it");
		helper.assertTrue(notebook.get(ModComponents.NOTEBOOK_OWNER) == null, "it does not become the notebook of the player");
		helper.assertValueEqual(notebook.get(ModComponents.VOYAGE_AUTHOR), "C. Darwin", "it keeps its author");
		helper.succeed();
	}
}
