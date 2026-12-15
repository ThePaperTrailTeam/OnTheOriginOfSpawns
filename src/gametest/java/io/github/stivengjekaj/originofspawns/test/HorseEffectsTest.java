package io.github.stivengjekaj.originofspawns.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.Horse;

/**
 * Checks the genes of a horse, a donkey, and a mule: speed, jumps, the rear, the ride, and the mule rules.
 */
public class HorseEffectsTest {
	static Horse horse(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.HORSE, pos, genes);
	}

	@GameTest
	public void aBoltHorseIsFasterAndJumpsHigherAfterAHurt(GameTestHelper helper) {
		Horse horse = horse(helper, new BlockPos(2, 1, 2), "test_horse_bolt");
		double speed = horse.getAttributeValue(Attributes.MOVEMENT_SPEED);
		double jump = horse.getAttributeValue(Attributes.JUMP_STRENGTH);
		horse.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(PlayerPerksTest.player(helper)), 1.0F);
		helper.succeedWhen(() -> {
			helper.assertTrue(Math.abs(horse.getAttributeValue(Attributes.MOVEMENT_SPEED) - speed * 1.3) < 1.0E-4, "30% more speed");
			helper.assertTrue(Math.abs(horse.getAttributeValue(Attributes.JUMP_STRENGTH) - jump * 1.2) < 1.0E-4, "20% more jump");
		});
	}

	@GameTest
	public void theStatesOnRoadAndHasChestFollowTheGroundAndTheChest(GameTestHelper helper) {
		var road = io.github.stivengjekaj.originofspawns.definition.GeneEffect.When.ON_ROAD;
		var chest = io.github.stivengjekaj.originofspawns.definition.GeneEffect.When.HAS_CHEST;
		helper.setBlock(new BlockPos(2, 0, 2), net.minecraft.world.level.block.Blocks.DIRT_PATH);
		helper.setBlock(new BlockPos(5, 0, 5), net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
		Horse onPath = horse(helper, new BlockPos(2, 1, 2));
		Horse onGrass = horse(helper, new BlockPos(5, 1, 5));
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.test(onPath, road), "a dirt path is a road");
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.test(onGrass, road), "grass is not a road");
		var donkey = MountEffectsTest.mob(helper, EntityTypes.DONKEY, new BlockPos(2, 1, 5));
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.test(donkey, chest), "no chest");
		donkey.setChest(true);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.test(donkey, chest), "a chest");
		helper.succeed();
	}

	@GameTest
	public void aCoolHeadHorseDoesNotRearAndALightLandingSavesItsRider(GameTestHelper helper) {
		var level = helper.getLevel();
		var player = PlayerPerksTest.player(helper);
		int rears = 0;
		for (int i = 0; i < 30; i++) {
			Horse calm = horse(helper, new BlockPos(2, 1, 2), "test_horse_steady");
			calm.hurtServer(level, level.damageSources().playerAttack(player), 0.5F);
			if (calm.isStanding()) {
				rears++;
			}
			calm.discard();
		}
		helper.assertValueEqual(rears, 0, "the horse never rears");
		int plainRears = 0;
		for (int i = 0; i < 30; i++) {
			Horse plain = horse(helper, new BlockPos(2, 1, 4));
			plain.hurtServer(level, level.damageSources().playerAttack(player), 0.5F);
			if (plain.isStanding()) {
				plainRears++;
			}
			plain.discard();
		}
		helper.assertTrue(plainRears > 0, "a plain horse rears one time in 3");
		Horse lander = horse(helper, new BlockPos(5, 1, 5), "test_horse_steady");
		var rider = PlayerPerksTest.player(helper);
		helper.assertTrue(rider.startRiding(lander, true, false), "the player rides the horse");
		lander.causeFallDamage(12.0, 1.0F, level.damageSources().fall());
		helper.assertValueEqual(rider.getHealth(), rider.getMaxHealth(), "the rider takes no fall damage");
		Horse plainLander = horse(helper, new BlockPos(1, 1, 5));
		var plainRider = PlayerPerksTest.player(helper);
		helper.assertTrue(plainRider.startRiding(plainLander, true, false), "the player rides the plain horse");
		plainLander.causeFallDamage(12.0, 1.0F, level.damageSources().fall());
		helper.assertTrue(plainRider.getHealth() < plainRider.getMaxHealth(), "the rider of a plain horse takes fall damage");
		helper.succeed();
	}

	@GameTest
	public void aCleanJumpHorsePushesHarderInTheAir(GameTestHelper helper) {
		Horse clean = horse(helper, new BlockPos(2, 1, 2), "test_horse_clean");
		Horse plain = horse(helper, new BlockPos(5, 1, 5));
		float cleanAir = ((io.github.stivengjekaj.originofspawns.mixin.LivingEntityInvoker) clean).originofspawns$flyingSpeed();
		float plainAir = ((io.github.stivengjekaj.originofspawns.mixin.LivingEntityInvoker) plain).originofspawns$flyingSpeed();
		helper.assertTrue(Math.abs(cleanAir - 2.6F * plainAir) < 1.0E-4,
				"the push in the air is 2.6 times as strong: " + cleanAir + " to " + plainAir);
		helper.succeed();
	}

	@GameTest
	public void aRamChargeHorsePushesTheHostileMobsInItsPathAndHurtsThem(GameTestHelper helper) {
		var level = helper.getLevel();
		Horse horse = horse(helper, new BlockPos(1, 1, 3));
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(3, 1, 3));
		var cow = HabitatSocialTest.mob(helper, EntityTypes.COW, new BlockPos(3, 1, 4));
		float health = zombie.getHealth();
		var ram = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.RamPath(2.0F, 2.0F, 0.2F);
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.ramPath(horse, level, ram,
				new net.minecraft.world.phys.Vec3(0.1, 0.0, 0.0)), 0, "too slow for a ram");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.ramPath(horse, level, ram,
				new net.minecraft.world.phys.Vec3(0.4, 0.0, 0.0)), 1, "the horse rams the zombie, not the cow");
		helper.assertTrue(zombie.getHealth() < health, "the zombie takes damage");
		helper.assertTrue(Math.abs(zombie.getDeltaMovement().z) > 0.2, "the zombie goes aside");
		helper.assertValueEqual(cow.getHealth(), cow.getMaxHealth(), "the cow takes no damage");
		helper.succeed();
	}

	@GameTest
	public void aBardingFrameHorseGetsHalfMoreArmorFromHorseArmor(GameTestHelper helper) {
		Horse horse = horse(helper, new BlockPos(2, 1, 2), "test_horse_barding");
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.updateBarding(horse);
		helper.assertValueEqual(horse.getAttributeValue(Attributes.ARMOR), 0.0, "no horse armor, no armor");
		horse.setItemSlot(net.minecraft.world.entity.EquipmentSlot.BODY, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_HORSE_ARMOR));
		// The horse armor gives its armor in the next tick of the horse.
		helper.runAfterDelay(2, () -> {
			io.github.stivengjekaj.originofspawns.evolution.GeneFarm.updateBarding(horse);
			double total = horse.getAttributeValue(Attributes.ARMOR);
			helper.assertTrue(Math.abs(total - 5.0 * 1.5) < 1.0E-4, "iron horse armor gives 5 armor and 50% more: " + total);
			helper.succeed();
		});
	}

	@GameTest
	public void aStayerStartsSlowWhenAPlayerRidesItAndReachesItsFullSpeed(GameTestHelper helper) {
		Horse horse = horse(helper, new BlockPos(2, 1, 2));
		horse.setTamed(true);
		horse.setItemSlot(net.minecraft.world.entity.EquipmentSlot.SADDLE, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SADDLE));
		var player = PlayerPerksTest.player(helper);
		helper.assertTrue(player.startRiding(horse, true, false), "the player rides the horse");
		helper.assertTrue(horse.getControllingPassenger() == player, "the player controls the horse");
		double full = horse.getAttributeValue(Attributes.MOVEMENT_SPEED);
		var acceleration = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.Acceleration(2.0F);
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.accelerate(horse, acceleration);
		helper.assertTrue(Math.abs(horse.getAttributeValue(Attributes.MOVEMENT_SPEED) - full * 0.4) < 1.0E-4, "the horse starts at 40%");
		horse.setDeltaMovement(0.3, 0.0, 0.0);
		for (int i = 0; i < 40; i++) {
			io.github.stivengjekaj.originofspawns.evolution.GeneFarm.accelerate(horse, acceleration);
		}
		helper.assertTrue(Math.abs(horse.getAttributeValue(Attributes.MOVEMENT_SPEED) - full) < 1.0E-4, "after 2 seconds, full speed");
		helper.succeed();
	}

	@GameTest(maxTicks = 60)
	public void aHomingHorseWalksBackToItsFence(GameTestHelper helper) {
		// The path must stay on the floor of the test, so the fence is near and the range is small.
		Horse horse = helper.spawnWithNoFreeWill(EntityTypes.HORSE, new BlockPos(1, 1, 1));
		horse.setTamed(true);
		horse.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.HOME_FENCE,
				helper.absolutePos(new BlockPos(6, 1, 6)));
		var homing = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.Homing(4.0F);
		helper.runAfterDelay(20, () -> {
			io.github.stivengjekaj.originofspawns.evolution.GeneFarm.home(horse, homing);
			helper.assertTrue(horse.getNavigation().isInProgress(), "the horse walks to its fence");
			helper.succeed();
		});
	}

	@GameTest
	public void aMuleTakesTheGenesOfItsParentsAndHasNoPool(GameTestHelper helper) {
		var level = helper.getLevel();
		Horse mare = horse(helper, new BlockPos(2, 1, 2), "test_horse_bolt");
		var jack = MountEffectsTest.mob(helper, EntityTypes.DONKEY, new BlockPos(3, 1, 2), "test_horse_bolt");
		mare.spawnChildFromBreeding(level, jack);
		var mules = level.getEntitiesOfClass(net.minecraft.world.entity.animal.equine.Mule.class, mare.getBoundingBox().inflate(3.0), m -> true);
		helper.assertValueEqual(mules.size(), 1, "a horse and a donkey make a mule");
		var genes = mules.getFirst().getAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.GENES);
		helper.assertTrue(genes != null && !genes.genes().isEmpty(), "the mule takes genes from its parents");
		var wild = EntityTypes.MULE.spawn(level, helper.absolutePos(new BlockPos(5, 1, 5)), net.minecraft.world.entity.EntitySpawnReason.SPAWN_ITEM_USE);
		helper.assertFalse(wild.hasAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.GENES), "a mule from an egg gets no genes");
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.NeutralMobs.outsidePool(wild), "a mule is out of the pool");
		helper.succeed();
	}
}
