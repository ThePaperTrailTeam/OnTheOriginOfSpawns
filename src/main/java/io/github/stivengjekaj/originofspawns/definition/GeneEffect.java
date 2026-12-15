package io.github.stivengjekaj.originofspawns.definition;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.block.Block;

/**
 * One part of what a gene does. A gene lists its gains and its downsides as effects.
 * The field {@code type} selects the kind of effect.
 */
public sealed interface GeneEffect {
	Map<String, MapCodec<? extends GeneEffect>> TYPES = Map.ofEntries(
			Map.entry("attribute", AttributeChange.CODEC),
			Map.entry("damage_taken", DamageTaken.CODEC),
			Map.entry("ignite_target", IgniteTarget.CODEC),
			Map.entry("water_damage", WaterDamage.CODEC),
			Map.entry("air_loss", AirLoss.CODEC),
			Map.entry("damage_dealt_when", DamageDealtWhen.CODEC),
			Map.entry("damage_taken_when", DamageTakenWhen.CODEC),
			Map.entry("damage_from", DamageFrom.CODEC),
			Map.entry("rally", Rally.CODEC),
			Map.entry("critical_immunity", CriticalImmunity.CODEC),
			Map.entry("effect_on_hit", EffectOnHit.CODEC),
			Map.entry("leech_xp", LeechXp.CODEC),
			Map.entry("call_on_hurt", CallOnHurt.CODEC),
			Map.entry("grave_call", GraveCall.CODEC),
			Map.entry("death_burst", DeathBurst.CODEC),
			Map.entry("death_cloud", DeathCloud.CODEC),
			Map.entry("convert_villagers", ConvertVillagers.CODEC),
			Map.entry("silence", Silence.CODEC),
			Map.entry("loud", Loud.CODEC),
			Map.entry("attack_interval", AttackInterval.CODEC),
			Map.entry("leap", Leap.CODEC),
			Map.entry("hunt", Hunt.CODEC),
			Map.entry("frenzied_targeting", FrenziedTargeting.CODEC),
			Map.entry("translucent", Translucent.CODEC),
			Map.entry("burrow", Burrow.CODEC),
			Map.entry("lurk", Lurk.CODEC),
			Map.entry("speed_when", SpeedWhen.CODEC),
			Map.entry("attribute_when", AttributeWhen.CODEC),
			Map.entry("dodge_projectiles", DodgeProjectiles.CODEC),
			Map.entry("undying", Undying.CODEC),
			Map.entry("effect_immunity", EffectImmunity.CODEC),
			Map.entry("share_damage", ShareDamage.CODEC),
			Map.entry("share_healing", ShareHealing.CODEC),
			Map.entry("heal_multiplier", HealMultiplier.CODEC),
			Map.entry("drain_food", DrainFood.CODEC),
			Map.entry("death_effect", DeathEffect.CODEC),
			Map.entry("sidestep", Sidestep.CODEC),
			Map.entry("climb", Climb.CODEC),
			Map.entry("throw_effect", ThrowEffect.CODEC),
			Map.entry("pick_up_items", PickUpItems.CODEC),
			Map.entry("no_conversion", NoConversion.CODEC),
			Map.entry("regenerate", Regenerate.CODEC),
			Map.entry("call_on_hit", CallOnHit.CODEC),
			Map.entry("ally_effect_on_hit", AllyEffectOnHit.CODEC),
			Map.entry("call_on_sight", CallOnSight.CODEC),
			Map.entry("brood", Brood.CODEC),
			Map.entry("runt", Runt.CODEC),
			Map.entry("siege", Siege.CODEC),
			Map.entry("aura", Aura.CODEC),
			Map.entry("glowing", Glowing.CODEC),
			Map.entry("raise_victim", RaiseVictim.CODEC),
			Map.entry("sunburn", Sunburn.CODEC),
			Map.entry("attract_golems", AttractGolems.CODEC),
			Map.entry("water_pull", WaterPull.CODEC),
			Map.entry("pull_down_on_hit", PullDownOnHit.CODEC),
			Map.entry("drag_under", DragUnder.CODEC),
			Map.entry("swim_vertical", SwimVertical.CODEC),
			Map.entry("trident_chance", TridentChance.CODEC),
			Map.entry("throw_rate", ThrowRate.CODEC),
			Map.entry("throw_range", ThrowRange.CODEC),
			Map.entry("scavenge_tridents", ScavengeTridents.CODEC),
			Map.entry("no_weapon_drop", NoWeaponDrop.CODEC),
			Map.entry("lightning_on_hit", LightningOnHit.CODEC),
			Map.entry("damage_from_behind", DamageFromBehind.CODEC),
			Map.entry("thorns", Thorns.CODEC),
			Map.entry("heal_once", HealOnce.CODEC),
			Map.entry("effect_on_hurt", EffectOnHurt.CODEC),
			Map.entry("harm_when", HarmWhen.CODEC),
			Map.entry("break_boats", BreakBoats.CODEC),
			Map.entry("see_invisible", SeeInvisible.CODEC),
			Map.entry("sneak_blind", SneakBlind.CODEC),
			Map.entry("lure", Lure.CODEC),
			Map.entry("keep_distance", KeepDistance.CODEC),
			Map.entry("arrow_spread", ArrowSpread.CODEC),
			Map.entry("pierce_shields", PierceShields.CODEC),
			Map.entry("damage_from_front", DamageFromFront.CODEC),
			Map.entry("damage_from_enchantment", DamageFromEnchantment.CODEC),
			Map.entry("ignored_by", IgnoredBy.CODEC),
			Map.entry("reassemble", Reassemble.CODEC),
			Map.entry("barrage", Barrage.CODEC),
			Map.entry("jockey", Jockey.CODEC),
			Map.entry("draw_time", DrawTime.CODEC),
			Map.entry("freeze_on_hit", FreezeOnHit.CODEC),
			Map.entry("freeze_attacker", FreezeAttacker.CODEC),
			Map.entry("freeze_aura", FreezeAura.CODEC),
			Map.entry("fan_shot", FanShot.CODEC),
			Map.entry("arrow_knockback", ArrowKnockback.CODEC),
			Map.entry("walk_on_powder_snow", WalkOnPowderSnow.CODEC),
			Map.entry("arrow_effect", ArrowEffect.CODEC),
			Map.entry("death_block", DeathBlock.CODEC),
			Map.entry("armor_break", ArmorBreak.CODEC),
			Map.entry("gaze_effect", GazeEffect.CODEC),
			Map.entry("call_on_death", CallOnDeath.CODEC),
			Map.entry("heal_on_ally_death", HealOnAllyDeath.CODEC),
			Map.entry("hidden_from_afar", HiddenFromAfar.CODEC),
			Map.entry("ghost_arrows", GhostArrows.CODEC),
			Map.entry("heal_on_hit", HealOnHit.CODEC),
			Map.entry("regrow", Regrow.CODEC),
			Map.entry("parry", Parry.CODEC),
			Map.entry("cleave", Cleave.CODEC),
			Map.entry("skull_shot", SkullShot.CODEC),
			Map.entry("death_spawn", DeathSpawn.CODEC),
			Map.entry("soul_hunger", SoulHunger.CODEC),
			Map.entry("damage_to", DamageTo.CODEC),
			Map.entry("snowball_damage", SnowballDamage.CODEC),
			Map.entry("water_sensitive", WaterSensitive.CODEC),
			Map.entry("disarm", Disarm.CODEC),
			Map.entry("blast_size", BlastSize.CODEC),
			Map.entry("fuse_time", FuseTime.CODEC),
			Map.entry("blast_cloud", BlastCloud.CODEC),
			Map.entry("blast_effect", BlastEffect.CODEC),
			Map.entry("chain_reaction", ChainReaction.CODEC),
			Map.entry("aftershock", Aftershock.CODEC),
			Map.entry("silent_fuse", SilentFuse.CODEC),
			Map.entry("charged_spawn", ChargedSpawn.CODEC),
			Map.entry("charge_when", ChargeWhen.CODEC),
			Map.entry("blast_lightning", BlastLightning.CODEC),
			Map.entry("lightning_immunity", LightningImmunity.CODEC),
			Map.entry("web_on_hit", WebOnHit.CODEC),
			Map.entry("web_trail", WebTrail.CODEC),
			Map.entry("web_shot", WebShot.CODEC),
			Map.entry("leap_strike", LeapStrike.CODEC),
			Map.entry("first_strike", FirstStrike.CODEC),
			Map.entry("hunt_in_light", HuntInLight.CODEC),
			Map.entry("bite_poison", BitePoison.CODEC),
			Map.entry("damage_from_item", DamageFromItem.CODEC),
			Map.entry("rocket_chance", RocketChance.CODEC),
			Map.entry("rocket_shot", RocketShot.CODEC),
			Map.entry("rocket_blast", RocketBlast.CODEC),
			Map.entry("patrol_size", PatrolSize.CODEC),
			Map.entry("knockback", Knockback.CODEC),
			Map.entry("fang_damage", FangDamage.CODEC),
			Map.entry("fang_effect", FangEffect.CODEC),
			Map.entry("fang_launch", FangLaunch.CODEC),
			Map.entry("fang_heal", FangHeal.CODEC),
			Map.entry("spell_interval", SpellInterval.CODEC),
			Map.entry("fang_line", FangLine.CODEC),
			Map.entry("fang_ring", FangRing.CODEC),
			Map.entry("vex_count", VexCount.CODEC),
			Map.entry("vex_health", VexHealth.CODEC),
			Map.entry("vex_damage", VexDamage.CODEC),
			Map.entry("vex_life", VexLife.CODEC),
			Map.entry("vex_effect", VexEffect.CODEC),
			Map.entry("vex_heal", VexHeal.CODEC),
			Map.entry("hex", Hex.CODEC),
			Map.entry("decoy", Decoy.CODEC),
			Map.entry("potion_duration", PotionDuration.CODEC),
			Map.entry("potion_level", PotionLevel.CODEC),
			Map.entry("potion_swap", PotionSwap.CODEC),
			Map.entry("potion_extra", PotionExtra.CODEC),
			Map.entry("potion_lingering", PotionLingering.CODEC),
			Map.entry("potion_count", PotionCount.CODEC),
			Map.entry("potion_splash", PotionSplash.CODEC),
			Map.entry("potion_damage", PotionDamage.CODEC),
			Map.entry("potion_shards", PotionShards.CODEC),
			Map.entry("potion_heal", PotionHeal.CODEC),
			Map.entry("drink", Drink.CODEC),
			Map.entry("shared_drink", SharedDrink.CODEC),
			Map.entry("heal_throw", HealThrow.CODEC),
			Map.entry("teleport_to_target", TeleportToTarget.CODEC),
			Map.entry("teleport_behind", TeleportBehind.CODEC),
			Map.entry("escape_teleport", EscapeTeleport.CODEC),
			Map.entry("blast_teleport", BlastTeleport.CODEC),
			Map.entry("aimed_teleport", AimedTeleport.CODEC),
			Map.entry("teleport_strike", TeleportStrike.CODEC),
			Map.entry("stare_effect", StareEffect.CODEC),
			Map.entry("stare_range", StareRange.CODEC),
			Map.entry("stare_through_pumpkin", StareThroughPumpkin.CODEC),
			Map.entry("block_throw", BlockThrow.CODEC),
			Map.entry("thrown_block_damage", ThrownBlockDamage.CODEC),
			Map.entry("thrown_block_effect", ThrownBlockEffect.CODEC),
			Map.entry("thrown_block_shield", ThrownBlockShield.CODEC),
			Map.entry("pickup_blocks", PickupBlocks.CODEC),
			Map.entry("teleport_target_on_hit", TeleportTargetOnHit.CODEC),
			Map.entry("water_damage_taken", WaterDamageTaken.CODEC),
			Map.entry("pearl_chance", PearlChance.CODEC),
			Map.entry("lifespan", Lifespan.CODEC),
			Map.entry("life_on_hit", LifeOnHit.CODEC),
			Map.entry("age_spawn", AgeSpawn.CODEC),
			Map.entry("projectile_teleport", ProjectileTeleport.CODEC),
			Map.entry("call_others", CallOthers.CODEC),
			Map.entry("spawn_size", SpawnSize.CODEC),
			Map.entry("hop", Hop.CODEC),
			Map.entry("landing_damage", LandingDamage.CODEC),
			Map.entry("landing_effect", LandingEffect.CODEC),
			Map.entry("landing_armor_damage", LandingArmorDamage.CODEC),
			Map.entry("landing_shield_stop", LandingShieldStop.CODEC),
			Map.entry("split_count", SplitCount.CODEC),
			Map.entry("split_effect", SplitEffect.CODEC),
			Map.entry("split_jump", SplitJump.CODEC),
			Map.entry("split_area_effect", SplitAreaEffect.CODEC),
			Map.entry("tiny_damage", TinyDamage.CODEC),
			Map.entry("grow", Grow.CODEC),
			Map.entry("bud", Bud.CODEC),
			Map.entry("touch_reach", TouchReach.CODEC),
			Map.entry("shield_break", ShieldBreak.CODEC),
			Map.entry("hop_back", HopBack.CODEC),
			Map.entry("fire_on_hurt", FireOnHurt.CODEC),
			Map.entry("lava_exit_fire", LavaExitFire.CODEC),
			Map.entry("fire_aura", FireAura.CODEC),
			Map.entry("fireball_shot", FireballShot.CODEC),
			Map.entry("blast_heal", BlastHeal.CODEC),
			Map.entry("fire_trail", FireTrail.CODEC),
			Map.entry("lava_pool", LavaPool.CODEC),
			Map.entry("anger_range", AngerRange.CODEC),
			Map.entry("anger_time", AngerTime.CODEC),
			Map.entry("anger_after_death", AngerAfterDeath.CODEC),
			Map.entry("self_effect_on_hurt", SelfEffectOnHurt.CODEC),
			Map.entry("self_effect_on_hit", SelfEffectOnHit.CODEC),
			Map.entry("spawn_enchantment", SpawnEnchantment.CODEC),
			Map.entry("conversion_time", ConversionTime.CODEC),
			Map.entry("gold_armor_attack", GoldArmorAttack.CODEC),
			Map.entry("no_fear", NoFear.CODEC),
			Map.entry("guard_gold", GuardGold.CODEC),
			Map.entry("shatter_armor", ShatterArmor.CODEC),
			Map.entry("hit_throw", HitThrow.CODEC),
			Map.entry("fear_guard", FearGuard.CODEC),
			Map.entry("eat_items", EatItems.CODEC),
			Map.entry("hunt_mobs", HuntMobs.CODEC),
			Map.entry("run_strike", RunStrike.CODEC),
			Map.entry("effect_on_ally_death", EffectOnAllyDeath.CODEC),
			Map.entry("player_first", PlayerFirst.CODEC),
			Map.entry("smite_resist", SmiteResist.CODEC),
			Map.entry("flying_speed", FlyingSpeed.CODEC),
			Map.entry("sun_shade", SunShade.CODEC),
			Map.entry("swoop_call", SwoopCall.CODEC),
			Map.entry("blast_shield_stop", BlastShieldStop.CODEC),
			Map.entry("blast_fire", BlastFire.CODEC),
			Map.entry("small_fireball_fan", SmallFireballFan.CODEC),
			Map.entry("hard_fireball", HardFireball.CODEC),
			Map.entry("float_height", FloatHeight.CODEC),
			Map.entry("return_ward", ReturnWard.CODEC),
			Map.entry("burst_count", BurstCount.CODEC),
			Map.entry("burst_fan", BurstFan.CODEC),
			Map.entry("fireball_speed", FireballSpeed.CODEC),
			Map.entry("fireball_fire_time", FireballFireTime.CODEC),
			Map.entry("fireball_blast", FireballBlast.CODEC),
			Map.entry("fireball_cloud", FireballCloud.CODEC),
			Map.entry("seeker_fireballs", SeekerFireballs.CODEC),
			Map.entry("fireball_ring", FireballRing.CODEC),
			Map.entry("burn_pain", BurnPain.CODEC),
			Map.entry("fire_feed", FireFeed.CODEC),
			Map.entry("keep_above", KeepAbove.CODEC),
			Map.entry("dive", Dive.CODEC),
			Map.entry("flee", Flee.CODEC),
			Map.entry("snowball_damage_taken", SnowballDamageTaken.CODEC),
			Map.entry("boil_off", BoilOff.CODEC),
			Map.entry("push_on_hurt", PushOnHurt.CODEC),
			Map.entry("wind_push", WindPush.CODEC),
			Map.entry("wind_lift", WindLift.CODEC),
			Map.entry("wind_charge_damage", WindChargeDamage.CODEC),
			Map.entry("jump_shot", JumpShot.CODEC),
			Map.entry("spin_up", SpinUp.CODEC),
			Map.entry("charge_each_player", ChargeEachPlayer.CODEC),
			Map.entry("lightning_call", LightningCall.CODEC),
			Map.entry("escape_jump", EscapeJump.CODEC),
			Map.entry("fireball_fire_spread", FireballFireSpread.CODEC),
			Map.entry("swim_hop", SwimHop.CODEC),
			Map.entry("rebound", Rebound.CODEC),
			Map.entry("laser_damage", LaserDamage.CODEC),
			Map.entry("laser_charge", LaserCharge.CODEC),
			Map.entry("charge_after_kill", ChargeAfterKill.CODEC),
			Map.entry("laser_split", LaserSplit.CODEC),
			Map.entry("laser_lock", LaserLock.CODEC),
			Map.entry("charge_damage", ChargeDamage.CODEC),
			Map.entry("spike_damage", SpikeDamage.CODEC),
			Map.entry("spike_effect", SpikeEffect.CODEC),
			Map.entry("shore_hop", ShoreHop.CODEC),
			Map.entry("ram", Ram.CODEC),
			Map.entry("close_snap", CloseSnap.CODEC),
			Map.entry("riders", Riders.CODEC),
			Map.entry("rider_effect_when_wounded", RiderEffectWhenWounded.CODEC),
			Map.entry("kick", Kick.CODEC),
			Map.entry("kick_damage", KickDamage.CODEC),
			Map.entry("kick_effect", KickEffect.CODEC),
			Map.entry("kick_shield_stop", KickShieldStop.CODEC),
			Map.entry("kick_push", KickPush.CODEC),
			Map.entry("kick_area", KickArea.CODEC),
			Map.entry("mount_dash", MountDash.CODEC),
			Map.entry("dash_rate", DashRate.CODEC),
			Map.entry("dash_length", DashLength.CODEC),
			Map.entry("dash_leap", DashLeap.CODEC),
			Map.entry("dash_hit", DashHit.CODEC),
			Map.entry("dash_cloud", DashCloud.CODEC),
			Map.entry("dash_strike", DashStrike.CODEC),
			Map.entry("rider_target_spit", RiderTargetSpit.CODEC),
			Map.entry("rider_target_charge", RiderTargetCharge.CODEC),
			Map.entry("charge_rate", ChargeRate.CODEC),
			Map.entry("charge_push", ChargePush.CODEC),
			Map.entry("drain_air", DrainAir.CODEC),
			Map.entry("self_effect_after", SelfEffectAfter.CODEC),
			Map.entry("ink_effect", InkEffect.CODEC),
			Map.entry("ink_reach", InkReach.CODEC),
			Map.entry("ink_rate", InkRate.CODEC),
			Map.entry("translucent_on_hurt", TranslucentOnHurt.CODEC),
			Map.entry("swim_speed", SwimSpeed.CODEC),
			Map.entry("trap_range", TrapRange.CODEC),
			Map.entry("trap_life", TrapLife.CODEC),
			Map.entry("trap_horsemen", TrapHorsemen.CODEC),
			Map.entry("trap_effect", TrapEffect.CODEC),
			Map.entry("trap_lightning", TrapLightning.CODEC),
			Map.entry("horsemen_rally", HorsemenRally.CODEC),
			Map.entry("wake_range", WakeRange.CODEC),
			Map.entry("wake_on_sight", WakeOnSight.CODEC),
			Map.entry("wake_on_death", WakeOnDeath.CODEC),
			Map.entry("hide_in_stone", HideInStone.CODEC),
			Map.entry("hide_brood", HideBrood.CODEC),
			Map.entry("stone_seed", StoneSeed.CODEC),
			Map.entry("gnaw", Gnaw.CODEC),
			Map.entry("dodge_melee", DodgeMelee.CODEC),
			Map.entry("bane_resist", BaneResist.CODEC),
			Map.entry("brood_on_hurt", BroodOnHurt.CODEC),
			Map.entry("emerge_strike", EmergeStrike.CODEC),
			Map.entry("spit", Spit.CODEC),
			Map.entry("bullet_damage", BulletDamage.CODEC),
			Map.entry("bullet_speed", BulletSpeed.CODEC),
			Map.entry("bullet_levitation", BulletLevitation.CODEC),
			Map.entry("double_shot", DoubleShot.CODEC),
			Map.entry("lid_snap", LidSnap.CODEC),
			Map.entry("teleport_on_hurt", TeleportOnHurt.CODEC),
			Map.entry("shut_after_teleport", ShutAfterTeleport.CODEC),
			Map.entry("sight_teleport", SightTeleport.CODEC),
			Map.entry("split_on_hurt", SplitOnHurt.CODEC),
			Map.entry("split_limit", SplitLimit.CODEC),
			Map.entry("split_heir", SplitHeir.CODEC),
			Map.entry("split_scatter", SplitScatter.CODEC),
			Map.entry("roar_range", RoarRange.CODEC),
			Map.entry("roar_damage", RoarDamage.CODEC),
			Map.entry("roar_effect", RoarEffect.CODEC),
			Map.entry("roar_on_hurt", RoarOnHurt.CODEC),
			Map.entry("roar_on_kill", RoarOnKill.CODEC),
			Map.entry("stun_chance", StunChance.CODEC),
			Map.entry("no_stun", NoStun.CODEC),
			Map.entry("no_roar", NoRoar.CODEC),
			Map.entry("ground_charge", GroundCharge.CODEC),
			Map.entry("trample", Trample.CODEC),
			Map.entry("speed_after", SpeedAfter.CODEC),
			Map.entry("heal_on_rider_hit", HealOnRiderHit.CODEC),
			Map.entry("rider_strike", RiderStrike.CODEC),
			Map.entry("raid_rider", RaidRider.CODEC),
			Map.entry("raid_hunt", RaidHunt.CODEC),
			Map.entry("watched_step", WatchedStep.CODEC),
			Map.entry("twitch_on_hurt", TwitchOnHurt.CODEC),
			Map.entry("heart_twitch", HeartTwitch.CODEC),
			Map.entry("ignore_far_look_in_dark", IgnoreFarLookInDark.CODEC),
			Map.entry("ignore_look_after_hit", IgnoreLookAfterHit.CODEC),
			Map.entry("ignore_shield_look", IgnoreShieldLook.CODEC),
			Map.entry("blink_strike", BlinkStrike.CODEC),
			Map.entry("hard_heart", HardHeart.CODEC),
			Map.entry("heart_thorns", HeartThorns.CODEC),
			Map.entry("heart_burst", HeartBurst.CODEC),
			Map.entry("heart_leash", HeartLeash.CODEC),
			Map.entry("heart_guard", HeartGuard.CODEC),
			Map.entry("hidden_heart", HiddenHeart.CODEC),
			Map.entry("dark_heart", DarkHeart.CODEC),
			Map.entry("heart_sense", HeartSense.CODEC),
			Map.entry("blast_sense", BlastSense.CODEC),
			Map.entry("lone_watch", LoneWatch.CODEC),
			Map.entry("look_wake_range", LookWakeRange.CODEC),
			Map.entry("still_after_look", StillAfterLook.CODEC),
			Map.entry("dark_eyes", DarkEyes.CODEC),
			Map.entry("attack_reach", AttackReach.CODEC),
			Map.entry("quiet_steps", QuietSteps.CODEC),
			Map.entry("flank_shield", FlankShield.CODEC),
			Map.entry("target_after_kill", TargetAfterKill.CODEC),
			Map.entry("keep_stinger", KeepStinger.CODEC),
			Map.entry("sting_poison", StingPoison.CODEC),
			Map.entry("charge_lift", ChargeLift.CODEC),
			Map.entry("charge_range", ChargeRange.CODEC),
			Map.entry("air_time", AirTime.CODEC),
			Map.entry("fight_back", FightBack.CODEC),
			Map.entry("hit_lift", HitLift.CODEC),
			Map.entry("heal_on_kill", HealOnKill.CODEC),
			Map.entry("place_speed", PlaceSpeed.CODEC),
			Map.entry("ore_glow", OreGlow.CODEC),
			Map.entry("crop_growth", CropGrowth.CODEC),
			Map.entry("extra_harvest", ExtraHarvest.CODEC),
			Map.entry("hunger_rate", HungerRate.CODEC),
			Map.entry("night_vision_in_dark", NightVisionInDark.CODEC),
			Map.entry("sun_blind", SunBlind.CODEC),
			Map.entry("status_when", StatusWhen.CODEC),
			Map.entry("sun_air_loss", SunAirLoss.CODEC),
			Map.entry("notice_range", NoticeRange.CODEC),
			Map.entry("animals_flee", AnimalsFlee.CODEC),
			Map.entry("knockback_taken", KnockbackTaken.CODEC),
			Map.entry("sink", Sink.CODEC),
			Map.entry("freeze_rate", FreezeRate.CODEC),
			Map.entry("graze", Graze.CODEC),
			Map.entry("food_value", FoodValue.CODEC),
			Map.entry("raw_meat", RawMeat.CODEC),
			Map.entry("saturation_rate", SaturationRate.CODEC),
			Map.entry("adrenaline", Adrenaline.CODEC),
			Map.entry("adrenaline_crash", AdrenalineCrash.CODEC),
			Map.entry("natural_healing", NaturalHealing.CODEC),
			Map.entry("potion_healing", PotionHealing.CODEC),
			Map.entry("echolocation", Echolocation.CODEC),
			Map.entry("mob_trails", MobTrails.CODEC),
			Map.entry("nausea_triggers", NauseaTriggers.CODEC),
			Map.entry("claws", Claws.CODEC),
			Map.entry("tool_wear", ToolWear.CODEC),
			Map.entry("wall_climb", WallClimb.CODEC),
			Map.entry("jump_hunger", JumpHunger.CODEC),
			Map.entry("camouflage", Camouflage.CODEC),
			Map.entry("sleep_restore", SleepRestore.CODEC),
			Map.entry("after_sleep", AfterSleep.CODEC),
			Map.entry("symbiosis", Symbiosis.CODEC),
			Map.entry("shared_damage", SharedDamage.CODEC),
			Map.entry("immune_memory", ImmuneMemory.CODEC),
			Map.entry("good_effects", GoodEffects.CODEC),
			Map.entry("tough_stomach", ToughStomach.CODEC),
			Map.entry("golden_apple", GoldenApple.CODEC),
			Map.entry("glow_light", GlowLight.CODEC),
			Map.entry("sun_proof", SunProof.CODEC),
			Map.entry("freeze_immune", FreezeImmune.CODEC),
			Map.entry("heal_drink_rate", HealDrinkRate.CODEC),
			Map.entry("mimic_scent", MimicScent.CODEC),
			Map.entry("trade_penalty", TradePenalty.CODEC),
			Map.entry("golem_anger", GolemAnger.CODEC),
			Map.entry("extra_milk", ExtraMilk.CODEC),
			Map.entry("milk_effect", MilkEffect.CODEC),
			Map.entry("milk_cooldown", MilkCooldown.CODEC),
			Map.entry("drops", Drops.CODEC),
			Map.entry("shear_drops", ShearDrops.CODEC),
			Map.entry("growth_aura", GrowthAura.CODEC),
			Map.entry("calf_growth", CalfGrowth.CODEC),
			Map.entry("panic_time", PanicTime.CODEC),
			Map.entry("panic_call", PanicCall.CODEC),
			Map.entry("guard_young", GuardYoung.CODEC),
			Map.entry("burn_limit", BurnLimit.CODEC),
			Map.entry("wool_color", WoolColor.CODEC),
			Map.entry("regrow_meals", RegrowMeals.CODEC),
			Map.entry("feed_regrow", FeedRegrow.CODEC),
			Map.entry("graze_rate", GrazeRate.CODEC),
			Map.entry("graze_strip", GrazeStrip.CODEC),
			Map.entry("hidden_from_hunters", HiddenFromHunters.CODEC),
			Map.entry("calm_near_tempter", CalmNearTempter.CODEC),
			Map.entry("tempt_call", TemptCall.CODEC),
			Map.entry("panic_jump", PanicJump.CODEC),
			Map.entry("shear_second_color", ShearSecondColor.CODEC),
			Map.entry("extra_litter", ExtraLitter.CODEC),
			Map.entry("dig_up", DigUp.CODEC),
			Map.entry("dig_scar", DigScar.CODEC),
			Map.entry("fattening", Fattening.CODEC),
			Map.entry("glean", Glean.CODEC),
			Map.entry("trample_farmland", TrampleFarmland.CODEC),
			Map.entry("boost_time", BoostTime.CODEC),
			Map.entry("breath", Breath.CODEC),
			Map.entry("egg_rate", EggRate.CODEC),
			Map.entry("no_egg_near_young", NoEggNearYoung.CODEC),
			Map.entry("egg_hatch", EggHatch.CODEC),
			Map.entry("timed_drop", TimedDrop.CODEC),
			Map.entry("flee_flight", FleeFlight.CODEC),
			Map.entry("no_flap", NoFlap.CODEC),
			Map.entry("glide", Glide.CODEC),
			Map.entry("roost", Roost.CODEC),
			Map.entry("peck_back", PeckBack.CODEC),
			Map.entry("alarm_call", AlarmCall.CODEC),
			Map.entry("predator_sight", PredatorSight.CODEC),
			Map.entry("dawn_call", DawnCall.CODEC),
			Map.entry("attribute_after", AttributeAfter.CODEC),
			Map.entry("rear_chance", RearChance.CODEC),
			Map.entry("rider_fall", RiderFall.CODEC),
			Map.entry("air_speed", AirSpeed.CODEC),
			Map.entry("ram_path", RamPath.CODEC),
			Map.entry("barding", Barding.CODEC),
			Map.entry("acceleration", Acceleration.CODEC),
			Map.entry("homing", Homing.CODEC),
			Map.entry("dash_charge", DashCharge.CODEC),
			Map.entry("stand_time", StandTime.CODEC),
			Map.entry("sit_rate", SitRate.CODEC),
			Map.entry("rider_protection", RiderProtection.CODEC),
			Map.entry("rider_guard", RiderGuard.CODEC),
			Map.entry("mount_lock", MountLock.CODEC),
			Map.entry("scare", Scare.CODEC),
			Map.entry("owner_regen", OwnerRegen.CODEC),
			Map.entry("owner_aura", OwnerAura.CODEC),
			Map.entry("owner_teleport", OwnerTeleport.CODEC),
			Map.entry("wake_effect", WakeEffect.CODEC),
			Map.entry("night_wander", NightWander.CODEC),
			Map.entry("rare_gift", RareGift.CODEC),
			Map.entry("daily_gift", DailyGift.CODEC),
			Map.entry("kill_gift", KillGift.CODEC),
			Map.entry("strike_from_above", StrikeFromAbove.CODEC),
			Map.entry("rest_rate", RestRate.CODEC),
			Map.entry("flee_range", FleeRange.CODEC),
			Map.entry("crop_raid", CropRaid.CODEC),
			Map.entry("conspicuous", Conspicuous.CODEC),
			Map.entry("dig_in", DigIn.CODEC),
			Map.entry("feed_effect", FeedEffect.CODEC),
			Map.entry("pounce", Pounce.CODEC),
			Map.entry("fetch", Fetch.CODEC),
			Map.entry("fetch_kills", FetchKills.CODEC),
			Map.entry("item_search", ItemSearch.CODEC),
			Map.entry("steal_drops", StealDrops.CODEC),
			Map.entry("berry_drop", BerryDrop.CODEC),
			Map.entry("seed_spread", SeedSpread.CODEC),
			Map.entry("den_cache", DenCache.CODEC),
			Map.entry("sleep_longer", SleepLonger.CODEC),
			Map.entry("light_sleep", LightSleep.CODEC),
			Map.entry("extra_eggs", ExtraEggs.CODEC),
			Map.entry("nest_guard", NestGuard.CODEC),
			Map.entry("nest_time", NestTime.CODEC),
			Map.entry("hatch_rate", HatchRate.CODEC),
			Map.entry("grow_drops", GrowDrops.CODEC),
			Map.entry("water_graze", WaterGraze.CODEC),
			Map.entry("dive_on_hurt", DiveOnHurt.CODEC),
			Map.entry("breed_home", BreedHome.CODEC),
			Map.entry("play_dead_rate", PlayDeadRate.CODEC),
			Map.entry("play_dead_time", PlayDeadTime.CODEC),
			Map.entry("support_regen", SupportRegen.CODEC),
			Map.entry("support_effect", SupportEffect.CODEC),
			Map.entry("dry_rate", DryRate.CODEC),
			Map.entry("pack_hunt", PackHunt.CODEC),
			Map.entry("guard_players", GuardPlayers.CODEC),
			Map.entry("tongue_reach", TongueReach.CODEC),
			Map.entry("extra_prey", ExtraPrey.CODEC),
			Map.entry("prey_preference", PreyPreference.CODEC),
			Map.entry("kill_drop_bonus", KillDropBonus.CODEC),
			Map.entry("ember_charge", EmberCharge.CODEC),
			Map.entry("croak_lure", CroakLure.CODEC),
			Map.entry("dig_wait", DigWait.CODEC),
			Map.entry("dig_loot", DigLoot.CODEC),
			Map.entry("dig_blocks", DigBlocks.CODEC),
			Map.entry("scent_find", ScentFind.CODEC),
			Map.entry("moss_spread", MossSpread.CODEC),
			Map.entry("shove", Shove.CODEC),
			Map.entry("shed_rate", ShedRate.CODEC),
			Map.entry("brush_drops", BrushDrops.CODEC),
			Map.entry("roll_time", RollTime.CODEC),
			Map.entry("roll_delay", RollDelay.CODEC),
			Map.entry("bug_lick", BugLick.CODEC),
			Map.entry("mob_aura", MobAura.CODEC),
			Map.entry("den_run", DenRun.CODEC),
			Map.entry("stay_warm", StayWarm.CODEC),
			Map.entry("rider_effect", RiderEffect.CODEC),
			Map.entry("fever_run", FeverRun.CODEC),
			Map.entry("dismount_effect", DismountEffect.CODEC),
			Map.entry("charge_swimmers", ChargeSwimmers.CODEC),
			Map.entry("push_power", PushPower.CODEC),
			Map.entry("block_power", BlockPower.CODEC),
			Map.entry("shear_cuts", ShearCuts.CODEC),
			Map.entry("seal_block", SealBlock.CODEC),
			Map.entry("buoyant", Buoyant.CODEC),
			Map.entry("breed_cost", BreedCost.CODEC),
			Map.entry("contact_burn", ContactBurn.CODEC),
			Map.entry("steady_fuse", SteadyFuse.CODEC),
			Map.entry("trade_price", TradePrice.CODEC),
			Map.entry("trade_goods", TradeGoods.CODEC),
			Map.entry("extra_trade", ExtraTrade.CODEC),
			Map.entry("restocks", Restocks.CODEC),
			Map.entry("demand_rate", DemandRate.CODEC),
			Map.entry("reputation_rate", ReputationRate.CODEC),
			Map.entry("heal_aura", HealAura.CODEC),
			Map.entry("golem_call", GolemCall.CODEC),
			Map.entry("cure_aid", CureAid.CODEC),
			Map.entry("turn_chance", TurnChance.CODEC),
			Map.entry("cure_reward", CureReward.CODEC),
			Map.entry("keep_profession", KeepProfession.CODEC),
			Map.entry("raid_alarm", RaidAlarm.CODEC),
			Map.entry("ring_bell", RingBell.CODEC),
			Map.entry("hide_in_raid", HideInRaid.CODEC),
			Map.entry("door_bar", DoorBar.CODEC),
			Map.entry("replant", Replant.CODEC),
			Map.entry("harvest_bonus", HarvestBonus.CODEC),
			Map.entry("share_food", ShareFood.CODEC),
			Map.entry("morning_drop", MorningDrop.CODEC),
			Map.entry("point_structure", PointStructure.CODEC),
			Map.entry("extra_buy", ExtraBuy.CODEC),
			Map.entry("rare_trade", RareTrade.CODEC),
			Map.entry("biome_map_trade", BiomeMapTrade.CODEC),
			Map.entry("leave_sooner", LeaveSooner.CODEC),
			Map.entry("pack_health", PackHealth.CODEC),
			Map.entry("llama_guard", LlamaGuard.CODEC),
			Map.entry("extra_llama", ExtraLlama.CODEC),
			Map.entry("shared_veil", SharedVeil.CODEC),
			Map.entry("drop_lead", DropLead.CODEC),
			Map.entry("veil", Veil.CODEC),
			Map.entry("veil_on_hurt", VeilOnHurt.CODEC),
			Map.entry("dart_on_hurt", DartOnHurt.CODEC),
			Map.entry("seek_depth", SeekDepth.CODEC),
			Map.entry("flop_to_water", FlopToWater.CODEC),
			Map.entry("current_push", CurrentPush.CODEC),
			Map.entry("climb_water", ClimbWater.CODEC),
			Map.entry("breach", Breach.CODEC),
			Map.entry("big_spawn", BigSpawn.CODEC),
			Map.entry("fish_colors", FishColors.CODEC),
			Map.entry("first_hit_shield", FirstHitShield.CODEC),
			Map.entry("bluff", Bluff.CODEC),
			Map.entry("shake_off", ShakeOff.CODEC),
			Map.entry("fin_flare", FinFlare.CODEC),
			Map.entry("follow_mobs", FollowMobs.CODEC),
			Map.entry("remove_effect_aura", RemoveEffectAura.CODEC),
			Map.entry("coral_home", CoralHome.CODEC),
			Map.entry("puff", Puff.CODEC),
			Map.entry("puff_time", PuffTime.CODEC),
			Map.entry("sting", Sting.CODEC),
			Map.entry("spine_scare", SpineScare.CODEC),
			Map.entry("ink_cloud", InkCloud.CODEC),
			Map.entry("hazard_avoid", HazardAvoid.CODEC),
			Map.entry("roost_wake", RoostWake.CODEC),
			Map.entry("dark_roost", DarkRoost.CODEC),
			Map.entry("roost_mushroom", RoostMushroom.CODEC),
			Map.entry("colony_alarm", ColonyAlarm.CODEC),
			Map.entry("mimic_range", MimicRange.CODEC),
			Map.entry("hiss_warning", HissWarning.CODEC),
			Map.entry("cure_parasite", CureParasite.CODEC),
			Map.entry("flee_from", FleeFrom.CODEC),
			Map.entry("turn_on_hunters", TurnOnHunters.CODEC),
			Map.entry("shoulder_guard", ShoulderGuard.CODEC),
			Map.entry("shoulder_glow", ShoulderGlow.CODEC),
			Map.entry("feather_fall", FeatherFall.CODEC),
			Map.entry("shoulder_mimic", ShoulderMimic.CODEC),
			Map.entry("seek_jukebox", SeekJukebox.CODEC),
			Map.entry("dance_call", DanceCall.CODEC),
			Map.entry("cookie_safe", CookieSafe.CODEC),
			Map.entry("item_range", ItemRange.CODEC),
			Map.entry("kin_sorter", KinSorter.CODEC),
			Map.entry("duplicate_wait", DuplicateWait.CODEC),
			Map.entry("copy_health", CopyHealth.CODEC),
			Map.entry("shard_saver", ShardSaver.CODEC),
			Map.entry("note_range", NoteRange.CODEC),
			Map.entry("heal_interval", HealInterval.CODEC),
			Map.entry("evade", Evade.CODEC),
			Map.entry("escape_flight", EscapeFlight.CODEC),
			Map.entry("curse", Curse.CODEC),
			Map.entry("spike_reach", SpikeReach.CODEC),
			Map.entry("spike_volley", SpikeVolley.CODEC),
			Map.entry("bubble_snare", BubbleSnare.CODEC),
			Map.entry("ally_shield", AllyShield.CODEC),
			Map.entry("call_at_health", CallAtHealth.CODEC),
			Map.entry("skull_volley", SkullVolley.CODEC),
			Map.entry("skulls", Skulls.CODEC),
			Map.entry("armor_threshold", ArmorThreshold.CODEC),
			Map.entry("rending_charge", RendingCharge.CODEC),
			Map.entry("quake", Quake.CODEC),
			Map.entry("summon_at_health", SummonAtHealth.CODEC),
			Map.entry("bone_command", BoneCommand.CODEC),
			Map.entry("listen_range", ListenRange.CODEC),
			Map.entry("deep_hearing", DeepHearing.CODEC),
			Map.entry("dig_delay", DigDelay.CODEC),
			Map.entry("sniff", Sniff.CODEC),
			Map.entry("trail_scent", TrailScent.CODEC),
			Map.entry("sonic_boom", SonicBoom.CODEC),
			Map.entry("darkness_pulse", DarknessPulse.CODEC),
			Map.entry("sculk_bloom", SculkBloom.CODEC),
			Map.entry("burrow_ambush", BurrowAmbush.CODEC),
			Map.entry("crystal_heal", CrystalHeal.CODEC),
			Map.entry("caged_crystals", CagedCrystals.CODEC),
			Map.entry("crystal_regrowth", CrystalRegrowth.CODEC),
			Map.entry("breath_cloud", BreathCloud.CODEC),
			Map.entry("strafe", Strafe.CODEC),
			Map.entry("wing_sweep", WingSweep.CODEC),
			Map.entry("part_damage", PartDamage.CODEC),
			Map.entry("sit_damage_limit", SitDamageLimit.CODEC),
			Map.entry("head_damage_taken", HeadDamageTaken.CODEC),
			Map.entry("dive_strike", DiveStrike.CODEC),
			Map.entry("lift_roar", LiftRoar.CODEC),
			Map.entry("sit_time", SitTime.CODEC)
	);

	Codec<GeneEffect> CODEC = Codec.STRING.partialDispatch("type",
			effect -> DataResult.success(effect.type()),
			type -> TYPES.containsKey(type)
					? DataResult.success(TYPES.get(type))
					: DataResult.error(() -> "Unknown gene effect type: " + type));

	String type();

	/**
	 * Returns the effect with its strength scaled by the factor. The factor 1 gives the full effect. The Lamarck school
	 * uses a factor under 1 for a perk that still grows. A multiplier moves toward 1, and an amount moves toward 0. An
	 * effect with no strength returns itself.
	 */
	default GeneEffect scaled(double factor) {
		return this;
	}

	/**
	 * Changes an attribute of the mob, for example its speed or its maximum health.
	 */
	record AttributeChange(Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation)
			implements GeneEffect {
		public static final MapCodec<AttributeChange> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Attribute.CODEC.fieldOf("attribute").forGetter(AttributeChange::attribute),
				Codec.DOUBLE.fieldOf("amount").forGetter(AttributeChange::amount),
				AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(AttributeChange::operation)
		).apply(instance, AttributeChange::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new AttributeChange(attribute, amount * factor, operation);
		}

		@Override
		public String type() {
			return "attribute";
		}
	}

	/**
	 * Multiplies the damage that the mob takes from some damage types. The multiplier 0 makes the mob immune.
	 */
	record DamageTaken(TagKey<DamageType> damageTypes, float multiplier) implements GeneEffect {
		public static final MapCodec<DamageTaken> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				TagKey.hashedCodec(Registries.DAMAGE_TYPE).fieldOf("damage_types").forGetter(DamageTaken::damageTypes),
				Codec.floatRange(0.0F, Float.MAX_VALUE).fieldOf("multiplier").forGetter(DamageTaken::multiplier)
		).apply(instance, DamageTaken::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new DamageTaken(damageTypes, (float) (1.0 + (multiplier - 1.0) * factor));
		}

		@Override
		public String type() {
			return "damage_taken";
		}
	}

	/**
	 * Gives each hit of the mob a chance to set the target on fire.
	 */
	record IgniteTarget(float chance, float seconds, Hits hits) implements GeneEffect {
		public static final MapCodec<IgniteTarget> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(IgniteTarget::chance),
				Codec.floatRange(0.0F, Float.MAX_VALUE).fieldOf("seconds").forGetter(IgniteTarget::seconds),
				Hits.CODEC.optionalFieldOf("hits", Hits.MELEE).forGetter(IgniteTarget::hits)
		).apply(instance, IgniteTarget::new));

		public IgniteTarget(float chance, float seconds) {
			this(chance, seconds, Hits.MELEE);
		}

		@Override
		public String type() {
			return "ignite_target";
		}
	}

	/**
	 * Damages the mob while it is in water or in rain.
	 *
	 * @param amount the damage of each time
	 * @param interval the ticks between two times
	 */
	record WaterDamage(float amount, int interval) implements GeneEffect {
		public static final MapCodec<WaterDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, Float.MAX_VALUE).fieldOf("amount").forGetter(WaterDamage::amount),
				Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("interval", 20).forGetter(WaterDamage::interval)
		).apply(instance, WaterDamage::new));

		@Override
		public String type() {
			return "water_damage";
		}
	}

	/**
	 * Makes the mob lose more air for each tick under water. Thus, it drowns faster.
	 */
	record AirLoss(int extra) implements GeneEffect {
		public static final MapCodec<AirLoss> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, Integer.MAX_VALUE).fieldOf("extra").forGetter(AirLoss::extra)
		).apply(instance, AirLoss::new));

		@Override
		public String type() {
			return "air_loss";
		}
	}

	/**
	 * A state of the mob that some effects need.
	 */
	enum When implements StringRepresentable {
		/**
		 * Always true.
		 */
		ALWAYS,
		/**
		 * No other mob of the same species is in 8 blocks.
		 */
		ALONE,
		/**
		 * The mob was not in combat for 10 seconds.
		 */
		AMBUSH,
		/**
		 * The light level at the mob is 6 or less.
		 */
		DARK,
		/**
		 * The light level at the mob is 12 or more.
		 */
		BRIGHT,
		/**
		 * The mob targets a player under half health.
		 */
		HUNTING_WOUNDED,
		/**
		 * The mob is in water.
		 */
		IN_WATER,
		/**
		 * The mob stands on a block in the tag {@code minecraft:sand}.
		 */
		ON_SAND,
		/**
		 * The mob does not stand on a block in the tag {@code minecraft:sand}.
		 */
		OFF_SAND,
		/**
		 * Another mob of the same species is in 8 blocks. This is the opposite of {@code alone}.
		 */
		GROUPED,
		/**
		 * The mob is not in water. This is the opposite of {@code in_water}.
		 */
		ON_LAND,
		/**
		 * The mob is 10 or more blocks under the sea level of the world.
		 */
		DEEP,
		/**
		 * The mob is at the sea level of the world or above it.
		 */
		ABOVE_SEA_LEVEL,
		/**
		 * A thunderstorm is in the world.
		 */
		STORM,
		/**
		 * The mob is out of water and out of rain, in the daylight, under the open sky.
		 */
		SUNLIT,
		/**
		 * The target of the mob is 2 or more blocks lower than the mob.
		 */
		TARGET_BELOW,
		/**
		 * The target of the mob is 2 or more blocks higher than the mob.
		 */
		TARGET_ABOVE,
		/**
		 * The health of the mob is under half of its maximum.
		 */
		WOUNDED,
		/**
		 * It snows on the mob: a storm in a biome where the storm is snow, with open sky above the mob.
		 */
		SNOWING,
		/**
		 * It does not snow on the mob. This is the opposite of {@code snowing}.
		 */
		NOT_SNOWING,
		/**
		 * The mob stands on snow or ice, or in a snow layer or powder snow.
		 */
		ON_SNOW,
		/**
		 * The mob does not stand on snow or ice. This is the opposite of {@code on_snow}.
		 */
		OFF_SNOW,
		/**
		 * The mob stands on ice.
		 */
		ON_ICE,
		/**
		 * The mob is in a biome that is cold enough for snow.
		 */
		COLD_BIOME,
		/**
		 * It is dark outside, between dusk and dawn.
		 */
		NIGHT,
		/**
		 * The target of the mob freezes, as in powder snow.
		 */
		TARGET_FROZEN,
		/**
		 * The mob is in water, or stands on a block in the tag {@code originofspawns:mud}.
		 */
		WET_GROUND,
		/**
		 * The mob is not in water and does not stand on mud. This is the opposite of {@code wet_ground}.
		 */
		DRY_GROUND,
		/**
		 * The mob stands on a block in the tag {@code originofspawns:rot_ground}: mud, moss, or mycelium.
		 */
		ON_ROT_GROUND,
		/**
		 * The target of the mob is in water.
		 */
		TARGET_IN_WATER,
		/**
		 * The feet of the mob are in lava.
		 */
		IN_LAVA,
		/**
		 * The feet of the mob are not in lava. This is the opposite of {@code in_lava}.
		 */
		OUT_OF_LAVA,
		/**
		 * The feet of the mob are in fire, soul fire, or lava.
		 */
		IN_FIRE,
		/**
		 * The mob stands on a block in the tag {@code minecraft:soul_speed_blocks}.
		 */
		ON_SOUL_GROUND,
		/**
		 * The mob does not stand on soul sand or soul soil. This is the opposite of {@code on_soul_ground}.
		 */
		OFF_SOUL_GROUND,
		/**
		 * It is bright outside. This is the opposite of {@code night}.
		 */
		DAY,
		/**
		 * The health of the mob is half of its maximum or more. This is the opposite of {@code wounded}.
		 */
		HEALTHY,
		/**
		 * The mob targets a player with half health or more. This is the opposite of {@code hunting_wounded}.
		 */
		HUNTING_HEALTHY,
		/**
		 * The target of the mob has the Weakness effect.
		 */
		TARGET_WEAKENED,
		/**
		 * The mob is a charged creeper.
		 */
		CHARGED,
		/**
		 * A player did not see the mob: the mob is behind the player, or the player did not look at it in the last
		 * 3 seconds. In {@code damage_dealt_when}, the state asks about the entity that takes the damage. In other
		 * effects, it asks about the target of the mob.
		 */
		UNSEEN,
		/**
		 * A monster spawner is in 16 blocks of the mob.
		 */
		NEAR_SPAWNER,
		/**
		 * No monster spawner is in 16 blocks of the mob. This is the opposite of {@code near_spawner}.
		 */
		FAR_FROM_SPAWNER,
		/**
		 * The mob burns.
		 */
		ON_FIRE,
		/**
		 * The target of the mob is farther than 11 blocks.
		 */
		TARGET_FAR,
		/**
		 * The mob falls: it is in the air, out of water, and it fell more than 2 blocks.
		 */
		FALLING,
		/**
		 * The target of the mob is a player, and the mob sees the player.
		 */
		SEES_PLAYER,
		/**
		 * Rain falls on the mob: the world has rain, the biome has rain and not snow, and the mob has open sky above
		 * it.
		 */
		IN_RAIN,
		/**
		 * The mob has a target, and it finds no path that reaches the target.
		 */
		TARGET_UNREACHABLE,
		/**
		 * The mob is in water, or rain falls on it.
		 */
		WET,
		/**
		 * The mob is an enderman that carries a block.
		 */
		CARRYING_BLOCK,
		/**
		 * The target of the mob is a player.
		 */
		TARGET_PLAYER,
		/**
		 * The target of the mob is a player with at least one piece of gold armor.
		 */
		TARGET_GOLD_ARMOR,
		/**
		 * The mob is in 16 blocks of the place where it spawned.
		 */
		/**
		 * The target of the mob is a player that does not hold a shield up.
		 */
		TARGET_NO_SHIELD,
		/**
		 * The target of the mob is a player farther than 4 blocks: the mob chases it.
		 */
		CHASING_PLAYER,
		/**
		 * The target of the mob is a player that holds warped fungus.
		 */
		TARGET_HOLDS_WARPED_FUNGUS,
		NEAR_HOME,
		/**
		 * The mob is farther than 32 blocks from the place where it spawned.
		 */
		FAR_FROM_HOME,
		/**
		 * The mob is in the air: it does not stand on the ground, and it is not in water or in lava.
		 */
		IN_AIR,
		/**
		 * The mob did not shoot in the last 2 seconds. A shot is a fireball of a blaze or of a ghast, or a bullet of a
		 * shulker.
		 */
		NOT_SHOOTING,
		/**
		 * The mob rides a mount that moves faster than half of the movement speed of the mount.
		 */
		MOUNT_RUNNING,
		/**
		 * The mob is a shulker with its lid open, also a little. A closed vanilla shulker has 20 more armor.
		 */
		SHELL_OPEN,
		/**
		 * The mob is a shulker with its lid closed.
		 */
		SHELL_CLOSED,
		/**
		 * A mob rides the mob, for example a pillager on a ravager.
		 */
		RIDDEN,
		/**
		 * 2 or more other raiders are in 8 blocks of the mob. A raider is a pillager, a vindicator, an evoker, a witch, an
		 * illusioner, or a ravager. The rider of the mob counts.
		 */
		RAIDER_GROUP,
		/**
		 * No other raider is in 8 blocks of the mob.
		 */
		NO_RAIDER,
		/**
		 * A baby of the same species is in 8 blocks of the mob, for example a polar bear cub near a polar bear. An
		 * effect with a radius uses its radius in place of 8 blocks.
		 */
		BABY_NEAR,
		/**
		 * A villager is in 16 blocks of the mob, for example near the village of an iron golem.
		 */
		NEAR_VILLAGER,
		/**
		 * No villager is in 16 blocks of the mob. This is the opposite of {@code near_villager}.
		 */
		NO_VILLAGER_NEAR,
		/**
		 * The entity sprints.
		 */
		SPRINTING,
		/**
		 * The entity is under the surface: no sky is above it, or it is under y 40.
		 */
		UNDERGROUND,
		/**
		 * A tame wolf or another player is in 12 blocks of the player.
		 */
		PACK_NEAR,
		/**
		 * No tame wolf and no other player is in 12 blocks of the player. This is the opposite of {@code pack_near}.
		 */
		NO_PACK,
		/**
		 * The mob is in a hot biome, or in the Nether.
		 */
		HOT_BIOME,
		/**
		 * The mob is in a biome that is not cold enough for snow. This is the opposite of {@code cold_biome}.
		 */
		NOT_COLD_BIOME,
		/**
		 * The mob is a raider in an active raid.
		 */
		IN_RAID,
		/**
		 * The mob is not a raider in an active raid. This is the opposite of {@code in_raid}.
		 */
		NOT_IN_RAID,
		/**
		 * The mob is on a lead, or it follows a player that holds its food.
		 */
		ON_LEAD,
		/**
		 * A player rides the mob.
		 */
		RIDDEN_BY_PLAYER,
		/**
		 * The mob is in a forest or a taiga biome.
		 */
		FOREST,
		/**
		 * The mob stands on a block of the tag {@code originofspawns:horse_roads}: a dirt path, gravel, or a road of stone.
		 */
		ON_ROAD,
		/**
		 * The mob carries a chest, as a donkey, a mule, or a llama can.
		 */
		HAS_CHEST,
		/**
		 * The mob stands on a block of the tag {@code originofspawns:camel_sand}: sand, red sand, or sandstone.
		 */
		ON_CAMEL_SAND,
		/**
		 * The mob does not stand on a block of the tag {@code originofspawns:camel_sand}.
		 */
		OFF_CAMEL_SAND,
		/**
		 * The mob is in a desert or a badlands biome.
		 */
		DESERT,
		/**
		 * The mob stands on the ground, and the four blocks next to the block under it are solid. The mob is not on an
		 * edge or a perch.
		 */
		FLAT_GROUND,
		/**
		 * The mob flees: it panics, or it runs from a mob or a player.
		 */
		FLEEING,
		/**
		 * The mob does not flee. This is the opposite of {@code fleeing}.
		 */
		NOT_FLEEING,
		/**
		 * The color of the rabbit fits the biome, by the vanilla color rules: a white rabbit in a biome of white rabbits, a
		 * gold rabbit in a biome of gold rabbits, and a rabbit of an other color in an other biome. A mob that is not a
		 * rabbit does not fit.
		 */
		FITS_COLOR,
		/**
		 * The color of the rabbit does not fit the biome. This is the opposite of {@code fits_color}.
		 */
		NOT_FITS_COLOR,
		/**
		 * The mob is in tall grass, a fern, a bush, or a flower.
		 */
		IN_PLANT,
		/**
		 * The mob is not in a desert or a badlands biome. This is the opposite of {@code desert}.
		 */
		NOT_DESERT,
		/**
		 * The mob stands in a sweet berry bush.
		 */
		IN_BERRY_BUSH,
		/**
		 * The mob sleeps, as a fox in the day.
		 */
		SLEEPING,
		/**
		 * The mob is a baby.
		 */
		BABY,
		/**
		 * The mob is a baby out of water.
		 */
		BABY_ON_LAND,
		/**
		 * A turtle goes to its home beach to lay its eggs.
		 */
		GOING_HOME,
		/**
		 * An axolotl plays dead.
		 */
		PLAYING_DEAD,
		/**
		 * An axolotl stopped to play dead in the last 10 seconds.
		 */
		WOKE_FROM_PLAY_DEAD,
		/**
		 * The mob is in a lush cave.
		 */
		LUSH_CAVE,
		/**
		 * The mob sits on a lily pad.
		 */
		ON_LILY_PAD,
		/**
		 * The mob is in a lush cave, a jungle, or a forest.
		 */
		MOSSY_BIOME,
		/**
		 * An armadillo is rolled up, or it rolls up or out.
		 */
		ROLLED_UP,
		/**
		 * An armadillo unrolled in the last 3 seconds.
		 */
		JUST_UNROLLED,
		/**
		 * It is day, and the mob does not move.
		 */
		STILL_IN_DAY,
		/**
		 * The mob is in a savanna or a badlands biome.
		 */
		SCRUBLAND,
		/**
		 * The mob is on or in lava.
		 */
		ON_LAVA,
		/**
		 * The mob is not on or in lava.
		 */
		OFF_LAVA,
		/**
		 * A player rides the mob on lava.
		 */
		RIDDEN_ON_LAVA,
		/**
		 * The mob does not move.
		 */
		STILL,
		/**
		 * The mob is angry: it has a target, or it is angry at a mob in its brain.
		 */
		ANGRY,
		/**
		 * The mob is in a cold, a frozen, or a deep ocean.
		 */
		COLD_OCEAN,
		/**
		 * The mob is in a warm or a lukewarm ocean.
		 */
		WARM_OCEAN,
		/**
		 * The mob is in a village: near a bed, a workstation, or a bell of a village.
		 */
		IN_VILLAGE,
		/**
		 * An active raid is at the position of the mob.
		 */
		NEAR_RAID,
		/**
		 * No active raid is at the position of the mob. This is the opposite of {@code near_raid}.
		 */
		NO_RAID_NEAR,
		/**
		 * A block above the mob hides the sky.
		 */
		UNDER_ROOF,
		/**
		 * 3 or more other mobs of the same species are in the radius of the effect.
		 */
		SCHOOL,
		/**
		 * The mob is in kelp or seagrass.
		 */
		IN_SEA_PLANT,
		/**
		 * The mob is not in kelp or seagrass. This is the opposite of {@code in_sea_plant}.
		 */
		NOT_IN_SEA_PLANT,
		/**
		 * The mob is in water, and the water surface is 3 or fewer blocks above it.
		 */
		NEAR_SURFACE,
		/**
		 * It is day, and the mob is in a warm or a hot biome.
		 */
		WARM_DAY,
		/**
		 * The mob is in a river biome.
		 */
		IN_RIVER,
		/**
		 * The mob is in an ocean biome.
		 */
		IN_OCEAN,
		/**
		 * The mob is in water that does not flow.
		 */
		STILL_WATER,
		/**
		 * The mob is in a river, and 3 or more other mobs of the same species are in the radius of the effect.
		 */
		RIVER_SCHOOL,
		/**
		 * A coral block, a coral, or a coral fan is in 8 blocks of the mob.
		 */
		NEAR_CORAL,
		/**
		 * No coral is in 8 blocks of the mob. This is the opposite of {@code near_coral}.
		 */
		AWAY_FROM_CORAL,
		/**
		 * Sand, gravel, or mud is under the mob, in 3 blocks.
		 */
		OVER_SAND,
		/**
		 * 3 or more other fish of any kind of the tag {@code #originofspawns:fish} are in the radius of the effect.
		 */
		MIXED_SCHOOL,
		/**
		 * The mob is in water and touches the floor under the water.
		 */
		ON_SEA_FLOOR,
		/**
		 * A coral block, a coral, or a coral fan is in 2 blocks of the mob.
		 */
		CORAL_NOOK,
		/**
		 * The mob swims against the flow of the water.
		 */
		AGAINST_FLOW,
		/**
		 * The mob is in water with a light level of 7 or less.
		 */
		DARK_WATER,
		/**
		 * The mob is in water with a light level above 7.
		 */
		BRIGHT_WATER,
		/**
		 * The mob is a bat that hangs and rests.
		 */
		RESTING,
		/**
		 * The mob is a parrot that dances: a jukebox plays in 4 blocks of it.
		 */
		DANCING,
		/**
		 * The mob flies: it is a parrot or an allay that is not on the ground.
		 */
		FLYING,
		/**
		 * The mob is in a jungle biome.
		 */
		IN_JUNGLE,
		/**
		 * The mob is not in a jungle biome. This is the opposite of {@code in_jungle}.
		 */
		NOT_IN_JUNGLE,
		/**
		 * The mob holds an item in its main hand.
		 */
		HOLDING_ITEM,
		/**
		 * A jukebox plays in 16 blocks of the mob.
		 */
		MUSIC_NEAR,
		/**
		 * No jukebox plays in 16 blocks of the mob. This is the opposite of {@code music_near}.
		 */
		NO_MUSIC,
		/**
		 * The mob is a wither with its wither armor.
		 */
		WITHER_ARMOR;

		public static final Codec<When> CODEC = StringRepresentable.fromEnum(When::values);

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	/**
	 * The hits of the mob that an effect acts on.
	 */
	enum Hits implements StringRepresentable {
		/**
		 * The hits of the hands of the mob.
		 */
		MELEE,
		/**
		 * The hits of the projectiles of the mob, for example a thrown trident.
		 */
		PROJECTILE,
		/**
		 * All hits of the mob.
		 */
		ANY;

		public static final Codec<Hits> CODEC = StringRepresentable.fromEnum(Hits::values);

		/**
		 * Returns true if this kind of hit includes a hit with a projectile or a hit without one.
		 */
		public boolean includes(boolean projectile) {
			return this == ANY || (this == PROJECTILE) == projectile;
		}

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	/**
	 * Multiplies the damage that the mob deals when the state is true.
	 */
	record DamageDealtWhen(When when, float multiplier, boolean playersOnly, Hits hits) implements GeneEffect {
		public static final MapCodec<DamageDealtWhen> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				When.CODEC.fieldOf("when").forGetter(DamageDealtWhen::when),
				Codec.floatRange(0.0F, Float.MAX_VALUE).fieldOf("multiplier").forGetter(DamageDealtWhen::multiplier),
				Codec.BOOL.optionalFieldOf("players_only", false).forGetter(DamageDealtWhen::playersOnly),
				Hits.CODEC.optionalFieldOf("hits", Hits.ANY).forGetter(DamageDealtWhen::hits)
		).apply(instance, DamageDealtWhen::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new DamageDealtWhen(when, (float) (1.0 + (multiplier - 1.0) * factor), playersOnly, hits);
		}

		@Override
		public String type() {
			return "damage_dealt_when";
		}
	}

	/**
	 * Multiplies the damage that the mob takes when the state is true.
	 */
	record DamageTakenWhen(When when, float multiplier, float radius, Optional<TagKey<DamageType>> damageTypes)
			implements GeneEffect {
		public static final MapCodec<DamageTakenWhen> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				When.CODEC.fieldOf("when").forGetter(DamageTakenWhen::when),
				Codec.floatRange(0.0F, Float.MAX_VALUE).fieldOf("multiplier").forGetter(DamageTakenWhen::multiplier),
				Codec.floatRange(0.5F, 64.0F).optionalFieldOf("radius", 8.0F).forGetter(DamageTakenWhen::radius),
				TagKey.hashedCodec(Registries.DAMAGE_TYPE).optionalFieldOf("damage_types")
						.forGetter(DamageTakenWhen::damageTypes)
		).apply(instance, DamageTakenWhen::new));

		public DamageTakenWhen(When when, float multiplier, float radius) {
			this(when, multiplier, radius, Optional.empty());
		}

		@Override
		public GeneEffect scaled(double factor) {
			return new DamageTakenWhen(when, (float) (1.0 + (multiplier - 1.0) * factor), radius, damageTypes);
		}

		@Override
		public String type() {
			return "damage_taken_when";
		}
	}

	/**
	 * Multiplies the damage that the mob takes from some kinds of attackers.
	 */
	record DamageFrom(HolderSet<EntityType<?>> attackers, float multiplier) implements GeneEffect {
		public static final MapCodec<DamageFrom> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("attackers").forGetter(DamageFrom::attackers),
				Codec.floatRange(0.0F, Float.MAX_VALUE).fieldOf("multiplier").forGetter(DamageFrom::multiplier)
		).apply(instance, DamageFrom::new));

		@Override
		public String type() {
			return "damage_from";
		}
	}

	/**
	 * Adds damage for each mob of the same species near the mob, up to a maximum. With {@code angry_only}, only the
	 * angry mobs count, for example the zombified piglins that are angry at a player.
	 */
	record Rally(float perAlly, float max, float radius, boolean angryOnly) implements GeneEffect {
		public static final MapCodec<Rally> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, Float.MAX_VALUE).fieldOf("per_ally").forGetter(Rally::perAlly),
				Codec.floatRange(0.0F, Float.MAX_VALUE).fieldOf("max").forGetter(Rally::max),
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("radius", 6.0F).forGetter(Rally::radius),
				Codec.BOOL.optionalFieldOf("angry_only", false).forGetter(Rally::angryOnly)
		).apply(instance, Rally::new));

		@Override
		public String type() {
			return "rally";
		}
	}

	/**
	 * A critical hit of a player does no extra damage to the mob.
	 */
	record CriticalImmunity() implements GeneEffect {
		public static final MapCodec<CriticalImmunity> CODEC = MapCodec.unit(new CriticalImmunity());

		@Override
		public String type() {
			return "critical_immunity";
		}
	}

	/**
	 * Gives the target a status effect when the mob hits it. With {@code targets}, only the mobs of the tag get it.
	 * Rust Axe: {@code minecraft:iron_golem}.
	 */
	record EffectOnHit(Holder<MobEffect> effect, float seconds, int amplifier, float chance, When when, Hits hits,
			Optional<HolderSet<EntityType<?>>> targets) implements GeneEffect {
		public static final MapCodec<EffectOnHit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(EffectOnHit::effect),
				Codec.floatRange(0.0F, 3600.0F).fieldOf("seconds").forGetter(EffectOnHit::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(EffectOnHit::amplifier),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(EffectOnHit::chance),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(EffectOnHit::when),
				Hits.CODEC.optionalFieldOf("hits", Hits.MELEE).forGetter(EffectOnHit::hits),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("targets").forGetter(EffectOnHit::targets)
		).apply(instance, EffectOnHit::new));

		public EffectOnHit(Holder<MobEffect> effect, float seconds, int amplifier, float chance) {
			this(effect, seconds, amplifier, chance, When.ALWAYS, Hits.MELEE, Optional.empty());
		}

		/**
		 * Returns true if the target gets the effect.
		 */
		public boolean reaches(net.minecraft.world.entity.Entity target) {
			return targets.map(set -> set.contains(target.getType().builtInRegistryHolder())).orElse(true);
		}

		@Override
		public GeneEffect scaled(double factor) {
			return new EffectOnHit(effect, (float) (seconds * factor), amplifier, chance, when, hits, targets);
		}

		@Override
		public String type() {
			return "effect_on_hit";
		}
	}

	/**
	 * Each hit of the kind in {@code hits} takes XP points from a player. The mob drops the XP that it took when it
	 * dies, and no other XP.
	 */
	record LeechXp(int amount, Hits hits) implements GeneEffect {
		public static final MapCodec<LeechXp> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 10000).fieldOf("amount").forGetter(LeechXp::amount),
				Hits.CODEC.optionalFieldOf("hits", Hits.MELEE).forGetter(LeechXp::hits)
		).apply(instance, LeechXp::new));

		@Override
		public String type() {
			return "leech_xp";
		}
	}

	/**
	 * When the mob is hurt, all mobs of the same species in the radius attack the attacker. With {@code mobs}, the mobs
	 * of the list answer in place of the same species.
	 */
	record CallOnHurt(float radius, boolean smoke, float cooldownSeconds, Optional<HolderSet<EntityType<?>>> mobs)
			implements GeneEffect {
		public static final MapCodec<CallOnHurt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 64.0F).fieldOf("radius").forGetter(CallOnHurt::radius),
				Codec.BOOL.optionalFieldOf("smoke", false).forGetter(CallOnHurt::smoke),
				Codec.floatRange(0.0F, 3600.0F).optionalFieldOf("cooldown_seconds", 0.0F).forGetter(CallOnHurt::cooldownSeconds),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("mobs").forGetter(CallOnHurt::mobs)
		).apply(instance, CallOnHurt::new));

		public CallOnHurt(float radius) {
			this(radius, false, 0.0F, Optional.empty());
		}

		@Override
		public String type() {
			return "call_on_hurt";
		}
	}

	/**
	 * When the mob is hurt, it has a chance to call a new mob of its species, with no genes.
	 */
	record GraveCall(float chance, int maxCalls, float radius) implements GeneEffect {
		public static final MapCodec<GraveCall> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(GraveCall::chance),
				Codec.intRange(1, 64).optionalFieldOf("max_calls", 2).forGetter(GraveCall::maxCalls),
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("radius", 8.0F).forGetter(GraveCall::radius)
		).apply(instance, GraveCall::new));

		@Override
		public String type() {
			return "grave_call";
		}
	}

	/**
	 * When the mob dies, it damages the players in the radius. With {@code fire_seconds}, the players there also burn
	 * for this many seconds. The burst breaks no blocks.
	 */
	record DeathBurst(float damage, float radius, float fireSeconds) implements GeneEffect {
		public static final MapCodec<DeathBurst> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1000.0F).fieldOf("damage").forGetter(DeathBurst::damage),
				Codec.floatRange(0.0F, 32.0F).fieldOf("radius").forGetter(DeathBurst::radius),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("fire_seconds", 0.0F).forGetter(DeathBurst::fireSeconds)
		).apply(instance, DeathBurst::new));

		@Override
		public String type() {
			return "death_burst";
		}
	}

	/**
	 * When the mob dies, it leaves a cloud that gives a status effect.
	 *
	 * @param seconds the length of the status effect
	 * @param cloudSeconds how long the cloud stays
	 */
	record DeathCloud(Holder<MobEffect> effect, float seconds, int amplifier, float radius, float cloudSeconds)
			implements GeneEffect {
		public static final MapCodec<DeathCloud> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(DeathCloud::effect),
				Codec.floatRange(0.0F, 3600.0F).fieldOf("seconds").forGetter(DeathCloud::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(DeathCloud::amplifier),
				Codec.floatRange(0.5F, 16.0F).fieldOf("radius").forGetter(DeathCloud::radius),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cloud_seconds", 5.0F).forGetter(DeathCloud::cloudSeconds)
		).apply(instance, DeathCloud::new));

		@Override
		public String type() {
			return "death_cloud";
		}
	}

	/**
	 * A villager that the mob kills always becomes a zombie villager, on each difficulty.
	 */
	record ConvertVillagers() implements GeneEffect {
		public static final MapCodec<ConvertVillagers> CODEC = MapCodec.unit(new ConvertVillagers());

		@Override
		public String type() {
			return "convert_villagers";
		}
	}

	/**
	 * Stops some sounds of the mob. With {@code all}, the mob makes no sound at all, as a silent mob does, also the
	 * flaps of a phantom. Silent Wing. With {@code warning}, a ghast makes no warning sound before it shoots. The sound
	 * of the shot stays. Ghost Glide.
	 */
	record Silence(boolean idle, boolean hurt, boolean steps, boolean death, boolean all, boolean warning) implements GeneEffect {
		public static final MapCodec<Silence> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.BOOL.optionalFieldOf("idle", false).forGetter(Silence::idle),
				Codec.BOOL.optionalFieldOf("hurt", false).forGetter(Silence::hurt),
				Codec.BOOL.optionalFieldOf("steps", false).forGetter(Silence::steps),
				Codec.BOOL.optionalFieldOf("death", false).forGetter(Silence::death),
				Codec.BOOL.optionalFieldOf("all", false).forGetter(Silence::all),
				Codec.BOOL.optionalFieldOf("warning", false).forGetter(Silence::warning)
		).apply(instance, Silence::new));

		public Silence(boolean idle, boolean hurt, boolean steps, boolean death) {
			this(idle, hurt, steps, death, false, false);
		}

		public Silence(boolean idle, boolean hurt, boolean steps, boolean death, boolean all) {
			this(idle, hurt, steps, death, all, false);
		}

		@Override
		public String type() {
			return "silence";
		}
	}

	/**
	 * Multiplies the volume of the sounds of the mob. A higher volume can be heard from farther away.
	 */
	record Loud(float multiplier) implements GeneEffect {
		public static final MapCodec<Loud> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 16.0F).fieldOf("multiplier").forGetter(Loud::multiplier)
		).apply(instance, Loud::new));

		@Override
		public String type() {
			return "loud";
		}
	}

	/**
	 * Multiplies the time between two melee attacks.
	 */
	record AttackInterval(float multiplier) implements GeneEffect {
		public static final MapCodec<AttackInterval> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 20.0F).fieldOf("multiplier").forGetter(AttackInterval::multiplier)
		).apply(instance, AttackInterval::new));

		@Override
		public String type() {
			return "attack_interval";
		}
	}

	/**
	 * The mob leaps at its target. After a missed leap, it cannot move for a short time.
	 */
	record Leap(float minDistance, float maxDistance, float cooldownSeconds, float missStunSeconds, Medium medium,
			When when) implements GeneEffect {
		public static final MapCodec<Leap> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 32.0F).optionalFieldOf("min_distance", 3.0F).forGetter(Leap::minDistance),
				Codec.floatRange(0.0F, 32.0F).optionalFieldOf("max_distance", 5.0F).forGetter(Leap::maxDistance),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("cooldown_seconds", 5.0F).forGetter(Leap::cooldownSeconds),
				Codec.floatRange(0.0F, 60.0F).optionalFieldOf("miss_stun_seconds", 1.0F).forGetter(Leap::missStunSeconds),
				Medium.CODEC.optionalFieldOf("medium", Medium.GROUND).forGetter(Leap::medium),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(Leap::when)
		).apply(instance, Leap::new));

		public Leap(float minDistance, float maxDistance, float cooldownSeconds, float missStunSeconds) {
			this(minDistance, maxDistance, cooldownSeconds, missStunSeconds, Medium.GROUND);
		}

		public Leap(float minDistance, float maxDistance, float cooldownSeconds, float missStunSeconds, Medium medium) {
			this(minDistance, maxDistance, cooldownSeconds, missStunSeconds, medium, When.ALWAYS);
		}

		/**
		 * Where the leap starts and how it moves.
		 */
		public enum Medium implements StringRepresentable {
			/**
			 * A jump from the ground at the target.
			 */
			GROUND,
			/**
			 * A dash through water at a target in water.
			 */
			WATER,
			/**
			 * A jump out of the water at a target on land, a little above the mob.
			 */
			BREACH;

			public static final Codec<Medium> CODEC = StringRepresentable.fromEnum(Medium::values);

			@Override
			public String getSerializedName() {
				return name().toLowerCase(Locale.ROOT);
			}
		}

		@Override
		public String type() {
			return "leap";
		}
	}

	/**
	 * The mob looks for players that other mobs miss: invisible players near it, and wounded players far away.
	 *
	 * @param invisibleRadius the range in which it finds invisible players. 0 turns it off
	 * @param woundedRangeMultiplier the follow range multiplier for players under half health
	 */
	record Hunt(float invisibleRadius, float woundedRangeMultiplier) implements GeneEffect {
		public static final MapCodec<Hunt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("invisible_radius", 0.0F).forGetter(Hunt::invisibleRadius),
				Codec.floatRange(1.0F, 8.0F).optionalFieldOf("wounded_range_multiplier", 1.0F)
						.forGetter(Hunt::woundedRangeMultiplier)
		).apply(instance, Hunt::new));

		@Override
		public String type() {
			return "hunt";
		}
	}

	/**
	 * Now and then, the mob targets the nearest mob of a different species.
	 */
	record FrenziedTargeting(float chance, float intervalSeconds, float radius) implements GeneEffect {
		public static final MapCodec<FrenziedTargeting> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(FrenziedTargeting::chance),
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("interval_seconds", 10.0F)
						.forGetter(FrenziedTargeting::intervalSeconds),
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("radius", 8.0F).forGetter(FrenziedTargeting::radius)
		).apply(instance, FrenziedTargeting::new));

		@Override
		public String type() {
			return "frenzied_targeting";
		}
	}

	/**
	 * The client draws the mob translucent when the light at it is low. Other mobs still see it.
	 * With {@code blocks}, the mob is translucent only when its feet or its eyes are in one of these blocks.
	 * With {@code night_only}, the mob is translucent only while it is dark outside.
	 */
	record Translucent(int maxLight, float opacity, Optional<TagKey<Block>> blocks, boolean nightOnly, When when,
			When also) implements GeneEffect {
		public static final MapCodec<Translucent> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(0, 15).optionalFieldOf("max_light", 7).forGetter(Translucent::maxLight),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("opacity", 0.1F).forGetter(Translucent::opacity),
				TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("blocks").forGetter(Translucent::blocks),
				Codec.BOOL.optionalFieldOf("night_only", false).forGetter(Translucent::nightOnly),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(Translucent::when),
				When.CODEC.optionalFieldOf("also", When.ALWAYS).forGetter(Translucent::also)
		).apply(instance, Translucent::new));

		@Override
		public String type() {
			return "translucent";
		}
	}

	/**
	 * When the mob spawns in a natural way or from an event, such as an endermite from an ender pearl, at night near a
	 * player, it rises out of the ground.
	 * It rises only through the blocks in the tag {@code originofspawns:burrowable}, and breaks none.
	 */
	record Burrow(float playerRadius, float riseSeconds, TagKey<Block> blocks, boolean nightOnly, float stunSeconds,
			boolean nearPlayer) implements GeneEffect {
		public static final TagKey<Block> DEFAULT_BLOCKS =
				TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("originofspawns", "burrowable"));

		public static final MapCodec<Burrow> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 128.0F).optionalFieldOf("player_radius", 24.0F).forGetter(Burrow::playerRadius),
				Codec.floatRange(0.05F, 60.0F).optionalFieldOf("rise_seconds", 2.0F).forGetter(Burrow::riseSeconds),
				TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("blocks", DEFAULT_BLOCKS).forGetter(Burrow::blocks),
				Codec.BOOL.optionalFieldOf("night_only", true).forGetter(Burrow::nightOnly),
				Codec.floatRange(0.0F, 60.0F).optionalFieldOf("stun_seconds", 0.0F).forGetter(Burrow::stunSeconds),
				Codec.BOOL.optionalFieldOf("near_player", false).forGetter(Burrow::nearPlayer)
		).apply(instance, Burrow::new));

		public Burrow(float playerRadius, float riseSeconds) {
			this(playerRadius, riseSeconds, DEFAULT_BLOCKS, true, 0.0F, false);
		}

		@Override
		public String type() {
			return "burrow";
		}
	}

	/**
	 * The mob does not move while its target player faces it, until the player is in the radius.
	 * The camera mode of the player does not change this.
	 * With {@code ignite}, a creeper lights its fuse when its target player comes in the radius and it sees the player.
	 */
	record Lurk(float radius, boolean ignite) implements GeneEffect {
		public static final MapCodec<Lurk> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("radius", 6.0F).forGetter(Lurk::radius),
				Codec.BOOL.optionalFieldOf("ignite", false).forGetter(Lurk::ignite)
		).apply(instance, Lurk::new));

		public Lurk(float radius) {
			this(radius, false);
		}

		@Override
		public String type() {
			return "lurk";
		}
	}

	/**
	 * Changes an attribute of the mob while the state is true.
	 */
	record AttributeWhen(When when, Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation)
			implements GeneEffect {
		public static final MapCodec<AttributeWhen> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				When.CODEC.fieldOf("when").forGetter(AttributeWhen::when),
				Attribute.CODEC.fieldOf("attribute").forGetter(AttributeWhen::attribute),
				Codec.DOUBLE.fieldOf("amount").forGetter(AttributeWhen::amount),
				AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(AttributeWhen::operation)
		).apply(instance, AttributeWhen::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new AttributeWhen(when, attribute, amount * factor, operation);
		}

		@Override
		public String type() {
			return "attribute_when";
		}
	}

	/**
	 * Multiplies the speed of the mob when the state is true.
	 */
	record SpeedWhen(When when, float multiplier) implements GeneEffect {
		public static final MapCodec<SpeedWhen> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				When.CODEC.fieldOf("when").forGetter(SpeedWhen::when),
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(SpeedWhen::multiplier)
		).apply(instance, SpeedWhen::new));

		@Override
		public String type() {
			return "speed_when";
		}
	}

	/**
	 * The mob heals when it was not in combat for a time. The state in {@code when} uses the radius for its group
	 * checks. With {@code others} above 0, the mob also needs that count of other mobs of its species in the radius.
	 * Huddle Roost of the bat design: 2 others in 6 blocks, so 3 bats in all.
	 */
	record Regenerate(float amount, float intervalSeconds, float idleSeconds, When when, float radius, int others)
			implements GeneEffect {
		public static final MapCodec<Regenerate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1000.0F).fieldOf("amount").forGetter(Regenerate::amount),
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("interval_seconds", 3.0F)
						.forGetter(Regenerate::intervalSeconds),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("idle_seconds", 5.0F).forGetter(Regenerate::idleSeconds),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(Regenerate::when),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 8.0F).forGetter(Regenerate::radius),
				Codec.intRange(0, 64).optionalFieldOf("others", 0).forGetter(Regenerate::others)
		).apply(instance, Regenerate::new));

		public Regenerate(float amount, float intervalSeconds, float idleSeconds, When when) {
			this(amount, intervalSeconds, idleSeconds, when, 8.0F, 0);
		}

		public Regenerate(float amount, float intervalSeconds, float idleSeconds) {
			this(amount, intervalSeconds, idleSeconds, When.ALWAYS);
		}

		@Override
		public String type() {
			return "regenerate";
		}
	}

	/**
	 * When the mob first targets a player, all mobs of its species in the radius target that player. With
	 * {@code mobs}, the mobs of the list or tag answer the call in place of its species. Alarm Horn:
	 * {@code ["minecraft:piglin", "minecraft:piglin_brute"]}. The call comes only while the state in {@code when} is
	 * true. Moon Howl: {@code night}.
	 */
	record CallOnSight(float radius, float cooldownSeconds, Optional<HolderSet<EntityType<?>>> mobs, When when)
			implements GeneEffect {
		public static final MapCodec<CallOnSight> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 128.0F).fieldOf("radius").forGetter(CallOnSight::radius),
				Codec.floatRange(0.0F, 3600.0F).optionalFieldOf("cooldown_seconds", 30.0F)
						.forGetter(CallOnSight::cooldownSeconds),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("mobs").forGetter(CallOnSight::mobs),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(CallOnSight::when)
		).apply(instance, CallOnSight::new));

		public CallOnSight(float radius, float cooldownSeconds, Optional<HolderSet<EntityType<?>>> mobs) {
			this(radius, cooldownSeconds, mobs, When.ALWAYS);
		}

		@Override
		public String type() {
			return "call_on_sight";
		}
	}

	/**
	 * When the mob hits a player, all mobs of its species in the radius target that player.
	 */
	record CallOnHit(float radius, Hits hits) implements GeneEffect {
		public static final MapCodec<CallOnHit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 128.0F).fieldOf("radius").forGetter(CallOnHit::radius),
				Hits.CODEC.optionalFieldOf("hits", Hits.MELEE).forGetter(CallOnHit::hits)
		).apply(instance, CallOnHit::new));

		@Override
		public String type() {
			return "call_on_hit";
		}
	}

	/**
	 * When the mob hits a player, the other mobs of its species in the radius get the status effect. A tame mob gives
	 * it only to the mobs of its owner, when it hits a target of its owner. The mob itself does not get it. Alpha Mark:
	 * Strength for 5 seconds in 12 blocks.
	 */
	record AllyEffectOnHit(Holder<MobEffect> effect, float seconds, int amplifier, float radius, Hits hits)
			implements GeneEffect {
		public static final MapCodec<AllyEffectOnHit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(AllyEffectOnHit::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(AllyEffectOnHit::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(AllyEffectOnHit::amplifier),
				Codec.floatRange(0.0F, 128.0F).optionalFieldOf("radius", 12.0F).forGetter(AllyEffectOnHit::radius),
				Hits.CODEC.optionalFieldOf("hits", Hits.MELEE).forGetter(AllyEffectOnHit::hits)
		).apply(instance, AllyEffectOnHit::new));

		@Override
		public String type() {
			return "ally_effect_on_hit";
		}
	}

	/**
	 * When the mob spawns in a natural way, from a spawner, or from an event such as an ender pearl, more mobs spawn
	 * near it. They have the same genes, or with {@code pool_genes} they get new genes from the pool, as new mobs. With
	 * {@code baby_chance}, each extra mob is a baby with this chance. Big Litter: {@code 0.5}.
	 */
	record Brood(int extra, boolean poolGenes, float babyChance) implements GeneEffect {
		public static final MapCodec<Brood> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 8).fieldOf("extra").forGetter(Brood::extra),
				Codec.BOOL.optionalFieldOf("pool_genes", false).forGetter(Brood::poolGenes),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("baby_chance", 0.0F).forGetter(Brood::babyChance)
		).apply(instance, Brood::new));

		@Override
		public String type() {
			return "brood";
		}
	}

	/**
	 * The mob has a chance to spawn as a baby, with less health. A baby can ride a chicken at the vanilla chance.
	 * Babies of the zombie spawn only through this effect.
	 */
	record Runt(float chance, float babyHealthMultiplier) implements GeneEffect {
		public static final MapCodec<Runt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(Runt::chance),
				Codec.floatRange(0.05F, 10.0F).optionalFieldOf("baby_health_multiplier", 0.5F)
						.forGetter(Runt::babyHealthMultiplier)
		).apply(instance, Runt::new));

		@Override
		public String type() {
			return "runt";
		}
	}

	/**
	 * The mob breaks doors on each difficulty, and breaks the blocks in the tag {@code originofspawns:siege_breakable}
	 * slowly. With {@code also_breaks}, it also breaks the blocks of that tag, for example fences. A door takes
	 * {@code door_seconds}, 12 seconds as in vanilla. It obeys the gamerule that stops mobs from breaking blocks.
	 */
	record Siege(float breakSeconds, Optional<TagKey<Block>> alsoBreaks, float doorSeconds) implements GeneEffect {
		public static final MapCodec<Siege> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("break_seconds", 10.0F).forGetter(Siege::breakSeconds),
				TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("also_breaks").forGetter(Siege::alsoBreaks),
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("door_seconds", 12.0F).forGetter(Siege::doorSeconds)
		).apply(instance, Siege::new));

		public Siege(float breakSeconds) {
			this(breakSeconds, Optional.empty(), 12.0F);
		}

		public Siege(float breakSeconds, Optional<TagKey<Block>> alsoBreaks) {
			this(breakSeconds, alsoBreaks, 12.0F);
		}

		@Override
		public String type() {
			return "siege";
		}
	}

	/**
	 * Gives a status effect to the players near the mob, renewed after each interval.
	 * With {@code in_water_only}, only the players in water get it.
	 */
	record Aura(Holder<MobEffect> effect, int amplifier, float radius, float intervalSeconds, boolean particles,
			boolean inWaterOnly, Optional<Float> seconds, boolean allies, When when) implements GeneEffect {
		public static final MapCodec<Aura> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(Aura::effect),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(Aura::amplifier),
				Codec.floatRange(0.5F, 32.0F).fieldOf("radius").forGetter(Aura::radius),
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("interval_seconds", 2.0F).forGetter(Aura::intervalSeconds),
				Codec.BOOL.optionalFieldOf("particles", false).forGetter(Aura::particles),
				Codec.BOOL.optionalFieldOf("in_water_only", false).forGetter(Aura::inWaterOnly),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("seconds").forGetter(Aura::seconds),
				Codec.BOOL.optionalFieldOf("allies", false).forGetter(Aura::allies),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(Aura::when)
		).apply(instance, Aura::new));

		@Override
		public String type() {
			return "aura";
		}
	}

	/**
	 * The mob glows while the state is true, so that players see it through walls. With {@code player_radius} above
	 * 0, it glows only while a player is in that radius. Warning Yellow of the pufferfish design: in water, so that
	 * players see it 10 blocks farther than the 16 blocks of the water fog, a radius of 26.
	 */
	record Glowing(When when, float playerRadius) implements GeneEffect {
		public static final MapCodec<Glowing> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(Glowing::when),
				Codec.floatRange(0.0F, 128.0F).optionalFieldOf("player_radius", 0.0F).forGetter(Glowing::playerRadius)
		).apply(instance, Glowing::new));

		public Glowing(When when) {
			this(when, 0.0F);
		}

		@Override
		public String type() {
			return "glowing";
		}
	}

	/**
	 * A player that the mob kills rises as a mob of its species, with its genes, and wears the head of the player.
	 */
	record RaiseVictim() implements GeneEffect {
		public static final MapCodec<RaiseVictim> CODEC = MapCodec.unit(new RaiseVictim());

		@Override
		public String type() {
			return "raise_victim";
		}
	}

	/**
	 * Multiplies the fire damage that the mob takes while the sun burns it. Other fire does normal damage.
	 */
	record Sunburn(float multiplier) implements GeneEffect {
		public static final MapCodec<Sunburn> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("multiplier").forGetter(Sunburn::multiplier)
		).apply(instance, Sunburn::new));

		@Override
		public String type() {
			return "sunburn";
		}
	}

	/**
	 * Iron golems in the radius attack the mob first, before other targets.
	 */
	record AttractGolems(float radius) implements GeneEffect {
		public static final MapCodec<AttractGolems> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(AttractGolems::radius)
		).apply(instance, AttractGolems::new));

		@Override
		public String type() {
			return "attract_golems";
		}
	}

	/**
	 * Each projectile has a chance to miss the mob while the state is true. A miss does no damage.
	 */
	record DodgeProjectiles(float chance, When when) implements GeneEffect {
		public static final MapCodec<DodgeProjectiles> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(DodgeProjectiles::chance),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(DodgeProjectiles::when)
		).apply(instance, DodgeProjectiles::new));

		@Override
		public String type() {
			return "dodge_projectiles";
		}
	}

	/**
	 * One time in its life, a hit that kills the mob leaves it with this much health. With a cooldown, it acts again
	 * after the cooldown. With regeneration seconds, the mob also gets Regeneration. It does not act against the void
	 * or a kill command. Nine Lives: 1 health, one time each day, 5 seconds of Regeneration.
	 */
	record Undying(float health, float cooldownSeconds, float regenerationSeconds) implements GeneEffect {
		public static final MapCodec<Undying> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 1000.0F).optionalFieldOf("health", 4.0F).forGetter(Undying::health),
				Codec.floatRange(0.0F, 36000.0F).optionalFieldOf("cooldown_seconds", 0.0F).forGetter(Undying::cooldownSeconds),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("regeneration_seconds", 0.0F).forGetter(Undying::regenerationSeconds)
		).apply(instance, Undying::new));

		public Undying(float health) {
			this(health, 0.0F, 0.0F);
		}

		@Override
		public String type() {
			return "undying";
		}
	}

	/**
	 * These status effects do not affect the mob.
	 */
	record EffectImmunity(HolderSet<MobEffect> effects) implements GeneEffect {
		public static final MapCodec<EffectImmunity> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.MOB_EFFECT).fieldOf("effects").forGetter(EffectImmunity::effects)
		).apply(instance, EffectImmunity::new));

		@Override
		public String type() {
			return "effect_immunity";
		}
	}

	/**
	 * A part of the damage that the mob takes goes to the mobs of its species in the radius, split between them.
	 */
	record ShareDamage(float fraction, float radius) implements GeneEffect {
		public static final MapCodec<ShareDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("fraction").forGetter(ShareDamage::fraction),
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 8.0F).forGetter(ShareDamage::radius)
		).apply(instance, ShareDamage::new));

		@Override
		public String type() {
			return "share_damage";
		}
	}

	/**
	 * When the mob heals, the mobs of its species in the radius heal by the same amount.
	 */
	record ShareHealing(float radius) implements GeneEffect {
		public static final MapCodec<ShareHealing> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 6.0F).forGetter(ShareHealing::radius)
		).apply(instance, ShareHealing::new));

		@Override
		public String type() {
			return "share_healing";
		}
	}

	/**
	 * Multiplies each heal of the mob.
	 */
	record HealMultiplier(float multiplier) implements GeneEffect {
		public static final MapCodec<HealMultiplier> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(HealMultiplier::multiplier)
		).apply(instance, HealMultiplier::new));

		@Override
		public String type() {
			return "heal_multiplier";
		}
	}

	/**
	 * Each hit on a player of the kind in {@code hits} has the chance to take food points, and to heal the mob.
	 */
	record DrainFood(int amount, float heal, float chance, Hits hits) implements GeneEffect {
		public static final MapCodec<DrainFood> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 20).fieldOf("amount").forGetter(DrainFood::amount),
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("heal", 0.0F).forGetter(DrainFood::heal),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(DrainFood::chance),
				Hits.CODEC.optionalFieldOf("hits", Hits.MELEE).forGetter(DrainFood::hits)
		).apply(instance, DrainFood::new));

		@Override
		public String type() {
			return "drain_food";
		}
	}

	/**
	 * When the mob dies while the state is true, the players in the radius get a status effect.
	 * With {@code allies}, the mobs of its species in the radius get it, and the players do not.
	 * With {@code riders}, only the mobs that ride the mob get it, and the radius does not count.
	 */
	record DeathEffect(Holder<MobEffect> effect, float seconds, int amplifier, float radius, When when, boolean allies,
			boolean riders) implements GeneEffect {
		public static final MapCodec<DeathEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(DeathEffect::effect),
				Codec.floatRange(0.0F, 3600.0F).fieldOf("seconds").forGetter(DeathEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(DeathEffect::amplifier),
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 0.5F).forGetter(DeathEffect::radius),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(DeathEffect::when),
				Codec.BOOL.optionalFieldOf("allies", false).forGetter(DeathEffect::allies),
				Codec.BOOL.optionalFieldOf("riders", false).forGetter(DeathEffect::riders)
		).apply(instance, DeathEffect::new));

		@Override
		public String type() {
			return "death_effect";
		}
	}

	/**
	 * When a player looks at the mob from farther than the range, the mob moves to the side, after each cooldown.
	 * With {@code on_hurt}, the mob also moves to the side after a melee hit hurts it. The two share the cooldown.
	 * With {@code jump}, the mob on the ground jumps to the side, and a horse counts it as a jump.
	 */
	record Sidestep(float range, float distance, float cooldownSeconds, boolean aimed, boolean onHurt, boolean jump)
			implements GeneEffect {
		public static final MapCodec<Sidestep> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 12.0F).forGetter(Sidestep::range),
				Codec.floatRange(1.0F, 16.0F).optionalFieldOf("distance", 4.0F).forGetter(Sidestep::distance),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(Sidestep::cooldownSeconds),
				Codec.BOOL.optionalFieldOf("aimed", false).forGetter(Sidestep::aimed),
				Codec.BOOL.optionalFieldOf("on_hurt", false).forGetter(Sidestep::onHurt),
				Codec.BOOL.optionalFieldOf("jump", false).forGetter(Sidestep::jump)
		).apply(instance, Sidestep::new));

		public Sidestep(float range, float distance, float cooldownSeconds) {
			this(range, distance, cooldownSeconds, false, false, false);
		}

		public Sidestep(float range, float distance, float cooldownSeconds, boolean aimed) {
			this(range, distance, cooldownSeconds, aimed, false, false);
		}

		@Override
		public String type() {
			return "sidestep";
		}
	}

	/**
	 * The mob climbs walls, like a spider.
	 */
	record Climb() implements GeneEffect {
		public static final MapCodec<Climb> CODEC = MapCodec.unit(new Climb());

		@Override
		public String type() {
			return "climb";
		}
	}

	/**
	 * The mob throws at its target in the range, which gives a status effect, after each cooldown.
	 * The throw needs a clear line of sight. A target nearer than the shortest range gets no throw.
	 */
	record ThrowEffect(Holder<MobEffect> effect, float seconds, int amplifier, float range, float cooldownSeconds,
			float minRange) implements GeneEffect {
		public static final MapCodec<ThrowEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(ThrowEffect::effect),
				Codec.floatRange(0.0F, 3600.0F).fieldOf("seconds").forGetter(ThrowEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(ThrowEffect::amplifier),
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("range", 8.0F).forGetter(ThrowEffect::range),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 8.0F).forGetter(ThrowEffect::cooldownSeconds),
				Codec.floatRange(0.0F, 32.0F).optionalFieldOf("min_range", 0.0F).forGetter(ThrowEffect::minRange)
		).apply(instance, ThrowEffect::new));

		public ThrowEffect(Holder<MobEffect> effect, float seconds, int amplifier, float range, float cooldownSeconds) {
			this(effect, seconds, amplifier, range, cooldownSeconds, 0.0F);
		}

		@Override
		public String type() {
			return "throw_effect";
		}
	}

	/**
	 * The mob picks up items. A picked up item drops when the mob dies, as in vanilla.
	 */
	record PickUpItems() implements GeneEffect {
		public static final MapCodec<PickUpItems> CODEC = MapCodec.unit(new PickUpItems());

		@Override
		public String type() {
			return "pick_up_items";
		}
	}

	/**
	 * The mob does not convert to a different species in water, for example a husk to a zombie.
	 */
	record NoConversion() implements GeneEffect {
		public static final MapCodec<NoConversion> CODEC = MapCodec.unit(new NoConversion());

		@Override
		public String type() {
			return "no_conversion";
		}
	}

	/**
	 * Pulls the players in water in the radius slowly toward the mob, like a song.
	 *
	 * @param strength the speed that the pull adds each tick, in blocks for each tick
	 */
	record WaterPull(float radius, float strength) implements GeneEffect {
		public static final MapCodec<WaterPull> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 64.0F).fieldOf("radius").forGetter(WaterPull::radius),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("strength", 0.01F).forGetter(WaterPull::strength)
		).apply(instance, WaterPull::new));

		@Override
		public String type() {
			return "water_pull";
		}
	}

	/**
	 * Each hit on a player in water pulls the player down, up to the number of blocks. A block stops the pull.
	 */
	record PullDownOnHit(float blocks) implements GeneEffect {
		public static final MapCodec<PullDownOnHit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 16.0F).fieldOf("blocks").forGetter(PullDownOnHit::blocks)
		).apply(instance, PullDownOnHit::new));

		@Override
		public String type() {
			return "pull_down_on_hit";
		}
	}

	/**
	 * When the mob hits a player in water, it holds on, and both sink for some seconds.
	 * The player breaks free with a hit on the mob, or when the player leaves the water.
	 */
	record DragUnder(float seconds, float sinkSpeed) implements GeneEffect {
		public static final MapCodec<DragUnder> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 60.0F).fieldOf("seconds").forGetter(DragUnder::seconds),
				Codec.floatRange(0.0F, 2.0F).optionalFieldOf("sink_speed", 0.12F).forGetter(DragUnder::sinkSpeed)
		).apply(instance, DragUnder::new));

		@Override
		public String type() {
			return "drag_under";
		}
	}

	/**
	 * Multiplies the vertical speed of the mob in water: {@code down} when it sinks, {@code up} when it swims up.
	 */
	record SwimVertical(float down, float up) implements GeneEffect {
		public static final MapCodec<SwimVertical> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("down", 1.0F).forGetter(SwimVertical::down),
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("up", 1.0F).forGetter(SwimVertical::up)
		).apply(instance, SwimVertical::new));

		@Override
		public String type() {
			return "swim_vertical";
		}
	}

	/**
	 * Gives the mob a chance to spawn with a trident in its hand. This adds to the vanilla chance.
	 */
	record TridentChance(float chance) implements GeneEffect {
		public static final MapCodec<TridentChance> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(TridentChance::chance)
		).apply(instance, TridentChance::new));

		@Override
		public String type() {
			return "trident_chance";
		}
	}

	/**
	 * Multiplies how often the mob throws or shoots. The multiplier 2 throws two times as often.
	 */
	record ThrowRate(float multiplier, When when) implements GeneEffect {
		public static final MapCodec<ThrowRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 20.0F).fieldOf("multiplier").forGetter(ThrowRate::multiplier),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(ThrowRate::when)
		).apply(instance, ThrowRate::new));

		public ThrowRate(float multiplier) {
			this(multiplier, When.ALWAYS);
		}

		@Override
		public String type() {
			return "throw_rate";
		}
	}

	/**
	 * Multiplies the throw range of the mob at a target: a wet target is in water or in a boat, a dry target is not,
	 * and any target is both.
	 */
	record ThrowRange(float multiplier, Target target, When when) implements GeneEffect {
		public static final MapCodec<ThrowRange> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 10.0F).fieldOf("multiplier").forGetter(ThrowRange::multiplier),
				Target.CODEC.fieldOf("target").forGetter(ThrowRange::target),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(ThrowRange::when)
		).apply(instance, ThrowRange::new));

		public ThrowRange(float multiplier, Target target) {
			this(multiplier, target, When.ALWAYS);
		}

		@Override
		public String type() {
			return "throw_range";
		}

		/**
		 * The targets of a throw range.
		 */
		public enum Target implements StringRepresentable {
			WET,
			DRY,
			ANY;

			public static final Codec<Target> CODEC = StringRepresentable.fromEnum(Target::values);

			@Override
			public String getSerializedName() {
				return name().toLowerCase(Locale.ROOT);
			}
		}
	}

	/**
	 * The mob picks up the tridents that players throw near it, when its hand is empty, and keeps them.
	 */
	record ScavengeTridents(float radius) implements GeneEffect {
		public static final MapCodec<ScavengeTridents> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 8.0F).optionalFieldOf("radius", 2.0F).forGetter(ScavengeTridents::radius)
		).apply(instance, ScavengeTridents::new));

		@Override
		public String type() {
			return "scavenge_tridents";
		}
	}

	/**
	 * The item in the hand of the mob does not drop when the mob dies.
	 */
	record NoWeaponDrop() implements GeneEffect {
		public static final MapCodec<NoWeaponDrop> CODEC = MapCodec.unit(new NoWeaponDrop());

		@Override
		public String type() {
			return "no_weapon_drop";
		}
	}

	/**
	 * A projectile hit of the mob calls lightning on the target, if the target is under the open sky.
	 * With {@code storm_only}, this works only in a thunderstorm.
	 */
	record LightningOnHit(boolean stormOnly) implements GeneEffect {
		public static final MapCodec<LightningOnHit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.BOOL.optionalFieldOf("storm_only", true).forGetter(LightningOnHit::stormOnly)
		).apply(instance, LightningOnHit::new));

		@Override
		public String type() {
			return "lightning_on_hit";
		}
	}

	/**
	 * Multiplies the damage that the mob takes from an attacker behind it.
	 */
	record DamageFromBehind(float multiplier) implements GeneEffect {
		public static final MapCodec<DamageFromBehind> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(DamageFromBehind::multiplier)
		).apply(instance, DamageFromBehind::new));

		@Override
		public String type() {
			return "damage_from_behind";
		}
	}

	/**
	 * An attacker that hits the mob in melee takes damage, while the state is true. Bristle Bands of the armadillo: 2
	 * while it is rolled up.
	 */
	record Thorns(float damage, When when, Optional<HolderSet<EntityType<?>>> attackers) implements GeneEffect {
		public Thorns(float damage, When when) {
			this(damage, when, Optional.empty());
		}

		public static final MapCodec<Thorns> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("damage").forGetter(Thorns::damage),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(Thorns::when),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("attackers").forGetter(Thorns::attackers)
		).apply(instance, Thorns::new));

		@Override
		public String type() {
			return "thorns";
		}
	}

	/**
	 * One time in its life, the mob heals when its health drops under the part of its maximum. With {@code amount}, it
	 * heals that much health. With no {@code amount}, it heals to full health. Second Helping: 8.
	 */
	record HealOnce(float threshold, Optional<Float> amount) implements GeneEffect {
		public static final MapCodec<HealOnce> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("threshold", 0.5F).forGetter(HealOnce::threshold),
				Codec.floatRange(0.5F, 1024.0F).optionalFieldOf("amount").forGetter(HealOnce::amount)
		).apply(instance, HealOnce::new));

		public HealOnce(float threshold) {
			this(threshold, Optional.empty());
		}

		@Override
		public String type() {
			return "heal_once";
		}
	}

	/**
	 * When an attacker hurts the mob, the attacker gets a status effect. The effect waits for its cooldown.
	 * With {@code ink}, the mob sprays a cloud of ink. With an {@code ally_radius} above 0, the mobs of its species
	 * in the radius get the effect, and the attacker does not. It acts only while the state is true. With
	 * {@code attackers}, only the attackers of these types count.
	 */
	record EffectOnHurt(Holder<MobEffect> effect, float seconds, int amplifier, float cooldownSeconds, boolean ink,
			float allyRadius, float playerRadius, Hits hits, When when, Optional<HolderSet<EntityType<?>>> attackers)
			implements GeneEffect {
		public static final MapCodec<EffectOnHurt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(EffectOnHurt::effect),
				Codec.floatRange(0.0F, 3600.0F).fieldOf("seconds").forGetter(EffectOnHurt::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(EffectOnHurt::amplifier),
				Codec.floatRange(0.0F, 3600.0F).optionalFieldOf("cooldown_seconds", 0.0F).forGetter(EffectOnHurt::cooldownSeconds),
				Codec.BOOL.optionalFieldOf("ink", false).forGetter(EffectOnHurt::ink),
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("ally_radius", 0.0F).forGetter(EffectOnHurt::allyRadius),
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("player_radius", 0.0F).forGetter(EffectOnHurt::playerRadius),
				Hits.CODEC.optionalFieldOf("hits", Hits.ANY).forGetter(EffectOnHurt::hits),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(EffectOnHurt::when),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("attackers").forGetter(EffectOnHurt::attackers)
		).apply(instance, EffectOnHurt::new));

		@Override
		public String type() {
			return "effect_on_hurt";
		}
	}

	/**
	 * Hurts the mob after each interval while the state is true. The damage is the damage of drying out, so fire
	 * resistance does not stop it.
	 */
	record HarmWhen(When when, float amount, float intervalSeconds) implements GeneEffect {
		public static final MapCodec<HarmWhen> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				When.CODEC.fieldOf("when").forGetter(HarmWhen::when),
				Codec.floatRange(0.0F, 1000.0F).fieldOf("amount").forGetter(HarmWhen::amount),
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 4.0F).forGetter(HarmWhen::intervalSeconds)
		).apply(instance, HarmWhen::new));

		@Override
		public String type() {
			return "harm_when";
		}
	}

	/**
	 * The hits of the mob on a boat or on a rider of a boat break the boat after the number of hits.
	 */
	record BreakBoats(int hits) implements GeneEffect {
		public static final MapCodec<BreakBoats> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 100).optionalFieldOf("hits", 3).forGetter(BreakBoats::hits)
		).apply(instance, BreakBoats::new));

		@Override
		public String type() {
			return "break_boats";
		}
	}

	/**
	 * The mob sees invisible entities in the radius as if they were visible.
	 */
	record SeeInvisible(float radius) implements GeneEffect {
		public static final MapCodec<SeeInvisible> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 64.0F).fieldOf("radius").forGetter(SeeInvisible::radius)
		).apply(instance, SeeInvisible::new));

		@Override
		public String type() {
			return "see_invisible";
		}
	}

	/**
	 * The mob does not see a sneaking entity farther than the radius.
	 */
	record SneakBlind(float radius) implements GeneEffect {
		public static final MapCodec<SneakBlind> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 64.0F).fieldOf("radius").forGetter(SneakBlind::radius)
		).apply(instance, SneakBlind::new));

		@Override
		public String type() {
			return "sneak_blind";
		}
	}

	/**
	 * A light hangs in front of the mob. When a player comes into the radius, the light goes out, and the next hit
	 * of the mob does more damage. The light shows again after some seconds with no player in the radius.
	 */
	record Lure(float radius, float resetSeconds, float multiplier) implements GeneEffect {
		public static final MapCodec<Lure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 64.0F).optionalFieldOf("radius", 6.0F).forGetter(Lure::radius),
				Codec.floatRange(0.0F, 3600.0F).optionalFieldOf("reset_seconds", 20.0F).forGetter(Lure::resetSeconds),
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("multiplier", 2.0F).forGetter(Lure::multiplier)
		).apply(instance, Lure::new));

		@Override
		public String type() {
			return "lure";
		}
	}

	/**
	 * While the mob shoots with a bow, it walks back when its target is nearer than the number of blocks.
	 */
	record KeepDistance(float blocks) implements GeneEffect {
		public static final MapCodec<KeepDistance> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).fieldOf("blocks").forGetter(KeepDistance::blocks)
		).apply(instance, KeepDistance::new));

		@Override
		public String type() {
			return "keep_distance";
		}
	}

	/**
	 * Multiplies the spread of the arrows of the mob. The multiplier 0 makes each arrow fly straight.
	 */
	record ArrowSpread(float multiplier) implements GeneEffect {
		public static final MapCodec<ArrowSpread> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(ArrowSpread::multiplier)
		).apply(instance, ArrowSpread::new));

		@Override
		public String type() {
			return "arrow_spread";
		}
	}

	/**
	 * The projectiles of the mob go through shields, and do their full damage. A shield takes no damage from them.
	 * With {@code blasts}, the blast of the mob also goes through shields in the same way. With {@code melee}, the melee
	 * hits of the mob also go through shields, for example the sting of a bee. Needle Point: {@code melee}.
	 */
	record PierceShields(boolean blasts, boolean melee) implements GeneEffect {
		public static final MapCodec<PierceShields> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.BOOL.optionalFieldOf("blasts", false).forGetter(PierceShields::blasts),
				Codec.BOOL.optionalFieldOf("melee", false).forGetter(PierceShields::melee)
		).apply(instance, PierceShields::new));

		public PierceShields() {
			this(false, false);
		}

		public PierceShields(boolean blasts) {
			this(blasts, false);
		}

		@Override
		public String type() {
			return "pierce_shields";
		}
	}

	/**
	 * Multiplies the damage that the mob takes from an attacker in front of it.
	 */
	record DamageFromFront(float multiplier, Hits hits) implements GeneEffect {
		public static final MapCodec<DamageFromFront> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(DamageFromFront::multiplier),
				Hits.CODEC.optionalFieldOf("hits", Hits.ANY).forGetter(DamageFromFront::hits)
		).apply(instance, DamageFromFront::new));

		@Override
		public String type() {
			return "damage_from_front";
		}
	}

	/**
	 * Multiplies the damage that the mob takes from a weapon with the enchantment, for example Smite.
	 */
	record DamageFromEnchantment(ResourceKey<Enchantment> enchantment, float multiplier) implements GeneEffect {
		public static final MapCodec<DamageFromEnchantment> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				ResourceKey.codec(Registries.ENCHANTMENT).fieldOf("enchantment").forGetter(DamageFromEnchantment::enchantment),
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(DamageFromEnchantment::multiplier)
		).apply(instance, DamageFromEnchantment::new));

		@Override
		public String type() {
			return "damage_from_enchantment";
		}
	}

	/**
	 * Mobs of these types do not target the mob.
	 */
	record IgnoredBy(HolderSet<EntityType<?>> mobs, When when) implements GeneEffect {
		public IgnoredBy(HolderSet<EntityType<?>> mobs) {
			this(mobs, When.ALWAYS);
		}

		public static final MapCodec<IgnoredBy> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(IgnoredBy::mobs),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(IgnoredBy::when)
		).apply(instance, IgnoredBy::new));

		@Override
		public String type() {
			return "ignored_by";
		}
	}

	/**
	 * One time in its life, the mob falls apart when it dies, and stands up again after some seconds with a part of
	 * its health. While it is down, it takes no damage, except from a weapon with Smite, which stops the return.
	 */
	record Reassemble(float seconds, float health) implements GeneEffect {
		public static final MapCodec<Reassemble> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 60.0F).optionalFieldOf("seconds", 3.0F).forGetter(Reassemble::seconds),
				Codec.floatRange(0.01F, 1.0F).optionalFieldOf("health", 0.5F).forGetter(Reassemble::health)
		).apply(instance, Reassemble::new));

		@Override
		public String type() {
			return "reassemble";
		}
	}

	/**
	 * When the mob shoots, and enough mobs of its species in the radius target the same entity with a clear line of
	 * sight, they all shoot at the same time.
	 */
	record Barrage(int group, float radius) implements GeneEffect {
		public static final MapCodec<Barrage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(2, 32).optionalFieldOf("group", 3).forGetter(Barrage::group),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(Barrage::radius)
		).apply(instance, Barrage::new));

		@Override
		public String type() {
			return "barrage";
		}
	}

	/**
	 * When the mob spawns in a natural way, it has a chance to spawn on the back of a mob of the mount type.
	 */
	record Jockey(float chance, EntityType<?> mount) implements GeneEffect {
		public static final MapCodec<Jockey> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(Jockey::chance),
				EntityType.CODEC.fieldOf("mount").forGetter(Jockey::mount)
		).apply(instance, Jockey::new));

		@Override
		public String type() {
			return "jockey";
		}
	}

	/**
	 * Multiplies the time that the mob draws its bow before it shoots. The multiplier 1.25 draws 25% slower.
	 */
	record DrawTime(float multiplier) implements GeneEffect {
		public static final MapCodec<DrawTime> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).fieldOf("multiplier").forGetter(DrawTime::multiplier)
		).apply(instance, DrawTime::new));

		@Override
		public String type() {
			return "draw_time";
		}
	}

	/**
	 * Each hit freezes the target as powder snow does, for the seconds, after the freeze is full. Leather armor stops
	 * it.
	 */
	record FreezeOnHit(float seconds, float chance, Hits hits) implements GeneEffect {
		public static final MapCodec<FreezeOnHit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 600.0F).fieldOf("seconds").forGetter(FreezeOnHit::seconds),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(FreezeOnHit::chance),
				Hits.CODEC.optionalFieldOf("hits", Hits.MELEE).forGetter(FreezeOnHit::hits)
		).apply(instance, FreezeOnHit::new));

		@Override
		public String type() {
			return "freeze_on_hit";
		}
	}

	/**
	 * An entity that hits the mob in melee freezes for the seconds.
	 */
	record FreezeAttacker(float seconds) implements GeneEffect {
		public static final MapCodec<FreezeAttacker> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 600.0F).fieldOf("seconds").forGetter(FreezeAttacker::seconds)
		).apply(instance, FreezeAttacker::new));

		@Override
		public String type() {
			return "freeze_attacker";
		}
	}

	/**
	 * Players in the radius start to freeze while the state is true. The freeze grows each second by the rate, in
	 * ticks of freeze. The game takes 2 ticks of freeze away each tick, so a rate above 40 makes the freeze grow.
	 */
	record FreezeAura(float radius, int rate, When when) implements GeneEffect {
		public static final MapCodec<FreezeAura> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 32.0F).fieldOf("radius").forGetter(FreezeAura::radius),
				Codec.intRange(1, 1000).optionalFieldOf("rate", 60).forGetter(FreezeAura::rate),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(FreezeAura::when)
		).apply(instance, FreezeAura::new));

		@Override
		public String type() {
			return "freeze_aura";
		}
	}

	/**
	 * When the mob shoots its bow, it also shoots more arrows in a fan, one time in each cooldown, while the state is
	 * true. The arrows include the normal shot.
	 */
	record FanShot(int arrows, float angle, float cooldownSeconds, When when) implements GeneEffect {
		public static final MapCodec<FanShot> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(2, 9).optionalFieldOf("arrows", 3).forGetter(FanShot::arrows),
				Codec.floatRange(1.0F, 90.0F).optionalFieldOf("angle", 15.0F).forGetter(FanShot::angle),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(FanShot::cooldownSeconds),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(FanShot::when)
		).apply(instance, FanShot::new));

		@Override
		public String type() {
			return "fan_shot";
		}
	}

	/**
	 * The projectiles of the mob push the target back more. A multiplier of 2 pushes two times as far.
	 */
	record ArrowKnockback(float multiplier) implements GeneEffect {
		public static final MapCodec<ArrowKnockback> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 10.0F).fieldOf("multiplier").forGetter(ArrowKnockback::multiplier)
		).apply(instance, ArrowKnockback::new));

		@Override
		public String type() {
			return "arrow_knockback";
		}
	}

	/**
	 * The mob walks on powder snow and does not sink, as with leather boots.
	 */
	record WalkOnPowderSnow() implements GeneEffect {
		public static final MapCodec<WalkOnPowderSnow> CODEC = MapCodec.unit(new WalkOnPowderSnow());

		@Override
		public String type() {
			return "walk_on_powder_snow";
		}
	}

	/**
	 * The arrows of the mob carry a status effect, as a tipped arrow does. A stronger effect of the same kind replaces
	 * a weaker one on the target.
	 */
	record ArrowEffect(Holder<MobEffect> effect, float seconds, int amplifier) implements GeneEffect {
		public static final MapCodec<ArrowEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(ArrowEffect::effect),
				Codec.floatRange(0.0F, 3600.0F).fieldOf("seconds").forGetter(ArrowEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(ArrowEffect::amplifier)
		).apply(instance, ArrowEffect::new));

		@Override
		public String type() {
			return "arrow_effect";
		}
	}

	/**
	 * When the mob dies, the block goes where it died. It goes only in air, and not where a player stands.
	 */
	record DeathBlock(Block block) implements GeneEffect {
		public static final MapCodec<DeathBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").forGetter(DeathBlock::block)
		).apply(instance, DeathBlock::new));

		@Override
		public String type() {
			return "death_block";
		}
	}

	/**
	 * The hits of the mob damage the armor of a player more. A multiplier of 2 damages it two times as much. With
	 * frozen_only, it acts only on a player that freezes.
	 */
	record ArmorBreak(float multiplier, boolean frozenOnly, Hits hits) implements GeneEffect {
		public static final MapCodec<ArmorBreak> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 10.0F).fieldOf("multiplier").forGetter(ArmorBreak::multiplier),
				Codec.BOOL.optionalFieldOf("frozen_only", false).forGetter(ArmorBreak::frozenOnly),
				Hits.CODEC.optionalFieldOf("hits", Hits.PROJECTILE).forGetter(ArmorBreak::hits)
		).apply(instance, ArmorBreak::new));

		@Override
		public String type() {
			return "armor_break";
		}
	}

	/**
	 * A player in the range that looks at the mob gets the status effect. The look check is the one of the enderman,
	 * with a clear line of sight. It checks each interval.
	 */
	record GazeEffect(Holder<MobEffect> effect, float seconds, int amplifier, float range, float intervalSeconds)
			implements GeneEffect {
		public static final MapCodec<GazeEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(GazeEffect::effect),
				Codec.floatRange(0.0F, 3600.0F).fieldOf("seconds").forGetter(GazeEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(GazeEffect::amplifier),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 16.0F).forGetter(GazeEffect::range),
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 2.0F).forGetter(GazeEffect::intervalSeconds)
		).apply(instance, GazeEffect::new));

		@Override
		public String type() {
			return "gaze_effect";
		}
	}

	/**
	 * When the mob dies, the mobs of its species in the radius target the player that killed it.
	 */
	record CallOnDeath(float radius) implements GeneEffect {
		public static final MapCodec<CallOnDeath> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 128.0F).fieldOf("radius").forGetter(CallOnDeath::radius)
		).apply(instance, CallOnDeath::new));

		@Override
		public String type() {
			return "call_on_death";
		}
	}

	/**
	 * The mob heals by the amount when another mob of its species dies in the radius.
	 */
	record HealOnAllyDeath(float amount, float radius) implements GeneEffect {
		public static final MapCodec<HealOnAllyDeath> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1000.0F).fieldOf("amount").forGetter(HealOnAllyDeath::amount),
				Codec.floatRange(0.0F, 32.0F).fieldOf("radius").forGetter(HealOnAllyDeath::radius)
		).apply(instance, HealOnAllyDeath::new));

		@Override
		public String type() {
			return "heal_on_ally_death";
		}
	}

	/**
	 * Players farther than the blocks do not see the mob while the state is true. It is not the invisibility effect.
	 */
	record HiddenFromAfar(float blocks, When when) implements GeneEffect {
		public static final MapCodec<HiddenFromAfar> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 128.0F).fieldOf("blocks").forGetter(HiddenFromAfar::blocks),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(HiddenFromAfar::when)
		).apply(instance, HiddenFromAfar::new));

		@Override
		public String type() {
			return "hidden_from_afar";
		}
	}

	/**
	 * Players farther than the blocks do not see the arrows of the mob while they fly.
	 */
	record GhostArrows(float blocks) implements GeneEffect {
		public static final MapCodec<GhostArrows> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 128.0F).fieldOf("blocks").forGetter(GhostArrows::blocks)
		).apply(instance, GhostArrows::new));

		@Override
		public String type() {
			return "ghost_arrows";
		}
	}

	/**
	 * Each hit of the mob heals it by the amount, while the state is true.
	 */
	record HealOnHit(float amount, Hits hits, When when) implements GeneEffect {
		public static final MapCodec<HealOnHit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1000.0F).fieldOf("amount").forGetter(HealOnHit::amount),
				Hits.CODEC.optionalFieldOf("hits", Hits.MELEE).forGetter(HealOnHit::hits),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(HealOnHit::when)
		).apply(instance, HealOnHit::new));

		@Override
		public String type() {
			return "heal_on_hit";
		}
	}

	/**
	 * After a shear, the mushrooms of a bogged grow back after the seconds, and the bogged heals by the amount.
	 */
	record Regrow(float seconds, float heal) implements GeneEffect {
		public static final MapCodec<Regrow> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 3600.0F).fieldOf("seconds").forGetter(Regrow::seconds),
				Codec.floatRange(0.0F, 1000.0F).optionalFieldOf("heal", 0.0F).forGetter(Regrow::heal)
		).apply(instance, Regrow::new));

		@Override
		public String type() {
			return "regrow";
		}
	}

	/**
	 * The mob takes no damage from one melee hit, one time in each cooldown.
	 */
	record Parry(float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<Parry> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("cooldown_seconds", 6.0F).forGetter(Parry::cooldownSeconds)
		).apply(instance, Parry::new));

		@Override
		public String type() {
			return "parry";
		}
	}

	/**
	 * Each melee hit of the mob also hurts the other players in the radius of the target, with a part of the attack
	 * damage of the mob. With {@code targets}, it hurts the other entities of this list or tag instead of the players.
	 * Sweep Horns: half damage in 2 blocks to {@code #originofspawns:ravager_targets}.
	 */
	record Cleave(float part, float radius, Optional<HolderSet<EntityType<?>>> targets) implements GeneEffect {
		public static final MapCodec<Cleave> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("part", 0.5F).forGetter(Cleave::part),
				Codec.floatRange(0.5F, 8.0F).optionalFieldOf("radius", 2.0F).forGetter(Cleave::radius),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("targets").forGetter(Cleave::targets)
		).apply(instance, Cleave::new));

		public Cleave(float part, float radius) {
			this(part, radius, Optional.empty());
		}

		@Override
		public String type() {
			return "cleave";
		}
	}

	/**
	 * One time in each cooldown, the mob shoots a wither skull at its target player in the range, if it can see it.
	 */
	record SkullShot(float cooldownSeconds, float minRange, float maxRange) implements GeneEffect {
		public static final MapCodec<SkullShot> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(SkullShot::cooldownSeconds),
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("min_range", 6.0F).forGetter(SkullShot::minRange),
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("max_range", 16.0F).forGetter(SkullShot::maxRange)
		).apply(instance, SkullShot::new));

		@Override
		public String type() {
			return "skull_shot";
		}
	}

	/**
	 * When the mob dies, the count of mobs of the type come out and attack the killer. A vex lives for the seconds.
	 * The new mobs get their genes from the pool of their own species.
	 */
	record DeathSpawn(EntityType<?> entity, float lifeSeconds, int count) implements GeneEffect {
		public static final MapCodec<DeathSpawn> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("entity").forGetter(DeathSpawn::entity),
				Codec.floatRange(1.0F, 3600.0F).optionalFieldOf("life_seconds", 30.0F).forGetter(DeathSpawn::lifeSeconds),
				Codec.intRange(1, 16).optionalFieldOf("count", 1).forGetter(DeathSpawn::count)
		).apply(instance, DeathSpawn::new));

		public DeathSpawn(EntityType<?> entity, float lifeSeconds) {
			this(entity, lifeSeconds, 1);
		}

		@Override
		public String type() {
			return "death_spawn";
		}
	}

	/**
	 * The mob does more melee damage for each player that it hit in melee in the last seconds, up to the most.
	 */
	record SoulHunger(float perPlayer, float max, float seconds) implements GeneEffect {
		public static final MapCodec<SoulHunger> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("per_player").forGetter(SoulHunger::perPlayer),
				Codec.floatRange(0.0F, 10.0F).fieldOf("max").forGetter(SoulHunger::max),
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("seconds", 10.0F).forGetter(SoulHunger::seconds)
		).apply(instance, SoulHunger::new));

		@Override
		public String type() {
			return "soul_hunger";
		}
	}

	/**
	 * The hits of the mob do more damage to entities of the tag, and set them on fire for the seconds. The extra damage
	 * comes before the multiplier. Mousers: 1, 2, 3 extra to silverfish and endermites.
	 */
	record DamageTo(TagKey<EntityType<?>> targets, float multiplier, float fireSeconds, float extra) implements GeneEffect {
		public static final MapCodec<DamageTo> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				TagKey.hashedCodec(Registries.ENTITY_TYPE).fieldOf("targets").forGetter(DamageTo::targets),
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("multiplier", 1.0F).forGetter(DamageTo::multiplier),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("fire_seconds", 0.0F).forGetter(DamageTo::fireSeconds),
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("extra", 0.0F).forGetter(DamageTo::extra)
		).apply(instance, DamageTo::new));

		public DamageTo(TagKey<EntityType<?>> targets, float multiplier, float fireSeconds) {
			this(targets, multiplier, fireSeconds, 0.0F);
		}

		@Override
		public String type() {
			return "damage_to";
		}
	}

	/**
	 * Snowballs do this damage to the mob, as they do to a blaze.
	 */
	record SnowballDamage(float damage) implements GeneEffect {
		public static final MapCodec<SnowballDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("damage").forGetter(SnowballDamage::damage)
		).apply(instance, SnowballDamage::new));

		@Override
		public String type() {
			return "snowball_damage";
		}
	}

	/**
	 * Water hurts the mob, as it hurts a blaze or an enderman: splash water, rain, and water.
	 */
	record WaterSensitive() implements GeneEffect {
		public static final MapCodec<WaterSensitive> CODEC = MapCodec.unit(new WaterSensitive());

		@Override
		public String type() {
			return "water_sensitive";
		}
	}

	/**
	 * Each hit of the mob has a chance to make a player drop the item in the main hand, or with {@code off_hand} the
	 * item in the off hand. A player loses an item one time in each cooldown at most. An item with Curse of Binding
	 * does not drop.
	 */
	record Disarm(float chance, float cooldownSeconds, Hits hits, boolean offHand) implements GeneEffect {
		public static final MapCodec<Disarm> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(Disarm::chance),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(Disarm::cooldownSeconds),
				Hits.CODEC.optionalFieldOf("hits", Hits.PROJECTILE).forGetter(Disarm::hits),
				Codec.BOOL.optionalFieldOf("off_hand", false).forGetter(Disarm::offHand)
		).apply(instance, Disarm::new));

		public Disarm(float chance, float cooldownSeconds, Hits hits) {
			this(chance, cooldownSeconds, hits, false);
		}

		@Override
		public String type() {
			return "disarm";
		}
	}

	/**
	 * Multiplies the radius of the blast of the mob while the state is true. It also multiplies the larger blast of a
	 * charged creeper.
	 */
	record BlastSize(float multiplier, When when) implements GeneEffect {
		public static final MapCodec<BlastSize> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 10.0F).fieldOf("multiplier").forGetter(BlastSize::multiplier),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(BlastSize::when)
		).apply(instance, BlastSize::new));

		@Override
		public String type() {
			return "blast_size";
		}
	}

	/**
	 * Multiplies the time that the fuse of the mob burns before its blast, while the state is true. The fuse of a
	 * creeper burns 1.5 seconds in vanilla.
	 */
	record FuseTime(float multiplier, When when) implements GeneEffect {
		public static final MapCodec<FuseTime> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 10.0F).fieldOf("multiplier").forGetter(FuseTime::multiplier),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(FuseTime::when)
		).apply(instance, FuseTime::new));

		@Override
		public String type() {
			return "fuse_time";
		}
	}

	/**
	 * The blast of the mob leaves a cloud that gives a status effect. The cloud has the radius of the blast, and it
	 * shrinks to nothing in the seconds. It comes in addition to the cloud that vanilla leaves.
	 *
	 * @param seconds how long the cloud stays
	 * @param effectSeconds the length of the status effect. With no value, it is the same as the seconds
	 */
	record BlastCloud(Holder<MobEffect> effect, float seconds, int amplifier, Optional<Float> effectSeconds)
			implements GeneEffect {
		public static final MapCodec<BlastCloud> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(BlastCloud::effect),
				Codec.floatRange(0.5F, 600.0F).fieldOf("seconds").forGetter(BlastCloud::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(BlastCloud::amplifier),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("effect_seconds").forGetter(BlastCloud::effectSeconds)
		).apply(instance, BlastCloud::new));

		@Override
		public String type() {
			return "blast_cloud";
		}
	}

	/**
	 * Gives a status effect to each living entity that the blast of the mob damages. A shield that stops the blast
	 * stops the effect. With a radius, each player in the radius of the center of the blast gets the effect in its
	 * place, also a player that the blast does not damage.
	 */
	record BlastEffect(Holder<MobEffect> effect, float seconds, int amplifier, Optional<Float> radius) implements GeneEffect {
		public static final MapCodec<BlastEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(BlastEffect::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(BlastEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(BlastEffect::amplifier),
				Codec.floatRange(0.5F, 64.0F).optionalFieldOf("radius").forGetter(BlastEffect::radius)
		).apply(instance, BlastEffect::new));

		@Override
		public String type() {
			return "blast_effect";
		}
	}

	/**
	 * When the creeper explodes, it lights the fuses of the creepers in the radius whose fuses do not burn yet.
	 * A creeper that a chain reaction lit does not light more creepers.
	 */
	record ChainReaction(float radius) implements GeneEffect {
		public static final MapCodec<ChainReaction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 5.0F).forGetter(ChainReaction::radius)
		).apply(instance, ChainReaction::new));

		@Override
		public String type() {
			return "chain_reaction";
		}
	}

	/**
	 * After the blast of the mob, a second blast goes off at the same place. The second blast does not cause more
	 * aftershocks, a chain reaction, a blast cloud, or blast lightning. The damage effects of the genes and
	 * {@code blast_effect} still act on it, because the mob is still its cause.
	 *
	 * @param seconds the time between the two blasts
	 * @param fraction the radius of the second blast, as a part of the radius of the first blast
	 */
	record Aftershock(float seconds, float fraction) implements GeneEffect {
		public static final MapCodec<Aftershock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 60.0F).optionalFieldOf("seconds", 2.0F).forGetter(Aftershock::seconds),
				Codec.floatRange(0.05F, 4.0F).optionalFieldOf("fraction", 0.5F).forGetter(Aftershock::fraction)
		).apply(instance, Aftershock::new));

		@Override
		public String type() {
			return "aftershock";
		}
	}

	/**
	 * The fuse of the creeper makes no sound: no hiss when it starts, and no sound of the flint and steel that lights
	 * it.
	 */
	record SilentFuse() implements GeneEffect {
		public static final MapCodec<SilentFuse> CODEC = MapCodec.unit(new SilentFuse());

		@Override
		public String type() {
			return "silent_fuse";
		}
	}

	/**
	 * The creeper has a chance to spawn charged, as if lightning hit it.
	 */
	record ChargedSpawn(float chance) implements GeneEffect {
		public static final MapCodec<ChargedSpawn> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(ChargedSpawn::chance)
		).apply(instance, ChargedSpawn::new));

		@Override
		public String type() {
			return "charged_spawn";
		}
	}

	/**
	 * The creeper becomes charged when the state is true, for example in a thunderstorm. It stays charged after.
	 */
	record ChargeWhen(When when) implements GeneEffect {
		public static final MapCodec<ChargeWhen> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				When.CODEC.optionalFieldOf("when", When.STORM).forGetter(ChargeWhen::when)
		).apply(instance, ChargeWhen::new));

		@Override
		public String type() {
			return "charge_when";
		}
	}

	/**
	 * When the mob explodes, lightning strikes the place of the blast. This lightning does not charge creepers.
	 */
	record BlastLightning() implements GeneEffect {
		public static final MapCodec<BlastLightning> CODEC = MapCodec.unit(new BlastLightning());

		@Override
		public String type() {
			return "blast_lightning";
		}
	}

	/**
	 * A lightning strike does not hurt the mob and does not set it on fire. A creeper still becomes charged. A fire
	 * block that the lightning makes still burns the mob, as other fire does.
	 */
	record LightningImmunity() implements GeneEffect {
		public static final MapCodec<LightningImmunity> CODEC = MapCodec.unit(new LightningImmunity());

		@Override
		public String type() {
			return "lightning_immunity";
		}
	}

	/**
	 * Each hit of the mob has a chance to put a cobweb at the target. The cobweb goes only in air, and it goes away
	 * after the seconds with no drops.
	 */
	record WebOnHit(float chance, float seconds, Hits hits) implements GeneEffect {
		public static final MapCodec<WebOnHit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(WebOnHit::chance),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("seconds", 30.0F).forGetter(WebOnHit::seconds),
				Hits.CODEC.optionalFieldOf("hits", Hits.MELEE).forGetter(WebOnHit::hits)
		).apply(instance, WebOnHit::new));

		@Override
		public String type() {
			return "web_on_hit";
		}
	}

	/**
	 * While the mob walks, it leaves a cobweb at its place one time in each interval. The cobweb goes only in air,
	 * and it goes away after the seconds with no drops.
	 */
	record WebTrail(float intervalSeconds, float seconds) implements GeneEffect {
		public static final MapCodec<WebTrail> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 10.0F).forGetter(WebTrail::intervalSeconds),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("seconds", 30.0F).forGetter(WebTrail::seconds)
		).apply(instance, WebTrail::new));

		@Override
		public String type() {
			return "web_trail";
		}
	}

	/**
	 * One time in each cooldown, the mob spits silk at its target in the range, if it sees the target. The silk puts
	 * a cobweb at the target. The cobweb goes only in air, and it goes away after the seconds with no drops.
	 */
	record WebShot(float minRange, float range, float cooldownSeconds, float seconds) implements GeneEffect {
		public static final MapCodec<WebShot> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 32.0F).optionalFieldOf("min_range", 4.0F).forGetter(WebShot::minRange),
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("range", 12.0F).forGetter(WebShot::range),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 8.0F).forGetter(WebShot::cooldownSeconds),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("seconds", 30.0F).forGetter(WebShot::seconds)
		).apply(instance, WebShot::new));

		@Override
		public String type() {
			return "web_shot";
		}
	}

	/**
	 * The first melee hit of the mob in the seconds after a leap does more damage. A leap is the vanilla leap of a
	 * spider or a wolf, or the leap of a gene.
	 */
	record LeapStrike(float multiplier, float seconds) implements GeneEffect {
		public static final MapCodec<LeapStrike> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(LeapStrike::multiplier),
				Codec.floatRange(0.05F, 60.0F).optionalFieldOf("seconds", 2.0F).forGetter(LeapStrike::seconds)
		).apply(instance, LeapStrike::new));

		@Override
		public String type() {
			return "leap_strike";
		}
	}

	/**
	 * The first hit of the mob on a player does more damage: the damage plus the extra, times the multiplier. A hit counts
	 * as the first again when the mob did not hit that player for the reset seconds. With {@code any_target}, the first
	 * hit on any target counts. The state must be true. Moon Trot of the fox design: 3 extra on any target at night.
	 */
	record FirstStrike(float multiplier, float resetSeconds, float extra, boolean anyTarget, When when)
			implements GeneEffect {
		public static final MapCodec<FirstStrike> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("multiplier", 1.0F).forGetter(FirstStrike::multiplier),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("reset_seconds", 10.0F).forGetter(FirstStrike::resetSeconds),
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("extra", 0.0F).forGetter(FirstStrike::extra),
				Codec.BOOL.optionalFieldOf("any_target", false).forGetter(FirstStrike::anyTarget),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(FirstStrike::when)
		).apply(instance, FirstStrike::new));

		@Override
		public String type() {
			return "first_strike";
		}
	}

	/**
	 * The spider attacks players in bright light too. In vanilla, a spider in bright light does not look for a
	 * target, and it stops its attack now and then.
	 */
	record HuntInLight() implements GeneEffect {
		public static final MapCodec<HuntInLight> CODEC = MapCodec.unit(new HuntInLight());

		@Override
		public String type() {
			return "hunt_in_light";
		}
	}

	/**
	 * Changes the Poison that the bite of a cave spider gives in vanilla. The bite gives no Poison on Easy, so the
	 * change does nothing there.
	 *
	 * @param durationMultiplier multiplies the time of the Poison
	 * @param extraLevels adds levels to the Poison. {@code 1} makes Poison I into Poison II
	 */
	record BitePoison(float durationMultiplier, int extraLevels) implements GeneEffect {
		public static final MapCodec<BitePoison> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 20.0F).optionalFieldOf("duration_multiplier", 1.0F)
						.forGetter(BitePoison::durationMultiplier),
				Codec.intRange(0, 10).optionalFieldOf("extra_levels", 0).forGetter(BitePoison::extraLevels)
		).apply(instance, BitePoison::new));

		@Override
		public String type() {
			return "bite_poison";
		}
	}

	/**
	 * Multiplies the damage of a melee hit from an attacker that holds an item of the tag in its main hand, for
	 * example a pickaxe.
	 */
	record DamageFromItem(TagKey<net.minecraft.world.item.Item> items, float multiplier) implements GeneEffect {
		public static final MapCodec<DamageFromItem> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				TagKey.hashedCodec(Registries.ITEM).fieldOf("items").forGetter(DamageFromItem::items),
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(DamageFromItem::multiplier)
		).apply(instance, DamageFromItem::new));

		@Override
		public String type() {
			return "damage_from_item";
		}
	}

	/**
	 * Each crossbow shot of the mob has this chance to be a firework rocket with one red star, in place of an arrow.
	 * The rocket explodes at the target, as a rocket from the crossbow of a player does. It breaks no blocks.
	 */
	record RocketChance(float chance) implements GeneEffect {
		public static final MapCodec<RocketChance> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(RocketChance::chance)
		).apply(instance, RocketChance::new));

		@Override
		public String type() {
			return "rocket_chance";
		}
	}

	/**
	 * One time in each cooldown, the mob shoots a firework rocket at its target in the range, if it sees the target.
	 * It is the rocket of {@code rocket_chance}, and it comes in addition to the normal shots.
	 */
	record RocketShot(float cooldownSeconds, float range) implements GeneEffect {
		public static final MapCodec<RocketShot> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(RocketShot::cooldownSeconds),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 16.0F).forGetter(RocketShot::range)
		).apply(instance, RocketShot::new));

		@Override
		public String type() {
			return "rocket_shot";
		}
	}

	/**
	 * Multiplies the radius of the blast of the firework rockets of the mob. The radius is 5 blocks in vanilla.
	 */
	record RocketBlast(float multiplier) implements GeneEffect {
		public static final MapCodec<RocketBlast> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).fieldOf("multiplier").forGetter(RocketBlast::multiplier)
		).apply(instance, RocketBlast::new));

		@Override
		public String type() {
			return "rocket_blast";
		}
	}

	/**
	 * When the mob spawns in a patrol, this many more mobs with the same genes join the patrol. A raid does not
	 * change.
	 */
	record PatrolSize(int extra) implements GeneEffect {
		public static final MapCodec<PatrolSize> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 8).optionalFieldOf("extra", 1).forGetter(PatrolSize::extra)
		).apply(instance, PatrolSize::new));

		@Override
		public String type() {
			return "patrol_size";
		}
	}

	/**
	 * The hits of the mob of the kind in {@code hits} push the target back more. {@code 2} pushes two times as far.
	 */
	record Knockback(float multiplier, Hits hits) implements GeneEffect {
		public static final MapCodec<Knockback> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(Knockback::multiplier),
				Hits.CODEC.optionalFieldOf("hits", Hits.MELEE).forGetter(Knockback::hits)
		).apply(instance, Knockback::new));

		@Override
		public String type() {
			return "knockback";
		}
	}

	/**
	 * Multiplies the damage of the evoker fangs of the mob. The fangs do 6 damage in vanilla. With {@code targets},
	 * it multiplies only the damage to the mobs of the tag.
	 */
	record FangDamage(float multiplier, Optional<TagKey<EntityType<?>>> targets) implements GeneEffect {
		public static final MapCodec<FangDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("multiplier").forGetter(FangDamage::multiplier),
				TagKey.hashedCodec(Registries.ENTITY_TYPE).optionalFieldOf("targets").forGetter(FangDamage::targets)
		).apply(instance, FangDamage::new));

		@Override
		public String type() {
			return "fang_damage";
		}
	}

	/**
	 * Gives a status effect to the target of each hit of the evoker fangs of the mob.
	 */
	record FangEffect(Holder<MobEffect> effect, float seconds, int amplifier, float chance) implements GeneEffect {
		public static final MapCodec<FangEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(FangEffect::effect),
				Codec.floatRange(0.0F, 3600.0F).fieldOf("seconds").forGetter(FangEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(FangEffect::amplifier),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(FangEffect::chance)
		).apply(instance, FangEffect::new));

		@Override
		public String type() {
			return "fang_effect";
		}
	}

	/**
	 * Each hit of the evoker fangs of the mob throws the target up this many blocks.
	 */
	record FangLaunch(float blocks) implements GeneEffect {
		public static final MapCodec<FangLaunch> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("blocks", 1.0F).forGetter(FangLaunch::blocks)
		).apply(instance, FangLaunch::new));

		@Override
		public String type() {
			return "fang_launch";
		}
	}

	/**
	 * Each hit of the evoker fangs of the mob heals the mob this much health.
	 */
	record FangHeal(float amount) implements GeneEffect {
		public static final MapCodec<FangHeal> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("amount").forGetter(FangHeal::amount)
		).apply(instance, FangHeal::new));

		@Override
		public String type() {
			return "fang_heal";
		}
	}

	/**
	 * Multiplies the time between the spells of an evoker: the cast interval of the fang spell and of the vex spell.
	 * The fang spell waits 5 seconds and the vex spell 17 seconds in vanilla. {@code 0.7} makes the time 30% less.
	 */
	record SpellInterval(float multiplier) implements GeneEffect {
		public static final MapCodec<SpellInterval> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 20.0F).fieldOf("multiplier").forGetter(SpellInterval::multiplier)
		).apply(instance, SpellInterval::new));

		@Override
		public String type() {
			return "spell_interval";
		}
	}

	/**
	 * Sets the number of fangs in the line of the fang spell of an evoker. The line has 16 fangs in vanilla, one each
	 * 1.25 blocks. With more than one effect, the largest number counts.
	 */
	record FangLine(int fangs) implements GeneEffect {
		public static final MapCodec<FangLine> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 64).fieldOf("fangs").forGetter(FangLine::fangs)
		).apply(instance, FangLine::new));

		@Override
		public String type() {
			return "fang_line";
		}
	}

	/**
	 * Sets the range in blocks in which an evoker casts the ring of fangs in place of the line. The range is 3 blocks
	 * in vanilla. With more than one effect, the largest range counts.
	 */
	record FangRing(float range) implements GeneEffect {
		public static final MapCodec<FangRing> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 16.0F).fieldOf("range").forGetter(FangRing::range)
		).apply(instance, FangRing::new));

		@Override
		public String type() {
			return "fang_ring";
		}
	}

	/**
	 * Sets the number of vexes that the vex spell of an evoker summons, while the state is true. The spell summons 3
	 * vexes in vanilla. With more than one effect, the largest number counts.
	 */
	record VexCount(int count, When when) implements GeneEffect {
		public static final MapCodec<VexCount> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(0, 16).fieldOf("count").forGetter(VexCount::count),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(VexCount::when)
		).apply(instance, VexCount::new));

		@Override
		public String type() {
			return "vex_count";
		}
	}

	/**
	 * Multiplies the maximum health of the vexes that the mob summons. A vex has 14 health in vanilla.
	 */
	record VexHealth(float multiplier) implements GeneEffect {
		public static final MapCodec<VexHealth> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 20.0F).fieldOf("multiplier").forGetter(VexHealth::multiplier)
		).apply(instance, VexHealth::new));

		@Override
		public String type() {
			return "vex_health";
		}
	}

	/**
	 * Multiplies the attack damage of the vexes that the mob summons.
	 */
	record VexDamage(float multiplier) implements GeneEffect {
		public static final MapCodec<VexDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 20.0F).fieldOf("multiplier").forGetter(VexDamage::multiplier)
		).apply(instance, VexDamage::new));

		@Override
		public String type() {
			return "vex_damage";
		}
	}

	/**
	 * Multiplies the life of the vexes that the mob summons while the state is true. A vex lives 30 to 119 seconds in
	 * vanilla.
	 */
	record VexLife(float multiplier, When when) implements GeneEffect {
		public static final MapCodec<VexLife> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 20.0F).fieldOf("multiplier").forGetter(VexLife::multiplier),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(VexLife::when)
		).apply(instance, VexLife::new));

		@Override
		public String type() {
			return "vex_life";
		}
	}

	/**
	 * Gives a status effect to the target of each hit of a vex that the mob summoned.
	 */
	record VexEffect(Holder<MobEffect> effect, float seconds, int amplifier, float chance) implements GeneEffect {
		public static final MapCodec<VexEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(VexEffect::effect),
				Codec.floatRange(0.0F, 3600.0F).fieldOf("seconds").forGetter(VexEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(VexEffect::amplifier),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(VexEffect::chance)
		).apply(instance, VexEffect::new));

		@Override
		public String type() {
			return "vex_effect";
		}
	}

	/**
	 * Each hit of a vex that the mob summoned heals the mob this much health.
	 */
	record VexHeal(float amount) implements GeneEffect {
		public static final MapCodec<VexHeal> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("amount").forGetter(VexHeal::amount)
		).apply(instance, VexHeal::new));

		@Override
		public String type() {
			return "vex_heal";
		}
	}

	/**
	 * One time in each cooldown, the mob gives its target a status effect, if the target is in the range and the mob
	 * sees it. It is a spell: it throws no item, and it shows the spell particles of the evoker.
	 */
	record Hex(Holder<MobEffect> effect, float seconds, int amplifier, float range, float cooldownSeconds)
			implements GeneEffect {
		public static final MapCodec<Hex> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(Hex::effect),
				Codec.floatRange(0.0F, 3600.0F).fieldOf("seconds").forGetter(Hex::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(Hex::amplifier),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 16.0F).forGetter(Hex::range),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 15.0F).forGetter(Hex::cooldownSeconds)
		).apply(instance, Hex::new));

		@Override
		public String type() {
			return "hex";
		}
	}

	/**
	 * When an attacker hurts the mob, the mob summons vexes that attack the attacker, one time in each cooldown. The
	 * vexes live as long as the vexes of the vex spell, and the vex effects of the mob change them.
	 */
	record Decoy(int count, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<Decoy> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 8).optionalFieldOf("count", 1).forGetter(Decoy::count),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 20.0F).forGetter(Decoy::cooldownSeconds)
		).apply(instance, Decoy::new));

		@Override
		public String type() {
			return "decoy";
		}
	}

	/**
	 * Multiplies the time of the effects of the potions that the mob throws at a target. An effect with no time, such
	 * as Harming or Healing, does not change. More than one effect multiplies together.
	 */
	record PotionDuration(float multiplier) implements GeneEffect {
		public static final MapCodec<PotionDuration> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 20.0F).fieldOf("multiplier").forGetter(PotionDuration::multiplier)
		).apply(instance, PotionDuration::new));

		@Override
		public String type() {
			return "potion_duration";
		}
	}

	/**
	 * Makes the effects of the potions that the mob throws at a target this many levels stronger. An effect with no
	 * time, such as Harming, does not change.
	 */
	record PotionLevel(int levels) implements GeneEffect {
		public static final MapCodec<PotionLevel> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 10).optionalFieldOf("levels", 1).forGetter(PotionLevel::levels)
		).apply(instance, PotionLevel::new));

		@Override
		public String type() {
			return "potion_level";
		}
	}

	/**
	 * In the potions that the mob throws at a target, the effect {@code to} takes the place of the effect
	 * {@code from}. The new effect keeps the time and the level of the old one, or it lasts {@code seconds}.
	 */
	record PotionSwap(Holder<MobEffect> from, Holder<MobEffect> to, Optional<Float> seconds) implements GeneEffect {
		public static final MapCodec<PotionSwap> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("from").forGetter(PotionSwap::from),
				MobEffect.CODEC.fieldOf("to").forGetter(PotionSwap::to),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("seconds").forGetter(PotionSwap::seconds)
		).apply(instance, PotionSwap::new));

		@Override
		public String type() {
			return "potion_swap";
		}
	}

	/**
	 * A potion that the mob throws at a target and that has the effect {@code with} also gives the effect
	 * {@code effect}, for example Wither with Harming.
	 */
	record PotionExtra(Holder<MobEffect> with, Holder<MobEffect> effect, float seconds, int amplifier)
			implements GeneEffect {
		public static final MapCodec<PotionExtra> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("with").forGetter(PotionExtra::with),
				MobEffect.CODEC.fieldOf("effect").forGetter(PotionExtra::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(PotionExtra::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(PotionExtra::amplifier)
		).apply(instance, PotionExtra::new));

		@Override
		public String type() {
			return "potion_extra";
		}
	}

	/**
	 * The potions that the mob throws at a target are lingering potions. They leave a cloud, as the lingering potion
	 * of a player does.
	 */
	record PotionLingering() implements GeneEffect {
		public static final MapCodec<PotionLingering> CODEC = MapCodec.unit(new PotionLingering());

		@Override
		public String type() {
			return "potion_lingering";
		}
	}

	/**
	 * The mob throws this many potions at a target in one throw. The potions fly a little apart, {@code spread_degrees}
	 * from each other. With more than one effect, the largest number counts.
	 */
	record PotionCount(int count, float spreadDegrees) implements GeneEffect {
		public static final MapCodec<PotionCount> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 8).optionalFieldOf("count", 2).forGetter(PotionCount::count),
				Codec.floatRange(0.0F, 45.0F).optionalFieldOf("spread_degrees", 8.0F).forGetter(PotionCount::spreadDegrees)
		).apply(instance, PotionCount::new));

		@Override
		public String type() {
			return "potion_count";
		}
	}

	/**
	 * Multiplies the radius of the splash of the potions that the mob throws, and the radius of the cloud of its
	 * lingering potions. The splash reaches 4 blocks and the cloud starts at 3 blocks in vanilla.
	 */
	record PotionSplash(float multiplier) implements GeneEffect {
		public static final MapCodec<PotionSplash> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 5.0F).fieldOf("multiplier").forGetter(PotionSplash::multiplier)
		).apply(instance, PotionSplash::new));

		@Override
		public String type() {
			return "potion_splash";
		}
	}

	/**
	 * Multiplies the damage of the potions that the mob throws, for example the damage of Harming. With
	 * {@code targets}, it multiplies only the damage to the mobs of the tag. It acts while the state of the thrower is
	 * true.
	 */
	record PotionDamage(float multiplier, Optional<TagKey<EntityType<?>>> targets, When when) implements GeneEffect {
		public static final MapCodec<PotionDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("multiplier").forGetter(PotionDamage::multiplier),
				TagKey.hashedCodec(Registries.ENTITY_TYPE).optionalFieldOf("targets").forGetter(PotionDamage::targets),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(PotionDamage::when)
		).apply(instance, PotionDamage::new));

		@Override
		public String type() {
			return "potion_damage";
		}
	}

	/**
	 * A potion that the mob throws at a target and that breaks on a living entity does this much damage to it.
	 */
	record PotionShards(float damage) implements GeneEffect {
		public static final MapCodec<PotionShards> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("damage").forGetter(PotionShards::damage)
		).apply(instance, PotionShards::new));

		@Override
		public String type() {
			return "potion_shards";
		}
	}

	/**
	 * A potion that the mob throws at a target and that breaks on a living entity heals the mob this much health.
	 */
	record PotionHeal(float amount) implements GeneEffect {
		public static final MapCodec<PotionHeal> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("amount").forGetter(PotionHeal::amount)
		).apply(instance, PotionHeal::new));

		@Override
		public String type() {
			return "potion_heal";
		}
	}

	/**
	 * A witch drinks the potion when the state is true, one time in each cooldown. It does not drink when it already
	 * has each effect of the potion. A drink takes the vanilla drink time, and the witch is slow while it drinks. With
	 * {@code seconds}, the effects of the potion last this long.
	 */
	record Drink(Holder<net.minecraft.world.item.alchemy.Potion> potion, When when, float cooldownSeconds,
			Optional<Float> seconds) implements GeneEffect {
		public static final MapCodec<Drink> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				net.minecraft.world.item.alchemy.Potion.CODEC.fieldOf("potion").forGetter(Drink::potion),
				When.CODEC.fieldOf("when").forGetter(Drink::when),
				Codec.floatRange(0.0F, 3600.0F).optionalFieldOf("cooldown_seconds", 0.0F).forGetter(Drink::cooldownSeconds),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("seconds").forGetter(Drink::seconds)
		).apply(instance, Drink::new));

		@Override
		public String type() {
			return "drink";
		}
	}

	/**
	 * When a witch drinks a potion, the monsters in the radius get the same effects. Each drink counts, also a vanilla
	 * drink.
	 */
	record SharedDrink(float radius) implements GeneEffect {
		public static final MapCodec<SharedDrink> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 4.0F).forGetter(SharedDrink::radius)
		).apply(instance, SharedDrink::new));

		@Override
		public String type() {
			return "shared_drink";
		}
	}

	/**
	 * One time in each cooldown, the mob throws a splash potion of Healing at the nearest hurt monster in the radius
	 * that it sees, while the state is true. It does not throw at its own target. An undead monster gets a potion of
	 * Harming, which heals it.
	 */
	record HealThrow(float radius, float cooldownSeconds, When when) implements GeneEffect {
		public static final MapCodec<HealThrow> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("radius", 8.0F).forGetter(HealThrow::radius),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 15.0F).forGetter(HealThrow::cooldownSeconds),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(HealThrow::when)
		).apply(instance, HealThrow::new));

		@Override
		public String type() {
			return "heal_throw";
		}
	}

	/**
	 * One time in each cooldown, while the state is true, the mob teleports to a free place next to its target. It
	 * does this only when the target is farther than {@code min_distance}. If it finds no free place, it does not
	 * teleport, and the cooldown does not start.
	 */
	record TeleportToTarget(float cooldownSeconds, When when, float minDistance) implements GeneEffect {
		public static final MapCodec<TeleportToTarget> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 6.0F)
						.forGetter(TeleportToTarget::cooldownSeconds),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(TeleportToTarget::when),
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("min_distance", 4.0F).forGetter(TeleportToTarget::minDistance)
		).apply(instance, TeleportToTarget::new));

		@Override
		public String type() {
			return "teleport_to_target";
		}
	}

	/**
	 * After a melee hit, the mob teleports to a free place behind its target, one time in each cooldown. If it finds
	 * no free place, it does not teleport, and the cooldown does not start.
	 */
	record TeleportBehind(float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<TeleportBehind> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 10.0F)
						.forGetter(TeleportBehind::cooldownSeconds)
		).apply(instance, TeleportBehind::new));

		@Override
		public String type() {
			return "teleport_behind";
		}
	}

	/**
	 * One time in the life of the mob, when its health falls under the threshold, it teleports to a random place in
	 * the range and heals this much health.
	 *
	 * @param threshold a part of the maximum health, for example {@code 0.25}
	 */
	record EscapeTeleport(float threshold, float heal, float range) implements GeneEffect {
		public static final MapCodec<EscapeTeleport> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("threshold", 0.25F).forGetter(EscapeTeleport::threshold),
				Codec.floatRange(0.0F, 1024.0F).optionalFieldOf("heal", 10.0F).forGetter(EscapeTeleport::heal),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 16.0F).forGetter(EscapeTeleport::range)
		).apply(instance, EscapeTeleport::new));

		@Override
		public String type() {
			return "escape_teleport";
		}
	}

	/**
	 * When an explosion hurts the mob, the mob teleports to a random place in the range and takes no damage, one time
	 * in each cooldown. If it finds no free place, it takes the damage, and the cooldown does not start.
	 */
	record BlastTeleport(float cooldownSeconds, float range) implements GeneEffect {
		public static final MapCodec<BlastTeleport> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 20.0F).forGetter(BlastTeleport::cooldownSeconds),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 16.0F).forGetter(BlastTeleport::range)
		).apply(instance, BlastTeleport::new));

		@Override
		public String type() {
			return "blast_teleport";
		}
	}

	/**
	 * While the state is true, each random teleport of an enderman goes to a free place next to its target. The
	 * random teleports are the teleports away from water, from a projectile, and from the daylight. With no target or
	 * no free place, the enderman teleports to a random place, as in vanilla.
	 */
	record AimedTeleport(When when) implements GeneEffect {
		public static final MapCodec<AimedTeleport> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(AimedTeleport::when)
		).apply(instance, AimedTeleport::new));

		@Override
		public String type() {
			return "aimed_teleport";
		}
	}

	/**
	 * The first melee hit of the mob in {@code seconds} after a teleport does more damage. Each teleport counts: the
	 * vanilla teleports of an enderman and the teleports of the genes.
	 */
	record TeleportStrike(float multiplier, float seconds) implements GeneEffect {
		public static final MapCodec<TeleportStrike> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("multiplier").forGetter(TeleportStrike::multiplier),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("seconds", 5.0F).forGetter(TeleportStrike::seconds)
		).apply(instance, TeleportStrike::new));

		@Override
		public String type() {
			return "teleport_strike";
		}
	}

	/**
	 * A player that stares at the face of the mob gets the status effect. The stare is the vanilla stare test of the
	 * enderman, in the follow range of the mob. With {@code range}, the stare counts only in that many blocks, and the
	 * follow range and the stare range genes do not change it. Looming: 8. A carved pumpkin on the head of the player
	 * stops it.
	 */
	record StareEffect(Holder<MobEffect> effect, float seconds, int amplifier, Optional<Float> range) implements GeneEffect {
		public static final MapCodec<StareEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(StareEffect::effect),
				Codec.floatRange(0.0F, 3600.0F).fieldOf("seconds").forGetter(StareEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(StareEffect::amplifier),
				Codec.floatRange(0.5F, 128.0F).optionalFieldOf("range").forGetter(StareEffect::range)
		).apply(instance, StareEffect::new));

		public StareEffect(Holder<MobEffect> effect, float seconds, int amplifier) {
			this(effect, seconds, amplifier, Optional.empty());
		}

		@Override
		public String type() {
			return "stare_effect";
		}
	}

	/**
	 * Multiplies the distance in which the mob sees a stare. The distance is the follow range of the mob, 64 blocks
	 * for an enderman. It changes the anger of an enderman and the effects of {@code stare_effect}.
	 */
	record StareRange(float multiplier) implements GeneEffect {
		public static final MapCodec<StareRange> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 10.0F).fieldOf("multiplier").forGetter(StareRange::multiplier)
		).apply(instance, StareRange::new));

		@Override
		public String type() {
			return "stare_range";
		}
	}

	/**
	 * A carved pumpkin on the head of a player does not stop the stare at the mob. The anger of an enderman and the
	 * effects of {@code stare_effect} work as with no pumpkin.
	 */
	record StareThroughPumpkin() implements GeneEffect {
		public static final MapCodec<StareThroughPumpkin> CODEC = MapCodec.unit(new StareThroughPumpkin());

		@Override
		public String type() {
			return "stare_through_pumpkin";
		}
	}

	/**
	 * One time in each cooldown, an enderman throws the block that it carries at its target, if the target is in the
	 * range and the enderman sees it. The thrown block is a falling block. It does this damage to the entity that it
	 * hits. Where it lands, it puts the block down, if the {@code mobGriefing} gamerule is on. Else it drops nothing.
	 * The throw rate of the genes changes the cooldown.
	 */
	record BlockThrow(float damage, float minRange, float range, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<BlockThrow> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 4.0F).forGetter(BlockThrow::damage),
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("min_range", 4.0F).forGetter(BlockThrow::minRange),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 12.0F).forGetter(BlockThrow::range),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 8.0F).forGetter(BlockThrow::cooldownSeconds)
		).apply(instance, BlockThrow::new));

		@Override
		public String type() {
			return "block_throw";
		}
	}

	/**
	 * Multiplies the damage of the blocks that the mob throws with {@code block_throw}. Alone it does nothing.
	 */
	record ThrownBlockDamage(float multiplier) implements GeneEffect {
		public static final MapCodec<ThrownBlockDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("multiplier").forGetter(ThrownBlockDamage::multiplier)
		).apply(instance, ThrownBlockDamage::new));

		@Override
		public String type() {
			return "thrown_block_damage";
		}
	}

	/**
	 * A block that the mob throws with {@code block_throw} gives a status effect to the entity that it hits, if the
	 * state of the mob is true at the hit. Alone it does nothing.
	 */
	record ThrownBlockEffect(Holder<MobEffect> effect, float seconds, int amplifier, When when) implements GeneEffect {
		public static final MapCodec<ThrownBlockEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(ThrownBlockEffect::effect),
				Codec.floatRange(0.0F, 3600.0F).fieldOf("seconds").forGetter(ThrownBlockEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(ThrownBlockEffect::amplifier),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(ThrownBlockEffect::when)
		).apply(instance, ThrownBlockEffect::new));

		@Override
		public String type() {
			return "thrown_block_effect";
		}
	}

	/**
	 * A block that the mob throws with {@code block_throw} and that a shield stops makes the shield useless for this
	 * many seconds. Alone it does nothing.
	 */
	record ThrownBlockShield(float seconds) implements GeneEffect {
		public static final MapCodec<ThrownBlockShield> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).fieldOf("seconds").forGetter(ThrownBlockShield::seconds)
		).apply(instance, ThrownBlockShield::new));

		@Override
		public String type() {
			return "thrown_block_shield";
		}
	}

	/**
	 * An enderman can also pick up the blocks of the tag, as it picks up the vanilla blocks. It obeys the
	 * {@code mobGriefing} gamerule, as in vanilla.
	 */
	record PickupBlocks(TagKey<Block> blocks) implements GeneEffect {
		public static final MapCodec<PickupBlocks> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				TagKey.hashedCodec(Registries.BLOCK).fieldOf("blocks").forGetter(PickupBlocks::blocks)
		).apply(instance, PickupBlocks::new));

		@Override
		public String type() {
			return "pickup_blocks";
		}
	}

	/**
	 * Each melee hit of the mob has this chance to teleport the target to a random place in the range, as a chorus
	 * fruit does.
	 */
	record TeleportTargetOnHit(float chance, float range) implements GeneEffect {
		public static final MapCodec<TeleportTargetOnHit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(TeleportTargetOnHit::chance),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 8.0F).forGetter(TeleportTargetOnHit::range)
		).apply(instance, TeleportTargetOnHit::new));

		@Override
		public String type() {
			return "teleport_target_on_hit";
		}
	}

	/**
	 * Multiplies the damage that water does to a mob that water hurts, such as the enderman: the damage of water and
	 * rain, and the damage of a splash potion of water. With {@code splash_only}, it changes only the damage of the
	 * splash potion.
	 */
	record WaterDamageTaken(float multiplier, boolean splashOnly) implements GeneEffect {
		public static final MapCodec<WaterDamageTaken> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("multiplier").forGetter(WaterDamageTaken::multiplier),
				Codec.BOOL.optionalFieldOf("splash_only", false).forGetter(WaterDamageTaken::splashOnly)
		).apply(instance, WaterDamageTaken::new));

		@Override
		public String type() {
			return "water_damage_taken";
		}
	}

	/**
	 * A thrown ender pearl makes an endermite with this gene with this chance, not with the vanilla 5%. The game
	 * first rolls the genes of the endermite, and then the chance of the endermite.
	 */
	record PearlChance(float chance) implements GeneEffect {
		public static final MapCodec<PearlChance> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(PearlChance::chance)
		).apply(instance, PearlChance::new));

		@Override
		public String type() {
			return "pearl_chance";
		}
	}

	/**
	 * Sets the life of an endermite. Vanilla gives it 2 minutes, and an endermite with a name or a persistent one does
	 * not die of age. With {@code seconds}, it lives this long. Else the multiplier changes the vanilla life. With
	 * {@code endless}, it does not die of age. With more than one effect, the longest life counts.
	 */
	record Lifespan(Optional<Float> seconds, float multiplier, boolean endless) implements GeneEffect {
		public static final MapCodec<Lifespan> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 86400.0F).optionalFieldOf("seconds").forGetter(Lifespan::seconds),
				Codec.floatRange(0.05F, 100.0F).optionalFieldOf("multiplier", 1.0F).forGetter(Lifespan::multiplier),
				Codec.BOOL.optionalFieldOf("endless", false).forGetter(Lifespan::endless)
		).apply(instance, Lifespan::new));

		@Override
		public String type() {
			return "lifespan";
		}
	}

	/**
	 * Each melee hit of an endermite adds this many seconds to its life.
	 */
	record LifeOnHit(float seconds) implements GeneEffect {
		public static final MapCodec<LifeOnHit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(LifeOnHit::seconds)
		).apply(instance, LifeOnHit::new));

		@Override
		public String type() {
			return "life_on_hit";
		}
	}

	/**
	 * When an endermite dies of age, this many endermites come out. They get genes from the pool, as new mobs.
	 */
	record AgeSpawn(int count) implements GeneEffect {
		public static final MapCodec<AgeSpawn> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 8).optionalFieldOf("count", 2).forGetter(AgeSpawn::count)
		).apply(instance, AgeSpawn::new));

		@Override
		public String type() {
			return "age_spawn";
		}
	}

	/**
	 * When a projectile hurts the mob, the mob teleports to a random place in the range, one time in each cooldown.
	 * If it finds no free place, it does not teleport, and the cooldown does not start.
	 */
	record ProjectileTeleport(float cooldownSeconds, float range) implements GeneEffect {
		public static final MapCodec<ProjectileTeleport> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 8.0F)
						.forGetter(ProjectileTeleport::cooldownSeconds),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 16.0F).forGetter(ProjectileTeleport::range)
		).apply(instance, ProjectileTeleport::new));

		@Override
		public String type() {
			return "projectile_teleport";
		}
	}

	/**
	 * When the mob hits a player, the mobs of the list in the radius that have no target attack that player. A mob
	 * that already attacks another target does not change its target.
	 */
	record CallOthers(HolderSet<EntityType<?>> mobs, float radius) implements GeneEffect {
		public static final MapCodec<CallOthers> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(CallOthers::mobs),
				Codec.floatRange(0.5F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(CallOthers::radius)
		).apply(instance, CallOthers::new));

		@Override
		public String type() {
			return "call_others";
		}
	}

	/**
	 * When a cube spawns in a natural way or from a spawner, it has this size with this chance. Vanilla gives the
	 * sizes 1, 2, and 4 the same chance. The other natural sizes share the rest of the chance.
	 */
	record SpawnSize(int size, float chance) implements GeneEffect {
		public static final MapCodec<SpawnSize> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 4).optionalFieldOf("size", 4).forGetter(SpawnSize::size),
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(SpawnSize::chance)
		).apply(instance, SpawnSize::new));

		@Override
		public String type() {
			return "spawn_size";
		}
	}

	/**
	 * Changes the hop of a cube. The wait multiplier changes the wait between two hops: {@code 0.77} hops 30% more
	 * often. The distance multiplier changes the speed in the air, so the hop goes farther. The height multiplier
	 * changes the speed up at the start of the hop. More than one effect multiplies together.
	 */
	record Hop(float waitMultiplier, float distanceMultiplier, float heightMultiplier) implements GeneEffect {
		public static final MapCodec<Hop> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 20.0F).optionalFieldOf("wait_multiplier", 1.0F).forGetter(Hop::waitMultiplier),
				Codec.floatRange(0.05F, 10.0F).optionalFieldOf("distance_multiplier", 1.0F).forGetter(Hop::distanceMultiplier),
				Codec.floatRange(0.05F, 10.0F).optionalFieldOf("height_multiplier", 1.0F).forGetter(Hop::heightMultiplier)
		).apply(instance, Hop::new));

		@Override
		public String type() {
			return "hop";
		}
	}

	/**
	 * When a cube lands from a hop, or a breeze from a long jump, it does this damage to the players in the radius.
	 * With {@code mobs}, the other mobs in the radius take the damage too, but not the mobs of its own species.
	 */
	record LandingDamage(float damage, float radius, boolean mobs) implements GeneEffect {
		public static final MapCodec<LandingDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("damage").forGetter(LandingDamage::damage),
				Codec.floatRange(0.5F, 16.0F).optionalFieldOf("radius", 2.0F).forGetter(LandingDamage::radius),
				Codec.BOOL.optionalFieldOf("mobs", false).forGetter(LandingDamage::mobs)
		).apply(instance, LandingDamage::new));

		public LandingDamage(float damage, float radius) {
			this(damage, radius, false);
		}

		@Override
		public String type() {
			return "landing_damage";
		}
	}

	/**
	 * When a cube lands from a hop, the players in the radius get the status effect.
	 */
	record LandingEffect(Holder<MobEffect> effect, float seconds, int amplifier, float radius) implements GeneEffect {
		public static final MapCodec<LandingEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(LandingEffect::effect),
				Codec.floatRange(0.0F, 3600.0F).fieldOf("seconds").forGetter(LandingEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(LandingEffect::amplifier),
				Codec.floatRange(0.5F, 16.0F).optionalFieldOf("radius", 2.0F).forGetter(LandingEffect::radius)
		).apply(instance, LandingEffect::new));

		@Override
		public String type() {
			return "landing_effect";
		}
	}

	/**
	 * When a cube lands from a hop, it damages each armor piece of the players in the radius by this amount.
	 */
	record LandingArmorDamage(int amount, float radius) implements GeneEffect {
		public static final MapCodec<LandingArmorDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 1000).fieldOf("amount").forGetter(LandingArmorDamage::amount),
				Codec.floatRange(0.5F, 16.0F).optionalFieldOf("radius", 2.0F).forGetter(LandingArmorDamage::radius)
		).apply(instance, LandingArmorDamage::new));

		@Override
		public String type() {
			return "landing_armor_damage";
		}
	}

	/**
	 * When a mob lands, the shields of the players in the radius that hold them up are useless for this many seconds.
	 * The default radius is so small that a cube stops only the shield of a player that touches it at the landing.
	 */
	record LandingShieldStop(float seconds, float radius) implements GeneEffect {
		public static final MapCodec<LandingShieldStop> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).fieldOf("seconds").forGetter(LandingShieldStop::seconds),
				Codec.floatRange(0.1F, 16.0F).optionalFieldOf("radius", 0.1F).forGetter(LandingShieldStop::radius)
		).apply(instance, LandingShieldStop::new));

		@Override
		public String type() {
			return "landing_shield_stop";
		}
	}

	/**
	 * Changes the number of pieces when a cube splits. Vanilla makes 2 to 4 pieces. With {@code count}, the split
	 * always makes this many. Else the split makes {@code extra} more than vanilla. With more than one effect, the
	 * fixed count counts first, and the extras add up. Each effect acts with its chance. Fissioners of the sulfur cube:
	 * 1 extra with 0.3, 0.5, and 1.
	 */
	record SplitCount(Optional<Integer> count, int extra, float chance) implements GeneEffect {
		public static final MapCodec<SplitCount> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 16).optionalFieldOf("count").forGetter(SplitCount::count),
				Codec.intRange(0, 16).optionalFieldOf("extra", 0).forGetter(SplitCount::extra),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(SplitCount::chance)
		).apply(instance, SplitCount::new));

		@Override
		public String type() {
			return "split_count";
		}
	}

	/**
	 * When a cube splits, its pieces get the status effect.
	 */
	record SplitEffect(Holder<MobEffect> effect, float seconds, int amplifier) implements GeneEffect {
		public static final MapCodec<SplitEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(SplitEffect::effect),
				Codec.floatRange(0.0F, 3600.0F).fieldOf("seconds").forGetter(SplitEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(SplitEffect::amplifier)
		).apply(instance, SplitEffect::new));

		@Override
		public String type() {
			return "split_effect";
		}
	}

	/**
	 * When a cube splits, its pieces jump about this many blocks: away from the place of the cube, or with
	 * {@code toward_killer}, toward the entity that killed it.
	 */
	record SplitJump(float blocks, boolean towardKiller) implements GeneEffect {
		public static final MapCodec<SplitJump> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 16.0F).optionalFieldOf("blocks", 3.0F).forGetter(SplitJump::blocks),
				Codec.BOOL.optionalFieldOf("toward_killer", false).forGetter(SplitJump::towardKiller)
		).apply(instance, SplitJump::new));

		@Override
		public String type() {
			return "split_jump";
		}
	}

	/**
	 * When a cube splits, the players in the radius get the status effect, or burn for {@code fire_seconds}, or both.
	 */
	record SplitAreaEffect(Optional<Holder<MobEffect>> effect, float seconds, int amplifier, float fireSeconds,
			float radius) implements GeneEffect {
		public static final MapCodec<SplitAreaEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.optionalFieldOf("effect").forGetter(SplitAreaEffect::effect),
				Codec.floatRange(0.0F, 3600.0F).optionalFieldOf("seconds", 0.0F).forGetter(SplitAreaEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(SplitAreaEffect::amplifier),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("fire_seconds", 0.0F).forGetter(SplitAreaEffect::fireSeconds),
				Codec.floatRange(0.5F, 16.0F).optionalFieldOf("radius", 3.0F).forGetter(SplitAreaEffect::radius)
		).apply(instance, SplitAreaEffect::new));

		@Override
		public String type() {
			return "split_area_effect";
		}
	}

	/**
	 * A cube of size 1 does damage with its touch attack. A slime of size 1 does no damage in vanilla. The damage is
	 * the attack damage of the cube, 1 at size 1.
	 */
	record TinyDamage() implements GeneEffect {
		public static final MapCodec<TinyDamage> CODEC = MapCodec.unit(new TinyDamage());

		@Override
		public String type() {
			return "tiny_damage";
		}
	}

	/**
	 * After this many seconds out of combat, a cube grows one size: 1 to 2, then 2 to 4, up to {@code max_size}. It
	 * heals to the health of its new size.
	 */
	record Grow(float seconds, int maxSize) implements GeneEffect {
		public static final MapCodec<Grow> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 3600.0F).optionalFieldOf("seconds", 60.0F).forGetter(Grow::seconds),
				Codec.intRange(2, 8).optionalFieldOf("max_size", 4).forGetter(Grow::maxSize)
		).apply(instance, Grow::new));

		@Override
		public String type() {
			return "grow";
		}
	}

	/**
	 * Each this many seconds out of combat, a new cube of size 1 buds off the cube. The bud has the genes of the cube,
	 * but it makes no buds of its own.
	 */
	record Bud(float seconds) implements GeneEffect {
		public static final MapCodec<Bud> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 3600.0F).optionalFieldOf("seconds", 30.0F).forGetter(Bud::seconds)
		).apply(instance, Bud::new));

		@Override
		public String type() {
			return "bud";
		}
	}

	/**
	 * The touch attack of a cube reaches this many blocks farther. A cube hits its target in the reach, also when the
	 * target does not touch it. More than one effect adds up.
	 */
	record TouchReach(float blocks) implements GeneEffect {
		public static final MapCodec<TouchReach> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 8.0F).optionalFieldOf("blocks", 1.0F).forGetter(TouchReach::blocks)
		).apply(instance, TouchReach::new));

		@Override
		public String type() {
			return "touch_reach";
		}
	}

	/**
	 * A touch hit of a cube on a player that holds up a shield makes the shield useless for this many seconds. The
	 * shield stops the hit, as in vanilla.
	 */
	record ShieldBreak(float seconds, Hits hits) implements GeneEffect {
		public static final MapCodec<ShieldBreak> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("seconds", 5.0F).forGetter(ShieldBreak::seconds),
				Hits.CODEC.optionalFieldOf("hits", Hits.MELEE).forGetter(ShieldBreak::hits)
		).apply(instance, ShieldBreak::new));

		public ShieldBreak(float seconds) {
			this(seconds, Hits.MELEE);
		}

		@Override
		public String type() {
			return "shield_break";
		}
	}

	/**
	 * After a melee hit, the mob hops about this many blocks back, away from its target. The largest number counts.
	 */
	record HopBack(float blocks) implements GeneEffect {
		public static final MapCodec<HopBack> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 8.0F).optionalFieldOf("blocks", 3.0F).forGetter(HopBack::blocks)
		).apply(instance, HopBack::new));

		@Override
		public String type() {
			return "hop_back";
		}
	}

	/**
	 * An attacker that hits the mob in melee burns for this many seconds.
	 */
	record FireOnHurt(float seconds) implements GeneEffect {
		public static final MapCodec<FireOnHurt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("seconds", 3.0F).forGetter(FireOnHurt::seconds)
		).apply(instance, FireOnHurt::new));

		@Override
		public String type() {
			return "fire_on_hurt";
		}
	}

	/**
	 * For {@code seconds} after the mob leaves lava, its melee hits set the target on fire for {@code fire_seconds}.
	 */
	record LavaExitFire(float fireSeconds, float seconds) implements GeneEffect {
		public static final MapCodec<LavaExitFire> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("fire_seconds", 8.0F).forGetter(LavaExitFire::fireSeconds),
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("seconds", 10.0F).forGetter(LavaExitFire::seconds)
		).apply(instance, LavaExitFire::new));

		@Override
		public String type() {
			return "lava_exit_fire";
		}
	}

	/**
	 * One time in each interval, the players in the radius burn for the seconds.
	 */
	record FireAura(float seconds, float radius, float intervalSeconds) implements GeneEffect {
		public static final MapCodec<FireAura> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("seconds", 2.0F).forGetter(FireAura::seconds),
				Codec.floatRange(0.5F, 16.0F).optionalFieldOf("radius", 2.0F).forGetter(FireAura::radius),
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 5.0F).forGetter(FireAura::intervalSeconds)
		).apply(instance, FireAura::new));

		@Override
		public String type() {
			return "fire_aura";
		}
	}

	/**
	 * One time in each cooldown, the mob shoots a small fireball at its target, if the target is between the two
	 * ranges and the mob sees it. It is the fireball of a blaze.
	 */
	record FireballShot(float cooldownSeconds, float minRange, float range) implements GeneEffect {
		public static final MapCodec<FireballShot> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(FireballShot::cooldownSeconds),
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("min_range", 6.0F).forGetter(FireballShot::minRange),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 16.0F).forGetter(FireballShot::range)
		).apply(instance, FireballShot::new));

		@Override
		public String type() {
			return "fireball_shot";
		}
	}

	/**
	 * An explosion does no damage to the mob. It heals the mob for this part of the damage.
	 */
	record BlastHeal(float fraction) implements GeneEffect {
		public static final MapCodec<BlastHeal> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("fraction", 0.5F).forGetter(BlastHeal::fraction)
		).apply(instance, BlastHeal::new));

		@Override
		public String type() {
			return "blast_heal";
		}
	}

	/**
	 * While the mob stands on the ground, it leaves fire at its place one time in each interval. The fire goes only
	 * in air, it does not spread, and it goes away after the seconds. It obeys the {@code mobGriefing} gamerule.
	 */
	record FireTrail(float intervalSeconds, float seconds) implements GeneEffect {
		public static final MapCodec<FireTrail> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 3.0F).forGetter(FireTrail::intervalSeconds),
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("seconds", 4.0F).forGetter(FireTrail::seconds)
		).apply(instance, FireTrail::new));

		@Override
		public String type() {
			return "fire_trail";
		}
	}

	/**
	 * When the mob dies, it leaves a lava source at its place for the seconds. The lava goes only in air, it does not
	 * flow, and it starts no fires. It obeys the {@code mobGriefing} gamerule.
	 */
	record LavaPool(float seconds) implements GeneEffect {
		public static final MapCodec<LavaPool> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("seconds", 3.0F).forGetter(LavaPool::seconds)
		).apply(instance, LavaPool::new));

		@Override
		public String type() {
			return "lava_pool";
		}
	}

	/**
	 * When something hurts the mob, its call for help reaches this many times as far. It changes the vanilla call of
	 * a mob that calls its kin, such as the zombified piglin. More than one effect multiplies together.
	 */
	record AngerRange(float multiplier) implements GeneEffect {
		public static final MapCodec<AngerRange> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 8.0F).fieldOf("multiplier").forGetter(AngerRange::multiplier)
		).apply(instance, AngerRange::new));

		@Override
		public String type() {
			return "anger_range";
		}
	}

	/**
	 * Multiplies the time that a zombified piglin or a nautilus stays angry. Vanilla is 20 to 39 seconds for the piglin,
	 * and 20 seconds for the nautilus. More than one effect multiplies together.
	 */
	record AngerTime(float multiplier) implements GeneEffect {
		public static final MapCodec<AngerTime> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 100.0F).fieldOf("multiplier").forGetter(AngerTime::multiplier)
		).apply(instance, AngerTime::new));

		@Override
		public String type() {
			return "anger_time";
		}
	}

	/**
	 * When a player dies, a zombified piglin that is angry at the player stays angry at the player for this many
	 * seconds. Vanilla forgives a dead player.
	 */
	record AngerAfterDeath(float seconds) implements GeneEffect {
		public static final MapCodec<AngerAfterDeath> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 3600.0F).optionalFieldOf("seconds", 300.0F).forGetter(AngerAfterDeath::seconds)
		).apply(instance, AngerAfterDeath::new));

		@Override
		public String type() {
			return "anger_after_death";
		}
	}

	/**
	 * When something hurts the mob, the mob itself gets the status effect. With {@code damage_types}, only that
	 * damage counts. Avenge: a projectile gives Strength.
	 */
	record SelfEffectOnHurt(Holder<MobEffect> effect, float seconds, int amplifier, Optional<TagKey<DamageType>> damageTypes)
			implements GeneEffect {
		public static final MapCodec<SelfEffectOnHurt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(SelfEffectOnHurt::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(SelfEffectOnHurt::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(SelfEffectOnHurt::amplifier),
				TagKey.hashedCodec(Registries.DAMAGE_TYPE).optionalFieldOf("damage_types").forGetter(SelfEffectOnHurt::damageTypes)
		).apply(instance, SelfEffectOnHurt::new));

		@Override
		public String type() {
			return "self_effect_on_hurt";
		}
	}

	/**
	 * After each melee hit, the mob itself gets the status effect. Rot Sprint: Speed.
	 */
	record SelfEffectOnHit(Holder<MobEffect> effect, float seconds, int amplifier) implements GeneEffect {
		public static final MapCodec<SelfEffectOnHit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(SelfEffectOnHit::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(SelfEffectOnHit::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(SelfEffectOnHit::amplifier)
		).apply(instance, SelfEffectOnHit::new));

		@Override
		public String type() {
			return "self_effect_on_hit";
		}
	}

	/**
	 * When the mob spawns, the item in its main hand gets the enchantment at the level. The item drops as in vanilla.
	 * Glint: Sharpness I on the gold sword.
	 */
	record SpawnEnchantment(ResourceKey<Enchantment> enchantment, int level) implements GeneEffect {
		public static final MapCodec<SpawnEnchantment> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				ResourceKey.codec(Registries.ENCHANTMENT).fieldOf("enchantment").forGetter(SpawnEnchantment::enchantment),
				Codec.intRange(1, 255).optionalFieldOf("level", 1).forGetter(SpawnEnchantment::level)
		).apply(instance, SpawnEnchantment::new));

		@Override
		public String type() {
			return "spawn_enchantment";
		}
	}

	/**
	 * Sets the time in the Overworld after which the mob turns into its Nether kin: a piglin or a piglin brute into a
	 * zombified piglin, a hoglin into a zoglin. Vanilla is 15 seconds. The longest time counts.
	 */
	record ConversionTime(float seconds) implements GeneEffect {
		public static final MapCodec<ConversionTime> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 36000.0F).fieldOf("seconds").forGetter(ConversionTime::seconds)
		).apply(instance, ConversionTime::new));

		@Override
		public String type() {
			return "conversion_time";
		}
	}

	/**
	 * A piglin attacks a player in gold armor with this chance. Vanilla piglins leave a player in gold armor alone.
	 * The piglin rolls the chance one time for each player that it sees.
	 */
	record GoldArmorAttack(float chance) implements GeneEffect {
		public static final MapCodec<GoldArmorAttack> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(GoldArmorAttack::chance)
		).apply(instance, GoldArmorAttack::new));

		@Override
		public String type() {
			return "gold_armor_attack";
		}
	}

	/**
	 * Stops vanilla fears of the mob. A piglin fears soul fire and zombified piglins. A hoglin fears warped fungus,
	 * nether portals, respawn anchors, and piglins in a group.
	 */
	record NoFear(List<Fear> fears) implements GeneEffect {
		public static final MapCodec<NoFear> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Fear.CODEC.listOf().fieldOf("fears").forGetter(NoFear::fears)
		).apply(instance, NoFear::new));

		/**
		 * A vanilla fear of a piglin or a hoglin.
		 */
		public enum Fear implements StringRepresentable {
			/**
			 * Soul fire, soul torches, soul lanterns, and soul campfires. They are the piglin repellents.
			 */
			SOUL_FIRE,
			ZOMBIFIED_PIGLIN,
			WARPED_FUNGUS,
			NETHER_PORTAL,
			RESPAWN_ANCHOR,
			/**
			 * A hoglin runs from a group of piglins that is larger than its own group.
			 */
			PIGLIN;

			public static final Codec<Fear> CODEC = StringRepresentable.fromEnum(Fear::values);

			@Override
			public String getSerializedName() {
				return name().toLowerCase(Locale.ROOT);
			}
		}

		@Override
		public String type() {
			return "no_fear";
		}
	}

	/**
	 * When a player breaks a gold block or opens a chest in the radius, the mob attacks the player. It works as the
	 * vanilla anger of a piglin, for example on a piglin brute.
	 */
	record GuardGold(float radius) implements GeneEffect {
		public static final MapCodec<GuardGold> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(GuardGold::radius)
		).apply(instance, GuardGold::new));

		@Override
		public String type() {
			return "guard_gold";
		}
	}

	/**
	 * Each melee hit breaks each worn armor piece of the target that has less than this part of its durability left.
	 * Shatter Blow: {@code 0.25}.
	 */
	record ShatterArmor(float threshold) implements GeneEffect {
		public static final MapCodec<ShatterArmor> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("threshold", 0.25F).forGetter(ShatterArmor::threshold)
		).apply(instance, ShatterArmor::new));

		@Override
		public String type() {
			return "shatter_armor";
		}
	}

	/**
	 * Changes the throw of the hit of a hoglin or a zoglin. The vanilla throw is up and back. The height multiplier
	 * changes the speed up, and the distance multiplier changes the speed back. More than one effect multiplies
	 * together.
	 */
	record HitThrow(float heightMultiplier, float distanceMultiplier) implements GeneEffect {
		public static final MapCodec<HitThrow> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("height_multiplier", 1.0F).forGetter(HitThrow::heightMultiplier),
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("distance_multiplier", 1.0F).forGetter(HitThrow::distanceMultiplier)
		).apply(instance, HitThrow::new));

		@Override
		public String type() {
			return "hit_throw";
		}
	}

	/**
	 * The mobs of its species in the radius act as if they had no fear of this kind, while they are near the mob.
	 * Fungus Guard: {@code warped_fungus}, {@code 8}.
	 */
	record FearGuard(NoFear.Fear fear, float radius) implements GeneEffect {
		public static final MapCodec<FearGuard> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				NoFear.Fear.CODEC.fieldOf("fear").forGetter(FearGuard::fear),
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 8.0F).forGetter(FearGuard::radius)
		).apply(instance, FearGuard::new));

		@Override
		public String type() {
			return "fear_guard";
		}
	}

	/**
	 * The mob eats the items of the list that lie on the ground next to it, one at a time, and heals this much
	 * health for each. Warp Eater: {@code minecraft:warped_fungus}.
	 */
	record EatItems(HolderSet<Item> items, float heal) implements GeneEffect {
		public static final MapCodec<EatItems> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ITEM).fieldOf("items").forGetter(EatItems::items),
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("heal", 2.0F).forGetter(EatItems::heal)
		).apply(instance, EatItems::new));

		@Override
		public String type() {
			return "eat_items";
		}
	}

	/**
	 * While the mob has no target, it attacks the nearest mob of the list that it sees in its follow range, or in the
	 * range. A tame mob that sits does not hunt. Steady Nerves: {@code minecraft:piglin}. Creeper Hunter:
	 * {@code minecraft:creeper}. Mousers: silverfish and endermites in 6, 8, 12 blocks.
	 */
	record HuntMobs(HolderSet<EntityType<?>> mobs, Optional<Float> range) implements GeneEffect {
		public static final MapCodec<HuntMobs> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(HuntMobs::mobs),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range").forGetter(HuntMobs::range)
		).apply(instance, HuntMobs::new));

		public HuntMobs(HolderSet<EntityType<?>> mobs) {
			this(mobs, Optional.empty());
		}

		@Override
		public String type() {
			return "hunt_mobs";
		}
	}

	/**
	 * The first melee hit after a run of this many blocks does more damage. A stop ends the run.
	 */
	record RunStrike(float blocks, float multiplier) implements GeneEffect {
		public static final MapCodec<RunStrike> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 64.0F).optionalFieldOf("blocks", 6.0F).forGetter(RunStrike::blocks),
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(RunStrike::multiplier)
		).apply(instance, RunStrike::new));

		@Override
		public String type() {
			return "run_strike";
		}
	}

	/**
	 * When another mob of its species dies in the radius, the mob gets the status effect. Mourning Herd: Strength.
	 */
	record EffectOnAllyDeath(Holder<MobEffect> effect, float seconds, int amplifier, float radius) implements GeneEffect {
		public static final MapCodec<EffectOnAllyDeath> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(EffectOnAllyDeath::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(EffectOnAllyDeath::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(EffectOnAllyDeath::amplifier),
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 16.0F).forGetter(EffectOnAllyDeath::radius)
		).apply(instance, EffectOnAllyDeath::new));

		@Override
		public String type() {
			return "effect_on_ally_death";
		}
	}

	/**
	 * In its target choice, the mob takes a player in the radius first. A vanilla zoglin targets the nearest mob.
	 */
	record PlayerFirst(float radius) implements GeneEffect {
		public static final MapCodec<PlayerFirst> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(PlayerFirst::radius)
		).apply(instance, PlayerFirst::new));

		@Override
		public String type() {
			return "player_first";
		}
	}

	/**
	 * Multiplies the extra damage that Smite does to the mob. Smite does 2.5 more damage for each level to an undead
	 * mob. Holy Bane: {@code 0.5}.
	 */
	record SmiteResist(float multiplier) implements GeneEffect {
		public static final MapCodec<SmiteResist> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(SmiteResist::multiplier)
		).apply(instance, SmiteResist::new));

		@Override
		public String type() {
			return "smite_resist";
		}
	}

	/**
	 * Multiplies the flying speed of a flying mob: the circle and the swoop of a phantom, the flight of a ghast, and the
	 * flight of a blaze. More than one effect multiplies together.
	 */
	record FlyingSpeed(float multiplier) implements GeneEffect {
		public static final MapCodec<FlyingSpeed> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(FlyingSpeed::multiplier)
		).apply(instance, FlyingSpeed::new));

		@Override
		public String type() {
			return "flying_speed";
		}
	}

	/**
	 * The sun burns the mob only one time in each interval. The other fire damage while the sun burns it does not
	 * come. Sun Shade: {@code 4}, in place of each second.
	 */
	record SunShade(float intervalSeconds) implements GeneEffect {
		public static final MapCodec<SunShade> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 4.0F).forGetter(SunShade::intervalSeconds)
		).apply(instance, SunShade::new));

		@Override
		public String type() {
			return "sun_shade";
		}
	}

	/**
	 * When the mob starts a swoop at its target, or a guardian locks its laser on its target, the mobs of its species
	 * in the radius target the same mob. Each one
	 * swoops after its own wait. Swarm Dive.
	 */
	record SwoopCall(float radius) implements GeneEffect {
		public static final MapCodec<SwoopCall> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(SwoopCall::radius)
		).apply(instance, SwoopCall::new));

		@Override
		public String type() {
			return "swoop_call";
		}
	}

	/**
	 * After each blast of the mob, the shields of the players that the blast reaches are useless for this many
	 * seconds, if the players hold them up. A blast reaches two times its radius.
	 */
	record BlastShieldStop(float seconds) implements GeneEffect {
		public static final MapCodec<BlastShieldStop> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("seconds", 5.0F).forGetter(BlastShieldStop::seconds)
		).apply(instance, BlastShieldStop::new));

		@Override
		public String type() {
			return "blast_shield_stop";
		}
	}

	/**
	 * After each blast of the mob, the blast sets up to this many more blocks on fire, at random places in and next to
	 * its radius. The fire goes only in air, on a block with a full top. It is a normal fire, so it can spread. It
	 * obeys the {@code mobGriefing} gamerule.
	 */
	record BlastFire(int blocks) implements GeneEffect {
		public static final MapCodec<BlastFire> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 64).optionalFieldOf("blocks", 8).forGetter(BlastFire::blocks)
		).apply(instance, BlastFire::new));

		@Override
		public String type() {
			return "blast_fire";
		}
	}

	/**
	 * With each shot of a large fireball, the mob also shoots this many small fireballs in a fan, as a blaze shoots
	 * them. The fan has its center on the direction of the large fireball, and the angle is between two small
	 * fireballs.
	 */
	record SmallFireballFan(int count, float angle) implements GeneEffect {
		public static final MapCodec<SmallFireballFan> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 9).optionalFieldOf("count", 3).forGetter(SmallFireballFan::count),
				Codec.floatRange(0.0F, 90.0F).optionalFieldOf("angle", 15.0F).forGetter(SmallFireballFan::angle)
		).apply(instance, SmallFireballFan::new));

		@Override
		public String type() {
			return "small_fireball_fan";
		}
	}

	/**
	 * A player cannot hit the large fireballs of the mob back. The player can hit a fireball, but it does not turn.
	 */
	record HardFireball() implements GeneEffect {
		public static final MapCodec<HardFireball> CODEC = MapCodec.unit(new HardFireball());

		@Override
		public String type() {
			return "hard_fireball";
		}
	}

	/**
	 * While the ghast has a target, each place that it floats to is at least this many blocks above the target. A
	 * vanilla ghast floats to random places near it, and it picks only targets in 4 blocks of its own height. A blaze
	 * rises to this many blocks more than vanilla above its target.
	 */
	record FloatHeight(float blocks) implements GeneEffect {
		public static final MapCodec<FloatHeight> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 32.0F).optionalFieldOf("blocks", 4.0F).forGetter(FloatHeight::blocks)
		).apply(instance, FloatHeight::new));

		@Override
		public String type() {
			return "float_height";
		}
	}

	/**
	 * A fireball that a player hits back at the ghast, and its blast, do the normal damage of the fireball times the
	 * multiplier. A vanilla ghast takes 1000 damage from them, so each of them kills it.
	 */
	record ReturnWard(float multiplier) implements GeneEffect {
		public static final MapCodec<ReturnWard> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("multiplier", 0.5F).forGetter(ReturnWard::multiplier)
		).apply(instance, ReturnWard::new));

		@Override
		public String type() {
			return "return_ward";
		}
	}

	/**
	 * A blaze shoots this many more small fireballs in each burst. The vanilla blaze shoots 3. More than one effect
	 * adds up.
	 */
	record BurstCount(int extra) implements GeneEffect {
		public static final MapCodec<BurstCount> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(-2, 16).fieldOf("extra").forGetter(BurstCount::extra)
		).apply(instance, BurstCount::new));

		@Override
		public String type() {
			return "burst_count";
		}
	}

	/**
	 * A blaze shoots each burst in a fan. The first fireball of a burst goes to one side, the last one to the other
	 * side, and the angle is the full width of the fan. The vanilla spread of each fireball stays.
	 */
	record BurstFan(float angle) implements GeneEffect {
		public static final MapCodec<BurstFan> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 180.0F).optionalFieldOf("angle", 30.0F).forGetter(BurstFan::angle)
		).apply(instance, BurstFan::new));

		@Override
		public String type() {
			return "burst_fan";
		}
	}

	/**
	 * Multiplies the speed of the fireballs that the mob shoots: the small fireballs of a blaze, the large fireballs
	 * of a ghast, and the wind charges of a breeze. More than one effect multiplies together.
	 */
	record FireballSpeed(float multiplier) implements GeneEffect {
		public static final MapCodec<FireballSpeed> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).fieldOf("multiplier").forGetter(FireballSpeed::multiplier)
		).apply(instance, FireballSpeed::new));

		@Override
		public String type() {
			return "fireball_speed";
		}
	}

	/**
	 * Adds this many seconds to the fire of the small fireballs of the mob. The vanilla small fireball sets its target
	 * on fire for 5 seconds. A negative number makes the fire shorter. More than one effect adds up.
	 */
	record FireballFireTime(float seconds) implements GeneEffect {
		public static final MapCodec<FireballFireTime> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(-60.0F, 60.0F).fieldOf("seconds").forGetter(FireballFireTime::seconds)
		).apply(instance, FireballFireTime::new));

		@Override
		public String type() {
			return "fireball_fire_time";
		}
	}

	/**
	 * Each small fireball of the mob makes a blast of this power where it hits. The blast breaks no blocks and starts
	 * no fire. The largest power counts.
	 */
	record FireballBlast(float power) implements GeneEffect {
		public static final MapCodec<FireballBlast> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 4.0F).optionalFieldOf("power", 0.5F).forGetter(FireballBlast::power)
		).apply(instance, FireballBlast::new));

		@Override
		public String type() {
			return "fireball_blast";
		}
	}

	/**
	 * Each small fireball of the mob leaves a cloud where it hits. The cloud stays for {@code cloud_seconds}, and it
	 * gives the effect for {@code seconds} to the entities in it.
	 */
	record FireballCloud(Holder<MobEffect> effect, float seconds, int amplifier, float cloudSeconds, float radius)
			implements GeneEffect {
		public static final MapCodec<FireballCloud> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(FireballCloud::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(FireballCloud::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(FireballCloud::amplifier),
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("cloud_seconds", 3.0F).forGetter(FireballCloud::cloudSeconds),
				Codec.floatRange(0.5F, 16.0F).optionalFieldOf("radius", 2.0F).forGetter(FireballCloud::radius)
		).apply(instance, FireballCloud::new));

		@Override
		public String type() {
			return "fireball_cloud";
		}
	}

	/**
	 * Each tick, the fireballs of the mob turn to the target of the mob, at most this many degrees. So a player can
	 * still step aside from a fireball. The largest number counts.
	 */
	record SeekerFireballs(float degrees) implements GeneEffect {
		public static final MapCodec<SeekerFireballs> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 90.0F).optionalFieldOf("degrees", 5.0F).forGetter(SeekerFireballs::degrees)
		).apply(instance, SeekerFireballs::new));

		@Override
		public String type() {
			return "seeker_fireballs";
		}
	}

	/**
	 * While the mob has a target, it shoots this many small fireballs in a level ring, one time in each cooldown. The
	 * fireballs go out at the same angle from each other, and each one does the normal damage.
	 */
	record FireballRing(int count, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<FireballRing> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(2, 32).optionalFieldOf("count", 8).forGetter(FireballRing::count),
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(FireballRing::cooldownSeconds)
		).apply(instance, FireballRing::new));

		@Override
		public String type() {
			return "fireball_ring";
		}
	}

	/**
	 * While the target of the mob burns, it takes this many times the damage from each source. The mob must be in 32
	 * blocks of its target. The largest multiplier counts.
	 */
	record BurnPain(float multiplier) implements GeneEffect {
		public static final MapCodec<BurnPain> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(BurnPain::multiplier)
		).apply(instance, BurnPain::new));

		@Override
		public String type() {
			return "burn_pain";
		}
	}

	/**
	 * Each second that the target of the mob burns in the radius, the mob heals this much health.
	 */
	record FireFeed(float amount, float radius) implements GeneEffect {
		public static final MapCodec<FireFeed> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("amount", 1.0F).forGetter(FireFeed::amount),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 8.0F).forGetter(FireFeed::radius)
		).apply(instance, FireFeed::new));

		@Override
		public String type() {
			return "fire_feed";
		}
	}

	/**
	 * A blaze rises to this many blocks above the top of the nearest mob of the list in the radius, so that the mob
	 * cannot reach it. Sky Guard uses the golems.
	 */
	record KeepAbove(HolderSet<EntityType<?>> mobs, float blocks, float radius) implements GeneEffect {
		public static final MapCodec<KeepAbove> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(KeepAbove::mobs),
				Codec.floatRange(0.0F, 32.0F).optionalFieldOf("blocks", 4.0F).forGetter(KeepAbove::blocks),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(KeepAbove::radius)
		).apply(instance, KeepAbove::new));

		@Override
		public String type() {
			return "keep_above";
		}
	}

	/**
	 * One time in each cooldown, the mob dives at its target, if the target is in the range and lower than the mob.
	 * For 3 seconds after a dive, each melee hit of the mob does {@code damage} more.
	 */
	record Dive(float cooldownSeconds, float damage, float range, float speed) implements GeneEffect {
		public static final MapCodec<Dive> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(Dive::cooldownSeconds),
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 4.0F).forGetter(Dive::damage),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 12.0F).forGetter(Dive::range),
				Codec.floatRange(0.1F, 4.0F).optionalFieldOf("speed", 1.0F).forGetter(Dive::speed)
		).apply(instance, Dive::new));

		@Override
		public String type() {
			return "dive";
		}
	}

	/**
	 * When something hurts the mob under the threshold of its maximum health, the mob flees from its target for this
	 * many seconds, one time in each cooldown. While it flees, it moves away from its target, and its speed and its
	 * flying speed are this many times as high.
	 */
	record Flee(float threshold, float seconds, float speed, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<Flee> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("threshold", 0.3F).forGetter(Flee::threshold),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("seconds", 4.0F).forGetter(Flee::seconds),
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("speed", 1.5F).forGetter(Flee::speed),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("cooldown_seconds", 30.0F).forGetter(Flee::cooldownSeconds)
		).apply(instance, Flee::new));

		@Override
		public String type() {
			return "flee";
		}
	}

	/**
	 * Multiplies the damage that a snowball does to the mob. A snowball does 3 damage to a vanilla blaze. More than
	 * one effect multiplies together.
	 */
	record SnowballDamageTaken(float multiplier) implements GeneEffect {
		public static final MapCodec<SnowballDamageTaken> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("multiplier").forGetter(SnowballDamageTaken::multiplier)
		).apply(instance, SnowballDamageTaken::new));

		@Override
		public String type() {
			return "snowball_damage_taken";
		}
	}

	/**
	 * Each second, the water source blocks in the radius of the mob turn to steam: they become air. It obeys the
	 * {@code mobGriefing} gamerule.
	 */
	record BoilOff(float radius) implements GeneEffect {
		public static final MapCodec<BoilOff> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 8.0F).optionalFieldOf("radius", 2.0F).forGetter(BoilOff::radius)
		).apply(instance, BoilOff::new));

		@Override
		public String type() {
			return "boil_off";
		}
	}

	/**
	 * When something hurts the mob, it pushes the other mobs and the players in the radius away from it. The push has
	 * this strength in blocks per tick away from the mob, and a part of it goes up. With {@code melee_only}, only a
	 * melee hit counts: the hit of a mob or a player, not of a projectile. With {@code attacker_only}, it pushes only
	 * the attacker, if the attacker is in the radius. It pushes only while the health of the mob is under the
	 * threshold of its maximum health. With {@code once}, it pushes one time in the life of the mob. It is saved with
	 * the mob.
	 */
	record PushOnHurt(float radius, float strength, boolean meleeOnly, boolean attackerOnly, float threshold, boolean once)
			implements GeneEffect {
		public static final MapCodec<PushOnHurt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 16.0F).optionalFieldOf("radius", 3.0F).forGetter(PushOnHurt::radius),
				Codec.floatRange(0.1F, 5.0F).optionalFieldOf("strength", 1.2F).forGetter(PushOnHurt::strength),
				Codec.BOOL.optionalFieldOf("melee_only", false).forGetter(PushOnHurt::meleeOnly),
				Codec.BOOL.optionalFieldOf("attacker_only", false).forGetter(PushOnHurt::attackerOnly),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("threshold", 1.0F).forGetter(PushOnHurt::threshold),
				Codec.BOOL.optionalFieldOf("once", false).forGetter(PushOnHurt::once)
		).apply(instance, PushOnHurt::new));

		public PushOnHurt(float radius, float strength) {
			this(radius, strength, false, false, 1.0F, false);
		}

		@Override
		public String type() {
			return "push_on_hurt";
		}
	}

	/**
	 * Multiplies the push of the blasts of the wind charges of the mob. With {@code targets}, only the push of the mobs
	 * of the list changes. More than one effect multiplies together.
	 */
	record WindPush(float multiplier, Optional<HolderSet<EntityType<?>>> targets) implements GeneEffect {
		public static final MapCodec<WindPush> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(WindPush::multiplier),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("targets").forGetter(WindPush::targets)
		).apply(instance, WindPush::new));

		@Override
		public String type() {
			return "wind_push";
		}
	}

	/**
	 * The blasts of the wind charges of the mob also throw each living entity that they push up, about this many
	 * blocks high. The largest number counts.
	 */
	record WindLift(float blocks) implements GeneEffect {
		public static final MapCodec<WindLift> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("blocks", 4.0F).forGetter(WindLift::blocks)
		).apply(instance, WindLift::new));

		@Override
		public String type() {
			return "wind_lift";
		}
	}

	/**
	 * The wind charges of the mob do this much more damage to the entity that they hit. The wind charge of a vanilla
	 * breeze does 1 damage. More than one effect adds up.
	 */
	record WindChargeDamage(float extra) implements GeneEffect {
		public static final MapCodec<WindChargeDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(-1.0F, 100.0F).fieldOf("extra").forGetter(WindChargeDamage::extra)
		).apply(instance, WindChargeDamage::new));

		@Override
		public String type() {
			return "wind_charge_damage";
		}
	}

	/**
	 * At the top of each long jump, a breeze shoots a wind charge at its target, as its normal shot.
	 */
	record JumpShot() implements GeneEffect {
		public static final MapCodec<JumpShot> CODEC = MapCodec.unit(new JumpShot());

		@Override
		public String type() {
			return "jump_shot";
		}
	}

	/**
	 * Each hit that the mob takes makes it shoot more often: the throw rate rises by {@code per_hit} for each hit, up
	 * to {@code max}. The hits count while each new hit comes in {@code seconds} of the last one. A new hit starts the
	 * time again.
	 */
	record SpinUp(float perHit, float max, float seconds) implements GeneEffect {
		public static final MapCodec<SpinUp> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("per_hit", 0.1F).forGetter(SpinUp::perHit),
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("max", 0.4F).forGetter(SpinUp::max),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("seconds", 10.0F).forGetter(SpinUp::seconds)
		).apply(instance, SpinUp::new));

		@Override
		public String type() {
			return "spin_up";
		}
	}

	/**
	 * One time in each cooldown, a breeze shoots a wind charge at each player in the radius that it sees. Players in
	 * creative mode and spectators do not count.
	 */
	record ChargeEachPlayer(float radius, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<ChargeEachPlayer> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(ChargeEachPlayer::radius),
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(ChargeEachPlayer::cooldownSeconds)
		).apply(instance, ChargeEachPlayer::new));

		@Override
		public String type() {
			return "charge_each_player";
		}
	}

	/**
	 * One time in each cooldown, lightning hits the nearest player in the radius that is under an open sky. It does
	 * the vanilla damage of lightning. Players in creative mode and spectators do not count.
	 */
	record LightningCall(float radius, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<LightningCall> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(LightningCall::radius),
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("cooldown_seconds", 30.0F).forGetter(LightningCall::cooldownSeconds)
		).apply(instance, LightningCall::new));

		@Override
		public String type() {
			return "lightning_call";
		}
	}

	/**
	 * One time in the life of the mob, when something hurts it under the threshold of its maximum health, it jumps far
	 * away from the attacker. The jump has this speed along the ground, and half of it up. It is saved with the mob.
	 */
	record EscapeJump(float threshold, float speed) implements GeneEffect {
		public static final MapCodec<EscapeJump> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("threshold", 0.3F).forGetter(EscapeJump::threshold),
				Codec.floatRange(0.1F, 5.0F).optionalFieldOf("speed", 1.2F).forGetter(EscapeJump::speed)
		).apply(instance, EscapeJump::new));

		@Override
		public String type() {
			return "escape_jump";
		}
	}

	/**
	 * Each small fireball of the mob sets fire to the blocks in the radius round the place where it hits. The fire
	 * goes only in air, on a block with a full top. It obeys the {@code mobGriefing} gamerule.
	 */
	record FireballFireSpread(int radius) implements GeneEffect {
		public static final MapCodec<FireballFireSpread> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 4).optionalFieldOf("radius", 1).forGetter(FireballFireSpread::radius)
		).apply(instance, FireballFireSpread::new));

		@Override
		public String type() {
			return "fireball_fire_spread";
		}
	}

	/**
	 * While a breeze is in a long jump in water or in lava, the liquid does not slow it. The jump moves as in air, so
	 * it has its full distance and height. The rest after the jump is the same as on land.
	 */
	record SwimHop() implements GeneEffect {
		public static final MapCodec<SwimHop> CODEC = MapCodec.unit(new SwimHop());

		@Override
		public String type() {
			return "swim_hop";
		}
	}

	/**
	 * A projectile that the mob sends back flies straight at its shooter, at the speed that it had before, and does
	 * this many times its damage. A vanilla breeze sends projectiles back at half their speed, in about the reverse
	 * direction. The largest multiplier counts.
	 */
	record Rebound(float damageMultiplier) implements GeneEffect {
		public static final MapCodec<Rebound> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("damage_multiplier", 2.0F).forGetter(Rebound::damageMultiplier)
		).apply(instance, Rebound::new));

		@Override
		public String type() {
			return "rebound";
		}
	}

	/**
	 * Multiplies the damage of the laser of a guardian while the state is true. The laser hit has two parts: the
	 * magic damage and the attack damage of the guardian. The multiplier acts on both. More than one effect multiplies
	 * together.
	 */
	record LaserDamage(float multiplier, When when) implements GeneEffect {
		public static final MapCodec<LaserDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(LaserDamage::multiplier),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(LaserDamage::when)
		).apply(instance, LaserDamage::new));

		@Override
		public String type() {
			return "laser_damage";
		}
	}

	/**
	 * Multiplies the speed of the charge of the laser of a guardian. The vanilla charge takes 80 ticks, and a speed of
	 * 1.3 takes about 61 ticks. More than one effect multiplies together.
	 */
	record LaserCharge(float speed) implements GeneEffect {
		public static final MapCodec<LaserCharge> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).fieldOf("speed").forGetter(LaserCharge::speed)
		).apply(instance, LaserCharge::new));

		@Override
		public String type() {
			return "laser_charge";
		}
	}

	/**
	 * After the guardian kills a player, its next laser charges at once: it fires one tick after the lock.
	 */
	record ChargeAfterKill() implements GeneEffect {
		public static final MapCodec<ChargeAfterKill> CODEC = MapCodec.unit(new ChargeAfterKill());

		@Override
		public String type() {
			return "charge_after_kill";
		}
	}

	/**
	 * When the laser of a guardian fires, it also hits the nearest second target in the radius of the first one, with
	 * this part of the damage. The second target is one that a vanilla guardian attacks: a player, a squid, or an
	 * axolotl. The guardian must see it, and it must be farther than 3 blocks from the guardian.
	 */
	record LaserSplit(float radius, float damageFraction) implements GeneEffect {
		public static final MapCodec<LaserSplit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("radius", 8.0F).forGetter(LaserSplit::radius),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("damage_fraction", 0.5F).forGetter(LaserSplit::damageFraction)
		).apply(instance, LaserSplit::new));

		@Override
		public String type() {
			return "laser_split";
		}
	}

	/**
	 * The laser of a guardian keeps its lock and its charge while the target is out of sight for this many seconds
	 * or less. A vanilla guardian loses its target at once when it does not see it.
	 */
	record LaserLock(float seconds) implements GeneEffect {
		public static final MapCodec<LaserLock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 60.0F).optionalFieldOf("seconds", 1.0F).forGetter(LaserLock::seconds)
		).apply(instance, LaserLock::new));

		@Override
		public String type() {
			return "laser_lock";
		}
	}

	/**
	 * While the laser of a guardian charges, its target takes this much magic damage one time in each interval. The
	 * laser genes do not act on this damage.
	 */
	record ChargeDamage(float damage, float intervalSeconds) implements GeneEffect {
		public static final MapCodec<ChargeDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 1.0F).forGetter(ChargeDamage::damage),
				Codec.floatRange(0.05F, 60.0F).optionalFieldOf("interval_seconds", 1.0F).forGetter(ChargeDamage::intervalSeconds)
		).apply(instance, ChargeDamage::new));

		@Override
		public String type() {
			return "charge_damage";
		}
	}

	/**
	 * The spikes of a guardian do this much more damage to an attacker that hits it while the spikes are out. The
	 * vanilla spikes do 2 damage. More than one effect adds up.
	 */
	record SpikeDamage(float extra) implements GeneEffect {
		public static final MapCodec<SpikeDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(-2.0F, 100.0F).fieldOf("extra").forGetter(SpikeDamage::extra)
		).apply(instance, SpikeDamage::new));

		@Override
		public String type() {
			return "spike_damage";
		}
	}

	/**
	 * Each attacker that the spikes of a guardian hurt gets the status effect.
	 */
	record SpikeEffect(Holder<MobEffect> effect, float seconds, int amplifier) implements GeneEffect {
		public static final MapCodec<SpikeEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(SpikeEffect::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(SpikeEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(SpikeEffect::amplifier)
		).apply(instance, SpikeEffect::new));

		@Override
		public String type() {
			return "spike_effect";
		}
	}

	/**
	 * While the mob is on land, it hops to the nearest water in the radius, one time each second. A vanilla guardian
	 * on land hops in a random direction.
	 */
	record ShoreHop(float radius) implements GeneEffect {
		public static final MapCodec<ShoreHop> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 16.0F).optionalFieldOf("radius", 8.0F).forGetter(ShoreHop::radius)
		).apply(instance, ShoreHop::new));

		@Override
		public String type() {
			return "shore_hop";
		}
	}

	/**
	 * One time in each cooldown, the mob rams its target, if the target is in the range. It darts at the target with
	 * the speed, and when it touches the target in 2 seconds, the target takes the damage and moves back a little.
	 */
	record Ram(float damage, float cooldownSeconds, float range, float speed) implements GeneEffect {
		public static final MapCodec<Ram> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 4.0F).forGetter(Ram::damage),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 5.0F).forGetter(Ram::cooldownSeconds),
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("range", 8.0F).forGetter(Ram::range),
				Codec.floatRange(0.1F, 4.0F).optionalFieldOf("speed", 0.8F).forGetter(Ram::speed)
		).apply(instance, Ram::new));

		@Override
		public String type() {
			return "ram";
		}
	}

	/**
	 * A guardian keeps its laser on a target in the radius, and when the target is in the radius, the laser fires at
	 * once with its full damage. A vanilla guardian stops its laser when the target comes in 3 blocks. The target
	 * goal still picks only targets farther than 3 blocks, as in vanilla.
	 */
	record CloseSnap(float radius) implements GeneEffect {
		public static final MapCodec<CloseSnap> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 16.0F).optionalFieldOf("radius", 3.0F).forGetter(CloseSnap::radius)
		).apply(instance, CloseSnap::new));

		@Override
		public String type() {
			return "close_snap";
		}
	}

	/**
	 * Gives effects to each mob that rides the mob, as if the rider carried them. A player that rides the mob does not
	 * get them. Only the effects that change damage and the translucent effect can go in the list.
	 */
	record Riders(List<GeneEffect> effects) implements GeneEffect {
		/**
		 * The types of effects that a rider can get from its mount.
		 */
		public static final java.util.Set<String> ALLOWED = java.util.Set.of("damage_taken", "damage_taken_when",
				"damage_from", "damage_to", "damage_dealt_when", "smite_resist", "translucent");

		public static final MapCodec<Riders> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.lazyInitialized(() -> GeneEffect.CODEC).validate(effect -> ALLOWED.contains(effect.type())
								? DataResult.success(effect)
								: DataResult.error(() -> "A rider cannot get the effect type " + effect.type()))
						.listOf(1, 16).fieldOf("effects").forGetter(Riders::effects)
		).apply(instance, Riders::new));

		@Override
		public String type() {
			return "riders";
		}
	}

	/**
	 * When a mob that rides the mob is under the health threshold, the rider heals the health at once, and with
	 * {@code effect} it gets the status effect. It acts one time in each cooldown for each rider. A player that rides
	 * the mob does not get it. The undead ignore Regeneration, so a mount of undead riders heals them at once. Rider
	 * Bond: 4 health.
	 */
	record RiderEffectWhenWounded(Optional<Holder<MobEffect>> effect, float seconds, int amplifier, float heal,
			float threshold, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<RiderEffectWhenWounded> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.optionalFieldOf("effect").forGetter(RiderEffectWhenWounded::effect),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("seconds", 5.0F).forGetter(RiderEffectWhenWounded::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(RiderEffectWhenWounded::amplifier),
				Codec.floatRange(0.0F, 1024.0F).optionalFieldOf("heal", 0.0F).forGetter(RiderEffectWhenWounded::heal),
				Codec.floatRange(0.01F, 1.0F).optionalFieldOf("threshold", 0.5F).forGetter(RiderEffectWhenWounded::threshold),
				Codec.floatRange(0.0F, 3600.0F).optionalFieldOf("cooldown_seconds", 30.0F)
						.forGetter(RiderEffectWhenWounded::cooldownSeconds)
		).apply(instance, RiderEffectWhenWounded::new));

		@Override
		public String type() {
			return "rider_effect_when_wounded";
		}
	}

	/**
	 * When a melee hit hurts the mob, the mob kicks the attacker: the attacker takes the damage and moves back. The
	 * kick is a hit of the mob. It also acts when no mob rides the mob. With more than one kick, the largest damage
	 * counts. The other kick effects change the kick, and without a kick they do nothing. With {@code behind}, the kick
	 * acts only on a hit from behind. With {@code mobs_only}, it does not kick a player. Kickers: 2, 3, 4 at mobs. Hind
	 * Kick: 4 from behind.
	 */
	record Kick(float damage, float push, boolean behind, boolean mobsOnly) implements GeneEffect {
		public static final MapCodec<Kick> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 4.0F).forGetter(Kick::damage),
				Codec.floatRange(0.0F, 4.0F).optionalFieldOf("push", 0.6F).forGetter(Kick::push),
				Codec.BOOL.optionalFieldOf("behind", false).forGetter(Kick::behind),
				Codec.BOOL.optionalFieldOf("mobs_only", false).forGetter(Kick::mobsOnly)
		).apply(instance, Kick::new));

		public Kick(float damage, float push) {
			this(damage, push, false, false);
		}

		@Override
		public String type() {
			return "kick";
		}
	}

	/**
	 * Changes the damage of the kick: it adds the extra damage, then it multiplies the damage. With {@code targets},
	 * it acts only on a target of these types. Hard Kick: 2 extra. Golem Kick: two times the damage to golems.
	 */
	record KickDamage(float extra, float multiplier, Optional<TagKey<EntityType<?>>> targets) implements GeneEffect {
		public static final MapCodec<KickDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("extra", 0.0F).forGetter(KickDamage::extra),
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("multiplier", 1.0F).forGetter(KickDamage::multiplier),
				TagKey.hashedCodec(Registries.ENTITY_TYPE).optionalFieldOf("targets").forGetter(KickDamage::targets)
		).apply(instance, KickDamage::new));

		@Override
		public String type() {
			return "kick_damage";
		}
	}

	/**
	 * Each target of the kick gets the status effect. Sand Spray: Blindness.
	 */
	record KickEffect(Holder<MobEffect> effect, float seconds, int amplifier) implements GeneEffect {
		public static final MapCodec<KickEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(KickEffect::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(KickEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(KickEffect::amplifier)
		).apply(instance, KickEffect::new));

		@Override
		public String type() {
			return "kick_effect";
		}
	}

	/**
	 * The kick stops the shield of each target that holds a shield up, for the seconds, before the kick hits.
	 */
	record KickShieldStop(float seconds) implements GeneEffect {
		public static final MapCodec<KickShieldStop> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 60.0F).optionalFieldOf("seconds", 4.0F).forGetter(KickShieldStop::seconds)
		).apply(instance, KickShieldStop::new));

		@Override
		public String type() {
			return "kick_shield_stop";
		}
	}

	/**
	 * Multiplies the push of the kick. Sand Shove: 2.
	 */
	record KickPush(float multiplier) implements GeneEffect {
		public static final MapCodec<KickPush> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("multiplier", 2.0F).forGetter(KickPush::multiplier)
		).apply(instance, KickPush::new));

		@Override
		public String type() {
			return "kick_push";
		}
	}

	/**
	 * The kick also hits the other mobs and players in the radius of the mob. The riders of the mob are safe.
	 */
	record KickArea(float radius) implements GeneEffect {
		public static final MapCodec<KickArea> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 16.0F).optionalFieldOf("radius", 2.0F).forGetter(KickArea::radius)
		).apply(instance, KickArea::new));

		@Override
		public String type() {
			return "kick_area";
		}
	}

	/**
	 * A camel dashes at the target of the mob that rides it, one time in each interval, when the target is in the
	 * range. A vanilla camel dashes only when the player that rides it jumps. With more than one mount dash, the
	 * shortest interval counts.
	 */
	record MountDash(float intervalSeconds, float range) implements GeneEffect {
		public static final MapCodec<MountDash> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 12.0F).forGetter(MountDash::intervalSeconds),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 16.0F).forGetter(MountDash::range)
		).apply(instance, MountDash::new));

		@Override
		public String type() {
			return "mount_dash";
		}
	}

	/**
	 * The mount dash comes more often: the interval is divided by the multiplier. Quick Dash: 1.5.
	 */
	record DashRate(float multiplier) implements GeneEffect {
		public static final MapCodec<DashRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("multiplier", 1.5F).forGetter(DashRate::multiplier)
		).apply(instance, DashRate::new));

		@Override
		public String type() {
			return "dash_rate";
		}
	}

	/**
	 * Each dash goes farther while the state is true: its push along the ground is multiplied. It acts on the dash of a
	 * player that rides the camel too, and on the dash of a nautilus. Siphoners of the nautilus: 1.15, 1.2, and 1.3. Long Dash: 2. Far Dash: 1.3. Dune Stride: 1.5 on sand.
	 */
	record DashLength(float multiplier, When when) implements GeneEffect {
		public static final MapCodec<DashLength> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("multiplier", 2.0F).forGetter(DashLength::multiplier),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(DashLength::when)
		).apply(instance, DashLength::new));

		public DashLength(float multiplier) {
			this(multiplier, When.ALWAYS);
		}

		@Override
		public String type() {
			return "dash_length";
		}
	}

	/**
	 * Each dash of a camel leaps higher: the top of the dash is the blocks higher than the top of a vanilla dash. The
	 * camel takes no fall damage in the 5 seconds after a dash. It acts on each dash, also on the dash of a player that
	 * rides it. Sand Leap: 2.
	 */
	record DashLeap(float height) implements GeneEffect {
		public static final MapCodec<DashLeap> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 16.0F).optionalFieldOf("height", 2.0F).forGetter(DashLeap::height)
		).apply(instance, DashLeap::new));

		@Override
		public String type() {
			return "dash_leap";
		}
	}

	/**
	 * In the first second of each dash of a camel, the mobs and players that it touches take the damage, one time in
	 * each dash. With {@code hostile_only}, only hostile mobs take it. With a push, they fly back. Its riders are safe.
	 * It acts on each dash, also on the dash of a player that rides it. Ram Dash: 4. Dash Kick: 3 to hostile mobs, push
	 * 0.5.
	 */
	record DashHit(float damage, boolean hostileOnly, float push) implements GeneEffect {
		public static final MapCodec<DashHit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 4.0F).forGetter(DashHit::damage),
				Codec.BOOL.optionalFieldOf("hostile_only", false).forGetter(DashHit::hostileOnly),
				Codec.floatRange(0.0F, 5.0F).optionalFieldOf("push", 0.0F).forGetter(DashHit::push)
		).apply(instance, DashHit::new));

		public DashHit(float damage) {
			this(damage, false, 0.0F);
		}

		@Override
		public String type() {
			return "dash_hit";
		}
	}

	/**
	 * Each dash of a camel raises a dust cloud where it starts: the mobs and players in the radius get the status
	 * effect. The camel and its riders do not get it. It acts on each dash, also on the dash of a player that rides it.
	 * Dust Dash: Blindness for 2 seconds.
	 */
	record DashCloud(Holder<MobEffect> effect, float seconds, int amplifier, float radius) implements GeneEffect {
		public static final MapCodec<DashCloud> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(DashCloud::effect),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("seconds", 2.0F).forGetter(DashCloud::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(DashCloud::amplifier),
				Codec.floatRange(0.5F, 16.0F).optionalFieldOf("radius", 3.0F).forGetter(DashCloud::radius)
		).apply(instance, DashCloud::new));

		@Override
		public String type() {
			return "dash_cloud";
		}
	}

	/**
	 * After each dash of a camel, the next melee hit of each mob that rides it does more damage, if it comes in the
	 * seconds. It acts on each dash, also on the dash of a player that rides it, but a player rider does not get it.
	 * Spear Charge: 1.5.
	 */
	record DashStrike(float multiplier, float seconds) implements GeneEffect {
		public static final MapCodec<DashStrike> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("multiplier", 1.5F).forGetter(DashStrike::multiplier),
				Codec.floatRange(0.05F, 60.0F).optionalFieldOf("seconds", 5.0F).forGetter(DashStrike::seconds)
		).apply(instance, DashStrike::new));

		@Override
		public String type() {
			return "dash_strike";
		}
	}

	/**
	 * One time in each interval, the mob spits a llama spit at the target of the mob that rides it, if the target is in
	 * the range and in sight. The spit does the damage, and with {@code effect}, it gives the status effect. A vanilla
	 * llama spit does 1 damage. Sand Spit: 2 damage and Slowness for 2 seconds.
	 */
	record RiderTargetSpit(float intervalSeconds, float damage, float range, Optional<Holder<MobEffect>> effect,
			float seconds, int amplifier) implements GeneEffect {
		public static final MapCodec<RiderTargetSpit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 6.0F).forGetter(RiderTargetSpit::intervalSeconds),
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 2.0F).forGetter(RiderTargetSpit::damage),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 16.0F).forGetter(RiderTargetSpit::range),
				MobEffect.CODEC.optionalFieldOf("effect").forGetter(RiderTargetSpit::effect),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("seconds", 2.0F).forGetter(RiderTargetSpit::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(RiderTargetSpit::amplifier)
		).apply(instance, RiderTargetSpit::new));

		@Override
		public String type() {
			return "rider_target_spit";
		}
	}

	/**
	 * A mob with the vanilla charge attack, such as a zombie nautilus, charges at the target of the mob that rides it,
	 * in water and on land, when the target is in the range. A vanilla zombie nautilus charges only at a pufferfish, or
	 * at an entity that hurt it while in water. The charge keeps its vanilla time between charges.
	 */
	record RiderTargetCharge(float range) implements GeneEffect {
		public static final MapCodec<RiderTargetCharge> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("range", 11.0F).forGetter(RiderTargetCharge::range)
		).apply(instance, RiderTargetCharge::new));

		@Override
		public String type() {
			return "rider_target_charge";
		}
	}

	/**
	 * The vanilla charge attack of a nautilus comes more often: the time between charges is divided by the multiplier.
	 * The vanilla time is 80 ticks. It also acts on the ram of a goat, whose vanilla time is 30 to 300 seconds, or 5 to
	 * 15 seconds for a screaming goat. More than one effect multiplies together. Quick Ram: 1.5.
	 */
	record ChargeRate(float multiplier) implements GeneEffect {
		public static final MapCodec<ChargeRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("multiplier", 1.5F).forGetter(ChargeRate::multiplier)
		).apply(instance, ChargeRate::new));

		@Override
		public String type() {
			return "charge_rate";
		}
	}

	/**
	 * Multiplies the push of the vanilla charge attack of a nautilus on its target. It also multiplies the push of the
	 * ram of a goat. More than one effect multiplies together. Tide Charge: 2.
	 */
	record ChargePush(float multiplier) implements GeneEffect {
		public static final MapCodec<ChargePush> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("multiplier", 2.0F).forGetter(ChargePush::multiplier)
		).apply(instance, ChargePush::new));

		@Override
		public String type() {
			return "charge_push";
		}
	}

	/**
	 * Each melee hit of the mob on a target in water takes the seconds of air from the target. A target that breathes
	 * under water loses no air. The charge of a nautilus is a melee hit. Breath Ram: 3.
	 */
	record DrainAir(float seconds) implements GeneEffect {
		public static final MapCodec<DrainAir> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 60.0F).optionalFieldOf("seconds", 3.0F).forGetter(DrainAir::seconds)
		).apply(instance, DrainAir::new));

		@Override
		public String type() {
			return "drain_air";
		}
	}

	/**
	 * After the action, the mob itself gets the status effect. Wake Jet: Speed after a charge. Ink Rush: Speed after
	 * ink. Spur Leap: Speed after a jump.
	 */
	record SelfEffectAfter(Action action, Holder<MobEffect> effect, float seconds, int amplifier) implements GeneEffect {
		public static final MapCodec<SelfEffectAfter> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Action.CODEC.fieldOf("action").forGetter(SelfEffectAfter::action),
				MobEffect.CODEC.fieldOf("effect").forGetter(SelfEffectAfter::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(SelfEffectAfter::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(SelfEffectAfter::amplifier)
		).apply(instance, SelfEffectAfter::new));

		@Override
		public String type() {
			return "self_effect_after";
		}
	}

	/**
	 * An action of a mob after which an effect acts.
	 */
	enum Action implements StringRepresentable {
		/**
		 * Something hurts the mob.
		 */
		HURT,
		/**
		 * The vanilla charge attack of a nautilus ends.
		 */
		CHARGE,
		/**
		 * The mob squirts ink: an effect on hurt with {@code ink} acts.
		 */
		INK,
		/**
		 * A horse jumps, from a player that rides it, from a climb, or from a jump aside.
		 */
		JUMP,
		/**
		 * The mob kills a player.
		 */
		KILL,
		/**
		 * A melee hit of the mob hurts a player.
		 */
		PLAYER_HIT,
		/**
		 * A player looks away from a creaking that the look held still.
		 */
		LOOK_AWAY,
		/**
		 * A bat wakes and stops resting.
		 */
		WAKE;

		public static final Codec<Action> CODEC = StringRepresentable.fromEnum(Action::values);

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	/**
	 * The ink of the mob also gives this status effect to each one that the ink reaches. The ink is an effect on hurt
	 * with {@code ink}. Thick Ink: Slowness for 3 seconds.
	 */
	record InkEffect(Holder<MobEffect> effect, float seconds, int amplifier) implements GeneEffect {
		public static final MapCodec<InkEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(InkEffect::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(InkEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(InkEffect::amplifier)
		).apply(instance, InkEffect::new));

		@Override
		public String type() {
			return "ink_effect";
		}
	}

	/**
	 * Multiplies the player radius of the ink of the mob. More than one effect multiplies together. Wide Ink: 2.
	 */
	record InkReach(float multiplier) implements GeneEffect {
		public static final MapCodec<InkReach> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("multiplier", 2.0F).forGetter(InkReach::multiplier)
		).apply(instance, InkReach::new));

		@Override
		public String type() {
			return "ink_reach";
		}
	}

	/**
	 * The ink of the mob comes more often: its cooldown is divided by the multiplier. More than one effect multiplies
	 * together. Quick Ink: 2.
	 */
	record InkRate(float multiplier) implements GeneEffect {
		public static final MapCodec<InkRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("multiplier", 2.0F).forGetter(InkRate::multiplier)
		).apply(instance, InkRate::new));

		@Override
		public String type() {
			return "ink_rate";
		}
	}

	/**
	 * After something hurts the mob, the clients draw it translucent for the seconds, at each light level. With
	 * {@code damage_types}, only that damage counts. Ink Screen: 4 seconds after a projectile.
	 */
	record TranslucentOnHurt(float seconds, float opacity, Optional<TagKey<DamageType>> damageTypes) implements GeneEffect {
		public static final MapCodec<TranslucentOnHurt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("seconds", 4.0F).forGetter(TranslucentOnHurt::seconds),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("opacity", 0.1F).forGetter(TranslucentOnHurt::opacity),
				TagKey.hashedCodec(Registries.DAMAGE_TYPE).optionalFieldOf("damage_types").forGetter(TranslucentOnHurt::damageTypes)
		).apply(instance, TranslucentOnHurt::new));

		@Override
		public String type() {
			return "translucent_on_hurt";
		}
	}

	/**
	 * Multiplies the push of the mob in water. The vanilla push in water of most mobs, such as a skeleton horse, does
	 * not use the movement speed, so a movement speed gene does not change it. More than one effect multiplies
	 * together. Tidestriders: 1.3.
	 */
	record SwimSpeed(float multiplier) implements GeneEffect {
		public static final MapCodec<SwimSpeed> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(SwimSpeed::multiplier)
		).apply(instance, SwimSpeed::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new SwimSpeed((float) (1.0 + (multiplier - 1.0) * factor));
		}

		@Override
		public String type() {
			return "swim_speed";
		}
	}

	/**
	 * The trap of a skeleton horse opens when a player comes in the range. The vanilla range is 10 blocks. With more
	 * than one effect, the largest range counts. Wide Trap: 20.
	 */
	record TrapRange(float range) implements GeneEffect {
		public static final MapCodec<TrapRange> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 20.0F).forGetter(TrapRange::range)
		).apply(instance, TrapRange::new));

		@Override
		public String type() {
			return "trap_range";
		}
	}

	/**
	 * Multiplies the time before a skeleton horse trap that no player finds goes away. The vanilla time is 15 minutes.
	 * More than one effect multiplies together. Long Wait: 2.
	 */
	record TrapLife(float multiplier) implements GeneEffect {
		public static final MapCodec<TrapLife> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("multiplier", 2.0F).forGetter(TrapLife::multiplier)
		).apply(instance, TrapLife::new));

		@Override
		public String type() {
			return "trap_life";
		}
	}

	/**
	 * When the trap of a skeleton horse opens, more horsemen appear: skeleton horses with skeleton riders, as the
	 * vanilla trap makes three. They get genes as new mobs. More than one effect adds up. Thunderhooves: 1 or 2.
	 */
	record TrapHorsemen(int extra) implements GeneEffect {
		public static final MapCodec<TrapHorsemen> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(0, 8).optionalFieldOf("extra", 1).forGetter(TrapHorsemen::extra)
		).apply(instance, TrapHorsemen::new));

		@Override
		public String type() {
			return "trap_horsemen";
		}
	}

	/**
	 * When the trap of a skeleton horse opens, each horse of the trap gets the status effect. Speed on a skeleton rider
	 * does not change the speed of its horse, so the horses get it. Charged Riders: Speed for 10 seconds.
	 */
	record TrapEffect(Holder<MobEffect> effect, float seconds, int amplifier) implements GeneEffect {
		public static final MapCodec<TrapEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(TrapEffect::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(TrapEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(TrapEffect::amplifier)
		).apply(instance, TrapEffect::new));

		@Override
		public String type() {
			return "trap_effect";
		}
	}

	/**
	 * When the trap of a skeleton horse opens, a real lightning bolt strikes the distance past the nearest player, on
	 * the far side from the trap, so that it does not hit the horsemen. The vanilla trap lightning does no damage.
	 * Storm Herald: 3 blocks.
	 */
	record TrapLightning(float distance) implements GeneEffect {
		public static final MapCodec<TrapLightning> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 16.0F).optionalFieldOf("distance", 3.0F).forGetter(TrapLightning::distance)
		).apply(instance, TrapLightning::new));

		@Override
		public String type() {
			return "trap_lightning";
		}
	}

	/**
	 * When the mob that rides this horse of a skeleton horse trap dies, the riders of the other horses of the same trap
	 * in the radius do more damage with their projectiles for the seconds. A horse that did not come from a trap does
	 * nothing. The horsemen shoot bows, and Strength does not change the damage of an arrow. Storm Kin: 1.3.
	 */
	record HorsemenRally(float multiplier, float seconds, float radius) implements GeneEffect {
		public static final MapCodec<HorsemenRally> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("multiplier", 1.3F).forGetter(HorsemenRally::multiplier),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("seconds", 10.0F).forGetter(HorsemenRally::seconds),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(HorsemenRally::radius)
		).apply(instance, HorsemenRally::new));

		@Override
		public String type() {
			return "horsemen_rally";
		}
	}

	/**
	 * When something hurts a silverfish, it wakes the hidden silverfish in this many blocks to each side, and in half
	 * as many blocks up and down. A vanilla silverfish wakes them in 10 blocks to each side and 5 up and down. The wake
	 * works as in vanilla: it starts at the nearest blocks, and after each block it can stop. With more than one, the
	 * largest range counts. Wakers tier 3 and Nest Alarm: 20.
	 */
	record WakeRange(int range) implements GeneEffect {
		public static final MapCodec<WakeRange> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 32).optionalFieldOf("range", 10).forGetter(WakeRange::range)
		).apply(instance, WakeRange::new));

		@Override
		public String type() {
			return "wake_range";
		}
	}

	/**
	 * When the mob sees its target player, it wakes the hidden silverfish in this many blocks to each side, and in half
	 * as many blocks up and down, one time in each cooldown. The wake works as the vanilla wake of a hurt silverfish.
	 * Stone Alarm: 8 blocks, one time each 10 seconds.
	 */
	record WakeOnSight(int range, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<WakeOnSight> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 32).optionalFieldOf("range", 8).forGetter(WakeOnSight::range),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(WakeOnSight::cooldownSeconds)
		).apply(instance, WakeOnSight::new));

		@Override
		public String type() {
			return "wake_on_sight";
		}
	}

	/**
	 * When the mob dies, it wakes the hidden silverfish in this many blocks to each side, and in half as many blocks up
	 * and down. It acts on each death, also from a projectile or a blast. The wake works as the vanilla wake of a hurt
	 * silverfish. Death Cry: 10 blocks.
	 */
	record WakeOnDeath(int range) implements GeneEffect {
		public static final MapCodec<WakeOnDeath> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 32).optionalFieldOf("range", 10).forGetter(WakeOnDeath::range)
		).apply(instance, WakeOnDeath::new));

		@Override
		public String type() {
			return "wake_on_death";
		}
	}

	/**
	 * When a hit takes the mob under the threshold of its maximum health, it hides in a stone block next to it, one time
	 * in each cooldown. The block becomes an infested block, as when a vanilla silverfish hides. The silverfish that
	 * comes out of the block has the genes of the mob and full health, and its cooldown goes on from the hide. The
	 * blocks are the blocks that a silverfish can infest. As the vanilla hide, it needs the {@code mobGriefing} game
	 * rule. Lodgers tier 3: 20 seconds.
	 */
	record HideInStone(float threshold, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<HideInStone> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.01F, 1.0F).optionalFieldOf("threshold", 0.5F).forGetter(HideInStone::threshold),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("cooldown_seconds", 30.0F).forGetter(HideInStone::cooldownSeconds)
		).apply(instance, HideInStone::new));

		@Override
		public String type() {
			return "hide_in_stone";
		}
	}

	/**
	 * When the mob hides in a block, in the vanilla way or with a hide gene, this many more silverfish come out of the
	 * block when it breaks. They get genes from the pool, as new mobs. More than one effect adds up. Egg Lodge: 1.
	 */
	record HideBrood(int extra) implements GeneEffect {
		public static final MapCodec<HideBrood> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 8).optionalFieldOf("extra", 1).forGetter(HideBrood::extra)
		).apply(instance, HideBrood::new));

		@Override
		public String type() {
			return "hide_brood";
		}
	}

	/**
	 * When the mob hides in a block, in the vanilla way or with a hide gene, it also infests up to this many blocks next
	 * to that block. They must be blocks that a silverfish can infest. Plain silverfish with genes from the pool come out
	 * of them. It needs the {@code mobGriefing} game rule. Stone Seed: 2.
	 */
	record StoneSeed(int count) implements GeneEffect {
		public static final MapCodec<StoneSeed> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 6).optionalFieldOf("count", 2).forGetter(StoneSeed::count)
		).apply(instance, StoneSeed::new));

		@Override
		public String type() {
			return "stone_seed";
		}
	}

	/**
	 * When the mob finds no path to its target, it gnaws through a block in its way, one block in each interval. It
	 * gnaws only the blocks that a silverfish can infest, and the block drops nothing. The block in its way is the block
	 * in front of it toward the target, or the block above or below it when the target is higher or lower. It needs the
	 * {@code mobGriefing} game rule. Tunnel Gnaw: one block each 2 seconds.
	 */
	record Gnaw(float intervalSeconds) implements GeneEffect {
		public static final MapCodec<Gnaw> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("interval_seconds", 2.0F).forGetter(Gnaw::intervalSeconds)
		).apply(instance, Gnaw::new));

		@Override
		public String type() {
			return "gnaw";
		}
	}

	/**
	 * Each melee hit has this chance to miss the mob. A missed hit does no damage and no knockback. A melee hit is a hit
	 * of a living attacker with no projectile. More than one effect gives each its own chance. Shell Slip: 0.2.
	 */
	record DodgeMelee(float chance) implements GeneEffect {
		public static final MapCodec<DodgeMelee> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(DodgeMelee::chance)
		).apply(instance, DodgeMelee::new));

		@Override
		public String type() {
			return "dodge_melee";
		}
	}

	/**
	 * Multiplies the extra damage that Bane of Arthropods does to the mob. Bane of Arthropods does 2.5 more damage for
	 * each level to a mob in the tag {@code #minecraft:sensitive_to_bane_of_arthropods}, such as a silverfish. With
	 * {@code no_slowness}, the hit of the enchantment also gives the mob no Slowness. Other Slowness still acts. Bane
	 * Plate: {@code 0}, with no Slowness.
	 */
	record BaneResist(float multiplier, boolean noSlowness) implements GeneEffect {
		public static final MapCodec<BaneResist> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("multiplier", 0.0F).forGetter(BaneResist::multiplier),
				Codec.BOOL.optionalFieldOf("no_slowness", true).forGetter(BaneResist::noSlowness)
		).apply(instance, BaneResist::new));

		@Override
		public String type() {
			return "bane_resist";
		}
	}

	/**
	 * When a hit of the kind in {@code hits} hurts the mob, this many new mobs of its species come out of it, one time in
	 * each cooldown. They get genes from the pool, as new mobs, and they attack the attacker. A projectile hit counts
	 * also with no shooter. Egg Sac: 1 silverfish from a projectile, one time each 10 seconds.
	 */
	record BroodOnHurt(int count, float cooldownSeconds, Hits hits) implements GeneEffect {
		public static final MapCodec<BroodOnHurt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 8).optionalFieldOf("count", 1).forGetter(BroodOnHurt::count),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(BroodOnHurt::cooldownSeconds),
				Hits.CODEC.optionalFieldOf("hits", Hits.ANY).forGetter(BroodOnHurt::hits)
		).apply(instance, BroodOnHurt::new));

		@Override
		public String type() {
			return "brood_on_hurt";
		}
	}

	/**
	 * The first melee hit of the mob after it comes out of an infested block does this much more damage, if the hit
	 * comes in the seconds. Each silverfish that comes out of a block counts, also from a block where no silverfish hid.
	 * Stone Ambush: 2 damage in 10 seconds.
	 */
	record EmergeStrike(float damage, float seconds) implements GeneEffect {
		public static final MapCodec<EmergeStrike> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 2.0F).forGetter(EmergeStrike::damage),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("seconds", 10.0F).forGetter(EmergeStrike::seconds)
		).apply(instance, EmergeStrike::new));

		@Override
		public String type() {
			return "emerge_strike";
		}
	}

	/**
	 * One time in each cooldown, the mob spits a llama spit at its target, if the target is in the range and in sight.
	 * The spit does the damage, and with {@code effect}, it gives the status effect. A vanilla llama spit does 1 damage.
	 * Egg Spit: from 6 blocks, one time each 6 seconds, with Infested for 4 seconds.
	 */
	record Spit(float cooldownSeconds, float range, float damage, Optional<Holder<MobEffect>> effect, float seconds,
			int amplifier) implements GeneEffect {
		public static final MapCodec<Spit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("cooldown_seconds", 6.0F).forGetter(Spit::cooldownSeconds),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 6.0F).forGetter(Spit::range),
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 1.0F).forGetter(Spit::damage),
				MobEffect.CODEC.optionalFieldOf("effect").forGetter(Spit::effect),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("seconds", 2.0F).forGetter(Spit::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(Spit::amplifier)
		).apply(instance, Spit::new));

		@Override
		public String type() {
			return "spit";
		}
	}

	/**
	 * The bullets of a shulker do this much more damage. The extra damage comes before the multipliers, for example of
	 * {@code damage_dealt_when} with {@code hits} {@code projectile}. More than one effect adds up. The vanilla bullet does
	 * 4 damage. Hot Shot: 2.
	 */
	record BulletDamage(float extra) implements GeneEffect {
		public static final MapCodec<BulletDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(-100.0F, 100.0F).fieldOf("extra").forGetter(BulletDamage::extra)
		).apply(instance, BulletDamage::new));

		@Override
		public String type() {
			return "bullet_damage";
		}
	}

	/**
	 * Multiplies the speed of the bullets of a shulker. The vanilla bullet flies 0.15 blocks each tick, and then a little
	 * faster at each step. More than one effect multiplies together. Seeker Shot: 1.3.
	 */
	record BulletSpeed(float multiplier) implements GeneEffect {
		public static final MapCodec<BulletSpeed> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).fieldOf("multiplier").forGetter(BulletSpeed::multiplier)
		).apply(instance, BulletSpeed::new));

		@Override
		public String type() {
			return "bullet_speed";
		}
	}

	/**
	 * Changes the Levitation that the bullets of a shulker give. With {@code seconds}, it lasts this long. With
	 * {@code amplifier}, it has this level, where 0 is Levitation I. With more than one effect, the longest time and the
	 * highest level count. The vanilla bullet gives Levitation I for 10 seconds. Lifters tier 3 and High Lift: 20
	 * seconds. Steep Lift: amplifier 1.
	 */
	record BulletLevitation(Optional<Float> seconds, Optional<Integer> amplifier) implements GeneEffect {
		public static final MapCodec<BulletLevitation> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("seconds").forGetter(BulletLevitation::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier").forGetter(BulletLevitation::amplifier)
		).apply(instance, BulletLevitation::new));

		@Override
		public String type() {
			return "bullet_levitation";
		}
	}

	/**
	 * Each attack with this number shoots two bullets in place of one, for example each third attack. Both bullets follow
	 * the same target. With more than one effect, the smallest number counts. Double Shot: 3.
	 */
	record DoubleShot(int every) implements GeneEffect {
		public static final MapCodec<DoubleShot> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 100).optionalFieldOf("every", 3).forGetter(DoubleShot::every)
		).apply(instance, DoubleShot::new));

		@Override
		public String type() {
			return "double_shot";
		}
	}

	/**
	 * When a player is next to the shulker, in 1 block of its body, the shulker snaps its lid on the player for the
	 * damage, one time in each cooldown. It snaps only while its lid is open, and not in the second after a shot. The snap
	 * is a melee hit of the shulker, so its hit effects act on it. Snap Lid: 4 damage, one time each 3 seconds.
	 */
	record LidSnap(float damage, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<LidSnap> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 4.0F).forGetter(LidSnap::damage),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("cooldown_seconds", 3.0F).forGetter(LidSnap::cooldownSeconds)
		).apply(instance, LidSnap::new));

		@Override
		public String type() {
			return "lid_snap";
		}
	}

	/**
	 * When something hurts the mob, it teleports with this chance, at any health. A shulker uses its vanilla teleport, in
	 * 8 blocks. Another mob teleports to a free place in 8 blocks. A vanilla shulker teleports only under half health,
	 * with a chance of 25%. More than one effect gives each its own chance, and the mob teleports one time at most.
	 * Shifters tier 3 and Quick Blink: 0.5.
	 */
	record TeleportOnHurt(float chance) implements GeneEffect {
		public static final MapCodec<TeleportOnHurt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(TeleportOnHurt::chance)
		).apply(instance, TeleportOnHurt::new));

		@Override
		public String type() {
			return "teleport_on_hurt";
		}
	}

	/**
	 * After each teleport, a shulker stays closed for the seconds, with the armor of a closed shell. Each teleport counts,
	 * also the vanilla teleport. After the time, a shulker with a target opens again. With more than one effect, the
	 * longest time counts. Blink Shut: 3 seconds.
	 */
	record ShutAfterTeleport(float seconds) implements GeneEffect {
		public static final MapCodec<ShutAfterTeleport> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("seconds", 3.0F).forGetter(ShutAfterTeleport::seconds)
		).apply(instance, ShutAfterTeleport::new));

		@Override
		public String type() {
			return "shut_after_teleport";
		}
	}

	/**
	 * When a shulker does not see its target for the seconds, it teleports to a place in 8 blocks that sees the target, as
	 * its vanilla teleport. It keeps its target. If it finds no such place, it tries again the next second. Sight Blink:
	 * 5 seconds.
	 */
	record SightTeleport(float seconds) implements GeneEffect {
		public static final MapCodec<SightTeleport> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("seconds", 5.0F).forGetter(SightTeleport::seconds)
		).apply(instance, SightTeleport::new));

		@Override
		public String type() {
			return "sight_teleport";
		}
	}

	/**
	 * When something hurts a shulker, a new shulker splits off it with this chance. The split works as the vanilla split
	 * when a bullet hits a shulker: the shulker must be open and teleport away, and the new shulker comes at its old place,
	 * with its color. The more shulkers are in 8 blocks, the more often the split fails. The new shulker gets genes from
	 * the pool. More than one effect gives each its own chance, and the shulker splits one time at most. Budders tier 3:
	 * 0.1.
	 */
	record SplitOnHurt(float chance) implements GeneEffect {
		public static final MapCodec<SplitOnHurt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(SplitOnHurt::chance)
		).apply(instance, SplitOnHurt::new));

		@Override
		public String type() {
			return "split_on_hurt";
		}
	}

	/**
	 * Changes the limit of the split of a shulker. In vanilla, each other shulker in 8 blocks adds a fifth to the chance
	 * that a split fails, so the split stops at 5 shulkers. With a limit, each other shulker adds one part in the limit.
	 * It acts on each split, also the vanilla split from a bullet. With more than one effect, the largest limit counts.
	 * Split Reach: 8.
	 */
	record SplitLimit(int limit) implements GeneEffect {
		public static final MapCodec<SplitLimit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 64).optionalFieldOf("limit", 8).forGetter(SplitLimit::limit)
		).apply(instance, SplitLimit::new));

		@Override
		public String type() {
			return "split_limit";
		}
	}

	/**
	 * A shulker that splits off this shulker gets its genes, not genes from the pool. It acts on each split, also the
	 * vanilla split from a bullet. Heir Shell. The babies of the split of a sulfur cube with it take its genes; with no
	 * such gene, they take genes from the pool. Heir Split.
	 */
	record SplitHeir() implements GeneEffect {
		public static final MapCodec<SplitHeir> CODEC = MapCodec.unit(new SplitHeir());

		@Override
		public String type() {
			return "split_heir";
		}
	}

	/**
	 * A shulker that splits off this shulker teleports at once to a free place in 8 blocks, with the vanilla teleport of
	 * a shulker. It acts on each split, also the vanilla split from a bullet. Scatter Bud.
	 */
	record SplitScatter() implements GeneEffect {
		public static final MapCodec<SplitScatter> CODEC = MapCodec.unit(new SplitScatter());

		@Override
		public String type() {
			return "split_scatter";
		}
	}

	/**
	 * The roar of a ravager reaches this many blocks. With more than one effect, the largest range counts. The vanilla
	 * roar reaches 4 blocks. Roarers tier 3: 8 blocks.
	 */
	record RoarRange(float blocks) implements GeneEffect {
		public static final MapCodec<RoarRange> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("blocks", 4.0F).forGetter(RoarRange::blocks)
		).apply(instance, RoarRange::new));

		@Override
		public String type() {
			return "roar_range";
		}
	}

	/**
	 * Multiplies the damage of the roar of a ravager while the state is true. The vanilla roar does 6 damage to each
	 * mob and player in its range, but not to an illager. More than one effect multiplies together. Lone Roar: 1.5 with
	 * {@code no_raider}.
	 */
	record RoarDamage(float multiplier, When when) implements GeneEffect {
		public static final MapCodec<RoarDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(RoarDamage::multiplier),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(RoarDamage::when)
		).apply(instance, RoarDamage::new));

		@Override
		public String type() {
			return "roar_damage";
		}
	}

	/**
	 * The roar of a ravager gives the status effect to each mob and player that it hurts. With {@code allies}, it gives
	 * the effect to the other raiders in the radius instead, one time for each roar. Fear Roar: Slowness II for 4
	 * seconds. War Roar: Strength I for 5 seconds to the raiders in 8 blocks.
	 */
	record RoarEffect(Holder<MobEffect> effect, float seconds, int amplifier, boolean allies, float radius)
			implements GeneEffect {
		public static final MapCodec<RoarEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(RoarEffect::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(RoarEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(RoarEffect::amplifier),
				Codec.BOOL.optionalFieldOf("allies", false).forGetter(RoarEffect::allies),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 8.0F).forGetter(RoarEffect::radius)
		).apply(instance, RoarEffect::new));

		@Override
		public String type() {
			return "roar_effect";
		}
	}

	/**
	 * When a hit of the kind in {@code hits} hurts a ravager, it roars at once, one time in each cooldown. The roar needs
	 * no stun first. Rage Roar: from a projectile, one time each 10 seconds.
	 */
	record RoarOnHurt(float cooldownSeconds, Hits hits) implements GeneEffect {
		public static final MapCodec<RoarOnHurt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(RoarOnHurt::cooldownSeconds),
				Hits.CODEC.optionalFieldOf("hits", Hits.ANY).forGetter(RoarOnHurt::hits)
		).apply(instance, RoarOnHurt::new));

		@Override
		public String type() {
			return "roar_on_hurt";
		}
	}

	/**
	 * After a ravager kills a player, it roars at once and heals this much health at once. The roar needs no stun first.
	 * Victory Roar: 10 health.
	 */
	record RoarOnKill(float heal) implements GeneEffect {
		public static final MapCodec<RoarOnKill> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1024.0F).optionalFieldOf("heal", 0.0F).forGetter(RoarOnKill::heal)
		).apply(instance, RoarOnKill::new));

		@Override
		public String type() {
			return "roar_on_kill";
		}
	}

	/**
	 * Changes the chance that a shield block stuns a ravager. A stun lasts 2 seconds, and then the ravager roars. Else
	 * the ravager pushes the player back hard. With more than one effect, the largest chance counts. The vanilla chance
	 * is 0.5. Ironbacks tier 3: 0.6.
	 */
	record StunChance(float chance) implements GeneEffect {
		public static final MapCodec<StunChance> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(StunChance::chance)
		).apply(instance, StunChance::new));

		@Override
		public String type() {
			return "stun_chance";
		}
	}

	/**
	 * A shield block never stuns a ravager. The ravager pushes the player back hard, as in vanilla when it is not
	 * stunned. It counts before each stun chance gene. Steady Stance.
	 */
	record NoStun() implements GeneEffect {
		public static final MapCodec<NoStun> CODEC = MapCodec.unit(new NoStun());

		@Override
		public String type() {
			return "no_stun";
		}
	}

	/**
	 * A ravager does not roar at the end of a stun, and it makes no roar sound then. A roar on hurt gene and a roar on kill
	 * gene still roar. Steady Stance downside.
	 */
	record NoRoar() implements GeneEffect {
		public static final MapCodec<NoRoar> CODEC = MapCodec.unit(new NoRoar());

		@Override
		public String type() {
			return "no_roar";
		}
	}

	/**
	 * One time in each cooldown, the mob charges along the ground at its target, when the target is between the two
	 * ranges and in sight. The charge runs at the speed, in blocks each tick, for the seconds at most. It stops at a wall.
	 * When the mob touches its target in the charge, the target takes the damage and moves back, and the charge ends.
	 * The vanilla ravager does not charge. Lone Charge: from 8 blocks, one time each 8 seconds, 6 damage.
	 */
	record GroundCharge(float minRange, float range, float cooldownSeconds, float damage, float speed, float seconds)
			implements GeneEffect {
		public static final MapCodec<GroundCharge> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("min_range", 8.0F).forGetter(GroundCharge::minRange),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 16.0F).forGetter(GroundCharge::range),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("cooldown_seconds", 8.0F).forGetter(GroundCharge::cooldownSeconds),
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 6.0F).forGetter(GroundCharge::damage),
				Codec.floatRange(0.05F, 2.0F).optionalFieldOf("speed", 0.6F).forGetter(GroundCharge::speed),
				Codec.floatRange(0.05F, 10.0F).optionalFieldOf("seconds", 2.0F).forGetter(GroundCharge::seconds)
		).apply(instance, GroundCharge::new));

		@Override
		public String type() {
			return "ground_charge";
		}
	}

	/**
	 * When the mob walks into a wall, it breaks the blocks of the tag that it touches, as a vanilla ravager breaks
	 * leaves. The blocks drop their items. It needs the {@code mobGriefing} game rule. The default tag
	 * {@code #originofspawns:shatterable} holds fences, fence gates, glass, and glass panes. Fence Breaker.
	 */
	record Trample(TagKey<Block> blocks) implements GeneEffect {
		public static final TagKey<Block> DEFAULT_BLOCKS =
				TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("originofspawns", "shatterable"));

		public static final MapCodec<Trample> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("blocks", DEFAULT_BLOCKS).forGetter(Trample::blocks)
		).apply(instance, Trample::new));

		@Override
		public String type() {
			return "trample";
		}
	}

	/**
	 * After the action, the mob is faster for the seconds: the multiplier multiplies its movement speed. A new action
	 * starts the time again. Blood Run: 1.3 for 10 seconds after a kill.
	 */
	record SpeedAfter(Action action, float multiplier, float seconds) implements GeneEffect {
		public static final MapCodec<SpeedAfter> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Action.CODEC.fieldOf("action").forGetter(SpeedAfter::action),
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(SpeedAfter::multiplier),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(SpeedAfter::seconds)
		).apply(instance, SpeedAfter::new));

		@Override
		public String type() {
			return "speed_after";
		}
	}

	/**
	 * When a mob that rides the mount hurts a target, with a melee hit or with a projectile, the mount heals the amount at
	 * once, one time in each cooldown. Rider Heal: 4 health, one time each 4 seconds.
	 */
	record HealOnRiderHit(float amount, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<HealOnRiderHit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1024.0F).fieldOf("amount").forGetter(HealOnRiderHit::amount),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("cooldown_seconds", 4.0F).forGetter(HealOnRiderHit::cooldownSeconds)
		).apply(instance, HealOnRiderHit::new));

		@Override
		public String type() {
			return "heal_on_rider_hit";
		}
	}

	/**
	 * When the mount hits a target in melee, the mob that rides it also attacks that target with its melee attack, one
	 * time for each hit of the mount. A player that rides it does not attack. Twin Strike.
	 */
	record RiderStrike() implements GeneEffect {
		public static final MapCodec<RiderStrike> CODEC = MapCodec.unit(new RiderStrike());

		@Override
		public String type() {
			return "rider_strike";
		}
	}

	/**
	 * When the mob spawns in a raid with no rider, a raider of this type spawns on its back and joins the same wave of the
	 * raid. It gets genes as a new mob. In a vanilla raid, a ravager gets a rider only in some waves. Escort Rider: a
	 * pillager.
	 */
	record RaidRider(EntityType<?> entity) implements GeneEffect {
		public static final MapCodec<RaidRider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				BuiltInRegistries.ENTITY_TYPE.byNameCodec().optionalFieldOf("entity", net.minecraft.world.entity.EntityTypes.PILLAGER)
						.forGetter(RaidRider::entity)
		).apply(instance, RaidRider::new));

		@Override
		public String type() {
			return "raid_rider";
		}
	}

	/**
	 * While the mob is in an active raid and has no target, it targets the nearest player in the range, also out of
	 * sight. A player in creative or spectator mode does not count. The vanilla follow range of a ravager is 32 blocks.
	 * Raid Scent: 48 blocks.
	 */
	record RaidHunt(float range) implements GeneEffect {
		public static final MapCodec<RaidHunt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 128.0F).optionalFieldOf("range", 48.0F).forGetter(RaidHunt::range)
		).apply(instance, RaidHunt::new));

		@Override
		public String type() {
			return "raid_hunt";
		}
	}

	/**
	 * While a player looks at a creaking and holds it still, it takes one step toward its target in each interval. A step
	 * is one block, and walls stop it. With more than one effect, the shortest interval counts. Twitchers tier 3: 2
	 * seconds. Jitter Step: 3 seconds.
	 */
	record WatchedStep(float intervalSeconds) implements GeneEffect {
		public static final MapCodec<WatchedStep> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("interval_seconds", 3.0F).forGetter(WatchedStep::intervalSeconds)
		).apply(instance, WatchedStep::new));

		@Override
		public String type() {
			return "watched_step";
		}
	}

	/**
	 * When a player hurts a creaking, it moves for the seconds, also while a player looks at it, one time in each
	 * cooldown. Trail Twitch: 1 second, one time each 10 seconds.
	 */
	record TwitchOnHurt(float seconds, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<TwitchOnHurt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("seconds", 1.0F).forGetter(TwitchOnHurt::seconds),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(TwitchOnHurt::cooldownSeconds)
		).apply(instance, TwitchOnHurt::new));

		@Override
		public String type() {
			return "twitch_on_hurt";
		}
	}

	/**
	 * When a player comes in the radius of the heart of a creaking, the creaking moves for the seconds, also while a
	 * player looks at it, one time in each cooldown. A creaking with no heart does nothing. Heart Twitch: 8 blocks, 3
	 * seconds, one time each 10 seconds.
	 */
	record HeartTwitch(float radius, float seconds, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<HeartTwitch> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 8.0F).forGetter(HeartTwitch::radius),
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("seconds", 3.0F).forGetter(HeartTwitch::seconds),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(HeartTwitch::cooldownSeconds)
		).apply(instance, HeartTwitch::new));

		@Override
		public String type() {
			return "heart_twitch";
		}
	}

	/**
	 * While the block light at an awake creaking is at most the light, the look of a player farther than the distance
	 * does not stop it. A nearer look still stops it. The look still wakes a creaking. Shadow Creep: 6 blocks, light 4.
	 */
	record IgnoreFarLookInDark(float distance, int maxLight) implements GeneEffect {
		public static final MapCodec<IgnoreFarLookInDark> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("distance", 6.0F).forGetter(IgnoreFarLookInDark::distance),
				Codec.intRange(0, 15).optionalFieldOf("max_light", 4).forGetter(IgnoreFarLookInDark::maxLight)
		).apply(instance, IgnoreFarLookInDark::new));

		@Override
		public String type() {
			return "ignore_far_look_in_dark";
		}
	}

	/**
	 * After a creaking hits a player, the look of that player does not stop it for the seconds. The look of other players
	 * still stops it. Fear Twitch: 2 seconds.
	 */
	record IgnoreLookAfterHit(float seconds) implements GeneEffect {
		public static final MapCodec<IgnoreLookAfterHit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("seconds", 2.0F).forGetter(IgnoreLookAfterHit::seconds)
		).apply(instance, IgnoreLookAfterHit::new));

		@Override
		public String type() {
			return "ignore_look_after_hit";
		}
	}

	/**
	 * The look of a player that holds a shield up does not stop an awake creaking. The look of a player with no shield up
	 * still stops it. Shield Stare.
	 */
	record IgnoreShieldLook() implements GeneEffect {
		public static final MapCodec<IgnoreShieldLook> CODEC = MapCodec.unit(new IgnoreShieldLook());

		@Override
		public String type() {
			return "ignore_shield_look";
		}
	}

	/**
	 * When a player in the range looks away from a creaking that the look held still, the next hit of the creaking comes
	 * at once: its attack cooldown ends. A vanilla creaking hits one time each 2 seconds. Blink Strike: 2 blocks.
	 */
	record BlinkStrike(float range) implements GeneEffect {
		public static final MapCodec<BlinkStrike> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 64.0F).optionalFieldOf("range", 2.0F).forGetter(BlinkStrike::range)
		).apply(instance, BlinkStrike::new));

		@Override
		public String type() {
			return "blink_strike";
		}
	}

	/**
	 * The heart of a creaking takes this many times as long to break. With {@code blast_proof}, an explosion does not
	 * break the heart. The time is for the player that breaks it, for example with an axe. It acts only while the heart
	 * protects the creaking. More than one effect multiplies together. Heartkeepers tier 3: 2. Hard Heart: 1.5, blast proof.
	 */
	record HardHeart(float breakTime, boolean blastProof) implements GeneEffect {
		public static final MapCodec<HardHeart> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 100.0F).optionalFieldOf("break_time", 1.0F).forGetter(HardHeart::breakTime),
				Codec.BOOL.optionalFieldOf("blast_proof", false).forGetter(HardHeart::blastProof)
		).apply(instance, HardHeart::new));

		@Override
		public String type() {
			return "hard_heart";
		}
	}

	/**
	 * A player that breaks the heart of a creaking takes the damage when the heart breaks. The damage does not stop the
	 * break. Thorn Heart: 4.
	 */
	record HeartThorns(float damage) implements GeneEffect {
		public static final MapCodec<HeartThorns> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 4.0F).forGetter(HeartThorns::damage)
		).apply(instance, HeartThorns::new));

		@Override
		public String type() {
			return "heart_thorns";
		}
	}

	/**
	 * When the heart of a creaking breaks from a player or a blast, splinters fly out of the creaking and do the damage to
	 * the players in the radius. Other creakings take no damage. Splinter Burst: 4 damage in 3 blocks.
	 */
	record HeartBurst(float damage, float radius) implements GeneEffect {
		public static final MapCodec<HeartBurst> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 4.0F).forGetter(HeartBurst::damage),
				Codec.floatRange(0.5F, 16.0F).optionalFieldOf("radius", 3.0F).forGetter(HeartBurst::radius)
		).apply(instance, HeartBurst::new));

		@Override
		public String type() {
			return "heart_burst";
		}
	}

	/**
	 * A creaking stays in this many fewer blocks of its heart. A vanilla creaking walks in 32 blocks of its heart, and its
	 * heart lets it go past 34 blocks. More than one effect adds up, and the range is 4 blocks at least. Heartkeepers tier
	 * 3: 4, so 28 blocks. Each Heartkeeper gene downside: 4.
	 */
	record HeartLeash(float less) implements GeneEffect {
		public static final MapCodec<HeartLeash> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 32.0F).optionalFieldOf("less", 4.0F).forGetter(HeartLeash::less)
		).apply(instance, HeartLeash::new));

		@Override
		public String type() {
			return "heart_leash";
		}
	}

	/**
	 * When a player comes in the radius of the heart of a creaking, the creaking stops its attack and walks back to its
	 * heart, with the speed as a multiplier of its movement speed, one time in each cooldown. A vanilla creaking fights
	 * with a speed of 1. A look of a player wakes it again. Close Guard: 8 blocks, 1.5, one time each 10 seconds.
	 */
	record HeartGuard(float radius, float speed, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<HeartGuard> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 8.0F).forGetter(HeartGuard::radius),
				Codec.floatRange(0.1F, 4.0F).optionalFieldOf("speed", 1.5F).forGetter(HeartGuard::speed),
				Codec.floatRange(0.05F, 3600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(HeartGuard::cooldownSeconds)
		).apply(instance, HeartGuard::new));

		@Override
		public String type() {
			return "heart_guard";
		}
	}

	/**
	 * When a player hurts a creaking, its heart shows no trail of particles and grows no resin. In vanilla, the heart
	 * shows a trail and grows 2 or 3 resin clumps. With no trail, the death does not count for heart_trail. Hidden Heart.
	 */
	record HiddenHeart() implements GeneEffect {
		public static final MapCodec<HiddenHeart> CODEC = MapCodec.unit(new HiddenHeart());

		@Override
		public String type() {
			return "hidden_heart";
		}
	}

	/**
	 * While the heart of a creaking protects it at night, the heart looks as a dormant heart: it does not glow. The heart
	 * still works as an awake heart, and it still grows resin. Dark Heart.
	 */
	record DarkHeart() implements GeneEffect {
		public static final MapCodec<DarkHeart> CODEC = MapCodec.unit(new DarkHeart());

		@Override
		public String type() {
			return "dark_heart";
		}
	}

	/**
	 * When a player is in the radius of the heart of a sleeping creaking, the creaking wakes and targets the nearest such
	 * player, also with no look, as a vanilla creaking wakes when a player looks at it. A creaking with no heart does
	 * nothing. Heart Sense: 16 blocks.
	 */
	record HeartSense(float radius) implements GeneEffect {
		public static final MapCodec<HeartSense> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(HeartSense::radius)
		).apply(instance, HeartSense::new));

		@Override
		public String type() {
			return "heart_sense";
		}
	}

	/**
	 * When TNT is lit in the radius of the heart of a creaking, the creaking wakes and targets the nearest player in its
	 * follow range, also with no look. A creaking with no heart does nothing. Blast Sense: 16 blocks.
	 */
	record BlastSense(float radius) implements GeneEffect {
		public static final MapCodec<BlastSense> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(BlastSense::radius)
		).apply(instance, BlastSense::new));

		@Override
		public String type() {
			return "blast_sense";
		}
	}

	/**
	 * When the creaking sleeps and only one player is in the radius, the creaking wakes and targets that player, also with
	 * no look. Creative and spectator players do not count. Lone Watch: 16 blocks.
	 */
	record LoneWatch(float radius) implements GeneEffect {
		public static final MapCodec<LoneWatch> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(LoneWatch::radius)
		).apply(instance, LoneWatch::new));

		@Override
		public String type() {
			return "lone_watch";
		}
	}

	/**
	 * A player that looks at the sleeping creaking from this many blocks or less wakes it. Vanilla is 12. With more than
	 * one, the largest range counts. Long Stare: 24 blocks. The follow range of the creaking (32) limits the look.
	 */
	record LookWakeRange(float blocks) implements GeneEffect {
		public static final MapCodec<LookWakeRange> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).fieldOf("blocks").forGetter(LookWakeRange::blocks)
		).apply(instance, LookWakeRange::new));

		@Override
		public String type() {
			return "look_wake_range";
		}
	}

	/**
	 * After a player stops holding the awake creaking still with a look, the creaking stays still for the seconds. With
	 * more than one, the longest time counts. A gene that lets the creaking move while watched still lets it move.
	 */
	record StillAfterLook(float seconds) implements GeneEffect {
		public static final MapCodec<StillAfterLook> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 60.0F).fieldOf("seconds").forGetter(StillAfterLook::seconds)
		).apply(instance, StillAfterLook::new));

		@Override
		public String type() {
			return "still_after_look";
		}
	}

	/**
	 * The eyes of the creaking do not glow while it can move, that is, while no player looks at it. The eyes of a
	 * creaking that dies with its heart still flicker. Dusk Bark.
	 */
	record DarkEyes() implements GeneEffect {
		public static final MapCodec<DarkEyes> CODEC = MapCodec.unit(new DarkEyes());

		@Override
		public String type() {
			return "dark_eyes";
		}
	}

	/**
	 * The melee hit of the mob reaches this many blocks farther to each side. More than one effect adds up. The vanilla
	 * reach of a mob with no reach item is about 0.83 blocks past its body. Long Limbs: 1 block.
	 */
	record AttackReach(float blocks) implements GeneEffect {
		public static final MapCodec<AttackReach> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(-1.0F, 8.0F).fieldOf("blocks").forGetter(AttackReach::blocks)
		).apply(instance, AttackReach::new));

		@Override
		public String type() {
			return "attack_reach";
		}
	}

	/**
	 * Players hear the steps of the creaking only from this many blocks or less. Its other sounds do not change. With
	 * more than one, the smallest range counts. Silent Roots: 4 blocks.
	 */
	record QuietSteps(float blocks) implements GeneEffect {
		public static final MapCodec<QuietSteps> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 16.0F).fieldOf("blocks").forGetter(QuietSteps::blocks)
		).apply(instance, QuietSteps::new));

		@Override
		public String type() {
			return "quiet_steps";
		}
	}

	/**
	 * When the target of the creaking is a player that holds a shield up toward it, in the range, the creaking walks
	 * round to a place at the side of the player, the distance away. There it attacks as usual. Flank Walk.
	 */
	record FlankShield(float range, float distance) implements GeneEffect {
		public static final MapCodec<FlankShield> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("range", 8.0F).forGetter(FlankShield::range),
				Codec.floatRange(0.5F, 8.0F).optionalFieldOf("distance", 1.5F).forGetter(FlankShield::distance)
		).apply(instance, FlankShield::new));

		@Override
		public String type() {
			return "flank_shield";
		}
	}

	/**
	 * After the mob kills a player, it targets the nearest other player in the range, also out of sight. Creative and
	 * spectator players do not count. A creaking wakes at that player. The largest range counts. Kill Watch: 24 blocks.
	 */
	record TargetAfterKill(float range) implements GeneEffect {
		public static final MapCodec<TargetAfterKill> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 24.0F).forGetter(TargetAfterKill::range)
		).apply(instance, TargetAfterKill::new));

		@Override
		public String type() {
			return "target_after_kill";
		}
	}

	/**
	 * A bee keeps its stinger after a sting. It does not die of the lost stinger, it stays angry, and it stings again
	 * after its attack time. A vanilla bee stings one time, calms down, and dies some time later.
	 */
	record KeepStinger() implements GeneEffect {
		public static final MapCodec<KeepStinger> CODEC = MapCodec.unit(new KeepStinger());

		@Override
		public String type() {
			return "keep_stinger";
		}
	}

	/**
	 * Multiplies the time of the Poison of the vanilla sting of a bee. The vanilla Poison lasts 10 seconds on Normal and
	 * 18 seconds on Hard, and a sting gives no Poison on Easy. More than one effect multiplies together. Deep Venom: 2.
	 */
	record StingPoison(float multiplier) implements GeneEffect {
		public static final MapCodec<StingPoison> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("multiplier").forGetter(StingPoison::multiplier)
		).apply(instance, StingPoison::new));

		@Override
		public String type() {
			return "sting_poison";
		}
	}

	/**
	 * The ram of a goat also throws its target up, about this many blocks high. The largest number counts. Cliff Toss:
	 * 2.
	 */
	record ChargeLift(float blocks) implements GeneEffect {
		public static final MapCodec<ChargeLift> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("blocks", 2.0F).forGetter(ChargeLift::blocks)
		).apply(instance, ChargeLift::new));

		@Override
		public String type() {
			return "charge_lift";
		}
	}

	/**
	 * Multiplies the largest distance from which a goat starts its ram. The vanilla distance is 7 blocks, and the
	 * least distance stays 4 blocks. More than one effect multiplies together. Long Charge: 2.
	 */
	record ChargeRange(float multiplier) implements GeneEffect {
		public static final MapCodec<ChargeRange> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 4.0F).fieldOf("multiplier").forGetter(ChargeRange::multiplier)
		).apply(instance, ChargeRange::new));

		@Override
		public String type() {
			return "charge_range";
		}
	}

	/**
	 * Multiplies the time that a dolphin stays under water before it must come up for air, and the time that it
	 * stays on land before it dries out. The vanilla times are 4 minutes under water and 2 minutes on land. More than
	 * one effect multiplies together. Deep Lung: 2.
	 */
	record AirTime(float multiplier) implements GeneEffect {
		public static final MapCodec<AirTime> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.25F, 8.0F).fieldOf("multiplier").forGetter(AirTime::multiplier)
		).apply(instance, AirTime::new));

		@Override
		public String type() {
			return "air_time";
		}
	}

	/**
	 * The panda fights back as an aggressive panda does, with any personality: it does not stop after its first bite.
	 * When something hurts it, the pandas near it join the fight, with any personality. Grumps.
	 */
	record FightBack() implements GeneEffect {
		public static final MapCodec<FightBack> CODEC = MapCodec.unit(new FightBack());

		@Override
		public String type() {
			return "fight_back";
		}
	}

	/**
	 * Multiplies the up push of the hit of an iron golem. The vanilla hit throws the target up by 0.4, less its
	 * knockback resistance. More than one effect multiplies together. Launch Swing: 2.
	 */
	record HitLift(float multiplier) implements GeneEffect {
		public static final MapCodec<HitLift> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(HitLift::multiplier)
		).apply(instance, HitLift::new));

		@Override
		public String type() {
			return "hit_lift";
		}
	}

	/**
	 * The mob heals by the amount each time it kills a mob. With {@code mobs}, only a kill of a mob of the tag counts.
	 * Raid Mend: 4, with {@code #minecraft:raiders}.
	 */
	record HealOnKill(float amount, Optional<TagKey<EntityType<?>>> mobs) implements GeneEffect {
		public static final MapCodec<HealOnKill> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 1024.0F).fieldOf("amount").forGetter(HealOnKill::amount),
				TagKey.hashedCodec(Registries.ENTITY_TYPE).optionalFieldOf("mobs").forGetter(HealOnKill::mobs)
		).apply(instance, HealOnKill::new));

		@Override
		public String type() {
			return "heal_on_kill";
		}
	}

	/**
	 * A player places blocks faster while it holds the use key. The vanilla wait between two places is 4 ticks, and the
	 * multiplier divides it. Mason's Reach tier 3: 2.
	 */
	record PlaceSpeed(float multiplier) implements GeneEffect {
		public static final MapCodec<PlaceSpeed> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 4.0F).fieldOf("multiplier").forGetter(PlaceSpeed::multiplier)
		).apply(instance, PlaceSpeed::new));

		@Override
		public String type() {
			return "place_speed";
		}
	}

	/**
	 * After a player mines a block under the surface, the ores in the radius glow for the seconds. Only that player
	 * sees the glow. Stone Sense tier 3: 4 blocks, 2 seconds.
	 */
	record OreGlow(int radius, float seconds) implements GeneEffect {
		public static final MapCodec<OreGlow> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 8).optionalFieldOf("radius", 4).forGetter(OreGlow::radius),
				Codec.floatRange(0.5F, 10.0F).optionalFieldOf("seconds", 2.0F).forGetter(OreGlow::seconds)
		).apply(instance, OreGlow::new));

		@Override
		public String type() {
			return "ore_glow";
		}
	}

	/**
	 * The crops in the radius of the player grow faster. {@code 0.15} is 15% more growth. Green Thumb tier 1: 6
	 * blocks, 0.15.
	 */
	record CropGrowth(int radius, float multiplier, When when) implements GeneEffect {
		public CropGrowth(int radius, float multiplier) {
			this(radius, multiplier, When.ALWAYS);
		}

		public static final MapCodec<CropGrowth> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 16).optionalFieldOf("radius", 6).forGetter(CropGrowth::radius),
				Codec.floatRange(0.0F, 100.0F).fieldOf("multiplier").forGetter(CropGrowth::multiplier),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(CropGrowth::when)
		).apply(instance, CropGrowth::new));

		@Override
		public String type() {
			return "crop_growth";
		}
	}

	/**
	 * A mature crop that the player harvests has this chance to drop one more item. Green Thumb tier 3: 0.25.
	 */
	record ExtraHarvest(float chance) implements GeneEffect {
		public static final MapCodec<ExtraHarvest> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(ExtraHarvest::chance)
		).apply(instance, ExtraHarvest::new));

		@Override
		public String type() {
			return "extra_harvest";
		}
	}

	/**
	 * Multiplies the exhaustion of a player, so that its hunger drops faster or more slowly. {@code 0.8} makes hunger
	 * drop 20% more slowly. More than one effect multiplies together.
	 */
	record HungerRate(float multiplier) implements GeneEffect {
		public static final MapCodec<HungerRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(HungerRate::multiplier)
		).apply(instance, HungerRate::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new HungerRate((float) (1.0 + (multiplier - 1.0) * factor));
		}

		@Override
		public String type() {
			return "hunger_rate";
		}
	}

	/**
	 * The player gets Night Vision while the light at its eyes is this level or lower.
	 */
	record NightVisionInDark(int maxLight) implements GeneEffect {
		public static final MapCodec<NightVisionInDark> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.INT.optionalFieldOf("max_light", 7).forGetter(NightVisionInDark::maxLight)
		).apply(instance, NightVisionInDark::new));

		@Override
		public String type() {
			return "night_vision_in_dark";
		}
	}

	/**
	 * The player gets Blindness for the seconds when it first stands in full sun.
	 */
	record SunBlind(float seconds) implements GeneEffect {
		public static final MapCodec<SunBlind> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("seconds", 3.0F).forGetter(SunBlind::seconds)
		).apply(instance, SunBlind::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new SunBlind((float) (seconds * factor));
		}

		@Override
		public String type() {
			return "sun_blind";
		}
	}

	/**
	 * The player has the status effect while the state is true.
	 */
	record StatusWhen(Holder<MobEffect> effect, int amplifier, When when) implements GeneEffect {
		public static final MapCodec<StatusWhen> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(StatusWhen::effect),
				Codec.INT.optionalFieldOf("amplifier", 0).forGetter(StatusWhen::amplifier),
				When.CODEC.fieldOf("when").forGetter(StatusWhen::when)
		).apply(instance, StatusWhen::new));

		@Override
		public String type() {
			return "status_when";
		}
	}

	/**
	 * On land, after the seconds in the sun, the air of the player drops slowly. Water or rain fills it again.
	 */
	record SunAirLoss(float afterSeconds) implements GeneEffect {
		public static final MapCodec<SunAirLoss> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("after_seconds", 600.0F).forGetter(SunAirLoss::afterSeconds)
		).apply(instance, SunAirLoss::new));

		@Override
		public String type() {
			return "sun_air_loss";
		}
	}

	/**
	 * Multiplies the range from which mobs notice the player, while the state is true. 0.75 is 25% nearer.
	 */
	record NoticeRange(float multiplier, When when) implements GeneEffect {
		public static final MapCodec<NoticeRange> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.fieldOf("multiplier").forGetter(NoticeRange::multiplier),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(NoticeRange::when)
		).apply(instance, NoticeRange::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new NoticeRange((float) (1.0 + (multiplier - 1.0) * factor), when);
		}

		@Override
		public String type() {
			return "notice_range";
		}
	}

	/**
	 * Animals in the radius run from the player.
	 */
	record AnimalsFlee(float radius) implements GeneEffect {
		public static final MapCodec<AnimalsFlee> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("radius", 8.0F).forGetter(AnimalsFlee::radius)
		).apply(instance, AnimalsFlee::new));

		@Override
		public String type() {
			return "animals_flee";
		}
	}

	/**
	 * Multiplies the knockback that the player takes.
	 */
	record KnockbackTaken(float multiplier) implements GeneEffect {
		public static final MapCodec<KnockbackTaken> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.fieldOf("multiplier").forGetter(KnockbackTaken::multiplier)
		).apply(instance, KnockbackTaken::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new KnockbackTaken((float) (1.0 + (multiplier - 1.0) * factor));
		}

		@Override
		public String type() {
			return "knockback_taken";
		}
	}

	/**
	 * The player sinks in water by this speed each tick.
	 */
	record Sink(float speed) implements GeneEffect {
		public static final MapCodec<Sink> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("speed", 0.03F).forGetter(Sink::speed)
		).apply(instance, Sink::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new Sink((float) (speed * factor));
		}

		@Override
		public String type() {
			return "sink";
		}
	}

	/**
	 * Multiplies how fast powder snow freezes the player.
	 */
	record FreezeRate(float multiplier) implements GeneEffect {
		public static final MapCodec<FreezeRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.fieldOf("multiplier").forGetter(FreezeRate::multiplier)
		).apply(instance, FreezeRate::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new FreezeRate((float) (1.0 + (multiplier - 1.0) * factor));
		}

		@Override
		public String type() {
			return "freeze_rate";
		}
	}

	/**
	 * The player eats grass and leaves by use on the block. Each gives this food.
	 */
	record Graze(int food) implements GeneEffect {
		public static final MapCodec<Graze> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.INT.optionalFieldOf("food", 1).forGetter(Graze::food)
		).apply(instance, Graze::new));

		@Override
		public String type() {
			return "graze";
		}
	}

	/**
	 * Multiplies the food and the saturation of the food items of the tag.
	 */
	record FoodValue(TagKey<Item> items, float multiplier) implements GeneEffect {
		public static final MapCodec<FoodValue> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				TagKey.hashedCodec(Registries.ITEM).fieldOf("items").forGetter(FoodValue::items),
				Codec.FLOAT.fieldOf("multiplier").forGetter(FoodValue::multiplier)
		).apply(instance, FoodValue::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new FoodValue(items, (float) (1.0 + (multiplier - 1.0) * factor));
		}

		@Override
		public String type() {
			return "food_value";
		}
	}

	/**
	 * Raw meat gives the food of cooked meat, with no Hunger effect.
	 */
	record RawMeat() implements GeneEffect {
		public static final MapCodec<RawMeat> CODEC = MapCodec.unit(new RawMeat());

		@Override
		public String type() {
			return "raw_meat";
		}
	}

	/**
	 * Multiplies how fast the saturation of the player drops. 0.7 is 30% more slowly.
	 */
	record SaturationRate(float multiplier) implements GeneEffect {
		public static final MapCodec<SaturationRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.fieldOf("multiplier").forGetter(SaturationRate::multiplier)
		).apply(instance, SaturationRate::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new SaturationRate((float) (1.0 + (multiplier - 1.0) * factor));
		}

		@Override
		public String type() {
			return "saturation_rate";
		}
	}

	/**
	 * Under the health, the player gets Speed I and Strength I for the seconds, one time in each cooldown.
	 */
	record Adrenaline(float health, float seconds, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<Adrenaline> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("health", 8.0F).forGetter(Adrenaline::health),
				Codec.FLOAT.optionalFieldOf("seconds", 8.0F).forGetter(Adrenaline::seconds),
				Codec.FLOAT.optionalFieldOf("cooldown_seconds", 60.0F).forGetter(Adrenaline::cooldownSeconds)
		).apply(instance, Adrenaline::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new Adrenaline(health, (float) (seconds * factor), cooldownSeconds);
		}

		@Override
		public String type() {
			return "adrenaline";
		}
	}

	/**
	 * After an adrenaline burst, the player gets Slowness I and Hunger I for the seconds.
	 */
	record AdrenalineCrash(float seconds) implements GeneEffect {
		public static final MapCodec<AdrenalineCrash> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("seconds", 8.0F).forGetter(AdrenalineCrash::seconds)
		).apply(instance, AdrenalineCrash::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new AdrenalineCrash((float) (seconds * factor));
		}

		@Override
		public String type() {
			return "adrenaline_crash";
		}
	}

	/**
	 * Multiplies the speed of the natural healing of the player, and the hunger that it uses.
	 */
	record NaturalHealing(float speed, float hunger) implements GeneEffect {
		public static final MapCodec<NaturalHealing> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("speed", 1.0F).forGetter(NaturalHealing::speed),
				Codec.FLOAT.optionalFieldOf("hunger", 1.0F).forGetter(NaturalHealing::hunger)
		).apply(instance, NaturalHealing::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new NaturalHealing((float) (1.0 + (speed - 1.0) * factor), (float) (1.0 + (hunger - 1.0) * factor));
		}

		@Override
		public String type() {
			return "natural_healing";
		}
	}

	/**
	 * Multiplies the health that a healing potion gives the player.
	 */
	record PotionHealing(float multiplier) implements GeneEffect {
		public static final MapCodec<PotionHealing> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.fieldOf("multiplier").forGetter(PotionHealing::multiplier)
		).apply(instance, PotionHealing::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new PotionHealing((float) (1.0 + (multiplier - 1.0) * factor));
		}

		@Override
		public String type() {
			return "potion_healing";
		}
	}

	/**
	 * While the player sneaks, the mobs in the radius glow for that player only.
	 */
	record Echolocation(float radius) implements GeneEffect {
		public static final MapCodec<Echolocation> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("radius", 16.0F).forGetter(Echolocation::radius)
		).apply(instance, Echolocation::new));

		@Override
		public String type() {
			return "echolocation";
		}
	}

	/**
	 * The player sees particle trails of the mobs in the radius.
	 */
	record MobTrails(float radius) implements GeneEffect {
		public static final MapCodec<MobTrails> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("radius", 24.0F).forGetter(MobTrails::radius)
		).apply(instance, MobTrails::new));

		@Override
		public String type() {
			return "mob_trails";
		}
	}

	/**
	 * Rotten flesh and a zombie in the radius give the player Nausea.
	 */
	record NauseaTriggers(float radius) implements GeneEffect {
		public static final MapCodec<NauseaTriggers> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("radius", 4.0F).forGetter(NauseaTriggers::radius)
		).apply(instance, NauseaTriggers::new));

		@Override
		public String type() {
			return "nausea_triggers";
		}
	}

	/**
	 * An empty hand digs the blocks of the tag originofspawns:claw_diggable at this speed. A stone shovel digs at 4.
	 */
	record Claws(float speed) implements GeneEffect {
		public static final MapCodec<Claws> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("speed", 4.0F).forGetter(Claws::speed)
		).apply(instance, Claws::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new Claws((float) (1.0 + (speed - 1.0) * factor));
		}

		@Override
		public String type() {
			return "claws";
		}
	}

	/**
	 * Multiplies the durability that tools lose.
	 */
	record ToolWear(float multiplier) implements GeneEffect {
		public static final MapCodec<ToolWear> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.fieldOf("multiplier").forGetter(ToolWear::multiplier)
		).apply(instance, ToolWear::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new ToolWear((float) (1.0 + (multiplier - 1.0) * factor));
		}

		@Override
		public String type() {
			return "tool_wear";
		}
	}

	/**
	 * The player climbs walls while it sneaks against them.
	 */
	record WallClimb() implements GeneEffect {
		public static final MapCodec<WallClimb> CODEC = MapCodec.unit(new WallClimb());

		@Override
		public String type() {
			return "wall_climb";
		}
	}

	/**
	 * Multiplies the hunger that each jump uses.
	 */
	record JumpHunger(float multiplier) implements GeneEffect {
		public static final MapCodec<JumpHunger> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.fieldOf("multiplier").forGetter(JumpHunger::multiplier)
		).apply(instance, JumpHunger::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new JumpHunger((float) (1.0 + (multiplier - 1.0) * factor));
		}

		@Override
		public String type() {
			return "jump_hunger";
		}
	}

	/**
	 * The player is invisible after the seconds still in grass, ferns, or leaves, with no chestplate.
	 */
	record Camouflage(float seconds) implements GeneEffect {
		public static final MapCodec<Camouflage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("seconds", 2.0F).forGetter(Camouflage::seconds)
		).apply(instance, Camouflage::new));

		@Override
		public String type() {
			return "camouflage";
		}
	}

	/**
	 * A sleep until the morning restores all hunger and health.
	 */
	record SleepRestore() implements GeneEffect {
		public static final MapCodec<SleepRestore> CODEC = MapCodec.unit(new SleepRestore());

		@Override
		public String type() {
			return "sleep_restore";
		}
	}

	/**
	 * After a sleep, the player gets the status effect for the seconds.
	 */
	record AfterSleep(Holder<MobEffect> effect, float seconds, int amplifier) implements GeneEffect {
		public static final MapCodec<AfterSleep> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(AfterSleep::effect),
				Codec.FLOAT.optionalFieldOf("seconds", 60.0F).forGetter(AfterSleep::seconds),
				Codec.INT.optionalFieldOf("amplifier", 0).forGetter(AfterSleep::amplifier)
		).apply(instance, AfterSleep::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new AfterSleep(effect, (float) (seconds * factor), amplifier);
		}

		@Override
		public String type() {
			return "after_sleep";
		}
	}

	/**
	 * Tame animals of the player in the radius heal the player by the amount, one time in each interval.
	 */
	record Symbiosis(float radius, float heal, float intervalSeconds) implements GeneEffect {
		public static final MapCodec<Symbiosis> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("radius", 8.0F).forGetter(Symbiosis::radius),
				Codec.FLOAT.optionalFieldOf("heal", 1.0F).forGetter(Symbiosis::heal),
				Codec.FLOAT.optionalFieldOf("interval_seconds", 10.0F).forGetter(Symbiosis::intervalSeconds)
		).apply(instance, Symbiosis::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new Symbiosis(radius, (float) (heal * factor), intervalSeconds);
		}

		@Override
		public String type() {
			return "symbiosis";
		}
	}

	/**
	 * The player takes this part of the damage of its tame animals in the radius.
	 */
	record SharedDamage(float part, float radius) implements GeneEffect {
		public static final MapCodec<SharedDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("part", 0.25F).forGetter(SharedDamage::part),
				Codec.FLOAT.optionalFieldOf("radius", 8.0F).forGetter(SharedDamage::radius)
		).apply(instance, SharedDamage::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new SharedDamage((float) (part * factor), radius);
		}

		@Override
		public String type() {
			return "shared_damage";
		}
	}

	/**
	 * Each bad effect that the player survives is shorter the next time, by the step, to the max.
	 */
	record ImmuneMemory(float step, float max) implements GeneEffect {
		public static final MapCodec<ImmuneMemory> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("step", 0.2F).forGetter(ImmuneMemory::step),
				Codec.FLOAT.optionalFieldOf("max", 0.6F).forGetter(ImmuneMemory::max)
		).apply(instance, ImmuneMemory::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new ImmuneMemory((float) (step * factor), (float) (max * factor));
		}

		@Override
		public String type() {
			return "immune_memory";
		}
	}

	/**
	 * Multiplies the time of the good effects of the player.
	 */
	record GoodEffects(float multiplier) implements GeneEffect {
		public static final MapCodec<GoodEffects> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.fieldOf("multiplier").forGetter(GoodEffects::multiplier)
		).apply(instance, GoodEffects::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new GoodEffects((float) (1.0 + (multiplier - 1.0) * factor));
		}

		@Override
		public String type() {
			return "good_effects";
		}
	}

	/**
	 * No bad effect from the food items of the tag originofspawns:tough_stomach.
	 */
	record ToughStomach() implements GeneEffect {
		public static final MapCodec<ToughStomach> CODEC = MapCodec.unit(new ToughStomach());

		@Override
		public String type() {
			return "tough_stomach";
		}
	}

	/**
	 * Multiplies the time of the effects of golden apples.
	 */
	record GoldenApple(float multiplier) implements GeneEffect {
		public static final MapCodec<GoldenApple> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.fieldOf("multiplier").forGetter(GoldenApple::multiplier)
		).apply(instance, GoldenApple::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new GoldenApple((float) (1.0 + (multiplier - 1.0) * factor));
		}

		@Override
		public String type() {
			return "golden_apple";
		}
	}

	/**
	 * The player gives light of this level.
	 */
	record GlowLight(int level) implements GeneEffect {
		public static final MapCodec<GlowLight> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.INT.optionalFieldOf("level", 10).forGetter(GlowLight::level)
		).apply(instance, GlowLight::new));

		@Override
		public String type() {
			return "glow_light";
		}
	}

	/**
	 * The mobs of the tag do not target the player until it attacks one of them.
	 */
	record MimicScent(TagKey<EntityType<?>> mobs) implements GeneEffect {
		public static final MapCodec<MimicScent> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				TagKey.hashedCodec(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(MimicScent::mobs)
		).apply(instance, MimicScent::new));

		@Override
		public String type() {
			return "mimic_scent";
		}
	}

	/**
	 * Multiplies the prices of villager trades.
	 */
	record TradePenalty(float multiplier) implements GeneEffect {
		public static final MapCodec<TradePenalty> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.fieldOf("multiplier").forGetter(TradePenalty::multiplier)
		).apply(instance, TradePenalty::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new TradePenalty((float) (1.0 + (multiplier - 1.0) * factor));
		}

		@Override
		public String type() {
			return "trade_penalty";
		}
	}

	/**
	 * Iron golems in the radius are angry at the player.
	 */
	record GolemAnger(float radius) implements GeneEffect {
		public static final MapCodec<GolemAnger> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.FLOAT.optionalFieldOf("radius", 16.0F).forGetter(GolemAnger::radius)
		).apply(instance, GolemAnger::new));

		@Override
		public String type() {
			return "golem_anger";
		}
	}

	/**
	 * The sun does not set the mob on fire while the state is true. With {@code after_water_seconds} above 0, this
	 * acts only in the seconds after the mob was last in water.
	 */
	record SunProof(When when, float afterWaterSeconds) implements GeneEffect {
		public static final MapCodec<SunProof> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(SunProof::when),
				Codec.floatRange(0.0F, 3600.0F).optionalFieldOf("after_water_seconds", 0.0F)
						.forGetter(SunProof::afterWaterSeconds)
		).apply(instance, SunProof::new));

		@Override
		public String type() {
			return "sun_proof";
		}
	}

	/**
	 * The mob does not freeze in powder snow, and freezing does not change it, for example a skeleton into a stray.
	 */
	record FreezeImmune() implements GeneEffect {
		public static final MapCodec<FreezeImmune> CODEC = MapCodec.unit(new FreezeImmune());

		@Override
		public String type() {
			return "freeze_immune";
		}
	}

	/**
	 * Multiplies the chance that a hurt witch drinks a potion of Healing, while the state is true. In vanilla, the
	 * chance is 5% in each tick.
	 */
	record HealDrinkRate(float multiplier, When when) implements GeneEffect {
		public static final MapCodec<HealDrinkRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 20.0F).fieldOf("multiplier").forGetter(HealDrinkRate::multiplier),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(HealDrinkRate::when)
		).apply(instance, HealDrinkRate::new));

		@Override
		public String type() {
			return "heal_drink_rate";
		}
	}

	/**
	 * When a player milks the mob with a bucket, or fills a bowl at a mooshroom, a second empty container from the stack in
	 * the hand also fills, with this chance. With one container in the hand, nothing more happens. The largest chance
	 * counts. Dairies: 0.2, 0.3, 0.5. Full Udder: 1.
	 */
	record ExtraMilk(float chance) implements GeneEffect {
		public static final MapCodec<ExtraMilk> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(ExtraMilk::chance)
		).apply(instance, ExtraMilk::new));

		@Override
		public String type() {
			return "extra_milk";
		}
	}

	/**
	 * The milk bucket or the stew that a player gets from the mob also gives an effect. The milk keeps its vanilla
	 * effect: it first removes all effects, and then it gives this effect. Cream Milk: Regeneration for 5 seconds.
	 */
	record MilkEffect(Holder<MobEffect> effect, float seconds, int amplifier) implements GeneEffect {
		public static final MapCodec<MilkEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(MilkEffect::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(MilkEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(MilkEffect::amplifier)
		).apply(instance, MilkEffect::new));

		@Override
		public String type() {
			return "milk_effect";
		}
	}

	/**
	 * The mob gives milk, or stew, only one time in this many seconds. The largest time counts. Drovers: 30, 45, 60.
	 */
	record MilkCooldown(float seconds) implements GeneEffect {
		public static final MapCodec<MilkCooldown> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(MilkCooldown::seconds)
		).apply(instance, MilkCooldown::new));

		@Override
		public String type() {
			return "milk_cooldown";
		}
	}

	/**
	 * Changes the drops of the mob when it dies. A positive count adds this many of the item, with the chance. A
	 * negative count takes this many of the item away, but the mob still drops at least one of it. A mob that dies on
	 * fire drops the smelted item, as in vanilla. Beefers: beef +2, +1, and +1 with a chance of 0.5.
	 */
	record Drops(Holder<Item> item, int count, float chance) implements GeneEffect {
		public static final MapCodec<Drops> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Item.CODEC.fieldOf("item").forGetter(Drops::item),
				Codec.intRange(-16, 16).fieldOf("count").forGetter(Drops::count),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(Drops::chance)
		).apply(instance, Drops::new));

		@Override
		public String type() {
			return "drops";
		}
	}

	/**
	 * When a player shears the mob, it drops this many more of the item that the shears give, with the chance. A negative
	 * count takes this many away, but the shears still give at least one. A Hider mooshroom: 1 more mushroom. Fleecers:
	 * 1 with a chance of 0.5, 1, and 2 more wool. Muttoners: 1 less wool.
	 */
	record ShearDrops(int count, float chance) implements GeneEffect {
		public static final MapCodec<ShearDrops> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(-16, 16).optionalFieldOf("count", 1).forGetter(ShearDrops::count),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(ShearDrops::chance)
		).apply(instance, ShearDrops::new));

		@Override
		public String type() {
			return "shear_drops";
		}
	}

	/**
	 * The babies of the same species in the radius grow up faster: the multiplier gives the speed of their growth. A
	 * baby takes the aura one time each second, also near more than one mob with the aura. Wet Nurse: 2 in 8 blocks.
	 */
	record GrowthAura(float radius, float multiplier, boolean allAnimals, boolean atWorkstation) implements GeneEffect {
		public GrowthAura(float radius, float multiplier) {
			this(radius, multiplier, false, false);
		}

		public static final MapCodec<GrowthAura> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 8.0F).forGetter(GrowthAura::radius),
				Codec.floatRange(1.0F, 10.0F).fieldOf("multiplier").forGetter(GrowthAura::multiplier),
				Codec.BOOL.optionalFieldOf("all_animals", false).forGetter(GrowthAura::allAnimals),
				Codec.BOOL.optionalFieldOf("at_workstation", false).forGetter(GrowthAura::atWorkstation)
		).apply(instance, GrowthAura::new));

		@Override
		public String type() {
			return "growth_aura";
		}
	}

	/**
	 * A baby of the mob grows up faster: it starts with its age divided by the multiplier. A multiplier under 1 makes it
	 * grow slower. When a player feeds a baby with this effect, the food makes it grow the food multiplier times as much.
	 * Quick Fattening: 1.5 and 2. Scuters of the turtle: 0.91, 0.87, and 0.83, 10%, 15%, and 20% slower.
	 */
	record CalfGrowth(float multiplier, float foodMultiplier) implements GeneEffect {
		public static final MapCodec<CalfGrowth> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("multiplier", 1.0F).forGetter(CalfGrowth::multiplier),
				Codec.floatRange(1.0F, 10.0F).optionalFieldOf("food_multiplier", 1.0F).forGetter(CalfGrowth::foodMultiplier)
		).apply(instance, CalfGrowth::new));

		@Override
		public String type() {
			return "calf_growth";
		}
	}

	/**
	 * Multiplies the time that the mob panics after a hurt. A vanilla mob panics while the hurt is less than 2 seconds
	 * old. The largest multiplier counts. Hornbearers: 3, 2.5, 2.
	 */
	record PanicTime(float multiplier) implements GeneEffect {
		public static final MapCodec<PanicTime> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(PanicTime::multiplier)
		).apply(instance, PanicTime::new));

		@Override
		public String type() {
			return "panic_time";
		}
	}

	/**
	 * When something hurts the mob, the mobs of its species in the radius panic with it for the seconds, and they run
	 * faster by the speed part. Herd Panic: 12 blocks, 0.2.
	 */
	record PanicCall(float radius, float speed, float seconds) implements GeneEffect {
		public static final MapCodec<PanicCall> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 12.0F).forGetter(PanicCall::radius),
				Codec.floatRange(0.0F, 2.0F).optionalFieldOf("speed", 0.0F).forGetter(PanicCall::speed),
				Codec.floatRange(0.5F, 60.0F).optionalFieldOf("seconds", 4.0F).forGetter(PanicCall::seconds)
		).apply(instance, PanicCall::new));

		@Override
		public String type() {
			return "panic_call";
		}
	}

	/**
	 * When a hostile mob comes in the radius of a baby of the same species, the mob charges it and hits it for the damage,
	 * one time each cooldown. The mob looks for babies in the range. It is not angry at players. Herd Guard: 4 blocks, 2
	 * damage, 3 seconds.
	 */
	record GuardYoung(float radius, float damage, float cooldownSeconds, float range) implements GeneEffect {
		public static final MapCodec<GuardYoung> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 16.0F).optionalFieldOf("radius", 4.0F).forGetter(GuardYoung::radius),
				Codec.floatRange(0.0F, 40.0F).optionalFieldOf("damage", 2.0F).forGetter(GuardYoung::damage),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 3.0F).forGetter(GuardYoung::cooldownSeconds),
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("range", 12.0F).forGetter(GuardYoung::range)
		).apply(instance, GuardYoung::new));

		@Override
		public String type() {
			return "guard_young";
		}
	}

	/**
	 * The mob does not burn longer than this many seconds after it leaves the fire. The smallest time counts.
	 * Sunbleached Hide: 2.
	 */
	record BurnLimit(float seconds) implements GeneEffect {
		public static final MapCodec<BurnLimit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 60.0F).fieldOf("seconds").forGetter(BurnLimit::seconds)
		).apply(instance, BurnLimit::new));

		@Override
		public String type() {
			return "burn_limit";
		}
	}

	/**
	 * When the wool of a sheared sheep grows back, it has this color with the chance, not its dye. With no color, the wool
	 * takes the natural color: the color that the sheep had before a player dyed it. Tinters: natural with 0.5, 0.4,
	 * 0.25. Dusk Fleece: gray. Sand Fleece: brown.
	 */
	record WoolColor(Optional<net.minecraft.world.item.DyeColor> color, float chance) implements GeneEffect {
		public static final MapCodec<WoolColor> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				net.minecraft.world.item.DyeColor.CODEC.optionalFieldOf("color").forGetter(WoolColor::color),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(WoolColor::chance)
		).apply(instance, WoolColor::new));

		@Override
		public String type() {
			return "wool_color";
		}
	}

	/**
	 * A sheared sheep must eat grass this many times before its wool grows back. The largest count counts. Long Staple: 2.
	 */
	record RegrowMeals(int count) implements GeneEffect {
		public static final MapCodec<RegrowMeals> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 16).fieldOf("count").forGetter(RegrowMeals::count)
		).apply(instance, RegrowMeals::new));

		@Override
		public String type() {
			return "regrow_meals";
		}
	}

	/**
	 * When a player feeds the sheared sheep its food, its wool grows back at once. The food still makes it ready to breed.
	 * Hay Belly.
	 */
	record FeedRegrow() implements GeneEffect {
		public static final MapCodec<FeedRegrow> CODEC = MapCodec.unit(new FeedRegrow());

		@Override
		public String type() {
			return "feed_regrow";
		}
	}

	/**
	 * The mob starts to eat grass this many times as often. The largest multiplier counts. Croppers: 1.25, 1.5, 2.
	 */
	record GrazeRate(float multiplier) implements GeneEffect {
		public static final MapCodec<GrazeRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 20.0F).fieldOf("multiplier").forGetter(GrazeRate::multiplier)
		).apply(instance, GrazeRate::new));

		@Override
		public String type() {
			return "graze_rate";
		}
	}

	/**
	 * When the mob eats a grass block, each grass block in the radius around it also turns to dirt, with the chance.
	 * Croppers: 0.2, 0.15, 0.1 in 1 block. Quick Graze: 1 in 1 block, a 3 by 3 area.
	 */
	record GrazeStrip(float chance, int radius) implements GeneEffect {
		public static final MapCodec<GrazeStrip> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(GrazeStrip::chance),
				Codec.intRange(1, 4).optionalFieldOf("radius", 1).forGetter(GrazeStrip::radius)
		).apply(instance, GrazeStrip::new));

		@Override
		public String type() {
			return "graze_strip";
		}
	}

	/**
	 * The hunters target the mob only in this many blocks while the state is true. With {@code hostile}, the hostile mobs
	 * also count as hunters. Tinters: wolves in 14, 12, and 8 blocks. Dusk Fleece: wolves and hostile mobs in 6 blocks at
	 * night.
	 */
	record HiddenFromHunters(float blocks, HolderSet<EntityType<?>> hunters, boolean hostile, When when, float vertical)
			implements GeneEffect {
		public HiddenFromHunters(float blocks, HolderSet<EntityType<?>> hunters, boolean hostile, When when) {
			this(blocks, hunters, hostile, when, 0.0F);
		}

		public static final MapCodec<HiddenFromHunters> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 128.0F).fieldOf("blocks").forGetter(HiddenFromHunters::blocks),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("hunters",
						HolderSet.direct(net.minecraft.world.entity.EntityTypes.WOLF.builtInRegistryHolder()))
						.forGetter(HiddenFromHunters::hunters),
				Codec.BOOL.optionalFieldOf("hostile", false).forGetter(HiddenFromHunters::hostile),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(HiddenFromHunters::when),
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("vertical", 0.0F).forGetter(HiddenFromHunters::vertical)
		).apply(instance, HiddenFromHunters::new));

		@Override
		public String type() {
			return "hidden_from_hunters";
		}
	}

	/**
	 * The mob does not panic while a player that holds its food is in the radius. Shepherd Bond: 8 blocks.
	 */
	record CalmNearTempter(float radius) implements GeneEffect {
		public static final MapCodec<CalmNearTempter> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 8.0F).forGetter(CalmNearTempter::radius)
		).apply(instance, CalmNearTempter::new));

		@Override
		public String type() {
			return "calm_near_tempter";
		}
	}

	/**
	 * While the mob follows a player that holds its food, the mobs of its species in the radius follow that player too.
	 * Bellwether: 16 blocks.
	 */
	record TemptCall(float radius) implements GeneEffect {
		public static final MapCodec<TemptCall> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 16.0F).forGetter(TemptCall::radius)
		).apply(instance, TemptCall::new));

		@Override
		public String type() {
			return "tempt_call";
		}
	}

	/**
	 * When the mob starts to panic, it gets one jump with the chance: the next time that it runs into a block on the
	 * ground in this panic, it jumps this many blocks high, for example over a fence. Crag Foot: 0.05 and 1.5 blocks.
	 */
	record PanicJump(float chance, float blocks) implements GeneEffect {
		public static final MapCodec<PanicJump> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(PanicJump::chance),
				Codec.floatRange(0.5F, 4.0F).optionalFieldOf("blocks", 1.5F).forGetter(PanicJump::blocks)
		).apply(instance, PanicJump::new));

		@Override
		public String type() {
			return "panic_jump";
		}
	}

	/**
	 * When a player shears the sheep, it also drops this much wool of its second color: the natural color of its other
	 * parent. A sheep from the pool takes a random natural color of its biome. Piebald: 1.
	 */
	record ShearSecondColor(int count) implements GeneEffect {
		public static final MapCodec<ShearSecondColor> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 16).optionalFieldOf("count", 1).forGetter(ShearSecondColor::count)
		).apply(instance, ShearSecondColor::new));

		@Override
		public String type() {
			return "shear_second_color";
		}
	}

	/**
	 * When the mob breeds, a second baby comes with this chance. It takes its genes from the same parents, by the same
	 * rules, with its own roll. The largest chance of the two parents counts. Twin Litter: 0.25.
	 */
	record ExtraLitter(float chance) implements GeneEffect {
		public static final MapCodec<ExtraLitter> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(ExtraLitter::chance)
		).apply(instance, ExtraLitter::new));

		@Override
		public String type() {
			return "extra_litter";
		}
	}

	/**
	 * On a block of the tag, the mob digs up one of the items, one time in this many seconds. It digs only while no player
	 * rides it. The item drops on the ground. Rooters: 900, 600, 300 seconds. Truffle Snout: 600.
	 */
	record DigUp(float intervalSeconds, List<Holder<Item>> items, TagKey<net.minecraft.world.level.block.Block> blocks)
			implements GeneEffect {
		public static final MapCodec<DigUp> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 36000.0F).fieldOf("interval_seconds").forGetter(DigUp::intervalSeconds),
				Item.CODEC.listOf(1, 16).optionalFieldOf("items", List.of(
						net.minecraft.world.item.Items.POTATO.builtInRegistryHolder(),
						net.minecraft.world.item.Items.CARROT.builtInRegistryHolder(),
						net.minecraft.world.item.Items.BROWN_MUSHROOM.builtInRegistryHolder())).forGetter(DigUp::items),
				TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("blocks", TagKey.create(Registries.BLOCK,
						net.minecraft.resources.Identifier.fromNamespaceAndPath("originofspawns", "rootable")))
						.forGetter(DigUp::blocks)
		).apply(instance, DigUp::new));

		@Override
		public String type() {
			return "dig_up";
		}
	}

	/**
	 * When the mob digs up an item, the block where it digs turns to coarse dirt, and this many grass blocks next to it
	 * turn to dirt. Rooters: 2, 1, 0. Truffle Snout: 0.
	 */
	record DigScar(int strip) implements GeneEffect {
		public static final MapCodec<DigScar> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(0, 8).optionalFieldOf("strip", 0).forGetter(DigScar::strip)
		).apply(instance, DigScar::new));

		@Override
		public String type() {
			return "dig_scar";
		}
	}

	/**
	 * Each item that the mob digs up or eats from the ground gives it one more of the item in its death drops, up to the
	 * largest count. The count lasts until the mob dies. Mast Fattening: raw porkchop, 3.
	 */
	record Fattening(Holder<Item> item, int max) implements GeneEffect {
		public static final MapCodec<Fattening> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Item.CODEC.fieldOf("item").forGetter(Fattening::item),
				Codec.intRange(1, 16).optionalFieldOf("max", 3).forGetter(Fattening::max)
		).apply(instance, Fattening::new));

		@Override
		public String type() {
			return "fattening";
		}
	}

	/**
	 * The mob walks to the items of the tag on the ground in the radius, and eats them. Each item heals it. Gleaner:
	 * carrots, potatoes, beetroots, and apples in 8 blocks, 2 health each.
	 */
	record Glean(float radius, float heal, TagKey<Item> items) implements GeneEffect {
		public static final MapCodec<Glean> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("radius", 8.0F).forGetter(Glean::radius),
				Codec.floatRange(0.0F, 40.0F).optionalFieldOf("heal", 2.0F).forGetter(Glean::heal),
				TagKey.hashedCodec(Registries.ITEM).optionalFieldOf("items", TagKey.create(Registries.ITEM,
						net.minecraft.resources.Identifier.fromNamespaceAndPath("originofspawns", "gleanable")))
						.forGetter(Glean::items)
		).apply(instance, Glean::new));

		@Override
		public String type() {
			return "glean";
		}
	}

	/**
	 * The mob tramples farmland when it walks on it, and the farmland turns to dirt. Gleaner.
	 */
	record TrampleFarmland() implements GeneEffect {
		public static final MapCodec<TrampleFarmland> CODEC = MapCodec.unit(new TrampleFarmland());

		@Override
		public String type() {
			return "trample_farmland";
		}
	}

	/**
	 * Multiplies the time of the boost that a carrot on a stick gives the mob. The vanilla boost lasts 7 to 49 seconds.
	 * More than one effect multiplies together. Long Boost: 2.
	 */
	record BoostTime(float multiplier) implements GeneEffect {
		public static final MapCodec<BoostTime> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).fieldOf("multiplier").forGetter(BoostTime::multiplier)
		).apply(instance, BoostTime::new));

		@Override
		public String type() {
			return "boost_time";
		}
	}

	/**
	 * The mob holds its breath under water this many times as long. More than one effect multiplies together. Deep
	 * Wallow: 2.
	 */
	record Breath(float multiplier) implements GeneEffect {
		public static final MapCodec<Breath> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 20.0F).fieldOf("multiplier").forGetter(Breath::multiplier)
		).apply(instance, Breath::new));

		@Override
		public String type() {
			return "breath";
		}
	}

	/**
	 * The mob lays eggs this many times as often: the multiplier divides the time between two eggs. More than one effect
	 * multiplies together. Layers: 1.25, 1.5, 2. Broilers: 0.8, 0.85, 0.9.
	 */
	record EggRate(float multiplier) implements GeneEffect {
		public static final MapCodec<EggRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 20.0F).fieldOf("multiplier").forGetter(EggRate::multiplier)
		).apply(instance, EggRate::new));

		@Override
		public String type() {
			return "egg_rate";
		}
	}

	/**
	 * The mob lays no egg while a baby of its species is in the radius. Broody Hen: 8 blocks.
	 */
	record NoEggNearYoung(float radius) implements GeneEffect {
		public static final MapCodec<NoEggNearYoung> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 8.0F).forGetter(NoEggNearYoung::radius)
		).apply(instance, NoEggNearYoung::new));

		@Override
		public String type() {
			return "no_egg_near_young";
		}
	}

	/**
	 * The eggs that the mob lays hatch a chick with this chance when a player throws them, not 1 in 8. The chance of 4
	 * chicks stays as in vanilla. The egg keeps the chance, so it does not stack with plain eggs. Double Yolk: 0.25.
	 */
	record EggHatch(float chance) implements GeneEffect {
		public static final MapCodec<EggHatch> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(EggHatch::chance)
		).apply(instance, EggHatch::new));

		@Override
		public String type() {
			return "egg_hatch";
		}
	}

	/**
	 * An adult mob drops one of the item each time this many seconds pass, as a chicken lays an egg, while the state is
	 * true. The shortest time counts. Plumers: a feather each 2400, 1800, 1200 seconds. Shed Scute of the turtle: a scute
	 * each 1200 seconds in water.
	 */
	record TimedDrop(Holder<Item> item, float intervalSeconds, When when) implements GeneEffect {
		public static final MapCodec<TimedDrop> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Item.CODEC.fieldOf("item").forGetter(TimedDrop::item),
				Codec.floatRange(1.0F, 36000.0F).fieldOf("interval_seconds").forGetter(TimedDrop::intervalSeconds),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(TimedDrop::when)
		).apply(instance, TimedDrop::new));

		@Override
		public String type() {
			return "timed_drop";
		}
	}

	/**
	 * When something hurts the mob, it flies this many blocks up and away from the attacker. The largest height counts.
	 * Flutterers: 1.5, 2, 3. Flap Escape: 3.
	 */
	record FleeFlight(float blocks) implements GeneEffect {
		public static final MapCodec<FleeFlight> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 8.0F).fieldOf("blocks").forGetter(FleeFlight::blocks)
		).apply(instance, FleeFlight::new));

		@Override
		public String type() {
			return "flee_flight";
		}
	}

	/**
	 * A chicken does not flap its wings: it falls at the speed of other mobs. Heavy Shank.
	 */
	record NoFlap() implements GeneEffect {
		public static final MapCodec<NoFlap> CODEC = MapCodec.unit(new NoFlap());

		@Override
		public String type() {
			return "no_flap";
		}
	}

	/**
	 * A chicken falls slower by the fall multiplier, and it glides forward this many blocks for each block down. Long
	 * Wing: 0.5 and 3.
	 */
	record Glide(float fallMultiplier, float forward) implements GeneEffect {
		public static final MapCodec<Glide> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 1.0F).optionalFieldOf("fall_multiplier", 0.5F).forGetter(Glide::fallMultiplier),
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("forward", 3.0F).forGetter(Glide::forward)
		).apply(instance, Glide::new));

		@Override
		public String type() {
			return "glide";
		}
	}

	/**
	 * At night, the mob flies up to sit on a fence or on leaves in the radius. At dawn, it comes down. High Roost: 4
	 * blocks.
	 */
	record Roost(float radius) implements GeneEffect {
		public static final MapCodec<Roost> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 16.0F).optionalFieldOf("radius", 4.0F).forGetter(Roost::radius)
		).apply(instance, Roost::new));

		@Override
		public String type() {
			return "roost";
		}
	}

	/**
	 * When one of the attackers hits the mob in melee, the mob pecks back for the damage, with the chance. Gamecocks:
	 * 1 with 0.5, 1, and 2 against a fox, a cat, or an ocelot. Game Peck: 2.
	 */
	record PeckBack(float damage, float chance, HolderSet<EntityType<?>> attackers) implements GeneEffect {
		public static final MapCodec<PeckBack> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 40.0F).fieldOf("damage").forGetter(PeckBack::damage),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(PeckBack::chance),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("attackers", HolderSet.direct(
						net.minecraft.world.entity.EntityTypes.FOX.builtInRegistryHolder(),
						net.minecraft.world.entity.EntityTypes.CAT.builtInRegistryHolder(),
						net.minecraft.world.entity.EntityTypes.OCELOT.builtInRegistryHolder())).forGetter(PeckBack::attackers)
		).apply(instance, PeckBack::new));

		@Override
		public String type() {
			return "peck_back";
		}
	}

	/**
	 * When a threat comes in the radius, the mob calls, and the mobs of its species in the call radius panic for the
	 * seconds. Dawn Crow: a fox in 8 blocks, the chickens in 16 blocks.
	 */
	record AlarmCall(HolderSet<EntityType<?>> threats, float radius, float callRadius, float seconds) implements GeneEffect {
		public static final MapCodec<AlarmCall> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("threats", HolderSet.direct(
						net.minecraft.world.entity.EntityTypes.FOX.builtInRegistryHolder())).forGetter(AlarmCall::threats),
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 8.0F).forGetter(AlarmCall::radius),
				Codec.floatRange(0.5F, 48.0F).optionalFieldOf("call_radius", 16.0F).forGetter(AlarmCall::callRadius),
				Codec.floatRange(0.5F, 60.0F).optionalFieldOf("seconds", 4.0F).forGetter(AlarmCall::seconds)
		).apply(instance, AlarmCall::new));

		@Override
		public String type() {
			return "alarm_call";
		}
	}

	/**
	 * The mob sees a predator only in this many blocks. It acts on the alarm call. The smallest range counts. Topknot: 4.
	 */
	record PredatorSight(float blocks) implements GeneEffect {
		public static final MapCodec<PredatorSight> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 64.0F).fieldOf("blocks").forGetter(PredatorSight::blocks)
		).apply(instance, PredatorSight::new));

		@Override
		public String type() {
			return "predator_sight";
		}
	}

	/**
	 * The mob calls loudly at each dawn, and players hear it in the radius. Dawn Crow: 48 blocks.
	 */
	record DawnCall(float radius) implements GeneEffect {
		public static final MapCodec<DawnCall> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(16.0F, 128.0F).optionalFieldOf("radius", 48.0F).forGetter(DawnCall::radius)
		).apply(instance, DawnCall::new));

		@Override
		public String type() {
			return "dawn_call";
		}
	}

	/**
	 * After the action, the attribute of the mob changes by the amount for the seconds. A new action starts the time
	 * again. Bolt: 20% more jump strength for 5 seconds after a hurt.
	 */
	record AttributeAfter(Action action, Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation,
			float seconds) implements GeneEffect {
		public static final MapCodec<AttributeAfter> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Action.CODEC.fieldOf("action").forGetter(AttributeAfter::action),
				Attribute.CODEC.fieldOf("attribute").forGetter(AttributeAfter::attribute),
				Codec.DOUBLE.fieldOf("amount").forGetter(AttributeAfter::amount),
				AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(AttributeAfter::operation),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(AttributeAfter::seconds)
		).apply(instance, AttributeAfter::new));

		@Override
		public GeneEffect scaled(double factor) {
			return new AttributeAfter(action, attribute, amount * factor, operation, seconds);
		}

		@Override
		public String type() {
			return "attribute_after";
		}
	}

	/**
	 * Multiplies the chance that a horse rears when something hurts it. The vanilla chance is 1 in 3. A multiplier of 0
	 * stops the rear. More than one effect multiplies together. Warhorses: 0.5, 0, 0. Cool Head: 0.
	 */
	record RearChance(float multiplier) implements GeneEffect {
		public static final MapCodec<RearChance> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 3.0F).fieldOf("multiplier").forGetter(RearChance::multiplier)
		).apply(instance, RearChance::new));

		@Override
		public String type() {
			return "rear_chance";
		}
	}

	/**
	 * Multiplies the fall damage of the riders of a horse when the horse lands, and the fall damage of a rider of another
	 * mob. More than one effect multiplies together. Float Shell of the nautilus: 0.
	 * Light Landing: 0.5.
	 */
	record RiderFall(float multiplier) implements GeneEffect {
		public static final MapCodec<RiderFall> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(RiderFall::multiplier)
		).apply(instance, RiderFall::new));

		@Override
		public String type() {
			return "rider_fall";
		}
	}

	/**
	 * Multiplies the push of the mob in the air. A ridden horse pushes with a tenth of its speed in the air, so it slows
	 * down in a jump. A multiplier of 2.6 keeps the speed that it has on the ground. Clean Jump: 2.6.
	 */
	record AirSpeed(float multiplier) implements GeneEffect {
		public static final MapCodec<AirSpeed> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(AirSpeed::multiplier)
		).apply(instance, AirSpeed::new));

		@Override
		public String type() {
			return "air_speed";
		}
	}

	/**
	 * While a player rides the mob at the minimum speed or more, it pushes the hostile mobs in its path this many blocks
	 * aside, and hurts them for the damage. Ram Charge: 2 blocks, 2 damage.
	 */
	record RamPath(float damage, float blocks, float minSpeed) implements GeneEffect {
		public static final MapCodec<RamPath> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 40.0F).optionalFieldOf("damage", 2.0F).forGetter(RamPath::damage),
				Codec.floatRange(0.5F, 8.0F).optionalFieldOf("blocks", 2.0F).forGetter(RamPath::blocks),
				Codec.floatRange(0.0F, 2.0F).optionalFieldOf("min_speed", 0.2F).forGetter(RamPath::minSpeed)
		).apply(instance, RamPath::new));

		@Override
		public String type() {
			return "ram_path";
		}
	}

	/**
	 * Multiplies the armor that the body armor of the mob gives, for example horse armor. With no body armor, it does
	 * nothing. More than one effect multiplies together. Barding Frame: 1.5.
	 */
	record Barding(float multiplier) implements GeneEffect {
		public static final MapCodec<Barding> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(Barding::multiplier)
		).apply(instance, Barding::new));

		@Override
		public String type() {
			return "barding";
		}
	}

	/**
	 * While a player rides the mob, it needs this many seconds to reach its full speed: it starts at 40% of its speed and
	 * gains the rest along the time. When it stops, it starts again. The longest time counts. Stayers: 4, 3, 2.
	 */
	record Acceleration(float seconds) implements GeneEffect {
		public static final MapCodec<Acceleration> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 60.0F).fieldOf("seconds").forGetter(Acceleration::seconds)
		).apply(instance, Acceleration::new));

		@Override
		public String type() {
			return "acceleration";
		}
	}

	/**
	 * When a tame mob is farther than the blocks from the fence where it last stood on a lead, it walks back to that
	 * fence. It does not walk back while a player rides it or while it is on a lead. Homing Sense: 64.
	 */
	record Homing(float blocks) implements GeneEffect {
		public static final MapCodec<Homing> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(4.0F, 256.0F).optionalFieldOf("blocks", 64.0F).forGetter(Homing::blocks)
		).apply(instance, Homing::new));

		@Override
		public String type() {
			return "homing";
		}
	}

	/**
	 * The dash of a camel or a nautilus charges this many times as fast: the multiplier divides the wait after a dash
	 * before the next dash. Quick Jet of the nautilus: 2. More than one effect multiplies together. Lopers: 1.25, 1.5, 2. Quick Recovery: 2.
	 */
	record DashCharge(float multiplier) implements GeneEffect {
		public static final MapCodec<DashCharge> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).fieldOf("multiplier").forGetter(DashCharge::multiplier)
		).apply(instance, DashCharge::new));

		@Override
		public String type() {
			return "dash_charge";
		}
	}

	/**
	 * A camel needs this many times as long to stand up. The vanilla stand takes 52 ticks. More than one effect
	 * multiplies together. Trekkers: 2.5, 2, 1.5.
	 */
	record StandTime(float multiplier) implements GeneEffect {
		public static final MapCodec<StandTime> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 10.0F).fieldOf("multiplier").forGetter(StandTime::multiplier)
		).apply(instance, StandTime::new));

		@Override
		public String type() {
			return "stand_time";
		}
	}

	/**
	 * A camel sits down this many times as often. The engine adds sits to the vanilla sits: a standing camel with no rider
	 * that does not move sits down with a chance of the multiplier minus 1, divided by 40, each second. Kickers: 3, 2.5,
	 * 2.
	 */
	record SitRate(float multiplier) implements GeneEffect {
		public static final MapCodec<SitRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 20.0F).fieldOf("multiplier").forGetter(SitRate::multiplier)
		).apply(instance, SitRate::new));

		@Override
		public String type() {
			return "sit_rate";
		}
	}

	/**
	 * The riders of the mob take this part of the damage from mobs while they ride it. With {@code melee_only}, only the
	 * melee hits change. More than one effect multiplies together. Burdeners: 0.85, 0.8, 0.7. High Perch: 0 in melee.
	 */
	record RiderProtection(float multiplier, boolean meleeOnly) implements GeneEffect {
		public static final MapCodec<RiderProtection> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(RiderProtection::multiplier),
				Codec.BOOL.optionalFieldOf("melee_only", false).forGetter(RiderProtection::meleeOnly)
		).apply(instance, RiderProtection::new));

		@Override
		public String type() {
			return "rider_protection";
		}
	}

	/**
	 * When a mob hurts a rider of the mob, the mob kicks that mob for the damage and pushes it back. It does not kick a
	 * player. Sour Temper: 3.
	 */
	record RiderGuard(float damage, float push) implements GeneEffect {
		public static final MapCodec<RiderGuard> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 40.0F).fieldOf("damage").forGetter(RiderGuard::damage),
				Codec.floatRange(0.0F, 5.0F).optionalFieldOf("push", 0.5F).forGetter(RiderGuard::push)
		).apply(instance, RiderGuard::new));

		@Override
		public String type() {
			return "rider_guard";
		}
	}

	/**
	 * After something hurts the mob, a player cannot get on it for the seconds. Sour Temper: 5.
	 */
	record MountLock(float seconds) implements GeneEffect {
		public static final MapCodec<MountLock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).fieldOf("seconds").forGetter(MountLock::seconds)
		).apply(instance, MountLock::new));

		@Override
		public String type() {
			return "mount_lock";
		}
	}

	/**
	 * The mobs of the list flee from the mob in the radius, as a creeper flees from a cat in vanilla. A phantom loses
	 * its target and flies up. With {@code hostile}, all hostile mobs flee too. Hissers: creepers in 8, 9, 12 blocks.
	 * Pest Patrol: spiders in 6. Phantom Ward: phantoms in 32. Brimstoners of the sulfur cube: hostile mobs in 3, 4, 6.
	 */
	record Scare(HolderSet<EntityType<?>> mobs, float radius, boolean hostile) implements GeneEffect {
		public static final MapCodec<Scare> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("mobs", HolderSet.empty()).forGetter(Scare::mobs),
				Codec.floatRange(1.0F, 64.0F).fieldOf("radius").forGetter(Scare::radius),
				Codec.BOOL.optionalFieldOf("hostile", false).forGetter(Scare::hostile)
		).apply(instance, Scare::new));

		public Scare(HolderSet<EntityType<?>> mobs, float radius) {
			this(mobs, radius, false);
		}

		@Override
		public String type() {
			return "scare";
		}
	}

	/**
	 * The owner of the mob heals the amount each interval while it is in the radius of the mob. With {@code still},
	 * the owner must not move for 2 seconds. For an ocelot, the owner is a player near it that it trusts. Hearthcats:
	 * 1 each 10, 8, 6 seconds in 4 blocks. Purr: 1 each 6 seconds in 3 blocks, still.
	 */
	record OwnerRegen(float amount, float intervalSeconds, float radius, boolean still) implements GeneEffect {
		public static final MapCodec<OwnerRegen> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 20.0F).optionalFieldOf("amount", 1.0F).forGetter(OwnerRegen::amount),
				Codec.floatRange(0.5F, 600.0F).fieldOf("interval_seconds").forGetter(OwnerRegen::intervalSeconds),
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 4.0F).forGetter(OwnerRegen::radius),
				Codec.BOOL.optionalFieldOf("still", false).forGetter(OwnerRegen::still)
		).apply(instance, OwnerRegen::new));

		@Override
		public String type() {
			return "owner_regen";
		}
	}

	/**
	 * While the mob is in the owner range of its owner, each hostile mob that comes in the radius of the owner gets the
	 * status effect, one time each cooldown. Spit Hiss: Slowness for 3 seconds, 4 blocks, each 10 seconds.
	 */
	record OwnerAura(Holder<MobEffect> effect, float seconds, float radius, float cooldownSeconds, float ownerRange)
			implements GeneEffect {
		public static final MapCodec<OwnerAura> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(OwnerAura::effect),
				Codec.floatRange(0.05F, 600.0F).fieldOf("seconds").forGetter(OwnerAura::seconds),
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 4.0F).forGetter(OwnerAura::radius),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("cooldown_seconds", 10.0F).forGetter(OwnerAura::cooldownSeconds),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("owner_range", 8.0F).forGetter(OwnerAura::ownerRange)
		).apply(instance, OwnerAura::new));

		@Override
		public String type() {
			return "owner_aura";
		}
	}

	/**
	 * A tame mob teleports to its owner from this many blocks. The vanilla distance is 12. Faithful: 6.
	 */
	record OwnerTeleport(float blocks) implements GeneEffect {
		public static final MapCodec<OwnerTeleport> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(2.0F, 64.0F).fieldOf("blocks").forGetter(OwnerTeleport::blocks)
		).apply(instance, OwnerTeleport::new));

		@Override
		public String type() {
			return "owner_teleport";
		}
	}

	/**
	 * When the owner wakes up next to the cat on the bed, the owner gets the status effect. Bed Warmer: Regeneration
	 * for 30 seconds.
	 */
	record WakeEffect(Holder<MobEffect> effect, float seconds, int amplifier) implements GeneEffect {
		public static final MapCodec<WakeEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(WakeEffect::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(WakeEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(WakeEffect::amplifier)
		).apply(instance, WakeEffect::new));

		@Override
		public String type() {
			return "wake_effect";
		}
	}

	/**
	 * At night, a tame mob that does not sit wanders to places up to this many blocks from its owner. Gifters: 16, 12,
	 * 8. Moonlit Gift: 16.
	 */
	record NightWander(float blocks) implements GeneEffect {
		public static final MapCodec<NightWander> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(2.0F, 64.0F).fieldOf("blocks").forGetter(NightWander::blocks)
		).apply(instance, NightWander::new));

		@Override
		public String type() {
			return "night_wander";
		}
	}

	/**
	 * The morning gift of the cat is a rare gift with the chance. A rare gift is one of the items, and the default items
	 * are a phantom membrane and a rabbit foot. Values from the cat design:
	 * 1. Gifters: 15, 25, and 40 percent.
	 * 2. Rich Gift: 25 percent.
	 */
	record RareGift(float chance, List<net.minecraft.world.item.Item> items) implements GeneEffect {
		public static final MapCodec<RareGift> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(RareGift::chance),
				net.minecraft.core.registries.BuiltInRegistries.ITEM.byNameCodec().listOf(1, 16)
						.optionalFieldOf("items", List.of(net.minecraft.world.item.Items.PHANTOM_MEMBRANE,
								net.minecraft.world.item.Items.RABBIT_FOOT)).forGetter(RareGift::items)
		).apply(instance, RareGift::new));

		@Override
		public String type() {
			return "rare_gift";
		}
	}

	/**
	 * The cat brings its morning gift to its owner at dawn, also when the owner did not sleep. The cat gives one gift each
	 * day. Daily Gift of the cat design.
	 */
	record DailyGift() implements GeneEffect {
		public static final MapCodec<DailyGift> CODEC = MapCodec.unit(new DailyGift());

		@Override
		public String type() {
			return "daily_gift";
		}
	}

	/**
	 * When the mob kills a mob at night, it keeps one drop of that mob. Its next morning gift is that drop, in place of a
	 * vanilla gift. Moonlit Gift of the cat design.
	 */
	record KillGift() implements GeneEffect {
		public static final MapCodec<KillGift> CODEC = MapCodec.unit(new KillGift());

		@Override
		public String type() {
			return "kill_gift";
		}
	}

	/**
	 * A hit of the mob does extra damage when the mob is in the air, and its feet are at least the height above the feet
	 * of the victim. A pounce from a perch is such a hit. Values from the cat design:
	 * 1. Perchers: 1, 2, and 3 extra, from 0.25 blocks.
	 * 2. Ambush Perch: 2 extra, from 2 blocks.
	 */
	record StrikeFromAbove(float extra, float minHeight) implements GeneEffect {
		public static final MapCodec<StrikeFromAbove> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("extra").forGetter(StrikeFromAbove::extra),
				Codec.floatRange(0.0F, 32.0F).optionalFieldOf("min_height", 0.25F).forGetter(StrikeFromAbove::minHeight)
		).apply(instance, StrikeFromAbove::new));

		@Override
		public String type() {
			return "strike_from_above";
		}
	}

	/**
	 * Divides the wait of the mob between two rests on a bed, a chest, or a furnace by the multiplier. A cat with the
	 * multiplier 2 rests on these blocks two times as often. Purr of the cat design: 2.
	 */
	record RestRate(float multiplier) implements GeneEffect {
		public static final MapCodec<RestRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 20.0F).fieldOf("multiplier").forGetter(RestRate::multiplier)
		).apply(instance, RestRate::new));

		@Override
		public String type() {
			return "rest_rate";
		}
	}

	/**
	 * Changes when the mob runs from a mob or a player that it avoids. The mob runs only when the other is nearer than the
	 * vanilla distance minus {@code later}, and not farther than {@code max}. With {@code from_players} false, the mob does
	 * not run from players. Values from the rabbit design:
	 * 1. Charmers: later 4, 3, and 2.
	 * 2. Still Freeze: later 2.
	 * 3. Lop Ears: from_players false, and max 4 as its downside.
	 * A villager uses the same effect for the zombies and the raiders that it runs from. With {@code mobs}, the effect
	 * acts only on the mobs of the list.
	 */
	record FleeRange(float later, float max, boolean fromPlayers, Optional<HolderSet<EntityType<?>>> mobs)
			implements GeneEffect {
		public FleeRange(float later, float max, boolean fromPlayers) {
			this(later, max, fromPlayers, Optional.empty());
		}

		public static final MapCodec<FleeRange> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 32.0F).optionalFieldOf("later", 0.0F).forGetter(FleeRange::later),
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("max", 64.0F).forGetter(FleeRange::max),
				Codec.BOOL.optionalFieldOf("from_players", true).forGetter(FleeRange::fromPlayers),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("mobs").forGetter(FleeRange::mobs)
		).apply(instance, FleeRange::new));

		public boolean actsOn(net.minecraft.world.entity.Entity other) {
			return mobs.map(set -> set.contains(other.getType().builtInRegistryHolder())).orElse(true);
		}

		@Override
		public String type() {
			return "flee_range";
		}
	}

	/**
	 * Divides the wait of a rabbit between two raids on carrot crops, and of a fox between two walks to a berry bush, by
	 * the multiplier. A rabbit with the multiplier 2 eats carrot crops two times as often. Values from the rabbit design:
	 * Bolters 3, 2.5, and 2. Warren Digger and Clover Charm: 2. From the fox design: Berrypickers 3, 2.5, and 2. Berry
	 * Gatherer: 2.
	 */
	record CropRaid(float multiplier) implements GeneEffect {
		public static final MapCodec<CropRaid> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 20.0F).fieldOf("multiplier").forGetter(CropRaid::multiplier)
		).apply(instance, CropRaid::new));

		@Override
		public String type() {
			return "crop_raid";
		}
	}

	/**
	 * While the state is true, the hunters see the mob from the multiplier times their follow range. Each second, a hunter
	 * with no target that sees the mob in that range, but out of its follow range, targets it with the chance. Shadecoats
	 * of the rabbit design: 1.5, 1.4, and 1.25, out of a biome that fits the color.
	 */
	record Conspicuous(float multiplier, HolderSet<EntityType<?>> hunters, float chance, When when) implements GeneEffect {
		public static final MapCodec<Conspicuous> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 4.0F).fieldOf("multiplier").forGetter(Conspicuous::multiplier),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("hunters",
						HolderSet.direct(net.minecraft.world.entity.EntityTypes.WOLF.builtInRegistryHolder()))
						.forGetter(Conspicuous::hunters),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 0.1F).forGetter(Conspicuous::chance),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(Conspicuous::when)
		).apply(instance, Conspicuous::new));

		@Override
		public String type() {
			return "conspicuous";
		}
	}

	/**
	 * When the mob flees on a block of the tag and a mob targets it, it digs in. The mobs that target it lose it, and no
	 * mob targets it for the seconds. It digs in one time in each cooldown. The default blocks are grass and dirt. Warren
	 * Digger of the rabbit design: 5 seconds. Denners of the armadillo: 4, 6, and 10 seconds on sand or dirt.
	 */
	record DigIn(float seconds, float cooldownSeconds, TagKey<net.minecraft.world.level.block.Block> blocks)
			implements GeneEffect {
		public static final MapCodec<DigIn> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 600.0F).fieldOf("seconds").forGetter(DigIn::seconds),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("cooldown_seconds", 30.0F).forGetter(DigIn::cooldownSeconds),
				TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("blocks",
						TagKey.create(Registries.BLOCK, io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("warren_ground")))
						.forGetter(DigIn::blocks)
		).apply(instance, DigIn::new));

		@Override
		public String type() {
			return "dig_in";
		}
	}

	/**
	 * When a player feeds the item to the mob, the player gets the effect. The food still acts as in vanilla. Clover
	 * Charm of the rabbit design: a golden carrot gives Luck for 300 seconds.
	 */
	record FeedEffect(Holder<Item> item, Holder<MobEffect> effect, float seconds, int amplifier) implements GeneEffect {
		public static final MapCodec<FeedEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Item.CODEC.fieldOf("item").forGetter(FeedEffect::item),
				MobEffect.CODEC.fieldOf("effect").forGetter(FeedEffect::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(FeedEffect::seconds),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(FeedEffect::amplifier)
		).apply(instance, FeedEffect::new));

		@Override
		public String type() {
			return "feed_effect";
		}
	}

	/**
	 * The pounce of a fox does the extra damage, and the fox pounces from the range more blocks. A vanilla fox pounces from
	 * 6 blocks. Values from the fox design: Snowdivers 1, 2, and 3 extra. High Pounce: 2 extra and 2 blocks.
	 */
	record Pounce(float extra, float range) implements GeneEffect {
		public static final MapCodec<Pounce> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("extra", 0.0F).forGetter(Pounce::extra),
				Codec.floatRange(0.0F, 16.0F).optionalFieldOf("range", 0.0F).forGetter(Pounce::range)
		).apply(instance, Pounce::new));

		@Override
		public String type() {
			return "pounce";
		}
	}

	/**
	 * When a fox picks up an item, it brings the item to the player that it trusts, with the chance. A wild fox with no
	 * trusted player keeps the item. Values from the fox design: Fetchers 0.3, 0.5, and 1. Soft Mouth: 1.
	 */
	record Fetch(float chance) implements GeneEffect {
		public static final MapCodec<Fetch> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(Fetch::chance)
		).apply(instance, Fetch::new));

		@Override
		public String type() {
			return "fetch";
		}
	}

	/**
	 * The drops of each mob that the mob kills go to its owner. Coop Raider of the fox design.
	 */
	record FetchKills() implements GeneEffect {
		public static final MapCodec<FetchKills> CODEC = MapCodec.unit(new FetchKills());

		@Override
		public String type() {
			return "fetch_kills";
		}
	}

	/**
	 * A fox looks for items in the multiplier times the vanilla 8 blocks, and it takes the items of the tag first.
	 * Magpie Eye of the fox design: 2, gold, emeralds, and diamonds first.
	 */
	record ItemSearch(float multiplier, Optional<TagKey<Item>> prefer) implements GeneEffect {
		public static final MapCodec<ItemSearch> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 8.0F).optionalFieldOf("multiplier", 1.0F).forGetter(ItemSearch::multiplier),
				TagKey.hashedCodec(Registries.ITEM).optionalFieldOf("prefer").forGetter(ItemSearch::prefer)
		).apply(instance, ItemSearch::new));

		@Override
		public String type() {
			return "item_search";
		}
	}

	/**
	 * When a player drops an item in the radius, the mob goes to take it at once, while its mouth is empty. Values from
	 * the fox design: Fetchers 8, 6, and 4. Magpie Eye: 12.
	 */
	record StealDrops(float radius) implements GeneEffect {
		public static final MapCodec<StealDrops> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).fieldOf("radius").forGetter(StealDrops::radius)
		).apply(instance, StealDrops::new));

		@Override
		public String type() {
			return "steal_drops";
		}
	}

	/**
	 * When the mob eats from a berry bush, the count of sweet berries more drops next to the bush, with the chance.
	 * Values from the fox design: Berrypickers 1 with 0.5, 1, and 2. Berry Gatherer: 1.
	 */
	record BerryDrop(int count, float chance) implements GeneEffect {
		public static final MapCodec<BerryDrop> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 16).fieldOf("count").forGetter(BerryDrop::count),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(BerryDrop::chance)
		).apply(instance, BerryDrop::new));

		@Override
		public String type() {
			return "berry_drop";
		}
	}

	/**
	 * When the mob eats from a berry bush, it plants a new sweet berry bush of age 0 on a grass block in the radius, with
	 * the chance. Seed Spreader of the fox design: 0.1 in 4 blocks.
	 */
	record SeedSpread(float chance, float radius) implements GeneEffect {
		public static final MapCodec<SeedSpread> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(SeedSpread::chance),
				Codec.floatRange(1.0F, 16.0F).optionalFieldOf("radius", 4.0F).forGetter(SeedSpread::radius)
		).apply(instance, SeedSpread::new));

		@Override
		public String type() {
			return "seed_spread";
		}
	}

	/**
	 * Each morning, a fox leaves the item in its mouth at the bed of the player that it trusts. Den Cache of the fox
	 * design.
	 */
	record DenCache() implements GeneEffect {
		public static final MapCodec<DenCache> CODEC = MapCodec.unit(new DenCache());

		@Override
		public String type() {
			return "den_cache";
		}
	}

	/**
	 * A fox sleeps the hours longer each day: it can sleep until the hours after dusk. One hour is 1000 ticks. Den Cache
	 * of the fox design: 2.
	 */
	record SleepLonger(float hours) implements GeneEffect {
		public static final MapCodec<SleepLonger> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 12.0F).fieldOf("hours").forGetter(SleepLonger::hours)
		).apply(instance, SleepLonger::new));

		@Override
		public String type() {
			return "sleep_longer";
		}
	}

	/**
	 * A sleeping fox wakes when a player that it does not trust comes in the radius, also a player that sneaks. Light
	 * Sleeper of the fox design: 16 blocks.
	 */
	record LightSleep(float radius) implements GeneEffect {
		public static final MapCodec<LightSleep> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).fieldOf("radius").forGetter(LightSleep::radius)
		).apply(instance, LightSleep::new));

		@Override
		public String type() {
			return "light_sleep";
		}
	}

	/**
	 * A turtle lays the count of eggs more, with the chance. A block of turtle eggs holds 4 eggs, so the extra eggs go to
	 * a second block next to the first. The frogspawn of a frog hatches the count of tadpoles more. Values from the
	 * turtle design: Nesters 1 with 0.5, 1, and 2. Large Clutch: 2. From the frog design: Spawnkeepers 1, 2, and 3. Big
	 * Spawn: 2.
	 */
	record ExtraEggs(int count, float chance) implements GeneEffect {
		public static final MapCodec<ExtraEggs> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 8).fieldOf("count").forGetter(ExtraEggs::count),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(ExtraEggs::chance)
		).apply(instance, ExtraEggs::new));

		@Override
		public String type() {
			return "extra_eggs";
		}
	}

	/**
	 * Mobs do not target the eggs of the turtle, and a mob that walks on them does not break them. A player still breaks
	 * them. Deep Nest of the turtle design.
	 */
	record NestGuard() implements GeneEffect {
		public static final MapCodec<NestGuard> CODEC = MapCodec.unit(new NestGuard());

		@Override
		public String type() {
			return "nest_guard";
		}
	}

	/**
	 * A turtle needs the multiplier times as long to dig its nest. Deep Nest of the turtle design: 2.
	 */
	record NestTime(float multiplier) implements GeneEffect {
		public static final MapCodec<NestTime> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).fieldOf("multiplier").forGetter(NestTime::multiplier)
		).apply(instance, NestTime::new));

		@Override
		public String type() {
			return "nest_time";
		}
	}

	/**
	 * The eggs of a turtle hatch the multiplier times as fast. Sun Clutch of the turtle design: 2.
	 */
	record HatchRate(float multiplier) implements GeneEffect {
		public static final MapCodec<HatchRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 10.0F).fieldOf("multiplier").forGetter(HatchRate::multiplier)
		).apply(instance, HatchRate::new));

		@Override
		public String type() {
			return "hatch_rate";
		}
	}

	/**
	 * When a baby of the mob grows up, it drops the count of the item more, with the chance. Values from the turtle design:
	 * Scuters 1 with 0.5, 1, and 2 scutes. Thick Scute: 2 scutes.
	 */
	record GrowDrops(Holder<Item> item, int count, float chance) implements GeneEffect {
		public static final MapCodec<GrowDrops> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Item.CODEC.fieldOf("item").forGetter(GrowDrops::item),
				Codec.intRange(1, 16).fieldOf("count").forGetter(GrowDrops::count),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(GrowDrops::chance)
		).apply(instance, GrowDrops::new));

		@Override
		public String type() {
			return "grow_drops";
		}
	}

	/**
	 * While the mob is in water and hurt, it eats from seagrass or kelp in 2 blocks and heals the amount, one time in each
	 * interval. It does not break the plant. Kelp Grazer of the turtle design: 2 health each 5 seconds.
	 */
	record WaterGraze(float amount, float intervalSeconds) implements GeneEffect {
		public static final MapCodec<WaterGraze> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("amount").forGetter(WaterGraze::amount),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("interval_seconds", 5.0F).forGetter(WaterGraze::intervalSeconds)
		).apply(instance, WaterGraze::new));

		@Override
		public String type() {
			return "water_graze";
		}
	}

	/**
	 * When something hurts the mob in water, it dives the blocks down, with the speed times its speed. Wave Dive of the
	 * turtle design: 4 blocks at two times its speed.
	 */
	record DiveOnHurt(float blocks, float speed) implements GeneEffect {
		public static final MapCodec<DiveOnHurt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).fieldOf("blocks").forGetter(DiveOnHurt::blocks),
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("speed", 2.0F).forGetter(DiveOnHurt::speed)
		).apply(instance, DiveOnHurt::new));

		@Override
		public String type() {
			return "dive_on_hurt";
		}
	}

	/**
	 * After a player breeds the turtle, its home beach becomes the place where it bred. Beach Choice of the turtle design.
	 */
	record BreedHome() implements GeneEffect {
		public static final MapCodec<BreedHome> CODEC = MapCodec.unit(new BreedHome());

		@Override
		public String type() {
			return "breed_home";
		}
	}

	/**
	 * An axolotl plays dead the multiplier times as often. The vanilla chance is 1 in 3 for each hit that passes the other
	 * vanilla rules. Values from the axolotl design: Feigners 1.25, 1.5, and 2. Swimmates 0.5, 0.6, and 0.75.
	 */
	record PlayDeadRate(float multiplier) implements GeneEffect {
		public static final MapCodec<PlayDeadRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(PlayDeadRate::multiplier)
		).apply(instance, PlayDeadRate::new));

		@Override
		public String type() {
			return "play_dead_rate";
		}
	}

	/**
	 * An axolotl plays dead the multiplier times as long. The vanilla time is 10 seconds. Deep Heal of the axolotl
	 * design: 1.5.
	 */
	record PlayDeadTime(float multiplier) implements GeneEffect {
		public static final MapCodec<PlayDeadTime> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).fieldOf("multiplier").forGetter(PlayDeadTime::multiplier)
		).apply(instance, PlayDeadTime::new));

		@Override
		public String type() {
			return "play_dead_time";
		}
	}

	/**
	 * The Regeneration that an axolotl gives to a player after a fight lasts the multiplier times as long, with the
	 * amplifier. Values from the axolotl design: Swimmates 1.25, 1.5, and 2. Warm Bond: amplifier 1, Regeneration II.
	 */
	record SupportRegen(float multiplier, int amplifier) implements GeneEffect {
		public static final MapCodec<SupportRegen> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("multiplier", 1.0F).forGetter(SupportRegen::multiplier),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(SupportRegen::amplifier)
		).apply(instance, SupportRegen::new));

		@Override
		public String type() {
			return "support_regen";
		}
	}

	/**
	 * When an axolotl gives Regeneration to a player after a fight, the player also gets the effect. Swim Partner of the
	 * axolotl design: Dolphin's Grace for 10 seconds.
	 */
	record SupportEffect(Holder<MobEffect> effect, float seconds) implements GeneEffect {
		public static final MapCodec<SupportEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(SupportEffect::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(SupportEffect::seconds)
		).apply(instance, SupportEffect::new));

		@Override
		public String type() {
			return "support_effect";
		}
	}

	/**
	 * An axolotl out of water dries out the multiplier times as slowly. Values from the axolotl design: Mudwalkers 1.25,
	 * 1.5, and 2. Moist Skin: 2.
	 */
	record DryRate(float multiplier) implements GeneEffect {
		public static final MapCodec<DryRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).fieldOf("multiplier").forGetter(DryRate::multiplier)
		).apply(instance, DryRate::new));

		@Override
		public String type() {
			return "dry_rate";
		}
	}

	/**
	 * When the mob hurts a mob, the mobs of its species in the radius that have no target attack that mob. It does not act
	 * on a player. Pack Hunt of the axolotl design: 8 blocks.
	 */
	record PackHunt(float radius) implements GeneEffect {
		public static final MapCodec<PackHunt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).fieldOf("radius").forGetter(PackHunt::radius)
		).apply(instance, PackHunt::new));

		@Override
		public String type() {
			return "pack_hunt";
		}
	}

	/**
	 * When a mob hurts a player in the radius, the mob attacks that mob. It does not attack players. Guard Swim of the
	 * axolotl design: 16 blocks.
	 */
	record GuardPlayers(float radius) implements GeneEffect {
		public static final MapCodec<GuardPlayers> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).fieldOf("radius").forGetter(GuardPlayers::radius)
		).apply(instance, GuardPlayers::new));

		@Override
		public String type() {
			return "guard_players";
		}
	}

	/**
	 * The tongue of a frog reaches the blocks farther. A vanilla frog eats a mob in 1.75 blocks. Values from the frog
	 * design: Tonguers 1, 2, and 3. Long Tongue: 2.
	 */
	record TongueReach(float blocks) implements GeneEffect {
		public static final MapCodec<TongueReach> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 16.0F).fieldOf("blocks").forGetter(TongueReach::blocks)
		).apply(instance, TongueReach::new));

		@Override
		public String type() {
			return "tongue_reach";
		}
	}

	/**
	 * A frog also eats the mobs, and a slime or a magma cube up to the size. Each one that it eats heals the amount. A
	 * medium slime gives 2 slimeballs, and a medium magma cube 2 froglights of the color of the frog. Values from the frog
	 * design: Bug Snap, silverfish and endermites, heal 4. Slime Gulp: size 2.
	 */
	record ExtraPrey(HolderSet<EntityType<?>> mobs, int maxSize, float heal) implements GeneEffect {
		public static final MapCodec<ExtraPrey> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(ExtraPrey::mobs),
				Codec.intRange(1, 8).optionalFieldOf("max_size", 1).forGetter(ExtraPrey::maxSize),
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("heal", 0.0F).forGetter(ExtraPrey::heal)
		).apply(instance, ExtraPrey::new));

		@Override
		public String type() {
			return "extra_prey";
		}
	}

	/**
	 * The mob does not target the mobs of {@code avoid} while a mob of {@code prefer} is in the radius. Lightcatchers of
	 * the frog design: no slime while a magma cube is in 16 blocks.
	 */
	record PreyPreference(HolderSet<EntityType<?>> prefer, HolderSet<EntityType<?>> avoid, float radius)
			implements GeneEffect {
		public static final MapCodec<PreyPreference> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("prefer").forGetter(PreyPreference::prefer),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("avoid").forGetter(PreyPreference::avoid),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(PreyPreference::radius)
		).apply(instance, PreyPreference::new));

		@Override
		public String type() {
			return "prey_preference";
		}
	}

	/**
	 * When the mob kills one of the mobs, each item of the drops comes the count more, with the chance. Values from the
	 * frog design: Lightcatchers 1 froglight with 0.5, 1, and 2. Bright Catch: 1.
	 */
	record KillDropBonus(HolderSet<EntityType<?>> mobs, int count, float chance) implements GeneEffect {
		public static final MapCodec<KillDropBonus> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(KillDropBonus::mobs),
				Codec.intRange(0, 16).fieldOf("count").forGetter(KillDropBonus::count),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(KillDropBonus::chance)
		).apply(instance, KillDropBonus::new));

		@Override
		public String type() {
			return "kill_drop_bonus";
		}
	}

	/**
	 * After the mob kills one of the mobs, its next hits set the target on fire for the seconds. Ember Gulp of the frog
	 * design: 3 hits for 3 seconds after a magma cube.
	 */
	record EmberCharge(HolderSet<EntityType<?>> mobs, int hits, float seconds) implements GeneEffect {
		public static final MapCodec<EmberCharge> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(EmberCharge::mobs),
				Codec.intRange(1, 64).fieldOf("hits").forGetter(EmberCharge::hits),
				Codec.floatRange(0.05F, 600.0F).fieldOf("seconds").forGetter(EmberCharge::seconds)
		).apply(instance, EmberCharge::new));

		@Override
		public String type() {
			return "ember_charge";
		}
	}

	/**
	 * Each 3 seconds, the small slimes and the small magma cubes in the radius move to the mob, as to a lure. It does not
	 * stop a slime from an attack on a player. Values from the frog design: Croakers 8, 10, and 16. Lure Croak: 16.
	 */
	record CroakLure(float radius) implements GeneEffect {
		public static final MapCodec<CroakLure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).fieldOf("radius").forGetter(CroakLure::radius)
		).apply(instance, CroakLure::new));

		@Override
		public String type() {
			return "croak_lure";
		}
	}

	/**
	 * The wait of a sniffer between two digs is the multiplier times the vanilla 8 minutes. Values from the sniffer
	 * design: Seedfinders 0.75, 0.625, and 0.5. Keen Snout: 0.5. Relicseekers 1.5, 1.375, and 1.25. Sherd Sniff: 1.33.
	 */
	record DigWait(float multiplier) implements GeneEffect {
		public static final MapCodec<DigWait> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 10.0F).fieldOf("multiplier").forGetter(DigWait::multiplier)
		).apply(instance, DigWait::new));

		@Override
		public String type() {
			return "dig_wait";
		}
	}

	/**
	 * Changes what a dig of a sniffer gives. A random pottery sherd comes with the sherd chance. A second item comes with
	 * the double chance. The pitcher weight is how many times as often a pitcher pod comes as a torchflower seed.
	 * Values from the sniffer design: Relicseekers sherd 0.02, 0.03, and 0.05. Sherd Sniff: 0.05. Double Find: double
	 * 0.25. Old Bloom: pitcher weight 2.
	 */
	record DigLoot(float sherdChance, float doubleChance, float pitcherWeight) implements GeneEffect {
		public static final MapCodec<DigLoot> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("sherd_chance", 0.0F).forGetter(DigLoot::sherdChance),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("double_chance", 0.0F).forGetter(DigLoot::doubleChance),
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("pitcher_weight", 1.0F).forGetter(DigLoot::pitcherWeight)
		).apply(instance, DigLoot::new));

		@Override
		public String type() {
			return "dig_loot";
		}
	}

	/**
	 * A sniffer also digs in the blocks of the tag. Deep Dig of the sniffer design: sand, red sand, gravel, and clay.
	 */
	record DigBlocks(TagKey<net.minecraft.world.level.block.Block> blocks) implements GeneEffect {
		public static final MapCodec<DigBlocks> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				TagKey.hashedCodec(Registries.BLOCK).fieldOf("blocks").forGetter(DigBlocks::blocks)
		).apply(instance, DigBlocks::new));

		@Override
		public String type() {
			return "dig_blocks";
		}
	}

	/**
	 * A sniffer finds suspicious sand and suspicious gravel in the radius, walks to it, and sniffs at it, so a player sees
	 * where it is. It does not dig the block. Ancient Scent of the sniffer design: 16 blocks.
	 */
	record ScentFind(float radius) implements GeneEffect {
		public static final MapCodec<ScentFind> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).fieldOf("radius").forGetter(ScentFind::radius)
		).apply(instance, ScentFind::new));

		@Override
		public String type() {
			return "scent_find";
		}
	}

	/**
	 * Each interval, the mob turns one block of dirt or stone under it to moss, if the block has sky above it or is in a
	 * cave. Moss Spread of the sniffer design: 300 seconds.
	 */
	record MossSpread(float intervalSeconds) implements GeneEffect {
		public static final MapCodec<MossSpread> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 36000.0F).fieldOf("interval_seconds").forGetter(MossSpread::intervalSeconds)
		).apply(instance, MossSpread::new));

		@Override
		public String type() {
			return "moss_spread";
		}
	}

	/**
	 * When a hostile mob comes in the radius, the mob shoves it away, one time in each cooldown. It hurts no mob. Shove
	 * of the sniffer design: 2 blocks, a push of 3 blocks, each 4 seconds.
	 */
	record Shove(float radius, float push, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<Shove> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 16.0F).fieldOf("radius").forGetter(Shove::radius),
				Codec.floatRange(0.0F, 16.0F).optionalFieldOf("push", 3.0F).forGetter(Shove::push),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("cooldown_seconds", 4.0F).forGetter(Shove::cooldownSeconds)
		).apply(instance, Shove::new));

		@Override
		public String type() {
			return "shove";
		}
	}

	/**
	 * An armadillo drops a scute the multiplier times as often. Values from the armadillo design: Shedders 1.25, 1.5, and
	 * 2. Quick Shed: 2. Scrubrunners 0.83, 0.87, and 0.91.
	 */
	record ShedRate(float multiplier) implements GeneEffect {
		public static final MapCodec<ShedRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 10.0F).fieldOf("multiplier").forGetter(ShedRate::multiplier)
		).apply(instance, ShedRate::new));

		@Override
		public String type() {
			return "shed_rate";
		}
	}

	/**
	 * A brush on an armadillo gives the count of scutes more. Thick Bands of the armadillo design: 1, so 2 scutes.
	 */
	record BrushDrops(int count) implements GeneEffect {
		public static final MapCodec<BrushDrops> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 16).fieldOf("count").forGetter(BrushDrops::count)
		).apply(instance, BrushDrops::new));

		@Override
		public String type() {
			return "brush_drops";
		}
	}

	/**
	 * An armadillo stays rolled up the multiplier times as long after the danger goes. Values from the armadillo design:
	 * Curlers 3, 2.5, and 2. Tight Curl: 2.
	 */
	record RollTime(float multiplier) implements GeneEffect {
		public static final MapCodec<RollTime> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 10.0F).fieldOf("multiplier").forGetter(RollTime::multiplier)
		).apply(instance, RollTime::new));

		@Override
		public String type() {
			return "roll_time";
		}
	}

	/**
	 * An armadillo needs the seconds more to roll up. Values from the armadillo design: Grubbers 2, 1.5, and 1.
	 */
	record RollDelay(float seconds) implements GeneEffect {
		public static final MapCodec<RollDelay> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 60.0F).fieldOf("seconds").forGetter(RollDelay::seconds)
		).apply(instance, RollDelay::new));

		@Override
		public String type() {
			return "roll_delay";
		}
	}

	/**
	 * The mob goes to the mobs in the radius and hits them for the damage, one time each second. It attacks no other mob.
	 * Values from the armadillo design: Grubbers silverfish and endermites in 4, 6, and 8 blocks, for 2, 2, and 3. Bug
	 * Lick: 6 blocks, 2.
	 */
	record BugLick(HolderSet<EntityType<?>> mobs, float radius, float damage) implements GeneEffect {
		public static final MapCodec<BugLick> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(BugLick::mobs),
				Codec.floatRange(1.0F, 32.0F).fieldOf("radius").forGetter(BugLick::radius),
				Codec.floatRange(0.0F, 100.0F).fieldOf("damage").forGetter(BugLick::damage)
		).apply(instance, BugLick::new));

		@Override
		public String type() {
			return "bug_lick";
		}
	}

	/**
	 * The mobs in the radius get the effect, renewed each second. Spider Scent of the armadillo design: spiders glow for
	 * 5 seconds in 8 blocks.
	 */
	record MobAura(HolderSet<EntityType<?>> mobs, Holder<MobEffect> effect, float seconds, float radius,
			int intervalSeconds, When when, int amplifier) implements GeneEffect {
		public MobAura(HolderSet<EntityType<?>> mobs, Holder<MobEffect> effect, float seconds, float radius) {
			this(mobs, effect, seconds, radius, 1, When.ALWAYS, 0);
		}

		public static final MapCodec<MobAura> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(MobAura::mobs),
				MobEffect.CODEC.fieldOf("effect").forGetter(MobAura::effect),
				Codec.floatRange(0.05F, 600.0F).fieldOf("seconds").forGetter(MobAura::seconds),
				Codec.floatRange(0.5F, 64.0F).fieldOf("radius").forGetter(MobAura::radius),
				Codec.intRange(1, 600).optionalFieldOf("interval_seconds", 1).forGetter(MobAura::intervalSeconds),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(MobAura::when),
				Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(MobAura::amplifier)
		).apply(instance, MobAura::new));

		@Override
		public String type() {
			return "mob_aura";
		}
	}

	/**
	 * When a threat makes an armadillo roll up, it runs to a block of the tag in the radius first, and digs in there: the
	 * mobs that target it lose it, and no mob targets it for the seconds. It rolls up only when it stands on such a block
	 * or cannot find one. Den Run of the armadillo design: 8 blocks.
	 */
	record DenRun(float radius, float seconds, TagKey<net.minecraft.world.level.block.Block> blocks) implements GeneEffect {
		public static final MapCodec<DenRun> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).fieldOf("radius").forGetter(DenRun::radius),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("seconds", 10.0F).forGetter(DenRun::seconds),
				TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("blocks",
						TagKey.create(Registries.BLOCK, io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("den_ground")))
						.forGetter(DenRun::blocks)
		).apply(instance, DenRun::new));

		@Override
		public String type() {
			return "den_run";
		}
	}

	/**
	 * Out of lava, a strider gets cold only after the seconds, and never while the state is true. Values from the strider
	 * design: Emberbloods 4, 6, and 10 seconds. Warm Core: always. Soul Warmth: on soul ground.
	 */
	record StayWarm(float seconds, Optional<When> when) implements GeneEffect {
		public static final MapCodec<StayWarm> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 3600.0F).optionalFieldOf("seconds", 0.0F).forGetter(StayWarm::seconds),
				When.CODEC.optionalFieldOf("when").forGetter(StayWarm::when)
		).apply(instance, StayWarm::new));

		@Override
		public String type() {
			return "stay_warm";
		}
	}

	/**
	 * While the state is true, a player that rides the mob gets the effect, renewed each second for the seconds. Rider
	 * Shelter of the strider design: Fire Resistance for 3 seconds on lava.
	 */
	record RiderEffect(Holder<MobEffect> effect, float seconds, When when) implements GeneEffect {
		public static final MapCodec<RiderEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(RiderEffect::effect),
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("seconds", 3.0F).forGetter(RiderEffect::seconds),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(RiderEffect::when)
		).apply(instance, RiderEffect::new));

		@Override
		public String type() {
			return "rider_effect";
		}
	}

	/**
	 * When water or rain hurts the mob, it gets Speed for the seconds and runs to lava in the radius. Fever Blood of the
	 * strider design: 3 seconds, 16 blocks.
	 */
	record FeverRun(float radius, float seconds) implements GeneEffect {
		public static final MapCodec<FeverRun> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("radius", 16.0F).forGetter(FeverRun::radius),
				Codec.floatRange(0.05F, 600.0F).optionalFieldOf("seconds", 3.0F).forGetter(FeverRun::seconds)
		).apply(instance, FeverRun::new));

		@Override
		public String type() {
			return "fever_run";
		}
	}

	/**
	 * When a player gets off the mob, the player gets the effect for the seconds. Values from the nautilus design:
	 * Breathgivers Breath of the Nautilus for 15, 20, and 30 seconds. Lingering Breath: 30 seconds.
	 */
	record DismountEffect(Holder<MobEffect> effect, float seconds) implements GeneEffect {
		public static final MapCodec<DismountEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(DismountEffect::effect),
				Codec.floatRange(0.05F, 3600.0F).fieldOf("seconds").forGetter(DismountEffect::seconds)
		).apply(instance, DismountEffect::new));

		@Override
		public String type() {
			return "dismount_effect";
		}
	}

	/**
	 * A wild nautilus gets angry at a player that swims in the radius. Pufferhunters of the nautilus design: 8, 6, and 4
	 * blocks.
	 */
	record ChargeSwimmers(float radius) implements GeneEffect {
		public static final MapCodec<ChargeSwimmers> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).fieldOf("radius").forGetter(ChargeSwimmers::radius)
		).apply(instance, ChargeSwimmers::new));

		@Override
		public String type() {
			return "charge_swimmers";
		}
	}

	/**
	 * A push or a hit sends a sulfur cube the multiplier times as far. Values from the sulfur cube design: Rebounders
	 * 1.2, 1.3, and 1.5. Slick Skin: 1.5. Crusters 0.8, 0.85, and 0.9. Hard Rind: 0.8.
	 */
	record PushPower(float multiplier) implements GeneEffect {
		public static final MapCodec<PushPower> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(PushPower::multiplier)
		).apply(instance, PushPower::new));

		@Override
		public String type() {
			return "push_power";
		}
	}

	/**
	 * The attribute changes of the block that a sulfur cube holds are the multiplier times as strong. Values from the
	 * sulfur cube design: Gulpers 1.2, 1.3, and 1.5. Strong Digest: 1.5.
	 */
	record BlockPower(float multiplier) implements GeneEffect {
		public static final MapCodec<BlockPower> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(BlockPower::multiplier)
		).apply(instance, BlockPower::new));

		@Override
		public String type() {
			return "block_power";
		}
	}

	/**
	 * Shears need this many cuts to take the block out of a sulfur cube. Each cut plays the vanilla sound. Values from
	 * the sulfur cube design: Gulpers 5, 4, and 3. Strong Digest: 3.
	 */
	record ShearCuts(int cuts) implements GeneEffect {
		public static final MapCodec<ShearCuts> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 16).fieldOf("cuts").forGetter(ShearCuts::cuts)
		).apply(instance, ShearCuts::new));

		@Override
		public String type() {
			return "shear_cuts";
		}
	}

	/**
	 * When an explosive sulfur cube explodes, it drops its block. Tight Seal of the sulfur cube design.
	 */
	record SealBlock() implements GeneEffect {
		public static final MapCodec<SealBlock> CODEC = MapCodec.unit(new SealBlock());

		@Override
		public String type() {
			return "seal_block";
		}
	}

	/**
	 * A sulfur cube floats in water with any block, as a cube with wool. Air Pocket of the sulfur cube design.
	 */
	record Buoyant() implements GeneEffect {
		public static final MapCodec<Buoyant> CODEC = MapCodec.unit(new Buoyant());

		@Override
		public String type() {
			return "buoyant";
		}
	}

	/**
	 * A breed of the mob takes this many of its food. Slime Fed of the sulfur cube design: 2 slimeballs.
	 */
	record BreedCost(int count) implements GeneEffect {
		public static final MapCodec<BreedCost> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 64).fieldOf("count").forGetter(BreedCost::count)
		).apply(instance, BreedCost::new));

		@Override
		public String type() {
			return "breed_cost";
		}
	}

	/**
	 * A sulfur cube with no block burns the mobs and the players that touch it for the damage, each second, as a hot
	 * cube does. Ember Core of the sulfur cube design: 1.
	 */
	record ContactBurn(float damage) implements GeneEffect {
		public static final MapCodec<ContactBurn> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).fieldOf("damage").forGetter(ContactBurn::damage)
		).apply(instance, ContactBurn::new));

		@Override
		public String type() {
			return "contact_burn";
		}
	}

	/**
	 * The fuse of an explosive sulfur cube burns the multiplier times as long, and fire does not prime it. Redstone and
	 * explosions still prime it. Steady Fuse of the sulfur cube design: 2.
	 */
	record SteadyFuse(float multiplier) implements GeneEffect {
		public static final MapCodec<SteadyFuse> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).fieldOf("multiplier").forGetter(SteadyFuse::multiplier)
		).apply(instance, SteadyFuse::new));

		@Override
		public String type() {
			return "steady_fuse";
		}
	}

	/**
	 * Changes the price of the trades of a villager, each time a player starts to trade. With {@code items}, it acts on
	 * the trades whose first cost or result is in the list. With {@code others}, it acts on the other trades. The
	 * multiplier changes the count of the first cost, and {@code extra} adds to it when the first cost is emeralds.
	 * Values from the villager design: Scholars 0.9, 0.85, and 0.75 on books, maps, and potions. Bulk Buyer 0.75 on
	 * crops, fish, wool, and meat. Tempered Steel extra 1.
	 */
	record TradePrice(Optional<HolderSet<Item>> items, boolean others, float multiplier, int extra)
			implements GeneEffect {
		public static final MapCodec<TradePrice> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ITEM).optionalFieldOf("items").forGetter(TradePrice::items),
				Codec.BOOL.optionalFieldOf("others", false).forGetter(TradePrice::others),
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("multiplier", 1.0F).forGetter(TradePrice::multiplier),
				Codec.intRange(-64, 64).optionalFieldOf("extra", 0).forGetter(TradePrice::extra)
		).apply(instance, TradePrice::new));

		/**
		 * Returns true if the effect acts on a trade with this first cost and this result.
		 */
		public boolean actsOn(ItemStack cost, ItemStack result) {
			boolean listed = items.map(set -> cost.is(set) || result.is(set)).orElse(!others);
			return others != listed;
		}

		@Override
		public String type() {
			return "trade_price";
		}
	}

	/**
	 * Changes the goods of a new trade of a villager, when the villager gets the trade. The filter is as in
	 * {@code trade_price}. {@code extra_result} adds to the count of the result. {@code enchant_levels} enchants an
	 * enchanted result again with this many more levels. {@code enchantment} adds an enchantment at {@code level}.
	 * {@code upgrade_chance} is the chance that each enchantment of an enchanted book is one level higher.
	 * With {@code second_map_target}, an explorer map shows the next structure of the same kind too.
	 */
	record TradeGoods(Optional<HolderSet<Item>> items, boolean others, int extraResult, int enchantLevels,
			Optional<Holder<Enchantment>> enchantment, int level, float upgradeChance, boolean secondMapTarget)
			implements GeneEffect {
		public static final MapCodec<TradeGoods> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ITEM).optionalFieldOf("items").forGetter(TradeGoods::items),
				Codec.BOOL.optionalFieldOf("others", false).forGetter(TradeGoods::others),
				Codec.intRange(0, 64).optionalFieldOf("extra_result", 0).forGetter(TradeGoods::extraResult),
				Codec.intRange(0, 30).optionalFieldOf("enchant_levels", 0).forGetter(TradeGoods::enchantLevels),
				Enchantment.CODEC.optionalFieldOf("enchantment").forGetter(TradeGoods::enchantment),
				Codec.intRange(1, 10).optionalFieldOf("level", 1).forGetter(TradeGoods::level),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("upgrade_chance", 0.0F).forGetter(TradeGoods::upgradeChance),
				Codec.BOOL.optionalFieldOf("second_map_target", false).forGetter(TradeGoods::secondMapTarget)
		).apply(instance, TradeGoods::new));

		public boolean actsOn(ItemStack cost, ItemStack result) {
			boolean listed = items.map(set -> cost.is(set) || result.is(set)).orElse(!others);
			return others != listed;
		}

		@Override
		public String type() {
			return "trade_goods";
		}
	}

	/**
	 * Gives a villager this many more trades at each level, from the vanilla trade list of its profession. A wandering
	 * trader gets them from its own trade lists. Each extra trade comes with the chance. Values from the designs:
	 * Peddler 1. Curators 1 at 0.5, 1, and 2.
	 */
	record ExtraTrade(int count, float chance) implements GeneEffect {
		public ExtraTrade(int count) {
			this(count, 1.0F);
		}

		public static final MapCodec<ExtraTrade> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 8).optionalFieldOf("count", 1).forGetter(ExtraTrade::count),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(ExtraTrade::chance)
		).apply(instance, ExtraTrade::new));

		@Override
		public String type() {
			return "extra_trade";
		}
	}

	/**
	 * Changes the count of restocks of a villager each day. Vanilla allows 2. The extra restock comes on a day with the
	 * chance. Values from the villager design: Crafters 1 at 0.5, 1, and 2. Wanderers -1. Market Day 1.
	 */
	record Restocks(int extra, float chance) implements GeneEffect {
		public static final MapCodec<Restocks> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(-2, 10).fieldOf("extra").forGetter(Restocks::extra),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(Restocks::chance)
		).apply(instance, Restocks::new));

		@Override
		public String type() {
			return "restocks";
		}
	}

	/**
	 * Multiplies the price rise of the trades of a villager from demand. Values from the villager design: Crafters 1.2,
	 * 1.15, and 1.1. Haggler 2.
	 */
	record DemandRate(float multiplier) implements GeneEffect {
		public static final MapCodec<DemandRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(DemandRate::multiplier)
		).apply(instance, DemandRate::new));

		@Override
		public String type() {
			return "demand_rate";
		}
	}

	/**
	 * Multiplies the price fall of the trades of a villager from a good name with the player. With {@code cure_only},
	 * only the good name from a cure counts. Values from the villager design: Haggler 2. Second Chance 2, cure only.
	 */
	record ReputationRate(float multiplier, boolean cureOnly) implements GeneEffect {
		public static final MapCodec<ReputationRate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(ReputationRate::multiplier),
				Codec.BOOL.optionalFieldOf("cure_only", false).forGetter(ReputationRate::cureOnly)
		).apply(instance, ReputationRate::new));

		@Override
		public String type() {
			return "reputation_rate";
		}
	}

	/**
	 * Heals the mobs of the list in the radius each interval. Values from the villager design: Herb Healer 1 health
	 * each 4 seconds for the villagers in 8 blocks.
	 */
	record HealAura(HolderSet<EntityType<?>> mobs, float amount, float intervalSeconds, float radius, When when)
			implements GeneEffect {
		public HealAura(HolderSet<EntityType<?>> mobs, float amount, float intervalSeconds, float radius) {
			this(mobs, amount, intervalSeconds, radius, When.ALWAYS);
		}

		public static final MapCodec<HealAura> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(HealAura::mobs),
				Codec.floatRange(0.0F, 100.0F).fieldOf("amount").forGetter(HealAura::amount),
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 4.0F).forGetter(HealAura::intervalSeconds),
				Codec.floatRange(0.5F, 64.0F).optionalFieldOf("radius", 8.0F).forGetter(HealAura::radius),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(HealAura::when)
		).apply(instance, HealAura::new));

		@Override
		public String type() {
			return "heal_aura";
		}
	}

	/**
	 * A villager with this effect needs only this many villagers, itself included, to summon an iron golem when it
	 * panics. Vanilla needs 3. Values from the villager design: Golem Caller 1.
	 */
	record GolemCall(int villagers) implements GeneEffect {
		public static final MapCodec<GolemCall> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 5).optionalFieldOf("villagers", 1).forGetter(GolemCall::villagers)
		).apply(instance, GolemCall::new));

		@Override
		public String type() {
			return "golem_call";
		}
	}

	/**
	 * A zombie villager in the radius of the mob cures this many times as fast. Values from the villager design: Cure
	 * Lore 2 in 8 blocks.
	 */
	record CureAid(float radius, int multiplier) implements GeneEffect {
		public static final MapCodec<CureAid> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 64.0F).optionalFieldOf("radius", 8.0F).forGetter(CureAid::radius),
				Codec.intRange(1, 20).fieldOf("multiplier").forGetter(CureAid::multiplier)
		).apply(instance, CureAid::new));

		@Override
		public String type() {
			return "cure_aid";
		}
	}

	/**
	 * The chance that a zombie turns the villager when it kills it on Normal. Vanilla is 0.5. On Hard, a zombie always
	 * turns it. Values from the villager design: Hard Knocks 0.25.
	 */
	record TurnChance(float chance) implements GeneEffect {
		public static final MapCodec<TurnChance> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(TurnChance::chance)
		).apply(instance, TurnChance::new));

		@Override
		public String type() {
			return "turn_chance";
		}
	}

	/**
	 * When a player cures the zombie villager, the player gets the items. Values from the villager design: Second
	 * Chance 3 emeralds.
	 */
	record CureReward(Holder<Item> item, int count) implements GeneEffect {
		public static final MapCodec<CureReward> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Item.CODEC.optionalFieldOf("item", net.minecraft.world.item.Items.EMERALD.builtInRegistryHolder())
						.forGetter(CureReward::item),
				Codec.intRange(1, 64).fieldOf("count").forGetter(CureReward::count)
		).apply(instance, CureReward::new));

		@Override
		public String type() {
			return "cure_reward";
		}
	}

	/**
	 * A villager with this effect keeps its profession, its trades, and its level when it loses its workstation.
	 * Values from the villager design: Archivist.
	 */
	record KeepProfession() implements GeneEffect {
		public static final MapCodec<KeepProfession> CODEC = MapCodec.unit(new KeepProfession());

		@Override
		public String type() {
			return "keep_profession";
		}
	}

	/**
	 * When a raider is in the radius, the villagers in the radius go inside, as when a bell rings. Values from the
	 * villager design: Star Chart 32.
	 */
	record RaidAlarm(float radius) implements GeneEffect {
		public static final MapCodec<RaidAlarm> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 32.0F).forGetter(RaidAlarm::radius)
		).apply(instance, RaidAlarm::new));

		@Override
		public String type() {
			return "raid_alarm";
		}
	}

	/**
	 * When the villager sees a raider, it walks to the nearest bell in the radius and rings it. Values from the
	 * villager design: Bell Ringer 32.
	 */
	record RingBell(float radius) implements GeneEffect {
		public static final MapCodec<RingBell> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 32.0F).forGetter(RingBell::radius)
		).apply(instance, RingBell::new));

		@Override
		public String type() {
			return "ring_bell";
		}
	}

	/**
	 * While a raid is near, the villager hides in a house, as when a bell rings. Values from the villager design: Hide
	 * Away.
	 */
	record HideInRaid() implements GeneEffect {
		public static final MapCodec<HideInRaid> CODEC = MapCodec.unit(new HideInRaid());

		@Override
		public String type() {
			return "hide_in_raid";
		}
	}

	/**
	 * While a raid is near, the villager closes the wooden doors in the radius, and a raider needs this many times as
	 * long to break a door in the radius. Values from the villager design: Door Bar 8 and 2.
	 */
	record DoorBar(float radius, float multiplier) implements GeneEffect {
		public static final MapCodec<DoorBar> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("radius", 8.0F).forGetter(DoorBar::radius),
				Codec.floatRange(1.0F, 10.0F).optionalFieldOf("multiplier", 2.0F).forGetter(DoorBar::multiplier)
		).apply(instance, DoorBar::new));

		@Override
		public String type() {
			return "door_bar";
		}
	}

	/**
	 * While a raid is near, the villager remembers the crops on the farmland in the radius. After the raid, it plants
	 * them again where they are gone. Values from the villager design: Seed Saver 16.
	 */
	record Replant(int radius) implements GeneEffect {
		public static final MapCodec<Replant> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 32).optionalFieldOf("radius", 16).forGetter(Replant::radius)
		).apply(instance, Replant::new));

		@Override
		public String type() {
			return "replant";
		}
	}

	/**
	 * When the villager harvests a mature crop, it gets this many more crop items. Values from the villager design:
	 * Full Harvest 1.
	 */
	record HarvestBonus(int extra) implements GeneEffect {
		public static final MapCodec<HarvestBonus> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 16).optionalFieldOf("extra", 1).forGetter(HarvestBonus::extra)
		).apply(instance, HarvestBonus::new));

		@Override
		public String type() {
			return "harvest_bonus";
		}
	}

	/**
	 * Each interval, a villager with too much food throws half of a food stack to a villager in 8 blocks that wants
	 * food. This comes in addition to the vanilla food share. Values from the villager design: Full Harvest 30 seconds.
	 */
	record ShareFood(float intervalSeconds) implements GeneEffect {
		public static final MapCodec<ShareFood> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 30.0F).forGetter(ShareFood::intervalSeconds)
		).apply(instance, ShareFood::new));

		@Override
		public String type() {
			return "share_food";
		}
	}

	/**
	 * Each morning, the mob drops one random item of the list with the chance. Values from the villager design: Lucky
	 * Find 0.05 with flowers, seeds, and emeralds.
	 */
	record MorningDrop(HolderSet<Item> items, float chance) implements GeneEffect {
		public static final MapCodec<MorningDrop> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ITEM).fieldOf("items").forGetter(MorningDrop::items),
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(MorningDrop::chance)
		).apply(instance, MorningDrop::new));

		@Override
		public String type() {
			return "morning_drop";
		}
	}

	/**
	 * One time each day, when a player talks to the villager, it points with particles to the nearest structure of the
	 * list in the radius, for the seconds. Values from the villager design: Strange Tales 256 blocks and 10 seconds.
	 */
	record PointStructure(TagKey<net.minecraft.world.level.levelgen.structure.Structure> structures, int radius,
			float seconds) implements GeneEffect {
		public static final MapCodec<PointStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				TagKey.hashedCodec(Registries.STRUCTURE).fieldOf("structures").forGetter(PointStructure::structures),
				Codec.intRange(16, 1024).optionalFieldOf("radius", 256).forGetter(PointStructure::radius),
				Codec.floatRange(1.0F, 60.0F).optionalFieldOf("seconds", 10.0F).forGetter(PointStructure::seconds)
		).apply(instance, PointStructure::new));

		@Override
		public String type() {
			return "point_structure";
		}
	}

	/**
	 * A wandering trader buys this many more kinds of goods, from the vanilla list of goods that a trader buys, and it
	 * pays {@code extra_pay} more emeralds for each good that it buys. Values from the trader design: Buyers Market 2
	 * and 1.
	 */
	record ExtraBuy(int count, int extraPay) implements GeneEffect {
		public static final MapCodec<ExtraBuy> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(0, 8).optionalFieldOf("count", 2).forGetter(ExtraBuy::count),
				Codec.intRange(0, 16).optionalFieldOf("extra_pay", 1).forGetter(ExtraBuy::extraPay)
		).apply(instance, ExtraBuy::new));

		@Override
		public String type() {
			return "extra_buy";
		}
	}

	/**
	 * The trader gets one more trade that sells one random item of the list for the price in emeralds. Values from the
	 * trader design: Rare Stock with the tag {@code #originofspawns:trader_rare_goods}.
	 */
	record RareTrade(HolderSet<Item> items, int price) implements GeneEffect {
		public static final MapCodec<RareTrade> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ITEM).fieldOf("items").forGetter(RareTrade::items),
				Codec.intRange(1, 64).optionalFieldOf("price", 8).forGetter(RareTrade::price)
		).apply(instance, RareTrade::new));

		@Override
		public String type() {
			return "rare_trade";
		}
	}

	/**
	 * The trader gets one more trade that sells a map to the nearest biome of the tag, for the price in emeralds and a
	 * compass. Values from the trader design: Map Trade, with mushroom fields, badlands, and ice spikes.
	 */
	record BiomeMapTrade(TagKey<net.minecraft.world.level.biome.Biome> biomes, int price) implements GeneEffect {
		public static final MapCodec<BiomeMapTrade> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				TagKey.hashedCodec(Registries.BIOME).fieldOf("biomes").forGetter(BiomeMapTrade::biomes),
				Codec.intRange(1, 64).optionalFieldOf("price", 12).forGetter(BiomeMapTrade::price)
		).apply(instance, BiomeMapTrade::new));

		@Override
		public String type() {
			return "biome_map_trade";
		}
	}

	/**
	 * A wandering trader leaves this many seconds sooner. Values from the trader design: Bargainers 600, 480, and 300.
	 * Fair Price 600.
	 */
	record LeaveSooner(int seconds) implements GeneEffect {
		public static final MapCodec<LeaveSooner> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(0, 3600).fieldOf("seconds").forGetter(LeaveSooner::seconds)
		).apply(instance, LeaveSooner::new));

		@Override
		public String type() {
			return "leave_sooner";
		}
	}

	/**
	 * The trader llamas on the leads of the mob have this many times their maximum health. Values from the trader
	 * design: Packmasters 1.2, 1.3, and 1.5.
	 */
	record PackHealth(float multiplier) implements GeneEffect {
		public static final MapCodec<PackHealth> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).fieldOf("multiplier").forGetter(PackHealth::multiplier)
		).apply(instance, PackHealth::new));

		@Override
		public String type() {
			return "pack_health";
		}
	}

	/**
	 * The trader llamas on the leads of the mob spit this many times as often, and their spit does {@code damage}
	 * more damage. Values from the trader design: Llama Guard 2 and 2.
	 */
	record LlamaGuard(int rate, float damage) implements GeneEffect {
		public static final MapCodec<LlamaGuard> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 4).optionalFieldOf("rate", 2).forGetter(LlamaGuard::rate),
				Codec.floatRange(0.0F, 20.0F).optionalFieldOf("damage", 2.0F).forGetter(LlamaGuard::damage)
		).apply(instance, LlamaGuard::new));

		@Override
		public String type() {
			return "llama_guard";
		}
	}

	/**
	 * The trader comes with this many more trader llamas. Each extra llama carries a chest with {@code goods} random
	 * results of the trades of the trader. Values from the trader design: Third Llama 1 and 4.
	 */
	record ExtraLlama(int count, int goods) implements GeneEffect {
		public static final MapCodec<ExtraLlama> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 4).optionalFieldOf("count", 1).forGetter(ExtraLlama::count),
				Codec.intRange(0, 15).optionalFieldOf("goods", 4).forGetter(ExtraLlama::goods)
		).apply(instance, ExtraLlama::new));

		@Override
		public String type() {
			return "extra_llama";
		}
	}

	/**
	 * While the mob is invisible, the trader llamas on its leads are invisible too. Values from the trader design:
	 * Shared Veil.
	 */
	record SharedVeil() implements GeneEffect {
		public static final MapCodec<SharedVeil> CODEC = MapCodec.unit(new SharedVeil());

		@Override
		public String type() {
			return "shared_veil";
		}
	}

	/**
	 * When the mob starts to flee, it drops the lead of one llama with the chance. Values from the trader design:
	 * Wayrunners 0.5, 0.4, and 0.25. Fast Escape 1.
	 */
	record DropLead(float chance) implements GeneEffect {
		public static final MapCodec<DropLead> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(DropLead::chance)
		).apply(instance, DropLead::new));

		@Override
		public String type() {
			return "drop_lead";
		}
	}

	/**
	 * When a hostile mob comes in the radius, the mob drinks Invisibility, also in the day. With {@code speed}, it also
	 * gets Speed. Values from the trader design: Veilwalkers 4, 6, and 8. Deep Veil 8 with speed.
	 */
	record Veil(float radius, boolean speed, float seconds) implements GeneEffect {
		public static final MapCodec<Veil> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).fieldOf("radius").forGetter(Veil::radius),
				Codec.BOOL.optionalFieldOf("speed", false).forGetter(Veil::speed),
				Codec.floatRange(1.0F, 1200.0F).optionalFieldOf("seconds", 180.0F).forGetter(Veil::seconds)
		).apply(instance, Veil::new));

		@Override
		public String type() {
			return "veil";
		}
	}

	/**
	 * When something hurts the mob, it drinks Invisibility at once, one time each cooldown. The effect lasts until the
	 * mob drinks milk. Values from the trader design: Smoke Step 120 seconds.
	 */
	record VeilOnHurt(float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<VeilOnHurt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 3600.0F).optionalFieldOf("cooldown_seconds", 120.0F).forGetter(VeilOnHurt::cooldownSeconds)
		).apply(instance, VeilOnHurt::new));

		@Override
		public String type() {
			return "veil_on_hurt";
		}
	}

	/**
	 * When something hurts the mob, it turns and darts this many blocks aside, one time each cooldown. Values from the
	 * cod design: Flash Turn 3.
	 */
	record DartOnHurt(float distance, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<DartOnHurt> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 16.0F).fieldOf("distance").forGetter(DartOnHurt::distance),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("cooldown_seconds", 2.0F).forGetter(DartOnHurt::cooldownSeconds)
		).apply(instance, DartOnHurt::new));

		@Override
		public String type() {
			return "dart_on_hurt";
		}
	}

	/**
	 * While the state is true, and a hunter of the list is in 8 blocks when the list is set, the mob in water swims
	 * this many blocks deeper. Values from the designs: Deep Diver 10 on a warm day. Deep Run 10 near a predator.
	 */
	record SeekDepth(int blocks, When when, Optional<HolderSet<EntityType<?>>> hunters) implements GeneEffect {
		public static final MapCodec<SeekDepth> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 64).fieldOf("blocks").forGetter(SeekDepth::blocks),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(SeekDepth::when),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("hunters").forGetter(SeekDepth::hunters)
		).apply(instance, SeekDepth::new));

		@Override
		public String type() {
			return "seek_depth";
		}
	}

	/**
	 * Out of water, the mob jumps toward the nearest water in the radius, one time each interval. Values from the
	 * designs: Flop Back 6, 1, 1. Shore Jet 8, 2, 2.
	 */
	record FlopToWater(int radius, float blocks, float intervalSeconds) implements GeneEffect {
		public static final MapCodec<FlopToWater> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 16).optionalFieldOf("radius", 6).forGetter(FlopToWater::radius),
				Codec.floatRange(0.5F, 8.0F).optionalFieldOf("blocks", 1.0F).forGetter(FlopToWater::blocks),
				Codec.floatRange(0.5F, 60.0F).optionalFieldOf("interval_seconds", 1.0F).forGetter(FlopToWater::intervalSeconds)
		).apply(instance, FlopToWater::new));

		@Override
		public String type() {
			return "flop_to_water";
		}
	}

	/**
	 * Multiplies the push of flowing water on the mob. Values from the salmon design: Upstreamers 0.75, 0.5, and 0.
	 * Current Rider 0.
	 */
	record CurrentPush(float multiplier) implements GeneEffect {
		public static final MapCodec<CurrentPush> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(CurrentPush::multiplier)
		).apply(instance, CurrentPush::new));

		@Override
		public String type() {
			return "current_push";
		}
	}

	/**
	 * When the mob in water is under a column of water, it swims up the column, as far as {@code blocks}. Values from
	 * the salmon design: Rapids Leap 3. Current Rider 64.
	 */
	record ClimbWater(int blocks) implements GeneEffect {
		public static final MapCodec<ClimbWater> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 64).fieldOf("blocks").forGetter(ClimbWater::blocks)
		).apply(instance, ClimbWater::new));

		@Override
		public String type() {
			return "climb_water";
		}
	}

	/**
	 * When a mob that targets it is in 16 blocks, the mob in water leaps out of the water, {@code height} blocks up
	 * and {@code distance} blocks ahead, one time each cooldown. Values from the salmon design: Skyleapers 1 and 2,
	 * 1.5 and 3, 2 and 4. High Breach 2 and 4.
	 */
	record Breach(float height, float distance, float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<Breach> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 8.0F).fieldOf("height").forGetter(Breach::height),
				Codec.floatRange(0.5F, 16.0F).fieldOf("distance").forGetter(Breach::distance),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("cooldown_seconds", 4.0F).forGetter(Breach::cooldownSeconds)
		).apply(instance, Breach::new));

		@Override
		public String type() {
			return "breach";
		}
	}

	/**
	 * A mob that spawns in a natural way is a large salmon with the chance. Values from the salmon design: Big Run 0.5.
	 */
	record BigSpawn(float chance) implements GeneEffect {
		public static final MapCodec<BigSpawn> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(BigSpawn::chance)
		).apply(instance, BigSpawn::new));

		@Override
		public String type() {
			return "big_spawn";
		}
	}

	/**
	 * Sets the dye colors of a tropical fish when it spawns. {@code base} and {@code pattern} are lists of dye colors;
	 * the fish takes one of each list at random. With {@code from_coral}, the base color is the dye color nearest to
	 * the coral in 8 blocks. Values from the tropical fish design: Coral Blend, Sand Blend, Puffer Bluff, and Cleaner
	 * Dance.
	 */
	record FishColors(List<net.minecraft.world.item.DyeColor> base, List<net.minecraft.world.item.DyeColor> pattern,
			boolean fromCoral) implements GeneEffect {
		public static final MapCodec<FishColors> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				net.minecraft.util.ExtraCodecs.compactListCodec(net.minecraft.world.item.DyeColor.CODEC)
						.optionalFieldOf("base", List.of()).forGetter(FishColors::base),
				net.minecraft.util.ExtraCodecs.compactListCodec(net.minecraft.world.item.DyeColor.CODEC)
						.optionalFieldOf("pattern", List.of()).forGetter(FishColors::pattern),
				Codec.BOOL.optionalFieldOf("from_coral", false).forGetter(FishColors::fromCoral)
		).apply(instance, FishColors::new));

		@Override
		public String type() {
			return "fish_colors";
		}
	}

	/**
	 * The first hit of each hunter of the list does this many times its damage. Values from the tropical fish design:
	 * Falseyes 0.7, 0.6, and 0.4. Tail Eye 0.4.
	 */
	record FirstHitShield(float multiplier, HolderSet<EntityType<?>> hunters) implements GeneEffect {
		public static final MapCodec<FirstHitShield> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(FirstHitShield::multiplier),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("hunters").forGetter(FirstHitShield::hunters)
		).apply(instance, FirstHitShield::new));

		@Override
		public String type() {
			return "first_hit_shield";
		}
	}

	/**
	 * When a hunter of the list first targets the mob, it gives up the hunt with the chance, and it does not target
	 * the mob for the seconds. Values from the tropical fish design: Bluffers 0.2, 0.3, and 0.5. Puffer Bluff 0.5.
	 */
	record Bluff(float chance, HolderSet<EntityType<?>> hunters, float seconds) implements GeneEffect {
		public static final MapCodec<Bluff> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(Bluff::chance),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("hunters").forGetter(Bluff::hunters),
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("seconds", 30.0F).forGetter(Bluff::seconds)
		).apply(instance, Bluff::new));

		@Override
		public String type() {
			return "bluff";
		}
	}

	/**
	 * When something hurts the mob, the attacker loses it as target and does not target it for the seconds. Values
	 * from the designs: Eye Bar 3. Decoy Ink 4.
	 */
	record ShakeOff(float seconds) implements GeneEffect {
		public static final MapCodec<ShakeOff> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 600.0F).fieldOf("seconds").forGetter(ShakeOff::seconds)
		).apply(instance, ShakeOff::new));

		@Override
		public String type() {
			return "shake_off";
		}
	}

	/**
	 * Each second, each hunter of the list in the radius that targets the mob loses it as target with the chance, and
	 * it does not target the mob for the seconds. Values from the tropical fish design: Fin Flare 2 blocks, 0.25.
	 */
	record FinFlare(float radius, float chance, HolderSet<EntityType<?>> hunters, float seconds) implements GeneEffect {
		public static final MapCodec<FinFlare> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 16.0F).optionalFieldOf("radius", 2.0F).forGetter(FinFlare::radius),
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(FinFlare::chance),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("hunters").forGetter(FinFlare::hunters),
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("seconds", 3.0F).forGetter(FinFlare::seconds)
		).apply(instance, FinFlare::new));

		@Override
		public String type() {
			return "fin_flare";
		}
	}

	/**
	 * The mob swims or walks to the nearest mob of the list in the radius, and stays near it. Values from the tropical
	 * fish design: Cleaners 16, 12, and 8. Cleaner Dance 8.
	 */
	record FollowMobs(float radius, HolderSet<EntityType<?>> mobs) implements GeneEffect {
		public static final MapCodec<FollowMobs> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).fieldOf("radius").forGetter(FollowMobs::radius),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(FollowMobs::mobs)
		).apply(instance, FollowMobs::new));

		@Override
		public String type() {
			return "follow_mobs";
		}
	}

	/**
	 * Each interval, the mobs and the players in the radius lose the status effect. Values from the tropical fish
	 * design: Parasite Pick, Poison, 3 blocks, 5 seconds.
	 */
	record RemoveEffectAura(Holder<MobEffect> effect, float radius, float intervalSeconds) implements GeneEffect {
		public static final MapCodec<RemoveEffectAura> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(RemoveEffectAura::effect),
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 3.0F).forGetter(RemoveEffectAura::radius),
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 5.0F)
						.forGetter(RemoveEffectAura::intervalSeconds)
		).apply(instance, RemoveEffectAura::new));

		@Override
		public String type() {
			return "remove_effect_aura";
		}
	}

	/**
	 * The mob stays in the radius of the coral nearest to its spawn. Away from it, it swims back. Values from the
	 * tropical fish design: Coral Home 16.
	 */
	record CoralHome(float radius) implements GeneEffect {
		public static final MapCodec<CoralHome> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(CoralHome::radius)
		).apply(instance, CoralHome::new));

		@Override
		public String type() {
			return "coral_home";
		}
	}

	/**
	 * Changes the puff of a pufferfish. It puffs up when a mob or a player comes in the radius, with 0 for the vanilla
	 * radius of 2 blocks, and it puffs up this many times as fast. The largest radius counts, and the rates multiply.
	 * Values from the pufferfish design: Swellers 3 and 1, 3 and 1.5, 4 and 2. Quick Puff 4 and 2. Rockhiders rate
	 * 0.8, 0.85, and 0.9.
	 */
	record Puff(float radius, float rate) implements GeneEffect {
		public static final MapCodec<Puff> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 16.0F).optionalFieldOf("radius", 0.0F).forGetter(Puff::radius),
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("rate", 1.0F).forGetter(Puff::rate)
		).apply(instance, Puff::new));

		@Override
		public String type() {
			return "puff";
		}
	}

	/**
	 * A pufferfish stays puffed up this many times as long. Values from the pufferfish design: Long Puff 2.
	 */
	record PuffTime(float multiplier) implements GeneEffect {
		public static final MapCodec<PuffTime> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 10.0F).fieldOf("multiplier").forGetter(PuffTime::multiplier)
		).apply(instance, PuffTime::new));

		@Override
		public String type() {
			return "puff_time";
		}
	}

	/**
	 * Changes the sting of a pufferfish. Its Poison lasts this many times as long, at the amplifier, and the sting also
	 * gives the effect for the seconds. Values from the pufferfish design: Venomspines 1.25, 1.5, and 2. Deep Sting
	 * amplifier 1. Nerve Toxin Slowness for 3 seconds.
	 */
	record Sting(float durationMultiplier, int amplifier, Optional<Holder<MobEffect>> effect, float seconds)
			implements GeneEffect {
		public static final MapCodec<Sting> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("duration_multiplier", 1.0F).forGetter(Sting::durationMultiplier),
				Codec.intRange(0, 4).optionalFieldOf("amplifier", 0).forGetter(Sting::amplifier),
				MobEffect.CODEC.optionalFieldOf("effect").forGetter(Sting::effect),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("seconds", 3.0F).forGetter(Sting::seconds)
		).apply(instance, Sting::new));

		@Override
		public String type() {
			return "sting";
		}
	}

	/**
	 * While a pufferfish is puffed up fully, the hunters of the list in the radius lose it as target and flee from it
	 * for the seconds. Values from the pufferfish design: Bright Spines 4.
	 */
	record SpineScare(float radius, HolderSet<EntityType<?>> hunters, float seconds) implements GeneEffect {
		public static final MapCodec<SpineScare> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 16.0F).optionalFieldOf("radius", 4.0F).forGetter(SpineScare::radius),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("hunters").forGetter(SpineScare::hunters),
				Codec.floatRange(0.5F, 60.0F).optionalFieldOf("seconds", 3.0F).forGetter(SpineScare::seconds)
		).apply(instance, SpineScare::new));

		@Override
		public String type() {
			return "spine_scare";
		}
	}

	/**
	 * When a squid squirts ink, the mobs and the players in the radius get the status effect for the seconds. Values
	 * from the squid design: Murkers Blindness for 2, 3, and 4 seconds in 3 blocks. Dense Ink 4 seconds.
	 */
	record InkCloud(Holder<MobEffect> effect, float seconds, float radius) implements GeneEffect {
		public static final MapCodec<InkCloud> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MobEffect.CODEC.fieldOf("effect").forGetter(InkCloud::effect),
				Codec.floatRange(0.05F, 600.0F).fieldOf("seconds").forGetter(InkCloud::seconds),
				Codec.floatRange(0.5F, 32.0F).optionalFieldOf("radius", 3.0F).forGetter(InkCloud::radius)
		).apply(instance, InkCloud::new));

		@Override
		public String type() {
			return "ink_cloud";
		}
	}

	/**
	 * When a bat picks a flight target in lava, fire, or water, it picks a new one with the chance. Values from the
	 * bat design: Echoers 0.5, 0.75, and 1. Wall Sense 1.
	 */
	record HazardAvoid(float chance) implements GeneEffect {
		public static final MapCodec<HazardAvoid> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(HazardAvoid::chance)
		).apply(instance, HazardAvoid::new));

		@Override
		public String type() {
			return "hazard_avoid";
		}
	}

	/**
	 * A resting bat wakes when a player comes in the radius, also a player that sneaks, and it flies away from the
	 * player. Vanilla wakes at 4 blocks. Values from the bat design: Sonar Ping 8.
	 */
	record RoostWake(float radius) implements GeneEffect {
		public static final MapCodec<RoostWake> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).fieldOf("radius").forGetter(RoostWake::radius)
		).apply(instance, RoostWake::new));

		@Override
		public String type() {
			return "roost_wake";
		}
	}

	/**
	 * A bat roosts only where the light level is 0. Values from the bat design: Deep Roost.
	 */
	record DarkRoost() implements GeneEffect {
		public static final MapCodec<DarkRoost> CODEC = MapCodec.unit(new DarkRoost());

		@Override
		public String type() {
			return "dark_roost";
		}
	}

	/**
	 * While a bat rests, a brown or a red mushroom grows one time each interval on a block in {@code depth} blocks under
	 * its roost where a mushroom can stay. Values from the bat design: Mushroom Bed 600 seconds and 4 blocks.
	 */
	record RoostMushroom(float intervalSeconds, int depth) implements GeneEffect {
		public static final MapCodec<RoostMushroom> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 36000.0F).optionalFieldOf("interval_seconds", 600.0F).forGetter(RoostMushroom::intervalSeconds),
				Codec.intRange(1, 16).optionalFieldOf("depth", 4).forGetter(RoostMushroom::depth)
		).apply(instance, RoostMushroom::new));

		@Override
		public String type() {
			return "roost_mushroom";
		}
	}

	/**
	 * When something hurts the mob, the mobs of its species in the radius wake and fly away. With {@code sound_blocks},
	 * players in that many blocks hear the alarm. Values from the bat design: Colony Alarm 16, and 32 as its downside.
	 */
	record ColonyAlarm(float radius, float soundBlocks) implements GeneEffect {
		public static final MapCodec<ColonyAlarm> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 64.0F).optionalFieldOf("radius", 0.0F).forGetter(ColonyAlarm::radius),
				Codec.floatRange(0.0F, 128.0F).optionalFieldOf("sound_blocks", 0.0F).forGetter(ColonyAlarm::soundBlocks)
		).apply(instance, ColonyAlarm::new));

		@Override
		public String type() {
			return "colony_alarm";
		}
	}

	/**
	 * A parrot mimics the hostile mobs in this many blocks. Vanilla mimics in 20 blocks. Values from the parrot design:
	 * Mimers 25, 30, and 40. Far Mimic 40.
	 */
	record MimicRange(float blocks) implements GeneEffect {
		public static final MapCodec<MimicRange> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 128.0F).fieldOf("blocks").forGetter(MimicRange::blocks)
		).apply(instance, MimicRange::new));

		@Override
		public String type() {
			return "mimic_range";
		}
	}

	/**
	 * The mob moves away from the nearest mob of the list in the radius, as a phantom keeps away from a cat. Phantom
	 * Wing of the bat: cats in 6 blocks.
	 */
	record FleeFrom(HolderSet<EntityType<?>> mobs, float radius, float speed) implements GeneEffect {
		public static final MapCodec<FleeFrom> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(FleeFrom::mobs),
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("radius", 6.0F).forGetter(FleeFrom::radius),
				Codec.floatRange(0.05F, 2.0F).optionalFieldOf("speed", 0.3F).forGetter(FleeFrom::speed)
		).apply(instance, FleeFrom::new));

		@Override
		public String type() {
			return "flee_from";
		}
	}

	/**
	 * A mob of the list in the range that targets this mob becomes its target, also when this mob has another target.
	 * Houndshot of the skeleton: wolves in 16 blocks.
	 */
	record TurnOnHunters(HolderSet<EntityType<?>> mobs, float range) implements GeneEffect {
		public static final MapCodec<TurnOnHunters> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(TurnOnHunters::mobs),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 16.0F).forGetter(TurnOnHunters::range)
		).apply(instance, TurnOnHunters::new));

		@Override
		public String type() {
			return "turn_on_hunters";
		}
	}

	/**
	 * Each interval, the mob cures the parasite of one mob of another species in the radius. Parasite Pick of the
	 * tropical fish: 4 blocks, each 60 seconds.
	 */
	record CureParasite(float radius, float intervalSeconds) implements GeneEffect {
		public static final MapCodec<CureParasite> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("radius", 4.0F).forGetter(CureParasite::radius),
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 60.0F).forGetter(CureParasite::intervalSeconds)
		).apply(instance, CureParasite::new));

		@Override
		public String type() {
			return "cure_parasite";
		}
	}

	/**
	 * When a player that is not its owner comes in the radius, the mob plays the hiss of a creeper, one time each
	 * cooldown, and a wild mob flies away. Values from the parrot design: Creeper Hiss 4. A mimic gene plays another
	 * sound with {@code sound}, and stays with {@code flee} false. Phantom Wing of the bat: the phantom cry in 8 blocks.
	 * Fuse Hiss of the zombie: the creeper hiss in 4 blocks. With {@code looked_at}, only a player that looks at the
	 * mob starts the sound. Eye Shine of the spider: the stare of an enderman in 16 blocks.
	 */
	record HissWarning(float radius, float cooldownSeconds, net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> sound,
			float pitch, boolean flee, boolean lookedAt) implements GeneEffect {
		public static final MapCodec<HissWarning> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("radius", 4.0F).forGetter(HissWarning::radius),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("cooldown_seconds", 5.0F).forGetter(HissWarning::cooldownSeconds),
				net.minecraft.sounds.SoundEvent.CODEC.optionalFieldOf("sound",
						net.minecraft.core.Holder.direct(net.minecraft.sounds.SoundEvents.CREEPER_PRIMED))
						.forGetter(HissWarning::sound),
				Codec.floatRange(0.1F, 2.0F).optionalFieldOf("pitch", 0.5F).forGetter(HissWarning::pitch),
				Codec.BOOL.optionalFieldOf("flee", true).forGetter(HissWarning::flee),
				Codec.BOOL.optionalFieldOf("looked_at", false).forGetter(HissWarning::lookedAt)
		).apply(instance, HissWarning::new));

		public HissWarning(float radius, float cooldownSeconds) {
			this(radius, cooldownSeconds, net.minecraft.core.Holder.direct(net.minecraft.sounds.SoundEvents.CREEPER_PRIMED), 0.5F,
					true, false);
		}

		@Override
		public String type() {
			return "hiss_warning";
		}
	}

	/**
	 * While the parrot sits on the shoulder of a player, the player takes this many times the damage. Values from the
	 * parrot design: Shouldermates 0.95, 0.9, and 0.85.
	 */
	record ShoulderGuard(float multiplier) implements GeneEffect {
		public static final MapCodec<ShoulderGuard> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(ShoulderGuard::multiplier)
		).apply(instance, ShoulderGuard::new));

		@Override
		public String type() {
			return "shoulder_guard";
		}
	}

	/**
	 * While the parrot sits on the shoulder of a player, the hostile mobs in the radius glow for the seconds, one time
	 * each interval. Values from the parrot design: Lookout 16, 2, and 10.
	 */
	record ShoulderGlow(float radius, float seconds, float intervalSeconds) implements GeneEffect {
		public static final MapCodec<ShoulderGlow> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(ShoulderGlow::radius),
				Codec.floatRange(0.5F, 60.0F).optionalFieldOf("seconds", 2.0F).forGetter(ShoulderGlow::seconds),
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 10.0F).forGetter(ShoulderGlow::intervalSeconds)
		).apply(instance, ShoulderGlow::new));

		@Override
		public String type() {
			return "shoulder_glow";
		}
	}

	/**
	 * While the parrot sits on the shoulder of a player, the player takes this many times the fall damage, and the
	 * parrot stays on the shoulder in a fall. Values from the parrot design: Feather Fall 0.7.
	 */
	record FeatherFall(float multiplier) implements GeneEffect {
		public static final MapCodec<FeatherFall> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(FeatherFall::multiplier)
		).apply(instance, FeatherFall::new));

		@Override
		public String type() {
			return "feather_fall";
		}
	}

	/**
	 * While the parrot sits on the shoulder of a player, it mimics each hostile mob that starts to target the player.
	 * Values from the parrot design: Far Mimic.
	 */
	record ShoulderMimic() implements GeneEffect {
		public static final MapCodec<ShoulderMimic> CODEC = MapCodec.unit(new ShoulderMimic());

		@Override
		public String type() {
			return "shoulder_mimic";
		}
	}

	/**
	 * The parrot flies to a jukebox that plays in the radius. Values from the parrot design: Dancers 64, 48, and 32.
	 * Party Wing 32.
	 */
	record SeekJukebox(float radius) implements GeneEffect {
		public static final MapCodec<SeekJukebox> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(4.0F, 128.0F).fieldOf("radius").forGetter(SeekJukebox::radius)
		).apply(instance, SeekJukebox::new));

		@Override
		public String type() {
			return "seek_jukebox";
		}
	}

	/**
	 * While the parrot dances, the parrots in the radius fly to it and dance too. Values from the parrot design: Dance
	 * Call 24.
	 */
	record DanceCall(float radius) implements GeneEffect {
		public static final MapCodec<DanceCall> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 24.0F).forGetter(DanceCall::radius)
		).apply(instance, DanceCall::new));

		@Override
		public String type() {
			return "dance_call";
		}
	}

	/**
	 * The parrot does not eat a cookie, and a cookie does not hurt it. Values from the parrot design: Cookie Wise.
	 */
	record CookieSafe() implements GeneEffect {
		public static final MapCodec<CookieSafe> CODEC = MapCodec.unit(new CookieSafe());

		@Override
		public String type() {
			return "cookie_safe";
		}
	}

	/**
	 * An allay finds items in this many blocks. Vanilla finds them in 32 blocks. Values from the allay design:
	 * Collectors 40, 48, and 64. Wide Search 64.
	 */
	record ItemRange(float blocks) implements GeneEffect {
		public static final MapCodec<ItemRange> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 128.0F).fieldOf("blocks").forGetter(ItemRange::blocks)
		).apply(instance, ItemRange::new));

		@Override
		public String type() {
			return "item_range";
		}
	}

	/**
	 * An allay also collects the items that share an item tag of the list with its item. Values from the allay design:
	 * Kin Sorter with logs, wool, planks, and more.
	 */
	record KinSorter(List<TagKey<Item>> tags) implements GeneEffect {
		public static final MapCodec<KinSorter> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				TagKey.hashedCodec(Registries.ITEM).listOf().fieldOf("tags").forGetter(KinSorter::tags)
		).apply(instance, KinSorter::new));

		@Override
		public String type() {
			return "kin_sorter";
		}
	}

	/**
	 * An allay waits this many seconds between two copies. Vanilla waits 300 seconds. Values from the allay design:
	 * Chimers 240, 180, and 120. Twin Chime 120.
	 */
	record DuplicateWait(float seconds) implements GeneEffect {
		public static final MapCodec<DuplicateWait> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 3600.0F).fieldOf("seconds").forGetter(DuplicateWait::seconds)
		).apply(instance, DuplicateWait::new));

		@Override
		public String type() {
			return "duplicate_wait";
		}
	}

	/**
	 * The copies of an allay have this many times their maximum health. Values from the allay design: Chimers 0.8,
	 * 0.85, and 0.9. Twin Chime 0.9.
	 */
	record CopyHealth(float multiplier) implements GeneEffect {
		public static final MapCodec<CopyHealth> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).fieldOf("multiplier").forGetter(CopyHealth::multiplier)
		).apply(instance, CopyHealth::new));

		@Override
		public String type() {
			return "copy_health";
		}
	}

	/**
	 * When an allay makes a copy, the player keeps the amethyst shard with the chance. Values from the allay design:
	 * Shard Saver 0.5.
	 */
	record ShardSaver(float chance) implements GeneEffect {
		public static final MapCodec<ShardSaver> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(ShardSaver::chance)
		).apply(instance, ShardSaver::new));

		@Override
		public String type() {
			return "shard_saver";
		}
	}

	/**
	 * An allay hears a note block in this many blocks. Vanilla hears it in 16 blocks. Values from the allay design:
	 * Songkeepers 20, 24, and 32. Note Follower 32.
	 */
	record NoteRange(int blocks) implements GeneEffect {
		public static final MapCodec<NoteRange> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 64).fieldOf("blocks").forGetter(NoteRange::blocks)
		).apply(instance, NoteRange::new));

		@Override
		public String type() {
			return "note_range";
		}
	}

	/**
	 * While the state is true, an allay heals 1 health each this many seconds, in place of the vanilla 0.5 seconds.
	 * The shortest wait of the effects that act counts. Values from the allay design: Wisps 4, 3, and 2. Lullaby
	 * 0.25 near music.
	 */
	record HealInterval(float seconds, When when) implements GeneEffect {
		public static final MapCodec<HealInterval> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.05F, 600.0F).fieldOf("seconds").forGetter(HealInterval::seconds),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(HealInterval::when)
		).apply(instance, HealInterval::new));

		@Override
		public String type() {
			return "heal_interval";
		}
	}

	/**
	 * One hit, melee or projectile, misses the mob each cooldown, and the mob steps aside. Values from the allay
	 * design: Phase Dodge 6.
	 */
	record Evade(float cooldownSeconds) implements GeneEffect {
		public static final MapCodec<Evade> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 600.0F).optionalFieldOf("cooldown_seconds", 6.0F).forGetter(Evade::cooldownSeconds)
		).apply(instance, Evade::new));

		@Override
		public String type() {
			return "evade";
		}
	}

	/**
	 * When something hurts the mob, it flies this many blocks up and away. Values from the allay design: Sky Escape 8.
	 */
	record EscapeFlight(float blocks) implements GeneEffect {
		public static final MapCodec<EscapeFlight> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).fieldOf("blocks").forGetter(EscapeFlight::blocks)
		).apply(instance, EscapeFlight::new));

		@Override
		public String type() {
			return "escape_flight";
		}
	}

	/**
	 * Changes the curse of an elder guardian: it comes each interval, it reaches the radius, and it can add a status
	 * effect for the seconds. The shortest interval and the largest radius count. Values from the elder guardian
	 * design: Cursekeepers 55, 50, and 40. Wide Curse 40 and 80. Deep Curse Weakness for 60 seconds.
	 */
	record Curse(float intervalSeconds, float radius, Optional<Holder<MobEffect>> effect, float seconds)
			implements GeneEffect {
		public static final MapCodec<Curse> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("interval_seconds", 0.0F).forGetter(Curse::intervalSeconds),
				Codec.floatRange(0.0F, 256.0F).optionalFieldOf("radius", 0.0F).forGetter(Curse::radius),
				MobEffect.CODEC.optionalFieldOf("effect").forGetter(Curse::effect),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("seconds", 60.0F).forGetter(Curse::seconds)
		).apply(instance, Curse::new));

		@Override
		public String type() {
			return "curse";
		}
	}

	/**
	 * Each second, the spikes of a guardian hurt the players in the radius, with the damage of the spikes. Values from
	 * the elder guardian design: Long Spines 2.
	 */
	record SpikeReach(float radius) implements GeneEffect {
		public static final MapCodec<SpikeReach> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.5F, 8.0F).fieldOf("radius").forGetter(SpikeReach::radius)
		).apply(instance, SpikeReach::new));

		@Override
		public String type() {
			return "spike_reach";
		}
	}

	/**
	 * When a player is in the range, the mob shoots this many spikes at the player each interval, each with the
	 * damage. Values from the elder guardian design: Spine Volley 5 spikes, 3 damage, 8 seconds, 12 blocks.
	 */
	record SpikeVolley(int count, float damage, float intervalSeconds, float range) implements GeneEffect {
		public static final MapCodec<SpikeVolley> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 16).optionalFieldOf("count", 5).forGetter(SpikeVolley::count),
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 3.0F).forGetter(SpikeVolley::damage),
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 8.0F).forGetter(SpikeVolley::intervalSeconds),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("range", 12.0F).forGetter(SpikeVolley::range)
		).apply(instance, SpikeVolley::new));

		@Override
		public String type() {
			return "spike_volley";
		}
	}

	/**
	 * Each interval, a column of bubbles pulls the target of the mob down for the seconds, while the target is in
	 * water. Values from the elder guardian design: Bubble Snare 15 and 3.
	 */
	record BubbleSnare(float intervalSeconds, float seconds) implements GeneEffect {
		public static final MapCodec<BubbleSnare> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 15.0F).forGetter(BubbleSnare::intervalSeconds),
				Codec.floatRange(0.5F, 60.0F).optionalFieldOf("seconds", 3.0F).forGetter(BubbleSnare::seconds)
		).apply(instance, BubbleSnare::new));

		@Override
		public String type() {
			return "bubble_snare";
		}
	}

	/**
	 * The mobs of the list in the radius take this many times the damage. Values from the elder guardian design:
	 * Monumentkeepers 0.85, 0.8, and 0.7 for guardians in 16 blocks.
	 */
	record AllyShield(HolderSet<EntityType<?>> mobs, float multiplier, float radius) implements GeneEffect {
		public static final MapCodec<AllyShield> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(AllyShield::mobs),
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(AllyShield::multiplier),
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 16.0F).forGetter(AllyShield::radius)
		).apply(instance, AllyShield::new));

		@Override
		public String type() {
			return "ally_shield";
		}
	}

	/**
	 * One time, when the health of the mob falls under the threshold, it calls this many mobs of the type to its side.
	 * The mobs in 32 blocks come first, and new ones spawn for the rest. Values from the elder guardian design: Monument
	 * Call 0.5 and 3 guardians.
	 */
	record CallAtHealth(float threshold, int count, Holder<EntityType<?>> mob) implements GeneEffect {
		public static final MapCodec<CallAtHealth> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("threshold", 0.5F).forGetter(CallAtHealth::threshold),
				Codec.intRange(1, 16).optionalFieldOf("count", 3).forGetter(CallAtHealth::count),
				net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.holderByNameCodec().fieldOf("mob")
						.forGetter(CallAtHealth::mob)
		).apply(instance, CallAtHealth::new));

		@Override
		public String type() {
			return "call_at_health";
		}
	}

	/**
	 * The heads of a wither shoot this many times as often, and each head shoots {@code extra} more skulls in each
	 * volley. Values from the wither design: Skullcasters 1.2, 1.3, and 1.5. Triple Volley extra 1.
	 */
	record SkullVolley(float rate, int extra) implements GeneEffect {
		public static final MapCodec<SkullVolley> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("rate", 1.0F).forGetter(SkullVolley::rate),
				Codec.intRange(0, 8).optionalFieldOf("extra", 0).forGetter(SkullVolley::extra)
		).apply(instance, SkullVolley::new));

		@Override
		public String type() {
			return "skull_volley";
		}
	}

	/**
	 * Changes the skulls of a wither while the state is true. The damage and the blast power multiply, and the Wither
	 * effect lasts this many times as long, at {@code extra_amplifier} more levels. Values from the wither design:
	 * Skullcasters damage 0.8, 0.85, and 0.9. Soulburners duration 1.25, 1.5, and 2. Ruiners blast 1.2, 1.3, and 1.5.
	 */
	record Skulls(float damage, float blast, float witherDuration, int extraAmplifier, When when) implements GeneEffect {
		public static final MapCodec<Skulls> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("damage", 1.0F).forGetter(Skulls::damage),
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("blast", 1.0F).forGetter(Skulls::blast),
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("wither_duration", 1.0F).forGetter(Skulls::witherDuration),
				Codec.intRange(0, 4).optionalFieldOf("extra_amplifier", 0).forGetter(Skulls::extraAmplifier),
				When.CODEC.optionalFieldOf("when", When.ALWAYS).forGetter(Skulls::when)
		).apply(instance, Skulls::new));

		@Override
		public String type() {
			return "skulls";
		}
	}

	/**
	 * A wither gets its wither armor below this part of its maximum health. Vanilla is 0.5. The largest threshold
	 * counts. Values from the wither design: Ashshields 0.6, 0.65, and 0.75. Early Armor 0.75.
	 */
	record ArmorThreshold(float threshold) implements GeneEffect {
		public static final MapCodec<ArmorThreshold> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("threshold").forGetter(ArmorThreshold::threshold)
		).apply(instance, ArmorThreshold::new));

		@Override
		public String type() {
			return "armor_threshold";
		}
	}

	/**
	 * With its wither armor, the wither charges at its target one time each interval, breaks the blocks in its path,
	 * and does the damage on a hit. Values from the wither design: Rending Charge 10 seconds and 15 damage.
	 */
	record RendingCharge(float intervalSeconds, float damage) implements GeneEffect {
		public static final MapCodec<RendingCharge> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("interval_seconds", 10.0F).forGetter(RendingCharge::intervalSeconds),
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 15.0F).forGetter(RendingCharge::damage)
		).apply(instance, RendingCharge::new));

		@Override
		public String type() {
			return "rending_charge";
		}
	}

	/**
	 * The spawn explosion of a wither has this power, and it explodes again with {@code armor_power} when it gets its
	 * wither armor. Vanilla spawn power is 7. Values from the wither design: Quake Birth 10 and 7.
	 */
	record Quake(float spawnPower, float armorPower) implements GeneEffect {
		public static final MapCodec<Quake> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 20.0F).optionalFieldOf("spawn_power", 7.0F).forGetter(Quake::spawnPower),
				Codec.floatRange(0.0F, 20.0F).optionalFieldOf("armor_power", 0.0F).forGetter(Quake::armorPower)
		).apply(instance, Quake::new));

		@Override
		public String type() {
			return "quake";
		}
	}

	/**
	 * At each health step, the mob summons this many mobs of the type. One step is 50% health, two steps are 50% and
	 * 25%, and three steps are 75%, 50%, and 25%. The mobs take the genes of their own pool. Values from the wither
	 * design: Legionlords 1, 2, and 3 steps of 3 wither skeletons. Skeleton Host 2 steps of 4.
	 */
	record SummonAtHealth(int steps, int count, Holder<EntityType<?>> mob) implements GeneEffect {
		public static final MapCodec<SummonAtHealth> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 3).fieldOf("steps").forGetter(SummonAtHealth::steps),
				Codec.intRange(1, 16).optionalFieldOf("count", 3).forGetter(SummonAtHealth::count),
				net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.holderByNameCodec().fieldOf("mob")
						.forGetter(SummonAtHealth::mob)
		).apply(instance, SummonAtHealth::new));

		@Override
		public String type() {
			return "summon_at_health";
		}
	}

	/**
	 * Each second, the mobs of the list in the radius get Strength and Resistance for 3 seconds, and they attack the
	 * target of the mob. Values from the wither design: Bone Command 32 with skeletons and wither skeletons.
	 */
	record BoneCommand(float radius, HolderSet<EntityType<?>> mobs) implements GeneEffect {
		public static final MapCodec<BoneCommand> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 32.0F).forGetter(BoneCommand::radius),
				RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("mobs").forGetter(BoneCommand::mobs)
		).apply(instance, BoneCommand::new));

		@Override
		public String type() {
			return "bone_command";
		}
	}

	/**
	 * The mob hears vibrations in this many blocks. Vanilla is 16 for a warden. The largest range counts.
	 */
	record ListenRange(int blocks) implements GeneEffect {
		public static final MapCodec<ListenRange> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.intRange(1, 64).fieldOf("blocks").forGetter(ListenRange::blocks)
		).apply(instance, ListenRange::new));

		@Override
		public String type() {
			return "listen_range";
		}
	}

	/**
	 * Wool does not stop the vibrations that a warden hears, and the warden hears a player that sneaks and moves in the
	 * radius.
	 */
	record DeepHearing(float sneakRadius) implements GeneEffect {
		public static final MapCodec<DeepHearing> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 32.0F).optionalFieldOf("sneak_radius", 4.0F).forGetter(DeepHearing::sneakRadius)
		).apply(instance, DeepHearing::new));

		@Override
		public String type() {
			return "deep_hearing";
		}
	}

	/**
	 * A warden digs back into the ground after this many seconds with no sound. Vanilla is 60. The shortest time
	 * counts.
	 */
	record DigDelay(float seconds) implements GeneEffect {
		public static final MapCodec<DigDelay> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 600.0F).fieldOf("seconds").forGetter(DigDelay::seconds)
		).apply(instance, DigDelay::new));

		@Override
		public String type() {
			return "dig_delay";
		}
	}

	/**
	 * A warden sniffs this many times as often, and its sniff angers it at a target in this many times the vanilla
	 * range of 6 blocks. Values from the warden design: Scenters 1.25, 1.5, and 2.
	 */
	record Sniff(float rate, float range) implements GeneEffect {
		public static final MapCodec<Sniff> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("rate", 1.0F).forGetter(Sniff::rate),
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("range", 1.0F).forGetter(Sniff::range)
		).apply(instance, Sniff::new));

		@Override
		public String type() {
			return "sniff";
		}
	}

	/**
	 * When a warden loses its target, it walks to the last place where the target stood, for this many seconds.
	 */
	record TrailScent(float seconds) implements GeneEffect {
		public static final MapCodec<TrailScent> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("seconds", 30.0F).forGetter(TrailScent::seconds)
		).apply(instance, TrailScent::new));

		@Override
		public String type() {
			return "trail_scent";
		}
	}

	/**
	 * Changes the sonic boom of a warden. A damage above 0 replaces the vanilla 10 damage, and the largest counts. The
	 * boom comes this many times as often. A width above 0 makes the boom also hit each other player in a line of this
	 * width. Values from the warden design: Resonators 12, 13, and 15. Double Boom rate 2. Wide Boom width 3.
	 */
	record SonicBoom(float damage, float rate, float width) implements GeneEffect {
		public static final MapCodec<SonicBoom> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 100.0F).optionalFieldOf("damage", 0.0F).forGetter(SonicBoom::damage),
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("rate", 1.0F).forGetter(SonicBoom::rate),
				Codec.floatRange(0.0F, 16.0F).optionalFieldOf("width", 0.0F).forGetter(SonicBoom::width)
		).apply(instance, SonicBoom::new));

		@Override
		public String type() {
			return "sonic_boom";
		}
	}

	/**
	 * The Darkness pulse of a warden reaches this many blocks, and it comes each interval. 0 keeps the vanilla 20
	 * blocks and 6 seconds. The largest radius and the shortest interval count.
	 */
	record DarknessPulse(float radius, float intervalSeconds) implements GeneEffect {
		public static final MapCodec<DarknessPulse> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 128.0F).optionalFieldOf("radius", 0.0F).forGetter(DarknessPulse::radius),
				Codec.floatRange(0.0F, 600.0F).optionalFieldOf("interval_seconds", 0.0F).forGetter(DarknessPulse::intervalSeconds)
		).apply(instance, DarknessPulse::new));

		@Override
		public String type() {
			return "darkness_pulse";
		}
	}

	/**
	 * Each second, the block under the mob turns to sculk when it is in the tag
	 * {@code #originofspawns:sculk_bloom_blocks}. Each interval, a sculk shrieker grows in the radius. Both follow the
	 * mob griefing rule.
	 */
	record SculkBloom(float radius, float shriekerSeconds) implements GeneEffect {
		public static final MapCodec<SculkBloom> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 32.0F).optionalFieldOf("radius", 8.0F).forGetter(SculkBloom::radius),
				Codec.floatRange(1.0F, 3600.0F).optionalFieldOf("shrieker_seconds", 60.0F).forGetter(SculkBloom::shriekerSeconds)
		).apply(instance, SculkBloom::new));

		@Override
		public String type() {
			return "sculk_bloom";
		}
	}

	/**
	 * When the target of the mob is out of reach for this many seconds, the mob digs into the ground and comes up in
	 * the radius of the target.
	 */
	record BurrowAmbush(float seconds, float radius) implements GeneEffect {
		public static final MapCodec<BurrowAmbush> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 600.0F).optionalFieldOf("seconds", 10.0F).forGetter(BurrowAmbush::seconds),
				Codec.floatRange(0.0F, 8.0F).optionalFieldOf("radius", 2.0F).forGetter(BurrowAmbush::radius)
		).apply(instance, BurrowAmbush::new));

		@Override
		public String type() {
			return "burrow_ambush";
		}
	}

	/**
	 * The end crystals heal the ender dragon this many times as fast. Values from the dragon design: Crystalwardens
	 * 1.2, 1.3, and 1.5. Caged Crystals 0.75.
	 */
	record CrystalHeal(float multiplier) implements GeneEffect {
		public static final MapCodec<CrystalHeal> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(CrystalHeal::multiplier)
		).apply(instance, CrystalHeal::new));

		@Override
		public String type() {
			return "crystal_heal";
		}
	}

	/**
	 * When the ender dragon is in the End, each end crystal on a pillar gets a cage of iron bars.
	 */
	record CagedCrystals() implements GeneEffect {
		public static final MapCodec<CagedCrystals> CODEC = MapCodec.unit(new CagedCrystals());

		@Override
		public String type() {
			return "caged_crystals";
		}
	}

	/**
	 * One time in the fight, each end crystal on a pillar grows back this many seconds after it breaks.
	 */
	record CrystalRegrowth(float seconds) implements GeneEffect {
		public static final MapCodec<CrystalRegrowth> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 3600.0F).optionalFieldOf("seconds", 60.0F).forGetter(CrystalRegrowth::seconds)
		).apply(instance, CrystalRegrowth::new));

		@Override
		public String type() {
			return "crystal_regrowth";
		}
	}

	/**
	 * Changes the breath clouds of the mob: their radius, their time, and their damage multiply. Each cloud also
	 * hatches this many endermites. Values from the dragon design: Breathbearers radius 1.2, 1.3, and 1.5. Wide
	 * Breath radius 2 and duration 2. Breath Volley damage 0.8. Mite Brood mites 3, and duration 0.5.
	 */
	record BreathCloud(float radius, float duration, float damage, int mites) implements GeneEffect {
		public static final MapCodec<BreathCloud> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("radius", 1.0F).forGetter(BreathCloud::radius),
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("duration", 1.0F).forGetter(BreathCloud::duration),
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("damage", 1.0F).forGetter(BreathCloud::damage),
				Codec.intRange(0, 16).optionalFieldOf("mites", 0).forGetter(BreathCloud::mites)
		).apply(instance, BreathCloud::new));

		@Override
		public String type() {
			return "breath_cloud";
		}
	}

	/**
	 * The ender dragon strafes this many times as often, and each strafe shoots this many fireballs with a small
	 * spread. Values from the dragon design: Breath Volley fireballs 3. Wide Breath rate 0.5.
	 */
	record Strafe(float rate, int fireballs) implements GeneEffect {
		public static final MapCodec<Strafe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.1F, 10.0F).optionalFieldOf("rate", 1.0F).forGetter(Strafe::rate),
				Codec.intRange(1, 8).optionalFieldOf("fireballs", 1).forGetter(Strafe::fireballs)
		).apply(instance, Strafe::new));

		@Override
		public String type() {
			return "strafe";
		}
	}

	/**
	 * The wing sweep of the ender dragon throws players this many times as far, and this many times as high. Values
	 * from the dragon design: Wingstorms 1.2, 1.3, and 1.5. Gale Wings 2 and 2.
	 */
	record WingSweep(float knockback, float lift) implements GeneEffect {
		public static final MapCodec<WingSweep> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("knockback", 1.0F).forGetter(WingSweep::knockback),
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("lift", 1.0F).forGetter(WingSweep::lift)
		).apply(instance, WingSweep::new));

		@Override
		public String type() {
			return "wing_sweep";
		}
	}

	/**
	 * The parts of the ender dragon other than the head and the neck take the damage divided by this number, and 1
	 * more. Vanilla is 4. The smallest divisor counts. Values from the dragon design: Gale Wings 2.
	 */
	record PartDamage(float divisor) implements GeneEffect {
		public static final MapCodec<PartDamage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 16.0F).fieldOf("divisor").forGetter(PartDamage::divisor)
		).apply(instance, PartDamage::new));

		@Override
		public String type() {
			return "part_damage";
		}
	}

	/**
	 * The ender dragon flies up after it takes this part of its maximum health while it sits. Vanilla is 0.25. The
	 * largest part counts. Values from the dragon design: Wingstorms 0.4, 0.35, and 0.333.
	 */
	record SitDamageLimit(float fraction) implements GeneEffect {
		public static final MapCodec<SitDamageLimit> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.01F, 1.0F).fieldOf("fraction").forGetter(SitDamageLimit::fraction)
		).apply(instance, SitDamageLimit::new));

		@Override
		public String type() {
			return "sit_damage_limit";
		}
	}

	/**
	 * The head of the ender dragon takes this many times the damage. Values from the dragon design: Breathbearers 1.2,
	 * 1.15, and 1.1.
	 */
	record HeadDamageTaken(float multiplier) implements GeneEffect {
		public static final MapCodec<HeadDamageTaken> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 10.0F).fieldOf("multiplier").forGetter(HeadDamageTaken::multiplier)
		).apply(instance, HeadDamageTaken::new));

		@Override
		public String type() {
			return "head_damage_taken";
		}
	}

	/**
	 * When the ender dragon starts to charge, it rises to this many blocks above its target and dives. Its charge does
	 * this many times the damage.
	 */
	record DiveStrike(float height, float damage) implements GeneEffect {
		public static final MapCodec<DiveStrike> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(0.0F, 128.0F).optionalFieldOf("height", 30.0F).forGetter(DiveStrike::height),
				Codec.floatRange(0.0F, 10.0F).optionalFieldOf("damage", 2.0F).forGetter(DiveStrike::damage)
		).apply(instance, DiveStrike::new));

		@Override
		public String type() {
			return "dive_strike";
		}
	}

	/**
	 * When the ender dragon lands on the portal, it roars, and the players in the radius get Levitation for the
	 * seconds.
	 */
	record LiftRoar(float radius, float seconds) implements GeneEffect {
		public static final MapCodec<LiftRoar> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(1.0F, 64.0F).optionalFieldOf("radius", 12.0F).forGetter(LiftRoar::radius),
				Codec.floatRange(0.05F, 60.0F).optionalFieldOf("seconds", 3.0F).forGetter(LiftRoar::seconds)
		).apply(instance, LiftRoar::new));

		@Override
		public String type() {
			return "lift_roar";
		}
	}

	/**
	 * The ender dragon looks for a target this many seconds longer while it sits on the portal. Vanilla is 5 seconds.
	 */
	record SitTime(float extraSeconds) implements GeneEffect {
		public static final MapCodec<SitTime> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.floatRange(-5.0F, 60.0F).fieldOf("extra_seconds").forGetter(SitTime::extraSeconds)
		).apply(instance, SitTime::new));

		@Override
		public String type() {
			return "sit_time";
		}
	}
}
