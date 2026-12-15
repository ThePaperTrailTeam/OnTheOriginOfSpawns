package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.fossil.OldFossilBeds;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.FossilFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Puts a bed of suspicious gravel round each vanilla fossil, after the bones go in.
 */
@Mixin(FossilFeature.class)
public abstract class FossilFeatureMixin {
	@Redirect(method = "place", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;placeInWorld(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings;Lnet/minecraft/util/RandomSource;I)Z"))
	private boolean originofspawns$oldBed(StructureTemplate template, ServerLevelAccessor level, BlockPos pos, BlockPos pivot,
			StructurePlaceSettings settings, RandomSource random, int flags) {
		boolean placed = template.placeInWorld(level, pos, pivot, settings, random, flags);
		if (placed && level instanceof WorldGenLevel world && settings.getBoundingBox() != null) {
			BoundingBox bones = template.getBoundingBox(settings, pos);
			OldFossilBeds.around(world, bones, settings.getBoundingBox(), random);
		}
		return placed;
	}
}
