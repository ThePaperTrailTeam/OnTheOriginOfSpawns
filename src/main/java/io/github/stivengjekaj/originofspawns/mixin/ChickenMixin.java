package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.world.entity.animal.chicken.Chicken;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the genes of a chicken change its eggs.
 */
@Mixin(Chicken.class)
public abstract class ChickenMixin {
	@Unique
	private int originofspawns$lastEggTime = Integer.MAX_VALUE;

	/**
	 * A chicken that holds its egg near its young waits one more second.
	 */
	@Inject(method = "aiStep", at = @At("HEAD"))
	private void originofspawns$holdEgg(CallbackInfo info) {
		Chicken chicken = (Chicken) (Object) this;
		if (!chicken.level().isClientSide() && chicken.eggTime <= 1 && chicken.hasAttached(ModAttachments.GENES)
				&& GeneFarm.holdsEgg(chicken)) {
			chicken.eggTime = 20;
			originofspawns$lastEggTime = chicken.eggTime;
		}
	}

	/**
	 * After a new egg time starts, the egg rate of the genes changes it.
	 */
	@Inject(method = "aiStep", at = @At("TAIL"))
	private void originofspawns$eggRate(CallbackInfo info) {
		Chicken chicken = (Chicken) (Object) this;
		if (chicken.level().isClientSide()) {
			return;
		}
		if (chicken.eggTime > originofspawns$lastEggTime + 1 && chicken.hasAttached(ModAttachments.GENES)) {
			chicken.eggTime = GeneFarm.eggTime(chicken, chicken.eggTime);
		}
		if (chicken.eggTime > originofspawns$lastEggTime + 1) {
			chicken.eggTime = io.github.stivengjekaj.originofspawns.evolution.Parasites.eggTime(chicken, chicken.eggTime);
		}
		originofspawns$lastEggTime = chicken.eggTime;
	}

	/**
	 * The flight genes change the slow fall of the chicken.
	 */
	@WrapOperation(method = "aiStep", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/chicken/Chicken;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V", ordinal = 0))
	private void originofspawns$fall(Chicken chicken, Vec3 slowed, Operation<Void> original) {
		original.call(chicken, chicken.level().isClientSide() ? slowed
				: GeneFarm.chickenFall(chicken, slowed, chicken.getDeltaMovement()));
	}
}
