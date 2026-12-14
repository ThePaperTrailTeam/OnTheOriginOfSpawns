package io.github.stivengjekaj.originofspawns.mixin;

import java.util.Optional;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import io.github.stivengjekaj.originofspawns.evolution.GeneGoats;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.PrepareRamNearestTarget;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Gives the ram of a goat with genes a target. A goat rams its target first, for example the attacker that a call of
 * another goat gives it. The mob that a goat prepares to ram becomes its target, so that the genes see whom it fights.
 * A goat with no genes has no target, and it rams as in vanilla.
 */
@Mixin(PrepareRamNearestTarget.class)
public abstract class PrepareRamNearestTargetMixin<E extends PathfinderMob> {
	@Shadow
	@Final
	private TargetingConditions ramTargeting;

	@Shadow
	private Optional<PrepareRamNearestTarget.RamCandidate> ramCandidate;

	@Shadow
	private void chooseRamPosition(PathfinderMob body, LivingEntity ramableTarget) {
	}

	@Inject(method = "start(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/PathfinderMob;J)V",
			at = @At("HEAD"), cancellable = true)
	private void originofspawns$ramTheTarget(ServerLevel level, PathfinderMob body, long timestamp, CallbackInfo info) {
		LivingEntity target = body.getTarget();
		if (target != null && target.isAlive() && ramTargeting.test(level, body, target)) {
			chooseRamPosition(body, target);
			info.cancel();
		}
	}

	@Inject(method = "chooseRamPosition", at = @At("TAIL"))
	private void originofspawns$keepTheTarget(PathfinderMob body, LivingEntity ramableTarget, CallbackInfo info) {
		if (body.hasAttached(ModAttachments.GENES) && ramCandidate.isPresent()) {
			body.setTarget(ramableTarget);
		}
	}

	/**
	 * A goat that cannot reach its target forgets it when the ram fails.
	 */
	@Inject(method = "stop(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/PathfinderMob;J)V",
			at = @At("HEAD"))
	private void originofspawns$forgetOnFail(ServerLevel level, E body, long timestamp, CallbackInfo info) {
		if (body.hasAttached(ModAttachments.GENES) && !body.getBrain().hasMemoryValue(MemoryModuleType.RAM_TARGET)) {
			body.setTarget(null);
		}
	}

	/**
	 * The charge range genes let a goat start its ram from farther.
	 */
	@ModifyExpressionValue(method = "calculateRammingStartPosition", at = @At(value = "FIELD",
			target = "Lnet/minecraft/world/entity/ai/behavior/PrepareRamNearestTarget;maxRamDistance:I"))
	private int originofspawns$ramRange(int distance, @Local(argsOnly = true) PathfinderMob body) {
		return (int) Math.round(distance * GeneGoats.rangeMultiplier(body));
	}

	/**
	 * The charge rate genes also make the time after a ram that failed shorter.
	 */
	@ModifyArg(method = "stop(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/PathfinderMob;J)V",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/entity/ai/Brain;setMemory(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;Ljava/lang/Object;)V"),
			index = 1)
	private Object originofspawns$failRate(Object ticks, @Local(argsOnly = true) PathfinderMob body) {
		return ticks instanceof Integer time ? GeneGoats.cooldown(body, time) : ticks;
	}
}
