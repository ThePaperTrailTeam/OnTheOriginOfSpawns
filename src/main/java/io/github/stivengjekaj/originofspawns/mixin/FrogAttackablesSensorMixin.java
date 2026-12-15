package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.FrogAttackablesSensor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets the prey genes of a frog add mobs to the mobs that it sees as food, and leave a prey while a preferred prey is
 * near.
 */
@Mixin(FrogAttackablesSensor.class)
public abstract class FrogAttackablesSensorMixin {
	@WrapOperation(method = "isMatchingEntity", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/frog/Frog;canEat(Lnet/minecraft/world/entity/LivingEntity;)Z"))
	private boolean originofspawns$prey(LivingEntity target, Operation<Boolean> original, ServerLevel level,
			LivingEntity body, LivingEntity mob) {
		return (original.call(target) || GeneBehaviors.extraPrey(body, target)) && !GeneBehaviors.avoidsPrey(body, target);
	}
}
