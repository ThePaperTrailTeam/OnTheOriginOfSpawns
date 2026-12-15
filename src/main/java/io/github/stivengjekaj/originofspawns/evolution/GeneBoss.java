package io.github.stivengjekaj.originofspawns.evolution;

import java.util.List;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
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
		if (mob instanceof net.minecraft.world.entity.monster.warden.Warden warden) {
			wardenSecond(warden, level);
		}
		if (mob instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon dragon) {
			dragonSecond(dragon, level);
		}
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			switch (effect) {
				case GeneEffect.SpikeReach reach -> spikeReach(mob, level, reach);
				case GeneEffect.SpikeVolley volley when level.getGameTime() % Math.max(20, Math.round(volley.intervalSeconds()
						* 20.0F)) < 20L -> spikeVolley(mob, level, volley);
				case GeneEffect.BubbleSnare snare when mob.getTarget() != null && mob.getTarget().isInWater()
						&& level.getGameTime() % Math.max(20, Math.round(snare.intervalSeconds() * 20.0F)) < 20L ->
						mob.getTarget().setAttached(ModAttachments.SNARED_UNTIL,
								level.getGameTime() + Math.round(snare.seconds() * 20.0F));
				case GeneEffect.BoneCommand command -> boneCommand(mob, level, command);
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

	/**
	 * The health fractions of the summon steps, in the order of the bits of {@link ModAttachments#SUMMON_STEPS}.
	 */
	private static final float[] SUMMON_FRACTIONS = {0.75F, 0.5F, 0.25F};

	/**
	 * The charges that go on now, by the wither that charges.
	 */
	private static final java.util.Map<Mob, Charge> CHARGES = new java.util.WeakHashMap<>();

	private record Charge(Vec3 direction, int ticksLeft, float damage, boolean hit) {
	}

	/**
	 * Returns the product of the skull rates of the wither.
	 */
	public static float skullRate(Mob wither) {
		float rate = 1.0F;
		for (GeneEffect.SkullVolley volley : effects(wither, GeneEffect.SkullVolley.class)) {
			rate *= volley.rate();
		}
		return rate;
	}

	/**
	 * Returns the number of extra skulls that each head of the wither shoots in a volley.
	 */
	public static int extraSkulls(Mob wither) {
		return effects(wither, GeneEffect.SkullVolley.class).stream().mapToInt(GeneEffect.SkullVolley::extra).sum();
	}

	/**
	 * Returns the new tick of the next shot of a side head. The rate genes make the wait shorter.
	 */
	public static int nextHeadUpdate(Mob wither, int tickCount, int next) {
		float rate = skullRate(wither);
		if (rate == 1.0F || next <= tickCount) {
			return next;
		}
		return tickCount + Math.max(1, Math.round((next - tickCount) / rate));
	}

	private static List<GeneEffect.Skulls> skulls(Entity owner) {
		return owner instanceof Mob mob ? effects(mob, GeneEffect.Skulls.class).stream()
				.filter(skulls -> GeneCombat.test(mob, skulls.when())).toList() : List.of();
	}

	/**
	 * Returns the damage of a skull of the owner, by its skulls genes.
	 */
	public static float skullDamage(Entity owner, float vanilla) {
		float result = vanilla;
		for (GeneEffect.Skulls skulls : skulls(owner)) {
			result *= skulls.damage();
		}
		return result;
	}

	/**
	 * Returns the explosion power of a skull of the owner, by its skulls genes.
	 */
	public static float skullBlast(Entity owner, float vanilla) {
		float result = vanilla;
		for (GeneEffect.Skulls skulls : skulls(owner)) {
			result *= skulls.blast();
		}
		return result;
	}

	/**
	 * Returns the ticks of the Wither effect of a skull of the owner, by its skulls genes.
	 */
	public static int skullWitherTicks(Entity owner, int vanilla) {
		float result = vanilla;
		for (GeneEffect.Skulls skulls : skulls(owner)) {
			result *= skulls.witherDuration();
		}
		return Math.round(result);
	}

	/**
	 * Returns the amplifier of the Wither effect of a skull of the owner, by its skulls genes.
	 */
	public static int skullWitherAmplifier(Entity owner, int vanilla) {
		return vanilla + skulls(owner).stream().mapToInt(GeneEffect.Skulls::extraAmplifier).sum();
	}

	/**
	 * Returns true if the wither has its wither armor, by its armor threshold genes.
	 */
	public static boolean armored(Mob wither, boolean vanilla) {
		float threshold = (float) effects(wither, GeneEffect.ArmorThreshold.class).stream()
				.mapToDouble(GeneEffect.ArmorThreshold::threshold).max().orElse(-1.0);
		return threshold < 0.0F ? vanilla : vanilla || wither.getHealth() <= wither.getMaxHealth() * threshold;
	}

	/**
	 * Returns the power of the spawn explosion of the wither, by its quake genes.
	 */
	public static float spawnPower(Mob wither, float vanilla) {
		return (float) effects(wither, GeneEffect.Quake.class).stream().mapToDouble(GeneEffect.Quake::spawnPower)
				.max().orElse(vanilla);
	}

	/**
	 * Returns the power of the explosion of the wither when it gets its armor, or 0 for no explosion.
	 */
	public static float armorPower(Mob wither) {
		return (float) effects(wither, GeneEffect.Quake.class).stream().mapToDouble(GeneEffect.Quake::armorPower)
				.max().orElse(0.0);
	}

	/**
	 * Makes the wither explode when it gets its armor, by its quake genes.
	 */
	public static void onArmor(Mob wither, ServerLevel level) {
		float power = armorPower(wither);
		if (power > 0.0F) {
			level.explode(wither, wither.getX(), wither.getEyeY(), wither.getZ(), power, false,
					net.minecraft.world.level.Level.ExplosionInteraction.MOB);
		}
	}

	/**
	 * Returns true if the heal of the wither in this second occurs, by its heal interval genes.
	 */
	public static boolean healsNow(Mob wither, int tickCount) {
		int seconds = Math.max(1, Math.round(GeneWild.healTicks(wither, 20) / 20.0F));
		return (tickCount / 20) % seconds == 0;
	}

	/**
	 * Starts a charge of the wither at its target, by its rending charge genes. The wither must have its armor.
	 *
	 * @return true if a charge starts
	 */
	public static boolean startCharge(Mob wither, boolean armored) {
		LivingEntity target = wither.getTarget();
		if (!armored || target == null || !target.isAlive() || CHARGES.containsKey(wither)) {
			return false;
		}
		for (GeneEffect.RendingCharge charge : effects(wither, GeneEffect.RendingCharge.class)) {
			if (GeneCombat.ready(wither, charge, charge.intervalSeconds())) {
				GeneCombat.startCooldown(wither, charge);
				Vec3 to = target.getBoundingBox().getCenter().subtract(wither.getBoundingBox().getCenter());
				if (to.lengthSqr() < 1.0E-6) {
					return false;
				}
				CHARGES.put(wither, new Charge(to.normalize(), 20, charge.damage(), false));
				return true;
			}
		}
		return false;
	}

	/**
	 * Moves a charging wither one tick: it flies fast, breaks the blocks in its path, and hits one time.
	 */
	public static void chargeTick(Mob wither, ServerLevel level) {
		Charge charge = CHARGES.get(wither);
		if (charge == null) {
			return;
		}
		wither.setDeltaMovement(charge.direction().scale(1.2));
		wither.needsSync = true;
		if (level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING)) {
			var box = wither.getBoundingBox().move(charge.direction()).inflate(0.5);
			for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(
					net.minecraft.util.Mth.floor(box.minX), net.minecraft.util.Mth.floor(box.minY), net.minecraft.util.Mth.floor(box.minZ),
					net.minecraft.util.Mth.floor(box.maxX), net.minecraft.util.Mth.floor(box.maxY), net.minecraft.util.Mth.floor(box.maxZ))) {
				if (net.minecraft.world.entity.boss.wither.WitherBoss.canDestroy(level.getBlockState(pos))) {
					level.destroyBlock(pos, true, wither);
				}
			}
		}
		boolean hit = charge.hit();
		if (!hit) {
			for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, wither.getBoundingBox().inflate(0.5),
					other -> other != wither && other.isAlive() && other == wither.getTarget())) {
				hit = victim.hurtServer(level, level.damageSources().mobAttack(wither), charge.damage()) || hit;
			}
		}
		if (charge.ticksLeft() <= 1 || hit) {
			CHARGES.remove(wither);
		} else {
			CHARGES.put(wither, new Charge(charge.direction(), charge.ticksLeft() - 1, charge.damage(), hit));
		}
	}

	/**
	 * Returns true if the wither charges now.
	 */
	public static boolean charging(Mob wither) {
		return CHARGES.containsKey(wither);
	}

	/**
	 * Summons the mobs of the summon at health genes at each health step that the mob passed, one time for each step.
	 *
	 * @return the number of mobs that the genes summoned
	 */
	public static int summonAtHealth(Mob mob, ServerLevel level, DamageSource source) {
		List<GeneEffect.SummonAtHealth> summons = effects(mob, GeneEffect.SummonAtHealth.class);
		if (summons.isEmpty()) {
			return 0;
		}
		int done = mob.getAttachedOrElse(ModAttachments.SUMMON_STEPS, 0);
		LivingEntity attacker = source.getEntity() instanceof LivingEntity living ? living : mob.getTarget();
		int summoned = 0;
		for (int step = 0; step < SUMMON_FRACTIONS.length; step++) {
			if ((done & (1 << step)) != 0 || mob.getHealth() >= mob.getMaxHealth() * SUMMON_FRACTIONS[step]) {
				continue;
			}
			done |= 1 << step;
			for (GeneEffect.SummonAtHealth summon : summons) {
				if (!summonStep(summon.steps(), step)) {
					continue;
				}
				for (int i = 0; i < summon.count(); i++) {
					if (!(summon.mob().value().create(level, EntitySpawnReason.REINFORCEMENT) instanceof Mob ally)) {
						break;
					}
					ally.snapTo(mob.getX() + mob.getRandom().nextInt(5) - 2, mob.getY(), mob.getZ() + mob.getRandom().nextInt(5) - 2,
							mob.getYRot(), 0.0F);
					level.addFreshEntity(ally);
					if (attacker != null && attacker != ally) {
						ally.setTarget(attacker);
					}
					summoned++;
				}
			}
		}
		mob.setAttached(ModAttachments.SUMMON_STEPS, done);
		return summoned;
	}

	/**
	 * Returns true if a gene with this number of steps summons at the step: 1 step is 50%, 2 steps are 50% and 25%, and
	 * 3 steps are 75%, 50%, and 25%.
	 */
	private static boolean summonStep(int steps, int step) {
		return switch (steps) {
			case 1 -> step == 1;
			case 2 -> step >= 1;
			default -> true;
		};
	}

	/**
	 * Gives Strength and Resistance to the mobs of the bone command genes near the mob, and sends them at its target.
	 *
	 * @return the number of mobs that obey
	 */
	public static int boneCommand(Mob mob, ServerLevel level, GeneEffect.BoneCommand command) {
		int obey = 0;
		LivingEntity target = mob.getTarget();
		for (Mob ally : level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(command.radius()),
				other -> other != mob && other.isAlive() && command.mobs().contains(other.getType().builtInRegistryHolder()))) {
			ally.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.STRENGTH, 60, 0), mob);
			ally.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 60, 0), mob);
			if (target != null && target != ally && target.isAlive()) {
				ally.setTarget(target);
			}
			obey++;
		}
		return obey;
	}

	/**
	 * The last place of each player that a warden with deep hearing checks, to see if the player moved.
	 */
	private static final java.util.Map<Player, Vec3> SNEAK_PLACES = new java.util.WeakHashMap<>();

	/**
	 * The last target of each warden with trail scent, its last place, and the game time when the warden saw it.
	 */
	private static final java.util.Map<Mob, Trail> TRAILS = new java.util.WeakHashMap<>();

	/**
	 * The seconds that the target of each mob with burrow ambush is out of reach.
	 */
	private static final java.util.Map<Mob, Integer> OUT_OF_REACH = new java.util.WeakHashMap<>();

	private record Trail(LivingEntity target, net.minecraft.core.BlockPos place, long time) {
	}

	/**
	 * True while a wide sonic boom hits the other players, so that their hits do not boom again.
	 */
	private static boolean wideBooming;

	/**
	 * Returns the range in which the warden hears vibrations, by its listen range genes.
	 */
	public static int listenRange(Mob warden, int vanilla) {
		return effects(warden, GeneEffect.ListenRange.class).stream().mapToInt(GeneEffect.ListenRange::blocks).max()
				.orElse(vanilla);
	}

	/**
	 * Returns true if the mob has a deep hearing gene, so wool does not stop the vibrations that it hears.
	 */
	public static boolean hearsThroughWool(Object mob) {
		return mob instanceof Mob warden && !effects(warden, GeneEffect.DeepHearing.class).isEmpty();
	}

	/**
	 * Returns the sniff cooldown of the warden, by its sniff genes.
	 */
	public static int sniffCooldown(LivingEntity warden, int vanilla) {
		if (!(warden instanceof Mob mob)) {
			return vanilla;
		}
		float rate = 1.0F;
		for (GeneEffect.Sniff sniff : effects(mob, GeneEffect.Sniff.class)) {
			rate *= sniff.rate();
		}
		return rate == 1.0F ? vanilla : Math.max(1, Math.round(vanilla / rate));
	}

	/**
	 * Returns the range in which the sniff of the warden angers it at a target, by its sniff genes.
	 */
	public static double sniffRange(Mob warden, double vanilla) {
		double result = vanilla;
		for (GeneEffect.Sniff sniff : effects(warden, GeneEffect.Sniff.class)) {
			result *= sniff.range();
		}
		return result;
	}

	/**
	 * Returns the damage of the sonic boom of the warden, by its sonic boom genes.
	 */
	public static float boomDamage(Mob warden, float vanilla) {
		return (float) effects(warden, GeneEffect.SonicBoom.class).stream().mapToDouble(GeneEffect.SonicBoom::damage)
				.filter(damage -> damage > 0.0).max().orElse(vanilla);
	}

	/**
	 * Returns the cooldown of the sonic boom of the warden, by its sonic boom genes.
	 */
	public static int boomCooldown(Mob warden, int vanilla) {
		float rate = 1.0F;
		for (GeneEffect.SonicBoom boom : effects(warden, GeneEffect.SonicBoom.class)) {
			rate *= boom.rate();
		}
		return rate == 1.0F ? vanilla : Math.max(1, Math.round(vanilla / rate));
	}

	/**
	 * Hits each other player in the line of the sonic boom, by the width of the sonic boom genes.
	 *
	 * @return the number of other players that the boom hit
	 */
	public static int wideBoom(Mob warden, ServerLevel level, Vec3 from, LivingEntity target, float damage) {
		double width = effects(warden, GeneEffect.SonicBoom.class).stream().mapToDouble(GeneEffect.SonicBoom::width).max()
				.orElse(0.0);
		if (width <= 0.0 || wideBooming) {
			return 0;
		}
		Vec3 to = target.getEyePosition();
		Vec3 line = to.subtract(from);
		double length = line.length() + 7.0;
		Vec3 direction = line.normalize();
		int hit = 0;
		wideBooming = true;
		try {
			for (Player player : level.getEntitiesOfClass(Player.class, warden.getBoundingBox().inflate(length),
					player -> player != target && !player.isCreative() && !player.isSpectator())) {
				Vec3 offset = player.getBoundingBox().getCenter().subtract(from);
				double along = offset.dot(direction);
				if (along < 0.0 || along > length || offset.subtract(direction.scale(along)).length() > width / 2.0) {
					continue;
				}
				if (player.hurtServer(level, level.damageSources().sonicBoom(warden), damage)) {
					hit++;
				}
			}
		} finally {
			wideBooming = false;
		}
		return hit;
	}

	/**
	 * Returns the radius of the Darkness pulse of the warden, by its darkness pulse genes.
	 */
	public static int darknessRadius(Mob warden, int vanilla) {
		return (int) Math.round(effects(warden, GeneEffect.DarknessPulse.class).stream()
				.mapToDouble(GeneEffect.DarknessPulse::radius).filter(radius -> radius > 0.0).max().orElse(vanilla));
	}

	/**
	 * Returns the ticks between two Darkness pulses of the warden, by its darkness pulse genes.
	 */
	public static int darknessTicks(Mob warden, int vanilla) {
		return effects(warden, GeneEffect.DarknessPulse.class).stream().filter(pulse -> pulse.intervalSeconds() > 0.0F)
				.mapToInt(pulse -> Math.max(20, Math.round(pulse.intervalSeconds() * 20.0F))).min().orElse(vanilla);
	}

	/**
	 * Runs the warden effects that act each second.
	 */
	public static void wardenSecond(net.minecraft.world.entity.monster.warden.Warden warden, ServerLevel level) {
		for (GeneEffect effect : GeneEffects.of(warden).toList()) {
			switch (effect) {
				case GeneEffect.DeepHearing hearing -> hearSneakers(warden, level, hearing);
				case GeneEffect.DigDelay delay -> digDelay(warden, delay);
				case GeneEffect.TrailScent trail -> followTrail(warden, level, trail);
				case GeneEffect.SculkBloom bloom -> sculkBloom(warden, level, bloom);
				case GeneEffect.BurrowAmbush ambush -> burrowAmbush(warden, level, ambush);
				default -> {
				}
			}
		}
	}

	/**
	 * Angers the warden at each player that sneaks and moves in the radius, as at a vibration.
	 *
	 * @return the number of players that the warden heard
	 */
	public static int hearSneakers(net.minecraft.world.entity.monster.warden.Warden warden, ServerLevel level,
			GeneEffect.DeepHearing hearing) {
		int heard = 0;
		for (Player player : level.getEntitiesOfClass(Player.class, warden.getBoundingBox().inflate(hearing.sneakRadius()),
				player -> player.isShiftKeyDown() && warden.canTargetEntity(player))) {
			Vec3 last = SNEAK_PLACES.put(player, player.position());
			if (last != null && last.distanceToSqr(player.position()) > 0.01) {
				warden.increaseAngerAt(player);
				net.minecraft.world.entity.monster.warden.WardenAi.setDisturbanceLocation(warden, player.blockPosition());
				heard++;
			}
		}
		return heard;
	}

	/**
	 * Makes the dig cooldown of the warden shorter, by its dig delay gene. The vanilla cooldown is 1200 ticks.
	 */
	public static void digDelay(Mob warden, GeneEffect.DigDelay delay) {
		var brain = warden.getBrain();
		var memory = net.minecraft.world.entity.ai.memory.MemoryModuleType.DIG_COOLDOWN;
		int ticks = Math.round(delay.seconds() * 20.0F);
		if (!brain.hasMemoryValue(memory) || ticks >= net.minecraft.world.entity.monster.warden.WardenAi.DIGGING_COOLDOWN) {
			return;
		}
		long left = brain.getTimeUntilExpiry(memory);
		if (left > ticks) {
			brain.setMemoryWithExpiry(memory, net.minecraft.util.Unit.INSTANCE,
					Math.max(1L, ticks - (net.minecraft.world.entity.monster.warden.WardenAi.DIGGING_COOLDOWN - left)));
		}
	}

	/**
	 * Keeps the last place of the target of the warden. When the warden loses its target, it walks to that place.
	 *
	 * @return true if the warden starts to walk to the last place
	 */
	public static boolean followTrail(Mob warden, ServerLevel level, GeneEffect.TrailScent trail) {
		var brain = warden.getBrain();
		var target = brain.getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET);
		if (target.isPresent()) {
			TRAILS.put(warden, new Trail(target.get(), target.get().blockPosition(), level.getGameTime()));
			return false;
		}
		Trail last = TRAILS.remove(warden);
		if (last == null || !last.target().isAlive() || level.getGameTime() - last.time() > trail.seconds() * 20.0F) {
			return false;
		}
		long ticks = Math.max(20L, Math.round(trail.seconds() * 20.0F));
		brain.setMemoryWithExpiry(net.minecraft.world.entity.ai.memory.MemoryModuleType.DISTURBANCE_LOCATION, last.place(), ticks);
		brain.setMemoryWithExpiry(net.minecraft.world.entity.ai.memory.MemoryModuleType.LOOK_TARGET,
				new net.minecraft.world.entity.ai.behavior.BlockPosTracker(last.place()), ticks);
		brain.eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.WALK_TARGET);
		return true;
	}

	/**
	 * Turns the block under the mob to sculk, and grows a sculk shrieker in the radius each interval.
	 *
	 * @return true if a block changed
	 */
	public static boolean sculkBloom(Mob mob, ServerLevel level, GeneEffect.SculkBloom bloom) {
		if (!level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING)) {
			return false;
		}
		boolean changed = false;
		net.minecraft.core.BlockPos below = mob.getBlockPosBelowThatAffectsMyMovement();
		if (level.getBlockState(below).is(SCULK_BLOOM_BLOCKS)) {
			level.setBlockAndUpdate(below, net.minecraft.world.level.block.Blocks.SCULK.defaultBlockState());
			changed = true;
		}
		int interval = Math.max(20, Math.round(bloom.shriekerSeconds() * 20.0F));
		if (level.getGameTime() % interval < 20L) {
			int radius = Math.max(1, Math.round(bloom.radius()));
			for (int attempt = 0; attempt < 16; attempt++) {
				net.minecraft.core.BlockPos pos = mob.blockPosition().offset(mob.getRandom().nextInt(2 * radius + 1) - radius,
						mob.getRandom().nextInt(5) - 2, mob.getRandom().nextInt(2 * radius + 1) - radius);
				var floor = level.getBlockState(pos.below());
				if (level.getBlockState(pos).isAir() && (floor.is(SCULK_BLOOM_BLOCKS) || floor.is(net.minecraft.world.level.block.Blocks.SCULK))) {
					level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.SCULK_SHRIEKER.defaultBlockState());
					changed = true;
					break;
				}
			}
		}
		return changed;
	}

	/**
	 * The blocks that the sculk bloom genes turn to sculk.
	 */
	public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> SCULK_BLOOM_BLOCKS =
			net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
					io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("sculk_bloom_blocks"));

	/**
	 * Counts the seconds that the target of the mob is out of reach. After the seconds of the gene, the mob comes up
	 * near the target, as a warden that emerges.
	 *
	 * @return true if the mob came up near its target
	 */
	public static boolean burrowAmbush(Mob mob, ServerLevel level, GeneEffect.BurrowAmbush ambush) {
		LivingEntity target = mob.getTarget();
		if (target == null || !target.isAlive() || target.level() != level || mob.hasPose(net.minecraft.world.entity.Pose.EMERGING)
				|| mob.hasPose(net.minecraft.world.entity.Pose.DIGGING)) {
			OUT_OF_REACH.remove(mob);
			return false;
		}
		boolean reached = mob.distanceTo(target) <= 3.0F;
		if (!reached) {
			var path = mob.getNavigation().createPath(target, 0);
			reached = path != null && path.canReach();
		}
		if (reached) {
			OUT_OF_REACH.remove(mob);
			return false;
		}
		int seconds = OUT_OF_REACH.merge(mob, 1, Integer::sum);
		if (seconds < ambush.seconds()) {
			return false;
		}
		OUT_OF_REACH.remove(mob);
		return emergeNear(mob, level, target, ambush.radius());
	}

	/**
	 * Moves the mob to a free place in the radius of the target and makes it emerge there.
	 *
	 * @return true if the mob found a place
	 */
	public static boolean emergeNear(Mob mob, ServerLevel level, LivingEntity target, float radius) {
		int range = Math.max(1, Math.round(radius));
		// The places nearest to the target come first, so the mob comes up as near as it can.
		List<net.minecraft.core.BlockPos> places = new java.util.ArrayList<>();
		for (net.minecraft.core.BlockPos each : net.minecraft.core.BlockPos.betweenClosed(target.blockPosition().offset(-range, -1, -range),
				target.blockPosition().offset(range, 1, range))) {
			if (!each.equals(target.blockPosition())) {
				places.add(each.immutable());
			}
		}
		places.sort(java.util.Comparator.comparingDouble(each -> each.distSqr(target.blockPosition())));
		for (net.minecraft.core.BlockPos pos : places) {
			if (!level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)) {
				continue;
			}
			var box = mob.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(Vec3.atBottomCenterOf(pos));
			if (!level.noCollision(mob, box)) {
				continue;
			}
			level.playSound(null, mob.blockPosition(), net.minecraft.sounds.SoundEvents.WARDEN_DIG,
					net.minecraft.sounds.SoundSource.HOSTILE, 5.0F, 1.0F);
			mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, mob.getYRot(), 0.0F);
			mob.getNavigation().stop();
			mob.setPose(net.minecraft.world.entity.Pose.EMERGING);
			mob.getBrain().setMemoryWithExpiry(net.minecraft.world.entity.ai.memory.MemoryModuleType.IS_EMERGING,
					net.minecraft.util.Unit.INSTANCE, net.minecraft.world.entity.monster.warden.WardenAi.EMERGE_DURATION);
			return true;
		}
		return false;
	}

	/**
	 * The tag of a breath cloud whose genes already acted on it.
	 */
	private static final String BREATH_DONE = "originofspawns_breath_done";

	/**
	 * The last phase of each ender dragon, to see when a new phase starts.
	 */
	private static final java.util.Map<Mob, net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase<?>> PHASES =
			new java.util.WeakHashMap<>();

	/**
	 * The crystal regrowth of each ender dragon: the game time when each crystal broke, and the crystals that grew
	 * back.
	 */
	private static final java.util.Map<Mob, Regrowth> REGROWTH = new java.util.WeakHashMap<>();

	private record Regrowth(java.util.Map<net.minecraft.core.BlockPos, Long> broken,
			java.util.Set<net.minecraft.core.BlockPos> regrown) {
	}

	/**
	 * Returns the health that an end crystal gives the dragon in one heal, by its crystal heal genes.
	 */
	public static float crystalHeal(Mob dragon, float vanilla) {
		float result = vanilla;
		for (GeneEffect.CrystalHeal heal : effects(dragon, GeneEffect.CrystalHeal.class)) {
			result *= heal.multiplier();
		}
		return result;
	}

	/**
	 * Returns the multiplier of the damage of the breath clouds of the mob.
	 */
	public static float breathDamage(Mob mob) {
		float result = 1.0F;
		for (GeneEffect.BreathCloud breath : effects(mob, GeneEffect.BreathCloud.class)) {
			result *= breath.damage();
		}
		return result;
	}

	/**
	 * Changes a new breath cloud of the mob one time: its radius, its time, and the endermites that it hatches.
	 *
	 * @return the number of endermites that hatched
	 */
	public static int onBreathCloud(Mob mob, ServerLevel level, net.minecraft.world.entity.AreaEffectCloud cloud) {
		if (!cloud.addTag(BREATH_DONE)) {
			return 0;
		}
		float radius = 1.0F;
		float duration = 1.0F;
		int mites = 0;
		for (GeneEffect.BreathCloud breath : effects(mob, GeneEffect.BreathCloud.class)) {
			radius *= breath.radius();
			duration *= breath.duration();
			mites += breath.mites();
		}
		cloud.setRadius(cloud.getRadius() * radius);
		cloud.setRadiusPerTick(cloud.getRadiusPerTick() * radius / duration);
		cloud.setDuration(Math.max(1, Math.round(cloud.getDuration() * duration)));
		int hatched = 0;
		for (int i = 0; i < mites; i++) {
			var mite = net.minecraft.world.entity.EntityTypes.ENDERMITE.create(level, EntitySpawnReason.REINFORCEMENT);
			if (mite == null) {
				break;
			}
			mite.snapTo(cloud.getX() + mob.getRandom().nextFloat() * 2.0F - 1.0F, cloud.getY(),
					cloud.getZ() + mob.getRandom().nextFloat() * 2.0F - 1.0F, mob.getRandom().nextFloat() * 360.0F, 0.0F);
			level.addFreshEntity(mite);
			hatched++;
		}
		return hatched;
	}

	/**
	 * Changes a roll of the dragon for a strafe, by its strafe genes. A roll of 0 starts a strafe. A rate under 1 turns
	 * some rolls of 0 into 1. A rate over 1 turns some other rolls into 0.
	 */
	public static int strafeRoll(Mob dragon, int roll) {
		float rate = 1.0F;
		for (GeneEffect.Strafe strafe : effects(dragon, GeneEffect.Strafe.class)) {
			rate *= strafe.rate();
		}
		if (rate < 1.0F && roll == 0 && dragon.getRandom().nextFloat() >= rate) {
			return 1;
		}
		if (rate > 1.0F && roll != 0 && dragon.getRandom().nextFloat() < (rate - 1.0F) / rate) {
			return 0;
		}
		return roll;
	}

	/**
	 * Returns the number of fireballs in each strafe of the dragon, by its strafe genes.
	 */
	public static int strafeFireballs(Mob dragon) {
		return effects(dragon, GeneEffect.Strafe.class).stream().mapToInt(GeneEffect.Strafe::fireballs).max().orElse(1);
	}

	/**
	 * Returns the knockback multiplier of the wing sweep of the dragon.
	 */
	public static double wingKnockback(Mob dragon) {
		double result = 1.0;
		for (GeneEffect.WingSweep sweep : effects(dragon, GeneEffect.WingSweep.class)) {
			result *= sweep.knockback();
		}
		return result;
	}

	/**
	 * Returns the lift multiplier of the wing sweep of the dragon.
	 */
	public static double wingLift(Mob dragon) {
		double result = 1.0;
		for (GeneEffect.WingSweep sweep : effects(dragon, GeneEffect.WingSweep.class)) {
			result *= sweep.lift();
		}
		return result;
	}

	/**
	 * Returns the number that divides the damage on the body parts of the dragon, by its part damage genes.
	 */
	public static float partDivisor(Mob dragon, float vanilla) {
		return (float) effects(dragon, GeneEffect.PartDamage.class).stream().mapToDouble(GeneEffect.PartDamage::divisor)
				.min().orElse(vanilla);
	}

	/**
	 * Returns the part of its maximum health that the dragon takes while it sits before it flies up.
	 */
	public static float sitDamageLimit(Mob dragon, float vanilla) {
		return (float) effects(dragon, GeneEffect.SitDamageLimit.class).stream()
				.mapToDouble(GeneEffect.SitDamageLimit::fraction).max().orElse(vanilla);
	}

	/**
	 * Returns the damage on the head of the dragon, by its head damage taken genes.
	 */
	public static float headDamage(Mob dragon, float damage) {
		float result = damage;
		for (GeneEffect.HeadDamageTaken taken : effects(dragon, GeneEffect.HeadDamageTaken.class)) {
			result *= taken.multiplier();
		}
		return result;
	}

	/**
	 * Returns the damage of the head of the dragon on a hit, by its dive strike genes while it charges.
	 */
	public static float chargeDamage(net.minecraft.world.entity.boss.enderdragon.EnderDragon dragon, float vanilla) {
		if (dragon.getPhaseManager().getCurrentPhase().getPhase()
				!= net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.CHARGING_PLAYER) {
			return vanilla;
		}
		float result = vanilla;
		for (GeneEffect.DiveStrike dive : effects(dragon, GeneEffect.DiveStrike.class)) {
			result *= dive.damage();
		}
		return result;
	}

	/**
	 * Returns the extra ticks that the dragon looks for a target while it sits, by its sit time genes.
	 */
	public static int sitExtraTicks(Mob dragon) {
		return Math.round(20.0F * (float) effects(dragon, GeneEffect.SitTime.class).stream()
				.mapToDouble(GeneEffect.SitTime::extraSeconds).sum());
	}

	/**
	 * Runs the ender dragon effects that act each second.
	 */
	public static void dragonSecond(net.minecraft.world.entity.boss.enderdragon.EnderDragon dragon, ServerLevel level) {
		List<net.minecraft.core.BlockPos> crystals = level.dimension() == net.minecraft.world.level.Level.END
				? net.minecraft.world.level.levelgen.feature.EndSpikeFeature.getSpikesForLevel(level).stream()
						.map(spike -> new net.minecraft.core.BlockPos(spike.getCenterX(), spike.getHeight() + 1, spike.getCenterZ()))
						.toList()
				: List.of();
		if (!effects(dragon, GeneEffect.CagedCrystals.class).isEmpty()
				&& !dragon.getAttachedOrElse(ModAttachments.CRYSTALS_CAGED, false) && !crystals.isEmpty()) {
			cageCrystals(level, crystals);
			dragon.setAttached(ModAttachments.CRYSTALS_CAGED, true);
		}
		for (GeneEffect.CrystalRegrowth regrowth : effects(dragon, GeneEffect.CrystalRegrowth.class)) {
			regrowCrystals(dragon, level, crystals, regrowth);
		}
		for (var cloud : level.getEntitiesOfClass(net.minecraft.world.entity.AreaEffectCloud.class,
				dragon.getBoundingBox().inflate(128.0), cloud -> cloud.getOwner() == dragon)) {
			onBreathCloud(dragon, level, cloud);
		}
		var phase = dragon.getPhaseManager().getCurrentPhase().getPhase();
		var last = PHASES.put(dragon, phase);
		if (phase != last) {
			onPhase(dragon, level, phase);
		}
	}

	/**
	 * Acts at the start of a new phase of the dragon: a dive at the start of a charge, and a roar at a landing.
	 *
	 * @return true if a gene acted
	 */
	public static boolean onPhase(net.minecraft.world.entity.boss.enderdragon.EnderDragon dragon, ServerLevel level,
			net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase<?> phase) {
		boolean acted = false;
		if (phase == net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.CHARGING_PLAYER) {
			Vec3 target = dragon.getPhaseManager().getCurrentPhase().getFlyTargetLocation();
			for (GeneEffect.DiveStrike dive : effects(dragon, GeneEffect.DiveStrike.class)) {
				if (target != null && dive.height() > 0.0F) {
					level.sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL, dragon.getX(), dragon.getY(),
							dragon.getZ(), 40, 2.0, 2.0, 2.0, 0.5);
					dragon.snapTo(target.x, target.y + dive.height(), target.z, dragon.getYRot(), dragon.getXRot());
					dragon.setDeltaMovement(Vec3.ZERO);
					acted = true;
					break;
				}
			}
		}
		if (phase == net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.SITTING_SCANNING) {
			for (GeneEffect.LiftRoar roar : effects(dragon, GeneEffect.LiftRoar.class)) {
				dragon.playSound(net.minecraft.sounds.SoundEvents.ENDER_DRAGON_GROWL, 5.0F, 0.8F);
				for (Player player : level.getEntitiesOfClass(Player.class, dragon.getBoundingBox().inflate(roar.radius()),
						player -> !player.isCreative() && !player.isSpectator())) {
					player.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.LEVITATION,
							Math.round(roar.seconds() * 20.0F)), dragon);
				}
				acted = true;
			}
		}
		return acted;
	}

	/**
	 * Puts a cage of iron bars round each end crystal place, as the guarded pillars of vanilla. The bars go only in
	 * air.
	 *
	 * @param crystals the block of each end crystal
	 * @return the number of bars
	 */
	public static int cageCrystals(ServerLevel level, List<net.minecraft.core.BlockPos> crystals) {
		int placed = 0;
		for (net.minecraft.core.BlockPos crystal : crystals) {
			net.minecraft.core.BlockPos base = crystal.below();
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					for (int dy = 0; dy <= 3; dy++) {
						boolean top = dy == 3;
						if (Math.abs(dx) != 2 && Math.abs(dz) != 2 && !top) {
							continue;
						}
						boolean xEdge = dx == -2 || dx == 2 || top;
						boolean zEdge = dz == -2 || dz == 2 || top;
						var state = net.minecraft.world.level.block.Blocks.IRON_BARS.defaultBlockState()
								.setValue(net.minecraft.world.level.block.IronBarsBlock.NORTH, xEdge && dz != -2)
								.setValue(net.minecraft.world.level.block.IronBarsBlock.SOUTH, xEdge && dz != 2)
								.setValue(net.minecraft.world.level.block.IronBarsBlock.WEST, zEdge && dx != -2)
								.setValue(net.minecraft.world.level.block.IronBarsBlock.EAST, zEdge && dx != 2);
						net.minecraft.core.BlockPos pos = base.offset(dx, dy, dz);
						if (level.getBlockState(pos).isAir()) {
							level.setBlock(pos, state, net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
							placed++;
						}
					}
				}
			}
		}
		return placed;
	}

	/**
	 * Grows back each end crystal one time, the seconds of the gene after it broke.
	 *
	 * @param crystals the block of each end crystal
	 * @return the number of crystals that grew back now
	 */
	public static int regrowCrystals(Mob dragon, ServerLevel level, List<net.minecraft.core.BlockPos> crystals,
			GeneEffect.CrystalRegrowth regrowth) {
		Regrowth state = REGROWTH.computeIfAbsent(dragon, key -> new Regrowth(new java.util.HashMap<>(), new java.util.HashSet<>()));
		long now = level.getGameTime();
		int grown = 0;
		for (net.minecraft.core.BlockPos crystal : crystals) {
			if (state.regrown().contains(crystal)) {
				continue;
			}
			boolean present = !level.getEntitiesOfClass(net.minecraft.world.entity.boss.enderdragon.EndCrystal.class,
					new net.minecraft.world.phys.AABB(crystal).inflate(1.0)).isEmpty();
			if (present) {
				state.broken().remove(crystal);
				continue;
			}
			Long brokenAt = state.broken().putIfAbsent(crystal, now);
			if (brokenAt == null || now - brokenAt < regrowth.seconds() * 20.0F) {
				continue;
			}
			var created = net.minecraft.world.entity.EntityTypes.END_CRYSTAL.create(level, EntitySpawnReason.TRIGGERED);
			if (created == null) {
				continue;
			}
			created.snapTo(crystal.getX() + 0.5, crystal.getY(), crystal.getZ() + 0.5, 0.0F, 0.0F);
			level.addFreshEntity(created);
			level.setBlockAndUpdate(crystal.below(), net.minecraft.world.level.block.Blocks.BEDROCK.defaultBlockState());
			state.broken().remove(crystal);
			state.regrown().add(crystal);
			grown++;
		}
		return grown;
	}
}
