package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.Breeding;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.animal.Animal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Records the two parents of the eggs that a turtle carries after it breeds, and lets the breed home genes move the home
 * beach.
 */
@Mixin(targets = "net.minecraft.world.entity.animal.turtle.Turtle$TurtleBreedGoal")
public abstract class TurtleBreedGoalMixin extends BreedGoal {
	private TurtleBreedGoalMixin(Animal animal, double speedModifier) {
		super(animal, speedModifier);
	}

	@Inject(method = "breed", at = @At("HEAD"))
	private void originofspawns$recordEggParents(CallbackInfo info) {
		if (partner != null) {
			animal.setAttached(ModAttachments.EGG_PARENTS, Breeding.Parents.ofEgg(animal, partner));
			io.github.stivengjekaj.originofspawns.evolution.GeneFarm.onTurtlesBred(animal, partner);
		}
	}
}
