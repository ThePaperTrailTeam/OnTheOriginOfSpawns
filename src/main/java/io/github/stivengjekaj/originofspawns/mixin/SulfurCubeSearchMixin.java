package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.world.entity.monster.cubemob.SulfurCube;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Lets the item search genes of a sulfur cube change the range of its search for block items.
 */
@Mixin(targets = "net.minecraft.world.entity.monster.cubemob.SulfurCube$SulfurCubeSearchForItemsGoal")
public abstract class SulfurCubeSearchMixin {
	@Shadow
	@Final
	private SulfurCube sulfurCube;

	@ModifyConstant(method = "canUse", constant = @Constant(doubleValue = 8.0))
	private double originofspawns$searchRange(double range) {
		return range * GeneBehaviors.itemSearchMultiplier(sulfurCube);
	}
}
