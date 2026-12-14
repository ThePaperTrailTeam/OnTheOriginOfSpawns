package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.world.entity.ai.goal.PanicGoal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Asks the panic goal if its mob panics now. A test uses it, because the goal can also fail to find a place to run to.
 */
@Mixin(PanicGoal.class)
public interface PanicGoalInvoker {
	@Invoker("shouldPanic")
	boolean originofspawns$shouldPanic();
}
