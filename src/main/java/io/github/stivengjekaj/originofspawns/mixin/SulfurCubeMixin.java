package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneCubes;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the sulfur cube genes change its split, its push, the shear cuts, its fuse, its float in water, and the drop of
 * its block when it explodes.
 */
@Mixin(SulfurCube.class)
public abstract class SulfurCubeMixin {
	@Shadow
	private boolean floatsInLiquids;

	@ModifyReturnValue(method = "getSplitCount", at = @At("RETURN"))
	private int originofspawns$splitCount(int count) {
		return GeneCubes.splitCount((SulfurCube) (Object) this, count);
	}

	@Inject(method = "knockback", at = @At("TAIL"))
	private void originofspawns$hitPush(double power, double xd, double zd, DamageSource source, float damage, boolean effect,
			CallbackInfo info) {
		SulfurCube self = (SulfurCube) (Object) this;
		double multiplier = GeneBehaviors.pushPower(self);
		if (multiplier != 1.0) {
			Vec3 motion = self.getDeltaMovement();
			self.setDeltaMovement(motion.x * multiplier, motion.y, motion.z * multiplier);
		}
	}

	@ModifyArg(method = "playerPush", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/monster/cubemob/SulfurCube;addDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
	private Vec3 originofspawns$playerPush(Vec3 push) {
		return push.scale(GeneBehaviors.pushPower((SulfurCube) (Object) this));
	}

	@Inject(method = "shear", at = @At("HEAD"), cancellable = true)
	private void originofspawns$shearCuts(ServerLevel level, SoundSource source, ItemStack tool, CallbackInfo info) {
		if (!GeneFarm.shearCut((SulfurCube) (Object) this)) {
			info.cancel();
		}
	}

	@ModifyVariable(method = "primeTime", at = @At("STORE"), ordinal = 1)
	private int originofspawns$steadyFuse(int fuseTime) {
		return (int) Math.round(fuseTime * GeneBehaviors.steadyFuse((SulfurCube) (Object) this));
	}

	@WrapOperation(method = "hurtServer", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/monster/cubemob/SulfurCube;primeTime(Z)Z", ordinal = 0))
	private boolean originofspawns$fireSafeFuse(SulfurCube cube, boolean imminent, Operation<Boolean> original) {
		return GeneEffects.of(cube).anyMatch(GeneEffect.SteadyFuse.class::isInstance) ? false : original.call(cube, imminent);
	}

	@Inject(method = "travelInFluid", at = @At("HEAD"))
	private void originofspawns$buoyant(Vec3 input, CallbackInfo info) {
		if (GeneEffects.of((SulfurCube) (Object) this).anyMatch(GeneEffect.Buoyant.class::isInstance)) {
			floatsInLiquids = true;
		}
	}

	@Inject(method = "tickFuse", at = @At("HEAD"))
	private void originofspawns$sealBlock(CallbackInfo info) {
		SulfurCube self = (SulfurCube) (Object) this;
		if (self.isPrimed() && self.getFuse() <= 1) {
			GeneFarm.sealBlock(self);
		}
	}
}
