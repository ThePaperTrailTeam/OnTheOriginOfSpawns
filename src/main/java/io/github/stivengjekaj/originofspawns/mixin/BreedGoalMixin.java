package io.github.stivengjekaj.originofspawns.mixin;

import java.util.List;

import io.github.stivengjekaj.originofspawns.evolution.DisplayGenes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.animal.Animal;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets an animal in love pick its partner by the display genes and the family genes of the partners in 8 blocks.
 * With one partner, the vanilla choice stays.
 */
@Mixin(BreedGoal.class)
public abstract class BreedGoalMixin {
	@Shadow
	@Final
	protected Animal animal;

	@Shadow
	@Final
	private Class<? extends Animal> partnerClass;

	@Shadow
	@Final
	protected ServerLevel level;

	@Inject(method = "getFreePartner", at = @At("RETURN"), cancellable = true)
	private void originofspawns$pickByDisplay(CallbackInfoReturnable<Animal> info) {
		if (info.getReturnValue() == null) {
			return;
		}
		List<? extends Animal> partners = level.getEntitiesOfClass(partnerClass, animal.getBoundingBox().inflate(8.0),
				other -> other != animal && animal.canMate(other));
		if (partners.size() >= 2) {
			info.setReturnValue(DisplayGenes.pick(animal, partners));
		}
	}
}
