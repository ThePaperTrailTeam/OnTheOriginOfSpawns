package io.github.stivengjekaj.originofspawns.finch;

import java.util.Comparator;
import java.util.List;

import io.github.stivengjekaj.originofspawns.mixin.MobAccessor;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * The rules of the flock of finches: the leader, the threats that make the flock flee, the perches, and the sea that
 * a finch does not fly over.
 */
public final class FinchFlock {
	/** The most finches in a flock. */
	public static final int MAX_FLOCK = 6;
	/** Two flocks with fewer finches than this join when they meet. */
	public static final int SMALL_FLOCK = 3;
	/** The followers stay in this many blocks of the leader. */
	public static final double FOLLOW_DISTANCE = 6.0;
	/** A finch looks for a flock in this many blocks. */
	public static final double JOIN_DISTANCE = 16.0;
	/** A player that sprints in this many blocks scares the flock. */
	public static final double SPRINT_SCARE = 8.0;
	/** A player with no seeds in this many blocks scares the flock. */
	public static final double NEAR_SCARE = 3.0;
	/** A cat, an ocelot, or a fox in this many blocks scares the flock. */
	public static final double HUNTER_SCARE = 10.0;
	/** A finch flies at most this many blocks above the ground. */
	public static final int MAX_HEIGHT = 6;

	private FinchFlock() {
	}

	/**
	 * Returns true for a cat, an ocelot, or a fox: the mobs that hunt finches.
	 */
	public static boolean hunter(Entity entity) {
		return entity instanceof Cat || entity instanceof Ocelot || entity instanceof Fox;
	}

	/**
	 * Returns true when the player holds seeds in a hand.
	 */
	public static boolean holdsSeeds(Player player) {
		return player.getMainHandItem().is(Finch.SEEDS) || player.getOffhandItem().is(Finch.SEEDS);
	}

	/**
	 * Returns the nearest thing that scares the finch, or null: a player that sprints in 8 blocks, a player in 3
	 * blocks, or a hunter in 10 blocks. A player that holds seeds does not scare it.
	 */
	public static @Nullable LivingEntity threat(Finch finch) {
		Level level = finch.level();
		LivingEntity nearest = null;
		double best = Double.MAX_VALUE;
		for (Player player : level.players()) {
			if (player.isSpectator() || holdsSeeds(player)) {
				continue;
			}
			double distance = player.distanceTo(finch);
			if ((player.isSprinting() && distance <= SPRINT_SCARE || distance <= NEAR_SCARE) && distance < best) {
				nearest = player;
				best = distance;
			}
		}
		for (Mob hunter : level.getEntitiesOfClass(Mob.class, finch.getBoundingBox().inflate(HUNTER_SCARE),
				mob -> mob.isAlive() && hunter(mob) && !(mob instanceof Cat cat && cat.isTame()))) {
			double distance = hunter.distanceTo(finch);
			if (distance <= HUNTER_SCARE && distance < best) {
				nearest = hunter;
				best = distance;
			}
		}
		return nearest;
	}

	/**
	 * Returns the finches of the flock of the finch in 32 blocks, with the finch itself.
	 */
	public static List<Finch> flockOf(Finch finch) {
		Finch leader = finch.flockLeader();
		return finch.level().getEntitiesOfClass(Finch.class, finch.getBoundingBox().inflate(32.0),
				other -> other.isAlive() && other.flockLeader() == leader);
	}

	/**
	 * Lets a finch with no leader join a flock in 16 blocks, or lead its own. A small flock joins another small flock
	 * that it meets.
	 */
	public static void join(Finch finch) {
		Finch leader = finch.leader();
		if (leader != null && (!leader.isAlive() || leader.isRemoved())) {
			// The flock lost its leader. Each follower is alone now, and the first that looks leads the others.
			finch.setLeader(null);
			leader = null;
		}
		if (leader != null && leader.leader() != null) {
			finch.setLeader(leader.flockLeader());
			return;
		}
		if (leader != null) {
			return;
		}
		int own = flockOf(finch).size();
		List<Finch> leaders = finch.level().getEntitiesOfClass(Finch.class, finch.getBoundingBox().inflate(JOIN_DISTANCE),
				other -> other != finch && other.isAlive() && other.leader() == null);
		Finch best = leaders.stream()
				.filter(other -> {
					int size = flockOf(other).size();
					if (own <= 1) {
						return size + own <= MAX_FLOCK;
					}
					// A small flock joins a small flock that is larger, or of the same size with an older leader.
					return own < SMALL_FLOCK && size < SMALL_FLOCK
							&& (size > own || size == own && other.getId() < finch.getId());
				})
				.min(Comparator.comparingDouble(other -> other.distanceToSqr(finch))).orElse(null);
		if (best != null) {
			finch.setLeader(best);
		}
	}

	/**
	 * Returns true when the first block under the point is water: the finch would fly over the sea.
	 */
	public static boolean sea(Level level, Vec3 point) {
		BlockPos.MutableBlockPos pos = BlockPos.containing(point).mutable();
		for (int down = 0; down < 32 && pos.getY() > level.getMinY(); down++, pos.move(net.minecraft.core.Direction.DOWN)) {
			BlockState state = level.getBlockState(pos);
			if (state.isAir()) {
				continue;
			}
			return !state.getFluidState().isEmpty() && state.getFluidState().isSource();
		}
		return false;
	}

	/**
	 * Returns true when a straight flight from the finch to the target crosses the sea.
	 */
	public static boolean overSea(Level level, Vec3 from, Vec3 to) {
		double length = Math.max(1.0, from.distanceTo(to));
		for (double step = 0.0; step <= length; step += 1.0) {
			if (sea(level, from.lerp(to, step / length))) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Returns true when the finch can sit on the block: leaves, a fence, a wall, or solid ground. A cactus beak also
	 * sits on a cactus, and a large ground beak in a sweet berry bush.
	 */
	public static boolean perch(Finch finch, BlockState below, BlockPos belowPos) {
		Level level = finch.level();
		if (below.getBlock() instanceof LeavesBlock || below.is(BlockTags.FENCES) || below.is(BlockTags.WALLS)) {
			return true;
		}
		if (below.is(Blocks.CACTUS)) {
			return finch.beak() == Beak.CACTUS;
		}
		return below.getFluidState().isEmpty() && below.isFaceSturdy(level, belowPos, net.minecraft.core.Direction.UP);
	}

	/**
	 * Returns true when the place is a perch that the finch can fly to: air with air above, a perch under it, at most
	 * 6 blocks above the ground, and no sea on the way.
	 */
	public static boolean canFlyTo(Finch finch, BlockPos pos) {
		Level level = finch.level();
		if (!level.getBlockState(pos).isAir() && !(finch.beak() == Beak.LARGE_GROUND
				&& level.getBlockState(pos).is(Blocks.SWEET_BERRY_BUSH))) {
			return false;
		}
		if (!level.getBlockState(pos.above()).isAir()) {
			return false;
		}
		BlockPos below = pos.below();
		if (!perch(finch, level.getBlockState(below), below)) {
			return false;
		}
		if (heightAboveGround(level, pos) > MAX_HEIGHT) {
			return false;
		}
		return !overSea(level, finch.position(), Vec3.atBottomCenterOf(pos));
	}

	/**
	 * Returns the number of blocks between the place and the first solid block or fluid under it, leaves not counted.
	 */
	public static int heightAboveGround(Level level, BlockPos pos) {
		BlockPos.MutableBlockPos below = pos.mutable();
		for (int height = 0; height <= 32; height++) {
			below.move(net.minecraft.core.Direction.DOWN);
			BlockState state = level.getBlockState(below);
			if (!state.getFluidState().isEmpty() || state.isSolid() && !(state.getBlock() instanceof LeavesBlock)) {
				return height;
			}
		}
		return 32;
	}

	/**
	 * Finds a perch 3 to 8 blocks away. Leaves and fences come before the ground.
	 */
	public static @Nullable BlockPos findPerch(Finch finch, int min, int max) {
		BlockPos best = null;
		for (int attempt = 0; attempt < 16; attempt++) {
			double angle = finch.getRandom().nextDouble() * Math.PI * 2.0;
			double distance = min + finch.getRandom().nextDouble() * (max - min);
			int x = (int) Math.floor(finch.getX() + Math.cos(angle) * distance);
			int z = (int) Math.floor(finch.getZ() + Math.sin(angle) * distance);
			for (int dy = 4; dy >= -4; dy--) {
				BlockPos pos = new BlockPos(x, finch.getBlockY() + dy, z);
				if (canFlyTo(finch, pos)) {
					BlockState below = finch.level().getBlockState(pos.below());
					if (below.getBlock() instanceof LeavesBlock || below.is(BlockTags.FENCES)) {
						return pos;
					}
					if (best == null) {
						best = pos;
					}
					break;
				}
			}
		}
		return best;
	}

	/** A hunter sees a finch with the ground beak from this many more blocks: it feeds on the open ground. */
	public static final double OPEN_GROUND_EXTRA = 2.0;

	/**
	 * Returns true when the hunter targets the finch from its distance: in the follow range of the hunter, or 2
	 * blocks more for a finch with the ground beak.
	 */
	public static boolean inHuntRange(Mob hunter, LivingEntity target) {
		if (!(target instanceof Finch finch)) {
			return false;
		}
		double range = hunter.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE);
		return finch.distanceTo(hunter) <= range + (finch.beak() == Beak.GROUND ? OPEN_GROUND_EXTRA : 0.0);
	}

	/**
	 * The goal of an ocelot or a fox that hunts finches. It looks 2 blocks farther, for the ground beaks only.
	 */
	public static class HuntGoal extends NearestAttackableTargetGoal<Finch> {
		public HuntGoal(Mob hunter) {
			super(hunter, Finch.class, 10, false, false, (target, level) -> inHuntRange(hunter, target));
		}

		@Override
		protected double getFollowDistance() {
			return super.getFollowDistance() + OPEN_GROUND_EXTRA;
		}
	}

	/**
	 * The goal of a wild cat that hunts finches. It looks 2 blocks farther, for the ground beaks only.
	 */
	public static class CatHuntGoal extends NonTameRandomTargetGoal<Finch> {
		public CatHuntGoal(Cat cat) {
			super(cat, Finch.class, false, (target, level) -> inHuntRange(cat, target));
		}

		@Override
		protected double getFollowDistance() {
			return super.getFollowDistance() + OPEN_GROUND_EXTRA;
		}
	}

	/**
	 * Lets cats, ocelots, and foxes hunt finches, as they hunt chickens and rabbits. A finch with the ground beak
	 * feeds on the open ground, so they target it from 2 more blocks.
	 */
	public static void addHunterGoals(Entity entity, ServerLevel level) {
		if (entity instanceof Cat cat) {
			((MobAccessor) cat).originofspawns$targetSelector().addGoal(1, new CatHuntGoal(cat));
		} else if (entity instanceof Ocelot ocelot) {
			((MobAccessor) ocelot).originofspawns$targetSelector().addGoal(1, new HuntGoal(ocelot));
		} else if (entity instanceof Fox fox) {
			((MobAccessor) fox).originofspawns$targetSelector().addGoal(4, new HuntGoal(fox));
		}
	}
}
