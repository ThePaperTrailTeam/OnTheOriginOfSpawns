package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.sensing.VillagerHostilesSensor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The flee range genes of a villager change the distance at which it runs from zombies and raiders.
 */
@Mixin(VillagerHostilesSensor.class)
public abstract class VillagerHostilesSensorMixin {
	@ModifyReturnValue(method = "isClose", at = @At("RETURN"))
	private boolean originofspawns$fleeRange(boolean close, LivingEntity body, LivingEntity mob,
			@Local float distThreshold) {
		if (!close || !(body instanceof Mob villager)) {
			return close;
		}
		return GeneBehaviors.flees(villager, mob.getClass(), distThreshold, mob);
	}
}
