package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Lets the tests make a goat play its step sound.
 */
@Mixin(Goat.class)
public interface GoatAccessor {
	@Invoker("playStepSound")
	void originofspawns$playStepSound(BlockPos pos, BlockState state);
}
