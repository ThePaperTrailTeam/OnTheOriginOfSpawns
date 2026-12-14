package io.github.stivengjekaj.originofspawns.evolution;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import java.util.OptionalDouble;
import java.util.UUID;

import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;

import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
	 * Returns true if the mob has a fight back gene: it fights as an aggressive panda, with any personality.
	 */
	public static boolean fightsBack(Mob mob) {
		return GeneEffects.of(mob).anyMatch(GeneEffect.FightBack.class::isInstance);
	}

	/**
	 * Returns the longest time in seconds of the anger after death genes of the mob, or nothing if it has none.
	 */
	private static OptionalDouble afterDeathSeconds(Mob mob) {
		return GeneEffects.of(mob).filter(GeneEffect.AngerAfterDeath.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.AngerAfterDeath) effect).seconds()).max();
	}

	/**
	 * The anger of a mob that is not a neutral mob at a player that died.
	 *
	 * @param player the UUID of the player
	 * @param until the game time when the mob forgets the player
	 */
	public record Grudge(UUID player, long until) {
		public static final Codec<Grudge> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				UUIDUtil.CODEC.fieldOf("player").forGetter(Grudge::player),
				Codec.LONG.fieldOf("until").forGetter(Grudge::until)
		).apply(instance, Grudge::new));
	}

	/**
	 * The distance from a dead player in which the mobs remember the player, as the vanilla neutral mobs.
	 */
	private static final double GRUDGE_REACH = 32.0;

	/**
	 * Gives a grudge to each mob near a dead player that is not a neutral mob, fights the player, and has an anger
	 * after death gene. Such a mob, for example a dolphin, has no anger timer, so the neutral mob rule does not reach
	 * it.
	 *
	 * @return the number of mobs that got a grudge
	 */
	public static int onPlayerDeath(ServerLevel level, Player player) {
		AABB area = AABB.unitCubeFromLowerCorner(player.position()).inflate(GRUDGE_REACH, 10.0, GRUDGE_REACH);
		int count = 0;
		for (Mob mob : level.getEntitiesOfClass(Mob.class, area, EntitySelector.NO_SPECTATORS)) {
			if (mob instanceof NeutralMob || (mob.getTarget() != player && mob.getLastHurtByMob() != player)) {
				continue;
			}
			OptionalDouble seconds = afterDeathSeconds(mob);
			if (seconds.isEmpty()) {
				continue;
			}
			// The mob forgets the dead body as a target, and it finds the player again by the grudge.
			mob.setTarget(null);
			mob.setAttached(ModAttachments.GRUDGE, new Grudge(player.getUUID(),
					level.getGameTime() + Math.round(seconds.getAsDouble() * 20.0)));
			count++;
		}
		return count;
	}

	/**
	 * Makes a mob with a grudge attack the player again when it sees the player in its follow range. The mob forgets
	 * the player when the grudge ends, or when the player goes out of the follow range.
	 */
	public static void tickGrudge(Mob mob, ServerLevel level) {
		Grudge grudge = mob.getAttached(ModAttachments.GRUDGE);
		if (grudge == null) {
			return;
		}
		Player player = level.getPlayerByUUID(grudge.player());
		boolean chases = player != null && mob.getTarget() == player;
		if (level.getGameTime() >= grudge.until()) {
			mob.removeAttached(ModAttachments.GRUDGE);
			if (chases && mob.getLastHurtByMob() != player) {
				mob.setTarget(null);
			}
			return;
		}
		if (player == null || !player.isAlive() || !EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)
				|| !mob.canAttack(player)) {
			return;
		}
		double range = mob.getAttributeValue(Attributes.FOLLOW_RANGE);
		boolean near = mob.distanceToSqr(player) <= range * range;
		if (chases && !near && mob.getLastHurtByMob() != player) {
			mob.setTarget(null);
		} else if (mob.getTarget() == null && near && mob.hasLineOfSight(player)) {
			mob.setTarget(player);
		}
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
