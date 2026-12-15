package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractHorse.class)
public abstract class AbstractHorseMixin {
	/**
	 * The server learns that the player that rides the horse starts a jump. The client moves the horse.
	 */
	@Inject(method = "handleStartJump", at = @At("TAIL"))
	private void originofspawns$playerJump(CallbackInfo info) {
		AbstractHorse self = (AbstractHorse) (Object) this;
		if (self.level() instanceof ServerLevel level && self.hasAttached(ModAttachments.GENES)) {
			GeneBehaviors.onJump(self, level);
		}
	}

	/**
	 * The rear genes change the chance that a horse rears when something hurts it.
	 */
	@WrapOperation(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
	private int originofspawns$rearChance(RandomSource random, int bound, Operation<Integer> original) {
		AbstractHorse horse = (AbstractHorse) (Object) this;
		double multiplier = GeneEffects.of(horse).filter(GeneEffect.RearChance.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.RearChance) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
		if (multiplier == 1.0) {
			return original.call(random, bound);
		}
		return random.nextDouble() < multiplier / bound ? 0 : 1;
	}

	/**
	 * The rider fall genes change the fall damage of the riders when the horse lands.
	 */
	@WrapOperation(method = "causeFallDamage", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/equine/AbstractHorse;propagateFallToPassengers(DFLnet/minecraft/world/damagesource/DamageSource;)V"))
	private void originofspawns$riderFall(AbstractHorse horse, double distance, float multiplier, DamageSource source,
			Operation<Void> original) {
		double rider = GeneEffects.of(horse).filter(GeneEffect.RiderFall.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.RiderFall) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
		original.call(horse, distance, (float) (multiplier * rider), source);
	}

	/**
	 * A mount with a mount lock does not take a new rider for a time after something hurts it.
	 */
	@Inject(method = "doPlayerRide", at = @At("HEAD"), cancellable = true)
	private void originofspawns$mountLock(net.minecraft.world.entity.player.Player player, CallbackInfo info) {
		AbstractHorse horse = (AbstractHorse) (Object) this;
		if (!horse.level().isClientSide() && io.github.stivengjekaj.originofspawns.evolution.GeneFarm.mountLocked(horse)) {
			info.cancel();
		}
	}
}
