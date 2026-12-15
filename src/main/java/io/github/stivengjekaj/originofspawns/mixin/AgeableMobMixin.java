package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.world.entity.AgeableMob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Lets the calf growth of a baby change the growth that food gives it.
 */
@Mixin(AgeableMob.class)
public abstract class AgeableMobMixin {
	@ModifyVariable(method = "ageUp(IZ)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private int originofspawns$foodGrowth(int seconds, int amount, boolean forced) {
		AgeableMob self = (AgeableMob) (Object) this;
		return forced && !self.level().isClientSide() ? GeneFarm.foodGrowth(self, seconds) : seconds;
	}

	@org.spongepowered.asm.mixin.injection.Inject(method = "ageBoundaryReached", at = @At("HEAD"))
	private void originofspawns$growDrops(org.spongepowered.asm.mixin.injection.callback.CallbackInfo info) {
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.onGrownUp((AgeableMob) (Object) this);
	}
}
