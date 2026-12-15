package io.github.stivengjekaj.originofspawns.client;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import com.mojang.blaze3d.platform.InputConstants;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.MobInfo;
import io.github.stivengjekaj.originofspawns.evolution.MobInfoMode;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Keeps the mode of the mob info panel in the file config/originofspawns-client.properties. A key changes the mode.
 */
public final class MobInfoOptions {
	private static final String FILE = "originofspawns-client.properties";
	private static final String KEY = "mob_info";
	private static MobInfoMode mode;
	private static Path file = FabricLoader.getInstance().getConfigDir().resolve(FILE);

	private MobInfoOptions() {
	}

	/**
	 * Registers the key that changes the mode, and reads the file.
	 */
	public static void register() {
		KeyMapping key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.originofspawns.mob_info",
				InputConstants.Type.KEYBOARD, defaultKey(),
				KeyMapping.Category.register(OriginOfSpawns.id("originofspawns"))));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (key.consumeClick()) {
				MobInfoMode next = mode().next();
				set(next);
				if (client.player != null) {
					client.player.sendOverlayMessage(Component.translatable(next.translationKey()));
				}
			}
		});
	}

	/**
	 * Returns the default key of the mode: I, or J when Iris is present, because Iris opens its shader pack screen with
	 * I. A player can change the key in the vanilla controls screen.
	 */
	public static int defaultKey() {
		return FabricLoader.getInstance().isModLoaded("iris") ? InputConstants.KEY_J : InputConstants.KEY_I;
	}

	/**
	 * Returns the mode of now. The first call reads the file.
	 */
	public static MobInfoMode mode() {
		if (mode == null) {
			mode = read(file);
		}
		return mode;
	}

	/**
	 * Sets the mode and writes it to the file.
	 */
	public static void set(MobInfoMode value) {
		mode = value;
		write(file, value);
	}

	/**
	 * Uses another file. A test uses it.
	 */
	public static void useFile(Path path) {
		file = path;
		mode = null;
	}

	/**
	 * Reads the mode from a file. A missing or bad file gives ALWAYS.
	 */
	public static MobInfoMode read(Path path) {
		if (!Files.isRegularFile(path)) {
			return MobInfoMode.ALWAYS;
		}
		Properties properties = new Properties();
		try (Reader reader = Files.newBufferedReader(path)) {
			properties.load(reader);
		} catch (IOException | IllegalArgumentException e) {
			OriginOfSpawns.LOGGER.warn("Cannot read {}", path, e);
			return MobInfoMode.ALWAYS;
		}
		return MobInfoMode.byId(properties.getProperty(KEY));
	}

	/**
	 * Writes the mode to a file.
	 */
	public static void write(Path path, MobInfoMode value) {
		Properties properties = new Properties();
		properties.setProperty(KEY, value.id());
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path)) {
				properties.store(writer, "On the Origin of Spawns: always, notebook, or off");
			}
		} catch (IOException e) {
			OriginOfSpawns.LOGGER.warn("Cannot write {}", path, e);
		}
	}

	/**
	 * Tells if the panel shows for this player now.
	 */
	public static boolean visible(Minecraft minecraft) {
		return minecraft.player != null && mode().visible(MobInfo.holdsNotebook(minecraft.player));
	}
}
