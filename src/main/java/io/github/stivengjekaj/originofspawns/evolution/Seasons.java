package io.github.stivengjekaj.originofspawns.evolution;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * Reads the season of the overworld from a season mod that this mod knows: Serene Seasons or Fabric Seasons. The mod
 * reads it by reflection, so it has no compile dependency on a season mod. With no season mod, nothing changes.
 * <p>
 * In winter, a death in a cold or temperate category also counts for the {@code cold} pressure, with weight 0.5. In
 * summer, a death in a hot or temperate category also counts for {@code heat}. In the tropical dry season of Serene
 * Seasons, a death in a hot category also counts for {@code dry}.
 */
public final class Seasons {
	/** The mod keeps a season it read for this many ticks. */
	public static final int KEEP_TICKS = 1200;
	/** The weight of the extra count of a season. */
	public static final float WEIGHT = 0.5F;

	/**
	 * A season of the overworld.
	 *
	 * @param name "spring", "summer", "autumn", or "winter"
	 * @param dry true in the tropical dry season of Serene Seasons
	 * @param mod the name of the season mod
	 */
	public record Season(String name, boolean dry, String mod) {
		public static final net.minecraft.network.codec.StreamCodec<io.netty.buffer.ByteBuf, Season> STREAM_CODEC =
				net.minecraft.network.codec.StreamCodec.composite(
						net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8, Season::name,
						net.minecraft.network.codec.ByteBufCodecs.BOOL, Season::dry,
						net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8, Season::mod,
						Season::new);
	}

	private static Optional<Season> cached = Optional.empty();
	private static long cachedAt;
	/** False until the first read after a world load. */
	private static boolean cachedValid;
	private static boolean failed;
	/** A test sets the season. */
	private static Optional<Season> forced;

	private Seasons() {
	}

	public static void register() {
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			failed = false;
			cachedValid = false;
		});
	}

	/**
	 * Sets the season, or with empty goes back to the season mods. A test uses it.
	 */
	public static void force(Optional<Season> season) {
		forced = season;
	}

	/**
	 * Returns the season of the overworld, if a season mod is present. The value stays for 1,200 ticks.
	 */
	public static Optional<Season> of(MinecraftServer server) {
		if (forced != null && forced.isPresent()) {
			return forced;
		}
		ServerLevel overworld = server.overworld();
		long now = overworld.getGameTime();
		if (cachedValid && now >= cachedAt && now - cachedAt < KEEP_TICKS) {
			return cached;
		}
		cachedValid = true;
		cachedAt = now;
		cached = read(overworld);
		return cached;
	}

	private static Optional<Season> read(Level level) {
		if (failed) {
			return Optional.empty();
		}
		FabricLoader loader = FabricLoader.getInstance();
		try {
			// Serene Seasons wins when both mods are present.
			if (loader.isModLoaded("sereneseasons")) {
				Class<?> helper = Class.forName("sereneseasons.api.season.SeasonHelper");
				Object state = find(helper, "getSeasonState").invoke(null, level);
				String season = String.valueOf(find(state.getClass(), "getSeason").invoke(state));
				String tropical = String.valueOf(find(state.getClass(), "getTropicalSeason").invoke(state));
				return Optional.of(new Season(name(season), tropical.toUpperCase(Locale.ROOT).contains("DRY"),
						"Serene Seasons"));
			}
			if (loader.isModLoaded("seasons")) {
				Class<?> seasons = Class.forName("io.github.lucaargolo.seasons.FabricSeasons");
				String season = String.valueOf(find(seasons, "getCurrentSeason").invoke(null, level));
				return Optional.of(new Season(name(season), false, "Fabric Seasons"));
			}
		} catch (ReflectiveOperationException | RuntimeException exception) {
			failed = true;
			OriginOfSpawns.LOGGER.warn("Cannot read the season. The mod reads no season until the next world load.",
					exception);
		}
		return Optional.empty();
	}

	/**
	 * Returns the public method with the name and one parameter, or no parameter.
	 */
	private static Method find(Class<?> type, String name) throws NoSuchMethodException {
		for (Method method : type.getMethods()) {
			if (method.getName().equals(name) && method.getParameterCount() <= 1) {
				return method;
			}
		}
		throw new NoSuchMethodException(type.getName() + "." + name);
	}

	/**
	 * Returns the name of the season of a season mod: FALL becomes autumn.
	 */
	public static String name(String value) {
		String lower = value.toLowerCase(Locale.ROOT);
		return lower.equals("fall") ? "autumn" : lower;
	}

	/**
	 * Returns the pressures that the season adds to a death in the category: cold in winter, heat in summer, and dry
	 * in the tropical dry season.
	 */
	public static java.util.List<Identifier> pressures(Optional<Season> season, BiomeCategory category) {
		if (season.isEmpty()) {
			return java.util.List.of();
		}
		Season now = season.get();
		java.util.List<Identifier> pressures = new java.util.ArrayList<>();
		if (now.name().equals("winter") && (category == BiomeCategory.COLD || category == BiomeCategory.TEMPERATE)) {
			pressures.add(OriginOfSpawns.id("cold"));
		}
		if (now.name().equals("summer") && (category == BiomeCategory.HOT || category == BiomeCategory.TEMPERATE)) {
			pressures.add(OriginOfSpawns.id("heat"));
		}
		if (now.dry() && category == BiomeCategory.HOT) {
			pressures.add(OriginOfSpawns.id("dry"));
		}
		return java.util.List.copyOf(pressures);
	}

	/**
	 * Returns the pressures that the season of the world adds to a death in the category. The Nether and the End have
	 * no seasons.
	 */
	public static java.util.List<Identifier> pressures(ServerLevel level, BiomeCategory category) {
		if (level.dimension() != Level.OVERWORLD) {
			return java.util.List.of();
		}
		return pressures(of(level.getServer()), category);
	}
}
