package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.Finch;
import io.github.stivengjekaj.originofspawns.finch.FinchBeaks;
import io.github.stivengjekaj.originofspawns.mixin.MobAccessor;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the gains and the downsides of the beaks.
 */
public class FinchBeaksTest {
	@GameTest
	public void aLargeGroundBeakTakesTheBerriesOnlyWithMobGriefing(GameTestHelper helper) {
		var rules = helper.getLevel().getGameRules();
		boolean before = rules.get(GameRules.MOB_GRIEFING);
		BlockPos bush = new BlockPos(3, 1, 2);
		BlockPos young = new BlockPos(2, 1, 3);
		helper.setBlock(bush, Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 3));
		helper.setBlock(young, Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 1));
		Finch finch = FinchTest.finch(helper, new BlockPos(2, 1, 2), Beak.LARGE_GROUND);
		try {
			rules.set(GameRules.MOB_GRIEFING, false, helper.getLevel().getServer());
			helper.assertTrue(FinchBeaks.takeBerries(finch, helper.getLevel()) == null, "no mob griefing: the bush stays");
			helper.assertValueEqual(helper.getBlockState(bush).getValue(SweetBerryBushBlock.AGE), 3, "still age 3");
			rules.set(GameRules.MOB_GRIEFING, true, helper.getLevel().getServer());
			helper.assertValueEqual(FinchBeaks.takeBerries(finch, helper.getLevel()), helper.absolutePos(bush),
					"the finch takes the berries of the ripe bush");
			helper.assertValueEqual(helper.getBlockState(bush).getValue(SweetBerryBushBlock.AGE), 1, "the bush goes back to 1");
			helper.assertTrue(FinchBeaks.takeBerries(finch, helper.getLevel()) == null, "a bush of age 1 has no berries");
		} finally {
			rules.set(GameRules.MOB_GRIEFING, before, helper.getLevel().getServer());
		}
		helper.succeed();
	}

	@GameTest
	public void theBeaksThatSitOnThornsTakeNoDamageFromThem(GameTestHelper helper) {
		var sources = helper.getLevel().damageSources();
		Finch cactus = FinchTest.finch(helper, new BlockPos(1, 1, 1), Beak.CACTUS);
		Finch large = FinchTest.finch(helper, new BlockPos(3, 1, 1), Beak.LARGE_GROUND);
		Finch ground = FinchTest.finch(helper, new BlockPos(5, 1, 1), Beak.GROUND);
		helper.assertTrue(FinchBeaks.ignores(cactus, sources.cactus()), "a cactus beak sits on a cactus");
		helper.assertTrue(FinchBeaks.ignores(large, sources.sweetBerryBush()), "a large ground beak goes in a berry bush");
		helper.assertFalse(FinchBeaks.ignores(ground, sources.cactus()), "a ground beak feels the cactus");
		helper.assertTrue(Math.abs(large.getAttributeValue(Attributes.FLYING_SPEED)
				- 0.75 * ground.getAttributeValue(Attributes.FLYING_SPEED)) < 1.0E-4, "the heavy beak flies 25% slower");
		helper.succeed();
	}

	@GameTest
	public void aVampireBeakPecksMobsButNoPlayerAndNoFinch(GameTestHelper helper) {
		Finch vampire = FinchTest.finch(helper, new BlockPos(2, 1, 2), Beak.VAMPIRE);
		Finch other = FinchTest.finch(helper, new BlockPos(3, 1, 2), Beak.GROUND);
		helper.assertTrue(FinchBeaks.peck(vampire, helper.getLevel(), FinchBeaks::prey) == null, "it does not peck a finch");
		var pig = CreeperEffectsTest.plainPig(helper, new BlockPos(2, 1, 3));
		vampire.setHealth(2.0F);
		float pigHealth = pig.getHealth();
		helper.getLevel().getServer().getTickCount();
		vampire.setLastPeck(Long.MIN_VALUE / 2);
		FinchBeaks.everySecond(vampire, helper.getLevel());
		helper.assertValueEqual(pig.getHealth(), pigHealth - 1.0F, "the pig loses 1 health");
		helper.assertValueEqual(vampire.getHealth(), 3.0F, "the peck heals the finch by 1");
		helper.assertValueEqual(other.getHealth(), other.getMaxHealth(), "the other finch is not pecked");
		helper.succeed();
	}

	@GameTest
	public void silverfishFleeFromAWarblerBeakThatPecksThem(GameTestHelper helper) {
		Finch warbler = FinchTest.finch(helper, new BlockPos(2, 1, 2), Beak.WARBLER);
		var silverfish = EntityTypes.SILVERFISH.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		silverfish.snapTo(helper.absoluteVec(new Vec3(3.5, 1.0, 2.5)), 0.0F, 0.0F);
		silverfish.setNoAi(true);
		helper.getLevel().addFreshEntity(silverfish);
		helper.assertTrue(((MobAccessor) silverfish).originofspawns$goalSelector().getAvailableGoals().stream()
				.anyMatch(goal -> goal.getGoal() instanceof AvoidEntityGoal<?>), "the silverfish has a goal to flee");
		float health = silverfish.getHealth();
		helper.assertTrue(FinchBeaks.peck(warbler, helper.getLevel(), entity -> entity == silverfish) == silverfish,
				"the warbler pecks the silverfish");
		helper.assertValueEqual(silverfish.getHealth(), health - 1.0F, "for 1 damage");
		helper.succeed();
	}

	@GameTest
	public void aGroundBeakDropsOneSeedEachFiveMinutesOnGrass(GameTestHelper helper) {
		helper.setBlock(new BlockPos(2, 0, 2), Blocks.GRASS_BLOCK);
		Finch ground = FinchTest.finch(helper, new BlockPos(2, 1, 2), Beak.GROUND);
		helper.runAfterDelay(5, () -> {
			FinchBeaks.everySecond(ground, helper.getLevel());
			FinchBeaks.everySecond(ground, helper.getLevel());
			long seeds = helper.getLevel().getEntitiesOfClass(ItemEntity.class, ground.getBoundingBox().inflate(3.0),
					item -> item.getItem().is(Items.WHEAT_SEEDS)).size();
			helper.assertValueEqual(seeds, 1L, "one seed, then the finch waits 5 minutes");
			helper.succeed();
		});
	}
}
