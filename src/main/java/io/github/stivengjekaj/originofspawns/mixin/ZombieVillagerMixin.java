package io.github.stivengjekaj.originofspawns.mixin;

import java.util.UUID;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import io.github.stivengjekaj.originofspawns.evolution.GeneVillager;
import io.github.stivengjekaj.originofspawns.evolution.Social;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Counts the cure of a zombie villager for social selection, and gives the cure rewards of its genes.
 */
@Mixin(ZombieVillager.class)
public abstract class ZombieVillagerMixin {
	@Shadow
	private @Nullable UUID conversionStarter;

	@Inject(method = "finishConversion", at = @At("HEAD"))
	private void originofspawns$countCure(ServerLevel level, CallbackInfo info) {
		Social.onCure((ZombieVillager) (Object) this);
		GeneVillager.onCured((ZombieVillager) (Object) this, level, conversionStarter);
	}

	/**
	 * The cure aid genes of the mobs near a zombie villager make its cure faster.
	 */
	@ModifyReturnValue(method = "getConversionProgress", at = @At("RETURN"))
	private int originofspawns$cureAid(int progress) {
		return GeneVillager.cureProgress((ZombieVillager) (Object) this, progress);
	}
}
