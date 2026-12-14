package io.github.stivengjekaj.originofspawns.society;

import io.github.stivengjekaj.originofspawns.notebook.BeagleNotebookItem;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;

import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The menu of the Royal Society desk: 4 notebook slots, the inventory of the player, and the Share button.
 */
public class RoyalSocietyDeskMenu extends AbstractContainerMenu {
	public static final int SHARE_BUTTON = 0;
	public static final int SLOT_Y = 34;
	public static final int SLOT_X = 35;
	public static final int SLOT_STEP = 30;
	public static final int INVENTORY_Y = 108;

	private final Container desk;
	private final ContainerData data;

	/**
	 * The menu of the client.
	 */
	public RoyalSocietyDeskMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(RoyalSocietyDeskBlockEntity.SLOTS),
				new SimpleContainerData(RoyalSocietyDeskBlockEntity.SLOTS + 1));
	}

	public RoyalSocietyDeskMenu(int containerId, Inventory inventory, Container desk, ContainerData data) {
		super(ModBlocks.DESK_MENU, containerId);
		this.desk = desk;
		this.data = data;
		checkContainerSize(desk, RoyalSocietyDeskBlockEntity.SLOTS);
		desk.startOpen(inventory.player);
		for (int i = 0; i < RoyalSocietyDeskBlockEntity.SLOTS; i++) {
			addSlot(new Slot(desk, i, SLOT_X + i * SLOT_STEP, SLOT_Y) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return stack.getItem() instanceof BeagleNotebookItem;
				}

				@Override
				public int getMaxStackSize() {
					return 1;
				}
			});
		}
		addStandardInventorySlots(inventory, 8, INVENTORY_Y);
		addDataSlots(data);
	}

	/**
	 * Returns the new pages of a slot.
	 */
	public int newPages(int slot) {
		return data.get(slot);
	}

	public int cost() {
		return data.get(RoyalSocietyDeskBlockEntity.SLOTS);
	}

	@Override
	public boolean clickMenuButton(Player player, int buttonId) {
		if (buttonId != SHARE_BUTTON || !(desk instanceof RoyalSocietyDeskBlockEntity entity)) {
			return false;
		}
		RoyalSocietyDeskBlockEntity.Result result = entity.share(player);
		if (result != RoyalSocietyDeskBlockEntity.Result.DONE) {
			player.sendSystemMessage(Component.translatable("message.originofspawns.desk."
					+ result.name().toLowerCase(java.util.Locale.ROOT)));
		}
		broadcastChanges();
		return result == RoyalSocietyDeskBlockEntity.Result.DONE;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		Slot slot = slots.get(slotIndex);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack before = stack.copy();
		int deskSlots = RoyalSocietyDeskBlockEntity.SLOTS;
		if (slotIndex < deskSlots) {
			if (!moveItemStackTo(stack, deskSlots, slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (!(stack.getItem() instanceof BeagleNotebookItem) || !moveItemStackTo(stack, 0, deskSlots, false)) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return before;
	}

	@Override
	public boolean stillValid(Player player) {
		return desk.stillValid(player);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		desk.stopOpen(player);
	}
}
