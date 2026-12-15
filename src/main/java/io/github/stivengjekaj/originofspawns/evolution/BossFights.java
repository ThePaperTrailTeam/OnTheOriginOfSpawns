package io.github.stivengjekaj.originofspawns.evolution;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/**
 * The fights of the bosses that are still on. A fight starts when a player hurts a boss. The boss wins the fight when
 * it lives and no player that hurt it is alive in 128 blocks for 60 seconds, or when it unloads or despawns. The death
 * of the boss ends the fight as a defeat. When the server stops, each fight that is on goes into the data of its boss,
 * and it goes on when the boss loads again.
 */
public final class BossFights {
	/** A player that hurt the boss counts as near in this many blocks. */
	public static final double RANGE = 128.0;
	/** The boss wins after this many ticks with no player that hurt it near. */
	public static final int AWAY_TICKS = 1200;

	/** One fight that is on: the players that hurt the boss, and the ticks with none of them near. */
	private static final class Fight {
		private final Set<UUID> players = new HashSet<>();
		private int away;
	}

	private static final Map<Mob, Fight> ACTIVE = new IdentityHashMap<>();

	/**
	 * A fight in the data of its boss: the players that hurt the boss, and the ticks with none of them near.
	 */
	public record Saved(List<UUID> players, int away) {
		public static final com.mojang.serialization.Codec<Saved> CODEC =
				com.mojang.serialization.codecs.RecordCodecBuilder.create(instance -> instance.group(
						net.minecraft.core.UUIDUtil.CODEC.listOf().fieldOf("players").forGetter(Saved::players),
						com.mojang.serialization.Codec.INT.optionalFieldOf("away", 0).forGetter(Saved::away)
				).apply(instance, Saved::new));
	}

	private BossFights() {
	}

	public static void register() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			if (entity instanceof Mob mob && source.getEntity() instanceof ServerPlayer player && mob.isAlive()) {
				onHurt(mob, player);
			}
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 == 0) {
				check(server, 20);
			}
		});
		ServerEntityEvents.ENTITY_UNLOAD.register(BossFights::onUnload);
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (entity instanceof Mob mob) {
				restore(mob);
			}
		});
		// The server saves the entities after this event, so each fight that is on goes into the save.
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> List.copyOf(ACTIVE.keySet()).forEach(BossFights::store));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> ACTIVE.clear());
	}

	/**
	 * Starts or joins the fight of a boss that a player hurt.
	 */
	public static void onHurt(Mob mob, ServerPlayer player) {
		if (!(mob.level() instanceof ServerLevel level) || Lineage.bossOf(level.getServer(), mob.getType()).isEmpty()) {
			return;
		}
		Fight fight = ACTIVE.computeIfAbsent(mob, ignored -> new Fight());
		fight.players.add(player.getUUID());
		fight.away = 0;
	}

	/**
	 * Returns the players that hurt the boss in the fight that is on, or none.
	 */
	public static Set<UUID> fighters(Mob mob) {
		Fight fight = ACTIVE.get(mob);
		return fight == null ? Set.of() : Set.copyOf(fight.players);
	}

	/**
	 * Ends the fight at the death of the boss, and returns the players that hurt it.
	 */
	public static Set<UUID> endByDefeat(Mob mob) {
		Fight fight = ACTIVE.remove(mob);
		return fight == null ? Set.of() : fight.players;
	}

	/**
	 * Adds the ticks to each fight with no player that hurt the boss alive in 128 blocks. A fight with 60 seconds of
	 * such ticks ends: the boss won.
	 */
	public static void check(MinecraftServer server, int ticks) {
		for (Mob mob : List.copyOf(ACTIVE.keySet())) {
			Fight fight = ACTIVE.get(mob);
			if (fight == null || mob.isRemoved() || mob.isDeadOrDying()) {
				continue;
			}
			boolean near = false;
			for (UUID id : fight.players) {
				ServerPlayer player = server.getPlayerList().getPlayer(id);
				if (player != null && player.isAlive() && player.level() == mob.level()
						&& player.distanceToSqr(mob) <= RANGE * RANGE) {
					near = true;
					break;
				}
			}
			fight.away = near ? 0 : fight.away + ticks;
			if (fight.away >= AWAY_TICKS) {
				won(mob);
			}
		}
	}

	/**
	 * Puts the fight of the boss into its data, for the stop of the server. The unload of the boss then does not end the
	 * fight.
	 */
	public static void store(Mob mob) {
		Fight fight = ACTIVE.get(mob);
		if (fight != null && mob.isAlive()) {
			mob.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.BOSS_FIGHT,
					new Saved(List.copyOf(fight.players), fight.away));
		}
	}

	/**
	 * Gives a boss that loads its fight back from its data.
	 */
	public static void restore(Mob mob) {
		Saved saved = mob.getAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.BOSS_FIGHT);
		if (saved == null) {
			return;
		}
		mob.removeAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.BOSS_FIGHT);
		Fight fight = ACTIVE.computeIfAbsent(mob, ignored -> new Fight());
		fight.players.addAll(saved.players());
		fight.away = saved.away();
	}

	/**
	 * Ends or keeps the fight of a boss that unloads. The world calls it. A test calls it too.
	 */
	public static void onUnload(Entity entity, ServerLevel level) {
		if (entity instanceof Mob mob && ACTIVE.containsKey(mob)) {
			// A boss with its fight in its data unloads for the stop of the server. Its fight goes on after the start.
			if (mob.hasAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.BOSS_FIGHT)) {
				ACTIVE.remove(mob);
				return;
			}
			// A removed entity is not alive, so the health tells a death from a despawn.
			if (mob.getRemovalReason() == Entity.RemovalReason.KILLED || mob.isDeadOrDying()) {
				ACTIVE.remove(mob);
				return;
			}
			won(mob);
		}
	}

	private static void won(Mob mob) {
		Fight fight = ACTIVE.remove(mob);
		if (fight != null && mob.level() instanceof ServerLevel level) {
			Lineage.bossOf(level.getServer(), mob.getType())
					.ifPresent(boss -> Lineage.onWon(mob, level, boss, fight.players));
		}
	}
}
