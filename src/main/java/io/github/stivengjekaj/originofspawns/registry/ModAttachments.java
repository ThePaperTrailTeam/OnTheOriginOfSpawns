package io.github.stivengjekaj.originofspawns.registry;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.BehaviorState;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.CombatRecord;
import io.github.stivengjekaj.originofspawns.evolution.DeathTrace;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import net.minecraft.network.codec.ByteBufCodecs;

/**
 * The data that the mod attaches to entities.
 */
public final class ModAttachments {
	public static final AttachmentType<CombatRecord> COMBAT =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("combat"), CombatRecord.CODEC);

	/**
	 * The genes of a mob. The client needs them to draw the mob.
	 */
	public static final AttachmentType<CarriedGenes> GENES = AttachmentRegistry.create(OriginOfSpawns.id("genes"),
			builder -> builder.persistent(CarriedGenes.CODEC)
					.syncWith(CarriedGenes.STREAM_CODEC, AttachmentSyncPredicate.all()));

	/**
	 * Short-lived facts for the death of a mob. The game does not save them.
	 */
	public static final AttachmentType<DeathTrace> TRACE = AttachmentRegistry.create(OriginOfSpawns.id("trace"));

	/**
	 * Short-lived state of the behavior effects. The game does not save it.
	 */
	public static final AttachmentType<BehaviorState> STATE = AttachmentRegistry.create(OriginOfSpawns.id("state"));

	/**
	 * How a mob spawned. The genes need it one time, when the mob first joins a world.
	 */
	public static final AttachmentType<net.minecraft.world.entity.EntitySpawnReason> SPAWN_REASON =
			AttachmentRegistry.create(OriginOfSpawns.id("spawn_reason"));

	/**
	 * The families that a player found. The player keeps them after death. Only the player gets them on the client,
	 * for the mob info panel.
	 */
	/**
	 * What the player saw of the voyage: the beaks of the finches and the isles of the Galapagos.
	 */
	public static final AttachmentType<io.github.stivengjekaj.originofspawns.galapagos.VoyageNotes> VOYAGE =
			AttachmentRegistry.create(OriginOfSpawns.id("voyage"), builder -> builder
					.persistent(io.github.stivengjekaj.originofspawns.galapagos.VoyageNotes.CODEC).copyOnDeath());

	public static final AttachmentType<DiscoveredFamilies> DISCOVERED = AttachmentRegistry.create(
			OriginOfSpawns.id("discovered"), builder -> builder.persistent(DiscoveredFamilies.CODEC).copyOnDeath()
					.syncWith(DiscoveredFamilies.STREAM_CODEC, AttachmentSyncPredicate.targetOnly()));

	/**
	 * The evolution of a player: the inherited gene, the school, the perks, the classes, and epigenetics. The player
	 * keeps it after death. Only the player gets it on the client, for the notebook and the client perks.
	 */
	public static final AttachmentType<io.github.stivengjekaj.originofspawns.player.PlayerEvolution> PLAYER =
			AttachmentRegistry.create(OriginOfSpawns.id("player"), builder -> builder
					.persistent(io.github.stivengjekaj.originofspawns.player.PlayerEvolution.CODEC).copyOnDeath()
					.syncWith(io.github.stivengjekaj.originofspawns.player.PlayerEvolution.STREAM_CODEC,
							AttachmentSyncPredicate.targetOnly()));

	/**
	 * The game time when a mob first got its genes. Living evolution needs the age of the mob.
	 */
	public static final AttachmentType<Long> BORN =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("born"), com.mojang.serialization.Codec.LONG);

	/**
	 * True when a mob used its one survival of a lethal hit.
	 */
	public static final AttachmentType<Boolean> UNDYING_USED =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("undying_used"), com.mojang.serialization.Codec.BOOL);

	/**
	 * True when a mob used its one heal to full health.
	 */
	public static final AttachmentType<Boolean> HEAL_ONCE_USED =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("heal_once_used"), com.mojang.serialization.Codec.BOOL);

	/**
	 * True when a mob used its one escape jump.
	 */
	public static final AttachmentType<Boolean> ESCAPE_JUMP_USED =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("escape_jump_used"), com.mojang.serialization.Codec.BOOL);

	/**
	 * True when a mob used its one push on hurt with {@code once}.
	 */
	public static final AttachmentType<Boolean> PUSH_ONCE_USED =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("push_once_used"), com.mojang.serialization.Codec.BOOL);

	/**
	 * The game time when a player last blocked a hit with a shield. The game does not save it.
	 */
	public static final AttachmentType<Long> SHIELD_BLOCK = AttachmentRegistry.create(OriginOfSpawns.id("shield_block"));
	/**
	 * The pedigree of a bred mob: its parents, its generation, and its line.
	 */
	public static final AttachmentType<io.github.stivengjekaj.originofspawns.evolution.Pedigree> PEDIGREE =
			AttachmentRegistry.create(OriginOfSpawns.id("pedigree"), builder -> builder
					.persistent(io.github.stivengjekaj.originofspawns.evolution.Pedigree.CODEC)
					// The mob info panel of the client shows the generation and the line.
					.syncWith(net.minecraft.network.codec.ByteBufCodecs.fromCodec(
							io.github.stivengjekaj.originofspawns.evolution.Pedigree.CODEC), AttachmentSyncPredicate.all()));

	/**
	 * The kin species of a hybrid: the species of its gene from a border biome. The notebook names both species.
	 */
	public static final AttachmentType<net.minecraft.resources.Identifier> HYBRID =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("hybrid"), net.minecraft.resources.Identifier.CODEC);

	/**
	 * The two parents of a bred baby, from its birth until it gets their genes. The game does not save it.
	 */
	public static final AttachmentType<io.github.stivengjekaj.originofspawns.evolution.Breeding.Parents> PARENTS =
			AttachmentRegistry.create(OriginOfSpawns.id("parents"));

	/**
	 * The game time when a mob that burns in daylight was last in water. The gene effect sun_proof needs it.
	 */
	public static final AttachmentType<Long> LAST_IN_WATER = AttachmentRegistry.create(OriginOfSpawns.id("last_in_water"));

	/**
	 * True when a mob used its one fall apart and return.
	 */
	public static final AttachmentType<Boolean> REASSEMBLE_USED =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("reassemble_used"), com.mojang.serialization.Codec.BOOL);

	/**
	 * The game time of the last fan shot of a mob.
	 */
	public static final AttachmentType<Long> FAN_SHOT_TIME = AttachmentRegistry.create(OriginOfSpawns.id("fan_shot_time"));

	/**
	 * On an arrow: the distance past which players do not see the arrow while it flies. The clients get it.
	 */
	public static final AttachmentType<Float> GHOST_ARROW = AttachmentRegistry.create(OriginOfSpawns.id("ghost_arrow"),
			builder -> builder.syncWith(ByteBufCodecs.FLOAT, AttachmentSyncPredicate.all()));

	/**
	 * The game time of the last shear of a bogged.
	 */
	public static final AttachmentType<Long> SHEAR_TIME = AttachmentRegistry.createPersistent(OriginOfSpawns.id("shear_time"),
			com.mojang.serialization.Codec.LONG);

	/**
	 * The game time of the last parry of a mob.
	 */
	public static final AttachmentType<Long> PARRY_TIME = AttachmentRegistry.create(OriginOfSpawns.id("parry_time"));

	/**
	 * The game time of the last hit of a weapon with Bane of Arthropods on a mob with a bane resist gene. The Slowness of
	 * the enchantment comes in the same tick.
	 */
	public static final AttachmentType<Long> BANE_HIT_TIME = AttachmentRegistry.create(OriginOfSpawns.id("bane_hit_time"));

	/**
	 * The game time when a silverfish came out of an infested block. The first melee hit after it removes it.
	 */
	public static final AttachmentType<Long> EMERGE_TIME = AttachmentRegistry.create(OriginOfSpawns.id("emerge_time"));

	/**
	 * The number of attacks of a shulker since it joined the world. A double shot gene counts the attacks with it.
	 */
	public static final AttachmentType<Integer> SHOT_COUNT = AttachmentRegistry.create(OriginOfSpawns.id("shot_count"));

	/**
	 * The game time until which a shulker stays closed after a teleport.
	 */
	public static final AttachmentType<Long> SHUT_UNTIL = AttachmentRegistry.create(OriginOfSpawns.id("shut_until"));

	/**
	 * The game time since which a shulker does not see its target.
	 */
	public static final AttachmentType<Long> BLIND_SINCE = AttachmentRegistry.create(OriginOfSpawns.id("blind_since"));

	/**
	 * The game time at which the ground charge of a mob ends.
	 */
	public static final AttachmentType<Long> GROUND_CHARGE_UNTIL = AttachmentRegistry.create(OriginOfSpawns.id("ground_charge_until"));

	/**
	 * The game time of the last time of each action of a mob, for the speed after genes.
	 */
	public static final AttachmentType<java.util.Map<io.github.stivengjekaj.originofspawns.definition.GeneEffect.Action, Long>>
			ACTION_TIMES = AttachmentRegistry.create(OriginOfSpawns.id("action_times"));

	/**
	 * The game time of the last melee hit of a mob on each player, by the UUID of the player.
	 */
	public static final AttachmentType<java.util.Map<java.util.UUID, Long>> PLAYER_HITS =
			AttachmentRegistry.create(OriginOfSpawns.id("player_hits"));

	/**
	 * The game time of the last skull shot of a mob.
	 */
	public static final AttachmentType<Long> SKULL_TIME = AttachmentRegistry.create(OriginOfSpawns.id("skull_time"));

	/**
	 * On a player: the game time of the last item that a gene made the player drop.
	 */
	public static final AttachmentType<Long> DISARM_TIME = AttachmentRegistry.create(OriginOfSpawns.id("disarm_time"));

	/**
	 * The game time of the last cobweb of the web trail of a mob.
	 */
	public static final AttachmentType<Long> WEB_TRAIL_TIME = AttachmentRegistry.create(OriginOfSpawns.id("web_trail_time"));

	/**
	 * The game time of the last web shot of a mob.
	 */
	public static final AttachmentType<Long> WEB_SHOT_TIME = AttachmentRegistry.create(OriginOfSpawns.id("web_shot_time"));

	/**
	 * The game time of the last timed rocket shot of a mob.
	 */
	public static final AttachmentType<Long> ROCKET_TIME = AttachmentRegistry.create(OriginOfSpawns.id("rocket_time"));

	/**
	 * The items in the sack of a mob that picks up items and has no inventory of its own, such as a vindicator.
	 */
	public static final AttachmentType<java.util.List<net.minecraft.world.item.ItemStack>> SACK =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("sack"),
					net.minecraft.world.item.ItemStack.CODEC.listOf());

	/**
	 * True on a raider that dies as a part of a raid. The raid lets the raider go before the death event.
	 */
	public static final AttachmentType<Boolean> RAID_DEATH = AttachmentRegistry.create(OriginOfSpawns.id("raid_death"));

	/**
	 * The anger of a mob that is not a neutral mob at a player that died.
	 */
	public static final AttachmentType<io.github.stivengjekaj.originofspawns.evolution.GeneAnger.Grudge> GRUDGE =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("grudge"),
					io.github.stivengjekaj.originofspawns.evolution.GeneAnger.Grudge.CODEC);

	/**
	 * True on a creaking that dies now because its heart broke.
	 */
	public static final AttachmentType<Boolean> HEART_BREAK = AttachmentRegistry.create(OriginOfSpawns.id("heart_break"));

	/**
	 * The game time of the last trail that the heart of a creaking showed after a player hurt the creaking.
	 */
	public static final AttachmentType<Long> TRAIL_TIME = AttachmentRegistry.create(OriginOfSpawns.id("trail_time"));

	/**
	 * The game time of the last step of a watched creaking.
	 */
	public static final AttachmentType<Long> STEP_TIME = AttachmentRegistry.create(OriginOfSpawns.id("step_time"));

	/**
	 * The game time until which a creaking moves, also while a player looks at it.
	 */
	public static final AttachmentType<Long> FREE_UNTIL = AttachmentRegistry.create(OriginOfSpawns.id("free_until"));

	/**
	 * The last game time at which the look of a player held an awake creaking still.
	 */
	public static final AttachmentType<Long> LOOK_TIME = AttachmentRegistry.create(OriginOfSpawns.id("look_time"));

	/**
	 * True while a player looks at a creaking and holds it still, at the last tick.
	 */
	public static final AttachmentType<Boolean> WATCHED = AttachmentRegistry.create(OriginOfSpawns.id("watched"));

	/**
	 * The game time of the last hit of a creaking on each player, by the UUID of the player.
	 */
	public static final AttachmentType<java.util.Map<java.util.UUID, Long>> CREAKING_HITS =
			AttachmentRegistry.create(OriginOfSpawns.id("creaking_hits"));

	/**
	 * For each heart gene of a creaking, true if a player was in the radius of its heart at the last check.
	 */
	public static final AttachmentType<java.util.Map<io.github.stivengjekaj.originofspawns.definition.GeneEffect, Boolean>>
			HEART_VISITED = AttachmentRegistry.create(OriginOfSpawns.id("heart_visited"));

	/**
	 * The game time of the last leap of a mob with genes. The first melee hit after it removes it.
	 */
	public static final AttachmentType<Long> LEAP_TIME = AttachmentRegistry.create(OriginOfSpawns.id("leap_time"));

	/**
	 * The game time of the last hit of a mob on each player, by the UUID of the player. The first strike uses it.
	 */
	public static final AttachmentType<java.util.Map<java.util.UUID, Long>> STRIKE_TIMES =
			AttachmentRegistry.create(OriginOfSpawns.id("strike_times"));

	/**
	 * The game time of the last use of each effect on hurt of a mob. Each effect has its own cooldown.
	 */
	public static final AttachmentType<java.util.Map<io.github.stivengjekaj.originofspawns.definition.GeneEffect.EffectOnHurt, Long>>
			HURT_EFFECT_TIMES = AttachmentRegistry.create(OriginOfSpawns.id("hurt_effect_times"));

	/**
	 * The game time of the last cast of each hex of a mob. Each hex has its own cooldown.
	 */
	public static final AttachmentType<java.util.Map<io.github.stivengjekaj.originofspawns.definition.GeneEffect.Hex, Long>>
			HEX_TIMES = AttachmentRegistry.create(OriginOfSpawns.id("hex_times"));

	/**
	 * On a thrown potion: true when a mob with genes threw it at a target. The effects of a potion hit act only on
	 * such a potion, not on a potion that heals an ally.
	 */
	public static final AttachmentType<Boolean> GENE_POTION = AttachmentRegistry.create(OriginOfSpawns.id("gene_potion"));

	/**
	 * The game time of the last drink of each drink effect of a witch. Each drink has its own cooldown.
	 */
	public static final AttachmentType<java.util.Map<io.github.stivengjekaj.originofspawns.definition.GeneEffect.Drink, Long>>
			DRINK_TIMES = AttachmentRegistry.create(OriginOfSpawns.id("drink_times"));

	/**
	 * The game time of the last heal throw of a mob.
	 */
	public static final AttachmentType<Long> HEAL_THROW_TIME = AttachmentRegistry.create(OriginOfSpawns.id("heal_throw_time"));

	/**
	 * The game time of the last use of each effect with a cooldown, for the effects that keep no time of their own.
	 */
	public static final AttachmentType<java.util.Map<io.github.stivengjekaj.originofspawns.definition.GeneEffect, Long>>
			EFFECT_TIMES = AttachmentRegistry.create(OriginOfSpawns.id("effect_times"));

	/**
	 * True after a mob used its one escape teleport. It is saved with the mob.
	 */
	public static final AttachmentType<Boolean> ESCAPE_USED =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("escape_used"), com.mojang.serialization.Codec.BOOL);

	/**
	 * On a falling block that a mob threw: the thrower and the damage of the hit.
	 */
	public static final AttachmentType<io.github.stivengjekaj.originofspawns.evolution.GeneThrows.Thrown> THROWN_BLOCK =
			AttachmentRegistry.create(OriginOfSpawns.id("thrown_block"));

	/**
	 * The rolls of a piglin with the gold armor attack gene: for each player that it saw, true if it attacks the
	 * player in gold armor.
	 */
	public static final AttachmentType<java.util.Map<java.util.UUID, Boolean>> GOLD_ROLLS =
			AttachmentRegistry.create(OriginOfSpawns.id("gold_rolls"));

	/**
	 * The last game time that the mob was in lava.
	 */
	public static final AttachmentType<Long> LAVA_TIME = AttachmentRegistry.create(OriginOfSpawns.id("lava_time"));

	/**
	 * The game time of the last growth of a cube, or of the first time that the game asked about it.
	 */
	public static final AttachmentType<Long> GROW_TIME = AttachmentRegistry.create(OriginOfSpawns.id("grow_time"));

	/**
	 * The game time of the last bud of a cube, or of the first time that the game asked about it.
	 */
	public static final AttachmentType<Long> BUD_TIME = AttachmentRegistry.create(OriginOfSpawns.id("bud_time"));

	/**
	 * The game time at which the brain attack cooldown of a mob ends, after the attack interval genes changed it.
	 */
	public static final AttachmentType<Long> COOLDOWN_END = AttachmentRegistry.create(OriginOfSpawns.id("cooldown_end"));

	/**
	 * The blocks that the mob ran with no stop, and its place in the last tick.
	 */
	public static final AttachmentType<Double> RUN_BLOCKS = AttachmentRegistry.create(OriginOfSpawns.id("run_blocks"));
	public static final AttachmentType<net.minecraft.world.phys.Vec3> RUN_POS = AttachmentRegistry.create(OriginOfSpawns.id("run_pos"));

	/**
	 * The last game time that the sun hurt a mob with a sun shade.
	 */
	public static final AttachmentType<Long> SUN_SHADE_TIME = AttachmentRegistry.create(OriginOfSpawns.id("sun_shade_time"));

	/**
	 * The hits that a mob with a spin up gene took, one after the other, and the game time of the last one.
	 */
	public static final AttachmentType<Integer> SPIN_HITS = AttachmentRegistry.create(OriginOfSpawns.id("spin_hits"));
	public static final AttachmentType<Long> SPIN_TIME = AttachmentRegistry.create(OriginOfSpawns.id("spin_time"));

	/**
	 * The damage multiplier of a projectile that a mob with a rebound gene sent back.
	 */
	public static final AttachmentType<Float> REBOUND_DAMAGE = AttachmentRegistry.create(OriginOfSpawns.id("rebound_damage"));

	/**
	 * True after a breeze shot its wind charge at the top of the long jump that it does now.
	 */
	public static final AttachmentType<Boolean> JUMP_SHOT_DONE = AttachmentRegistry.create(OriginOfSpawns.id("jump_shot_done"));

	/**
	 * The game time when a mob started its ram. It ends at the hit or after 2 seconds.
	 */
	public static final AttachmentType<Long> RAM_TIME = AttachmentRegistry.create(OriginOfSpawns.id("ram_time"));

	/**
	 * The game time of the last dash of a camel, from a mob or from a player that rides it.
	 */
	public static final AttachmentType<Long> DASH_TIME = AttachmentRegistry.create(OriginOfSpawns.id("dash_time"));

	/**
	 * The ids of the entities that the dash hit of a camel hit in its last dash. Each one takes one hit in a dash.
	 */
	public static final AttachmentType<java.util.List<Integer>> DASH_HITS = AttachmentRegistry.create(
			OriginOfSpawns.id("dash_hits"));

	/**
	 * The damage multiplier of the next melee hit of a rider after a dash of its camel.
	 */
	public static final AttachmentType<Float> DASH_STRIKE = AttachmentRegistry.create(OriginOfSpawns.id("dash_strike"));

	/**
	 * The game time at which the dash strike of a rider ends, if the rider did not hit before.
	 */
	public static final AttachmentType<Long> DASH_STRIKE_END = AttachmentRegistry.create(OriginOfSpawns.id("dash_strike_end"));

	/**
	 * The spit effect that made a llama spit of a mount. It gives the damage and the status effect of the spit.
	 */
	public static final AttachmentType<io.github.stivengjekaj.originofspawns.definition.GeneEffect.RiderTargetSpit> SPIT =
			AttachmentRegistry.create(OriginOfSpawns.id("spit"));

	/**
	 * The id of the skeleton horse trap that a horse came from. All the horses of one trap have the id of the trap
	 * horse.
	 */
	public static final AttachmentType<java.util.UUID> TRAP_GROUP = AttachmentRegistry.create(OriginOfSpawns.id("trap_group"),
			builder -> builder.persistent(net.minecraft.core.UUIDUtil.CODEC));

	/**
	 * True when the player got the Beagle Notebook of the first join. It stays after a death.
	 */
	public static final AttachmentType<Boolean> NOTEBOOK_GIVEN = AttachmentRegistry.create(OriginOfSpawns.id("notebook_given"),
			builder -> builder.persistent(com.mojang.serialization.Codec.BOOL).copyOnDeath());

	/**
	 * True when the player got the chat line of the first kill that teaches a gene. It stays after a death.
	 */
	public static final AttachmentType<Boolean> GENES_HINT_SHOWN = AttachmentRegistry.create(
			OriginOfSpawns.id("genes_hint_shown"), builder -> builder.persistent(com.mojang.serialization.Codec.BOOL).copyOnDeath());

	/**
	 * The fight of a boss that is on when the server stops. The boss gets its fight back when it loads again.
	 */
	public static final AttachmentType<io.github.stivengjekaj.originofspawns.evolution.BossFights.Saved> BOSS_FIGHT =
			AttachmentRegistry.create(OriginOfSpawns.id("boss_fight"),
					builder -> builder.persistent(io.github.stivengjekaj.originofspawns.evolution.BossFights.Saved.CODEC));

	/**
	 * The damage multiplier of the projectiles of a horseman after a horseman of its trap died.
	 */
	public static final AttachmentType<Float> SHOT_BOOST = AttachmentRegistry.create(OriginOfSpawns.id("shot_boost"));

	/**
	 * The game time at which the shot boost of a horseman ends.
	 */
	public static final AttachmentType<Long> SHOT_BOOST_END = AttachmentRegistry.create(OriginOfSpawns.id("shot_boost_end"));

	/**
	 * The game time of the last jump of a horse, until it lands.
	 */
	public static final AttachmentType<Long> JUMP_TIME = AttachmentRegistry.create(OriginOfSpawns.id("jump_time"));

	/**
	 * The game time at which the translucent time of a mob after a hurt ends. The clients use it to draw the mob.
	 */
	public static final AttachmentType<Long> TRANSLUCENT_UNTIL = AttachmentRegistry.create(OriginOfSpawns.id("translucent_until"),
			builder -> builder.syncWith(ByteBufCodecs.VAR_LONG, AttachmentSyncPredicate.all()));

	/**
	 * The game time when a guardian with a laser lock lost the sight of its target.
	 */
	public static final AttachmentType<Long> SIGHT_LOST = AttachmentRegistry.create(OriginOfSpawns.id("sight_lost"));

	/**
	 * True when the next laser of a guardian charges at once, after it killed a player.
	 */
	public static final AttachmentType<Boolean> LASER_READY = AttachmentRegistry.create(OriginOfSpawns.id("laser_ready"));

	/**
	 * The last game time that the mob shot a fireball.
	 */
	public static final AttachmentType<Long> SHOT_TIME = AttachmentRegistry.create(OriginOfSpawns.id("shot_time"));

	/**
	 * The place where the mob spawned. It is saved with the mob, so a mob that a player moves keeps the old place.
	 */
	public static final AttachmentType<net.minecraft.core.BlockPos> HOME =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("home"), net.minecraft.core.BlockPos.CODEC);

	/**
	 * True on a cube that budded off another cube. It makes no buds of its own. It is saved with the cube.
	 */
	public static final AttachmentType<Boolean> BUD_CHILD =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("bud_child"), com.mojang.serialization.Codec.BOOL);

	/**
	 * The game time of the last teleport of a mob.
	 */
	public static final AttachmentType<Long> TELEPORT_TIME = AttachmentRegistry.create(OriginOfSpawns.id("teleport_time"));

	/**
	 * The game time of the last decoy summon of a mob.
	 */
	public static final AttachmentType<Long> DECOY_TIME = AttachmentRegistry.create(OriginOfSpawns.id("decoy_time"));

	/**
	 * True when a chain reaction lit the fuse of a creeper. Such a creeper does not light more creepers.
	 */
	public static final AttachmentType<Boolean> CHAIN_LIT =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("chain_lit"), com.mojang.serialization.Codec.BOOL);

	/**
	 * On a lightning bolt: true when the bolt does not charge the creepers that it hits.
	 */
	public static final AttachmentType<Boolean> NO_CHARGE = AttachmentRegistry.create(OriginOfSpawns.id("no_charge"));

	/**
	 * The game time when each player last looked at a mob, by the UUID of the player. The game does not save it.
	 */
	public static final AttachmentType<java.util.Map<java.util.UUID, Long>> LOOK_TIMES =
			AttachmentRegistry.create(OriginOfSpawns.id("look_times"));

	/**
	 * The game time when a player last milked the mob, for the milk cooldown. The game saves it.
	 */
	public static final AttachmentType<Long> MILKED_AT =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("milked_at"), com.mojang.serialization.Codec.LONG);

	/**
	 * The game time of the last drop change of the genes, two times, plus one for a death. A loot table that holds other
	 * loot tables fires the drop event more than one time, and the genes act only one time. The game does not save it.
	 */
	public static final AttachmentType<Long> LOOT_TICK = AttachmentRegistry.create(OriginOfSpawns.id("loot_tick"));

	/**
	 * The second (the game time divided by 20) when a baby last took a growth aura. The game does not save it.
	 */
	public static final AttachmentType<Long> GROWTH_AURA_AT = AttachmentRegistry.create(OriginOfSpawns.id("growth_aura_at"));

	/**
	 * The game time when the panic goal of a mob last saw a hurt that makes it panic. The game does not save it.
	 */
	public static final AttachmentType<Long> PANIC_AT = AttachmentRegistry.create(OriginOfSpawns.id("panic_at"));

	/**
	 * The game time when the panic of a panic call ends. The game does not save it.
	 */
	public static final AttachmentType<Long> PANIC_UNTIL = AttachmentRegistry.create(OriginOfSpawns.id("panic_until"));

	/**
	 * The game time of the last hit of a mob that guards the young. The game does not save it.
	 */
	public static final AttachmentType<Long> GUARD_AT = AttachmentRegistry.create(OriginOfSpawns.id("guard_at"));

	/**
	 * The natural color of a sheep: its color when it first joined the world, before a player dyed it. The game saves it.
	 */
	public static final AttachmentType<net.minecraft.world.item.DyeColor> NATURAL_COLOR = AttachmentRegistry.createPersistent(
			OriginOfSpawns.id("natural_color"), net.minecraft.world.item.DyeColor.CODEC);

	/**
	 * The meals of grass that a sheared sheep ate since its shear. The game saves it.
	 */
	public static final AttachmentType<Integer> MEALS =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("meals"), com.mojang.serialization.Codec.INT);

	/**
	 * The blocks of the one panic jump that a panicking mob has, from its panic jump effect. The game does not save it.
	 */
	public static final AttachmentType<Float> PANIC_JUMP = AttachmentRegistry.create(OriginOfSpawns.id("panic_jump"));

	/**
	 * The second wool color of a sheep: the natural color of its other parent. The game saves it.
	 */
	public static final AttachmentType<net.minecraft.world.item.DyeColor> SECOND_COLOR = AttachmentRegistry.createPersistent(
			OriginOfSpawns.id("second_color"), net.minecraft.world.item.DyeColor.CODEC);

	/**
	 * The partner of the parent that made a baby, between the birth and the join of the baby. The game does not save it.
	 */
	public static final AttachmentType<net.minecraft.world.entity.animal.Animal> BRED_PARTNER =
			AttachmentRegistry.create(OriginOfSpawns.id("bred_partner"));

	/**
	 * The game time of the last dig of a mob that digs up items. The game saves it.
	 */
	public static final AttachmentType<Long> DUG_AT =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("dug_at"), com.mojang.serialization.Codec.LONG);

	/**
	 * The items that a mob with the fattening effect dug up or ate from the ground. The game saves it.
	 */
	public static final AttachmentType<Integer> FATTENING =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("fattening"), com.mojang.serialization.Codec.INT);

	/**
	 * The game time of the last timed drop of a mob. The game saves it.
	 */
	public static final AttachmentType<Long> DROPPED_AT =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("dropped_at"), com.mojang.serialization.Codec.LONG);

	/**
	 * The game time of the last alarm call of a mob. The game does not save it.
	 */
	public static final AttachmentType<Long> ALARM_AT = AttachmentRegistry.create(OriginOfSpawns.id("alarm_at"));

	/**
	 * The day of the last dawn call of a mob. The game saves it.
	 */
	public static final AttachmentType<Long> DAWN_DAY =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("dawn_day"), com.mojang.serialization.Codec.LONG);

	/**
	 * The ticks that a ridden mob with the acceleration effect has run without a stop. The game does not save it.
	 */
	public static final AttachmentType<Integer> RUN_TICKS = AttachmentRegistry.create(OriginOfSpawns.id("run_ticks"));

	/**
	 * The fence where a mob with the homing effect last stood on a lead. The game saves it.
	 */
	public static final AttachmentType<net.minecraft.core.BlockPos> HOME_FENCE =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("home_fence"), net.minecraft.core.BlockPos.CODEC);

	/**
	 * The game time when something last hurt a mob with genes. The game does not save it.
	 */
	public static final AttachmentType<Long> HURT_AT = AttachmentRegistry.create(OriginOfSpawns.id("hurt_at"));

	/**
	 * The game time of the last save of an undying effect with a cooldown. The game saves it.
	 */
	public static final AttachmentType<Long> UNDYING_AT =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("undying_at"), com.mojang.serialization.Codec.LONG);

	/**
	 * The last place of the owner of a mob, and the game time when the owner last moved. The game does not save them.
	 */
	public static final AttachmentType<net.minecraft.world.phys.Vec3> OWNER_POS = AttachmentRegistry.create(OriginOfSpawns.id("owner_pos"));
	public static final AttachmentType<Long> OWNER_MOVED_AT = AttachmentRegistry.create(OriginOfSpawns.id("owner_moved_at"));

	/**
	 * The game time of the last heal and the last aura of the owner effects of a mob. The game does not save them.
	 */
	public static final AttachmentType<Long> OWNER_HEAL_AT = AttachmentRegistry.create(OriginOfSpawns.id("owner_heal_at"));
	public static final AttachmentType<Long> OWNER_AURA_AT = AttachmentRegistry.create(OriginOfSpawns.id("owner_aura_at"));

	/**
	 * The day of the last morning gift of a mob with the daily gift effect.
	 */
	public static final AttachmentType<Long> GIFT_DAY =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("gift_day"), com.mojang.serialization.Codec.LONG);

	/**
	 * The game time when the bubble snare of a boss lets the entity go, and whether a boss has called its allies.
	 */
	public static final AttachmentType<Long> SNARED_UNTIL = AttachmentRegistry.create(OriginOfSpawns.id("snared_until"));
	public static final AttachmentType<Boolean> HEALTH_CALLED =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("health_called"), com.mojang.serialization.Codec.BOOL);

	/**
	 * The health steps at which a boss already summoned its mobs, as bits: 1 for 75%, 2 for 50%, and 4 for 25%.
	 */
	public static final AttachmentType<Integer> SUMMON_STEPS =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("summon_steps"), com.mojang.serialization.Codec.INT);

	/**
	 * True when the caged crystals gene of an ender dragon put up its cages.
	 */
	public static final AttachmentType<Boolean> CRYSTALS_CAGED =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("crystals_caged"), com.mojang.serialization.Codec.BOOL);

	/**
	 * The spawn place of a mob that took its genes from a pool, and that pool. A founder group needs it.
	 */
	public static final AttachmentType<io.github.stivengjekaj.originofspawns.evolution.Founders.Origin> FOUNDER_ORIGIN =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("founder_origin"),
					io.github.stivengjekaj.originofspawns.evolution.Founders.Origin.CODEC);

	/**
	 * True when a player moved the mob on a lead, in a boat, or in a minecart.
	 */
	public static final AttachmentType<Boolean> FOUNDER_MOVED =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("founder_moved"), com.mojang.serialization.Codec.BOOL);

	/**
	 * The game time when the mob left the lead or the vehicle of the player.
	 */
	public static final AttachmentType<Long> FOUNDER_RELEASED = AttachmentRegistry.create(OriginOfSpawns.id("founder_released"));

	/**
	 * The named lines of other breeders that the player got from a share at the Royal Society desk.
	 */
	public static final AttachmentType<java.util.List<io.github.stivengjekaj.originofspawns.notebook.NotebookCopy.SharedLine>>
			SHARED_LINES = AttachmentRegistry.createPersistent(OriginOfSpawns.id("shared_lines"),
					io.github.stivengjekaj.originofspawns.notebook.NotebookCopy.SharedLine.CODEC.listOf());

	/**
	 * The jukebox that a mob flies to, and the game time when it stops.
	 */
	public static final AttachmentType<net.minecraft.core.BlockPos> JUKEBOX_TARGET =
			AttachmentRegistry.create(OriginOfSpawns.id("jukebox_target"));
	public static final AttachmentType<Long> JUKEBOX_UNTIL = AttachmentRegistry.create(OriginOfSpawns.id("jukebox_until"));

	/**
	 * The coral near the spawn of a fish with the coral home effect.
	 */
	public static final AttachmentType<net.minecraft.core.BlockPos> CORAL_HOME =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("coral_home"), net.minecraft.core.BlockPos.CODEC);

	/**
	 * True when a trader with the extra llama effect has its extra llamas.
	 */
	public static final AttachmentType<Boolean> LLAMAS_ADDED =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("llamas_added"), com.mojang.serialization.Codec.BOOL);

	/**
	 * Whether the mob fled one second ago, and the game time when a mob with the veil on hurt effect last drank.
	 */
	public static final AttachmentType<Boolean> WAS_FLEEING = AttachmentRegistry.create(OriginOfSpawns.id("was_fleeing"));
	public static final AttachmentType<Long> VEIL_AT = AttachmentRegistry.create(OriginOfSpawns.id("veil_at"));

	/**
	 * True when the leave sooner genes of a wandering trader have shortened its stay.
	 */
	public static final AttachmentType<Boolean> STAY_SHORTENED =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("stay_shortened"), com.mojang.serialization.Codec.BOOL);

	/**
	 * The day when a villager with the point structure effect last pointed to a structure.
	 */
	public static final AttachmentType<Long> TALE_DAY =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("tale_day"), com.mojang.serialization.Codec.LONG);

	/**
	 * The drop that a mob with the kill gift effect keeps for its next morning gift.
	 */
	public static final AttachmentType<net.minecraft.world.item.ItemStack> KILL_DROP =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("kill_drop"), net.minecraft.world.item.ItemStack.CODEC);

	/**
	 * The game time until which no mob targets a mob that dug in. The game does not save it.
	 */
	public static final AttachmentType<Long> DUG_IN_UNTIL = AttachmentRegistry.create(OriginOfSpawns.id("dug_in_until"));

	/**
	 * The game time of the last dig of a mob with the dig in effect. The game does not save it.
	 */
	public static final AttachmentType<Long> DIG_AT = AttachmentRegistry.create(OriginOfSpawns.id("dig_at"));

	/**
	 * True while a fox carries an item to the player that it trusts. The game does not save it.
	 */
	public static final AttachmentType<Boolean> FETCHING = AttachmentRegistry.create(OriginOfSpawns.id("fetching"));

	/**
	 * The parents of the eggs that a mob carries, from its breeding until it lays them.
	 */
	public static final AttachmentType<io.github.stivengjekaj.originofspawns.evolution.Breeding.Parents> EGG_PARENTS =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("egg_parents"),
					io.github.stivengjekaj.originofspawns.evolution.Breeding.Parents.CODEC);

	/**
	 * The game time of the last water graze of a mob. The game does not save it.
	 */
	public static final AttachmentType<Long> GRAZED_AT = AttachmentRegistry.create(OriginOfSpawns.id("grazed_at"));

	/**
	 * The last game time when an axolotl played dead. The game does not save it.
	 */
	public static final AttachmentType<Long> PLAYED_DEAD_AT = AttachmentRegistry.create(OriginOfSpawns.id("played_dead_at"));

	/**
	 * The count of hits that set the target on fire, after a mob with the ember charge effect ate its fuel.
	 */
	public static final AttachmentType<Integer> EMBER_HITS =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("ember_hits"), com.mojang.serialization.Codec.INT);

	/**
	 * True when the engine changed the dig wait of a sniffer for its current wait. The game does not save it.
	 */
	public static final AttachmentType<Boolean> DIG_SCALED = AttachmentRegistry.create(OriginOfSpawns.id("dig_scaled"));

	/**
	 * The game time of the last moss spread of a mob.
	 */
	public static final AttachmentType<Long> MOSS_AT =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("moss_at"), com.mojang.serialization.Codec.LONG);

	/**
	 * The game time of the last shove of a mob. The game does not save it.
	 */
	public static final AttachmentType<Long> SHOVE_AT = AttachmentRegistry.create(OriginOfSpawns.id("shove_at"));

	/**
	 * The last game time when an armadillo unrolled. The game does not save it.
	 */
	public static final AttachmentType<Long> UNROLL_AT = AttachmentRegistry.create(OriginOfSpawns.id("unroll_at"));

	/**
	 * True when the engine made the roll of an armadillo longer, for its current roll. The game does not save it.
	 */
	public static final AttachmentType<Boolean> ROLL_EXTENDED = AttachmentRegistry.create(OriginOfSpawns.id("roll_extended"));

	/**
	 * The last game time when a strider was warm. The game does not save it.
	 */
	public static final AttachmentType<Long> WARM_AT = AttachmentRegistry.create(OriginOfSpawns.id("warm_at"));

	/**
	 * The count of shear cuts on a sulfur cube before the last cut.
	 */
	public static final AttachmentType<Integer> SHEAR_CUTS =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("shear_cuts"), com.mojang.serialization.Codec.INT);

	/**
	 * The kin group of the mob. The mobs of one spawn pack, one brood, or the same parents share it. The code calls it
	 * {@code kin_group}, because the data folder {@code kin} holds the kin species of the border biomes.
	 */
	public static final AttachmentType<Long> KIN_GROUP =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("kin_group"), com.mojang.serialization.Codec.LONG);

	/**
	 * The kin help of the mob: the player that it helps against, the end of the help, and the end of its cooldown.
	 */
	public static final AttachmentType<io.github.stivengjekaj.originofspawns.evolution.KinGroups.Help> KIN_HELP =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("kin_help"),
					io.github.stivengjekaj.originofspawns.evolution.KinGroups.Help.CODEC);

	/**
	 * The parasite of the mob: its kind and the time when the mob caught it. The client draws its specks.
	 */
	public static final AttachmentType<io.github.stivengjekaj.originofspawns.evolution.Parasites.State> PARASITE =
			AttachmentRegistry.create(OriginOfSpawns.id("parasite"), builder -> builder
					.persistent(io.github.stivengjekaj.originofspawns.evolution.Parasites.State.CODEC)
					.syncWith(io.github.stivengjekaj.originofspawns.evolution.Parasites.State.STREAM_CODEC,
							AttachmentSyncPredicate.all()));

	/**
	 * The game time until which the mob cannot catch a parasite. A mob that loses a parasite gets it.
	 */
	public static final AttachmentType<Long> PARASITE_IMMUNE_UNTIL =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("parasite_immune_until"), com.mojang.serialization.Codec.LONG);

	/**
	 * The game time of the last drop that a parasite made smaller, so that a loot table inside another one acts one
	 * time. The game does not save it.
	 */
	public static final AttachmentType<Long> PARASITE_LOOT_TICK = AttachmentRegistry.create(OriginOfSpawns.id("parasite_loot_tick"));

	/**
	 * The parasite kinds that the player saw, with the hosts where it saw each one, for the Parasites tab.
	 */
	public static final AttachmentType<java.util.Map<String, java.util.List<String>>> PARASITES_SEEN =
			AttachmentRegistry.createPersistent(OriginOfSpawns.id("parasites_seen"), com.mojang.serialization.Codec
					.unboundedMap(com.mojang.serialization.Codec.STRING, com.mojang.serialization.Codec.STRING.listOf()));

	private ModAttachments() {
	}

	/**
	 * Loads this class, so that the attachment types register.
	 */
	public static void register() {
	}
}
