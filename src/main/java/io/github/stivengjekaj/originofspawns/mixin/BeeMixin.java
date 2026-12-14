package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.bee.Bee;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets the genes of a bee change its sting and its anger.
 */
@Mixin(Bee.class)
public abstract class BeeMixin {
	/**
	 * The bee has its own sting in place of the melee attack of a mob, so the hit genes act here.
	 */
	@Inject(method = "doHurtTarget", at = @At("RETURN"))
	private void originofspawns$stingHit(ServerLevel level, Entity target, CallbackInfoReturnable<Boolean> info) {
		if (info.getReturnValueZ()) {
			GeneCombat.onMeleeHit((Bee) (Object) this, target);
		}
	}
}
