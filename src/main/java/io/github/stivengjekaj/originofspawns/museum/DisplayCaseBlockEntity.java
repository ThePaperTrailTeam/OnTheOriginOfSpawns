package io.github.stivengjekaj.originofspawns.museum;

import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The block entity of a display case. It keeps the one item in the case: a fossil or a jar with a mob.
 */
public class DisplayCaseBlockEntity extends BlockEntity {
	private ItemStack item = ItemStack.EMPTY;
	/** A case of the museum gets a fossil of the record when its chunk loads. */
	private boolean fillFromRecord;

	public DisplayCaseBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlocks.DISPLAY_CASE_ENTITY, pos, state);
	}

	public ItemStack item() {
		return item;
	}

	/**
	 * Puts the item in the case, sets the block state, and sends the item to the clients.
	 */
	public void setItem(ItemStack stack) {
		item = stack;
		setChanged();
		if (level != null) {
			BlockState state = getBlockState().setValue(DisplayCaseBlock.FILLED, !stack.isEmpty())
					.setValue(DisplayCaseBlock.KIND, kindOf(stack));
			level.setBlock(worldPosition, state, 3);
			level.sendBlockUpdated(worldPosition, state, state, 3);
			if (level instanceof net.minecraft.server.level.ServerLevel server) {
				Galleries.caseChanged(server, worldPosition);
			}
		}
	}

	/**
	 * Returns true for an item that a case takes: a fossil, or a specimen jar with a mob.
	 */
	public static boolean accepts(ItemStack stack) {
		return kindOf(stack) != DisplayCaseBlock.Kind.NONE;
	}

	public static DisplayCaseBlock.Kind kindOf(ItemStack stack) {
		if (stack.is(ModItems.FOSSIL)) {
			return DisplayCaseBlock.Kind.FOSSIL;
		}
		if (stack.is(ModItems.SPECIMEN_JAR) && SpecimenJars.data(stack).hasMob()) {
			return DisplayCaseBlock.Kind.SPECIMEN;
		}
		return DisplayCaseBlock.Kind.NONE;
	}

	/**
	 * Returns the comparator signal: 15 for a lost fossil, 10 for a fossil, 5 for a specimen, and 0 for an empty case.
	 */
	public int signal() {
		return switch (kindOf(item)) {
			case FOSSIL -> item.get(ModComponents.FOSSIL) != null && item.get(ModComponents.FOSSIL).lost() ? 15 : 10;
			case SPECIMEN -> 5;
			case NONE -> 0;
		};
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null && !item.isEmpty()) {
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, item);
			item = ItemStack.EMPTY;
		}
	}

	public boolean fillFromRecord() {
		return fillFromRecord;
	}

	public void clearFillFromRecord() {
		fillFromRecord = false;
		setChanged();
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		item = input.read("Item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
		fillFromRecord = input.getBooleanOr("FillFromRecord", false);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		if (!item.isEmpty()) {
			output.store("Item", ItemStack.CODEC, item);
		}
		if (fillFromRecord) {
			output.putBoolean("FillFromRecord", true);
		}
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveCustomOnly(registries);
	}
}
