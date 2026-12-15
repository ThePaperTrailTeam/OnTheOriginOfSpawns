package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets an egg of a chicken with the egg hatch gene hatch a chick with its own chance.
 */
@Mixin(ThrownEgg.class)
public abstract class ThrownEggMixin {
	@WrapOperation(method = "onHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 0))
	private int originofspawns$hatch(RandomSource random, int bound, Operation<Integer> original) {
		return bound == 8 ? GeneFarm.hatchRoll(((ThrownEgg) (Object) this).getItem(), random, bound) : original.call(random, bound);
	}
}
