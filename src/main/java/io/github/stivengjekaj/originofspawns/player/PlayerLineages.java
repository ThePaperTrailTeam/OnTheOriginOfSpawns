package io.github.stivengjekaj.originofspawns.player;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * Lineage mode of the world. The host picks it one time on the fifth first start page, and it does not change later.
 */
public final class PlayerLineages extends SavedData {
	/**
	 * The lineage mode of the world: not picked yet, off, or on.
	 */
	public enum Mode implements StringRepresentable {
		UNSET,
		OFF,
		ON;

		public static final Codec<Mode> CODEC = StringRepresentable.fromEnum(Mode::values);

		@Override
		public String getSerializedName() {
			return name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	public static final Codec<PlayerLineages> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Mode.CODEC.optionalFieldOf("mode", Mode.UNSET).forGetter(data -> data.mode)
	).apply(instance, PlayerLineages::new));

	public static final SavedDataType<PlayerLineages> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("player_lineages"), PlayerLineages::new, CODEC, null);

	private Mode mode = Mode.UNSET;

	public PlayerLineages() {
	}

	private PlayerLineages(Mode mode) {
		this.mode = mode;
	}

	public static PlayerLineages get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public Mode mode() {
		return mode;
	}

	/**
	 * Returns true when the world has lineage mode on.
	 */
	public static boolean on(MinecraftServer server) {
		return get(server).mode == Mode.ON;
	}

	/**
	 * Returns true if the player is the host of the world: the owner of a single player world, or an operator of a
	 * server.
	 */
	public static boolean isHost(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		return server.isSingleplayerOwner(player.nameAndId()) || server.getPlayerList().isOp(player.nameAndId());
	}

	/**
	 * Sets the mode one time. The host picks it, and a second pick does nothing.
	 *
	 * @return true if the mode changed
	 */
	public boolean pick(ServerPlayer player, boolean on) {
		return pick(isHost(player), on);
	}

	/**
	 * Sets the mode one time, when the pick comes from the host.
	 *
	 * @return true if the mode changed
	 */
	public boolean pick(boolean host, boolean on) {
		if (mode != Mode.UNSET || !host) {
			return false;
		}
		mode = on ? Mode.ON : Mode.OFF;
		setDirty();
		return true;
	}
}
