package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import io.github.stivengjekaj.originofspawns.evolution.GeneBoss;

import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonHoldingPatternPhase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The strafe genes of the ender dragon change how often it starts to strafe a player.
 */
@Mixin(DragonHoldingPatternPhase.class)
public abstract class DragonHoldingPatternPhaseMixin extends AbstractDragonPhaseInstance {
	protected DragonHoldingPatternPhaseMixin(EnderDragon dragon) {
		super(dragon);
	}

	@ModifyExpressionValue(method = "findNewTarget", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 1))
	private int originofspawns$strafeByDistance(int roll) {
		return GeneBoss.strafeRoll(dragon, roll);
	}

	@ModifyExpressionValue(method = "findNewTarget", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 2))
	private int originofspawns$strafeByCrystals(int roll) {
		return GeneBoss.strafeRoll(dragon, roll);
	}
}
