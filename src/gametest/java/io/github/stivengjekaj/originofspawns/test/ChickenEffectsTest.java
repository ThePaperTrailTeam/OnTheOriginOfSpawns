package io.github.stivengjekaj.originofspawns.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.item.Items;

/**
 * Checks the genes of a chicken: eggs, flight, the roost, the peck, the alarm, and feathers.
 */
public class ChickenEffectsTest {
	static Chicken chicken(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.CHICKEN, pos, genes);
	}

	@GameTest
	public void aLayerLaysEggsTwiceAsOften(GameTestHelper helper) {
		Chicken layer = chicken(helper, new BlockPos(2, 1, 2), "test_chicken_layer");
		Chicken plain = chicken(helper, new BlockPos(5, 1, 5));
		layer.eggTime = 2;
		plain.eggTime = 2;
		helper.runAfterDelay(5, () -> {
			// The vanilla time to the next egg is 6000 to 11999 ticks.
			helper.assertTrue(layer.eggTime <= 6000, "the layer waits half as long: " + layer.eggTime);
			helper.assertTrue(plain.eggTime >= 5990, "a plain chicken waits as in vanilla: " + plain.eggTime);
			helper.assertValueEqual(CowEffectsTest.dropped(helper, layer, Items.EGG), 1, "the layer lays an egg");
			helper.succeed();
		});
	}

	@GameTest
	public void aBroodyHenLaysNoEggNearHerChick(GameTestHelper helper) {
		Chicken hen = chicken(helper, new BlockPos(2, 1, 2), "test_chicken_broody");
		Chicken chick = chicken(helper, new BlockPos(4, 1, 2));
		chick.setAge(-24000);
		hen.eggTime = 2;
		helper.runAfterDelay(5, () -> {
			helper.assertValueEqual(CowEffectsTest.dropped(helper, hen, Items.EGG), 0, "no egg near the chick");
			helper.assertTrue(hen.eggTime > 0 && hen.eggTime <= 20, "the hen waits: " + hen.eggTime);
			helper.succeed();
		});
	}

	@GameTest
	public void aDoubleYolkEggAlwaysHatchesWithAChanceOfOne(GameTestHelper helper) {
		var level = helper.getLevel();
		Chicken hen = chicken(helper, new BlockPos(2, 1, 2), "test_chicken_yolk");
		hen.eggTime = 2;
		helper.runAfterDelay(5, () -> {
			var eggs = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, hen.getBoundingBox().inflate(2.0),
					item -> item.getItem().is(net.minecraft.tags.ItemTags.EGGS));
			helper.assertValueEqual(eggs.size(), 1, "the hen lays an egg");
			var egg = eggs.getFirst().getItem().copy();
			eggs.getFirst().discard();
			helper.assertTrue(egg.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA), "the egg keeps its hatch chance");
			var start = helper.absoluteVec(new net.minecraft.world.phys.Vec3(5.5, 3.0, 5.5));
			var thrown = new net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg(level, start.x, start.y, start.z, egg);
			thrown.setDeltaMovement(0.0, -0.5, 0.0);
			level.addFreshEntity(thrown);
		});
		helper.runAfterDelay(20, () -> {
			helper.assertTrue(!level.getEntitiesOfClass(Chicken.class, new net.minecraft.world.phys.AABB(
					helper.absolutePos(new BlockPos(5, 1, 5))).inflate(2.0), Chicken::isBaby).isEmpty(), "the egg hatches a chick");
			helper.succeed();
		});
	}

	@GameTest
	public void aPlumerDropsAFeatherWhenItsTimeComes(GameTestHelper helper) {
		var level = helper.getLevel();
		Chicken plumer = chicken(helper, new BlockPos(2, 1, 2));
		var drop = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.TimedDrop(Items.FEATHER.builtInRegistryHolder(), 1200.0F);
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.timedDrop(plumer, level, drop), "the first call starts the time");
		plumer.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.DROPPED_AT, level.getGameTime() - 1200L * 20L);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.timedDrop(plumer, level, drop), "the time has come");
		helper.assertValueEqual(CowEffectsTest.dropped(helper, plumer, Items.FEATHER), 1, "one feather");
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.timedDrop(plumer, level, drop), "no second feather now");
		helper.succeed();
	}
}
