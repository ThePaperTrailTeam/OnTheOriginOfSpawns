package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneAnger;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(HurtByTargetGoal.class)
public abstract class HurtByTargetGoalMixin {
	/**
	 * The anger range genes make the call for help of a hurt mob reach farther.
	 */
	@ModifyVariable(method = "alertOthers", at = @At(value = "STORE", ordinal = 0), ordinal = 0)
	private double originofspawns$angerRange(double within) {
		return within * GeneAnger.rangeMultiplier(((TargetGoalAccessor) this).originofspawns$mob());
	}

	/**
	 * A mob that is not a neutral mob, such as the dolphin, has no anger timer. Its anger is the time that it keeps
	 * the target out of sight: 15 seconds. The anger time genes multiply this time. A neutral mob keeps the vanilla
	 * time, because its genes change its anger timer.
	 */
	@ModifyConstant(method = "start", constant = @Constant(intValue = 300))
	private int originofspawns$angerTime(int ticks) {
		Mob mob = ((TargetGoalAccessor) this).originofspawns$mob();
		if (mob instanceof NeutralMob) {
			return ticks;
		}
		return (int) Math.round(ticks * GeneAnger.timeMultiplier(mob));
	}
}
