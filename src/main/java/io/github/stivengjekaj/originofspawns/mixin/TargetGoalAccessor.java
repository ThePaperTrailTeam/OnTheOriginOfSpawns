package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TargetGoal.class)
public interface TargetGoalAccessor {
	@Accessor("mob")
	Mob originofspawns$mob();

	@Accessor("unseenMemoryTicks")
	int originofspawns$unseenMemoryTicks();
}
