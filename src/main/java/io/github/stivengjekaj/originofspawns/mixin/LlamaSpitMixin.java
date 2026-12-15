package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneTrader;

import net.minecraft.world.entity.projectile.LlamaSpit;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * The llama guard gene of a trader makes the spit of its llamas do more damage.
 */
@Mixin(LlamaSpit.class)
public abstract class LlamaSpitMixin {
	@ModifyArg(method = "onHitEntity", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Entity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
			index = 2)
	private float originofspawns$spitBonus(float damage) {
		return damage + GeneTrader.spitBonus(((LlamaSpit) (Object) this).getOwner());
	}
}
