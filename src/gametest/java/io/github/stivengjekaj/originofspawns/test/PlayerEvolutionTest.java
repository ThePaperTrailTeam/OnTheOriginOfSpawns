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
	public void theKnowledgePercentageCountsMajorFamiliesAndGenes(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		var families = io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.familyEntries(server);
		var genes = io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.geneEntries(server).stream().sorted().toList();
		// The test data pack adds families of its own, so only the families of the mod count here.
		var perSpecies = families.stream().filter(entry -> entry.family().getNamespace().equals("originofspawns"))
				.collect(java.util.stream.Collectors.groupingBy(
						io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.FamilyEntry::species,
						java.util.stream.Collectors.counting()));
		helper.assertTrue(perSpecies.size() >= 45 && perSpecies.values().stream().allMatch(count -> count == 5L),
				"5 major families for each of the 45 species: " + perSpecies);
		double total = families.size() + genes.size();
		// A known hybrid name makes its two families known. A seen minor name makes its two families seen.
		var found = new io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies(
				java.util.Set.of("family.originofspawns.zombie.horde.and.tank", "family.originofspawns.neutral"),
				java.util.Set.of("family.originofspawns.zombie.stalker.predator"));
		java.util.Map<String, io.github.stivengjekaj.originofspawns.notebook.Knowledge> zombie = new java.util.HashMap<>();
		for (var entry : families) {
			if (entry.species().getPath().equals("zombie")) {
				String name = entry.family().getPath();
				zombie.put(name.substring(name.lastIndexOf('/') + 1),
						io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.knowledge(entry, found));
			}
		}
		var known = io.github.stivengjekaj.originofspawns.notebook.Knowledge.KNOWN;
		var seen = io.github.stivengjekaj.originofspawns.notebook.Knowledge.SEEN;
		var none = io.github.stivengjekaj.originofspawns.notebook.Knowledge.NONE;
		helper.assertValueEqual(zombie, java.util.Map.of("horde", known, "tank", known, "stalker", seen, "predator", seen,
				"blight", none), "the zombie families");
		var knownGenes = java.util.Set.copyOf(genes.subList(0, 200));
		int expected = (int) Math.floor((2 + 2 * 0.5 + 200) / total * 100.0);
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.percent(server, found, knownGenes),
				expected, "2 known families, 2 seen families, and 200 genes");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.text(4), "0.4", "less than 1 percent");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.text(1000), "100.0", "all");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.percent(server,
				io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies.NONE, java.util.Set.of(id("no_such_gene"))), 0,
				"a gene that is not in the data does not count");
		helper.succeed();
	}

	@GameTest
	public void theKnowledgeOpensTheSlotsOfTheTable(GameTestHelper helper) {
		// Built here, so the test checks the rule and not the values of the table.
		int[] table = io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.SLOT_PER_MILLE;
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.slotsFor(1000, false), 1,
				"with no known family only the first slot is open");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.slotsFor(0, true), 2,
				"the first known family opens slot 3");
		for (int i = 0; i < table.length; i++) {
			helper.assertValueEqual(io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.slotsFor(table[i] - 1, true),
					2 + i, "just under value " + i);
			helper.assertValueEqual(io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.slotsFor(table[i], true),
					Math.min(3 + i, io.github.stivengjekaj.originofspawns.player.PlayerEvolution.PERK_SLOTS), "at value " + i);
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

	/**
	 * Gives the player the inherited gene, at tier 1 with no use.
	 */
	static PlayerEvolution inherit(ServerPlayer player, String gene) {
		PlayerEvolution data = PlayerEvolution.of(player);
		data.inherited = Optional.of(id(gene));
		data.inheritedUse = 0.0;
		data.inheritedTier = 1;
		data.save(player);
		io.github.stivengjekaj.originofspawns.player.PlayerEffects.refreshAttributes(player);
		return PlayerEvolution.of(player);
	}

	static double attribute(ServerPlayer player, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute) {
		return player.getAttributeValue(attribute);
	}

	@GameTest
	public void anInheritedGeneGrowsFromTierOneToTierThreeWithItsOwnUse(GameTestHelper helper) {
		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		var reach = net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE;
		double base = attribute(player, reach);
		inherit(player, "masons_reach");
		// The main family, Fabers, also gives 1 more block of reach at tier 2.
		helper.assertValueEqual(attribute(player, reach), base + 2.0, "tier 1: 1 more block of reach");
		var place = io.github.stivengjekaj.originofspawns.definition.PlayerActivity.PLACE;
		io.github.stivengjekaj.originofspawns.player.PlayerActivities.record(player,
				io.github.stivengjekaj.originofspawns.definition.PlayerActivity.MINE, 5000.0, false);
		helper.assertValueEqual(PlayerEvolution.of(player).inheritedTier, 1, "the use of another gene does not count");
		io.github.stivengjekaj.originofspawns.player.PlayerActivities.record(player, place, 999.0, false);
		helper.assertValueEqual(PlayerEvolution.of(player).inheritedTier, 1, "999 blocks placed: tier 1");
		io.github.stivengjekaj.originofspawns.player.PlayerActivities.record(player, place, 1.0, false);
		helper.assertValueEqual(PlayerEvolution.of(player).inheritedTier, 2, "1,000 blocks placed: tier 2");
		helper.assertValueEqual(attribute(player, reach), base + 2.5, "tier 2: 1.5 more blocks of reach");
		io.github.stivengjekaj.originofspawns.player.PlayerActivities.record(player, place, 7000.0, false);
		helper.assertValueEqual(PlayerEvolution.of(player).inheritedTier, 3, "8,000 blocks placed: tier 3");
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneEffects.of(player)
				.anyMatch(io.github.stivengjekaj.originofspawns.definition.GeneEffect.PlaceSpeed.class::isInstance), "tier 3 places fast");
		PlayerEvolution data = PlayerEvolution.of(player);
		data.inheritedUse = 0.0;
		data.save(player);
		io.github.stivengjekaj.originofspawns.player.PlayerActivities.record(player, place, 1.0, false);
		helper.assertValueEqual(PlayerEvolution.of(player).inheritedTier, 3, "a tier never goes down");
		helper.succeed();
	}

	@GameTest
	public void battleBloodCountsOnlyMeleeDamageAndAKillHealsAtTierThree(GameTestHelper helper) {
		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		inherit(player, "battle_blood");
		var fight = io.github.stivengjekaj.originofspawns.definition.PlayerActivity.FIGHT;
		io.github.stivengjekaj.originofspawns.player.PlayerActivities.record(player, fight, 2000.0, false);
		helper.assertValueEqual(PlayerEvolution.of(player).inheritedUse, 0.0, "a shot does not count");
		var zombie = MountEffectsTest.mob(helper, net.minecraft.world.entity.EntityTypes.ZOMBIE, new net.minecraft.core.BlockPos(1, 1, 1));
		zombie.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1024.0);
		zombie.setHealth(1024.0F);
		zombie.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 10.0F);
		helper.assertTrue(PlayerEvolution.of(player).inheritedUse > 0.0, "a melee hit counts its damage");
		io.github.stivengjekaj.originofspawns.player.PlayerActivities.record(player, fight, 8000.0, true);
		helper.assertValueEqual(PlayerEvolution.of(player).inheritedTier, 3, "tier 3");
		player.setHealth(10.0F);
		zombie.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 2000.0F);
		helper.assertTrue(zombie.isDeadOrDying(), "the player kills the zombie");
		helper.assertValueEqual(player.getHealth(), 12.0F, "the kill heals 1 heart");
		helper.succeed();
	}

	@GameTest
	public void longStrideAndStoneSenseChangeTheirAttributesInTheirStates(GameTestHelper helper) {
		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		var speed = net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED;
		double base = attribute(player, speed);
		PlayerEvolution data = inherit(player, "long_stride");
		// The main family, Wayfarers, also gives 6% more speed at tier 2.
		helper.assertTrue(Math.abs(attribute(player, speed) - base * 1.06 * 1.06) < 1e-6, "6% more speed");
		data.inheritedTier = 3;
		data.save(player);
		var step = net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT;
		double stepBase = attribute(player, step);
		player.setSprinting(true);
		io.github.stivengjekaj.originofspawns.player.PlayerEffects.refreshAttributes(player);
		helper.assertTrue(Math.abs(attribute(player, step) - (stepBase + 0.4)) < 1e-6, "a step of 1 block when sprinting");
		player.setSprinting(false);
		io.github.stivengjekaj.originofspawns.player.PlayerEffects.refreshAttributes(player);
		helper.assertTrue(Math.abs(attribute(player, step) - stepBase) < 1e-6, "no higher step when not sprinting");
		inherit(player, "stone_sense");
		var mining = net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_BREAK_SPEED;
		player.setPos(player.getX(), 30.0, player.getZ());
		io.github.stivengjekaj.originofspawns.player.PlayerEffects.refreshAttributes(player);
		// The main family, Fossors, also gives 20% faster mining at tier 2.
		helper.assertTrue(Math.abs(attribute(player, mining) - 1.15 * 1.2) < 1e-6, "15% faster mining under y 40");
		helper.succeed();
	}

	@GameTest
	public void stoneSenseShowsTheOresAndGreenThumbGrowsAndHarvests(GameTestHelper helper) {
		var level = helper.getLevel();
		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		helper.setBlock(new net.minecraft.core.BlockPos(2, 1, 2), net.minecraft.world.level.block.Blocks.IRON_ORE);
		helper.setBlock(new net.minecraft.core.BlockPos(4, 1, 4), net.minecraft.world.level.block.Blocks.DIAMOND_ORE);
		int ores = io.github.stivengjekaj.originofspawns.player.PlayerActivities.glowOres(player, level,
				helper.absolutePos(new net.minecraft.core.BlockPos(3, 1, 3)),
				new io.github.stivengjekaj.originofspawns.definition.GeneEffect.OreGlow(4, 2.0F));
		helper.assertValueEqual(ores, 2, "two ores in 4 blocks glow");
		for (int x = 1; x <= 5; x++) {
			helper.setBlock(new net.minecraft.core.BlockPos(x, 0, 6), net.minecraft.world.level.block.Blocks.FARMLAND);
			helper.setBlock(new net.minecraft.core.BlockPos(x, 1, 6), net.minecraft.world.level.block.Blocks.WHEAT);
		}
		player.setPos(helper.absoluteVec(new net.minecraft.world.phys.Vec3(3.5, 1.0, 5.5)));
		int grown = io.github.stivengjekaj.originofspawns.player.PlayerActivities.growCrops(player, level,
				new io.github.stivengjekaj.originofspawns.definition.GeneEffect.CropGrowth(6, 1000.0F));
		helper.assertValueEqual(grown, 5, "each crop in the radius gets a random tick at a high multiplier");
		var ripe = net.minecraft.world.level.block.Blocks.WHEAT.defaultBlockState()
				.setValue(net.minecraft.world.level.block.CropBlock.AGE, 7);
		var pos = helper.absolutePos(new net.minecraft.core.BlockPos(5, 2, 2));
		io.github.stivengjekaj.originofspawns.player.PlayerActivities.extraHarvest(level, pos, ripe);
		var items = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(1.0));
		helper.assertValueEqual(items.size(), 1, "one more item");
		helper.assertValueEqual(items.getFirst().getItem().getCount(), 1, "one item");
		items.forEach(net.minecraft.world.entity.Entity::discard);
		PlayerEvolution data = inherit(player, "green_thumb");
		io.github.stivengjekaj.originofspawns.player.PlayerActivities.onBreak(player, level, pos, ripe);
		helper.assertValueEqual(PlayerEvolution.of(player).inheritedUse, 1.0, "a harvested crop counts");
		helper.succeed();
	}

	@GameTest
	public void theWeightOfAnActivityPointHalvesAfterTwoHoursOfPlay(GameTestHelper helper) {
		PlayerEvolution data = new PlayerEvolution();
		data.activity.put(id("warriors"), 400.0);
		data.playTicks = io.github.stivengjekaj.originofspawns.player.PlayerClasses.HALF_LIFE_TICKS;
		io.github.stivengjekaj.originofspawns.player.PlayerClasses.decay(data);
		helper.assertTrue(Math.abs(data.activity.get(id("warriors")) - 200.0) < 1e-6, "half after 2 hours");
		helper.succeed();
	}

	@GameTest
	public void theSecondFamilyComesFromThePlayStyle(GameTestHelper helper) {
		var classes = (java.util.function.BiFunction<PlayerEvolution, Optional<Identifier>, Optional<Identifier>>)
				io.github.stivengjekaj.originofspawns.player.PlayerClasses::secondFamily;
		Optional<Identifier> main = Optional.of(id("warriors"));
		PlayerEvolution data = new PlayerEvolution();
		data.activity.put(id("fabers"), 50.0);
		data.activity.put(id("warriors"), 40.0);
		helper.assertValueEqual(classes.apply(data, main), Optional.empty(), "no second family under 100 points");
		data.activity.put(id("warriors"), 400.0);
		data.activity.put(id("fossors"), 30.0);
		helper.assertValueEqual(classes.apply(data, main), Optional.of(id("fabers")),
				"the main family is never the second family");
		data.secondFamily = Optional.of(id("fabers"));
		data.activity.put(id("fossors"), 70.0);
		// The total is 520. A lead of 20 is under 10% of the total, so the class does not flip.
		helper.assertValueEqual(classes.apply(data, main), Optional.of(id("fabers")), "a small lead does not change the class");
		data.activity.put(id("fossors"), 110.0);
		helper.assertValueEqual(classes.apply(data, main), Optional.of(id("fossors")), "a lead of 10% changes the class");
		helper.succeed();
	}

	@GameTest
	public void theMainFamilyActsAtTierTwoAndTheSecondAtTierOne(GameTestHelper helper) {
		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		var damage = net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE;
		var mining = net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_BREAK_SPEED;
		double base = attribute(player, damage);
		PlayerEvolution data = inherit(player, "green_thumb");
		data.activity.put(id("warriors"), 500.0);
		data.save(player);
		player.tickCount = 20;
		io.github.stivengjekaj.originofspawns.player.PlayerActivities.tick(player);
		helper.assertValueEqual(PlayerEvolution.of(player).secondFamily, Optional.of(id("warriors")), "the second family");
		// Warriors at tier 1 give 0.5 more damage, and the main family, Cultors, at tier 2 gives 8% less damage.
		helper.assertTrue(Math.abs(attribute(player, damage) - (base + 0.5) * 0.92) < 1e-6, "the two families on the damage");
		helper.assertTrue(Math.abs(attribute(player, mining) - 0.95) < 1e-6, "Warriors tier 1: 5% slower mining");
		helper.succeed();
	}

	@GameTest
	public void cultorsMakeHungerDropMoreSlowly(GameTestHelper helper) {
		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		inherit(player, "green_thumb");
		float before = ((io.github.stivengjekaj.originofspawns.mixin.FoodDataAccessor) player.getFoodData()).originofspawns$exhaustion();
		player.causeFoodExhaustion(1.0F);
		helper.assertTrue(Math.abs(((io.github.stivengjekaj.originofspawns.mixin.FoodDataAccessor) player.getFoodData()).originofspawns$exhaustion() - before - 0.8F) < 1e-5,
				"Cultors at tier 2: hunger drops 20% more slowly");
		helper.succeed();
	}
}
