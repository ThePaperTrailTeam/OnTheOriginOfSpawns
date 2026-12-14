package io.github.stivengjekaj.originofspawns.evolution;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/**
 * The genes of the ram of a goat, its push, its lift, its cooldown, and its range, and of its long jump.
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

	/**
	 * Returns the product of the charge rate multipliers of the mob. A mob with no such gene gives 1.
	 */
	public static double rateMultiplier(Mob mob) {
		return GeneEffects.of(mob).filter(GeneEffect.ChargeRate.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.ChargeRate) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
	}

	/**
	 * Returns the product of the charge range multipliers of the mob. A mob with no such gene gives 1.
	 */
	public static double rangeMultiplier(Mob mob) {
		return GeneEffects.of(mob).filter(GeneEffect.ChargeRange.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.ChargeRange) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
	}

	/**
	 * Returns the time until the next ram after the charge rate genes. The time is at least 1 tick.
	 */
	public static int cooldown(Mob mob, int ticks) {
		return Math.max(1, (int) Math.round(ticks / rateMultiplier(mob)));
	}

	/**
	 * Throws the target of a ram up, by the largest charge lift gene of the mob. A speed up of v takes an entity about
	 * v * v / (2 * 0.08) blocks high.
	 *
	 * @return true if the target goes up
	 */
	public static boolean lift(Mob mob, LivingEntity target) {
		var blocks = GeneEffects.of(mob).filter(GeneEffect.ChargeLift.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.ChargeLift) effect).blocks()).max();
		if (blocks.isEmpty()) {
			return false;
		}
		Vec3 motion = target.getDeltaMovement();
		target.setDeltaMovement(motion.x, Math.max(motion.y, Math.sqrt(2.0 * 0.08 * blocks.getAsDouble())), motion.z);
		target.needsSync = true;
		return true;
	}

	/**
	 * Returns the blocks that a long jump reaches, after the jump strength of the mob. A mob that jumps 30% higher than
	 * its vanilla jump also looks 30% farther for the place of its long jump.
	 */
	public static int jumpReach(Mob mob, int blocks) {
		var jump = mob.getAttribute(Attributes.JUMP_STRENGTH);
		if (jump == null || jump.getBaseValue() <= 0.0) {
			return blocks;
		}
		return (int) Math.round(blocks * jump.getValue() / jump.getBaseValue());
	}
}
