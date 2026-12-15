package io.github.stivengjekaj.originofspawns.museum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.mojang.serialization.Codec;

import org.jspecify.annotations.Nullable;

import io.github.stivengjekaj.originofspawns.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ContainerUser;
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
 * The block entity of the sequencer. It takes 1 redstone dust for each read. A read takes {@link #READ_TICKS} ticks.
 * The pages go to the player that put the item in, or for an item from a hopper to the last player that opened the
 * screen. They wait in the block while that player is away.
 */
public class SequencerBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
	public static final int IN = 0;
	public static final int DUST = 1;
	public static final int OUT = 2;
	public static final int SLOTS = 3;
	public static final int READ_TICKS = 600;
	private static final int HAT_TICKS = 40;
	private static final Codec<Map<UUID, List<Sequencing.Read>>> PENDING_CODEC =
			Codec.unboundedMap(UUIDUtil.STRING_CODEC, Sequencing.Read.CODEC.listOf());

	private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
	private int progress;
	/** The player that put the item in the In slot. */
	private @Nullable UUID depositor;
	/** The last player that opened the screen. A read of an item from a hopper goes to this player. */
	private @Nullable UUID reader;
	private Map<UUID, List<Sequencing.Read>> pending = new HashMap<>();
	private final ContainerData data = new ContainerData() {
		@Override
		public int get(int index) {
			return progress;
		}

		@Override
		public void set(int index, int value) {
			progress = value;
		}

		@Override
		public int getCount() {
			return 1;
		}
	};

	public SequencerBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlocks.SEQUENCER_ENTITY, pos, state);
	}

	public int progress() {
		return progress;
	}

	public void setReader(UUID player) {
		reader = player;
		setChanged();
	}

	/**
	 * Notes the player that put an item in the In slot. The read of that item goes to this player.
	 */
	public void setDepositor(UUID player) {
		depositor = player;
		setChanged();
	}

	/**
	 * Runs each tick on the server: starts a read, counts it, and ends it.
	 */
	public static void tick(Level level, BlockPos pos, BlockState state, SequencerBlockEntity sequencer) {
		if (!(level instanceof ServerLevel server)) {
			return;
		}
		ItemStack in = sequencer.items.get(IN);
		if (sequencer.progress == 0) {
			if (Sequencing.read(in).isPresent() && sequencer.items.get(DUST).is(Items.REDSTONE)) {
				sequencer.items.get(DUST).shrink(1);
				sequencer.progress = 1;
				sequencer.setWorking(server, pos, state, true);
				level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.5F, 1.8F);
				sequencer.setChanged();
			}
			return;
		}
		if (Sequencing.read(in).isEmpty()) {
			// A player took the item out during the read. The dust is gone.
			sequencer.progress = 0;
			sequencer.setWorking(server, pos, state, false);
			sequencer.setChanged();
			return;
		}
		if (sequencer.progress < READ_TICKS) {
			sequencer.progress++;
			if (sequencer.progress % HAT_TICKS == 0) {
				level.playSound(null, pos, SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.BLOCKS, 0.3F, 1.5F);
			}
			sequencer.setChanged();
			return;
		}
		if (Sequencing.keeps(in) && !sequencer.items.get(OUT).isEmpty()) {
			// The read waits at 100% until the Out slot is empty.
			return;
		}
		sequencer.finish(server, pos, state);
	}

	private void finish(ServerLevel level, BlockPos pos, BlockState state) {
		ItemStack in = items.get(IN);
		Sequencing.Read read = Sequencing.read(in).orElseThrow();
		ItemStack one = in.split(1);
		if (Sequencing.keeps(one)) {
			items.set(OUT, Sequencing.afterRead(one));
		}
		progress = 0;
		setWorking(level, pos, state, false);
		level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, 1.0F);
		UUID target = depositor != null ? depositor : reader;
		depositor = null;
		if (target != null) {
			ServerPlayer player = level.getServer().getPlayerList().getPlayer(target);
			if (player != null) {
				Sequencing.give(player, read);
			} else {
				pending.computeIfAbsent(target, key -> new ArrayList<>()).add(read);
			}
		}
		setChanged();
	}

	private void setWorking(ServerLevel level, BlockPos pos, BlockState state, boolean working) {
		BlockState current = level.getBlockState(pos);
		if (current.is(ModBlocks.SEQUENCER) && current.getValue(SequencerBlock.WORKING) != working) {
			level.setBlock(pos, current.setValue(SequencerBlock.WORKING, working), 3);
		}
	}

	@Override
	public void startOpen(ContainerUser user) {
		super.startOpen(user);
		if (user.getLivingEntity() instanceof ServerPlayer player) {
			reader = player.getUUID();
			List<Sequencing.Read> waiting = pending.remove(player.getUUID());
			if (waiting != null) {
				waiting.forEach(read -> Sequencing.give(player, read));
			}
			setChanged();
		}
	}

	public Optional<List<Sequencing.Read>> pendingFor(UUID player) {
		return Optional.ofNullable(pending.get(player));
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("block.originofspawns.sequencer");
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
			case IN -> Sequencing.read(stack).isPresent();
			case DUST -> stack.is(Items.REDSTONE);
			default -> false;
		};
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return switch (side) {
			case UP -> new int[] {IN};
			case DOWN -> new int[] {OUT};
			default -> new int[] {DUST};
		};
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
		return slot != OUT && canPlaceItem(slot, stack);
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
		return slot == OUT && side == Direction.DOWN;
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, items);
		progress = input.getIntOr("Progress", 0);
		reader = input.read("Reader", UUIDUtil.CODEC).orElse(null);
		depositor = input.read("Depositor", UUIDUtil.CODEC).orElse(null);
		pending = new HashMap<>(input.read("Pending", PENDING_CODEC).orElse(Map.of()));
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putInt("Progress", progress);
		if (reader != null) {
			output.store("Reader", UUIDUtil.CODEC, reader);
		}
		if (depositor != null) {
			output.store("Depositor", UUIDUtil.CODEC, depositor);
		}
		output.store("Pending", PENDING_CODEC, pending);
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return new SequencerMenu(containerId, inventory, this, data);
	}
}
