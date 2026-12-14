package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;

import net.minecraft.world.entity.animal.dolphin.Dolphin;

import org.spongepowered.asm.mixin.Mixin;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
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

	/**
	 * Returns the product of the air time multipliers of the dolphin. A dolphin with no such gene gives 1.
	 */
	private double originofspawns$airTime() {
		return GeneEffects.of((Dolphin) (Object) this).filter(GeneEffect.AirTime.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.AirTime) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
	}

	/**
	 * The air time genes make the dolphin stay under water longer. It loses one air each tick, so more air is more
	 * time.
	 */
	@ModifyReturnValue(method = "getMaxAirSupply", at = @At("RETURN"))
	private int originofspawns$maxAir(int air) {
		return (int) Math.round(air * originofspawns$airTime());
	}

	/**
	 * The air time genes make the dolphin stay on land longer before it dries out. The water fills the moistness to
	 * this level, and the dolphin loses one each tick on land.
	 */
	@ModifyConstant(method = "tick", constant = @Constant(intValue = 2400))
	private int originofspawns$moistness(int moistness) {
		return (int) Math.round(moistness * originofspawns$airTime());
	}
}
