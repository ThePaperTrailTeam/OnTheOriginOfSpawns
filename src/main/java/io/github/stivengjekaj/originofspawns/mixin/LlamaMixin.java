package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.sugar.Local;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.projectile.LlamaSpit;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the genes of a llama change its spit.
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
}
