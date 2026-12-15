package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.world.entity.animal.fish.WaterAnimal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * The dry rate genes of a fish or a squid change how long it lives out of water.
 */
@Mixin(WaterAnimal.class)
public abstract class WaterAnimalMixin {
	@ModifyArg(method = "handleAirSupply", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/fish/WaterAnimal;setAirSupply(I)V", ordinal = 0))
	private int originofspawns$dryRate(int air) {
		WaterAnimal self = (WaterAnimal) (Object) this;
		return io.github.stivengjekaj.originofspawns.evolution.Parasites.dryAir(self, GeneBehaviors.dryAir(self, air));
	}
}
