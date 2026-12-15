package io.github.stivengjekaj.originofspawns.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.fabricmc.loader.api.FabricLoader;

/**
 * The server options in the file config/originofspawns.properties. The server reads the file at each world load.
 */
public final class ServerOptions {
	public static final String FILE = "originofspawns.properties";
	public static final String POOL_SCOPE = "pool_scope";

	/**
	 * The pools of the world: one for each species and biome category, or one for each species in the whole world.
	 */
	public enum PoolScope {
		PER_CATEGORY,
		GLOBAL;

		public String key() {
			return name().toLowerCase(Locale.ROOT);
		}

		/**
		 * Returns the scope of the key. A wrong key writes a warning to the log and gives the default.
		 */
		public static PoolScope of(String key) {
			for (PoolScope scope : values()) {
				if (scope.key().equals(key == null ? "" : key.trim())) {
					return scope;
				}
			}
			if (key != null) {
				OriginOfSpawns.LOGGER.warn("The option {} has the wrong value \"{}\". The mod uses per_category.",
						POOL_SCOPE, key);
			}
			return PER_CATEGORY;
		}
	}

	private static Path file = FabricLoader.getInstance().getConfigDir().resolve(FILE);

	private ServerOptions() {
	}

	/**
	 * Uses another file. A test uses it.
	 */
	public static void useFile(Path path) {
		file = path;
	}

	public static Path file() {
		return file;
	}

	/**
	 * Reads the pool scope from the file. A missing file gets the default values.
	 */
	public static PoolScope poolScope() {
		Properties properties = read();
		if (!properties.containsKey(POOL_SCOPE)) {
			return PoolScope.PER_CATEGORY;
		}
		return PoolScope.of(properties.getProperty(POOL_SCOPE));
	}

	/**
	 * Writes the pool scope to the file. The world uses it at its next load.
	 */
	public static void setPoolScope(PoolScope scope) {
		Properties properties = read();
		properties.setProperty(POOL_SCOPE, scope.key());
		write(properties);
	}

	/**
	 * Writes the file with its default values when it does not exist.
	 */
	public static void writeDefaults() {
		if (!Files.exists(file)) {
			Properties properties = new Properties();
			properties.setProperty(POOL_SCOPE, PoolScope.PER_CATEGORY.key());
			write(properties);
		}
	}

	private static Properties read() {
		Properties properties = new Properties();
		if (Files.exists(file)) {
			try (Reader reader = Files.newBufferedReader(file)) {
				properties.load(reader);
			} catch (IOException exception) {
				OriginOfSpawns.LOGGER.warn("Cannot read {}", file, exception);
			}
		}
		return properties;
	}

	private static void write(Properties properties) {
		try {
			Files.createDirectories(file.getParent());
			try (Writer writer = Files.newBufferedWriter(file)) {
				properties.store(writer, "On the Origin of Spawns. pool_scope: per_category or global. "
						+ "A change takes effect at the next world load.");
			}
		} catch (IOException exception) {
			OriginOfSpawns.LOGGER.warn("Cannot write {}", file, exception);
		}
	}
}
