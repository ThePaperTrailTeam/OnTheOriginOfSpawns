package io.github.stivengjekaj.originofspawns.test;

import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.evolution.Extinctions;
import io.github.stivengjekaj.originofspawns.notebook.WorldHistory;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;

/**
 * Tests the history of the world: its entries, their text, and the save.
 */
public class WorldHistoryTest {
	@GameTest
	public void anEntryKeepsItsDayItsKindAndItsText(GameTestHelper helper) {
		WorldHistory history = new WorldHistory();
		Identifier species = Identifier.withDefaultNamespace("zombie");
		var entry = history.add(34L, "bottleneck", "bottleneck", Optional.of(species), Optional.of(BiomeCategory.HOT),
				"zombies", "the hot biomes", "Cinder");
		helper.assertValueEqual(history.entries().size(), 1, "one entry");
		var text = (TranslatableContents) entry.text().getContents();
		helper.assertValueEqual(text.getKey(), "screen.originofspawns.notebook.world_history.entry.bottleneck", "the key");
		helper.assertValueEqual(text.getArgs()[0], 34L, "the day comes first");
		helper.assertValueEqual(text.getArgs()[3], "Cinder", "then the values");
		var saved = WorldHistory.CODEC.encodeStart(helper.getLevel().registryAccess()
				.createSerializationContext(com.mojang.serialization.JavaOps.INSTANCE), history).getOrThrow();
		var loaded = WorldHistory.CODEC.parse(helper.getLevel().registryAccess()
				.createSerializationContext(com.mojang.serialization.JavaOps.INSTANCE), saved).getOrThrow();
		helper.assertValueEqual(loaded.entries().getFirst().kind(), "bottleneck", "the save keeps the kind");
		helper.assertValueEqual(loaded.entries().getFirst().category(), Optional.of(BiomeCategory.HOT), "and the category");
		helper.succeed();
	}

	@GameTest
	public void anExtinctionAndAReturnGoIntoTheWorldHistory(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		Identifier species = Identifier.fromNamespaceAndPath("originofspawns_test", "history_species");
		Extinctions data = new Extinctions();
		Extinctions.Key key = new Extinctions.Key(species, BiomeCategory.WET);
		var events = new io.github.stivengjekaj.originofspawns.evolution.PopulationEvents();
		// The first 225 kills start a bottleneck, and then 150 more kills make the species extinct.
		while (Extinction.count(server, data, events, new io.github.stivengjekaj.originofspawns.evolution.GenePools(), key, 40L) != Extinction.Result.EXTINCT) {
		}
		Extinction.comeBack(server, data, new io.github.stivengjekaj.originofspawns.evolution.GenePools(), events, 50L);
		var entries = WorldHistory.get(server).entries().stream()
				.filter(entry -> entry.species().equals(Optional.of(species))).toList();
		helper.assertValueEqual(entries.stream().map(WorldHistory.Entry::kind).toList(),
				java.util.List.of("bottleneck", "extinct", "back", "bottleneck"),
				"the bottleneck, the extinction, the return, and the bottleneck of the few that come back");
		helper.assertValueEqual(entries.get(1).day(), 40L, "the day of the extinction");
		helper.assertValueEqual(entries.get(2).day(), 50L, "the day of the return");
		helper.succeed();
	}
}
