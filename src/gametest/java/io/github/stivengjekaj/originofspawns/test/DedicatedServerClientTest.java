package io.github.stivengjekaj.originofspawns.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * Starts a dedicated server with the mod, joins it with a client, and opens the notebook. When the client closes the
 * notebook, the item on the server gets its owner and the copy of the pages.
 *
 * <p>A dedicated server starts only after a human accepts the Minecraft EULA. The test does not accept it. To run the
 * test, write the line eula=true in build/run/clientGameTest/eula.txt. With no such line, the test does nothing.
 */
public class DedicatedServerClientTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (!eulaAccepted()) {
			OriginOfSpawns.LOGGER.warn("The dedicated server test does not run: write eula=true in {}", EULA.toAbsolutePath());
			return;
		}
		try (TestDedicatedServerContext server = context.worldBuilder().createServer();
				TestDedicatedServerConnection connection = server.connect()) {
			connection.waitForChunksDownload();
			server.runOnServer(s -> {
				var player = s.getPlayerList().getPlayers().getFirst();
				player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BEAGLE_NOTEBOOK));
			});
			context.waitTicks(5);
			context.runOnClient(client -> client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND));
			context.waitForScreen(NotebookScreen.class);
			context.takeScreenshot("dedicated_server_notebook");
			context.setScreen(() -> null);
			connection.waitForServerboundPackets();
			context.waitTicks(5);
			String owner = server.computeOnServer(s -> {
				ItemStack stack = s.getPlayerList().getPlayers().getFirst().getItemInHand(InteractionHand.MAIN_HAND);
				var found = stack.get(ModComponents.NOTEBOOK_OWNER);
				return found == null || stack.get(ModComponents.NOTEBOOK_PAGES) == null ? null : found.name();
			});
			String name = context.computeOnClient(client -> client.player.getName().getString());
			if (!name.equals(owner)) {
				throw new AssertionError("The notebook on the server has the owner " + owner + ", not " + name);
			}
		}
	}

	private static final Path EULA = Path.of("eula.txt");

	private static boolean eulaAccepted() {
		try {
			return Files.readAllLines(EULA).stream().anyMatch(line -> line.trim().equals("eula=true"));
		} catch (IOException exception) {
			return false;
		}
	}
}
