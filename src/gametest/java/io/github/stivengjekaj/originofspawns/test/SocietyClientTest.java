package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.client.screen.RoyalSocietyDeskScreen;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.notebook.NotebookCopy;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModItems;
import io.github.stivengjekaj.originofspawns.society.FieldNotesItem;
import io.github.stivengjekaj.originofspawns.society.Naturalist;
import io.github.stivengjekaj.originofspawns.society.RoyalSocietyDeskBlockEntity;
import io.github.stivengjekaj.originofspawns.society.Studies;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * Plays the Royal Society in a real world. It takes the pictures of the desk screen and of the Naturalist trades.
 * It places villages of each type until each type has a study, and takes pictures of a study from outside and inside.
 */
public class SocietyClientTest implements FabricClientGameTest {
	/** The most villages to make for one type. With a chance of one in three, 20 villages all fail once in 3300. */
	private static final int MAX_VILLAGES = 20;
	private static final int SPACING = 40;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			var server = singleplayer.getServer();
			server.runCommand("time set noon");
			server.runCommand("weather clear");
			server.runCommand("gamerule advance_time false");
			server.runCommand("gamerule spawn_monsters false");
			singleplayer.getConnection().waitForChunksRender();

			deskScreen(context, singleplayer);
			trades(context, singleplayer);
			studies(context, singleplayer);
		}
	}

	private static void deskScreen(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			ServerLevel level = player.level();
			BlockPos pos = player.blockPosition().relative(Direction.NORTH, 2);
			level.setBlock(pos, ModBlocks.DESK.defaultBlockState(), 3);
			var desk = (RoyalSocietyDeskBlockEntity) level.getBlockEntity(pos);
			List<String> keys = FieldNotesItem.families(server).keySet().stream().sorted().toList();
			desk.setItem(0, notebook(keys.subList(0, 30)));
			desk.setItem(1, notebook(keys.subList(10, 18)));
			desk.setItem(2, new ItemStack(ModItems.BEAGLE_NOTEBOOK));
			player.openMenu(desk);
		});
		context.waitForScreen(RoyalSocietyDeskScreen.class);
		context.waitTicks(5);
		context.takeScreenshot("society_desk_screen");
		context.setScreen(() -> null);
	}

	private static ItemStack notebook(List<String> known) {
		ItemStack stack = new ItemStack(ModItems.BEAGLE_NOTEBOOK);
		stack.set(ModComponents.NOTEBOOK_PAGES,
				new NotebookCopy(new DiscoveredFamilies(Set.copyOf(known), Set.of()), Set.of(), Map.of()));
		return stack;
	}

	private static void trades(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			ServerLevel level = player.level();
			Villager villager = EntityTypes.VILLAGER.create(level, EntitySpawnReason.COMMAND);
			villager.setNoAi(true);
			villager.snapTo(player.getX(), player.getY(), player.getZ() + 2, 180.0F, 0.0F);
			level.addFreshEntity(villager);
			var data = villager.getVillagerData().withProfession(level.registryAccess(), Naturalist.KEY);
			// Unlock each level in turn, as a villager that trades up to master does.
			for (int tier = 1; tier <= 5; tier++) {
				villager.setVillagerData(data.withLevel(tier));
				if (tier == 1) {
					villager.getOffers();
				} else {
					updateTrades(villager, level);
				}
			}
			villager.mobInteract(player, InteractionHand.MAIN_HAND);
		});
		context.waitForScreen(MerchantScreen.class);
		context.waitTicks(5);
		context.takeScreenshot("society_naturalist_trades");
		context.setScreen(() -> null);
	}

	private static void updateTrades(Villager villager, ServerLevel level) {
		try {
			var method = Villager.class.getDeclaredMethod("updateTrades", ServerLevel.class);
			method.setAccessible(true);
			method.invoke(villager, level);
		} catch (ReflectiveOperationException exception) {
			throw new IllegalStateException("Cannot add the trades of the next level", exception);
		}
	}

	private static void studies(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
		var server = singleplayer.getServer();
		for (int t = 0; t < Studies.TYPES.size(); t++) {
			String type = Studies.TYPES.get(t);
			int row = t;
			// Make villages until one has a study, and place that village in the world.
			Optional<BlockPos> desk = server.computeOnServer(s -> {
				ServerLevel level = s.overworld();
				for (int i = 0; i < MAX_VILLAGES; i++) {
					var start = StudyVillages.generate(level, type, new ChunkPos((row + 1) * SPACING, (i + 1) * SPACING));
					var box = start.isValid() ? StudyVillages.study(start, type) : Optional.<BoundingBox>empty();
					if (box.isPresent()) {
						StudyVillages.place(level, start);
						return StudyVillages.desk(level, box.get());
					}
				}
				return Optional.<BlockPos>empty();
			});
			if (desk.isEmpty()) {
				throw new AssertionError("No " + type + " village of " + MAX_VILLAGES + " has a study with a desk");
			}
			shootStudy(context, singleplayer, type, desk.get());
		}
	}

	private static void shootStudy(ClientGameTestContext context, TestSingleplayerContext singleplayer, String type,
			BlockPos desk) {
		Direction front = singleplayer.getServer().computeOnServer(s ->
				s.overworld().getBlockState(desk).getValue(HorizontalDirectionalBlock.FACING));
		BlockPos outside = desk.relative(front, 13).relative(front.getClockWise(), 7).above(7);
		look(context, singleplayer, outside, desk);
		context.takeScreenshot("society_study_" + type + "_outside");
		if (type.equals("plains")) {
			BlockPos inside = desk.relative(front, 3);
			look(context, singleplayer, inside, desk);
			context.takeScreenshot("society_study_" + type + "_inside");
		}
	}

	private static void look(ClientGameTestContext context, TestSingleplayerContext singleplayer, BlockPos from,
			BlockPos at) {
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			player.setGameMode(GameType.SPECTATOR);
			double eye = from.getY() + 0.5;
			double dx = at.getX() + 0.5 - (from.getX() + 0.5);
			double dy = at.getY() + 0.8 - (eye + player.getEyeHeight());
			double dz = at.getZ() + 0.5 - (from.getZ() + 0.5);
			float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
			float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
			player.connection.teleport(from.getX() + 0.5, eye, from.getZ() + 0.5, yaw, pitch);
		});
		context.waitTicks(20);
		singleplayer.getConnection().waitForChunksRender();
		context.waitTicks(20);
	}
}
