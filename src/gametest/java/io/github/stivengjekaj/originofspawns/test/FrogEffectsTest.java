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
		// Each baby swaps its gene for a gene of the pool with a chance of 5% (Breeding.MUTATION_CHANCE), so a count of
		// babies with the gene fails by chance. A swap keeps one gene, so each tadpole has exactly the one gene of its
		// parents or its swap, and a tadpole with no parents would roll more genes from the pool.
		helper.assertTrue(tadpoles.stream().allMatch(tadpole -> tadpole.getAttachedOrElse(ModAttachments.GENES,
				CarriedGenes.NONE).genes().size() == 1), "each tadpole takes the one gene of its parents, or its swap");
		helper.assertTrue(withGene >= 1, "the tadpoles take the gene: " + withGene + " of " + tadpoles.size());
		helper.assertTrue(tadpoles.stream().anyMatch(tadpole -> ((io.github.stivengjekaj.originofspawns.mixin.TadpoleAccessor) tadpole)
				.originofspawns$age() == 12000), "a tadpole with the gene starts at half of its growth");
		helper.assertTrue(EggNests.get(level.getServer()).find(level, spawn).isEmpty(), "the nest is gone");
		helper.succeed();
	}

	@GameTest
	public void aPreyFrogReachesFartherEatsBugsAndGetsMoreFroglights(GameTestHelper helper) {
		var level = helper.getLevel();
		Frog frog = frog(helper, new BlockPos(1, 1, 1), "test_frog_prey");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.tongueReach(frog, 1.75F), 3.75F,
				"the tongue reaches 2 blocks farther");
		var silverfish = HabitatSocialTest.mob(helper, EntityTypes.SILVERFISH, new BlockPos(1, 1, 3));
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.extraPrey(frog, silverfish), "a bug is food");
		var slime = HabitatSocialTest.mob(helper, EntityTypes.SLIME, new BlockPos(5, 1, 1));
		slime.setSize(1, true);
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.avoidsPrey(frog, slime), "no magma cube near");
		helper.assertValueEqual(GeneFarm.croakLure(frog, level, new io.github.stivengjekaj.originofspawns.definition.GeneEffect.CroakLure(8.0F)),
				1, "the croak lures the small slime");
		frog.setHealth(2.0F);
		silverfish.hurtServer(level, level.damageSources().mobAttack(frog), 100.0F);
		helper.assertValueEqual(frog.getHealth(), 6.0F, "a bug heals 4");
		var magma = HabitatSocialTest.mob(helper, EntityTypes.MAGMA_CUBE, new BlockPos(5, 1, 5));
		magma.setSize(1, true);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.avoidsPrey(frog, slime),
				"it leaves the slime while a magma cube is near");
		magma.hurtServer(level, level.damageSources().mobAttack(frog), 100.0F);
		int froglights = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, magma.getBoundingBox().inflate(2.0),
				item -> item.getItem().is(net.minecraft.world.item.Items.OCHRE_FROGLIGHT)).stream()
				.mapToInt(item -> item.getItem().getCount()).sum();
		helper.assertValueEqual(froglights, 2, "a magma cube gives 1 more froglight");
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(3, 1, 5));
		io.github.stivengjekaj.originofspawns.evolution.GeneCombat.modifyDamage(zombie, level.damageSources().mobAttack(frog), 1.0F);
		helper.assertTrue(zombie.isOnFire(), "the next hit sets the target on fire");
		helper.assertValueEqual(frog.getAttachedOrElse(ModAttachments.EMBER_HITS, 0), 2, "2 fire hits stay");
		helper.succeed();
	}
}
