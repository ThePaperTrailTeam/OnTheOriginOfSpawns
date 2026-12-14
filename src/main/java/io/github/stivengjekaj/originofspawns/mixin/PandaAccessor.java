package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Lets the tests make a panda play its step sound.
 */
@Mixin(Panda.class)
public interface PandaAccessor {
	@Invoker("playStepSound")
	void originofspawns$playStepSound(BlockPos pos, BlockState state);
}
