package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneAnger;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gamerules.GameRules;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Lets the genes of a polar bear change its anger and the volume of its steps.
 */
@Mixin(PolarBear.class)
public abstract class PolarBearMixin implements NeutralMob {
	/**
	 * The anger time genes make the anger last longer.
	 */
	@ModifyArg(method = "startPersistentAngerTimer", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/polarbear/PolarBear;setTimeToRemainAngry(J)V"))
	private long originofspawns$angerTime(long ticks) {
		return Math.round(ticks * GeneAnger.timeMultiplier((PolarBear) (Object) this));
	}

	/**
	 * A loud polar bear makes louder steps. The polar bear has its own steps.
	 */
	@ModifyConstant(method = "playStepSound", constant = @Constant(floatValue = 0.15F))
	private float originofspawns$stepVolume(float volume) {
		return volume * GeneBehaviors.volumeMultiplier((PolarBear) (Object) this);
	}

	/**
	 * A polar bear with the anger after death gene stays angry at a player that died. Else it works as the vanilla
	 * rule: it forgives the player if the gamerule says so.
	 */
	@Override
	public void playerDied(ServerLevel level, Player player) {
		if (GeneAnger.rememberDeadPlayer((PolarBear) (Object) this, player)) {
			return;
		}
		EntityReference<LivingEntity> angry = getPersistentAngerTarget();
		if (level.getGameRules().get(GameRules.FORGIVE_DEAD_PLAYERS) && angry != null && angry.matches(player)) {
			stopBeingAngry();
		}
	}
}
