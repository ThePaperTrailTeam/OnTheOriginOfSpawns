package io.github.stivengjekaj.originofspawns.museum;

import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The block entity of a placed specimen jar. It keeps the contents of the jar, and gives them back to the item when
 * the jar breaks.
 */
public class SpecimenJarBlockEntity extends BlockEntity {
	private SpecimenData data = SpecimenData.EMPTY;

	public SpecimenJarBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlocks.SPECIMEN_JAR_ENTITY, pos, state);
	}

	public SpecimenData data() {
		return data;
	}

	public void setData(SpecimenData data) {
		this.data = data;
		setChanged();
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		data = input.read("Specimen", SpecimenData.CODEC).orElse(SpecimenData.EMPTY);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.store("Specimen", SpecimenData.CODEC, data);
	}

	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		data = components.getOrDefault(ModComponents.SPECIMEN, SpecimenData.EMPTY);
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		if (data.contents() != SpecimenData.Contents.EMPTY) {
			components.set(ModComponents.SPECIMEN, data);
			components.set(DataComponents.MAX_STACK_SIZE, 1);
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
