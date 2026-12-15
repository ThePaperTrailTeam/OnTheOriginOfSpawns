package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import io.github.stivengjekaj.originofspawns.evolution.GeneVillager;

import net.minecraft.world.entity.ai.goal.BreakDoorGoal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The door bar genes of the villagers near a door make a raider need longer to break it.
 */
@Mixin(BreakDoorGoal.class)
public abstract class BreakDoorGoalMixin {
	@ModifyReturnValue(method = "getDoorBreakTime", at = @At("RETURN"))
	private int originofspawns$doorBar(int ticks) {
		DoorInteractGoalAccessor goal = (DoorInteractGoalAccessor) this;
		return GeneVillager.doorBreakTime(goal.originofspawns$mob(), goal.originofspawns$doorPos(), ticks);
	}
}
