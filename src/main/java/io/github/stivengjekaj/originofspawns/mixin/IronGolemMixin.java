package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneAnger;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneCubes;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets the genes of an iron golem change its hit and its anger. The golem has its own hit, so the hit rules of the
 * other mobs do not reach it.
 */
@Mixin(IronGolem.class)
public abstract class IronGolemMixin implements NeutralMob {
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

	/**
	 * The anger time genes make the anger last longer.
	 */
	@ModifyArg(method = "startPersistentAngerTimer", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/golem/IronGolem;setTimeToRemainAngry(J)V"))
	private long originofspawns$angerTime(long ticks) {
		return Math.round(ticks * GeneAnger.timeMultiplier((IronGolem) (Object) this));
	}

	/**
	 * A golem with the anger after death gene stays angry at a player that died. Else it works as the vanilla rule: it
	 * forgives the player if the gamerule says so.
	 */
	@Override
	public void playerDied(ServerLevel level, Player player) {
		if (GeneAnger.rememberDeadPlayer((IronGolem) (Object) this, player)) {
			return;
		}
		EntityReference<LivingEntity> angry = getPersistentAngerTarget();
		if (level.getGameRules().get(GameRules.FORGIVE_DEAD_PLAYERS) && angry != null && angry.matches(player)) {
			stopBeingAngry();
		}
	}

	/**
	 * The hit lift genes multiply the up push of the hit.
	 */
	@ModifyArg(method = "doHurtTarget", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"), index = 1)
	private double originofspawns$hitLift(double lift) {
		return lift * GeneEffects.of((IronGolem) (Object) this).filter(GeneEffect.HitLift.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.HitLift) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
	}

	/**
	 * Lets a loud golem make louder steps. The golem has its own steps, so the rule of the other sounds does not reach
	 * them.
	 */
	@ModifyArg(method = "playStepSound", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/golem/IronGolem;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"), index = 1)
	private float originofspawns$stepVolume(float volume) {
		return volume * GeneBehaviors.volumeMultiplier((IronGolem) (Object) this);
	}
}
