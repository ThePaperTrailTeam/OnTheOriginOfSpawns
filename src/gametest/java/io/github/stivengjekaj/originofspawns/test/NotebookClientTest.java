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
			// The player ended the first start, so the notebook opens on its normal pages.
			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				io.github.stivengjekaj.originofspawns.player.PlayerEvolution data =
						io.github.stivengjekaj.originofspawns.player.PlayerEvolution.of(player);
				data.inherited = java.util.Optional.of(io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("stone_sense"));
				data.school = java.util.Optional.of(io.github.stivengjekaj.originofspawns.player.PlayerEvolution.School.LAMARCK);
				data.save(player);
			});
			context.waitTicks(3);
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
			checkTabs(context);
			context.setScreen(() -> null);
			context.waitTicks(5);
			context.takeScreenshot("notebook_in_hand");
		}
	}

	private static int zombiePage(net.minecraft.client.Minecraft client) {
		return ((NotebookScreen) client.gui.screen()).speciesIndex(net.minecraft.resources.Identifier.withDefaultNamespace("zombie"));
	}

	/**
	 * Opens the last species tab, the iron golem, and checks that its tab is in view at the default window size and at
	 * GUI scale 3 and 4. It also checks that the mouse wheel over the tabs moves them.
	 */
	private static void checkTabs(ClientGameTestContext context) {
		net.minecraft.resources.Identifier golem = net.minecraft.resources.Identifier.withDefaultNamespace("iron_golem");
		context.runOnClient(client -> {
			NotebookScreen screen = (NotebookScreen) client.gui.screen();
			screen.show(screen.speciesIndex(golem), NotebookScreen.Section.GENES);
		});
		context.waitTicks(2);
		assertTabInView(context, golem, "the default window");
		context.takeScreenshot("notebook_tabs");
		int before = context.computeOnClient(client -> ((NotebookScreen) client.gui.screen()).visibleTabs()[0]);
		context.runOnClient(client -> {
			NotebookScreen screen = (NotebookScreen) client.gui.screen();
			screen.mouseScrolled(screen.width / 2.0, screen.height / 2.0 - 113.0, 0.0, 1.0);
		});
		int after = context.computeOnClient(client -> ((NotebookScreen) client.gui.screen()).visibleTabs()[0]);
		if (after != before - 1) {
			throw new AssertionError("The mouse wheel over the tabs moves the first tab from " + before + " to " + after);
		}
		context.runOnClient(client -> ((NotebookScreen) client.gui.screen()).pageTabs(before));
		context.getInput().resizeWindow(1920, 1080);
		for (int scale : new int[] {3, 4}) {
			context.runOnClient(client -> {
				client.options.guiScale().set(scale);
				client.resizeGui();
			});
			context.waitTicks(2);
			assertTabInView(context, golem, "GUI scale " + scale);
			context.takeScreenshot("notebook_tabs_scale" + scale);
		}
		context.runOnClient(client -> {
			client.options.guiScale().set(0);
			client.resizeGui();
		});
		context.getInput().resizeWindow(854, 480);
		context.waitTicks(2);
	}

	private static void assertTabInView(ClientGameTestContext context, net.minecraft.resources.Identifier species, String when) {
		String failure = context.computeOnClient(client -> {
			NotebookScreen screen = (NotebookScreen) client.gui.screen();
			int index = screen.speciesIndex(species);
			int[] tabs = screen.visibleTabs();
			if (index < tabs[0] || index >= tabs[1]) {
				return "At " + when + ", the tab " + index + " is out of the tabs in view " + tabs[0] + " to " + tabs[1];
			}
			// Each tab in view is inside the screen.
			for (var child : screen.children()) {
				if (child instanceof net.minecraft.client.gui.components.AbstractWidget widget
						&& (widget.getX() < 0 || widget.getRight() > screen.width || widget.getY() < 0 || widget.getBottom() > screen.height)) {
					return "At " + when + ", a button is out of the screen: " + widget.getMessage().getString();
				}
			}
			return null;
		});
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}
}
