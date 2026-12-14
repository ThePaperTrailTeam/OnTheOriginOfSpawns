package io.github.stivengjekaj.originofspawns.evolution;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;

import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/**
 * The genes of the anger of a neutral mob, such as the zombified piglin: how far its anger reaches, how long it
 * lasts, and the anger after the death of a player.
 */
public final class GeneAnger {
	private GeneAnger() {
	}

	/**
	 * Returns the product of the anger range multipliers of the mob. A mob with no such gene gives 1.
	 */
	public static double rangeMultiplier(Mob mob) {
		return GeneEffects.of(mob).filter(GeneEffect.AngerRange.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.AngerRange) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
	}

	/**
	 * Returns the product of the anger time multipliers of the mob. A mob with no such gene gives 1.
	 */
	public static double timeMultiplier(Mob mob) {
		return GeneEffects.of(mob).filter(GeneEffect.AngerTime.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.AngerTime) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
	}

	/**
	 * Keeps the anger of the mob at a player that died, for the longest time of its genes.
	 *
	 * @return true if the mob stays angry, so the vanilla rule does not forgive the player
	 */
	public static boolean rememberDeadPlayer(Mob mob, Player player) {
		if (!(mob instanceof NeutralMob neutral)) {
			return false;
		}
		EntityReference<LivingEntity> angry = neutral.getPersistentAngerTarget();
		var seconds = GeneEffects.of(mob).filter(GeneEffect.AngerAfterDeath.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.AngerAfterDeath) effect).seconds()).max();
		if (angry == null || !angry.matches(player) || seconds.isEmpty()) {
			return false;
		}
		// The mob forgets the dead body as a target, and it finds the player again by the anger when it comes back.
		mob.setTarget(null);
		neutral.setTimeToRemainAngry(Math.round(seconds.getAsDouble() * 20.0));
		return true;
	}

	/**
	 * The largest anger range multiplier that a gene can have.
	 */
	private static final double MAX_RANGE_MULTIPLIER = 8.0;

	/**
	 * Calls the adults with an anger range gene to a baby that something hurt, as the vanilla polar bear cub calls
	 * the adults near it. The vanilla call reaches the follow range of the baby, times the anger range genes of the
	 * baby. An adult with a larger anger range multiplier hears the call from that much farther. The adults that the
	 * vanilla call already reached have a target, so they do not change.
	 *
	 * @param base the vanilla range of the call: the follow range of the baby
	 * @return the number of adults that the longer call reached
	 */
	public static int alertKeepers(Mob baby, LivingEntity attacker, double base) {
		double babyMultiplier = rangeMultiplier(baby);
		AABB search = AABB.unitCubeFromLowerCorner(baby.position()).inflate(base * MAX_RANGE_MULTIPLIER, 10.0,
				base * MAX_RANGE_MULTIPLIER);
		int called = 0;
		for (Mob other : baby.level().getEntitiesOfClass(baby.getClass(), search, EntitySelector.NO_SPECTATORS)) {
			double multiplier = rangeMultiplier(other);
			if (other == baby || other.isBaby() || other.getTarget() != null || other.isAlliedTo(attacker)
					|| multiplier <= babyMultiplier) {
				continue;
			}
			double reach = base * multiplier;
			if (AABB.unitCubeFromLowerCorner(baby.position()).inflate(reach, 10.0, reach).intersects(other.getBoundingBox())) {
				other.setTarget(attacker);
				called++;
			}
		}
		return called;
	}
}
