package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.frog.ShootTongue;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Lets the tongue genes of a frog change the reach of its tongue and the mobs that it eats.
 */
@Mixin(ShootTongue.class)
public abstract class ShootTongueMixin {
	@ModifyConstant(method = "tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/animal/frog/Frog;J)V",
			constant = @Constant(floatValue = 1.75F))
	private float originofspawns$tongueReach(float reach, ServerLevel level, Frog body, long timestamp) {
		return GeneBehaviors.tongueReach(body, reach);
	}

	@WrapOperation(method = "checkExtraStartConditions(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/animal/frog/Frog;)Z",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/frog/Frog;canEat(Lnet/minecraft/world/entity/LivingEntity;)Z"))
	private boolean originofspawns$extraPrey(LivingEntity target, Operation<Boolean> original, ServerLevel level, Frog body) {
		return original.call(target) || GeneBehaviors.extraPrey(body, target);
	}
}
