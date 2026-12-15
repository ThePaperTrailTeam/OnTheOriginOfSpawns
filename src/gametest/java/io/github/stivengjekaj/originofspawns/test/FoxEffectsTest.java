package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.level.block.Blocks;

/**
 * Tests the effects and the states of the fox genes.
 */
public class FoxEffectsTest {
	/**
	 * Makes a fox with the test genes and no AI.
	 */
	static Fox fox(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.FOX, pos, genes);
	}

	@GameTest
	public void aMoonTrotFoxBitesHarderFirstAndTheStatesOfAFox(GameTestHelper helper) {
		var level = helper.getLevel();
		Fox fox = fox(helper, new BlockPos(1, 1, 1), "test_fox_moon");
		var chicken = HabitatSocialTest.mob(helper, EntityTypes.CHICKEN, new BlockPos(1, 1, 3));
		helper.assertValueEqual(GeneCombat.modifyDamage(chicken, level.damageSources().mobAttack(fox), 2.0F), 5.0F,
				"the first bite does 3 more damage");
		helper.assertValueEqual(GeneCombat.modifyDamage(chicken, level.damageSources().mobAttack(fox), 2.0F), 2.0F,
				"the second bite does not");
		helper.assertFalse(GeneCombat.test(fox, GeneEffect.When.IN_BERRY_BUSH), "no bush");
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.SWEET_BERRY_BUSH);
		helper.assertTrue(GeneCombat.test(fox, GeneEffect.When.IN_BERRY_BUSH), "in a berry bush");
		var villager = HabitatSocialTest.mob(helper, EntityTypes.VILLAGER, new BlockPos(5, 1, 5));
		helper.assertFalse(GeneCombat.test(villager, GeneEffect.When.SLEEPING), "awake");
		villager.setSleepingPos(villager.blockPosition());
		helper.assertTrue(GeneCombat.test(villager, GeneEffect.When.SLEEPING), "asleep");
		helper.succeed();
	}

	@GameTest
	public void aHighPounceFoxPouncesFromFartherAndHarder(GameTestHelper helper) {
		var level = helper.getLevel();
		Fox fox = fox(helper, new BlockPos(1, 1, 1), "test_fox_pounce");
		var chicken = HabitatSocialTest.mob(helper, EntityTypes.CHICKEN, new BlockPos(1, 1, 3));
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.pounceDistance(fox), 8.0,
				"it pounces from 8 blocks");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.pounceDistance(
				fox(helper, new BlockPos(3, 1, 3))), 6.0, "a plain fox pounces from 6 blocks");
		helper.assertValueEqual(GeneCombat.modifyDamage(chicken, level.damageSources().mobAttack(fox), 2.0F), 2.0F,
				"a bite with no pounce");
		fox.setIsPouncing(true);
		helper.assertValueEqual(GeneCombat.modifyDamage(chicken, level.damageSources().mobAttack(fox), 2.0F), 4.0F,
				"a pounce does 2 more damage");
		helper.succeed();
	}

	@GameTest
	public void aFetcherBringsItemsAndKillsToItsTrustedPlayer(GameTestHelper helper) {
		var level = helper.getLevel();
		var player = PlayerPerksTest.player(helper);
		Fox fox = fox(helper, new BlockPos(3, 1, 4), "test_fox_fetcher");
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.owner(fox) == null, "a wild fox");
		((io.github.stivengjekaj.originofspawns.mixin.FoxInvoker) fox).originofspawns$addTrustedEntity(player);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.owner(fox) == player, "it trusts the player");
		var bone = new net.minecraft.world.entity.item.ItemEntity(level, fox.getX(), fox.getY(), fox.getZ(),
				new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BONE));
		level.addFreshEntity(bone);
		((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) fox).originofspawns$pickUpItem(level, bone);
		helper.assertTrue(fox.getAttachedOrElse(io.github.stivengjekaj.originofspawns.registry.ModAttachments.FETCHING, false),
				"the fox carries the bone to the player");
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.fetchTick(fox, level), "it drops the bone");
		var given = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
				player.getBoundingBox().inflate(0.5), item -> item.getItem().is(net.minecraft.world.item.Items.BONE));
		helper.assertValueEqual(given.size(), 1, "the bone lies at the player");
		helper.assertTrue(fox.getMainHandItem().isEmpty(), "the fox holds nothing");
		var chicken = HabitatSocialTest.mob(helper, EntityTypes.CHICKEN, new BlockPos(5, 1, 5));
		chicken.hurtServer(level, level.damageSources().mobAttack(fox), 100.0F);
		var meat = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
				player.getBoundingBox().inflate(0.5), item -> item.getItem().is(net.minecraft.world.item.Items.CHICKEN));
		helper.assertValueEqual(meat.size(), 1, "the raw chicken goes to the player");
		helper.succeed();
	}

	@GameTest
	public void aMagpieSearchesFartherTakesGemsFirstAndStealsDrops(GameTestHelper helper) {
		var level = helper.getLevel();
		var player = PlayerPerksTest.player(helper);
		Fox fox = fox(helper, new BlockPos(1, 1, 1), "test_fox_magpie");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.itemSearchMultiplier(fox), 2.0,
				"two times the range");
		var bone = new net.minecraft.world.entity.item.ItemEntity(level, fox.getX(), fox.getY(), fox.getZ() + 3.0,
				new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BONE));
		var emerald = new net.minecraft.world.entity.item.ItemEntity(level, fox.getX() + 3.0, fox.getY(), fox.getZ(),
				new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EMERALD));
		var sorted = io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.preferItems(fox, java.util.List.of(bone, emerald));
		helper.assertTrue(sorted.get(0) == emerald, "the emerald comes first");
		level.addFreshEntity(bone);
		level.addFreshEntity(emerald);
		var steal = new GeneEffect.StealDrops(6.0F);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.stealDrops(fox, level, steal) == null,
				"no player dropped these items");
		emerald.setThrower(player);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.stealDrops(fox, level, steal) == emerald,
				"the fox goes to the emerald that the player dropped");
		helper.succeed();
	}
}
