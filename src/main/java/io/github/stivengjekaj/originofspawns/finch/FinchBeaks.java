package io.github.stivengjekaj.originofspawns.finch;

import java.util.Comparator;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.mixin.MobAccessor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;

import org.jspecify.annotations.Nullable;

/**
 * The gains and the downsides of the 6 beaks. The finch runs them each second.
 */
public final class FinchBeaks {
	/** A ground beak drops at most one wheat seed in this many ticks: 5 minutes. */
	public static final int SEED_TICKS = 6000;
	/** A tree beak drops a cocoa bean each this many ticks in a jungle: 10 minutes. */
	public static final int COCOA_TICKS = 12000;
	/** A fed finch eats each this many ticks: 2 minutes. */
	public static final int EAT_TICKS = 2400;
	/** A cactus beak breaks the flower that it eats with this chance. */
	public static final float FLOWER_BREAK = 0.1F;
	/** A vampire or warbler beak pecks one time in this many ticks: 3 seconds. */
	public static final int PECK_TICKS = 60;
	/** A beak pecks mobs in this many blocks. */
	public static final double PECK_RANGE = 2.0;
	/** The large ground beak flies this much slower. */
	public static final double HEAVY_BEAK_SPEED = -0.25;
	private static final Identifier HEAVY_BEAK = OriginOfSpawns.id("heavy_beak");

	private FinchBeaks() {
	}

	/**
	 * Gives a finch with the large ground beak 25% less speed in flight, and takes it from the other beaks.
	 */
	public static void applyModifiers(Finch finch) {
		AttributeInstance flying = finch.getAttribute(Attributes.FLYING_SPEED);
		if (flying == null) {
			return;
		}
		flying.removeModifier(HEAVY_BEAK);
		if (finch.beak() == Beak.LARGE_GROUND) {
			flying.addPermanentModifier(new AttributeModifier(HEAVY_BEAK, HEAVY_BEAK_SPEED,
					AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}
	}

	/**
	 * Returns true when the beak keeps the finch from the damage: a cactus beak sits on a cactus, and a large ground
	 * beak goes into a sweet berry bush.
	 */
	public static boolean ignores(Finch finch, DamageSource source) {
		return finch.beak() == Beak.CACTUS && source.is(DamageTypes.CACTUS)
				|| finch.beak() == Beak.LARGE_GROUND && source.is(DamageTypes.SWEET_BERRY_BUSH);
	}

	/**
	 * Returns the longest flight of the finch: 2 blocks shorter with the heavy large ground beak.
	 */
	public static int longestFlight(Finch finch) {
		return finch.beak() == Beak.LARGE_GROUND ? 6 : 8;
	}

	/**
	 * Runs the actions of the beak, one time each second.
	 */
	public static void everySecond(Finch finch, ServerLevel level) {
		long now = level.getGameTime();
		switch (finch.beak()) {
			case GROUND -> {
				if (now - finch.lastDrop() >= SEED_TICKS && pecksGrass(finch, level)) {
					finch.spawnAtLocation(level, Items.WHEAT_SEEDS);
					finch.setLastDrop(now);
				}
			}
			case LARGE_GROUND -> {
				if (now - finch.lastEat() >= EAT_TICKS && takeBerries(finch, level) != null) {
					finch.setLastEat(now);
				}
			}
			case CACTUS -> {
				if (now - finch.lastEat() >= EAT_TICKS && eatFlower(finch, level)) {
					finch.setLastEat(now);
				}
			}
			case WARBLER -> {
				if (now - finch.lastPeck() >= PECK_TICKS && peck(finch, level, FinchBeaks::insect) != null) {
					finch.setLastPeck(now);
				}
			}
			case TREE -> {
				if (now - finch.lastDrop() >= COCOA_TICKS && Beak.TREE.fits(level.getBiome(finch.blockPosition()))) {
					finch.playSound(SoundEvents.CHICKEN_EGG, 1.0F, (finch.getRandom().nextFloat() - finch.getRandom().nextFloat()) * 0.2F + 1.0F);
					finch.spawnAtLocation(level, Items.COCOA_BEANS);
					finch.setLastDrop(now);
				}
			}
			case VAMPIRE -> {
				if (now - finch.lastPeck() >= PECK_TICKS && peck(finch, level, FinchBeaks::prey) != null) {
					finch.heal(1.0F);
					finch.setLastPeck(now);
				}
			}
		}
	}

	private static boolean pecksGrass(Finch finch, ServerLevel level) {
		return level.getBlockState(finch.blockPosition().below()).is(Blocks.GRASS_BLOCK);
	}

	/**
	 * Takes the berries of a sweet berry bush of age 2 or 3 at or next to the finch. The bush goes back to age 1. With
	 * mob griefing off, the bush stays.
	 *
	 * @return the bush, or null
	 */
	public static @Nullable BlockPos takeBerries(Finch finch, ServerLevel level) {
		if (!level.getGameRules().get(GameRules.MOB_GRIEFING)) {
			return null;
		}
		for (BlockPos pos : BlockPos.betweenClosed(finch.blockPosition().offset(-1, -1, -1), finch.blockPosition().offset(1, 1, 1))) {
			BlockState state = level.getBlockState(pos);
			if (state.is(Blocks.SWEET_BERRY_BUSH) && state.getValue(SweetBerryBushBlock.AGE) >= 2) {
				level.setBlock(pos, state.setValue(SweetBerryBushBlock.AGE, 1), 2);
				level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 1.2F);
				return pos.immutable();
			}
		}
		return null;
	}

	/**
	 * Eats a cactus flower next to the finch. With mob griefing on, the flower breaks with a chance of 10%.
	 *
	 * @return true if the finch ate
	 */
	public static boolean eatFlower(Finch finch, ServerLevel level) {
		for (BlockPos pos : BlockPos.betweenClosed(finch.blockPosition().offset(-1, -1, -1), finch.blockPosition().offset(1, 1, 1))) {
			if (level.getBlockState(pos).is(Blocks.CACTUS_FLOWER)) {
				if (level.getGameRules().get(GameRules.MOB_GRIEFING) && finch.getRandom().nextFloat() < FLOWER_BREAK) {
					level.destroyBlock(pos, false, finch);
				}
				return true;
			}
		}
		return false;
	}

	private static boolean insect(LivingEntity entity) {
		return entity instanceof Silverfish || entity instanceof Endermite;
	}

	/**
	 * Returns true for a mob that a vampire beak pecks: not a player and not a finch.
	 */
	public static boolean prey(LivingEntity entity) {
		return !(entity instanceof Player) && !(entity instanceof Finch);
	}

	/**
	 * Pecks the nearest mob in 2 blocks that the test allows, for 1 damage. A mob that hurt the finch comes first.
	 *
	 * @return the mob that the finch pecked, or null
	 */
	public static @Nullable LivingEntity peck(Finch finch, ServerLevel level, java.util.function.Predicate<LivingEntity> test) {
		LivingEntity enemy = finch.getLastHurtByMob();
		LivingEntity target = enemy != null && enemy.isAlive() && test.test(enemy) && enemy.distanceTo(finch) <= PECK_RANGE
				? enemy
				: level.getEntitiesOfClass(LivingEntity.class, finch.getBoundingBox().inflate(PECK_RANGE),
						other -> other != finch && other.isAlive() && test.test(other)).stream()
						.min(Comparator.comparingDouble(other -> other.distanceToSqr(finch))).orElse(null);
		if (target == null) {
			return null;
		}
		target.hurtServer(level, level.damageSources().mobAttack(finch), 1.0F);
		return target;
	}

	/**
	 * Lets silverfish and endermites flee from finches with the warbler beak, as creepers flee from cats.
	 */
	public static void addInsectGoals(Entity entity, ServerLevel level) {
		if (entity instanceof Silverfish || entity instanceof Endermite) {
			var mob = (net.minecraft.world.entity.PathfinderMob) entity;
			((MobAccessor) mob).originofspawns$goalSelector().addGoal(1, new AvoidEntityGoal<>(mob, Finch.class,
					finch -> finch instanceof Finch each && each.beak() == Beak.WARBLER, 6.0F, 1.0, 1.2, other -> true));
		}
	}
}
