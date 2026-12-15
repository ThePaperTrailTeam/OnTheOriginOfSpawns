package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets the dig block genes of a sniffer add blocks that it digs in.
 */
@Mixin(Sniffer.class)
public abstract class SnifferDigMixin {
	@WrapOperation(method = "canDig(Lnet/minecraft/core/BlockPos;)Z", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z"))
	private boolean originofspawns$digBlocks(BlockState state, TagKey<Block> tag, Operation<Boolean> original, BlockPos pos) {
		return original.call(state, tag) || GeneBehaviors.digsIn((Sniffer) (Object) this, state);
	}
}
