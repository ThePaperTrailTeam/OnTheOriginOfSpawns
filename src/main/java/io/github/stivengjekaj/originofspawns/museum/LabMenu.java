package io.github.stivengjekaj.originofspawns.museum;

import org.jspecify.annotations.Nullable;

import io.github.stivengjekaj.originofspawns.registry.ModBlocks;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The menu of the lab: the fossil, emerald, star, and egg slots, the progress, and the Revive and Restore buttons.
 */
public class LabMenu extends AbstractContainerMenu {
	public static final int INVENTORY_Y = 84;
	public static final int REVIVE_BUTTON = 0;
	public static final int RESTORE_BUTTON = 1;
	private final Container lab;
	private final ContainerData data;
	private final @Nullable LabBlockEntity entity;

	public LabMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(LabBlockEntity.SLOTS), new SimpleContainerData(3), null);
	}

	public LabMenu(int containerId, Inventory inventory, Container lab, ContainerData data, @Nullable LabBlockEntity entity) {
		super(ModBlocks.LAB_MENU, containerId);
		this.lab = lab;
		this.data = data;
		this.entity = entity;
		checkContainerSize(lab, LabBlockEntity.SLOTS);
		lab.startOpen(inventory.player);
		addSlot(new Slot(lab, LabBlockEntity.FOSSIL, 26, 22) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return Labs.accepts(stack);
			}

			@Override
			public int getMaxStackSize() {
				return 1;
			}
		});
		addSlot(new Slot(lab, LabBlockEntity.EMERALDS, 52, 22) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.is(Items.EMERALD);
			}
		});
		addSlot(new Slot(lab, LabBlockEntity.STAR, 26, 50) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.is(Items.NETHER_STAR);
			}
		});
		addSlot(new Slot(lab, LabBlockEntity.EGG, 134, 22) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		});
		addStandardInventorySlots(inventory, 8, INVENTORY_Y);
		addDataSlots(data);
	}

	public float progress() {
		return Math.min(1.0F, data.get(0) / (float) Labs.RUN_TICKS);
	}

	public LabBlock.Mode mode() {
		return LabBlock.Mode.values()[Math.clamp(data.get(1), 0, 1)];
	}

	public boolean restoreReady() {
		return data.get(2) == 1;
	}

	@Override
	public boolean clickMenuButton(Player player, int buttonId) {
		if (entity == null) {
			return false;
		}
		if (buttonId == REVIVE_BUTTON) {
			entity.setMode(LabBlock.Mode.REVIVE);
			return true;
		}
		if (buttonId == RESTORE_BUTTON) {
			entity.setMode(LabBlock.Mode.RESTORE);
			return true;
		}
		return false;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		Slot slot = slots.get(slotIndex);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack before = stack.copy();
		int own = LabBlockEntity.SLOTS;
		if (slotIndex < own) {
			if (!moveItemStackTo(stack, own, slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else {
			int target = stack.is(Items.EMERALD) ? LabBlockEntity.EMERALDS : stack.is(Items.NETHER_STAR) ? LabBlockEntity.STAR
					: Labs.accepts(stack) ? LabBlockEntity.FOSSIL : -1;
			if (target < 0 || !moveItemStackTo(stack, target, target + 1, false)) {
				return ItemStack.EMPTY;
			}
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
		return lab.stillValid(player);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		lab.stopOpen(player);
	}
}
