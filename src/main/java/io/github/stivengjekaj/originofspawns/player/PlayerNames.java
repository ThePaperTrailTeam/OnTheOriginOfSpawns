package io.github.stivengjekaj.originofspawns.player;

import net.minecraft.resources.Identifier;

/**
 * The translation keys of the names of the player entries.
 */
public final class PlayerNames {
	private PlayerNames() {
	}

	public static String inheritedKey(Identifier id) {
		return "inherited_gene." + id.getNamespace() + "." + id.getPath();
	}

	public static String familyKey(Identifier id) {
		return "player_family." + id.getNamespace() + "." + id.getPath();
	}

	public static String perkKey(Identifier id) {
		return "perk." + id.getNamespace() + "." + id.getPath();
	}
}
