package io.github.stivengjekaj.originofspawns.test;

import java.util.Optional;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerLineages;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.gamerules.GameRules;

/**
 * Plays lineage mode in a hardcore world: the host picks lineage mode, and the player dies 3 times. The first 2
 * deaths go on as the offspring in survival, with no items also with keepInventory. The third death has no perk to
 * pass, so it ends the lineage, and the player becomes a spectator as in vanilla.
 */
public class HardcoreLineageClientTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder()
				.adjustSettings(settings -> settings.setGameMode(WorldCreationUiState.SelectedGameMode.HARDCORE)).create()) {
			context.waitTicks(20);
			String setup = singleplayer.getServer().computeOnServer(server -> {
				if (!server.isHardcore()) {
					return "the world is not hardcore";
				}
				ServerPlayer player = player(server);
				if (!PlayerLineages.get(server).pick(player, true)) {
					return "the host cannot pick lineage mode";
				}
				server.overworld().getGameRules().set(GameRules.KEEP_INVENTORY, true, server);
				PlayerEvolution data = PlayerEvolution.of(player).copy();
				data.inherited = Optional.of(OriginOfSpawns.id("battle_blood"));
				data.school = Optional.of(PlayerEvolution.School.LAMARCK);
				data.openSlots = 3;
				data.slots.set(0, new PlayerEvolution.Slot(Optional.of(OriginOfSpawns.id("hollow_bones")), 0L));
				data.slots.set(1, new PlayerEvolution.Slot(Optional.of(OriginOfSpawns.id("night_eyes")), 0L));
				data.save(player);
				player.getInventory().add(new ItemStack(Items.DIAMOND, 5));
				return null;
			});
			fail(setup);
			// Death 1: 2 perks, 1 goes on. Death 2: 1 perk, none goes on, but the lineage goes on.
			for (int death = 1; death <= 2; death++) {
				dieAndRespawn(context, singleplayer);
				int round = death;
				fail(singleplayer.getServer().computeOnServer(server -> {
					ServerPlayer player = player(server);
					if (player.gameMode() != GameType.SURVIVAL) {
						return "after death " + round + " the offspring plays in " + player.gameMode();
					}
					if (!player.getInventory().isEmpty()) {
						return "after death " + round + " the offspring has items, with keepInventory on";
					}
					int generations = PlayerLineages.get(server).linesOf(player.getUUID()).getLast().generations().size();
					if (generations != round + 1) {
						return "after death " + round + " the lineage has " + generations + " generations";
					}
					int perks = PlayerEvolution.of(player).perks().size();
					return perks == 2 - round ? null : "after death " + round + " the offspring has " + perks + " perks";
				}));
				context.takeScreenshot("hardcore_lineage_" + death);
				NotebookClientTest.noCuts(context, "hardcore_lineage_" + death);
			}
			// Death 3: no perk to pass. The lineage ends, and hardcore makes the player a spectator.
			dieAndRespawn(context, singleplayer);
			fail(singleplayer.getServer().computeOnServer(server -> {
				ServerPlayer player = player(server);
				if (!PlayerLineages.get(server).linesOf(player.getUUID()).getLast().ended()) {
					return "the lineage does not end with no perk";
				}
				return player.gameMode() == GameType.SPECTATOR ? null
						: "after the end of the lineage the player plays in " + player.gameMode();
			}));
			context.takeScreenshot("hardcore_lineage_end");
			NotebookClientTest.noCuts(context, "hardcore_lineage_end");
		}
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	private static void fail(String failure) {
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	private static void dieAndRespawn(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = player(server);
			player.hurtServer(player.level(), player.level().damageSources().fellOutOfWorld(), 10000.0F);
		});
		context.waitFor(client -> client.player != null && client.player.isDeadOrDying());
		context.waitTicks(10);
		// The items drop at the place of death, near the respawn point. The test takes them away, so the offspring
		// cannot pick them up again.
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = player(server);
			player.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
					player.getBoundingBox().inflate(16.0)).forEach(net.minecraft.world.entity.Entity::discard);
		});
		context.runOnClient(client -> client.player.respawn());
		context.waitFor(client -> client.player != null && client.player.isAlive());
		context.waitTicks(20);
	}
}
