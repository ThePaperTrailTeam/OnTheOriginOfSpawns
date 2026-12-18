package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import io.github.stivengjekaj.originofspawns.definition.DeathCondition;
import io.github.stivengjekaj.originofspawns.definition.DeathContext;
import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.definition.Pressure;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.evolution.Extinctions;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.GeneRoller;
import io.github.stivengjekaj.originofspawns.player.PlayerPressure;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;

/**
 * Plays 100 game days of evolution for one species in one biome category, with one player profile. It calls the
 * real code of the mod: the selection of each death, the rise of the genes of a mob that kills the player, the daily
 * pressure of the class and the perks, the decay and the gene flow, the extinction, the gene roll of each mob, and
 * the family of each mob. It keeps its own gene pools, so that the pools of the world do not change.
 *
 * <p>The play of the player is a model. Its numbers are the constants of this class, and the report names them.
 */
final class BalanceSimulation {
	static final int DAYS = 100;
	/** The kills of the species by the player in each day, in the category where the player plays. */
	static final int KILLS_PER_DAY = 8;
	/** The kills in each day of a mob farm, for the extinction check. */
	static final int FARM_KILLS_PER_DAY = 120;
	/** The mobs that the simulation rolls each day to find the families and the counter genes. */
	static final int SAMPLES = 100;
	/** A family reaches a tier on the first day that this part of the mobs has the family at that tier. */
	static final float TIER_SHARE = 0.05F;
	/** A pure family is rare, so tier 3 needs a smaller part of the mobs: 1 mob in 50. */
	static final float TIER_THREE_SHARE = 0.02F;
	/** Adaptation is visible on the first day that this part of the mobs carries a gene against the main pressure. */
	static final float ADAPTED_SHARE = 0.25F;
	static final float NIGHT_SHARE = 0.75F;
	static final float ALONE_SHARE = 0.5F;
	static final float CROWD_SHARE = 0.2F;
	static final float SNOW_SHARE = 0.3F;
	static final float PLAYER_DEATHS_PER_DAY = 0.25F;
	/** The deaths in the sun in each day of a species that burns in daylight. */
	static final int SUN_DEATHS_PER_DAY = 2;
	static final float SPEED = 1.0F;
	/** The deaths in each day that do not come from the player, in the category of the player. */
	static final int WORLD_DEATHS_PER_DAY = 2;
	/**
	 * The causes of the deaths that do not come from the player, and the part of each. A draw goes through the causes
	 * in the order of their names, so that the same seed gives the same cause in each run.
	 */
	static final Map<String, Float> WORLD_CAUSES = new TreeMap<>(Map.of("golem", 0.3F, "fall", 0.25F,
			"explosion", 0.2F, "wolf", 0.1F, "lava", 0.15F));

	static final Set<String> BURNS_IN_DAYLIGHT = Set.of("zombie", "zombie_villager", "skeleton", "stray", "bogged",
			"drowned", "phantom");
	static final Set<String> IN_WATER = Set.of("drowned", "guardian", "elder_guardian", "squid", "glow_squid",
			"dolphin", "cod", "salmon", "pufferfish", "tropical_fish", "axolotl", "turtle", "nautilus",
			"zombie_nautilus");

	/** The pressure of each of the 5 evolution classes. */
	static final Map<String, String> CLASSES = new TreeMap<>(Map.of(
			"warriors", "melee", "fabers", "projectile", "fossors", "alone", "cultors", "crowd",
			"wayfarers", "unreached"));

	/**
	 * A player profile: how the player kills, and the daily pressure of its class and its two perks.
	 */
	enum Profile {
		MELEE("melee", "warriors", List.of("thick_hide", "hollow_bones"), 0.0F, 0.35F, 0.05F, 0.1F, 0.4F),
		BOW("projectile", "fabers", List.of("keen_nose", "night_eyes"), 0.0F, 0.4F, 0.6F, 0.5F, 0.1F),
		FIRE("fire", "wayfarers", List.of("heat_sink", "cold_blood"), 0.6F, 0.1F, 0.05F, 0.25F, 0.2F);

		final String main;
		final String playerClass;
		final List<String> perks;
		final float fire;
		final float critical;
		final float spotted;
		final float unreached;
		final float shield;

		Profile(String main, String playerClass, List<String> perks, float fire, float critical, float spotted,
				float unreached, float shield) {
			this.main = main;
			this.playerClass = playerClass;
			this.perks = perks;
			this.fire = fire;
			this.critical = critical;
			this.spotted = spotted;
			this.unreached = unreached;
			this.shield = shield;
		}
	}

	/**
	 * What one run found.
	 *
	 * @param finalPool the frequencies of the genes in the category of the player on the last day
	 * @param finalPools the frequencies of the genes in each category on the last day
	 * @param highest the highest frequency of each gene in any category on any day
	 * @param adaptedDay the first day that adaptation is visible, or -1
	 * @param tierDays the first day that each family reaches tier 1, 2, and 3, or -1
	 * @param counters the part of the mobs on the last day that carries a gene against each pressure
	 * @param extinctions the days on which the species went extinct
	 * @param predictedDay the first day that the notebook predicts a change against the main pressure, or -1
	 * @param trendDays for each threshold of {@link #RISES}, the days from day 8 to day 30 on which the notebook
	 *     predicts a change against the main pressure
	 */
	record Run(EntityType<?> species, BiomeCategory category, Profile profile, Map<Identifier, Float> finalPool,
			Map<BiomeCategory, Map<Identifier, Float>> finalPools, Map<Identifier, Float> highest, int adaptedDay,
			Map<Identifier, int[]> tierDays, Map<String, Float> counters, List<Integer> extinctions, int predictedDay,
			int[] trendDays) {
	}

	/** The thresholds of the notebook prediction that the simulation compares. */
	static final float[] RISES = {0.02F, 0.01F, 0.005F, 0.003F};

	/** Multiplies each selection, for a sweep of the rates. The value 1 uses the rates of the data. */
	float selectionScale = 1.0F;
	/** Multiplies each decay rate, for a sweep of the rates. */
	float decayScale = 1.0F;
	/** The day of a forced mass extinction in the category of a run, or -1 for none. */
	int massExtinctionDay = -1;
	/** The days of a radiation after a mass extinction. A sweep of the report can change it. */
	long radiationDays = io.github.stivengjekaj.originofspawns.evolution.MassExtinctions.RADIATION_DAYS;
	/** The selection multiplier in a radiation, at most the cap of the events. */
	float radiationSelection = Math.min(io.github.stivengjekaj.originofspawns.evolution.PopulationEvents.RADIATION_SELECTION,
			io.github.stivengjekaj.originofspawns.evolution.PopulationEvents.MAX_SELECTION);
	/** The mutation multiplier in a radiation, at most the cap of the events. */
	float radiationMutation = Math.min(io.github.stivengjekaj.originofspawns.evolution.PopulationEvents.RADIATION_MUTATION,
			io.github.stivengjekaj.originofspawns.evolution.PopulationEvents.MAX_MUTATION);
	/** The first day after the forced mass extinction on which a family reaches tier 3 again, or -1. */
	int recoveredDay = -1;
	/** The first day before the mass extinction on which a family reaches tier 3, or -1. */
	int beforeDay = -1;
	/** The first day after the forced mass extinction on which a family reaches tier 2 again, or -1. */
	int recoveredTwoDay = -1;
	/** The days of a run. The mass run uses more days. */
	int runDays = DAYS;

	private final ServerLevel level;
	private final ServerPlayer player;
	private final Registry<Gene> genes;

	BalanceSimulation(ServerLevel level, ServerPlayer player) {
		this.level = level;
		this.player = player;
		this.genes = level.registryAccess().lookupOrThrow(ModRegistries.GENE);
	}

	/**
	 * Returns each species that can carry a gene, in the order of their names.
	 */
	List<EntityType<?>> species() {
		Set<EntityType<?>> found = new java.util.HashSet<>();
		for (Gene gene : genes) {
			gene.species().forEach(holder -> found.add(holder.value()));
		}
		List<EntityType<?>> list = new ArrayList<>(found);
		list.sort(java.util.Comparator.comparing(type -> BuiltInRegistries.ENTITY_TYPE.getKey(type).toString()));
		return list;
	}

	/**
	 * Returns the families of the genes of the species: the family and the sub family of each gene.
	 */
	Set<Identifier> families(EntityType<?> type) {
		Set<Identifier> families = new TreeSet<>();
		for (var entry : genesOf(type)) {
			families.add(entry.getValue().family());
			entry.getValue().subFamily().ifPresent(families::add);
		}
		return families;
	}

	/**
	 * Returns the daily pressure of the profile: its class as the main family, with the pressure weight of the class,
	 * and 1 for each perk with its pressure weight, as PlayerPressure counts them.
	 */
	Map<String, Float> daily(Profile profile) {
		Map<String, Float> daily = new TreeMap<>();
		daily.putAll(classPressure(profile.playerClass));
		var perks = level.registryAccess().lookupOrThrow(ModRegistries.PERK);
		for (String perk : profile.perks) {
			var value = perks.getValue(PlayerPerksTest.id(perk));
			value.pressure().ifPresent(pressure -> daily.merge(pressure.identifier().getPath(),
					PlayerPressure.PERK_WEIGHT * value.pressureWeight(), Float::sum));
		}
		return daily;
	}

	/**
	 * Returns the daily pressure of a class as the main family, with its pressure weight.
	 */
	Map<String, Float> classPressure(String name) {
		var family = level.registryAccess().lookupOrThrow(ModRegistries.PLAYER_FAMILY).getValue(PlayerPerksTest.id(name));
		return Map.of(family.pressure().identifier().getPath(), PlayerPressure.MAIN_FAMILY_WEIGHT * family.pressureWeight());
	}

	/**
	 * Returns the genes that the species can carry, except the genes that only the tests add.
	 */
	List<Map.Entry<ResourceKey<Gene>, Gene>> genesOf(EntityType<?> type) {
		// The order of the genes feeds the random rolls, so it is the order of the ids, not of the registry.
		return Evolution.genesOf(genes, type).stream().filter(entry -> !isTestGene(entry.getKey().identifier()))
				.sorted(java.util.Comparator.comparing(entry -> entry.getKey().identifier().toString())).toList();
	}

	static boolean isTestGene(Identifier id) {
		return id.getPath().startsWith("test_");
	}

	static ResourceKey<Pressure> pressure(String name) {
		return ResourceKey.create(ModRegistries.PRESSURE, PlayerPerksTest.id(name));
	}

	Run run(EntityType<?> type, BiomeCategory category, Profile profile, int killsPerDay, long seed) {
		float speed = SPEED * selectionScale;
		RandomSource random = RandomSource.create(seed);
		Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(type);
		String name = species.getPath();
		var speciesGenes = genesOf(type);
		GenePools pools = new GenePools();
		// A species that lives in the world has a pool in each category, so that its genes flow between them.
		for (BiomeCategory each : BiomeCategory.values()) {
			for (var entry : speciesGenes) {
				pools.setFrequency(species, each, entry.getKey().identifier(), 0.0F);
			}
		}
		Extinctions extinctions = new Extinctions();
		var events = new io.github.stivengjekaj.originofspawns.evolution.PopulationEvents();
		Map<ResourceKey<Pressure>, Float> daily = new LinkedHashMap<>();
		daily(profile).forEach((key, weight) -> daily.put(pressure(key), weight));
		Map<Identifier, Float> highest = new HashMap<>();
		Map<Identifier, int[]> tierDays = new TreeMap<>();
		families(type).forEach(family -> tierDays.put(family, new int[] {-1, -1, -1}));
		List<Integer> extinct = new ArrayList<>();
		int adaptedDay = -1;
		boolean aquatic = IN_WATER.contains(name);
		Extinctions.Key key = new Extinctions.Key(species, category);
		pools.decayTo(0L, id -> decayRate(id));
		List<io.github.stivengjekaj.originofspawns.notebook.PoolHistory.Sample> history = new ArrayList<>();
		history.add(new io.github.stivengjekaj.originofspawns.notebook.PoolHistory.Sample(0L, Map.of(), false));
		int predictedDay = -1;
		int[] trendDays = new int[RISES.length];

		recoveredDay = -1;
		recoveredTwoDay = -1;
		beforeDay = -1;
		float baseSpeed = speed;
		for (int day = 1; day <= runDays; day++) {
			boolean radiating = massExtinctionDay > 0 && day > massExtinctionDay && day <= massExtinctionDay + radiationDays;
			if (massExtinctionDay > 0 && day > massExtinctionDay + radiationDays && recoveredDay > 0) {
				// The mass run asks only for the day of the recovery.
				break;
			}
			if (day == massExtinctionDay) {
				// The pool goes back to its base genes: no gene at all, as at day 0 of the world.
				for (var entry : speciesGenes) {
					pools.setFrequency(species, category, entry.getKey().identifier(), 0.0F);
				}
				tierDays.values().forEach(days -> java.util.Arrays.fill(days, -1));
			}
			speed = baseSpeed * (radiating ? radiationSelection : 1.0F);
			float mutation = radiating ? radiationMutation : 1.0F;
			Extinction.comeBack(level.getServer(), extinctions, pools, events, day);
			for (int kill = 0; kill < killsPerDay; kill++) {
				Extinction.Result result = Extinction.count(level.getServer(), extinctions, events, pools, key, day);
				if (result == Extinction.Result.IGNORED) {
					break;
				}
				if (result == Extinction.Result.EXTINCT) {
					extinct.add(day);
				}
				Set<DeathCondition> facts = facts(category, profile, aquatic, random);
				DamageSource source = random.nextFloat() < profile.fire ? level.damageSources().onFire()
						: profile == Profile.BOW ? arrow() : level.damageSources().playerAttack(player);
				Evolution.select(pools, level.registryAccess(), type, category, new DeathContext(source, facts), speed);
				if (random.nextFloat() < CROWD_SHARE) {
					Evolution.select(pools, level.registryAccess(), type, category,
							new DeathContext(source, Set.of(DeathCondition.CROWD)), speed);
				}
			}
			if (BURNS_IN_DAYLIGHT.contains(name) && !extinctions.isExtinct(key)) {
				for (int i = 0; i < SUN_DEATHS_PER_DAY; i++) {
					Set<DeathCondition> facts = categoryFacts(category, aquatic, random);
					facts.add(DeathCondition.SUNLIGHT);
					facts.add(DeathCondition.DAY);
					facts.add(DeathCondition.ALONE);
					Evolution.select(pools, level.registryAccess(), type, category,
							new DeathContext(level.damageSources().onFire(), facts), speed);
				}
			}
			for (int i = 0; i < WORLD_DEATHS_PER_DAY && !extinctions.isExtinct(key); i++) {
				Set<DeathCondition> facts = categoryFacts(category, aquatic, random);
				facts.add(random.nextFloat() < NIGHT_SHARE ? DeathCondition.NIGHT : DeathCondition.DAY);
				if (random.nextFloat() < ALONE_SHARE) {
					facts.add(DeathCondition.ALONE);
				}
				String cause = cause(random);
				if (cause.equals("golem")) {
					facts.add(DeathCondition.GOLEM);
				}
				if (cause.equals("wolf")) {
					facts.add(DeathCondition.WOLF);
				}
				Evolution.select(pools, level.registryAccess(), type, category, new DeathContext(source(cause), facts),
						speed);
			}
			if (random.nextFloat() < PLAYER_DEATHS_PER_DAY && !extinctions.isExtinct(key)) {
				List<Identifier> killer = roll(pools, species, category, speciesGenes, random);
				Evolution.raiseKiller(pools, genes, species, category, killer, speed);
				Evolution.select(pools, level.registryAccess(), type, category,
						new DeathContext(level.damageSources().generic(), Set.of(DeathCondition.PLAYER_DEATH)), speed);
			}
			PlayerPressure.apply(pools, level.registryAccess(), category, daily, speed);
			pools.decayTo(day, id -> decayRate(id));

			for (BiomeCategory each : BiomeCategory.values()) {
				pools.pool(species, each).forEach((gene, value) -> highest.merge(gene, value, Math::max));
			}
			history.add(new io.github.stivengjekaj.originofspawns.notebook.PoolHistory.Sample(day,
					Map.copyOf(pools.pool(species, category)), false));
			if (day >= 8 && day <= 30) {
				for (int i = 0; i < RISES.length; i++) {
					var trend = io.github.stivengjekaj.originofspawns.notebook.Predictions.rising(history, RISES[i]);
					if (trend.isPresent() && genes.getValue(trend.get()).counters().equals(pressure(profile.main))) {
						trendDays[i]++;
					}
				}
			}
			if (predictedDay < 0) {
				var rising = io.github.stivengjekaj.originofspawns.notebook.Predictions.rising(history);
				if (rising.isPresent() && genes.getValue(rising.get()).counters().equals(pressure(profile.main))) {
					predictedDay = day;
				}
			}
			int countered = 0;
			Map<Identifier, int[]> reached = new HashMap<>();
			for (int i = 0; i < SAMPLES; i++) {
				List<Identifier> rolled = roll(pools, species, category, speciesGenes, random, mutation);
				if (counters(rolled, pressure(profile.main))) {
					countered++;
				}
				FamilyResult family = family(pools, species, category, rolled);
				family.first().ifPresent(id -> count(reached, id, family.kind().firstTier()));
				family.second().ifPresent(id -> count(reached, id, family.kind().secondTier()));
			}
			if (adaptedDay < 0 && countered >= ADAPTED_SHARE * SAMPLES) {
				adaptedDay = day;
			}
			for (var entry : reached.entrySet()) {
				int[] days = tierDays.computeIfAbsent(entry.getKey(), id -> new int[] {-1, -1, -1});
				for (int tier = 0; tier < 3; tier++) {
					if (days[tier] < 0 && entry.getValue()[tier] >= (tier == 2 ? TIER_THREE_SHARE : TIER_SHARE) * SAMPLES) {
						days[tier] = day;
						if (tier == 1 && massExtinctionDay > 0 && day > massExtinctionDay && recoveredTwoDay < 0) {
							recoveredTwoDay = day;
						}
						if (tier == 2 && massExtinctionDay > 0 && day > massExtinctionDay && recoveredDay < 0) {
							recoveredDay = day;
						}
						if (tier == 2 && massExtinctionDay > 0 && day < massExtinctionDay && beforeDay < 0) {
							beforeDay = day;
						}
					}
				}
			}
		}

		Map<String, Float> counterShare = new LinkedHashMap<>();
		List<List<Identifier>> lastMobs = new ArrayList<>();
		for (int i = 0; i < SAMPLES * 5; i++) {
			lastMobs.add(roll(pools, species, category, speciesGenes, random));
		}
		for (var entry : CLASSES.entrySet()) {
			counterShare.put(entry.getKey(), share(lastMobs, Set.of(pressure(entry.getValue()))));
		}
		for (Profile each : Profile.values()) {
			Set<ResourceKey<Pressure>> perkPressures = new java.util.HashSet<>();
			var perks = level.registryAccess().lookupOrThrow(ModRegistries.PERK);
			for (String perk : each.perks) {
				perks.getValue(PlayerPerksTest.id(perk)).pressure().ifPresent(perkPressures::add);
			}
			counterShare.put("perks of " + each.name().toLowerCase(java.util.Locale.ROOT), share(lastMobs, perkPressures));
		}
		Map<BiomeCategory, Map<Identifier, Float>> finalPools = new EnumMap<>(BiomeCategory.class);
		for (BiomeCategory each : BiomeCategory.values()) {
			finalPools.put(each, Map.copyOf(pools.pool(species, each)));
		}
		return new Run(type, category, profile, Map.copyOf(pools.pool(species, category)), finalPools, highest,
				adaptedDay, tierDays, counterShare, extinct, predictedDay, trendDays);
	}

	private double decayRate(Identifier id) {
		Gene gene = genes.getValue(id);
		return Math.min(1.0, (gene != null ? gene.decayRate() : 0.01) * decayScale);
	}

	private static String cause(RandomSource random) {
		float roll = random.nextFloat();
		for (var entry : WORLD_CAUSES.entrySet()) {
			roll -= entry.getValue();
			if (roll < 0.0F) {
				return entry.getKey();
			}
		}
		return "fall";
	}

	private DamageSource source(String cause) {
		return switch (cause) {
			case "golem" -> level.damageSources().mobAttack(EntityTypes.IRON_GOLEM.create(level, EntitySpawnReason.COMMAND));
			case "wolf" -> level.damageSources().mobAttack(EntityTypes.WOLF.create(level, EntitySpawnReason.COMMAND));
			case "explosion" -> level.damageSources().explosion(null, null);
			case "lava" -> level.damageSources().lava();
			default -> level.damageSources().fall();
		};
	}

	/**
	 * Applies only the daily pressure of a class or of a perk, for some days, in one category, to all species at
	 * once. It returns, for each species, the part of the mobs that carries a gene against the pressures.
	 */
	Map<EntityType<?>, Float> pressureOnly(Map<String, Float> daily, BiomeCategory category, int days, long seed) {
		RandomSource random = RandomSource.create(seed);
		GenePools pools = new GenePools();
		Map<ResourceKey<Pressure>, Float> keys = new LinkedHashMap<>();
		new TreeMap<>(daily).forEach((name, weight) -> keys.put(pressure(name), weight));
		pools.decayTo(0L, id -> decayRate(id));
		for (int day = 1; day <= days; day++) {
			PlayerPressure.apply(pools, level.registryAccess(), category, keys, SPEED * selectionScale);
			pools.decayTo(day, id -> decayRate(id));
		}
		Map<EntityType<?>, Float> result = new LinkedHashMap<>();
		for (EntityType<?> type : species()) {
			Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
			var speciesGenes = genesOf(type);
			List<List<Identifier>> mobs = new ArrayList<>();
			for (int i = 0; i < SAMPLES * 2; i++) {
				mobs.add(roll(pools, id, category, speciesGenes, random));
			}
			result.put(type, share(mobs, keys.keySet()));
		}
		return result;
	}

	private DamageSource arrow() {
		AbstractArrow arrow = (AbstractArrow) EntityTypes.ARROW.create(level, EntitySpawnReason.COMMAND);
		return level.damageSources().arrow(arrow, player);
	}

	private static Set<DeathCondition> categoryFacts(BiomeCategory category, boolean aquatic, RandomSource random) {
		Set<DeathCondition> facts = EnumSet.noneOf(DeathCondition.class);
		facts.add(aquatic && random.nextFloat() < 0.7F || !aquatic && random.nextFloat() < 0.05F
				? DeathCondition.IN_WATER : DeathCondition.ON_LAND);
		if (category == BiomeCategory.COLD) {
			facts.add(DeathCondition.COLD);
			if (random.nextFloat() < SNOW_SHARE) {
				facts.add(DeathCondition.SNOW);
			}
		} else {
			facts.add(DeathCondition.WARM);
		}
		if (category != BiomeCategory.WET) {
			facts.add(DeathCondition.DRY);
		}
		return facts;
	}

	private static Set<DeathCondition> facts(BiomeCategory category, Profile profile, boolean aquatic,
			RandomSource random) {
		Set<DeathCondition> facts = categoryFacts(category, aquatic, random);
		facts.add(random.nextFloat() < NIGHT_SHARE ? DeathCondition.NIGHT : DeathCondition.DAY);
		if (random.nextFloat() < ALONE_SHARE) {
			facts.add(DeathCondition.ALONE);
		}
		if (random.nextFloat() < profile.critical) {
			facts.add(DeathCondition.CRITICAL);
		}
		if (random.nextFloat() < profile.spotted) {
			facts.add(DeathCondition.SPOTTED);
		}
		if (random.nextFloat() < profile.unreached) {
			facts.add(DeathCondition.UNREACHED);
		}
		if (random.nextFloat() < profile.shield) {
			facts.add(DeathCondition.SHIELD);
		}
		return facts;
	}

	private static List<Identifier> roll(GenePools pools, Identifier species, BiomeCategory category,
			List<Map.Entry<ResourceKey<Gene>, Gene>> speciesGenes, RandomSource random) {
		return roll(pools, species, category, speciesGenes, random, 1.0F);
	}

	/**
	 * Rolls the genes of a mob of the pool, with the mutation rates times the multiplier.
	 */
	private static List<Identifier> roll(GenePools pools, Identifier species, BiomeCategory category,
			List<Map.Entry<ResourceKey<Gene>, Gene>> speciesGenes, RandomSource random, float mutation) {
		List<GeneRoller.Candidate> candidates = new ArrayList<>(speciesGenes.size());
		for (var entry : speciesGenes) {
			Identifier id = entry.getKey().identifier();
			candidates.add(new GeneRoller.Candidate(id, pools.frequency(species, category, id),
					Math.min(1.0F, entry.getValue().mutationRate() * mutation)));
		}
		return GeneRoller.roll(candidates, random);
	}

	/** The founders of the founder run. */
	static final int FOUNDERS = 3;
	/** The player kills in the radius of the founder pool each day. */
	static final int FOUNDER_KILLS_PER_DAY = 8;
	/** A founder pool that wins in fewer days fails the run. */
	static final int FOUNDER_MIN_WIN_DAYS = 15;

	/**
	 * The result of a founder run.
	 *
	 * @param radius the radius of the pool at the end of each day, until it ends
	 * @param winDay the day on which the pool won, or -1
	 * @param failDay the day on which the pool failed, or -1
	 */
	record FounderRun(EntityType<?> species, List<Integer> radius, int winDay, int failDay) {
		boolean fails() {
			return winDay > 0 && winDay < FOUNDER_MIN_WIN_DAYS;
		}
	}

	/**
	 * Plays 100 days of a founder pool of 3 mobs of the cold biomes in the hot category. The pools of both categories
	 * come from a 100-day run with a melee player. Each day, a player kills mobs in the radius, and the founder pool
	 * competes with the pool of the hot biomes, as an invasion does.
	 */
	FounderRun founderRun(EntityType<?> type, long seed) {
		Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(type);
		var speciesGenes = genesOf(type);
		Map<Identifier, Float> cold = run(type, BiomeCategory.COLD, Profile.MELEE, KILLS_PER_DAY, seed).finalPool();
		Map<Identifier, Float> hot = run(type, BiomeCategory.HOT, Profile.MELEE, KILLS_PER_DAY, seed + 1L).finalPool();
		RandomSource random = RandomSource.create(seed);
		GenePools pools = new GenePools();
		hot.forEach((gene, value) -> pools.setFrequency(species, BiomeCategory.HOT, gene, value));
		cold.forEach((gene, value) -> pools.setFrequency(species, BiomeCategory.COLD, gene, value));
		Map<Identifier, Float> founders = new TreeMap<>();
		for (int i = 0; i < FOUNDERS; i++) {
			roll(pools, species, BiomeCategory.COLD, speciesGenes, random)
					.forEach(gene -> founders.merge(gene, 1.0F / FOUNDERS, Float::sum));
		}
		var locals = new io.github.stivengjekaj.originofspawns.evolution.LocalPools();
		var events = new io.github.stivengjekaj.originofspawns.evolution.PopulationEvents();
		var pool = locals.start(species, BiomeCategory.HOT, net.minecraft.world.level.Level.OVERWORLD,
				net.minecraft.core.BlockPos.ZERO, founders, 0L,
				new io.github.stivengjekaj.originofspawns.evolution.LocalPool.State(FOUNDERS,
						java.util.Optional.of(BiomeCategory.COLD), 0), pools);
		float speed = SPEED * selectionScale;
		boolean aquatic = IN_WATER.contains(species.getPath());
		pools.decayTo(0L, id -> decayRate(id));
		List<Integer> radius = new ArrayList<>();
		int winDay = -1;
		int failDay = -1;
		for (int day = 1; day <= DAYS && winDay < 0 && failDay < 0; day++) {
			for (int kill = 0; kill < FOUNDER_KILLS_PER_DAY; kill++) {
				Set<DeathCondition> facts = facts(BiomeCategory.HOT, Profile.MELEE, aquatic, random);
				DeathContext context = new DeathContext(level.damageSources().playerAttack(player), facts);
				List<String> keys = new ArrayList<>(Evolution.select(level.registryAccess(), type, context, speed,
						(gene, rate) -> pool.genes().setFrequency(gene, pool.genes().frequency(gene)
								+ Math.min(rate, 1.0F) * (1.0F - pool.genes().frequency(gene)))));
				keys.add("player");
				pool.count(day, keys);
				// The pool of the category lives under the same pressures outside the radius.
				Evolution.select(pools, level.registryAccess(), type, BiomeCategory.HOT, context, speed);
			}
			pools.decayTo(day, id -> decayRate(id));
			locals.daily(day, pools, id -> decayRate(id));
			var result = io.github.stivengjekaj.originofspawns.evolution.Invasions.compete(level.getServer(), locals, pools,
					events, genes, pool, day);
			radius.add(pool.radius());
			if (result == io.github.stivengjekaj.originofspawns.evolution.Invasions.Result.WIN) {
				winDay = day;
			} else if (result == io.github.stivengjekaj.originofspawns.evolution.Invasions.Result.FAIL) {
				failDay = day;
			}
		}
		return new FounderRun(type, radius, winDay, failDay);
	}

	/**
	 * The result of a run with a forced mass extinction on day 50.
	 *
	 * @param recoveredDay the first day after the mass extinction on which a family reaches tier 3 again, or -1
	 * @param lastDay the last day of the radiation
	 * @param beforeDay the first day before the mass extinction on which a family reaches tier 3, or -1
	 * @param tierTwoDay the first day after the mass extinction on which a family reaches tier 2 again, or -1
	 */
	record MassRun(EntityType<?> species, int recoveredDay, long lastDay, int beforeDay, int tierTwoDay) {
		MassRun(EntityType<?> species, int recoveredDay, long lastDay, int beforeDay) {
			this(species, recoveredDay, lastDay, beforeDay, -1);
		}

		/**
		 * Returns true when a monster fails the beta target: no family at tier 3 within 30 days of the strike.
		 */
		boolean monsterFails() {
			return recoveredDay < 0 || recoveredDay > MASS_EXTINCTION_DAY + MONSTER_RECOVERY_DAYS;
		}

		/**
		 * Returns true when a herd fails the beta target: no family at tier 2 within 30 days, or at tier 3 within 60
		 * days of the strike.
		 */
		boolean herdFails() {
			return tierTwoDay < 0 || tierTwoDay > MASS_EXTINCTION_DAY + MONSTER_RECOVERY_DAYS || recoveredDay < 0
					|| recoveredDay > MASS_EXTINCTION_DAY + HERD_RECOVERY_DAYS;
		}

		/**
		 * Returns true when no family reaches tier 3 by the last day of the radiation.
		 */
		boolean fails() {
			return recoveredDay < 0 || recoveredDay > lastDay;
		}
	}

	/** The day of the forced mass extinction. */
	static final int MASS_EXTINCTION_DAY = 50;
	/** The days of the mass run, so that the herd target on day 110 has room. */
	static final int MASS_RUN_DAYS = 160;
	/** A monster reaches tier 3, and a herd tier 2, within this many days of the strike. */
	static final int MONSTER_RECOVERY_DAYS = 30;
	/** A herd reaches tier 3 within this many days of the strike. */
	static final int HERD_RECOVERY_DAYS = 60;

	/**
	 * Plays 100 days with a forced mass extinction in the category on day 50, and a radiation of 10 days after it.
	 */
	MassRun massRun(EntityType<?> type, BiomeCategory category, Profile profile, long seed) {
		massExtinctionDay = MASS_EXTINCTION_DAY;
		runDays = MASS_RUN_DAYS;
		try {
			run(type, category, profile, KILLS_PER_DAY, seed);
			return new MassRun(type, recoveredDay, MASS_EXTINCTION_DAY + radiationDays, beforeDay, recoveredTwoDay);
		} finally {
			massExtinctionDay = -1;
			runDays = DAYS;
		}
	}

	private FamilyResult family(GenePools pools, Identifier species, BiomeCategory category, List<Identifier> rolled) {
		List<FamilyResult.TaggedGene> tagged = new ArrayList<>();
		for (Identifier id : rolled) {
			Gene gene = genes.getValue(id);
			tagged.add(new FamilyResult.TaggedGene(gene.family(), gene.subFamily(), pools.frequency(species, category, id)));
		}
		return FamilyResult.of(tagged);
	}

	private static void count(Map<Identifier, int[]> reached, Identifier family, int tier) {
		int[] counts = reached.computeIfAbsent(family, id -> new int[3]);
		for (int i = 0; i < tier && i < 3; i++) {
			counts[i]++;
		}
	}

	private boolean counters(List<Identifier> rolled, ResourceKey<Pressure> pressure) {
		for (Identifier id : rolled) {
			if (genes.getValue(id).counters().equals(pressure)) {
				return true;
			}
		}
		return false;
	}

	private float share(List<List<Identifier>> mobs, Set<ResourceKey<Pressure>> against) {
		if (against.isEmpty()) {
			return 0.0F;
		}
		int found = 0;
		for (List<Identifier> rolled : mobs) {
			if (rolled.stream().anyMatch(id -> against.contains(genes.getValue(id).counters()))) {
				found++;
			}
		}
		return (float) found / mobs.size();
	}

	/** The habitat pressures of milestone 6, in the order of the design table. */
	static final List<String> HABITAT = List.of("predator", "drown", "cold", "heat", "fall", "hunger", "player");
	/** The habitat deaths of a wild herd in each day, with no player that hunts it. */
	static final int HABITAT_DEATHS_PER_DAY = 6;

	/**
	 * The result of a wild herd run.
	 *
	 * @param weights the share of the habitat deaths of each pressure
	 * @param adaptedDays the first day on which a quarter of the herd carries a gene against each pressure, or -1
	 * @param finalShare the part of the herd on the last day that carries a gene against each pressure
	 * @param best the frequency on the last day of the best gene against each pressure
	 */
	record WildRun(EntityType<?> species, Map<String, Float> weights, Map<String, Integer> adaptedDays,
			Map<String, Float> finalShare, Map<String, Float> best) {
		/**
		 * Returns the pressure with the most deaths.
		 */
		String main() {
			return weights.entrySet().stream().max(Map.Entry.comparingByValue()).orElseThrow().getKey();
		}

		/**
		 * Returns the side pressures: 10% or more of the deaths, but not the main pressure.
		 */
		List<String> sides() {
			String main = main();
			return weights.entrySet().stream().filter(entry -> entry.getValue() >= 0.1F && !entry.getKey().equals(main))
					.map(Map.Entry::getKey).toList();
		}
	}

	/**
	 * Plays 100 game days of a wild herd of a bred species in the temperate category. No player hunts it. Each day,
	 * the world kills some mobs by the habitat pressures. The share of each pressure in the deaths is the share of the
	 * genes of the species that counter it, as the design gives each species the genes of the pressures of its life.
	 */
	WildRun wildRun(EntityType<?> type, long seed) {
		return herdRun(type, seed, DAYS, -1);
	}

	/**
	 * The result of a herd run with a mass extinction.
	 *
	 * @param preTier the highest family tier of the herd on the day before the strike, from 0 to 3
	 * @param backDay the first day after the strike on which the herd is at the pre-strike tier again, or -1
	 */
	record HerdMassRun(EntityType<?> species, int preTier, int backDay) {
		/**
		 * Returns true when the herd is not back at its pre-strike tier by day 110.
		 */
		boolean fails() {
			return preTier > 0 && (backDay < 0 || backDay > MASS_EXTINCTION_DAY + HERD_RECOVERY_DAYS);
		}
	}

	/** The pre-strike tier of the last herd run with a mass extinction. */
	private int herdPreTier;
	/** The back day of the last herd run with a mass extinction. */
	private int herdBackDay;

	/**
	 * Plays a herd run of 160 days with the death mix of its habitat run, and a mass extinction on day 50 with the
	 * radiation days of this simulation.
	 */
	HerdMassRun herdMassRun(EntityType<?> type, long seed) {
		herdRun(type, seed, MASS_RUN_DAYS, MASS_EXTINCTION_DAY);
		return new HerdMassRun(type, herdPreTier, herdBackDay);
	}

	private WildRun herdRun(EntityType<?> type, long seed, int days, int strikeDay) {
		herdPreTier = 0;
		herdBackDay = -1;
		float speed = SPEED * selectionScale;
		RandomSource random = RandomSource.create(seed);
		Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(type);
		var speciesGenes = genesOf(type);
		BiomeCategory category = BiomeCategory.TEMPERATE;
		GenePools pools = new GenePools();
		for (BiomeCategory each : BiomeCategory.values()) {
			for (var entry : speciesGenes) {
				pools.setFrequency(species, each, entry.getKey().identifier(), 0.0F);
			}
		}
		Map<String, Float> weights = new LinkedHashMap<>();
		for (var entry : speciesGenes) {
			String counter = entry.getValue().counters().identifier().getPath();
			if (HABITAT.contains(counter)) {
				weights.merge(counter, 1.0F, Float::sum);
			}
		}
		float total = (float) weights.values().stream().mapToDouble(Float::doubleValue).sum();
		weights.replaceAll((key, value) -> value / total);
		boolean aquatic = IN_WATER.contains(species.getPath());
		Map<String, Integer> adapted = new LinkedHashMap<>();
		weights.keySet().forEach(key -> adapted.put(key, -1));
		pools.decayTo(0L, id -> decayRate(id));
		float baseSpeed = speed;
		for (int day = 1; day <= days; day++) {
			boolean radiating = strikeDay > 0 && day > strikeDay && day <= strikeDay + radiationDays;
			if (day == strikeDay) {
				for (var entry : speciesGenes) {
					pools.setFrequency(species, category, entry.getKey().identifier(), 0.0F);
				}
			}
			speed = baseSpeed * (radiating ? radiationSelection : 1.0F);
			for (int death = 0; death < HABITAT_DEATHS_PER_DAY; death++) {
				String cause = pick(weights, random);
				Set<DeathCondition> facts = categoryFacts(category, aquatic, random);
				DamageSource source = switch (cause) {
					case "drown" -> level.damageSources().drown();
					case "fall" -> level.damageSources().fall();
					case "hunger" -> level.damageSources().starve();
					case "heat" -> {
						facts.add(DeathCondition.HEAT);
						yield level.damageSources().onFire();
					}
					case "cold" -> {
						facts.add(DeathCondition.COLD);
						yield level.damageSources().freeze();
					}
					case "player" -> {
						facts.add(DeathCondition.PLAYER);
						yield level.damageSources().playerAttack(player);
					}
					default -> {
						facts.add(DeathCondition.PREDATOR);
						yield level.damageSources().generic();
					}
				};
				Evolution.select(pools, level.registryAccess(), type, category, new DeathContext(source, facts), speed);
			}
			pools.decayTo(day, id -> decayRate(id));
			if (strikeDay > 0 && (day == strikeDay - 1 || (day > strikeDay && herdBackDay < 0))) {
				Map<Identifier, int[]> reached = new HashMap<>();
				for (int i = 0; i < SAMPLES; i++) {
					List<Identifier> rolled = roll(pools, species, category, speciesGenes, random,
							radiating ? radiationMutation : 1.0F);
					FamilyResult family = family(pools, species, category, rolled);
					family.first().ifPresent(id -> count(reached, id, family.kind().firstTier()));
					family.second().ifPresent(id -> count(reached, id, family.kind().secondTier()));
				}
				int tier = 0;
				for (int[] counts : reached.values()) {
					for (int t = 0; t < 3; t++) {
						if (counts[t] >= (t == 2 ? TIER_THREE_SHARE : TIER_SHARE) * SAMPLES) {
							tier = Math.max(tier, t + 1);
						}
					}
				}
				if (day == strikeDay - 1) {
					herdPreTier = tier;
				} else if (tier >= herdPreTier && herdPreTier > 0) {
					herdBackDay = day;
				}
			}
			if (strikeDay > 0) {
				continue;
			}
			for (String pressure : weights.keySet()) {
				if (adapted.get(pressure) >= 0) {
					continue;
				}
				int countered = 0;
				for (int i = 0; i < SAMPLES; i++) {
					if (counters(roll(pools, species, category, speciesGenes, random), pressure(pressure))) {
						countered++;
					}
				}
				if (countered >= ADAPTED_SHARE * SAMPLES) {
					adapted.put(pressure, day);
				}
			}
		}
		List<List<Identifier>> lastMobs = new ArrayList<>();
		for (int i = 0; i < SAMPLES * 5; i++) {
			lastMobs.add(roll(pools, species, category, speciesGenes, random));
		}
		Map<String, Float> finalShare = new LinkedHashMap<>();
		for (String pressure : weights.keySet()) {
			finalShare.put(pressure, share(lastMobs, Set.of(pressure(pressure))));
		}
		Map<String, Float> best = new LinkedHashMap<>();
		for (var entry : speciesGenes) {
			String counter = entry.getValue().counters().identifier().getPath();
			if (weights.containsKey(counter)) {
				best.merge(counter, pools.frequency(species, category, entry.getKey().identifier()), Math::max);
			}
		}
		return new WildRun(type, weights, adapted, finalShare, best);
	}

	/**
	 * The social events of a village of 10 villagers in one game day. A player trades 10 times, the 10 villagers live
	 * a protected day in 8 of 10 days, a raid comes in 1 of 12 days and counts for each villager, a zombie kills or
	 * turns a villager in 1 of 4 days, and a player cures a zombie villager in 1 of 10 days.
	 */
	static final Map<String, Float> VILLAGE_EVENTS = new TreeMap<>(Map.of("trade", 10.0F, "protected", 8.0F,
			"raid", 10.0F / 12.0F, "zombie", 0.25F, "cure", 0.1F));

	/**
	 * The social events of the wandering traders in one game day. A player trades 3 times, and a trader stays its full
	 * time near a golem in 1 of 3 days. The raids and the zombies seldom find a trader.
	 */
	static final Map<String, Float> TRADER_EVENTS = new TreeMap<>(Map.of("trade", 3.0F, "protected", 1.0F / 3.0F,
			"raid", 0.05F, "zombie", 0.1F));

	/**
	 * The result of a social run.
	 *
	 * @param events the events of each social pressure in one day
	 * @param adaptedDays the first day on which a quarter of the mobs carries a gene against each pressure, or -1
	 * @param finalShare the part of the mobs on the last day that carries a gene against each pressure
	 */
	record SocialRun(EntityType<?> species, Map<String, Float> events, Map<String, Integer> adaptedDays,
			Map<String, Float> finalShare) {
	}

	/**
	 * Plays 100 game days of the social events of a species in the temperate category. Each event counts in the pool
	 * with the weight of its pressure file, as {@code Evolution.selectEvent} counts it in the game. A part of an event
	 * in one day comes with that chance.
	 */
	SocialRun socialRun(EntityType<?> type, Map<String, Float> events, long seed) {
		float speed = SPEED * selectionScale;
		RandomSource random = RandomSource.create(seed);
		Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(type);
		var speciesGenes = genesOf(type);
		BiomeCategory category = BiomeCategory.TEMPERATE;
		GenePools pools = new GenePools();
		for (BiomeCategory each : BiomeCategory.values()) {
			for (var entry : speciesGenes) {
				pools.setFrequency(species, each, entry.getKey().identifier(), 0.0F);
			}
		}
		Map<String, Integer> adapted = new LinkedHashMap<>();
		events.keySet().forEach(key -> adapted.put(key, -1));
		pools.decayTo(0L, id -> decayRate(id));
		for (int day = 1; day <= DAYS; day++) {
			for (var event : events.entrySet()) {
				float count = event.getValue();
				int whole = (int) count;
				int times = whole + (random.nextFloat() < count - whole ? 1 : 0);
				DeathCondition condition = DeathCondition.valueOf(event.getKey().toUpperCase(java.util.Locale.ROOT));
				for (int i = 0; i < times; i++) {
					Evolution.select(pools, level.registryAccess(), type, category,
							new DeathContext(level.damageSources().generic(), Set.of(condition)), speed);
				}
			}
			pools.decayTo(day, id -> decayRate(id));
			for (String pressure : events.keySet()) {
				if (adapted.get(pressure) >= 0) {
					continue;
				}
				int countered = 0;
				for (int i = 0; i < SAMPLES; i++) {
					if (counters(roll(pools, species, category, speciesGenes, random), pressure(pressure))) {
						countered++;
					}
				}
				if (countered >= ADAPTED_SHARE * SAMPLES) {
					adapted.put(pressure, day);
				}
			}
		}
		List<List<Identifier>> lastMobs = new ArrayList<>();
		for (int i = 0; i < SAMPLES * 5; i++) {
			lastMobs.add(roll(pools, species, category, speciesGenes, random));
		}
		Map<String, Float> finalShare = new LinkedHashMap<>();
		for (String pressure : events.keySet()) {
			finalShare.put(pressure, share(lastMobs, Set.of(pressure(pressure))));
		}
		return new SocialRun(type, events, adapted, finalShare);
	}

	private static String pick(Map<String, Float> weights, RandomSource random) {
		float roll = random.nextFloat();
		String last = "predator";
		for (var entry : weights.entrySet()) {
			last = entry.getKey();
			roll -= entry.getValue();
			if (roll < 0.0F) {
				return last;
			}
		}
		return last;
	}

	/** The cows of the farm run. */
	static final int FARM_COWS = 40;
	/** The minutes in one game day: the parasite rolls one time each minute. */
	static final int MINUTES_PER_DAY = 20;

	/**
	 * The result of a farm run.
	 *
	 * @param shares the part of the cows with a parasite at the end of each day
	 * @param counter the frequency of the counter gene in the farm
	 */
	record FarmRun(List<Float> shares, float counter) {
		/**
		 * Returns true when the farm shows no parasite after 3 days, or when each cow has one after 10 days with a counter
		 * gene at 30% or more.
		 */
		boolean fails() {
			boolean none = shares.size() >= 3 && shares.subList(0, 3).stream().allMatch(share -> share == 0.0F);
			boolean all = counter >= 0.3F && shares.size() >= 10 && shares.get(9) >= 1.0F;
			return none || all;
		}
	}

	/**
	 * Plays a farm of 40 cows in 6 blocks for 100 days, as the parasite rules of milestone 8 say. All cows are in 4 blocks
	 * of each other for the jump, and they make a dense group and a crowd. With the counter gene at a frequency, each cow
	 * carries it with that chance: it catches a parasite with half the chance, and it loses one after a day.
	 */
	FarmRun farmRun(float counter, long seed) {
		return farmRun(counter, seed, io.github.stivengjekaj.originofspawns.evolution.Parasites.CROWD_JUMP_CHANCE,
				io.github.stivengjekaj.originofspawns.evolution.Parasites.COUNTER_DIVISOR, FARM_TURNOVER);
	}

	/** The cows that the farm kills each day. New clean cows take their places. */
	static final int FARM_TURNOVER = 10;

	/**
	 * Plays the farm with the jump chance of a crowd, the divisor of the catch chance for each counter gene, and the
	 * cows that the farm replaces each day.
	 */
	FarmRun farmRun(float counter, long seed, float crowdJump, float divisor, int turnover) {
		RandomSource random = RandomSource.create(seed);
		boolean[] counters = new boolean[FARM_COWS];
		long[] since = new long[FARM_COWS];
		java.util.Arrays.fill(since, -1L);
		// A cow that loses its parasite cannot catch one until this minute.
		long[] immuneUntil = new long[FARM_COWS];
		long immune = io.github.stivengjekaj.originofspawns.evolution.Parasites.IMMUNE_TICKS * MINUTES_PER_DAY / 24000L;
		for (int cow = 0; cow < FARM_COWS; cow++) {
			counters[cow] = random.nextFloat() < counter;
		}
		List<Float> shares = new ArrayList<>();
		for (int day = 0; day < DAYS; day++) {
			for (int minute = 0; minute < MINUTES_PER_DAY; minute++) {
				long now = (long) day * MINUTES_PER_DAY + minute;
				// The farm kills some cows each day, and new cows of the pool take their places.
				if (minute % Math.max(1, MINUTES_PER_DAY / Math.max(1, turnover)) == 0 && turnover > 0) {
					int replaced = random.nextInt(FARM_COWS);
					since[replaced] = -1L;
					immuneUntil[replaced] = 0L;
					counters[replaced] = random.nextFloat() < counter;
				}
				for (int cow = 0; cow < FARM_COWS; cow++) {
					if (since[cow] >= 0L && counters[cow] && now - since[cow] >= MINUTES_PER_DAY) {
						since[cow] = -1L;
						immuneUntil[cow] = now + immune;
					}
				}
				boolean any = java.util.Arrays.stream(since).anyMatch(time -> time >= 0L);
				if (!any) {
					int member = random.nextInt(FARM_COWS);
					if (now >= immuneUntil[member]
							&& random.nextFloat() < farmChance(io.github.stivengjekaj.originofspawns.evolution.Parasites.NEW_CHANCE,
							counters[member], divisor)) {
						since[member] = now;
					}
					continue;
				}
				for (int host = 0; host < FARM_COWS; host++) {
					if (since[host] < 0L || since[host] == now) {
						continue;
					}
					int target = random.nextInt(FARM_COWS);
					if (since[target] < 0L && now >= immuneUntil[target]
							&& random.nextFloat() < farmChance(crowdJump, counters[target], divisor)) {
						since[target] = now;
					}
				}
			}
			shares.add((float) java.util.Arrays.stream(since).filter(time -> time >= 0L).count() / FARM_COWS);
		}
		return new FarmRun(shares, counter);
	}

	/** The share of the farm that counts as full infection. New clean cows come each day, so it is under 100%. */
	static final float FULL_SHARE = 0.9F;

	/**
	 * Returns the first day on which {@link #FULL_SHARE} of the cows of the farm have a parasite, or -1.
	 */
	static int fullDay(FarmRun run) {
		for (int day = 0; day < run.shares().size(); day++) {
			if (run.shares().get(day) >= FULL_SHARE) {
				return day + 1;
			}
		}
		return -1;
	}

	private static float farmChance(float base, boolean counter, float divisor) {
		return counter ? base / divisor : base;
	}

	/** The kills of the arms race run each day. */
	static final int RACE_KILLS_PER_DAY = 10;

	/**
	 * The result of an arms race run.
	 *
	 * @param leads the lead of each day of the race
	 * @param startDay the day on which the race started, or -1
	 */
	record RaceRun(List<Integer> leads, int startDay) {
		/**
		 * Returns true when the lead stays at +100 or -100 for 10 days.
		 */
		boolean fails() {
			int run = 0;
			for (int lead : leads) {
				run = Math.abs(lead) >= 100 ? run + 1 : 0;
				if (run >= 10) {
					return true;
				}
			}
			return false;
		}

		/**
		 * Returns the number of days on which the side that leads changes. A lead of 0 has no side.
		 */
		int swings() {
			int swings = 0;
			int side = 0;
			for (int lead : leads) {
				int now = Integer.signum(lead);
				if (now != 0 && side != 0 && now != side) {
					swings++;
				}
				if (now != 0) {
					side = now;
				}
			}
			return swings;
		}

		/**
		 * Returns the mean of the size of the lead over the days of the race.
		 */
		double meanSize() {
			return leads.stream().mapToInt(Math::abs).average().orElse(0.0);
		}
	}

	/**
	 * Plays 100 days of wolves that kill 10 skeletons each day in the cold category, with the rules of the arms races.
	 * The killer of each kill is a wolf that the pool rolls. Its genes rise by a part of the selection step, and each
	 * kill is a predator death of a skeleton, 2 times in the race.
	 */
	RaceRun raceRun(EntityType<?> killer, EntityType<?> prey, long seed) {
		return raceRun(killer, prey, seed, 1.0F, 1.0F);
	}

	/**
	 * Plays the arms race run with the killer step and the prey selection times the scales.
	 */
	RaceRun raceRun(EntityType<?> killer, EntityType<?> prey, long seed, float killerScale, float preyScale) {
		RandomSource random = RandomSource.create(seed);
		Identifier killerId = BuiltInRegistries.ENTITY_TYPE.getKey(killer);
		Identifier preyId = BuiltInRegistries.ENTITY_TYPE.getKey(prey);
		var killerGenes = genesOf(killer);
		GenePools pools = new GenePools();
		// Both pools start at their base: each gene at the share of new mobs that get it by mutation alone.
		for (var entry : killerGenes) {
			pools.setFrequency(killerId, BiomeCategory.COLD, entry.getKey().identifier(), entry.getValue().mutationRate());
		}
		for (var entry : genesOf(prey)) {
			pools.setFrequency(preyId, BiomeCategory.COLD, entry.getKey().identifier(), entry.getValue().mutationRate());
		}
		pools.decayTo(0L, id -> decayRate(id));
		io.github.stivengjekaj.originofspawns.evolution.ArmsRaces.Race race = null;
		int startDay = -1;
		List<Integer> leads = new ArrayList<>();
		float speed = SPEED * selectionScale;
		boolean aquatic = IN_WATER.contains(preyId.getPath());
		java.util.Deque<Integer> lastDays = new java.util.ArrayDeque<>();
		for (int day = 1; day <= DAYS; day++) {
			lastDays.addLast(RACE_KILLS_PER_DAY);
			if (lastDays.size() > io.github.stivengjekaj.originofspawns.evolution.ArmsRaces.DAYS) {
				lastDays.removeFirst();
			}
			for (int kill = 0; kill < RACE_KILLS_PER_DAY; kill++) {
				int count = lastDays.stream().mapToInt(Integer::intValue).sum() - (RACE_KILLS_PER_DAY - kill - 1);
				if (race == null && count >= io.github.stivengjekaj.originofspawns.evolution.ArmsRaces.START_KILLS) {
					race = new io.github.stivengjekaj.originofspawns.evolution.ArmsRaces.Race(
							new io.github.stivengjekaj.originofspawns.evolution.ArmsRaces.Pair(killerId, preyId, BiomeCategory.COLD),
							day, -1L, Map.copyOf(pools.pool(killerId, BiomeCategory.COLD)),
							Map.copyOf(pools.pool(preyId, BiomeCategory.COLD)), List.of());
					startDay = day;
				}
				List<Identifier> wolf = roll(pools, killerId, BiomeCategory.COLD, killerGenes, random);
				float step = race != null ? io.github.stivengjekaj.originofspawns.evolution.ArmsRaces.RACE_KILLER_STEP
						: io.github.stivengjekaj.originofspawns.evolution.ArmsRaces.KILLER_STEP;
				Evolution.raiseKiller(pools, genes, killerId, BiomeCategory.COLD, wolf, speed * step * killerScale);
				Set<DeathCondition> facts = categoryFacts(BiomeCategory.COLD, aquatic, random);
				facts.add(DeathCondition.PREDATOR);
				Evolution.select(pools, level.registryAccess(), prey, BiomeCategory.COLD,
						new DeathContext(level.damageSources().generic(), facts), speed * preyScale);
				if (race != null) {
					Evolution.select(pools, level.registryAccess(), prey, BiomeCategory.COLD,
							new DeathContext(level.damageSources().generic(), Set.of(DeathCondition.PREDATOR)), speed * preyScale);
				}
			}
			pools.decayTo(day, id -> decayRate(id));
			if (race != null) {
				leads.add(io.github.stivengjekaj.originofspawns.evolution.ArmsRaces.lead(genes, pools, race));
			}
		}
		return new RaceRun(leads, startDay);
	}

	/** The bow deaths each day of the display run with a bow player. */
	static final int DISPLAY_BOW_DEATHS = 20;

	/**
	 * Plays 100 days of one display gene of the species in the temperate pool: with no pressure, or with 20 bow deaths
	 * each day. A bow death of a mob with the display gene comes 15% more often, as the cost of the gene, and it takes
	 * one selection step from the gene. It returns the frequency of the gene at the end of each day.
	 */
	List<Float> displayRun(EntityType<?> type, Identifier gene, boolean bow, long seed) {
		RandomSource random = RandomSource.create(seed);
		Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(type);
		GenePools pools = new GenePools();
		pools.setFrequency(species, BiomeCategory.TEMPERATE, gene, 0.0F);
		pools.decayTo(0L, id -> decayRate(id));
		List<Float> frequencies = new ArrayList<>();
		for (int day = 1; day <= DAYS; day++) {
			if (bow) {
				for (int death = 0; death < DISPLAY_BOW_DEATHS; death++) {
					Evolution.select(pools, level.registryAccess(), type, BiomeCategory.TEMPERATE,
							new DeathContext(arrow(), categoryFacts(BiomeCategory.TEMPERATE, false, random)), SPEED * selectionScale);
					// The dead mob carries the gene with the chance of its share, which the 15% cost raises.
					float share = pools.frequency(species, BiomeCategory.TEMPERATE, gene);
					float cost = io.github.stivengjekaj.originofspawns.evolution.DisplayGenes.PROJECTILE_MULTIPLIER;
					float carrier = share * cost / (share * cost + 1.0F - share);
					if (random.nextFloat() < carrier) {
						pools.unselect(species, BiomeCategory.TEMPERATE, gene, SPEED * selectionScale
								* genes.getValue(gene).selectionRate());
					}
				}
			}
			pools.decayTo(day, id -> decayRate(id));
			io.github.stivengjekaj.originofspawns.evolution.DisplayGenes.daily(genes, pools);
			frequencies.add(pools.frequency(species, BiomeCategory.TEMPERATE, gene));
		}
		return frequencies;
	}
}
