package io.github.stivengjekaj.originofspawns.test;

import java.util.List;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Extinctions;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.Mimicry;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

/**
 * Checks the mimic genes: they act only while the real mob lives in the category, they fall by 1 point each day where
 * it is extinct, and the bat cries as a phantom.
 */
public class MimicryTest {
	private static final Identifier RABBIT = Identifier.withDefaultNamespace("rabbit");
	private static final Identifier CAT = Identifier.withDefaultNamespace("cat");
	private static final Identifier CAT_EARS = OriginOfSpawns.id("cat_ears");

	private static Gene gene(GameTestHelper helper, String path) {
		return helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE).getValue(OriginOfSpawns.id(path));
	}

	@GameTest
	public void aMimicActsOnlyWhileItsRealMobLives(GameTestHelper helper) {
		Gene ears = gene(helper, "cat_ears");
		Extinctions extinctions = new Extinctions();
		helper.assertTrue(Mimicry.realLives(ears, extinctions, BiomeCategory.TEMPERATE), "cats live in the temperate biomes");
		extinctions.makeExtinct(new Extinctions.Key(CAT, BiomeCategory.TEMPERATE), 100L);
		helper.assertFalse(Mimicry.realLives(ears, extinctions, BiomeCategory.TEMPERATE), "the cats are extinct there");
		helper.assertTrue(Mimicry.realLives(ears, extinctions, BiomeCategory.COLD), "the cats of another category live");
		Gene spots = gene(helper, "cat_spots");
		extinctions.makeExtinct(new Extinctions.Key(CAT, BiomeCategory.COLD), 100L);
		helper.assertTrue(Mimicry.realLives(spots, extinctions, BiomeCategory.COLD), "Cat Spots also copies the ocelot");
		helper.succeed();
	}

	@GameTest
	public void aMimicFallsEachDayWhereItsRealMobIsExtinct(GameTestHelper helper) {
		var genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		Extinctions extinctions = new Extinctions();
		extinctions.makeExtinct(new Extinctions.Key(CAT, BiomeCategory.TEMPERATE), 100L);
		GenePools pools = new GenePools();
		pools.setFrequency(RABBIT, BiomeCategory.TEMPERATE, CAT_EARS, 0.3F);
		pools.setFrequency(RABBIT, BiomeCategory.COLD, CAT_EARS, 0.3F);
		Mimicry.daily(extinctions, genes, pools);
		helper.assertTrue(Math.abs(pools.frequency(RABBIT, BiomeCategory.TEMPERATE, CAT_EARS) - 0.29F) < 1.0E-5F,
				"the gene falls by 1 point where the cats are extinct");
		helper.assertValueEqual(pools.frequency(RABBIT, BiomeCategory.COLD, CAT_EARS), 0.3F, "and stays where they live");
		helper.succeed();
	}

	@GameTest
	public void theMimicGenesCounterUnreached(GameTestHelper helper) {
		var unreached = net.minecraft.resources.ResourceKey.create(ModRegistries.PRESSURE, OriginOfSpawns.id("unreached"));
		for (String path : List.of("cat_ears", "cat_spots", "phantom_wing", "fuse_hiss", "eye_shine")) {
			helper.assertTrue(gene(helper, path).counters(unreached), path + " counters unreached");
			helper.assertTrue(gene(helper, path).mimics().isPresent(), path + " names its real mob");
		}
		helper.succeed();
	}

	@GameTest
	public void thePhantomWingBatCriesAsAPhantomAndStays(GameTestHelper helper) {
		var hiss = gene(helper, "phantom_wing").gains().stream().filter(GeneEffect.HissWarning.class::isInstance)
				.map(GeneEffect.HissWarning.class::cast).findFirst().orElseThrow();
		helper.assertValueEqual(hiss.sound().value(), SoundEvents.PHANTOM_AMBIENT, "the cry of a phantom");
		helper.assertValueEqual(hiss.radius(), 8.0F, "in 8 blocks");
		helper.assertFalse(hiss.flee(), "the bat does not fly away from the player");
		var creeper = gene(helper, "creeper_hiss").gains().stream().filter(GeneEffect.HissWarning.class::isInstance)
				.map(GeneEffect.HissWarning.class::cast).findFirst().orElseThrow();
		helper.assertValueEqual(creeper.sound().value(), SoundEvents.CREEPER_PRIMED, "the parrot still hisses as a creeper");
		helper.succeed();
	}

	@GameTest
	public void aRabbitWithCatEarsHasItsEffectWhileCatsLive(GameTestHelper helper) {
		var rabbit = net.minecraft.world.entity.EntityTypes.RABBIT.create(helper.getLevel(),
				net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
		rabbit.snapTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(2.5, 1.0, 2.5)), 0.0F, 0.0F);
		rabbit.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.GENES,
				new io.github.stivengjekaj.originofspawns.evolution.CarriedGenes(List.of(CAT_EARS)));
		BiomeCategory category = BiomeCategory.of(helper.getLevel().getBiome(rabbit.blockPosition()));
		boolean lives = Mimicry.realLives(gene(helper, "cat_ears"), Extinctions.get(helper.getLevel().getServer()), category);
		helper.assertValueEqual(GeneEffects.of(rabbit).anyMatch(GeneEffect.HiddenFromHunters.class::isInstance), lives,
				"the effect acts exactly while the cats live in the category");
		helper.succeed();
	}

	@GameTest
	public void fuseHissPlaysTheCreeperHissAndStays(GameTestHelper helper) {
		var hiss = gene(helper, "fuse_hiss").gains().stream().filter(GeneEffect.HissWarning.class::isInstance)
				.map(GeneEffect.HissWarning.class::cast).findFirst().orElseThrow();
		helper.assertValueEqual(hiss.sound().value(), SoundEvents.CREEPER_PRIMED, "the hiss of a creeper");
		helper.assertValueEqual(hiss.radius(), 4.0F, "in 4 blocks");
		helper.assertFalse(hiss.flee(), "the zombie does not run");
		helper.assertFalse(hiss.lookedAt(), "any player near starts it");
		helper.succeed();
	}

	@GameTest
	public void aLookedAtSoundPlaysOnlyForAPlayerThatLooksAtTheMob(GameTestHelper helper) {
		var spider = net.minecraft.world.entity.EntityTypes.SPIDER.create(helper.getLevel(),
				net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
		spider.snapTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(2.5, 1.0, 6.5)), 0.0F, 0.0F);
		spider.setNoAi(true);
		helper.getLevel().addFreshEntity(spider);
		var player = helper.makeMockServerPlayerInLevel();
		player.snapTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(2.5, 1.0, 1.5)), 0.0F, 0.0F);
		var stare = new GeneEffect.HissWarning(16.0F, 10.0F,
				net.minecraft.core.Holder.direct(SoundEvents.ENDERMAN_STARE), 1.0F, false, true);
		player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,
				spider.position().add(10.0, 0.0, -10.0));
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneWild.hissWarning(spider, helper.getLevel(),
				stare), "a player that looks away hears nothing");
		player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, spider.getEyePosition());
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneWild.hissWarning(spider, helper.getLevel(),
				stare), "a player that looks at the spider hears the stare");
		helper.succeed();
	}
}
