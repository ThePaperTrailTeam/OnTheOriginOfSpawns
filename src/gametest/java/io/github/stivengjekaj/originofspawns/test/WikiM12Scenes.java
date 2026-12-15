package io.github.stivengjekaj.originofspawns.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.export.ExportHistory;
import io.github.stivengjekaj.originofspawns.export.WorldExport;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.registry.ModItems;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;

/**
 * Takes the pictures of milestone 12 for the wiki in the compatibility run: the Jade panel, the options screen of Mod
 * Menu, the sequencer in REI, the Contents page with the season and the export button, and a real export of a world
 * with 40 days of history. It runs only when the environment variable ORIGINOFSPAWNS_WIKI_M12 is set.
 */
final class WikiM12Scenes {
	private static final Path OUTPUT = projectRoot().resolve("build/wiki_scenes");
	private static final int DAYS = 40;
	/** The species of the history, and how fast their genes change. */
	private static final Map<EntityType<?>, Float> SPECIES = Map.of(EntityTypes.ZOMBIE, 0.020F, EntityTypes.SKELETON,
			0.016F, EntityTypes.CREEPER, 0.018F, EntityTypes.SPIDER, 0.012F, EntityTypes.WOLF, 0.014F,
			EntityTypes.ENDERMAN, 0.010F, EntityTypes.HUSK, 0.009F, EntityTypes.PILLAGER, 0.008F, EntityTypes.WITCH,
			0.007F, EntityTypes.PHANTOM, 0.006F);

	private WikiM12Scenes() {
	}

	static boolean wanted() {
		return System.getenv("ORIGINOFSPAWNS_WIKI_M12") != null;
	}

	private static Path projectRoot() {
		Path dir = Path.of(System.getProperty("user.dir")).toAbsolutePath();
		while (dir != null && !Files.exists(dir.resolve("gradle.properties"))) {
			dir = dir.getParent();
		}
		return dir == null ? Path.of(System.getProperty("user.dir")) : dir;
	}

	private static boolean loaded(String mod) {
		return FabricLoader.getInstance().isModLoaded(mod);
	}

	static void run(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
		if (loaded("jade")) {
			context.waitTicks(20);
			shoot(context, "compat_jade");
		}
		if (loaded("modmenu")) {
			context.runOnClient(client -> client.gui.setScreen(
					new io.github.stivengjekaj.originofspawns.client.screen.OptionsScreen(null)));
			context.waitTicks(5);
			shoot(context, "compat_options");
			context.setScreen(() -> null);
		}
		if (loaded("roughlyenoughitems")) {
			context.runOnClient(client -> me.shedaniel.rei.api.client.view.ViewSearchBuilder.builder()
					.addCategory(io.github.stivengjekaj.originofspawns.client.compat.ReiPlugin.SEQUENCER).open());
			context.waitTicks(20);
			shoot(context, "compat_rei");
			context.setScreen(() -> null);
		}
		singleplayer.getServer().runOnServer(WikiM12Scenes::history);
		context.waitTicks(5);
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			player.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.PLAYER,
					PlayerEvolution.of(player).copy());
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BEAGLE_NOTEBOOK));
			player.getItemInHand(InteractionHand.MAIN_HAND).use(player.level(), player, InteractionHand.MAIN_HAND);
		});
		context.waitForScreen(NotebookScreen.class);
		context.runOnClient(client -> ((NotebookScreen) client.gui.screen()).show(NotebookScreen.Chapter.CONTENTS));
		context.waitTicks(10);
		shoot(context, "book_contents_export");
		context.setScreen(() -> null);
		export(context, singleplayer);
	}

	/**
	 * Gives 10 species a history of 40 days: each day, the first genes of each species grow, and the others fall.
	 */
	private static void history(MinecraftServer server) {
		GenePools pools = GenePools.get(server);
		ExportHistory history = ExportHistory.get(server);
		var registry = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		Map<EntityType<?>, List<Identifier>> genes = new java.util.HashMap<>();
		SPECIES.keySet().forEach(type -> genes.put(type, Evolution.genesOf(registry, type).stream()
				.map(entry -> entry.getKey().identifier()).filter(id -> !id.getPath().startsWith("test_")).limit(6).toList()));
		for (long day = 0; day <= DAYS; day++) {
			for (var entry : SPECIES.entrySet()) {
				Identifier species = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entry.getKey());
				List<Identifier> list = genes.get(entry.getKey());
				for (int i = 0; i < list.size(); i++) {
					float start = 0.08F;
					float change = entry.getValue() * day * (i < 2 ? 1.0F : -0.15F) / (1.0F + i);
					pools.setFrequency(species, BiomeCategory.TEMPERATE, list.get(i), Math.clamp(start + change, 0.0F, 0.9F));
				}
			}
			pools.dawn(day, day);
			history.record(server, day);
		}
	}

	/**
	 * Runs the command of the export, waits for the poster, and copies the export to the output folder.
	 */
	private static void export(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
		String world = singleplayer.getServer().computeOnServer(server -> server.getWorldData().getLevelName());
		Path folder = WorldExport.folder(world);
		Path poster = folder.resolve("poster.png");
		try {
			Files.deleteIfExists(poster);
		} catch (IOException exception) {
			throw new IllegalStateException("Cannot clear the old poster", exception);
		}
		singleplayer.getServer().runOnServer(server -> {
			WorldExport.resetCooldown(server);
			server.getCommands().performPrefixedCommand(server.getPlayerList().getPlayers().getFirst().createCommandSourceStack(),
					"originofspawns export");
		});
		for (int i = 0; i < 60 && !Files.exists(poster); i++) {
			context.waitTicks(10);
		}
		context.waitTicks(40);
		shoot(context, "export_chat");
		if (!Files.exists(poster)) {
			throw new AssertionError("The export wrote no poster to " + folder);
		}
		Path target = OUTPUT.resolve("export");
		try (Stream<Path> files = Files.walk(folder)) {
			for (Path file : files.toList()) {
				Path out = target.resolve(folder.relativize(file).toString());
				if (Files.isDirectory(file)) {
					Files.createDirectories(out);
				} else {
					Files.createDirectories(out.getParent());
					Files.copy(file, out, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
				}
			}
		} catch (IOException exception) {
			throw new IllegalStateException("Cannot copy the export", exception);
		}
		OriginOfSpawns.LOGGER.info("The wiki export is in {}", target);
	}

	private static void shoot(ClientGameTestContext context, String name) {
		context.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix().withDestinationDir(OUTPUT));
	}
}
