package io.github.stivengjekaj.originofspawns.notebook;

import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Gives each player one Beagle Notebook at the first join of a world. The notebook is the door to the first start, the
 * perks, and the mob info, so a new player gets it with no recipe.
 */
public final class StarterNotebook {
	/** The hotbar slot of the notebook: the last one. */
	public static final int HOTBAR_SLOT = 8;
	private StarterNotebook() {
	}

	public static void register() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> give(handler.getPlayer()));
	}

	/**
	 * Gives the player the notebook, one time only. A full inventory drops it at the feet of the player.
	 *
	 * @return true if the player got a notebook now
	 */
	public static boolean give(ServerPlayer player) {
		if (player.getAttachedOrElse(ModAttachments.NOTEBOOK_GIVEN, false)) {
			return false;
		}
		player.setAttached(ModAttachments.NOTEBOOK_GIVEN, true);
		ItemStack notebook = new ItemStack(ModItems.BEAGLE_NOTEBOOK);
		// The last slot of the hotbar keeps the hand free. A full slot puts the notebook in the first free slot.
		var inventory = player.getInventory();
		if (inventory.getItem(HOTBAR_SLOT).isEmpty()) {
			inventory.setItem(HOTBAR_SLOT, notebook);
		} else if (!inventory.add(notebook)) {
			player.spawnAtLocation(player.level(), notebook);
		}
		return true;
	}
}
