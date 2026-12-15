package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneWild;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The bat genes change its flight, its roost, and its wake. A bat flies with its own push, not with its speed
 * attribute, so the speed genes scale the push.
 */
@Mixin(Bat.class)
public abstract class BatMixin {
	@Shadow
	private @Nullable BlockPos targetPosition;

	@Unique
	private @Nullable BlockPos originofspawns$checkedTarget;

	@Inject(method = "customServerAiStep", at = @At("HEAD"))
	private void originofspawns$beforeFlight(ServerLevel level, CallbackInfo info) {
		Bat bat = (Bat) (Object) this;
		GeneWild.roostWake(bat, level);
		if (targetPosition != null && !targetPosition.equals(originofspawns$checkedTarget)) {
			originofspawns$checkedTarget = targetPosition;
			if (GeneWild.avoidsTarget(bat, level, targetPosition)) {
				targetPosition = null;
			}
		}
	}

	@WrapOperation(method = "customServerAiStep", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/ambient/Bat;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
	private void originofspawns$flightSpeed(Bat bat, Vec3 movement, Operation<Void> original) {
		original.call(bat, GeneWild.batFlight(bat, bat.getDeltaMovement(), movement));
	}

	@WrapOperation(method = "customServerAiStep", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/ambient/Bat;setResting(Z)V"))
	private void originofspawns$roost(Bat bat, boolean resting, Operation<Void> original) {
		if (!resting || GeneWild.mayRoost(bat)) {
			original.call(bat, resting);
		}
	}

	@Inject(method = "setResting", at = @At("HEAD"))
	private void originofspawns$wake(boolean resting, CallbackInfo info) {
		Bat bat = (Bat) (Object) this;
		if (!resting && bat.isResting() && !bat.level().isClientSide()) {
			GeneWild.onWake(bat);
		}
	}
}
