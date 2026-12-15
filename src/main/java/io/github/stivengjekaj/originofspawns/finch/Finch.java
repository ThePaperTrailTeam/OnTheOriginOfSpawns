package io.github.stivengjekaj.originofspawns.finch;

import java.util.List;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.registry.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * The finch: a small passive bird. Its beak is its one gene. A finch in a place that its beak does not fit is hungry:
 * it needs one more seed to breed, it takes more damage from the cold, and a wild hungry finch can die of hunger at
 * dawn.
 */
public class Finch extends Animal {
	/** The blocks that a flock spawns on: grass blocks, sand, red sand, and leaves. */
	public static final TagKey<net.minecraft.world.level.block.Block> SPAWNABLE_ON = TagKey.create(Registries.BLOCK,
			OriginOfSpawns.id("finch_spawnable_on"));
	/** The biomes where flocks spawn. */
	public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWN_BIOMES = TagKey.create(Registries.BIOME,
			OriginOfSpawns.id("spawns_finch"));

	/**
	 * Returns true when a finch can spawn at the place: on a block of {@link #SPAWNABLE_ON}, at light 9 or more.
	 */
	public static boolean checkFinchSpawnRules(EntityType<Finch> type, net.minecraft.world.level.LevelAccessor level,
			EntitySpawnReason reason, BlockPos pos, net.minecraft.util.RandomSource random) {
		return level.getBlockState(pos.below()).is(SPAWNABLE_ON) && isBrightEnoughToSpawn(level, pos);
	}

	/** The seeds that a finch eats: wheat, melon, pumpkin, beetroot, and torchflower seeds, and pitcher pods. */
	public static final TagKey<Item> SEEDS = TagKey.create(Registries.ITEM, OriginOfSpawns.id("finch_seeds"));
	/** A seed from a player feeds the finch for this many ticks: 5 minutes. */
	public static final int FED_TICKS = 6000;
	/** At each dawn, a wild hungry finch dies of hunger with this chance. */
	public static final float HUNGER_DEATH_CHANCE = 0.1F;
	/** A baby takes a beak from the pool of its place with this chance. */
	public static final float MUTATION_CHANCE = 0.05F;
	/** A finch that spawns rolls its beak again this many times when the beak does not fit the place. */
	public static final int SPAWN_TRIES = 3;
	/** A hungry finch takes this many times the damage of the cold. */
	public static final float COLD_DAMAGE = 1.5F;

	private static final EntityDataAccessor<Integer> DATA_BEAK = SynchedEntityData.defineId(Finch.class,
			EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(Finch.class,
			EntityDataSerializers.INT);

	public float flap;
	public float flapSpeed;
	public float oFlapSpeed;
	public float oFlap;
	private float flapping = 1.0F;
	private long fedUntil = Long.MIN_VALUE;
	private int seedsEaten;
	private int seedsNeeded;
	private boolean bred;
	private @Nullable Finch leader;
	private @Nullable Vec3 fleeFrom;
	private long fleeUntil;
	private boolean settled;
	private long lastDrop = Long.MIN_VALUE / 2;
	private long lastEat = Long.MIN_VALUE / 2;
	private long lastPeck = Long.MIN_VALUE / 2;
	/** A flock flees for this many ticks after an alarm. */
	public static final int FLEE_TICKS = 60;

	public Finch(EntityType<? extends Finch> type, Level level) {
		super(type, level);
		this.moveControl = new FlyingMoveControl<>(this, 10, false);
		this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, -1.0F);
		this.setPathfindingMalus(PathType.FIRE, -1.0F);
		this.setPathfindingMalus(PathType.WATER, -1.0F);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.FloatGoal(this));
		this.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.PanicGoal(this, 1.25));
		this.goalSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new net.minecraft.world.entity.ai.goal.TemptGoal(this, 1.0,
				stack -> stack.is(SEEDS), false, 2.0));
		this.goalSelector.addGoal(1, new FinchGoals.Flee(this));
		this.goalSelector.addGoal(4, new net.minecraft.world.entity.ai.goal.FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(5, new FinchGoals.FollowLeader(this));
		this.goalSelector.addGoal(6, new FinchGoals.Perch(this));
		this.goalSelector.addGoal(7, new net.minecraft.world.entity.ai.goal.LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(8, new net.minecraft.world.entity.ai.goal.RandomLookAroundGoal(this));
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, 4.0)
				.add(Attributes.FLYING_SPEED, 0.4F)
				.add(Attributes.MOVEMENT_SPEED, 0.2F)
				.add(Attributes.ATTACK_DAMAGE, 1.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_BEAK, Beak.GROUND.ordinal());
		entityData.define(DATA_COLOR, FeatherColor.BROWN.ordinal());
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
		navigation.setCanOpenDoors(false);
		navigation.setCanFloat(true);
		return navigation;
	}

	public Beak beak() {
		return Beak.values()[Mth.clamp(this.entityData.get(DATA_BEAK), 0, Beak.values().length - 1)];
	}

	public void setBeak(Beak beak) {
		this.entityData.set(DATA_BEAK, beak.ordinal());
		if (!level().isClientSide()) {
			FinchBeaks.applyModifiers(this);
		}
	}

	public long lastDrop() {
		return lastDrop;
	}

	public void setLastDrop(long time) {
		lastDrop = time;
	}

	public long lastEat() {
		return lastEat;
	}

	public void setLastEat(long time) {
		lastEat = time;
	}

	public long lastPeck() {
		return lastPeck;
	}

	public void setLastPeck(long time) {
		lastPeck = time;
	}

	public FeatherColor color() {
		return FeatherColor.byId(this.entityData.get(DATA_COLOR));
	}

	public void setColor(FeatherColor color) {
		this.entityData.set(DATA_COLOR, color.ordinal());
	}

	/**
	 * Returns true for a finch that a player bred. It does not die of hunger, and its death does not count.
	 */
	public boolean bred() {
		return bred;
	}

	public void setBred(boolean bred) {
		this.bred = bred;
	}

	/**
	 * Returns the finch that this finch follows, or null for a leader or a finch alone.
	 */
	public @Nullable Finch leader() {
		return leader;
	}

	public void setLeader(@Nullable Finch leader) {
		this.leader = leader == this ? null : leader;
	}

	/**
	 * Returns the leader of the flock: the leader of this finch, or this finch when it leads.
	 */
	public Finch flockLeader() {
		Finch current = this;
		for (int step = 0; step < 8 && current.leader != null; step++) {
			current = current.leader;
		}
		return current;
	}

	/**
	 * Makes the finch flee from the place for {@link #FLEE_TICKS}.
	 */
	public void alarm(Vec3 from) {
		fleeFrom = from;
		fleeUntil = level().getGameTime() + FLEE_TICKS;
	}

	public @Nullable Vec3 fleeFrom() {
		return fleeFrom;
	}

	/**
	 * Returns true at night: the flock perches close together and does not move.
	 */
	public boolean perching() {
		return level().isDarkOutside();
	}

	public boolean settled() {
		return settled;
	}

	public void setSettled(boolean settled) {
		this.settled = settled;
	}

	/**
	 * Returns true while a seed from a player feeds the finch.
	 */
	public boolean fedBySeed() {
		return level().getGameTime() < fedUntil;
	}

	/**
	 * Returns true when the beak does not fit the place, and no seed feeds the finch.
	 */
	public boolean hungry() {
		if (!(level() instanceof ServerLevel server) || fedBySeed()) {
			return false;
		}
		return !FinchPlaces.fitting(server, blockPosition()).contains(beak());
	}

	/**
	 * Returns the seeds that the finch needs to breed now: the seeds of its beak, and one more when it is hungry.
	 */
	public int seedsToBreed() {
		return beak().seeds() + (hungry() ? 1 : 0);
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
			EntitySpawnReason spawnReason, @Nullable SpawnGroupData groupData) {
		ServerLevel server = level.getLevel();
		BlockPos pos = blockPosition();
		BeakShares pool = FinchPlaces.pool(server, pos);
		List<Beak> fitting = FinchPlaces.fitting(server, pos);
		Beak beak = pool.pick(getRandom());
		for (int roll = 0; roll < SPAWN_TRIES && !fitting.isEmpty() && !fitting.contains(beak); roll++) {
			beak = pool.pick(getRandom());
		}
		setBeak(beak);
		setColor(FeatherColor.pick(getRandom()));
		if (groupData instanceof FlockData flock) {
			setLeader(flock.leader);
		} else if (groupData == null) {
			groupData = new FlockData(this);
		}
		return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
	}

	@Override
	public boolean isFood(ItemStack itemStack) {
		return itemStack.is(SEEDS);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (isFood(stack) && getAge() == 0 && canFallInLove()) {
			if (level().isClientSide()) {
				return InteractionResult.CONSUME;
			}
			if (seedsEaten == 0) {
				seedsNeeded = seedsToBreed();
			}
			usePlayerItem(player, hand, stack);
			fedUntil = level().getGameTime() + FED_TICKS;
			seedsEaten++;
			if (seedsEaten >= seedsNeeded) {
				seedsEaten = 0;
				setInLove(player);
			}
			playEatingSound();
			return InteractionResult.SUCCESS_SERVER;
		}
		if (isFood(stack) && !level().isClientSide()) {
			fedUntil = level().getGameTime() + FED_TICKS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		Finch baby = ModEntities.FINCH.create(level, EntitySpawnReason.BREEDING);
		if (baby == null) {
			return null;
		}
		Finch other = partner instanceof Finch finch ? finch : this;
		Beak beak = getRandom().nextBoolean() ? beak() : other.beak();
		if (getRandom().nextFloat() < MUTATION_CHANCE) {
			beak = FinchPlaces.pool(level, blockPosition()).pick(getRandom());
		}
		baby.setBeak(beak);
		baby.setColor(getRandom().nextBoolean() ? color() : other.color());
		baby.setBred(true);
		return baby;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (FinchBeaks.ignores(this, source)) {
			return false;
		}
		if (source.is(DamageTypeTags.IS_FREEZING) && hungry()) {
			amount *= COLD_DAMAGE;
		}
		return super.hurtServer(level, source, amount);
	}

	@Override
	public void die(DamageSource source) {
		if (level() instanceof ServerLevel server && !isRemoved() && !dead) {
			countDeath(server, source);
		}
		super.die(source);
	}

	/**
	 * Counts the death of a hungry wild finch by hunger or by the cold for the beaks that fit the place.
	 *
	 * @return true if the death counted
	 */
	public boolean countDeath(ServerLevel level, DamageSource source) {
		boolean hungerOrCold = source.is(DamageTypeTags.IS_FREEZING)
				|| source.is(net.minecraft.world.damagesource.DamageTypes.STARVE);
		if (bred || !hungerOrCold || !hungry()) {
			return false;
		}
		BlockPos pos = blockPosition();
		List<Beak> fitting = FinchPlaces.fitting(level, pos);
		if (fitting.isEmpty()) {
			return false;
		}
		FinchPlaces.pool(level, pos).select(fitting, Evolution.speed(level) * FinchPlaces.speedMultiplier(level, pos));
		BeakPools.get(level.getServer()).changed();
		return true;
	}

	/**
	 * At dawn, each loaded wild hungry finch dies of hunger with a chance of {@link #HUNGER_DEATH_CHANCE}.
	 *
	 * @return the number of finches that died
	 */
	public static int dawn(MinecraftServer server) {
		int dead = 0;
		for (ServerLevel level : server.getAllLevels()) {
			for (Finch finch : level.getEntities(ModEntities.FINCH, finch -> finch.isAlive() && !finch.bred())) {
				if (finch.hungry() && finch.getRandom().nextFloat() < HUNGER_DEATH_CHANCE) {
					finch.hurtServer(level, level.damageSources().starve(), Float.MAX_VALUE);
					dead++;
				}
			}
		}
		return dead;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!level().isClientSide()) {
			if (fleeFrom != null && level().getGameTime() >= fleeUntil) {
				fleeFrom = null;
			}
			if (!perching()) {
				settled = false;
			}
			if ((tickCount + getId()) % 20 == 0 && level() instanceof ServerLevel server) {
				FinchFlock.join(this);
				FinchBeaks.everySecond(this, server);
			}
		}
		oFlap = flap;
		oFlapSpeed = flapSpeed;
		flapSpeed = Mth.clamp(flapSpeed + (!onGround() && !isPassenger() ? 4 : -1) * 0.3F, 0.0F, 1.0F);
		if (!onGround() && flapping < 1.0F) {
			flapping = 1.0F;
		}
		flapping *= 0.9F;
		Vec3 movement = getDeltaMovement();
		if (!onGround() && movement.y < 0.0) {
			setDeltaMovement(movement.multiply(1.0, 0.6, 1.0));
		}
		flap += flapping * 2.0F;
	}

	public boolean isFlying() {
		return !onGround();
	}

	@Override
	protected void checkFallDamage(double ya, boolean onGround, BlockState onState, BlockPos pos) {
	}

	@Override
	protected boolean omnidirectionalAirMover() {
		return true;
	}

	/**
	 * Names the finch by its beak, for example "Cactus Finch".
	 */
	@Override
	protected net.minecraft.network.chat.Component getTypeName() {
		return net.minecraft.network.chat.Component.translatable("finch.originofspawns." + beak().getSerializedName());
	}

	@Override
	public @Nullable SoundEvent getAmbientSound() {
		return SoundEvents.PARROT_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.PARROT_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.PARROT_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 1.6F;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.store("Beak", Beak.CODEC, beak());
		output.store("Color", FeatherColor.CODEC, color());
		output.putLong("FedUntil", fedUntil);
		output.putBoolean("Bred", bred);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		setBeak(input.read("Beak", Beak.CODEC).orElse(Beak.GROUND));
		setColor(input.read("Color", FeatherColor.CODEC).orElse(FeatherColor.BROWN));
		fedUntil = input.getLongOr("FedUntil", Long.MIN_VALUE);
		bred = input.getBooleanOr("Bred", false);
	}

	/**
	 * The spawn data of a flock: the first finch of a spawn group leads the others.
	 */
	public static class FlockData extends AgeableMob.AgeableMobGroupData {
		public final Finch leader;

		public FlockData(Finch leader) {
			super(false);
			this.leader = leader;
		}
	}
}
