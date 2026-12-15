package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.DeathCondition;
import io.github.stivengjekaj.originofspawns.definition.GeneEffect.When;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneBlasts;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.goal.LeapGoal;
import io.github.stivengjekaj.originofspawns.evolution.goal.LurkGoal;
import io.github.stivengjekaj.originofspawns.mixin.CreeperAccessor;
import io.github.stivengjekaj.originofspawns.mixin.MobAccessor;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import java.util.UUID;

import com.mojang.authlib.GameProfile;

import io.netty.channel.embedded.EmbeddedChannel;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Tests the effects that the creeper genes use: the blast, the fuse, the charge, and the states of a creeper.
 */
public class CreeperEffectsTest {
	/**
	 * The test environment for blasts: no block breaks, and players take the normal damage.
	 */
	static final String BLASTS = "originofspawns_test:blasts";
	/**
	 * The test environment with a thunderstorm.
	 */
	static final String THUNDER = "originofspawns_test:thunder";

	@GameTest
	public void aChargedCreeperIsInTheChargedState(GameTestHelper helper) {
		Creeper creeper = creeperWith(helper, new BlockPos(1, 1, 1));
		helper.assertFalse(GeneCombat.test(creeper, When.CHARGED), "a plain creeper is not charged");
		charge(creeper);
		helper.assertTrue(GeneCombat.test(creeper, When.CHARGED), "a charged creeper");
		var zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(3, 1, 1));
		helper.assertFalse(GeneCombat.test(zombie, When.CHARGED), "a zombie is never charged");
		helper.succeed();
	}

	@GameTest
	public void aGeneCanSpawnTheCreeperCharged(GameTestHelper helper) {
		Creeper charged = creeperWith(helper, new BlockPos(1, 1, 1), "test_charged_spawn");
		Creeper plain = creeperWith(helper, new BlockPos(3, 1, 1));
		GeneBehaviors.onSpawn(charged, helper.getLevel(), EntitySpawnReason.NATURAL);
		GeneBehaviors.onSpawn(plain, helper.getLevel(), EntitySpawnReason.NATURAL);
		helper.assertTrue(charged.isPowered(), "the gene spawns it charged");
		helper.assertFalse(plain.isPowered(), "a plain creeper spawns with no charge");
		helper.succeed();
	}

	@GameTest(environment = THUNDER, maxTicks = 200)
	public void aLightningRodChargesInAThunderstorm(GameTestHelper helper) {
		Creeper rod = creeperWith(helper, new BlockPos(1, 1, 1), "test_lightning_rod");
		Creeper plain = creeperWith(helper, new BlockPos(3, 1, 1));
		// The storm grows for some seconds before the world counts it as a thunderstorm.
		helper.succeedWhen(() -> {
			helper.assertTrue(rod.isPowered(), "the storm charges the creeper with the gene");
			helper.assertFalse(plain.isPowered(), "the storm does not charge a plain creeper");
		});
	}

	@GameTest(maxTicks = 30)
	public void aLightningRodStaysPlainInClearWeather(GameTestHelper helper) {
		Creeper rod = creeperWith(helper, new BlockPos(1, 1, 1), "test_lightning_rod");
		helper.runAfterDelay(25, () -> {
			helper.assertFalse(helper.getLevel().isThundering(), "no storm in this test");
			helper.assertFalse(rod.isPowered(), "no charge with no storm");
			helper.succeed();
		});
	}

	@GameTest
	public void aDeathWhileTheFuseBurnsIsAFuseDeath(GameTestHelper helper) {
		Creeper calm = creeperWith(helper, new BlockPos(1, 1, 1));
		Creeper swelling = creeperWith(helper, new BlockPos(3, 1, 1));
		Creeper lit = creeperWith(helper, new BlockPos(5, 1, 1));
		swelling.setSwellDir(1);
		lit.ignite();
		var source = helper.getLevel().damageSources().generic();
		helper.assertFalse(Evolution.facts(calm, source, helper.getLevel()).contains(DeathCondition.FUSE),
				"no fuse burns");
		helper.assertTrue(Evolution.facts(swelling, source, helper.getLevel()).contains(DeathCondition.FUSE),
				"the fuse of a swelling creeper burns");
		helper.assertTrue(Evolution.facts(lit, source, helper.getLevel()).contains(DeathCondition.FUSE),
				"the fuse of a lit creeper burns");
		helper.succeed();
	}

	@GameTest
	public void leafCoverHidesACreeperInLeavesAndGrass(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 0, 1), Blocks.GRASS_BLOCK);
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.SHORT_GRASS);
		helper.setBlock(new BlockPos(3, 0, 1), Blocks.GRASS_BLOCK);
		helper.setBlock(new BlockPos(3, 1, 1), Blocks.FERN);
		helper.setBlock(new BlockPos(5, 1, 1), Blocks.OAK_LEAVES);
		helper.setBlock(new BlockPos(7, 0, 1), Blocks.STONE);
		Creeper inGrass = creeperWith(helper, new BlockPos(1, 1, 1), "test_leafskin");
		Creeper inFern = creeperWith(helper, new BlockPos(3, 1, 1), "test_leafskin");
		Creeper inLeaves = creeperWith(helper, new BlockPos(5, 1, 1), "test_leafskin");
		Creeper inOpen = creeperWith(helper, new BlockPos(7, 1, 1), "test_leafskin");
		helper.assertTrue(GeneEffects.translucentOpacity(inGrass).isPresent(), "short grass hides the creeper");
		helper.assertTrue(GeneEffects.translucentOpacity(inFern).isPresent(), "a fern hides the creeper");
		helper.assertTrue(GeneEffects.translucentOpacity(inLeaves).isPresent(), "leaves hide the creeper");
		helper.assertTrue(GeneEffects.translucentOpacity(inOpen).isEmpty(), "the creeper in the open is solid");
		helper.succeed();
	}

	@GameTest(environment = BLASTS, padding = 16)
	public void aLargerBlastReachesFarther(GameTestHelper helper) {
		Creeper plain = creeperWith(helper, new BlockPos(1, 1, 1));
		Creeper big = creeperWith(helper, new BlockPos(1, 1, 12), "test_big_bang");
		// The blast of a plain creeper reaches 6 blocks. A pig at 8 blocks is out of its reach.
		Pig nearPlain = pigAt(helper, new BlockPos(9, 1, 1));
		Pig nearBig = pigAt(helper, new BlockPos(9, 1, 12));
		explode(plain);
		explode(big);
		helper.assertValueEqual(nearPlain.getHealth(), nearPlain.getMaxHealth(), "the plain blast misses the pig");
		helper.assertTrue(!nearBig.isAlive() || nearBig.getHealth() < nearBig.getMaxHealth(),
				"the larger blast reaches the pig");
		helper.succeed();
	}

	@GameTest
	public void aBlastSizeCanNeedTheCharge(GameTestHelper helper) {
		Creeper creeper = creeperWith(helper, new BlockPos(1, 1, 1), "test_overcharge");
		helper.assertValueEqual(GeneBlasts.sizeMultiplier(creeper), 1.0F, "no change without the charge");
		charge(creeper);
		helper.assertValueEqual(GeneBlasts.sizeMultiplier(creeper), 1.25F, "a larger blast with the charge");
		helper.succeed();
	}

	@GameTest(environment = BLASTS, padding = 8, maxTicks = 100)
	public void aLongerFuseExplodesLater(GameTestHelper helper) {
		Creeper slow = creeperWith(helper, new BlockPos(1, 1, 1), "test_long_fuse");
		helper.assertValueEqual(GeneBlasts.fuseTicks(slow, 30), 60, "two times the vanilla fuse");
		slow.ignite();
		// The vanilla fuse ends after 30 ticks.
		helper.runAfterDelay(45, () -> {
			helper.assertFalse(slow.isRemoved(), "the slow creeper still burns its fuse");
			helper.assertTrue(slow.getSwelling(1.0F) > 0.5F, "the fuse burns");
		});
		helper.runAfterDelay(70, () -> {
			helper.assertTrue(slow.isRemoved(), "the slow creeper exploded after 60 ticks");
			helper.succeed();
		});
	}

	@GameTest
	public void aShortFuseKeepsAFiniteSwell(GameTestHelper helper) {
		Creeper quick = creeperWith(helper, new BlockPos(1, 1, 1), "test_tiny_fuse");
		// The game divides the swell by the fuse less 2 ticks, so a fuse of 2 ticks or less breaks the drawing.
		helper.assertValueEqual(GeneBlasts.fuseTicks(quick, 30), 3, "the shortest fuse");
		helper.assertValueEqual(GeneBlasts.fuseTicks(quick, 2), 2, "a vanilla fuse that is already short stays");
		quick.setSwellDir(1);
		quick.tick();
		helper.assertTrue(Float.isFinite(quick.getSwelling(1.0F)), "the swell is a number");
		quick.discard();
		helper.succeed();
	}

	@GameTest(environment = BLASTS, padding = 8)
	public void damageEffectsChangeTheBlastDamage(GameTestHelper helper) {
		// Each blast has the same place, so only the genes change the damage.
		float plain = blastDamageToGolem(helper);
		float soft = blastDamageToGolem(helper, "test_soft_blast");
		helper.assertTrue(plain > 0.0F, "the plain blast hurts the golem");
		helper.assertTrue(Math.abs(soft - plain * 0.5F) < 0.01F, "half the damage, was " + soft + " of " + plain);
		helper.succeed();
	}

	@GameTest(environment = BLASTS, padding = 8)
	public void moreBlastDamageToATag(GameTestHelper helper) {
		float plain = blastDamageToGolem(helper);
		float breaker = blastDamageToGolem(helper, "test_golem_breaker");
		helper.assertTrue(Math.abs(breaker - plain * 2.0F) < 0.01F, "two times the damage, was " + breaker + " of " + plain);
		helper.succeed();
	}

	/**
	 * Explodes a creeper with the genes 4 blocks from a new iron golem, and returns the health that the golem lost.
	 * The golem goes away after the blast.
	 */
	static float blastDamageToGolem(GameTestHelper helper, String... genes) {
		Creeper creeper = creeperWith(helper, new BlockPos(1, 1, 2), genes);
		IronGolem golem = MountEffectsTest.mob(helper, EntityTypes.IRON_GOLEM, new BlockPos(5, 1, 2));
		float before = golem.getHealth();
		explode(creeper);
		float lost = before - golem.getHealth();
		golem.discard();
		return lost;
	}

	@GameTest(environment = BLASTS, padding = 8, maxTicks = 80)
	public void aBlastCloudHasTheRadiusOfTheBlast(GameTestHelper helper) {
		Creeper plain = creeperWith(helper, new BlockPos(1, 1, 1), "test_toxic_blast");
		Creeper big = creeperWith(helper, new BlockPos(6, 1, 6), "test_toxic_blast", "test_big_bang");
		explode(plain);
		explode(big);
		AreaEffectCloud small = cloudNear(helper, plain);
		AreaEffectCloud large = cloudNear(helper, big);
		helper.assertValueEqual(small.getRadius(), 3.0F, "the radius of a plain blast");
		helper.assertValueEqual(large.getRadius(), 6.0F, "the radius of a larger blast");
		helper.assertValueEqual(small.getDuration(), 120, "the cloud stays 6 seconds");
		// A pig that walks in after the blast gets the effect of the cloud.
		Pig pig = pigAt(helper, new BlockPos(1, 1, 1));
		helper.succeedWhen(() -> helper.assertTrue(pig.hasEffect(MobEffects.POISON), "the pig is poisoned"));
	}

	@GameTest(environment = BLASTS, padding = 8)
	public void aBlastGivesItsEffectsToTheEntitiesThatItHurts(GameTestHelper helper) {
		Creeper plain = creeperWith(helper, new BlockPos(1, 1, 1));
		IronGolem plainGolem = MountEffectsTest.mob(helper, EntityTypes.IRON_GOLEM, new BlockPos(5, 1, 1));
		explode(plain);
		helper.assertTrue(plainGolem.getHealth() < plainGolem.getMaxHealth(), "the plain blast hurts the golem");
		helper.assertTrue(plainGolem.getActiveEffects().isEmpty(), "the plain blast gives no effects");
		plainGolem.discard();
		Creeper stunner = creeperWith(helper, new BlockPos(1, 1, 1), "test_concussion");
		IronGolem golem = MountEffectsTest.mob(helper, EntityTypes.IRON_GOLEM, new BlockPos(5, 1, 1));
		explode(stunner);
		helper.assertTrue(golem.hasEffect(MobEffects.NAUSEA), "the blast gives Nausea");
		helper.assertValueEqual(golem.getEffect(MobEffects.SLOWNESS).getDuration(), 100, "Slowness for 5 seconds");
		helper.succeed();
	}

	@GameTest(environment = BLASTS, padding = 8, maxTicks = 40)
	public void shrapnelGoesThroughAShield(GameTestHelper helper) {
		ServerPlayer plainTarget = shieldedPlayer(helper);
		explode(creeperWith(helper, new BlockPos(1, 1, 1)));
		helper.assertTrue(plainTarget.getHealth() > plainTarget.getMaxHealth() - 1.0F, "the shield stops a plain blast");
		helper.assertTrue(plainTarget.getOffhandItem().getDamageValue() > 0, "a plain blast damages the shield");
		ServerPlayer target = shieldedPlayer(helper);
		explode(creeperWith(helper, new BlockPos(1, 1, 1), "test_shrapnel"));
		helper.assertTrue(target.getHealth() < target.getMaxHealth() - 5.0F, "shrapnel hurts the player behind the shield");
		helper.assertValueEqual(target.getOffhandItem().getDamageValue(), 0, "shrapnel does not damage the shield");
		helper.succeed();
	}

	@GameTest(environment = BLASTS, padding = 8)
	public void aChainReactionLightsTheCreepersNearIt(GameTestHelper helper) {
		Creeper first = creeperWith(helper, new BlockPos(1, 1, 1), "test_chain_reaction");
		Creeper near = creeperWith(helper, new BlockPos(5, 1, 1), "test_chain_reaction");
		Creeper swelling = creeperWith(helper, new BlockPos(1, 1, 5));
		Creeper far = creeperWith(helper, new BlockPos(1, 1, 8));
		swelling.setSwellDir(1);
		explode(first);
		helper.assertTrue(near.isIgnited(), "the near creeper burns its fuse");
		helper.assertTrue(near.getAttachedOrElse(ModAttachments.CHAIN_LIT, false), "the chain lit the near creeper");
		helper.assertFalse(swelling.hasAttached(ModAttachments.CHAIN_LIT), "a creeper that was lit stays as it was");
		helper.assertFalse(far.isIgnited(), "a creeper out of the radius is not lit");
		// The near creeper has the gene too, but a creeper that a chain lit does not light more creepers.
		Creeper next = creeperWith(helper, new BlockPos(9, 1, 1));
		explode(near);
		helper.assertFalse(next.isIgnited(), "the chain stops after one step");
		helper.succeed();
	}

	@GameTest(environment = BLASTS, padding = 8, maxTicks = 120)
	public void anAftershockIsASmallerSecondBlast(GameTestHelper helper) {
		explode(creeperWith(helper, new BlockPos(1, 1, 1), "test_aftershock"));
		// The golems come after the first blast. The second blast has a radius of 1.5, so it reaches 3 blocks.
		IronGolem near = MountEffectsTest.mob(helper, EntityTypes.IRON_GOLEM, new BlockPos(3, 1, 1));
		IronGolem far = MountEffectsTest.mob(helper, EntityTypes.IRON_GOLEM, new BlockPos(5, 1, 1));
		helper.runAfterDelay(30, () -> helper.assertValueEqual(near.getHealth(), near.getMaxHealth(),
				"no second blast before 2 seconds"));
		helper.runAfterDelay(45, () -> {
			helper.assertTrue(near.getHealth() < near.getMaxHealth(), "the second blast hurts the near golem");
			helper.assertValueEqual(far.getHealth(), far.getMaxHealth(), "the second blast is smaller");
			near.discard();
		});
		helper.runAfterDelay(50, () -> {
			// A golem at the place of the blasts takes damage from a blast of each size.
			IronGolem later = MountEffectsTest.mob(helper, EntityTypes.IRON_GOLEM, new BlockPos(1, 1, 1));
			helper.runAfterDelay(50, () -> {
				helper.assertValueEqual(later.getHealth(), later.getMaxHealth(), "no third blast");
				helper.succeed();
			});
		});
	}

	@GameTest(environment = BLASTS, padding = 24, maxTicks = 20)
	public void aPlainFuseHisses(GameTestHelper helper) {
		Listener listener = listener(helper);
		Creeper creeper = creeperWith(helper, new BlockPos(1, 1, 1));
		lightWithFlintAndSteel(helper, creeper);
		helper.runAfterDelay(3, () -> {
			helper.assertTrue(listener.heard(SoundEvents.FLINTANDSTEEL_USE), "the flint and steel makes a sound");
			helper.assertTrue(listener.heard(SoundEvents.CREEPER_PRIMED), "the fuse hisses");
			creeper.discard();
			helper.succeed();
		});
	}

	@GameTest(environment = BLASTS, padding = 24, maxTicks = 20)
	public void aSilentFuseMakesNoSound(GameTestHelper helper) {
		Listener listener = listener(helper);
		Creeper creeper = creeperWith(helper, new BlockPos(1, 1, 1), "test_silent_fuse");
		lightWithFlintAndSteel(helper, creeper);
		helper.runAfterDelay(3, () -> {
			helper.assertTrue(creeper.getSwelling(1.0F) > 0.0F, "the fuse burns");
			helper.assertFalse(listener.heard(SoundEvents.FLINTANDSTEEL_USE), "the flint and steel makes no sound");
			helper.assertFalse(listener.heard(SoundEvents.CREEPER_PRIMED), "the fuse does not hiss");
			creeper.discard();
			helper.succeed();
		});
	}

	@GameTest(environment = BLASTS, padding = 24, maxTicks = 20)
	public void aPlainCreeperHasNormalSounds(GameTestHelper helper) {
		assertSoundVolumes(helper, 1.0F);
	}

	@GameTest(environment = BLASTS, padding = 24, maxTicks = 20)
	public void aLoudCreeperHasLouderStepsAndFuse(GameTestHelper helper) {
		assertSoundVolumes(helper, 2.0F, "test_loud");
	}

	/**
	 * Makes a creeper with the genes walk a step on stone and light its fuse. Then it checks that the step and the
	 * hiss have the vanilla volume times the multiplier.
	 */
	static void assertSoundVolumes(GameTestHelper helper, float multiplier, String... genes) {
		helper.setBlock(new BlockPos(1, 0, 1), Blocks.STONE);
		helper.setBlock(new BlockPos(2, 0, 1), Blocks.STONE);
		helper.setBlock(new BlockPos(3, 0, 1), Blocks.STONE);
		Listener listener = listener(helper);
		Creeper creeper = creeperWith(helper, new BlockPos(1, 1, 1), genes);
		helper.runAfterDelay(2, () -> {
			// A small move down hits the stone, so the creeper is on the ground and makes a step.
			creeper.move(MoverType.SELF, new Vec3(2.0, -0.1, 0.0));
			creeper.ignite();
		});
		helper.runAfterDelay(5, () -> {
			// The stone has a volume of 1, and the game plays a step at 0.15 of it.
			helper.assertValueEqual(listener.volumeOf(SoundEvents.STONE_STEP), 0.15F * multiplier, "the step");
			helper.assertValueEqual(listener.volumeOf(SoundEvents.CREEPER_PRIMED), multiplier, "the hiss");
			creeper.discard();
			helper.succeed();
		});
	}

	/**
	 * Lights the fuse of the creeper with the flint and steel of a second player, as a player does.
	 */
	static void lightWithFlintAndSteel(GameTestHelper helper, Creeper creeper) {
		ServerPlayer lighter = survivalPlayer(helper).player();
		lighter.setPos(creeper.position().add(1.0, 0.0, 0.0));
		lighter.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FLINT_AND_STEEL));
		creeper.interact(lighter, InteractionHand.MAIN_HAND, creeper.position());
	}

	/**
	 * A player next to the test that keeps the packets that the server sends to it.
	 */
	record Listener(ServerPlayer player, EmbeddedChannel channel) {
		/**
		 * Returns true if the server sent this sound to the player.
		 */
		boolean heard(SoundEvent sound) {
			return volumeOf(sound) >= 0.0F;
		}

		/**
		 * Returns the volume of the last time that the server sent this sound to the player, or -1.
		 */
		float volumeOf(SoundEvent sound) {
			Object packet;
			float volume = -1.0F;
			java.util.List<Object> kept = new java.util.ArrayList<>();
			while ((packet = channel.readOutbound()) != null) {
				kept.add(packet);
				if (packet instanceof ClientboundSoundPacket soundPacket && soundPacket.getSound().value() == sound) {
					volume = soundPacket.getVolume();
				}
			}
			kept.forEach(channel::writeOutbound);
			return volume;
		}
	}

	static Listener listener(GameTestHelper helper) {
		Listener listener = survivalPlayer(helper);
		listener.player().setNoGravity(true);
		listener.player().setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(4, 1, 4))));
		return listener;
	}

	@GameTest(environment = BLASTS, padding = 8, maxTicks = 40)
	public void theLightningOfABlastDoesNotCharge(GameTestHelper helper) {
		Creeper conductor = creeperWith(helper, new BlockPos(1, 1, 1), "test_conductor");
		explode(conductor);
		helper.assertValueEqual(helper.getLevel().getEntitiesOfClass(LightningBolt.class,
				conductor.getBoundingBox().inflate(1.0)).size(), 1, "lightning at the blast");
		// This creeper comes after the blast, so only the lightning hits it.
		Creeper near = creeperWith(helper, new BlockPos(2, 1, 1));
		helper.runAfterDelay(10, () -> {
			helper.assertTrue(near.getHealth() < near.getMaxHealth(), "the lightning hits the near creeper");
			helper.assertFalse(near.isPowered(), "the lightning of a blast does not charge it");
			helper.succeed();
		});
	}

	@GameTest
	public void groundedTakesNoDamageAndNoFireFromLightning(GameTestHelper helper) {
		Creeper grounded = creeperWith(helper, new BlockPos(1, 1, 1), "test_grounded");
		Creeper plain = creeperWith(helper, new BlockPos(1, 1, 3));
		LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		// A bolt calls this on each entity near it.
		plain.thunderHit(helper.getLevel(), bolt);
		grounded.thunderHit(helper.getLevel(), bolt);
		helper.assertTrue(plain.getHealth() < plain.getMaxHealth(), "the lightning hurts a plain creeper");
		helper.assertTrue(plain.getRemainingFireTicks() > 0, "the lightning burns a plain creeper");
		helper.assertValueEqual(grounded.getHealth(), grounded.getMaxHealth(), "no damage from the lightning");
		helper.assertTrue(grounded.getRemainingFireTicks() <= 0, "no fire from the lightning");
		helper.assertTrue(grounded.isPowered(), "the lightning still charges it");
		helper.succeed();
	}

	@GameTest
	public void unseenAsksIfThePlayerSawTheMob(GameTestHelper helper) {
		Creeper creeper = creeperWith(helper, new BlockPos(1, 1, 5), "test_surprise");
		ServerPlayer player = playerFacing(helper, 0.0F);
		// The creeper is to the south. The player looks south at it, and to the west is to the side.
		face(player, 90.0F);
		helper.assertTrue(GeneCombat.test(creeper, When.UNSEEN, player), "the player never looked at the creeper");
		face(player, 0.0F);
		helper.assertFalse(GeneCombat.test(creeper, When.UNSEEN, player), "the player looks at the creeper");
		Evolution.trackLooks(creeper, helper.getLevel());
		face(player, 90.0F);
		helper.assertFalse(GeneCombat.test(creeper, When.UNSEEN, player), "the player looked at it a short time ago");
		face(player, 180.0F);
		helper.assertTrue(GeneCombat.test(creeper, When.UNSEEN, player), "the creeper is behind the player");
		face(player, 90.0F);
		long old = helper.getLevel().getGameTime() - 100L;
		creeper.setAttached(ModAttachments.LOOK_TIMES, java.util.Map.of(player.getUUID(), old));
		helper.assertTrue(GeneCombat.test(creeper, When.UNSEEN, player), "the last look is older than 3 seconds");
		creeper.setTarget(player);
		helper.assertTrue(GeneCombat.test(creeper, When.UNSEEN), "with no victim, the state asks about the target");
		helper.succeed();
	}

	@GameTest
	public void onlyAMobWithTheUnseenStateRecordsLooks(GameTestHelper helper) {
		Creeper plain = creeperWith(helper, new BlockPos(0, 1, 5));
		Creeper surprise = creeperWith(helper, new BlockPos(1, 1, 5), "test_surprise");
		Creeper fast = creeperWith(helper, new BlockPos(2, 1, 5), "test_unseen_speed");
		// The player looks south at the three creepers.
		ServerPlayer player = playerFacing(helper, 0.0F);
		for (Creeper creeper : java.util.List.of(plain, surprise, fast)) {
			helper.assertTrue(Evolution.looksAt(player, creeper), "the player looks at each creeper");
			Evolution.trackLooks(creeper, helper.getLevel());
		}
		helper.assertFalse(plain.hasAttached(ModAttachments.LOOK_TIMES), "no gene needs the looks at a plain creeper");
		helper.assertTrue(surprise.hasAttached(ModAttachments.LOOK_TIMES), "the damage gene needs the looks");
		helper.assertTrue(fast.hasAttached(ModAttachments.LOOK_TIMES), "a gene with the state in another effect needs them");
		helper.succeed();
	}

	@GameTest
	public void aSurpriseBlastHurtsOnlyThePlayersThatDidNotSeeIt(GameTestHelper helper) {
		Creeper creeper = creeperWith(helper, new BlockPos(1, 1, 5), "test_surprise");
		ServerPlayer watcher = playerFacing(helper, 0.0F);
		ServerPlayer surprised = playerFacing(helper, 180.0F);
		var blast = helper.getLevel().damageSources().explosion(creeper, creeper);
		// One blast hits both players, and each player gets its own answer.
		helper.assertValueEqual(GeneCombat.modifyDamage(watcher, blast, 10.0F), 10.0F, "the watcher takes normal damage");
		helper.assertValueEqual(GeneCombat.modifyDamage(surprised, blast, 10.0F), 13.0F, "the surprised player");
		helper.succeed();
	}

	@GameTest(environment = BLASTS, padding = 8)
	public void aBlastThatKillsAPlayerRaisesTheGenesOfTheCreeper(GameTestHelper helper) {
		Creeper creeper = creeperWith(helper, new BlockPos(1, 1, 3), "test_big_bang");
		ServerPlayer player = playerFacing(helper, 0.0F);
		player.setHealth(1.0F);
		Identifier gene = Identifier.fromNamespaceAndPath("originofspawns_test", "test_big_bang");
		Identifier species = Identifier.withDefaultNamespace("creeper");
		BiomeCategory category = BiomeCategory.of(helper.getLevel().getBiome(creeper.blockPosition()));
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		// The test world keeps the gene pools from the last run, so the frequency could already be at 100%.
		pools.setFrequency(species, category, gene, 0.0F);
		float before = pools.frequency(species, category, gene);
		explode(creeper);
		helper.assertTrue(player.isDeadOrDying(), "the blast kills the player");
		helper.assertTrue(pools.frequency(species, category, gene) > before, "the gene of the creeper rises");
		helper.succeed();
	}

	@GameTest
	public void aPatientCreeperLightsItsFuseWhenThePlayerComesNear(GameTestHelper helper) {
		Creeper patient = creeperWith(helper, new BlockPos(1, 1, 4), "test_patient");
		Creeper lurker = creeperWith(helper, new BlockPos(3, 1, 4), "test_lurker");
		ServerPlayer player = playerFacing(helper, 0.0F);
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(2, 1, 9))));
		patient.setTarget(player);
		lurker.setTarget(player);
		GeneBehaviors.tick(patient, helper.getLevel());
		helper.assertFalse(patient.isIgnited(), "the player is out of the radius");
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(2, 1, 1))));
		GeneBehaviors.tick(patient, helper.getLevel());
		GeneBehaviors.tick(lurker, helper.getLevel());
		helper.assertTrue(patient.isIgnited(), "the patient creeper lights its fuse");
		helper.assertFalse(lurker.isIgnited(), "a lurk with no ignite does not light the fuse");
		helper.succeed();
	}

	@GameTest(environment = BLASTS, padding = 8)
	public void aDeathCloudComesOnlyFromADeathBeforeTheBlast(GameTestHelper helper) {
		Creeper killed = creeperWith(helper, new BlockPos(1, 1, 1), "test_gas_leak");
		Creeper exploded = creeperWith(helper, new BlockPos(1, 1, 7), "test_gas_leak");
		killed.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 100.0F);
		helper.assertTrue(killed.isDeadOrDying(), "the creeper dies");
		explode(exploded);
		helper.assertValueEqual(cloudsAt(helper, killed).size(), 1, "a death leaves the cloud");
		helper.assertValueEqual(cloudsAt(helper, exploded).size(), 0, "a blast is not a death, so it leaves no cloud");
		helper.succeed();
	}

	@GameTest
	public void theBehaviorGoalsWorkOnACreeper(GameTestHelper helper) {
		Creeper creeper = creeperWith(helper, new BlockPos(1, 1, 1), "test_creeper_moves");
		GeneBehaviors.installGoals(creeper);
		var goals = ((MobAccessor) creeper).originofspawns$goalSelector().getAvailableGoals().stream()
				.map(WrappedGoal::getGoal).toList();
		helper.assertTrue(goals.stream().anyMatch(LeapGoal.class::isInstance), "the creeper has the leap goal");
		helper.assertTrue(goals.stream().anyMatch(LurkGoal.class::isInstance), "the creeper has the lurk goal");
		helper.succeed();
	}

	/**
	 * Makes a player at the north end of the test that faces in the direction of the yaw.
	 */
	static ServerPlayer playerFacing(GameTestHelper helper, float yaw) {
		ServerPlayer player = survivalPlayer(helper).player();
		player.setNoGravity(true);
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(1, 1, 1))));
		face(player, yaw);
		return player;
	}

	static void face(ServerPlayer player, float yaw) {
		player.setYRot(yaw);
		player.setYHeadRot(yaw);
		player.setYBodyRot(yaw);
		player.setXRot(0.0F);
	}

	/**
	 * Makes a player in survival 4 blocks east of the blast place, who holds a shield up to the west.
	 */
	static ServerPlayer shieldedPlayer(GameTestHelper helper) {
		ServerPlayer player = survivalPlayer(helper).player();
		player.setNoGravity(true);
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
		player.startUsingItem(InteractionHand.OFF_HAND);
		// The player goes to its place first. All test players join at the spawn of the world and stay until the end of
		// the run, so a tick there can give the damage of a crowd, and a later test then sees a hurt player.
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(5, 1, 1))));
		// A shield blocks only after it is up for a short time. A mock player is not ticked by the server.
		for (int i = 0; i < 10; i++) {
			player.doTick();
		}
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(5, 1, 1))));
		player.setYRot(90.0F);
		player.setYHeadRot(90.0F);
		helper.assertTrue(player.isBlocking(), "the player holds the shield up");
		helper.assertValueEqual(player.getHealth(), player.getMaxHealth(), "the player starts with full health");
		return player;
	}

	/**
	 * Makes a player in the level in survival mode, who can take damage. The mock player of the test helper is always
	 * in creative mode, so its items take no damage. The channel keeps the packets that the server sends to the player.
	 */
	static Listener survivalPlayer(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		var cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "test-survival-player"), false);
		ServerPlayer player = new ServerPlayer(server, helper.getLevel(), cookie.gameProfile(), cookie.clientInformation()) {
			@Override
			public GameType gameMode() {
				return GameType.SURVIVAL;
			}
		};
		Connection connection = new Connection(PacketFlow.SERVERBOUND);
		EmbeddedChannel channel = new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection, player, cookie);
		player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
		// A player takes no damage until its client tells the server that the world loaded.
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		return new Listener(player, channel);
	}

	static java.util.List<AreaEffectCloud> cloudsAt(GameTestHelper helper, Creeper creeper) {
		return helper.getLevel().getEntitiesOfClass(AreaEffectCloud.class, creeper.getBoundingBox().inflate(0.5),
				cloud -> cloud.position().distanceTo(creeper.position()) < 0.5);
	}

	static AreaEffectCloud cloudNear(GameTestHelper helper, Creeper creeper) {
		// A large cloud reaches far, so only a cloud whose center is at the creeper counts.
		var clouds = helper.getLevel().getEntitiesOfClass(AreaEffectCloud.class, creeper.getBoundingBox().inflate(0.5),
				cloud -> cloud.position().distanceTo(creeper.position()) < 0.5);
		helper.assertValueEqual(clouds.size(), 1, "one cloud at the blast");
		return clouds.getFirst();
	}

	static void explode(Creeper creeper) {
		((CreeperAccessor) creeper).originofspawns$explode();
	}

	static Pig pigAt(GameTestHelper helper, BlockPos pos) {
		Pig pig = plainPig(helper, pos);
		pig.setNoGravity(true);
		return pig;
	}

	/**
	 * Spawns a pig with no AI goals and no genes. A pig rolls pig genes, such as armor. The tests use the pig as a plain
	 * target.
	 */
	static Pig plainPig(GameTestHelper helper, BlockPos pos) {
		Pig pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, pos);
		HybridTest.clearGenes(helper.getLevel(), pig);
		pig.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.GENES,
				new io.github.stivengjekaj.originofspawns.evolution.CarriedGenes(java.util.List.of()));
		pig.setHealth(pig.getMaxHealth());
		return pig;
	}

	static void charge(Creeper creeper) {
		creeper.getEntityData().set(CreeperAccessor.originofspawns$poweredData(), true);
	}

	static Creeper creeperWith(GameTestHelper helper, BlockPos pos, String... genes) {
		Creeper creeper = EntityTypes.CREEPER.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		creeper.setAttached(ModAttachments.GENES, new CarriedGenes(java.util.Arrays.stream(genes)
				.map(gene -> Identifier.fromNamespaceAndPath("originofspawns_test", gene)).toList()));
		creeper.setNoAi(true);
		creeper.setPersistenceRequired();
		creeper.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(pos)), 0.0F, 0.0F);
		helper.getLevel().addFreshEntity(creeper);
		return creeper;
	}
}
