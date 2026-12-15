package io.github.stivengjekaj.originofspawns.notebook;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerLineages;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/**
 * Lineage mode for the notebook: the mode of the world, if the player is the host that picks it, and the Family Tree
 * tab with the lineages of the player.
 *
 * @param name the name of the player
 * @param perksNow the perks of the living generation
 * @param inheritedNow the inherited gene of the living generation
 * @param tierNow the tier of that gene
 * @param today the day of the world
 */
public record FamilyTreePages(PlayerLineages.Mode mode, boolean host, List<PlayerLineages.Line> lines, String name,
		List<Identifier> perksNow, Optional<Identifier> inheritedNow, int tierNow, long today) {
	public static final FamilyTreePages EMPTY = new FamilyTreePages(PlayerLineages.Mode.UNSET, false, List.of(), "",
			List.of(), Optional.empty(), 1, 0L);

	public static final Codec<FamilyTreePages> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			PlayerLineages.Mode.CODEC.fieldOf("mode").forGetter(FamilyTreePages::mode),
			Codec.BOOL.fieldOf("host").forGetter(FamilyTreePages::host),
			PlayerLineages.Line.CODEC.listOf().fieldOf("lines").forGetter(FamilyTreePages::lines),
			Codec.STRING.fieldOf("name").forGetter(FamilyTreePages::name),
			Identifier.CODEC.listOf().fieldOf("perks_now").forGetter(FamilyTreePages::perksNow),
			Identifier.CODEC.optionalFieldOf("inherited_now").forGetter(FamilyTreePages::inheritedNow),
			Codec.INT.fieldOf("tier_now").forGetter(FamilyTreePages::tierNow),
			Codec.LONG.fieldOf("today").forGetter(FamilyTreePages::today)
	).apply(instance, FamilyTreePages::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, FamilyTreePages> STREAM_CODEC =
			ByteBufCodecs.fromCodecWithRegistries(CODEC);

	/**
	 * Returns true when the first start shows the page of lineage mode: the host did not pick the mode yet.
	 */
	public boolean asksMode() {
		return host && mode == PlayerLineages.Mode.UNSET;
	}

	/**
	 * Returns true when the Family Tree tab is in the book: the world has lineage mode on.
	 */
	public boolean shows() {
		return mode == PlayerLineages.Mode.ON && !lines.isEmpty();
	}

	public static FamilyTreePages of(ServerPlayer player) {
		var server = player.level().getServer();
		PlayerLineages lineages = PlayerLineages.get(server);
		long today = Evolution.today(server);
		List<PlayerLineages.Line> lines = List.of();
		if (lineages.mode() == PlayerLineages.Mode.ON) {
			// A player in a world with lineage mode has generation I from the first notebook.
			lineages.current(player.getUUID(), today);
			lines = lineages.linesOf(player.getUUID());
		}
		PlayerEvolution data = PlayerEvolution.of(player);
		return new FamilyTreePages(lineages.mode(), PlayerLineages.isHost(player), lines, player.getGameProfile().name(),
				data.perks(), data.inherited, data.inheritedTier, today);
	}
}
