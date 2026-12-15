package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import io.github.stivengjekaj.originofspawns.evolution.GeneBoss;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.warden.SonicBoom;
import net.minecraft.world.entity.monster.warden.Warden;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * The sonic boom genes of a warden change the damage, the cooldown, and the width of its sonic boom.
 */
@Mixin(SonicBoom.class)
public abstract class SonicBoomMixin {
	@WrapOperation(method = "lambda$tick$2", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
	private static boolean originofspawns$boom(LivingEntity target, ServerLevel level, DamageSource source, float damage,
			Operation<Boolean> original, @Local(argsOnly = true) Warden body) {
		float boom = GeneBoss.boomDamage(body, damage);
		GeneBoss.wideBoom(body, level, body.position().add(body.getAttachments().get(EntityAttachment.WARDEN_CHEST, 0,
				body.getYRot())), target, boom);
		return original.call(target, level, source, boom);
	}

	@ModifyArg(method = "stop(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/monster/warden/Warden;J)V",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/entity/ai/behavior/warden/SonicBoom;setCooldown(Lnet/minecraft/world/entity/LivingEntity;I)V"),
			index = 1)
	private int originofspawns$cooldown(int vanilla, @Local(argsOnly = true) Warden body) {
		return GeneBoss.boomCooldown(body, vanilla);
	}
}
