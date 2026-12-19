package io.github.stivengjekaj.originofspawns.test;

import java.util.Optional;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.client.screen.FirstStartScreen;
import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.client.screen.PlayerPage;
import io.github.stivengjekaj.originofspawns.player.PlayerActionPayload;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerKnowledge;
import io.github.stivengjekaj.originofspawns.player.PlayerPerks;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * Opens the notebook of a new player: the four pages of the first start, then the Player tab. It takes a screenshot
 * of each page at the default window size.
 */
public class PlayerNotebookClientTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		// The cuts of the tests before this one do not count.
		context.runOnClient(client -> io.github.stivengjekaj.originofspawns.client.screen.book.BookArt.takeCuts());
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			// The player knows one family and enough genes for 0.6%, so the knowledge opens 3 perk slots: slot 2 from the
			// start, slot 3 with the first family, and slot 4 at 0.4%.
			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				var families = PlayerKnowledge.familyEntries(server);
				player.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.DISCOVERED,
						new io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies(
								java.util.Set.of(families.getFirst().names().iterator().next()), java.util.Set.of()));
				var genes = PlayerKnowledge.geneEntries(server).stream().sorted().toList();
				int total = families.size() + genes.size();
				int needed = (int) Math.ceil(total * 0.006) - 1;
				PlayerEvolution data = PlayerEvolution.of(player);
				data.knownGenes.addAll(genes.subList(0, needed));
				data.save(player);
				PlayerKnowledge.update(player);
				if (PlayerEvolution.of(player).openSlots != 3) {
					throw new AssertionError("0.6% and one family open 3 perk slots, not " + PlayerEvolution.of(player).openSlots);
				}
			});
			context.waitTicks(3);
			// A player before the first start reads the notebook of another player.
			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				ItemStack stack = new ItemStack(ModItems.BEAGLE_NOTEBOOK);
				stack.set(io.github.stivengjekaj.originofspawns.registry.ModComponents.NOTEBOOK_OWNER,
						new io.github.stivengjekaj.originofspawns.notebook.NotebookCopy.Owner(java.util.UUID.randomUUID(), "EmmaWedgwood1808"));
				player.setItemInHand(InteractionHand.MAIN_HAND, stack);
				stack.use(player.level(), player, InteractionHand.MAIN_HAND);
			});
			context.waitForScreen(NotebookScreen.class);
			context.waitTicks(2);
			shot(context, "notebook_copy_before_first_start");
			String owner = context.computeOnClient(client -> NotebookScreen.readOnly() == null ? null
					: NotebookScreen.readOnly().owner());
			if (!"EmmaWedgwood1808".equals(owner)) {
				throw new AssertionError("The notebook of Emma opens with the owner " + owner);
			}
			context.setScreen(() -> null);
			useNotebook(singleplayer);
			context.waitForScreen(FirstStartScreen.class);
			context.waitTicks(2);
			shot(context, "first_start_1", "screen.originofspawns.first_start.summary");
			showPage(context, 1);
			shot(context, "first_start_2", "screen.originofspawns.first_start.inheritance.title");
			String slots = context.computeOnClient(client -> DrawnText.missing("Slots 2 to 8 hold perks").isEmpty() ? null
					: "the inheritance page does not say what fills slots 2 to 8");
			if (slots != null) {
				throw new AssertionError(slots);
			}
			context.runOnClient(client -> {
				FirstStartScreen screen = (FirstStartScreen) client.gui.screen();
				screen.show(2);
				screen.choose(OriginOfSpawns.id("masons_reach"));
			});
			context.waitTicks(2);
			shot(context, "first_start_3");
			context.runOnClient(client -> ClientPlayNetworking.send(new PlayerActionPayload(
					PlayerActionPayload.Action.INHERITED, 0, "originofspawns:masons_reach")));
			context.waitFor(client -> client.gui.screen() instanceof FirstStartScreen screen && screen.page() == 3);
			context.waitTicks(2);
			shot(context, "first_start_4", "screen.originofspawns.first_start.first_slot");
			// Escape closes the notebook, and the school page comes back the next time.
			context.setScreen(() -> null);
			context.waitTicks(2);
			useNotebook(singleplayer);
			context.waitFor(client -> client.gui.screen() instanceof FirstStartScreen screen && screen.page() == 3);
			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				PlayerEvolution data = PlayerEvolution.of(player);
				data.inheritedUse = 420.0;
				data.save(player);
			});
			context.runOnClient(client -> ClientPlayNetworking.send(new PlayerActionPayload(
					PlayerActionPayload.Action.SCHOOL, 0, "lamarck")));
			// The host of a new world picks lineage mode on the fifth page.
			context.waitFor(client -> client.gui.screen() instanceof FirstStartScreen screen && screen.page() == 4);
			context.waitTicks(2);
			shot(context, "first_start_5", "screen.originofspawns.first_start.lineage.first_world");
			// "Off" stands left of "On", so a player reads it first.
			String order = context.computeOnClient(client -> {
				int off = Integer.MAX_VALUE;
				int on = Integer.MAX_VALUE;
				for (var child : client.gui.screen().children()) {
					if (child instanceof net.minecraft.client.gui.components.Button button) {
						if (button.getMessage().getString().equals("Off")) {
							off = button.getX();
						} else if (button.getMessage().getString().equals("On")) {
							on = button.getX();
						}
					}
				}
				return off < on ? null : "Off must come before On: " + off + ", " + on;
			});
			if (order != null) {
				throw new AssertionError(order);
			}
			context.runOnClient(client -> ((FirstStartScreen) client.gui.screen()).pickMode(false));
			context.waitForScreen(NotebookScreen.class);
			context.runOnClient(client -> DrawnText.clear());
			context.waitTicks(5);
			// The notebook opens on the empty perk slot, with a note.
			String firstPerk = context.computeOnClient(client -> {
				if (((NotebookScreen) client.gui.screen()).chapter() != NotebookScreen.Chapter.PLAYER
						|| PlayerPage.selectedSlot() < 0) {
					return "the notebook does not open on the empty perk slot after the first start";
				}
				return DrawnText.missing(net.minecraft.network.chat.Component.translatable(
						"screen.originofspawns.notebook.player.first_perk").getString()).isEmpty() ? null
						: "the note \"Pick your first perk.\" does not show";
			});
			if (firstPerk != null) {
				throw new AssertionError(firstPerk);
			}
			String mode = singleplayer.getServer().computeOnServer(server ->
					io.github.stivengjekaj.originofspawns.player.PlayerLineages.get(server).mode().getSerializedName());
			if (!mode.equals("off")) {
				throw new AssertionError("the host picked lineage mode off, but the world has " + mode);
			}
			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				PlayerPerks.put(player, 0, OriginOfSpawns.id("thick_hide"));
				PlayerPerks.put(player, 1, OriginOfSpawns.id("gills"));
				PlayerEvolution data = PlayerEvolution.of(player);
				data.slots.set(0, new PlayerEvolution.Slot(Optional.of(OriginOfSpawns.id("thick_hide")), 72_000L));
				// 150 points of fight make Warriors the second family at the next second.
				data.activity.put(OriginOfSpawns.id("warriors"), 150.0);
				data.epigenetics = new PlayerEvolution.Epigenetics(java.util.Collections.nCopies(200, "temperate"),
						java.util.Map.of(), Optional.of("temperate"), 0L);
				data.save(player);
			});
			context.waitTicks(30);
			shot(context, "player_tab");
			context.runOnClient(client -> ((NotebookScreen) client.gui.screen()).playerPage().show(PlayerPage.Section.PERKS));
			context.waitTicks(2);
			shot(context, "player_perks");
			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				PlayerEvolution data = PlayerEvolution.of(player);
				data.school = Optional.of(PlayerEvolution.School.DARWIN);
				// The offer is random. A fixed offer keeps the screenshot the same each time.
				data.offers.put(PlayerPerks.offerKey(2), java.util.List.of(OriginOfSpawns.id("claws"),
						OriginOfSpawns.id("night_eyes"), OriginOfSpawns.id("symbiosis")));
				data.save(player);
			});
			context.runOnClient(client -> ((NotebookScreen) client.gui.screen()).playerPage().show(PlayerPage.Section.SLOTS));
			context.waitTicks(5);
			shot(context, "player_darwin");
			// The longest perk name, at a strength under 100%, goes on 2 lines left of the percent and the remove button.
			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				PlayerEvolution data = PlayerEvolution.of(player);
				data.school = Optional.of(PlayerEvolution.School.LAMARCK);
				data.slots.set(2, new PlayerEvolution.Slot(Optional.of(OriginOfSpawns.id("survival_of_the_fittest")), 0L));
				data.save(player);
			});
			context.runOnClient(client -> ((NotebookScreen) client.gui.screen()).playerPage().show(PlayerPage.Section.SLOTS));
			context.waitTicks(5);
			shot(context, "player_long_name");
			String overlap = context.computeOnClient(client -> {
				NotebookScreen screen = (NotebookScreen) client.gui.screen();
				var font = client.font;
				int nameX = screen.rightX() + 14 + 20;
				int right = screen.rightX() + screen.pageWidth();
				var percent = net.minecraft.network.chat.Component.literal("99%");
				var perks = client.level.registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.PERK);
				io.github.stivengjekaj.originofspawns.client.screen.book.BookArt.takeCuts();
				// The perks of the test data pack have no English names, so only the perks of the mod count.
				for (var id : perks.keySet().stream().filter(id -> id.getNamespace().equals(OriginOfSpawns.MOD_ID)).toList()) {
					var name = net.minecraft.network.chat.Component.translatable(
							io.github.stivengjekaj.originofspawns.player.PlayerNames.perkKey(id));
					var lines = PlayerPage.nameLines(font, name, nameX, right, percent);
					int widest = lines.stream().mapToInt(font::width).max().orElse(0);
					if (lines.size() > 2 || nameX + widest >= PlayerPage.percentX(font, right, percent)) {
						return "The name " + name.getString() + " runs into the percent";
					}
				}
				var cuts = io.github.stivengjekaj.originofspawns.client.screen.book.BookArt.takeCuts();
				return cuts.isEmpty() ? null : "These perk names are cut: " + cuts;
			});
			if (overlap != null) {
				throw new AssertionError(overlap);
			}
			// Each perk of the mod tells its gain and its cost in words.
			String words = context.computeOnClient(client -> {
				var perks = client.level.registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.PERK);
				var language = net.minecraft.locale.Language.getInstance();
				for (var id : perks.keySet().stream().filter(id -> id.getNamespace().equals(OriginOfSpawns.MOD_ID)).toList()) {
					String key = io.github.stivengjekaj.originofspawns.player.PlayerNames.perkKey(id);
					String text = PlayerPage.perkText(id, true).getString();
					for (String part : java.util.List.of(".gain", ".cost")) {
						if (!language.has(key + part) || language.getOrDefault(key + part).isBlank()
								|| !text.contains(language.getOrDefault(key + part))) {
							return "The perk " + id + " does not tell its " + part.substring(1) + " in words: " + text;
						}
					}
				}
				return null;
			});
			if (words != null) {
				throw new AssertionError(words);
			}
			// With Natural Philosopher, the notebook shows each frequency with one decimal.
			String whole = context.computeOnClient(client ->
					io.github.stivengjekaj.originofspawns.client.screen.book.SpeciesPages.percent(0.1234F));
			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				PlayerEvolution data = PlayerEvolution.of(player);
				data.slots.set(2, new PlayerEvolution.Slot(Optional.of(PlayerPerks.NATURAL_PHILOSOPHER), 0L));
				data.save(player);
			});
			context.waitTicks(10);
			String decimal = context.computeOnClient(client ->
					io.github.stivengjekaj.originofspawns.client.screen.book.SpeciesPages.percent(0.1234F));
			if (!whole.equals("12%") || !decimal.equals("12.3%")) {
				throw new AssertionError("A frequency of 0.1234 shows as " + whole + " with no perk and as " + decimal
						+ " with Natural Philosopher");
			}
			String failure = context.computeOnClient(client -> {
				NotebookScreen screen = (NotebookScreen) client.gui.screen();
				for (var child : screen.children()) {
					if (child instanceof net.minecraft.client.gui.components.AbstractWidget widget
							&& (widget.getX() < 0 || widget.getRight() > screen.width || widget.getBottom() > screen.height)) {
						return "A button is out of the screen: " + widget.getMessage().getString();
					}
				}
				return null;
			});
			if (failure != null) {
				throw new AssertionError(failure);
			}
			var missing = MissingKeys.take();
			if (!missing.isEmpty()) {
				throw new AssertionError("These keys have no en_us text: " + missing);
			}
		}
	}

	private static void useNotebook(TestSingleplayerContext singleplayer) {
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BEAGLE_NOTEBOOK));
			player.getItemInHand(InteractionHand.MAIN_HAND).use(player.level(), player, InteractionHand.MAIN_HAND);
		});
	}

	private static void showPage(ClientGameTestContext context, int page) {
		context.runOnClient(client -> ((FirstStartScreen) client.gui.screen()).show(page));
		context.waitTicks(2);
	}

	/**
	 * Takes a shot, and fails when a text of the page was cut to fit since the last shot.
	 */
	private static void shot(ClientGameTestContext context, String name, String... keys) {
		context.runOnClient(client -> DrawnText.clear());
		context.waitTicks(2);
		context.takeScreenshot(name);
		NotebookClientTest.noCuts(context, name);
		// Each key is a text that the page must show.
		String missing = context.computeOnClient(client -> {
			String[] words = java.util.Arrays.stream(keys)
					.map(key -> net.minecraft.network.chat.Component.translatable(key).getString()).toArray(String[]::new);
			java.util.List<String> lost = DrawnText.missing(words);
			return lost.isEmpty() ? null : name + ": the page does not show " + lost;
		});
		if (missing != null) {
			throw new AssertionError(missing);
		}
	}
}
