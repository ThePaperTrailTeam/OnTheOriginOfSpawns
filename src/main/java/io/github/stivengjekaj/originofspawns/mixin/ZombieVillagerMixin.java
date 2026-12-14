package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.Social;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Counts the cure of a zombie villager for social selection.
 */
@Mixin(ZombieVillager.class)
public abstract class ZombieVillagerMixin {
	@Inject(method = "finishConversion", at = @At("HEAD"))
	private void originofspawns$countCure(ServerLevel level, CallbackInfo info) {
		Social.onCure((ZombieVillager) (Object) this);
	}
}
