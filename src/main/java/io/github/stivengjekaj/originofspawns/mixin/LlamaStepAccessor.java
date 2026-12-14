package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Lets the tests make a llama play its step sound.
 */
@Mixin(Llama.class)
public interface LlamaStepAccessor {
	@Invoker("playStepSound")
	void originofspawns$playStepSound(BlockPos pos, BlockState state);
}
