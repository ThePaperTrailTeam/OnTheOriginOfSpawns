package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.DeathCondition;
import io.github.stivengjekaj.originofspawns.definition.DeathContext;
import io.github.stivengjekaj.originofspawns.definition.Family;
import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.definition.Pressure;
import io.github.stivengjekaj.originofspawns.notebook.Discovery;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModGameRules;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.VillagerDataHolder;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Connects the evolution of the mod to the game.
 */
public final class Evolution {
	private static final long TICKS_PER_DAY = 24000L;
	/**
	 * The species that get no random weapon and no random armor when they spawn.
	 */
	public static final TagKey<EntityType<?>> NO_RANDOM_EQUIPMENT =
			TagKey.create(Registries.ENTITY_TYPE, OriginOfSpawns.id("no_random_equipment"));

	/**
	 * The species that spawn no babies in vanilla ways. Their babies come only from a gene, such as Runt.
	 */
	/**
	 * The species that ride no mob in vanilla ways, for example the spider that carries a skeleton. A gene can still
	 * make a jockey.
	 */
	public static final TagKey<EntityType<?>> NO_VANILLA_JOCKEYS =
			TagKey.create(Registries.ENTITY_TYPE, OriginOfSpawns.id("no_vanilla_jockeys"));

	public static final TagKey<EntityType<?>> NO_VANILLA_BABIES =
			TagKey.create(Registries.ENTITY_TYPE, OriginOfSpawns.id("no_vanilla_babies"));

	/**
	 * The species that do not pick up items, unless a gene lets them.
	 */
	public static final TagKey<EntityType<?>> NO_ITEM_PICKUP =
			TagKey.create(Registries.ENTITY_TYPE, OriginOfSpawns.id("no_item_pickup"));

	private static final long SUN_BURN_TICKS = 200L;
	private static final int SPOTTED_SECONDS = 2;
	private static final double SPOT_MIN_DISTANCE = 8.0;
	private static final double SPOT_RANGE = 48.0;
	/**
	 * The cosine of the half angle of the view of a player, about 70 degrees.
	 */
	private static final double SPOT_VIEW_COS = 0.34;
	/**
	 * A look at a mob counts for the unseen state for 3 seconds.
	 */
	private static final long LOOK_TICKS = 60L;
	/**
	 * A player looks at a mob only in this range.
	 */
	private static final double LOOK_RANGE = 32.0;
	private static final CrowdTracker CROWDS = new CrowdTracker();

	/**
	 * The decay rate of a gene that the data packs no longer have.
	 */
	private static final float DEFAULT_DECAY_RATE = 0.01F;
	private Evolution() {
	}

	public static void register() {
		ServerEntityEvents.ENTITY_LOAD.register(Evolution::onLoad);
		ServerEntityEvents.ENTITY_UNLOAD.register(KinGroups::onUnload);
		Parasites.register();
		net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents.AFTER_ENTITY_CHANGE_LEVEL.register(
				(original, entity, origin, destination) -> Founders.onPortal(entity, destination));
		GeneFarm.register();
		ServerLivingEntityEvents.AFTER_DEATH.register(Evolution::onDeath);
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			GeneCombat.onHurt(entity, source);
			if (!blocked && damageTaken > 0.0F && entity instanceof Mob hurt && source.getEntity() instanceof Player player
					&& hurt.level() instanceof ServerLevel level) {
				KinGroups.onPlayerHurt(hurt, player, level);
			}
			GeneFarm.onHurt(entity, source);
			if (!blocked && damageTaken > 0.0F && source.getEntity() instanceof ServerPlayer fighter && fighter != entity) {
				io.github.stivengjekaj.originofspawns.player.PlayerActivities.record(fighter,
						io.github.stivengjekaj.originofspawns.definition.PlayerActivity.FIGHT, damageTaken,
						source.getDirectEntity() == fighter);
				if (source.getDirectEntity() == fighter) {
					io.github.stivengjekaj.originofspawns.player.PlayerPerks.onMeleeHit(fighter, entity);
				}
			}
			if (!blocked && damageTaken > 0.0F) {
				io.github.stivengjekaj.originofspawns.player.PlayerPerks.onTameHurt(entity, damageTaken);
			}
			if (!blocked && damageTaken > 0.0F && source.getDirectEntity() != null
					&& source.getDirectEntity().hasAttached(ModAttachments.SPIT)) {
				GeneCombat.onSpitHit(source.getDirectEntity().getAttached(ModAttachments.SPIT), entity, source.getEntity());
			}
			GeneBlasts.onBlastHit(entity, source, damageTaken, blocked);
			if (!blocked && damageTaken > 0.0F && source.getEntity() instanceof Mob attacker && attacker != entity
					&& attacker.getVehicle() instanceof Mob mount && mount.hasAttached(ModAttachments.GENES)) {
				GeneRavagers.riderHit(mount);
			}
			// An arrow that a shield stops, or that does no damage, gives none of its effects.
			if (!blocked && damageTaken > 0.0F && source.getDirectEntity() instanceof Projectile
					&& source.getEntity() instanceof Mob mob && mob != entity && mob.hasAttached(ModAttachments.GENES)) {
				GeneCombat.onProjectileHit(mob, entity);
				GeneCombat.breakArmor(mob, entity, damageTaken, true);
			}
			if (!blocked && damageTaken > 0.0F && source.getDirectEntity() instanceof Mob mob && mob != entity
					&& mob.hasAttached(ModAttachments.GENES)) {
				GeneCombat.breakArmor(mob, entity, damageTaken, false);
			}
		});
		ServerTickEvents.END_SERVER_TICK.register(Evolution::decay);
		DelayedTasks.register();
		TemporaryBlocks.register();
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> CROWDS.clear());
	}

	/**
	 * The time after a block with a shield in which a kill counts for the shield pressure.
	 */
	private static final long SHIELD_TICKS = 200L;

	/**
	 * The distance from its heart past which the death of a creaking from a broken heart counts for heart_far.
	 */
	private static final double HEART_FAR_BLOCKS = 16.0;

	/**
	 * The time before the heart break in which a trail of the heart counts for heart_trail: 30 seconds.
	 */
	private static final long HEART_TRAIL_TICKS = 600L;

	/**
	 * Returns true if the entity holds its shield up now, or blocked a hit with it in the last 10 seconds.
	 */
	public static boolean usedShield(LivingEntity entity, long now) {
		long blocked = entity.getAttachedOrElse(ModAttachments.SHIELD_BLOCK, -SHIELD_TICKS - 1L);
		return entity.isBlocking() || now - blocked <= SHIELD_TICKS;
	}

	private static void onLoad(Entity entity, ServerLevel level) {
		if (entity instanceof net.minecraft.world.entity.item.PrimedTnt) {
			GeneCreakings.onTntLit(level, entity);
		}
		if (!(entity instanceof Mob mob)) {
			return;
		}
		// A mob that spawned now gets no item pickup. A gene can give it back in onSpawn.
		if (mob.hasAttached(ModAttachments.SPAWN_REASON) && mob.getType().builtInRegistryHolder().is(NO_ITEM_PICKUP)) {
			mob.setCanPickUpLoot(false);
		}
		GeneFarm.onLoad(mob);
		// A boss with a lineage gets the genes of its lineage level, not genes of a pool.
		var boss = Lineage.bossOf(level.getServer(), mob.getType());
		if (boss.isPresent()) {
			if (!mob.hasAttached(ModAttachments.GENES)) {
				Lineage.onSpawn(mob, level, boss.get());
			}
			GeneBehaviors.installGoals(mob);
			return;
		}
		// A tame mob gets no new genes. A baby that its parents make gets genes, also when it is tame at birth.
		boolean bred = mob.getAttached(ModAttachments.SPAWN_REASON) == EntitySpawnReason.BREEDING;
		if (!mob.hasAttached(ModAttachments.GENES) && (bred || !NeutralMobs.outsidePool(mob))) {
			// A bred baby takes the genes of its parents. With no parents in the world, it takes genes from the pool.
			// A species with no pool, such as the mule, gets genes only from its parents.
			if (!(bred && Breeding.inheritGenes(mob, level)) && !NeutralMobs.hasNoPool(mob)) {
				rollGenes(mob, level);
			}
			// A baby of a named line joins the line, with its genes. Each bred baby is kept for the trees of the lines.
			if (bred) {
				BreedingLines.get(level.getServer()).add(mob, level);
				BreedingLines.get(level.getServer()).record(mob, level);
			}
			if (mob.hasAttached(ModAttachments.GENES)) {
				EntitySpawnReason reason = mob.getAttachedOrElse(ModAttachments.SPAWN_REASON, EntitySpawnReason.LOAD);
				GeneBehaviors.onSpawn(mob, level, reason);
				GeneWild.onSpawn(mob, reason);
			}
			// A new mob joins the kin group of its spawn pack, or starts its own. A bred baby joined its parents.
			// A mob of another mod joins no kin group, until a data pack gives its species a gene.
			if (mob.hasAttached(ModAttachments.SPAWN_REASON)
					&& joinsKinGroups(level.registryAccess().lookupOrThrow(ModRegistries.GENE), mob.getType())) {
				KinGroups.onSpawn(mob, level, mob.getAttached(ModAttachments.SPAWN_REASON));
			}
		}
		// The genes exist now, so the captain of a new patrol or raid wave can be chosen.
		if (mob instanceof net.minecraft.world.entity.monster.PatrollingMonster patroller
				&& mob.hasAttached(ModAttachments.SPAWN_REASON)) {
			Captains.onJoin(patroller, level);
		}
		if (mob.hasAttached(ModAttachments.GENES)) {
			// A mob from an older version has no birth time, so its age starts now.
			if (!mob.hasAttached(ModAttachments.BORN)) {
				mob.setAttached(ModAttachments.BORN, level.getGameTime());
			}
			GeneBehaviors.installGoals(mob);
		}
	}

	/**
	 * Gives a new mob its genes from the pool of its species in the category of its biome.
	 * A mob of a species that no gene can go to gets no genes.
	 */
	/**
	 * Makes the carried genes of a mob from a list of genes: it finds the family from the tags of the genes and their
	 * frequencies in the pool of the mob.
	 */
	public static CarriedGenes carry(ServerLevel level, Mob mob, List<Identifier> genes) {
		Registry<Gene> registry = level.registryAccess().lookupOrThrow(ModRegistries.GENE);
		Identifier species = NeutralMobs.poolSpecies(mob.getType());
		BiomeCategory category = BiomeCategory.of(level.getBiome(mob.blockPosition()));
		GenePools pools = GenePools.get(level.getServer());
		List<FamilyResult.TaggedGene> tagged = new ArrayList<>();
		for (Identifier id : genes) {
			Gene gene = registry.getValue(id);
			if (gene != null) {
				tagged.add(new FamilyResult.TaggedGene(gene.family(), gene.subFamily(),
						pools.frequency(species, category, id)));
			}
		}
		return new CarriedGenes(genes, FamilyResult.of(tagged, new FamilyResult.Rules(
				twoPerFamily(registry, mob.getType(), tagged), professionFamily(level, mob, tagged))));
	}

	/**
	 * Returns the family that the profession of a villager gives 2 points to.
	 * A baby has no profession, so it gets no points. If more than one family lists the profession, for example a
	 * family of a data pack, the family in the namespace of the families of the genes comes first.
	 */
	private static Optional<Identifier> professionFamily(ServerLevel level, Mob mob,
			List<FamilyResult.TaggedGene> tagged) {
		if (!(mob instanceof VillagerDataHolder holder) || mob.isBaby()) {
			return Optional.empty();
		}
		Holder<VillagerProfession> profession = holder.getVillagerData().profession();
		List<Identifier> matches = new ArrayList<>();
		for (Map.Entry<ResourceKey<Family>, Family> entry : level.registryAccess().lookupOrThrow(ModRegistries.FAMILY)
				.entrySet()) {
			Family family = entry.getValue();
			if (family.species().contains(mob.getType().builtInRegistryHolder())
					&& family.professions().contains(profession)) {
				matches.add(entry.getKey().identifier());
			}
		}
		Set<String> namespaces = new HashSet<>();
		tagged.forEach(gene -> namespaces.add(gene.family().getNamespace()));
		return matches.stream().sorted(java.util.Comparator.<Identifier, Boolean>comparing(
				id -> !namespaces.contains(id.getNamespace())).thenComparing(java.util.Comparator.naturalOrder()))
				.findFirst();
	}

	/**
	 * Returns the family of a list of genes of a species, with the frequencies of the genes in a pool. It uses the
	 * family rules of the species, with no bonus of a profession.
	 */
	public static FamilyResult familyOf(Registry<Gene> registry, EntityType<?> type, List<Identifier> genes,
			Map<Identifier, Float> frequencies) {
		List<FamilyResult.TaggedGene> tagged = new ArrayList<>();
		for (Identifier id : genes) {
			Gene gene = registry.getValue(id);
			if (gene != null) {
				tagged.add(new FamilyResult.TaggedGene(gene.family(), gene.subFamily(), frequencies.getOrDefault(id, 0.0F)));
			}
		}
		return FamilyResult.of(tagged, new FamilyResult.Rules(twoPerFamily(registry, type, tagged), Optional.empty()));
	}

	/**
	 * Returns true when a mob of the type joins kin groups. A mob of the game or of this mod always joins. A mob of
	 * another mod joins only when a gene names its species.
	 */
	public static boolean joinsKinGroups(Registry<Gene> genes, EntityType<?> type) {
		Identifier id = EntityType.getKey(type);
		// The namespace check comes first, so that a mob of the game does not read the gene registry at each spawn.
		return joinsKinGroups(id, false) || genes.stream().anyMatch(gene -> gene.carriedBy(type));
	}

	/**
	 * Returns true when a mob of the type with this id joins kin groups. The second value tells if a gene names the
	 * species.
	 */
	public static boolean joinsKinGroups(Identifier type, boolean carriesGene) {
		return type.getNamespace().equals("minecraft") || type.getNamespace().equals(OriginOfSpawns.MOD_ID) || carriesGene;
	}

	/**
	 * Returns true when each family of the carried genes has at most 2 genes for the species.
	 * A species with 10 genes has 2 genes in each family, and its pure rule is different.
	 */
	private static boolean twoPerFamily(Registry<Gene> registry, EntityType<?> type,
			List<FamilyResult.TaggedGene> tagged) {
		Map<Identifier, Integer> counts = new HashMap<>();
		for (Gene gene : registry) {
			if (gene.carriedBy(type)) {
				counts.merge(gene.family(), 1, Integer::sum);
			}
		}
		for (FamilyResult.TaggedGene gene : tagged) {
			if (counts.getOrDefault(gene.family(), 0) > 2) {
				return false;
			}
		}
		return !tagged.isEmpty();
	}

	public static void rollGenes(Mob mob, ServerLevel level) {
		Registry<Gene> registry = level.registryAccess().lookupOrThrow(ModRegistries.GENE);
		Identifier species = NeutralMobs.poolSpecies(mob.getType());
		BiomeCategory category = BiomeCategory.of(level.getBiome(mob.blockPosition()));
		GenePools pools = GenePools.get(level.getServer());
		io.github.stivengjekaj.originofspawns.galapagos.IslePools.ensure(level, species, mob.getType(), mob.blockPosition());
		Optional<LocalPool> local = LocalPools.get(level.getServer()).at(species, level.dimension(), mob.blockPosition());

		long day = today(level.getServer());
		float mutation = PopulationEvents.get(level.getServer()).mutationMultiplier(local.map(PopulationEvents.PoolRef::of)
				.orElseGet(() -> PopulationEvents.PoolRef.of(species, category)), day);
		List<GeneRoller.Candidate> candidates = new ArrayList<>();
		for (Map.Entry<ResourceKey<Gene>, Gene> entry : registry.entrySet()) {
			if (entry.getValue().carriedBy(mob.getType())) {
				Identifier id = entry.getKey().identifier();
				float frequency = local.map(pool -> pool.genes().frequency(id))
						.orElseGet(() -> pools.frequency(species, category, id));
				candidates.add(new GeneRoller.Candidate(id, frequency,
						Math.min(1.0F, entry.getValue().mutationRate() * mutation)));
			}
		}
		if (candidates.isEmpty()) {
			return;
		}

		List<Identifier> rolled = GeneRoller.roll(candidates, mob.getRandom());
		CarriedGenes carried = carry(level, mob, rolled);
		mob.setAttached(ModAttachments.GENES, carried);
		Founders.markOrigin(mob, level, category, local);
		GeneEffects.applyAttributes(mob, GeneEffects.sources(level.registryAccess(), carried));
		// A mob in a border biome can be a hybrid with a gene of a kin species.
		Hybrids.onSpawn(mob, level);
		carried = mob.getAttached(ModAttachments.GENES);
		// A mob of a pool with vestigial genes can show each one as a faded mark.
		List<Identifier> faded = VestigialGenes.get(level.getServer()).roll(species, category, carried.genes(), mob.getRandom());
		if (!faded.isEmpty()) {
			carried = carried.withVestigial(faded);
			mob.setAttached(ModAttachments.GENES, carried);
		}
		// The first mob of a family in a category is the split of the family, for the tree of the notebook.
		if (carried.family().kind() == FamilyResult.Kind.PURE
				&& PopulationEvents.get(level.getServer()).radiating(category, day)) {
			PopulationEvents.get(level.getServer()).countRadiationFamily(category, carried.family().translationKey());
		}
		if (carried.family().kind() != FamilyResult.Kind.NEUTRAL) {
			io.github.stivengjekaj.originofspawns.notebook.SplitDays.get(level.getServer()).record(species, category,
					carried.family().translationKey(), today(level.getServer()));
		}
	}

	/**
	 * Counts a death for each pressure that it matches. Each gene that counters one of these pressures rises
	 * in the pool of the species, in the category of the biome where the mob died.
	 * A player that a mob kills also makes the genes of the killer rise.
	 */
	public static void onDeath(LivingEntity entity, DamageSource source) {
		if (!(entity.level() instanceof ServerLevel level)) {
			return;
		}
		if (entity instanceof Player player) {
			GeneAnger.onPlayerDeath(level, player);
		}
		if (entity instanceof Player && source.getEntity() instanceof Mob killer) {
			if (entity instanceof ServerPlayer victim) {
				Discovery.learn(victim, killer);
				if (countersPerks(victim, killer)) {
					io.github.stivengjekaj.originofspawns.notebook.Records.grant(victim, io.github.stivengjekaj.originofspawns.notebook.Records.DIFFICULTIES_ON_THEORY);
				}
			}
			onPlayerKilled(level, killer, source);
			raiseVictim(entity, source);
		}
		if (!(entity instanceof Mob mob)) {
			return;
		}
		if (source.getEntity() instanceof ServerPlayer slayer) {
			io.github.stivengjekaj.originofspawns.player.PlayerActivities.onKill(slayer, mob);
			if (mob.hasAttached(ModAttachments.GENES)) {
				io.github.stivengjekaj.originofspawns.notebook.Records.grant(slayer, io.github.stivengjekaj.originofspawns.notebook.Records.STRUGGLE_FOR_EXISTENCE);
			}
		}
		if (source.getEntity() instanceof Player
				&& Extinction.onPlayerKill(level, mob, today(level.getServer()))
						== Extinction.Result.EXTINCT && source.getEntity() instanceof ServerPlayer slayer) {
			io.github.stivengjekaj.originofspawns.notebook.Records.grant(slayer, io.github.stivengjekaj.originofspawns.notebook.Records.EXTINCTION);
		}
		if (source.getEntity() instanceof ServerPlayer killer) {
			Discovery.learn(killer, mob);
		}
		if (mob.hasAttached(ModAttachments.PEDIGREE)) {
			BreedingLines.get(level.getServer()).markDead(mob.getUUID());
		}
		Lineage.bossOf(level.getServer(), mob.getType()).ifPresent(boss -> Lineage.onDefeat(mob, level, boss));
		if (mob instanceof net.minecraft.world.entity.boss.wither.WitherBoss && source.getEntity() instanceof Player) {
			MassExtinctions.onWitherKilled(level, mob.blockPosition());
		}
		GeneCombat.onDeath(mob, level, source);
		if (Parasites.Kind.of(mob.getType()).isPresent()) {
			ParasiteCounts.get(level.getServer()).count(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()),
					BiomeCategory.of(level.getBiome(mob.blockPosition())), today(level.getServer()), Parasites.has(mob));
		}
		Parasites.onDeath(mob, level);
		// The death of a tame mob does not count in the pool.
		if (NeutralMobs.outsidePool(mob) || NeutralMobs.borrowsPool(mob)) {
			return;
		}
		Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
		BiomeCategory category = BiomeCategory.of(level.getBiome(mob.blockPosition()));
		selectAt(level, mob.getType(), mob.blockPosition(), new DeathContext(source, facts(mob, source, level)),
				source.getEntity() instanceof Player, true);
		if (source.getEntity() instanceof Mob killer && isMobKill(killer, mob)) {
			onMobKill(level, killer, mob, category, source);
		}
		if (source.getEntity() instanceof Player && source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)) {
			DisplayGenes.onProjectileKill(mob, level, speed(level));
		}

		List<CrowdTracker.Death> crowd = CROWDS.add(new CrowdTracker.Death(level.dimension(), species, category,
				mob.position(), level.getGameTime(), false));
		for (CrowdTracker.Death death : crowd) {
			select(level, mob.getType(), death.category(), new DeathContext(source, Set.of(DeathCondition.CROWD)));
		}
	}

	/**
	 * Returns true if the killer mob carries a gene that counters the pressure of a perk of the player.
	 */
	public static boolean countersPerks(ServerPlayer player, Mob killer) {
		CarriedGenes carried = killer.getAttached(ModAttachments.GENES);
		if (carried == null) {
			return false;
		}
		var perks = player.level().registryAccess().lookupOrThrow(ModRegistries.PERK);
		java.util.Set<ResourceKey<Pressure>> pressures = new java.util.HashSet<>();
		for (var slot : io.github.stivengjekaj.originofspawns.player.PlayerEvolution.of(player).slots) {
			slot.perk().map(perks::getValue).flatMap(io.github.stivengjekaj.originofspawns.definition.Perk::pressure)
					.ifPresent(pressures::add);
		}
		Registry<Gene> genes = player.level().registryAccess().lookupOrThrow(ModRegistries.GENE);
		return carried.genes().stream().map(genes::getValue)
				.anyMatch(gene -> gene != null && pressures.stream().anyMatch(gene::counters));
	}

	/**
	 * Raises the genes that a killer mob carries, and counts the player death pressure for its species.
	 */
	public static void onPlayerKilled(ServerLevel level, Mob killer, DamageSource source) {
		GeneRavagers.onPlayerKilled(killer);
		GeneBehaviors.selfEffectAfter(killer, GeneEffect.Action.KILL);
		GeneBehaviors.targetAfterKill(killer);
		if (GeneEffects.of(killer).anyMatch(GeneEffect.ChargeAfterKill.class::isInstance)) {
			killer.setAttached(ModAttachments.LASER_READY, true);
		}
		// The kill of a tame mob does not count in the pool.
		if (NeutralMobs.outsidePool(killer) || NeutralMobs.borrowsPool(killer)) {
			return;
		}
		CarriedGenes carried = killer.getAttached(ModAttachments.GENES);
		Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(killer.getType());
		BiomeCategory category = BiomeCategory.of(level.getBiome(killer.blockPosition()));
		if (carried != null) {
			raiseKiller(GenePools.get(level.getServer()), level.registryAccess().lookupOrThrow(ModRegistries.GENE),
					species, category, carried.genes(), speed(level));
		}
		select(level, killer.getType(), category, new DeathContext(source, Set.of(DeathCondition.PLAYER_DEATH)));
	}

	/**
	 * Returns true if a player controls the mob: it is tame, a player leads it, or a player rides it.
	 */
	public static boolean playerControls(Mob mob) {
		return mob instanceof net.minecraft.world.entity.TamableAnimal tame && tame.isTame()
				|| mob instanceof net.minecraft.world.entity.animal.equine.AbstractHorse horse && horse.isTamed()
				|| mob.getLeashHolder() instanceof Player
				|| mob.getControllingPassenger() instanceof Player;
	}

	/**
	 * Returns true for a mob kill: a kill of a mob by a mob of another species that no player controls.
	 */
	public static boolean isMobKill(Mob killer, Mob prey) {
		return killer != prey && killer.getType() != prey.getType() && !playerControls(killer);
	}

	/**
	 * Counts a mob kill for the arms races. The genes of the killer rise by a part of the selection step, and in a race
	 * the predator death of the prey counts 2 times for the prey genes against predators.
	 */
	public static void onMobKill(ServerLevel level, Mob killer, Mob prey, BiomeCategory preyCategory, DamageSource source) {
		if (NeutralMobs.outsidePool(killer) || NeutralMobs.borrowsPool(killer)) {
			return;
		}
		MinecraftServer server = level.getServer();
		long day = today(server);
		Identifier killerId = BuiltInRegistries.ENTITY_TYPE.getKey(killer.getType());
		Identifier preyId = BuiltInRegistries.ENTITY_TYPE.getKey(prey.getType());
		GenePools pools = GenePools.get(server);
		Optional<ArmsRaces.Race> race = ArmsRaces.get(server).onKill(server, pools,
				new ArmsRaces.Pair(killerId, preyId, preyCategory), day);
		CarriedGenes carried = killer.getAttached(ModAttachments.GENES);
		BiomeCategory killerCategory = BiomeCategory.of(level.getBiome(killer.blockPosition()));
		PopulationEvents events = PopulationEvents.get(server);
		if (carried != null) {
			float step = race.isPresent() ? ArmsRaces.RACE_KILLER_STEP : ArmsRaces.KILLER_STEP;
			float multiplier = events.selectionMultiplier(PopulationEvents.PoolRef.of(killerId, killerCategory), day);
			raiseKiller(pools, level.registryAccess().lookupOrThrow(ModRegistries.GENE), killerId, killerCategory,
					carried.genes(), speed(level) * step * multiplier);
		}
		if (race.isPresent()) {
			// The race doubles the predator death of the prey, inside the cap of the event multipliers.
			float multiplier = events.selectionMultiplier(PopulationEvents.PoolRef.of(preyId, preyCategory), day);
			float extra = Math.min(multiplier * ArmsRaces.RACE_PREY_MULTIPLIER, PopulationEvents.MAX_SELECTION) - multiplier;
			if (extra > 0.0F) {
				select(pools, level.registryAccess(), prey.getType(), preyCategory,
						new DeathContext(source, Set.of(DeathCondition.PREDATOR)), speed(level) * extra);
			}
		}
	}

	private static void raiseVictim(LivingEntity entity, DamageSource source) {
		if (entity instanceof Player player && source.getEntity() instanceof Mob killer
				&& player.level() instanceof ServerLevel level) {
			GeneBehaviors.raiseVictim(killer, player, level);
		}
	}

	/**
	 * Returns the speed of evolution of the world. It multiplies the selection rate of each gene. The gamerule
	 * {@code originofspawns:evolution_speed} sets it in percent. The default, -1, follows the difficulty.
	 */
	public static float speed(ServerLevel level) {
		return speed(level.getDifficulty(), level.getGameRules().get(ModGameRules.EVOLUTION_SPEED));
	}

	/**
	 * Returns the speed of evolution for the difficulty and the gamerule value: 0 on Peaceful, 0.5 on Easy, 1 on
	 * Normal, and 1.5 on Hard. A gamerule value of 0 or more overrides the difficulty, in percent.
	 */
	public static float speed(net.minecraft.world.Difficulty difficulty, int rule) {
		if (rule >= 0) {
			return rule / 100.0F;
		}
		return switch (difficulty) {
			case PEACEFUL -> 0.0F;
			case EASY -> 0.5F;
			case NORMAL -> 1.0F;
			case HARD -> 1.5F;
		};
	}

	/**
	 * Raises each gene of the species that counters a pressure that the context matches.
	 */
	public static void select(ServerLevel level, EntityType<?> type, BiomeCategory category, DeathContext context) {
		select(level, type, category, context, List.of());
	}

	/**
	 * Raises each gene of the species that counters a pressure that the context matches, or one of the extra
	 * pressures of the season with weight 0.5.
	 */
	public static void select(ServerLevel level, EntityType<?> type, BiomeCategory category, DeathContext context,
			List<Identifier> season) {
		long day = today(level.getServer());
		Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(type);
		float events = PopulationEvents.get(level.getServer()).selectionMultiplier(
				PopulationEvents.PoolRef.of(species, category), day);
		GenePools pools = GenePools.get(level.getServer());
		VestigialGenes vestigial = VestigialGenes.get(level.getServer());
		// A vestigial gene rises 2 times faster under its own pressure, inside the cap of the event multipliers.
		select(level.registryAccess(), type, context, speed(level) * events, (gene, rate) -> pools.select(species, category,
				gene, rate * vestigial.factor(species, category, gene, events)), season);
	}

	/**
	 * Raises each gene of the species that counters a pressure that the context matches, in the pools. The balance
	 * simulation uses this method with pools of its own.
	 */
	public static void select(GenePools pools, net.minecraft.core.RegistryAccess access, EntityType<?> type,
			BiomeCategory category, DeathContext context, float speed) {
		Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(type);
		select(access, type, context, speed, (gene, rate) -> pools.select(species, category, gene, rate));
	}

	/**
	 * Raises each gene of the species that counters a pressure that the context matches, with the raise function.
	 *
	 * @return the ids of the pressures that the context matches
	 */
	public static List<String> select(net.minecraft.core.RegistryAccess access, EntityType<?> type, DeathContext context,
			float speed, java.util.function.BiConsumer<Identifier, Float> raise) {
		return select(access, type, context, speed, raise, List.of());
	}

	/**
	 * Raises each gene of the species that counters a pressure that the context matches, or one of the extra pressures
	 * of the season. A season pressure counts with weight 0.5, and it adds to the same pressure of the death.
	 *
	 * @return the ids of the pressures that the context matches
	 */
	public static List<String> select(net.minecraft.core.RegistryAccess access, EntityType<?> type, DeathContext context,
			float speed, java.util.function.BiConsumer<Identifier, Float> raise, List<Identifier> season) {
		Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(type);
		Map<ResourceKey<Pressure>, Float> matched = new HashMap<>();
		for (Map.Entry<ResourceKey<Pressure>, Pressure> entry : access.lookupOrThrow(ModRegistries.PRESSURE).entrySet()) {
			if (entry.getValue().matches(context)) {
				matched.put(entry.getKey(), entry.getValue().weightFor(species));
			}
		}
		for (Identifier extra : season) {
			ResourceKey<Pressure> key = ResourceKey.create(ModRegistries.PRESSURE, extra);
			Pressure pressure = access.lookupOrThrow(ModRegistries.PRESSURE).getValue(key);
			if (pressure != null) {
				matched.merge(key, Seasons.WEIGHT * pressure.weightFor(species), Float::sum);
			}
		}
		List<String> ids = matched.keySet().stream().map(key -> key.identifier().toString()).toList();
		if (matched.isEmpty() || speed <= 0.0F) {
			return ids;
		}
		for (Map.Entry<ResourceKey<Gene>, Gene> entry : genesOf(access.lookupOrThrow(ModRegistries.GENE), type)) {
			Gene gene = entry.getValue();
			Float weight = gene.weightIn(matched);
			if (weight != null) {
				raise.accept(entry.getKey().identifier(), speed * gene.selectionRate() * weight);
			}
		}
		return ids;
	}

	/**
	 * Counts a death or an event of a mob at its place: in the local pool of its species there, or else in the pool
	 * of its category.
	 */
	public static void selectAt(ServerLevel level, EntityType<?> type, net.minecraft.core.BlockPos pos, DeathContext context,
			boolean playerKill, boolean death) {
		Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(type);
		if (death) {
			List<Map.Entry<ResourceKey<Pressure>, Pressure>> matched = level.registryAccess().lookupOrThrow(ModRegistries.PRESSURE)
					.entrySet().stream().filter(entry -> entry.getValue().matches(context)).toList();
			WorldGenes.record(level.getServer(), species, matched, today(level.getServer()));
		}
		io.github.stivengjekaj.originofspawns.galapagos.IslePools.ensure(level, species, type, pos);
		Optional<LocalPool> local = LocalPools.get(level.getServer()).at(species, level.dimension(), pos);
		if (death) {
			List<String> pressureIds = level.registryAccess().lookupOrThrow(ModRegistries.PRESSURE).entrySet().stream()
					.filter(entry -> entry.getValue().matches(context)).map(entry -> entry.getKey().identifier().toString())
					.toList();
			RedQueen.onDeath(level.getServer(), local.map(pool -> RedQueen.localKey(pool.id())).orElseGet(() ->
					RedQueen.poolKey(species, BiomeCategory.of(level.getBiome(pos)))), pressureIds, playerKill);
		}
		BiomeCategory placeCategory = BiomeCategory.of(level.getBiome(pos));
		List<Identifier> season = death ? Seasons.pressures(level, placeCategory) : List.of();
		if (local.isEmpty()) {
			BiomeCategory category = placeCategory;
			select(level, type, category, context, season);
			if (death) {
				PopulationEvents.get(level.getServer()).countDeath(PopulationEvents.PoolRef.of(species, category),
						today(level.getServer()));
			}
			return;
		}
		LocalPool pool = local.get();
		long day = today(level.getServer());
		PopulationEvents events = PopulationEvents.get(level.getServer());
		float multiplier = events.selectionMultiplier(PopulationEvents.PoolRef.of(pool), day) * pool.speed();
		List<String> keys = new ArrayList<>(select(level.registryAccess(), type, context, speed(level) * multiplier,
				(gene, rate) -> pool.genes().setFrequency(gene, pool.genes().frequency(gene)
						+ Math.min(rate, 1.0F) * (1.0F - pool.genes().frequency(gene))), season));
		if (playerKill) {
			keys.add("player");
		}
		pool.count(day, keys);
		LocalPools.get(level.getServer()).changed();
		if (playerKill) {
			Bottlenecks.onLocalKill(level.getServer(), events, GenePools.get(level.getServer()), LocalPools.get(level.getServer()),
					pool, day);
		}
	}

	/**
	 * Counts an event that is not a death for the mob, for example a trade. The pressures of the condition raise the
	 * genes of the species of the mob, in the category of its biome. An event mob with no genes counts too, because
	 * the pool belongs to the species.
	 */
	public static void selectEvent(ServerLevel level, net.minecraft.world.entity.LivingEntity mob, DeathCondition condition) {
		selectAt(level, mob.getType(), mob.blockPosition(), new DeathContext(level.damageSources().generic(), Set.of(condition)),
				false, false);
	}

	/**
	 * Counts an event that is not a death for the species in the category.
	 */
	public static void selectEvent(ServerLevel level, EntityType<?> type, BiomeCategory category, DeathCondition condition) {
		select(level, type, category, new DeathContext(level.damageSources().generic(), Set.of(condition)));
	}

	/**
	 * Raises each gene that a mob that killed a player carries, in the pools.
	 */
	public static void raiseKiller(GenePools pools, Registry<Gene> genes, Identifier species, BiomeCategory category,
			List<Identifier> carried, float speed) {
		for (Identifier id : carried) {
			Gene gene = genes.getValue(id);
			if (gene != null) {
				pools.select(species, category, id, speed * gene.selectionRate());
			}
		}
	}

	private static final Map<Registry<Gene>, Map<EntityType<?>, List<Map.Entry<ResourceKey<Gene>, Gene>>>> GENES_OF =
			java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

	/**
	 * Returns the genes that a species can carry. The list is kept for each gene registry, so that a death does not
	 * look at all genes.
	 */
	public static List<Map.Entry<ResourceKey<Gene>, Gene>> genesOf(Registry<Gene> registry, EntityType<?> type) {
		return GENES_OF.computeIfAbsent(registry, r -> new java.util.concurrent.ConcurrentHashMap<>())
				.computeIfAbsent(type, t -> registry.entrySet().stream().filter(e -> e.getValue().carriedBy(t))
						.<Map.Entry<ResourceKey<Gene>, Gene>>map(e -> Map.entry(e.getKey(), e.getValue())).toList());
	}

	/**
	 * Finds the facts of the death of a mob, except the crowd fact. The crowd fact needs the other deaths.
	 */
	public static Set<DeathCondition> facts(Mob mob, DamageSource source, ServerLevel level) {
		Set<DeathCondition> facts = EnumSet.noneOf(DeathCondition.class);
		long now = level.getGameTime();
		CombatRecord combat = mob.getAttachedOrElse(ModAttachments.COMBAT, CombatRecord.NONE);
		DeathTrace trace = mob.getAttachedOrElse(ModAttachments.TRACE, DeathTrace.NONE);
		if (combat.targetedPlayer() && !combat.damagedPlayer()) {
			facts.add(DeathCondition.UNREACHED);
		}
		if (source.is(DamageTypeTags.IS_FIRE) && isSunBurning(mob, now)) {
			facts.add(DeathCondition.SUNLIGHT);
		}
		if (source.getEntity() instanceof Player player) {
			if (trace.criticalTime() == now) {
				facts.add(DeathCondition.CRITICAL);
			}
			if (trace.spotter().filter(player.getUUID()::equals).isPresent() && trace.spottedSeconds() >= SPOTTED_SECONDS) {
				facts.add(DeathCondition.SPOTTED);
			}
		}
		if (source.getEntity() instanceof IronGolem) {
			facts.add(DeathCondition.GOLEM);
		}
		if (source.getEntity() instanceof Mob killer && killer != mob && isMobKill(killer, mob)) {
			facts.add(DeathCondition.PREDATOR);
		}
		if (KinGroups.diedHelping(mob, now)) {
			facts.add(DeathCondition.KIN);
		}
		if (Parasites.has(mob)) {
			facts.add(DeathCondition.PARASITE);
		}
		if (source.getEntity() instanceof Player || source.getEntity() instanceof Mob killer && playerControls(killer)) {
			facts.add(DeathCondition.PLAYER);
		}
		if (source.getEntity() instanceof net.minecraft.world.entity.monster.zombie.Zombie) {
			facts.add(DeathCondition.ZOMBIE);
		}
		if (source.getEntity() instanceof net.minecraft.world.entity.raid.Raider raider && raider.hasActiveRaid()) {
			facts.add(DeathCondition.RAID);
		}
		BiomeCategory deathCategory = BiomeCategory.of(level.getBiome(mob.blockPosition()));
		if (source.is(DamageTypeTags.IS_FIRE) || deathCategory == BiomeCategory.HOT || deathCategory == BiomeCategory.NETHER) {
			facts.add(DeathCondition.HEAT);
		}
		facts.add(mob.isInWater() ? DeathCondition.IN_WATER : DeathCondition.ON_LAND);
		boolean coldBiome = BiomeCategory.of(level.getBiome(mob.blockPosition())) == BiomeCategory.COLD;
		if (coldBiome || source.is(DamageTypeTags.IS_FREEZING)) {
			facts.add(DeathCondition.COLD);
		}
		if (!coldBiome) {
			facts.add(DeathCondition.WARM);
		}
		if (GeneCombat.snowingOn(mob)) {
			facts.add(DeathCondition.SNOW);
		}
		if (BiomeCategory.of(level.getBiome(mob.blockPosition())) != BiomeCategory.WET) {
			facts.add(DeathCondition.DRY);
		}
		if (GeneCombat.hasEnchantment(source, net.minecraft.world.item.enchantment.Enchantments.SMITE)) {
			facts.add(DeathCondition.SMITE);
		}
		if (GeneCombat.hasEnchantment(source, net.minecraft.world.item.enchantment.Enchantments.BANE_OF_ARTHROPODS)) {
			facts.add(DeathCondition.BANE);
		}
		if (mob.getAttachedOrElse(ModAttachments.RAID_DEATH, false)) {
			facts.add(DeathCondition.RAID);
		}
		if (mob instanceof net.minecraft.world.entity.monster.creaking.Creaking creaking
				&& creaking.getAttachedOrElse(ModAttachments.HEART_BREAK, false) && creaking.getHomePos() != null
				&& net.minecraft.world.phys.Vec3.atCenterOf(creaking.getHomePos()).distanceTo(creaking.position()) > HEART_FAR_BLOCKS) {
			facts.add(DeathCondition.HEART_FAR);
		}
		if (mob.getAttachedOrElse(ModAttachments.HEART_BREAK, false)
				&& now - mob.getAttachedOrElse(ModAttachments.TRAIL_TIME, Long.MIN_VALUE / 2) <= HEART_TRAIL_TICKS) {
			facts.add(DeathCondition.HEART_TRAIL);
		}
		if (mob instanceof net.minecraft.world.entity.monster.skeleton.Bogged bogged && bogged.isSheared()) {
			facts.add(DeathCondition.SHEARS);
		}
		if (mob instanceof net.minecraft.world.entity.monster.Creeper creeper
				&& (creeper.isIgnited() || creeper.getSwellDir() > 0)) {
			facts.add(DeathCondition.FUSE);
		}
		if (level.isDarkOutside()) {
			facts.add(DeathCondition.NIGHT);
		} else {
			facts.add(DeathCondition.DAY);
		}
		if (source.getEntity() != null && source.getEntity().getVehicle() instanceof AbstractBoat) {
			facts.add(DeathCondition.BOAT);
		}
		if (source.getEntity() instanceof Wolf) {
			facts.add(DeathCondition.WOLF);
		}
		if (source.getEntity() instanceof LivingEntity killer && usedShield(killer, level.getGameTime())) {
			facts.add(DeathCondition.SHIELD);
		}
		AABB area = mob.getBoundingBox().inflate(CrowdTracker.RADIUS);
		if (level.getEntities(mob.getType(), area, other -> other != mob && other.isAlive()).isEmpty()) {
			facts.add(DeathCondition.ALONE);
		}
		return facts;
	}

	/**
	 * Records each second if a player sees a mob from far away. Only mobs with genes need it.
	 */
	public static void trackSpotter(Mob mob, ServerLevel level) {
		Player player = level.getNearestPlayer(mob, SPOT_RANGE);
		DeathTrace trace = mob.getAttachedOrElse(ModAttachments.TRACE, DeathTrace.NONE);
		DeathTrace next = player != null && isSpottedBy(mob, player) ? trace.seenBy(player.getUUID()) : trace.unseen();
		if (!next.equals(trace)) {
			mob.setAttached(ModAttachments.TRACE, next);
		}
	}

	/**
	 * Records the time for each player near the mob who looks at it now. The unseen state needs the last look.
	 * A record older than the look time goes away. Only a mob whose effects use the unseen state keeps a record.
	 */
	public static void trackLooks(Mob mob, ServerLevel level) {
		if (!GeneEffects.usesState(mob, GeneEffect.When.UNSEEN)) {
			mob.removeAttached(ModAttachments.LOOK_TIMES);
			return;
		}
		long now = level.getGameTime();
		Map<java.util.UUID, Long> before = mob.getAttachedOrElse(ModAttachments.LOOK_TIMES, Map.of());
		Map<java.util.UUID, Long> looks = new java.util.HashMap<>();
		before.forEach((player, time) -> {
			if (now - time <= LOOK_TICKS) {
				looks.put(player, time);
			}
		});
		for (Player player : level.players()) {
			if (!player.isSpectator() && looksAt(player, mob)) {
				looks.put(player.getUUID(), now);
			}
		}
		if (!looks.equals(before)) {
			mob.setAttached(ModAttachments.LOOK_TIMES, looks);
		}
	}

	/**
	 * Returns true if the mob is in the view of the player now, in the look range, with nothing between them.
	 */
	public static boolean looksAt(LivingEntity viewer, LivingEntity mob) {
		Vec3 toMob = mob.getEyePosition().subtract(viewer.getEyePosition());
		double distance = toMob.length();
		if (distance > LOOK_RANGE) {
			return false;
		}
		return (distance < 1.0E-4 || viewer.getViewVector(1.0F).dot(toMob.scale(1.0 / distance)) >= SPOT_VIEW_COS)
				&& viewer.hasLineOfSight(mob);
	}

	/**
	 * Returns true if the viewer did not see the mob: the mob is behind the viewer, or the viewer did not look at it
	 * in the last 3 seconds. Only the looks of players are recorded.
	 */
	public static boolean unseen(LivingEntity mob, LivingEntity viewer) {
		Vec3 facing = viewer.getViewVector(1.0F).multiply(1.0, 0.0, 1.0);
		Vec3 toMob = mob.position().subtract(viewer.position()).multiply(1.0, 0.0, 1.0);
		if (facing.lengthSqr() > 1.0E-4 && toMob.lengthSqr() > 1.0E-4 && facing.normalize().dot(toMob.normalize()) < 0.0) {
			return true;
		}
		if (looksAt(viewer, mob)) {
			return false;
		}
		Long last = mob.getAttachedOrElse(ModAttachments.LOOK_TIMES, Map.of()).get(viewer.getUUID());
		return last == null || mob.level().getGameTime() - last > LOOK_TICKS;
	}

	private static boolean isSpottedBy(Mob mob, Player player) {
		Vec3 toMob = mob.getEyePosition().subtract(player.getEyePosition());
		double distance = toMob.length();
		if (distance <= SPOT_MIN_DISTANCE || distance > SPOT_RANGE) {
			return false;
		}
		double facing = player.getViewVector(1.0F).dot(toMob.scale(1.0 / distance));
		return facing >= SPOT_VIEW_COS && player.hasLineOfSight(mob);
	}

	/**
	 * Tells if the sun set the mob on fire a short time ago, so that its fire comes from the sun.
	 */
	public static boolean isSunBurning(LivingEntity mob, long now) {
		long time = mob.getAttachedOrElse(ModAttachments.TRACE, DeathTrace.NONE).sunBurnTime();
		return time >= 0L && now - time <= SUN_BURN_TICKS;
	}

	public static void markSunBurn(Mob mob) {
		if (mob.level() instanceof ServerLevel level) {
			mob.setAttached(ModAttachments.TRACE,
					mob.getAttachedOrElse(ModAttachments.TRACE, DeathTrace.NONE).withSunBurn(level.getGameTime()));
		}
	}

	public static void markCritical(Entity target) {
		if (target.level() instanceof ServerLevel level) {
			target.setAttached(ModAttachments.TRACE,
					target.getAttachedOrElse(ModAttachments.TRACE, DeathTrace.NONE).withCritical(level.getGameTime()));
		}
	}

	/**
	 * Returns the number of the current day of the evolution. The number goes up by one at each dawn of the
	 * overworld clock, so a sleep or the command {@code /time add 24000} starts a new day. While the gamerule
	 * {@code advance_time} is false, a day also starts each 24000 server ticks. The dawn steps of a day
	 * use this number.
	 */
	public static long today(MinecraftServer server) {
		return Math.max(0L, GenePools.get(server).day());
	}

	/**
	 * The most dawns that one server tick runs. A longer skip of time runs the rest in the next ticks.
	 */
	public static final int MAX_DAWNS_PER_TICK = 10;

	private static void decay(MinecraftServer server) {
		GenePools pools = GenePools.get(server);
		long clockDay = Math.floorDiv(server.overworld().getOverworldClockTime(), TICKS_PER_DAY);
		if (pools.day() < 0L) {
			// The first dawn of the world.
			pools.dawn(0L, clockDay);
			dawn(server, pools, 0L);
			return;
		}
		if (pools.clockDay() < 0L || clockDay < pools.clockDay()) {
			// A save from before the clock days, or a clock that went back: no dawn, the count goes on from here.
			pools.dawn(pools.day(), clockDay);
			return;
		}
		// Each clock day that passed runs its own dawn, at most a few each tick, so that a long skip does not stop
		// the server.
		for (int i = 0; i < MAX_DAWNS_PER_TICK && pools.clockDay() < clockDay; i++) {
			long day = pools.day() + 1L;
			pools.dawn(day, pools.clockDay() + 1L);
			dawn(server, pools, day);
		}
		// A server can stop the clock to build in a fixed light. The evolution does not stop: a day starts each
		// 24000 server ticks while the clock stands still.
		if (!server.overworld().getGameRules().get(GameRules.ADVANCE_TIME)) {
			pools.setFrozenTicks(pools.frozenTicks() + 1L);
			if (pools.frozenTicks() >= TICKS_PER_DAY) {
				pools.setFrozenTicks(0L);
				long day = pools.day() + 1L;
				pools.dawn(day, pools.clockDay());
				dawn(server, pools, day);
			}
		}
	}

	private static void dawn(MinecraftServer server, GenePools pools, long day) {
		// The Red Queen meter reads the 3 days before the pools change.
		RedQueen.dawn(server, day);
		// The kill counts of the last days move on, and the arms races start or end.
		ArmsRaces.get(server).daily(server, pools, day);
		// The fossil record keeps the pools of the dawn before they change.
		io.github.stivengjekaj.originofspawns.fossil.FossilRecords.daily(server, day);
		// One time each day: the extinct species come back, then the pools decay and flow, then the matches change.
		Extinction.tick(server, day);
		// The villagers that lived the day in a protected village count before the decay.
		if (pools.lastDecayDay() >= 0L) {
			Social.endDay(server);
		}
		Registry<Gene> genes = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		// The pools of the first day of the world are the base genes that a mass extinction resets to.
		PopulationEvents.get(server).recordBase(pools);
		BreedingLines.get(server).prune(day);
		pools.decayTo(day, id -> {
			Gene gene = genes.getValue(id);
			return gene != null ? gene.decayRate() : DEFAULT_DECAY_RATE;
		});
		// The display genes rise after the decay, so that the decay alone does not cancel the rise.
		DisplayGenes.daily(genes, pools);
		Mimicry.daily(server, genes, pools);
		Bottlenecks.daily(server, PopulationEvents.get(server), LocalPools.get(server), day);
		Drift.daily(server, pools, LocalPools.get(server), PopulationEvents.get(server), day);
		VestigialGenes.get(server).daily(pools, io.github.stivengjekaj.originofspawns.notebook.PoolHistory.get(server), day);
		Invasions.daily(server, day);
		MassExtinctions.daily(server, PopulationEvents.get(server), day);
		LocalPools.get(server).daily(day, pools, id -> {
			Gene gene = genes.getValue(id);
			return gene != null ? gene.decayRate() : DEFAULT_DECAY_RATE;
		});
		io.github.stivengjekaj.originofspawns.finch.BeakPools.get(server).daily();
		io.github.stivengjekaj.originofspawns.finch.Finch.dawn(server);
		Convergence.check(server, pools, Convergences.get(server));
		io.github.stivengjekaj.originofspawns.notebook.PoolHistory.get(server).record(pools, Extinctions.get(server), day);
		io.github.stivengjekaj.originofspawns.export.ExportHistory.get(server).record(server, day);
	}
}
