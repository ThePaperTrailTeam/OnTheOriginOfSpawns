package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneAnger;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A polar bear cub that something hurts calls the adults near it. An adult with an anger range gene, such as the
 * Cubkeepers, hears the call from farther.
 */
@Mixin(targets = "net.minecraft.world.entity.animal.polarbear.PolarBear$PolarBearHurtByTargetGoal")
public abstract class PolarBearHurtByTargetGoalMixin {
	@Inject(method = "start", at = @At("TAIL"))
	private void originofspawns$callKeepers(CallbackInfo info) {
		Mob cub = ((TargetGoalAccessor) this).originofspawns$mob();
		if (cub.isBaby() && cub.getLastHurtByMob() != null) {
			GeneAnger.alertKeepers(cub, cub.getLastHurtByMob(), cub.getAttributeValue(Attributes.FOLLOW_RANGE));
		}
	}
}
