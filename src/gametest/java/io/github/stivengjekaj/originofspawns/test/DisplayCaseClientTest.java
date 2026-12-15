package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilItem;
import io.github.stivengjekaj.originofspawns.fossil.FossilKind;
import io.github.stivengjekaj.originofspawns.museum.DisplayCaseBlock;
import io.github.stivengjekaj.originofspawns.museum.DisplayCaseBlockEntity;
import io.github.stivengjekaj.originofspawns.museum.SpecimenData;
import io.github.stivengjekaj.originofspawns.museum.SpecimenJars;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;

/**
 * Shows four display cases. The screenshot is for a person to check. From left to right: a chicken in a jar that
 * turns, a zombie fossil in the colors of bone, and the heads of a wither fossil and a dragon fossil.
 */
public class DisplayCaseClientTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getServer().runCommand("time set noon");
			singleplayer.getServer().runCommand("weather clear");
			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				player.connection.teleport(player.getX(), player.getY(), player.getZ(), 0.0F, 25.0F);
				ServerLevel level = player.level();
				BlockPos front = player.blockPosition().south(3);
				var chicken = EntityTypes.CHICKEN.create(level, EntitySpawnReason.COMMAND);
				chicken.snapTo(front.getX(), front.getY(), front.getZ());
				level.addFreshEntity(chicken);
				ItemStack jar = SpecimenJars.with(new ItemStack(ModItems.SPECIMEN_JAR),
						SpecimenJars.catchMob(level, chicken, SpecimenData.EMPTY));
				ItemStack fossil = FossilItem.of(new FossilData(Identifier.withDefaultNamespace("zombie"), "hot", 3L,
						FossilKind.COMMON, List.of(), FamilyResult.NEUTRAL, Optional.empty(), Optional.empty(), false, false));
				place(level, front.east(), jar);
				place(level, front, fossil);
				place(level, front.west(), FossilItem.of(new FossilData(Identifier.withDefaultNamespace("wither"), "end", 3L,
						FossilKind.COMMON, List.of(), FamilyResult.NEUTRAL, Optional.empty(), Optional.empty(), false, false)));
				place(level, front.west(2), FossilItem.of(new FossilData(Identifier.withDefaultNamespace("ender_dragon"), "end",
						3L, FossilKind.COMMON, List.of(), FamilyResult.NEUTRAL, Optional.empty(), Optional.empty(), false, false)));
			});
			// A placed jar with a chicken, on the case of the chicken.
			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				ServerLevel level = player.level();
				BlockPos front = player.blockPosition().south(3);
				var chicken = EntityTypes.CHICKEN.create(level, EntitySpawnReason.COMMAND);
				chicken.snapTo(front.getX(), front.getY(), front.getZ());
				level.addFreshEntity(chicken);
				SpecimenData data = SpecimenJars.catchMob(level, chicken, SpecimenData.EMPTY);
				BlockPos jar = front.east(2);
				level.setBlockAndUpdate(jar.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
				level.setBlockAndUpdate(jar, ModBlocks.SPECIMEN_JAR.defaultBlockState()
						.setValue(io.github.stivengjekaj.originofspawns.museum.SpecimenJarBlock.CONTENTS, SpecimenData.Contents.MOB));
				((io.github.stivengjekaj.originofspawns.museum.SpecimenJarBlockEntity) level.getBlockEntity(jar)).setData(data);
				level.sendBlockUpdated(jar, level.getBlockState(jar), level.getBlockState(jar), 3);
			});
			context.waitTicks(40);
			context.takeScreenshot("display_cases");
			// The screens of the sequencer and the lab, with items in their slots.
			screen(context, singleplayer, ModBlocks.SEQUENCER, (level, pos) -> {
				var sequencer = (io.github.stivengjekaj.originofspawns.museum.SequencerBlockEntity) level.getBlockEntity(pos);
				sequencer.setItem(io.github.stivengjekaj.originofspawns.museum.SequencerBlockEntity.IN, fossil());
				sequencer.setItem(io.github.stivengjekaj.originofspawns.museum.SequencerBlockEntity.DUST,
						new ItemStack(net.minecraft.world.item.Items.REDSTONE, 12));
				return sequencer;
			}, "sequencer_screen");
			screen(context, singleplayer, ModBlocks.LAB, (level, pos) -> {
				var lab = (io.github.stivengjekaj.originofspawns.museum.LabBlockEntity) level.getBlockEntity(pos);
				lab.setItem(io.github.stivengjekaj.originofspawns.museum.LabBlockEntity.FOSSIL, fossil());
				lab.setItem(io.github.stivengjekaj.originofspawns.museum.LabBlockEntity.EMERALDS,
						new ItemStack(net.minecraft.world.item.Items.EMERALD, 16));
				return lab;
			}, "lab_screen");
		}
	}

	private static ItemStack fossil() {
		return FossilItem.of(new FossilData(Identifier.withDefaultNamespace("zombie"), "hot", 34L, FossilKind.COMMON, List.of(),
				FamilyResult.NEUTRAL, Optional.empty(), Optional.empty(), false, false));
	}

	/**
	 * Places the block under the player, fills it, opens its screen, and takes a screenshot.
	 */
	private static void screen(ClientGameTestContext context, TestSingleplayerContext singleplayer,
			net.minecraft.world.level.block.Block block,
			java.util.function.BiFunction<ServerLevel, BlockPos, net.minecraft.world.MenuProvider> fill, String name) {
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			ServerLevel level = player.level();
			BlockPos pos = player.blockPosition().north(2);
			level.setBlockAndUpdate(pos, block.defaultBlockState());
			player.openMenu(fill.apply(level, pos));
		});
		context.waitTicks(20);
		context.takeScreenshot(name);
		singleplayer.getServer().runOnServer(server -> server.getPlayerList().getPlayers().getFirst().closeContainer());
		context.waitTicks(5);
	}

	private static void place(ServerLevel level, BlockPos pos, ItemStack item) {
		level.setBlockAndUpdate(pos, ModBlocks.DISPLAY_CASE.defaultBlockState().setValue(DisplayCaseBlock.FACING, Direction.NORTH));
		if (level.getBlockEntity(pos) instanceof DisplayCaseBlockEntity display && !item.isEmpty()) {
			display.setItem(item);
		}
	}
}
