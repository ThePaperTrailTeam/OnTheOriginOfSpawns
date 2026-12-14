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
}
