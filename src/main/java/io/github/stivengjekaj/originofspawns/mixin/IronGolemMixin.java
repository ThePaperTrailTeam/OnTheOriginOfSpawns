package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneCubes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets the genes of an iron golem change its hit. The golem has its own hit, so the hit rules of the other mobs do
 * not reach it.
 */
@Mixin(IronGolem.class)
public abstract class IronGolemMixin {
	/**
	 * A golem that lies down after a fall apart gene does not hit.
	 */
	@Inject(method = "doHurtTarget", at = @At("HEAD"), cancellable = true)
	private void originofspawns$noHitWhileDown(ServerLevel level, Entity target, CallbackInfoReturnable<Boolean> info) {
		if (GeneCombat.collapsed((IronGolem) (Object) this)) {
			info.setReturnValue(false);
		}
	}

	/**
	 * A hit of a golem with the shield break gene stops the shield that the target holds up.
	 */
	@WrapOperation(method = "doHurtTarget", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Entity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
	private boolean originofspawns$shieldBreak(Entity target, ServerLevel level, DamageSource source, float damage,
			Operation<Boolean> original) {
		ItemStack shield = target instanceof LivingEntity living ? living.getItemBlockingWith() : null;
		boolean hurt = original.call(target, level, source, damage);
		if (shield != null && target instanceof LivingEntity living) {
			GeneCubes.shieldBreak((IronGolem) (Object) this, level, living, shield);
		}
		return hurt;
	}

	/**
	 * A hit of the golem runs the hit genes of the golem.
	 */
	@Inject(method = "doHurtTarget", at = @At("RETURN"))
	private void originofspawns$hitGenes(ServerLevel level, Entity target, CallbackInfoReturnable<Boolean> info) {
		if (info.getReturnValueZ()) {
			GeneCombat.onMeleeHit((IronGolem) (Object) this, target);
		}
	}
}
