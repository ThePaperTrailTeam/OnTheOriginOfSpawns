package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/**
 * Checks Houndshot, the skeleton gene that counters wolves: the skeleton stays, it shoots the wolf that hunts it, and
 * its arrows hit wolves harder and players softer.
 */
public class HoundshotTest {
	@GameTest
	public void houndshotCountersPredators(GameTestHelper helper) {
		var gene = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE)
				.getValue(OriginOfSpawns.id("houndshot"));
		helper.assertTrue(gene.counters(ResourceKey.create(ModRegistries.PRESSURE, OriginOfSpawns.id("predator"))),
				"Houndshot counters predator");
		helper.succeed();
	}

	@GameTest
	public void aHoundshotSkeletonDoesNotRunFromAWolf(GameTestHelper helper) {
		Skeleton skeleton = SkeletonEffectsTest.skeletonWith(helper, new BlockPos(1, 1, 1), "test_houndshot");
		Skeleton plain = SkeletonEffectsTest.skeletonWith(helper, new BlockPos(1, 1, 4));
		Wolf wolf = WeakPressureEffectsTest.mobWith(helper, EntityTypes.WOLF, new BlockPos(3, 1, 2));
		helper.assertFalse(GeneBehaviors.flees(skeleton, Wolf.class, 6.0F, wolf), "Houndshot stays");
		helper.assertTrue(GeneBehaviors.flees(plain, Wolf.class, 6.0F, wolf), "a plain skeleton runs");
		helper.succeed();
	}

	@GameTest
	public void aHoundshotSkeletonTurnsOnTheWolfThatHuntsIt(GameTestHelper helper) {
		Skeleton skeleton = SkeletonEffectsTest.skeletonWith(helper, new BlockPos(1, 1, 1), "test_houndshot");
		Wolf wolf = WeakPressureEffectsTest.mobWith(helper, EntityTypes.WOLF, new BlockPos(4, 1, 1));
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		skeleton.setTarget(player);
		var turn = GeneEffects.of(skeleton).filter(GeneEffect.TurnOnHunters.class::isInstance)
				.map(GeneEffect.TurnOnHunters.class::cast).findFirst().orElseThrow();
		helper.assertTrue(GeneBehaviors.turnOnHunters(skeleton, helper.getLevel(), turn) == null, "no wolf hunts it yet");
		helper.assertValueEqual(skeleton.getTarget(), (Object) player, "it keeps the player");
		wolf.setTarget(skeleton);
		GeneBehaviors.turnOnHunters(skeleton, helper.getLevel(), turn);
		helper.assertValueEqual(skeleton.getTarget(), (Object) wolf, "the wolf that hunts it becomes its target");
		helper.succeed();
	}

	@GameTest
	public void houndshotArrowsHitWolvesHarderAndPlayersSofter(GameTestHelper helper) {
		var level = helper.getLevel();
		Skeleton skeleton = SkeletonEffectsTest.skeletonWith(helper, new BlockPos(1, 1, 1), "test_houndshot");
		Skeleton plain = SkeletonEffectsTest.skeletonWith(helper, new BlockPos(1, 1, 4));
		Wolf wolf = WeakPressureEffectsTest.mobWith(helper, EntityTypes.WOLF, new BlockPos(4, 1, 1));
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		var shot = level.damageSources().arrow(new Arrow(level, skeleton, new ItemStack(Items.ARROW), null), skeleton);
		var plainShot = level.damageSources().arrow(new Arrow(level, plain, new ItemStack(Items.ARROW), null), plain);
		float toWolf = GeneCombat.modifyDamage(wolf, shot, 4.0F) / GeneCombat.modifyDamage(wolf, plainShot, 4.0F);
		float toPlayer = GeneCombat.modifyDamage(player, shot, 4.0F) / GeneCombat.modifyDamage(player, plainShot, 4.0F);
		helper.assertTrue(Math.abs(toWolf - 1.5F) < 1.0E-4F, "50% more to a wolf: " + toWolf);
		helper.assertTrue(Math.abs(toPlayer - 0.9F) < 1.0E-4F, "10% less to a player: " + toPlayer);
		helper.succeed();
	}
}
