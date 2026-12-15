package io.github.stivengjekaj.originofspawns.export;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;

import javax.imageio.ImageIO;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Writes the export of a world to {@code originofspawns-export/<world name>/} in the game folder: the page, its style,
 * its code, its data, the face icons, and the poster. The server thread takes the data, and a worker thread writes
 * the files, so the game does not stop. One export can run each 60 seconds in a world.
 */
public final class WorldExport {
	public static final String FOLDER = "originofspawns-export";
	public static final long COOLDOWN_MILLIS = 60_000L;
	/** The face icons are the notebook faces, 4 times larger. */
	public static final int FACE_SCALE = 4;
	private static final String[] PAGE_FILES = {"index.html", "style.css", "export.js"};
	private static final Map<MinecraftServer, Long> LAST = new WeakHashMap<>();

	private WorldExport() {
	}

	/**
	 * The answer to a request of an export.
	 */
	public enum Result {
		STARTED,
		BUSY
	}

	/**
	 * Returns the folder of the export of the world. A character that a file name cannot hold becomes "_".
	 */
	public static Path folder(String world) {
		return FabricLoader.getInstance().getGameDir().resolve(FOLDER).resolve(safeName(world));
	}

	public static String safeName(String world) {
		String safe = world.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_").trim();
		return safe.isEmpty() || safe.equals(".") || safe.equals("..") ? "_" : safe;
	}

	/**
	 * Starts an export, unless one started in the last 60 seconds. The reply goes to the consumer on the server thread
	 * at the end.
	 *
	 * @param reply gets the message at the end of the export
	 */
	public static Result start(MinecraftServer server, java.util.function.Consumer<Component> reply) {
		return start(server, reply, null);
	}

	/**
	 * Starts an export. When the player is the owner of a single player world and the client has the mod, the client
	 * gets the folder and shows a link to it. Each other receiver gets the path as plain text.
	 *
	 * @param player the player that asked, or null for the server console
	 */
	public static Result start(MinecraftServer server, java.util.function.Consumer<Component> reply,
			java.util.UUID player) {
		long now = System.currentTimeMillis();
		synchronized (LAST) {
			Long last = LAST.get(server);
			if (last != null && now - last < COOLDOWN_MILLIS) {
				return Result.BUSY;
			}
			LAST.put(server, now);
		}
		// The server thread takes only a snapshot. The worker builds the data and writes the files.
		ExportData.Snapshot snapshot = ExportData.snapshot(server);
		Path folder = folder(snapshot.world());
		boolean dedicated = server.isDedicatedServer();
		CompletableFuture.runAsync(() -> write(snapshot.build(), folder), net.minecraft.util.Util.ioPool())
				.whenComplete((ignored, error) -> server.execute(() -> {
					if (error != null) {
						OriginOfSpawns.LOGGER.error("The export failed", error);
						reply.accept(Component.translatable("message.originofspawns.export.failed"));
					} else {
						ServerPlayer owner = player == null ? null : server.getPlayerList().getPlayer(player);
						if (owner != null && !dedicated && server.isSingleplayerOwner(owner.nameAndId())
								&& ServerPlayNetworking.canSend(owner, ExportReadyPayload.TYPE)) {
							ServerPlayNetworking.send(owner, new ExportReadyPayload(
									folder.toAbsolutePath().normalize().toString(), label(snapshot.world())));
						} else {
							reply.accept(done(folder, snapshot.world(), dedicated));
						}
					}
				}));
		return Result.STARTED;
	}

	/**
	 * Returns true if the source may export: permission level 2, or the owner of a single player world.
	 */
	public static boolean mayExport(net.minecraft.commands.CommandSourceStack source) {
		return source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)
				|| source.getPlayer() != null && mayExport(source.getPlayer());
	}

	/**
	 * Returns true if the player may export: permission level 2, or the owner of a single player world.
	 */
	public static boolean mayExport(net.minecraft.server.level.ServerPlayer player) {
		return player.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)
				|| player.level().getServer().isSingleplayerOwner(player.nameAndId());
	}

	/**
	 * Starts an export for a command or the notebook button, and sends the messages.
	 *
	 * @return true if the export started
	 */
	public static boolean request(MinecraftServer server, java.util.function.Consumer<Component> reply,
			java.util.function.Consumer<Component> refuse) {
		return request(server, reply, refuse, null);
	}

	/**
	 * Starts an export for a player, and sends the messages.
	 *
	 * @param player the player that asked, or null for the server console
	 * @return true if the export started
	 */
	public static boolean request(MinecraftServer server, java.util.function.Consumer<Component> reply,
			java.util.function.Consumer<Component> refuse, java.util.UUID player) {
		if (start(server, reply, player) == Result.BUSY) {
			refuse.accept(Component.translatable("message.originofspawns.export.busy"));
			return false;
		}
		reply.accept(Component.translatable("message.originofspawns.export.started"));
		return true;
	}

	/**
	 * Lets the next request start at once. A test uses it.
	 */
	public static void resetCooldown(MinecraftServer server) {
		synchronized (LAST) {
			LAST.remove(server);
		}
	}

	/**
	 * Returns the text of the link to the export folder: the folder in the game folder.
	 */
	public static String label(String world) {
		return FOLDER + "/" + safeName(world) + "/";
	}

	/**
	 * Returns the message at the end of an export, with no link: the game does not let a server send a link that opens
	 * a file. The owner of a single player world gets {@link ExportReadyPayload} instead, and its client makes the
	 * link. On a dedicated server, the message shows the full path, because the folder is on the server.
	 */
	public static Component done(Path folder, String world, boolean dedicated) {
		String path = dedicated ? folder.toAbsolutePath().normalize() + "/" : label(world);
		return Component.translatable("message.originofspawns.export.ready",
				Component.literal(path).withStyle(ChatFormatting.GOLD));
	}

	/**
	 * Writes all files of the export into the folder. A new export writes over the old files.
	 */
	public static void write(ExportData data, Path folder) {
		try {
			Files.createDirectories(folder.resolve("faces"));
			for (String name : PAGE_FILES) {
				try (InputStream stream = WorldExport.class.getResourceAsStream("/export/" + name)) {
					if (stream == null) {
						throw new IOException("The mod jar has no /export/" + name);
					}
					Files.write(folder.resolve(name), stream.readAllBytes());
				}
			}
			Files.writeString(folder.resolve("data.js"), "window.ORIGIN_EXPORT = " + data.json() + ";\n",
					StandardCharsets.UTF_8);
			for (ExportData.SpeciesEntry species : data.species()) {
				BufferedImage face = Poster.face(species);
				if (face != null) {
					ImageIO.write(scale(face, FACE_SCALE), "png", folder.resolve("faces")
							.resolve(ExportData.faceFile(species.id())).toFile());
				}
			}
			long firstDay = data.json().get("firstDay").getAsLong();
			ImageIO.write(Poster.draw(data.world(), firstDay, data.today(), data.species()), "png",
					folder.resolve("poster.png").toFile());
		} catch (IOException exception) {
			throw new java.io.UncheckedIOException(exception);
		}
	}

	/**
	 * Scales an image by a whole number, with no smoothing.
	 */
	public static BufferedImage scale(BufferedImage image, int scale) {
		BufferedImage scaled = new BufferedImage(image.getWidth() * scale, image.getHeight() * scale,
				BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = scaled.createGraphics();
		graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		graphics.drawImage(image, 0, 0, scaled.getWidth(), scaled.getHeight(), null);
		graphics.dispose();
		return scaled;
	}
}
