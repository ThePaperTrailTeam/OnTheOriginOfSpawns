package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.world.entity.animal.fox.Fox;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Lets the pounce genes of a fox change the distance at which it stops to crouch before a pounce.
 */
@Mixin(targets = "net.minecraft.world.entity.animal.fox.Fox$StalkPreyGoal")
public abstract class FoxStalkPreyGoalMixin {
	@Shadow
	@Final
	Fox this$0;

	@ModifyConstant(method = {"canUse", "tick"}, constant = @Constant(doubleValue = 36.0))
	private double originofspawns$pounceRange(double distanceSqr) {
		double distance = GeneBehaviors.pounceDistance(this$0);
		return distance * distance;
	}
}
