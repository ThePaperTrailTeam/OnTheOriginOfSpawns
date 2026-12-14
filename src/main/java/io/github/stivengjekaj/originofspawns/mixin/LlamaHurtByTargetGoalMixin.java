package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import io.github.stivengjekaj.originofspawns.evolution.GeneAnger;

import net.minecraft.world.entity.Mob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets the anger time genes change the anger of a llama. The vanilla llama spits one time at the mob that hurt it,
 * and then it forgets the mob. Its anger is that one spit. The anger time genes multiply the number of spits.
 */
@Mixin(targets = "net.minecraft.world.entity.animal.equine.Llama$LlamaHurtByTargetGoal")
public abstract class LlamaHurtByTargetGoalMixin {
	@Unique
	private int originofspawns$spits;

	@Unique
	private int originofspawns$hurtTime = Integer.MIN_VALUE;

	@ModifyExpressionValue(method = "canContinueToUse", at = @At(value = "FIELD",
			target = "Lnet/minecraft/world/entity/animal/equine/Llama;didSpit:Z"))
	private boolean originofspawns$angerTime(boolean didSpit) {
		if (!didSpit) {
			return false;
		}
		Mob mob = ((TargetGoalAccessor) this).originofspawns$mob();
		int hurtTime = ((HurtByTargetGoalAccessor) this).originofspawns$timestamp();
		if (hurtTime != originofspawns$hurtTime) {
			originofspawns$hurtTime = hurtTime;
			originofspawns$spits = 0;
		}
		originofspawns$spits++;
		if (originofspawns$spits < Math.round(GeneAnger.timeMultiplier(mob))) {
			// The llama spits again: it forgets this spit and keeps its target.
			((LlamaAccessor) mob).originofspawns$setDidSpit(false);
			return false;
		}
		originofspawns$spits = 0;
		return true;
	}
}
