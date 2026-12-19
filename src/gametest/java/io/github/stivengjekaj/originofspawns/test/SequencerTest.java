package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.FeatherColor;
import io.github.stivengjekaj.originofspawns.finch.Finch;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilItem;
import io.github.stivengjekaj.originofspawns.fossil.FossilKind;
import io.github.stivengjekaj.originofspawns.galapagos.Voyage;
import io.github.stivengjekaj.originofspawns.museum.DropGenes;
import io.github.stivengjekaj.originofspawns.museum.SequencerBlock;
import io.github.stivengjekaj.originofspawns.museum.SequencerBlockEntity;
import io.github.stivengjekaj.originofspawns.museum.Sequencing;
import io.github.stivengjekaj.originofspawns.museum.SpecimenData;
import io.github.stivengjekaj.originofspawns.museum.SpecimenJars;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModEntities;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Checks the sequencer: a read takes 1 dust and 600 ticks, marks a fossil sequenced, shows the family as seen to the
 * player that put the item in, uses up a mob drop, waits when the Out slot is full, and keeps the pages of a player that is away.
 */
public class SequencerTest {
	private static final Identifier HEAT = Identifier.fromNamespaceAndPath("originofspawns_test", "test_zombie_heat");

	private static final FamilyResult HORDE = new FamilyResult(FamilyResult.Kind.MAJOR,
			Optional.of(io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("zombie/horde")), Optional.empty());

	private static ItemStack fossil() {
		return FossilItem.of(new FossilData(Identifier.withDefaultNamespace("zombie"), "hot", 3L, FossilKind.COMMON,
				List.of(HEAT), HORDE, Optional.empty(), Optional.empty(), false, false));
	}

	private static SequencerBlockEntity place(GameTestHelper helper, BlockPos pos) {
		helper.setBlock(pos, ModBlocks.SEQUENCER);
		return (SequencerBlockEntity) helper.getBlockEntity(pos, SequencerBlockEntity.class);
	}

	private static void run(GameTestHelper helper, BlockPos pos, SequencerBlockEntity sequencer, int ticks) {
		BlockPos absolute = helper.absolutePos(pos);
		for (int tick = 0; tick < ticks; tick++) {
			SequencerBlockEntity.tick(helper.getLevel(), absolute, helper.getLevel().getBlockState(absolute), sequencer);
		}
	}

	@GameTest
	public void aReadMarksAFossilAndTeachesItsGenes(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 1, 1);
		SequencerBlockEntity sequencer = place(helper, pos);
		var player = helper.makeMockServerPlayerInLevel();
		// The last player that opened the screen is another player. The player that put the fossil in gets the read.
		sequencer.setReader(UUID.randomUUID());
		sequencer.setDepositor(player.getUUID());
		sequencer.setItem(SequencerBlockEntity.IN, fossil());
		sequencer.setItem(SequencerBlockEntity.DUST, new ItemStack(Items.REDSTONE, 2));
		run(helper, pos, sequencer, 1);
		helper.assertBlockProperty(pos, SequencerBlock.WORKING, true);
		helper.assertValueEqual(sequencer.getItem(SequencerBlockEntity.DUST).getCount(), 1, "a read takes 1 dust");
		run(helper, pos, sequencer, SequencerBlockEntity.READ_TICKS - 2);
		helper.assertTrue(sequencer.getItem(SequencerBlockEntity.OUT).isEmpty(), "the read is not done before 600 ticks");
		run(helper, pos, sequencer, 2);
		ItemStack out = sequencer.getItem(SequencerBlockEntity.OUT);
		helper.assertTrue(out.has(ModComponents.FOSSIL) && out.get(ModComponents.FOSSIL).sequenced(), "the fossil is sequenced");
		helper.assertTrue(sequencer.getItem(SequencerBlockEntity.IN).isEmpty(), "the In slot is empty");
		helper.assertBlockProperty(pos, SequencerBlock.WORKING, false);
		var found = player.getAttachedOrElse(io.github.stivengjekaj.originofspawns.registry.ModAttachments.DISCOVERED,
				io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies.NONE);
		helper.assertTrue(found.seen().contains(HORDE.translationKey()), "the player that put the fossil in sees the family");
		helper.assertFalse(found.keys().contains(HORDE.translationKey()), "the family stays at seen");
		helper.assertTrue(PlayerEvolution.of(player).knownGenes.contains(HEAT), "the read makes the genes known");
		helper.assertTrue(PlayerEvolution.of(player).notes.observed().getOrDefault(Identifier.withDefaultNamespace("zombie"),
				List.of()).contains("hot"), "the read gives the zombie pages of the hot biomes, as a sight does");
		helper.assertTrue(PlayerEvolution.of(player).notes.records().containsKey(
				io.github.stivengjekaj.originofspawns.notebook.Records.VARIATION_UNDER_NATURE), "and the first record of a sight");
		helper.succeed();
	}

	@GameTest
	public void aReadWaitsForTheOutSlotAndUsesUpADrop(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 1, 1);
		SequencerBlockEntity sequencer = place(helper, pos);
		UUID away = UUID.randomUUID();
		sequencer.setReader(away);
		sequencer.setItem(SequencerBlockEntity.IN, fossil());
		sequencer.setItem(SequencerBlockEntity.DUST, new ItemStack(Items.REDSTONE, 4));
		sequencer.setItem(SequencerBlockEntity.OUT, fossil());
		run(helper, pos, sequencer, SequencerBlockEntity.READ_TICKS + 20);
		helper.assertFalse(sequencer.getItem(SequencerBlockEntity.IN).isEmpty(), "a full Out slot holds the read");
		helper.assertValueEqual(sequencer.progress(), SequencerBlockEntity.READ_TICKS, "the read waits at 100%");
		sequencer.setItem(SequencerBlockEntity.OUT, ItemStack.EMPTY);
		run(helper, pos, sequencer, 1);
		helper.assertTrue(sequencer.pendingFor(away).isPresent(), "the pages of a player that is away wait in the block");
		ItemStack drop = new ItemStack(Items.ROTTEN_FLESH, 3);
		drop.set(ModComponents.DROP_GENES, new DropGenes.Carried(Identifier.withDefaultNamespace("zombie"),
				new CarriedGenes(List.of(HEAT))));
		helper.assertFalse(sequencer.canPlaceItem(SequencerBlockEntity.IN, new ItemStack(Items.ROTTEN_FLESH)),
				"an item with no genes does not go in");
		sequencer.setItem(SequencerBlockEntity.IN, drop);
		run(helper, pos, sequencer, SequencerBlockEntity.READ_TICKS + 1);
		helper.assertValueEqual(sequencer.getItem(SequencerBlockEntity.IN).getCount(), 2, "a read uses up 1 drop");
		helper.assertTrue(sequencer.getItem(SequencerBlockEntity.OUT).is(Items.ROTTEN_FLESH) == false,
				"a drop does not go to the Out slot");
		helper.succeed();
	}

	@GameTest
	public void aReadOfAFinchPutsItsBeakOnThePlate(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		ItemStack fossil = FossilItem.of(new FossilData(OriginOfSpawns.id("finch"), "hot", 3L, FossilKind.COMMON,
				List.of(), FamilyResult.NEUTRAL, Optional.of(Beak.CACTUS), Optional.of(FeatherColor.SOOTY), false, false));
		Sequencing.give(player, Sequencing.read(fossil).orElseThrow());
		helper.assertValueEqual(Voyage.notes(player).beaks(), Map.of(Beak.CACTUS, Set.of(FeatherColor.SOOTY)),
				"the beak and the color of the fossil");

		Finch finch = helper.spawn(ModEntities.FINCH, new BlockPos(1, 2, 1));
		finch.setBeak(Beak.VAMPIRE);
		finch.setColor(FeatherColor.BROWN);
		ItemStack jar = SpecimenJars.with(new ItemStack(ModItems.SPECIMEN_JAR),
				SpecimenJars.catchMob(helper.getLevel(), finch, SpecimenData.EMPTY));
		Sequencing.Read read = Sequencing.read(jar).orElseThrow();
		// A read of a player that is away waits in the block, so the beak must live through a save.
		var ops = com.mojang.serialization.JavaOps.INSTANCE;
		read = Sequencing.Read.CODEC.parse(ops, Sequencing.Read.CODEC.encodeStart(ops, read).getOrThrow()).getOrThrow();
		Sequencing.give(player, read);
		helper.assertValueEqual(Voyage.notes(player).beaks().get(Beak.VAMPIRE), Set.of(FeatherColor.BROWN),
				"the beak and the color of the finch in the jar");
		helper.assertFalse(player.getAttachedOrElse(io.github.stivengjekaj.originofspawns.registry.ModAttachments.DISCOVERED,
				io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies.NONE).seen()
				.contains(FamilyResult.NEUTRAL.translationKey()), "a finch has no family, so the read shows none");
		helper.succeed();
	}
}
