package io.github.stivengjekaj.originofspawns.society;

import java.util.ArrayList;
import java.util.List;

import io.github.stivengjekaj.originofspawns.notebook.BeagleNotebookItem;
import io.github.stivengjekaj.originofspawns.notebook.NotebookCopy;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The 4 notebook slots of a Royal Society desk, and the share of their pages.
 */
public class RoyalSocietyDeskBlockEntity extends BaseContainerBlockEntity {
	public static final int SLOTS = 4;
	/**
	 * The new pages for one XP level of the cost.
	 */
	public static final int PAGES_FOR_LEVEL = 20;
	public static final int MAX_COST = 30;

	private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);

	/**
	 * The new pages of each slot, and the cost, for the screen.
	 */
	private final ContainerData data = new ContainerData() {
		@Override
		public int get(int index) {
			int[] counts = newPages();
			return index < SLOTS ? counts[index] : cost(counts);
		}

		@Override
		public void set(int index, int value) {
		}

		@Override
		public int getCount() {
			return SLOTS + 1;
		}
	};

	public RoyalSocietyDeskBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlocks.DESK_ENTITY, pos, state);
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("block.originofspawns.royal_society_desk");
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	public int getContainerSize() {
		return SLOTS;
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return stack.getItem() instanceof BeagleNotebookItem;
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
		net.minecraft.world.ContainerHelper.loadAllItems(input, items);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		net.minecraft.world.ContainerHelper.saveAllItems(output, items);
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return new RoyalSocietyDeskMenu(containerId, inventory, this, data);
	}

	private static NotebookCopy copy(ItemStack stack) {
		return stack.getOrDefault(ModComponents.NOTEBOOK_PAGES, NotebookCopy.EMPTY);
	}

	/**
	 * Returns the pages of all notebooks in the desk.
	 */
	private NotebookCopy union() {
		NotebookCopy all = NotebookCopy.EMPTY;
		for (ItemStack stack : items) {
			if (!stack.isEmpty()) {
				all = all.merge(copy(stack));
			}
		}
		return all;
	}

	/**
	 * Returns the count of new pages that each notebook gets from the others.
	 */
	public int[] newPages() {
		NotebookCopy all = union();
		int[] counts = new int[SLOTS];
		for (int i = 0; i < SLOTS; i++) {
			counts[i] = items.get(i).isEmpty() ? 0 : copy(items.get(i)).newPages(all);
		}
		return counts;
	}

	/**
	 * Returns the XP levels of a share: one for each 20 new pages in all, rounded up, to 30 at most.
	 */
	public static int cost(int[] counts) {
		int total = 0;
		for (int count : counts) {
			total += count;
		}
		return Math.min(MAX_COST, (total + PAGES_FOR_LEVEL - 1) / PAGES_FOR_LEVEL);
	}

	/**
	 * The result of a share.
	 */
	public enum Result {
		DONE,
		NOTHING_NEW,
		NOT_ENOUGH_XP
	}

	/**
	 * Gives each notebook each page that one or more of the others have. The player pays the XP cost.
	 */
	public Result share(Player player) {
		int[] counts = newPages();
		int cost = cost(counts);
		if (cost == 0) {
			return Result.NOTHING_NEW;
		}
		if (!player.getAbilities().instabuild && player.experienceLevel < cost) {
			return Result.NOT_ENOUGH_XP;
		}
		if (!player.getAbilities().instabuild) {
			player.giveExperienceLevels(-cost);
		}
		NotebookCopy all = union();
		List<ItemStack> changed = new ArrayList<>();
		for (ItemStack stack : items) {
			if (!stack.isEmpty()) {
				stack.set(ModComponents.NOTEBOOK_PAGES, copy(stack).merge(all));
				changed.add(stack);
			}
		}
		setChanged();
		if (level instanceof ServerLevel server) {
			BlockPos pos = getBlockPos();
			server.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0F, 1.0F);
			server.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 40, 0.4, 0.3,
					0.4, 0.5);
		}
		return Result.DONE;
	}
}
