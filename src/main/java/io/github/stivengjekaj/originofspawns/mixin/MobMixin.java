package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.CombatRecord;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobMixin {
	@Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
	private void originofspawns$ignoredTarget(LivingEntity target, CallbackInfo info) {
		Mob self = (Mob) (Object) this;
		if (target != null && !self.level().isClientSide() && target.hasAttached(ModAttachments.GENES)
				&& GeneCombat.ignores(self, target)) {
			info.cancel();
		}
		if (target instanceof Player && !self.level().isClientSide()
				&& io.github.stivengjekaj.originofspawns.player.PlayerPerks.mimicked(self, target)) {
			info.cancel();
		}
	}

	@Inject(method = "setTarget", at = @At("HEAD"))
	private void originofspawns$recordTarget(LivingEntity target, CallbackInfo info) {
		Mob self = (Mob) (Object) this;
		if (target instanceof Player && !self.level().isClientSide()) {
			CombatRecord record = self.getAttachedOrElse(ModAttachments.COMBAT, CombatRecord.NONE);
			if (!record.targetedPlayer()) {
				self.setAttached(ModAttachments.COMBAT, record.withTargetedPlayer());
			}
		}
	}

	/**
	 * A piglin, a piglin brute, a hoglin, a zoglin, an axolotl, and a nautilus keep their target in their brain, and the field that
	 * this method sets does not count for them. So a target that a gene gives them goes in the brain too.
	 */
	@Inject(method = "setTarget", at = @At("TAIL"))
	private void originofspawns$brainTarget(LivingEntity target, CallbackInfo info) {
		Mob self = (Mob) (Object) this;
		if (self instanceof net.minecraft.world.entity.monster.piglin.AbstractPiglin
				|| self instanceof net.minecraft.world.entity.monster.hoglin.Hoglin
				|| self instanceof net.minecraft.world.entity.monster.Zoglin
				|| self instanceof net.minecraft.world.entity.animal.axolotl.Axolotl
				|| self instanceof net.minecraft.world.entity.animal.nautilus.AbstractNautilus) {
			if (target == null) {
				self.getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET);
			} else if (self.canAttack(target)) {
				self.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET, target);
			}
		}
	}

	/**
	 * A melee hit of a mob with the shield break gene stops the shield that the target holds up.
	 */
	@com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method = "doHurtTarget", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Entity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
	private boolean originofspawns$shieldBreak(Entity target, ServerLevel level, net.minecraft.world.damagesource.DamageSource source,
			float damage, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Boolean> original) {
		net.minecraft.world.item.ItemStack shield = target instanceof LivingEntity living ? living.getItemBlockingWith() : null;
		boolean hurt = original.call(target, level, source, damage);
		if (shield != null && target instanceof LivingEntity living) {
			io.github.stivengjekaj.originofspawns.evolution.GeneCubes.shieldBreak((Mob) (Object) this, level, living, shield);
		}
		return hurt;
	}

	@Inject(method = "finalizeSpawn", at = @At("HEAD"))
	private void originofspawns$recordSpawnReason(ServerLevelAccessor level, DifficultyInstance difficulty,
			EntitySpawnReason reason, SpawnGroupData data, CallbackInfoReturnable<SpawnGroupData> info) {
		((Mob) (Object) this).setAttached(ModAttachments.SPAWN_REASON, reason);
	}

	/**
	 * A species in the tag {@code originofspawns:no_random_equipment} gets no random armor and no random enchantments.
	 * Its natural weapon, such as the bow of a skeleton, comes from its own class and stays.
	 */
	@Inject(method = "populateDefaultEquipmentSlots", at = @At("HEAD"), cancellable = true)
	private void originofspawns$noRandomArmor(RandomSource random, DifficultyInstance difficulty, CallbackInfo info) {
		if (((Mob) (Object) this).getType().builtInRegistryHolder().is(Evolution.NO_RANDOM_EQUIPMENT)) {
			info.cancel();
		}
	}

	@Inject(method = "populateDefaultEquipmentEnchantments", at = @At("HEAD"), cancellable = true)
	private void originofspawns$noRandomEnchantments(ServerLevelAccessor level, RandomSource random,
			DifficultyInstance difficulty, CallbackInfo info) {
		if (((Mob) (Object) this).getType().builtInRegistryHolder().is(Evolution.NO_RANDOM_EQUIPMENT)) {
			info.cancel();
		}
	}

	/**
	 * Stops the sun from setting the mob on fire while a sun_proof effect acts. It also records the last time that
	 * the mob was in water, because the effect can act only for some seconds after water.
	 */
	/**
	 * A Grave Worm makes the sun set its host on fire sooner.
	 */
	@com.llamalad7.mixinextras.injector.ModifyExpressionValue(method = "isSunBurnTick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/util/RandomSource;nextFloat()F"))
	private float originofspawns$graveWorm(float roll) {
		return io.github.stivengjekaj.originofspawns.evolution.Parasites.sunRoll((Mob) (Object) this, roll);
	}

	@Inject(method = "burnUndead", at = @At("HEAD"), cancellable = true)
	private void originofspawns$sunProof(CallbackInfo info) {
		if (io.github.stivengjekaj.originofspawns.evolution.GeneCombat.sunProof((Mob) (Object) this)) {
			info.cancel();
		}
	}

	/**
	 * Records the time when the sun sets the mob on fire. The game asks about the sun each tick, so the record comes
	 * only when the sun really burns the mob.
	 */
	@Inject(method = "burnUndead", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Mob;igniteForSeconds(F)V"))
	private void originofspawns$recordSunBurn(CallbackInfo info) {
		Evolution.markSunBurn((Mob) (Object) this);
	}

	@Inject(method = "doHurtTarget", at = @At("HEAD"), cancellable = true)
	private void originofspawns$noHitWhileDown(ServerLevel level, Entity target, CallbackInfoReturnable<Boolean> info) {
		if (GeneCombat.collapsed((Mob) (Object) this)) {
			info.setReturnValue(false);
		}
	}

	@Inject(method = "playAmbientSound", at = @At("HEAD"), cancellable = true)
	private void originofspawns$silentIdle(CallbackInfo info) {
		var silence = io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.silence((Mob) (Object) this);
		if (silence != null && silence.idle()) {
			info.cancel();
		}
	}

	@Inject(method = "doHurtTarget", at = @At("RETURN"))
	private void originofspawns$recordHit(ServerLevel level, Entity target, CallbackInfoReturnable<Boolean> info) {
		if (!info.getReturnValueZ()) {
			return;
		}
		GeneCombat.onMeleeHit((Mob) (Object) this, target);
	}

	/**
	 * An attack reach gene makes the melee range of the mob larger.
	 */
	@ModifyArg(method = "isWithinMeleeAttackRange", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Mob;getAttackBoundingBox(D)Lnet/minecraft/world/phys/AABB;", ordinal = 0))
	private double originofspawns$attackReach(double reach) {
		return reach + io.github.stivengjekaj.originofspawns.evolution.GeneEffects.of((Mob) (Object) this)
				.filter(io.github.stivengjekaj.originofspawns.definition.GeneEffect.AttackReach.class::isInstance)
				.mapToDouble(effect -> ((io.github.stivengjekaj.originofspawns.definition.GeneEffect.AttackReach) effect).blocks())
				.sum();
	}

	@Inject(method = "usePlayerItem", at = @At("HEAD"))
	private void originofspawns$feedEffect(Player player, net.minecraft.world.InteractionHand hand,
			net.minecraft.world.item.ItemStack stack, CallbackInfo info) {
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.onFed((Mob) (Object) this, player, stack);
	}
}
