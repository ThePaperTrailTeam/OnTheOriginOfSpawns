package io.github.stivengjekaj.originofspawns.player;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * A pick of the player in the notebook: the inherited gene, the school, or a change of a perk slot. The client sends
 * it, and the server checks it.
 *
 * @param action the kind of the pick
 * @param slot the perk slot, from 0 to 6, for a change of a slot
 * @param value the id of the inherited gene or of the perk, the name of the school, or "on" or "off" for lineage mode
 */
public record PlayerActionPayload(Action action, int slot, String value) implements CustomPacketPayload {
	public static final Type<PlayerActionPayload> TYPE = new Type<>(OriginOfSpawns.id("player_action"));

	public enum Action {
		INHERITED,
		SCHOOL,
		PUT,
		REMOVE,
		REROLL,
		LINEAGE_MODE,
		EXPORT
	}

	private static final StreamCodec<RegistryFriendlyByteBuf, Action> ACTION_CODEC =
			ByteBufCodecs.VAR_INT.map(index -> Action.values()[Math.clamp(index, 0, Action.values().length - 1)],
					Action::ordinal).cast();

	public static final StreamCodec<RegistryFriendlyByteBuf, PlayerActionPayload> STREAM_CODEC = StreamCodec.composite(
			ACTION_CODEC, PlayerActionPayload::action,
			ByteBufCodecs.VAR_INT.cast(), PlayerActionPayload::slot,
			ByteBufCodecs.stringUtf8(256).cast(), PlayerActionPayload::value,
			PlayerActionPayload::new);

	@Override
	public Type<PlayerActionPayload> type() {
		return TYPE;
	}
}
