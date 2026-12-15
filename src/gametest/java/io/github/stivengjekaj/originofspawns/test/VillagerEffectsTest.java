package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.GeneVillager;
import io.github.stivengjekaj.originofspawns.evolution.NeutralMobs;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.sensing.VillagerHostilesSensor;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;

/**
 * Tests the effects and the states of the villager genes.
 */
public class VillagerEffectsTest {
	/**
	 * Makes a villager with the test genes and no AI.
	 */
	static Villager villager(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.VILLAGER, pos, genes);
	}

	@GameTest
	public void aPanickingVillagerFleesAndABellMakesAVillage(GameTestHelper helper) {
		Villager villager = villager(helper, new BlockPos(3, 1, 3));
		helper.assertFalse(GeneCombat.test(villager, GeneEffect.When.FLEEING), "a calm villager does not flee");
		villager.getBrain().setActiveActivityIfPossible(Activity.PANIC);
		helper.assertTrue(GeneCombat.test(villager, GeneEffect.When.FLEEING), "a panicking villager flees");
		helper.assertFalse(GeneCombat.test(villager, GeneEffect.When.IN_VILLAGE), "no village yet");
		helper.assertTrue(GeneCombat.test(villager, GeneEffect.When.NO_RAID_NEAR), "no raid");
		helper.setBlock(new BlockPos(4, 1, 3), Blocks.BELL);
		// A village needs a point of interest that a villager uses.
		helper.getLevel().getPoiManager().take(type -> true, (type, pos) -> true,
				helper.absolutePos(new BlockPos(4, 1, 3)), 1);
		helper.assertTrue(GeneCombat.test(villager, GeneEffect.When.IN_VILLAGE), "a used bell makes a village");
		helper.succeed();
	}

	@GameTest
	public void aBraveVillagerRunsFromAZombieOnlyWhenItIsNear(GameTestHelper helper) {
		var level = helper.getLevel();
		Villager brave = villager(helper, new BlockPos(1, 1, 1), "test_villager_brave");
		Villager plain = villager(helper, new BlockPos(1, 1, 3));
		Zombie zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(7, 1, 2));
		Vindicator vindicator = HabitatSocialTest.mob(helper, EntityTypes.VINDICATOR, new BlockPos(7, 1, 6));
		helper.assertFalse(sensesHostile(level, brave, zombie), "6 blocks is too far for the brave villager");
		helper.assertTrue(sensesHostile(level, plain, zombie), "6 blocks is near for a plain villager");
		helper.assertTrue(sensesHostile(level, brave, vindicator), "the gene does not act on raiders");
		zombie.teleportTo(brave.getX() + 3.0, brave.getY(), brave.getZ());
		helper.assertTrue(sensesHostile(level, brave, zombie), "3 blocks is near");
		helper.succeed();
	}

	/**
	 * Runs the hostile sensor of a villager with one visible mob, and returns true if the villager runs from it.
	 */
	private static boolean sensesHostile(ServerLevel level, Villager villager, LivingEntity mob) {
		villager.getBrain().setMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
				new NearestVisibleLivingEntities(level, villager, List.of(mob)));
		villager.getBrain().eraseMemory(MemoryModuleType.NEAREST_HOSTILE);
		VillagerHostilesSensor sensor = new VillagerHostilesSensor();
		for (int i = 0; i < 25; i++) {
			sensor.tick(level, villager);
		}
		return villager.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE);
	}

	@GameTest(maxTicks = 400)
	public void aTillerGrowsCropsAndTheAnimalsAtItsWorkstation(GameTestHelper helper) {
		var level = helper.getLevel();
		Villager villager = villager(helper, new BlockPos(1, 1, 1), "test_villager_tiller");
		// Wet farmland round the wheat makes each random tick likely to grow it.
		for (int x = 1; x <= 3; x++) {
			for (int z = 0; z <= 2; z++) {
				helper.setBlock(new BlockPos(x, 0, z), Blocks.FARMLAND.defaultBlockState().setValue(FarmlandBlock.MOISTURE, 7));
			}
		}
		helper.setBlock(new BlockPos(2, 1, 1), Blocks.WHEAT);
		// A crop needs light to grow.
		helper.setBlock(new BlockPos(2, 2, 1), Blocks.LIGHT);
		Cow calf = HabitatSocialTest.mob(helper, EntityTypes.COW, new BlockPos(6, 1, 6));
		calf.setAge(-24000);
		GeneFarm.growthAura(villager, level, new GeneEffect.GrowthAura(4.0F, 5.0F, true, true));
		helper.assertValueEqual(calf.getAge(), -24000, "no workstation, no aura");
		villager.getBrain().setMemory(MemoryModuleType.JOB_SITE,
				GlobalPos.of(level.dimension(), helper.absolutePos(new BlockPos(6, 1, 5))));
		GeneFarm.growthAura(villager, level, new GeneEffect.GrowthAura(4.0F, 5.0F, true, true));
		helper.assertValueEqual(calf.getAge(), -24000 + 80, "a calf near the workstation grows 4 seconds more");
		helper.succeedWhen(() -> helper.assertTrue(
				helper.getBlockState(new BlockPos(2, 1, 1)).getValue(CropBlock.AGE) > 0, "the wheat grows"));
	}

	@GameTest
	public void aTraderChangesItsGoodsItsPricesAndItsRestocks(GameTestHelper helper) {
		var level = helper.getLevel();
		Villager villager = villager(helper, new BlockPos(3, 1, 3), "test_villager_trader");
		var unbreaking = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.UNBREAKING);
		ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
		book.enchant(unbreaking, 1);
		MerchantOffers offers = villager.getOffers();
		offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, 10), book, 12, 1, 0.2F));
		offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, 2), new ItemStack(Items.ARROW, 16), 12, 1, 0.05F));
		offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, 5), new ItemStack(Items.LEATHER_CHESTPLATE), 12, 1, 0.2F));
		GeneVillager.onNewOffers(villager, level, 0, () -> {
			MerchantOffers extra = new MerchantOffers();
			extra.add(new MerchantOffer(new ItemCost(Items.EMERALD, 2), new ItemStack(Items.ARROW, 16), 12, 1, 0.05F));
			extra.add(new MerchantOffer(new ItemCost(Items.WHEAT, 20), new ItemStack(Items.EMERALD), 12, 1, 0.05F));
			return extra;
		});
		helper.assertValueEqual(offers.size(), 4, "one extra trade that the villager does not have");
		helper.assertValueEqual(offers.get(3).getBaseCostA().getItem(), Items.WHEAT, "the extra trade");
		helper.assertValueEqual(offers.get(1).getResult().getCount(), 20, "4 more arrows");
		helper.assertValueEqual(offers.get(2).getResult().getEnchantments().getLevel(unbreaking), 1, "Unbreaking I");
		helper.assertValueEqual(EnchantmentHelper.getEnchantmentsForCrafting(offers.get(0).getResult()).getLevel(unbreaking),
				2, "the book is one level higher");

		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		villager.getGossips().add(player.getUUID(), GossipType.MAJOR_POSITIVE, 10);
		GeneVillager.onSpecialPrices(villager, player);
		// The book costs half: -5. The cure gives a good name of 50, so 50 * 0.2 = 10 less, one time more.
		helper.assertValueEqual(offers.get(0).getSpecialPriceDiff(), -15, "the book price");
		helper.assertValueEqual(offers.get(1).getSpecialPriceDiff(), 1 - 2, "one more emerald, and the good name");
		for (int i = 0; i < 13; i++) {
			offers.get(1).increaseUses();
		}
		offers.get(1).updateDemand();
		offers.get(1).resetSpecialPriceDiff();
		GeneVillager.onSpecialPrices(villager, player);
		// Demand 13 - (12 - 13) = 14: the vanilla rise is floor(2 * 14 * 0.05) = 1, and the gene adds it one time more.
		helper.assertValueEqual(offers.get(1).getSpecialPriceDiff(), 1 - 2 + 1, "the demand rises two times as fast");
		helper.assertValueEqual(GeneVillager.restocksPerDay(villager, GeneVillager.VANILLA_RESTOCKS), 3,
				"one more restock");
		helper.succeed();
	}

	@GameTest
	public void aGuardHealsCallsGolemsHurtsZombiesAndKeepsItsProfession(GameTestHelper helper) {
		var level = helper.getLevel();
		Villager guard = villager(helper, new BlockPos(1, 1, 1), "test_villager_guard");
		Villager plain = villager(helper, new BlockPos(3, 1, 1));
		plain.setHealth(10.0F);
		helper.assertValueEqual(GeneVillager.healAura(guard, level,
				new GeneEffect.HealAura(HolderSet.direct(EntityTypes.VILLAGER.builtInRegistryHolder()), 1.0F, 4.0F, 8.0F)),
				1, "one hurt villager");
		helper.assertValueEqual(plain.getHealth(), 11.0F, "the villager heals 1");
		helper.assertValueEqual(GeneVillager.golemVillagers(guard, 3), 1, "the guard calls a golem alone");
		helper.assertValueEqual(GeneVillager.golemVillagers(plain, 3), 3, "a plain villager needs 3");

		Zombie zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 3));
		guard.hurtServer(level, level.damageSources().mobAttack(zombie), 1.0F);
		helper.assertTrue(zombie.getHealth() < zombie.getMaxHealth() - 2.0F, "the zombie takes the thorns damage");
		Vindicator vindicator = HabitatSocialTest.mob(helper, EntityTypes.VINDICATOR, new BlockPos(1, 1, 5));
		guard.hurtServer(level, level.damageSources().mobAttack(vindicator), 1.0F);
		helper.assertValueEqual(vindicator.getHealth(), vindicator.getMaxHealth(), "no thorns for a raider");

		ZombieVillager curing = MountEffectsTest.mob(helper, EntityTypes.ZOMBIE_VILLAGER, new BlockPos(5, 1, 1));
		helper.assertValueEqual(GeneVillager.cureProgress(curing, 1), 2, "the cure is two times as fast");
		helper.assertTrue(GeneVillager.skipsTurn(guard, level.getRandom(), () -> false), "a zombie does not turn it");
		helper.assertFalse(GeneVillager.skipsTurn(plain, level.getRandom(), () -> false), "the vanilla roll");

		Registry<VillagerProfession> professions = level.registryAccess().lookupOrThrow(Registries.VILLAGER_PROFESSION);
		guard.setVillagerData(guard.getVillagerData().withProfession(professions.getOrThrow(VillagerProfession.LIBRARIAN)));
		guard.setVillagerData(guard.getVillagerData().withProfession(professions.getOrThrow(VillagerProfession.NONE)));
		helper.assertTrue(guard.getVillagerData().profession().is(VillagerProfession.LIBRARIAN), "it keeps its profession");
		plain.setVillagerData(plain.getVillagerData().withProfession(professions.getOrThrow(VillagerProfession.LIBRARIAN)));
		plain.setVillagerData(plain.getVillagerData().withProfession(professions.getOrThrow(VillagerProfession.NONE)));
		helper.assertTrue(plain.getVillagerData().profession().is(VillagerProfession.NONE), "a plain villager loses it");

		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		ZombieVillager cured = MountEffectsTest.mob(helper, EntityTypes.ZOMBIE_VILLAGER, new BlockPos(5, 1, 3),
				"test_villager_guard");
		GeneVillager.onCured(cured, level, player.getUUID());
		helper.assertValueEqual(player.getInventory().countItem(Items.EMERALD), 3, "3 emeralds for the cure");
		helper.succeed();
	}

	@GameTest
	public void aDefenderWarnsTheVillageBarsDoorsAndPlantsAgain(GameTestHelper helper) {
		var level = helper.getLevel();
		Villager defender = villager(helper, new BlockPos(2, 1, 2), "test_villager_raid");
		Villager plain = villager(helper, new BlockPos(2, 1, 5));
		Vindicator vindicator = HabitatSocialTest.mob(helper, EntityTypes.VINDICATOR, new BlockPos(6, 1, 2));
		// Villagers of other tests can be in 32 blocks too.
		helper.assertTrue(GeneVillager.raidAlarm(defender, level, new GeneEffect.RaidAlarm(32.0F)) >= 2,
				"both villagers go inside");
		helper.assertTrue(plain.getBrain().hasMemoryValue(MemoryModuleType.HEARD_BELL_TIME), "the plain villager hides");

		helper.setBlock(new BlockPos(1, 1, 2), Blocks.BELL);
		helper.assertTrue(GeneVillager.ringBell(defender, level, new GeneEffect.RingBell(32.0F)),
				"it rings the bell when it sees a raider");

		BlockPos door = new BlockPos(3, 1, 4);
		helper.setBlock(door, Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.OPEN, true));
		helper.setBlock(door.above(), Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.OPEN, true)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
		helper.assertValueEqual(GeneVillager.closeDoors(defender, level, new GeneEffect.DoorBar(8.0F, 2.0F)), 1,
				"one door closes");
		helper.assertFalse(helper.getBlockState(door).getValue(DoorBlock.OPEN), "the door is closed");
		helper.assertValueEqual(GeneVillager.doorBreakTime(vindicator, helper.absolutePos(door), 240), 480,
				"a raider needs two times as long");

		helper.setBlock(new BlockPos(4, 0, 2), Blocks.FARMLAND);
		helper.setBlock(new BlockPos(4, 1, 2), Blocks.CARROTS);
		GeneVillager.saveCrops(defender, level, 16);
		helper.setBlock(new BlockPos(4, 1, 2), Blocks.AIR);
		helper.assertValueEqual(GeneVillager.plantSavedCrops(defender, level), 1, "one crop again");
		helper.assertTrue(helper.getBlockState(new BlockPos(4, 1, 2)).is(Blocks.CARROTS), "carrots again");

		// The test area has a ceiling, so each mob in it is under a roof.
		helper.assertFalse(GeneCombat.ignores(vindicator, plain), "a raider sees a plain villager");
		helper.setBlock(new BlockPos(2, 4, 2), Blocks.STONE);
		helper.assertTrue(GeneCombat.ignores(vindicator, defender), "a raider ignores it under a roof");
		helper.succeed();
	}

	@GameTest
	public void aLuckyVillagerHarvestsMoreSharesFoodAndFindsThings(GameTestHelper helper) {
		var level = helper.getLevel();
		Villager lucky = villager(helper, new BlockPos(2, 1, 2), "test_villager_luck");
		BlockPos crop = helper.absolutePos(new BlockPos(4, 1, 4));
		helper.assertValueEqual(GeneVillager.harvestBonus(lucky, level, crop,
				Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7)), 1, "one more item");
		helper.assertValueEqual(lucky.getInventory().countItem(Items.WHEAT), 1, "the extra item is wheat, not seeds");

		lucky.getInventory().addItem(new ItemStack(Items.BREAD, 20));
		Villager hungry = villager(helper, new BlockPos(5, 1, 2));
		helper.assertTrue(GeneVillager.shareFood(lucky, level), "it throws food to the hungry villager");
		helper.assertValueEqual(lucky.getInventory().countItem(Items.BREAD), 10, "it throws half of the bread");

		GeneEffect.MorningDrop drop = new GeneEffect.MorningDrop(
				HolderSet.direct(Items.EMERALD.builtInRegistryHolder()), 1.0F);
		helper.assertTrue(GeneVillager.morningDrop(lucky, level, drop, 24000L * 5 + 500L), "a drop in the morning");
		helper.assertFalse(GeneVillager.morningDrop(lucky, level, drop, 24000L * 5 + 600L), "one drop each day");
		helper.assertFalse(GeneVillager.morningDrop(lucky, level, drop, 24000L * 6 + 5000L), "no drop at noon");

		GeneVillager.onTalk(lucky, level);
		helper.assertTrue(lucky.hasAttached(ModAttachments.TALE_DAY), "the villager tells its tale of the day");
		helper.assertTrue(GeneVillager.onTalk(lucky, level) == null, "one tale each day");

		helper.assertValueEqual(GeneVillager.mapStructures(MapDecorationTypes.PLAINS_VILLAGE).orElseThrow(),
				StructureTags.ON_PLAINS_VILLAGE_MAPS, "a village map finds villages");
		helper.assertFalse(GeneVillager.addSecondMapTarget(lucky, level, new ItemStack(Items.FILLED_MAP)),
				"a map with no target gets no second target");
		helper.assertTrue(hungry.isAlive(), "the hungry villager is there");
		helper.succeed();
	}

	@GameTest
	public void aZombieVillagerTakesItsGenesFromTheVillagerPool(GameTestHelper helper) {
		var level = helper.getLevel();
		BlockPos pos = new BlockPos(3, 1, 3);
		BiomeCategory category = BiomeCategory.of(level.getBiome(helper.absolutePos(pos)));
		GenePools pools = GenePools.get(level.getServer());
		Identifier gene = Identifier.fromNamespaceAndPath("originofspawns_test", "test_villager_guard");
		pools.setFrequency(Identifier.withDefaultNamespace("villager"), category, gene, 1.0F);
		ZombieVillager zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE_VILLAGER, pos);
		helper.assertTrue(zombie.getAttachedOrElse(ModAttachments.GENES, CarriedGenes.NONE).genes().contains(gene),
				"the zombie villager rolls the gene of the villager pool");
		helper.assertTrue(NeutralMobs.borrowsPool(zombie), "it uses the pool of the villager");
		helper.assertValueEqual(NeutralMobs.poolSpecies(EntityTypes.ZOMBIE_VILLAGER), Identifier.withDefaultNamespace("villager"),
				"the pool species");
		zombie.kill(level);
		helper.assertValueEqual(pools.frequency(Identifier.withDefaultNamespace("villager"), category, gene), 1.0F,
				"its death does not count");
		helper.assertValueEqual(pools.frequency(Identifier.withDefaultNamespace("zombie_villager"), category, gene), 0.0F,
				"it has no pool of its own");
		helper.succeed();
	}

	@GameTest
	public void aZombieVillagerUsesOnlyItsArmorHealthAndCureGains(GameTestHelper helper) {
		ZombieVillager zombie = MountEffectsTest.mob(helper, EntityTypes.ZOMBIE_VILLAGER, new BlockPos(3, 1, 3),
				"test_villager_guard");
		helper.assertValueEqual(GeneEffects.of(zombie).map(GeneEffect::type).toList(), List.of("cure_reward"),
				"only the cure reward of the guard acts on a zombie");
		Villager villager = villager(helper, new BlockPos(5, 1, 3), "test_villager_guard");
		helper.assertTrue(GeneEffects.of(villager).count() > 1, "all gains act on a villager");
		helper.succeed();
	}
}
