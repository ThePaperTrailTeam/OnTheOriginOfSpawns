package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.WorldGenes;

import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.dimension.end.EnderDragonFight;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Shows the genes of the dragon on its boss bar.
 */
@Mixin(EnderDragonFight.class)
public abstract class EnderDragonFightMixin {
	@Shadow
	private ServerBossEvent dragonEvent;

	@Inject(method = "updateDragon", at = @At("TAIL"))
	private void originofspawns$geneNames(EnderDragon dragon, CallbackInfo info) {
		if (dragon.tickCount % 20 == 0) {
			dragonEvent.setName(WorldGenes.barName(dragon, dragon.getDisplayName()));
		}
	}
}
