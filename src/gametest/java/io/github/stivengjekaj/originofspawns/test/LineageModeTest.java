package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.player.Offspring;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerLineages;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;

/**
 * Checks lineage mode of the players: the pick of the mode by the host, the perks of the offspring, the mutation, the
 * end of a lineage, and the names of the generations.
 */
public class LineageModeTest {
	@GameTest
	public void onlyTheHostPicksTheModeOneTime(GameTestHelper helper) {
		PlayerLineages lineages = new PlayerLineages();
		helper.assertValueEqual(lineages.mode(), PlayerLineages.Mode.UNSET, "a new world has no mode");
		helper.assertFalse(lineages.pick(false, true), "a player that is not the host cannot pick");
		helper.assertValueEqual(lineages.mode(), PlayerLineages.Mode.UNSET, "the mode stays unset");
		helper.assertTrue(lineages.pick(true, true), "the host picks the mode");
		helper.assertValueEqual(lineages.mode(), PlayerLineages.Mode.ON, "the mode is on");
		helper.assertFalse(lineages.pick(true, false), "a second pick does nothing");
		helper.assertValueEqual(lineages.mode(), PlayerLineages.Mode.ON, "the mode does not change");
		helper.assertFalse(PlayerLineages.isHost(PlayerPerksTest.player(helper)),
				"a test player that is not an operator is not the host");
		helper.succeed();
	}

	private static final Identifier THICK_HIDE = OriginOfSpawns.id("thick_hide");
	private static final Identifier LEAN_FRAME = OriginOfSpawns.id("lean_frame");
	private static final Identifier HOLLOW_BONES = OriginOfSpawns.id("hollow_bones");
	private static final Identifier NIGHT_EYES = OriginOfSpawns.id("night_eyes");

	private static PlayerEvolution withPerks(Identifier... perks) {
		PlayerEvolution data = new PlayerEvolution();
		data.openSlots = PlayerEvolution.PERK_SLOTS;
		for (int i = 0; i < perks.length; i++) {
			data.slots.set(i, new PlayerEvolution.Slot(Optional.of(perks[i]), 1000L + i));
		}
		return data;
	}

	@GameTest
	public void theOffspringKeepsHalfOfThePerksInTheirSlots(GameTestHelper helper) {
		var perks = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.PERK);
		RandomSource random = RandomSource.create(3L);
		for (int round = 0; round < 50; round++) {
			PlayerEvolution data = withPerks(THICK_HIDE, HOLLOW_BONES, NIGHT_EYES);
			Offspring.Inheritance inheritance = Offspring.inherit(data, perks, random);
			helper.assertValueEqual(inheritance.passed().size(), 1, "3 perks give 1 kept perk, rounded down");
			long filled = inheritance.slots().stream().filter(slot -> slot.perk().isPresent()).count();
			helper.assertValueEqual(filled, 1L, "1 slot keeps a perk");
			helper.assertValueEqual(inheritance.passed(), inheritance.slots().stream()
					.flatMap(slot -> slot.perk().stream()).toList(), "the record names the perks that the offspring got");
			for (int i = 0; i < 3; i++) {
				var slot = inheritance.slots().get(i);
				Identifier before = data.slots.get(i).perk().orElseThrow();
				if (slot.perk().isPresent()) {
					boolean same = slot.perk().get().equals(before);
					boolean pair = Offspring.pairOf(perks, before).equals(slot.perk());
					helper.assertTrue(same || pair, "a kept perk stays in its slot, or turns into its pair");
					helper.assertValueEqual(slot.growth(), same ? 1000L + i : 0L, "a kept perk keeps its growth");
				}
			}
		}
		helper.assertValueEqual(Offspring.inherit(withPerks(THICK_HIDE), perks, random).passed().size(), 0,
				"1 perk gives no kept perk");
		helper.succeed();
	}

	@GameTest
	public void aKeptPerkWithAPairTurnsIntoItsPairOneTimeInTen(GameTestHelper helper) {
		var perks = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.PERK);
		helper.assertValueEqual(Offspring.pairOf(perks, THICK_HIDE), Optional.of(LEAN_FRAME), "Thick hide pairs with Lean frame");
		helper.assertValueEqual(Offspring.pairOf(perks, HOLLOW_BONES), Optional.empty(), "Hollow bones has no pair");
		RandomSource random = RandomSource.create(11L);
		int mutations = 0;
		int rounds = 4000;
		for (int round = 0; round < rounds; round++) {
			Offspring.Inheritance inheritance = Offspring.inherit(withPerks(THICK_HIDE, HOLLOW_BONES), perks, random);
			for (Identifier[] pair : inheritance.mutations()) {
				helper.assertValueEqual(pair[0], THICK_HIDE, "only a perk with a pair turns");
				mutations++;
			}
		}
		// Thick hide stays in half of the rounds, and turns in 10% of those: 200 of 4000.
		helper.assertTrue(mutations > 140 && mutations < 260, "about 200 mutations, not " + mutations);
		helper.succeed();
	}

	@GameTest
	public void aDeathMakesTheNextGeneration(GameTestHelper helper) {
		var player = PlayerPerksTest.player(helper);
		PlayerLineages lineages = new PlayerLineages();
		lineages.pick(true, true);
		PlayerEvolution data = PlayerEvolution.of(player);
		data.inherited = Optional.of(OriginOfSpawns.id("battle_blood"));
		data.school = Optional.of(PlayerEvolution.School.LAMARCK);
		data.openSlots = 3;
		data.slots.set(0, new PlayerEvolution.Slot(Optional.of(HOLLOW_BONES), 0L));
		data.slots.set(1, new PlayerEvolution.Slot(Optional.of(NIGHT_EYES), 0L));
		data.secondFamily = Optional.of(OriginOfSpawns.id("warriors"));
		data.save(player);
		Offspring.onDeath(player, helper.getLevel().damageSources().generic(), lineages);
		PlayerLineages.Line line = lineages.linesOf(player.getUUID()).getFirst();
		helper.assertValueEqual(line.generations().size(), 2, "a death adds generation II");
		helper.assertFalse(line.ended(), "the lineage goes on");
		PlayerLineages.Generation first = line.generations().getFirst();
		helper.assertFalse(first.living(), "generation I died");
		helper.assertValueEqual(first.perks(), List.of(HOLLOW_BONES, NIGHT_EYES), "generation I keeps its perks at death");
		helper.assertValueEqual(first.passed().size(), 1, "1 perk of 2 goes on");
		helper.assertTrue(first.death().isPresent(), "generation I keeps the death message");
		helper.assertTrue(line.generations().getLast().living(), "generation II lives");
		PlayerEvolution after = PlayerEvolution.of(player);
		helper.assertValueEqual(after.perks().size(), 1, "the offspring has 1 perk");
		helper.assertValueEqual(after.inherited, data.inherited, "the offspring keeps the inherited gene");
		helper.assertValueEqual(after.school, data.school, "the offspring keeps the school");
		helper.assertValueEqual(after.secondFamily, Optional.empty(), "the offspring loses the second family");
		helper.assertTrue(lineages.continues(player.getUUID()), "the player goes on after the death");
		helper.succeed();
	}

	@GameTest
	public void aDeathWithNoPerkEndsTheLineage(GameTestHelper helper) {
		var player = PlayerPerksTest.player(helper);
		PlayerLineages lineages = new PlayerLineages();
		lineages.pick(true, true);
		PlayerEvolution data = PlayerEvolution.of(player);
		data.inherited = Optional.of(OriginOfSpawns.id("battle_blood"));
		data.school = Optional.of(PlayerEvolution.School.DARWIN);
		data.save(player);
		Offspring.onDeath(player, helper.getLevel().damageSources().generic(), lineages);
		List<PlayerLineages.Line> lines = lineages.linesOf(player.getUUID());
		helper.assertTrue(lines.getFirst().ended(), "a death with no perk ends the lineage");
		// The test world is not hardcore, so lineage 2 starts, and the player picks a new gene and school.
		helper.assertFalse(helper.getLevel().getServer().isHardcore(), "the test world is not hardcore");
		helper.assertValueEqual(lines.size(), 2, "a new lineage starts");
		helper.assertValueEqual(lines.getLast().number(), 2, "the new lineage has the number 2");
		PlayerEvolution after = PlayerEvolution.of(player);
		helper.assertValueEqual(after.inherited, Optional.empty(), "the first start asks for a new inherited gene");
		helper.assertValueEqual(after.school, Optional.empty(), "the first start asks for a new school");
		helper.assertTrue(lineages.continues(player.getUUID()), "the new lineage goes on");
		helper.succeed();
	}

	@GameTest
	public void theGenerationsHaveRomanNumbers(GameTestHelper helper) {
		helper.assertValueEqual(Offspring.roman(1), "I", "1");
		helper.assertValueEqual(Offspring.roman(2), "II", "2");
		helper.assertValueEqual(Offspring.roman(4), "IV", "4");
		helper.assertValueEqual(Offspring.roman(9), "IX", "9");
		helper.assertValueEqual(Offspring.roman(14), "XIV", "14");
		helper.assertValueEqual(Offspring.name("Alex", 1, 1).getString(), "Alex", "generation I has no number");
		helper.succeed();
	}

	@GameTest
	public void inLineageModeTheItemsDropAlsoWithKeepInventory(GameTestHelper helper) {
		var level = helper.getLevel();
		var server = level.getServer();
		var player = PlayerPerksTest.player(helper);
		player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
		player.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND, 3));
		PlayerLineages lineages = PlayerLineages.get(server);
		PlayerLineages.Mode before = lineages.mode();
		boolean keep = level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.KEEP_INVENTORY);
		// The test changes the world mode and the gamerule in one tick, and sets them back at once.
		try {
			lineages.setMode(PlayerLineages.Mode.ON);
			level.getGameRules().set(net.minecraft.world.level.gamerules.GameRules.KEEP_INVENTORY, true, server);
			player.hurtServer(level, level.damageSources().generic(), 1000.0F);
			helper.assertTrue(player.isDeadOrDying(), "the player dies");
			helper.assertTrue(player.getInventory().isEmpty(), "the inventory drops in lineage mode");
		} finally {
			level.getGameRules().set(net.minecraft.world.level.gamerules.GameRules.KEEP_INVENTORY, keep, server);
			lineages.setMode(before);
		}
		helper.succeed();
	}
}
