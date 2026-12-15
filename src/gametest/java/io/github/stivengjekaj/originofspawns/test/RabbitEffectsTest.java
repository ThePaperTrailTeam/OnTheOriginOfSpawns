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

	/**
	 * Returns true if the goal starts in one of 20 tries. The flee goal picks a random place to run to.
	 */
	static boolean starts(net.minecraft.world.entity.ai.goal.Goal goal) {
		for (int i = 0; i < 20; i++) {
			if (goal.canUse()) {
				return true;
			}
		}
		return false;
	}

	@GameTest
	public void aCharmerFleesLaterAndALopEarDoesNotFleeFromPlayers(GameTestHelper helper) {
		var player = PlayerPerksTest.player(helper);
		Rabbit plain = rabbit(helper, new BlockPos(7, 1, 7));
		Rabbit charmer = rabbit(helper, new BlockPos(0, 1, 7), "test_rabbit_charmer");
		Rabbit lop = rabbit(helper, new BlockPos(3, 1, 6), "test_rabbit_lop");
		Rabbit nearPlain = rabbit(helper, new BlockPos(3, 1, 6));
		var wolf = MountEffectsTest.mob(helper, EntityTypes.WOLF, new BlockPos(3, 1, 6));
		java.util.function.Function<Rabbit, net.minecraft.world.entity.ai.goal.AvoidEntityGoal<?>> fromPlayer =
				rabbit -> new net.minecraft.world.entity.ai.goal.AvoidEntityGoal<>(rabbit,
						net.minecraft.world.entity.player.Player.class, 8.0F, 1.0, 1.0);
		// A path needs a mob on the ground. A mob with no AI has no physics, so the test puts it on the ground.
		for (Rabbit rabbit : java.util.List.of(plain, charmer, lop, nearPlain)) {
			rabbit.setOnGround(true);
		}
		helper.assertTrue(starts(fromPlayer.apply(plain)), "a plain rabbit flees from a player 5 blocks away");
		helper.assertFalse(starts(fromPlayer.apply(charmer)), "a charmer waits until the player is 4 blocks away");
		helper.assertTrue(starts(fromPlayer.apply(nearPlain)), "a plain rabbit flees from a player 3 blocks away");
		helper.assertFalse(starts(fromPlayer.apply(lop)), "a lop ear does not flee from a player");
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.flees(lop,
				net.minecraft.world.entity.animal.wolf.Wolf.class, 10.0F, wolf), "it flees from a wolf in 4 blocks");
		wolf.snapTo(lop.position().add(6.0, 0.0, 0.0));
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.flees(lop,
				net.minecraft.world.entity.animal.wolf.Wolf.class, 10.0F, wolf), "it does not hear a wolf 6 blocks away");
		helper.succeed();
	}

	/**
	 * Starts the carrot raid goal of the rabbit one time and returns the wait that the goal sets.
	 */
	static int raidWait(Rabbit rabbit) {
		for (var wrapped : ((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) rabbit).originofspawns$goalSelector()
				.getAvailableGoals()) {
			if (wrapped.getGoal() instanceof net.minecraft.world.entity.ai.goal.MoveToBlockGoal raid) {
				raid.canUse();
				try {
					var field = net.minecraft.world.entity.ai.goal.MoveToBlockGoal.class.getDeclaredField("nextStartTick");
					field.setAccessible(true);
					return field.getInt(raid);
				} catch (ReflectiveOperationException exception) {
					throw new AssertionError(exception);
				}
			}
		}
		throw new AssertionError("the rabbit has no raid goal");
	}

	@GameTest
	public void aRaiderRaidsCarrotsTwoTimesAsOften(GameTestHelper helper) {
		// The vanilla wait is 100 to 200 ticks.
		for (int i = 0; i < 10; i++) {
			helper.assertTrue(raidWait(rabbit(helper, new BlockPos(1, 1, 1))) >= 100, "a plain rabbit waits 100 ticks or more");
			helper.assertTrue(raidWait(rabbit(helper, new BlockPos(3, 1, 3), "test_rabbit_raider")) <= 100,
					"a raider waits 100 ticks or less");
		}
		helper.succeed();
	}

	@GameTest
	public void wolvesSeeABrightRabbitFromFarther(GameTestHelper helper) {
		var level = helper.getLevel();
		Rabbit rabbit = rabbit(helper, new BlockPos(1, 1, 1), "test_rabbit_bright");
		var effect = (GeneEffect.Conspicuous) io.github.stivengjekaj.originofspawns.evolution.GeneEffects.of(rabbit)
				.filter(GeneEffect.Conspicuous.class::isInstance).findFirst().orElseThrow();
		var wolf = MountEffectsTest.mob(helper, EntityTypes.WOLF, new BlockPos(5, 1, 5));
		// A short follow range keeps the wolf in the test area.
		wolf.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE).setBaseValue(3.0);
		double range = 3.0;
		var farther = rabbit.position().add(range * 1.75, 0.0, 0.0);
		wolf.snapTo(farther.x, wolf.getY(), farther.z);
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.conspicuous(rabbit, level, effect), 0,
				"out of 1.5 times the follow range");
		var nearer = rabbit.position().add(range * 1.25, 0.0, 0.0);
		wolf.snapTo(nearer.x, wolf.getY(), nearer.z);
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.conspicuous(rabbit, level, effect), 1,
				"in 1.5 times the follow range");
		helper.assertTrue(wolf.getTarget() == rabbit, "the wolf targets the rabbit");
		helper.succeed();
	}

	@GameTest
	public void aDiggerDigsInWhenItFleesOnGrass(GameTestHelper helper) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(new BlockPos(x, 0, z), Blocks.GRASS_BLOCK);
			}
		}
		Rabbit rabbit = liveRabbit(helper, new BlockPos(3, 1, 3), "test_rabbit_digger");
		var wolf = MountEffectsTest.mob(helper, EntityTypes.WOLF, new BlockPos(1, 1, 1));
		wolf.setTarget(rabbit);
		rabbit.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(wolf), 0.5F);
		helper.succeedWhen(() -> {
			helper.assertTrue(wolf.getTarget() == null, "the wolf loses the rabbit");
			helper.assertTrue(GeneCombat.ignores(wolf, rabbit), "and does not target it again for 5 seconds");
		});
	}

	@GameTest
	public void aGoldenCarrotForACloverRabbitGivesLuck(GameTestHelper helper) {
		var player = PlayerPerksTest.player(helper);
		Rabbit rabbit = rabbit(helper, new BlockPos(3, 1, 4), "test_rabbit_clover");
		Rabbit plain = rabbit(helper, new BlockPos(4, 1, 3));
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
				new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CARROT, 4));
		rabbit.interact(player, net.minecraft.world.InteractionHand.MAIN_HAND, rabbit.position());
		helper.assertFalse(player.hasEffect(net.minecraft.world.effect.MobEffects.LUCK), "a carrot gives no Luck");
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
				new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLDEN_CARROT, 4));
		plain.interact(player, net.minecraft.world.InteractionHand.MAIN_HAND, plain.position());
		helper.assertFalse(player.hasEffect(net.minecraft.world.effect.MobEffects.LUCK), "a plain rabbit gives no Luck");
		rabbit.resetLove();
		rabbit.setAge(0);
		// The carrot made the rabbit ready to breed, so the test waits until it can eat again.
		rabbit.interact(player, net.minecraft.world.InteractionHand.MAIN_HAND, rabbit.position());
		helper.assertTrue(player.hasEffect(net.minecraft.world.effect.MobEffects.LUCK), "a golden carrot gives Luck");
		helper.assertTrue(rabbit.isInLove(), "and it still makes the rabbit ready to breed");
		helper.succeed();
	}
}
