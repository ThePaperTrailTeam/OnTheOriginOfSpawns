package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Checks the mods of the compatibility set, when they are present: gradlew runClientGameTest -Pcompat. With no one of
 * them, the test checks nothing. Jade shows the mob info, REI has the categories of the mod, Mod Menu opens the
 * options screen, AppleSkin gets the food of the perks, and Serene Seasons gives a season.
 */
public class CompatClientTest implements FabricClientGameTest {
	private static boolean loaded(String mod) {
		return FabricLoader.getInstance().isModLoaded(mod);
	}

	private static void fail(String failure) {
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!loaded("jade") && !loaded("roughlyenoughitems") && !loaded("modmenu") && !loaded("appleskin")
				&& !loaded("sereneseasons")) {
			return;
		}
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getServer().runCommand("time set noon");
			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				player.connection.teleport(player.getX(), player.getY(), player.getZ(), 0.0F, 0.0F);
				Zombie zombie = EntityTypes.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
				zombie.setNoAi(true);
				zombie.setPersistenceRequired();
				zombie.setPos(player.position().add(0.0, 0.0, 2.5));
				zombie.setAttached(ModAttachments.GENES, new CarriedGenes(List.of(OriginOfSpawns.id("lunger"),
						OriginOfSpawns.id("frenzy"), OriginOfSpawns.id("cinder"), OriginOfSpawns.id("ironhide"),
						OriginOfSpawns.id("bloodscent")), new FamilyResult(FamilyResult.Kind.PURE,
						Optional.of(OriginOfSpawns.id("zombie/predator")), Optional.empty())));
				player.level().addFreshEntity(zombie);
				player.setAttached(ModAttachments.DISCOVERED, new DiscoveredFamilies(Set.of(
						zombie.getAttached(ModAttachments.GENES).family().translationKey())));
				PlayerEvolution data = PlayerEvolution.of(player).copy();
				data.inherited = Optional.of(OriginOfSpawns.id("battle_blood"));
				data.school = Optional.of(PlayerEvolution.School.DARWIN);
				data.openSlots = 3;
				data.slots.set(0, new PlayerEvolution.Slot(Optional.of(OriginOfSpawns.id("carnivore")), 0L));
				data.knownGenes.add(OriginOfSpawns.id("lunger"));
				data.save(player);
			});
			context.waitTicks(60);
			if (loaded("jade")) {
				fail(context.computeOnClient(client -> client.crosshairPickEntity instanceof Zombie zombie
						&& io.github.stivengjekaj.originofspawns.client.compat.JadePlugin.lines(zombie).size() >= 3 ? null
						: "Jade: the zombie under the crosshair has no mob info lines"));
				context.takeScreenshot("compat_jade");
			}
			if (loaded("roughlyenoughitems")) {
				fail(context.computeOnClient(client -> me.shedaniel.rei.api.client.registry.category.CategoryRegistry
						.getInstance().tryGet(io.github.stivengjekaj.originofspawns.client.compat.ReiPlugin.SEQUENCER)
						.isPresent() ? null : "REI: the sequencer category is missing"));
				// Each text under a row fits the panel in its lines.
				fail(context.computeOnClient(client -> {
					int width = io.github.stivengjekaj.originofspawns.client.compat.ReiPlugin.TextCategory.PANEL_WIDTH
							- io.github.stivengjekaj.originofspawns.client.compat.ReiPlugin.TextCategory.TEXT_MARGIN;
					for (String key : java.util.List.of("sequencer", "lab_revive", "lab_restore")) {
						var text = net.minecraft.network.chat.Component.translatable("rei.originofspawns." + key + ".text");
						var lines = io.github.stivengjekaj.originofspawns.client.compat.ReiPlugin.textLines(client.font, text, width);
						if (lines.size() > io.github.stivengjekaj.originofspawns.client.compat.ReiPlugin.TextCategory.TEXT_LINES
								|| lines.stream().anyMatch(line -> client.font.width(line) > width)) {
							return "REI: the text of " + key + " does not fit: " + text.getString();
						}
					}
					return null;
				}));
				// The two lab categories, and an info page for each item of the mod.
				fail(context.computeOnClient(client -> {
					var categories = me.shedaniel.rei.api.client.registry.category.CategoryRegistry.getInstance();
					for (var id : List.of(io.github.stivengjekaj.originofspawns.client.compat.ReiPlugin.REVIVE,
							io.github.stivengjekaj.originofspawns.client.compat.ReiPlugin.RESTORE)) {
						if (categories.tryGet(id).isEmpty()) {
							return "REI: the category " + id + " is missing";
						}
						if (me.shedaniel.rei.api.client.registry.display.DisplayRegistry.getInstance().get(id).isEmpty()) {
							return "REI: the category " + id + " has no display";
						}
					}
					var infos = me.shedaniel.rei.api.client.registry.display.DisplayRegistry.getInstance()
							.get(me.shedaniel.rei.plugin.common.BuiltinPlugin.INFO);
					for (var item : List.of(io.github.stivengjekaj.originofspawns.registry.ModItems.SPECIMEN_JAR,
							io.github.stivengjekaj.originofspawns.registry.ModItems.DISPLAY_CASE,
							io.github.stivengjekaj.originofspawns.registry.ModItems.FOSSIL,
							io.github.stivengjekaj.originofspawns.registry.ModItems.BEAGLE_NOTEBOOK,
							io.github.stivengjekaj.originofspawns.registry.ModItems.FIELD_NOTES,
							io.github.stivengjekaj.originofspawns.registry.ModItems.RARE_FIELD_NOTES,
							io.github.stivengjekaj.originofspawns.registry.ModItems.FINCH_SPAWN_EGG)) {
						boolean found = infos.stream().anyMatch(info -> info.getEntryStacks().stream()
								.anyMatch(stack -> stack.getValue() instanceof ItemStack held && held.is(item)));
						if (!found) {
							return "REI: no info page for " + item;
						}
					}
					return null;
				}));
				context.runOnClient(client -> me.shedaniel.rei.api.client.view.ViewSearchBuilder.builder()
						.addCategory(io.github.stivengjekaj.originofspawns.client.compat.ReiPlugin.SEQUENCER).open());
				context.waitTicks(20);
				context.takeScreenshot("compat_rei_sequencer");
				context.runOnClient(client -> client.gui.setScreen(null));
				context.waitTicks(5);
			}
			if (loaded("appleskin")) {
				fail(context.computeOnClient(client -> {
					ItemStack apple = new ItemStack(Items.APPLE);
					var food = apple.get(net.minecraft.core.component.DataComponents.FOOD);
					var event = new squeek.appleskin.api.event.FoodValuesEvent(client.player, apple, food, food);
					squeek.appleskin.api.event.FoodValuesEvent.EVENT.invoker().interact(event);
					var expected = io.github.stivengjekaj.originofspawns.player.PlayerPerks.food(client.player, apple, food);
					return event.modifiedFoodComponent.nutrition() == expected.nutrition()
							&& expected.nutrition() < food.nutrition() ? null
							: "AppleSkin: the apple shows " + event.modifiedFoodComponent.nutrition()
									+ " food, and a carnivore gets " + expected.nutrition();
				}));
			}
			if (loaded("sereneseasons")) {
				fail(singleplayer.getServer().computeOnServer(server ->
						io.github.stivengjekaj.originofspawns.evolution.Seasons.of(server).isPresent() ? null
								: "Serene Seasons: the mod reads no season"));
			}
			if (loaded("modmenu")) {
				// Mod Menu opens the options screen of the mod through its factory.
				context.runOnClient(client -> {
					DrawnText.clear();
					client.gui.setScreen(new io.github.stivengjekaj.originofspawns.client.compat.ModMenuPlugin()
							.getModConfigScreenFactory().create(null));
				});
				context.waitTicks(5);
				context.takeScreenshot("compat_options");
				fail(context.computeOnClient(client -> {
					if (!(client.gui.screen() instanceof io.github.stivengjekaj.originofspawns.client.screen.OptionsScreen screen)) {
						return "Mod Menu: the factory does not open the options screen";
					}
					List<String> rows = new java.util.ArrayList<>();
					boolean scopeActive = false;
					for (var child : screen.children()) {
						if (child instanceof net.minecraft.client.gui.components.CycleButton<?> button) {
							rows.add(button.getMessage().getString());
							if (button.getMessage().getString().startsWith("Pool scope")) {
								scopeActive = button.active;
							}
						}
					}
					if (rows.size() != 2 || rows.stream().noneMatch(row -> row.startsWith("Mob info"))
							|| rows.stream().noneMatch(row -> row.startsWith("Pool scope"))) {
						return "Mod Menu: the options screen has the rows " + rows;
					}
					if (!scopeActive) {
						return "Mod Menu: the pool scope row is gray in a single player world";
					}
					String gamerules = net.minecraft.network.chat.Component.translatable(
							"screen.originofspawns.options.gamerules").getString();
					return DrawnText.missing(gamerules).isEmpty() ? null : "Mod Menu: the gamerules line does not show";
				}));
				context.setScreen(() -> null);
			}
			if (WikiM12Scenes.wanted()) {
				WikiM12Scenes.run(context, singleplayer);
			}
		}
	}
}
