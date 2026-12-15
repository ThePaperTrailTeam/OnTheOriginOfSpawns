package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneBoss;

import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * The skulls genes of the owner change the damage, the Wither effect, and the explosion of a wither skull.
 */
@Mixin(WitherSkull.class)
public abstract class WitherSkullMixin {
	@ModifyConstant(method = "onHitEntity", constant = @Constant(floatValue = 8.0F))
	private float originofspawns$damage(float vanilla) {
		return GeneBoss.skullDamage(((Projectile) (Object) this).getOwner(), vanilla);
	}

	@ModifyArg(method = "onHitEntity", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/effect/MobEffectInstance;<init>(Lnet/minecraft/core/Holder;II)V"), index = 1)
	private int originofspawns$witherTicks(int vanilla) {
		return GeneBoss.skullWitherTicks(((Projectile) (Object) this).getOwner(), vanilla);
	}

	@ModifyArg(method = "onHitEntity", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/effect/MobEffectInstance;<init>(Lnet/minecraft/core/Holder;II)V"), index = 2)
	private int originofspawns$witherAmplifier(int vanilla) {
		return GeneBoss.skullWitherAmplifier(((Projectile) (Object) this).getOwner(), vanilla);
	}

	@ModifyConstant(method = "onHit", constant = @Constant(floatValue = 1.0F))
	private float originofspawns$blast(float vanilla) {
		return GeneBoss.skullBlast(((Projectile) (Object) this).getOwner(), vanilla);
	}
}
