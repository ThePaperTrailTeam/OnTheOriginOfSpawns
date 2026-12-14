package io.github.stivengjekaj.originofspawns.evolution;

import java.util.Locale;

/**
 * The option of the mob info panel. The player picks one of three modes.
 */
public enum MobInfoMode {
	/**
	 * The panel shows each time that the player looks at a mob with genes.
	 */
	ALWAYS,
	/**
	 * The panel shows only when the player holds the notebook in one hand.
	 */
	NOTEBOOK,
	/**
	 * The panel does not show.
	 */
	OFF;

	/**
	 * Tells if the panel shows in this mode.
	 *
	 * @param holdsNotebook true when the player holds the notebook in one hand
	 */
	public boolean visible(boolean holdsNotebook) {
		return this == ALWAYS || this == NOTEBOOK && holdsNotebook;
	}

	/**
	 * Returns the mode after this mode, in the order always, notebook, off, always.
	 */
	public MobInfoMode next() {
		return values()[(ordinal() + 1) % values().length];
	}

	/**
	 * Returns the name of the mode in the options file.
	 */
	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	/**
	 * Finds a mode by the name in the options file. An unknown name gives ALWAYS.
	 */
	public static MobInfoMode byId(String id) {
		for (MobInfoMode mode : values()) {
			if (mode.id().equals(id == null ? "" : id.trim())) {
				return mode;
			}
		}
		return ALWAYS;
	}

	/**
	 * Returns the key of the text that tells the player the mode.
	 */
	public String translationKey() {
		return "mob_info.originofspawns.mode." + id();
	}
}
