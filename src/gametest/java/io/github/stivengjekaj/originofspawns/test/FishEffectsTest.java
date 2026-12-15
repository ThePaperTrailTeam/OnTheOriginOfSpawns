package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.evolution.GeneWild;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.HolderSet;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.entity.animal.fish.Salmon;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.animal.fish.Cod;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;

/**
 * Tests the effects and the states of the fish genes.
 */
public class FishEffectsTest {
	/**
	 * Makes a cod with the test genes and no AI.
	 */
	static Cod cod(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.COD, pos, genes);
	}

	@GameTest
	public void aCodKnowsItsSchoolItsPlantsAndItsDepth(GameTestHelper helper) {
		Cod cod = cod(helper, new BlockPos(1, 1, 1));
		helper.assertFalse(GeneCombat.test(cod, GeneEffect.When.SCHOOL, 6.0), "no school");
		for (int i = 0; i < 3; i++) {
			cod(helper, new BlockPos(3 + i, 1, 1));
		}
		helper.assertTrue(GeneCombat.test(cod, GeneEffect.When.SCHOOL, 6.0), "3 cod make a school");
		helper.setBlock(new BlockPos(1, 1, 5), Blocks.SEAGRASS);
		Cod hidden = cod(helper, new BlockPos(1, 1, 5));
		helper.assertTrue(GeneCombat.test(hidden, GeneEffect.When.IN_SEA_PLANT), "in seagrass");
		helper.assertTrue(GeneCombat.test(cod, GeneEffect.When.NOT_IN_SEA_PLANT), "not in seagrass");
		helper.assertFalse(GeneCombat.test(cod, GeneEffect.When.NEAR_SURFACE), "a cod on land is not near the surface");
		helper.succeed();
	}

	@GameTest
	public void aShadowbackHidesFromAPredatorAboveIt(GameTestHelper helper) {
		Cod cod = cod(helper, new BlockPos(1, 1, 1));
		var axolotl = HabitatSocialTest.mob(helper, EntityTypes.AXOLOTL, new BlockPos(5, 1, 1));
		var hidden = new GeneEffect.HiddenFromHunters(3.0F, HolderSet.direct(EntityTypes.AXOLOTL.builtInRegistryHolder()),
				false, GeneEffect.When.ALWAYS, 3.0F);
		helper.assertFalse(GeneCombat.hiddenFrom(axolotl, cod, hidden), "a predator at the same depth sees it");
		axolotl.teleportTo(axolotl.getX(), axolotl.getY() + 4.0, axolotl.getZ());
		helper.assertTrue(GeneCombat.hiddenFrom(axolotl, cod, hidden), "a predator above it does not");
		helper.succeed();
	}

	@GameTest
	public void dryRatesChangeTheAirLossOutOfWater(GameTestHelper helper) {
		Cod slow = cod(helper, new BlockPos(1, 1, 1), "test_cod_dry_slow");
		Cod fast = cod(helper, new BlockPos(3, 1, 1), "test_cod_dry_fast");
		int slowLoss = 0;
		int fastLoss = 0;
		// The air was 101, and the vanilla loss of 1 made it 100.
		for (int i = 0; i < 1000; i++) {
			slowLoss += 101 - GeneBehaviors.dryAir(slow, 100);
			fastLoss += 101 - GeneBehaviors.dryAir(fast, 100);
		}
		helper.assertTrue(slowLoss > 400 && slowLoss < 600, "two times as long: " + slowLoss);
		helper.assertTrue(fastLoss == 2000, "two times as fast: " + fastLoss);
		helper.succeed();
	}

	@GameTest
	public void aCodDartsFlopsToWaterAndKeepsItsGenesInABucket(GameTestHelper helper) {
		var level = helper.getLevel();
		Cod cod = cod(helper, new BlockPos(3, 1, 3), "test_cod_moves");
		cod.setOnGround(true);
		helper.setBlock(new BlockPos(6, 0, 3), Blocks.WATER);
		BlockPos water = GeneWild.flopToWater(cod, level, new GeneEffect.FlopToWater(6, 1.0F, 1.0F));
		helper.assertValueEqual(water, helper.absolutePos(new BlockPos(6, 0, 3)), "it flops to the water");
		helper.assertTrue(cod.getDeltaMovement().x > 0.1, "toward the water");
		Cod hurt = cod(helper, new BlockPos(1, 1, 6), "test_cod_moves");
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 3));
		GeneWild.dart(hurt, level.damageSources().mobAttack(zombie), 3.0F);
		helper.assertTrue(Math.abs(hurt.getDeltaMovement().x) > 0.2, "it darts to the side");

		ItemStack bucket = new ItemStack(Items.COD_BUCKET);
		cod.saveToBucketTag(bucket);
		Cod fresh = cod(helper, new BlockPos(5, 1, 6));
		fresh.loadFromBucketTag(bucket.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY).copyTag());
		helper.assertValueEqual(fresh.getAttached(ModAttachments.GENES).genes(),
				List.of(Identifier.fromNamespaceAndPath("originofspawns_test", "test_cod_moves")), "the genes in the bucket");
		helper.succeed();
	}

	@GameTest
	public void aSalmonRidesTheCurrentClimbsBreachesAndRunsBig(GameTestHelper helper) {
		var level = helper.getLevel();
		Salmon salmon = MountEffectsTest.mob(helper, EntityTypes.SALMON, new BlockPos(3, 1, 3), "test_salmon_run");
		helper.assertValueEqual(GeneWild.currentPush(salmon), 0.5, "half the push of the current");
		GeneWild.onSpawn(salmon, EntitySpawnReason.NATURAL);
		helper.assertValueEqual(salmon.get(DataComponents.SALMON_SIZE), Salmon.Variant.LARGE, "a large salmon");

		for (int y = 1; y <= 4; y++) {
			helper.setBlock(new BlockPos(3, y, 3), Blocks.WATER);
		}
		salmon.snapTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(3.5, 1.1, 3.5)), 0.0F, 0.0F);
		helper.succeedWhen(() -> {
			helper.assertTrue(salmon.isInWater(), "the salmon is in water");
			helper.assertValueEqual(GeneWild.climbWater(salmon, new GeneEffect.ClimbWater(3)), 3, "it climbs 3 blocks");
			helper.assertFalse(GeneWild.breach(salmon, new GeneEffect.Breach(2.0F, 4.0F, 4.0F)), "nothing chases it");
			var axolotl = HabitatSocialTest.mob(helper, EntityTypes.AXOLOTL, new BlockPos(6, 1, 3));
			axolotl.setTarget(salmon);
			helper.assertTrue(GeneWild.breach(salmon, new GeneEffect.Breach(2.0F, 4.0F, 4.0F)), "it leaps");
			helper.assertTrue(salmon.getDeltaMovement().y > 0.5, "up out of the water");
		});
	}

	@GameTest
	public void riverAndOceanStatesFollowTheBiome(GameTestHelper helper) {
		var level = helper.getLevel();
		Salmon salmon = MountEffectsTest.mob(helper, EntityTypes.SALMON, new BlockPos(3, 1, 3));
		BlockPos from = salmon.blockPosition().offset(-8, -8, -8);
		BlockPos to = salmon.blockPosition().offset(8, 8, 8);
		Holder<Biome> biome = level.getBiome(salmon.blockPosition());
		var biomes = level.registryAccess().lookupOrThrow(Registries.BIOME);
		try {
			FillBiomeCommand.fill(level, from, to, biomes.getOrThrow(Biomes.RIVER));
			helper.assertTrue(GeneCombat.test(salmon, GeneEffect.When.IN_RIVER), "in a river");
			helper.assertFalse(GeneCombat.test(salmon, GeneEffect.When.IN_OCEAN), "not in an ocean");
			helper.assertFalse(GeneCombat.test(salmon, GeneEffect.When.RIVER_SCHOOL, 6.0), "no school");
			for (int i = 0; i < 3; i++) {
				MountEffectsTest.mob(helper, EntityTypes.SALMON, new BlockPos(4 + i, 1, 3));
			}
			helper.assertTrue(GeneCombat.test(salmon, GeneEffect.When.RIVER_SCHOOL, 6.0), "a school in a river");
			FillBiomeCommand.fill(level, from, to, biomes.getOrThrow(Biomes.WARM_OCEAN));
			helper.assertTrue(GeneCombat.test(salmon, GeneEffect.When.IN_OCEAN), "in an ocean");
		} finally {
			FillBiomeCommand.fill(level, from, to, biome);
		}
		helper.succeed();
	}

	@GameTest
	public void aReefFishTakesColorsBluffsShieldsAndCleans(GameTestHelper helper) {
		var level = helper.getLevel();
		TropicalFish fish = MountEffectsTest.mob(helper, EntityTypes.TROPICAL_FISH, new BlockPos(3, 1, 3),
				"test_tropical_reef");
		GeneWild.fishColors(fish);
		helper.assertValueEqual(fish.get(DataComponents.TROPICAL_FISH_BASE_COLOR), DyeColor.WHITE, "the base color");
		helper.assertValueEqual(fish.get(DataComponents.TROPICAL_FISH_PATTERN_COLOR), DyeColor.LIGHT_BLUE,
				"the pattern color");
		helper.setBlock(new BlockPos(5, 1, 5), Blocks.BRAIN_CORAL_BLOCK);
		GeneWild.fishColors(MountEffectsTest.mob(helper, EntityTypes.TROPICAL_FISH, new BlockPos(5, 2, 5)));
		helper.assertTrue(GeneCombat.test(fish, GeneEffect.When.NEAR_CORAL), "near the coral");
		helper.assertValueEqual(GeneWild.nearestCoral(fish, 8).orElseThrow(), helper.absolutePos(new BlockPos(5, 1, 5)),
				"the coral");

		Axolotl axolotl = HabitatSocialTest.mob(helper, EntityTypes.AXOLOTL, new BlockPos(1, 1, 3));
		var source = level.damageSources().mobAttack(axolotl);
		helper.assertValueEqual(GeneCombat.modifyDamage(fish, source, 10.0F), 4.0F, "the first hit does 40%");
		helper.assertValueEqual(GeneCombat.modifyDamage(fish, source, 10.0F), 10.0F, "the second hit is full");
		helper.assertTrue(GeneWild.shakenOff(axolotl, fish), "the axolotl gives up on the bluff");

		Fox fox = HabitatSocialTest.mob(helper, EntityTypes.FOX, new BlockPos(4, 1, 3));
		fox.setTarget(fish);
		helper.assertValueEqual(GeneWild.finFlare(fish, level, new GeneEffect.FinFlare(2.0F, 1.0F,
				HolderSet.direct(EntityTypes.FOX.builtInRegistryHolder()), 3.0F)), 1, "the fox loses the fish");
		helper.assertTrue(fox.getTarget() == null && GeneCombat.ignores(fox, fish), "the fox ignores it for a time");

		var turtle = HabitatSocialTest.mob(helper, EntityTypes.TURTLE, new BlockPos(7, 1, 7));
		helper.assertTrue(GeneWild.followMobs(fish, new GeneEffect.FollowMobs(8.0F,
				HolderSet.direct(EntityTypes.TURTLE.builtInRegistryHolder()))) == turtle, "it follows the turtle");
		// A zombie is undead and takes no poison, so a cow takes it.
		var cow = HabitatSocialTest.mob(helper, EntityTypes.COW, new BlockPos(3, 1, 5));
		cow.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
		helper.assertTrue(GeneWild.removeEffectAura(fish, new GeneEffect.RemoveEffectAura(MobEffects.POISON, 3.0F, 5.0F))
				>= 1 && !cow.hasEffect(MobEffects.POISON), "the cow loses its poison");

		fish.setAttached(ModAttachments.CORAL_HOME, helper.absolutePos(new BlockPos(3, 1, 3)).offset(30, 0, 0));
		helper.assertTrue(GeneWild.coralHome(fish, new GeneEffect.CoralHome(16.0F)), "it swims home");
		helper.succeed();
	}

	@GameTest
	public void aFishKnowsSandAndMixedSchools(GameTestHelper helper) {
		helper.setBlock(new BlockPos(3, 0, 3), Blocks.SAND);
		TropicalFish fish = MountEffectsTest.mob(helper, EntityTypes.TROPICAL_FISH, new BlockPos(3, 1, 3));
		helper.assertTrue(GeneCombat.test(fish, GeneEffect.When.OVER_SAND), "over sand");
		helper.assertFalse(GeneCombat.test(fish, GeneEffect.When.MIXED_SCHOOL, 6.0), "no school");
		cod(helper, new BlockPos(4, 1, 3));
		MountEffectsTest.mob(helper, EntityTypes.SALMON, new BlockPos(5, 1, 3));
		MountEffectsTest.mob(helper, EntityTypes.PUFFERFISH, new BlockPos(6, 1, 3));
		helper.assertTrue(GeneCombat.test(fish, GeneEffect.When.MIXED_SCHOOL, 6.0), "3 fish of 3 kinds");
		helper.succeed();
	}

	@GameTest
	public void aSpinyPufferfishPuffsFastStingsHardAndScaresHunters(GameTestHelper helper) {
		var level = helper.getLevel();
		Pufferfish fish = MountEffectsTest.mob(helper, EntityTypes.PUFFERFISH, new BlockPos(3, 1, 3), "test_puffer_spines");
		helper.assertValueEqual(GeneWild.puffRange(fish, 2.0), 4.0, "it puffs at 4 blocks");
		helper.assertValueEqual(GeneWild.puffCounter(fish, 5), 6, "it puffs two times as fast");
		Pufferfish plain = MountEffectsTest.mob(helper, EntityTypes.PUFFERFISH, new BlockPos(1, 1, 1));
		helper.assertValueEqual(GeneWild.puffRange(plain, 2.0), 2.0, "the vanilla range");
		int kept = 0;
		for (int i = 0; i < 1000; i++) {
			kept += 10 - GeneWild.deflateTimer(fish, 10);
		}
		helper.assertTrue(kept > 400 && kept < 600, "it deflates half as fast: " + kept);

		var cow = HabitatSocialTest.mob(helper, EntityTypes.COW, new BlockPos(5, 1, 5));
		GeneWild.sting(fish, cow, new MobEffectInstance(MobEffects.POISON, 60), effect -> cow.addEffect(effect, fish));
		helper.assertValueEqual(cow.getEffect(MobEffects.POISON).getDuration(), 120, "the poison lasts two times as long");
		helper.assertValueEqual(cow.getEffect(MobEffects.POISON).getAmplifier(), 1, "Poison II");
		helper.assertTrue(cow.hasEffect(MobEffects.SLOWNESS), "the sting also slows");

		Axolotl axolotl = HabitatSocialTest.mob(helper, EntityTypes.AXOLOTL, new BlockPos(5, 1, 3));
		axolotl.setTarget(fish);
		var scare = new GeneEffect.SpineScare(4.0F, HolderSet.direct(EntityTypes.AXOLOTL.builtInRegistryHolder()), 3.0F);
		helper.assertValueEqual(GeneWild.spineScare(fish, level, scare), 0, "no scare before the full puff");
		fish.setPuffState(2);
		helper.assertValueEqual(GeneWild.spineScare(fish, level, scare), 1, "the axolotl flees from the spines");
		helper.assertTrue(axolotl.getTarget() == null, "the axolotl loses the fish");
		helper.succeed();
	}

	@GameTest
	public void aSquidInksBlindsAndSwimsByItsSpeed(GameTestHelper helper) {
		Squid squid = MountEffectsTest.mob(helper, EntityTypes.SQUID, new BlockPos(3, 1, 3), "test_squid_ink");
		GeneEffects.applyAttributes(squid, GeneEffects.sources(helper.getLevel().registryAccess(),
				squid.getAttached(ModAttachments.GENES)));
		helper.assertTrue(Math.abs(GeneWild.speedRatio(squid) - 1.5) < 1.0E-6, "50% more push");
		var cow = HabitatSocialTest.mob(helper, EntityTypes.COW, new BlockPos(4, 1, 3));
		helper.assertTrue(GeneWild.onInk(squid) >= 1, "the ink reaches the cow");
		helper.assertTrue(cow.hasEffect(MobEffects.BLINDNESS), "the cow is blind");
		GlowSquid glow = MountEffectsTest.mob(helper, EntityTypes.GLOW_SQUID, new BlockPos(1, 1, 6), "test_squid_ink");
		GeneEffects.applyAttributes(glow, GeneEffects.sources(helper.getLevel().registryAccess(),
				glow.getAttached(ModAttachments.GENES)));
		helper.assertTrue(Math.abs(GeneWild.speedRatio(glow) - 1.5) < 1.0E-6, "the glow squid uses the squid genes");
		helper.assertFalse(GeneCombat.test(squid, GeneEffect.When.DARK_WATER), "not in water");
		helper.succeed();
	}

	@GameTest
	public void theColorGenesOfTheModSetTheVanillaColors(GameTestHelper helper) {
		// Coral Blend, Sand Blend, and Puffer Bluff have no gene mark. Their visual is a vanilla dye color.
		TropicalFish bluff = MountEffectsTest.mob(helper, EntityTypes.TROPICAL_FISH, new BlockPos(1, 1, 1));
		bluff.setAttached(ModAttachments.GENES, new io.github.stivengjekaj.originofspawns.evolution.CarriedGenes(
				java.util.List.of(io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("puffer_bluff"))));
		GeneWild.fishColors(bluff);
		helper.assertValueEqual(bluff.get(DataComponents.TROPICAL_FISH_BASE_COLOR), DyeColor.YELLOW, "puffer bluff base");
		helper.assertValueEqual(bluff.get(DataComponents.TROPICAL_FISH_PATTERN_COLOR), DyeColor.WHITE,
				"puffer bluff pattern");
		TropicalFish sand = MountEffectsTest.mob(helper, EntityTypes.TROPICAL_FISH, new BlockPos(3, 1, 1));
		sand.setAttached(ModAttachments.GENES, new io.github.stivengjekaj.originofspawns.evolution.CarriedGenes(
				java.util.List.of(io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("sand_blend"))));
		GeneWild.fishColors(sand);
		helper.assertTrue(java.util.List.of(DyeColor.WHITE, DyeColor.LIGHT_GRAY, DyeColor.YELLOW)
				.contains(sand.get(DataComponents.TROPICAL_FISH_BASE_COLOR)), "a sand color");
		helper.setBlock(new BlockPos(5, 1, 5), Blocks.BRAIN_CORAL_BLOCK);
		TropicalFish coral = MountEffectsTest.mob(helper, EntityTypes.TROPICAL_FISH, new BlockPos(5, 2, 4));
		coral.setAttached(ModAttachments.GENES, new io.github.stivengjekaj.originofspawns.evolution.CarriedGenes(
				java.util.List.of(io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("coral_blend"))));
		GeneWild.fishColors(coral);
		helper.assertValueEqual(coral.get(DataComponents.TROPICAL_FISH_BASE_COLOR), DyeColor.PINK,
				"the color of the brain coral");
		helper.succeed();
	}
}
