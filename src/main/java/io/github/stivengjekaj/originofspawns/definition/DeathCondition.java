package io.github.stivengjekaj.originofspawns.definition;

import java.util.Locale;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

/**
 * A fact about a death that a pressure can require. The mod finds the facts of each death.
 */
public enum DeathCondition implements StringRepresentable {
	/**
	 * The mob targeted a player, but did not damage a player before it died.
	 */
	UNREACHED,
	/**
	 * The sun burned the mob, and fire killed it.
	 */
	SUNLIGHT,
	/**
	 * The mob was in the view of its killer, at more than 8 blocks, for 2 seconds or more before the death.
	 */
	SPOTTED,
	/**
	 * No other mob of the same species was in 8 blocks.
	 */
	ALONE,
	/**
	 * 3 or more mobs of the same species died in 8 blocks in 5 seconds.
	 */
	CROWD,
	/**
	 * A critical hit of a player killed the mob.
	 */
	CRITICAL,
	/**
	 * An iron golem killed the mob.
	 */
	GOLEM,
	/**
	 * The mob killed a player. This is not a death of the mob.
	 */
	PLAYER_DEATH,
	/**
	 * The mob died in water.
	 */
	IN_WATER,
	/**
	 * The mob died out of water.
	 */
	ON_LAND,
	/**
	 * The mob died in a cold biome, or freezing killed it.
	 */
	COLD,
	/**
	 * The mob died while it was dark outside, between dusk and dawn.
	 */
	NIGHT,
	/**
	 * The killer was in a boat.
	 */
	BOAT,
	/**
	 * A wolf killed the mob.
	 */
	WOLF,
	/**
	 * The killer blocked a hit with a shield in the 10 seconds before the death, or holds its shield up now.
	 */
	SHIELD,
	/**
	 * It snowed on the mob when it died.
	 */
	SNOW,
	/**
	 * The mob died in a biome that is not cold.
	 */
	WARM,
	/**
	 * The mob died in a biome that is not wet.
	 */
	DRY,
	/**
	 * Someone sheared the mob before its death.
	 */
	SHEARS,
	/**
	 * The killer hit the mob with a weapon with the Smite enchantment.
	 */
	SMITE,
	/**
	 * The mob died while it was bright outside.
	 */
	DAY,
	/**
	 * The creeper died while its fuse burned.
	 */
	FUSE,
	/**
	 * The killer hit the mob with a weapon with the Bane of Arthropods enchantment.
	 */
	BANE,
	/**
	 * The mob died as a part of a raid.
	 */
	RAID,
	/**
	 * The mob is a creaking that died when its heart broke, and it was more than 16 blocks from its heart.
	 */
	HEART_FAR,
	/**
	 * The mob is a creaking that died when its heart broke, and in the 30 seconds before, a player hurt it and its heart
	 * showed the trail of particles.
	 */
	HEART_TRAIL,
	/**
	 * A mob of another species that no player controls killed the mob.
	 */
	PREDATOR,
	/**
	 * The mob died while it helped its kin against a player, or in the 5 seconds after its help ended.
	 */
	KIN,
	/**
	 * The mob had a parasite when it died.
	 */
	PARASITE,
	/**
	 * Fire or lava killed the mob, or it died in a hot biome or in the Nether.
	 */
	HEAT,
	/**
	 * A player killed the mob.
	 */
	PLAYER,
	/**
	 * A zombie of any kind killed the mob, or turned it into a zombie.
	 */
	ZOMBIE,
	/**
	 * Not a death: a player traded with the mob.
	 */
	TRADE,
	/**
	 * Not a death: the mob lived a full day in a village with an iron golem and with a bed for each villager.
	 */
	PROTECTED,
	/**
	 * Not a death: a player cured a zombie villager.
	 */
	CURE;

	public static final Codec<DeathCondition> CODEC = StringRepresentable.fromEnum(DeathCondition::values);

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}
}
