package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.Social;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raids;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Counts the start of a raid for each villager of its village, one time for each raid.
 */
@Mixin(Raids.class)
public abstract class RaidsMixin {
	@Inject(method = "createOrExtendRaid", at = @At("RETURN"))
	private void originofspawns$countRaid(ServerPlayer player, BlockPos pos, CallbackInfoReturnable<Raid> info) {
		Social.onRaid(player.level(), info.getReturnValue());
	}
}
