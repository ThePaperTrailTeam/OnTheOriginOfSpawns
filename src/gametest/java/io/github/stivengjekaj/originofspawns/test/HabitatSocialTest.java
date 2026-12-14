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
	static float raised(GameTestHelper helper, float before, String gene, String pressure) {
		float rate = SelectionTest.rate(helper, test(gene)) * io.github.stivengjekaj.originofspawns.evolution.Evolution.speed(helper.getLevel());
		float weight = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.PRESSURE)
				.getValue(PlayerPerksTest.id(pressure)).weight();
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
		helper.assertTrue(Math.abs(after - raised(helper, before, gene, pressure)) < 0.00001F,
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
	public void aVillageWithAGolemAndABedForEachVillagerIsProtected(GameTestHelper helper) {
		Villager villager = mob(helper, EntityTypes.VILLAGER, new BlockPos(2, 1, 2));
		helper.assertFalse(Social.isProtected(helper.getLevel(), villager), "with no golem, the village is not protected");
		mob(helper, EntityTypes.IRON_GOLEM, new BlockPos(5, 1, 5));
		// The head of a bed is the point of interest of a home.
		helper.setBlock(new BlockPos(1, 1, 4), Blocks.BED.red().defaultBlockState()
				.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD));
		helper.assertTrue(Social.isProtected(helper.getLevel(), villager), "a golem and one bed for one villager");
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
}
