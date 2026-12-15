package io.github.stivengjekaj.originofspawns.player;

import java.util.Locale;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/**
 * Does the picks that a player makes in the notebook, after a check.
 */
public final class PlayerActions {
	private PlayerActions() {
	}

	public static void register() {
		PayloadTypeRegistry.serverboundPlay().register(PlayerActionPayload.TYPE, PlayerActionPayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(PlayerActionPayload.TYPE,
				(payload, context) -> handle(context.player(), payload));
	}

	/**
	 * Does one pick. The inherited gene and the school are picked one time only. A pick that is not valid does nothing.
	 *
	 * @return the result of the pick
	 */
	public static PlayerPerks.Result handle(ServerPlayer player, PlayerActionPayload payload) {
		PlayerEvolution data = PlayerEvolution.of(player);
		PlayerPerks.Result result = switch (payload.action()) {
			case INHERITED -> pickInherited(player, data, payload.value());
			case SCHOOL -> pickSchool(player, data, payload.value());
			case PUT -> {
				Identifier id = Identifier.tryParse(payload.value());
				yield id == null || !data.firstStartDone() ? PlayerPerks.Result.NO_SUCH_PERK
						: PlayerPerks.put(player, payload.slot(), id);
			}
			case REMOVE -> {
				if (!PlayerPerks.isOpen(data, payload.slot())) {
					yield PlayerPerks.Result.SLOT_CLOSED;
				}
				PlayerPerks.remove(player, payload.slot());
				yield PlayerPerks.Result.DONE;
			}
			case REROLL -> PlayerPerks.reroll(player, payload.slot());
			case EXPORT -> {
				exportWorld(player);
				yield PlayerPerks.Result.DONE;
			}
			case LINEAGE_MODE -> {
				// Only the host picks, one time. Another pick does nothing, with no message.
				PlayerLineages.get(player.level().getServer()).pick(player, payload.value().equals("on"));
				yield PlayerPerks.Result.DONE;
			}
		};
		if (result != PlayerPerks.Result.DONE) {
			player.sendSystemMessage(Component.translatable("message.originofspawns.perk."
					+ result.name().toLowerCase(Locale.ROOT)), true);
		}
		return result;
	}

	/**
	 * Exports the world for the notebook button. A player with permission level 2, or the owner of a single player
	 * world, gets the export. Another player gets a message.
	 */
	private static void exportWorld(ServerPlayer player) {
		if (!io.github.stivengjekaj.originofspawns.export.WorldExport.mayExport(player)) {
			player.sendSystemMessage(Component.translatable("message.originofspawns.export.operator"));
			return;
		}
		java.util.UUID id = player.getUUID();
		var server = player.level().getServer();
		java.util.function.Consumer<Component> send = message -> {
			ServerPlayer now = server.getPlayerList().getPlayer(id);
			if (now != null) {
				now.sendSystemMessage(message);
			}
		};
		io.github.stivengjekaj.originofspawns.export.WorldExport.request(server, send, send, id);
	}

	private static PlayerPerks.Result pickInherited(ServerPlayer player, PlayerEvolution data, String value) {
		Identifier id = Identifier.tryParse(value);
		if (data.inherited.isPresent() || id == null
				|| player.level().registryAccess().lookupOrThrow(ModRegistries.INHERITED_GENE).getValue(id) == null) {
			return PlayerPerks.Result.NO_SUCH_PERK;
		}
		data.inherited = Optional.of(id);
		data.inheritedUse = 0.0;
		data.inheritedTier = 1;
		data.dirty = true;
		data.save(player);
		PlayerEffects.refreshAttributes(player);
		io.github.stivengjekaj.originofspawns.notebook.Records.grant(player, io.github.stivengjekaj.originofspawns.notebook.Records.INSTINCT);
		return PlayerPerks.Result.DONE;
	}

	private static PlayerPerks.Result pickSchool(ServerPlayer player, PlayerEvolution data, String value) {
		Optional<PlayerEvolution.School> school = java.util.Arrays.stream(PlayerEvolution.School.values())
				.filter(one -> one.getSerializedName().equals(value)).findFirst();
		if (data.school.isPresent() || data.inherited.isEmpty() || school.isEmpty()) {
			return PlayerPerks.Result.NO_SUCH_PERK;
		}
		data.school = school;
		PlayerPerks.ensureOffers(player, data);
		data.dirty = true;
		data.save(player);
		return PlayerPerks.Result.DONE;
	}
}
