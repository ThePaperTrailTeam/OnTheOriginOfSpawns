package io.github.stivengjekaj.originofspawns.evolution;

import java.util.List;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * The gene effects of the bosses: the elder guardian, the wither, the warden, and the ender dragon.
 */
public final class GeneBoss {
	/**
	 * The vanilla curse of an elder guardian: each 1200 ticks, in 50 blocks.
	 */
	public static final int VANILLA_CURSE_TICKS = 1200;

	private GeneBoss() {
	}

	private static <T extends GeneEffect> List<T> effects(Mob mob, Class<T> type) {
		return GeneEffects.of(mob).filter(type::isInstance).map(type::cast).toList();
	}

	/**
	 * Returns the ticks between two curses of the elder guardian, by its curse genes.
	 */
	public static int curseTicks(Mob elder, int vanilla) {
		return effects(elder, GeneEffect.Curse.class).stream().filter(curse -> curse.intervalSeconds() > 0.0F)
				.mapToInt(curse -> Math.max(20, Math.round(curse.intervalSeconds() * 20.0F))).min().orElse(vanilla);
	}

	/**
	 * Returns the range of the curse of the elder guardian, by its curse genes.
	 */
	public static double curseRadius(Mob elder, double vanilla) {
		return effects(elder, GeneEffect.Curse.class).stream().mapToDouble(GeneEffect.Curse::radius)
				.filter(radius -> radius > 0.0).max().orElse(vanilla);
	}

	/**
	 * Gives the extra effects of the curse genes to the players that the curse reached.
	 */
	public static void onCurse(Mob elder, List<ServerPlayer> players) {
		for (GeneEffect.Curse curse : effects(elder, GeneEffect.Curse.class)) {
			curse.effect().ifPresent(effect -> players.forEach(player -> player.addEffect(
					new MobEffectInstance(effect, Math.round(curse.seconds() * 20.0F)), elder)));
		}
	}

	/**
	 * Runs the boss effects that act each second.
	 */
	public static void everySecond(Mob mob, ServerLevel level) {
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			switch (effect) {
				case GeneEffect.SpikeReach reach -> spikeReach(mob, level, reach);
				case GeneEffect.SpikeVolley volley when level.getGameTime() % Math.max(20, Math.round(volley.intervalSeconds()
						* 20.0F)) < 20L -> spikeVolley(mob, level, volley);
				case GeneEffect.BubbleSnare snare when mob.getTarget() != null && mob.getTarget().isInWater()
						&& level.getGameTime() % Math.max(20, Math.round(snare.intervalSeconds() * 20.0F)) < 20L ->
						mob.getTarget().setAttached(ModAttachments.SNARED_UNTIL,
								level.getGameTime() + Math.round(snare.seconds() * 20.0F));
				default -> {
				}
			}
		}
	}

	/**
	 * Hurts the players in the radius of the spikes, with the damage of the spikes.
	 *
	 * @return the number of players that the spikes hurt
	 */
	public static int spikeReach(Mob mob, ServerLevel level, GeneEffect.SpikeReach reach) {
		int hurt = 0;
		float damage = GeneBehaviors.spikeDamage(mob, 2.0F);
		for (Player player : level.getEntitiesOfClass(Player.class, mob.getBoundingBox().inflate(reach.radius()),
				player -> !player.isCreative() && !player.isSpectator())) {
			if (player.hurtServer(level, level.damageSources().thorns(mob), damage)) {
				hurt++;
			}
		}
		return hurt;
	}

	/**
	 * Shoots spikes at the nearest player in the range.
	 *
	 * @return the number of spikes
	 */
	public static int spikeVolley(Mob mob, ServerLevel level, GeneEffect.SpikeVolley volley) {
		Player target = level.getNearestPlayer(mob.getX(), mob.getY(), mob.getZ(), volley.range(),
				player -> !((Player) player).isCreative() && !player.isSpectator());
		if (target == null) {
			return 0;
		}
		for (int i = 0; i < volley.count(); i++) {
			var spike = new net.minecraft.world.entity.projectile.arrow.Arrow(level, mob,
					new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW), null);
			spike.pickup = net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup.DISALLOWED;
			Vec3 to = target.getEyePosition().subtract(spike.position());
			spike.shoot(to.x, to.y, to.z, 1.6F, 6.0F);
			// An arrow does its base damage times its speed.
			spike.setBaseDamage(volley.damage() / 1.6);
			level.addFreshEntity(spike);
		}
		return volley.count();
	}

	/**
	 * Pulls a snared player down, each tick of the snare.
	 */
	public static void snareTick(LivingEntity entity) {
		Long until = entity.getAttached(ModAttachments.SNARED_UNTIL);
		if (until == null) {
			return;
		}
		if (entity.level().getGameTime() > until || !entity.isInWater()) {
			entity.removeAttached(ModAttachments.SNARED_UNTIL);
			return;
		}
		entity.setDeltaMovement(entity.getDeltaMovement().x, Math.min(entity.getDeltaMovement().y, -0.3),
				entity.getDeltaMovement().z);
		if (entity instanceof ServerPlayer player) {
			// The client moves a player, so the server sends it the new push.
			player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(player));
		} else {
			entity.needsSync = true;
		}
	}

	/**
	 * Returns the damage that the victim takes, by the ally shield genes of the mobs near it.
	 */
	public static float allyShield(LivingEntity victim, float amount) {
		if (!(victim instanceof Mob)) {
			return amount;
		}
		float result = amount;
		for (Mob guard : victim.level().getEntitiesOfClass(Mob.class, victim.getBoundingBox().inflate(64.0),
				other -> other != victim && other.isAlive() && other.hasAttached(ModAttachments.GENES))) {
			for (GeneEffect.AllyShield shield : effects(guard, GeneEffect.AllyShield.class)) {
				if (shield.mobs().contains(victim.getType().builtInRegistryHolder()) && guard.distanceTo(victim) <= shield.radius()) {
					result *= shield.multiplier();
				}
			}
		}
		return result;
	}

	/**
	 * Calls the mobs of the call at health genes one time, when the health of the mob falls under the threshold.
	 *
	 * @return the number of mobs that came
	 */
	public static int callAtHealth(Mob mob, ServerLevel level, DamageSource source) {
		int came = 0;
		for (GeneEffect.CallAtHealth call : effects(mob, GeneEffect.CallAtHealth.class)) {
			if (mob.getAttachedOrElse(ModAttachments.HEALTH_CALLED, false)
					|| mob.getHealth() >= mob.getMaxHealth() * call.threshold()) {
				continue;
			}
			mob.setAttached(ModAttachments.HEALTH_CALLED, true);
			LivingEntity attacker = source.getEntity() instanceof LivingEntity living ? living : mob.getTarget();
			List<Mob> near = level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(32.0),
					other -> other != mob && other.isAlive() && other.getType().builtInRegistryHolder() == call.mob());
			for (Mob ally : near.subList(0, Math.min(call.count(), near.size()))) {
				ally.getNavigation().moveTo(mob, 1.2);
				if (attacker != null) {
					ally.setTarget(attacker);
				}
				came++;
			}
			while (came < call.count()) {
				var created = call.mob().value().create(level, EntitySpawnReason.REINFORCEMENT);
				if (!(created instanceof Mob ally)) {
					break;
				}
				ally.snapTo(mob.getX() + mob.getRandom().nextInt(5) - 2, mob.getY(), mob.getZ() + mob.getRandom().nextInt(5) - 2,
						mob.getYRot(), 0.0F);
				level.addFreshEntity(ally);
				if (attacker != null) {
					ally.setTarget(attacker);
				}
				came++;
			}
		}
		return came;
	}
}
