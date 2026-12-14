package io.github.stivengjekaj.originofspawns.definition;

import java.util.Locale;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

/**
 * A kind of activity of a player. The classes and the inherited genes count it.
 */
public enum PlayerActivity implements StringRepresentable {
	/**
	 * Blocks placed. One point is one block.
	 */
	PLACE(1.0),
	/**
	 * Damage dealt. One point is 2 damage.
	 */
	FIGHT(2.0),
	/**
	 * Blocks traveled. One point is 20 blocks.
	 */
	TRAVEL(20.0),
	/**
	 * Blocks mined under the surface. One point is one block.
	 */
	MINE(1.0),
	/**
	 * Crops harvested and animals bred. One point is one crop or one animal.
	 */
	FARM(1.0);

	public static final Codec<PlayerActivity> CODEC = StringRepresentable.fromEnum(PlayerActivity::values);

	private final double perPoint;

	PlayerActivity(double perPoint) {
		this.perPoint = perPoint;
	}

	/**
	 * Returns the amount of the activity that makes one class point.
	 */
	public double perPoint() {
		return perPoint;
	}

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}
}
