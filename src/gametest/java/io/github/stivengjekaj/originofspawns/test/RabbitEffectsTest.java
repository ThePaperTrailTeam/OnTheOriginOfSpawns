package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Tests the effects and the states of the rabbit genes.
 */
public class RabbitEffectsTest {
	/**
	 * Makes a rabbit with the test genes and no AI.
	 */
	static Rabbit rabbit(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.RABBIT, pos, genes);
	}

	/**
	 * Makes a rabbit with the test genes and its vanilla AI.
	 */
	static Rabbit liveRabbit(GameTestHelper helper, BlockPos pos, String... genes) {
		Rabbit rabbit = EntityTypes.RABBIT.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		rabbit.setAttached(ModAttachments.GENES, new CarriedGenes(java.util.Arrays.stream(genes)
				.map(gene -> Identifier.fromNamespaceAndPath("originofspawns_test", gene)).toList()));
		rabbit.setPersistenceRequired();
		rabbit.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(pos)), 0.0F, 0.0F);
		helper.getLevel().addFreshEntity(rabbit);
		return rabbit;
	}

	@GameTest
	public void theColorOfARabbitFitsItsBiomeAndAPlantHidesIt(GameTestHelper helper) {
		Rabbit brown = rabbit(helper, new BlockPos(1, 1, 1));
		Rabbit white = rabbit(helper, new BlockPos(3, 1, 1));
		brown.setComponent(net.minecraft.core.component.DataComponents.RABBIT_VARIANT, Rabbit.Variant.BROWN);
		white.setComponent(net.minecraft.core.component.DataComponents.RABBIT_VARIANT, Rabbit.Variant.WHITE);
		var level = helper.getLevel();
		var before = level.getBiome(brown.blockPosition());
		BlockPos from = brown.blockPosition().offset(-2, -2, -2);
		BlockPos to = white.blockPosition().offset(2, 2, 2);
		var biomes = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME);
		try {
			net.minecraft.server.commands.FillBiomeCommand.fill(level, from, to,
					biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS));
			helper.assertTrue(GeneCombat.test(brown, GeneEffect.When.FITS_COLOR), "a brown rabbit fits the plains");
			helper.assertTrue(GeneCombat.test(white, GeneEffect.When.NOT_FITS_COLOR), "a white rabbit does not fit");
			helper.assertTrue(GeneCombat.test(brown, GeneEffect.When.NOT_DESERT), "the plains are not a desert");
			net.minecraft.server.commands.FillBiomeCommand.fill(level, from, to,
					biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.SNOWY_PLAINS));
			helper.assertTrue(GeneCombat.test(white, GeneEffect.When.FITS_COLOR), "a white rabbit fits the snowy plains");
			helper.assertTrue(GeneCombat.test(brown, GeneEffect.When.NOT_FITS_COLOR), "a brown rabbit does not");
		} finally {
			net.minecraft.server.commands.FillBiomeCommand.fill(level, from, to, before);
		}
		helper.assertFalse(GeneCombat.test(brown, GeneEffect.When.IN_PLANT), "no plant");
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.SHORT_GRASS);
		helper.assertTrue(GeneCombat.test(brown, GeneEffect.When.IN_PLANT), "in short grass");
		helper.succeed();
	}

	@GameTest
	public void aHurtRabbitFlees(GameTestHelper helper) {
		Rabbit rabbit = liveRabbit(helper, new BlockPos(3, 1, 3));
		helper.assertTrue(GeneCombat.test(rabbit, GeneEffect.When.NOT_FLEEING), "a calm rabbit");
		rabbit.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(
				rabbit(helper, new BlockPos(1, 1, 1))), 0.5F);
		helper.succeedWhen(() -> helper.assertTrue(GeneCombat.test(rabbit, GeneEffect.When.FLEEING), "the rabbit flees"));
	}
}
