package io.github.stivengjekaj.originofspawns.registry;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;

import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

/**
 * The gamerules of the mod.
 */
public final class ModGameRules {
	/**
	 * The speed of evolution in percent. 100 is the speed on Normal. The default, -1, follows the difficulty.
	 */
	public static final GameRule<Integer> EVOLUTION_SPEED = GameRuleBuilder.forInteger(-1).minValue(-1)
			.category(GameRuleCategory.MOBS).buildAndRegister(OriginOfSpawns.id("evolution_speed"));

	/**
	 * True if a species can go extinct in a biome category. The default is true.
	 */
	public static final GameRule<Boolean> EXTINCTION = GameRuleBuilder.forBoolean(true)
			.category(GameRuleCategory.MOBS).buildAndRegister(OriginOfSpawns.id("extinction"));

	/**
	 * True if each defeat of a boss makes its next fight stronger. The default is true.
	 */
	public static final GameRule<Boolean> BOSS_LINEAGE = GameRuleBuilder.forBoolean(true)
			.category(GameRuleCategory.MOBS).buildAndRegister(OriginOfSpawns.id("boss_lineage"));

	/**
	 * True if a mass extinction can strike a biome category. The default is true.
	 */
	public static final GameRule<Boolean> MASS_EXTINCTION = GameRuleBuilder.forBoolean(true)
			.category(GameRuleCategory.MOBS).buildAndRegister(OriginOfSpawns.id("mass_extinction"));

	/**
	 * When it is false, no mob catches a parasite. The mobs that have one keep it, and a cure still acts.
	 */
	public static final GameRule<Boolean> PARASITES = GameRuleBuilder.forBoolean(true)
			.category(GameRuleCategory.MOBS).buildAndRegister(OriginOfSpawns.id("parasites"));

	/**
	 * True if the wither and the ender dragon take a gene that counters the strongest pressure of the world. The default
	 * is true.
	 */
	public static final GameRule<Boolean> BOSS_WORLD_GENE = GameRuleBuilder.forBoolean(true)
			.category(GameRuleCategory.MOBS).buildAndRegister(OriginOfSpawns.id("boss_world_gene"));

	/**
	 * True if the lab can restore the genes of a lost fossil into a pool. It does not stop a revive. The default is true.
	 */
	public static final GameRule<Boolean> LAB_REVIVAL = GameRuleBuilder.forBoolean(true)
			.category(GameRuleCategory.MOBS).buildAndRegister(OriginOfSpawns.id("lab_revival"));

	/**
	 * True if the export of the world holds the names of the players. The default is false: the page writes "a player".
	 */
	public static final GameRule<Boolean> NAMES_IN_EXPORT = GameRuleBuilder.forBoolean(false)
			.category(GameRuleCategory.MISC).buildAndRegister(OriginOfSpawns.id("names_in_export"));

	private ModGameRules() {
	}

	/**
	 * Loads the class, so that the game registers the gamerules.
	 */
	public static void register() {
	}
}
