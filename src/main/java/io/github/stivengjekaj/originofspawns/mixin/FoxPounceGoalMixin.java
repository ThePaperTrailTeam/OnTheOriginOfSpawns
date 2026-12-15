package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.world.entity.animal.fox.Fox;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Lets a fox that pounces from farther jump farther.
 */
@Mixin(Fox.FoxPounceGoal.class)
public abstract class FoxPounceGoalMixin {
	@Shadow
	@Final
	Fox this$0;

	@ModifyConstant(method = "start", constant = @Constant(doubleValue = 0.8))
	private double originofspawns$pounceSpeed(double speed) {
		return speed * GeneBehaviors.pounceDistance(this$0) / GeneBehaviors.VANILLA_POUNCE;
	}
}
