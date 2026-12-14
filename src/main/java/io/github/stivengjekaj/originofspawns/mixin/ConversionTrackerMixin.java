package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;

import net.minecraft.world.entity.ConversionTracker;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.skeleton.Skeleton;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Stops a skeleton with the gene effect freeze_immune from its conversion to a stray in powder snow. The only
 * conversion of a skeleton is the freeze conversion.
 */
@Mixin(ConversionTracker.class)
public abstract class ConversionTrackerMixin {
	@Shadow
	@Final
	private Mob mob;

	@Inject(method = "startConversion", at = @At("HEAD"), cancellable = true)
	private void originofspawns$freezeImmune(int ticks, CallbackInfo info) {
		if (mob instanceof Skeleton && GeneEffects.of(mob).anyMatch(GeneEffect.FreezeImmune.class::isInstance)) {
			info.cancel();
		}
	}
}
