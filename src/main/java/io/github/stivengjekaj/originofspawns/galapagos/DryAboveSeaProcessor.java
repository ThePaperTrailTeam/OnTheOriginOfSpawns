package io.github.stivengjekaj.originofspawns.galapagos;

import com.mojang.serialization.MapCodec;

import org.jspecify.annotations.Nullable;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * Dries the template at the sea level and above it: water and water plants become air, and a waterlogged block
 * loses its water. The piece gives the sea level. A wreck in shallow water stands out of the
 * sea, and its dry part must not pour water.
 */
public record DryAboveSeaProcessor(int sea) implements StructureProcessor {
	public static final MapCodec<DryAboveSeaProcessor> CODEC = com.mojang.serialization.Codec.INT.fieldOf("sea_level")
			.xmap(DryAboveSeaProcessor::new, DryAboveSeaProcessor::sea);

	public static void register() {
		Registry.register(BuiltInRegistries.STRUCTURE_PROCESSOR, OriginOfSpawns.id("dry_above_sea"), CODEC);
	}

	@Override
	public StructureTemplate.@Nullable StructureBlockInfo processBlock(LevelReader level, BlockPos offset, BlockPos pivot,
			BlockPos target, StructureTemplate.StructureBlockInfo current, StructurePlaceSettings settings) {
		if (current == null || current.pos().getY() < sea || !current.state().getFluidState().is(
				net.minecraft.tags.FluidTags.WATER)) {
			return current;
		}
		// A waterlogged block stays, with no water. Water, and a plant that holds water, such as seagrass or kelp,
		// becomes air: a water plant in the air would leave its water behind.
		var waterlogged = net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;
		if (current.state().hasProperty(waterlogged)) {
			return new StructureTemplate.StructureBlockInfo(current.pos(), current.state().setValue(waterlogged, false),
					current.nbt());
		}
		return new StructureTemplate.StructureBlockInfo(current.pos(), Blocks.AIR.defaultBlockState(), current.nbt());
	}

	@Override
	public MapCodec<DryAboveSeaProcessor> codec() {
		return CODEC;
	}
}
