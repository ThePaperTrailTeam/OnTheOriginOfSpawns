package io.github.stivengjekaj.originofspawns.player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * Lineage mode of the world, and the lineages of its players. The host picks the mode one time on the fifth first
 * start page, and it does not change later. Each player has their own lineages, and each lineage has its generations.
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

	/**
	 * One generation of a lineage.
	 *
	 * @param died the day of the death, or -1 while the generation lives
	 * @param inherited the inherited gene of the generation
	 * @param tier the tier of the inherited gene at the death
	 * @param perks the perks at the death
	 * @param mutations the perks that came to this generation from a mutation
	 * @param passed the perks that the next generation got, after a mutation
	 * @param death the vanilla death message
	 * @param killer the species of the mob that killed the generation
	 * @param killerFamily the lang key of the family of that mob
	 */
	public record Generation(int number, long born, long died, Optional<Identifier> inherited, int tier,
			List<Identifier> perks, List<Identifier> mutations, List<Identifier> passed, Optional<String> death,
			Optional<Identifier> killer, Optional<String> killerFamily) {
		public static final Codec<Generation> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.INT.fieldOf("number").forGetter(Generation::number),
				Codec.LONG.fieldOf("born").forGetter(Generation::born),
				Codec.LONG.optionalFieldOf("died", -1L).forGetter(Generation::died),
				Identifier.CODEC.optionalFieldOf("inherited").forGetter(Generation::inherited),
				Codec.INT.optionalFieldOf("tier", 1).forGetter(Generation::tier),
				Identifier.CODEC.listOf().optionalFieldOf("perks", List.of()).forGetter(Generation::perks),
				Identifier.CODEC.listOf().optionalFieldOf("mutations", List.of()).forGetter(Generation::mutations),
				Identifier.CODEC.listOf().optionalFieldOf("passed", List.of()).forGetter(Generation::passed),
				Codec.STRING.optionalFieldOf("death").forGetter(Generation::death),
				Identifier.CODEC.optionalFieldOf("killer").forGetter(Generation::killer),
				Codec.STRING.optionalFieldOf("killer_family").forGetter(Generation::killerFamily)
		).apply(instance, Generation::new));

		/**
		 * Returns a new living generation.
		 */
		public static Generation born(int number, long day, List<Identifier> mutations) {
			return new Generation(number, day, -1L, Optional.empty(), 1, List.of(), List.copyOf(mutations), List.of(),
					Optional.empty(), Optional.empty(), Optional.empty());
		}

		public boolean living() {
			return died < 0L;
		}
	}

	/**
	 * One lineage of a player: its number in the world, its generations, the oldest first, and if it ended.
	 */
	public record Line(int number, List<Generation> generations, boolean ended) {
		public static final Codec<Line> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.INT.fieldOf("number").forGetter(Line::number),
				Generation.CODEC.listOf().fieldOf("generations").forGetter(Line::generations),
				Codec.BOOL.optionalFieldOf("ended", false).forGetter(Line::ended)
		).apply(instance, Line::new));
	}

	public static final Codec<PlayerLineages> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Mode.CODEC.optionalFieldOf("mode", Mode.UNSET).forGetter(data -> data.mode),
			Codec.unboundedMap(UUIDUtil.STRING_CODEC, Line.CODEC.listOf()).optionalFieldOf("lines", Map.of())
					.forGetter(data -> data.lines)
	).apply(instance, PlayerLineages::new));

	public static final SavedDataType<PlayerLineages> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("player_lineages"), PlayerLineages::new, CODEC, null);

	private Mode mode = Mode.UNSET;
	private final Map<UUID, List<Line>> lines = new HashMap<>();

	public PlayerLineages() {
	}

	private PlayerLineages(Mode mode, Map<UUID, List<Line>> lines) {
		this.mode = mode;
		this.lines.putAll(lines);
	}

	/**
	 * Returns the lineages of the player, the oldest first.
	 */
	public List<Line> linesOf(UUID player) {
		return lines.getOrDefault(player, List.of());
	}

	/**
	 * Returns the lineage of the player now. A player with no lineage starts lineage 1 with generation I.
	 */
	public Line current(UUID player, long today) {
		List<Line> own = lines.get(player);
		if (own == null || own.isEmpty()) {
			Line first = new Line(1, List.of(Generation.born(1, today, List.of())), false);
			lines.put(player, List.of(first));
			setDirty();
			return first;
		}
		return own.getLast();
	}

	/**
	 * Puts a new form of the last lineage of the player. A test uses it.
	 */
	public void replaceLast(UUID player, Line line) {
		List<Line> own = new ArrayList<>(lines.getOrDefault(player, List.of()));
		if (own.isEmpty()) {
			own.add(line);
		} else {
			own.set(own.size() - 1, line);
		}
		lines.put(player, List.copyOf(own));
		setDirty();
	}

	/**
	 * Adds a new lineage of the player.
	 */
	void addLine(UUID player, Line line) {
		List<Line> own = new ArrayList<>(lines.getOrDefault(player, List.of()));
		own.add(line);
		lines.put(player, List.copyOf(own));
		setDirty();
	}

	/**
	 * Returns true when the player goes on after a death: the world has lineage mode, and the lineage of the player did
	 * not end.
	 */
	public boolean continues(UUID player) {
		return mode == Mode.ON && !linesOf(player).isEmpty() && !linesOf(player).getLast().ended();
	}

	public static PlayerLineages get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public Mode mode() {
		return mode;
	}

	/**
	 * Sets the mode with no check. A test uses it, and sets the mode back before its end.
	 */
	public void setMode(Mode next) {
		mode = next;
		setDirty();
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
