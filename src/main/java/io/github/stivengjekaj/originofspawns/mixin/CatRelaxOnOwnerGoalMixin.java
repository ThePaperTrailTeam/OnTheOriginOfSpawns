package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the wake genes of a cat act when its owner wakes up next to it, as the morning gift of vanilla.
 */
@Mixin(targets = "net.minecraft.world.entity.animal.feline.Cat$CatRelaxOnOwnerGoal")
public abstract class CatRelaxOnOwnerGoalMixin {
	@Shadow
	@Final
	private Cat cat;

	@Shadow
	private Player ownerPlayer;

	@Inject(method = "giveMorningGift", at = @At("HEAD"))
	private void originofspawns$wake(CallbackInfo info) {
		if (ownerPlayer != null) {
			GeneFarm.onOwnerWakes(cat, ownerPlayer);
		}
	}
}
