package io.github.stivengjekaj.originofspawns.mixin;

import java.util.Collection;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.player.PlayerPerks;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
	/**
	 * The jump hunger effects multiply the hunger of each jump.
	 */
	@ModifyArg(method = "jumpFromGround", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerPlayer;causeFoodExhaustion(F)V"))
	private float originofspawns$jumpHunger(float amount) {
		return (float) (amount * PlayerPerks.product((ServerPlayer) (Object) this, GeneEffect.JumpHunger.class,
				effect -> ((GeneEffect.JumpHunger) effect).multiplier()));
	}

	@Inject(method = "onEffectsRemoved", at = @At("TAIL"))
	private void originofspawns$immuneMemory(Collection<MobEffectInstance> effects, CallbackInfo info) {
		PlayerPerks.onEffectsRemoved((ServerPlayer) (Object) this, effects);
	}
}
