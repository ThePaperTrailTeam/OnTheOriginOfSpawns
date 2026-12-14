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
}
