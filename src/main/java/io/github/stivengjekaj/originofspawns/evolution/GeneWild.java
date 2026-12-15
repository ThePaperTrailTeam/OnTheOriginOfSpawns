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
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			switch (effect) {
				case GeneEffect.SeekDepth depth -> seekDepth(mob, depth);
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
}
