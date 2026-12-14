package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets the wool genes of a sheep change when and how its wool grows back.
 */
@Mixin(Sheep.class)
public abstract class SheepMixin {
	@Inject(method = "ate", at = @At("HEAD"), cancellable = true)
	private void originofspawns$regrow(CallbackInfo info) {
		Sheep sheep = (Sheep) (Object) this;
		if (!sheep.level().isClientSide() && GeneFarm.beforeRegrow(sheep)) {
			info.cancel();
		}
	}

	@Inject(method = "mobInteract", at = @At("HEAD"))
	private void originofspawns$feedRegrow(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> info) {
		Sheep sheep = (Sheep) (Object) this;
		if (!sheep.level().isClientSide() && sheep.isFood(player.getItemInHand(hand))) {
			GeneFarm.onFed(sheep);
		}
	}
}
