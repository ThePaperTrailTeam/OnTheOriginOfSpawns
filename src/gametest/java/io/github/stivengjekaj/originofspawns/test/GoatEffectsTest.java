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
	public void aGoatGetsGenesFromThePoolAndABredBabyFromItsParents(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		float before = pools.frequency(GOAT, category, FLEECE);
		pools.setFrequency(GOAT, category, FLEECE, 1.0F);
		Goat adult = helper.spawnWithNoFreeWill(EntityTypes.GOAT, pos);
		Goat mother = goat(helper, new BlockPos(5, 1, 5));
		Goat father = goat(helper, new BlockPos(6, 1, 5));
		for (Goat parent : java.util.List.of(mother, father)) {
			parent.setAttached(ModAttachments.GENES, io.github.stivengjekaj.originofspawns.evolution.Evolution.carry(
					helper.getLevel(), parent, java.util.List.of()));
		}
		mother.spawnChildFromBreeding(helper.getLevel(), father);
		pools.setFrequency(GOAT, category, FLEECE, before);
		CarriedGenes adultGenes = adult.getAttached(ModAttachments.GENES);
		helper.assertTrue(adultGenes != null && adultGenes.genes().contains(FLEECE), "the goat takes the gene from the pool");
		var babies = helper.getLevel().getEntitiesOfClass(Goat.class, mother.getBoundingBox().inflate(2.0), Goat::isBaby);
		helper.assertValueEqual(babies.size(), 1, "the parents make one baby");
		CarriedGenes babyGenes = babies.getFirst().getAttached(ModAttachments.GENES);
		// The parents carry no gene, so the baby has none, or one gene after a mutation of 5%. It does not take the
		// pool gene of 100%.
		helper.assertTrue(babyGenes != null && babyGenes.genes().size() <= 1, "the bred baby takes the genes of its parents");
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
		return CreeperEffectsTest.plainPig(helper, pos);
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
			// A vanilla ram can miss, and then the goat waits 30 to 300 seconds. The test makes it try again soon.
			var memory = net.minecraft.world.entity.ai.memory.MemoryModuleType.RAM_COOLDOWN_TICKS;
			if (target.getHealth() == target.getMaxHealth() && goat.getBrain().getMemory(memory).orElse(0) > 40) {
				goat.getBrain().setMemory(memory, 20);
			}
		});
		helper.succeedWhen(() -> {
			helper.assertTrue(target.getHealth() < target.getMaxHealth(), "the goat rams its target");
			helper.assertTrue(goat.getTarget() == null, "the goat forgets its target after the ram");
		});
	}

	/**
	 * Runs one tick of the vanilla ram of the goat on the pig, as the ram does when the goat touches its target. The
	 * goat stands on the pig, and it moves at the same speed in each test, so the push is the same for each plain goat.
	 */
	static void ramNow(GameTestHelper helper, Goat goat, net.minecraft.world.entity.LivingEntity target) {
		// The goat touches the target from the block to the west, so the ram pushes the target to the east.
		goat.snapTo(target.position().add(-0.6, 0.0, 0.0), 0.0F, 0.0F);
		goat.setSpeed(0.6F);
		var ram = new net.minecraft.world.entity.ai.behavior.RamTarget(body -> net.minecraft.util.valueproviders.UniformInt.of(600, 6000),
				net.minecraft.world.entity.ai.targeting.TargetingConditions.forCombat().ignoreLineOfSight(), 3.0F, body -> 2.5,
				body -> net.minecraft.sounds.SoundEvents.GOAT_RAM_IMPACT, body -> net.minecraft.sounds.SoundEvents.GOAT_HORN_BREAK);
		goat.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.RAM_TARGET, target.position());
		try {
			var start = net.minecraft.world.entity.ai.behavior.RamTarget.class.getDeclaredMethod("start",
					net.minecraft.server.level.ServerLevel.class, Goat.class, long.class);
			start.setAccessible(true);
			start.invoke(ram, helper.getLevel(), goat, helper.getLevel().getGameTime());
			var tick = net.minecraft.world.entity.ai.behavior.RamTarget.class.getDeclaredMethod("tick",
					net.minecraft.server.level.ServerLevel.class, Goat.class, long.class);
			tick.setAccessible(true);
			tick.invoke(ram, helper.getLevel(), goat, helper.getLevel().getGameTime());
		} catch (ReflectiveOperationException exception) {
			throw new AssertionError(exception);
		}
	}

	@GameTest
	public void aHardShovePushesTwoTimesAsFar(GameTestHelper helper) {
		Goat plain = goat(helper, new BlockPos(1, 1, 1));
		Goat shove = goat(helper, new BlockPos(1, 1, 5), "test_goat_shove");
		var plainPig = CreeperEffectsTest.pigAt(helper, new BlockPos(5, 1, 1));
		var shovePig = CreeperEffectsTest.pigAt(helper, new BlockPos(5, 1, 5));
		ramNow(helper, plain, plainPig);
		ramNow(helper, shove, shovePig);
		// The hurt of the ram pushes 0.4 first, and the ram keeps half of that push, so a pig moves 0.2 plus the push of
		// the ram.
		double plainPush = plainPig.getDeltaMovement().horizontalDistance() - 0.2;
		double shovePush = shovePig.getDeltaMovement().horizontalDistance() - 0.2;
		helper.assertTrue(plainPush > 0.0, "the plain ram pushes the pig");
		helper.assertTrue(Math.abs(shovePush / plainPush - 2.0) < 0.01, "two times the push, not " + shovePush / plainPush);
		helper.succeed();
	}

	@GameTest
	public void aCliffTossThrowsTheTargetUp(GameTestHelper helper) {
		Goat toss = goat(helper, new BlockPos(1, 1, 1), "test_goat_toss");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(5, 1, 1));
		ramNow(helper, toss, pig);
		helper.assertTrue(Math.abs(pig.getDeltaMovement().y - Math.sqrt(2.0 * 0.08 * 2.0)) < 0.001,
				"the ram throws the pig up about 2 blocks, at " + pig.getDeltaMovement().y);
		helper.succeed();
	}

	@GameTest
	public void aMadRamRamsTwoTimesAsOften(GameTestHelper helper) {
		Goat mad = goat(helper, new BlockPos(1, 1, 1), "test_goat_mad");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(5, 1, 1));
		ramNow(helper, mad, pig);
		int cooldown = mad.getBrain().getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.RAM_COOLDOWN_TICKS)
				.orElse(-1);
		// The vanilla time between two rams is 600 to 6000 ticks.
		helper.assertTrue(cooldown >= 300 && cooldown <= 3000, "half the time to the next ram, not " + cooldown);
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void aChargeRangeChangesTheDistanceOfTheStartOfTheRam(GameTestHelper helper) {
		stoneFloor(helper);
		// The goats have AI, so that they stand on the floor. A mob in the air finds no path.
		Goat plain = rammer(helper, new BlockPos(6, 1, 0));
		Goat near = rammer(helper, new BlockPos(6, 1, 2), "test_goat_short");
		var pig = standingPig(helper, new BlockPos(7, 1, 1));
		var prepare = new net.minecraft.world.entity.ai.behavior.PrepareRamNearestTarget<Goat>(goat -> 600, 4, 7, 1.25F,
				net.minecraft.world.entity.ai.targeting.TargetingConditions.forCombat(), 20,
				goat -> net.minecraft.sounds.SoundEvents.GOAT_PREPARE_RAM);
		helper.runAfterDelay(5, () -> {
			try {
				var method = net.minecraft.world.entity.ai.behavior.PrepareRamNearestTarget.class.getDeclaredMethod(
						"calculateRammingStartPosition", net.minecraft.world.entity.PathfinderMob.class,
						net.minecraft.world.entity.LivingEntity.class);
				method.setAccessible(true);
				var plainStart = (java.util.Optional<BlockPos>) method.invoke(prepare, plain, pig);
				var shortStart = (java.util.Optional<BlockPos>) method.invoke(prepare, near, pig);
				helper.assertTrue(plainStart.isPresent() && shortStart.isPresent(), "both goats find a start");
				helper.assertValueEqual(plainStart.get().distManhattan(pig.blockPosition()), 7,
						"a vanilla ram starts 7 blocks away at most");
				helper.assertValueEqual(shortStart.get().distManhattan(pig.blockPosition()), 4,
						"a charge range of 0.6 starts 4 blocks away at most");
			} catch (ReflectiveOperationException exception) {
				throw new AssertionError(exception);
			}
			helper.succeed();
		});
	}

	@GameTest
	public void theHitGenesActOnTheRamOfAGoat(GameTestHelper helper) {
		Goat goat = goat(helper, new BlockPos(1, 1, 1), "test_goat_frost_ram");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(5, 1, 1));
		goat.setTarget(pig);
		ramNow(helper, goat, pig);
		helper.assertTrue(pig.getHealth() < pig.getMaxHealth(), "the ram hurts the pig");
		helper.assertTrue(pig.getTicksFrozen() > 0, "the ram freezes the pig");
		helper.assertTrue(goat.getTarget() == null, "the goat forgets its target after the ram");
		helper.succeed();
	}

	@GameTest(environment = CreeperEffectsTest.BLASTS, padding = 8)
	public void aShieldBusterRamStopsARaisedShield(GameTestHelper helper) {
		var player = CreeperEffectsTest.shieldedPlayer(helper);
		Goat goat = goat(helper, new BlockPos(1, 1, 1), "test_goat_frost_ram");
		goat.setTarget(player);
		// The player faces west, and the goat rams from the west, so the shield stops the ram.
		ramNow(helper, goat, player);
		helper.assertTrue(player.getCooldowns().isOnCooldown(
				new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SHIELD)), "the ram stops the shield");
		helper.succeed();
	}

	@GameTest
	public void aPeakJumpJumpsHigherAndLooksFartherForItsLongJump(GameTestHelper helper) {
		Goat plain = goat(helper, new BlockPos(1, 1, 1));
		Goat jumper = goat(helper, new BlockPos(5, 1, 5), "test_goat_peak_jump");
		io.github.stivengjekaj.originofspawns.evolution.GeneEffects.applyAttributes(jumper,
				io.github.stivengjekaj.originofspawns.evolution.GeneEffects.sources(helper.getLevel().registryAccess(),
						jumper.getAttached(ModAttachments.GENES)));
		var jump = jumper.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH);
		helper.assertTrue(Math.abs(jump.getValue() - jump.getBaseValue() * 1.3) < 0.0001, "a 30% stronger jump");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneGoats.jumpReach(plain, 5), 5,
				"a vanilla goat looks 5 blocks away for its long jump");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneGoats.jumpReach(jumper, 5), 7,
				"a 30% stronger jump looks about 30% farther");
		helper.succeed();
	}

	static final ReusedEffects.Maker GOAT_MAKER = (helper, pos, genes) -> goat(helper, pos, genes);

	@GameTest
	public void theReusedCombatEffectsWorkOnAGoat(GameTestHelper helper) {
		ReusedEffects.damageTaken(helper, GOAT_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aHerdBleatAddsDamageForEachGoatNear(GameTestHelper helper) {
		ReusedEffects.rally(helper, GOAT_MAKER, "test_rally_cry");
		helper.succeed();
	}

	@GameTest
	public void aLedgeLeapLeapsAtThePrey(GameTestHelper helper) {
		ReusedEffects.leap(helper, GOAT_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aCragDodgeStepsAsideFromAnAimedBow(GameTestHelper helper) {
		ReusedEffects.sidestep(helper, GOAT_MAKER);
		helper.succeed();
	}

	@GameTest
	public void theGainsOfAGoatActOnThePlayerThatItRams(GameTestHelper helper) {
		Goat goat = goat(helper, new BlockPos(1, 1, 1), "test_aura", "test_ambush_bite");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(net.minecraft.world.phys.Vec3.atBottomCenterOf(new BlockPos(3, 1, 1))));
		var hit = helper.getLevel().damageSources().noAggroMobAttack(goat);
		goat.tickCount = 20;
		io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.tick(goat, helper.getLevel());
		helper.assertFalse(player.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS), "a calm goat gives no Weakness");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.modifyDamage(player, hit, 10.0F),
				10.0F, "a calm goat has no first strike");
		goat.setTarget(player);
		io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.tick(goat, helper.getLevel());
		helper.assertTrue(player.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS), "the goat that rams the player gives Weakness");
		helper.assertTrue(Math.abs(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.modifyDamage(player, hit, 10.0F)
				- 15.0F) < 0.001F, "the goat has its first strike on the player that it rams");
		helper.succeed();
	}

	@GameTest
	public void aStoneBrowTakesNoExtraDamageFromACriticalHit(GameTestHelper helper) {
		Goat brow = goat(helper, new BlockPos(1, 1, 1), "test_crit_immune");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		io.github.stivengjekaj.originofspawns.evolution.Evolution.markCritical(brow);
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.modifyDamage(brow,
				helper.getLevel().damageSources().playerAttack(player), 6.0F), 4.0F, "no extra damage from a critical hit");
		helper.succeed();
	}

	@GameTest
	public void aSnowBlendHidesTheGoatFromAfar(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 0, 1), net.minecraft.world.level.block.Blocks.SNOW_BLOCK);
		helper.setBlock(new BlockPos(4, 0, 1), net.minecraft.world.level.block.Blocks.STONE);
		Goat onSnow = goat(helper, new BlockPos(1, 1, 1), "test_snowdrift");
		Goat onStone = goat(helper, new BlockPos(4, 1, 1), "test_snowdrift");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneEffects.hiddenBeyond(onSnow).orElse(-1.0F),
				8.0F, "hidden past 8 blocks while its state is true");
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneEffects.hiddenBeyond(onStone).isEmpty(),
				"seen from far while its state is false");
		helper.succeed();
	}

	@GameTest
	public void aSnowSlideLeavesPowderSnowOnlyInAir(GameTestHelper helper) {
		Goat goat = goat(helper, new BlockPos(1, 1, 1), "test_rimefall");
		io.github.stivengjekaj.originofspawns.evolution.GeneCombat.onDeath(goat, helper.getLevel());
		helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.POWDER_SNOW, new BlockPos(1, 1, 1));
		Goat blocked = goat(helper, new BlockPos(4, 1, 1), "test_rimefall");
		helper.setBlock(new BlockPos(4, 1, 1), net.minecraft.world.level.block.Blocks.OAK_FENCE);
		io.github.stivengjekaj.originofspawns.evolution.GeneCombat.onDeath(blocked, helper.getLevel());
		helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.OAK_FENCE, new BlockPos(4, 1, 1));
		helper.succeed();
	}

	@GameTest
	public void aSnowStepGoatWalksOnPowderSnow(GameTestHelper helper) {
		Goat plain = goat(helper, new BlockPos(1, 1, 1));
		Goat walker = goat(helper, new BlockPos(5, 1, 5), "test_snowshoe");
		helper.assertTrue(net.minecraft.world.level.block.PowderSnowBlock.canEntityWalkOnPowderSnow(walker),
				"the gene goat walks on powder snow");
		helper.assertFalse(net.minecraft.world.level.block.PowderSnowBlock.canEntityWalkOnPowderSnow(plain),
				"a vanilla goat sinks in powder snow");
		helper.succeed();
	}

	@GameTest
	public void aPeakGrudgeRamsTheNextPlayerAfterAKill(GameTestHelper helper) {
		Goat goat = goat(helper, new BlockPos(1, 1, 1), "test_kill_watch");
		var victim = CreeperEffectsTest.survivalPlayer(helper).player();
		var next = CreeperEffectsTest.survivalPlayer(helper).player();
		victim.setPos(helper.absoluteVec(net.minecraft.world.phys.Vec3.atBottomCenterOf(new BlockPos(2, 1, 1))));
		next.setPos(helper.absoluteVec(net.minecraft.world.phys.Vec3.atBottomCenterOf(new BlockPos(4, 1, 1))));
		victim.hurtServer(helper.getLevel(), helper.getLevel().damageSources().noAggroMobAttack(goat), 1000.0F);
		helper.assertTrue(victim.isDeadOrDying(), "the goat kills the player");
		helper.assertValueEqual(goat.getTarget(), next, "the goat targets the next player, and its ram goes at that player");
		helper.succeed();
	}

	@GameTest
	public void anEchoPeakCallsTheHerdAtThePlayerThatItRams(GameTestHelper helper) {
		Goat caller = goat(helper, new BlockPos(1, 1, 1), "test_goat_echo");
		Goat herd = goat(helper, new BlockPos(5, 1, 5));
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(net.minecraft.world.phys.Vec3.atBottomCenterOf(new BlockPos(3, 1, 1))));
		caller.setTarget(player);
		caller.tickCount = 20;
		io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.tick(caller, helper.getLevel());
		helper.assertValueEqual(herd.getTarget(), player, "the herd targets the player, and its ram goes at that player");
		helper.succeed();
	}

	@GameTest
	public void aPeakBornHasMoreHealthOnlyInAColdBiome(GameTestHelper helper) {
		Goat born = goat(helper, new BlockPos(1, 1, 1), "test_goat_peak_born");
		boolean cold = io.github.stivengjekaj.originofspawns.evolution.GeneCombat.test(born,
				io.github.stivengjekaj.originofspawns.definition.GeneEffect.When.COLD_BIOME);
		helper.succeedWhen(() -> {
			var health = born.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
			double expected = health.getBaseValue() * (cold ? 1.2 : 1.0);
			helper.assertTrue(Math.abs(health.getValue() - expected) < 0.0001, "the health follows the cold biome state");
		});
	}

	@GameTest
	public void aLoudGoatMakesLouderSteps(GameTestHelper helper) {
		var listener = CreeperEffectsTest.survivalPlayer(helper);
		listener.player().setPos(helper.absoluteVec(net.minecraft.world.phys.Vec3.atBottomCenterOf(new BlockPos(3, 1, 3))));
		Goat plain = goat(helper, new BlockPos(1, 1, 1));
		((io.github.stivengjekaj.originofspawns.mixin.GoatAccessor) plain).originofspawns$playStepSound(plain.blockPosition(),
				net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
		helper.assertValueEqual(listener.volumeOf(net.minecraft.sounds.SoundEvents.GOAT_STEP), 0.15F, "a plain step");
		Goat loud = goat(helper, new BlockPos(5, 1, 5), "test_bee_loud");
		((io.github.stivengjekaj.originofspawns.mixin.GoatAccessor) loud).originofspawns$playStepSound(loud.blockPosition(),
				net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
		helper.assertValueEqual(listener.volumeOf(net.minecraft.sounds.SoundEvents.GOAT_STEP), 0.3F, "a loud step");
		helper.succeed();
	}
}
