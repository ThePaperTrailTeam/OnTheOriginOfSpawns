package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {
	/**
	 * The game decides a critical hit before the damage. This marks the target, so that its death can know it.
	 */
	@Inject(method = "canCriticalAttack", at = @At("RETURN"))
	private void originofspawns$recordCritical(Entity target, CallbackInfoReturnable<Boolean> info) {
		if (info.getReturnValueZ()) {
			Evolution.markCritical(target);
		}
	}

	/**
	 * A raised shield counts for the shield pressure, also when it blocks no hit.
	 */
	@Inject(method = "tick", at = @At("TAIL"))
	private void originofspawns$recordRaisedShield(CallbackInfo info) {
		Player player = (Player) (Object) this;
		if (!player.level().isClientSide() && player.isBlocking()) {
			player.setAttached(ModAttachments.SHIELD_BLOCK, player.level().getGameTime());
		}
	}

	/**
	 * The hunger rate effects of the player multiply its exhaustion.
	 */
	@ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
	private float originofspawns$hungerRate(float amount) {
		double rate = io.github.stivengjekaj.originofspawns.evolution.GeneEffects.of((Player) (Object) this)
				.filter(io.github.stivengjekaj.originofspawns.definition.GeneEffect.HungerRate.class::isInstance)
				.mapToDouble(effect -> ((io.github.stivengjekaj.originofspawns.definition.GeneEffect.HungerRate) effect).multiplier())
				.reduce(1.0, (a, b) -> a * b);
		return (float) (amount * rate);
	}
}
