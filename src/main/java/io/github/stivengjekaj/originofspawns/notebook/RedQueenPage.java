package io.github.stivengjekaj.originofspawns.notebook;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.RedQueen;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.MinecraftServer;

/**
 * The Red Queen tab of the World chapter: the meter, its state, the history of the last 30 days, and the inputs of the
 * last 3 full days.
 *
 * @param states the state after each value of the history; an old world can have fewer states than values
 * @param perks the mean count of filled perk slots of the active players
 * @param deaths the player deaths of each active player each day
 * @param mainDamage the id of the pressure with the most player kills, or an empty text
 */
public record RedQueenPage(float meter, RedQueen.State state, List<Float> history, List<RedQueen.State> states,
		float kills, float perks, float genes, float deaths, String mainDamage, long today) {
	/** The tab opens on this day of the world. */
	public static final long OPEN_DAY = 3L;

	public static final RedQueenPage EMPTY = new RedQueenPage(0.0F, RedQueen.State.EVEN, List.of(), List.of(), 0.0F,
			0.0F, 0.0F, 0.0F, "", 0L);

	public static final Codec<RedQueenPage> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.FLOAT.fieldOf("meter").forGetter(RedQueenPage::meter),
			RedQueen.State.CODEC.fieldOf("state").forGetter(RedQueenPage::state),
			Codec.FLOAT.listOf().fieldOf("history").forGetter(RedQueenPage::history),
			RedQueen.State.CODEC.listOf().fieldOf("states").forGetter(RedQueenPage::states),
			Codec.FLOAT.fieldOf("kills").forGetter(RedQueenPage::kills),
			Codec.FLOAT.fieldOf("perks").forGetter(RedQueenPage::perks),
			Codec.FLOAT.fieldOf("genes").forGetter(RedQueenPage::genes),
			Codec.FLOAT.fieldOf("deaths").forGetter(RedQueenPage::deaths),
			Codec.STRING.fieldOf("main_damage").forGetter(RedQueenPage::mainDamage),
			Codec.LONG.fieldOf("today").forGetter(RedQueenPage::today)
	).apply(instance, RedQueenPage::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, RedQueenPage> STREAM_CODEC =
			ByteBufCodecs.fromCodecWithRegistries(CODEC);

	/**
	 * Returns true when the tab shows: from day 3 of the world, or when the meter has a value.
	 */
	public boolean open() {
		return today >= OPEN_DAY || !history.isEmpty();
	}

	/**
	 * Returns the meter as text with its sign: "+24", "-61", "0".
	 */
	public static String signed(float value) {
		int round = Math.round(value);
		return round > 0 ? "+" + round : String.valueOf(round);
	}

	/**
	 * Returns the band of the value: "players", "players_little", "even", "mobs_little", or "mobs".
	 */
	public static String band(float value) {
		int round = Math.round(value);
		if (round >= 60) {
			return "players";
		}
		if (round >= 20) {
			return "players_little";
		}
		if (round > -20) {
			return "even";
		}
		return round > -60 ? "mobs_little" : "mobs";
	}

	/**
	 * Makes the page from the meter of the world. The inputs are those of the last 3 full days.
	 */
	public static RedQueenPage of(MinecraftServer server) {
		RedQueen queen = RedQueen.get(server);
		long today = Evolution.today(server);
		RedQueen.Inputs inputs = queen.inputs(server, today - 1);
		// D = d / (d + 3a), so the deaths of each player each day are d / 3a = D / (1 - D).
		float deaths = inputs.deaths() < 1.0F ? inputs.deaths() / (1.0F - inputs.deaths()) : 0.0F;
		return new RedQueenPage(queen.meter(), queen.state(), queen.history(), queen.stateHistory(), inputs.kills(),
				inputs.perks() * RedQueen.PERK_DIVISOR, inputs.genes(), deaths, inputs.mainPressure(), today);
	}
}
