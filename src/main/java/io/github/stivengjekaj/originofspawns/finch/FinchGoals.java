package io.github.stivengjekaj.originofspawns.finch;

import java.util.EnumSet;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * The goals of the flock of finches.
 */
public final class FinchGoals {
	private FinchGoals() {
	}

	/**
	 * The finch flees from a threat. When one finch flees, its whole flock flees.
	 */
	public static class Flee extends Goal {
		private final Finch finch;
		private @Nullable Vec3 target;

		public Flee(Finch finch) {
			this.finch = finch;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (finch.fleeFrom() == null) {
				LivingEntity threat = FinchFlock.threat(finch);
				if (threat == null) {
					return false;
				}
				for (Finch member : FinchFlock.flockOf(finch)) {
					member.alarm(threat.position());
				}
			}
			Vec3 from = finch.fleeFrom();
			if (from == null) {
				return false;
			}
			for (int attempt = 0; attempt < 6; attempt++) {
				Vec3 pos = DefaultRandomPos.getPosAway(finch, 12, 5, from);
				if (pos != null && !FinchFlock.overSea(finch.level(), finch.position(), pos)) {
					target = pos;
					return true;
				}
			}
			return false;
		}

		@Override
		public void start() {
			finch.getNavigation().moveTo(target.x, target.y, target.z, 1.6);
		}

		@Override
		public boolean canContinueToUse() {
			return !finch.getNavigation().isDone() && finch.fleeFrom() != null;
		}
	}

	/**
	 * A follower stays in 6 blocks of the leader. When the leader flies, the followers fly after it, one at a time.
	 */
	public static class FollowLeader extends Goal {
		private final Finch finch;
		private int delay;

		public FollowLeader(Finch finch) {
			this.finch = finch;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			Finch leader = finch.leader();
			if (leader == null || !leader.isAlive()) {
				return false;
			}
			double distance = finch.distanceTo(leader);
			double keep = finch.perching() ? 2.0 : FinchFlock.FOLLOW_DISTANCE;
			if (distance <= keep) {
				delay = 0;
				return false;
			}
			if (delay == 0) {
				// A gap of 5 to 10 ticks after the leader, so the flock flies one finch at a time.
				delay = 5 + finch.getRandom().nextInt(6);
			}
			return --delay <= 0;
		}

		@Override
		public void start() {
			Finch leader = finch.leader();
			if (leader != null && !FinchFlock.overSea(finch.level(), finch.position(), leader.position())) {
				finch.getNavigation().moveTo(leader.getX(), leader.getY(), leader.getZ(), 1.1);
			}
		}

		@Override
		public boolean canContinueToUse() {
			Finch leader = finch.leader();
			return leader != null && leader.isAlive() && !finch.getNavigation().isDone() && finch.distanceTo(leader) > 2.0;
		}
	}

	/**
	 * A leader or a finch alone flies short flights of 3 to 8 blocks from one perch to the next. At night, it flies to
	 * leaves or a fence near it and stays there.
	 */
	public static class Perch extends Goal {
		private final Finch finch;
		private @Nullable BlockPos target;

		public Perch(Finch finch) {
			this.finch = finch;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (finch.leader() != null || finch.isInLove()) {
				return false;
			}
			if (finch.perching()) {
				if (finch.settled()) {
					return false;
				}
				target = FinchFlock.findPerch(finch, 0, 6);
				return target != null;
			}
			if (finch.getRandom().nextInt(60) != 0) {
				return false;
			}
			target = FinchFlock.findPerch(finch, 3, FinchBeaks.longestFlight(finch));
			return target != null;
		}

		@Override
		public void start() {
			finch.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0);
		}

		@Override
		public boolean canContinueToUse() {
			return !finch.getNavigation().isDone();
		}

		@Override
		public void stop() {
			if (finch.perching()) {
				finch.setSettled(true);
			}
		}
	}
}
