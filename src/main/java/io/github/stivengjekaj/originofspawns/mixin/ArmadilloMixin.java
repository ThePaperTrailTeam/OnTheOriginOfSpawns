package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets the armadillo genes change its scute time, its brush drops, the time it needs to roll up, and its run to a den
 * before it rolls up.
 */
@Mixin(Armadillo.class)
public abstract class ArmadilloMixin {
	@Shadow
	private long inStateTicks;

	@Inject(method = "pickNextScuteDropTime", at = @At("RETURN"), cancellable = true)
	private void originofspawns$shedRate(CallbackInfoReturnable<Integer> info) {
		info.setReturnValue(GeneBehaviors.shedTime((Armadillo) (Object) this, info.getReturnValueI()));
	}

	@Inject(method = "brushOffScute", at = @At("RETURN"))
	private void originofspawns$brushDrops(Entity entity, ItemStack tool, CallbackInfoReturnable<Boolean> info) {
		if (info.getReturnValueZ()) {
			GeneFarm.onBrushed((Armadillo) (Object) this);
		}
	}

	@Inject(method = "shouldSwitchToScaredState", at = @At("RETURN"), cancellable = true)
	private void originofspawns$rollDelay(CallbackInfoReturnable<Boolean> info) {
		if (info.getReturnValueZ() && inStateTicks <= Armadillo.ArmadilloState.ROLLING.animationDuration()
				+ GeneBehaviors.rollDelayTicks((Armadillo) (Object) this)) {
			info.setReturnValue(false);
		}
	}

	@Inject(method = "rollUp", at = @At("HEAD"), cancellable = true)
	private void originofspawns$denRun(org.spongepowered.asm.mixin.injection.callback.CallbackInfo info) {
		if (!GeneFarm.denRun((Armadillo) (Object) this)) {
			info.cancel();
		}
	}
}
