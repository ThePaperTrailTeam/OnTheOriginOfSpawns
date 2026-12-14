package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

/**
 * Checks the evolution data of a player: it keeps each value through a save, a death, and a relog.
 */
public class PlayerEvolutionTest {
	static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath("originofspawns", path);
	}

	/**
	 * Returns evolution data with a value in each field.
	 */
	static PlayerEvolution full() {
		PlayerEvolution data = new PlayerEvolution();
		data.inherited = Optional.of(id("battle_blood"));
		data.inheritedUse = 1234.5;
		data.inheritedTier = 2;
		data.school = Optional.of(PlayerEvolution.School.LAMARCK);
		data.openSlots = 3;
		data.slots.set(0, new PlayerEvolution.Slot(Optional.of(id("thick_hide")), 7200L));
		data.parked.add(new PlayerEvolution.Parked(id("gills"), 600L, 100L));
		data.activity.put(id("warriors"), 120.5);
		data.activityTime = 999L;
		data.secondFamily = Optional.of(id("fabers"));
		data.epigenetics = new PlayerEvolution.Epigenetics(List.of("hot", "hot"), Map.of("cold", 40), Optional.of("hot"), 20L);
		data.offers.put("2", List.of(id("claws"), id("gills"), id("nocturnal")));
		data.knownGenes.add(id("cinder"));
		data.playTicks = 72000L;
		data.survivedEffects.put(Identifier.withDefaultNamespace("poison"), 2);
		return data;
	}

	static void assertSame(GameTestHelper helper, PlayerEvolution expected, PlayerEvolution actual, String when) {
		helper.assertValueEqual(PlayerEvolution.CODEC.encodeStart(com.mojang.serialization.JavaOps.INSTANCE, actual).getOrThrow(),
				PlayerEvolution.CODEC.encodeStart(com.mojang.serialization.JavaOps.INSTANCE, expected).getOrThrow(), when);
	}

	@GameTest
	public void theEvolutionOfAPlayerSurvivesASaveADeathAndARelog(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		PlayerEvolution data = full();
		data.save(player);
		assertSame(helper, data, PlayerEvolution.of(player), "the attachment keeps each value");
		helper.assertTrue(data.copy().perks().equals(List.of(id("thick_hide"))), "the perks of the open slots");

		// The vanilla respawn after a death makes a new player and copies the data that a death keeps.
		ServerPlayer respawned = server.getPlayerList().respawn(player, false,
				net.minecraft.world.entity.Entity.RemovalReason.KILLED);
		helper.assertTrue(respawned.hasAttached(ModAttachments.PLAYER), "the player keeps its evolution after death");
		assertSame(helper, data, PlayerEvolution.of(respawned), "each value stays after death");

		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
		player.saveWithoutId(output);
		ServerPlayer relogged = new ServerPlayer(server, helper.getLevel(), new GameProfile(UUID.randomUUID(), "relogged"),
				ClientInformation.createDefault());
		relogged.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), output.buildResult()));
		assertSame(helper, data, PlayerEvolution.of(relogged), "each value stays after a relog");
		helper.succeed();
	}

	@GameTest
	public void aNewPlayerHasOneOpenSlotAndNoPicks(GameTestHelper helper) {
		PlayerEvolution data = new PlayerEvolution();
		helper.assertValueEqual(data.openSlots, 1, "one perk slot");
		helper.assertValueEqual(data.slots.size(), PlayerEvolution.PERK_SLOTS, "seven perk slots");
		helper.assertFalse(data.firstStartDone(), "no first start yet");
		helper.succeed();
	}

	@GameTest
	public void theKnowledgePercentageCountsFamiliesAndGenes(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		var families = io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.familyEntries(server).stream().sorted().toList();
		var genes = io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.geneEntries(server).stream().sorted().toList();
		double total = families.size() + genes.size();
		helper.assertFalse(families.contains("family.originofspawns.neutral"), "the neutral family is no entry");
		var found = new io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies(
				java.util.Set.copyOf(families.subList(0, 300)), java.util.Set.copyOf(families.subList(300, 400)));
		var known = java.util.Set.copyOf(genes.subList(0, 200));
		int expected = (int) Math.floor((300 + 100 * 0.5 + 200) / total * 100.0);
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.percent(server, found, known), expected,
				"300 known families, 100 seen families, and 200 genes");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.percent(server,
				io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies.NONE, java.util.Set.of(id("no_such_gene"))), 0,
				"a gene that is not in the data does not count");
		helper.succeed();
	}

	@GameTest
	public void theKnowledgeOpensTheSlotsOfTheTable(GameTestHelper helper) {
		int[] percents = {0, 14, 15, 29, 30, 45, 60, 75, 89, 90, 100};
		int[] slots = {1, 1, 2, 2, 3, 4, 5, 6, 6, 7, 7};
		for (int i = 0; i < percents.length; i++) {
			helper.assertValueEqual(io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.slotsFor(percents[i]), slots[i],
					"the slots at " + percents[i] + "%");
		}
		helper.succeed();
	}

	@GameTest
	public void aKillTeachesTheGenesAndAnOpenSlotStaysOpen(GameTestHelper helper) {
		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		var zombie = MountEffectsTest.mob(helper, net.minecraft.world.entity.EntityTypes.ZOMBIE, new net.minecraft.core.BlockPos(1, 1, 1),
				"test_heat_skin");
		zombie.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 1000.0F);
		helper.assertTrue(PlayerEvolution.of(player).knownGenes.contains(Identifier.fromNamespaceAndPath("originofspawns_test",
				"test_heat_skin")), "the kill teaches the gene of the zombie");
		PlayerEvolution data = PlayerEvolution.of(player);
		data.openSlots = 5;
		data.save(player);
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.update(player), 0, "no slot opens");
		helper.assertValueEqual(PlayerEvolution.of(player).openSlots, 5, "the open slots stay open at a low percentage");
		helper.succeed();
	}
}
