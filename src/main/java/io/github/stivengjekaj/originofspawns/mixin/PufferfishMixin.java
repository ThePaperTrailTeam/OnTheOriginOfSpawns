package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneWild;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The puff and sting genes of a pufferfish change how fast it puffs up, how long it stays puffed up, and its sting.
 */
@Mixin(Pufferfish.class)
public abstract class PufferfishMixin {
	@Shadow
	private int inflateCounter;

	@Shadow
	private int deflateTimer;

	@Inject(method = "tick", at = @At("HEAD"))
	private void originofspawns$puffRate(CallbackInfo info) {
		Pufferfish fish = (Pufferfish) (Object) this;
		if (fish.level().isClientSide()) {
			return;
		}
		if (inflateCounter > 0) {
			inflateCounter = GeneWild.puffCounter(fish, inflateCounter);
		} else if (deflateTimer > 0) {
			deflateTimer = GeneWild.deflateTimer(fish, deflateTimer);
		}
	}

	@WrapOperation(method = "touch", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Mob;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean originofspawns$stingMob(Mob target, MobEffectInstance poison, Entity source,
			Operation<Boolean> original) {
		return GeneWild.sting((Pufferfish) (Object) this, target, poison, effect -> original.call(target, effect, source));
	}

	@WrapOperation(method = "playerTouch", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/player/Player;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean originofspawns$stingPlayer(Player target, MobEffectInstance poison, Entity source,
			Operation<Boolean> original) {
		return GeneWild.sting((Pufferfish) (Object) this, target, poison, effect -> original.call(target, effect, source));
	}
}
