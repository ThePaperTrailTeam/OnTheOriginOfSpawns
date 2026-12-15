package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneBoss;

import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonSittingPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingScanningPhase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * The sit time genes of the ender dragon make it look for a target longer while it sits on the portal.
 */
@Mixin(DragonSittingScanningPhase.class)
public abstract class DragonSittingScanningPhaseMixin extends AbstractDragonSittingPhase {
	protected DragonSittingScanningPhaseMixin(EnderDragon dragon) {
		super(dragon);
	}

	@ModifyConstant(method = "doServerTick", constant = @Constant(intValue = 100))
	private int originofspawns$sitTime(int vanilla) {
		return Math.max(1, vanilla + GeneBoss.sitExtraTicks(dragon));
	}
}
