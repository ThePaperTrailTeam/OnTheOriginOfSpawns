package io.github.stivengjekaj.originofspawns.test;

import java.util.Set;

import io.github.stivengjekaj.originofspawns.definition.DeathCondition;
import io.github.stivengjekaj.originofspawns.definition.GeneEffect.When;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.BehaviorState;
import io.github.stivengjekaj.originofspawns.mixin.AbstractSkeletonAccessor;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.skeleton.Bogged;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Tests the effects that the bogged genes use: mud, rot, water, and mushrooms.
 */
public class BoggedEffectsTest {
	@GameTest
	public void mudAndRotGroundAreStates(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 0, 1), Blocks.MUD);
		helper.setBlock(new BlockPos(3, 0, 1), Blocks.MOSS_BLOCK);
		helper.setBlock(new BlockPos(5, 0, 1), Blocks.STONE);
		Bogged onMud = boggedWith(helper, new BlockPos(1, 1, 1));
		Bogged onMoss = boggedWith(helper, new BlockPos(3, 1, 1));
		Bogged onStone = boggedWith(helper, new BlockPos(5, 1, 1));
		helper.assertTrue(GeneCombat.test(onMud, When.WET_GROUND), "mud is wet ground");
		helper.assertTrue(GeneCombat.test(onMud, When.ON_ROT_GROUND), "mud is rot ground");
		helper.assertTrue(GeneCombat.test(onMoss, When.DRY_GROUND), "moss is dry ground");
		helper.assertTrue(GeneCombat.test(onMoss, When.ON_ROT_GROUND), "moss is rot ground");
		helper.assertTrue(GeneCombat.test(onStone, When.DRY_GROUND), "stone is dry ground");
		helper.assertFalse(GeneCombat.test(onStone, When.ON_ROT_GROUND), "stone is not rot ground");
		helper.succeed();
	}

	@GameTest
	public void aTargetInWaterIsAState(GameTestHelper helper) {
		helper.setBlock(new BlockPos(4, 1, 1), Blocks.WATER);
		Bogged bogged = boggedWith(helper, new BlockPos(1, 1, 1));
		Pig pig = CreeperEffectsTest.plainPig(helper, new BlockPos(1, 1, 4));
		bogged.setTarget(pig);
		helper.assertFalse(GeneCombat.test(bogged, When.TARGET_IN_WATER), "a target on land");
		Pig swimmer = CreeperEffectsTest.plainPig(helper, new BlockPos(4, 1, 1));
		bogged.setTarget(swimmer);
		helper.succeedWhen(() -> helper.assertTrue(GeneCombat.test(bogged, When.TARGET_IN_WATER), "a target in water"));
	}

	@GameTest
	public void leechboneHealsOnHitsOnlyOnWetGround(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 0, 1), Blocks.MUD);
		helper.setBlock(new BlockPos(4, 0, 1), Blocks.STONE);
		Bogged wet = boggedWith(helper, new BlockPos(1, 1, 1), "test_leechbone");
		Bogged dry = boggedWith(helper, new BlockPos(4, 1, 1), "test_leechbone");
		Pig pig = CreeperEffectsTest.plainPig(helper, new BlockPos(2, 1, 4));
		wet.setHealth(5.0F);
		dry.setHealth(5.0F);
		GeneCombat.onProjectileHit(wet, pig);
		GeneCombat.onProjectileHit(dry, pig);
		helper.assertValueEqual(wet.getHealth(), 6.0F, "a hit heals 1 on mud");
		helper.assertValueEqual(dry.getHealth(), 5.0F, "no heal on stone");
		helper.succeed();
	}

	@GameTest
	public void shearedMushroomsGrowBack(GameTestHelper helper) {
		Bogged bogged = boggedWith(helper, new BlockPos(1, 1, 1), "test_regrow");
		bogged.setHealth(4.0F);
		bogged.shear(helper.getLevel(), SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
		helper.assertTrue(bogged.isSheared(), "the shear works");
		long sheared = bogged.getAttached(ModAttachments.SHEAR_TIME);
		Set<DeathCondition> facts = Evolution.facts(bogged, helper.getLevel().damageSources().generic(), helper.getLevel());
		helper.assertTrue(facts.contains(DeathCondition.SHEARS), "a sheared death counts for the shears pressure");
		bogged.tickCount = 20;
		GeneBehaviors.tick(bogged, helper.getLevel());
		helper.assertTrue(bogged.isSheared(), "the mushrooms do not grow back at once");
		bogged.setAttached(ModAttachments.SHEAR_TIME, sheared - 600L);
		GeneBehaviors.tick(bogged, helper.getLevel());
		helper.assertFalse(bogged.isSheared(), "the mushrooms grow back after 30 seconds");
		helper.assertValueEqual(bogged.getHealth(), 10.0F, "it heals 6");
		helper.succeed();
	}

	@GameTest
	public void dryFollowsTheBiome(GameTestHelper helper) {
		Bogged bogged = boggedWith(helper, new BlockPos(2, 1, 2));
		biome(helper, "minecraft:plains");
		helper.assertTrue(Evolution.facts(bogged, helper.getLevel().damageSources().generic(), helper.getLevel())
				.contains(DeathCondition.DRY), "a death in the plains is dry");
		biome(helper, "minecraft:swamp");
		helper.assertFalse(Evolution.facts(bogged, helper.getLevel().damageSources().generic(), helper.getLevel())
				.contains(DeathCondition.DRY), "a death in the swamp is not dry");
		helper.succeed();
	}

	@GameTest
	public void damageWhenWetCanBeOnlyForSomeDamage(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 0, 1), Blocks.MUD);
		Bogged bogged = boggedWith(helper, new BlockPos(1, 1, 1), "test_mudcake");
		Bogged shooter = boggedWith(helper, new BlockPos(4, 1, 4));
		var arrow = new net.minecraft.world.entity.projectile.arrow.Arrow(helper.getLevel(), shooter,
				new ItemStack(Items.ARROW), null);
		var sources = helper.getLevel().damageSources();
		helper.assertValueEqual(GeneCombat.modifyDamage(bogged, sources.arrow(arrow, shooter), 4.0F), 2.0F,
				"an arrow on mud does half damage");
		helper.assertValueEqual(GeneCombat.modifyDamage(bogged, sources.generic(), 4.0F), 4.0F,
				"other damage on mud is full");
		helper.succeed();
	}

	@GameTest
	public void aMeleeOnlyHurtEffectSkipsArrows(GameTestHelper helper) {
		Bogged bogged = boggedWith(helper, new BlockPos(1, 1, 1), "test_rotting_touch");
		Pig pig = CreeperEffectsTest.plainPig(helper, new BlockPos(3, 1, 1));
		var skeleton = helper.spawnWithNoFreeWill(EntityTypes.SKELETON, new BlockPos(1, 1, 4));
		var arrow = new net.minecraft.world.entity.projectile.arrow.Arrow(helper.getLevel(), skeleton,
				new ItemStack(Items.ARROW), null);
		GeneCombat.onHurt(bogged, helper.getLevel().damageSources().arrow(arrow, skeleton));
		helper.assertFalse(skeleton.hasEffect(net.minecraft.world.effect.MobEffects.POISON), "an arrow gives no Poison");
		GeneCombat.onHurt(bogged, helper.getLevel().damageSources().mobAttack(pig));
		helper.assertTrue(pig.hasEffect(net.minecraft.world.effect.MobEffects.POISON), "a melee hit gives Poison");
		helper.succeed();
	}

	@GameTest
	public void eachHurtEffectHasItsOwnCooldown(GameTestHelper helper) {
		Bogged bogged = boggedWith(helper, new BlockPos(1, 1, 1), "test_rotting_touch", "test_hurt_blind",
				"test_hurt_nausea");
		Pig pig = CreeperEffectsTest.plainPig(helper, new BlockPos(3, 1, 1));
		GeneCombat.onHurt(bogged, helper.getLevel().damageSources().mobAttack(pig));
		helper.assertTrue(pig.hasEffect(net.minecraft.world.effect.MobEffects.POISON), "the first hit gives Poison");
		helper.assertTrue(pig.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS), "the first hit gives Blindness");
		helper.assertTrue(pig.hasEffect(net.minecraft.world.effect.MobEffects.NAUSEA), "the first hit gives Nausea");
		pig.removeAllEffects();
		GeneCombat.onHurt(bogged, helper.getLevel().damageSources().mobAttack(pig));
		helper.assertTrue(pig.hasEffect(net.minecraft.world.effect.MobEffects.POISON), "Poison has no cooldown");
		helper.assertFalse(pig.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS), "Blindness waits");
		helper.assertFalse(pig.hasEffect(net.minecraft.world.effect.MobEffects.NAUSEA), "Nausea waits");
		helper.succeed();
	}

	@GameTest
	public void venomArrowsCarryTheGenePoison(GameTestHelper helper) {
		Bogged bogged = boggedWith(helper, new BlockPos(1, 1, 1), "test_venom_arrows");
		AbstractArrow arrow = ((AbstractSkeletonAccessor) bogged).originofspawns$getArrow(new ItemStack(Items.ARROW), 1.0F,
				new ItemStack(Items.BOW));
		PotionContents contents = arrow.getPickupItemStackOrigin().getOrDefault(DataComponents.POTION_CONTENTS,
				PotionContents.EMPTY);
		helper.assertTrue(contents.customEffects().stream().anyMatch(effect -> effect.is(MobEffects.POISON)
				&& effect.getAmplifier() == 1 && effect.getDuration() == 240), "a Poison II of 12 seconds: " + contents);
		// The vanilla bogged arrow also has a Poison. The target keeps the stronger Poison, which is the Poison of the gene.
		Pig pig = CreeperEffectsTest.plainPig(helper, new BlockPos(3, 1, 3));
		contents.forEachEffect(effect -> pig.addEffect(new MobEffectInstance(effect)), 1.0F);
		MobEffectInstance poison = pig.getEffect(MobEffects.POISON);
		helper.assertTrue(poison != null && poison.getAmplifier() == 1 && poison.getDuration() == 240,
				"the target gets a Poison II of 12 seconds: " + poison);
		helper.succeed();
	}

	@GameTest
	public void mudburrowNeedsMudUnderTheSpot(GameTestHelper helper) {
		for (int x = 0; x < 6; x++) {
			for (int z = 0; z < 6; z++) {
				helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
				helper.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
			}
		}
		Bogged bogged = boggedWith(helper, new BlockPos(0, 3, 0), "test_mudburrow");
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(4, 3, 4))));
		double surface = bogged.getY();
		GeneBehaviors.onSpawn(bogged, helper.getLevel(), EntitySpawnReason.NATURAL);
		helper.assertValueEqual(bogged.getY(), surface, "the bogged stays on stone");
		helper.assertValueEqual(bogged.getAttachedOrElse(ModAttachments.STATE, BehaviorState.NONE).riseTicks(), 0,
				"the bogged does not rise on stone");
		for (int x = 0; x < 6; x++) {
			for (int z = 0; z < 6; z++) {
				helper.setBlock(new BlockPos(x, 1, z), Blocks.MUD);
				helper.setBlock(new BlockPos(x, 2, z), Blocks.MUD);
			}
		}
		GeneBehaviors.onSpawn(bogged, helper.getLevel(), EntitySpawnReason.NATURAL);
		helper.assertValueEqual(bogged.getY(), helper.absoluteVec(new Vec3(0.0, 1.0, 0.0)).y, "2 blocks under the mud");
		helper.assertTrue(bogged.getAttachedOrElse(ModAttachments.STATE, BehaviorState.NONE).riseTicks() > 0,
				"the bogged rises out of the mud");
		double distance = Math.hypot(bogged.getX() - player.getX(), bogged.getZ() - player.getZ());
		helper.assertTrue(distance <= 3.0, "the bogged is next to the player, at " + distance);
		helper.succeed();
	}

	private static void biome(GameTestHelper helper, String biome) {
		BlockPos from = helper.absolutePos(new BlockPos(0, 0, 0));
		BlockPos to = helper.absolutePos(new BlockPos(5, 4, 5));
		helper.getLevel().getServer().getCommands().performPrefixedCommand(
				helper.getLevel().getServer().createCommandSourceStack().withSuppressedOutput(),
				"fillbiome " + from.getX() + " " + from.getY() + " " + from.getZ() + " "
						+ to.getX() + " " + to.getY() + " " + to.getZ() + " " + biome);
	}

	static Bogged boggedWith(GameTestHelper helper, BlockPos pos, String... genes) {
		Bogged bogged = EntityTypes.BOGGED.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		bogged.setAttached(ModAttachments.GENES, new CarriedGenes(java.util.Arrays.stream(genes)
				.map(gene -> Identifier.fromNamespaceAndPath("originofspawns_test", gene)).toList()));
		bogged.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
		bogged.setNoAi(true);
		bogged.setPersistenceRequired();
		bogged.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(pos)), 0.0F, 0.0F);
		helper.getLevel().addFreshEntity(bogged);
		return bogged;
	}
}
