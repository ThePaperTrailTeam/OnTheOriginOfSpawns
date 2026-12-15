package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.Parasites;

import net.minecraft.world.entity.monster.illager.SpellcasterIllager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * An Ague makes the casts of an illager 10% slower.
 */
@Mixin(SpellcasterIllager.class)
public abstract class SpellcasterIllagerMixin {
	@Inject(method = "getSpellCastingTime", at = @At("RETURN"), cancellable = true)
	private void originofspawns$ague(CallbackInfoReturnable<Integer> info) {
		info.setReturnValue(Parasites.castTicks((SpellcasterIllager) (Object) this, info.getReturnValueI()));
	}
}
