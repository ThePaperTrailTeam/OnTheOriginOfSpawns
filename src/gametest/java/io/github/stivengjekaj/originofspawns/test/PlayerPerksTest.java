package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.definition.Perk;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.player.PlayerEffects;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerPerks;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the perks of a player: the slots, the XP cost, the pairs, and the gains and the costs of the perks.
 */
public class PlayerPerksTest {
	private static final List<String> PERKS = List.of("thick_hide", "night_eyes", "cold_blood", "gills", "lean_frame",
			"scent_mask", "hollow_bones", "hard_shell", "heat_sink", "ruminant", "carnivore", "fat_stores", "adrenaline",
			"axolotl_blood", "venom_glands", "echolocation", "keen_nose", "long_arms", "claws", "gecko_pads",
			"spring_legs", "camouflage_skin", "nocturnal", "hibernation", "pack_instinct", "symbiosis", "immune_memory",
			"tough_stomach", "bioluminescence", "mimic_scent");

	static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath("originofspawns", path);
	}

	/**
	 * Puts the perks in the slots of the player, with all slots open.
	 */
	static PlayerEvolution give(ServerPlayer player, String... perks) {
		PlayerEvolution data = PlayerEvolution.of(player);
		data.openSlots = 8;
		for (int index = 0; index < PlayerEvolution.PERK_SLOTS; index++) {
			data.slots.set(index, index < perks.length
					? new PlayerEvolution.Slot(Optional.of(id(perks[index])), 0L) : PlayerEvolution.Slot.EMPTY);
		}
		data.save(player);
		PlayerEffects.refreshAttributes(player);
		return PlayerEvolution.of(player);
	}

	static ServerPlayer player(GameTestHelper helper) {
		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(new Vec3(3.5, 1.0, 3.5)));
		return player;
	}

	@GameTest
	public void theThirtyPerksLoadWithTheirCostsAndTheirPairs(GameTestHelper helper) {
		var perks = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.PERK);
		for (String name : PERKS) {
			Perk perk = perks.getValue(id(name));
			helper.assertTrue(perk != null, "the perk " + name + " loads");
			helper.assertTrue(List.of(5, 10, 15).contains(perk.xpCost()), "the XP cost of " + name);
			helper.assertTrue(!perk.gains().isEmpty(), name + " has a gain");
			for (var other : perk.incompatibleWith()) {
				helper.assertTrue(perks.getValue(other.identifier()).incompatibleWith().stream()
						.anyMatch(key -> key.identifier().equals(id(name))), "the pair of " + name + " goes both ways");
			}
		}
		long pairs = PERKS.stream().mapToLong(name -> perks.getValue(id(name)).incompatibleWith().size()).sum();
		helper.assertValueEqual(pairs, 10L, "five pairs, each named by both perks");
		helper.succeed();
	}

	@GameTest
	public void aPerkCostsItsXpTheSlotMustBeOpenAndAPairIsForbidden(GameTestHelper helper) {
		ServerPlayer player = player(helper);
		PlayerEvolution data = PlayerEvolution.of(player);
		data.openSlots = 2;
		data.save(player);
		player.setExperienceLevels(12);
		helper.assertValueEqual(PlayerPerks.put(player, 0, id("thick_hide")), PlayerPerks.Result.DONE, "the first perk");
		helper.assertValueEqual(player.experienceLevel, 2, "thick hide costs 10 levels");
		helper.assertValueEqual(PlayerPerks.put(player, 1, id("lean_frame")), PlayerPerks.Result.FORBIDDEN_PAIR,
				"lean frame and thick hide are a pair");
		helper.assertValueEqual(PlayerPerks.put(player, 1, id("thick_hide")), PlayerPerks.Result.ALREADY_IN_SLOT,
				"a perk takes one slot only");
		helper.assertValueEqual(PlayerPerks.put(player, 1, id("gills")), PlayerPerks.Result.NOT_ENOUGH_XP,
				"gills cost 10 levels");
		helper.assertValueEqual(PlayerPerks.put(player, 2, id("claws")), PlayerPerks.Result.SLOT_CLOSED,
				"the slot 4 is closed at 2 open perk slots");
		PlayerPerks.remove(player, 0);
		helper.assertValueEqual(player.experienceLevel, 2, "a removal costs nothing");
		data = PlayerEvolution.of(player);
		helper.assertTrue(data.slots.getFirst().perk().isEmpty(), "the slot is empty");
		helper.assertTrue(data.parked.stream().anyMatch(parked -> parked.perk().equals(id("thick_hide"))),
				"the removed perk is parked");
		data.school = Optional.of(PlayerEvolution.School.LAMARCK);
		data.save(player);
		helper.assertValueEqual(PlayerPerks.put(player, 1, id("gills")), PlayerPerks.Result.DONE, "Lamarck pays no XP");
		helper.assertValueEqual(player.experienceLevel, 2, "no levels for Lamarck");
		helper.succeed();
	}

	@GameTest
	public void thickHideHollowBonesAndHeatSinkChangeTheDamage(GameTestHelper helper) {
		ServerPlayer player = player(helper);
		double speed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
		give(player, "thick_hide", "hollow_bones", "heat_sink");
		var sources = player.damageSources();
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, sources.generic(), 10.0F) - 9.0F) < 1e-4,
				"10% less damage");
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, sources.fall(), 10.0F) - 10.0F * 0.9F * 0.6F) < 1e-4,
				"40% less fall damage");
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, sources.lava(), 10.0F) - 10.0F * 0.9F * 0.6F) < 1e-4,
				"40% less lava damage");
		helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - speed * 0.9) < 1e-6,
				"10% less speed");
		helper.assertTrue(Math.abs(PlayerPerks.product(player, GeneEffect.KnockbackTaken.class,
				effect -> ((GeneEffect.KnockbackTaken) effect).multiplier()) - 1.3) < 1e-6, "30% more knockback");
		helper.succeed();
	}

	@GameTest
	public void ruminantAndCarnivoreChangeTheFood(GameTestHelper helper) {
		ServerPlayer player = player(helper);
		give(player, "ruminant");
		ItemStack steak = new ItemStack(Items.COOKED_BEEF);
		helper.assertValueEqual(PlayerPerks.food(player, steak, steak.get(DataComponents.FOOD)).nutrition(), 4,
				"meat gives half food");
		give(player, "carnivore");
		ItemStack beef = new ItemStack(Items.BEEF);
		helper.assertValueEqual(PlayerPerks.food(player, beef, beef.get(DataComponents.FOOD)).nutrition(), 8,
				"raw beef gives the food of cooked beef");
		ItemStack bread = new ItemStack(Items.BREAD);
		helper.assertValueEqual(PlayerPerks.food(player, bread, bread.get(DataComponents.FOOD)).nutrition(), 3,
				"plant food gives half food");
		helper.succeed();
	}

	@GameTest
	public void aRuminantEatsGrass(GameTestHelper helper) {
		ServerPlayer player = player(helper);
		give(player, "ruminant");
		BlockPos pos = new BlockPos(1, 1, 1);
		helper.setBlock(pos, Blocks.GRASS_BLOCK);
		player.getFoodData().setFoodLevel(10);
		BlockPos absolute = helper.absolutePos(pos);
		var result = PlayerPerks.graze(player, helper.getLevel(), InteractionHand.MAIN_HAND,
				new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false));
		helper.assertTrue(result.consumesAction(), "the use eats the grass");
		helper.assertBlockPresent(Blocks.DIRT, pos);
		helper.assertValueEqual(player.getFoodData().getFoodLevel(), 11, "one food");
		helper.succeed();
	}

	@GameTest
	public void aToughStomachStopsTheBadEffectsOfFood(GameTestHelper helper) {
		ServerPlayer player = player(helper);
		give(player, "tough_stomach");
		new ItemStack(Items.SPIDER_EYE).finishUsingItem(helper.getLevel(), player);
		helper.assertTrue(!player.hasEffect(MobEffects.POISON), "a spider eye gives no poison");
		give(player);
		new ItemStack(Items.SPIDER_EYE).finishUsingItem(helper.getLevel(), player);
		helper.assertTrue(player.hasEffect(MobEffects.POISON), "with no perk a spider eye poisons");
		helper.succeed();
	}

	@GameTest
	public void immuneMemoryShortensTheBadEffectsThatThePlayerSurvived(GameTestHelper helper) {
		ServerPlayer player = player(helper);
		PlayerEvolution data = give(player, "immune_memory");
		data.survivedEffects.put(Identifier.withDefaultNamespace("poison"), 2);
		data.save(player);
		player.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
		helper.assertValueEqual(player.getEffect(MobEffects.POISON).getDuration(), 60, "two survived poisons: 40% shorter");
		player.removeEffect(MobEffects.POISON);
		helper.assertValueEqual(PlayerEvolution.of(player).survivedEffects.get(Identifier.withDefaultNamespace("poison")), 3,
				"the player survived one more poison");
		player.addEffect(new MobEffectInstance(MobEffects.SPEED, 100));
		helper.assertValueEqual(player.getEffect(MobEffects.SPEED).getDuration(), 80, "good effects are 20% shorter");
		helper.succeed();
	}

	@GameTest
	public void venomPoisonsAndMimicScentKeepsTheZombiesAway(GameTestHelper helper) {
		ServerPlayer player = player(helper);
		give(player, "venom_glands", "mimic_scent");
		Pig pig = helper.spawn(EntityTypes.PIG, new BlockPos(1, 1, 1));
		PlayerPerks.onMeleeHit(player, pig);
		helper.assertTrue(pig.hasEffect(MobEffects.POISON), "a melee hit poisons");
		Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(5, 1, 5));
		zombie.setTarget(player);
		helper.assertTrue(zombie.getTarget() == null, "a zombie does not target the player");
		PlayerPerks.onMeleeHit(player, zombie);
		zombie.setTarget(player);
		helper.assertTrue(zombie.getTarget() == player, "after an attack the zombie targets the player");
		player.setHealth(10.0F);
		new MobEffectInstance(MobEffects.INSTANT_HEALTH).getEffect().value()
				.applyInstantaneousEffect(helper.getLevel(), null, null, player, 0, 1.0);
		helper.assertTrue(Math.abs(player.getHealth() - 12.0F) < 1e-4, "a healing potion heals 50% less");
		helper.succeed();
	}

	@GameTest
	public void clawsDigDirtFastAndToolsWearFaster(GameTestHelper helper) {
		ServerPlayer player = player(helper);
		float hand = player.getDestroySpeed(Blocks.DIRT.defaultBlockState());
		float stone = player.getDestroySpeed(Blocks.STONE.defaultBlockState());
		give(player, "claws");
		helper.assertTrue(Math.abs(player.getDestroySpeed(Blocks.STONE.defaultBlockState()) - stone) < 1e-4,
				"stone does not change");
		float claws = player.getDestroySpeed(Blocks.DIRT.defaultBlockState());
		helper.assertTrue(Math.abs(claws - hand * 4.0F) < 1e-4,
				"an empty hand digs dirt as fast as a stone shovel: " + hand + " x 4, not " + claws);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
		helper.assertValueEqual(PlayerPerks.toolWear(player, player.getMainHandItem(), 4), 5, "25% more wear");
		helper.succeed();
	}

	@GameTest
	public void nightEyesSeeInTheDarkAndBioluminescenceGivesLight(GameTestHelper helper) {
		ServerPlayer player = player(helper);
		for (int x = 0; x <= 2; x++) {
			for (int y = 0; y <= 3; y++) {
				for (int z = 0; z <= 2; z++) {
					helper.setBlock(new BlockPos(x, y, z), Blocks.STONE);
				}
			}
		}
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.AIR);
		helper.setBlock(new BlockPos(1, 2, 1), Blocks.AIR);
		player.setPos(helper.absoluteVec(new Vec3(1.5, 1.0, 1.5)));
		// The light engine needs some ticks to see the closed box.
		helper.runAfterDelay(10, () -> {
			PlayerEvolution data = give(player, "night_eyes");
			PlayerPerks.everySecond(player, data);
			helper.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "night vision in the dark");
			player.setPos(helper.absoluteVec(new Vec3(5.5, 1.0, 5.5)));
			data = give(player, "bioluminescence");
			PlayerPerks.everySecond(player, data);
			BlockPos eyes = BlockPos.containing(player.getEyePosition());
			helper.assertTrue(helper.getLevel().getBlockState(eyes).is(io.github.stivengjekaj.originofspawns.registry.ModBlocks.GLOW_LIGHT),
					"a light block at the eyes");
			PlayerPerks.remove(player, 0);
			helper.assertTrue(helper.getLevel().getBlockState(eyes).isAir(), "the light goes with the perk");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 100)
	public void aGlowLightWithNoPlayerRemovesItself(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 2, 2);
		var block = io.github.stivengjekaj.originofspawns.registry.ModBlocks.GLOW_LIGHT;
		io.github.stivengjekaj.originofspawns.player.GlowLightBlock.place(helper.getLevel(), helper.absolutePos(pos), 10, block);
		helper.assertBlockPresent(block, pos);
		// A light that a crash leaves has no player, so its scheduled check removes it.
		helper.runAfterDelay(io.github.stivengjekaj.originofspawns.player.GlowLightBlock.CHECK_TICKS + 5,
				() -> {
					helper.assertBlockPresent(Blocks.AIR, pos);
					helper.succeed();
				});
	}

	@GameTest
	public void packInstinctAndAdrenalineAct(GameTestHelper helper) {
		ServerPlayer player = player(helper);
		var wolf = helper.spawn(EntityTypes.WOLF, new BlockPos(5, 1, 5));
		wolf.tame(player);
		helper.assertTrue(GeneCombat.test(player, GeneEffect.When.PACK_NEAR), "a tame wolf is near");
		PlayerEvolution data = give(player, "pack_instinct", "adrenaline");
		Pig pig = helper.spawn(EntityTypes.PIG, new BlockPos(1, 1, 1));
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(pig, player.damageSources().playerAttack(player), 10.0F) - 11.5F)
				< 1e-4, "15% more damage with the pack");
		player.setHealth(6.0F);
		PlayerPerks.everySecond(player, data);
		helper.assertTrue(player.hasEffect(MobEffects.SPEED) && player.hasEffect(MobEffects.STRENGTH),
				"under 4 hearts the adrenaline acts");
		helper.succeed();
	}

	@GameTest
	public void axolotlBloodHealsFasterAndHibernationRestores(GameTestHelper helper) {
		ServerPlayer player = player(helper);
		give(player, "axolotl_blood");
		player.setHealth(10.0F);
		player.getFoodData().setFoodLevel(18);
		player.getFoodData().setSaturation(0.0F);
		for (int tick = 0; tick < 53; tick++) {
			player.getFoodData().tick(player);
		}
		helper.assertTrue(player.getHealth() > 10.0F, "a heal before the vanilla 80 ticks");
		float exhaustion = ((io.github.stivengjekaj.originofspawns.mixin.FoodDataAccessor) player.getFoodData())
				.originofspawns$exhaustion();
		helper.assertTrue(Math.abs(exhaustion - 9.0F) < 1e-4, "the heal uses 50% more hunger");
		give(player, "hibernation");
		player.setHealth(4.0F);
		player.getFoodData().setFoodLevel(2);
		PlayerPerks.afterSleep(player);
		helper.assertTrue(player.getHealth() == player.getMaxHealth(), "the sleep restores all health");
		helper.assertValueEqual(player.getFoodData().getFoodLevel(), 20, "the sleep restores all hunger");
		helper.assertTrue(player.hasEffect(MobEffects.SLOWNESS), "slowness after the sleep");
		helper.succeed();
	}

	@GameTest
	public void aLamarckPerkGrowsFromAQuarterToItsFullStrengthAndKeepsItsGrowthWhenParked(GameTestHelper helper) {
		ServerPlayer player = player(helper);
		double speed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
		PlayerEvolution data = PlayerEvolution.of(player);
		data.school = Optional.of(PlayerEvolution.School.LAMARCK);
		data.save(player);
		data = give(player, "thick_hide");
		var generic = player.damageSources().generic();
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, generic, 10.0F) - 9.75F) < 1e-4,
				"a new perk acts at 25%: 2.5% less damage");
		helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - speed * 0.975) < 1e-6,
				"and its cost too: 2.5% less speed");
		PlayerPerks.everySecond(player, data);
		helper.assertValueEqual(PlayerEvolution.of(player).slots.getFirst().growth(), 20L, "one second of growth");
		data = PlayerEvolution.of(player);
		data.slots.set(0, new PlayerEvolution.Slot(Optional.of(id("thick_hide")), PlayerPerks.GROW_TICKS));
		data.save(player);
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, generic, 10.0F) - 9.0F) < 1e-4,
				"after 2 hours the perk acts at 100%");
		data = PlayerEvolution.of(player);
		data.slots.set(0, new PlayerEvolution.Slot(Optional.of(id("thick_hide")), 50_000L));
		data.save(player);
		PlayerPerks.remove(player, 0);
		helper.assertValueEqual(PlayerPerks.put(player, 0, id("thick_hide")), PlayerPerks.Result.DONE, "back in its slot");
		helper.assertValueEqual(PlayerEvolution.of(player).slots.getFirst().growth(), 50_000L,
				"a perk parked for less than 1 hour keeps its growth");
		PlayerPerks.remove(player, 0);
		data = PlayerEvolution.of(player);
		data.playTicks += PlayerPerks.PARK_TICKS + 1L;
		data.save(player);
		PlayerPerks.put(player, 0, id("thick_hide"));
		helper.assertValueEqual(PlayerEvolution.of(player).slots.getFirst().growth(), 0L,
				"after 1 hour parked the perk starts again");
		helper.succeed();
	}

	@GameTest
	public void aDarwinSlotOffersThreePerksAndANewSetCostsThreeLevels(GameTestHelper helper) {
		ServerPlayer player = player(helper);
		PlayerEvolution data = give(player, "thick_hide");
		data.school = Optional.of(PlayerEvolution.School.DARWIN);
		data.openSlots = 2;
		data.save(player);
		data = PlayerEvolution.of(player);
		for (int roll = 0; roll < 40; roll++) {
			data.offers.clear();
			PlayerPerks.ensureOffers(player, data);
			helper.assertTrue(!data.offers.containsKey("2"), "a full slot gets no offer");
			List<Identifier> offer = data.offers.get("3");
			helper.assertValueEqual(offer.size(), 3, "three perks for the open, empty slot");
			helper.assertValueEqual(offer.stream().distinct().count(), 3L, "three different perks");
			helper.assertTrue(!offer.contains(id("thick_hide")) && !offer.contains(id("lean_frame")),
					"no perk in a slot and no perk of a forbidden pair");
		}
		data.save(player);
		List<Identifier> offer = PlayerEvolution.of(player).offers.get("3");
		Identifier other = PERKS.stream().map(PlayerPerksTest::id)
				.filter(perk -> !offer.contains(perk) && !perk.equals(id("thick_hide")) && !perk.equals(id("lean_frame")))
				.findFirst().orElseThrow();
		player.setExperienceLevels(100);
		helper.assertValueEqual(PlayerPerks.put(player, 1, other), PlayerPerks.Result.NOT_OFFERED,
				"a Darwin player takes only an offered perk");
		player.setExperienceLevels(2);
		helper.assertValueEqual(PlayerPerks.reroll(player, 1), PlayerPerks.Result.NOT_ENOUGH_XP, "a new set costs 3 levels");
		player.setExperienceLevels(20);
		helper.assertValueEqual(PlayerPerks.reroll(player, 1), PlayerPerks.Result.DONE, "a new set");
		helper.assertValueEqual(player.experienceLevel, 17, "3 levels for the new set");
		Identifier pick = PlayerEvolution.of(player).offers.get("3").getFirst();
		int cost = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.PERK).getValue(pick).xpCost();
		helper.assertValueEqual(PlayerPerks.put(player, 1, pick), PlayerPerks.Result.DONE, "the pick");
		helper.assertValueEqual(player.experienceLevel, 17 - cost, "a Darwin perk costs its XP");
		helper.assertTrue(!PlayerEvolution.of(player).offers.containsKey("3"), "the pick ends the offer");
		helper.succeed();
	}

	@GameTest
	public void aRemovalGivesADarwinSlotTheSameOfferAgain(GameTestHelper helper) {
		ServerPlayer player = player(helper);
		PlayerEvolution data = PlayerEvolution.of(player);
		data.school = Optional.of(PlayerEvolution.School.DARWIN);
		data.openSlots = 1;
		data.offers.clear();
		PlayerPerks.ensureOffers(player, data);
		data.save(player);
		player.setExperienceLevels(100);
		List<Identifier> offer = PlayerEvolution.of(player).offers.get("2");
		for (Identifier pick : offer) {
			helper.assertValueEqual(PlayerPerks.put(player, 0, pick), PlayerPerks.Result.DONE, "a perk of the offer");
			PlayerPerks.remove(player, 0);
			helper.assertValueEqual(PlayerEvolution.of(player).offers.get("2"), offer, "a removal is not a free new set");
		}
		PlayerPerks.put(player, 0, offer.getFirst());
		List<Identifier> paid = List.of(id("claws"), id("gills"), id("nocturnal"));
		data = PlayerEvolution.of(player);
		data.offers.put("2", paid);
		data.save(player);
		PlayerPerks.remove(player, 0);
		helper.assertValueEqual(PlayerEvolution.of(player).offers.get("2"), paid, "an open offer of the slot stays");
		helper.succeed();
	}

	@GameTest
	public void aPlayerGetsOneNotebookAtTheFirstJoinAndTheRecipeBookShowsIt(GameTestHelper helper) {
		ServerPlayer player = player(helper);
		// The test player may have joined with the notebook already. The flag tells one time from two.
		player.removeAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.NOTEBOOK_GIVEN);
		player.getInventory().clearContent();
		helper.assertTrue(io.github.stivengjekaj.originofspawns.notebook.StarterNotebook.give(player), "the first join gives it");
		helper.assertFalse(io.github.stivengjekaj.originofspawns.notebook.StarterNotebook.give(player), "a second join does not");
		helper.assertValueEqual(player.getInventory().countItem(io.github.stivengjekaj.originofspawns.registry.ModItems.BEAGLE_NOTEBOOK),
				1, "one notebook");
		var advancement = helper.getLevel().getServer().getAdvancements()
				.get(io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("recipes/misc/beagle_notebook"));
		helper.assertTrue(advancement != null && advancement.value().rewards().recipes().stream()
				.anyMatch(recipe -> recipe.identifier().equals(io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("beagle_notebook"))),
				"a book or leather unlocks the recipe in the recipe book");
		helper.succeed();
	}
}
