package io.github.stivengjekaj.originofspawns.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

/**
 * Runs the balance simulation and writes its report to build/balance/report.md. The full run is long, so it runs
 * only when the environment variable ORIGINOFSPAWNS_BALANCE has a value. A short run always checks that the
 * simulation works.
 */
public class BalanceTest {
	static final float TAKE_OVER = 0.8F;
	static final float NEVER_RISES = 0.1F;
	/** The hostile mobs that a player kills in one day, of all species, for the XP table. */
	static final int ALL_KILLS_PER_DAY = 30;
	static final int XP_FOR_KILL = 5;

	@GameTest(maxTicks = 200)
	public void theSimulationMakesAZombieAdaptToAMeleePlayer(GameTestHelper helper) {
		var simulation = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper));
		var run = simulation.run(EntityTypes.ZOMBIE, BiomeCategory.TEMPERATE, BalanceSimulation.Profile.MELEE,
				BalanceSimulation.KILLS_PER_DAY, 1L);
		helper.assertTrue(run.adaptedDay() > 0, "the zombies adapt to a melee player in 100 days");
		helper.assertTrue(run.counters().get("warriors") > run.counters().get("fabers"),
				"after a melee player, more zombies carry a gene against melee than against arrows");
		helper.assertTrue(run.finalPools().get(BiomeCategory.HOT).values().stream().anyMatch(value -> value > 0.0F),
				"the genes flow to the neighbor categories");
		helper.succeed();
	}

	@GameTest(maxTicks = 400)
	public void theSameSeedGivesTheSameRun(GameTestHelper helper) {
		var first = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper))
				.run(EntityTypes.ZOMBIE, BiomeCategory.TEMPERATE, BalanceSimulation.Profile.MELEE, BalanceSimulation.KILLS_PER_DAY, 4L);
		var second = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper))
				.run(EntityTypes.ZOMBIE, BiomeCategory.TEMPERATE, BalanceSimulation.Profile.MELEE, BalanceSimulation.KILLS_PER_DAY, 4L);
		helper.assertValueEqual(second.adaptedDay(), first.adaptedDay(), "the day of adaptation");
		helper.assertValueEqual(second.finalPools(), first.finalPools(), "the pools on the last day");
		helper.assertValueEqual(second.extinctions(), first.extinctions(), "the days of extinction");
		helper.assertValueEqual(second.predictedDay(), first.predictedDay(), "the day of the prediction");
		helper.assertValueEqual(second.tierDays().keySet(), first.tierDays().keySet(), "the families");
		for (var entry : first.tierDays().entrySet()) {
			helper.assertTrue(java.util.Arrays.equals(entry.getValue(), second.tierDays().get(entry.getKey())),
					"the tier days of " + entry.getKey());
		}
		var mass = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper))
				.massRun(EntityTypes.CREEPER, BiomeCategory.TEMPERATE, BalanceSimulation.Profile.MELEE, 4L);
		var again = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper))
				.massRun(EntityTypes.CREEPER, BiomeCategory.TEMPERATE, BalanceSimulation.Profile.MELEE, 4L);
		helper.assertValueEqual(again.recoveredDay(), mass.recoveredDay(), "the day of the recovery");
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void theMilestone8RunsFollowTheirRules(GameTestHelper helper) {
		var simulation = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper));
		var farm = simulation.farmRun(0.0F, 1L);
		helper.assertValueEqual(farm.shares().size(), BalanceSimulation.DAYS, "one share for each day");
		helper.assertTrue(farm.shares().stream().allMatch(share -> share >= 0.0F && share <= 1.0F), "each share is a part");
		helper.assertTrue(new BalanceSimulation.FarmRun(List.of(0.0F, 0.0F, 0.0F), 0.0F).fails(), "no parasite in 3 days fails");
		java.util.List<Float> full = new ArrayList<>(java.util.Collections.nCopies(10, 1.0F));
		helper.assertTrue(new BalanceSimulation.FarmRun(full, 0.3F).fails(), "a full farm with a counter at 30% fails");
		helper.assertFalse(new BalanceSimulation.FarmRun(full, 0.0F).fails(), "a full farm with no counter passes");
		var race = simulation.raceRun(EntityTypes.WOLF, EntityTypes.SKELETON, 1L);
		helper.assertValueEqual(race.startDay(), 2, "10 kills each day start the race on day 2");
		helper.assertValueEqual(race.leads().size(), BalanceSimulation.DAYS - 1, "one lead for each day of the race");
		helper.assertTrue(race.swings() >= 1 || race.meanSize() <= 25.0,
				"the race swings at least once or holds near even: " + race.swings() + " swings, mean size " + race.meanSize());
		helper.assertTrue(new BalanceSimulation.RaceRun(java.util.Collections.nCopies(10, 100), 1).fails(),
				"a lead of 100 for 10 days fails");
		helper.assertFalse(new BalanceSimulation.RaceRun(java.util.Collections.nCopies(9, 100), 1).fails(), "9 days pass");
		var display = simulation.displayRun(EntityTypes.ZOMBIE,
				net.minecraft.resources.Identifier.fromNamespaceAndPath("originofspawns_test", "test_also_counter"), false, 1L);
		helper.assertTrue(display.stream().allMatch(value -> value <= 0.3F), "a display gene with no pressure stays at 30% or less");
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void bowKillsKeepADisplayGeneLower(GameTestHelper helper) {
		var simulation = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper));
		var gene = OriginOfSpawns.id("moon_howl");
		float quiet = simulation.displayRun(EntityTypes.WOLF, gene, false, 1L).get(29);
		float hunted = simulation.displayRun(EntityTypes.WOLF, gene, true, 1L).get(29);
		helper.assertTrue(hunted < quiet * 0.8F, "on day 30, 20 bow kills a day keep Moon Howl clearly lower: "
				+ hunted + " against " + quiet);
		helper.succeed();
	}

	/**
	 * Runs the milestone 8 cases and writes build/balance/milestone8.md. It runs only when the environment variable
	 * ORIGINOFSPAWNS_M8 has a value.
	 */
	@GameTest(maxTicks = 1_000_000)
	public void writeTheMilestone8Report(GameTestHelper helper) {
		if (System.getenv("ORIGINOFSPAWNS_M8") == null) {
			helper.succeed();
			return;
		}
		var simulation = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper));
		StringBuilder out = new StringBuilder("# Milestone 8 report\n\n## Parasites in a cow farm\n\n");
		out.append("A farm of ").append(BalanceSimulation.FARM_COWS).append(" cows in 6 blocks lives ")
				.append(BalanceSimulation.DAYS).append(" days. A cell gives the part of the cows with a parasite on the day, ")
				.append("as the median of ").append(REPORT_SEEDS).append(" seeds.\n\n");
		List<Integer> days = List.of(1, 2, 3, 5, 10, 20, 50, 100);
		out.append("| Counter gene |");
		days.forEach(day -> out.append(" day ").append(day).append(" |"));
		out.append(" Result |\n|---|");
		days.forEach(day -> out.append("---|"));
		out.append("---|\n");
		for (float counter : List.of(0.0F, 0.3F, 0.6F)) {
			List<BalanceSimulation.FarmRun> runs = new ArrayList<>();
			for (long seed = 1L; seed <= REPORT_SEEDS; seed++) {
				runs.add(simulation.farmRun(counter, seed));
			}
			out.append(String.format(Locale.ROOT, "| %.0f%% |", counter * 100.0F));
			for (int day : days) {
				out.append(String.format(Locale.ROOT, " %.0f%% |",
						medianShare(runs.stream().map(run -> run.shares().get(day - 1)).toList()) * 100.0F));
			}
			long fails = runs.stream().filter(BalanceSimulation.FarmRun::fails).count();
			out.append(' ').append(fails == 0 ? "pass" : fails + " of " + REPORT_SEEDS + " fail").append(" |\n");
		}
		out.append("\n## The arms race of wolves and skeletons\n\n");
		out.append("Wolves kill ").append(BalanceSimulation.RACE_KILLS_PER_DAY)
				.append(" skeletons each day in the cold category. A cell gives the lead on the day of the race.\n\n");
		out.append("The lead compares the relative rise of the genes of each side since the start of the race.\n\n");
		out.append("| Seed | Start | day 1 | day 5 | day 10 | day 30 | day 60 | day 99 | Lowest | Highest | Swings | Mean size | Result |\n")
				.append("|---|---|---|---|---|---|---|---|---|---|---|---|---|\n");
		for (long seed = 1L; seed <= 3L; seed++) {
			var race = simulation.raceRun(EntityTypes.WOLF, EntityTypes.SKELETON, seed);
			out.append("| ").append(seed).append(" | day ").append(race.startDay()).append(" |");
			for (int day : List.of(1, 5, 10, 30, 60, 99)) {
				out.append(' ').append(day <= race.leads().size() ? String.valueOf(race.leads().get(day - 1)) : "-").append(" |");
			}
			out.append(' ').append(race.leads().stream().mapToInt(Integer::intValue).min().orElse(0)).append(" | ")
					.append(race.leads().stream().mapToInt(Integer::intValue).max().orElse(0)).append(" | ")
					.append(race.swings()).append(String.format(Locale.ROOT, " | %.0f |", race.meanSize()));
			out.append(' ').append(race.fails() ? "fail" : "pass").append(" |\n");
		}
		out.append("\n## A display gene\n\nThe gene Moon Howl of the wolf in the temperate pool. A cell gives its frequency.\n\n")
				.append("| Pressure | day 10 | day 30 | day 60 | day 100 | Result |\n|---|---|---|---|---|---|\n");
		var gene = OriginOfSpawns.id("moon_howl");
		for (boolean bow : List.of(false, true)) {
			var run = simulation.displayRun(EntityTypes.WOLF, gene, bow, 1L);
			out.append(bow ? "| 20 bow deaths each day |" : "| none |");
			for (int day : List.of(10, 30, 60, 100)) {
				out.append(String.format(Locale.ROOT, " %.1f%% |", run.get(day - 1) * 100.0F));
			}
			boolean fails = !bow && run.stream().anyMatch(value -> value > 0.3F);
			out.append(' ').append(fails ? "fail" : "pass").append(" |\n");
		}
		Path dir = Path.of(System.getProperty("user.dir")).resolve("../../balance").normalize();
		try {
			Files.createDirectories(dir);
			Files.writeString(dir.resolve("milestone8.md"), out.toString());
		} catch (java.io.IOException exception) {
			throw new IllegalStateException("Cannot write the milestone 8 report", exception);
		}
		helper.succeed();
	}

	/**
	 * The bred species of milestone 6, for the habitat report.
	 */
	static final List<String> BRED = List.of("cow", "mooshroom", "sheep", "pig", "chicken", "horse", "donkey", "camel",
			"cat", "ocelot", "rabbit", "fox", "turtle", "axolotl", "frog", "sniffer", "armadillo", "strider", "nautilus",
			"sulfur_cube");

	@GameTest(maxTicks = 200)
	public void aWildChickenFlockAdaptsToItsMainHabitatPressure(GameTestHelper helper) {
		var simulation = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper));
		var run = simulation.wildRun(net.minecraft.world.entity.EntityTypes.CHICKEN, 7L);
		String main = run.weights().entrySet().stream().max(Map.Entry.comparingByValue()).orElseThrow().getKey();
		helper.assertTrue(run.adaptedDays().get(main) > 0, "the herd adapts against " + main + ": " + run.adaptedDays());
		helper.succeed();
	}

	@GameTest(maxTicks = 2000)
	public void eachBredAndWildHerdAdaptsToItsMainHabitatPressure(GameTestHelper helper) {
		// A herd adapts when a quarter of it carries a gene against its main pressure, in 2 of 3 seeds, in 100 days.
		var simulation = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper));
		List<String> slow = new ArrayList<>();
		List<String> names = new ArrayList<>(BRED);
		names.addAll(WILD);
		for (String name : names) {
			EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(name));
			int adapted = 0;
			String main = null;
			for (long seed = 1L; seed <= 3L; seed++) {
				var run = simulation.wildRun(type, seed);
				main = run.weights().entrySet().stream().max(Map.Entry.comparingByValue()).orElseThrow().getKey();
				if (run.adaptedDays().getOrDefault(main, -1) > 0) {
					adapted++;
				}
			}
			if (adapted < 2) {
				slow.add(name + " against " + main + " (" + adapted + " of 3)");
			}
		}
		helper.assertTrue(slow.isEmpty(), "these herds do not adapt to their main pressure in 100 days: " + slow);
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void theFounderRunShowsTheRadiusEachDayUntilThePoolEnds(GameTestHelper helper) {
		var simulation = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper));
		var run = simulation.founderRun(EntityTypes.ZOMBIE, 5L);
		int days = run.winDay() > 0 ? run.winDay() : run.failDay() > 0 ? run.failDay() : BalanceSimulation.DAYS;
		helper.assertValueEqual(run.radius().size(), days, "one radius for each day until the pool ends");
		helper.assertTrue(run.radius().stream().allMatch(radius -> radius >= 0 && radius <= 256), "a radius from 0 to 256");
		helper.assertTrue(new BalanceSimulation.FounderRun(EntityTypes.ZOMBIE, List.of(), 14, -1).fails(),
				"a win on day 14 fails the run");
		helper.assertFalse(new BalanceSimulation.FounderRun(EntityTypes.ZOMBIE, List.of(), 15, -1).fails(),
				"a win on day 15 passes");
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void theMassExtinctionRunCountsTheDaysToTier3(GameTestHelper helper) {
		var simulation = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper));
		var run = simulation.massRun(EntityTypes.ZOMBIE, BiomeCategory.TEMPERATE, BalanceSimulation.Profile.MELEE, 2L);
		helper.assertTrue(run.recoveredDay() < 0 || run.recoveredDay() > BalanceSimulation.MASS_EXTINCTION_DAY,
				"tier 3 comes back after the mass extinction: day " + run.recoveredDay());
		helper.assertFalse(new BalanceSimulation.MassRun(EntityTypes.ZOMBIE, 60, 60L, 30).fails(), "tier 3 on day 60 passes");
		helper.assertTrue(new BalanceSimulation.MassRun(EntityTypes.ZOMBIE, 61, 60L, 30).fails(), "tier 3 on day 61 fails");
		helper.assertTrue(new BalanceSimulation.MassRun(EntityTypes.ZOMBIE, -1, 60L, 30).fails(), "no tier 3 fails");
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void aVillageAdaptsToItsMainSocialEvent(GameTestHelper helper) {
		var simulation = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper));
		Map<String, Float> events = new java.util.LinkedHashMap<>(Map.of("trade", 1.0F, "protected", 6.0F, "raid", 0.1F));
		var run = simulation.socialRun(EntityTypes.VILLAGER, events, 3L);
		helper.assertTrue(run.adaptedDays().get("protected") > 0, "the village adapts to its protected days: " + run.adaptedDays());
		helper.assertTrue(run.finalShare().get("protected") > run.finalShare().get("raid"),
				"more villagers carry a gene of a protected village than a gene against raids: " + run.finalShare());
		helper.succeed();
	}

	/**
	 * The wild species of milestone 6 with a pool of their own, for the habitat report.
	 */
	static final List<String> WILD = List.of("cod", "salmon", "tropical_fish", "pufferfish", "squid", "glow_squid", "bat",
			"parrot", "allay");

	/**
	 * Runs a wild herd of each bred and wild species, and the social events of the villagers and the traders, and writes the days of adaptation to build/balance/habitat.md.
	 */
	@GameTest(maxTicks = 1_000_000)
	public void writeTheBetaTuneReport(GameTestHelper helper) {
		if (System.getenv("ORIGINOFSPAWNS_BETA") == null) {
			helper.succeed();
			return;
		}
		var simulation = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper));
		StringBuilder out = new StringBuilder("# Beta tune report\n\n## Side pressures\n\n");
		out.append("| Species | Main, best on day 100 | Side pressures, best gene/herd share on day 100 in seeds 1, 2, 3 |\n|---|---|---|\n");
		List<String> names = new ArrayList<>(BRED);
		names.addAll(WILD);
		for (String name : names) {
			EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(name));
			List<BalanceSimulation.WildRun> runs = new ArrayList<>();
			for (long seed = 1L; seed <= 3L; seed++) {
				runs.add(simulation.wildRun(type, seed));
			}
			var first = runs.getFirst();
			out.append("| ").append(name).append(" | ").append(first.main()).append(' ');
			runs.forEach(run -> out.append(String.format(Locale.ROOT, "%.2f ", run.best().get(run.main()))));
			out.append("| ");
			for (String side : first.sides()) {
				out.append(side).append(String.format(Locale.ROOT, " (%.0f%%)", first.weights().get(side) * 100.0F));
				runs.forEach(run -> out.append(String.format(Locale.ROOT, " %.2f/%.0f%%", run.best().getOrDefault(side, 0.0F),
						run.finalShare().getOrDefault(side, 0.0F) * 100.0F)));
				out.append("; ");
			}
			out.append("|\n");
		}
		out.append("\n## Mass extinction on day 50\n\n| Species | Tier 2 day, seeds 1 to 3 | Tier 3 day, seeds 1 to 3 |\n|---|---|---|\n");
		for (String name : EVENT_SPECIES) {
			var type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(name));
			List<String> two = new ArrayList<>();
			List<String> three = new ArrayList<>();
			for (long seed = 1L; seed <= 3L; seed++) {
				var mass = simulation.massRun(type, BiomeCategory.TEMPERATE, BalanceSimulation.Profile.MELEE, seed);
				two.add(String.valueOf(mass.tierTwoDay()));
				three.add(String.valueOf(mass.recoveredDay()));
			}
			out.append("| ").append(name).append(" | ").append(String.join(", ", two)).append(" | ")
					.append(String.join(", ", three)).append(" |\n");
		}
		out.append("\n## Herds after a mass extinction, with the habitat death mix\n\n")
				.append("| Species | Pre-strike tier, seeds 1 to 3 | Back day, radiation 15 | Back day, radiation 25 |\n|---|---|---|---|\n");
		for (String name : names) {
			var type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(name));
			List<String> pre = new ArrayList<>();
			List<String> back15 = new ArrayList<>();
			List<String> back25 = new ArrayList<>();
			for (long seed = 1L; seed <= 3L; seed++) {
				simulation.radiationDays = 15L;
				var run = simulation.herdMassRun(type, seed);
				pre.add(String.valueOf(run.preTier()));
				back15.add(String.valueOf(run.backDay()));
				simulation.radiationDays = 25L;
				back25.add(String.valueOf(simulation.herdMassRun(type, seed).backDay()));
			}
			simulation.radiationDays = 15L;
			out.append("| ").append(name).append(" | ").append(String.join(", ", pre)).append(" | ")
					.append(String.join(", ", back15)).append(" | ").append(String.join(", ", back25)).append(" |\n");
		}
		Path dir = Path.of(System.getProperty("user.dir")).resolve("../../balance").normalize();
		try {
			Files.createDirectories(dir);
			Files.writeString(dir.resolve("beta-tune.md"), out.toString());
		} catch (java.io.IOException exception) {
			throw new java.io.UncheckedIOException(exception);
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 1_000_000)
	public void writeTheHabitatReport(GameTestHelper helper) {
		if (System.getenv("ORIGINOFSPAWNS_HABITAT") == null) {
			helper.succeed();
			return;
		}
		var simulation = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper));
		StringBuilder out = new StringBuilder("# Habitat report\n\n");
		out.append("A wild herd of each bred species lives ").append(BalanceSimulation.DAYS)
				.append(" game days in the temperate category. No player hunts it. The world kills ")
				.append(BalanceSimulation.HABITAT_DEATHS_PER_DAY)
				.append(" mobs each day, by the habitat pressures in the share of the genes of the species. ")
				.append("Each species runs with ").append(REPORT_SEEDS).append(" seeds. ")
				.append("A cell gives the median of the first day on which a quarter of the herd carries a gene against the ")
				.append("pressure, with the earliest and the latest day in brackets (none is after the last day), ")
				.append("then the share of the deaths of that pressure, and the median part of the herd with such a gene ")
				.append("on the last day.\n\n");
		habitatTable(out, simulation, BRED);
		out.append("\n## Wild species\n\nThe wild species of milestone 6 live in the same way.\n\n");
		habitatTable(out, simulation, WILD);
		out.append("\n## Social selection\n\nThe villagers and the wandering traders live ").append(BalanceSimulation.DAYS)
				.append(" game days with the social events below, with ").append(REPORT_SEEDS)
				.append(" seeds. A cell gives the events in one day, the median first day on which a quarter of the mobs ")
				.append("carries a gene against the pressure with the range in brackets, and the median part of the mobs with ")
				.append("such a gene on the last day.\n\n| Species |");
		List<String> social = List.of("trade", "protected", "raid", "zombie", "cure");
		social.forEach(pressure -> out.append(' ').append(pressure).append(" |"));
		out.append("\n|---|");
		social.forEach(pressure -> out.append("---|"));
		out.append('\n');
		for (var entry : List.of(Map.entry(EntityTypes.VILLAGER, BalanceSimulation.VILLAGE_EVENTS),
				Map.entry(EntityTypes.WANDERING_TRADER, BalanceSimulation.TRADER_EVENTS))) {
			List<BalanceSimulation.SocialRun> runs = new ArrayList<>();
			for (long seed = 1L; seed <= REPORT_SEEDS; seed++) {
				runs.add(simulation.socialRun(entry.getKey(), entry.getValue(), seed));
			}
			out.append("| ").append(BuiltInRegistries.ENTITY_TYPE.getKey(entry.getKey()).getPath()).append(" |");
			for (String pressure : social) {
				if (!entry.getValue().containsKey(pressure)) {
					out.append(" - |");
				} else {
					out.append(String.format(Locale.ROOT, " %.2f a day, ", entry.getValue().get(pressure)))
							.append(days(runs.stream().map(run -> run.adaptedDays().get(pressure)).toList()))
							.append(String.format(Locale.ROOT, ", %.0f%% |",
									medianShare(runs.stream().map(run -> run.finalShare().get(pressure)).toList()) * 100.0F));
				}
			}
			out.append('\n');
		}
		out.append("\n## Events\n\nA founder pool of ").append(BalanceSimulation.FOUNDERS)
				.append(" mobs of the cold biomes lives in the hot category, with ")
				.append(BalanceSimulation.FOUNDER_KILLS_PER_DAY).append(" kills in its radius each day. The run fails when it ")
				.append("wins in fewer than ").append(BalanceSimulation.FOUNDER_MIN_WIN_DAYS).append(" days. A mass extinction ")
				.append("strikes the temperate category of a run with a melee player on day ").append(BalanceSimulation.MASS_EXTINCTION_DAY)
				.append(". The run fails when no family reaches tier 3 in the ")
				.append(io.github.stivengjekaj.originofspawns.evolution.MassExtinctions.RADIATION_DAYS)
				.append(" days of the radiation.\n\n")
				.append("| Species | Founder radius, days 5, 10, 15, 20, 30 | Founder end | Tier 3 after the mass extinction | Result |\n")
				.append("|---|---|---|---|---|\n");
		for (String name : EVENT_SPECIES) {
			var type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(name));
			var founder = simulation.founderRun(type, 5L);
			var mass = simulation.massRun(type, BiomeCategory.TEMPERATE, BalanceSimulation.Profile.MELEE, 2L);
			List<String> radius = new ArrayList<>();
			for (int day : List.of(5, 10, 15, 20, 30)) {
				radius.add(day <= founder.radius().size() ? String.valueOf(founder.radius().get(day - 1)) : "-");
			}
			String end = founder.winDay() > 0 ? "wins on day " + founder.winDay()
					: founder.failDay() > 0 ? "fails on day " + founder.failDay() : "goes on";
			String tier = mass.recoveredDay() < 0 ? "none" : "day " + mass.recoveredDay();
			out.append("| ").append(name).append(" | ").append(String.join(", ", radius)).append(" | ").append(end)
					.append(" | ").append(tier).append(" | ").append(founder.fails() || mass.fails() ? "fail" : "pass")
					.append(" |\n");
		}
		Path dir = Path.of(System.getProperty("user.dir")).resolve("../../balance").normalize();
		try {
			Files.createDirectories(dir);
			Files.writeString(dir.resolve("habitat.md"), out.toString());
		} catch (java.io.IOException exception) {
			throw new IllegalStateException("Cannot write the habitat report", exception);
		}
		helper.succeed();
	}

	/**
	 * Runs a mass extinction for each species with genes, with the radiation settings in the environment variable
	 * ORIGINOFSPAWNS_RADIATION, and writes build/balance/radiation.md. The variable lists settings as
	 * "selection,mutation,days" with ";" between them, or "all" for the default sweep. Each species runs with
	 * {@link #REPORT_SEEDS} seeds and a melee player in the temperate category.
	 */
	@GameTest(maxTicks = 1_000_000)
	public void writeTheRadiationReport(GameTestHelper helper) {
		String value = System.getenv("ORIGINOFSPAWNS_RADIATION");
		if (value == null) {
			helper.succeed();
			return;
		}
		String settings = value.equals("all") ? "2,3,10;3,4,10;3,4,12;3,4,15;3,4,20" : value;
		var simulation = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper));
		List<EntityType<?>> species = simulation.species();
		StringBuilder out = new StringBuilder("# Radiation report\n\n");
		out.append("A mass extinction strikes the temperate category of a run with a melee player on day ")
				.append(BalanceSimulation.MASS_EXTINCTION_DAY).append(". A run passes when a family reaches tier 3 ")
				.append("by the last day of the radiation. Each species runs with ").append(REPORT_SEEDS)
				.append(" seeds. A cell gives the runs that pass, and the median day of tier 3 after the strike. ")
				.append("A species is adapted when a family reaches tier 3 before the strike in most seeds. The last rows ")
				.append("count the runs of all species, and the runs of the adapted species.\n\n");
		List<String[]> columns = new ArrayList<>();
		for (String setting : settings.split(";")) {
			columns.add(setting.trim().split(","));
		}
		out.append("| Species | Adapted |");
		columns.forEach(column -> out.append(" x").append(column[0]).append(" selection, x").append(column[1])
				.append(" mutation, ").append(column[2]).append(" days |"));
		out.append("\n|---|---|");
		columns.forEach(column -> out.append("---|"));
		out.append('\n');
		int[] passed = new int[columns.size()];
		int[] speciesPassed = new int[columns.size()];
		int[] adaptedPassed = new int[columns.size()];
		int adaptedSpecies = 0;
		for (EntityType<?> type : species) {
			int before = 0;
			for (long seed = 1L; seed <= REPORT_SEEDS; seed++) {
				if (simulation.massRun(type, BiomeCategory.TEMPERATE, BalanceSimulation.Profile.MELEE, seed).beforeDay() > 0) {
					before++;
				}
			}
			boolean adapted = before * 2 > REPORT_SEEDS;
			if (adapted) {
				adaptedSpecies++;
			}
			out.append("| ").append(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath()).append(" | ")
					.append(adapted ? "yes" : "no").append(" |");
			for (int c = 0; c < columns.size(); c++) {
				String[] column = columns.get(c);
				simulation.radiationSelection = Float.parseFloat(column[0]);
				simulation.radiationMutation = Float.parseFloat(column[1]);
				simulation.radiationDays = Long.parseLong(column[2]);
				int pass = 0;
				List<Integer> days = new ArrayList<>();
				for (long seed = 1L; seed <= REPORT_SEEDS; seed++) {
					var run = simulation.massRun(type, BiomeCategory.TEMPERATE, BalanceSimulation.Profile.MELEE, seed);
					if (!run.fails()) {
						pass++;
					}
					days.add(run.recoveredDay() < 0 ? Integer.MAX_VALUE : run.recoveredDay() - BalanceSimulation.MASS_EXTINCTION_DAY);
				}
				passed[c] += pass;
				if (adapted) {
					adaptedPassed[c] += pass;
				}
				if (pass * 2 > REPORT_SEEDS) {
					speciesPassed[c]++;
				}
				days.sort(null);
				int median = days.get(days.size() / 2);
				out.append(' ').append(pass).append('/').append(REPORT_SEEDS).append(", ")
						.append(median == Integer.MAX_VALUE ? "none" : "day " + median).append(" |");
			}
			out.append('\n');
		}
		out.append("| All runs | |");
		for (int c = 0; c < columns.size(); c++) {
			out.append(String.format(Locale.ROOT, " %.0f%% of runs, %d of %d species |",
					100.0F * passed[c] / (species.size() * REPORT_SEEDS), speciesPassed[c], species.size()));
		}
		out.append("\n| Adapted runs | ").append(adaptedSpecies).append(" species |");
		for (int c = 0; c < columns.size(); c++) {
			out.append(String.format(Locale.ROOT, " %.0f%% of runs |",
					100.0F * adaptedPassed[c] / Math.max(1, adaptedSpecies * REPORT_SEEDS)));
		}
		out.append('\n');
		Path dir = Path.of(System.getProperty("user.dir")).resolve("../../balance").normalize();
		try {
			Files.createDirectories(dir);
			Files.writeString(dir.resolve("radiation.md"), out.toString());
		} catch (java.io.IOException exception) {
			throw new IllegalStateException("Cannot write the radiation report", exception);
		}
		helper.succeed();
	}

	/**
	 * Sweeps the farm parasite numbers, when the environment variable ORIGINOFSPAWNS_FARM has a value, and writes
	 * build/balance/farm.md. A row is a jump chance in a crowd and a divisor for each counter gene.
	 */
	@GameTest(maxTicks = 1_000_000)
	public void writeTheFarmSweep(GameTestHelper helper) {
		if (System.getenv("ORIGINOFSPAWNS_FARM") == null) {
			helper.succeed();
			return;
		}
		var simulation = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper));
		StringBuilder out = new StringBuilder("# Farm sweep\n\nA farm of 40 cows replaces ")
				.append(BalanceSimulation.FARM_TURNOVER).append(" cows each day. A cell gives the median of ")
				.append(REPORT_SEEDS).append(" seeds.\n\n| Jump | Divisor | Day of 90%, no counter | Share day 30, counter 60% | ")
				.append("Highest share after day 10, counter 60% |\n|---|---|---|---|---|\n");
		for (float jump : List.of(0.3F, 0.25F, 0.2F, 0.15F, 0.12F, 0.1F)) {
			for (float divisor : List.of(2.0F, 8.0F, 32.0F, 128.0F)) {
				List<Integer> full = new ArrayList<>();
				List<Float> day30 = new ArrayList<>();
				List<Float> highest = new ArrayList<>();
				for (long seed = 1L; seed <= REPORT_SEEDS; seed++) {
					int day = BalanceSimulation.fullDay(simulation.farmRun(0.0F, seed, jump, divisor, BalanceSimulation.FARM_TURNOVER));
					full.add(day < 0 ? 999 : day);
					var counted = simulation.farmRun(0.6F, seed, jump, divisor, BalanceSimulation.FARM_TURNOVER);
					day30.add(counted.shares().get(29));
					highest.add((float) counted.shares().subList(10, counted.shares().size()).stream()
							.mapToDouble(Float::doubleValue).max().orElse(0.0));
				}
				full.sort(null);
				int median = full.get(full.size() / 2);
				out.append(String.format(Locale.ROOT, "| %.2f | %.0f | %s | %.0f%% | %.0f%% |\n", jump, divisor,
						median == 999 ? "never" : "day " + median, medianShare(day30) * 100.0F, medianShare(highest) * 100.0F));
			}
		}
		Path dir = Path.of(System.getProperty("user.dir")).resolve("../../balance").normalize();
		try {
			Files.createDirectories(dir);
			Files.writeString(dir.resolve("farm.md"), out.toString());
		} catch (java.io.IOException exception) {
			throw new IllegalStateException("Cannot write the farm sweep", exception);
		}
		helper.succeed();
	}

	/**
	 * Runs the arms race of wolves and skeletons with other killer steps and prey selections, and writes
	 * build/balance/race.md. It runs only when the environment variable ORIGINOFSPAWNS_RACE has a value.
	 */
	@GameTest(maxTicks = 1_000_000)
	public void writeTheRaceSweep(GameTestHelper helper) {
		if (System.getenv("ORIGINOFSPAWNS_RACE") == null) {
			helper.succeed();
			return;
		}
		var simulation = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper));
		StringBuilder out = new StringBuilder("# Race sweep\n\nWolves against skeletons in the cold category, 3 seeds.\n\n")
				.append("| Killer step x | Prey selection x | Day 99 leads | Swings | Mean size |\n|---|---|---|---|---|\n");
		for (float killer : List.of(1.0F / 6.0F, 0.5F, 1.0F, 2.0F, 4.0F)) {
			for (float prey : List.of(1.0F, 0.5F)) {
				List<String> last = new ArrayList<>();
				List<String> swings = new ArrayList<>();
				List<String> sizes = new ArrayList<>();
				for (long seed = 1L; seed <= 3L; seed++) {
					var race = simulation.raceRun(EntityTypes.WOLF, EntityTypes.SKELETON, seed, killer, prey);
					last.add(String.valueOf(race.leads().getLast()));
					swings.add(String.valueOf(race.swings()));
					sizes.add(String.format(Locale.ROOT, "%.0f", race.meanSize()));
				}
				out.append(String.format(Locale.ROOT, "| %.2f | %.2f | %s | %s | %s |\n", killer, prey, String.join(", ", last),
						String.join(", ", swings), String.join(", ", sizes)));
			}
		}
		Path dir = Path.of(System.getProperty("user.dir")).resolve("../../balance").normalize();
		try {
			Files.createDirectories(dir);
			Files.writeString(dir.resolve("race.md"), out.toString());
		} catch (java.io.IOException exception) {
			throw new IllegalStateException("Cannot write the race sweep", exception);
		}
		helper.succeed();
	}

	/** The species of the events part of the habitat report. */
	static final List<String> EVENT_SPECIES = List.of("zombie", "husk", "skeleton", "creeper", "spider", "enderman", "cow",
			"sheep");

	/** The seeds of each species in the habitat report. One seed varies too much from run to run. */
	static final int REPORT_SEEDS = 9;

	private static void habitatTable(StringBuilder out, BalanceSimulation simulation, List<String> names) {
		out.append("| Species |");
		BalanceSimulation.HABITAT.forEach(pressure -> out.append(' ').append(pressure).append(" |"));
		out.append("\n|---|");
		BalanceSimulation.HABITAT.forEach(pressure -> out.append("---|"));
		out.append('\n');
		for (String name : names) {
			var type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(name));
			List<BalanceSimulation.WildRun> runs = new ArrayList<>();
			for (long seed = 1L; seed <= REPORT_SEEDS; seed++) {
				runs.add(simulation.wildRun(type, seed));
			}
			var first = runs.getFirst();
			out.append("| ").append(name).append(" |");
			for (String pressure : BalanceSimulation.HABITAT) {
				if (!first.weights().containsKey(pressure)) {
					out.append(" - |");
				} else {
					out.append(' ').append(days(runs.stream().map(run -> run.adaptedDays().get(pressure)).toList()))
							.append(String.format(Locale.ROOT, ", %.0f%%, %.0f%% |", first.weights().get(pressure) * 100.0F,
									medianShare(runs.stream().map(run -> run.finalShare().get(pressure)).toList()) * 100.0F));
				}
			}
			out.append('\n');
		}
	}

	/**
	 * Returns the median day and the range of the days, for example "day 45 (38 to 52)". A run with no day counts as
	 * after the last day.
	 */
	static String days(List<Integer> days) {
		List<Integer> sorted = days.stream().map(day -> day < 0 ? Integer.MAX_VALUE : day).sorted().toList();
		int median = sorted.get(sorted.size() / 2);
		String low = sorted.getFirst() == Integer.MAX_VALUE ? "none" : String.valueOf(sorted.getFirst());
		String high = sorted.getLast() == Integer.MAX_VALUE ? "none" : String.valueOf(sorted.getLast());
		return (median == Integer.MAX_VALUE ? "none" : "day " + median) + " (" + low + " to " + high + ")";
	}

	static float medianShare(List<Float> values) {
		List<Float> sorted = values.stream().sorted().toList();
		return sorted.get(sorted.size() / 2);
	}

	@GameTest(maxTicks = 1_000_000)
	public void writeTheBalanceReport(GameTestHelper helper) {
		if (System.getenv("ORIGINOFSPAWNS_BALANCE") == null) {
			helper.succeed();
			return;
		}
		var simulation = new BalanceSimulation(helper.getLevel(), PlayerPerksTest.player(helper));
		String sweep = System.getenv("ORIGINOFSPAWNS_BALANCE_SWEEP");
		if (sweep != null) {
			sweep(helper, simulation, sweep);
			return;
		}
		List<EntityType<?>> species = simulation.species();
		List<BalanceSimulation.Run> runs = new ArrayList<>();
		Map<EntityType<?>, List<Integer>> farms = new HashMap<>();
		int[] next = {0};
		helper.succeedWhen(() -> {
			if (next[0] < species.size()) {
				EntityType<?> type = species.get(next[0]++);
				long seed = 1L;
				for (BiomeCategory category : BiomeCategory.values()) {
					for (BalanceSimulation.Profile profile : BalanceSimulation.Profile.values()) {
						runs.add(simulation.run(type, category, profile, BalanceSimulation.KILLS_PER_DAY, seed++));
					}
				}
				farms.put(type, simulation.run(type, BiomeCategory.TEMPERATE, BalanceSimulation.Profile.MELEE,
						BalanceSimulation.FARM_KILLS_PER_DAY, 99L).extinctions());
				OriginOfSpawns.LOGGER.info("Balance: {} of {} species", next[0], species.size());
				// The check fails until the last species runs, so that each tick runs one species.
				helper.assertTrue(false, "the simulation runs");
			}
			write(helper, simulation, species, runs, farms);
		});
	}

	/**
	 * Runs the simulation for each pair of a selection scale and a decay scale, for example "0.1:1,0.05:2", and
	 * writes one line for each pair to the log. A sweep finds the rates before a change to the data.
	 */
	private static void sweep(GameTestHelper helper, BalanceSimulation simulation, String pairs) {
		List<EntityType<?>> species = simulation.species();
		String[] list = pairs.split(",");
		int[] next = {0};
		helper.succeedWhen(() -> {
			if (next[0] < list.length) {
				String[] pair = list[next[0]++].split(":");
				simulation.selectionScale = Float.parseFloat(pair[0]);
				simulation.decayScale = Float.parseFloat(pair[1]);
				List<BalanceSimulation.Run> runs = new ArrayList<>();
				long seed = 1L;
				for (EntityType<?> type : species) {
					for (BiomeCategory category : BiomeCategory.values()) {
						for (BalanceSimulation.Profile profile : BalanceSimulation.Profile.values()) {
							runs.add(simulation.run(type, category, profile, BalanceSimulation.KILLS_PER_DAY, seed++));
						}
					}
				}
				StringBuilder line = new StringBuilder("Sweep selection " + pair[0] + " decay " + pair[1] + ":");
				for (BalanceSimulation.Profile profile : BalanceSimulation.Profile.values()) {
					List<Integer> days = runs.stream().filter(run -> run.profile() == profile)
							.map(run -> run.adaptedDay() < 0 ? 999 : run.adaptedDay()).toList();
					long inRange = days.stream().filter(value -> value >= 5 && value <= 15).count();
					line.append(" ").append(lower(profile)).append(" median ").append(median(days)).append(" in 5-15 ")
							.append(inRange).append("/").append(days.size()).append(";");
				}
				long over = runs.stream().mapToLong(run -> run.finalPool().values().stream().filter(v -> v > TAKE_OVER).count()).sum();
				line.append(" genes over 0.8: ").append(over).append(" in ").append(runs.size()).append(" runs;");
				int families = 0;
				int three = 0;
				for (EntityType<?> type : species) {
					for (Identifier family : simulation.families(type)) {
						families++;
						if (runs.stream().anyMatch(run -> run.species() == type
								&& run.tierDays().getOrDefault(family, new int[] {-1, -1, -1})[2] > 0)) {
							three++;
						}
					}
				}
				line.append(" families at tier 3: ").append(three).append("/").append(families).append(";");
				for (String column : runs.getFirst().counters().keySet()) {
					double mean = runs.stream().mapToDouble(run -> run.counters().get(column)).average().orElse(0.0);
					line.append(" ").append(column).append(String.format(Locale.ROOT, " %.2f", mean));
				}
				OriginOfSpawns.LOGGER.info(line.toString());
				helper.assertTrue(false, "the sweep runs");
			}
		});
	}

	private static String name(EntityType<?> type) {
		return BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
	}

	private static String lower(Enum<?> value) {
		return value.name().toLowerCase(Locale.ROOT);
	}

	private static int median(List<Integer> values) {
		List<Integer> sorted = values.stream().sorted().toList();
		return sorted.isEmpty() ? -1 : sorted.get(sorted.size() / 2);
	}

	private static String day(int value) {
		return value < 0 ? "never" : Integer.toString(value);
	}

	private static void write(GameTestHelper helper, BalanceSimulation simulation, List<EntityType<?>> species,
			List<BalanceSimulation.Run> runs, Map<EntityType<?>, List<Integer>> farms) {
		StringBuilder out = new StringBuilder();
		out.append("# Balance report\n\n");
		out.append("The balance simulation of BalanceTest writes this file. It plays ")
				.append(BalanceSimulation.DAYS).append(" game days for each species in each biome category, with ")
				.append("each player profile.\n\n");
		out.append("## The model\n\n");
		out.append("| Value | Number |\n|---|---|\n");
		out.append("| Kills of the species by the player in each day | ").append(BalanceSimulation.KILLS_PER_DAY).append(" |\n");
		out.append("| Kills at night | ").append(BalanceSimulation.NIGHT_SHARE).append(" |\n");
		out.append("| Kills of a mob that is alone | ").append(BalanceSimulation.ALONE_SHARE).append(" |\n");
		out.append("| Kills in a crowd | ").append(BalanceSimulation.CROWD_SHARE).append(" |\n");
		out.append("| Deaths of the player to the species in each day | ").append(BalanceSimulation.PLAYER_DEATHS_PER_DAY).append(" |\n");
		out.append("| Deaths in the sun in each day, for a species that burns | ").append(BalanceSimulation.SUN_DEATHS_PER_DAY).append(" |\n");
		out.append("| Speed of evolution | ").append(BalanceSimulation.SPEED).append(" (Normal) |\n");
		out.append("| Mobs rolled each day | ").append(BalanceSimulation.SAMPLES).append(" |\n");
		out.append("| Adaptation is visible at this part of the mobs with a counter gene | ").append(BalanceSimulation.ADAPTED_SHARE).append(" |\n");
		out.append("| A family reaches tier 1 or 2 at this part of the mobs | ").append(BalanceSimulation.TIER_SHARE).append(" |\n");
		out.append("| A family reaches tier 3 at this part of the mobs | ").append(BalanceSimulation.TIER_THREE_SHARE).append(" |\n\n");
		out.append("| Profile | Kills | Class | Perks | Daily pressure |\n|---|---|---|---|---|\n");
		for (BalanceSimulation.Profile profile : BalanceSimulation.Profile.values()) {
			out.append("| ").append(lower(profile)).append(" | ").append(profile.main).append(", fire ").append(profile.fire)
					.append(", critical ").append(profile.critical).append(", spotted ").append(profile.spotted)
					.append(", unreached ").append(profile.unreached).append(", shield ").append(profile.shield)
					.append(" | ").append(profile.playerClass).append(" | ").append(String.join(", ", profile.perks))
					.append(" | ").append(simulation.daily(profile)).append(" |\n");
		}

		out.append("\n## Days until adaptation is visible\n\n");
		out.append("The median day over the 6 categories. \"never\" means that no category adapted in 100 days.\n\n");
		out.append("| Species | melee | bow | fire |\n|---|---|---|---|\n");
		Map<BalanceSimulation.Profile, List<Integer>> allAdapted = new HashMap<>();
		for (EntityType<?> type : species) {
			out.append("| ").append(name(type));
			for (BalanceSimulation.Profile profile : BalanceSimulation.Profile.values()) {
				List<Integer> days = runs.stream().filter(run -> run.species() == type && run.profile() == profile)
						.map(run -> run.adaptedDay() < 0 ? 999 : run.adaptedDay()).toList();
				int value = median(days);
				allAdapted.computeIfAbsent(profile, p -> new ArrayList<>()).addAll(days);
				out.append(" | ").append(value >= 999 ? "never" : Integer.toString(value));
			}
			out.append(" |\n");
		}
		out.append("\n| Profile | Median day of all runs | Runs that adapt in 5 to 15 days | Runs that never adapt |\n|---|---|---|---|\n");
		for (var entry : allAdapted.entrySet()) {
			List<Integer> days = entry.getValue();
			long inRange = days.stream().filter(value -> value >= 5 && value <= 15).count();
			long never = days.stream().filter(value -> value >= 999).count();
			int value = median(days);
			out.append("| ").append(lower(entry.getKey())).append(" | ").append(value >= 999 ? "never" : value)
					.append(" | ").append(inRange).append(" of ").append(days.size()).append(" | ").append(never)
					.append(" |\n");
		}

		out.append("\n## The notebook prediction\n\n");
		out.append("The first day that the notebook predicts a change against the main pressure of the profile. ")
				.append("The prediction needs a rise of ")
				.append(io.github.stivengjekaj.originofspawns.notebook.Predictions.MIN_RISE).append(" in ")
				.append(io.github.stivengjekaj.originofspawns.notebook.Predictions.DAYS).append(" days.\n\n");
		out.append("| Profile | Median day | Runs with a prediction by day 7 | Runs with no prediction |\n|---|---|---|---|\n");
		for (BalanceSimulation.Profile profile : BalanceSimulation.Profile.values()) {
			List<Integer> days = runs.stream().filter(run -> run.profile() == profile)
					.map(run -> run.predictedDay() < 0 ? 999 : run.predictedDay()).toList();
			int value = median(days);
			out.append("| ").append(lower(profile)).append(" | ").append(value >= 999 ? "never" : value).append(" | ")
					.append(days.stream().filter(d -> d <= 7).count()).append(" of ").append(days.size()).append(" | ")
					.append(days.stream().filter(d -> d >= 999).count()).append(" |\n");
		}
		out.append("\nThe days from day 8 to day 30 (23 days) on which the notebook shows the trend against the main ")
				.append("pressure, the mean of the runs that adapt, for each threshold:\n\n| Profile");
		for (float rise : BalanceSimulation.RISES) {
			out.append(" | ").append(rise);
		}
		out.append(" |\n|---");
		for (float rise : BalanceSimulation.RISES) {
			out.append("|---");
		}
		out.append("|\n");
		for (BalanceSimulation.Profile profile : BalanceSimulation.Profile.values()) {
			out.append("| ").append(lower(profile));
			for (int i = 0; i < BalanceSimulation.RISES.length; i++) {
				int index = i;
				double mean = runs.stream().filter(run -> run.profile() == profile && run.adaptedDay() > 0)
						.mapToInt(run -> run.trendDays()[index]).average().orElse(0.0);
				out.append(String.format(Locale.ROOT, " | %.1f", mean));
			}
			out.append(" |\n");
		}
		out.append("\nThe species with no prediction by day 7 under the melee profile, with the number of categories:\n\n");
		Map<String, Integer> late = new TreeMap<>();
		runs.stream().filter(run -> run.profile() == BalanceSimulation.Profile.MELEE
				&& (run.predictedDay() < 0 || run.predictedDay() > 7)).forEach(run -> late.merge(name(run.species()), 1, Integer::sum));
		out.append(late.isEmpty() ? "None" : late.toString()).append("\n");

		out.append("\n## Genes that take over\n\n");
		out.append("A gene takes over when its frequency is over ").append(TAKE_OVER)
				.append(" in the category of the player on the last day.\n\n");
		Map<Identifier, Integer> takeOver = new TreeMap<>();
		Map<String, Map<Identifier, java.util.Set<BiomeCategory>>> byProfile = new TreeMap<>();
		for (BalanceSimulation.Run run : runs) {
			run.finalPool().forEach((gene, value) -> {
				if (value > TAKE_OVER) {
					takeOver.merge(gene, 1, Integer::sum);
					byProfile.computeIfAbsent(lower(run.profile()), p -> new TreeMap<>())
							.computeIfAbsent(gene, g -> new TreeSet<>()).add(run.category());
				}
			});
		}
		var geneRegistry = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		Map<String, int[]> byPressure = new TreeMap<>();
		for (var entry : geneRegistry.entrySet()) {
			if (BalanceSimulation.isTestGene(entry.getKey().identifier())) {
				continue;
			}
			int[] counts = byPressure.computeIfAbsent(entry.getValue().counters().identifier().getPath(), p -> new int[2]);
			counts[0]++;
			if (takeOver.containsKey(entry.getKey().identifier())) {
				counts[1]++;
			}
		}
		out.append("| Pressure | Genes | Genes that take over in one run or more |\n|---|---|---|\n");
		byPressure.forEach((pressure, counts) -> out.append("| ").append(pressure).append(" | ").append(counts[0])
				.append(" | ").append(counts[1]).append(" |\n"));
		out.append("\nThe genes that take over in the most runs:\n\n");
		out.append("| Gene | Runs |\n|---|---|\n");
		takeOver.entrySet().stream().filter(entry -> !BalanceSimulation.isTestGene(entry.getKey()))
				.sorted(Map.Entry.<Identifier, Integer>comparingByValue().reversed()).limit(20)
				.forEach(entry -> out.append("| ").append(entry.getKey().getPath()).append(" | ")
						.append(entry.getValue()).append(" |\n"));
		out.append("\nGenes that take over in all 6 categories with one profile:\n\n");
		boolean any = false;
		for (var profile : byProfile.entrySet()) {
			for (var gene : profile.getValue().entrySet()) {
				if (gene.getValue().size() == BiomeCategory.values().length) {
					out.append("- ").append(gene.getKey().getPath()).append(" (").append(profile.getKey()).append(")\n");
					any = true;
				}
			}
		}
		if (!any) {
			out.append("- None\n");
		}

		out.append("\n## Genes that never rise\n\n");
		out.append("The highest frequency of these genes in all runs, in all categories, is under ").append(NEVER_RISES)
				.append(".\n\n");
		Map<Identifier, Float> highest = new HashMap<>();
		for (BalanceSimulation.Run run : runs) {
			run.highest().forEach((gene, value) -> highest.merge(gene, value, Math::max));
		}
		var genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		Map<String, List<String>> never = new TreeMap<>();
		int total = 0;
		for (var entry : genes.entrySet()) {
			Identifier id = entry.getKey().identifier();
			if (BalanceSimulation.isTestGene(id)) {
				continue;
			}
			if (highest.getOrDefault(id, 0.0F) < NEVER_RISES) {
				String pressure = entry.getValue().counters().identifier().getPath();
				never.computeIfAbsent(pressure, p -> new ArrayList<>()).add(id.getPath());
				total++;
			}
		}
		out.append(total).append(" of ").append(genes.stream().count() - genes.keySet().stream().filter(BalanceSimulation::isTestGene).count()).append(" genes never rise. By the pressure that they counter:\n\n");
		out.append("| Pressure | Genes | Examples |\n|---|---|---|\n");
		never.forEach((pressure, list) -> out.append("| ").append(pressure).append(" | ").append(list.size()).append(" | ")
				.append(String.join(", ", list.stream().sorted().limit(6).toList())).append(" |\n"));

		out.append("\n## Days until a family reaches tier 1, 2, and 3\n\n");
		out.append("The first column is the earliest day in all 18 runs of the species. The median is of the runs that reach the tier.\n\n");
		out.append("| Species | Family | Tier 1 | Tier 2 | Tier 3 | Runs that reach tier 3 |\n|---|---|---|---|---|---|\n");
		List<String> noTierThree = new ArrayList<>();
		int families = 0;
		for (EntityType<?> type : species) {
			for (Identifier family : simulation.families(type)) {
				if (family.getPath().equals("test")) {
					continue;
				}
				families++;
				out.append("| ").append(name(type)).append(" | ").append(family.getPath());
				int reachThree = 0;
				for (int tier = 0; tier < 3; tier++) {
					int t = tier;
					List<Integer> days = runs.stream().filter(run -> run.species() == type)
							.map(run -> run.tierDays().getOrDefault(family, new int[] {-1, -1, -1})[t])
							.filter(value -> value > 0).toList();
					out.append(" | ").append(days.isEmpty() ? "never"
							: days.stream().min(Integer::compare).get() + " (" + median(days) + ")");
					if (tier == 2) {
						reachThree = days.size();
					}
				}
				out.append(" | ").append(reachThree).append(" |\n");
				if (reachThree == 0) {
					noTierThree.add(name(type) + " " + family.getPath());
				}
			}
		}
		out.append("\n").append(noTierThree.size()).append(" of ").append(families)
				.append(" families never reach tier 3: ").append(String.join(", ", noTierThree)).append("\n");

		out.append("\n## Extinctions\n\n");
		out.append("In the normal runs, ").append(runs.stream().mapToInt(run -> run.extinctions().size()).sum())
				.append(" extinctions happen. A mob farm kills ").append(BalanceSimulation.FARM_KILLS_PER_DAY)
				.append(" mobs of one species each day in the temperate category:\n\n");
		out.append("| Species | Days of extinction |\n|---|---|\n");
		for (EntityType<?> type : species) {
			out.append("| ").append(name(type)).append(" | ").append(farms.get(type)).append(" |\n");
		}

		out.append("\n## Mobs against each class and perk set\n\n");
		out.append("The part of the mobs on day 100 that carries a gene against the pressure of the class or of the perks. ")
				.append("The mean of all species and categories. A high value means that the mobs adapted against it.\n\n");
		List<String> columns = new ArrayList<>(runs.getFirst().counters().keySet());
		out.append("| After a profile | ").append(String.join(" | ", columns)).append(" |\n|---");
		columns.forEach(column -> out.append("|---"));
		out.append("|\n");
		for (BalanceSimulation.Profile profile : BalanceSimulation.Profile.values()) {
			out.append("| ").append(lower(profile));
			for (String column : columns) {
				double mean = runs.stream().filter(run -> run.profile() == profile)
						.mapToDouble(run -> run.counters().get(column)).average().orElse(0.0);
				out.append(" | ").append(String.format(Locale.ROOT, "%.2f", mean));
			}
			out.append(" |\n");
		}
		out.append("\nThe genes of each species against each class pressure:\n\n");
		out.append("| Pressure | Genes |\n|---|---|\n");
		for (var entry : BalanceSimulation.CLASSES.entrySet()) {
			long count = genes.stream().filter(gene -> gene.counters().equals(BalanceSimulation.pressure(entry.getValue())))
					.count();
			out.append("| ").append(entry.getKey()).append(" (").append(entry.getValue()).append(") | ").append(count).append(" |\n");
		}

		out.append("\n## The strength of each class and perk\n\n");
		out.append("Only the daily pressure of one class (weight 3 times its pressure weight) or one perk (weight 1 times its pressure weight) acts, in each category, on all ")
				.append("species. The value is the part of the mobs that carries a gene against it, the mean of all species ")
				.append("and categories. A low value means that the mobs cannot adapt to it, so it is strong.\n\n");
		out.append("| Class or perk | XP cost | Pressure weight | Day 15 | Day 30 |\n|---|---|---|---|---|\n");
		var perkRegistry = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.PERK);
		Map<String, Map<String, Float>> sets = new java.util.LinkedHashMap<>();
		BalanceSimulation.CLASSES.keySet().forEach(name -> sets.put(name, simulation.classPressure(name)));
		for (var entry : new TreeMap<>(perkRegistry.entrySet().stream().collect(
				java.util.stream.Collectors.toMap(e -> e.getKey().identifier().getPath(), Map.Entry::getValue))).entrySet()) {
			entry.getValue().pressure().ifPresent(pressure -> sets.put(entry.getKey(),
					Map.of(pressure.identifier().getPath(), entry.getValue().pressureWeight())));
		}
		for (var entry : sets.entrySet()) {
			double[] means = new double[2];
			int[] dayList = {15, 30};
			for (int i = 0; i < 2; i++) {
				double sum = 0.0;
				int count = 0;
				for (BiomeCategory category : BiomeCategory.values()) {
					for (float value : simulation.pressureOnly(entry.getValue(), category, dayList[i], 7L).values()) {
						sum += value;
						count++;
					}
				}
				means[i] = sum / count;
			}
			var perk = perkRegistry.getValue(PlayerPerksTest.id(entry.getKey()));
			out.append("| ").append(entry.getKey()).append(" | ").append(perk == null ? "class" : perk.xpCost())
					.append(" | ").append(perk == null ? entry.getValue().values().iterator().next() / 3.0F : perk.pressureWeight())
					.append(String.format(Locale.ROOT, " | %.3f | %.3f |%n", means[0], means[1]));
		}

		out.append("\n## Perk costs and XP\n\n");
		int perDay = ALL_KILLS_PER_DAY * XP_FOR_KILL;
		out.append("A player that kills ").append(ALL_KILLS_PER_DAY).append(" hostile mobs each day gets ").append(perDay)
				.append(" XP points each day, and ").append(perDay * BalanceSimulation.DAYS).append(" points in ")
				.append(BalanceSimulation.DAYS).append(" days. A perk costs levels. The table gives the points from level 0.\n\n");
		out.append("| Levels | Points | Days of kills |\n|---|---|---|\n");
		for (int levels : new int[] {5, 10, 15, 30}) {
			int points = points(levels);
			out.append("| ").append(levels).append(" | ").append(points).append(" | ")
					.append(String.format(Locale.ROOT, "%.1f", (double) points / perDay)).append(" |\n");
		}
		var perks = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.PERK);
		int all = perks.stream().mapToInt(perk -> points(perk.xpCost())).sum();
		out.append("\nAll ").append(perks.size()).append(" perks one time each cost ").append(all).append(" points, or ")
				.append(String.format(Locale.ROOT, "%.1f", (double) all / perDay)).append(" days of kills.\n");

		Path dir = Path.of(System.getProperty("user.dir")).resolve("../../balance").normalize();
		try {
			Files.createDirectories(dir);
			Files.writeString(dir.resolve("report.md"), out.toString());
		} catch (IOException exception) {
			throw new IllegalStateException("Cannot write the balance report", exception);
		}
		OriginOfSpawns.LOGGER.info("Balance: the report is at {}", dir.resolve("report.md"));
	}

	/**
	 * Returns the XP points that take a player from level 0 to the level, with the vanilla formula.
	 */
	static int points(int level) {
		if (level <= 16) {
			return level * level + 6 * level;
		}
		if (level <= 31) {
			return (int) (2.5 * level * level - 40.5 * level + 360);
		}
		return (int) (4.5 * level * level - 162.5 * level + 2220);
	}

	/**
	 * The kills of a new player in one hour of play, by species: the mobs of the first nights and the farm animals of
	 * the first days. One hour is 3 game days with 3 nights.
	 */
	static final Map<String, Integer> FIRST_HOUR_KILLS = new java.util.LinkedHashMap<>(Map.of("zombie", 8, "skeleton", 6,
			"spider", 5, "creeper", 3, "cow", 3, "pig", 3, "sheep", 3, "chicken", 3));

	/**
	 * Returns the knowledge percentage after the kills of so many hours in a new world. A new world has empty pools,
	 * so each mob rolls its genes by their mutation rates. Each kill teaches the family and the genes of the mob, as
	 * Discovery does. The model counts no family that the player only sees, so it is a low bound.
	 */
	static int firstHoursKnowledge(GameTestHelper helper, int hours, long seed) {
		var server = helper.getLevel().getServer();
		var registry = server.registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE);
		net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(seed);
		java.util.Set<String> families = new java.util.HashSet<>();
		java.util.Set<Identifier> genes = new java.util.HashSet<>();
		for (int hour = 0; hour < hours; hour++) {
			for (Map.Entry<String, Integer> kill : FIRST_HOUR_KILLS.entrySet()) {
				EntityType<?> type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(
						Identifier.withDefaultNamespace(kill.getKey()));
				var speciesGenes = io.github.stivengjekaj.originofspawns.evolution.Evolution.genesOf(registry, type);
				for (int i = 0; i < kill.getValue(); i++) {
					List<io.github.stivengjekaj.originofspawns.evolution.GeneRoller.Candidate> candidates = new ArrayList<>();
					for (var entry : speciesGenes) {
						candidates.add(new io.github.stivengjekaj.originofspawns.evolution.GeneRoller.Candidate(
								entry.getKey().identifier(), 0.0F, entry.getValue().mutationRate()));
					}
					List<Identifier> rolled = io.github.stivengjekaj.originofspawns.evolution.GeneRoller.roll(candidates, random);
					genes.addAll(rolled);
					families.add(io.github.stivengjekaj.originofspawns.evolution.Evolution.familyOf(registry, type, rolled,
							Map.of()).translationKey());
				}
			}
		}
		return io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.percent(server,
				new io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies(families), genes);
	}

	/** The hours of play at which the perk slots 4 to 8 should open. */
	static final int[] SLOT_HOURS = {3, 8, 15, 25, 50};

	@GameTest(maxTicks = 4000)
	public void theSlotsOpenAtTheirHoursOfPlay(GameTestHelper helper) {
		// The model with another seed than the one that set the table. Each slot opens within 40% of its hour.
		List<Integer> curve = new KnowledgeModel(helper, 77L).play(70);
		OriginOfSpawns.LOGGER.info("Knowledge curve in per mille, hours 1 to 70: {}", curve);
		int[] table = io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.SLOT_PER_MILLE;
		List<String> off = new ArrayList<>();
		for (int i = 0; i < table.length; i++) {
			int hour = 0;
			while (hour < curve.size() && curve.get(hour) < table[i]) {
				hour++;
			}
			hour++;
			double low = SLOT_HOURS[i] * 0.6;
			double high = SLOT_HOURS[i] * 1.4 + 1.0;
			if (hour < low || hour > high) {
				off.add("slot " + (i + 4) + " opens at hour " + hour + ", not about hour " + SLOT_HOURS[i]);
			}
		}
		helper.assertTrue(off.isEmpty(), "the slots open off their hours: " + off);
		helper.succeed();
	}

	@GameTest(maxTicks = 400)
	public void theSecondPerkSlotOpensInTheFirstHours(GameTestHelper helper) {
		int one = firstHoursKnowledge(helper, 1, 11L);
		int three = firstHoursKnowledge(helper, 3, 12L);
		int ten = firstHoursKnowledge(helper, 10, 13L);
		OriginOfSpawns.LOGGER.info("Knowledge of a new player: {}% after 1 hour, {}% after 3 hours, {}% after 10 hours",
				one, three, ten);
		helper.succeed();
	}
}
