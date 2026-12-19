package io.github.stivengjekaj.originofspawns.galapagos;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.FeatherColor;
import io.github.stivengjekaj.originofspawns.finch.Finch;
import io.github.stivengjekaj.originofspawns.notebook.Records;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/**
 * Follows the voyage of each player: the finches that the player sees, the isles of the Galapagos that the player
 * stands on, and the Beagle that the player enters. They give the 3 records of the voyage.
 */
public final class Voyage {
	/** The record of all 6 beaks. */
	public static final String VARIATION_IN_A_NATURAL_STATE = "variation_in_a_natural_state";
	/** The record of the first isle of a Galapagos. */
	public static final String GALAPAGOS_ARCHIPELAGO = "galapagos_archipelago";
	/** The record of the first visit to the Beagle. */
	public static final String ON_THE_VOYAGE = "on_the_voyage";
	/** A finch shows to a player in this many blocks. */
	public static final double SEEN_RADIUS = 16.0;
	/** A finch shows after this many seconds in view. */
	public static final int SEEN_SECONDS = 1;

	private static final Map<UUID, Map<UUID, Integer>> NEAR = new HashMap<>();

	private Voyage() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(Voyage::tick);
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> NEAR.remove(handler.getPlayer().getUUID()));
	}

	public static VoyageNotes notes(ServerPlayer player) {
		return player.getAttachedOrElse(ModAttachments.VOYAGE, VoyageNotes.NONE);
	}

	private static void tick(MinecraftServer server) {
		if (server.getTickCount() % 20 != 0) {
			return;
		}
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (!player.isSpectator()) {
				watchFinches(player);
				checkIsle(player);
				checkBeagle(player);
			}
		}
	}

	/**
	 * Counts a second for each finch that the player sees in 16 blocks. A finch in view for a second shows its beak
	 * and its color.
	 */
	public static void watchFinches(ServerPlayer player) {
		Map<UUID, Integer> seconds = NEAR.computeIfAbsent(player.getUUID(), uuid -> new HashMap<>());
		ServerLevel level = player.level();
		seconds.keySet().removeIf(uuid -> level.getEntity(uuid) == null);
		for (Finch finch : level.getEntitiesOfClass(Finch.class, player.getBoundingBox().inflate(SEEN_RADIUS),
				finch -> finch.isAlive() && finch.distanceTo(player) <= SEEN_RADIUS && player.hasLineOfSight(finch))) {
			if (seconds.merge(finch.getUUID(), 1, Integer::sum) >= SEEN_SECONDS) {
				see(player, finch);
			}
		}
	}

	/**
	 * Notes the beak and the color of the finch. A new beak goes on the plate, and all 6 give the record.
	 *
	 * @return true if the beak is new to the player
	 */
	public static boolean see(ServerPlayer player, Finch finch) {
		return see(player, finch.beak(), finch.color());
	}

	/**
	 * Notes a beak and a feather color, of a living finch or of one that a sequencer read.
	 *
	 * @return true if the beak is new to the player
	 */
	public static boolean see(ServerPlayer player, Beak beak, FeatherColor color) {
		VoyageNotes notes = notes(player);
		boolean newBeak = !notes.beaks().containsKey(beak);
		VoyageNotes more = notes.withFinch(beak, color);
		if (!more.equals(notes)) {
			player.setAttached(ModAttachments.VOYAGE, more);
		}
		if (newBeak) {
			player.sendSystemMessage(Component.translatable("message.originofspawns.finch.new_beak",
					Component.translatable("finch.originofspawns." + beak.getSerializedName())));
		}
		if (more.beaks().size() >= Beak.values().length) {
			Records.grant(player, VARIATION_IN_A_NATURAL_STATE);
		}
		return newBeak;
	}

	/**
	 * Notes the isle that the player stands on. A player in a boat or in the water is not on the isle.
	 *
	 * @return true if the player stands on an isle
	 */
	public static boolean checkIsle(ServerPlayer player) {
		if (!player.onGround() || player.isInWater() || player.isPassenger()) {
			return false;
		}
		ServerLevel level = player.level();
		BlockPos pos = player.blockPosition();
		var start = Galapagos.startAt(level, pos);
		var isle = Galapagos.isleAt(level, pos, 0);
		if (start.isEmpty() || isle.isEmpty()) {
			return false;
		}
		BlockPos center = start.get().getChunkPos().getMiddleBlockPosition(0);
		VoyageNotes notes = notes(player);
		if (!notes.isles().containsKey(isle.get().isleId())) {
			player.setAttached(ModAttachments.VOYAGE, notes.withIsle(isle.get().isleId(),
					VoyageNotes.Isle.of(isle.get(), center.getX(), center.getZ())));
		}
		Records.grant(player, GALAPAGOS_ARCHIPELAGO);
		return true;
	}

	/**
	 * Gives the record of the Beagle when the player is in a piece of it.
	 *
	 * @return true if the player is in the Beagle
	 */
	public static boolean checkBeagle(ServerPlayer player) {
		ServerLevel level = player.level();
		Structure beagle = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValue(ModStructures.BEAGLE_KEY);
		if (beagle == null) {
			return false;
		}
		BlockPos pos = player.blockPosition();
		StructureStart start = level.structureManager().getStructureWithPieceAt(pos.getX(), pos.getY(), pos.getZ(), beagle);
		if (!start.isValid()) {
			return false;
		}
		Records.grant(player, ON_THE_VOYAGE);
		return true;
	}
}
