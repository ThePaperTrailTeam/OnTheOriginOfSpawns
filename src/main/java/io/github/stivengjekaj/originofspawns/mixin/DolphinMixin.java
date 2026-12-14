package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;

import net.minecraft.world.entity.animal.dolphin.Dolphin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Lets the genes of a dolphin change its swim.
 */
@Mixin(Dolphin.class)
public abstract class DolphinMixin {
	/**
	 * Each swim speed gene multiplies the push of the dolphin in water. The dolphin has its own swim, so the rule of
	 * the other mobs does not reach it.
	 */
	@ModifyArg(method = "travelInWater", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/dolphin/Dolphin;moveRelative(FLnet/minecraft/world/phys/Vec3;)V"),
			index = 0)
	private float originofspawns$swimSpeed(float speed) {
		float result = speed;
		for (GeneEffect effect : GeneEffects.of((Dolphin) (Object) this).toList()) {
			if (effect instanceof GeneEffect.SwimSpeed swim) {
				result *= swim.multiplier();
			}
		}
		return result;
	}
}
