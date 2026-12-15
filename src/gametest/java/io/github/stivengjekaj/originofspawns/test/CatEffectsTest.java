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

	@GameTest
	public void aHearthcatHealsItsStillOwnerAndGuardsIt(GameTestHelper helper) {
		var level = helper.getLevel();
		var player = PlayerPerksTest.player(helper);
		Cat cat = cat(helper, new BlockPos(3, 1, 3), "test_cat_hearth");
		cat.tame(player);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.owner(cat) == player, "the player owns the cat");
		player.setHealth(10.0F);
		long now = level.getGameTime();
		var regen = new GeneEffect.OwnerRegen(1.0F, 6.0F, 4.0F, true);
		cat.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.OWNER_MOVED_AT, now);
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.ownerRegen(cat, player, regen, now), "the owner moved now");
		cat.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.OWNER_MOVED_AT, now - 60L);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.ownerRegen(cat, player, regen, now), "a still owner heals");
		helper.assertValueEqual(player.getHealth(), 11.0F, "1 health");
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.ownerRegen(cat, player, regen, now + 20L), "not again in 6 seconds");
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(3, 1, 5));
		zombie.snapTo(player.position().add(1.0, 0.0, 0.0));
		var aura = new GeneEffect.OwnerAura(MobEffects.SLOWNESS, 3.0F, 4.0F, 10.0F, 8.0F);
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.ownerAura(cat, player, level, aura), 1, "one hostile mob");
		helper.assertTrue(zombie.hasEffect(MobEffects.SLOWNESS), "the zombie gets Slowness");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.ownerAura(cat, player, level, aura), 0, "not again in 10 seconds");
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.onOwnerWakes(cat, player);
		helper.assertTrue(player.hasEffect(MobEffects.REGENERATION), "the owner wakes with Regeneration");
		helper.succeed();
	}

	@GameTest
	public void aFaithfulCatTeleportsFromSixBlocksAndATrustingOcelotHasAnOwner(GameTestHelper helper) {
		var player = PlayerPerksTest.player(helper);
		Cat faithful = cat(helper, new BlockPos(1, 1, 1), "test_cat_hearth");
		Cat plain = cat(helper, new BlockPos(1, 1, 2));
		faithful.tame(player);
		plain.tame(player);
		player.snapTo(faithful.position().add(8.0, 0.0, 0.0));
		helper.assertTrue(faithful.shouldTryTeleportToOwner(), "the faithful cat teleports from 8 blocks");
		helper.assertFalse(plain.shouldTryTeleportToOwner(), "a plain cat waits until 12 blocks");
		var ocelot = MountEffectsTest.mob(helper, EntityTypes.OCELOT, new BlockPos(5, 1, 5));
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.owner(ocelot) == null, "a wild ocelot has no owner");
		helper.succeed();
	}

	@GameTest
	public void aGifterGivesARareGiftAKillDropAndADailyGift(GameTestHelper helper) {
		var level = helper.getLevel();
		var player = PlayerPerksTest.player(helper);
		Cat cat = cat(helper, new BlockPos(3, 1, 3), "test_cat_gifter");
		cat.tame(player);
		java.util.List<net.minecraft.world.item.ItemStack> gifts = new java.util.ArrayList<>();
		cat.dropFromGiftLootTable(level, net.minecraft.world.level.storage.loot.BuiltInLootTables.CAT_MORNING_GIFT,
				(server, stack) -> gifts.add(stack));
		helper.assertValueEqual(gifts.size(), 1, "one gift");
		helper.assertTrue(gifts.get(0).is(net.minecraft.world.item.Items.PHANTOM_MEMBRANE)
				|| gifts.get(0).is(net.minecraft.world.item.Items.RABBIT_FOOT), "a rare gift: " + gifts.get(0));
		var chicken = MountEffectsTest.mob(helper, EntityTypes.CHICKEN, new BlockPos(3, 1, 5));
		chicken.hurtServer(level, cat.damageSources().mobAttack(cat), 100.0F);
		helper.assertValueEqual(cat.hasAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.KILL_DROP),
				level.isDarkOutside(), "the cat keeps a drop only at night");
		cat.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.KILL_DROP,
				new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.FEATHER));
		gifts.clear();
		cat.dropFromGiftLootTable(level, net.minecraft.world.level.storage.loot.BuiltInLootTables.CAT_MORNING_GIFT,
				(server, stack) -> gifts.add(stack));
		helper.assertTrue(gifts.size() == 1 && gifts.get(0).is(net.minecraft.world.item.Items.FEATHER), "the kept drop");
		helper.assertFalse(cat.hasAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.KILL_DROP),
				"the cat gives the kept drop one time");
		long dawn = 24000L * 5L + 100L;
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.dailyGift(cat, player, level, dawn),
				"a gift at dawn");
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.dailyGift(cat, player, level, dawn + 200L),
				"one gift each day");
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.dailyGift(cat, player, level,
				24000L * 6L + 5000L), "no gift at noon");
		helper.assertValueEqual(level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
				player.getBoundingBox().inflate(1.0)).size(), 1, "the gift lies at the owner");
		helper.succeed();
	}

	@GameTest
	public void aPercherHitsHarderFromAboveAndRestsMoreOften(GameTestHelper helper) {
		var level = helper.getLevel();
		Cat cat = cat(helper, new BlockPos(1, 4, 1), "test_cat_percher");
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 2));
		// A mob with no AI has no physics, so the cat stays in the air 3 blocks above the zombie.
		helper.assertValueEqual(GeneCombat.modifyDamage(zombie, level.damageSources().mobAttack(cat), 2.0F), 5.0F,
				"3 more damage from 3 blocks above");
		cat.snapTo(cat.getX(), zombie.getY() + 1.0, cat.getZ());
		helper.assertValueEqual(GeneCombat.modifyDamage(zombie, level.damageSources().mobAttack(cat), 2.0F), 2.0F,
				"no more damage from 1 block above");
		helper.assertValueEqual(GeneBehaviors.restDelay(cat, 400), 200, "two times as often");
		helper.assertValueEqual(GeneBehaviors.restDelay(cat(helper, new BlockPos(3, 1, 3)), 400), 400, "a plain cat");
		helper.succeed();
	}

	@GameTest
	public void flatGroundIsFalseOnAnEdge(GameTestHelper helper) {
		Cat flat = helper.spawnWithNoFreeWill(EntityTypes.CAT, new BlockPos(2, 1, 2));
		helper.setBlock(new BlockPos(5, 1, 5), net.minecraft.world.level.block.Blocks.STONE);
		Cat edge = helper.spawnWithNoFreeWill(EntityTypes.CAT, new BlockPos(5, 2, 5));
		helper.succeedWhen(() -> {
			helper.assertTrue(flat.onGround() && edge.onGround(), "both cats stand");
			helper.assertTrue(GeneCombat.test(flat, GeneEffect.When.FLAT_GROUND), "flat ground");
			helper.assertFalse(GeneCombat.test(edge, GeneEffect.When.FLAT_GROUND), "a cat on a block is on an edge");
		});
	}
}
