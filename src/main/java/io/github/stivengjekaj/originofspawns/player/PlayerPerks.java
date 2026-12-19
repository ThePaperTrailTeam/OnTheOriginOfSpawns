package io.github.stivengjekaj.originofspawns.player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.definition.Perk;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The perks of a player: the slots, the XP cost, the pairs, and the effects of the perks that the gene effects of the
 * mobs do not cover.
 */
public final class PlayerPerks {
	/**
	 * The blocks that an empty hand with claws digs fast.
	 */
	public static final TagKey<Block> CLAW_DIGGABLE = TagKey.create(Registries.BLOCK, OriginOfSpawns.id("claw_diggable"));
	/**
	 * The foods with no bad effect for a player with a tough stomach.
	 */
	public static final TagKey<Item> TOUGH_STOMACH = TagKey.create(Registries.ITEM, OriginOfSpawns.id("tough_stomach"));
	/**
	 * The plants and the leaves that a player with the graze effect eats.
	 */
	public static final TagKey<Block> GRAZE = TagKey.create(Registries.BLOCK, OriginOfSpawns.id("graze"));

	/**
	 * The light level at the eyes of the player under which night eyes act, for the vanilla night vision time. A night
	 * vision of this length or less comes from the perk.
	 */
	private static final int NIGHT_VISION_TICKS = 260;
	/**
	 * The air that a player with sun air loss loses each second, after its time in the sun.
	 */
	private static final int SUN_AIR_PER_SECOND = 10;
	/**
	 * The time after an attack on a mimicked mob in which the mobs of the tag target the player again.
	 */
	private static final long MIMIC_PROVOKED_TICKS = 2400L;
	/**
	 * A game time far in the past. The difference to the game time now does not overflow.
	 */
	private static final long NEVER = -1_000_000_000L;
	/**
	 * The play time with a perk in a slot after which a Lamarck perk acts at its full strength: 2 hours.
	 */
	public static final long GROW_TICKS = 144_000L;
	/**
	 * The strength of a new Lamarck perk.
	 */
	public static final double START_STRENGTH = 0.25;
	/**
	 * The play time for which a parked perk keeps its growth: 1 hour.
	 */
	public static final long PARK_TICKS = 72_000L;
	/**
	 * The number of perks in a Darwin offer.
	 */
	public static final int OFFER_SIZE = 3;
	/**
	 * The XP levels of a new Darwin offer.
	 */
	public static final int REROLL_COST = 3;
	/**
	 * The raw meats and the cooked meats that give their food.
	 */
	private static final Map<Item, Item> COOKED = Map.of(
			Items.BEEF, Items.COOKED_BEEF,
			Items.PORKCHOP, Items.COOKED_PORKCHOP,
			Items.CHICKEN, Items.COOKED_CHICKEN,
			Items.MUTTON, Items.COOKED_MUTTON,
			Items.RABBIT, Items.COOKED_RABBIT,
			Items.COD, Items.COOKED_COD,
			Items.SALMON, Items.COOKED_SALMON);

	/**
	 * The item that a player eats now, while its consume effects act.
	 */
	public static final ThreadLocal<ItemStack> EATING = new ThreadLocal<>();

	private static final Map<UUID, State> STATES = new HashMap<>();

	private PlayerPerks() {
	}

	/**
	 * The result of a change of a slot.
	 */
	public enum Result {
		DONE,
		NO_SUCH_PERK,
		SLOT_CLOSED,
		ALREADY_IN_SLOT,
		FORBIDDEN_PAIR,
		NOT_ENOUGH_XP,
		NOT_OFFERED,
		/** A perk of the last tier, and the player has no complete species yet. */
		LOCKED
	}

	public static final Identifier NATURAL_PHILOSOPHER = OriginOfSpawns.id("natural_philosopher");
	public static final Identifier DESCENT_WITH_MODIFICATION = OriginOfSpawns.id("descent_with_modification");
	public static final Identifier SURVIVAL_OF_THE_FITTEST = OriginOfSpawns.id("survival_of_the_fittest");
	/** Descent with Modification makes each number of the gain of each other perk this much larger. */
	public static final double DESCENT_GAIN = 0.1;
	/** Descent with Modification makes each bad effect on the player this much longer. */
	public static final double DESCENT_COST = 0.1;
	/** Survival of the Fittest heals this much after a kill of a mob with a tier 3 family. */
	public static final float FITTEST_HEAL = 2.0F;
	/** Survival of the Fittest heals one time in this many ticks at most. */
	public static final long FITTEST_TICKS = 40L;

	/**
	 * Returns the strength of the perk in a slot of the player, or 0 when no slot holds it.
	 */
	public static double perkStrength(PlayerEvolution data, Identifier perk) {
		for (PlayerEvolution.Slot slot : data.slots) {
			if (slot.perk().filter(perk::equals).isPresent()) {
				return strength(data, slot);
			}
		}
		return 0.0;
	}

	/**
	 * Heals a player with Survival of the Fittest after a kill of a mob with a tier 3 family, one time each 2 seconds.
	 */
	public static void onKill(ServerPlayer player, LivingEntity victim) {
		if (perkStrength(PlayerEvolution.of(player), SURVIVAL_OF_THE_FITTEST) <= 0.0) {
			return;
		}
		var carried = victim.getAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.GENES);
		if (carried == null || carried.family().kind().firstTier() < 3) {
			return;
		}
		State state = state(player);
		long now = player.level().getGameTime();
		if (now - state.fittestHeal < FITTEST_TICKS) {
			return;
		}
		state.fittestHeal = now;
		player.heal((float) (FITTEST_HEAL * perkStrength(PlayerEvolution.of(player), SURVIVAL_OF_THE_FITTEST)));
	}

	/**
	 * The state of the perks of one player that does not need to be saved.
	 */
	private static final class State {
		boolean sunlit;
		int sunSeconds;
		long adrenalineTime = NEVER;
		boolean crashDone = true;
		Vec3 lastPosition;
		int stillSeconds;
		BlockPos light;
		long mimicProvoked = NEVER;
		int symbiosisSeconds;
		long fittestHeal = NEVER;
	}

	private static State state(Player player) {
		return STATES.computeIfAbsent(player.getUUID(), id -> new State());
	}

	/**
	 * Adds one source for each perk in a slot.
	 */
	static void addSources(Player player, PlayerEvolution data, RegistryAccess access, List<GeneEffects.Source> sources) {
		var perks = access.lookupOrThrow(ModRegistries.PERK);
		for (int index = 0; index < data.slots.size(); index++) {
			PlayerEvolution.Slot slot = data.slots.get(index);
			if (slot.perk().isEmpty()) {
				continue;
			}
			Perk perk = perks.getValue(slot.perk().get());
			if (perk == null) {
				continue;
			}
			double strength = strength(data, slot);
			// Descent with Modification makes the gain of each other perk 10% larger, after the Lamarck growth.
			double gain = slot.perk().get().equals(DESCENT_WITH_MODIFICATION) ? strength
					: strength * (1.0 + DESCENT_GAIN * perkStrength(data, DESCENT_WITH_MODIFICATION));
			List<GeneEffect> effects = new ArrayList<>();
			perk.gains().forEach(effect -> effects.add(gain == 1.0 ? effect : effect.scaled(gain)));
			perk.costs().forEach(effect -> effects.add(strength >= 1.0 ? effect : effect.scaled(strength)));
			sources.add(new GeneEffects.Source("player/perk/" + index, effects));
		}
	}

	/**
	 * Returns the strength of a perk in a slot, from 0 to 1. The Lamarck school changes it.
	 */
	public static double strength(PlayerEvolution data, PlayerEvolution.Slot slot) {
		if (data.school.orElse(null) != PlayerEvolution.School.LAMARCK) {
			return 1.0;
		}
		return START_STRENGTH + (1.0 - START_STRENGTH) * Math.min(1.0, (double) slot.growth() / GROW_TICKS);
	}

	private static boolean darwin(PlayerEvolution data) {
		return data.school.orElse(null) == PlayerEvolution.School.DARWIN;
	}

	/**
	 * Returns the key of the Darwin offer of a perk slot: the number of the slot, from 2 to 8.
	 */
	public static String offerKey(int index) {
		return String.valueOf(index + 2);
	}

	/**
	 * Returns true if the perk slot is open. The perk slots are the gene slots 2 to 8, with the indexes 0 to 6. The
	 * field {@code openSlots} counts the open perk slots.
	 */
	public static boolean isOpen(PlayerEvolution data, int index) {
		return index >= 0 && index < PlayerEvolution.PERK_SLOTS && index < data.openSlots;
	}

	/**
	 * Puts a perk in a slot. The perk in the slot before leaves it. The player pays the XP cost of the perk, unless it
	 * has the Lamarck school or is in creative mode.
	 */
	public static Result put(ServerPlayer player, int index, Identifier id) {
		PlayerEvolution data = PlayerEvolution.of(player);
		Perk perk = player.level().registryAccess().lookupOrThrow(ModRegistries.PERK).getValue(id);
		if (perk == null) {
			return Result.NO_SUCH_PERK;
		}
		if (!isOpen(data, index)) {
			return Result.SLOT_CLOSED;
		}
		if (perk.lastTier() && !SpeciesCompletion.lastTierOpen(data)) {
			return Result.LOCKED;
		}
		Result check = check(player, data, index, id, perk);
		if (check != Result.DONE) {
			return check;
		}
		// The Darwin offers never hold a perk of the last tier. The player picks it from the list of the last tier.
		if (darwin(data) && !perk.lastTier() && !data.offers.getOrDefault(offerKey(index), List.of()).contains(id)) {
			return Result.NOT_OFFERED;
		}
		int cost = xpCost(player, data, perk);
		if (player.experienceLevel < cost) {
			return Result.NOT_ENOUGH_XP;
		}
		if (cost > 0) {
			player.giveExperienceLevels(-cost);
		}
		// The slot keeps the offer of the pick. A pick with no open offer, of the last tier, keeps the offer before it.
		List<Identifier> offer = data.offers.getOrDefault(offerKey(index), data.slots.get(index).offer());
		removeAt(player, data, index);
		long growth = 0L;
		for (PlayerEvolution.Parked parked : List.copyOf(data.parked)) {
			if (parked.perk().equals(id)) {
				data.parked.remove(parked);
				if (data.playTicks - parked.since() <= PARK_TICKS) {
					growth = parked.growth();
				}
			}
		}
		data.slots.set(index, new PlayerEvolution.Slot(Optional.of(id), growth, offer));
		data.offers.remove(offerKey(index));
		data.dirty = true;
		data.save(player);
		PlayerEffects.refreshAttributes(player);
		return Result.DONE;
	}

	/**
	 * Returns {@link Result#DONE} if the perk can go in the slot: it is not in another slot, and no perk in another slot
	 * forms a forbidden pair with it.
	 */
	public static Result check(Player player, PlayerEvolution data, int index, Identifier id, Perk perk) {
		var perks = player.level().registryAccess().lookupOrThrow(ModRegistries.PERK);
		for (int other = 0; other < data.slots.size(); other++) {
			Optional<Identifier> otherId = data.slots.get(other).perk();
			if (other == index || otherId.isEmpty()) {
				continue;
			}
			if (otherId.get().equals(id)) {
				return Result.ALREADY_IN_SLOT;
			}
			if (forbids(perk, otherId.get()) || forbids(perks.getValue(otherId.get()), id)) {
				return Result.FORBIDDEN_PAIR;
			}
		}
		return Result.DONE;
	}

	private static boolean forbids(Perk perk, Identifier other) {
		return perk != null && perk.incompatibleWith().stream().anyMatch(key -> key.identifier().equals(other));
	}

	/**
	 * Returns the XP levels that the player pays to put the perk in a slot.
	 */
	public static int xpCost(Player player, PlayerEvolution data, Perk perk) {
		if (player.getAbilities().instabuild || data.school.orElse(null) == PlayerEvolution.School.LAMARCK) {
			return 0;
		}
		return perk.xpCost();
	}

	/**
	 * Takes the perk out of a slot. This costs nothing. A Darwin slot gets the offer of the perk again, not a new one.
	 */
	public static void remove(ServerPlayer player, int index) {
		PlayerEvolution data = PlayerEvolution.of(player);
		List<Identifier> offer = data.slots.get(index).offer();
		removeAt(player, data, index);
		if (darwin(data) && !offer.isEmpty()) {
			data.offers.putIfAbsent(offerKey(index), offer);
		}
		data.dirty = true;
		ensureOffers(player, data);
		data.save(player);
		PlayerEffects.refreshAttributes(player);
	}

	private static void removeAt(ServerPlayer player, PlayerEvolution data, int index) {
		PlayerEvolution.Slot slot = data.slots.get(index);
		slot.perk().ifPresent(perk -> {
			data.parked.removeIf(parked -> parked.perk().equals(perk));
			data.parked.add(new PlayerEvolution.Parked(perk, slot.growth(), data.playTicks));
		});
		data.slots.set(index, PlayerEvolution.Slot.EMPTY);
		if (slot.perk().isPresent()) {
			removeLight(player, state(player));
		}
	}

	/**
	 * Gives each open, empty slot of a Darwin player an offer of 3 random perks, if it has none. An offer stays until
	 * the player picks.
	 */
	public static void ensureOffers(Player player, PlayerEvolution data) {
		if (!darwin(data)) {
			return;
		}
		for (int index = 0; index < PlayerEvolution.PERK_SLOTS; index++) {
			if (isOpen(data, index) && data.slots.get(index).perk().isEmpty()
					&& !data.offers.containsKey(offerKey(index))) {
				data.offers.put(offerKey(index), roll(player, data, index));
				data.dirty = true;
			}
		}
	}

	/**
	 * Gives a Darwin slot a new offer of 3 perks for 3 XP levels.
	 */
	public static Result reroll(ServerPlayer player, int index) {
		PlayerEvolution data = PlayerEvolution.of(player);
		if (!isOpen(data, index) || !darwin(data)) {
			return Result.SLOT_CLOSED;
		}
		int cost = player.getAbilities().instabuild ? 0 : REROLL_COST;
		if (player.experienceLevel < cost) {
			return Result.NOT_ENOUGH_XP;
		}
		if (cost > 0) {
			player.giveExperienceLevels(-cost);
		}
		data.offers.put(offerKey(index), roll(player, data, index));
		data.dirty = true;
		data.save(player);
		return Result.DONE;
	}

	/**
	 * Returns up to 3 random perks for the slot. A perk in another slot, and a perk that a pair with a perk in another
	 * slot forbids, are never in an offer.
	 */
	static List<Identifier> roll(Player player, PlayerEvolution data, int index) {
		var perks = player.level().registryAccess().lookupOrThrow(ModRegistries.PERK);
		List<Identifier> candidates = new ArrayList<>();
		perks.listElements().forEach(holder -> {
			Identifier id = holder.key().identifier();
			if (!holder.value().lastTier() && check(player, data, index, id, holder.value()) == Result.DONE) {
				candidates.add(id);
			}
		});
		candidates.sort(null);
		net.minecraft.util.Util.shuffle(candidates, player.getRandom());
		return List.copyOf(candidates.subList(0, Math.min(OFFER_SIZE, candidates.size())));
	}

	/**
	 * Grows the Lamarck perks in the slots, and ends the growth of the perks that were parked for too long.
	 */
	static void grow(PlayerEvolution data, long ticks) {
		if (data.school.orElse(null) == PlayerEvolution.School.LAMARCK) {
			for (int index = 0; index < data.slots.size(); index++) {
				PlayerEvolution.Slot slot = data.slots.get(index);
				if (slot.perk().isPresent() && slot.growth() < GROW_TICKS) {
					data.slots.set(index, new PlayerEvolution.Slot(slot.perk(), Math.min(GROW_TICKS, slot.growth() + ticks),
							slot.offer()));
					data.dirty = true;
				}
			}
		}
		if (data.parked.removeIf(parked -> data.playTicks - parked.since() > PARK_TICKS)) {
			data.dirty = true;
		}
	}

	/**
	 * Returns the effects of the type that act on the player.
	 */
	public static <T extends GeneEffect> List<T> effects(LivingEntity entity, Class<T> type) {
		if (!(entity instanceof Player player)) {
			return List.of();
		}
		return PlayerEffects.of(player).filter(type::isInstance).map(type::cast).toList();
	}

	public static boolean has(LivingEntity entity, Class<? extends GeneEffect> type) {
		return entity instanceof Player player && PlayerEffects.of(player).anyMatch(type::isInstance);
	}

	/**
	 * Runs the perks that act each second.
	 */
	public static void everySecond(ServerPlayer player, PlayerEvolution data) {
		ServerLevel level = player.level();
		State state = state(player);
		grow(data, 20L);
		ensureOffers(player, data);
		List<GeneEffect> effects = PlayerEffects.of(player).toList();
		boolean sunlit = GeneCombat.test(player, GeneEffect.When.SUNLIT);
		boolean nightEyes = false;
		boolean glow = false;
		boolean camouflage = false;
		for (GeneEffect effect : effects) {
			switch (effect) {
				case GeneEffect.NightVisionInDark eyes -> {
					nightEyes = true;
					nightEyes(player, eyes);
				}
				case GeneEffect.SunBlind blind when sunlit && !state.sunlit -> player.addEffect(
						new MobEffectInstance(MobEffects.BLINDNESS, Math.round(blind.seconds() * 20.0F), 0, true, false));
				case GeneEffect.StatusWhen status when GeneCombat.test(player, status.when()) -> player.addEffect(
						new MobEffectInstance(status.effect(), 40, status.amplifier(), true, false));
				case GeneEffect.SunAirLoss loss -> sunAirLoss(player, level, state, loss);
				case GeneEffect.AnimalsFlee flee -> animalsFlee(player, level, flee.radius());
				case GeneEffect.FreezeRate freeze when player.isInPowderSnow && player.canFreeze() -> {
					int extra = Math.round((freeze.multiplier() - 1.0F) * 20.0F);
					player.setTicksFrozen(Math.clamp(player.getTicksFrozen() + extra, 0, player.getTicksRequiredToFreeze()));
				}
				case GeneEffect.Adrenaline adrenaline -> adrenaline(player, level, state, adrenaline, effects);
				case GeneEffect.NauseaTriggers nausea -> nausea(player, level, nausea.radius());
				case GeneEffect.Camouflage camo -> {
					camouflage = true;
					camouflage(player, state, camo);
				}
				case GeneEffect.Symbiosis symbiosis -> symbiosis(player, level, state, symbiosis);
				case GeneEffect.GlowLight light -> {
					glow = true;
					glowLight(player, level, state, light.level());
				}
				case GeneEffect.GolemAnger anger -> golemAnger(player, level, anger.radius());
				default -> {
				}
			}
		}
		if (!nightEyes) {
			endNightEyes(player);
		}
		if (!glow) {
			removeLight(player, state);
		}
		if (!camouflage) {
			state.stillSeconds = 0;
		}
		state.sunlit = sunlit;
		state.lastPosition = player.position();
	}

	private static void nightEyes(ServerPlayer player, GeneEffect.NightVisionInDark eyes) {
		int light = player.level().getMaxLocalRawBrightness(BlockPos.containing(player.getEyePosition()));
		if (light <= eyes.maxLight()) {
			player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, NIGHT_VISION_TICKS, 0, true, false));
		} else {
			endNightEyes(player);
		}
	}

	/**
	 * Takes away a night vision that the perk gave. A night vision from a potion lasts longer, and it stays.
	 */
	private static void endNightEyes(ServerPlayer player) {
		MobEffectInstance vision = player.getEffect(MobEffects.NIGHT_VISION);
		if (vision != null && vision.isAmbient() && vision.getDuration() <= NIGHT_VISION_TICKS) {
			player.removeEffect(MobEffects.NIGHT_VISION);
		}
	}

	private static void sunAirLoss(ServerPlayer player, ServerLevel level, State state, GeneEffect.SunAirLoss loss) {
		if (player.isInWaterOrRain()) {
			state.sunSeconds = 0;
			return;
		}
		if (GeneCombat.test(player, GeneEffect.When.SUNLIT)) {
			state.sunSeconds++;
		}
		if (state.sunSeconds < loss.afterSeconds() || player.isCreative() || player.isSpectator()) {
			return;
		}
		int air = player.getAirSupply() - SUN_AIR_PER_SECOND;
		if (air <= 0) {
			player.setAirSupply(0);
			player.hurtServer(level, player.damageSources().drown(), 2.0F);
		} else {
			player.setAirSupply(air);
		}
	}

	/**
	 * Returns true if the air of the player does not fill on land, because of its time in the sun.
	 */
	public static boolean airBlocked(LivingEntity entity) {
		if (!(entity instanceof ServerPlayer player) || player.isInWaterOrRain()) {
			return false;
		}
		for (GeneEffect.SunAirLoss loss : effects(player, GeneEffect.SunAirLoss.class)) {
			if (state(player).sunSeconds >= loss.afterSeconds()) {
				return true;
			}
		}
		return false;
	}

	private static void animalsFlee(ServerPlayer player, ServerLevel level, float radius) {
		if (player.isSpectator()) {
			return;
		}
		AABB area = player.getBoundingBox().inflate(radius);
		for (Animal animal : level.getEntitiesOfClass(Animal.class, area, animal -> animal.isAlive()
				&& !(animal instanceof OwnableEntity ownable && ownable.getOwnerReference() != null)
				&& !animal.isLeashed() && !animal.isVehicle())) {
			if (animal.getNavigation().isInProgress()) {
				continue;
			}
			Vec3 away = DefaultRandomPos.getPosAway((PathfinderMob) animal, 16, 7, player.position());
			if (away != null) {
				animal.getNavigation().moveTo(away.x, away.y, away.z, 1.5);
			}
		}
	}

	private static void adrenaline(ServerPlayer player, ServerLevel level, State state, GeneEffect.Adrenaline adrenaline,
			List<GeneEffect> effects) {
		long now = level.getGameTime();
		int ticks = Math.round(adrenaline.seconds() * 20.0F);
		if (!state.crashDone && now - state.adrenalineTime >= ticks) {
			state.crashDone = true;
			for (GeneEffect effect : effects) {
				if (effect instanceof GeneEffect.AdrenalineCrash crash) {
					int crashTicks = Math.round(crash.seconds() * 20.0F);
					player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, crashTicks, 0));
					player.addEffect(new MobEffectInstance(MobEffects.HUNGER, crashTicks, 0));
				}
			}
		}
		if (player.getHealth() <= adrenaline.health() && player.isAlive()
				&& now - state.adrenalineTime >= Math.round(adrenaline.cooldownSeconds() * 20.0F)) {
			state.adrenalineTime = now;
			state.crashDone = false;
			player.addEffect(new MobEffectInstance(MobEffects.SPEED, ticks, 0));
			player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, ticks, 0));
		}
	}

	private static void nausea(ServerPlayer player, ServerLevel level, float radius) {
		AABB area = player.getBoundingBox().inflate(radius);
		boolean near = !level.getEntitiesOfClass(Zombie.class, area, Zombie::isAlive).isEmpty()
				|| !level.getEntitiesOfClass(ItemEntity.class, area, item -> item.getItem().is(Items.ROTTEN_FLESH)).isEmpty();
		if (near) {
			player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 140, 0));
		}
	}

	private static void camouflage(ServerPlayer player, State state, GeneEffect.Camouflage camouflage) {
		boolean still = state.lastPosition != null && state.lastPosition.distanceToSqr(player.position()) < 0.01;
		boolean cover = inCover(player.level(), player.blockPosition()) || inCover(player.level(),
				BlockPos.containing(player.getEyePosition()));
		if (!still || !cover || !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
			state.stillSeconds = 0;
			return;
		}
		state.stillSeconds++;
		if (state.stillSeconds >= camouflage.seconds()) {
			player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 30, 0, true, false));
		}
	}

	private static boolean inCover(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.is(BlockTags.LEAVES) || state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS)
				|| state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN);
	}

	private static void symbiosis(ServerPlayer player, ServerLevel level, State state, GeneEffect.Symbiosis symbiosis) {
		state.symbiosisSeconds++;
		if (state.symbiosisSeconds < symbiosis.intervalSeconds()) {
			return;
		}
		if (!tameNear(player, level, symbiosis.radius()).isEmpty()) {
			state.symbiosisSeconds = 0;
			player.heal(symbiosis.heal());
		}
	}

	/**
	 * Returns the tame animals of the player in the radius.
	 */
	public static List<LivingEntity> tameNear(Player player, Level level, double radius) {
		AABB area = player.getBoundingBox().inflate(radius);
		return level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive()
				&& entity instanceof OwnableEntity ownable && ownable.getOwnerReference() != null
				&& player.getUUID().equals(ownable.getOwnerReference().getUUID()));
	}

	/**
	 * Gives the owner of a tame animal its part of the damage that the animal took, if the owner is near and has the
	 * shared damage effect.
	 */
	public static void onTameHurt(LivingEntity animal, float damage) {
		if (!(animal instanceof OwnableEntity ownable) || !(ownable.getOwner() instanceof ServerPlayer owner)
				|| damage <= 0.0F) {
			return;
		}
		for (GeneEffect.SharedDamage shared : effects(owner, GeneEffect.SharedDamage.class)) {
			if (owner.distanceToSqr(animal) <= shared.radius() * shared.radius()) {
				owner.hurtServer(owner.level(), owner.damageSources().magic(), damage * shared.part());
			}
		}
	}

	private static void glowLight(ServerPlayer player, ServerLevel level, State state, int lightLevel) {
		BlockPos pos = BlockPos.containing(player.getEyePosition());
		if (pos.equals(state.light) && level.getBlockState(pos).is(ModBlocks.GLOW_LIGHT)) {
			return;
		}
		removeLight(player, state);
		if (player.isSpectator() || !level.getBlockState(pos).isAir()) {
			return;
		}
		GlowLightBlock.place(level, pos, lightLevel, ModBlocks.GLOW_LIGHT);
		state.light = pos;
	}

	private static void removeLight(Player player, State state) {
		if (state.light != null && player.level().getBlockState(state.light).is(ModBlocks.GLOW_LIGHT)) {
			player.level().setBlock(state.light, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		}
		state.light = null;
	}

	/**
	 * Takes away the light of a player that leaves the world.
	 */
	public static void onLeave(ServerPlayer player) {
		State state = STATES.remove(player.getUUID());
		if (state != null) {
			removeLight(player, state);
		}
	}

	private static void golemAnger(ServerPlayer player, ServerLevel level, float radius) {
		if (player.isCreative() || player.isSpectator()) {
			return;
		}
		AABB area = player.getBoundingBox().inflate(radius);
		for (IronGolem golem : level.getEntitiesOfClass(IronGolem.class, area,
				golem -> golem.isAlive() && !golem.isPlayerCreated() && golem.getTarget() == null)) {
			golem.setPersistentAngerTarget(EntityReference.of(player));
			golem.startPersistentAngerTimer();
			golem.setTarget(player);
		}
	}

	/**
	 * Returns true if the mob does not target the player because of the mimic scent of the player.
	 */
	public static boolean mimicked(Mob mob, LivingEntity target) {
		if (!(target instanceof ServerPlayer player)) {
			return false;
		}
		for (GeneEffect.MimicScent mimic : effects(player, GeneEffect.MimicScent.class)) {
			if (mob.getType().builtInRegistryHolder().is(mimic.mobs())
					&& player.level().getGameTime() - state(player).mimicProvoked > MIMIC_PROVOKED_TICKS) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Runs the perks that act when the player hits an entity in melee.
	 */
	public static void onMeleeHit(ServerPlayer player, LivingEntity victim) {
		for (GeneEffect effect : PlayerEffects.of(player).toList()) {
			switch (effect) {
				case GeneEffect.EffectOnHit onHit when onHit.hits().includes(false) && onHit.reaches(victim)
						&& player.getRandom().nextFloat() < onHit.chance() && GeneCombat.test(player, onHit.when()) ->
						victim.addEffect(new MobEffectInstance(onHit.effect(), Math.round(onHit.seconds() * 20.0F),
								onHit.amplifier()), player);
				case GeneEffect.MimicScent mimic when victim.getType().builtInRegistryHolder().is(mimic.mobs()) ->
						state(player).mimicProvoked = player.level().getGameTime();
				default -> {
				}
			}
		}
	}

	/**
	 * Returns the multiplier of the range from which mobs notice the player.
	 */
	public static double noticeMultiplier(Player player) {
		double result = 1.0;
		for (GeneEffect.NoticeRange notice : effects(player, GeneEffect.NoticeRange.class)) {
			if (GeneCombat.test(player, notice.when())) {
				result *= notice.multiplier();
			}
		}
		return result;
	}

	public static double product(LivingEntity entity, Class<? extends GeneEffect> type,
			java.util.function.ToDoubleFunction<GeneEffect> value) {
		double result = 1.0;
		if (entity instanceof Player player) {
			for (GeneEffect effect : PlayerEffects.of(player).toList()) {
				if (type.isInstance(effect)) {
					result *= value.applyAsDouble(effect);
				}
			}
		}
		return result;
	}

	/**
	 * Eats a grass or a leaf block on use with an empty hand, for a player with the graze effect.
	 */
	public static InteractionResult graze(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		if (hand != InteractionHand.MAIN_HAND || !player.getMainHandItem().isEmpty() || player.isSpectator()) {
			return InteractionResult.PASS;
		}
		List<GeneEffect.Graze> graze = effects(player, GeneEffect.Graze.class);
		BlockPos pos = hit.getBlockPos();
		BlockState state = level.getBlockState(pos);
		if (graze.isEmpty() || !state.is(GRAZE) || !player.getFoodData().needsFood()) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel serverLevel) {
			if (state.is(Blocks.GRASS_BLOCK)) {
				serverLevel.setBlock(pos, Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
			} else {
				serverLevel.destroyBlock(pos, false, player);
			}
			for (GeneEffect.Graze one : graze) {
				player.getFoodData().eat(one.food(), 0.1F);
			}
			serverLevel.playSound(null, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 0.8F, 1.0F);
		}
		return InteractionResult.SUCCESS;
	}

	/**
	 * Returns the food that the item gives the player, after the food value and the raw meat effects.
	 */
	public static FoodProperties food(Player player, ItemStack stack, FoodProperties food) {
		FoodProperties result = food;
		List<GeneEffect> effects = PlayerEffects.of(player).toList();
		for (GeneEffect effect : effects) {
			if (effect instanceof GeneEffect.RawMeat && COOKED.containsKey(stack.getItem())) {
				FoodProperties cooked = COOKED.get(stack.getItem()).components().get(
						net.minecraft.core.component.DataComponents.FOOD);
				if (cooked != null) {
					result = cooked;
				}
			}
		}
		for (GeneEffect effect : effects) {
			if (effect instanceof GeneEffect.FoodValue value && stack.is(value.items())) {
				result = new FoodProperties(Math.max(0, Math.round(result.nutrition() * value.multiplier())),
						result.saturation() * value.multiplier(), result.canAlwaysEat());
			}
		}
		return result;
	}

	/**
	 * Returns true if the player does not get the effect from the item that it eats now.
	 */
	public static boolean blocksFoodEffect(LivingEntity entity, MobEffectInstance instance) {
		ItemStack eating = EATING.get();
		if (eating == null || !(entity instanceof Player player)
				|| instance.getEffect().value().getCategory() != MobEffectCategory.HARMFUL) {
			return false;
		}
		return eating.is(TOUGH_STOMACH) && has(player, GeneEffect.ToughStomach.class)
				|| COOKED.containsKey(eating.getItem()) && has(player, GeneEffect.RawMeat.class);
	}

	/**
	 * Returns the effect with its time changed by the effects of the player: immune memory, good effects, and golden
	 * apples. An infinite effect and an instant effect do not change.
	 */
	public static MobEffectInstance effectTime(LivingEntity entity, MobEffectInstance instance) {
		if (!(entity instanceof Player player) || instance.isInfiniteDuration() || instance.getDuration() <= 1) {
			return instance;
		}
		double multiplier = 1.0;
		MobEffectCategory category = instance.getEffect().value().getCategory();
		ItemStack eating = EATING.get();
		for (GeneEffect effect : PlayerEffects.of(player).toList()) {
			switch (effect) {
				case GeneEffect.ImmuneMemory memory when category == MobEffectCategory.HARMFUL -> {
					int survived = PlayerEvolution.of(player).survivedEffects
							.getOrDefault(id(instance.getEffect()), 0);
					multiplier *= 1.0 - Math.min(memory.step() * survived, memory.max());
				}
				case GeneEffect.GoodEffects good when category == MobEffectCategory.BENEFICIAL -> multiplier *= good.multiplier();
				case GeneEffect.GoldenApple apple when eating != null
						&& (eating.is(Items.GOLDEN_APPLE) || eating.is(Items.ENCHANTED_GOLDEN_APPLE)) ->
						multiplier *= apple.multiplier();
				default -> {
				}
			}
		}
		double descent = perkStrength(PlayerEvolution.of(player), DESCENT_WITH_MODIFICATION);
		if (category == MobEffectCategory.HARMFUL && descent > 0.0) {
			// The cost of Descent with Modification acts after Immune memory, and grows with the perk.
			multiplier *= 1.0 + DESCENT_COST * descent;
		}
		if (multiplier == 1.0) {
			return instance;
		}
		int duration = Math.max(1, (int) Math.round(instance.getDuration() * multiplier));
		return new MobEffectInstance(instance.getEffect(), duration, instance.getAmplifier(), instance.isAmbient(),
				instance.isVisible(), instance.showIcon());
	}

	/**
	 * Counts the bad effects that a living player survives, for the immune memory effect.
	 */
	public static void onEffectsRemoved(ServerPlayer player, java.util.Collection<MobEffectInstance> removed) {
		if (!player.isAlive() || !has(player, GeneEffect.ImmuneMemory.class)) {
			return;
		}
		PlayerEvolution data = PlayerEvolution.of(player);
		for (MobEffectInstance instance : removed) {
			if (instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
				data.survivedEffects.merge(id(instance.getEffect()), 1, Integer::sum);
				data.dirty = true;
			}
		}
	}

	private static Identifier id(Holder<MobEffect> effect) {
		return effect.unwrapKey().map(ResourceKey::identifier).orElse(OriginOfSpawns.id("unknown"));
	}

	/**
	 * Runs the effects of a sleep: a sleep that ends in the day restores hunger and health, and the after sleep effects
	 * act.
	 */
	public static void onWake(ServerPlayer player) {
		if (!player.level().isDarkOutside()) {
			afterSleep(player);
		}
	}

	/**
	 * Runs the effects of a sleep that ended in the day.
	 */
	public static void afterSleep(ServerPlayer player) {
		for (GeneEffect effect : PlayerEffects.of(player).toList()) {
			switch (effect) {
				case GeneEffect.SleepRestore restore -> {
					player.setHealth(player.getMaxHealth());
					player.getFoodData().eat(20, 1.0F);
				}
				case GeneEffect.AfterSleep after -> player.addEffect(new MobEffectInstance(after.effect(),
						Math.round(after.seconds() * 20.0F), after.amplifier()));
				default -> {
				}
			}
		}
	}

	/**
	 * Returns the damage that a tool loses, after the tool wear effects of the player.
	 */
	public static int toolWear(ServerPlayer player, ItemStack stack, int amount) {
		if (amount <= 0 || stack != player.getMainHandItem() && stack != player.getOffhandItem()) {
			return amount;
		}
		double result = amount * product(player, GeneEffect.ToolWear.class,
				effect -> ((GeneEffect.ToolWear) effect).multiplier());
		int whole = (int) Math.floor(result);
		return whole + (player.getRandom().nextDouble() < result - whole ? 1 : 0);
	}

	/**
	 * Returns true if the player touches a wall at its side.
	 */
	public static boolean touchesWall(Player player) {
		AABB box = player.getBoundingBox();
		AABB sides = new AABB(box.minX - 0.05, box.minY + 0.1, box.minZ - 0.05, box.maxX + 0.05, box.maxY, box.maxZ + 0.05);
		return !player.level().noCollision(player, sides);
	}
}
