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
}
