package io.github.stivengjekaj.originofspawns.museum;

import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilItem;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The block entity of the lab: the fossil, emerald, star, and egg slots, the mode, and the progress of a run of
 * {@link Labs#RUN_TICKS} ticks.
 */
public class LabBlockEntity extends BaseContainerBlockEntity {
	public static final int FOSSIL = 0;
	public static final int EMERALDS = 1;
	public static final int STAR = 2;
	public static final int EGG = 3;
	public static final int SLOTS = 4;
	private static final int BUBBLE_TICKS = 60;

	private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
	private int progress;
	private final ContainerData data = new ContainerData() {
		@Override
		public int get(int index) {
			return switch (index) {
				case 0 -> progress;
				case 1 -> mode().ordinal();
				default -> restoreReady() ? 1 : 0;
			};
		}

		@Override
		public void set(int index, int value) {
			if (index == 0) {
				progress = value;
			}
		}

		@Override
		public int getCount() {
			return 3;
		}
	};

	public LabBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlocks.LAB_ENTITY, pos, state);
	}

	public int progress() {
		return progress;
	}

	public LabBlock.Mode mode() {
		return getBlockState().getValue(LabBlock.MODE);
	}

	/**
	 * Sets the mode. A run keeps its mode, so the mode changes only while the lab is idle.
	 */
	public void setMode(LabBlock.Mode mode) {
		if (level != null && progress == 0 && (mode == LabBlock.Mode.REVIVE || restoreReady())) {
			level.setBlock(worldPosition, getBlockState().setValue(LabBlock.MODE, mode), 3);
		}
	}

	/**
	 * Returns true when Restore is possible: the game rule is on and the fossil is lost.
	 */
	public boolean restoreReady() {
		FossilData fossil = items.get(FOSSIL).get(ModComponents.FOSSIL);
		return fossil != null && level instanceof ServerLevel server && Labs.restoreAllowed(server.getServer())
				&& FossilItem.isLost(server.getServer(), fossil);
	}

	private boolean canStart() {
		if (!Labs.accepts(items.get(FOSSIL)) || items.get(EMERALDS).getCount() < Labs.EMERALDS) {
			return false;
		}
		if (mode() == LabBlock.Mode.RESTORE) {
			return items.get(STAR).is(Items.NETHER_STAR) && restoreReady();
		}
		return items.get(EGG).isEmpty();
	}

	public static void tick(Level level, BlockPos pos, BlockState state, LabBlockEntity lab) {
		if (!(level instanceof ServerLevel server)) {
			return;
		}
		if (lab.progress == 0) {
			if (lab.canStart()) {
				lab.items.get(EMERALDS).shrink(Labs.EMERALDS);
				if (lab.mode() == LabBlock.Mode.RESTORE) {
					lab.items.get(STAR).shrink(1);
				}
				lab.progress = 1;
				level.setBlock(pos, state.setValue(LabBlock.WORKING, true), 3);
				level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.0F);
				lab.setChanged();
			}
			return;
		}
		if (!Labs.accepts(lab.items.get(FOSSIL))) {
			// A player took the fossil out during the run. The payment is gone.
			lab.stop(level, pos);
			return;
		}
		if (lab.progress < Labs.RUN_TICKS) {
			lab.progress++;
			if (lab.progress % BUBBLE_TICKS == 0) {
				level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.4F, 1.0F);
			}
			lab.setChanged();
			return;
		}
		FossilData fossil = lab.items.get(FOSSIL).get(ModComponents.FOSSIL);
		if (lab.mode() == LabBlock.Mode.REVIVE) {
			if (!lab.items.get(EGG).isEmpty()) {
				// The run waits at 100% until the Egg slot is empty.
				return;
			}
			lab.items.set(EGG, Labs.revivedEgg(fossil));
			level.playSound(null, pos, SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.BLOCKS, 0.6F, 1.2F);
		} else {
			Labs.restore(server.getServer(), fossil);
			lab.items.get(FOSSIL).shrink(1);
			level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0F, 1.0F);
			level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F, 1.0F);
		}
		lab.stop(level, pos);
	}

	private void stop(Level level, BlockPos pos) {
		progress = 0;
		BlockState now = level.getBlockState(pos);
		if (now.is(ModBlocks.LAB)) {
			level.setBlock(pos, now.setValue(LabBlock.WORKING, false), 3);
		}
		setChanged();
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("block.originofspawns.lab");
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
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return switch (slot) {
			case FOSSIL -> Labs.accepts(stack);
			case EMERALDS -> stack.is(Items.EMERALD);
			case STAR -> stack.is(Items.NETHER_STAR);
			default -> false;
		};
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, items);
		progress = input.getIntOr("Progress", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putInt("Progress", progress);
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return new LabMenu(containerId, inventory, this, data, this);
	}
}
