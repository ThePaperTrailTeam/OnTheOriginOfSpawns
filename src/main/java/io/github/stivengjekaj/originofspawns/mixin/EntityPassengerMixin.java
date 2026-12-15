package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.world.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the dismount genes of a mount act when a player gets off it.
 */
@Mixin(Entity.class)
public abstract class EntityPassengerMixin {
	@Inject(method = "removePassenger", at = @At("HEAD"))
	private void originofspawns$dismount(Entity passenger, CallbackInfo info) {
		GeneFarm.onDismount((Entity) (Object) this, passenger);
	}
}
