package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.Social;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Blocks;

/**
 * Checks the habitat pressures and the social pressures: the death facts, the events that are not deaths, and the
 * weights of the pressures.
 */
public class HabitatSocialTest {
	static Identifier test(String name) {
		return Identifier.fromNamespaceAndPath("originofspawns_test", name);
	}

	static float frequency(GameTestHelper helper, LivingEntity mob, String gene) {
		return GenePools.get(helper.getLevel().getServer()).frequency(
				net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()),
				BiomeCategory.of(helper.getLevel().getBiome(mob.blockPosition())), test(gene));
	}

	/**
	 * Returns the frequency after one selection with the weight of the pressure, at the selection rate of the gene.
	 */
	static float raised(GameTestHelper helper, float before, String gene, String pressure, LivingEntity mob) {
		float rate = SelectionTest.rate(helper, test(gene)) * io.github.stivengjekaj.originofspawns.evolution.Evolution.speed(helper.getLevel());
		float weight = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.PRESSURE)
				.getValue(PlayerPerksTest.id(pressure))
				.weightFor(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()));
		return before + rate * weight * (1.0F - before);
	}

	/**
	 * Spawns a mob with no genes. A gene from the pool could change the damage that the test does.
	 */
	static <T extends Mob> T mob(GameTestHelper helper, EntityType<T> type, BlockPos pos) {
		T mob = type.create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
		mob.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.GENES,
				new io.github.stivengjekaj.originofspawns.evolution.CarriedGenes(java.util.List.of()));
		mob.setNoAi(true);
		mob.snapTo(helper.absoluteVec(net.minecraft.world.phys.Vec3.atBottomCenterOf(pos)), 0.0F, 0.0F);
		helper.getLevel().addFreshEntity(mob);
		return mob;
	}

	static void assertRise(GameTestHelper helper, LivingEntity mob, String gene, String pressure, float before) {
		float after = frequency(helper, mob, gene);
		helper.assertTrue(Math.abs(after - raised(helper, before, gene, pressure, mob)) < 0.00001F,
				gene + " rose by the weight of " + pressure + ": " + before + " to " + after);
	}

	@GameTest
	public void aTradeCountsOneTenthOfADeath(GameTestHelper helper) {
		Villager villager = mob(helper, EntityTypes.VILLAGER, new BlockPos(2, 1, 2));
		villager.setTradingPlayer(PlayerPerksTest.player(helper));
		float before = frequency(helper, villager, "test_villager_trade");
		villager.notifyTrade(new MerchantOffer(new ItemCost(Items.EMERALD), new ItemStack(Items.BREAD), 12, 1, 0.05F));
		assertRise(helper, villager, "test_villager_trade", "trade", before);
		helper.succeed();
	}

	@GameTest
	public void aZombieThatKillsAVillagerCountsAsZombieAndAsPredator(GameTestHelper helper) {
		Villager villager = mob(helper, EntityTypes.VILLAGER, new BlockPos(2, 1, 2));
		var zombie = mob(helper, EntityTypes.ZOMBIE, new BlockPos(4, 1, 2));
		float zombieBefore = frequency(helper, villager, "test_villager_zombie");
		float predatorBefore = frequency(helper, villager, "test_villager_predator");
		villager.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(zombie), 1000.0F);
		helper.assertTrue(villager.isDeadOrDying(), "the villager dies");
		assertRise(helper, villager, "test_villager_zombie", "zombie", zombieBefore);
		assertRise(helper, villager, "test_villager_predator", "predator", predatorBefore);
		helper.succeed();
	}

	@GameTest
	public void aCureCountsInThePoolOfTheVillagers(GameTestHelper helper) {
		var zombieVillager = mob(helper, EntityTypes.ZOMBIE_VILLAGER, new BlockPos(2, 1, 2));
		Villager probe = mob(helper, EntityTypes.VILLAGER, new BlockPos(2, 1, 2));
		float before = frequency(helper, probe, "test_villager_cure");
		Social.onCure(zombieVillager);
		assertRise(helper, probe, "test_villager_cure", "cure", before);
		helper.succeed();
	}

	@GameTest
	public void aRealCureWithAGoldenAppleCountsInThePoolOfTheVillagers(GameTestHelper helper) {
		var zombieVillager = mob(helper, EntityTypes.ZOMBIE_VILLAGER, new BlockPos(2, 1, 2));
		Villager probe = mob(helper, EntityTypes.VILLAGER, new BlockPos(4, 1, 4));
		float before = frequency(helper, probe, "test_villager_cure");
		var player = PlayerPerksTest.player(helper);
		zombieVillager.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS, 1200));
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.GOLDEN_APPLE));
		// The player feeds the golden apple, as in the game. Then the conversion time is short, so that the test is fast.
		zombieVillager.mobInteract(player, net.minecraft.world.InteractionHand.MAIN_HAND);
		helper.assertTrue(zombieVillager.isConverting(), "the golden apple starts the cure");
		zombieVillager.setVillagerConversionTime(1);
		helper.succeedWhen(() -> {
			helper.assertTrue(zombieVillager.isRemoved(), "the zombie villager becomes a villager");
			// The other cure test can count in the same pool at the same time, so the gene rises one step or more.
			float after = frequency(helper, probe, "test_villager_cure");
			helper.assertTrue(after >= raised(helper, before, "test_villager_cure", "cure", probe) - 0.00001F,
					"the cure raises the cure gene: " + before + " to " + after);
			// The new villager and the probe go, so that they do not count in the villages of other tests.
			helper.getLevel().getEntitiesOfClass(Villager.class, zombieVillager.getBoundingBox().inflate(1.0))
					.forEach(Villager::discard);
			probe.discard();
		});
	}

	@GameTest
	public void aRealRaidStartCountsForTheVillagersOfTheVillage(GameTestHelper helper) {
		var level = helper.getLevel();
		Villager villager = mob(helper, EntityTypes.VILLAGER, new BlockPos(2, 1, 2));
		float before = frequency(helper, villager, "test_villager_raid");
		var player = PlayerPerksTest.player(helper);
		net.minecraft.world.entity.raid.Raid raid = level.getRaids().createOrExtendRaid(player, villager.blockPosition());
		helper.assertTrue(raid != null, "the raid starts");
		try {
			float after = frequency(helper, villager, "test_villager_raid");
			helper.assertTrue(after > before, "the raid start raises the raid gene of the villager: " + before + " to " + after);
			float once = frequency(helper, villager, "test_villager_raid");
			level.getRaids().createOrExtendRaid(player, villager.blockPosition());
			helper.assertValueEqual(frequency(helper, villager, "test_villager_raid"), once, "the same raid counts one time");
		} finally {
			raid.stop();
			villager.discard();
		}
		helper.succeed();
	}

	@GameTest
	public void aVillageWithAGolemAndABedForEachVillagerIsProtected(GameTestHelper helper) {
		Villager villager = mob(helper, EntityTypes.VILLAGER, new BlockPos(2, 1, 2));
		helper.assertFalse(Social.isProtected(helper.getLevel(), villager), "with no golem, the village is not protected");
		mob(helper, EntityTypes.IRON_GOLEM, new BlockPos(5, 1, 5));
		// The head of a bed is the point of interest of a home. Other tests can have villagers in 48 blocks, so the test
		// puts one bed for each villager in range.
		int villagers = helper.getLevel().getEntitiesOfClass(Villager.class, villager.getBoundingBox().inflate(Social.VILLAGE_RADIUS)).size();
		int beds = 0;
		// A bed head breaks when the block at its foot changes, so the beds have a space between them. Beds on top of
		// each other do not break.
		for (int y = 1; y < 4 && beds < villagers; y++) {
			for (int x = 0; x < 5 && beds < villagers; x += 2) {
				for (int z = 3; z < 6 && beds < villagers; z += 2) {
					helper.setBlock(new BlockPos(x, y, z), Blocks.BED.red().defaultBlockState()
							.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD));
					beds++;
				}
			}
		}
		helper.assertValueEqual(beds, villagers, "one bed for each villager in range");
		long homes = helper.getLevel().getPoiManager().getCountInRange(
				type -> type.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME), villager.blockPosition(),
				(int) Social.VILLAGE_RADIUS, net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY);
		helper.assertTrue(Social.isProtected(helper.getLevel(), villager),
				"a golem and one bed for each villager: " + homes + " homes, " + villagers + " villagers");
		float before = frequency(helper, villager, "test_villager_protected");
		Social.endDay(helper.getLevel().getServer());
		helper.assertTrue(frequency(helper, villager, "test_villager_protected") > before, "the day counts as protected");
		helper.succeed();
	}

	@GameTest
	public void theHabitatPressuresCountTheDeathsOfTheWorld(GameTestHelper helper) {
		var level = helper.getLevel();
		var burned = mob(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
		check(helper, burned, level.damageSources().inFire(), "test_zombie_heat", "heat");
		var starved = mob(helper, EntityTypes.ZOMBIE, new BlockPos(3, 1, 1));
		check(helper, starved, level.damageSources().starve(), "test_zombie_hunger", "hunger");
		var hunted = mob(helper, EntityTypes.ZOMBIE, new BlockPos(5, 1, 1));
		check(helper, hunted, level.damageSources().mobAttack(mob(helper, EntityTypes.SKELETON, new BlockPos(5, 1, 3))),
				"test_zombie_predator", "predator");
		var slain = mob(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 4));
		check(helper, slain, level.damageSources().playerAttack(PlayerPerksTest.player(helper)), "test_zombie_player", "player");
		var cod = mob(helper, EntityTypes.COD, new BlockPos(3, 1, 4));
		check(helper, cod, level.damageSources().dryOut(), "test_cod_drown", "drown");
		helper.succeed();
	}

	static void check(GameTestHelper helper, LivingEntity mob, DamageSource source, String gene, String pressure) {
		float before = frequency(helper, mob, gene);
		mob.hurtServer(helper.getLevel(), source, 1000.0F);
		helper.assertTrue(mob.isDeadOrDying(), mob.getType() + " dies of " + source.getMsgId());
		assertRise(helper, mob, gene, pressure, before);
	}

	@GameTest
	public void aPlayerKillCountsHalf(GameTestHelper helper) {
		float weight = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.PRESSURE)
				.getValue(PlayerPerksTest.id("player")).weight();
		helper.assertValueEqual(weight, 0.5F, "the player pressure counts half");
		float trade = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.PRESSURE)
				.getValue(PlayerPerksTest.id("trade")).weight();
		helper.assertValueEqual(trade, 0.1F, "a trade counts one tenth");
		helper.succeed();
	}

	@GameTest
	public void aSpeciesWeightReplacesTheWeightOfThePressure(GameTestHelper helper) {
		var pressure = new io.github.stivengjekaj.originofspawns.definition.Pressure(java.util.Optional.empty(),
				java.util.List.of(io.github.stivengjekaj.originofspawns.definition.DeathCondition.TRADE), 0.1F,
				java.util.Map.of(Identifier.withDefaultNamespace("wandering_trader"), 0.4F));
		helper.assertValueEqual(pressure.weightFor(Identifier.withDefaultNamespace("wandering_trader")), 0.4F,
				"the trader has its own weight");
		helper.assertValueEqual(pressure.weightFor(Identifier.withDefaultNamespace("villager")), 0.1F,
				"another species has the weight of the pressure");
		var decoded = io.github.stivengjekaj.originofspawns.definition.Pressure.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE,
				com.google.gson.JsonParser.parseString("{\"conditions\": [\"trade\"], \"weight\": 0.1, "
						+ "\"species_weights\": {\"minecraft:wandering_trader\": 0.4}}")).getOrThrow();
		helper.assertValueEqual(decoded.weightFor(Identifier.withDefaultNamespace("wandering_trader")), 0.4F,
				"the file gives a weight for a species");
		helper.succeed();
	}
}
