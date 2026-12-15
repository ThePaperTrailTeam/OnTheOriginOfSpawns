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
		var drop = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.TimedDrop(Items.FEATHER.builtInRegistryHolder(), 1200.0F,
				io.github.stivengjekaj.originofspawns.definition.GeneEffect.When.ALWAYS);
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.timedDrop(plumer, level, drop), "the first call starts the time");
		plumer.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.DROPPED_AT, level.getGameTime() - 1200L * 20L);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.timedDrop(plumer, level, drop), "the time has come");
		helper.assertValueEqual(CowEffectsTest.dropped(helper, plumer, Items.FEATHER), 1, "one feather");
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.timedDrop(plumer, level, drop), "no second feather now");
		helper.succeed();
	}

	/**
	 * Spawns a chicken that falls: it has AI with no goals, so it moves, and it has only the test genes.
	 */
	static Chicken faller(GameTestHelper helper, BlockPos pos, String... genes) {
		Chicken chicken = helper.spawnWithNoFreeWill(EntityTypes.CHICKEN, pos);
		HybridTest.clearGenes(helper.getLevel(), chicken);
		chicken.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.GENES,
				new io.github.stivengjekaj.originofspawns.evolution.CarriedGenes(java.util.Arrays.stream(genes)
						.map(gene -> net.minecraft.resources.Identifier.fromNamespaceAndPath("originofspawns_test", gene)).toList()));
		chicken.setYRot(0.0F);
		return chicken;
	}

	@GameTest
	public void aFlutterFlierFliesUpWhenSomethingHurtsIt(GameTestHelper helper) {
		Chicken chicken = chicken(helper, new BlockPos(2, 1, 2), "test_chicken_flap");
		chicken.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(PlayerPerksTest.player(helper)), 1.0F);
		helper.assertTrue(chicken.getDeltaMovement().y > 0.7, "the chicken flies up about 3 blocks: " + chicken.getDeltaMovement().y);
		helper.succeed();
	}

	@GameTest(maxTicks = 60)
	public void aHeavyShankFallsFasterAndALongWingGlides(GameTestHelper helper) {
		Chicken shank = faller(helper, new BlockPos(1, 8, 1), "test_chicken_shank");
		Chicken wing = faller(helper, new BlockPos(1, 8, 4), "test_chicken_wing");
		Chicken plain = faller(helper, new BlockPos(5, 8, 1));
		var shankStart = shank.position();
		var wingStart = wing.position();
		var plainStart = plain.position();
		helper.runAfterDelay(8, () -> {
			double shankDrop = shankStart.y - shank.getY();
			double wingDrop = wingStart.y - wing.getY();
			double plainDrop = plainStart.y - plain.getY();
			double wingForward = wing.position().subtract(wingStart).horizontalDistance();
			helper.assertTrue(shankDrop > plainDrop + 0.5, "the heavy shank falls faster: " + shankDrop + " to " + plainDrop);
			helper.assertTrue(wingDrop < plainDrop, "the long wing falls slower: " + wingDrop + " to " + plainDrop);
			helper.assertTrue(wingForward > wingDrop, "the long wing glides forward: " + wingForward + " for " + wingDrop);
			helper.succeed();
		});
	}

	@GameTest
	public void aHighRoostChickenSitsOnAFenceAtNightAndComesDownByDay(GameTestHelper helper) {
		var level = helper.getLevel();
		helper.setBlock(new BlockPos(3, 1, 2), net.minecraft.world.level.block.Blocks.OAK_FENCE);
		Chicken chicken = chicken(helper, new BlockPos(2, 1, 2));
		var roost = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.Roost(4.0F);
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.roost(chicken, level, roost, true);
		helper.assertTrue(Math.abs(chicken.getY() - (helper.absolutePos(new BlockPos(3, 1, 2)).getY() + 1.5)) < 0.01,
				"the chicken sits on the fence: " + chicken.position());
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.roost(chicken, level, roost, false);
		helper.assertTrue(chicken.getDeltaMovement().horizontalDistance() > 0.2, "by day, it hops down");
		helper.succeed();
	}

	@GameTest
	public void aGamecockPecksBackAtAFoxButNotAtAZombie(GameTestHelper helper) {
		var level = helper.getLevel();
		Chicken cock = chicken(helper, new BlockPos(2, 1, 2), "test_chicken_peck");
		var fox = HabitatSocialTest.mob(helper, EntityTypes.FOX, new BlockPos(3, 1, 2));
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(2, 1, 3));
		float foxHealth = fox.getHealth();
		float zombieHealth = zombie.getHealth();
		cock.hurtServer(level, level.damageSources().mobAttack(fox), 1.0F);
		Chicken second = chicken(helper, new BlockPos(1, 1, 3), "test_chicken_peck");
		second.hurtServer(level, level.damageSources().mobAttack(zombie), 1.0F);
		helper.assertValueEqual(fox.getHealth(), foxHealth - 2.0F, "the fox takes 2 damage");
		helper.assertValueEqual(zombie.getHealth(), zombieHealth, "the zombie takes no peck");
		helper.succeed();
	}

	@GameTest
	public void aDawnCrowCallsTheFlockWhenAFoxComesAndATopknotSeesItOnlyNear(GameTestHelper helper) {
		var level = helper.getLevel();
		var alarm = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.AlarmCall(net.minecraft.core.HolderSet.direct(
				EntityTypes.FOX.builtInRegistryHolder()), 8.0F, 8.0F, 4.0F);
		Chicken crow = chicken(helper, new BlockPos(1, 1, 1));
		Chicken flock = chicken(helper, new BlockPos(3, 1, 1));
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.alarmCall(crow, level, alarm), "no fox, no call");
		HabitatSocialTest.mob(helper, EntityTypes.FOX, new BlockPos(7, 1, 1));
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.alarmCall(crow, level, alarm), "the fox in 6 blocks");
		helper.assertTrue(flock.hasAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.PANIC_UNTIL), "the flock panics");
		Chicken topknot = chicken(helper, new BlockPos(1, 1, 5), "test_chicken_topknot");
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.alarmCall(topknot, level, alarm),
				"a topknot does not see the fox 6 blocks away");
		var dawn = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.DawnCall(48.0F);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.dawnCall(crow, level, dawn, 24000L * 5L + 10L), "a call at dawn");
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.dawnCall(crow, level, dawn, 24000L * 5L + 50L), "one call each dawn");
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.dawnCall(crow, level, dawn, 24000L * 5L + 6000L), "no call at noon");
		helper.succeed();
	}
}
