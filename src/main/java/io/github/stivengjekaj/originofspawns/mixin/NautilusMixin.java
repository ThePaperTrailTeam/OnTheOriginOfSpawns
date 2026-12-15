package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.world.entity.animal.nautilus.Nautilus;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Lets the breath genes of a nautilus make it hold its breath longer out of water.
 */
@Mixin(Nautilus.class)
public abstract class NautilusMixin {
	@ModifyArg(method = "handleAirSupply", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/nautilus/Nautilus;setAirSupply(I)V", ordinal = 0))
	private int originofspawns$breath(int air) {
		return GeneBehaviors.breathAir((Nautilus) (Object) this, air);
	}
}
