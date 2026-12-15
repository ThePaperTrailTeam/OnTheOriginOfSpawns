package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.sugar.Local;

import io.github.stivengjekaj.originofspawns.evolution.GeneBoss;

import net.minecraft.world.entity.ai.behavior.warden.Sniffing;
import net.minecraft.world.entity.monster.warden.Warden;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * The sniff genes of a warden change the range in which its sniff angers it at a target.
 */
@Mixin(Sniffing.class)
public abstract class SniffingMixin {
	@ModifyArg(method = "lambda$stop$0", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/monster/warden/Warden;closerThan(Lnet/minecraft/world/entity/Entity;DD)Z"),
			index = 1)
	private static double originofspawns$sniffRange(double vanilla, @Local(argsOnly = true) Warden body) {
		return GeneBoss.sniffRange(body, vanilla);
	}
}
