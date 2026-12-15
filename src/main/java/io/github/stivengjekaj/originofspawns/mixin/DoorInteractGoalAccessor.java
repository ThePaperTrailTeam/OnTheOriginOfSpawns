package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.DoorInteractGoal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Gives access to the mob and the door of a door goal.
 */
@Mixin(DoorInteractGoal.class)
public interface DoorInteractGoalAccessor {
	@Accessor("mob")
	Mob originofspawns$mob();

	@Accessor("doorPos")
	BlockPos originofspawns$doorPos();
}
