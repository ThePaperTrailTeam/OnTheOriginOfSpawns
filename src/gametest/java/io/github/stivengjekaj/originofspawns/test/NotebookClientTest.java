package io.github.stivengjekaj.originofspawns.test;

import java.util.Set;

import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * Uses the Beagle Notebook in the game, and checks that its screen opens.
 */
public class NotebookClientTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getServer().runCommand("originofspawns pool set minecraft:zombie hot originofspawns:cinder 0.42");
			singleplayer.getServer().runOnServer(server -> {
				// The zombies are extinct in the hot biomes, and they match the spiders there.
				io.github.stivengjekaj.originofspawns.evolution.Extinctions.get(server).makeExtinct(
						new io.github.stivengjekaj.originofspawns.evolution.Extinctions.Key(
								net.minecraft.resources.Identifier.withDefaultNamespace("zombie"),
								io.github.stivengjekaj.originofspawns.evolution.BiomeCategory.HOT), Long.MAX_VALUE);
				io.github.stivengjekaj.originofspawns.evolution.Convergences.get(server).update(java.util.List.of(
						new io.github.stivengjekaj.originofspawns.evolution.Convergences.Match(
								io.github.stivengjekaj.originofspawns.evolution.BiomeCategory.HOT,
								io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("fire"),
								net.minecraft.resources.Identifier.withDefaultNamespace("spider"),
								io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("bound"),
								net.minecraft.resources.Identifier.withDefaultNamespace("zombie"),
								io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("cinder"))));
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				player.setAttached(ModAttachments.DISCOVERED, new DiscoveredFamilies(Set.of(
						"family.originofspawns.zombie.predator", "family.originofspawns.zombie.stalker.predator",
						"family.originofspawns.zombie.horde.and.tank", "family.originofspawns.neutral",
						io.github.stivengjekaj.originofspawns.notebook.FamilyCatalog.of(server.registryAccess(),
								net.minecraft.world.entity.EntityTypes.SPIDER).getFirst().key()),
						Set.of("family.originofspawns.zombie.tank", "family.originofspawns.zombie.blight.horde")));
				player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BEAGLE_NOTEBOOK));
				player.getItemInHand(InteractionHand.MAIN_HAND).use(player.level(), player, InteractionHand.MAIN_HAND);
			});
			context.waitForScreen(NotebookScreen.class);
			int zombie = context.computeOnClient(client -> zombiePage(client));
			context.runOnClient(client -> ((NotebookScreen) client.gui.screen()).show(zombie, NotebookScreen.Section.GENES));
			context.waitTicks(2);
			context.takeScreenshot("notebook");
			context.runOnClient(client -> ((NotebookScreen) client.gui.screen()).scrollTo(100));
			context.waitTicks(2);
			context.takeScreenshot("notebook_scrolled");
			context.runOnClient(client -> ((NotebookScreen) client.gui.screen()).show(zombie, NotebookScreen.Section.FAMILIES));
			context.waitTicks(2);
			context.takeScreenshot("notebook_families");
			int matches = context.computeOnClient(client -> ((NotebookScreen) client.gui.screen()).convergences().size());
			if (matches != 1) {
				throw new AssertionError("The Convergence page has " + matches + " matches, not 1");
			}
			context.runOnClient(client -> {
				NotebookScreen screen = (NotebookScreen) client.gui.screen();
				screen.show(screen.convergenceIndex(), NotebookScreen.Section.GENES);
			});
			context.waitTicks(2);
			context.takeScreenshot("notebook_convergence");
			context.setScreen(() -> null);
			context.waitTicks(5);
			context.takeScreenshot("notebook_in_hand");
		}
	}

	private static int zombiePage(net.minecraft.client.Minecraft client) {
		return ((NotebookScreen) client.gui.screen()).speciesIndex(net.minecraft.resources.Identifier.withDefaultNamespace("zombie"));
	}
}
