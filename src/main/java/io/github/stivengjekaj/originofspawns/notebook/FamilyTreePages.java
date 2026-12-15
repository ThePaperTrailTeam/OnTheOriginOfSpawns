package io.github.stivengjekaj.originofspawns.notebook;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.player.PlayerLineages;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

/**
 * The lineage mode of the world for the notebook: the mode, and if the player is the host that picks it.
 */
public record FamilyTreePages(PlayerLineages.Mode mode, boolean host) {
	public static final FamilyTreePages EMPTY = new FamilyTreePages(PlayerLineages.Mode.UNSET, false);

	public static final Codec<FamilyTreePages> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			PlayerLineages.Mode.CODEC.fieldOf("mode").forGetter(FamilyTreePages::mode),
			Codec.BOOL.fieldOf("host").forGetter(FamilyTreePages::host)
	).apply(instance, FamilyTreePages::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, FamilyTreePages> STREAM_CODEC =
			ByteBufCodecs.fromCodecWithRegistries(CODEC);

	/**
	 * Returns true when the first start shows the page of lineage mode: the host did not pick the mode yet.
	 */
	public boolean asksMode() {
		return host && mode == PlayerLineages.Mode.UNSET;
	}

	public static FamilyTreePages of(ServerPlayer player) {
		return new FamilyTreePages(PlayerLineages.get(player.level().getServer()).mode(), PlayerLineages.isHost(player));
	}
}
