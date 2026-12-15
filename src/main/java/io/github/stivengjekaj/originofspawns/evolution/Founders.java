package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.notebook.WorldHistory;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The founder effect: a few mobs of one species that arrive in a new place together start a local pool of their own
 * genes. They arrive through a Nether portal, or a player moves them far on leads, in boats, or in minecarts.
 */
public final class Founders {
	/**
	 * The spawn place of a mob that took its genes from a pool, and that pool.
	 *
	 * @param local the id of the local pool, or 0 for the pool of the category
	 */
	public record Origin(ResourceKey<Level> dimension, BlockPos pos, BiomeCategory category, int local) {
		public static final Codec<Origin> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(Origin::dimension),
				BlockPos.CODEC.fieldOf("pos").forGetter(Origin::pos),
				BiomeCategory.CODEC.fieldOf("category").forGetter(Origin::category),
				Codec.INT.optionalFieldOf("local", 0).forGetter(Origin::local)
		).apply(instance, Origin::new));
	}

	/** The founders of a group. */
	public static final int GROUP = 3;
	/** The founders of a group in a radiating category. */
	public static final int RADIATING_GROUP = 2;
	/** The founders must be this far from their spawn place, in blocks. */
	public static final int TRAVEL = 256;
	/** The founders must be this near to each other, in blocks. */
	public static final double NEAR = 16.0;
	/** The founders go through portals in this many ticks. */
	public static final long PORTAL_TICKS = 1200L;
	/** The second check of the travel trigger comes this many ticks after the first. */
	public static final long CHECK_DELAY = 1200L;
	/** No founder pool starts this near to a local pool of the same species, in blocks. */
	public static final int POOL_GAP = 128;
	/** The players in this many blocks get the founder message. */
	public static final double MESSAGE_RADIUS = 128.0;

	private record Arrival(UUID mob, long time) {
	}

	private static final Map<ResourceKey<Level>, List<Arrival>> ARRIVALS = new HashMap<>();

	private Founders() {
	}

	/**
	 * Keeps the spawn place and the pool of a mob that takes its genes from a pool.
	 */
	public static void markOrigin(Mob mob, ServerLevel level, BiomeCategory category, Optional<LocalPool> local) {
		mob.setAttached(ModAttachments.FOUNDER_ORIGIN, new Origin(level.dimension(), mob.blockPosition(), category,
				local.map(LocalPool::id).orElse(0)));
	}

	/**
	 * Returns true if a player moves the mob now: on a lead, in a boat, or in a minecart.
	 */
	public static boolean carried(Mob mob) {
		return mob.getLeashHolder() instanceof Player || mob.getVehicle() instanceof AbstractBoat
				|| mob.getVehicle() instanceof AbstractMinecart;
	}

	/**
	 * Follows a mob that a player moves. When it leaves the lead or the vehicle, and 60 seconds later, it checks for a
	 * founder group.
	 *
	 * @return the new pool, if one starts
	 */
	public static Optional<LocalPool> everySecond(Mob mob, ServerLevel level) {
		if (!mob.hasAttached(ModAttachments.FOUNDER_ORIGIN)) {
			return Optional.empty();
		}
		if (carried(mob)) {
			mob.setAttached(ModAttachments.FOUNDER_MOVED, true);
			mob.removeAttached(ModAttachments.FOUNDER_RELEASED);
			return Optional.empty();
		}
		if (!mob.getAttachedOrElse(ModAttachments.FOUNDER_MOVED, false)) {
			return Optional.empty();
		}
		long now = level.getGameTime();
		Long released = mob.getAttached(ModAttachments.FOUNDER_RELEASED);
		if (released == null) {
			mob.setAttached(ModAttachments.FOUNDER_RELEASED, now);
			return checkTravel(mob, level);
		}
		if (now - released >= CHECK_DELAY && now - released < CHECK_DELAY + 20L) {
			return checkTravel(mob, level);
		}
		if (now - released >= CHECK_DELAY + 20L) {
			mob.removeAttached(ModAttachments.FOUNDER_MOVED);
			mob.removeAttached(ModAttachments.FOUNDER_RELEASED);
		}
		return Optional.empty();
	}

	/**
	 * Returns true if the mob is far from its spawn place, in a line, in the same dimension.
	 */
	public static boolean traveled(Mob mob, ServerLevel level) {
		Origin origin = mob.getAttached(ModAttachments.FOUNDER_ORIGIN);
		return origin != null && origin.dimension().equals(level.dimension())
				&& origin.pos().distSqr(mob.blockPosition()) >= (double) TRAVEL * TRAVEL;
	}

	private static Optional<LocalPool> checkTravel(Mob mob, ServerLevel level) {
		if (!traveled(mob, level)) {
			return Optional.empty();
		}
		List<Mob> group = level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(NEAR),
				other -> other.getType() == mob.getType() && other.isAlive() && !carried(other)
						&& other.getAttachedOrElse(ModAttachments.FOUNDER_MOVED, false) && traveled(other, level));
		return found(level, together(group));
	}

	/**
	 * Counts a mob that arrived through a portal. When enough mobs of its species arrived in 1 minute near it, they
	 * found a pool.
	 *
	 * @return the new pool, if one starts
	 */
	public static Optional<LocalPool> onPortal(Entity entity, ServerLevel level) {
		if (!(entity instanceof Mob mob) || !mob.hasAttached(ModAttachments.FOUNDER_ORIGIN)) {
			return Optional.empty();
		}
		long now = level.getGameTime();
		List<Arrival> arrivals = ARRIVALS.computeIfAbsent(level.dimension(), key -> new ArrayList<>());
		arrivals.removeIf(arrival -> now - arrival.time() > PORTAL_TICKS);
		arrivals.add(new Arrival(mob.getUUID(), now));
		List<UUID> recent = arrivals.stream().map(Arrival::mob).toList();
		List<Mob> group = level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(NEAR),
				other -> other.getType() == mob.getType() && other.isAlive() && recent.contains(other.getUUID()));
		Optional<LocalPool> pool = found(level, together(group));
		pool.ifPresent(started -> arrivals.removeIf(arrival -> group.stream().anyMatch(other -> other.getUUID()
				.equals(arrival.mob()))));
		return pool;
	}

	/**
	 * Returns the mobs of the group that are in {@link #NEAR} blocks of all the others. The mob that is far from the
	 * most others goes first, until all are near.
	 */
	public static List<Mob> together(List<Mob> group) {
		List<Mob> result = new ArrayList<>(group);
		while (result.size() > 1) {
			Mob worst = null;
			long worstCount = 0L;
			double worstSum = 0.0;
			for (Mob mob : result) {
				long count = result.stream().filter(other -> other.distanceToSqr(mob) > NEAR * NEAR).count();
				double sum = result.stream().mapToDouble(other -> other.distanceToSqr(mob)).sum();
				if (count > worstCount || count == worstCount && count > 0 && sum > worstSum) {
					worst = mob;
					worstCount = count;
					worstSum = sum;
				}
			}
			if (worst == null) {
				break;
			}
			result.remove(worst);
		}
		return result;
	}

	/**
	 * Starts a founder pool from the group, when the rules allow it: enough founders, no local pool of the species
	 * near, and the daily cooldown.
	 *
	 * @return the new pool, if one starts
	 */
	public static Optional<LocalPool> found(ServerLevel level, List<Mob> founders) {
		// The pool scope global has no local pools, so no founder effect and no invasion.
		if (founders.isEmpty() || PoolScopes.isGlobal(level.getServer())) {
			return Optional.empty();
		}
		Mob first = founders.getFirst();
		if (NeutralMobs.outsidePool(first) || NeutralMobs.borrowsPool(first)) {
			return Optional.empty();
		}
		var server = level.getServer();
		long day = Evolution.today(server);
		Identifier species = NeutralMobs.poolSpecies(first.getType());
		Vec3 middle = founders.stream().map(Mob::position).reduce(Vec3.ZERO, Vec3::add).scale(1.0 / founders.size());
		BlockPos center = BlockPos.containing(middle);
		BiomeCategory category = BiomeCategory.of(level.getBiome(center));
		PopulationEvents events = PopulationEvents.get(server);
		boolean radiating = events.radiating(category, day);
		if (founders.size() < (radiating ? RADIATING_GROUP : GROUP)
				|| events.founders(species, day) >= (radiating ? 2 : 1)) {
			return Optional.empty();
		}
		LocalPools locals = LocalPools.get(server);
		for (LocalPool pool : locals.pools(species)) {
			if (pool.dimension().equals(level.dimension())
					&& pool.center().distSqr(center) < Math.pow(pool.radius() + POOL_GAP, 2)) {
				return Optional.empty();
			}
		}
		Map<Identifier, Float> genes = new HashMap<>();
		Map<BiomeCategory, Integer> homes = new HashMap<>();
		for (Mob founder : founders) {
			CarriedGenes carried = founder.getAttached(ModAttachments.GENES);
			if (carried != null) {
				carried.genes().forEach(gene -> genes.merge(gene, 1.0F / founders.size(), Float::sum));
			}
			Origin origin = founder.getAttached(ModAttachments.FOUNDER_ORIGIN);
			if (origin != null) {
				homes.merge(origin.category(), 1, Integer::sum);
			}
		}
		BiomeCategory home = homes.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey)
				.orElse(category);
		Optional<BiomeCategory> invader = home != category ? Optional.of(home) : Optional.empty();
		LocalPool pool = locals.start(species, category, level.dimension(), center, genes, day,
				new LocalPool.State(founders.size(), invader, 0), GenePools.get(server));
		events.countFounders(species, day);
		for (Mob founder : founders) {
			markOrigin(founder, level, category, Optional.of(pool));
			founder.removeAttached(ModAttachments.FOUNDER_MOVED);
			founder.removeAttached(ModAttachments.FOUNDER_RELEASED);
		}
		Component message = Component.translatable("message.originofspawns.event.founder", founders.size(),
				Extinction.plural(species));
		for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(center).inflate(MESSAGE_RADIUS))) {
			player.sendSystemMessage(message);
		}
		String place = center.getX() + ", " + center.getY() + ", " + center.getZ();
		WorldHistory.get(server).add(day, "founder", "founder", Optional.of(species), Optional.of(category),
				founders.size(), Extinction.plural(species), Extinction.biomes(home), place);
		invader.ifPresent(from -> Invasions.announceStart(server, species, from, category, day));
		return Optional.of(pool);
	}
}
