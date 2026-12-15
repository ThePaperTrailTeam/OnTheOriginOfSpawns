package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.item.ItemEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the fetch genes act when a fox picks up an item.
 */
@Mixin(Fox.class)
public abstract class FoxMixin {
	@Inject(method = "pickUpItem", at = @At("TAIL"))
	private void originofspawns$fetch(ServerLevel level, ItemEntity entity, CallbackInfo info) {
		GeneFarm.onFoxPickUp((Fox) (Object) this);
	}
}
