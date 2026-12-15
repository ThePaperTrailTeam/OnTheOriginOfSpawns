package io.github.stivengjekaj.originofspawns.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.client.screen.FirstStartScreen;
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
 * Starts a dedicated server with the mod, joins it with a client, and opens the notebook. A new player sees the first
 * start of the notebook. The item on the server gets its owner and the copy of the pages.
 *
 * <p>A dedicated server starts only after a human accepts the Minecraft EULA. The test does not accept it. It reads the
 * acceptance from build/run/serverStart/eula.txt, the file of tools/check_server_start.sh, because each run of the
 * client tests removes its own run directory. With the line eula=true there, the test copies the file to its run
 * directory. With no such line, the test does nothing.
 */
public class DedicatedServerClientTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (!eulaAccepted()) {
			OriginOfSpawns.LOGGER.warn("The dedicated server test does not run: write eula=true in {}",
					ACCEPTED.toAbsolutePath().normalize());
			return;
		}
		try {
			Files.copy(ACCEPTED, Path.of("eula.txt"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException exception) {
			throw new IllegalStateException("Cannot copy the accepted EULA", exception);
		}
		// Not the default port: on the default port, the client first asks the DNS for a redirect, which a machine
		// with no network access cannot answer.
		java.util.Properties properties = new java.util.Properties();
		properties.setProperty("server-port", "25575");
		try (TestDedicatedServerContext server = context.worldBuilder().createServer(properties);
				TestDedicatedServerConnection connection = server.connect()) {
			// The server ignores the actions of a player until its client has loaded the world.
			connection.waitForChunksRender();
			server.runOnServer(s -> {
				var player = s.getPlayerList().getPlayers().getFirst();
				player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BEAGLE_NOTEBOOK));
			});
			// The client uses the item only after the server sent it to the hand of the client.
			context.waitFor(client -> client.player != null
					&& client.player.getItemInHand(InteractionHand.MAIN_HAND).is(ModItems.BEAGLE_NOTEBOOK));
			context.runOnClient(client -> client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND));
			// A new player sees the first start of the notebook. A player that finished it sees the notebook.
			context.waitFor(client -> client.gui.screen() instanceof NotebookScreen
					|| client.gui.screen() instanceof FirstStartScreen);
			context.takeScreenshot("dedicated_server_notebook");
			NotebookClientTest.noCuts(context, "dedicated_server_notebook");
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

	/** The run directory of the client tests is build/run/clientGameTest. */
	private static final Path ACCEPTED = Path.of("../serverStart/eula.txt");

	private static boolean eulaAccepted() {
		try {
			return Files.readAllLines(ACCEPTED).stream().anyMatch(line -> line.trim().equals("eula=true"));
		} catch (IOException exception) {
			return false;
		}
	}
}
