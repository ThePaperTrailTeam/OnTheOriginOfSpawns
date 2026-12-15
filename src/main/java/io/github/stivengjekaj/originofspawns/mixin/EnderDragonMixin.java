package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneBoss;

import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * The ender dragon genes change the crystal heal, the wing sweep, the damage on the parts, the sitting limit, the
 * damage of the charge, and the flying speed.
 */
@Mixin(EnderDragon.class)
public abstract class EnderDragonMixin {
	@Shadow
	@Final
	public EnderDragonPart head;

	private static final String HURT_PART =
			"hurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/boss/enderdragon/EnderDragonPart;Lnet/minecraft/world/damagesource/DamageSource;F)Z";

	@ModifyConstant(method = "checkCrystals", constant = @Constant(floatValue = 1.0F))
	private float originofspawns$crystalHeal(float vanilla) {
		return GeneBoss.crystalHeal((EnderDragon) (Object) this, vanilla);
	}

	@ModifyArg(method = "knockBack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;push(DDD)V"),
			index = 0)
	private double originofspawns$sweepX(double vanilla) {
		return vanilla * GeneBoss.wingKnockback((EnderDragon) (Object) this);
	}

	@ModifyArg(method = "knockBack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;push(DDD)V"),
			index = 1)
	private double originofspawns$sweepLift(double vanilla) {
		return vanilla * GeneBoss.wingLift((EnderDragon) (Object) this);
	}

	@ModifyArg(method = "knockBack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;push(DDD)V"),
			index = 2)
	private double originofspawns$sweepZ(double vanilla) {
		return vanilla * GeneBoss.wingKnockback((EnderDragon) (Object) this);
	}

	@ModifyConstant(method = HURT_PART, constant = @Constant(floatValue = 4.0F))
	private float originofspawns$partDivisor(float vanilla) {
		return GeneBoss.partDivisor((EnderDragon) (Object) this, vanilla);
	}

	@ModifyConstant(method = HURT_PART, constant = @Constant(floatValue = 0.25F))
	private float originofspawns$sitDamageLimit(float vanilla) {
		return GeneBoss.sitDamageLimit((EnderDragon) (Object) this, vanilla);
	}

	@ModifyVariable(method = HURT_PART, at = @At("HEAD"), argsOnly = true)
	private float originofspawns$headDamage(float damage, @Local(argsOnly = true) EnderDragonPart part) {
		return part == head ? GeneBoss.headDamage((EnderDragon) (Object) this, damage) : damage;
	}

	@ModifyConstant(method = "hurt(Lnet/minecraft/server/level/ServerLevel;Ljava/util/List;)V",
			constant = @Constant(floatValue = 10.0F))
	private float originofspawns$chargeDamage(float vanilla) {
		return GeneBoss.chargeDamage((EnderDragon) (Object) this, vanilla);
	}

	@ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/boss/enderdragon/phases/DragonPhaseInstance;getFlySpeed()F"))
	private float originofspawns$flySpeed(float vanilla) {
		return (float) (vanilla * GeneBehaviors.flyingSpeedMultiplier((EnderDragon) (Object) this));
	}
}
