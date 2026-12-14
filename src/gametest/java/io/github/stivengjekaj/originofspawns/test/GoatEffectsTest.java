package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.NeutralMobs;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.goat.Goat;

/**
 * Checks the genes of a goat: the pool, the babies, the ram, the jump, and the reused effects.
 */
public class GoatEffectsTest {
	static final Identifier GOAT = Identifier.withDefaultNamespace("goat");
	static final Identifier FLEECE = Identifier.fromNamespaceAndPath("originofspawns_test", "test_goat_fleece");

	static Goat goat(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.GOAT, pos, genes);
	}

	static BiomeCategory category(GameTestHelper helper, BlockPos pos) {
		return BiomeCategory.of(helper.getLevel().getBiome(helper.absolutePos(pos)));
	}

	@GameTest
	public void aGoatAndABredBabyGetGenesFromThePool(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		float before = pools.frequency(GOAT, category, FLEECE);
		pools.setFrequency(GOAT, category, FLEECE, 1.0F);
		Goat adult = helper.spawnWithNoFreeWill(EntityTypes.GOAT, pos);
		Goat mother = goat(helper, new BlockPos(5, 1, 5));
		Goat father = goat(helper, new BlockPos(6, 1, 5));
		mother.spawnChildFromBreeding(helper.getLevel(), father);
		pools.setFrequency(GOAT, category, FLEECE, before);
		CarriedGenes adultGenes = adult.getAttached(ModAttachments.GENES);
		helper.assertTrue(adultGenes != null && adultGenes.genes().contains(FLEECE), "the goat takes the gene from the pool");
		var babies = helper.getLevel().getEntitiesOfClass(Goat.class, mother.getBoundingBox().inflate(2.0), Goat::isBaby);
		helper.assertValueEqual(babies.size(), 1, "the parents make one baby");
		CarriedGenes babyGenes = babies.getFirst().getAttached(ModAttachments.GENES);
		helper.assertTrue(babyGenes != null && babyGenes.genes().contains(FLEECE), "the bred baby takes the gene from the pool");
		helper.assertTrue(NeutralMobs.isNeutralFighter(adult), "the goat is a neutral fighter");
		helper.succeed();
	}

	@GameTest
	public void eachDeathOfAGoatCounts(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		Goat calm = goat(helper, pos);
		float before = pools.frequency(GOAT, category, FLEECE);
		calm.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(calm.isDeadOrDying(), "the goat dies");
		helper.assertTrue(pools.frequency(GOAT, category, FLEECE) > before, "the death of a goat raises the fire gene");
		helper.succeed();
	}

	/**
	 * Makes a goat with AI that rams after 1 second, and does no long jump.
	 */
	static Goat rammer(GameTestHelper helper, BlockPos pos, String... genes) {
		Goat goat = goat(helper, pos, genes);
		goat.setNoAi(false);
		// The ram starts after 1 second, when the goat stands on the floor. A mob in the air finds no path to the
		// start of its ram.
		goat.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.RAM_COOLDOWN_TICKS, 20);
		goat.getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS);
		goat.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, 100000);
		return goat;
	}

	/**
	 * Puts stone under the test area. A goat finds a place to start its ram only on a solid floor.
	 */
	static void stoneFloor(GameTestHelper helper) {
		for (int x = 0; x <= 7; x++) {
			for (int z = 0; z <= 7; z++) {
				helper.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.STONE);
			}
		}
	}

	static net.minecraft.world.entity.animal.pig.Pig standingPig(GameTestHelper helper, BlockPos pos) {
		return helper.spawnWithNoFreeWill(EntityTypes.PIG, pos);
	}

	@GameTest(maxTicks = 400)
	public void aGoatWithGenesRamsItsTargetFirstAndThenForgetsIt(GameTestHelper helper) {
		stoneFloor(helper);
		Goat goat = rammer(helper, new BlockPos(1, 1, 1), "test_goat_fleece");
		var near = standingPig(helper, new BlockPos(1, 1, 6));
		var target = standingPig(helper, new BlockPos(7, 1, 1));
		goat.setTarget(target);
		helper.onEachTick(() -> {
			helper.assertTrue(near.getHealth() == near.getMaxHealth(), "the goat does not ram the near pig");
		});
		helper.succeedWhen(() -> {
			helper.assertTrue(target.getHealth() < target.getMaxHealth(), "the goat rams its target");
			helper.assertTrue(goat.getTarget() == null, "the goat forgets its target after the ram");
		});
	}

	@GameTest(maxTicks = 400)
	public void theHitGenesActOnTheRamOfAGoat(GameTestHelper helper) {
		stoneFloor(helper);
		Goat goat = rammer(helper, new BlockPos(1, 1, 1), "test_goat_frost_ram");
		var target = standingPig(helper, new BlockPos(7, 1, 1));
		goat.setTarget(target);
		helper.succeedWhen(() -> {
			helper.assertTrue(target.getHealth() < target.getMaxHealth(), "the goat rams the pig");
			helper.assertTrue(target.getTicksFrozen() > 0, "the ram freezes the pig");
		});
	}

	@GameTest(maxTicks = 400, environment = CreeperEffectsTest.BLASTS, padding = 8)
	public void aShieldBusterRamStopsARaisedShield(GameTestHelper helper) {
		stoneFloor(helper);
		var player = CreeperEffectsTest.shieldedPlayer(helper);
		player.setPos(helper.absoluteVec(net.minecraft.world.phys.Vec3.atBottomCenterOf(new BlockPos(6, 1, 1))));
		Goat goat = rammer(helper, new BlockPos(1, 1, 1), "test_goat_frost_ram");
		goat.setTarget(player);
		helper.succeedWhen(() -> helper.assertTrue(player.getCooldowns().isOnCooldown(
				new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SHIELD)), "the ram stops the shield"));
	}
}
