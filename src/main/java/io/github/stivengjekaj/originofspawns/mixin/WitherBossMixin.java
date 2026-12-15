package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneBoss;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The wither genes change the skull volleys, the wither armor, the heal, the spawn explosion, and the charge of a
 * wither.
 */
@Mixin(WitherBoss.class)
public abstract class WitherBossMixin {
	@Shadow
	@Final
	private int[] nextHeadUpdate;

	@Unique
	private final int[] originofspawns$seenHeadUpdate = new int[2];

	@Unique
	private Boolean originofspawns$wasArmored;

	@Shadow
	@Final
	private net.minecraft.server.level.ServerBossEvent bossEvent;

	@Shadow
	public abstract int getInvulnerableTicks();

	@Shadow
	private double getHeadX(int index) {
		throw new AssertionError();
	}

	@Shadow
	private double getHeadY(int index) {
		throw new AssertionError();
	}

	@Shadow
	private double getHeadZ(int index) {
		throw new AssertionError();
	}

	@ModifyReturnValue(method = "isPowered", at = @At("RETURN"))
	private boolean originofspawns$armorThreshold(boolean vanilla) {
		return GeneBoss.armored((WitherBoss) (Object) this, vanilla);
	}

	@ModifyConstant(method = "customServerAiStep", constant = @Constant(floatValue = 7.0F))
	private float originofspawns$spawnPower(float vanilla) {
		return GeneBoss.spawnPower((WitherBoss) (Object) this, vanilla);
	}

	@WrapOperation(method = "customServerAiStep", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/boss/wither/WitherBoss;heal(F)V", ordinal = 1))
	private void originofspawns$healInterval(WitherBoss wither, float amount, Operation<Void> original) {
		if (GeneBoss.healsNow(wither, wither.tickCount)) {
			original.call(wither, amount);
		}
	}

	@Inject(method = "customServerAiStep", at = @At("TAIL"))
	private void originofspawns$afterStep(ServerLevel level, CallbackInfo info) {
		WitherBoss wither = (WitherBoss) (Object) this;
		if (wither.tickCount % 20 == 0) {
			// The boss bar shows the genes of the wither.
			bossEvent.setName(io.github.stivengjekaj.originofspawns.evolution.WorldGenes.barName(wither, wither.getDisplayName()));
		}
		if (getInvulnerableTicks() > 0) {
			return;
		}
		for (int i = 0; i < nextHeadUpdate.length; i++) {
			if (nextHeadUpdate[i] != originofspawns$seenHeadUpdate[i]) {
				nextHeadUpdate[i] = GeneBoss.nextHeadUpdate(wither, wither.tickCount, nextHeadUpdate[i]);
				originofspawns$seenHeadUpdate[i] = nextHeadUpdate[i];
			}
		}
		boolean armored = wither.isPowered();
		if (originofspawns$wasArmored != null && armored && !originofspawns$wasArmored) {
			GeneBoss.onArmor(wither, level);
		}
		originofspawns$wasArmored = armored;
		GeneBoss.startCharge(wither, armored);
		GeneBoss.chargeTick(wither, level);
	}

	@Inject(method = "performRangedAttack(IDDDZ)V", at = @At("TAIL"))
	private void originofspawns$extraSkulls(int head, double tx, double ty, double tz, boolean dangerous, CallbackInfo info) {
		WitherBoss wither = (WitherBoss) (Object) this;
		int extra = GeneBoss.extraSkulls(wither);
		double hx = getHeadX(head);
		double hy = getHeadY(head);
		double hz = getHeadZ(head);
		Vec3 direction = new Vec3(tx - hx, ty - hy, tz - hz).normalize();
		for (int i = 0; i < extra; i++) {
			Vec3 spread = direction.add(wither.getRandom().triangle(0.0, 0.15), wither.getRandom().triangle(0.0, 0.15),
					wither.getRandom().triangle(0.0, 0.15)).normalize();
			WitherSkull skull = new WitherSkull(wither.level(), wither, spread);
			skull.setOwner(wither);
			skull.setDangerous(dangerous);
			skull.setPos(hx, hy, hz);
			wither.level().addFreshEntity(skull);
		}
	}
}
