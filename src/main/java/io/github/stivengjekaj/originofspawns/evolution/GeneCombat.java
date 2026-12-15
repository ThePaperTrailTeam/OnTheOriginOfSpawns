package io.github.stivengjekaj.originofspawns.evolution;

import java.util.List;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.definition.GeneEffect.When;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.util.RandomSource;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;

/**
 * The effects of genes and families that act in combat: on damage, on a hit, on a hurt, and on a death.
 */
public final class GeneCombat {
	/**
	 * A monster spawner in this many blocks counts for the state {@code near_spawner}.
	 */
	private static final double SPAWNER_RADIUS = 16.0;
	private static final long AMBUSH_TICKS = 200L;
	private static final int DARK_LIGHT = 6;
	private static final int BRIGHT_LIGHT = 12;
	private static final double ALONE_RADIUS = 8.0;
	private static final double HEAL_ON_DEATH_REACH = 32.0;
	private static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> MUD =
			net.minecraft.tags.TagKey.create(Registries.BLOCK, OriginOfSpawns.id("mud"));
	private static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> ROT_GROUND =
			net.minecraft.tags.TagKey.create(Registries.BLOCK, OriginOfSpawns.id("rot_ground"));
	private static final double KNOCKBACK = 0.4;
	private static final int DEEP_BLOCKS = 10;
	private static final double HEIGHT_DIFFERENCE = 2.0;
	/**
	 * The damage multiplier of a critical hit in vanilla.
	 */
	private static final float CRITICAL_MULTIPLIER = 1.5F;

	private GeneCombat() {
	}

	/**
	 * Returns true if the state is true for the entity now.
	 */
	private static boolean onSand(LivingEntity entity) {
		return entity.level().getBlockState(entity.getBlockPosBelowThatAffectsMyMovement()).is(BlockTags.SAND);
	}

	/**
	 * The distance past which the target is far. A vanilla witch drinks Swiftness past this distance.
	 */
	private static final double TARGET_FAR_BLOCKS = 11.0;
	/**
	 * The fall past which a mob falls.
	 */
	private static final double FALLING_BLOCKS = 2.0;
	/**
	 * The states {@code near_home} and {@code far_from_home} count from the place where the mob spawned.
	 */
	private static final double NEAR_HOME_BLOCKS = 16.0;
	/**
	 * The state {@code chasing_player} is true for a player target farther than this.
	 */
	private static final double CHASE_BLOCKS = 4.0;
	private static final double FAR_HOME_BLOCKS = 32.0;

	/**
	 * The blocks of the state {@code on_road}.
	 */
	public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> HORSE_ROADS = net.minecraft.tags.TagKey.create(
			net.minecraft.core.registries.Registries.BLOCK, OriginOfSpawns.id("horse_roads"));

	/**
	 * The blocks of the states {@code on_camel_sand} and {@code off_camel_sand}.
	 */
	public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> CAMEL_SAND = net.minecraft.tags.TagKey.create(
			net.minecraft.core.registries.Registries.BLOCK, OriginOfSpawns.id("camel_sand"));

	/**
	 * Returns true if the mob runs a panic goal or a goal that avoids a mob or a player, panics in its brain, or is a
	 * scared armadillo.
	 */
	public static boolean fleeing(LivingEntity entity) {
		if (!(entity instanceof Mob mob)) {
			return false;
		}
		if (entity instanceof net.minecraft.world.entity.animal.armadillo.Armadillo armadillo && armadillo.isScared()
				|| mob.getBrain().hasMemoryValue(net.minecraft.world.entity.ai.memory.MemoryModuleType.IS_PANICKING)
				|| mob.getBrain().isActive(net.minecraft.world.entity.schedule.Activity.PANIC)) {
			return true;
		}
		for (var goal : ((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) mob).originofspawns$goalSelector().getAvailableGoals()) {
			if (goal.isRunning() && (goal.getGoal() instanceof net.minecraft.world.entity.ai.goal.PanicGoal
					|| goal.getGoal().getClass().getSimpleName().equals("SquidFleeGoal")
					|| goal.getGoal() instanceof net.minecraft.world.entity.ai.goal.AvoidEntityGoal<?>)) {
				return true;
			}
		}
		return false;
	}

	private static boolean fitsColor(LivingEntity entity) {
		if (!(entity instanceof net.minecraft.world.entity.animal.rabbit.Rabbit rabbit)) {
			return false;
		}
		var biome = entity.level().getBiome(entity.blockPosition());
		return switch (rabbit.getVariant()) {
			case WHITE, WHITE_SPLOTCHED -> biome.is(net.minecraft.tags.BiomeTags.SPAWNS_WHITE_RABBITS);
			case GOLD -> biome.is(net.minecraft.tags.BiomeTags.SPAWNS_GOLD_RABBITS);
			default -> !biome.is(net.minecraft.tags.BiomeTags.SPAWNS_WHITE_RABBITS)
					&& !biome.is(net.minecraft.tags.BiomeTags.SPAWNS_GOLD_RABBITS);
		};
	}

	private static boolean inPlant(LivingEntity entity) {
		var state = entity.level().getBlockState(entity.blockPosition());
		return state.is(net.minecraft.tags.BlockTags.FLOWERS) || state.is(net.minecraft.world.level.block.Blocks.SHORT_GRASS)
				|| state.is(net.minecraft.world.level.block.Blocks.TALL_GRASS) || state.is(net.minecraft.world.level.block.Blocks.FERN)
				|| state.is(net.minecraft.world.level.block.Blocks.LARGE_FERN) || state.is(net.minecraft.world.level.block.Blocks.BUSH);
	}

	private static boolean onLava(LivingEntity entity) {
		return entity.level().getFluidState(entity.blockPosition()).is(net.minecraft.tags.FluidTags.LAVA)
				|| entity.level().getFluidState(entity.blockPosition().below()).is(net.minecraft.tags.FluidTags.LAVA);
	}

	private static boolean flatGround(LivingEntity entity) {
		if (!entity.onGround()) {
			return false;
		}
		net.minecraft.core.BlockPos below = entity.getBlockPosBelowThatAffectsMyMovement();
		for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
			net.minecraft.core.BlockPos side = below.relative(direction);
			if (!entity.level().getBlockState(side).isFaceSturdy(entity.level(), side, net.minecraft.core.Direction.UP)) {
				return false;
			}
		}
		return true;
	}

	private static boolean onCamelSand(LivingEntity entity) {
		return entity.level().getBlockState(entity.getBlockPosBelowThatAffectsMyMovement()).is(CAMEL_SAND);
	}

	public static boolean test(LivingEntity entity, When when) {
		return test(entity, when, ALONE_RADIUS);
	}

	/**
	 * Returns true if the state is true for the entity now, for one victim. Only the state {@code unseen} needs the
	 * victim: it asks if this victim saw the mob, and not the target of the mob. A blast hits many victims at one
	 * time, so each victim gets its own answer. The other states do not change with the victim.
	 */
	public static boolean test(LivingEntity entity, When when, LivingEntity victim) {
		return when == When.UNSEEN ? Evolution.unseen(entity, victim) : test(entity, when);
	}

	/**
	 * Returns true if the state is true for the entity now. The states {@code alone} and {@code grouped} use the
	 * radius.
	 */
	public static boolean test(LivingEntity entity, When when, double groupRadius) {
		return switch (when) {
			case ALWAYS -> true;
			case ALONE -> sameSpeciesNear(entity, groupRadius) == 0;
			case AMBUSH -> {
				long combat = entity.getAttachedOrElse(ModAttachments.TRACE, DeathTrace.NONE).combatTime();
				yield combat < 0L || entity.level().getGameTime() - combat >= AMBUSH_TICKS;
			}
			case DARK -> entity.level().getMaxLocalRawBrightness(entity.blockPosition()) <= DARK_LIGHT;
			case BRIGHT -> entity.level().getMaxLocalRawBrightness(entity.blockPosition()) >= BRIGHT_LIGHT;
			case HUNTING_WOUNDED -> entity instanceof Mob mob && mob.getTarget() instanceof Player player
					&& player.getHealth() < player.getMaxHealth() / 2.0F;
			case IN_WATER -> entity.isInWater();
			case ON_SAND -> onSand(entity);
			case OFF_SAND -> !onSand(entity);
			case GROUPED -> sameSpeciesNear(entity, groupRadius) > 0;
			case ON_LAND -> !entity.isInWater();
			case DEEP -> entity.getY() <= entity.level().getSeaLevel() - DEEP_BLOCKS;
			case ABOVE_SEA_LEVEL -> entity.getY() >= entity.level().getSeaLevel();
			case STORM -> entity.level().isThundering();
			case TARGET_BELOW -> entity instanceof Mob mob && mob.getTarget() != null
					&& mob.getTarget().getY() <= entity.getY() - HEIGHT_DIFFERENCE;
			case TARGET_ABOVE -> entity instanceof Mob mob && mob.getTarget() != null
					&& mob.getTarget().getY() >= entity.getY() + HEIGHT_DIFFERENCE;
			case WOUNDED -> entity.getHealth() < entity.getMaxHealth() / 2.0F;
			case SUNLIT -> entity.level().isBrightOutside() && !entity.isInWaterOrRain()
					&& entity.level().canSeeSky(BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ()));
			case SNOWING -> snowingOn(entity);
			case NOT_SNOWING -> !snowingOn(entity);
			case ON_SNOW -> onSnow(entity);
			case OFF_SNOW -> !onSnow(entity);
			case ON_ICE -> entity.level().getBlockState(entity.getBlockPosBelowThatAffectsMyMovement()).is(BlockTags.ICE);
			case COLD_BIOME -> entity.level().getBiome(entity.blockPosition()).value()
					.coldEnoughToSnow(entity.blockPosition(), entity.level().getSeaLevel());
			case NIGHT -> entity.level().isDarkOutside();
			case TARGET_FROZEN -> entity instanceof Mob mob && mob.getTarget() != null && mob.getTarget().getTicksFrozen() > 0;
			case WET_GROUND -> wetGround(entity);
			case DRY_GROUND -> !wetGround(entity);
			case ON_ROT_GROUND -> entity.level().getBlockState(entity.getBlockPosBelowThatAffectsMyMovement()).is(ROT_GROUND)
					|| entity.level().getBlockState(entity.blockPosition()).is(ROT_GROUND);
			case TARGET_IN_WATER -> entity instanceof Mob mob && mob.getTarget() != null && mob.getTarget().isInWater();
			case IN_LAVA -> entity.level().getFluidState(entity.blockPosition()).is(net.minecraft.tags.FluidTags.LAVA);
			case OUT_OF_LAVA -> !entity.level().getFluidState(entity.blockPosition()).is(net.minecraft.tags.FluidTags.LAVA);
			case IN_FIRE -> entity.level().getBlockState(entity.blockPosition()).is(BlockTags.FIRE)
					|| entity.level().getFluidState(entity.blockPosition()).is(net.minecraft.tags.FluidTags.LAVA);
			case ON_SOUL_GROUND -> onSoulGround(entity);
			case DAY -> !entity.level().isDarkOutside();
			case HEALTHY -> entity.getHealth() >= entity.getMaxHealth() / 2.0F;
			case HUNTING_HEALTHY -> entity instanceof Mob mob && mob.getTarget() instanceof Player player
					&& player.getHealth() >= player.getMaxHealth() / 2.0F;
			case TARGET_WEAKENED -> entity instanceof Mob mob && mob.getTarget() != null
					&& mob.getTarget().hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS);
			case OFF_SOUL_GROUND -> !onSoulGround(entity);
			case CHARGED -> entity instanceof Creeper creeper && creeper.isPowered();
			case NEAR_SPAWNER -> nearSpawner(entity);
			case FAR_FROM_SPAWNER -> !nearSpawner(entity);
			case UNSEEN -> entity instanceof Mob mob && mob.getTarget() != null && Evolution.unseen(mob, mob.getTarget());
			case ON_FIRE -> entity.isOnFire();
			case TARGET_FAR -> entity instanceof Mob mob && mob.getTarget() != null
					&& mob.distanceToSqr(mob.getTarget()) > TARGET_FAR_BLOCKS * TARGET_FAR_BLOCKS;
			case FALLING -> !entity.onGround() && !entity.isInWater() && entity.fallDistance > FALLING_BLOCKS;
			case SEES_PLAYER -> entity instanceof Mob mob && mob.getTarget() != null && NeutralMobs.isFoe(mob, mob.getTarget())
					&& mob.hasLineOfSight(mob.getTarget());
			// The same test as the vanilla rain that puts out a fire: at the feet or at the top of the mob.
			case IN_RAIN -> entity.level().isRainingAt(entity.blockPosition()) || entity.level().isRainingAt(
					BlockPos.containing(entity.getX(), entity.getBoundingBox().maxY, entity.getZ()));
			case TARGET_UNREACHABLE -> entity instanceof Mob mob && mob.getTarget() != null && unreachable(mob, mob.getTarget());
			case WET -> entity.isInWaterOrRain();
			case CARRYING_BLOCK -> entity instanceof net.minecraft.world.entity.monster.Enderman enderman
					&& enderman.getCarriedBlock() != null;
			case IN_AIR -> !entity.onGround() && !entity.isInLiquid();
			case NOT_SHOOTING -> entity.level().getGameTime() - entity.getAttachedOrElse(ModAttachments.SHOT_TIME, Long.MIN_VALUE / 2)
					> SHOT_TICKS;
			case TARGET_PLAYER -> entity instanceof Mob mob && mob.getTarget() != null && NeutralMobs.isFoe(mob, mob.getTarget());
			case TARGET_NO_SHIELD -> entity instanceof Mob mob && mob.getTarget() instanceof Player player && !player.isBlocking();
			case CHASING_PLAYER -> entity instanceof Mob mob && mob.getTarget() != null && NeutralMobs.isFoe(mob, mob.getTarget())
					&& mob.distanceTo(mob.getTarget()) > CHASE_BLOCKS;
			case TARGET_HOLDS_WARPED_FUNGUS -> entity instanceof Mob mob && mob.getTarget() instanceof Player player
					&& player.isHolding(net.minecraft.world.item.Items.WARPED_FUNGUS);
			case NEAR_HOME -> entity.hasAttached(ModAttachments.HOME)
					&& entity.blockPosition().distSqr(entity.getAttached(ModAttachments.HOME)) <= NEAR_HOME_BLOCKS * NEAR_HOME_BLOCKS;
			case FAR_FROM_HOME -> entity.hasAttached(ModAttachments.HOME)
					&& entity.blockPosition().distSqr(entity.getAttached(ModAttachments.HOME)) > FAR_HOME_BLOCKS * FAR_HOME_BLOCKS;
			case TARGET_GOLD_ARMOR -> entity instanceof Mob mob && mob.getTarget() instanceof Player player
					&& net.minecraft.world.entity.monster.piglin.PiglinAi.isWearingSafeArmor(player);
			case MOUNT_RUNNING -> entity.getVehicle() instanceof LivingEntity mount && running(mount);
			case SHELL_OPEN -> entity instanceof net.minecraft.world.entity.monster.Shulker shulker
					&& !((io.github.stivengjekaj.originofspawns.mixin.ShulkerAccessor) shulker).originofspawns$isClosed();
			case SHELL_CLOSED -> entity instanceof net.minecraft.world.entity.monster.Shulker shulker
					&& ((io.github.stivengjekaj.originofspawns.mixin.ShulkerAccessor) shulker).originofspawns$isClosed();
			case RIDDEN -> entity.getFirstPassenger() instanceof Mob;
			case RAIDER_GROUP -> raidersNear(entity) >= 2;
			case NO_RAIDER -> raidersNear(entity) == 0;
			case BABY_NEAR -> babiesNear(entity, groupRadius) > 0;
			case NEAR_VILLAGER -> villagersNear(entity) > 0;
			case NO_VILLAGER_NEAR -> villagersNear(entity) == 0;
			case SPRINTING -> entity.isSprinting();
			case UNDERGROUND -> !entity.level().canSeeSky(entity.blockPosition()) || entity.getY() < UNDERGROUND_Y;
			case PACK_NEAR -> packNear(entity);
			case NO_PACK -> !packNear(entity);
			case HOT_BIOME -> BiomeCategory.of(entity.level().getBiome(entity.blockPosition())) == BiomeCategory.HOT
					|| BiomeCategory.of(entity.level().getBiome(entity.blockPosition())) == BiomeCategory.NETHER;
			case NOT_COLD_BIOME -> !entity.level().getBiome(entity.blockPosition()).value()
					.coldEnoughToSnow(entity.blockPosition(), entity.level().getSeaLevel());
			case IN_RAID -> inRaid(entity);
			case NOT_IN_RAID -> !inRaid(entity);
			case ON_LEAD -> onLead(entity);
			case RIDDEN_BY_PLAYER -> entity.getControllingPassenger() instanceof Player
					|| entity.getFirstPassenger() instanceof Player;
			case ON_ROAD -> entity.level().getBlockState(net.minecraft.core.BlockPos.containing(entity.getX(), entity.getY() - 0.2,
					entity.getZ())).is(HORSE_ROADS);
			case HAS_CHEST -> entity instanceof net.minecraft.world.entity.animal.equine.AbstractChestedHorse chested
					&& chested.hasChest();
			case ON_CAMEL_SAND -> onCamelSand(entity);
			case OFF_CAMEL_SAND -> !onCamelSand(entity);
			case FLAT_GROUND -> flatGround(entity);
			case FLEEING -> fleeing(entity);
			case NOT_FLEEING -> !fleeing(entity);
			case FITS_COLOR -> fitsColor(entity);
			case NOT_FITS_COLOR -> !fitsColor(entity);
			case IN_PLANT -> inPlant(entity);
			case NOT_DESERT -> !test(entity, When.DESERT, groupRadius);
			case IN_BERRY_BUSH -> entity.level().getBlockState(entity.blockPosition())
					.is(net.minecraft.world.level.block.Blocks.SWEET_BERRY_BUSH);
			case SLEEPING -> entity.isSleeping();
			case BABY -> entity.isBaby();
			case BABY_ON_LAND -> entity.isBaby() && !entity.isInWater();
			case PLAYING_DEAD -> entity instanceof net.minecraft.world.entity.animal.axolotl.Axolotl axolotl
					&& axolotl.isPlayingDead();
			case WOKE_FROM_PLAY_DEAD -> entity instanceof net.minecraft.world.entity.animal.axolotl.Axolotl axolotl
					&& !axolotl.isPlayingDead() && entity.level().getGameTime()
							- entity.getAttachedOrElse(ModAttachments.PLAYED_DEAD_AT, -1000L) <= 200L;
			case ROLLED_UP -> entity instanceof net.minecraft.world.entity.animal.armadillo.Armadillo armadillo && armadillo.isScared();
			case JUST_UNROLLED -> entity.level().getGameTime() - entity.getAttachedOrElse(ModAttachments.UNROLL_AT, -1000L) <= 60L;
			case STILL_IN_DAY -> !entity.level().isDarkOutside() && entity.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4;
			case ANGRY -> entity instanceof Mob angry && (angry.getTarget() != null
					|| angry.getBrain().hasMemoryValue(net.minecraft.world.entity.ai.memory.MemoryModuleType.ANGRY_AT));
			case COLD_OCEAN -> entity.level().getBiome(entity.blockPosition()).is(net.minecraft.tags.BiomeTags.IS_DEEP_OCEAN)
					|| entity.level().getBiome(entity.blockPosition()).is(net.minecraft.world.level.biome.Biomes.COLD_OCEAN)
					|| entity.level().getBiome(entity.blockPosition()).is(net.minecraft.world.level.biome.Biomes.FROZEN_OCEAN);
			case WARM_OCEAN -> entity.level().getBiome(entity.blockPosition()).is(net.minecraft.world.level.biome.Biomes.WARM_OCEAN)
					|| entity.level().getBiome(entity.blockPosition()).is(net.minecraft.world.level.biome.Biomes.LUKEWARM_OCEAN);
			case ON_LAVA -> onLava(entity);
			case OFF_LAVA -> !onLava(entity);
			case RIDDEN_ON_LAVA -> onLava(entity) && entity.getControllingPassenger() instanceof Player;
			case STILL -> entity.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4;
			case IN_VILLAGE -> entity.level() instanceof ServerLevel level && level.isVillage(entity.blockPosition());
			case NEAR_RAID -> nearRaid(entity);
			case NO_RAID_NEAR -> !nearRaid(entity);
			case WARM_DAY -> test(entity, When.DAY, groupRadius)
					&& entity.level().getBiome(entity.blockPosition()).value().getBaseTemperature() >= 0.8F;
			case IN_RIVER -> entity.level().getBiome(entity.blockPosition()).is(net.minecraft.tags.BiomeTags.IS_RIVER);
			case IN_OCEAN -> entity.level().getBiome(entity.blockPosition()).is(net.minecraft.tags.BiomeTags.IS_OCEAN);
			case STILL_WATER -> entity.isInWater() && entity.level().getFluidState(entity.blockPosition())
					.getFlow(entity.level(), entity.blockPosition()).lengthSqr() < 1.0E-6;
			case RIVER_SCHOOL -> test(entity, When.IN_RIVER, groupRadius) && test(entity, When.SCHOOL, groupRadius);
			case ON_SEA_FLOOR -> entity.isInWater() && entity.level().getBlockState(entity.blockPosition().below())
					.isFaceSturdy(entity.level(), entity.blockPosition().below(), net.minecraft.core.Direction.UP)
					&& entity.getY() - entity.getBlockY() < 0.5;
			case CORAL_NOOK -> nearCoral(entity, 2);
			case AGAINST_FLOW -> entity.isInWater() && entity.level().getFluidState(entity.blockPosition())
					.getFlow(entity.level(), entity.blockPosition()).dot(entity.getDeltaMovement()) < -1.0E-4;
			case DARK_WATER -> entity.isInWater() && entity.level().getMaxLocalRawBrightness(entity.blockPosition()) <= 7;
			case BRIGHT_WATER -> entity.isInWater() && entity.level().getMaxLocalRawBrightness(entity.blockPosition()) > 7;
			case DANCING -> entity instanceof net.minecraft.world.entity.animal.parrot.Parrot && GeneWild.nearPlayingJukebox(entity, 4);
			case FLYING -> entity instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon dragon
					? !dragon.getPhaseManager().getCurrentPhase().isSitting()
					: (entity instanceof net.minecraft.world.entity.animal.parrot.Parrot
							|| entity instanceof net.minecraft.world.entity.animal.allay.Allay) && !entity.onGround();
			case IN_JUNGLE -> entity.level().getBiome(entity.blockPosition()).is(net.minecraft.tags.BiomeTags.IS_JUNGLE);
			case NOT_IN_JUNGLE -> !entity.level().getBiome(entity.blockPosition()).is(net.minecraft.tags.BiomeTags.IS_JUNGLE);
			case HOLDING_ITEM -> !entity.getMainHandItem().isEmpty();
			case MUSIC_NEAR -> GeneWild.nearPlayingJukebox(entity, 16);
			case NO_MUSIC -> !GeneWild.nearPlayingJukebox(entity, 16);
			case WITHER_ARMOR -> entity instanceof net.minecraft.world.entity.boss.wither.WitherBoss wither && wither.isPowered();
			case RESTING -> entity instanceof net.minecraft.world.entity.ambient.Bat bat && bat.isResting();
			case NEAR_CORAL -> nearCoral(entity, 8);
			case AWAY_FROM_CORAL -> !nearCoral(entity, 8);
			case OVER_SAND -> overSand(entity);
			case MIXED_SCHOOL -> entity.level().getEntitiesOfClass(LivingEntity.class,
					entity.getBoundingBox().inflate(groupRadius), other -> other != entity && other.isAlive()
							&& other.getType().builtInRegistryHolder().is(FISH) && other.distanceTo(entity) <= groupRadius)
					.size() >= 3;
			case SCHOOL -> sameSpeciesNear(entity, groupRadius) >= 3;
			case IN_SEA_PLANT -> inSeaPlant(entity);
			case NOT_IN_SEA_PLANT -> !inSeaPlant(entity);
			case NEAR_SURFACE -> entity.isInWater() && !entity.level().getFluidState(entity.blockPosition().above(4))
					.is(net.minecraft.tags.FluidTags.WATER);
			case UNDER_ROOF -> entity.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
					entity.getBlockX(), entity.getBlockZ()) > entity.getBlockY() + 1;
			case SCRUBLAND -> entity.level().getBiome(entity.blockPosition()).is(net.minecraft.tags.BiomeTags.IS_SAVANNA)
					|| entity.level().getBiome(entity.blockPosition()).is(net.minecraft.tags.BiomeTags.IS_BADLANDS);
			case MOSSY_BIOME -> entity.level().getBiome(entity.blockPosition()).is(net.minecraft.world.level.biome.Biomes.LUSH_CAVES)
					|| entity.level().getBiome(entity.blockPosition()).is(net.minecraft.tags.BiomeTags.IS_JUNGLE)
					|| entity.level().getBiome(entity.blockPosition()).is(net.minecraft.tags.BiomeTags.IS_FOREST);
			case ON_LILY_PAD -> entity.level().getBlockState(entity.blockPosition()).is(net.minecraft.world.level.block.Blocks.LILY_PAD)
					|| entity.level().getBlockState(entity.blockPosition().below()).is(net.minecraft.world.level.block.Blocks.LILY_PAD);
			case LUSH_CAVE -> entity.level().getBiome(entity.blockPosition())
					.is(net.minecraft.world.level.biome.Biomes.LUSH_CAVES);
			case GOING_HOME -> entity instanceof net.minecraft.world.entity.animal.turtle.Turtle turtle
					&& ((io.github.stivengjekaj.originofspawns.mixin.TurtleAccessor) turtle).originofspawns$goingHome();
			case DESERT -> entity.level().getBiome(entity.blockPosition()).is(net.minecraft.world.level.biome.Biomes.DESERT)
					|| entity.level().getBiome(entity.blockPosition()).is(net.minecraft.tags.BiomeTags.IS_BADLANDS);
			case FOREST -> entity.level().getBiome(entity.blockPosition()).is(net.minecraft.tags.BiomeTags.IS_FOREST)
					|| entity.level().getBiome(entity.blockPosition()).is(net.minecraft.tags.BiomeTags.IS_TAIGA);
		};
	}

	/**
	 * Returns true if the mob is on a lead, or if it follows a player that holds its food.
	 */
	public static boolean onLead(LivingEntity entity) {
		if (entity instanceof Mob mob && mob.isLeashed()) {
			return true;
		}
		return entity instanceof Mob mob && ((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) mob).originofspawns$goalSelector()
				.getAvailableGoals().stream().anyMatch(goal -> goal.isRunning()
						&& goal.getGoal() instanceof net.minecraft.world.entity.ai.goal.TemptGoal);
	}

	/**
	 * Returns true if the entity moved faster than half of its movement speed in the last tick. The test uses the
	 * change of the position, so it also works for a mount that a player rides.
	 */
	public static boolean running(LivingEntity entity) {
		double moved = Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo);
		return moved > entity.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) * 0.5;
	}

	/**
	 * Returns true if the mob finds no path that reaches the target.
	 */
	private static boolean unreachable(Mob mob, LivingEntity target) {
		net.minecraft.world.level.pathfinder.Path path = mob.getNavigation().createPath(target, 0);
		return path == null || !path.canReach();
	}

	/**
	 * Returns true if the player stares at the face of the mob now: the vanilla stare test of the enderman, in the
	 * stare range of the mob. A carved pumpkin on the head of the player stops the stare, unless a gene of the mob
	 * sees through it.
	 */
	public static boolean staredBy(Mob mob, Player player) {
		return staredBy(mob, player, stareRange(mob));
	}

	/**
	 * Returns true if the player stares at the face of the mob in the range, in blocks.
	 */
	public static boolean staredBy(Mob mob, Player player, double range) {
		return mob.distanceTo(player) <= range
				&& (LivingEntity.PLAYER_NOT_WEARING_DISGUISE_ITEM.test(player) || has(mob, GeneEffect.StareThroughPumpkin.class))
				&& mob.isLookingAtMe(player, 0.025, true, false, mob.getEyeY());
	}

	/**
	 * Returns the distance in which the mob sees a stare: its follow range, with the stare range multipliers of its
	 * genes.
	 */
	public static double stareRange(Mob mob) {
		return mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE)
				* stareRangeMultiplier(mob);
	}

	/**
	 * Returns the product of the stare range multipliers of the mob.
	 */
	public static float stareRangeMultiplier(Mob mob) {
		float multiplier = 1.0F;
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.StareRange range) {
				multiplier *= range.multiplier();
			}
		}
		return multiplier;
	}

	/**
	 * Returns true if the damage comes from a splash potion of water, which hurts the mobs that water hurts.
	 */
	private static boolean waterSplash(DamageSource source) {
		return source.getDirectEntity() instanceof AbstractThrownPotion potion
				&& potion.getItem().getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS,
						net.minecraft.world.item.alchemy.PotionContents.EMPTY)
				.is(net.minecraft.tags.PotionTags.HURTS_WATER_SENSITIVE_ENTITIES);
	}

	/**
	 * Returns true if the cooldown of the effect is over for the mob. Each effect has its own cooldown.
	 */
	public static boolean ready(LivingEntity mob, GeneEffect effect, float cooldownSeconds) {
		Long last = mob.getAttachedOrElse(ModAttachments.EFFECT_TIMES, java.util.Map.of()).get(effect);
		return last == null || mob.level().getGameTime() - last >= Math.round(cooldownSeconds * 20.0F);
	}

	/**
	 * Starts the cooldown of the effect for the mob now.
	 */
	public static void startCooldown(LivingEntity mob, GeneEffect effect) {
		java.util.Map<GeneEffect, Long> times = new java.util.HashMap<>(
				mob.getAttachedOrElse(ModAttachments.EFFECT_TIMES, java.util.Map.of()));
		times.put(effect, mob.level().getGameTime());
		mob.setAttached(ModAttachments.EFFECT_TIMES, times);
	}

	/**
	 * Heals the mobs of the species of the dead mob that heal when an ally dies near them.
	 */
	private static void healAllies(Mob dead, ServerLevel level) {
		AABB area = dead.getBoundingBox().inflate(HEAL_ON_DEATH_REACH);
		for (Mob ally : level.getEntitiesOfClass(Mob.class, area, other -> other != dead && other.isAlive()
				&& other.getType() == dead.getType())) {
			for (GeneEffect effect : GeneEffects.of(ally).toList()) {
				if (effect instanceof GeneEffect.HealOnAllyDeath heal && ally.distanceTo(dead) <= heal.radius()) {
					ally.heal(heal.amount());
				} else if (effect instanceof GeneEffect.EffectOnAllyDeath mourn && ally.distanceTo(dead) <= mourn.radius()) {
					ally.addEffect(new MobEffectInstance(mourn.effect(), Math.round(mourn.seconds() * 20.0F), mourn.amplifier()));
				}
			}
		}
	}

	/**
	 * Damages the armor of a player more after a projectile hit of a mob with an armor break effect.
	 */
	public static void breakArmor(Mob mob, LivingEntity target, float damage) {
		breakArmor(mob, target, damage, true);
	}

	/**
	 * Damages the armor of a player more after a hit of a mob with an armor break effect for this kind of hit.
	 */
	public static void breakArmor(Mob mob, LivingEntity target, float damage, boolean projectile) {
		if (!(target instanceof Player player)) {
			return;
		}
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.ArmorBreak armorBreak && armorBreak.hits().includes(projectile)
					&& (!armorBreak.frozenOnly() || player.getTicksFrozen() > 0)) {
				// The game damages each armor piece by a quarter of the damage, and by 1 or more.
				int extra = Math.round(Math.max(1.0F, damage / 4.0F) * (armorBreak.multiplier() - 1.0F));
				for (EquipmentSlot slot : EquipmentSlotGroup.ARMOR) {
					ItemStack stack = player.getItemBySlot(slot);
					if (!stack.isEmpty() && stack.isDamageableItem() && extra > 0) {
						stack.hurtAndBreak(extra, player, slot);
					}
				}
			}
		}
	}

	/**
	 * Freezes the entity as powder snow does, so that the freeze stays full for the seconds. An entity that cannot
	 * freeze, for example a player in leather armor, does not freeze.
	 */
	public static void freeze(LivingEntity entity, float seconds) {
		if (!entity.canFreeze()) {
			return;
		}
		// The game takes 2 ticks of freeze away each tick out of powder snow.
		int ticks = entity.getTicksRequiredToFreeze() + Math.round(seconds * 40.0F);
		entity.setTicksFrozen(Math.max(entity.getTicksFrozen(), ticks));
	}

	/**
	 * Returns true if it snows on the entity: a storm, open sky above it, and a biome where the storm is snow.
	 */
	public static boolean snowingOn(Entity entity) {
		BlockPos head = BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ());
		return entity.level().isRaining() && entity.level().canSeeSky(head) && snowsAt(entity.level(), head);
	}

	/**
	 * Returns true if a storm at the position is snow, from its biome and its height.
	 */
	public static boolean snowsAt(net.minecraft.world.level.Level level, BlockPos pos) {
		return level.getBiome(pos).value().getPrecipitationAt(pos, level.getSeaLevel()) == Biome.Precipitation.SNOW;
	}

	/**
	 * Makes the player drop the item in the hand of the gene, if the cooldown of the player is over and the item has no
	 * Curse of Binding. Returns true if the item dropped.
	 */
	public static boolean disarm(Player player, GeneEffect.Disarm disarm) {
		var hand = disarm.offHand() ? net.minecraft.world.InteractionHand.OFF_HAND : net.minecraft.world.InteractionHand.MAIN_HAND;
		var stack = player.getItemInHand(hand);
		long now = player.level().getGameTime();
		long last = player.getAttachedOrElse(ModAttachments.DISARM_TIME, Long.MIN_VALUE);
		if (stack.isEmpty() || (last != Long.MIN_VALUE && now - last < Math.round(disarm.cooldownSeconds() * 20.0F))
				|| net.minecraft.world.item.enchantment.EnchantmentHelper.has(stack,
						net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
			return false;
		}
		player.setAttached(ModAttachments.DISARM_TIME, now);
		player.drop(stack.copy(), true, net.minecraft.util.Prediction.SERVER_ONLY);
		player.setItemInHand(hand, net.minecraft.world.item.ItemStack.EMPTY);
		return true;
	}

	/**
	 * Returns true if the entity stands on soul sand or soul soil.
	 */
	public static boolean onSoulGround(Entity entity) {
		return entity.level().getBlockState(entity.getBlockPosBelowThatAffectsMyMovement()).is(BlockTags.SOUL_SPEED_BLOCKS)
				|| entity.level().getBlockState(entity.blockPosition()).is(BlockTags.SOUL_SPEED_BLOCKS);
	}

	/**
	 * Returns true if an explosion heals the entity in place of the damage. The heal is the largest part of the
	 * genes.
	 */
	public static boolean blastHeals(LivingEntity entity, DamageSource source, float amount) {
		if (!source.is(DamageTypeTags.IS_EXPLOSION) || !(entity.level() instanceof ServerLevel level)) {
			return false;
		}
		var fraction = GeneEffects.of(entity).filter(GeneEffect.BlastHeal.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.BlastHeal) effect).fraction()).max();
		if (fraction.isEmpty()) {
			return false;
		}
		entity.heal((float) (amount * fraction.getAsDouble()));
		level.sendParticles(ParticleTypes.HEART, entity.getX(), entity.getY(1.0), entity.getZ(), 3, 0.3, 0.2, 0.3, 0.0);
		return true;
	}

	/**
	 * Returns true if the entity parries this hit: a melee hit, with the cooldown of its parry over. A parry records
	 * its time and plays the sound of a shield block.
	 */
	/**
	 * Returns true if the sun shade of the entity stops this fire damage. While the sun burns the entity, the fire
	 * hurts it only one time in each interval.
	 */
	public static boolean sunShaded(LivingEntity entity, DamageSource source) {
		long now = entity.level().getGameTime();
		if (!source.is(DamageTypeTags.IS_FIRE) || !Evolution.isSunBurning(entity, now)) {
			return false;
		}
		var interval = GeneEffects.of(entity).filter(GeneEffect.SunShade.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.SunShade) effect).intervalSeconds()).max();
		if (interval.isEmpty()) {
			return false;
		}
		Long last = entity.getAttached(ModAttachments.SUN_SHADE_TIME);
		if (last != null && now - last < Math.round(interval.getAsDouble() * 20.0)) {
			return true;
		}
		entity.setAttached(ModAttachments.SUN_SHADE_TIME, now);
		return false;
	}

	/**
	 * Returns true if a melee hit misses the mob, after the chance of each melee dodge gene.
	 */
	public static boolean dodgesMelee(LivingEntity entity, DamageSource source) {
		if (!(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker
				|| source.is(DamageTypeTags.IS_PROJECTILE)) {
			return false;
		}
		for (GeneEffect effect : GeneEffects.of(entity).toList()) {
			if (effect instanceof GeneEffect.DodgeMelee dodge && entity.getRandom().nextFloat() < dodge.chance()) {
				return true;
			}
		}
		return false;
	}

	public static boolean parries(LivingEntity entity, DamageSource source) {
		if (!(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker
				|| source.is(DamageTypeTags.IS_PROJECTILE)) {
			return false;
		}
		var parry = GeneEffects.of(entity).filter(GeneEffect.Parry.class::isInstance).map(GeneEffect.Parry.class::cast)
				.findFirst();
		if (parry.isEmpty()) {
			return false;
		}
		long now = entity.level().getGameTime();
		long last = entity.getAttachedOrElse(ModAttachments.PARRY_TIME, Long.MIN_VALUE);
		if (last != Long.MIN_VALUE && now - last < Math.round(parry.get().cooldownSeconds() * 20.0F)) {
			return false;
		}
		entity.setAttached(ModAttachments.PARRY_TIME, now);
		entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(),
				net.minecraft.sounds.SoundEvents.SHIELD_BLOCK.value(), entity.getSoundSource(), 1.0F, 1.0F);
		return true;
	}

	/**
	 * Returns the damage that a snowball does to the entity: the most of the snowball damage of its genes and the
	 * vanilla damage.
	 */
	public static float snowballDamage(Entity entity, float damage) {
		float result = damage;
		for (GeneEffect effect : GeneEffects.of(entity).toList()) {
			if (effect instanceof GeneEffect.SnowballDamage snowball) {
				result = Math.max(result, snowball.damage());
			}
		}
		for (GeneEffect effect : GeneEffects.of(entity).toList()) {
			if (effect instanceof GeneEffect.SnowballDamageTaken taken) {
				result *= taken.multiplier();
			}
		}
		return result;
	}

	/**
	 * Returns the number of players that the mob hit in melee in the last seconds.
	 */
	public static int recentPlayers(LivingEntity mob, float seconds) {
		java.util.Map<java.util.UUID, Long> hits = mob.getAttached(ModAttachments.PLAYER_HITS);
		if (hits == null) {
			return 0;
		}
		long since = mob.level().getGameTime() - Math.round(seconds * 20.0F);
		return (int) hits.values().stream().filter(time -> time >= since).count();
	}

	/**
	 * Returns true if the entity is in water or stands on mud.
	 */
	public static boolean wetGround(Entity entity) {
		return entity.isInWater()
				|| entity.level().getBlockState(entity.getBlockPosBelowThatAffectsMyMovement()).is(MUD);
	}

	/**
	 * Returns true if the entity stands on snow or ice, or in a snow layer or in powder snow.
	 */
	public static boolean onSnow(Entity entity) {
		var below = entity.level().getBlockState(entity.getBlockPosBelowThatAffectsMyMovement());
		var feet = entity.level().getBlockState(entity.blockPosition());
		return below.is(BlockTags.SNOW) || below.is(BlockTags.ICE) || feet.is(BlockTags.SNOW);
	}

	/**
	 * Returns the number of angry mobs of the species of the entity in the radius. A neutral mob is angry while its
	 * anger lasts. Another mob is angry while it has a target.
	 */
	public static int angrySpeciesNear(LivingEntity entity, double radius) {
		AABB area = entity.getBoundingBox().inflate(radius);
		return entity.level().getEntities(entity.getType(), area, other -> other != entity && other.isAlive()
				&& (other instanceof net.minecraft.world.entity.NeutralMob neutral ? neutral.isAngry()
						: other instanceof Mob mob && mob.getTarget() != null)).size();
	}

	/**
	 * The radius of the raider states, in blocks.
	 */
	private static final double RAIDER_RADIUS = 8.0;

	/**
	 * Returns the number of other living raiders in 8 blocks of the entity.
	 */
	/**
	 * Heals the killer by each of its heal on kill genes whose tag matches the dead mob.
	 *
	 * @return the health that the killer got
	 */
	public static float healOnKill(Mob killer, Mob dead) {
		float before = killer.getHealth();
		for (GeneEffect effect : GeneEffects.of(killer).toList()) {
			if (effect instanceof GeneEffect.HealOnKill heal && heal.mobs().map(tag -> dead.getType().builtInRegistryHolder().is(tag)).orElse(true)) {
				killer.heal(heal.amount());
			}
		}
		return killer.getHealth() - before;
	}

	/**
	 * Under this height, a place is under the surface also with sky above it.
	 */
	public static final int UNDERGROUND_Y = 40;
	public static final double PACK_RADIUS = 12.0;

	/**
	 * Returns true if a tame wolf or another player is in 12 blocks of the entity.
	 */
	public static boolean packNear(LivingEntity entity) {
		AABB area = entity.getBoundingBox().inflate(PACK_RADIUS);
		return !entity.level().getEntities(entity, area, other -> other.isAlive()
				&& (other instanceof Player player && !player.isSpectator()
						|| other instanceof net.minecraft.world.entity.animal.wolf.Wolf wolf && wolf.isTame())).isEmpty();
	}

	/**
	 * The distance in which a villager counts for the {@code near_villager} state.
	 */
	private static final double VILLAGER_RADIUS = 16.0;

	/**
	 * Returns the number of living villagers in 16 blocks of the entity.
	 */
	public static int villagersNear(LivingEntity entity) {
		return entity.level().getEntitiesOfClass(net.minecraft.world.entity.npc.villager.Villager.class,
				entity.getBoundingBox().inflate(VILLAGER_RADIUS), net.minecraft.world.entity.LivingEntity::isAlive).size();
	}

	/**
	 * Returns true if a sun_proof effect stops the sun from setting the mob on fire now. It records the time when the
	 * mob was last in water, for the effects that act after water.
	 */
	public static boolean sunProof(Mob mob) {
		long now = mob.level().getGameTime();
		if (mob.isInWater()) {
			mob.setAttached(ModAttachments.LAST_IN_WATER, now);
		}
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.SunProof proof && test(mob, proof.when())
					&& (proof.afterWaterSeconds() <= 0.0F || now - mob.getAttachedOrElse(ModAttachments.LAST_IN_WATER,
							Long.MIN_VALUE / 2) <= proof.afterWaterSeconds() * 20.0F)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Returns true if the entity is a raider in an active raid.
	 */
	/**
	 * The fish that count for the {@code mixed_school} state.
	 */
	public static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> FISH =
			net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,
					net.minecraft.resources.Identifier.fromNamespaceAndPath("originofspawns", "fish"));

	/**
	 * Returns true if a coral block, a coral, or a coral fan is in the radius of the entity.
	 */
	public static boolean nearCoral(LivingEntity entity, int radius) {
		net.minecraft.core.BlockPos center = entity.blockPosition();
		for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(center.offset(-radius, -radius,
				-radius), center.offset(radius, radius, radius))) {
			var state = entity.level().getBlockState(pos);
			if (state.is(net.minecraft.tags.BlockTags.CORAL_BLOCKS) || state.is(net.minecraft.tags.BlockTags.CORALS)
					|| state.is(net.minecraft.tags.BlockTags.WALL_CORALS)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Returns true if sand, gravel, or mud is under the entity, in 3 blocks.
	 */
	public static boolean overSand(LivingEntity entity) {
		for (int down = 1; down <= 3; down++) {
			var state = entity.level().getBlockState(entity.blockPosition().below(down));
			if (state.is(net.minecraft.tags.BlockTags.SAND) || state.is(net.minecraft.world.level.block.Blocks.GRAVEL)
					|| state.is(net.minecraft.world.level.block.Blocks.MUD)) {
				return true;
			}
			if (!state.getFluidState().isEmpty() || state.isAir()) {
				continue;
			}
			return false;
		}
		return false;
	}

	/**
	 * Returns true if the entity is in kelp or seagrass.
	 */
	public static boolean inSeaPlant(LivingEntity entity) {
		var state = entity.level().getBlockState(entity.blockPosition());
		return state.is(net.minecraft.world.level.block.Blocks.KELP) || state.is(net.minecraft.world.level.block.Blocks.KELP_PLANT)
				|| state.is(net.minecraft.world.level.block.Blocks.SEAGRASS)
				|| state.is(net.minecraft.world.level.block.Blocks.TALL_SEAGRASS);
	}

	/**
	 * Returns true if an active raid is at the position of the entity.
	 */
	public static boolean nearRaid(LivingEntity entity) {
		return entity.level() instanceof ServerLevel level && level.getRaidAt(entity.blockPosition()) != null
				&& level.getRaidAt(entity.blockPosition()).isActive();
	}

	public static boolean inRaid(LivingEntity entity) {
		return entity instanceof net.minecraft.world.entity.raid.Raider raider && raider.hasActiveRaid();
	}

	public static int raidersNear(LivingEntity entity) {
		return entity.level().getEntitiesOfClass(net.minecraft.world.entity.raid.Raider.class,
				entity.getBoundingBox().inflate(RAIDER_RADIUS), other -> other != entity && other.isAlive()).size();
	}

	/**
	 * Returns the number of living babies of the same species in the radius of the entity.
	 */
	public static int babiesNear(LivingEntity entity, double radius) {
		AABB area = entity.getBoundingBox().inflate(radius);
		return entity.level().getEntities(entity.getType(), area, other -> other != entity && other.isAlive()
				&& other instanceof LivingEntity living && living.isBaby()).size();
	}

	public static int sameSpeciesNear(LivingEntity entity, double radius) {
		AABB area = entity.getBoundingBox().inflate(radius);
		return entity.level().getEntities(entity.getType(), area, other -> other != entity && other.isAlive()).size();
	}

	/**
	 * Returns the damage after the effects of the victim and of the attacker.
	 * Then it records the combat time of both.
	 */
	public static float modifyDamage(LivingEntity victim, DamageSource source, float amount) {
		float result = amount;
		if (source.getDirectEntity() instanceof net.minecraft.world.entity.AreaEffectCloud && source.getEntity() instanceof Mob owner) {
			result *= GeneBoss.breathDamage(owner);
		}
		if (source.getDirectEntity() != null) {
			result *= source.getDirectEntity().getAttachedOrElse(ModAttachments.REBOUND_DAMAGE, 1.0F);
		}
		if (source.getDirectEntity() != null && source.getDirectEntity().hasAttached(ModAttachments.SPIT)) {
			// A vanilla llama spit does 1 damage. The spit of a mount does the damage of its effect.
			result *= source.getDirectEntity().getAttached(ModAttachments.SPIT).damage();
		}
		if (LASER.get()) {
			result *= LASER_FRACTION.get();
		}
		if (victim instanceof net.minecraft.server.level.ServerPlayer player) {
			result = GeneWild.shoulderDamage(player, source, result);
		}
		result = GeneBoss.allyShield(victim, result);
		// A display gene makes the mob easy to see, so projectiles hit it harder.
		result *= DisplayGenes.damageMultiplier(victim, source);
		List<GeneEffect> victimEffects = GeneEffects.of(victim).toList();
		for (GeneEffect effect : victimEffects) {
			switch (effect) {
				case GeneEffect.ShareDamage share when !SHARING.get() && victim.level() instanceof ServerLevel level ->
						result -= shareDamage(victim, level, share, result);
				case GeneEffect.DamageTaken taken when source.is(taken.damageTypes()) -> result *= taken.multiplier();
				case GeneEffect.WaterDamageTaken water when (victim.isSensitiveToWater() || has(victim, GeneEffect.WaterDamage.class))
						&& (waterSplash(source)
						|| !water.splashOnly() && source.is(DamageTypes.DROWN)) -> result *= water.multiplier();
				case GeneEffect.Sunburn sunburn when source.is(DamageTypeTags.IS_FIRE)
						&& Evolution.isSunBurning(victim, victim.level().getGameTime()) -> result *= sunburn.multiplier();
				case GeneEffect.DamageTakenWhen taken when test(victim, taken.when(), taken.radius())
						&& taken.damageTypes().map(tag -> source.is(tag)).orElse(true) ->
						result *= taken.multiplier();
				case GeneEffect.FirstHitShield shield when source.getEntity() instanceof LivingEntity hunter
						&& shield.hunters().contains(hunter.getType().builtInRegistryHolder())
						&& GeneWild.firstHit(victim, hunter) -> result *= shield.multiplier();
				case GeneEffect.DamageFromBehind behind when isBehind(victim, source) -> result *= behind.multiplier();
				case GeneEffect.DamageFromFront front when source.getSourcePosition() != null && !isBehind(victim, source)
						&& front.hits().includes(source.getDirectEntity() instanceof Projectile) ->
						result *= front.multiplier();
				case GeneEffect.DamageFromEnchantment enchanted when hasEnchantment(source, enchanted.enchantment()) ->
						result *= enchanted.multiplier();
				case GeneEffect.SmiteResist resist when victim.getType().builtInRegistryHolder().is(net.minecraft.tags.EntityTypeTags.SENSITIVE_TO_SMITE) ->
						result = Math.max(0.0F, result - SMITE_PER_LEVEL * enchantmentLevel(source,
								net.minecraft.world.item.enchantment.Enchantments.SMITE) * (1.0F - resist.multiplier()));
				case GeneEffect.BaneResist resist when victim.getType().builtInRegistryHolder()
						.is(net.minecraft.tags.EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS) -> {
					int level = enchantmentLevel(source, net.minecraft.world.item.enchantment.Enchantments.BANE_OF_ARTHROPODS);
					result = Math.max(0.0F, result - SMITE_PER_LEVEL * level * (1.0F - resist.multiplier()));
					if (level > 0 && resist.noSlowness()) {
						victim.setAttached(ModAttachments.BANE_HIT_TIME, victim.level().getGameTime());
					}
				}
				case GeneEffect.DamageFromItem item when source.getEntity() instanceof LivingEntity attacker
						&& source.getDirectEntity() == attacker && attacker.getMainHandItem().is(item.items()) ->
						result *= item.multiplier();
				case GeneEffect.DamageFrom from when source.getEntity() != null
						&& from.attackers().stream().anyMatch(type -> type.value() == source.getEntity().getType()) ->
						result *= from.multiplier();
				case GeneEffect.DashLeap leap when source.is(DamageTypeTags.IS_FALL) && GeneBehaviors.dashedRecently(victim) ->
						result = 0.0F;
				case GeneEffect.CriticalImmunity immunity when source.getEntity() instanceof Player
						&& victim.getAttachedOrElse(ModAttachments.TRACE, DeathTrace.NONE).criticalTime()
								== victim.level().getGameTime() -> result /= CRITICAL_MULTIPLIER;
				default -> {
				}
			}
		}
		if (source.getEntity() instanceof LivingEntity attacker && attacker != victim) {
			if (source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.ShulkerBullet) {
				// The extra damage of a bullet comes before the multipliers.
				for (GeneEffect effect : GeneEffects.of(attacker).toList()) {
					if (effect instanceof GeneEffect.BulletDamage bullet) {
						result = Math.max(0.0F, result + bullet.extra());
					}
				}
			}
			Float shotBoost = attacker.getAttached(ModAttachments.SHOT_BOOST);
			if (shotBoost != null && source.getDirectEntity() instanceof Projectile
					&& attacker.level().getGameTime() <= attacker.getAttachedOrElse(ModAttachments.SHOT_BOOST_END, 0L)) {
				result *= shotBoost;
			}
			Float dashStrike = attacker.getAttached(ModAttachments.DASH_STRIKE);
			if (dashStrike != null && source.getDirectEntity() == attacker) {
				// Only the first melee hit after a dash counts.
				attacker.removeAttached(ModAttachments.DASH_STRIKE);
				if (attacker.level().getGameTime() <= attacker.getAttachedOrElse(ModAttachments.DASH_STRIKE_END, 0L)) {
					result *= dashStrike;
				}
			}
			for (GeneEffect effect : GeneEffects.of(attacker).toList()) {
				switch (effect) {
					case GeneEffect.LaserDamage laser when LASER.get() && test(attacker, laser.when(), victim) ->
							result *= laser.multiplier();
					case GeneEffect.DamageDealtWhen dealt when (!dealt.playersOnly() || NeutralMobs.isFoe(attacker, victim))
							&& dealt.hits().includes(source.getDirectEntity() instanceof Projectile)
							&& test(attacker, dealt.when(), victim) -> result *= dealt.multiplier();
					case GeneEffect.Lure lure when attacker.getAttachedOrElse(ModAttachments.STATE, BehaviorState.NONE)
							.lureArmed() -> {
						result *= lure.multiplier();
						BehaviorState state = attacker.getAttachedOrElse(ModAttachments.STATE, BehaviorState.NONE);
						attacker.setAttached(ModAttachments.STATE, state.withLure(state.lureNearTime(), false));
					}
					case GeneEffect.LeapStrike strike when source.getDirectEntity() == attacker
							&& attacker.hasAttached(ModAttachments.LEAP_TIME) -> {
						if (attacker.level().getGameTime() - attacker.getAttached(ModAttachments.LEAP_TIME)
								<= Math.round(strike.seconds() * 20.0F)) {
							result *= strike.multiplier();
						}
						// Only the first hit after a leap counts.
						attacker.removeAttached(ModAttachments.LEAP_TIME);
					}
					case GeneEffect.EmergeStrike strike when source.getDirectEntity() == attacker
							&& attacker.hasAttached(ModAttachments.EMERGE_TIME) -> {
						if (attacker.level().getGameTime() - attacker.getAttached(ModAttachments.EMERGE_TIME)
								<= Math.round(strike.seconds() * 20.0F)) {
							result += strike.damage();
						}
						// Only the first hit after it came out counts.
						attacker.removeAttached(ModAttachments.EMERGE_TIME);
					}
					case GeneEffect.TeleportStrike strike when source.getDirectEntity() == attacker
							&& attacker.hasAttached(ModAttachments.TELEPORT_TIME) -> {
						if (attacker.level().getGameTime() - attacker.getAttached(ModAttachments.TELEPORT_TIME)
								<= Math.round(strike.seconds() * 20.0F)) {
							result *= strike.multiplier();
						}
						// Only the first hit after a teleport counts.
						attacker.removeAttached(ModAttachments.TELEPORT_TIME);
					}
					case GeneEffect.FirstStrike first when (first.anyTarget() || NeutralMobs.isFoe(attacker, victim))
							&& test(attacker, first.when()) -> {
						long now = attacker.level().getGameTime();
						java.util.Map<java.util.UUID, Long> strikes = new java.util.HashMap<>(
								attacker.getAttachedOrElse(ModAttachments.STRIKE_TIMES, java.util.Map.of()));
						Long last = strikes.put(victim.getUUID(), now);
						if (last == null || now - last > Math.round(first.resetSeconds() * 20.0F)) {
							result = (result + first.extra()) * first.multiplier();
						}
						attacker.setAttached(ModAttachments.STRIKE_TIMES, strikes);
					}
					case GeneEffect.Dive dive when source.getDirectEntity() == attacker && !ready(attacker, dive, DIVE_SECONDS) ->
							result += dive.damage();
					case GeneEffect.RunStrike run when source.getDirectEntity() == attacker
							&& attacker.getAttachedOrElse(ModAttachments.RUN_BLOCKS, 0.0) >= run.blocks() ->
							result *= run.multiplier();
					case GeneEffect.Rally rally -> result *= 1.0F + Math.min(rally.max(), rally.perAlly()
							* (rally.angryOnly() ? angrySpeciesNear(attacker, rally.radius()) : sameSpeciesNear(attacker, rally.radius())));
					case GeneEffect.SoulHunger hunger when source.getDirectEntity() == attacker ->
							result *= 1.0F + Math.min(hunger.max(), hunger.perPlayer() * recentPlayers(attacker, hunger.seconds()));
					case GeneEffect.PotionDamage potion when source.getDirectEntity() instanceof AbstractThrownPotion
							&& test(attacker, potion.when())
							&& potion.targets().map(tag -> victim.getType().builtInRegistryHolder().is(tag)).orElse(true) ->
							result *= potion.multiplier();
					case GeneEffect.FangDamage fang when source.getDirectEntity() instanceof EvokerFangs
							&& fang.targets().map(tag -> victim.getType().builtInRegistryHolder().is(tag)).orElse(true) ->
							result *= fang.multiplier();
					case GeneEffect.Pounce pounce when attacker instanceof net.minecraft.world.entity.animal.fox.Fox fox
							&& fox.isPouncing() -> result += pounce.extra();
					case GeneEffect.EmberCharge ember when attacker.getAttachedOrElse(ModAttachments.EMBER_HITS, 0) > 0 -> {
						victim.igniteForSeconds(ember.seconds());
						attacker.setAttached(ModAttachments.EMBER_HITS, attacker.getAttachedOrElse(ModAttachments.EMBER_HITS, 1) - 1);
					}
					case GeneEffect.StrikeFromAbove strike when source.getDirectEntity() == attacker && !attacker.onGround()
							&& attacker.getY() - victim.getY() >= strike.minHeight() -> result += strike.extra();
					case GeneEffect.DamageTo damageTo when victim.getType().builtInRegistryHolder().is(damageTo.targets()) -> {
						result = (result + damageTo.extra()) * damageTo.multiplier();
						if (damageTo.fireSeconds() > 0.0F) {
							victim.igniteForSeconds(damageTo.fireSeconds());
						}
					}
					default -> {
					}
				}
			}
			markCombat(attacker);
		}
		if (victim.isOnFire()) {
			result *= burnPain(victim);
		}
		if (victim.getVehicle() instanceof Mob ridden && !(ridden instanceof net.minecraft.world.entity.animal.equine.AbstractHorse)
				&& source.is(net.minecraft.tags.DamageTypeTags.IS_FALL)) {
			for (GeneEffect effect : GeneEffects.of(ridden).toList()) {
				if (effect instanceof GeneEffect.RiderFall fall) {
					result *= fall.multiplier();
				}
			}
		}
		if (victim.getVehicle() instanceof Mob mount && source.getEntity() instanceof Mob) {
			for (GeneEffect effect : GeneEffects.of(mount).toList()) {
				if (effect instanceof GeneEffect.RiderProtection protection
						&& (!protection.meleeOnly() || source.getDirectEntity() == source.getEntity())) {
					result *= protection.multiplier();
				}
			}
		}
		markCombat(victim);
		return result;
	}

	/**
	 * Pushes the living entities in the radius of the mob away from it, or only the attacker. Spectators and players in
	 * creative mode do not move.
	 */
	public static void pushAway(Mob mob, GeneEffect.PushOnHurt push, Entity attacker) {
		for (LivingEntity other : mob.level().getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(push.radius()),
				other -> other != mob && other.isAlive() && other.distanceTo(mob) <= push.radius()
						&& (!push.attackerOnly() || other == attacker)
						&& !(other instanceof Player player && (player.isSpectator() || player.isCreative())))) {
			net.minecraft.world.phys.Vec3 away = other.position().subtract(mob.position()).multiply(1.0, 0.0, 1.0);
			if (away.lengthSqr() < 1.0E-6) {
				away = new net.minecraft.world.phys.Vec3(1.0, 0.0, 0.0);
			}
			other.setDeltaMovement(other.getDeltaMovement().add(away.normalize().scale(push.strength()))
					.add(0.0, push.strength() * 0.4, 0.0));
			other.needsSync = true;
		}
	}

	/**
	 * The ticks after a shot in which the state {@code not_shooting} is false.
	 */
	private static final long SHOT_TICKS = 40L;

	/**
	 * The seconds after a dive in which the melee hits of the mob do more damage.
	 */
	private static final float DIVE_SECONDS = 3.0F;

	/**
	 * The blocks from a mob with a burn pain gene to its target in which the gene acts.
	 */
	private static final double BURN_PAIN_RANGE = 32.0;

	/**
	 * Returns the largest burn pain multiplier of the mobs in range whose target is the burning victim.
	 */
	private static float burnPain(LivingEntity victim) {
		float multiplier = 1.0F;
		for (Mob mob : victim.level().getEntitiesOfClass(Mob.class, victim.getBoundingBox().inflate(BURN_PAIN_RANGE),
				mob -> mob.getTarget() == victim && mob.hasAttached(ModAttachments.GENES))) {
			for (GeneEffect effect : GeneEffects.of(mob).toList()) {
				if (effect instanceof GeneEffect.BurnPain pain) {
					multiplier = Math.max(multiplier, pain.multiplier());
				}
			}
		}
		return multiplier;
	}

	private static void markCombat(LivingEntity entity) {
		if (entity.level() instanceof ServerLevel level && entity.hasAttached(ModAttachments.GENES)) {
			entity.setAttached(ModAttachments.TRACE,
					entity.getAttachedOrElse(ModAttachments.TRACE, DeathTrace.NONE).withCombat(level.getGameTime()));
		}
	}

	/**
	 * Runs the effects of a melee hit that hurt the target, and records a hit on a player for the death facts. The
	 * vanilla melee attack of a mob calls it. A mob with its own melee attack, such as the bee, calls it too.
	 */
	public static void onMeleeHit(Mob mob, Entity target) {
		onHit(mob, target);
		if (target instanceof Player) {
			CombatRecord record = mob.getAttachedOrElse(ModAttachments.COMBAT, CombatRecord.NONE);
			if (!record.damagedPlayer()) {
				mob.setAttached(ModAttachments.COMBAT, record.withDamagedPlayer());
			}
		}
	}

	/**
	 * Runs the effects that act when the mob hits a target.
	 */
	public static void onHit(Mob mob, Entity target) {
		if (target instanceof Player && mob.hasAttached(ModAttachments.GENES)) {
			GeneBehaviors.selfEffectAfter(mob, GeneEffect.Action.PLAYER_HIT);
		}
		if (mob instanceof net.minecraft.world.entity.monster.creaking.Creaking creaking) {
			GeneCreakings.onHit(creaking, target);
		}
		if (mob instanceof net.minecraft.world.entity.monster.Vex vex && vex.getOwner() instanceof Mob owner
				&& target instanceof LivingEntity living) {
			onVexHit(owner, living);
		}
		if (target instanceof Player player && has(mob, GeneEffect.SoulHunger.class)) {
			java.util.Map<java.util.UUID, Long> hits = new java.util.HashMap<>(
					mob.getAttachedOrElse(ModAttachments.PLAYER_HITS, java.util.Map.of()));
			hits.put(player.getUUID(), mob.level().getGameTime());
			mob.setAttached(ModAttachments.PLAYER_HITS, hits);
		}
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			switch (effect) {
				case GeneEffect.IgniteTarget ignite when ignite.hits().includes(false)
						&& mob.getRandom().nextFloat() < ignite.chance() ->
						target.igniteForSeconds(ignite.seconds());
				case GeneEffect.EffectOnHit onHit when onHit.hits().includes(false) && target instanceof LivingEntity living
						&& onHit.reaches(target)
						&& mob.getRandom().nextFloat() < onHit.chance() && test(mob, onHit.when()) ->
						living.addEffect(new MobEffectInstance(onHit.effect(), Math.round(onHit.seconds() * 20.0F),
								onHit.amplifier()), mob);
				case GeneEffect.HealOnHit heal when heal.hits().includes(false) && test(mob, heal.when()) ->
						mob.heal(heal.amount());
				case GeneEffect.Disarm disarm when disarm.hits().includes(false) && target instanceof Player player
						&& mob.getRandom().nextFloat() < disarm.chance() -> disarm(player, disarm);
				case GeneEffect.Cleave cleave when mob.level() instanceof ServerLevel level -> {
					float damage = (float) mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)
							* cleave.part();
					AABB area = target.getBoundingBox().inflate(cleave.radius());
					// The damage of a cleave is not a hit of the mob, so it does not cleave again.
					java.util.List<LivingEntity> others = new java.util.ArrayList<>();
					if (cleave.targets().isPresent()) {
						others.addAll(level.getEntitiesOfClass(LivingEntity.class, area, other -> other != target && other != mob
								&& other.isAlive() && cleave.targets().get().contains(other.getType().builtInRegistryHolder())));
					} else {
						others.addAll(level.getEntitiesOfClass(Player.class, area, other -> other != target));
					}
					for (LivingEntity other : others) {
						other.hurtServer(level, level.damageSources().mobAttack(mob), damage);
					}
				}
				case GeneEffect.FreezeOnHit freeze when freeze.hits().includes(false) && target instanceof LivingEntity living
						&& mob.getRandom().nextFloat() < freeze.chance() -> freeze(living, freeze.seconds());
				case GeneEffect.HopBack back -> hopBack(mob, target);
				case GeneEffect.RiderStrike strike when mob.getFirstPassenger() instanceof Mob rider && rider.isAlive()
						&& target.isAlive() && mob.level() instanceof ServerLevel level -> rider.doHurtTarget(level, target);
				case GeneEffect.RunStrike run -> mob.removeAttached(ModAttachments.RUN_BLOCKS);
				case GeneEffect.ShatterArmor shatter when target instanceof LivingEntity living -> shatter(living, shatter.threshold());
				case GeneEffect.SelfEffectOnHit self -> mob.addEffect(new MobEffectInstance(self.effect(),
						Math.round(self.seconds() * 20.0F), self.amplifier()), mob);
				case GeneEffect.LavaExitFire fire when !mob.isInLava() && mob.hasAttached(ModAttachments.LAVA_TIME)
						&& mob.level().getGameTime() - mob.getAttached(ModAttachments.LAVA_TIME)
								<= Math.round(fire.seconds() * 20.0F) -> target.igniteForSeconds(fire.fireSeconds());
				case GeneEffect.Knockback knockback when knockback.hits().includes(false) ->
						pushBack(mob, target, knockback.multiplier());
				case GeneEffect.WebOnHit web when web.hits().includes(false) && mob.level() instanceof ServerLevel level
						&& mob.getRandom().nextFloat() < web.chance() -> putWeb(level, target, web.seconds());
				case GeneEffect.CallOnHit call when call.hits().includes(false) && NeutralMobs.isFoe(mob, target)
						&& target instanceof LivingEntity living -> GeneBehaviors.callAllies(mob, call.radius(), living);
				case GeneEffect.AllyEffectOnHit ally when ally.hits().includes(false) && NeutralMobs.isFoe(mob, target) ->
						GeneBehaviors.allyEffect(mob, ally);
				case GeneEffect.PullDownOnHit pull when target instanceof Player player && player.isInWater() ->
						GeneBehaviors.pullDown(player, pull.blocks());
				case GeneEffect.DragUnder drag when target instanceof Player player && player.isInWater() ->
						mob.setAttached(ModAttachments.STATE, mob.getAttachedOrElse(ModAttachments.STATE, BehaviorState.NONE)
								.withDrag(player.getId(), mob.level().getGameTime() + Math.round(drag.seconds() * 20.0F)));
				case GeneEffect.BreakBoats breaker when mob.level() instanceof ServerLevel level
						&& (target instanceof AbstractBoat || target.getVehicle() instanceof AbstractBoat) ->
						hitBoat(mob, level, target instanceof AbstractBoat boat ? boat : (AbstractBoat) target.getVehicle(),
								breaker);
				case GeneEffect.DrainAir air when target instanceof LivingEntity living && living.isInWater()
						&& !living.canBreatheUnderwater() ->
						living.setAirSupply(Math.max(living.getAirSupply() - Math.round(air.seconds() * 20.0F), -20));
				case GeneEffect.DrainFood drain when drain.hits().includes(false) && target instanceof Player player
						&& mob.getRandom().nextFloat() < drain.chance() -> drainFood(mob, player, drain);
				case GeneEffect.LeechXp leech when leech.hits().includes(false) && target instanceof Player player ->
						leechXp(mob, player, leech);
				case GeneEffect.TeleportBehind behind when target instanceof LivingEntity living
						&& mob.level() instanceof ServerLevel level -> GeneTeleports.afterHit(mob, level, behind, living);
				case GeneEffect.LifeOnHit life when mob instanceof net.minecraft.world.entity.monster.Endermite mite -> {
					var age = (io.github.stivengjekaj.originofspawns.mixin.EndermiteAccessor) mite;
					age.originofspawns$setLife(age.originofspawns$life() - Math.round(life.seconds() * 20.0F));
				}
				case GeneEffect.CallOthers call when target instanceof Player player && mob.level() instanceof ServerLevel level -> {
					AABB area = mob.getBoundingBox().inflate(call.radius());
					for (Mob other : level.getEntitiesOfClass(Mob.class, area, other -> other != mob
							&& call.mobs().contains(other.getType().builtInRegistryHolder()) && other.getTarget() == null)) {
						other.setTarget(player);
					}
				}
				case GeneEffect.TeleportTargetOnHit punch when target instanceof LivingEntity living
						&& mob.level() instanceof ServerLevel level && mob.getRandom().nextFloat() < punch.chance() ->
						GeneTeleports.chorus(living, level, punch.range());
				default -> {
				}
			}
		}
	}

	/**
	 * Runs the effects that act when the evoker fangs of the mob hurt a target.
	 */
	public static void onFangHit(Mob mob, LivingEntity target) {
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			switch (effect) {
				case GeneEffect.FangEffect fang when mob.getRandom().nextFloat() < fang.chance() ->
						target.addEffect(new MobEffectInstance(fang.effect(), Math.round(fang.seconds() * 20.0F),
								fang.amplifier()), mob);
				case GeneEffect.FangLaunch launch -> {
					target.setDeltaMovement(target.getDeltaMovement().x, launchSpeed(launch.blocks()),
							target.getDeltaMovement().z);
					target.needsSync = true;
				}
				case GeneEffect.FangHeal heal -> mob.heal(heal.amount());
				default -> {
				}
			}
		}
	}

	/**
	 * Runs the effects of the owner of a potion when the potion breaks on a living entity. Only a potion that the
	 * owner threw at a target counts, not a potion that heals an ally.
	 */
	public static void onPotionHit(AbstractThrownPotion potion, LivingEntity target) {
		if (!potion.hasAttached(ModAttachments.GENE_POTION) || !(potion.getOwner() instanceof Mob owner)
				|| !(potion.level() instanceof ServerLevel level)) {
			return;
		}
		for (GeneEffect effect : GeneEffects.of(owner).toList()) {
			switch (effect) {
				case GeneEffect.PotionShards shards when target != owner ->
						target.hurtServer(level, level.damageSources().thrown(potion, owner), shards.damage());
				case GeneEffect.PotionHeal heal when owner.isAlive() -> owner.heal(heal.amount());
				default -> {
				}
			}
		}
	}

	/**
	 * Runs the effects of the owner of a vex when the vex hits a target.
	 */
	public static void onVexHit(Mob owner, LivingEntity target) {
		for (GeneEffect effect : GeneEffects.of(owner).toList()) {
			switch (effect) {
				case GeneEffect.VexEffect vex when owner.getRandom().nextFloat() < vex.chance() ->
						target.addEffect(new MobEffectInstance(vex.effect(), Math.round(vex.seconds() * 20.0F),
								vex.amplifier()), owner);
				case GeneEffect.VexHeal heal when owner.isAlive() -> owner.heal(heal.amount());
				default -> {
				}
			}
		}
	}

	/**
	 * Returns the cast interval of a spell of the mob, in ticks, with the spell interval multipliers of its genes.
	 */
	public static int spellInterval(Mob mob, int ticks) {
		float multiplier = 1.0F;
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.SpellInterval interval) {
				multiplier *= interval.multiplier();
			}
		}
		return Math.max(1, Math.round(ticks * multiplier));
	}

	/**
	 * Returns the number of fangs in the line of the fang spell of the mob. The genes can change the vanilla number.
	 */
	public static int fangLine(Mob mob, int fangs) {
		return GeneEffects.of(mob).filter(GeneEffect.FangLine.class::isInstance).mapToInt(effect ->
				((GeneEffect.FangLine) effect).fangs()).max().orElse(fangs);
	}

	/**
	 * Returns the square of the range in which the mob casts the ring of fangs. The genes can change the vanilla range.
	 */
	public static double fangRingSquared(Mob mob, double squared) {
		return GeneEffects.of(mob).filter(GeneEffect.FangRing.class::isInstance).mapToDouble(effect ->
				((GeneEffect.FangRing) effect).range()).max().stream().map(range -> range * range).findFirst()
				.orElse(squared);
	}

	/**
	 * Returns the upward speed that lifts an entity this many blocks, with the gravity and the drag of a living
	 * entity: 0.08 blocks each tick, then 2% less speed each tick.
	 */
	public static double launchSpeed(float blocks) {
		double speed = 0.0;
		while (speed < 5.0 && peak(speed) < blocks) {
			speed += 0.01;
		}
		return speed;
	}

	private static double peak(double speed) {
		double height = 0.0;
		for (double v = speed; v > 0.0; v = (v - 0.08) * 0.98) {
			height += v;
		}
		return height;
	}

	/**
	 * Returns true if a monster spawner is in 16 blocks of the entity. The search reads only the block entities of the
	 * loaded chunks near the entity, so it is fast.
	 */
	public static boolean nearSpawner(Entity entity) {
		net.minecraft.world.level.Level level = entity.level();
		double radius = SPAWNER_RADIUS;
		int minX = net.minecraft.core.SectionPos.blockToSectionCoord(entity.getX() - radius);
		int maxX = net.minecraft.core.SectionPos.blockToSectionCoord(entity.getX() + radius);
		int minZ = net.minecraft.core.SectionPos.blockToSectionCoord(entity.getZ() - radius);
		int maxZ = net.minecraft.core.SectionPos.blockToSectionCoord(entity.getZ() + radius);
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				if (!level.hasChunk(x, z)) {
					continue;
				}
				for (net.minecraft.world.level.block.entity.BlockEntity block : level.getChunk(x, z).getBlockEntities().values()) {
					if (block instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity
							&& Vec3.atCenterOf(block.getBlockPos()).distanceToSqr(entity.position()) <= radius * radius) {
						return true;
					}
				}
			}
		}
		return false;
	}

	/**
	 * Returns the ticks of the Poison of the bite of the mob, after the duration multipliers of its genes.
	 */
	public static int bitePoisonTicks(LivingEntity mob, int ticks) {
		float multiplier = 1.0F;
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.BitePoison poison) {
				multiplier *= poison.durationMultiplier();
			}
		}
		return multiplier == 1.0F ? ticks : Math.round(ticks * multiplier);
	}

	/**
	 * Returns the amplifier of the Poison of the bite of the mob, after the extra levels of its genes.
	 */
	public static int bitePoisonAmplifier(LivingEntity mob, int amplifier) {
		int result = amplifier;
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.BitePoison poison) {
				result += poison.extraLevels();
			}
		}
		return result;
	}

	/**
	 * Puts a temporary cobweb at the feet of the target for the seconds.
	 */
	public static boolean putWeb(ServerLevel level, Entity target, float seconds) {
		return TemporaryBlocks.place(level, target.blockPosition(), net.minecraft.world.level.block.Blocks.COBWEB
				.defaultBlockState(), Math.round(seconds * 20.0F));
	}

	/**
	 * Pushes the target away from the mob, so that the full push of a hit is the multiplier times as far.
	 */
	/**
	 * Runs the genes of a hit of a hoglin or a zoglin. The vanilla hit throws the target, and the throw genes change
	 * the throw: the speed that the hit added to the target. Then the hit genes run, and a shield that the target held
	 * up can stop.
	 *
	 * @param before the speed of the target before the hit
	 * @param shield the shield that the target held up before the hit, or null
	 */
	public static void afterTuskHit(Mob mob, ServerLevel level, LivingEntity target, Vec3 before, ItemStack shield,
			boolean hurt) {
		if (shield != null) {
			GeneCubes.shieldBreak(mob, level, target, shield);
		}
		if (!hurt) {
			return;
		}
		double height = 1.0;
		double distance = 1.0;
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.HitThrow toss) {
				height *= toss.heightMultiplier();
				distance *= toss.distanceMultiplier();
			}
		}
		if (height != 1.0 || distance != 1.0) {
			Vec3 thrown = target.getDeltaMovement().subtract(before);
			target.setDeltaMovement(before.add(thrown.x * distance, thrown.y * height, thrown.z * distance));
			target.needsSync = true;
		}
		onHit(mob, target);
	}

	/**
	 * Breaks each worn armor piece of the target that has less than the part of its durability left.
	 */
	private static void shatter(LivingEntity target, float threshold) {
		for (EquipmentSlot slot : EquipmentSlotGroup.ARMOR) {
			ItemStack stack = target.getItemBySlot(slot);
			if (!stack.isEmpty() && stack.isDamageableItem()
					&& (stack.getMaxDamage() - stack.getDamageValue()) < threshold * stack.getMaxDamage()) {
				stack.hurtAndBreak(stack.getMaxDamage(), target, slot);
			}
		}
	}

	/**
	 * Makes the mob hop back, away from the target, with the largest hop back of its genes.
	 */
	private static void hopBack(Mob mob, Entity target) {
		Vec3 away = new Vec3(mob.getX() - target.getX(), 0.0, mob.getZ() - target.getZ());
		double blocks = GeneEffects.of(mob).filter(GeneEffect.HopBack.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.HopBack) effect).blocks()).max().orElse(0.0);
		if (away.lengthSqr() > 1.0E-4 && blocks > 0.0) {
			// A jump of 0.42 is in the air for about 12 ticks, and the air keeps 91% of the speed each tick.
			Vec3 push = away.normalize().scale(blocks * (1.0 - 0.91) / (1.0 - Math.pow(0.91, 12)));
			mob.setDeltaMovement(push.x, 0.42, push.z);
			mob.needsSync = true;
		}
	}

	private static void pushBack(Mob mob, Entity target, float multiplier) {
		Vec3 away = new Vec3(target.getX() - mob.getX(), 0.0, target.getZ() - mob.getZ());
		if (away.lengthSqr() > 1.0E-4) {
			// A hit pushes with about 0.4. The extra push makes the full push the multiplier times as far.
			Vec3 push = away.normalize().scale(KNOCKBACK * (multiplier - 1.0F));
			target.push(push.x, 0.1, push.z);
			target.needsSync = true;
		}
	}

	/**
	 * Takes XP points from the player. The mob keeps them, and drops them when it dies.
	 */
	private static void leechXp(Mob mob, Player player, GeneEffect.LeechXp leech) {
		int taken = Math.min(leech.amount(), player.totalExperience);
		if (taken > 0) {
			player.giveExperiencePoints(-taken);
			mob.setAttached(ModAttachments.COMBAT,
					mob.getAttachedOrElse(ModAttachments.COMBAT, CombatRecord.NONE).withLeechedXp(taken));
		}
	}

	/**
	 * Takes food points from the player, and heals the mob.
	 */
	private static void drainFood(Mob mob, Player player, GeneEffect.DrainFood drain) {
		player.getFoodData().setFoodLevel(Math.max(0, player.getFoodData().getFoodLevel() - drain.amount()));
		mob.heal(drain.heal());
	}

	/**
	 * Returns the damage that a fireball that a player hit back does to the mob. With a return ward, it is the damage
	 * of the fireball times the smallest multiplier. Else it is the vanilla damage.
	 *
	 * @param reflected the vanilla damage
	 * @param damage the damage of the fireball or its blast
	 */
	public static float returnedFireballDamage(LivingEntity mob, float reflected, float damage) {
		float result = reflected;
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.ReturnWard ward) {
				result = Math.min(result, damage * ward.multiplier());
			}
		}
		return result;
	}

	/**
	 * Runs the effects that act when a projectile of the mob hits a target, for example a thrown trident.
	 */
	public static void onProjectileHit(Mob mob, LivingEntity target) {
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			switch (effect) {
				case GeneEffect.EffectOnHit onHit when onHit.hits().includes(true) && onHit.reaches(target)
						&& mob.getRandom().nextFloat() < onHit.chance() && test(mob, onHit.when()) ->
						target.addEffect(new MobEffectInstance(onHit.effect(), Math.round(onHit.seconds() * 20.0F),
								onHit.amplifier()), mob);
				case GeneEffect.FreezeOnHit freeze when freeze.hits().includes(true)
						&& mob.getRandom().nextFloat() < freeze.chance() -> freeze(target, freeze.seconds());
				case GeneEffect.DrainFood drain when drain.hits().includes(true) && target instanceof Player player
						&& mob.getRandom().nextFloat() < drain.chance() -> drainFood(mob, player, drain);
				case GeneEffect.LeechXp leech when leech.hits().includes(true) && target instanceof Player player ->
						leechXp(mob, player, leech);
				case GeneEffect.WebOnHit web when web.hits().includes(true) && mob.level() instanceof ServerLevel level
						&& mob.getRandom().nextFloat() < web.chance() -> putWeb(level, target, web.seconds());
				case GeneEffect.HealOnHit heal when heal.hits().includes(true) && test(mob, heal.when()) ->
						mob.heal(heal.amount());
				case GeneEffect.Disarm disarm when disarm.hits().includes(true) && target instanceof Player player
						&& mob.getRandom().nextFloat() < disarm.chance() -> disarm(player, disarm);
				case GeneEffect.ArrowKnockback knockback -> pushBack(mob, target, knockback.multiplier());
				case GeneEffect.Knockback knockback when knockback.hits().includes(true) ->
						pushBack(mob, target, knockback.multiplier());
				case GeneEffect.CallOnHit call when call.hits().includes(true) && NeutralMobs.isFoe(mob, target)
						&& target instanceof LivingEntity living -> GeneBehaviors.callAllies(mob, call.radius(), living);
				case GeneEffect.AllyEffectOnHit ally when ally.hits().includes(true) && NeutralMobs.isFoe(mob, target) ->
						GeneBehaviors.allyEffect(mob, ally);
				case GeneEffect.IgniteTarget ignite when ignite.hits().includes(true)
						&& mob.getRandom().nextFloat() < ignite.chance() -> target.igniteForSeconds(ignite.seconds());
				case GeneEffect.LightningOnHit lightning when mob.level() instanceof ServerLevel level
						&& (!lightning.stormOnly() || level.isThundering()) && level.canSeeSky(target.blockPosition()) -> {
					LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
					if (bolt != null) {
						bolt.snapTo(target.getX(), target.getY(), target.getZ());
						level.addFreshEntity(bolt);
					}
				}
				default -> {
				}
			}
		}
	}

	/**
	 * Runs the effects that act after the mob is hurt.
	 */
	public static void onHurt(LivingEntity entity, DamageSource source) {
		if (entity instanceof Mob wounded && wounded.level() instanceof ServerLevel woundedLevel) {
			healOnce(wounded, woundedLevel);
			GeneTeleports.escape(wounded, woundedLevel);
			GeneBehaviors.startFlee(wounded);
			GeneBehaviors.countSpinHit(wounded);
			GeneBehaviors.sidestepOnHurt(wounded, source);
			broodOnHurt(wounded, woundedLevel, source);
			GeneShulkers.splitOnHurt(wounded);
			GeneRavagers.roarOnHurt(wounded, source);
			GeneShulkers.teleportOnHurt(wounded, woundedLevel);
			GeneSilverfish.hideWhenWounded(wounded, woundedLevel);
			GeneWild.onHurt(wounded, source);
			GeneBoss.callAtHealth(wounded, woundedLevel, source);
			GeneBoss.summonAtHealth(wounded, woundedLevel, source);
		}
		if (entity instanceof Mob wounded) {
			for (GeneEffect effect : GeneEffects.of(wounded).toList()) {
				if (effect instanceof GeneEffect.VeilOnHurt veil && wounded.level() instanceof ServerLevel veilLevel) {
					GeneTrader.veilOnHurt(wounded, veilLevel, veil);
				} else if (effect instanceof GeneEffect.TranslucentOnHurt screen && screen.damageTypes().map(source::is).orElse(true)) {
					long end = wounded.level().getGameTime() + Math.round(screen.seconds() * 20.0F);
					wounded.setAttached(ModAttachments.TRANSLUCENT_UNTIL,
							Math.max(end, wounded.getAttachedOrElse(ModAttachments.TRANSLUCENT_UNTIL, 0L)));
				} else if (effect instanceof GeneEffect.SelfEffectOnHurt self
						&& self.damageTypes().map(source::is).orElse(true)) {
					wounded.addEffect(new MobEffectInstance(self.effect(), Math.round(self.seconds() * 20.0F),
							self.amplifier()), wounded);
				} else if (effect instanceof GeneEffect.EscapeJump jump && source.getEntity() != null
						&& wounded.getHealth() < wounded.getMaxHealth() * jump.threshold()
						&& !wounded.getAttachedOrElse(ModAttachments.ESCAPE_JUMP_USED, false)) {
					wounded.setAttached(ModAttachments.ESCAPE_JUMP_USED, true);
					net.minecraft.world.phys.Vec3 away = wounded.position().subtract(source.getEntity().position())
							.multiply(1.0, 0.0, 1.0);
					if (away.lengthSqr() < 1.0E-6) {
						away = new net.minecraft.world.phys.Vec3(1.0, 0.0, 0.0);
					}
					net.minecraft.world.phys.Vec3 along = away.normalize().scale(jump.speed());
					wounded.setDeltaMovement(along.x, jump.speed() * 0.5, along.z);
					wounded.needsSync = true;
				} else if (effect instanceof GeneEffect.PushOnHurt push && (!push.meleeOnly()
						|| source.getEntity() instanceof LivingEntity && source.getDirectEntity() == source.getEntity())
						&& wounded.getHealth() < wounded.getMaxHealth() * push.threshold() + 1.0E-4F
						&& !(push.once() && wounded.getAttachedOrElse(ModAttachments.PUSH_ONCE_USED, false))) {
					if (push.once()) {
						wounded.setAttached(ModAttachments.PUSH_ONCE_USED, true);
					}
					pushAway(wounded, push, source.getEntity());
				}
			}
		}
		if (!(entity instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)
				|| !(source.getEntity() instanceof LivingEntity attacker) || attacker.getType() == mob.getType()) {
			return;
		}
		BehaviorState state = mob.getAttachedOrElse(ModAttachments.STATE, BehaviorState.NONE);
		if (state.dragTarget() == attacker.getId()) {
			// The held player breaks free with a hit.
			mob.setAttached(ModAttachments.STATE, state.withDrag(-1, -1L));
		}
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			switch (effect) {
				// A tame mob does not call its pack at its owner or at a mob of its owner.
				case GeneEffect.CallOnHurt call when !NeutralMobs.friendly(mob, attacker) && callReady(mob, level, call) -> {
					if (call.smoke()) {
						// A column of smoke that players can see from far away.
						level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, mob.getX(), mob.getY() + 2.0, mob.getZ(),
								6, 0.2, 1.5, 0.2, 0.01);
					}
					AABB area = mob.getBoundingBox().inflate(call.radius());
					for (Mob ally : level.getEntitiesOfClass(Mob.class, area, other -> call.mobs()
							.map(mobs -> other != mob && mobs.contains(other.getType().builtInRegistryHolder()))
							.orElseGet(() -> NeutralMobs.answersCall(mob, other)))) {
						ally.setTarget(attacker);
					}
				}
				case GeneEffect.GraveCall call when mob.getRandom().nextFloat() < call.chance() -> graveCall(mob, level, call);
				// The damage of thorns does not cause thorns, so that two mobs with thorns do not hurt each other forever.
				case GeneEffect.Thorns thorns when source.getDirectEntity() == attacker && !source.is(DamageTypes.THORNS)
						&& !NeutralMobs.friendly(mob, attacker) && test(mob, thorns.when())
						&& thorns.attackers().map(types -> types.contains(attacker.getType().builtInRegistryHolder()))
								.orElse(true) ->
						attacker.hurtServer(level, level.damageSources().thorns(mob), thorns.damage());
				case GeneEffect.EffectOnHurt onHurt when onHurt.hits().includes(source.getDirectEntity() != attacker)
						&& test(mob, onHurt.when())
						&& onHurt.attackers().map(types -> types.contains(attacker.getType().builtInRegistryHolder())).orElse(true) ->
						effectOnHurt(mob, level, onHurt, attacker);
				case GeneEffect.FireOnHurt fire when source.getDirectEntity() == attacker -> attacker.igniteForSeconds(fire.seconds());
				case GeneEffect.FreezeAttacker freeze when source.getDirectEntity() == attacker ->
						freeze(attacker, freeze.seconds());
				case GeneEffect.Decoy decoy -> GeneBehaviors.decoy(mob, level, decoy, attacker);
				case GeneEffect.ProjectileTeleport teleport when source.is(DamageTypeTags.IS_PROJECTILE)
						&& ready(mob, teleport, teleport.cooldownSeconds()) && GeneTeleports.away(mob, level, teleport.range()) ->
						startCooldown(mob, teleport);
				default -> {
				}
			}
		}
		if (source.getDirectEntity() == attacker && !mob.hasPassenger(attacker) && !KICKING.get()) {
			kick(mob, level, attacker, source);
		}
	}

	/**
	 * Gives the status effect of the spit of a mount to the entity that the spit hurt.
	 */
	public static void onSpitHit(GeneEffect.RiderTargetSpit spit, LivingEntity victim, Entity owner) {
		spit.effect().ifPresent(effect -> victim.addEffect(new MobEffectInstance(effect, Math.round(spit.seconds() * 20.0F),
				spit.amplifier()), owner));
	}

	/**
	 * When the mob rides a horse of a skeleton horse trap, each horsemen rally gene of the horse gives the riders of the
	 * other horses of the trap in the radius a boost to their projectile damage.
	 *
	 * @return the number of horsemen that got the boost
	 */
	public static int rallyHorsemen(Mob dead, ServerLevel level) {
		if (!(dead.getVehicle() instanceof Mob horse) || !horse.hasAttached(ModAttachments.TRAP_GROUP)) {
			return 0;
		}
		java.util.UUID group = horse.getAttached(ModAttachments.TRAP_GROUP);
		int count = 0;
		for (GeneEffect effect : GeneEffects.of(horse).toList()) {
			if (!(effect instanceof GeneEffect.HorsemenRally rally)) {
				continue;
			}
			for (Mob other : level.getEntitiesOfClass(Mob.class, horse.getBoundingBox().inflate(rally.radius()),
					other -> other != horse && group.equals(other.getAttached(ModAttachments.TRAP_GROUP)))) {
				if (other.getFirstPassenger() instanceof Mob rider && rider != dead && rider.isAlive()) {
					rider.setAttached(ModAttachments.SHOT_BOOST, rally.multiplier());
					rider.setAttached(ModAttachments.SHOT_BOOST_END, level.getGameTime() + Math.round(rally.seconds() * 20.0F));
					count++;
				}
			}
		}
		return count;
	}

	/**
	 * True while a kick hits, so that a kick does not cause a kick.
	 */
	private static final ThreadLocal<Boolean> KICKING = ThreadLocal.withInitial(() -> false);

	/**
	 * Makes the mob kick the attacker, and the others in the radius of a kick area, if the mob has a kick.
	 *
	 * @return the number of targets that the kick hit
	 */
	public static int kick(Mob mob, ServerLevel level, LivingEntity attacker) {
		return kick(mob, level, attacker, null);
	}

	/**
	 * Makes the mob kick the attacker, with the kicks that the hit allows: a kick from behind needs a hit from behind,
	 * and a kick at mobs only does not kick a player.
	 *
	 * @param source the hit, or null for a kick with no hit
	 * @return the number of targets that the kick hit
	 */
	public static int kick(Mob mob, ServerLevel level, LivingEntity attacker, DamageSource source) {
		List<GeneEffect> effects = GeneEffects.of(mob).toList();
		float base = -1.0F;
		float push = 0.0F;
		float radius = 0.0F;
		for (GeneEffect effect : effects) {
			if (effect instanceof GeneEffect.Kick kick && kick.damage() > base
					&& (!kick.behind() || source != null && isBehind(mob, source))
					&& (!kick.mobsOnly() || !(attacker instanceof Player))) {
				base = kick.damage();
				push = kick.push();
			} else if (effect instanceof GeneEffect.KickArea area) {
				radius = Math.max(radius, area.radius());
			}
		}
		if (base < 0.0F) {
			return 0;
		}
		for (GeneEffect effect : effects) {
			if (effect instanceof GeneEffect.KickPush kickPush) {
				push *= kickPush.multiplier();
			}
		}
		List<LivingEntity> targets = new java.util.ArrayList<>();
		targets.add(attacker);
		if (radius > 0.0F) {
			float reach = radius;
			targets.addAll(level.getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(reach),
					other -> other != mob && other != attacker && other.isAlive() && !mob.hasPassenger(other)
							&& other.distanceTo(mob) <= reach
							&& !(other instanceof Player player && (player.isSpectator() || player.isCreative()))));
		}
		KICKING.set(true);
		try {
			for (LivingEntity target : targets) {
				float damage = base;
				for (GeneEffect effect : effects) {
					if (effect instanceof GeneEffect.KickDamage extra && extra.targets().map(tag -> target.getType().builtInRegistryHolder().is(tag)).orElse(true)) {
						damage = (damage + extra.extra()) * extra.multiplier();
					} else if (effect instanceof GeneEffect.KickShieldStop stop) {
						ItemStack shield = target.getItemBlockingWith();
						if (shield != null && shield.has(net.minecraft.core.component.DataComponents.BLOCKS_ATTACKS)) {
							shield.get(net.minecraft.core.component.DataComponents.BLOCKS_ATTACKS)
									.disable(level, target, stop.seconds(), shield);
						}
					}
				}
				DamageSource kickSource = level.damageSources().mobAttack(mob);
				target.hurtServer(level, kickSource, damage);
				for (GeneEffect effect : effects) {
					if (effect instanceof GeneEffect.KickEffect kickEffect) {
						target.addEffect(new MobEffectInstance(kickEffect.effect(), Math.round(kickEffect.seconds() * 20.0F),
								kickEffect.amplifier()), mob);
					}
				}
				if (push > 0.0F) {
					target.knockback(push, mob.getX() - target.getX(), mob.getZ() - target.getZ(), kickSource, damage);
					target.needsSync = true;
				}
			}
		} finally {
			KICKING.set(false);
		}
		level.sendParticles(ParticleTypes.SWEEP_ATTACK, attacker.getX(), attacker.getY(0.5), attacker.getZ(), 1, 0.0, 0.0,
				0.0, 0.0);
		return targets.size();
	}

	/**
	 * Returns true if the call on hurt of the mob is out of its cooldown, and starts the next cooldown.
	 */
	private static boolean callReady(Mob mob, ServerLevel level, GeneEffect.CallOnHurt call) {
		BehaviorState state = mob.getAttachedOrElse(ModAttachments.STATE, BehaviorState.NONE);
		long now = level.getGameTime();
		if (state.hurtCallTime() >= 0L && now - state.hurtCallTime() < Math.round(call.cooldownSeconds() * 20.0F)) {
			return false;
		}
		mob.setAttached(ModAttachments.STATE, state.withHurtCallTime(now));
		return true;
	}

	/**
	 * Returns true if the weapon of the attacker has the enchantment.
	 */
	/**
	 * The extra damage of Smite for each level to an undead mob. Bane of Arthropods does the same to an arthropod.
	 */
	private static final float SMITE_PER_LEVEL = 2.5F;

	/**
	 * Returns the level of the enchantment on the weapon of a melee attacker, or 0.
	 */
	public static int enchantmentLevel(DamageSource source, ResourceKey<Enchantment> enchantment) {
		if (!(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker) {
			return 0;
		}
		return attacker.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(enchantment)
				.map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, attacker.getMainHandItem())).orElse(0);
	}

	public static boolean hasEnchantment(DamageSource source, ResourceKey<Enchantment> enchantment) {
		if (!(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker) {
			return false;
		}
		var holder = attacker.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(enchantment);
		return holder.isPresent()
				&& EnchantmentHelper.getItemEnchantmentLevel(holder.get(), attacker.getMainHandItem()) > 0;
	}

	/**
	 * Returns true if the target has an effect that makes mobs of the type of the mob ignore it.
	 */
	public static boolean ignores(Mob mob, LivingEntity target) {
		if (target.getAttachedOrElse(ModAttachments.DUG_IN_UNTIL, 0L) > target.level().getGameTime()) {
			return true;
		}
		if (GeneWild.shakenOff(mob, target)) {
			return true;
		}
		return GeneEffects.of(target).anyMatch(effect -> effect instanceof GeneEffect.IgnoredBy ignored
				&& ignored.mobs().contains(mob.getType().builtInRegistryHolder()) && test(target, ignored.when())
				|| effect instanceof GeneEffect.HiddenFromHunters hidden && hiddenFrom(mob, target, hidden));
	}

	/**
	 * Returns true if the hidden effect of the target hides it from the mob: the mob is a hunter of the effect, it is
	 * farther than the blocks, and the state of the target is true.
	 */
	public static boolean hiddenFrom(Mob mob, LivingEntity target, GeneEffect.HiddenFromHunters hidden) {
		boolean hunter = hidden.hunters().contains(mob.getType().builtInRegistryHolder())
				|| hidden.hostile() && mob instanceof net.minecraft.world.entity.monster.Enemy;
		return hunter && mob.distanceTo(target) > hidden.blocks() && test(target, hidden.when())
				&& Math.abs(mob.getY() - target.getY()) >= hidden.vertical();
	}

	/**
	 * Returns true if the source of the damage is behind the victim.
	 */
	public static boolean isBehind(LivingEntity victim, DamageSource source) {
		Vec3 from = source.getSourcePosition();
		if (from == null) {
			return false;
		}
		Vec3 facing = Vec3.directionFromRotation(0.0F, victim.yBodyRot);
		Vec3 toSource = from.subtract(victim.position()).multiply(1.0, 0.0, 1.0);
		return toSource.lengthSqr() > 1.0E-4 && toSource.normalize().dot(facing) < 0.0;
	}

	private static void hitBoat(Mob mob, ServerLevel level, AbstractBoat boat, GeneEffect.BreakBoats breaker) {
		BehaviorState state = mob.getAttachedOrElse(ModAttachments.STATE, BehaviorState.NONE);
		int hits = state.boatId() == boat.getId() ? state.boatHits() + 1 : 1;
		if (hits < breaker.hits()) {
			mob.setAttached(ModAttachments.STATE, state.withBoatHits(boat.getId(), hits));
			return;
		}
		mob.setAttached(ModAttachments.STATE, state.withBoatHits(-1, 0));
		// The riders fall into the water, and the boat breaks as if a player broke it.
		boat.ejectPassengers();
		boat.destroy(level, boat.getPickResult() == null ? Items.AIR : boat.getPickResult().getItem());
	}

	/**
	 * Heals the mob one time in its life, when its health drops under the threshold: by the amount of the gene, or to
	 * full health.
	 */
	private static void healOnce(Mob mob, ServerLevel level) {
		if (!mob.isAlive() || mob.getAttachedOrElse(ModAttachments.HEAL_ONCE_USED, false)) {
			return;
		}
		var heal = GeneEffects.of(mob).filter(GeneEffect.HealOnce.class::isInstance).map(GeneEffect.HealOnce.class::cast)
				.findFirst();
		if (heal.isPresent() && mob.getHealth() < mob.getMaxHealth() * heal.get().threshold()) {
			mob.setHealth(heal.get().amount().map(amount -> mob.getHealth() + amount).orElse(mob.getMaxHealth()));
			mob.setAttached(ModAttachments.HEAL_ONCE_USED, true);
			level.sendParticles(ParticleTypes.BUBBLE, mob.getX(), mob.getY(0.5), mob.getZ(), 30, 0.4, 0.6, 0.4, 0.1);
		}
	}

	/**
	 * Lets new mobs of the species come out of the hurt mob, for each brood on hurt gene whose kind of hit matches and
	 * whose cooldown is over.
	 *
	 * @return the number of new mobs
	 */
	public static int broodOnHurt(Mob mob, ServerLevel level, DamageSource source) {
		if (source.getDirectEntity() == null || !mob.isAlive()) {
			return 0;
		}
		boolean projectile = source.getDirectEntity() instanceof Projectile;
		int made = 0;
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.BroodOnHurt brood && brood.hits().includes(projectile)
					&& ready(mob, brood, brood.cooldownSeconds())) {
				startCooldown(mob, brood);
				for (int i = 0; i < brood.count(); i++) {
					if (mob.getType().create(level, EntitySpawnReason.TRIGGERED) instanceof Mob young) {
						young.snapTo(mob.getX(), mob.getY(), mob.getZ(), level.getRandom().nextFloat() * 360.0F, 0.0F);
						if (source.getEntity() instanceof LivingEntity attacker && attacker != mob) {
							young.setTarget(attacker);
						}
						level.addFreshEntity(young);
						young.spawnAnim();
						made++;
					}
				}
			}
		}
		return made;
	}

	private static void effectOnHurt(Mob mob, ServerLevel level, GeneEffect.EffectOnHurt onHurt, LivingEntity attacker) {
		java.util.Map<GeneEffect.EffectOnHurt, Long> times = mob.getAttachedOrElse(ModAttachments.HURT_EFFECT_TIMES,
				java.util.Map.of());
		long now = level.getGameTime();
		Long last = times.get(onHurt);
		float cooldown = onHurt.cooldownSeconds();
		float playerRadius = onHurt.playerRadius();
		List<GeneEffect> inkGenes = onHurt.ink() ? GeneEffects.of(mob).toList() : List.of();
		for (GeneEffect effect : inkGenes) {
			if (effect instanceof GeneEffect.InkRate rate) {
				cooldown /= rate.multiplier();
			} else if (effect instanceof GeneEffect.InkReach reach) {
				playerRadius *= reach.multiplier();
			}
		}
		if (last != null && now - last < Math.round(cooldown * 20.0F)) {
			return;
		}
		MobEffectInstance instance = new MobEffectInstance(onHurt.effect(), Math.round(onHurt.seconds() * 20.0F),
				onHurt.amplifier());
		List<LivingEntity> reached = new java.util.ArrayList<>();
		if (onHurt.allyRadius() > 0.0F) {
			AABB area = mob.getBoundingBox().inflate(onHurt.allyRadius());
			for (Mob ally : level.getEntitiesOfClass(Mob.class, area, other -> other.getType() == mob.getType())) {
				ally.addEffect(new MobEffectInstance(instance), mob);
			}
		} else if (playerRadius > 0.0F) {
			AABB area = mob.getBoundingBox().inflate(playerRadius);
			reached.addAll(level.getEntitiesOfClass(Player.class, area));
		} else {
			reached.add(attacker);
		}
		for (LivingEntity living : reached) {
			living.addEffect(new MobEffectInstance(instance), mob);
			for (GeneEffect effect : inkGenes) {
				if (effect instanceof GeneEffect.InkEffect extra) {
					living.addEffect(new MobEffectInstance(extra.effect(), Math.round(extra.seconds() * 20.0F),
							extra.amplifier()), mob);
				}
			}
		}
		if (onHurt.ink()) {
			level.sendParticles(ParticleTypes.SQUID_INK, mob.getX(), mob.getY(0.6), mob.getZ(), 30, 0.5, 0.5, 0.5, 0.05);
			GeneBehaviors.selfEffectAfter(mob, GeneEffect.Action.INK);
		}
		java.util.Map<GeneEffect.EffectOnHurt, Long> updated = new java.util.HashMap<>(times);
		updated.put(onHurt, now);
		mob.setAttached(ModAttachments.HURT_EFFECT_TIMES, updated);
	}

	private static void graveCall(Mob mob, ServerLevel level, GeneEffect.GraveCall call) {
		CombatRecord record = mob.getAttachedOrElse(ModAttachments.COMBAT, CombatRecord.NONE);
		if (record.graveCalls() >= call.maxCalls()) {
			return;
		}
		Entity created = mob.getType().create(level, EntitySpawnReason.REINFORCEMENT);
		if (!(created instanceof Mob called)) {
			return;
		}
		int x = mob.getBlockX() + mob.getRandom().nextInt(Math.round(call.radius()) * 2 + 1) - Math.round(call.radius());
		int z = mob.getBlockZ() + mob.getRandom().nextInt(Math.round(call.radius()) * 2 + 1) - Math.round(call.radius());
		BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
		called.setPos(ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5);
		// The called mob has no genes, so that the calls do not grow out of control.
		called.setAttached(ModAttachments.GENES, CarriedGenes.NONE);
		called.setTarget(mob.getTarget());
		level.addFreshEntity(called);
		mob.setAttached(ModAttachments.COMBAT, record.withGraveCall());
	}

	/**
	 * Runs the effects that act when the mob dies.
	 */
	public static void onDeath(Mob mob, ServerLevel level) {
		onDeath(mob, level, null);
	}

	/**
	 * Runs the effects that act when the mob dies. The source can be null.
	 */
	public static void onDeath(Mob mob, ServerLevel level, DamageSource source) {
		if (source != null && source.getEntity() instanceof Mob killer && killer != mob && killer.isAlive()) {
			healOnKill(killer, mob);
		}
		healAllies(mob, level);
		rallyHorsemen(mob, level);
		// A mob with a sack drops what it took.
		for (net.minecraft.world.item.ItemStack stack : mob.getAttachedOrElse(ModAttachments.SACK, java.util.List.of())) {
			mob.spawnAtLocation(level, stack);
		}
		mob.removeAttached(ModAttachments.SACK);
		// A pillager that picks up items drops what it took. A vanilla pillager keeps its sack.
		if (mob instanceof net.minecraft.world.entity.monster.illager.Pillager pillager && has(mob, GeneEffect.PickUpItems.class)) {
			for (net.minecraft.world.item.ItemStack stack : pillager.getInventory().removeAllItems()) {
				pillager.spawnAtLocation(level, stack);
			}
		}
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			switch (effect) {
				case GeneEffect.DeathBlock death -> {
					BlockPos pos = mob.blockPosition();
					if (level.getBlockState(pos).isAir()
							&& level.getEntitiesOfClass(Player.class, new AABB(pos)).isEmpty()) {
						level.setBlockAndUpdate(pos, death.block().defaultBlockState());
					}
				}
				case GeneEffect.DeathSpawn spawn -> {
					LivingEntity killer = source != null && source.getEntity() instanceof LivingEntity living
							? living : mob.getLastHurtByMob();
					for (int i = 0; i < spawn.count(); i++) {
						if (spawn.entity().create(level, EntitySpawnReason.MOB_SUMMONED) instanceof Mob spirit) {
							spirit.snapTo(mob.getX(), mob.getY() + 1.0, mob.getZ(), mob.getYRot(), 0.0F);
							if (spirit instanceof net.minecraft.world.entity.monster.Vex vex) {
								vex.setLimitedLife(Math.round(spawn.lifeSeconds() * 20.0F));
							}
							if (killer != null) {
								spirit.setTarget(killer);
							}
							level.addFreshEntity(spirit);
						}
					}
				}
				case GeneEffect.WakeOnDeath death -> GeneSilverfish.wake(mob, level, death.range());
				case GeneEffect.CallOnDeath call -> {
					LivingEntity killer = source != null && source.getEntity() instanceof LivingEntity living
							? living : mob.getLastHurtByMob();
					if (killer != null && NeutralMobs.isFoe(mob, killer)) {
						GeneBehaviors.callAllies(mob, call.radius(), killer);
					}
				}
				case GeneEffect.DeathBurst burst -> {
					AABB area = mob.getBoundingBox().inflate(burst.radius());
					for (Player player : level.getEntitiesOfClass(Player.class, area)) {
						player.hurtServer(level, level.damageSources().mobAttack(mob), burst.damage());
						if (burst.fireSeconds() > 0.0F) {
							player.igniteForSeconds(burst.fireSeconds());
						}
					}
					if (burst.fireSeconds() > 0.0F) {
						level.sendParticles(ParticleTypes.FLAME, mob.getX(), mob.getY(0.5), mob.getZ(),
								16, burst.radius() / 2.0, 0.3, burst.radius() / 2.0, 0.05);
					}
					level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, mob.getX(), mob.getY(0.5), mob.getZ(),
							12, burst.radius() / 2.0, 0.3, burst.radius() / 2.0, 0.1);
				}
				case GeneEffect.LavaPool pool when level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING) ->
						TemporaryBlocks.place(level, mob.blockPosition(), net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState(),
								Math.round(pool.seconds() * 20.0F));
				case GeneEffect.DeathCloud cloud -> {
					AreaEffectCloud area = new AreaEffectCloud(level, mob.getX(), mob.getY(), mob.getZ());
					int duration = Math.round(cloud.cloudSeconds() * 20.0F);
					area.setRadius(cloud.radius());
					area.setDuration(duration);
					area.setRadiusPerTick(-cloud.radius() / duration);
					area.addEffect(new MobEffectInstance(cloud.effect(), Math.round(cloud.seconds() * 20.0F),
							cloud.amplifier()));
					level.addFreshEntity(area);
				}
				case GeneEffect.DeathEffect death when test(mob, death.when()) -> {
					AABB area = mob.getBoundingBox().inflate(death.radius());
					List<? extends LivingEntity> reached = death.riders()
							? mob.getPassengers().stream().filter(passenger -> passenger instanceof Mob)
									.map(passenger -> (Mob) passenger).toList()
							: death.allies()
							? level.getEntitiesOfClass(Mob.class, area, other -> other != mob && other.getType() == mob.getType())
							: level.getEntitiesOfClass(Player.class, area);
					for (LivingEntity living : reached) {
						living.addEffect(new MobEffectInstance(death.effect(), Math.round(death.seconds() * 20.0F),
								death.amplifier()), mob);
					}
					level.sendParticles(ParticleTypes.END_ROD, mob.getX(), mob.getY(0.5), mob.getZ(), 20, death.radius() / 2.0, 0.5, death.radius() / 2.0, 0.05);
				}
				case GeneEffect.LeechXp leech -> {
					int leeched = mob.getAttachedOrElse(ModAttachments.COMBAT, CombatRecord.NONE).leechedXp();
					if (leeched > 0) {
						ExperienceOrb.award(level, mob.position(), leeched);
					}
				}
				default -> {
				}
			}
		}
	}

	/**
	 * Returns true if the mob has an effect of this class.
	 */
	public static boolean has(Entity entity, Class<? extends GeneEffect> type) {
		return GeneEffects.of(entity).anyMatch(type::isInstance);
	}

	/**
	 * True while the mod passes shared damage or shared healing to other mobs, so that the share does not repeat.
	 */
	private static final ThreadLocal<Boolean> SHARING = ThreadLocal.withInitial(() -> false);

	/**
	 * True while the laser of a guardian hits its target.
	 */
	private static final ThreadLocal<Boolean> LASER = ThreadLocal.withInitial(() -> false);

	/**
	 * The part of the damage of the laser hit that runs now. A split beam does a part of the damage.
	 */
	private static final ThreadLocal<Float> LASER_FRACTION = ThreadLocal.withInitial(() -> 1.0F);

	/**
	 * Runs the hit as a laser hit, so that the laser genes of the guardian act on its damage.
	 */
	public static boolean asLaser(java.util.function.BooleanSupplier hit) {
		return asLaser(1.0F, hit);
	}

	/**
	 * Runs the hit as a laser hit that does this part of its damage.
	 */
	public static boolean asLaser(float fraction, java.util.function.BooleanSupplier hit) {
		boolean before = LASER.get();
		float beforeFraction = LASER_FRACTION.get();
		LASER.set(true);
		LASER_FRACTION.set(fraction);
		try {
			return hit.getAsBoolean();
		} finally {
			LASER.set(before);
			LASER_FRACTION.set(beforeFraction);
		}
	}

	/**
	 * After the laser of the guardian hits its target, it hits the second target of each split beam gene too.
	 */
	public static void splitLaser(net.minecraft.world.entity.monster.Guardian guardian, ServerLevel level, LivingEntity first,
			float magicDamage) {
		for (GeneEffect effect : GeneEffects.of(guardian).toList()) {
			if (effect instanceof GeneEffect.LaserSplit split) {
				level.getEntitiesOfClass(LivingEntity.class, first.getBoundingBox().inflate(split.radius()),
								other -> other != first && other != guardian && other.isAlive()
										&& (other instanceof Player player && !player.isSpectator() && !player.isCreative()
										|| other instanceof net.minecraft.world.entity.animal.squid.Squid
										|| other instanceof net.minecraft.world.entity.animal.axolotl.Axolotl)
										&& other.distanceTo(first) <= split.radius() && other.distanceToSqr(guardian) > 9.0
										&& guardian.hasLineOfSight(other))
						.stream().min(java.util.Comparator.comparingDouble(other -> other.distanceToSqr(first)))
						.ifPresent(second -> {
							asLaser(split.damageFraction(), () -> second.hurtServer(level,
									guardian.damageSources().indirectMagic(guardian, guardian), magicDamage));
							asLaser(split.damageFraction(), () -> guardian.doHurtTarget(level, second));
						});
			}
		}
	}

	/**
	 * Gives a part of the damage to the mobs of the same species near the victim.
	 *
	 * @return the damage that went to the other mobs
	 */
	private static float shareDamage(LivingEntity victim, ServerLevel level, GeneEffect.ShareDamage share, float amount) {
		List<LivingEntity> allies = level.getEntitiesOfClass(LivingEntity.class, victim.getBoundingBox().inflate(share.radius()),
				other -> other != victim && other.isAlive() && other.getType() == victim.getType());
		if (allies.isEmpty() || amount <= 0.0F) {
			return 0.0F;
		}
		float shared = amount * share.fraction();
		SHARING.set(true);
		try {
			for (LivingEntity ally : allies) {
				ally.hurtServer(level, level.damageSources().generic(), shared / allies.size());
			}
		} finally {
			SHARING.set(false);
		}
		return shared;
	}

	/**
	 * Tells if a projectile misses the mob.
	 */
	public static boolean dodges(LivingEntity entity, DamageSource source) {
		return source.is(DamageTypeTags.IS_PROJECTILE) && dodges(entity, source.getDirectEntity());
	}

	/**
	 * Returns true if the projectile misses the entity. The roll comes from the two entities, so each check of the
	 * same projectile gives the same answer, and a missed projectile goes through the entity.
	 */
	public static boolean dodges(LivingEntity entity, Entity projectile) {
		if (projectile == null) {
			return false;
		}
		long seed = projectile.getUUID().getLeastSignificantBits() ^ entity.getUUID().getMostSignificantBits();
		float roll = RandomSource.create(seed).nextFloat();
		return GeneEffects.of(entity).anyMatch(effect -> effect instanceof GeneEffect.DodgeProjectiles dodge
				&& test(entity, dodge.when()) && roll < dodge.chance());
	}

	/**
	 * Returns true if a block of glass touches the side of the entity. A climber cannot climb glass.
	 */
	public static boolean touchesGlass(LivingEntity entity) {
		AABB box = entity.getBoundingBox().inflate(0.1, -0.1, 0.1);
		for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ),
				BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
			var state = entity.level().getBlockState(pos);
			if (state.is(ConventionalBlockTags.GLASS_BLOCKS) || state.is(ConventionalBlockTags.GLASS_PANES)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Returns true if the mob fell apart and waits to stand up again.
	 */
	public static boolean collapsed(LivingEntity entity) {
		long until = entity.getAttachedOrElse(ModAttachments.STATE, BehaviorState.NONE).collapseUntil();
		return until >= 0L && entity.level().getGameTime() < until;
	}

	/**
	 * Lets a mob with the reassemble effect fall apart in place of its death, one time in its life. A weapon with
	 * Smite stops it.
	 *
	 * @return true if the mob does not die now
	 */
	public static boolean reassemble(LivingEntity entity, DamageSource source) {
		if (!(entity instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)
				|| mob.getAttachedOrElse(ModAttachments.REASSEMBLE_USED, false)
				|| hasEnchantment(source, Enchantments.SMITE)) {
			return false;
		}
		var reassemble = GeneEffects.of(mob).filter(GeneEffect.Reassemble.class::isInstance)
				.map(GeneEffect.Reassemble.class::cast).findFirst();
		if (reassemble.isEmpty()) {
			return false;
		}
		long until = level.getGameTime() + Math.round(reassemble.get().seconds() * 20.0F);
		mob.setHealth(1.0F);
		mob.setAttached(ModAttachments.REASSEMBLE_USED, true);
		mob.setAttached(ModAttachments.STATE, mob.getAttachedOrElse(ModAttachments.STATE, BehaviorState.NONE)
				.withCollapseUntil(until).withStunUntil(until));
		level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, Items.BONE),
				mob.getX(), mob.getY(0.5), mob.getZ(), 30, 0.3, 0.5, 0.3, 0.1);
		return true;
	}

	/**
	 * Returns true if the mob ignores this damage while it is down: only a weapon with Smite hurts it then.
	 */
	public static boolean protectedWhileDown(LivingEntity entity, DamageSource source) {
		return collapsed(entity) && !hasEnchantment(source, Enchantments.SMITE);
	}

	/**
	 * Saves a mob from a lethal hit one time in its life, if it has the undying effect.
	 *
	 * @return true if the mob survives
	 */
	public static boolean undying(LivingEntity entity) {
		var undying = GeneEffects.of(entity).filter(GeneEffect.Undying.class::isInstance)
				.map(GeneEffect.Undying.class::cast).findFirst();
		if (undying.isEmpty()) {
			return false;
		}
		long time = entity.level().getGameTime();
		if (undying.get().cooldownSeconds() > 0.0F) {
			Long last = entity.getAttached(ModAttachments.UNDYING_AT);
			if (last != null && time - last < undying.get().cooldownSeconds() * 20.0F) {
				return false;
			}
			entity.setAttached(ModAttachments.UNDYING_AT, time);
		} else if (entity.getAttachedOrElse(ModAttachments.UNDYING_USED, false)) {
			return false;
		}
		entity.setHealth(Math.min(undying.get().health(), entity.getMaxHealth()));
		entity.setAttached(ModAttachments.UNDYING_USED, true);
		if (undying.get().regenerationSeconds() > 0.0F) {
			entity.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION,
					Math.round(undying.get().regenerationSeconds() * 20.0F)));
		}
		if (entity.level() instanceof ServerLevel level) {
			level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
					entity.getX(), entity.getY(0.5), entity.getZ(), 30, 0.3, 0.5, 0.3, 0.05);
		}
		return true;
	}

	/**
	 * Tells if a status effect does not affect the mob.
	 */
	public static boolean immune(LivingEntity entity, MobEffectInstance instance) {
		// The Slowness of a hit with Bane of Arthropods comes in the tick of the hit.
		if (instance.getEffect().equals(net.minecraft.world.effect.MobEffects.SLOWNESS)
				&& entity.getAttachedOrElse(ModAttachments.BANE_HIT_TIME, Long.MIN_VALUE) == entity.level().getGameTime()) {
			return true;
		}
		return GeneEffects.of(entity).anyMatch(effect -> effect instanceof GeneEffect.EffectImmunity immunity
				&& immunity.effects().contains(instance.getEffect()));
	}

	/**
	 * Returns a heal after the heal multipliers of the mob.
	 */
	public static float healAmount(LivingEntity entity, float amount) {
		float result = amount;
		for (GeneEffect effect : GeneEffects.of(entity).toList()) {
			if (effect instanceof GeneEffect.HealMultiplier multiplier) {
				result *= multiplier.multiplier();
			}
		}
		return result;
	}

	/**
	 * Gives the same heal to the mobs of the same species near a mob with shared healing.
	 */
	public static void shareHealing(LivingEntity entity, float amount) {
		if (SHARING.get() || amount <= 0.0F || !(entity.level() instanceof ServerLevel level)) {
			return;
		}
		for (GeneEffect effect : GeneEffects.of(entity).toList()) {
			if (effect instanceof GeneEffect.ShareHealing share) {
				SHARING.set(true);
				try {
					for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class,
							entity.getBoundingBox().inflate(share.radius()),
							other -> other != entity && other.isAlive() && other.getType() == entity.getType())) {
						ally.heal(amount);
					}
				} finally {
					SHARING.set(false);
				}
			}
		}
	}
}
