package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.world.entity.animal.fox.Fox;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets a fox with the sleep longer effect sleep for its extra hours after dusk.
 */
@Mixin(targets = "net.minecraft.world.entity.animal.fox.Fox$SleepGoal")
public abstract class FoxSleepGoalMixin {
	@Shadow
	@Final
	Fox this$0;

	@ModifyExpressionValue(method = "canSleep", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;isBrightOutside()Z"))
	private boolean originofspawns$sleepLonger(boolean bright) {
		return bright || GeneFarm.sleepsLonger(this$0);
	}
}
