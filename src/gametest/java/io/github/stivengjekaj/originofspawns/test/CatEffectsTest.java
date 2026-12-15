package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.definition.GeneEffect;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.feline.Cat;

/**
 * Checks the genes of a cat and an ocelot: the hunt, the fear, the owner, the gifts, and the jumps.
 */
public class CatEffectsTest {
	static Cat cat(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.CAT, pos, genes);
	}

	@GameTest
	public void aMouserHuntsVerminInItsRangeHitsThemHarderAndHasNineLives(GameTestHelper helper) {
		var level = helper.getLevel();
		Cat cat = cat(helper, new BlockPos(1, 1, 1), "test_cat_mouser");
		var hunt = (GeneEffect.HuntMobs) GeneEffects.of(cat).filter(GeneEffect.HuntMobs.class::isInstance).findFirst().orElseThrow();
		var far = HabitatSocialTest.mob(helper, EntityTypes.SILVERFISH, new BlockPos(1, 1, 8));
		helper.assertFalse(GeneBehaviors.huntMobs(cat, level, hunt), "a silverfish 7 blocks away is out of the range");
		var near = HabitatSocialTest.mob(helper, EntityTypes.SILVERFISH, new BlockPos(1, 1, 5));
		helper.assertTrue(GeneBehaviors.huntMobs(cat, level, hunt), "a silverfish 4 blocks away is in the range");
		helper.assertTrue(cat.getTarget() == near, "the cat hunts the near silverfish");
		helper.assertValueEqual(GeneCombat.modifyDamage(near, level.damageSources().mobAttack(cat), 3.0F), 5.0F, "2 more damage");
		cat.hurtServer(level, level.damageSources().generic(), 1000.0F);
		helper.assertTrue(cat.isAlive() && cat.getHealth() == 1.0F, "the cat keeps 1 health");
		helper.assertTrue(cat.hasEffect(MobEffects.REGENERATION), "and gets Regeneration");
		// The cat is still in its short time of no damage after the first hit, so the second hit must be larger.
		cat.hurtServer(level, level.damageSources().generic(), 3000.0F);
		helper.assertFalse(cat.isAlive(), "the second life comes only after the cooldown");
		Cat other = cat(helper, new BlockPos(5, 1, 5), "test_cat_mouser");
		other.kill(level);
		helper.assertFalse(other.isAlive(), "no save from a kill command");
		helper.succeed();
	}

	@GameTest
	public void aHisserScaresCreepersAway(GameTestHelper helper) {
		var level = helper.getLevel();
		Cat cat = cat(helper, new BlockPos(1, 1, 1));
		var creeper = helper.spawnWithNoFreeWill(EntityTypes.CREEPER, new BlockPos(4, 1, 4));
		var scare = new GeneEffect.Scare(net.minecraft.core.HolderSet.direct(EntityTypes.CREEPER.builtInRegistryHolder()), 8.0F);
		creeper.setTarget(cat);
		// The place to flee to is often off the floor of the test, so the test checks the count and the target.
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.scare(cat, level, scare), 1, "the creeper is in 8 blocks");
		helper.assertTrue(creeper.getTarget() == null, "the creeper stops its attack on the cat");
		var far = new GeneEffect.Scare(net.minecraft.core.HolderSet.direct(EntityTypes.CREEPER.builtInRegistryHolder()), 2.0F);
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.scare(cat, level, far), 0, "not in 2 blocks");
		helper.succeed();
	}
}
