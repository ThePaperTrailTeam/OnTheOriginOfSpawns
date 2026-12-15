package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.evolution.ArmsRaces;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.Parasites;
import io.github.stivengjekaj.originofspawns.notebook.WorldPages;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the arms races and the parasites of the World chapter for one player: a race of two observed species shows,
 * another race only counts, and a parasite shows after the player saw it.
 */
public class WorldPagesM8Test {
	@GameTest
	public void thePlayerSeesTheRacesOfObservedSpeciesAndTheParasitesThatItSaw(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		Identifier wolf = Identifier.fromNamespaceAndPath("originofspawns_test", "page_wolf");
		Identifier sheep = Identifier.fromNamespaceAndPath("originofspawns_test", "page_sheep");
		Identifier ghost = Identifier.fromNamespaceAndPath("originofspawns_test", "page_ghost");
		ArmsRaces races = ArmsRaces.get(server);
		for (int i = 0; i < ArmsRaces.START_KILLS; i++) {
			races.onKill(server, new GenePools(), new ArmsRaces.Pair(wolf, sheep, BiomeCategory.COLD), 1L);
			races.onKill(server, new GenePools(), new ArmsRaces.Pair(wolf, ghost, BiomeCategory.COLD), 1L);
		}
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		var evolution = PlayerEvolution.of(player);
		evolution.notes = new PlayerEvolution.Notes(Map.of(), Map.of(wolf, List.of("cold"), sheep, List.of("cold")));
		var cow = EntityTypes.COW.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		cow.snapTo(helper.absoluteVec(new Vec3(2.5, 1.0, 2.5)), 0.0F, 0.0F);
		helper.getLevel().addFreshEntity(cow);
		Parasites.infect(cow, helper.getLevel());
		helper.assertTrue(Parasites.see(player, cow), "the player sees the parasite of the cow");
		helper.assertFalse(Parasites.see(player, cow), "a second sight of the same host is not new");
		WorldPages pages = WorldPages.NONE.withPlayer(server, player);
		helper.assertTrue(pages.races().stream().anyMatch(race -> race.killer().equals(wolf) && race.prey().equals(sheep)),
				"the race of two observed species shows");
		helper.assertTrue(pages.races().stream().noneMatch(race -> race.prey().equals(ghost)),
				"the race of a species that the player did not observe does not show");
		helper.assertTrue(pages.unseenRaces() >= 1, "it counts as an unseen race");
		helper.assertValueEqual(pages.parasites().size(), 1, "one parasite kind");
		helper.assertValueEqual(pages.parasites().getFirst().kind(), "warble_fly", "the Warble Fly");
		helper.assertValueEqual(pages.parasites().getFirst().seenOn(), List.of(Identifier.withDefaultNamespace("cow")),
				"seen on the cow");
		helper.succeed();
	}
}
