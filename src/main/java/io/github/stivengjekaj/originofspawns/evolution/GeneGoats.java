package io.github.stivengjekaj.originofspawns.evolution;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;

import net.minecraft.world.entity.Mob;

/**
 * The genes of the ram of a goat.
 */
public final class GeneGoats {
	private GeneGoats() {
	}

	/**
	 * Returns the product of the charge push multipliers of the mob. A mob with no such gene gives 1.
	 */
	public static double pushMultiplier(Mob mob) {
		return GeneEffects.of(mob).filter(GeneEffect.ChargePush.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.ChargePush) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
	}
}
