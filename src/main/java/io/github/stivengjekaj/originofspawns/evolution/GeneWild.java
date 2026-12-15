package io.github.stivengjekaj.originofspawns.evolution;

import java.util.List;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * The gene effects of the wild mobs: fish, squids, bats, parrots, and allays.
 */
public final class GeneWild {
	/**
	 * The key of the genes in the data of a bucket.
	 */
	public static final String BUCKET_GENES = "originofspawns_genes";

	private GeneWild() {
	}

	/**
	 * Runs the wild mob effects that act each second.
	 */
	public static void everySecond(Mob mob, ServerLevel level) {
		flyToJukebox(mob, level);
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			switch (effect) {
				case GeneEffect.SeekDepth depth -> seekDepth(mob, depth);
				case GeneEffect.FinFlare flare -> finFlare(mob, level, flare);
				case GeneEffect.HissWarning hiss when GeneCombat.ready(mob, hiss, hiss.cooldownSeconds())
						&& hissWarning(mob, level, hiss) -> GeneCombat.startCooldown(mob, hiss);
				case GeneEffect.DanceCall call when GeneCombat.test(mob, GeneEffect.When.DANCING) -> danceCall(mob, level, call);
				case GeneEffect.RoostMushroom bed when level.getGameTime() % Math.max(20, Math.round(bed.intervalSeconds()
						* 20.0F)) < 20L -> roostMushroom(mob, level, bed);
				case GeneEffect.SpineScare scare -> spineScare(mob, level, scare);
				case GeneEffect.FollowMobs follow -> followMobs(mob, follow);
				case GeneEffect.CoralHome home -> coralHome(mob, home);
				case GeneEffect.RemoveEffectAura aura when level.getGameTime() % Math.max(20, Math.round(
						aura.intervalSeconds() * 20.0F)) < 20L -> removeEffectAura(mob, aura);
				case GeneEffect.ClimbWater climb -> climbWater(mob, climb);
				case GeneEffect.Breach breach when GeneCombat.ready(mob, breach, breach.cooldownSeconds())
						&& breach(mob, breach) -> GeneCombat.startCooldown(mob, breach);
				case GeneEffect.FlopToWater flop when level.getGameTime() % Math.max(20, Math.round(flop.intervalSeconds()
						* 20.0F)) < 20L -> flopToWater(mob, level, flop);
				default -> {
				}
			}
		}
	}

	/**
	 * Runs the wild mob effects that act when something hurts the mob.
	 */
	public static void onHurt(Mob mob, DamageSource source) {
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.DartOnHurt dart && GeneCombat.ready(mob, dart, dart.cooldownSeconds())) {
				GeneCombat.startCooldown(mob, dart);
				dart(mob, source, dart.distance());
			} else if (effect instanceof GeneEffect.ShakeOff shake && source.getEntity() instanceof Mob attacker) {
				shakeOff(attacker, mob, shake.seconds());
			} else if (effect instanceof GeneEffect.ColonyAlarm alarm) {
				colonyAlarm(mob, alarm);
			} else if (effect instanceof GeneEffect.EscapeFlight flight) {
				escapeFlight(mob, source, flight.blocks());
			}
		}
	}

	/**
	 * Moves the mob to the side of the source of the damage.
	 */
	public static void dart(Mob mob, DamageSource source, float distance) {
		Vec3 from = source.getSourcePosition();
		Vec3 away = from == null ? Vec3.directionFromRotation(0.0F, mob.getYRot())
				: mob.position().subtract(from).multiply(1.0, 0.0, 1.0);
		if (away.lengthSqr() < 1.0E-6) {
			away = new Vec3(1.0, 0.0, 0.0);
		}
		Vec3 side = new Vec3(-away.z, 0.0, away.x).normalize();
		if (mob.getRandom().nextBoolean()) {
			side = side.scale(-1.0);
		}
		// Water slows a swimmer to 0.9 of its speed each tick, so a push of v moves it about 10 v.
		Vec3 push = side.scale(distance / 10.0);
		mob.setDeltaMovement(push.x, mob.getDeltaMovement().y, push.z);
		mob.setYRot((float) (Math.toDegrees(Math.atan2(-push.x, push.z))));
		mob.needsSync = true;
	}

	/**
	 * Sends the mob in water down to the depth of the effect, while its state is true.
	 *
	 * @return the height that the mob swims to, or NaN if it does not dive
	 */
	public static double seekDepth(Mob mob, GeneEffect.SeekDepth depth) {
		if (!mob.isInWater() || !GeneCombat.test(mob, depth.when())) {
			return Double.NaN;
		}
		if (depth.hunters().isPresent() && mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(8.0),
				other -> depth.hunters().get().contains(other.getType().builtInRegistryHolder())).isEmpty()) {
			return Double.NaN;
		}
		BlockPos pos = mob.blockPosition();
		int down = 0;
		while (down < depth.blocks() && mob.level().getFluidState(pos.below(down + 1)).is(FluidTags.WATER)) {
			down++;
		}
		if (down == 0) {
			return Double.NaN;
		}
		double y = pos.getY() - down + 0.5;
		mob.getMoveControl().setWantedPosition(mob.getX(), y, mob.getZ(), 1.0);
		return y;
	}

	/**
	 * Lets a mob out of water jump toward the nearest water in the radius.
	 *
	 * @return the water that the mob jumps to, or null if it does not jump
	 */
	public static @org.jspecify.annotations.Nullable BlockPos flopToWater(Mob mob, ServerLevel level,
			GeneEffect.FlopToWater flop) {
		if (mob.isInWater() || !mob.onGround()) {
			return null;
		}
		BlockPos center = mob.blockPosition();
		BlockPos best = null;
		double bestDistance = Double.MAX_VALUE;
		int r = flop.radius();
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-r, -2, -r), center.offset(r, 1, r))) {
			if (level.getFluidState(pos).is(FluidTags.WATER)) {
				double distance = pos.distSqr(center);
				if (distance < bestDistance) {
					bestDistance = distance;
					best = pos.immutable();
				}
			}
		}
		if (best == null) {
			return null;
		}
		Vec3 toward = Vec3.atCenterOf(best).subtract(mob.position()).multiply(1.0, 0.0, 1.0);
		if (toward.lengthSqr() > 1.0E-6) {
			toward = toward.normalize().scale(0.2 * flop.blocks());
		}
		mob.setDeltaMovement(toward.x, 0.3 + 0.05 * flop.blocks(), toward.z);
		mob.needsSync = true;
		return best;
	}

	/**
	 * Writes the genes of the mob into the data of its bucket.
	 */
	public static void saveToBucket(Mob mob, CompoundTag tag) {
		CarriedGenes genes = mob.getAttached(ModAttachments.GENES);
		if (genes == null || genes.genes().isEmpty()) {
			return;
		}
		ListTag list = new ListTag();
		genes.genes().forEach(id -> list.add(StringTag.valueOf(id.toString())));
		tag.put(BUCKET_GENES, list);
	}

	/**
	 * Gives the mob the genes from the data of its bucket, in place of the genes that it rolled when it joined.
	 */
	public static void loadFromBucket(Mob mob, CompoundTag tag) {
		if (!(mob.level() instanceof ServerLevel level) || !tag.contains(BUCKET_GENES)) {
			return;
		}
		List<Identifier> genes = tag.getListOrEmpty(BUCKET_GENES).stream()
				.map(entry -> entry.asString().map(Identifier::tryParse).orElse(null))
				.filter(java.util.Objects::nonNull).toList();
		LivingEvolution.setGenes(mob, level, genes);
	}

	/**
	 * Returns the multiplier of the push of flowing water on the entity, by its current push genes.
	 */
	public static double currentPush(net.minecraft.world.entity.Entity entity) {
		if (!(entity instanceof Mob mob) || !mob.hasAttached(ModAttachments.GENES)) {
			return 1.0;
		}
		return GeneEffects.of(mob).filter(GeneEffect.CurrentPush.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.CurrentPush) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
	}

	/**
	 * Pushes the mob up a column of water above it, as far as the blocks of the effect.
	 *
	 * @return the blocks of water above the mob that it climbs, or 0
	 */
	public static int climbWater(Mob mob, GeneEffect.ClimbWater climb) {
		if (!mob.isInWater()) {
			return 0;
		}
		BlockPos pos = mob.blockPosition();
		int up = 0;
		while (up < climb.blocks() && mob.level().getFluidState(pos.above(up + 1)).is(FluidTags.WATER)) {
			up++;
		}
		if (up == 0) {
			return 0;
		}
		// A push of v up in water carries the mob about 10 v blocks.
		mob.setDeltaMovement(mob.getDeltaMovement().x, Math.min(1.0, (up + 1) / 10.0 + 0.1), mob.getDeltaMovement().z);
		mob.needsSync = true;
		return up;
	}

	/**
	 * Lets the mob leap out of the water when a mob that targets it is near.
	 *
	 * @return true if the mob leapt
	 */
	public static boolean breach(Mob mob, GeneEffect.Breach breach) {
		if (!mob.isInWater() || mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(16.0),
				other -> other.getTarget() == mob).isEmpty()) {
			return false;
		}
		Vec3 ahead = Vec3.directionFromRotation(0.0F, mob.getYRot()).multiply(1.0, 0.0, 1.0).normalize();
		// A jump of v up reaches about v * v / 0.16 blocks; a push of h goes about h / 0.09 blocks in the air.
		double up = Math.sqrt(0.16 * (breach.height() + 0.5));
		double forward = breach.distance() * 0.09;
		mob.setDeltaMovement(ahead.x * forward, up, ahead.z * forward);
		mob.needsSync = true;
		return true;
	}

	/**
	 * Runs the wild mob effects that act when the mob spawns.
	 */
	public static void onSpawn(Mob mob, net.minecraft.world.entity.EntitySpawnReason reason) {
		if (mob instanceof net.minecraft.world.entity.animal.fish.TropicalFish fish
				&& reason != net.minecraft.world.entity.EntitySpawnReason.LOAD
				&& reason != net.minecraft.world.entity.EntitySpawnReason.BUCKET) {
			fishColors(fish);
			GeneEffects.of(mob).filter(GeneEffect.CoralHome.class::isInstance).findFirst()
					.ifPresent(home -> nearestCoral(mob, 8).ifPresent(pos -> mob.setAttached(ModAttachments.CORAL_HOME, pos)));
		}
		if (!(mob instanceof net.minecraft.world.entity.animal.fish.Salmon salmon)
				|| reason == net.minecraft.world.entity.EntitySpawnReason.LOAD
				|| reason == net.minecraft.world.entity.EntitySpawnReason.BUCKET) {
			return;
		}
		GeneEffects.of(mob).filter(GeneEffect.BigSpawn.class::isInstance).map(GeneEffect.BigSpawn.class::cast).findFirst()
				.filter(big -> mob.getRandom().nextFloat() < big.chance())
				.ifPresent(big -> salmon.setComponent(net.minecraft.core.component.DataComponents.SALMON_SIZE,
						net.minecraft.world.entity.animal.fish.Salmon.Variant.LARGE));
	}

	/**
	 * The hunters that each mob has shaken off, with the game time when each may target it again.
	 */
	private static final java.util.Map<Mob, java.util.Map<java.util.UUID, Long>> SHAKEN = new java.util.WeakHashMap<>();

	/**
	 * The hunters that hit each mob with the first hit shield effect.
	 */
	private static final java.util.Map<net.minecraft.world.entity.LivingEntity, java.util.Set<java.util.UUID>> HIT_BY =
			new java.util.WeakHashMap<>();

	/**
	 * Returns true if this is the first hit of the hunter on the victim, and remembers the hunter.
	 */
	public static boolean firstHit(net.minecraft.world.entity.LivingEntity victim,
			net.minecraft.world.entity.LivingEntity hunter) {
		return HIT_BY.computeIfAbsent(victim, key -> new java.util.HashSet<>()).add(hunter.getUUID());
	}

	/**
	 * Makes the hunter lose the mob as target, and not target it for the seconds.
	 */
	public static void shakeOff(Mob hunter, net.minecraft.world.entity.LivingEntity mob, float seconds) {
		if (hunter.getTarget() == mob) {
			hunter.setTarget(null);
		}
		if (mob instanceof Mob prey) {
			SHAKEN.computeIfAbsent(prey, key -> new java.util.HashMap<>()).put(hunter.getUUID(),
					mob.level().getGameTime() + Math.round(seconds * 20.0F));
		}
	}

	/**
	 * Returns true if the target has shaken off the hunter, or if the hunter gave up on the bluff of the target. The
	 * bluff rolls one time, when the hunter first looks at the target.
	 */
	public static boolean shakenOff(Mob hunter, net.minecraft.world.entity.LivingEntity target) {
		if (!(target instanceof Mob prey)) {
			return false;
		}
		long now = target.level().getGameTime();
		Long until = SHAKEN.getOrDefault(prey, java.util.Map.of()).get(hunter.getUUID());
		if (until != null) {
			return now < until;
		}
		for (GeneEffect effect : GeneEffects.of(prey).toList()) {
			if (effect instanceof GeneEffect.Bluff bluff && bluff.hunters().contains(hunter.getType().builtInRegistryHolder())) {
				boolean gives = prey.getRandom().nextFloat() < bluff.chance();
				// A failed bluff is remembered too, so the hunter does not roll again each tick.
				SHAKEN.computeIfAbsent(prey, key -> new java.util.HashMap<>()).put(hunter.getUUID(),
						gives ? now + Math.round(bluff.seconds() * 20.0F) : Long.MIN_VALUE);
				return gives;
			}
		}
		return false;
	}

	/**
	 * Lets the hunters of the list in the radius that target the mob lose it with the chance.
	 *
	 * @return the number of hunters that lost the mob
	 */
	public static int finFlare(Mob mob, ServerLevel level, GeneEffect.FinFlare flare) {
		int lost = 0;
		for (Mob hunter : level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(flare.radius()),
				other -> other.getTarget() == mob && flare.hunters().contains(other.getType().builtInRegistryHolder()))) {
			if (mob.getRandom().nextFloat() < flare.chance()) {
				shakeOff(hunter, mob, flare.seconds());
				lost++;
			}
		}
		return lost;
	}

	/**
	 * Moves the mob to the nearest mob of the list in the radius, if it is more than 3 blocks away.
	 *
	 * @return the mob that it follows, or null
	 */
	public static net.minecraft.world.entity.@org.jspecify.annotations.Nullable LivingEntity followMobs(Mob mob,
			GeneEffect.FollowMobs follow) {
		var nearest = mob.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
				mob.getBoundingBox().inflate(follow.radius()), other -> other != mob && other.isAlive()
						&& follow.mobs().contains(other.getType().builtInRegistryHolder())
						&& other.distanceTo(mob) <= follow.radius()).stream()
				.min(java.util.Comparator.comparingDouble(other -> other.distanceToSqr(mob)));
		if (nearest.isEmpty()) {
			return null;
		}
		if (nearest.get().distanceTo(mob) > 3.0F) {
			mob.getMoveControl().setWantedPosition(nearest.get().getX(), nearest.get().getY(), nearest.get().getZ(), 1.0);
		}
		return nearest.get();
	}

	/**
	 * Removes the status effect from the mobs and the players in the radius.
	 *
	 * @return the number of mobs and players that lost it
	 */
	public static int removeEffectAura(Mob mob, GeneEffect.RemoveEffectAura aura) {
		int removed = 0;
		for (net.minecraft.world.entity.LivingEntity other : mob.level().getEntitiesOfClass(
				net.minecraft.world.entity.LivingEntity.class, mob.getBoundingBox().inflate(aura.radius()),
				other -> other.distanceTo(mob) <= aura.radius())) {
			if (other.removeEffect(aura.effect())) {
				removed++;
			}
		}
		return removed;
	}

	/**
	 * Moves the mob back toward the coral of its spawn when it is farther than the radius.
	 *
	 * @return true if the mob turned back
	 */
	public static boolean coralHome(Mob mob, GeneEffect.CoralHome home) {
		BlockPos coral = mob.getAttached(ModAttachments.CORAL_HOME);
		if (coral == null || coral.closerToCenterThan(mob.position(), home.radius())) {
			return false;
		}
		mob.getMoveControl().setWantedPosition(coral.getX() + 0.5, coral.getY() + 1.0, coral.getZ() + 0.5, 1.0);
		return true;
	}

	/**
	 * Returns the nearest coral block, coral, or coral fan in the radius.
	 */
	public static java.util.Optional<BlockPos> nearestCoral(Mob mob, int radius) {
		BlockPos center = mob.blockPosition();
		BlockPos best = null;
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius),
				center.offset(radius, radius, radius))) {
			var state = mob.level().getBlockState(pos);
			if ((state.is(net.minecraft.tags.BlockTags.CORAL_BLOCKS) || state.is(net.minecraft.tags.BlockTags.CORALS)
					|| state.is(net.minecraft.tags.BlockTags.WALL_CORALS))
					&& (best == null || pos.distSqr(center) < best.distSqr(center))) {
				best = pos.immutable();
			}
		}
		return java.util.Optional.ofNullable(best);
	}

	/**
	 * The dye color that each kind of coral gives to a fish with the coral colors.
	 */
	private static net.minecraft.world.item.DyeColor coralColor(net.minecraft.world.level.block.state.BlockState state) {
		String name = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
		if (name.contains("tube")) {
			return net.minecraft.world.item.DyeColor.BLUE;
		} else if (name.contains("brain")) {
			return net.minecraft.world.item.DyeColor.PINK;
		} else if (name.contains("bubble")) {
			return net.minecraft.world.item.DyeColor.PURPLE;
		} else if (name.contains("fire")) {
			return net.minecraft.world.item.DyeColor.RED;
		}
		return net.minecraft.world.item.DyeColor.YELLOW;
	}

	/**
	 * Sets the dye colors of a tropical fish by its color genes. The first gene that sets a color wins.
	 */
	public static void fishColors(net.minecraft.world.entity.animal.fish.TropicalFish fish) {
		boolean baseSet = false;
		boolean patternSet = false;
		for (GeneEffect effect : GeneEffects.of(fish).toList()) {
			if (!(effect instanceof GeneEffect.FishColors colors)) {
				continue;
			}
			if (!baseSet && colors.fromCoral()) {
				var coral = nearestCoral(fish, 8);
				if (coral.isPresent()) {
					fish.setComponent(net.minecraft.core.component.DataComponents.TROPICAL_FISH_BASE_COLOR,
							coralColor(fish.level().getBlockState(coral.get())));
					baseSet = true;
				}
			}
			if (!baseSet && !colors.base().isEmpty()) {
				fish.setComponent(net.minecraft.core.component.DataComponents.TROPICAL_FISH_BASE_COLOR,
						colors.base().get(fish.getRandom().nextInt(colors.base().size())));
				baseSet = true;
			}
			if (!patternSet && !colors.pattern().isEmpty()) {
				fish.setComponent(net.minecraft.core.component.DataComponents.TROPICAL_FISH_PATTERN_COLOR,
						colors.pattern().get(fish.getRandom().nextInt(colors.pattern().size())));
				patternSet = true;
			}
		}
	}

	/**
	 * Returns the puff range of the pufferfish: the largest radius of its puff genes, or the vanilla range.
	 */
	public static double puffRange(Mob fish, double vanilla) {
		return GeneEffects.of(fish).filter(GeneEffect.Puff.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.Puff) effect).radius()).filter(radius -> radius > 0.0)
				.max().orElse(vanilla);
	}

	/**
	 * Returns the puff counter of the pufferfish before the vanilla tick adds 1, by the rates of its puff genes.
	 */
	public static int puffCounter(Mob fish, int counter) {
		double rate = GeneEffects.of(fish).filter(GeneEffect.Puff.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.Puff) effect).rate()).reduce(1.0, (a, b) -> a * b);
		return counter + extraTicks(fish, rate);
	}

	/**
	 * Returns the deflate timer of the pufferfish before the vanilla tick adds 1, by its puff time genes.
	 */
	public static int deflateTimer(Mob fish, int timer) {
		double multiplier = GeneEffects.of(fish).filter(GeneEffect.PuffTime.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.PuffTime) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
		return timer + extraTicks(fish, 1.0 / multiplier);
	}

	/**
	 * Returns the ticks to add to a vanilla count of 1 each tick, so that the count goes the rate times as fast on
	 * average.
	 */
	private static int extraTicks(Mob mob, double rate) {
		double extra = rate - 1.0;
		int whole = (int) Math.floor(extra);
		return whole + (mob.getRandom().nextDouble() < extra - whole ? 1 : 0);
	}

	/**
	 * Gives the vanilla Poison of the sting with the changes of the sting genes, and the extra effects of the sting.
	 *
	 * @param add adds an effect to the target, as the vanilla call does
	 * @return the result of the vanilla call for the Poison
	 */
	public static boolean sting(Mob fish, net.minecraft.world.entity.LivingEntity target,
			net.minecraft.world.effect.MobEffectInstance poison,
			java.util.function.Predicate<net.minecraft.world.effect.MobEffectInstance> add) {
		double duration = poison.getDuration();
		int amplifier = poison.getAmplifier();
		List<GeneEffect.Sting> stings = GeneEffects.of(fish).filter(GeneEffect.Sting.class::isInstance)
				.map(GeneEffect.Sting.class::cast).toList();
		for (GeneEffect.Sting sting : stings) {
			duration *= sting.durationMultiplier();
			amplifier = Math.max(amplifier, sting.amplifier());
		}
		boolean added = add.test(new net.minecraft.world.effect.MobEffectInstance(poison.getEffect(),
				(int) Math.round(duration), amplifier));
		for (GeneEffect.Sting sting : stings) {
			sting.effect().ifPresent(effect -> add.test(new net.minecraft.world.effect.MobEffectInstance(effect,
					Math.round(sting.seconds() * 20.0F))));
		}
		return added;
	}

	/**
	 * While the pufferfish is puffed up fully, makes the hunters of the list in the radius lose it and flee.
	 *
	 * @return the number of hunters that flee
	 */
	public static int spineScare(Mob mob, ServerLevel level, GeneEffect.SpineScare scare) {
		if (!(mob instanceof net.minecraft.world.entity.animal.fish.Pufferfish fish) || fish.getPuffState() < 2) {
			return 0;
		}
		int scared = 0;
		for (Mob hunter : level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(scare.radius()),
				other -> scare.hunters().contains(other.getType().builtInRegistryHolder())
						&& other.distanceTo(mob) <= scare.radius())) {
			shakeOff(hunter, mob, scare.seconds());
			Vec3 away = hunter.position().subtract(mob.position()).normalize().scale(4.0);
			hunter.getNavigation().moveTo(hunter.getX() + away.x, hunter.getY(), hunter.getZ() + away.z, 1.3);
			scared++;
		}
		return scared;
	}

	/**
	 * Returns the movement speed of the mob over its base movement speed, so that a mob with its own push can scale it
	 * by the speed genes.
	 */
	public static double speedRatio(Mob mob) {
		var speed = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
		if (speed == null || speed.getBaseValue() <= 0.0) {
			return 1.0;
		}
		return speed.getValue() / speed.getBaseValue();
	}

	/**
	 * Gives the effects of the ink cloud genes to the mobs and the players near a squid that squirts ink.
	 *
	 * @return the number of mobs and players that the ink reached
	 */
	public static int onInk(Mob squid) {
		int reached = 0;
		for (GeneEffect effect : GeneEffects.of(squid).toList()) {
			if (!(effect instanceof GeneEffect.InkCloud ink)) {
				continue;
			}
			for (net.minecraft.world.entity.LivingEntity other : squid.level().getEntitiesOfClass(
					net.minecraft.world.entity.LivingEntity.class, squid.getBoundingBox().inflate(ink.radius()),
					other -> other != squid && other.isAlive() && other.distanceTo(squid) <= ink.radius())) {
				other.addEffect(new net.minecraft.world.effect.MobEffectInstance(ink.effect(),
						Math.round(ink.seconds() * 20.0F)), squid);
				reached++;
			}
		}
		return reached;
	}

	/**
	 * Returns the push of a bat in flight, with the step toward its target scaled by its speed. A vanilla bat moves
	 * 0.9 of its old push and a step toward its target each tick.
	 */
	public static Vec3 batFlight(Mob bat, Vec3 old, Vec3 vanilla) {
		double ratio = speedRatio(bat);
		if (Math.abs(ratio - 1.0) < 1.0E-6) {
			return vanilla;
		}
		return vanilla.add(vanilla.subtract(old.scale(0.9)).scale(ratio - 1.0));
	}

	/**
	 * Returns true if the bat drops its flight target, by its hazard avoid genes: the target is in lava, fire, or
	 * water, and the chance rolls.
	 */
	public static boolean avoidsTarget(Mob bat, ServerLevel level, BlockPos target) {
		var avoid = GeneEffects.of(bat).filter(GeneEffect.HazardAvoid.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.HazardAvoid) effect).chance()).max();
		if (avoid.isEmpty()) {
			return false;
		}
		boolean hazard = false;
		for (BlockPos pos : List.of(target, target.below())) {
			var state = level.getBlockState(pos);
			hazard |= !state.getFluidState().isEmpty() || state.is(net.minecraft.tags.BlockTags.FIRE);
		}
		return hazard && bat.getRandom().nextDouble() < avoid.getAsDouble();
	}

	/**
	 * Wakes a resting bat when a player is in the radius of its roost wake genes, also a player that sneaks, and sends
	 * it away from the player.
	 *
	 * @return true if the bat woke
	 */
	public static boolean roostWake(net.minecraft.world.entity.ambient.Bat bat, ServerLevel level) {
		if (!bat.isResting()) {
			return false;
		}
		var radius = GeneEffects.of(bat).filter(GeneEffect.RoostWake.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.RoostWake) effect).radius()).max();
		if (radius.isEmpty()) {
			return false;
		}
		var player = level.getNearestPlayer(bat.getX(), bat.getY(), bat.getZ(), radius.getAsDouble(),
				other -> other.isAlive() && !other.isSpectator());
		if (player == null) {
			return false;
		}
		bat.setResting(false);
		Vec3 away = bat.position().subtract(player.position()).normalize().scale(0.4);
		bat.setDeltaMovement(away.x, 0.2, away.z);
		return true;
	}

	/**
	 * Returns true if the bat may roost here, by its dark roost genes.
	 */
	public static boolean mayRoost(Mob bat) {
		return !GeneEffects.of(bat).anyMatch(GeneEffect.DarkRoost.class::isInstance)
				|| bat.level().getMaxLocalRawBrightness(bat.blockPosition()) == 0;
	}

	/**
	 * Records the wake of a bat for its speed after wake genes.
	 */
	public static void onWake(Mob bat) {
		if (bat.hasAttached(ModAttachments.GENES)) {
			GeneBehaviors.selfEffectAfter(bat, GeneEffect.Action.WAKE);
		}
	}

	/**
	 * Wakes the mobs of the species of the mob in the radius, and lets players hear the alarm.
	 *
	 * @return the number of mobs that woke
	 */
	public static int colonyAlarm(Mob mob, GeneEffect.ColonyAlarm alarm) {
		int woke = 0;
		if (alarm.radius() > 0.0F) {
			for (Mob other : mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(alarm.radius()),
					other -> other != mob && other.getType() == mob.getType() && other.distanceTo(mob) <= alarm.radius())) {
				if (other instanceof net.minecraft.world.entity.ambient.Bat bat && bat.isResting()) {
					bat.setResting(false);
					woke++;
				}
			}
		}
		if (alarm.soundBlocks() > 0.0F) {
			// A sound with the volume v reaches 16 times v blocks.
			mob.level().playSound(null, mob.getX(), mob.getY(), mob.getZ(), net.minecraft.sounds.SoundEvents.BAT_HURT,
					mob.getSoundSource(), alarm.soundBlocks() / 16.0F, 1.5F);
		}
		return woke;
	}

	/**
	 * Grows a brown or a red mushroom on a block under the roost of a resting bat, where a mushroom can stay.
	 *
	 * @return the place of the mushroom, or null
	 */
	public static @org.jspecify.annotations.Nullable BlockPos roostMushroom(Mob mob, ServerLevel level,
			GeneEffect.RoostMushroom bed) {
		if (!(mob instanceof net.minecraft.world.entity.ambient.Bat bat) || !bat.isResting()) {
			return null;
		}
		var mushroom = (mob.getRandom().nextBoolean() ? net.minecraft.world.level.block.Blocks.BROWN_MUSHROOM
				: net.minecraft.world.level.block.Blocks.RED_MUSHROOM).defaultBlockState();
		for (int down = 1; down <= bed.depth(); down++) {
			BlockPos pos = mob.blockPosition().below(down);
			if (level.getBlockState(pos).isAir() && mushroom.canSurvive(level, pos)) {
				level.setBlockAndUpdate(pos, mushroom);
				return pos;
			}
		}
		return null;
	}

	/**
	 * Returns true if a jukebox plays in the radius of the entity.
	 */
	public static boolean nearPlayingJukebox(net.minecraft.world.entity.Entity entity, int radius) {
		BlockPos center = entity.blockPosition();
		int minX = (center.getX() - radius) >> 4;
		int maxX = (center.getX() + radius) >> 4;
		int minZ = (center.getZ() - radius) >> 4;
		int maxZ = (center.getZ() + radius) >> 4;
		// The block entities of each chunk are few, so a look at them is faster than a look at each block.
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				if (!entity.level().hasChunk(x, z)) {
					continue;
				}
				for (var blockEntity : entity.level().getChunk(x, z).getBlockEntities().values()) {
					if (blockEntity instanceof net.minecraft.world.level.block.entity.JukeboxBlockEntity jukebox
							&& jukebox.getSongPlayer().isPlaying()
							&& Math.abs(jukebox.getBlockPos().getX() - center.getX()) <= radius
							&& Math.abs(jukebox.getBlockPos().getY() - center.getY()) <= radius
							&& Math.abs(jukebox.getBlockPos().getZ() - center.getZ()) <= radius) {
						return true;
					}
				}
			}
		}
		return false;
	}

	/**
	 * Returns the effects of the genes of the parrots on the shoulders of the player.
	 */
	public static List<GeneEffect> shoulderEffects(net.minecraft.server.level.ServerPlayer player) {
		List<GeneEffect> effects = new java.util.ArrayList<>();
		for (CompoundTag tag : List.of(player.getShoulderEntityLeft(), player.getShoulderEntityRight())) {
			CompoundTag attachments = tag.getCompoundOrEmpty("fabric:attachments");
			var genes = attachments.get(ModAttachments.GENES.identifier().toString());
			if (genes == null) {
				continue;
			}
			CarriedGenes.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, genes).result().ifPresent(carried ->
					GeneEffects.sources(player.level().registryAccess(), carried)
							.forEach(source -> effects.addAll(source.effects())));
		}
		return effects;
	}

	/**
	 * Returns the damage that the player takes, by the genes of the parrots on its shoulders.
	 */
	public static float shoulderDamage(net.minecraft.server.level.ServerPlayer player, DamageSource source, float amount) {
		if (player.getShoulderEntityLeft().isEmpty() && player.getShoulderEntityRight().isEmpty()) {
			return amount;
		}
		float result = amount;
		for (GeneEffect effect : shoulderEffects(player)) {
			if (effect instanceof GeneEffect.ShoulderGuard guard) {
				result *= guard.multiplier();
			} else if (effect instanceof GeneEffect.FeatherFall feather
					&& source.is(net.minecraft.tags.DamageTypeTags.IS_FALL)) {
				result *= feather.multiplier();
			}
		}
		return result;
	}

	/**
	 * Returns true if the parrots stay on the shoulders of the player in a fall, by their feather fall genes. A parrot
	 * leaves in water, in powder snow, in a flight, and in a sleep as in vanilla.
	 */
	public static boolean staysInFall(net.minecraft.server.level.ServerPlayer player) {
		return !player.isInWater() && !player.getAbilities().flying && !player.isSleeping() && !player.isInPowderSnow
				&& shoulderEffects(player).stream().anyMatch(GeneEffect.FeatherFall.class::isInstance);
	}

	/**
	 * Runs the effects of the parrots on the shoulders of the player, each second.
	 */
	public static void shoulderSecond(net.minecraft.server.level.ServerPlayer player) {
		if (player.getShoulderEntityLeft().isEmpty() && player.getShoulderEntityRight().isEmpty()) {
			return;
		}
		ServerLevel level = player.level();
		long time = level.getGameTime();
		for (GeneEffect effect : shoulderEffects(player)) {
			if (effect instanceof GeneEffect.ShoulderGlow glow
					&& time % Math.max(20, Math.round(glow.intervalSeconds() * 20.0F)) < 20L) {
				for (Mob hostile : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(glow.radius()),
						mob -> mob instanceof net.minecraft.world.entity.monster.Enemy && mob.distanceTo(player) <= glow.radius())) {
					hostile.addEffect(new net.minecraft.world.effect.MobEffectInstance(
							net.minecraft.world.effect.MobEffects.GLOWING, Math.round(glow.seconds() * 20.0F)));
				}
			} else if (effect instanceof GeneEffect.ShoulderMimic) {
				shoulderMimic(player, level);
			} else if (effect instanceof GeneEffect.TimedDrop drop
					&& time % Math.max(20, Math.round(drop.intervalSeconds() * 20.0F)) < 20L) {
				net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(drop.item());
				if (!player.getInventory().add(stack)) {
					player.spawnAtLocation(level, stack);
				}
			}
		}
	}

	/**
	 * The hostile mobs that each player with a mimic parrot on its shoulder has heard.
	 */
	private static final java.util.Map<net.minecraft.world.entity.player.Player, java.util.Set<java.util.UUID>> MIMICKED =
			new java.util.WeakHashMap<>();

	private static void shoulderMimic(net.minecraft.server.level.ServerPlayer player, ServerLevel level) {
		var heard = MIMICKED.computeIfAbsent(player, key -> new java.util.HashSet<>());
		for (Mob hostile : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(40.0),
				mob -> mob.getTarget() == player && !mob.isSilent())) {
			if (heard.add(hostile.getUUID())) {
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						io.github.stivengjekaj.originofspawns.mixin.ParrotInvoker.originofspawns$imitatedSound(hostile.getType()),
						player.getSoundSource(), 0.7F, 1.0F);
			}
		}
		heard.removeIf(id -> level.getEntity(id) instanceof Mob mob && mob.getTarget() != player || level.getEntity(id) == null);
	}

	/**
	 * Returns the mimic range of the entity, a parrot or a player with a parrot on its shoulder.
	 */
	public static double mimicRange(net.minecraft.world.entity.Entity entity, double vanilla) {
		List<GeneEffect> effects = entity instanceof net.minecraft.server.level.ServerPlayer player ? shoulderEffects(player)
				: GeneEffects.of(entity).toList();
		return effects.stream().filter(GeneEffect.MimicRange.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.MimicRange) effect).blocks()).max().orElse(vanilla);
	}

	/** How far the look of a player can miss the mob for a looked-at sound. The gaze effects use the same value. */
	private static final double LOOK_TOLERANCE = 0.025;

	/**
	 * Plays the hiss of a creeper, or the sound of the effect, when a player that is not the owner of the mob is in the
	 * radius. A wild mob flies away, unless the effect says that it stays.
	 *
	 * @return true if the mob hissed
	 */
	public static boolean hissWarning(Mob mob, ServerLevel level, GeneEffect.HissWarning hiss) {
		var stranger = level.getNearestPlayer(mob.getX(), mob.getY(), mob.getZ(), hiss.radius(), player -> !player.isSpectator()
				&& !(mob instanceof net.minecraft.world.entity.TamableAnimal tame
						&& player instanceof net.minecraft.world.entity.LivingEntity living && tame.isOwnedBy(living))
				&& (!hiss.lookedAt() || player instanceof net.minecraft.world.entity.LivingEntity looker
						&& mob.isLookingAtMe(looker, LOOK_TOLERANCE, true, false, mob.getEyeY()) && looker.hasLineOfSight(mob)));
		if (stranger == null) {
			return false;
		}
		level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), hiss.sound().value(), mob.getSoundSource(), 1.0F, hiss.pitch());
		if (hiss.flee() && (!(mob instanceof net.minecraft.world.entity.TamableAnimal tame) || !tame.isTame())) {
			Vec3 away = mob.position().subtract(stranger.position()).normalize().scale(8.0);
			mob.getNavigation().moveTo(mob.getX() + away.x, mob.getY() + 2.0, mob.getZ() + away.z, 1.2);
		}
		return true;
	}

	/**
	 * Lets the parrots near a playing jukebox that seek jukeboxes fly to it. The game calls it each second while the
	 * jukebox plays.
	 *
	 * @return the number of parrots that fly to it
	 */
	public static int onJukeboxPlaying(ServerLevel level, BlockPos jukebox) {
		int called = 0;
		for (Mob mob : level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(jukebox).inflate(128.0),
				Mob::isAlive)) {
			double radius = GeneEffects.of(mob).filter(GeneEffect.SeekJukebox.class::isInstance)
					.mapToDouble(effect -> ((GeneEffect.SeekJukebox) effect).radius()).max().orElse(0.0);
			if (radius > 0.0 && jukebox.closerToCenterThan(mob.position(), radius)) {
				mob.setAttached(ModAttachments.JUKEBOX_TARGET, jukebox);
				mob.setAttached(ModAttachments.JUKEBOX_UNTIL, level.getGameTime() + 100L);
				called++;
			}
		}
		return called;
	}

	/**
	 * Moves a mob with a jukebox target to the jukebox until it is in 3 blocks of it.
	 */
	private static void flyToJukebox(Mob mob, ServerLevel level) {
		BlockPos target = mob.getAttached(ModAttachments.JUKEBOX_TARGET);
		if (target == null) {
			return;
		}
		if (level.getGameTime() > mob.getAttachedOrElse(ModAttachments.JUKEBOX_UNTIL, 0L)
				|| target.closerToCenterThan(mob.position(), 3.0)) {
			mob.removeAttached(ModAttachments.JUKEBOX_TARGET);
			return;
		}
		mob.getNavigation().moveTo(target.getX() + 0.5, target.getY() + 1.0, target.getZ() + 0.5, 1.0);
	}

	/**
	 * Calls the parrots in the radius to the dancing mob.
	 *
	 * @return the number of parrots that come
	 */
	public static int danceCall(Mob mob, ServerLevel level, GeneEffect.DanceCall call) {
		int called = 0;
		for (Mob other : level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(call.radius()),
				other -> other != mob && other.getType() == mob.getType() && other.distanceTo(mob) <= call.radius())) {
			other.setAttached(ModAttachments.JUKEBOX_TARGET, mob.blockPosition());
			other.setAttached(ModAttachments.JUKEBOX_UNTIL, level.getGameTime() + 100L);
			called++;
		}
		return called;
	}

	/**
	 * Returns the range in which an allay finds items, by its item range genes.
	 */
	public static double itemRange(net.minecraft.world.entity.LivingEntity mob, double vanilla) {
		return GeneEffects.of(mob).filter(GeneEffect.ItemRange.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.ItemRange) effect).blocks()).max().orElse(vanilla);
	}

	/**
	 * Returns true if the allay takes the item as the same kind as its own item, by its kin sorter genes.
	 */
	public static boolean kinEqual(Mob allay, net.minecraft.world.item.ItemStack own, net.minecraft.world.item.ItemStack other) {
		for (GeneEffect effect : GeneEffects.of(allay).toList()) {
			if (effect instanceof GeneEffect.KinSorter kin) {
				for (var tag : kin.tags()) {
					if (own.is(tag) && other.is(tag)) {
						return true;
					}
				}
			}
		}
		return false;
	}

	/**
	 * Returns the wait of the allay between two copies, in ticks, by its duplicate wait genes.
	 */
	public static long duplicateWait(Mob allay, long vanilla) {
		return GeneEffects.of(allay).filter(GeneEffect.DuplicateWait.class::isInstance)
				.mapToLong(effect -> Math.round(((GeneEffect.DuplicateWait) effect).seconds() * 20.0F)).min().orElse(vanilla);
	}

	private static final Identifier COPY_HEALTH = io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("copy_health");

	/**
	 * Lets the copy of an allay take the genes of the allay, as a baby of the allay and itself, and gives it the
	 * maximum health of the copy health genes of the allay.
	 */
	public static void onDuplicate(Mob parent, Mob copy) {
		if (parent.hasAttached(ModAttachments.GENES)) {
			copy.setAttached(ModAttachments.PARENTS, Breeding.Parents.ofEgg(parent, parent));
			copy.setAttached(ModAttachments.SPAWN_REASON, net.minecraft.world.entity.EntitySpawnReason.BREEDING);
		}
		double multiplier = GeneEffects.of(parent).filter(GeneEffect.CopyHealth.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.CopyHealth) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
		var health = copy.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
		if (health != null && Math.abs(multiplier - 1.0) > 1.0E-6) {
			health.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(COPY_HEALTH,
					multiplier - 1.0, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
			copy.setHealth(copy.getMaxHealth());
		}
	}

	/**
	 * Returns true if the player keeps the amethyst shard of a copy, by the shard saver genes of the allay.
	 */
	public static boolean keepsShard(Mob allay) {
		return GeneEffects.of(allay).filter(GeneEffect.ShardSaver.class::isInstance)
				.anyMatch(effect -> allay.getRandom().nextFloat() < ((GeneEffect.ShardSaver) effect).chance());
	}

	/**
	 * Returns the range in which an allay hears a note block, by its note range genes.
	 */
	public static int noteRange(Mob allay, int vanilla) {
		return GeneEffects.of(allay).filter(GeneEffect.NoteRange.class::isInstance)
				.mapToInt(effect -> ((GeneEffect.NoteRange) effect).blocks()).max().orElse(vanilla);
	}

	/**
	 * Returns the ticks between two heals of an allay, by its heal interval genes whose state is true.
	 */
	public static int healTicks(Mob allay, int vanilla) {
		return GeneEffects.of(allay).filter(GeneEffect.HealInterval.class::isInstance).map(GeneEffect.HealInterval.class::cast)
				.filter(heal -> GeneCombat.test(allay, heal.when()))
				.mapToInt(heal -> Math.max(1, Math.round(heal.seconds() * 20.0F))).min().orElse(vanilla);
	}

	/**
	 * Returns true if the hit misses the mob, by its evade genes, and moves the mob aside.
	 */
	public static boolean evades(net.minecraft.world.entity.LivingEntity entity, DamageSource source) {
		if (!(entity instanceof Mob mob) || source.getEntity() == null) {
			return false;
		}
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.Evade evade && GeneCombat.ready(mob, evade, evade.cooldownSeconds())) {
				GeneCombat.startCooldown(mob, evade);
				dart(mob, source, 2.0F);
				return true;
			}
		}
		return false;
	}

	/**
	 * Sends the mob up and away from the source of the damage.
	 */
	public static void escapeFlight(Mob mob, DamageSource source, float blocks) {
		Vec3 from = source.getSourcePosition();
		Vec3 away = from == null ? Vec3.directionFromRotation(0.0F, mob.getYRot()).scale(-1.0)
				: mob.position().subtract(from).multiply(1.0, 0.0, 1.0);
		if (away.lengthSqr() < 1.0E-6) {
			away = new Vec3(1.0, 0.0, 0.0);
		}
		Vec3 target = mob.position().add(away.normalize().scale(blocks)).add(0.0, blocks, 0.0);
		mob.getNavigation().moveTo(target.x, target.y, target.z, 1.5);
		mob.setDeltaMovement(away.normalize().scale(0.4).add(0.0, 0.6, 0.0));
		mob.needsSync = true;
	}
}
