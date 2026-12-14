package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.sugar.Local;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.projectile.LlamaSpit;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the genes of a llama change its spit and its steps.
 */
@Mixin(Llama.class)
public abstract class LlamaMixin {
	/**
	 * A llama with a fan shot gene also spits more gobs in a fan, one time in each cooldown. Each extra gob is the
	 * first one, turned to the side.
	 */
	@Inject(method = "spit", at = @At("TAIL"))
	private void originofspawns$spitFan(LivingEntity target, CallbackInfo info, @Local LlamaSpit spit) {
		Llama llama = (Llama) (Object) this;
		if (!(llama.level() instanceof ServerLevel level)) {
			return;
		}
		for (float turn : GeneBehaviors.fanShotTurns(llama, level)) {
			LlamaSpit extra = new LlamaSpit(level, llama);
			extra.setDeltaMovement(spit.getDeltaMovement().yRot(turn));
			level.addFreshEntity(extra);
		}
	}

	/**
	 * Lets a loud llama make louder steps. The llama has its own steps, so the rule of the other sounds does not reach
	 * them.
	 */
	@ModifyConstant(method = "playStepSound", constant = @Constant(floatValue = 0.15F))
	private float originofspawns$stepVolume(float volume) {
		return volume * GeneBehaviors.volumeMultiplier((Llama) (Object) this);
	}
}
