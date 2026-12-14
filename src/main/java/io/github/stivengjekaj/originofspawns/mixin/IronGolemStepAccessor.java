package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Lets the tests make an iron golem play its step sound.
 */
@Mixin(IronGolem.class)
public interface IronGolemStepAccessor {
	@Invoker("playStepSound")
	void originofspawns$playStepSound(BlockPos pos, BlockState state);
}
