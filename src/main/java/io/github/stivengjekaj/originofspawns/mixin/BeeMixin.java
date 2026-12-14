package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneAnger;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gamerules.GameRules;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets the genes of a bee change its sting and its anger.
 */
@Mixin(Bee.class)
public abstract class BeeMixin implements NeutralMob {
	/**
	 * The bee has its own sting in place of the melee attack of a mob, so the hit genes act here. They act after a sting
	 * that hurt the target, before the vanilla bee loses its stinger and its anger, so that a gain that acts on a player
	 * still sees the anger of the bee.
	 */
	@Inject(method = "doHurtTarget", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/bee/Bee;setHasStung(Z)V"))
	private void originofspawns$stingHit(ServerLevel level, Entity target, CallbackInfoReturnable<Boolean> info) {
		GeneCombat.onMeleeHit((Bee) (Object) this, target);
	}

	/**
	 * The anger time genes make the anger last longer.
	 */
	@ModifyArg(method = "startPersistentAngerTimer", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/bee/Bee;setTimeToRemainAngry(J)V"))
	private long originofspawns$angerTime(long ticks) {
		return Math.round(ticks * GeneAnger.timeMultiplier((Bee) (Object) this));
	}

	/**
	 * A loud bee makes louder sounds. The bee has its own sound volume, so the rule of the other mobs does not reach it.
	 */
	@Inject(method = "getSoundVolume", at = @At("RETURN"), cancellable = true)
	private void originofspawns$loud(CallbackInfoReturnable<Float> info) {
		info.setReturnValue(info.getReturnValueF() * GeneBehaviors.volumeMultiplier((Bee) (Object) this));
	}

	/**
	 * A bee with the anger after death gene stays angry at a player that died. Else it works as the vanilla rule: it
	 * forgives the player if the gamerule says so.
	 */
	@Override
	public void playerDied(ServerLevel level, Player player) {
		if (GeneAnger.rememberDeadPlayer((Bee) (Object) this, player)) {
			return;
		}
		EntityReference<LivingEntity> angry = getPersistentAngerTarget();
		if (level.getGameRules().get(GameRules.FORGIVE_DEAD_PLAYERS) && angry != null && angry.matches(player)) {
			stopBeingAngry();
		}
	}

	/**
	 * A bee with the keep stinger gene keeps its stinger after a sting, so it does not die of the lost stinger.
	 */
	@WrapOperation(method = "doHurtTarget", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/bee/Bee;setHasStung(Z)V"))
	private void originofspawns$keepStinger(Bee bee, boolean stung, Operation<Void> original) {
		if (!GeneCombat.has(bee, GeneEffect.KeepStinger.class)) {
			original.call(bee, stung);
		}
	}

	/**
	 * A bee with the keep stinger gene stays angry after a sting, so it stings again after its attack time.
	 */
	@WrapOperation(method = "doHurtTarget", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/bee/Bee;stopBeingAngry()V"))
	private void originofspawns$stayAngry(Bee bee, Operation<Void> original) {
		if (!GeneCombat.has(bee, GeneEffect.KeepStinger.class)) {
			original.call(bee);
		}
	}

	/**
	 * The sting poison genes make the Poison of the sting last longer.
	 */
	@ModifyArg(method = "doHurtTarget", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/effect/MobEffectInstance;<init>(Lnet/minecraft/core/Holder;II)V"), index = 1)
	private int originofspawns$stingPoison(int ticks) {
		double multiplier = io.github.stivengjekaj.originofspawns.evolution.GeneEffects.of((Bee) (Object) this)
				.filter(GeneEffect.StingPoison.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.StingPoison) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
		return (int) Math.round(ticks * multiplier);
	}
}
