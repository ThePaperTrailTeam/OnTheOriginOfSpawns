package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.evolution.Breeding;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.EggNests;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/**
 * Tests the effects of the frog genes.
 */
public class FrogEffectsTest {
	/**
	 * Makes a frog with the test genes and no AI.
	 */
	static Frog frog(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.FROG, pos, genes);
	}

	@GameTest
	public void aSpawnkeeperLaysMoreTadpolesThatTakeTheGenesAndGrowFaster(GameTestHelper helper) {
		var level = helper.getLevel();
		Identifier gene = Identifier.fromNamespaceAndPath("originofspawns_test", "test_frog_spawn");
		helper.setBlock(new BlockPos(3, 0, 3), Blocks.WATER);
		helper.setBlock(new BlockPos(3, 1, 3), Blocks.FROGSPAWN);
		BlockPos spawn = helper.absolutePos(new BlockPos(3, 1, 3));
		Frog mother = frog(helper, new BlockPos(4, 1, 3), "test_frog_spawn");
		mother.setAttached(ModAttachments.EGG_PARENTS, Breeding.Parents.ofEgg(mother, mother));
		GeneFarm.tick(mother, level);
		helper.assertValueEqual(GeneFarm.extraHatch(level, spawn), 3, "the nest keeps 3 extra tadpoles");
		level.getBlockState(spawn).tick(level, spawn, level.getRandom());
		var tadpoles = level.getEntitiesOfClass(Tadpole.class, new AABB(spawn).inflate(2.0));
		helper.assertTrue(tadpoles.size() >= 5, "2 to 5 tadpoles and 3 more: " + tadpoles.size());
		long withGene = tadpoles.stream().filter(tadpole -> tadpole.getAttachedOrElse(ModAttachments.GENES, CarriedGenes.NONE)
				.genes().contains(gene)).count();
		helper.assertTrue(withGene >= tadpoles.size() - 2, "the tadpoles take the gene: " + withGene);
		helper.assertTrue(tadpoles.stream().anyMatch(tadpole -> ((io.github.stivengjekaj.originofspawns.mixin.TadpoleAccessor) tadpole)
				.originofspawns$age() == 12000), "a tadpole with the gene starts at half of its growth");
		helper.assertTrue(EggNests.get(level.getServer()).find(level, spawn).isEmpty(), "the nest is gone");
		helper.succeed();
	}
}
