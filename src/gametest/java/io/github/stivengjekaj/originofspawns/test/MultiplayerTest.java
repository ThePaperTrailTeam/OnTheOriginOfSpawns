package io.github.stivengjekaj.originofspawns.test;

import java.util.Optional;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.notebook.BeagleNotebookItem;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.player.PlayerDays;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerPressure;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModItems;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;
import io.github.stivengjekaj.originofspawns.society.RoyalSocietyDeskBlockEntity;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Checks the rules of the design for two players in one world: one set of gene pools, the data of each player, the
 * daily pressure of each player, and a share at the desk.
 */
public class MultiplayerTest {
	static final String TANK = "family.originofspawns.zombie.tank";

	@GameTest
	public void eachPlayerHasTheirOwnDataAndNotebook(GameTestHelper helper) {
		ServerPlayer first = PlayerPerksTest.player(helper);
		ServerPlayer second = PlayerPerksTest.player(helper);
		PlayerEvolution data = PlayerEvolution.of(first);
		data.inherited = Optional.of(PlayerPerksTest.id("masons_reach"));
		data.school = Optional.of(PlayerEvolution.School.values()[0]);
		data.secondFamily = Optional.of(PlayerPerksTest.id("warriors"));
		data.slots.set(0, new PlayerEvolution.Slot(Optional.of(PlayerPerksTest.id("thick_hide")), 0L));
		data.knownGenes.add(PlayerPerksTest.id("cinder"));
		data.save(first);
		first.setAttached(ModAttachments.DISCOVERED, new DiscoveredFamilies(Set.of(TANK)));
		PlayerEvolution other = PlayerEvolution.of(second);
		helper.assertTrue(other.inherited.isEmpty(), "the second player has no inherited gene");
		helper.assertTrue(other.school.isEmpty(), "and no school");
		helper.assertTrue(other.secondFamily.isEmpty(), "and no class");
		helper.assertTrue(other.slots.get(0).perk().isEmpty(), "and no perk");
		helper.assertTrue(other.knownGenes.isEmpty(), "and no known gene");
		DiscoveredFamilies found = second.getAttached(ModAttachments.DISCOVERED);
		helper.assertTrue(found == null || !found.contains(TANK), "and no page of the first player");
		helper.succeed();
	}

	@GameTest(maxTicks = 60)
	public void theDailyPressureCountsEachPlayerAndBothChangeTheSamePools(GameTestHelper helper) {
		ServerPlayer first = PlayerPerksTest.player(helper);
		ServerPlayer second = PlayerPerksTest.player(helper);
		PlayerEvolution firstData = PlayerEvolution.of(first);
		firstData.inherited = Optional.of(PlayerPerksTest.id("masons_reach"));
		firstData.save(first);
		PlayerEvolution secondData = PlayerEvolution.of(second);
		secondData.slots.set(0, new PlayerEvolution.Slot(Optional.of(PlayerPerksTest.id("thick_hide")), 0L));
		secondData.save(second);
		var server = helper.getLevel().getServer();
		BiomeCategory category = BiomeCategory.of(helper.getLevel().getBiome(first.blockPosition()));
		helper.runAfterDelay(45, () -> {
			PlayerDays days = PlayerDays.get(server);
			var firstDay = days.players().get(first.getUUID());
			var secondDay = days.players().get(second.getUUID());
			helper.assertTrue(firstDay != null && secondDay != null, "the day has a record for each player");
			helper.assertTrue(firstDay.pressures().containsKey(PlayerPerksTest.id("projectile")),
					"the first player gives the pressure of the Fabers");
			helper.assertTrue(secondDay.pressures().containsKey(PlayerPerksTest.id("melee")),
					"the second player gives the pressure of the thick hide perk");
			var projectile = counter(helper, "projectile");
			var melee = counter(helper, "melee");
			GenePools pools = GenePools.get(server);
			float projectileBefore = pools.frequency(projectile.species(), category, projectile.gene());
			float meleeBefore = pools.frequency(melee.species(), category, melee.gene());
			PlayerPressure.endDay(server);
			helper.assertTrue(pools.frequency(projectile.species(), category, projectile.gene()) > projectileBefore,
					"the pressure of the first player changes the shared pools");
			helper.assertTrue(pools.frequency(melee.species(), category, melee.gene()) > meleeBefore,
					"the pressure of the second player changes the same pools");
			helper.succeed();
		});
	}

	private record Counter(Identifier species, Identifier gene) {
	}

	private static Counter counter(GameTestHelper helper, String pressure) {
		var genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		var entry = genes.entrySet().stream()
				.filter(e -> e.getValue().counters().equals(PlayerPressureTest.pressure(pressure)))
				.findFirst().orElseThrow();
		Gene gene = entry.getValue();
		return new Counter(BuiltInRegistries.ENTITY_TYPE.getKey(gene.species().get(0).value()), entry.getKey().identifier());
	}

	@GameTest
	public void aShareAtTheDeskGivesEachPlayerThePagesOfTheOther(GameTestHelper helper) {
		ServerPlayer first = PlayerPerksTest.player(helper);
		ServerPlayer second = PlayerPerksTest.player(helper);
		first.setAttached(ModAttachments.DISCOVERED, new DiscoveredFamilies(Set.of(TANK)));
		PlayerEvolution secondData = PlayerEvolution.of(second);
		secondData.knownGenes.add(PlayerPerksTest.id("cinder"));
		secondData.save(second);
		ItemStack firstNotebook = new ItemStack(ModItems.BEAGLE_NOTEBOOK);
		ItemStack secondNotebook = new ItemStack(ModItems.BEAGLE_NOTEBOOK);
		BeagleNotebookItem.open(first, firstNotebook);
		BeagleNotebookItem.open(second, secondNotebook);
		RoyalSocietyDeskBlockEntity desk = RoyalSocietyDeskTest.desk(helper);
		desk.setItem(0, firstNotebook);
		desk.setItem(1, secondNotebook);
		first.setExperienceLevels(3);
		helper.assertValueEqual(desk.share(first), RoyalSocietyDeskBlockEntity.Result.DONE, "the first player shares");
		helper.assertValueEqual(second.experienceLevel, 0, "only the player that shares pays");
		BeagleNotebookItem.open(first, desk.getItem(0));
		BeagleNotebookItem.open(second, desk.getItem(1));
		helper.assertTrue(PlayerEvolution.of(first).knownGenes.contains(PlayerPerksTest.id("cinder")),
				"the first player gets the gene of the second");
		DiscoveredFamilies found = second.getAttached(ModAttachments.DISCOVERED);
		helper.assertTrue(found != null && found.contains(TANK), "the second player gets the family of the first");
		helper.succeed();
	}
}
