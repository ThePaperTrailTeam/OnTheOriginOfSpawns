package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.CatLieOnBlockGoal;
import net.minecraft.world.entity.ai.goal.CatSitOnBlockGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets the rest rate of a cat change the wait between two rests on a bed, a chest, or a furnace, and the crop raid of a
 * rabbit or a fox change the wait between two raids on carrot crops or berry bushes.
 */
@Mixin(MoveToBlockGoal.class)
public abstract class MoveToBlockGoalMixin {
	@Shadow
	@Final
	protected PathfinderMob mob;

	@ModifyExpressionValue(method = "canUse", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/ai/goal/MoveToBlockGoal;nextStartTick(Lnet/minecraft/world/entity/PathfinderMob;)I"))
	private int originofspawns$restRate(int ticks) {
		Object goal = this;
		if (goal instanceof CatLieOnBlockGoal || goal instanceof CatSitOnBlockGoal) {
			return GeneBehaviors.restDelay(mob, ticks);
		}
		if (mob instanceof net.minecraft.world.entity.animal.rabbit.Rabbit
				|| mob instanceof net.minecraft.world.entity.animal.fox.Fox) {
			// The raid on carrot crops of a rabbit and the walk to a berry bush of a fox are their only moves to a block.
			return GeneBehaviors.raidDelay(mob, ticks);
		}
		return ticks;
	}
}
