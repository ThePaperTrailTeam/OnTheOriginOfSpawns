package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.notebook.Records;
import io.github.stivengjekaj.originofspawns.player.PlayerEffects;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerPerks;
import io.github.stivengjekaj.originofspawns.player.SpeciesCompletion;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;
import io.github.stivengjekaj.originofspawns.society.FieldNotesItem;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;

/**
 * Checks the last perk tier: a complete species, the lock before Morphology, the 20 levels, the Darwin offers, and the
 * 3 perks.
 */
public class LastTierTest {
	private static ServerPlayer darwin(GameTestHelper helper) {
		ServerPlayer player = PlayerPerksTest.player(helper);
		PlayerEvolution data = PlayerPerksTest.give(player);
		data.school = Optional.of(PlayerEvolution.School.DARWIN);
		data.save(player);
		return player;
	}

	@GameTest
	public void aSpeciesIsCompleteWithAllItsFamiliesAndGenes(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		Set<String> keys = new java.util.HashSet<>();
		FieldNotesItem.families(server).values().stream().filter(family -> family.species() == EntityTypes.ZOMBIE)
				.forEach(family -> keys.add(family.result().translationKey()));
		Set<Identifier> genes = new java.util.HashSet<>();
		Evolution.genesOf(server.registryAccess().lookupOrThrow(ModRegistries.GENE), EntityTypes.ZOMBIE)
				.forEach(gene -> genes.add(gene.getKey().identifier()));
		helper.assertTrue(SpeciesCompletion.isComplete(server, new DiscoveredFamilies(keys, Set.of()), genes, EntityTypes.ZOMBIE),
				"all families and all genes complete the zombie");
		Identifier one = genes.iterator().next();
		Set<Identifier> fewer = new java.util.HashSet<>(genes);
		fewer.remove(one);
		helper.assertFalse(SpeciesCompletion.isComplete(server, new DiscoveredFamilies(keys, Set.of()), fewer, EntityTypes.ZOMBIE),
				"a missing gene keeps it open");
		helper.assertFalse(SpeciesCompletion.isComplete(server, new DiscoveredFamilies(Set.of(), keys), genes, EntityTypes.ZOMBIE),
				"a seen family does not count");
		helper.assertFalse(SpeciesCompletion.isComplete(server, new DiscoveredFamilies(keys, Set.of()), genes,
				io.github.stivengjekaj.originofspawns.registry.ModEntities.FINCH), "a species with no family is never complete");
		helper.succeed();
	}

	@GameTest
	public void theLastTierOpensWithMorphologyAndCostsTwentyLevels(GameTestHelper helper) {
		ServerPlayer player = darwin(helper);
		player.setExperienceLevels(100);
		helper.assertValueEqual(PlayerPerks.put(player, 0, PlayerPerks.NATURAL_PHILOSOPHER), PlayerPerks.Result.LOCKED,
				"the last tier is locked before a complete species");
		Records.grant(player, Records.MORPHOLOGY);
		helper.assertValueEqual(PlayerPerks.put(player, 0, PlayerPerks.NATURAL_PHILOSOPHER), PlayerPerks.Result.DONE,
				"after Morphology a Darwin player takes it without an offer");
		helper.assertValueEqual(player.experienceLevel, 80, "it costs 20 levels");
		helper.assertValueEqual(PlayerPerks.put(player, 1, PlayerPerks.DESCENT_WITH_MODIFICATION), PlayerPerks.Result.DONE,
				"the 3 perks have no pair");
		PlayerEvolution data = PlayerEvolution.of(player);
		for (int roll = 0; roll < 30; roll++) {
			data.offers.clear();
			PlayerPerks.ensureOffers(player, data);
			data.offers.values().forEach(offer -> helper.assertTrue(offer.stream().noneMatch(perk ->
					perk.equals(PlayerPerks.SURVIVAL_OF_THE_FITTEST)), "a Darwin offer never holds a perk of the last tier"));
		}
		helper.succeed();
	}

	@GameTest
	public void descentMakesTheGainOfTheOtherPerksLarger(GameTestHelper helper) {
		ServerPlayer player = PlayerPerksTest.player(helper);
		PlayerPerksTest.give(player, "thick_hide");
		float plain = damageMultiplier(player);
		helper.assertTrue(Math.abs(plain - 0.9F) < 1.0E-4F, "thick hide alone: 10% less damage, not " + plain);
		PlayerPerksTest.give(player, "thick_hide", "descent_with_modification");
		float more = damageMultiplier(player);
		helper.assertTrue(Math.abs(more - 0.89F) < 1.0E-4F, "with Descent: 11% less damage, not " + more);
		helper.succeed();
	}

	@GameTest
	public void theCostOfDescentGrowsWithThePerk(GameTestHelper helper) {
		ServerPlayer player = PlayerPerksTest.player(helper);
		PlayerEvolution data = PlayerPerksTest.give(player, "descent_with_modification").copy();
		// A new Lamarck perk acts at 25%, so a harmful effect lasts 2.5% longer.
		data.school = java.util.Optional.of(PlayerEvolution.School.LAMARCK);
		data.save(player);
		int young = PlayerPerks.effectTime(player, new net.minecraft.world.effect.MobEffectInstance(
				net.minecraft.world.effect.MobEffects.POISON, 400)).getDuration();
		helper.assertValueEqual(young, 410, "a new Lamarck Descent: 2.5% longer");
		data.school = java.util.Optional.of(PlayerEvolution.School.DARWIN);
		data.save(player);
		int full = PlayerPerks.effectTime(player, new net.minecraft.world.effect.MobEffectInstance(
				net.minecraft.world.effect.MobEffects.POISON, 400)).getDuration();
		helper.assertValueEqual(full, 440, "a Darwin Descent at full strength: 10% longer");
		helper.succeed();
	}

	private static float damageMultiplier(ServerPlayer player) {
		return (float) PlayerEffects.of(player).filter(effect -> effect instanceof GeneEffect.DamageTakenWhen)
				.mapToDouble(effect -> ((GeneEffect.DamageTakenWhen) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
	}

	@GameTest
	public void survivalHealsAfterAKillOfATierThreeMob(GameTestHelper helper) {
		ServerPlayer player = PlayerPerksTest.player(helper);
		PlayerPerksTest.give(player, "survival_of_the_fittest");
		helper.assertValueEqual(player.getMaxHealth(), 18.0F, "2 less maximum health");
		var zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
		zombie.setAttached(ModAttachments.GENES, new CarriedGenes(List.of(), new FamilyResult(FamilyResult.Kind.PURE,
				Optional.of(io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("zombie/horde")), Optional.empty()), List.of()));
		player.setHealth(10.0F);
		PlayerPerks.onKill(player, zombie);
		helper.assertValueEqual(player.getHealth(), 12.0F, "a kill of a tier 3 mob heals 2");
		PlayerPerks.onKill(player, zombie);
		helper.assertValueEqual(player.getHealth(), 12.0F, "one heal in 2 seconds at most");
		zombie.discard();
		helper.succeed();
	}
}
