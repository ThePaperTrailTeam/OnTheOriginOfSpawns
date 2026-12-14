package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

/**
 * Checks the genes of a cow and a mooshroom: milk, drops, growth, panic, and the reused effects.
 */
public class CowEffectsTest {
	static int count(ServerPlayer player, Item item) {
		int count = 0;
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			ItemStack stack = player.getInventory().getItem(slot);
			if (stack.is(item)) {
				count += stack.getCount();
			}
		}
		return count;
	}

	static boolean givesRegeneration(ItemStack stack) {
		var consumable = stack.get(DataComponents.CONSUMABLE);
		return consumable != null && consumable.onConsumeEffects().stream().anyMatch(effect ->
				effect instanceof ApplyStatusEffectsConsumeEffect apply
						&& apply.effects().stream().anyMatch(instance -> instance.getEffect().equals(MobEffects.REGENERATION)));
	}

	@GameTest
	public void aDairyCowFillsASecondBucketAndItsMilkGivesRegeneration(GameTestHelper helper) {
		Cow cow = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2), "test_cow_milk");
		ServerPlayer player = PlayerPerksTest.player(helper);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET, 3));
		helper.assertTrue(cow.mobInteract(player, InteractionHand.MAIN_HAND).consumesAction(), "the player milks the cow");
		helper.assertValueEqual(count(player, Items.MILK_BUCKET), 2, "two buckets fill");
		helper.assertValueEqual(count(player, Items.BUCKET), 1, "one empty bucket stays");
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			ItemStack stack = player.getInventory().getItem(slot);
			if (stack.is(Items.MILK_BUCKET)) {
				helper.assertTrue(givesRegeneration(stack), "each bucket of the cow gives Regeneration");
			}
		}
		// With one bucket in the hand, nothing more happens.
		player.getInventory().clearContent();
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET, 1));
		cow.mobInteract(player, InteractionHand.MAIN_HAND);
		helper.assertValueEqual(count(player, Items.MILK_BUCKET), 1, "one bucket gives one milk");
		// The milk first removes all effects, and then it gives Regeneration.
		ItemStack milk = player.getItemInHand(InteractionHand.MAIN_HAND);
		player.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
		milk.finishUsingItem(helper.getLevel(), player);
		helper.assertFalse(player.hasEffect(MobEffects.POISON), "the milk removes the poison");
		helper.assertTrue(player.hasEffect(MobEffects.REGENERATION), "the milk gives Regeneration");
		helper.succeed();
	}

	@GameTest
	public void aPlainCowGivesPlainMilk(GameTestHelper helper) {
		Cow cow = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2));
		ServerPlayer player = PlayerPerksTest.player(helper);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET, 3));
		cow.mobInteract(player, InteractionHand.MAIN_HAND);
		helper.assertValueEqual(count(player, Items.MILK_BUCKET), 1, "one bucket fills");
		helper.assertFalse(givesRegeneration(new ItemStack(Items.MILK_BUCKET)), "plain milk gives no Regeneration");
		helper.succeed();
	}

	@GameTest
	public void aCowWithAMilkCooldownGivesMilkOnlyAfterTheCooldown(GameTestHelper helper) {
		Cow cow = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2), "test_cow_cooldown");
		ServerPlayer player = PlayerPerksTest.player(helper);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET, 4));
		helper.assertTrue(cow.mobInteract(player, InteractionHand.MAIN_HAND).consumesAction(), "the first milking works");
		helper.assertValueEqual(cow.mobInteract(player, InteractionHand.MAIN_HAND), InteractionResult.PASS,
				"the cow gives no milk in its cooldown");
		helper.assertValueEqual(count(player, Items.MILK_BUCKET), 1, "one milk");
		cow.setAttached(ModAttachments.MILKED_AT, helper.getLevel().getGameTime() - 30L * 20L);
		helper.assertTrue(cow.mobInteract(player, InteractionHand.MAIN_HAND).consumesAction(), "after 30 seconds the cow gives milk");
		helper.assertValueEqual(count(player, Items.MILK_BUCKET), 2, "two milks");
		helper.succeed();
	}

	@GameTest
	public void aDairyMooshroomFillsASecondBowl(GameTestHelper helper) {
		MushroomCow cow = MountEffectsTest.mob(helper, EntityTypes.MOOSHROOM, new BlockPos(2, 1, 2), "test_cow_milk");
		ServerPlayer player = PlayerPerksTest.player(helper);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOWL, 2));
		helper.assertTrue(cow.mobInteract(player, InteractionHand.MAIN_HAND).consumesAction(), "the player fills a bowl");
		helper.assertValueEqual(count(player, Items.MUSHROOM_STEW), 2, "two bowls fill");
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			ItemStack stack = player.getInventory().getItem(slot);
			if (stack.is(Items.MUSHROOM_STEW)) {
				helper.assertTrue(givesRegeneration(stack), "the stew gives Regeneration");
			}
		}
		helper.succeed();
	}

	static int dropped(GameTestHelper helper, net.minecraft.world.entity.Entity near, Item item) {
		return helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
				near.getBoundingBox().inflate(2.0), entity -> entity.getItem().is(item))
				.stream().mapToInt(entity -> entity.getItem().getCount()).sum();
	}

	@GameTest
	public void aBeeferCowDropsMoreBeefAndLeather(GameTestHelper helper) {
		Cow cow = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2), "test_cow_beef");
		cow.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(PlayerPerksTest.player(helper)), 1000.0F);
		// A vanilla cow drops 1 to 3 beef and 0 to 2 leather.
		int beef = dropped(helper, cow, Items.BEEF);
		int leather = dropped(helper, cow, Items.LEATHER);
		helper.assertTrue(beef >= 3 && beef <= 5, "2 more beef: " + beef);
		helper.assertTrue(leather >= 1 && leather <= 3, "1 more leather: " + leather);
		helper.succeed();
	}

	@GameTest
	public void aLeanCowOnFireStillDropsOneCookedBeef(GameTestHelper helper) {
		Cow cow = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2), "test_cow_lean");
		cow.igniteForSeconds(5.0F);
		cow.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(PlayerPerksTest.player(helper)), 1000.0F);
		helper.assertValueEqual(dropped(helper, cow, Items.COOKED_BEEF), 1, "the cow still drops one beef, and the fire cooks it");
		helper.assertValueEqual(dropped(helper, cow, Items.BEEF), 0, "no raw beef");
		helper.succeed();
	}

	@GameTest
	public void theExtraBeefOfACowOnFireIsCooked(GameTestHelper helper) {
		java.util.List<ItemStack> drops = new java.util.ArrayList<>(java.util.List.of(new ItemStack(Items.COOKED_BEEF, 2)));
		Cow cow = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2), "test_cow_beef");
		cow.igniteForSeconds(5.0F);
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.deathDrops(cow, helper.getLevel(), drops);
		int cooked = drops.stream().filter(stack -> stack.is(Items.COOKED_BEEF)).mapToInt(ItemStack::getCount).sum();
		helper.assertValueEqual(cooked, 4, "the 2 extra beef are cooked");
		helper.assertFalse(drops.stream().anyMatch(stack -> stack.is(Items.BEEF)), "no raw beef");
		helper.succeed();
	}

	@GameTest
	public void aHiderMooshroomGivesOneMoreMushroomToTheShears(GameTestHelper helper) {
		MushroomCow cow = MountEffectsTest.mob(helper, EntityTypes.MOOSHROOM, new BlockPos(2, 1, 2), "test_cow_beef");
		cow.shear(helper.getLevel(), net.minecraft.sounds.SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
		helper.assertValueEqual(dropped(helper, cow, Items.RED_MUSHROOM) + dropped(helper, cow, Items.BROWN_MUSHROOM), 6,
				"5 mushrooms and 1 more");
		helper.succeed();
	}

	@GameTest
	public void aWetNurseMakesTheCalvesNearItGrowTwiceAsFastOneTimeEachSecond(GameTestHelper helper) {
		var level = helper.getLevel();
		Cow nurse = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2), "test_cow_nurse");
		Cow second = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(3, 1, 2), "test_cow_nurse");
		Cow calf = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(4, 1, 4));
		calf.setAge(-24000);
		var aura = (io.github.stivengjekaj.originofspawns.definition.GeneEffect.GrowthAura)
				io.github.stivengjekaj.originofspawns.evolution.GeneEffects.of(nurse)
						.filter(io.github.stivengjekaj.originofspawns.definition.GeneEffect.GrowthAura.class::isInstance).findFirst().orElseThrow();
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.growthAura(nurse, level, aura);
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.growthAura(second, level, aura);
		helper.assertValueEqual(calf.getAge(), -24000 + 20, "the calf takes one more second of growth, one time in this second");
		Cow far = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2).offset(0, 0, 0));
		far.setAge(-24000);
		far.snapTo(nurse.position().add(9.0, 0.0, 0.0));
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.growthAura(nurse, level, aura);
		helper.assertValueEqual(far.getAge(), -24000, "a calf out of the radius does not take the aura");
		helper.succeed();
	}

	@GameTest
	public void aQuickFatteningCalfStartsOlderAndFoodMakesItGrowTwiceAsMuch(GameTestHelper helper) {
		var level = helper.getLevel();
		Cow mother = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2), "test_cow_nurse");
		Cow father = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(3, 1, 2), "test_cow_nurse");
		mother.spawnChildFromBreeding(level, father);
		var calves = level.getEntitiesOfClass(Cow.class, mother.getBoundingBox().inflate(3.0), Cow::isBaby);
		helper.assertValueEqual(calves.size(), 1, "the parents make one calf");
		Cow calf = calves.getFirst();
		helper.assertValueEqual(calf.getAge(), -16000, "the calf starts with its age divided by 1.5");
		// A mutation of 5% can take the gene from the calf, so the test gives the calf the gene for the food check.
		calf.setAttached(ModAttachments.GENES, new io.github.stivengjekaj.originofspawns.evolution.CarriedGenes(java.util.List.of(
				net.minecraft.resources.Identifier.fromNamespaceAndPath("originofspawns_test", "test_cow_nurse"))));
		int before = calf.getAge();
		calf.ageUp(10, true);
		helper.assertValueEqual(calf.getAge() - before, 400, "food gives two times the growth");
		Cow plain = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(5, 1, 5));
		plain.setAge(-20000);
		plain.ageUp(10, true);
		helper.assertValueEqual(plain.getAge(), -19800, "a plain calf grows as in vanilla");
		helper.succeed();
	}

	static io.github.stivengjekaj.originofspawns.mixin.PanicGoalInvoker panicGoal(Cow cow) {
		return (io.github.stivengjekaj.originofspawns.mixin.PanicGoalInvoker) ((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) cow).originofspawns$goalSelector().getAvailableGoals()
				.stream().map(net.minecraft.world.entity.ai.goal.WrappedGoal::getGoal)
				.filter(net.minecraft.world.entity.ai.goal.PanicGoal.class::isInstance)
				.map(net.minecraft.world.entity.ai.goal.PanicGoal.class::cast).findFirst().orElseThrow();
	}

	@GameTest
	public void aHornbearerPanicsThreeTimesAsLong(GameTestHelper helper) {
		long now = helper.getLevel().getGameTime();
		Cow slow = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2), "test_cow_panic");
		Cow plain = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(4, 1, 2));
		// The last hurt was 100 ticks ago: a vanilla cow panics for 40 ticks, this cow for 120.
		slow.setAttached(ModAttachments.PANIC_AT, now - 100L);
		plain.setAttached(ModAttachments.PANIC_AT, now - 100L);
		helper.assertTrue(panicGoal(slow).originofspawns$shouldPanic(), "the cow still panics after 100 ticks");
		helper.assertFalse(panicGoal(plain).originofspawns$shouldPanic(), "a plain cow does not panic after 100 ticks");
		slow.setAttached(ModAttachments.PANIC_AT, now - 130L);
		helper.assertFalse(panicGoal(slow).originofspawns$shouldPanic(), "after 120 ticks the panic ends");
		helper.succeed();
	}

	@GameTest
	public void aHerdPanicMakesTheCowsNearItPanicAndRunFaster(GameTestHelper helper) {
		var level = helper.getLevel();
		Cow caller = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2), "test_cow_panic");
		Cow near = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(5, 1, 2));
		Cow far = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(5, 1, 5));
		far.snapTo(caller.position().add(0.0, 0.0, 7.0));
		double speed = near.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
		caller.hurtServer(level, level.damageSources().playerAttack(PlayerPerksTest.player(helper)), 1.0F);
		helper.assertTrue(panicGoal(near).originofspawns$shouldPanic(), "the cow in 6 blocks panics with the caller");
		helper.assertTrue(Math.abs(near.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)
				- speed * 1.2) < 1.0E-4, "the cow runs 20% faster");
		helper.assertFalse(panicGoal(far).originofspawns$shouldPanic(), "a cow out of the radius does not panic");
		near.setAttached(ModAttachments.PANIC_UNTIL, level.getGameTime());
		panicGoal(near).originofspawns$shouldPanic();
		helper.assertTrue(Math.abs(near.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)
				- speed) < 1.0E-4, "the speed goes back when the call ends");
		helper.succeed();
	}

	@GameTest
	public void aHerdGuardHitsAHostileMobNearACalfOneTimeEachCooldown(GameTestHelper helper) {
		var level = helper.getLevel();
		Cow guard = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2), "test_cow_guard");
		Cow calf = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(4, 1, 2));
		calf.setAge(-24000);
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(4, 1, 2));
		var player = PlayerPerksTest.player(helper);
		player.snapTo(calf.position());
		var effect = (io.github.stivengjekaj.originofspawns.definition.GeneEffect.GuardYoung)
				io.github.stivengjekaj.originofspawns.evolution.GeneEffects.of(guard)
						.filter(io.github.stivengjekaj.originofspawns.definition.GeneEffect.GuardYoung.class::isInstance).findFirst().orElseThrow();
		float health = zombie.getHealth();
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.guardYoung(guard, level, effect);
		// The armor of the zombie takes a small part of the 2 damage.
		helper.assertTrue(zombie.getHealth() < health - 1.5F, "the guard hits the zombie near the calf: " + zombie.getHealth());
		float after = zombie.getHealth();
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.guardYoung(guard, level, effect);
		helper.assertValueEqual(zombie.getHealth(), after, "no second hit in the cooldown");
		helper.assertValueEqual(player.getHealth(), player.getMaxHealth(), "the guard does not hit the player");
		helper.succeed();
	}

	@GameTest
	public void aSunbleachedCowBurnsNoLongerThanTwoSeconds(GameTestHelper helper) {
		Cow cow = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2), "test_cow_burn");
		Cow plain = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(4, 1, 2));
		cow.igniteForSeconds(8.0F);
		plain.igniteForSeconds(8.0F);
		helper.runAfterDelay(2, () -> {
			helper.assertTrue(cow.getRemainingFireTicks() <= 40, "the fire of the cow lasts 2 seconds at most: " + cow.getRemainingFireTicks());
			helper.assertTrue(plain.getRemainingFireTicks() > 100, "a plain cow burns longer");
			helper.succeed();
		});
	}

	@GameTest
	public void aDroverIsFasterOnALead(GameTestHelper helper) {
		Cow cow = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2), "test_cow_drove");
		var speed = net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED;
		double base = cow.getAttributeValue(speed);
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.onLead(cow), "a free cow is not on a lead");
		cow.setLeashedTo(PlayerPerksTest.player(helper), true);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.onLead(cow), "the cow is on a lead");
		helper.succeedWhen(() -> helper.assertTrue(Math.abs(cow.getAttributeValue(speed) - base * 1.2) < 1.0E-4,
				"the cow on a lead is 20% faster: " + cow.getAttributeValue(speed)));
	}

	@GameTest
	public void aShearedMooshroomBecomesACowThatKeepsItsGenes(GameTestHelper helper) {
		MushroomCow mooshroom = MountEffectsTest.mob(helper, EntityTypes.MOOSHROOM, new BlockPos(2, 1, 2), "test_cow_milk", "test_cow_beef");
		var genes = mooshroom.getAttached(ModAttachments.GENES).genes();
		mooshroom.shear(helper.getLevel(), net.minecraft.sounds.SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
		var cows = helper.getLevel().getEntitiesOfClass(Cow.class, mooshroom.getBoundingBox().inflate(2.0), cow -> true);
		helper.assertValueEqual(cows.size(), 1, "the mooshroom becomes a cow");
		helper.assertValueEqual(cows.getFirst().getAttached(ModAttachments.GENES).genes(), genes, "the cow keeps the genes");
		helper.succeed();
	}

	@GameTest
	public void theGenesOfTheCowLoadForTheCowAndTheMooshroom(GameTestHelper helper) {
		var registry = helper.getLevel().registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE);
		var cow = io.github.stivengjekaj.originofspawns.evolution.Evolution.genesOf(registry, EntityTypes.COW).stream()
				.map(entry -> entry.getKey().identifier()).filter(id -> id.getNamespace().equals("originofspawns")).sorted().toList();
		var mooshroom = io.github.stivengjekaj.originofspawns.evolution.Evolution.genesOf(registry, EntityTypes.MOOSHROOM).stream()
				.map(entry -> entry.getKey().identifier()).filter(id -> id.getNamespace().equals("originofspawns")).sorted().toList();
		helper.assertTrue(!cow.isEmpty(), "the cow has genes");
		helper.assertValueEqual(mooshroom, cow, "the mooshroom carries the genes of the cow");
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void aCowWithAPushOnHurtPushesItsAttackerAboutThreeBlocks(GameTestHelper helper) {
		Cow cow = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2), "test_cow_horns");
		// A zombie with no AI does not move, so this zombie has AI with no goals, and no genes that change its knockback.
		var zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(3, 1, 2));
		HybridTest.clearGenes(helper.getLevel(), zombie);
		zombie.setAttached(ModAttachments.GENES, new io.github.stivengjekaj.originofspawns.evolution.CarriedGenes(java.util.List.of()));
		var start = zombie.position();
		cow.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(zombie), 1.0F);
		helper.runAfterDelay(40, () -> {
			double moved = zombie.position().subtract(start).horizontalDistance();
			helper.assertTrue(moved > 2.0 && moved < 4.5, "the zombie moves about 3 blocks: " + moved);
			helper.succeed();
		});
	}

	@GameTest
	public void aCowWithAHigherSafeFallTakesNoFallDamageFromFiveBlocksAndWalksOnPowderSnow(GameTestHelper helper) {
		Cow cow = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2), "test_cow_horns");
		io.github.stivengjekaj.originofspawns.evolution.GeneEffects.applyAttributes(cow,
				io.github.stivengjekaj.originofspawns.evolution.GeneEffects.sources(helper.getLevel().registryAccess(),
						cow.getAttached(ModAttachments.GENES)));
		Cow plain = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(4, 1, 2));
		cow.causeFallDamage(5.0, 1.0F, helper.getLevel().damageSources().fall());
		plain.causeFallDamage(5.0, 1.0F, helper.getLevel().damageSources().fall());
		helper.assertValueEqual(cow.getHealth(), cow.getMaxHealth(), "no damage from 5 blocks");
		helper.assertTrue(plain.getHealth() < plain.getMaxHealth(), "a plain cow takes damage from 5 blocks");
		helper.assertTrue(net.minecraft.world.level.block.PowderSnowBlock.canEntityWalkOnPowderSnow(cow), "the cow walks on powder snow");
		helper.assertFalse(net.minecraft.world.level.block.PowderSnowBlock.canEntityWalkOnPowderSnow(plain), "a plain cow sinks");
		helper.succeed();
	}
}
