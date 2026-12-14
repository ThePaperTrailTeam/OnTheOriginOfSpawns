package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneAnger;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.evolution.NeutralMobs;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.equine.Llama;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HurtByTargetGoal.class)
public abstract class HurtByTargetGoalMixin {
	@Shadow
	private boolean alertSameType;

	@Shadow
	protected abstract void alertOthers();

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

	/**
	 * The vanilla llama calls no other llama when something hurts it. A llama with an anger range gene calls the llamas
	 * in its follow range, times the gene, as the other mobs do.
	 */
	@Inject(method = "start", at = @At("TAIL"))
	private void originofspawns$llamaCall(CallbackInfo info) {
		Mob mob = ((TargetGoalAccessor) this).originofspawns$mob();
		if (!alertSameType && mob instanceof Llama && GeneEffects.of(mob).anyMatch(GeneEffect.AngerRange.class::isInstance)) {
			alertOthers();
		}
	}

	/**
	 * A neutral mob that fights the player calls only the mobs that answer its call: a wild mob calls the wild mobs,
	 * and a tame mob calls the mobs of the same owner.
	 */
	@WrapOperation(method = "alertOthers", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/ai/goal/target/HurtByTargetGoal;alertOther(Lnet/minecraft/world/entity/Mob;Lnet/minecraft/world/entity/LivingEntity;)V"))
	private void originofspawns$answersCall(HurtByTargetGoal goal, Mob other, LivingEntity attacker, Operation<Void> original) {
		Mob mob = ((TargetGoalAccessor) this).originofspawns$mob();
		if (!NeutralMobs.isNeutralFighter(mob) || NeutralMobs.answersCall(mob, other)) {
			original.call(goal, other, attacker);
		}
	}
}
