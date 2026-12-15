package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneBlasts;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneTeleports;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.player.PlayerPerks;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.sounds.SoundEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
	private float originofspawns$modifyDamageTaken(float amount, ServerLevel level, DamageSource source) {
		return GeneCombat.modifyDamage((LivingEntity) (Object) this, source, amount);
	}

	@Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
	private void originofspawns$dodge(ServerLevel level, DamageSource source, float amount,
			CallbackInfoReturnable<Boolean> info) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self.hasAttached(ModAttachments.GENES)
				&& (GeneCombat.dodges(self, source) || GeneCombat.protectedWhileDown(self, source)
						|| GeneCombat.parries(self, source) || GeneCombat.dodgesMelee(self, source)
						|| io.github.stivengjekaj.originofspawns.evolution.GeneWild.evades(self, source) || GeneTeleports.fromBlast(self, source)
						|| GeneCombat.blastHeals(self, source, amount) || GeneCombat.sunShaded(self, source))) {
			info.setReturnValue(false);
		}
	}

	/**
	 * Each swim speed gene multiplies the push of the mob in water. The vanilla push in water does not use the movement
	 * speed of most mobs, for example of a skeleton horse.
	 */
	@org.spongepowered.asm.mixin.injection.ModifyArg(method = "travelInWater", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V"), index = 0)
	private float originofspawns$swimSpeed(float speed) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!self.hasAttached(ModAttachments.GENES) && !(self instanceof Player)) {
			return speed;
		}
		float result = speed;
		for (GeneEffect effect : GeneEffects.of(self).toList()) {
			if (effect instanceof GeneEffect.SwimSpeed swim) {
				result *= swim.multiplier();
			}
		}
		return result;
	}

	/**
	 * A horse that a mob rides jumps only to climb. The landing effects of the horse act when it lands.
	 */
	@Inject(method = "jumpFromGround", at = @At("TAIL"))
	private void originofspawns$horseJump(CallbackInfo info) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self instanceof net.minecraft.world.entity.animal.equine.AbstractHorse horse
				&& self.level() instanceof ServerLevel level && self.hasAttached(ModAttachments.GENES)) {
			io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.onJump(horse, level);
		}
	}

	@Inject(method = "checkTotemDeathProtection", at = @At("HEAD"), cancellable = true)
	private void originofspawns$undying(DamageSource source, CallbackInfoReturnable<Boolean> info) {
		LivingEntity self = (LivingEntity) (Object) this;
		// The undying genes do not save a mob from the void or a kill command, as a totem does not.
		if (self.hasAttached(ModAttachments.GENES) && (!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)
				&& GeneCombat.undying(self) || GeneCombat.reassemble(self, source))) {
			info.setReturnValue(true);
		}
	}

	@Inject(method = "canFreeze", at = @At("HEAD"), cancellable = true)
	private void originofspawns$freezeImmune(CallbackInfoReturnable<Boolean> info) {
		if (io.github.stivengjekaj.originofspawns.evolution.GeneEffects.of((LivingEntity) (Object) this)
				.anyMatch(io.github.stivengjekaj.originofspawns.definition.GeneEffect.FreezeImmune.class::isInstance)) {
			info.setReturnValue(false);
		}
	}

	@Inject(method = "canBeAffected", at = @At("HEAD"), cancellable = true)
	private void originofspawns$effectImmunity(MobEffectInstance instance, CallbackInfoReturnable<Boolean> info) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self.hasAttached(ModAttachments.GENES) && GeneCombat.immune(self, instance)
				|| self instanceof Player && PlayerPerks.blocksFoodEffect(self, instance)) {
			info.setReturnValue(false);
		}
	}

	@ModifyVariable(method = "heal", at = @At("HEAD"), argsOnly = true)
	private float originofspawns$healMultiplier(float amount) {
		LivingEntity self = (LivingEntity) (Object) this;
		return self.hasAttached(ModAttachments.GENES) ? GeneCombat.healAmount(self, amount) : amount;
	}

	@Inject(method = "heal", at = @At("TAIL"))
	private void originofspawns$shareHealing(float amount, CallbackInfo info) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self.hasAttached(ModAttachments.GENES)) {
			GeneCombat.shareHealing(self, amount);
		}
	}

	@Inject(method = "getVisibilityPercent", at = @At("RETURN"), cancellable = true)
	private void originofspawns$senses(ServerLevel level, Entity looker, CallbackInfoReturnable<Double> info) {
		if (looker != null && looker.hasAttached(ModAttachments.GENES)) {
			info.setReturnValue(GeneBehaviors.visibility((LivingEntity) (Object) this, looker, info.getReturnValueD()));
		}
		if ((Object) this instanceof Player player) {
			double notice = PlayerPerks.noticeMultiplier(player);
			if (notice != 1.0) {
				info.setReturnValue(info.getReturnValueD() * notice);
			}
		}
	}

	/**
	 * The knockback taken effects of a player multiply its knockback.
	 */
	@ModifyVariable(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At("HEAD"),
			argsOnly = true, ordinal = 0)
	private double originofspawns$knockbackTaken(double power) {
		LivingEntity self = (LivingEntity) (Object) this;
		return self instanceof Player ? power * PlayerPerks.product(self, GeneEffect.KnockbackTaken.class,
				effect -> ((GeneEffect.KnockbackTaken) effect).multiplier()) : power;
	}

	/**
	 * A player with the sink effect sinks in water.
	 */
	@Inject(method = "travelInWater", at = @At("HEAD"))
	private void originofspawns$sink(CallbackInfo info) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self instanceof Player) {
			for (GeneEffect.Sink sink : PlayerPerks.effects(self, GeneEffect.Sink.class)) {
				self.setDeltaMovement(self.getDeltaMovement().add(0.0, -sink.speed(), 0.0));
			}
		}
	}

	/**
	 * The effects of a player change the time of a new status effect.
	 */
	@ModifyVariable(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
			at = @At("HEAD"), argsOnly = true)
	private MobEffectInstance originofspawns$effectTime(MobEffectInstance instance) {
		LivingEntity self = (LivingEntity) (Object) this;
		return self instanceof Player && !self.level().isClientSide() ? PlayerPerks.effectTime(self, instance) : instance;
	}

	/**
	 * The air of a player with sun air loss does not fill on land after its time in the sun.
	 */
	@Inject(method = "increaseAirSupply", at = @At("HEAD"), cancellable = true)
	private void originofspawns$sunAirLoss(int supply, CallbackInfoReturnable<Integer> info) {
		if (PlayerPerks.airBlocked((LivingEntity) (Object) this)) {
			info.setReturnValue(supply);
		}
	}

	@Inject(method = "applyItemBlocking", at = @At("HEAD"), cancellable = true)
	private void originofspawns$pierceShields(ServerLevel level, DamageSource source, float amount,
			CallbackInfoReturnable<Float> info) {
		// No block also means no damage to the shield.
		if (source.getDirectEntity() instanceof Projectile && source.getEntity() instanceof LivingEntity shooter
				&& GeneCombat.has(shooter, GeneEffect.PierceShields.class) || GeneBlasts.piercesShields(source)
				|| source.getDirectEntity() instanceof LivingEntity attacker && source.getEntity() == attacker
						&& GeneEffects.of(attacker).anyMatch(effect -> effect instanceof GeneEffect.PierceShields pierce
								&& pierce.melee())) {
			info.setReturnValue(0.0F);
		}
	}

	@Inject(method = "applyItemBlocking", at = @At("RETURN"))
	private void originofspawns$recordShieldBlock(ServerLevel level, DamageSource source, float amount,
			CallbackInfoReturnable<Float> info) {
		if (info.getReturnValueF() > 0.0F && (Object) this instanceof Player) {
			((LivingEntity) (Object) this).setAttached(ModAttachments.SHIELD_BLOCK, level.getGameTime());
		}
	}

	@ModifyExpressionValue(method = "hurtServer", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;getDeathSound()Lnet/minecraft/sounds/SoundEvent;"))
	private SoundEvent originofspawns$silentDeath(SoundEvent sound) {
		GeneEffect.Silence silence = GeneBehaviors.silence((LivingEntity) (Object) this);
		return silence != null && silence.death() ? null : sound;
	}

	@ModifyExpressionValue(method = "playHurtSound", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;getHurtSound(Lnet/minecraft/world/damagesource/DamageSource;)Lnet/minecraft/sounds/SoundEvent;"))
	private SoundEvent originofspawns$silentHurt(SoundEvent sound) {
		GeneEffect.Silence silence = GeneBehaviors.silence((LivingEntity) (Object) this);
		return silence != null && silence.hurt() ? null : sound;
	}

	@Inject(method = "onClimbable", at = @At("RETURN"), cancellable = true)
	private void originofspawns$climb(CallbackInfoReturnable<Boolean> info) {
		LivingEntity self = (LivingEntity) (Object) this;
		// A climber climbs while it walks into a wall, like a spider.
		if (!info.getReturnValueZ() && self.horizontalCollision && self.hasAttached(ModAttachments.GENES)
				&& GeneCombat.has(self, GeneEffect.Climb.class) && !GeneCombat.touchesGlass(self)) {
			info.setReturnValue(true);
		}
		// A player with the wall climb effect climbs while it sneaks against a wall.
		if (!info.getReturnValueZ() && self instanceof Player player && player.isShiftKeyDown()
				&& !player.getAbilities().flying && PlayerPerks.has(player, GeneEffect.WallClimb.class)
				&& PlayerPerks.touchesWall(player)) {
			info.setReturnValue(true);
		}
	}

	@Inject(method = "getExperienceReward", at = @At("RETURN"), cancellable = true)
	private void originofspawns$leechKeepsItsXp(ServerLevel level, Entity killer, CallbackInfoReturnable<Integer> info) {
		// A leech drops only the XP that it took, when it dies.
		if (GeneCombat.has((LivingEntity) (Object) this, GeneEffect.LeechXp.class)) {
			info.setReturnValue(0);
		}
	}

	@Inject(method = "getSoundVolume", at = @At("RETURN"), cancellable = true)
	private void originofspawns$loud(CallbackInfoReturnable<Float> info) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self.hasAttached(ModAttachments.GENES)) {
			info.setReturnValue(info.getReturnValueF() * GeneBehaviors.volumeMultiplier(self));
		}
	}

	/**
	 * An air speed gene multiplies the push of the mob in the air.
	 */
	@Inject(method = "getFlyingSpeed", at = @At("RETURN"), cancellable = true)
	private void originofspawns$airSpeed(CallbackInfoReturnable<Float> info) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!self.hasAttached(ModAttachments.GENES)) {
			return;
		}
		double multiplier = GeneEffects.of(self).filter(GeneEffect.AirSpeed.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.AirSpeed) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
		if (multiplier != 1.0) {
			info.setReturnValue((float) (info.getReturnValueF() * multiplier));
		}
	}

	/**
	 * A breath gene makes the mob lose its air more slowly: a part of the air losses do not happen.
	 */
	@Inject(method = "decreaseAirSupply", at = @At("RETURN"), cancellable = true)
	private void originofspawns$breath(int air, CallbackInfoReturnable<Integer> info) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (info.getReturnValueI() >= air || !self.hasAttached(ModAttachments.GENES) || self.level().isClientSide()) {
			return;
		}
		double multiplier = GeneEffects.of(self).filter(GeneEffect.Breath.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.Breath) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
		if (multiplier > 1.0 && self.getRandom().nextDouble() >= 1.0 / multiplier) {
			info.setReturnValue(air);
		}
	}

	@Inject(method = "baseTick", at = @At("TAIL"))
	private void originofspawns$tickGenes(CallbackInfo info) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self.level() instanceof ServerLevel level && self instanceof Mob host && self.hasAttached(ModAttachments.PARASITE)) {
			io.github.stivengjekaj.originofspawns.evolution.Parasites.tick(host, level);
		}
		if (self.level() instanceof ServerLevel level && self.hasAttached(ModAttachments.GENES)) {
			GeneEffects.tick(self, level);
			if (self instanceof Mob mob) {
				GeneBehaviors.tick(mob, level);
				io.github.stivengjekaj.originofspawns.evolution.GeneFarm.tick(mob, level);
				if (mob.tickCount % 20 == 0) {
					Evolution.trackSpotter(mob, level);
					io.github.stivengjekaj.originofspawns.evolution.KinGroups.tick(mob, level);
				}
				if (mob.tickCount % 10 == 0) {
					Evolution.trackLooks(mob, level);
				}
			}
		}
	}

	@Inject(method = "isSensitiveToWater", at = @At("RETURN"), cancellable = true)
	private void originofspawns$waterSensitive(CallbackInfoReturnable<Boolean> info) {
		if (!info.getReturnValueZ() && GeneCombat.has((LivingEntity) (Object) this, GeneEffect.WaterSensitive.class)) {
			info.setReturnValue(true);
		}
	}

	/**
	 * A projectile or a melee hit of a mob with genes that a shield stops can stop the shield. Vanilla stops a shield
	 * only at the hit of a mob that holds an axe.
	 */
	@Inject(method = "applyItemBlocking", at = @At("RETURN"))
	private void originofspawns$projectileShieldBreak(ServerLevel level, DamageSource source, float damage,
			CallbackInfoReturnable<Float> info) {
		LivingEntity self = (LivingEntity) (Object) this;
		boolean projectile = source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile;
		if (info.getReturnValueF() > 0.0F && (projectile || source.getDirectEntity() == source.getEntity())
				&& source.getEntity() instanceof net.minecraft.world.entity.Mob mob && mob != self
				&& mob.hasAttached(ModAttachments.GENES)) {
			io.github.stivengjekaj.originofspawns.evolution.GeneCubes.shieldBreak(mob, level, self, self.getItemBlockingWith(),
					projectile);
		}
	}

	/**
	 * The flying speed genes multiply the speed of a mob in the air, for example a blaze. A mob that flies with its
	 * own speed, such as a phantom or a ghast, does not use this speed.
	 */
	@Inject(method = "getFlyingSpeed", at = @At("RETURN"), cancellable = true)
	private void originofspawns$flyingSpeed(CallbackInfoReturnable<Float> info) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self instanceof net.minecraft.world.entity.Mob && self.hasAttached(ModAttachments.GENES)) {
			double multiplier = GeneBehaviors.flyingSpeedMultiplier(self);
			if (multiplier != 1.0) {
				info.setReturnValue((float) (info.getReturnValueF() * multiplier));
			}
		}
	}

	/**
	 * A breeze with a swim hop moves as in air while it is in a long jump, also in a liquid.
	 */
	@com.llamalad7.mixinextras.injector.ModifyExpressionValue(method = "travel", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;shouldTravelInFluid(Lnet/minecraft/world/level/material/FluidState;)Z"))
	private boolean originofspawns$swimHop(boolean inFluid) {
		LivingEntity self = (LivingEntity) (Object) this;
		return inFluid && !(self instanceof net.minecraft.world.entity.monster.breeze.Breeze
				&& self.getPose() == net.minecraft.world.entity.Pose.LONG_JUMPING
				&& io.github.stivengjekaj.originofspawns.evolution.GeneEffects.of(self)
						.anyMatch(io.github.stivengjekaj.originofspawns.definition.GeneEffect.SwimHop.class::isInstance));
	}
}
