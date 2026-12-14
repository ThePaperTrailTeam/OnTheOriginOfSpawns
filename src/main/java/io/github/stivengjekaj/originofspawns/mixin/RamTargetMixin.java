package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneCubes;
import io.github.stivengjekaj.originofspawns.evolution.GeneGoats;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.RamTarget;
import net.minecraft.world.entity.animal.goat.Goat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the genes of a goat act on its ram.
 */
@Mixin(RamTarget.class)
public abstract class RamTargetMixin {
	/**
	 * After a ram, a goat with genes forgets the target of the ram, as a vanilla goat does.
	 */
	@Inject(method = "finishRam", at = @At("TAIL"))
	private void originofspawns$forgetTarget(ServerLevel level, Goat body, CallbackInfo info) {
		if (body.hasAttached(ModAttachments.GENES)) {
			body.setTarget(null);
		}
	}

	/**
	 * The hit genes of a goat act on its ram, as on the melee hit of another mob. A shield break gene stops the shield
	 * that the target holds up, also when the shield stops the ram.
	 */
	@WrapOperation(method = "tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/animal/goat/Goat;J)V",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/entity/LivingEntity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
	private boolean originofspawns$ramHit(LivingEntity target, ServerLevel level, DamageSource source, float damage,
			Operation<Boolean> original, @Local(argsOnly = true) Goat body) {
		net.minecraft.world.item.ItemStack shield = target.getItemBlockingWith();
		boolean hurt = original.call(target, level, source, damage);
		if (body.hasAttached(ModAttachments.GENES)) {
			GeneCubes.shieldBreak(body, level, target, shield);
			if (hurt) {
				GeneCombat.onMeleeHit(body, target);
			}
		}
		return hurt;
	}

	/**
	 * The charge push genes push the target of the ram farther, and a charge lift gene throws it up.
	 */
	@WrapOperation(method = "tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/animal/goat/Goat;J)V",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDDLnet/minecraft/world/damagesource/DamageSource;F)V"))
	private void originofspawns$ramPush(LivingEntity target, double power, double x, double z, DamageSource source,
			float damage, Operation<Void> original, @Local(argsOnly = true) Goat body) {
		original.call(target, power * GeneGoats.pushMultiplier(body), x, z, source, damage);
		GeneGoats.lift(body, target);
	}

	/**
	 * The charge rate genes make the time until the next ram shorter.
	 */
	@ModifyArg(method = "finishRam", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/ai/Brain;setMemory(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;Ljava/lang/Object;)V"),
			index = 1)
	private Object originofspawns$ramRate(Object ticks, @Local(argsOnly = true) Goat body) {
		return ticks instanceof Integer time ? GeneGoats.cooldown(body, time) : ticks;
	}
}
