package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnifferEggBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps the parents of a sniffer egg item when a player places it as a block.
 */
@Mixin(Block.class)
public abstract class BlockSetPlacedByMixin {
	@Inject(method = "setPlacedBy", at = @At("HEAD"))
	private void originofspawns$eggParents(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack,
			CallbackInfo info) {
		if ((Object) this instanceof SnifferEggBlock && level instanceof ServerLevel server) {
			GeneFarm.onEggPlaced(server, pos, stack);
		}
	}
}
