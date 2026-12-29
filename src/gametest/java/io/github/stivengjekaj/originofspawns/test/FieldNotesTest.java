package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.notebook.Knowledge;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.society.FieldNotesItem;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;

/**
 * Checks the field notes and the rare field notes.
 */
public class FieldNotesTest {
	static final String TANK = "family.originofspawns.zombie.tank";

	@GameTest
	public void fieldNotesTeachASeenFamilyWithItsGenes(GameTestHelper helper) {
		ServerPlayer player = PlayerPerksTest.player(helper);
		player.setAttached(ModAttachments.DISCOVERED, new DiscoveredFamilies(Set.of(), Set.of(TANK)));
		helper.assertTrue(FieldNotesItem.read(player, RandomSource.create(1L)).isPresent(), "the notes teach");
		helper.assertTrue(player.getAttached(ModAttachments.DISCOVERED).contains(TANK), "the seen family is known");
		var family = FieldNotesItem.families(helper.getLevel().getServer()).get(TANK);
		List<Identifier> genes = FieldNotesItem.genes(helper.getLevel().getServer(), family);
		helper.assertTrue(!genes.isEmpty() && PlayerEvolution.of(player).knownGenes.containsAll(genes),
				"and its genes are known");
		helper.succeed();
	}

	@GameTest
	public void withNoSeenFamilyFieldNotesTeachOneGeneOfAnObservedSpecies(GameTestHelper helper) {
		ServerPlayer player = PlayerPerksTest.player(helper);
		helper.assertTrue(FieldNotesItem.read(player, RandomSource.create(1L)).isEmpty(), "nothing to learn");
		PlayerEvolution data = PlayerEvolution.of(player);
		data.notes = new PlayerEvolution.Notes(Map.of(), Map.of(Identifier.withDefaultNamespace("zombie"), List.of("hot")));
		data.save(player);
		helper.assertTrue(FieldNotesItem.read(player, RandomSource.create(1L)).isPresent(), "the notes teach a gene");
		var genes = helper.getLevel().registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE);
		Set<Identifier> known = PlayerEvolution.of(player).knownGenes;
		helper.assertValueEqual(known.size(), 1, "one gene");
		helper.assertTrue(genes.getValue(known.iterator().next()).carriedBy(EntityTypes.ZOMBIE), "a gene of the zombie");
		helper.succeed();
	}

	@GameTest
	public void rareFieldNotesTeachAWholeSpecies(GameTestHelper helper) {
		ServerPlayer player = PlayerPerksTest.player(helper);
		PlayerEvolution data = PlayerEvolution.of(player);
		data.notes = new PlayerEvolution.Notes(Map.of(), Map.of(Identifier.withDefaultNamespace("zombie"), List.of("hot")));
		data.save(player);
		helper.assertTrue(FieldNotesItem.readRare(player, RandomSource.create(1L)).isPresent(), "the rare notes teach");
		DiscoveredFamilies found = player.getAttached(ModAttachments.DISCOVERED);
		var families = FieldNotesItem.families(helper.getLevel().getServer()).values().stream()
				.filter(family -> family.species() == EntityTypes.ZOMBIE).toList();
		helper.assertValueEqual(families.size(), 35, "the zombie has 35 family names");
		for (var family : families) {
			String key = family.result().translationKey();
			if (family.result().kind() == FamilyResult.Kind.PURE) {
				helper.assertTrue(found.contains(key), "the major " + key + " is known");
			} else {
				helper.assertTrue(found.knowledge(key) != Knowledge.NONE, "the family " + key + " is seen");
			}
		}
		helper.succeed();
	}

	@GameTest
	public void namedRareNotesOfAWholeSpeciesTeachNothing(GameTestHelper helper) {
		ServerPlayer player = PlayerPerksTest.player(helper);
		helper.assertTrue(FieldNotesItem.readRare(player, RandomSource.create(1L), Optional.of(EntityTypes.ZOMBIE))
				.isPresent(), "the named rare notes teach the zombie");
		helper.assertTrue(FieldNotesItem.readRare(player, RandomSource.create(1L), Optional.of(EntityTypes.ZOMBIE))
				.isEmpty(), "the named rare notes teach nothing the second time");
		helper.succeed();
	}
}
