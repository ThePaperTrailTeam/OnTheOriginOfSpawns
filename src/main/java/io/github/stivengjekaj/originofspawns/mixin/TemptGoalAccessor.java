package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Reads the player that a tempt goal follows.
 */
@Mixin(TemptGoal.class)
public interface TemptGoalAccessor {
	@Accessor("player")
	Player originofspawns$player();
}
