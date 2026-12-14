package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Convergence;
import io.github.stivengjekaj.originofspawns.evolution.Convergences;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;

/**
 * Checks convergent evolution: two species in the same category, each with a gene at 50% or more that counters the
 * same pressure.
 */
public class ConvergenceTest {
	private static final Identifier DOLPHIN = Identifier.withDefaultNamespace("dolphin");
	private static final Identifier PANDA = Identifier.withDefaultNamespace("panda");
	private static final Identifier LLAMA = Identifier.withDefaultNamespace("llama");
	private static final Identifier DOLPHIN_SKIN = Identifier.fromNamespaceAndPath("originofspawns_test", "test_dolphin_skin");
	private static final Identifier PANDA_SKIN = Identifier.fromNamespaceAndPath("originofspawns_test", "test_panda_skin");
	private static final Identifier LLAMA_SKIN = Identifier.fromNamespaceAndPath("originofspawns_test", "test_llama_skin");
	private static final Identifier HEAT = Identifier.fromNamespaceAndPath("originofspawns_test", "test_heat");

	@GameTest
	public void twoSpeciesWithAGeneAtHalfOrMoreForTheSamePressureMatch(GameTestHelper helper) {
		var genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		GenePools pools = new GenePools();
		pools.setFrequency(DOLPHIN, BiomeCategory.HOT, DOLPHIN_SKIN, 0.6F);
		pools.setFrequency(PANDA, BiomeCategory.HOT, PANDA_SKIN, 0.49F);
		pools.setFrequency(LLAMA, BiomeCategory.COLD, LLAMA_SKIN, 0.9F);
		helper.assertValueEqual(Convergence.matches(genes, pools).size(), 0,
				"a gene under 50% and a gene in another category make no match");
		pools.setFrequency(PANDA, BiomeCategory.HOT, PANDA_SKIN, 0.5F);
		var matches = Convergence.matches(genes, pools);
		helper.assertValueEqual(matches, java.util.List.of(new Convergences.Match(BiomeCategory.HOT, HEAT, DOLPHIN, DOLPHIN_SKIN,
				PANDA, PANDA_SKIN)), "the dolphins and the pandas of the hot biomes match");
		helper.succeed();
	}

	@GameTest
	public void onlyANewMatchMakesAMessage(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		GenePools pools = new GenePools();
		Convergences data = new Convergences();
		pools.setFrequency(DOLPHIN, BiomeCategory.WET, DOLPHIN_SKIN, 0.7F);
		pools.setFrequency(PANDA, BiomeCategory.WET, PANDA_SKIN, 0.7F);
		helper.assertValueEqual(Convergence.check(server, pools, data).size(), 1, "the first check finds a new match");
		helper.assertValueEqual(Convergence.check(server, pools, data).size(), 0, "the next day the match is not new");
		helper.assertValueEqual(data.matches().size(), 1, "the match stays saved");
		pools.setFrequency(PANDA, BiomeCategory.WET, PANDA_SKIN, 0.3F);
		Convergence.check(server, pools, data);
		helper.assertValueEqual(data.matches().size(), 0, "the match ends when a gene falls under 50%");
		pools.setFrequency(PANDA, BiomeCategory.WET, PANDA_SKIN, 0.8F);
		helper.assertValueEqual(Convergence.check(server, pools, data).size(), 1, "a match that comes again is new");
		helper.succeed();
	}

	@GameTest
	public void theMessageUsesTheTextOfThePressure(GameTestHelper helper) {
		var match = new Convergences.Match(BiomeCategory.HOT, Identifier.fromNamespaceAndPath("originofspawns", "fire"),
				Identifier.withDefaultNamespace("spider"), Identifier.fromNamespaceAndPath("originofspawns", "char_plates"),
				Identifier.withDefaultNamespace("zombie"), Identifier.fromNamespaceAndPath("originofspawns", "cinder"));
		var message = Convergence.message(match);
		var contents = (net.minecraft.network.chat.contents.TranslatableContents) message.getContents();
		helper.assertValueEqual(contents.getKey(), "message.originofspawns.convergence", "the message key");
		helper.assertValueEqual(((net.minecraft.network.chat.Component) contents.getArgs()[3]).getContents() instanceof
				net.minecraft.network.chat.contents.TranslatableContents text ? text.getKey() : "", "pressure.originofspawns.fire.text",
				"the text of the pressure");
		helper.succeed();
	}

	@GameTest
	public void theMatchesSurviveSaveAndLoad(GameTestHelper helper) {
		Convergences data = new Convergences();
		var match = new Convergences.Match(BiomeCategory.END, HEAT, DOLPHIN, DOLPHIN_SKIN, PANDA, PANDA_SKIN);
		data.update(java.util.List.of(match));
		var tag = Convergences.CODEC.encodeStart(NbtOps.INSTANCE, data).getOrThrow();
		helper.assertValueEqual(Convergences.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow().matches(), java.util.List.of(match),
				"the saved match");
		helper.succeed();
	}
}
