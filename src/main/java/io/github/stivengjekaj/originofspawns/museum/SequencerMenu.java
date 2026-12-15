package io.github.stivengjekaj.originofspawns.museum;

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
 * The menu of the sequencer: the In slot, the Dust slot, the Out slot, and the progress of the read.
 */
public class SequencerMenu extends AbstractContainerMenu {
	public static final int INVENTORY_Y = 84;
	private final Container sequencer;
	private final ContainerData data;

	public SequencerMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(SequencerBlockEntity.SLOTS), new SimpleContainerData(1));
	}

	public SequencerMenu(int containerId, Inventory inventory, Container sequencer, ContainerData data) {
		super(ModBlocks.SEQUENCER_MENU, containerId);
		this.sequencer = sequencer;
		this.data = data;
		checkContainerSize(sequencer, SequencerBlockEntity.SLOTS);
		sequencer.startOpen(inventory.player);
		addSlot(new Slot(sequencer, SequencerBlockEntity.IN, 44, 26) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return Sequencing.read(stack).isPresent();
			}

			@Override
			public void setByPlayer(ItemStack stack, ItemStack previous) {
				super.setByPlayer(stack, previous);
				if (!stack.isEmpty() && sequencer instanceof SequencerBlockEntity entity) {
					entity.setDepositor(inventory.player.getUUID());
				}
			}
		});
		addSlot(new Slot(sequencer, SequencerBlockEntity.DUST, 44, 54) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.is(Items.REDSTONE);
			}
		});
		addSlot(new Slot(sequencer, SequencerBlockEntity.OUT, 116, 26) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		});
		addStandardInventorySlots(inventory, 8, INVENTORY_Y);
		addDataSlots(data);
	}

	/** Returns the progress of the read, from 0 to 1. */
	public float progress() {
		return Math.min(1.0F, data.get(0) / (float) SequencerBlockEntity.READ_TICKS);
	}

	public boolean working() {
		return data.get(0) > 0;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		Slot slot = slots.get(slotIndex);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack before = stack.copy();
		int own = SequencerBlockEntity.SLOTS;
		if (slotIndex < own) {
			if (!moveItemStackTo(stack, own, slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (stack.is(Items.REDSTONE)) {
			if (!moveItemStackTo(stack, SequencerBlockEntity.DUST, SequencerBlockEntity.DUST + 1, false)) {
				return ItemStack.EMPTY;
			}
		} else if (Sequencing.read(stack).isEmpty()
				|| !moveItemStackTo(stack, SequencerBlockEntity.IN, SequencerBlockEntity.IN + 1, false)) {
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
		return sequencer.stillValid(player);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		sequencer.stopOpen(player);
	}
}
