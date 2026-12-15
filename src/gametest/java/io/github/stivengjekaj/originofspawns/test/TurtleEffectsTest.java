package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/**
 * Tests the effects and the states of the turtle genes.
 */
public class TurtleEffectsTest {
	/**
	 * Makes a turtle with the test genes and no AI.
	 */
	static Turtle turtle(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.TURTLE, pos, genes);
	}

	@GameTest
	public void theStatesOfATurtleAndASlowerGrowth(GameTestHelper helper) {
		Turtle adult = turtle(helper, new BlockPos(1, 1, 1));
		Turtle baby = turtle(helper, new BlockPos(3, 1, 3));
		baby.setAge(-24000);
		helper.assertFalse(GeneCombat.test(adult, GeneEffect.When.BABY), "an adult");
		helper.assertTrue(GeneCombat.test(baby, GeneEffect.When.BABY_ON_LAND), "a baby on land");
		helper.assertFalse(GeneCombat.test(adult, GeneEffect.When.GOING_HOME), "it stays");
		((io.github.stivengjekaj.originofspawns.mixin.TurtleAccessor) adult).originofspawns$setGoingHome(true);
		helper.assertTrue(GeneCombat.test(adult, GeneEffect.When.GOING_HOME), "it goes home");
		helper.assertTrue(Math.abs(GeneFarm.growthMultiplier(java.util.List.of(new GeneEffect.CalfGrowth(0.8F, 1.0F)))
				- 0.8) < 1.0E-6, "a slower growth");
		helper.assertTrue(GeneFarm.growthMultiplier(java.util.List.of(new GeneEffect.CalfGrowth(0.8F, 1.0F),
				new GeneEffect.CalfGrowth(1.5F, 1.0F))) == 1.5, "the faster growth counts first");
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void aShedScuteTurtleDropsScutesOnlyInWater(GameTestHelper helper) {
		Turtle turtle = turtle(helper, new BlockPos(3, 1, 3), "test_turtle_shed");
		java.util.function.IntSupplier scutes = () -> helper.getLevel().getEntitiesOfClass(ItemEntity.class,
				turtle.getBoundingBox().inflate(2.0), item -> item.getItem().is(Items.TURTLE_SCUTE)).size();
		helper.runAfterDelay(50, () -> {
			helper.assertValueEqual(scutes.getAsInt(), 0, "no scute on land");
			helper.setBlock(new BlockPos(3, 1, 3), Blocks.WATER);
			helper.succeedWhen(() -> helper.assertTrue(scutes.getAsInt() > 0, "a scute in water"));
		});
	}

	/**
	 * Lays a nest of 4 eggs that are ready to hatch on sand at the place, with the parents.
	 */
	static BlockPos nest(GameTestHelper helper, BlockPos pos, io.github.stivengjekaj.originofspawns.evolution.Breeding.Parents parents,
			boolean guarded, float hatchRate) {
		helper.setBlock(pos.below(), Blocks.SAND);
		helper.setBlock(pos, Blocks.TURTLE_EGG.defaultBlockState()
				.setValue(net.minecraft.world.level.block.TurtleEggBlock.EGGS, 4)
				.setValue(net.minecraft.world.level.block.TurtleEggBlock.HATCH, 2));
		BlockPos absolute = helper.absolutePos(pos);
		io.github.stivengjekaj.originofspawns.evolution.EggNests.get(helper.getLevel().getServer())
				.put(helper.getLevel(), absolute, parents, guarded, hatchRate);
		return absolute;
	}

	/**
	 * Runs random ticks on the egg block at the place until it hatches.
	 */
	static void hatch(GameTestHelper helper, BlockPos absolute) {
		var level = helper.getLevel();
		for (int i = 0; i < 200000 && level.getBlockState(absolute).is(Blocks.TURTLE_EGG); i++) {
			level.getBlockState(absolute).randomTick(level, absolute, level.getRandom());
		}
		helper.assertFalse(level.getBlockState(absolute).is(Blocks.TURTLE_EGG), "the eggs hatch");
	}

	@GameTest
	public void hatchlingsTakeTheGenesOfTheParentsOfTheirNest(GameTestHelper helper) {
		var gene = net.minecraft.resources.Identifier.fromNamespaceAndPath("originofspawns_test", "test_turtle_shed");
		var genes = new io.github.stivengjekaj.originofspawns.evolution.CarriedGenes(java.util.List.of(gene),
				io.github.stivengjekaj.originofspawns.evolution.FamilyResult.NEUTRAL);
		var parents = new io.github.stivengjekaj.originofspawns.evolution.Breeding.Parents(java.util.UUID.randomUUID(),
				java.util.UUID.randomUUID(), genes, genes);
		BlockPos absolute = nest(helper, new BlockPos(3, 1, 3), parents, false, 1.0F);
		hatch(helper, absolute);
		var babies = helper.getLevel().getEntitiesOfClass(Turtle.class, new net.minecraft.world.phys.AABB(absolute).inflate(2.0));
		helper.assertValueEqual(babies.size(), 4, "4 hatchlings");
		long withGene = babies.stream().filter(baby -> baby.getAttachedOrElse(
				io.github.stivengjekaj.originofspawns.registry.ModAttachments.GENES,
				io.github.stivengjekaj.originofspawns.evolution.CarriedGenes.NONE).genes().contains(gene)).count();
		helper.assertTrue(withGene >= 2, "the hatchlings take the gene of the parents: " + withGene);
		helper.assertTrue(babies.stream().allMatch(baby -> baby.getAttached(
				io.github.stivengjekaj.originofspawns.registry.ModAttachments.PEDIGREE) != null
				&& baby.getAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.PEDIGREE).first()
						.equals(java.util.Optional.of(parents.first()))), "each hatchling has the parents of the nest");
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.EggNests.get(helper.getLevel().getServer())
				.find(helper.getLevel(), absolute).isEmpty(), "the nest is gone");
		helper.succeed();
	}

	@GameTest
	public void aNesterLaysMoreEggsInAGuardedNest(GameTestHelper helper) {
		var level = helper.getLevel();
		Turtle mother = turtle(helper, new BlockPos(1, 1, 1), "test_turtle_nester");
		helper.assertValueEqual(GeneFarm.nestTicks(mother, 200), 400, "two times as long to dig");
		for (int x = 2; x < 7; x++) {
			for (int z = 2; z < 7; z++) {
				helper.setBlock(new BlockPos(x, 0, z), Blocks.SAND);
			}
		}
		var eggs = net.minecraft.world.level.block.TurtleEggBlock.EGGS;
		helper.setBlock(new BlockPos(4, 1, 4), Blocks.TURTLE_EGG.defaultBlockState().setValue(eggs, 3));
		BlockPos pos = helper.absolutePos(new BlockPos(4, 1, 4));
		mother.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.EGG_PARENTS,
				io.github.stivengjekaj.originofspawns.evolution.Breeding.Parents.ofEgg(mother, mother));
		GeneFarm.onEggsLaid(mother, pos);
		helper.assertValueEqual(level.getBlockState(pos).getValue(eggs), 4, "the first block is full");
		int second = 0;
		for (var direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
			var side = level.getBlockState(pos.relative(direction));
			if (side.is(Blocks.TURTLE_EGG)) {
				second += side.getValue(eggs);
			}
		}
		helper.assertValueEqual(second, 1, "the fifth egg goes to a second block");
		helper.assertValueEqual(GeneFarm.hatchRate(level, pos), 2.0F, "the eggs hatch two times as fast");
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(4, 1, 4));
		for (int i = 0; i < 2000; i++) {
			level.getBlockState(pos).getBlock().stepOn(level, pos, level.getBlockState(pos), zombie);
		}
		helper.assertValueEqual(level.getBlockState(pos).getValue(eggs), 4, "a zombie does not break a guarded nest");
		helper.assertTrue(GeneFarm.nestGuarded(level, pos, zombie), "a mob does not go to it");
		helper.assertFalse(GeneFarm.nestGuarded(level, pos, PlayerPerksTest.player(helper)), "a player can break it");
		helper.succeed();
	}

	@GameTest
	public void aScuterDropsMoreScutesAndItsHatchlingsGrowSlower(GameTestHelper helper) {
		var level = helper.getLevel();
		Turtle baby = turtle(helper, new BlockPos(3, 1, 3), "test_turtle_scuter");
		baby.setAge(-100);
		baby.setAge(0);
		int scutes = level.getEntitiesOfClass(ItemEntity.class, baby.getBoundingBox().inflate(2.0),
				item -> item.getItem().is(Items.TURTLE_SCUTE)).stream().mapToInt(item -> item.getItem().getCount()).sum();
		// Vanilla drops 1 scute.
		helper.assertValueEqual(scutes, 3, "2 more scutes when it grows up");
		var gene = net.minecraft.resources.Identifier.fromNamespaceAndPath("originofspawns_test", "test_turtle_scuter");
		var genes = new io.github.stivengjekaj.originofspawns.evolution.CarriedGenes(java.util.List.of(gene),
				io.github.stivengjekaj.originofspawns.evolution.FamilyResult.NEUTRAL);
		BlockPos absolute = nest(helper, new BlockPos(6, 1, 6), new io.github.stivengjekaj.originofspawns.evolution.Breeding.Parents(
				java.util.UUID.randomUUID(), java.util.UUID.randomUUID(), genes, genes), false, 1.0F);
		hatch(helper, absolute);
		var slow = level.getEntitiesOfClass(Turtle.class, new net.minecraft.world.phys.AABB(absolute).inflate(2.0),
				hatchling -> hatchling.getAge() == -48000);
		helper.assertTrue(!slow.isEmpty(), "a hatchling with the gene needs two times as long to grow up");
		helper.succeed();
	}

	@GameTest
	public void aKelpGrazerHealsFromSeagrassInWater(GameTestHelper helper) {
		var level = helper.getLevel();
		helper.setBlock(new BlockPos(3, 1, 3), Blocks.WATER);
		helper.setBlock(new BlockPos(4, 1, 3), Blocks.SEAGRASS);
		Turtle turtle = turtle(helper, new BlockPos(3, 1, 3), "test_turtle_grazer");
		turtle.setHealth(10.0F);
		var graze = new GeneEffect.WaterGraze(2.0F, 5.0F);
		helper.succeedWhen(() -> {
			helper.assertTrue(turtle.isInWater(), "the turtle is in water");
			helper.assertTrue(GeneFarm.waterGraze(turtle, level, graze) || turtle.getHealth() == 12.0F, "it eats");
			helper.assertValueEqual(turtle.getHealth(), 12.0F, "it heals 2 health");
			helper.assertFalse(GeneFarm.waterGraze(turtle, level, graze), "not again in 5 seconds");
			helper.assertTrue(helper.getBlockState(new BlockPos(4, 1, 3)).is(Blocks.SEAGRASS), "the seagrass stays");
		});
	}

	@GameTest
	public void aVoyagerDivesWhenHurtAndChoosesItsBreedBeach(GameTestHelper helper) {
		var level = helper.getLevel();
		helper.setBlock(new BlockPos(3, 1, 3), Blocks.WATER);
		Turtle turtle = turtle(helper, new BlockPos(3, 1, 3), "test_turtle_voyager");
		Turtle partner = turtle(helper, new BlockPos(5, 1, 5));
		helper.succeedWhen(() -> {
			helper.assertTrue(turtle.isInWater(), "the turtle is in water");
			turtle.hurtServer(level, level.damageSources().generic(), 1.0F);
			helper.assertTrue(turtle.getDeltaMovement().y < -0.3, "it dives: " + turtle.getDeltaMovement().y);
			helper.assertValueEqual(GeneFarm.onTurtlesBred(turtle, partner), 0, "no player bred them");
			turtle.setInLove(PlayerPerksTest.player(helper));
			helper.assertValueEqual(GeneFarm.onTurtlesBred(turtle, partner), 1, "only the turtle with the gene moves its home");
			helper.assertTrue(turtle.getHomePos().equals(turtle.blockPosition()), "its home is where it bred");
		});
	}
}
