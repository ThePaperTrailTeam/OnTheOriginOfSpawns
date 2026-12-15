package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneWild;

import net.minecraft.world.entity.animal.fish.Pufferfish;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * The puff genes of a pufferfish change the range at which it puffs up.
 */
@Mixin(targets = "net.minecraft.world.entity.animal.fish.Pufferfish$PufferfishPuffGoal")
public abstract class PufferfishPuffGoalMixin {
	@Shadow
	@Final
	private Pufferfish fish;

	@ModifyArg(method = "canUse", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/phys/AABB;inflate(D)Lnet/minecraft/world/phys/AABB;"))
	private double originofspawns$puffRange(double range) {
		return GeneWild.puffRange(fish, range);
	}
}
