package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets the owner teleport genes change the distance from which a tame mob teleports to its owner.
 */
@Mixin(TamableAnimal.class)
public abstract class TamableAnimalMixin {
	@Inject(method = "shouldTryTeleportToOwner", at = @At("RETURN"), cancellable = true)
	private void originofspawns$ownerTeleport(CallbackInfoReturnable<Boolean> info) {
		TamableAnimal self = (TamableAnimal) (Object) this;
		LivingEntity owner = self.getOwner();
		if (owner == null) {
			return;
		}
		GeneEffects.of(self).filter(GeneEffect.OwnerTeleport.class::isInstance).map(GeneEffect.OwnerTeleport.class::cast)
				.mapToDouble(GeneEffect.OwnerTeleport::blocks).min()
				.ifPresent(blocks -> info.setReturnValue(self.distanceToSqr(owner) >= blocks * blocks));
	}
}
