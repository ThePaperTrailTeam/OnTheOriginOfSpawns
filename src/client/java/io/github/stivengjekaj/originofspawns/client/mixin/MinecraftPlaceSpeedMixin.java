package io.github.stivengjekaj.originofspawns.client.mixin;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;

import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Lets a player with a place speed effect place blocks faster while it holds the use key. The client waits 4 ticks
 * between two uses in vanilla.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftPlaceSpeedMixin {
	@ModifyConstant(method = "startUseItem", constant = @Constant(intValue = 4))
	private int originofspawns$placeSpeed(int delay) {
		var player = ((Minecraft) (Object) this).player;
		if (player == null) {
			return delay;
		}
		double speed = GeneEffects.of(player).filter(GeneEffect.PlaceSpeed.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.PlaceSpeed) effect).multiplier()).max().orElse(1.0);
		return Math.max(1, (int) Math.round(delay / speed));
	}
}
