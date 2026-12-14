package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Lets the mod read the time of the hurt that started the goal.
 */
@Mixin(HurtByTargetGoal.class)
public interface HurtByTargetGoalAccessor {
	@Accessor("timestamp")
	int originofspawns$timestamp();
}
