package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.definition.Pressure;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModGameRules;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The parasites. A parasite is a state of a mob: the kind of parasite, or none. A mob with a parasite has 20% less
 * maximum health, moves 10% slower, shows specks, and twitches. Each minute, a parasite can jump to a mob of the same
 * species in 4 blocks, and a dense group of one species can catch a new one. A milk bucket cures a mob.
 */
public final class Parasites {
	/** The ticks between two jumps and between two checks of the dense groups. */
	public static final int INTERVAL = 1200;
	/** The radius of a jump, in blocks. */
	public static final double JUMP_RADIUS = 4.0;
	/** The chance of a jump. */
	public static final float JUMP_CHANCE = 0.033F;
	/** The chance of a jump in a crowd. */
	public static final float CROWD_JUMP_CHANCE = 0.1F;
	/** The mobs of the species in {@link #GROUP_RADIUS} blocks, the host too, that make a crowd. */
	public static final int CROWD = 8;
	/** The radius of a crowd and of a dense group, in blocks. */
	public static final double GROUP_RADIUS = 8.0;
	/** The mobs of one species in {@link #GROUP_RADIUS} blocks that make a dense group. */
	public static final int DENSE = 12;
	/** The chance that a dense group with no parasite catches one. */
	public static final float NEW_CHANCE = 0.05F;
	/** The divisor of the catch chance for each counter gene of the mob, for 2 genes at most. */
	public static final float COUNTER_DIVISOR = 8.0F;
	/** The ticks after which a mob with a counter gene loses its parasite. */
	public static final long COUNTER_CURE_TICKS = 24000L;
	/** A mob that loses a parasite cannot catch any parasite for this many ticks: one in-game day. */
	public static final long IMMUNE_TICKS = 24000L;
	/** The change of the maximum health. */
	public static final double HEALTH = -0.2;
	/** The change of the speeds. */
	public static final double SPEED = -0.1;
	/** The ticks of a twitch. */
	public static final int TWITCH_TICKS = 10;
	/** The mean ticks between two twitches. */
	public static final int TWITCH_EVERY = 600;

	private static final Identifier MODIFIER = OriginOfSpawns.id("parasite");
	private static final ResourceKey<Pressure> PARASITE = ResourceKey.create(ModRegistries.PRESSURE,
			OriginOfSpawns.id("parasite"));

	/**
	 * The kinds of parasite. Each species with a pool has one kind.
	 */
	public enum Kind implements StringRepresentable {
		WARBLE_FLY("armadillo", "camel", "cat", "cow", "fox", "goat", "horse", "llama", "panda", "pig", "polar_bear",
				"rabbit", "ravager", "sheep", "sniffer", "wolf"),
		FEATHER_LOUSE("allay", "bat", "chicken", "parrot"),
		GILL_FLUKE("axolotl", "cod", "dolphin", "frog", "guardian", "nautilus", "pufferfish", "salmon", "squid",
				"tropical_fish", "turtle"),
		GRAVE_WORM("bogged", "camel_husk", "drowned", "husk", "parched", "phantom", "skeleton", "skeleton_horse", "stray",
				"wither_skeleton", "zoglin", "zombie", "zombie_horse", "zombie_nautilus", "zombified_piglin"),
		SPORE_BLIGHT("bee", "cave_spider", "endermite", "silverfish", "spider"),
		EMBER_TICK("blaze", "ghast", "hoglin", "magma_cube", "piglin", "piglin_brute", "strider"),
		VOID_LOUSE("enderman", "shulker"),
		AGUE("evoker", "pillager", "villager", "vindicator", "witch"),
		ROT_MOLD("creaking", "creeper", "slime", "sulfur_cube"),
		RUST_BLOOM("breeze", "iron_golem");

		public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
		private static final Map<String, Kind> BY_HOST = new HashMap<>();

		static {
			for (Kind kind : values()) {
				for (String host : kind.hosts) {
					BY_HOST.put(host, kind);
				}
			}
		}

		private final List<String> hosts;
		private final TagKey<EntityType<?>> tag;

		Kind(String... hosts) {
			this.hosts = List.of(hosts);
			this.tag = TagKey.create(Registries.ENTITY_TYPE, OriginOfSpawns.id("parasite/" + name().toLowerCase(Locale.ROOT)));
		}

		public List<String> hosts() {
			return hosts;
		}

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}

		/**
		 * Returns the entity type tag that gives this kind to more species, such as the mobs of another mod:
		 * {@code originofspawns:parasite/<kind>}.
		 */
		public TagKey<EntityType<?>> tag() {
			return tag;
		}

		/**
		 * Returns the kind of parasite of a species, if it has one. A species of the game has its kind in the code. A
		 * data pack gives a kind to another species with the tag of the kind. The first tag in the order of the kinds
		 * wins.
		 */
		public static Optional<Kind> of(EntityType<?> type) {
			Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
			if (id.getNamespace().equals("minecraft") && BY_HOST.containsKey(id.getPath())) {
				return Optional.of(BY_HOST.get(id.getPath()));
			}
			for (Kind kind : values()) {
				if (type.builtInRegistryHolder().is(kind.tag)) {
					return Optional.of(kind);
				}
			}
			return Optional.empty();
		}
	}

	/**
	 * The parasite of a mob: its kind and the game time when the mob caught it.
	 */
	public record State(Kind kind, long since) {
		public static final Codec<State> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Kind.CODEC.fieldOf("kind").forGetter(State::kind),
				Codec.LONG.optionalFieldOf("since", 0L).forGetter(State::since)
		).apply(instance, State::new));

		public static final StreamCodec<RegistryFriendlyByteBuf, State> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.idMapper(index -> Kind.values()[index], Kind::ordinal).cast(), State::kind,
				ByteBufCodecs.VAR_LONG.cast(), State::since,
				State::new);
	}

	private Parasites() {
	}

	/**
	 * Registers the cure with a milk bucket and the check of the dense groups.
	 */
	public static void register() {
		net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (level instanceof ServerLevel server && entity instanceof Mob mob) {
				return cureWithMilk(player, mob, hand, server);
			}
			return InteractionResult.PASS;
		});
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (level.getGameTime() % INTERVAL == 0L) {
				checkDenseGroups(level);
			}
		});
	}

	public static boolean enabled(ServerLevel level) {
		return level.getGameRules().get(ModGameRules.PARASITES);
	}

	public static Optional<Kind> kindOf(LivingEntity entity) {
		State state = entity.getAttached(ModAttachments.PARASITE);
		return state == null ? Optional.empty() : Optional.of(state.kind());
	}

	public static boolean has(LivingEntity entity) {
		return entity.hasAttached(ModAttachments.PARASITE);
	}

	/**
	 * Returns how many genes of the mob counter the parasite pressure, at most 2.
	 */
	public static int counterGenes(Mob mob) {
		CarriedGenes carried = mob.getAttached(ModAttachments.GENES);
		if (carried == null) {
			return 0;
		}
		Registry<Gene> genes = mob.level().registryAccess().lookupOrThrow(ModRegistries.GENE);
		int count = 0;
		for (Identifier id : carried.genes()) {
			Gene gene = genes.getValue(id);
			if (gene != null && gene.counters(PARASITE)) {
				count++;
			}
		}
		return Math.min(count, 2);
	}

	/**
	 * Returns the chance that the mob catches a parasite: the base chance, divided by {@link #COUNTER_DIVISOR} for each
	 * counter gene.
	 */
	public static float catchChance(Mob mob, float base) {
		return base / (float) Math.pow(COUNTER_DIVISOR, counterGenes(mob));
	}

	/**
	 * Gives the mob a parasite of its kind. A mob of a species with no kind, with a parasite now, or immune, does not
	 * catch one.
	 *
	 * @return true if the mob caught the parasite
	 */
	public static boolean infect(Mob mob, ServerLevel level) {
		Optional<Kind> kind = Kind.of(mob.getType());
		if (kind.isEmpty() || has(mob) || !mob.isAlive() || immune(mob)) {
			return false;
		}
		mob.setAttached(ModAttachments.PARASITE, new State(kind.get(), level.getGameTime()));
		modify(mob, Attributes.MAX_HEALTH, HEALTH);
		modify(mob, Attributes.MOVEMENT_SPEED, SPEED);
		modify(mob, Attributes.FLYING_SPEED, SPEED);
		modify(mob, Attributes.WATER_MOVEMENT_EFFICIENCY, SPEED);
		if (kind.get() == Kind.FEATHER_LOUSE && mob instanceof net.minecraft.world.entity.animal.allay.Allay) {
			// An allay with Feather Louse moves items 25% slower in all.
			modify(mob, Attributes.FLYING_SPEED, ALLAY_SPEED, ALLAY_MODIFIER);
			modify(mob, Attributes.MOVEMENT_SPEED, ALLAY_SPEED, ALLAY_MODIFIER);
		}
		if (mob.getHealth() > mob.getMaxHealth()) {
			mob.setHealth(mob.getMaxHealth());
		}
		return true;
	}

	/**
	 * Returns true while the mob cannot catch a parasite, after it lost one.
	 */
	public static boolean immune(Mob mob) {
		return mob.level().getGameTime() < mob.getAttachedOrElse(ModAttachments.PARASITE_IMMUNE_UNTIL, Long.MIN_VALUE);
	}

	/**
	 * Removes the parasite of the mob. The mob cannot catch a parasite for {@link #IMMUNE_TICKS}.
	 */
	public static void cure(Mob mob) {
		if (!has(mob)) {
			return;
		}
		mob.removeAttached(ModAttachments.PARASITE);
		mob.setAttached(ModAttachments.PARASITE_IMMUNE_UNTIL, mob.level().getGameTime() + IMMUNE_TICKS);
		for (Holder<Attribute> attribute : List.of(Attributes.MAX_HEALTH, Attributes.MOVEMENT_SPEED, Attributes.FLYING_SPEED,
				Attributes.WATER_MOVEMENT_EFFICIENCY)) {
			AttributeInstance instance = mob.getAttribute(attribute);
			if (instance != null) {
				instance.removeModifier(MODIFIER);
				instance.removeModifier(ALLAY_MODIFIER);
			}
		}
	}

	private static void modify(Mob mob, Holder<Attribute> attribute, double amount) {
		modify(mob, attribute, amount, MODIFIER);
	}

	private static void modify(Mob mob, Holder<Attribute> attribute, double amount, Identifier id) {
		AttributeInstance instance = mob.getAttribute(attribute);
		if (instance != null && !instance.hasModifier(id)) {
			instance.addPermanentModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}
	}

	/** The extra speed change of an allay with Feather Louse: with the base 10%, it is 25% slower. */
	public static final double ALLAY_SPEED = -1.0 + 0.75 / 0.9;
	private static final Identifier ALLAY_MODIFIER = OriginOfSpawns.id("parasite_kind");

	/**
	 * Cures the mob when the player uses a milk bucket on it. The player gets an empty bucket, unless it is in creative
	 * mode.
	 */
	public static InteractionResult cureWithMilk(Player player, Mob mob, InteractionHand hand, ServerLevel level) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(Items.MILK_BUCKET) || !has(mob)) {
			return InteractionResult.PASS;
		}
		if (player instanceof net.minecraft.server.level.ServerPlayer server) {
			see(server, mob);
			server.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.originofspawns.parasite.cured"));
		}
		cure(mob);
		level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.COW_MILK, SoundSource.NEUTRAL, 1.0F, 1.0F);
		level.sendParticles(ParticleTypes.WHITE_ASH, mob.getX(), mob.getY() + mob.getBbHeight() / 2.0, mob.getZ(), 12,
				mob.getBbWidth() / 2.0, mob.getBbHeight() / 2.0, mob.getBbWidth() / 2.0, 0.02);
		if (!player.getAbilities().instabuild) {
			player.setItemInHand(hand, new ItemStack(Items.BUCKET));
		}
		return InteractionResult.SUCCESS;
	}

	/**
	 * Records that the player saw the parasite of the mob. The first sight of a kind shows a line on the action bar.
	 *
	 * @return true if the player had not seen the kind on this host
	 */
	public static boolean see(net.minecraft.server.level.ServerPlayer player, Mob mob) {
		Optional<Kind> kind = kindOf(mob);
		if (kind.isEmpty()) {
			return false;
		}
		String host = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath();
		Map<String, List<String>> seen = new HashMap<>(player.getAttachedOrElse(ModAttachments.PARASITES_SEEN, Map.of()));
		List<String> hosts = new ArrayList<>(seen.getOrDefault(kind.get().getSerializedName(), List.of()));
		if (hosts.contains(host)) {
			return false;
		}
		if (hosts.isEmpty()) {
			player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable(
					"message.originofspawns.parasite.first_seen", mob.getType().getDescription()));
		}
		hosts.add(host);
		seen.put(kind.get().getSerializedName(), List.copyOf(hosts));
		player.setAttached(ModAttachments.PARASITES_SEEN, Map.copyOf(seen));
		return true;
	}

	/**
	 * Ticks a mob with a parasite: the twitch, the jump each minute, the end after a day with a counter gene, and the
	 * effects of the kind.
	 */
	public static void tick(Mob mob, ServerLevel level) {
		State state = mob.getAttached(ModAttachments.PARASITE);
		if (state == null) {
			return;
		}
		long now = level.getGameTime();
		if (counterGenes(mob) > 0 && now - state.since() >= COUNTER_CURE_TICKS) {
			cure(mob);
			return;
		}
		if (mob.getRandom().nextInt(TWITCH_EVERY) == 0) {
			twitch(mob);
		}
		if ((mob.getId() + now) % INTERVAL == 0L) {
			jump(mob, level, mob.getRandom().nextFloat());
		}
		if (state.kind() == Kind.EMBER_TICK && mob.isInLava() && now % 100L == 0L) {
			mob.hurtServer(level, level.damageSources().generic(), 1.0F);
		}
		if (state.kind() == Kind.RUST_BLOOM && mob.isInWaterOrRain() && now % 20L == 0L) {
			mob.hurtServer(level, level.damageSources().drown(), RUST_DAMAGE);
		}
	}

	/** The damage that rust does each second to a wet host of Rust Bloom. */
	public static final float RUST_DAMAGE = 0.5F;

	private static void twitch(Mob mob) {
		float turn = (mob.getRandom().nextFloat() - 0.5F) * 40.0F;
		mob.setYHeadRot(mob.getYHeadRot() + turn);
		mob.setYRot(mob.getYRot() + turn / 2.0F);
		mob.hurtTime = TWITCH_TICKS;
	}

	/**
	 * Rolls one jump of the parasite of the host to one random mob of the same species in 4 blocks with no parasite.
	 *
	 * @param roll the random value of the roll, from 0 to 1
	 * @return the mob that caught the parasite, or null
	 */
	public static Mob jump(Mob host, ServerLevel level, float roll) {
		if (!enabled(level)) {
			return null;
		}
		int near = level.getEntities(host.getType(), host.getBoundingBox().inflate(GROUP_RADIUS), Mob.class::isInstance).size();
		float chance = near >= CROWD ? CROWD_JUMP_CHANCE : JUMP_CHANCE;
		List<Mob> targets = new ArrayList<>();
		for (var entity : level.getEntities(host.getType(), host.getBoundingBox().inflate(JUMP_RADIUS),
				other -> other != host && other instanceof Mob mob && mob.isAlive() && !has(mob))) {
			targets.add((Mob) entity);
		}
		if (targets.isEmpty()) {
			return null;
		}
		Mob target = targets.get(host.getRandom().nextInt(targets.size()));
		return roll < catchChance(target, chance) && infect(target, level) ? target : null;
	}

	/**
	 * Checks the dense groups of the level: a group of 12 or more mobs of one species in 8 blocks with no parasite gets
	 * one in a random member, with a chance of 5%.
	 *
	 * @return the mobs that caught a parasite
	 */
	public static List<Mob> checkDenseGroups(ServerLevel level) {
		List<Mob> caught = new ArrayList<>();
		if (!enabled(level)) {
			return caught;
		}
		Set<Mob> seen = new HashSet<>();
		List<Mob> mobs = new ArrayList<>();
		level.getAllEntities().forEach(entity -> {
			if (entity instanceof Mob mob && mob.isAlive() && Kind.of(mob.getType()).isPresent()) {
				mobs.add(mob);
			}
		});
		for (Mob mob : mobs) {
			if (seen.contains(mob)) {
				continue;
			}
			List<Mob> group = new ArrayList<>();
			for (var entity : level.getEntities(mob.getType(), mob.getBoundingBox().inflate(GROUP_RADIUS),
					other -> other instanceof Mob each && each.isAlive())) {
				group.add((Mob) entity);
			}
			seen.addAll(group);
			if (group.size() < DENSE || group.stream().anyMatch(Parasites::has)) {
				continue;
			}
			Mob member = group.get(level.getRandom().nextInt(group.size()));
			if (level.getRandom().nextFloat() < catchChance(member, NEW_CHANCE) && infect(member, level)) {
				caught.add(member);
			}
		}
		return caught;
	}

	/**
	 * Cures the parasite of one mob of another species in the radius, the nearest first.
	 *
	 * @return the mob that the cure acted on, or null
	 */
	public static Mob cureNear(Mob healer, ServerLevel level, double radius) {
		Mob patient = level.getEntitiesOfClass(Mob.class, healer.getBoundingBox().inflate(radius),
				other -> other.getType() != healer.getType() && has(other)).stream()
				.min(java.util.Comparator.comparingDouble(other -> other.distanceToSqr(healer))).orElse(null);
		if (patient != null) {
			cure(patient);
			level.sendParticles(ParticleTypes.WHITE_ASH, patient.getX(), patient.getY() + patient.getBbHeight() / 2.0,
					patient.getZ(), 8, patient.getBbWidth() / 2.0, patient.getBbHeight() / 2.0, patient.getBbWidth() / 2.0, 0.02);
		}
		return patient;
	}

	/**
	 * At the death of a host of Spore Blight, the parasite jumps to one mob of the species in 4 blocks.
	 */
	public static void onDeath(Mob mob, ServerLevel level) {
		if (kindOf(mob).filter(kind -> kind == Kind.SPORE_BLIGHT).isEmpty() || !enabled(level)) {
			return;
		}
		level.getEntities(mob.getType(), mob.getBoundingBox().inflate(JUMP_RADIUS),
				other -> other != mob && other instanceof Mob each && each.isAlive() && !has(each)).stream()
				.findFirst().ifPresent(other -> infect((Mob) other, level));
	}

	/**
	 * Returns true if the parasite of the mob takes one item of its main drop: Warble Fly, Rot Mold, and Rust Bloom on an
	 * iron golem.
	 */
	public static boolean takesMainDrop(LivingEntity entity) {
		return kindOf(entity).map(kind -> kind == Kind.WARBLE_FLY || kind == Kind.ROT_MOLD
				|| kind == Kind.RUST_BLOOM && entity instanceof net.minecraft.world.entity.animal.golem.IronGolem).orElse(false);
	}

	/**
	 * Takes one item of the main drop: the first stack of the drops.
	 */
	public static void takeMainDrop(LivingEntity entity, List<ItemStack> drops) {
		if (takesMainDrop(entity) && !drops.isEmpty() && !drops.getFirst().isEmpty()) {
			drops.getFirst().shrink(1);
			if (drops.getFirst().isEmpty()) {
				drops.removeFirst();
			}
		}
	}

	/**
	 * Returns the multiplier of the egg time of a chicken: 2 with Feather Louse.
	 */
	public static int eggTime(LivingEntity entity, int ticks) {
		return kindOf(entity).filter(kind -> kind == Kind.FEATHER_LOUSE).isPresent() ? ticks * 2 : ticks;
	}

	/**
	 * Returns the fuse of a creeper: 10 ticks longer with Rot Mold.
	 */
	public static int fuseTicks(LivingEntity entity, int ticks) {
		return kindOf(entity).filter(kind -> kind == Kind.ROT_MOLD).isPresent() ? ticks + 10 : ticks;
	}

	/**
	 * Returns true if a teleport of the mob fails: Void Louse, with a chance of 25%.
	 */
	public static boolean teleportFails(LivingEntity entity) {
		return kindOf(entity).filter(kind -> kind == Kind.VOID_LOUSE).isPresent() && entity.getRandom().nextFloat() < 0.25F;
	}

	/**
	 * Returns the ticks of a cast or a crossbow load of an illager: 10% longer with Ague.
	 */
	public static int castTicks(LivingEntity entity, int ticks) {
		return kindOf(entity).filter(kind -> kind == Kind.AGUE).isPresent() ? Math.round(ticks * AGUE_SLOWER) : ticks;
	}

	/** The multiplier of the cast and the shot times of an illager with Ague. */
	public static final float AGUE_SLOWER = 1.1F;

	/**
	 * Returns the random roll of the sun burn of an undead mob: half as large with Grave Worm, so that the sun sets it on
	 * fire 2 times sooner on the mean. The vanilla roll sets a mob on fire after about 1 second in the sun.
	 */
	public static float sunRoll(LivingEntity entity, float roll) {
		return kindOf(entity).filter(kind -> kind == Kind.GRAVE_WORM).isPresent() ? roll * 0.5F : roll;
	}

	/**
	 * Returns true if a parrot dances: not with Feather Louse.
	 */
	public static boolean dances(LivingEntity entity) {
		return kindOf(entity).filter(kind -> kind == Kind.FEATHER_LOUSE).isEmpty();
	}

	/**
	 * Returns the restocks of a villager: 1 less with Ague, at least 0.
	 */
	public static int restocks(LivingEntity entity, int restocks) {
		return kindOf(entity).filter(kind -> kind == Kind.AGUE).isPresent() ? Math.max(0, restocks - 1) : restocks;
	}

	/**
	 * Returns the air that a water mob keeps out of water after one tick: with Gill Fluke, it loses 1 more.
	 */
	public static int dryAir(LivingEntity entity, int air) {
		return kindOf(entity).filter(kind -> kind == Kind.GILL_FLUKE).isPresent() ? air - 1 : air;
	}
}
