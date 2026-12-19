package io.github.stivengjekaj.originofspawns.evolution;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;

/**
 * The kin groups and the kin help. A kin group is a set of mobs of one species: one natural spawn pack, one brood, or
 * the babies of the same parents with their parents. When a player hurts a mob, its kin in 16 blocks with the same
 * major family help it. The world saves the size of each group in {@code data/originofspawns/kin_groups.dat}.
 */
public final class KinGroups extends SavedData {
	/** The most members of one group. */
	public static final int MAX_MEMBERS = 16;
	/** The radius in which kin help, in blocks. */
	public static final double HELP_RADIUS = 16.0;
	/** The most kin that help at one time. */
	public static final int MAX_HELPERS = 6;
	/** The ticks that a helper targets the player. */
	public static final long HELP_TICKS = 400L;
	/** A helper stops when the player is farther than this, in blocks. */
	public static final double LEAVE_DISTANCE = 32.0;
	/** The ticks that a helper that cannot attack runs from the player. */
	public static final long FLEE_TICKS = 100L;
	/** The ticks after the end of a help before the mob can help again. */
	public static final long COOLDOWN_TICKS = 600L;
	/** A death in this many ticks after the end of a help counts for the kin pressure. */
	public static final long KIN_DEATH_TICKS = 100L;
	/** The ticks between two help checks of a mob. */
	public static final long TICK_INTERVAL = 20L;
	/** The distance in which the mobs of one natural spawn in one tick are one pack, in blocks. */
	private static final double PACK_DISTANCE = 16.0;

	/**
	 * The help of a mob for its kin. The help is over when the game time is at the end or later.
	 *
	 * @param player the player that the mob helps against
	 * @param end the game time of the end of the help
	 * @param attack true if the mob attacks the player, false if it runs
	 */
	public record Help(UUID player, long end, boolean attack) {
		public static final Codec<Help> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				UUIDUtil.CODEC.fieldOf("player").forGetter(Help::player),
				Codec.LONG.fieldOf("end").forGetter(Help::end),
				Codec.BOOL.optionalFieldOf("attack", true).forGetter(Help::attack)
		).apply(instance, Help::new));
	}

	public static final Codec<KinGroups> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.LONG.optionalFieldOf("next_id", 1L).forGetter(groups -> groups.nextId),
			Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("members", Map.of())
					.forGetter(groups -> {
						Map<String, Integer> out = new HashMap<>();
						groups.members.forEach((id, count) -> out.put(Long.toString(id), count));
						return out;
					})
	).apply(instance, KinGroups::new));

	public static final SavedDataType<KinGroups> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("kin_groups"), KinGroups::new, CODEC, null);

	/** The last natural spawn of each species in each dimension, for the packs. The game does not save it. */
	private static final Map<String, LastSpawn> LAST_SPAWNS = new HashMap<>();

	private record LastSpawn(long tick, Vec3 pos, long group) {
	}

	private long nextId = 1L;
	private final Map<Long, Integer> members = new HashMap<>();

	public KinGroups() {
	}

	private KinGroups(long nextId, Map<String, Integer> members) {
		this.nextId = nextId;
		members.forEach((id, count) -> this.members.put(Long.parseLong(id), count));
	}

	public static KinGroups get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/**
	 * Returns the count of members of the group.
	 */
	public int members(long group) {
		return members.getOrDefault(group, 0);
	}

	/**
	 * Makes a new group with the mob as its first member.
	 */
	public long newGroup(Mob mob) {
		long id = nextId++;
		join(mob, id);
		return id;
	}

	/**
	 * Puts the mob in the group. It leaves its old group.
	 */
	public void join(Mob mob, long group) {
		Long old = mob.getAttached(ModAttachments.KIN_GROUP);
		if (old != null) {
			if (old == group) {
				return;
			}
			leave(old);
		}
		members.merge(group, 1, Integer::sum);
		mob.setAttached(ModAttachments.KIN_GROUP, group);
		setDirty();
	}

	/**
	 * Takes a mob that leaves the world for good out of its group: it died, it despawned, or the game discarded it. A
	 * mob that the world saves stays in its group. A group with no members goes out of the save.
	 */
	public static void onUnload(Entity entity, ServerLevel level) {
		Entity.RemovalReason reason = entity.getRemovalReason();
		if (!(entity instanceof Mob mob) || reason == null || !reason.shouldDestroy()) {
			return;
		}
		Long group = mob.getAttached(ModAttachments.KIN_GROUP);
		if (group != null) {
			KinGroups groups = get(level.getServer());
			groups.leave(group);
			groups.setDirty();
		}
	}

	private void leave(long group) {
		members.computeIfPresent(group, (id, count) -> count > 1 ? count - 1 : null);
	}

	/**
	 * Gives a new mob its kin group. The mobs of one natural spawn in one tick, near each other, are one pack.
	 */
	public static void onSpawn(Mob mob, ServerLevel level, EntitySpawnReason reason) {
		// A bred baby joined the group of its parents before. One with no parents in the world starts its own group.
		if (mob.hasAttached(ModAttachments.KIN_GROUP)) {
			return;
		}
		KinGroups groups = get(level.getServer());
		boolean natural = reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION;
		String key = level.dimension().identifier() + " " + EntityType.getKey(mob.getType());
		LastSpawn last = LAST_SPAWNS.get(key);
		long now = level.getGameTime();
		if (natural && last != null && last.tick() == now && last.pos().distanceTo(mob.position()) <= PACK_DISTANCE
				&& groups.members(last.group()) < MAX_MEMBERS) {
			groups.join(mob, last.group());
			return;
		}
		long group = groups.newGroup(mob);
		if (natural) {
			LAST_SPAWNS.put(key, new LastSpawn(now, mob.position(), group));
		}
	}

	/**
	 * Gives a bred baby the kin group of its parents. When the parents are not in one group, or the group is full, the
	 * baby and its two parents start a new group.
	 */
	public static void onBorn(Mob baby, ServerLevel level, Mob first, Mob second) {
		KinGroups groups = get(level.getServer());
		Long a = first == null ? null : first.getAttached(ModAttachments.KIN_GROUP);
		Long b = second == null ? null : second.getAttached(ModAttachments.KIN_GROUP);
		if (a != null && a.equals(b) && groups.members(a) < MAX_MEMBERS) {
			groups.join(baby, a);
			return;
		}
		long group = groups.newGroup(baby);
		if (first != null) {
			groups.join(first, group);
		}
		if (second != null && second != first) {
			groups.join(second, group);
		}
	}

	/**
	 * Returns the kin of the mob that can help it: the mobs of its kin group in 16 blocks with the same major family,
	 * with no help now and no cooldown, the nearest first.
	 */
	public static List<Mob> kinOf(Mob mob, ServerLevel level) {
		Long group = mob.getAttached(ModAttachments.KIN_GROUP);
		Optional<net.minecraft.resources.Identifier> family = majorFamily(mob);
		if (group == null || family.isEmpty()) {
			return List.of();
		}
		long now = level.getGameTime();
		return level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(HELP_RADIUS), other -> other != mob
				&& other.isAlive() && other.getType() == mob.getType()
				&& group.equals(other.getAttached(ModAttachments.KIN_GROUP))
				&& majorFamily(other).equals(family) && free(other, now)).stream()
				.sorted(Comparator.comparingDouble(other -> other.distanceToSqr(mob))).toList();
	}

	private static Optional<net.minecraft.resources.Identifier> majorFamily(Mob mob) {
		CarriedGenes carried = mob.getAttached(ModAttachments.GENES);
		if (carried == null || carried.family().kind() == FamilyResult.Kind.NEUTRAL) {
			return Optional.empty();
		}
		return carried.family().first();
	}

	private static boolean free(Mob mob, long now) {
		Help help = mob.getAttached(ModAttachments.KIN_HELP);
		return help == null || now >= help.end() + COOLDOWN_TICKS;
	}

	/**
	 * Calls the kin of a mob that a player hurt. At most {@link #MAX_HELPERS} help, the nearest first.
	 *
	 * @return the mobs that help
	 */
	public static List<Mob> onPlayerHurt(Mob mob, Player player, ServerLevel level) {
		if (player.isCreative() || player.isSpectator()) {
			return List.of();
		}
		long now = level.getGameTime();
		List<Mob> helpers = kinOf(mob, level).stream().limit(MAX_HELPERS).toList();
		List<Mob> helping = new java.util.ArrayList<>();
		for (Mob helper : helpers) {
			boolean attack = canAttack(helper);
			if (attack && level.getDifficulty() == Difficulty.PEACEFUL) {
				continue;
			}
			if (attack) {
				helper.setTarget(player);
				helper.setAttached(ModAttachments.KIN_HELP, new Help(player.getUUID(), now + HELP_TICKS, true));
			} else {
				// A mob that cannot attack runs from the player, as from a hit.
				helper.setLastHurtByMob(player);
				helper.setAttached(ModAttachments.KIN_HELP, new Help(player.getUUID(), now + FLEE_TICKS, false));
			}
			helping.add(helper);
		}
		return helping;
	}

	/**
	 * Returns true if the mob can attack: a monster, a neutral mob, or a mob that is not an animal. A passive animal,
	 * such as a cow, cannot.
	 */
	public static boolean canAttack(Mob mob) {
		return mob instanceof net.minecraft.world.entity.monster.Enemy || mob instanceof net.minecraft.world.entity.NeutralMob
				|| !(mob instanceof net.minecraft.world.entity.animal.Animal);
	}

	/**
	 * Ends the help of a mob when its time is over, when the player died, or when the player is more than 32 blocks
	 * away. A helper that ends its help stops its target on the player.
	 */
	public static void tick(Mob mob, ServerLevel level) {
		Help help = mob.getAttached(ModAttachments.KIN_HELP);
		if (help == null || !help.attack()) {
			return;
		}
		long now = level.getGameTime();
		Player player = level.getPlayerByUUID(help.player());
		if (now < help.end()) {
			if (player == null || !player.isAlive() || player.distanceTo(mob) > LEAVE_DISTANCE) {
				mob.setAttached(ModAttachments.KIN_HELP, new Help(help.player(), now, true));
				if (player == null || mob.getTarget() == player) {
					mob.setTarget(null);
				}
			}
		} else if (now - help.end() < TICK_INTERVAL && player != null && mob.getTarget() == player) {
			// The help is over. The mob stops its target one time. Its own AI can target the player again.
			mob.setTarget(null);
		}
	}

	/**
	 * Returns true if the death of the mob counts for the kin pressure: it died while it helped, or in the 5 seconds
	 * after its help ended.
	 */
	public static boolean diedHelping(Mob mob, long now) {
		Help help = mob.getAttached(ModAttachments.KIN_HELP);
		return help != null && now < help.end() + KIN_DEATH_TICKS;
	}

	/**
	 * Clears the last natural spawns. The tests use it.
	 */
	public static void clearSpawns() {
		LAST_SPAWNS.clear();
	}
}
