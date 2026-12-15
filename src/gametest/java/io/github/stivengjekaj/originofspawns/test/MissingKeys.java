package io.github.stivengjekaj.originofspawns.test;

import java.util.Set;
import java.util.TreeSet;

import net.minecraft.locale.Language;

/**
 * The keys of the mod that a text asked for, with no entry in the language. Only a language with the keys of the mod
 * counts: the server language of a game test has none.
 */
public final class MissingKeys {
	private static final Set<String> MISSING = new TreeSet<>();

	private MissingKeys() {
	}

	public static synchronized void check(Language language, String key) {
		if (key.contains("originofspawns") && language.has("item.originofspawns.beagle_notebook") && !language.has(key)) {
			MISSING.add(key);
		}
	}

	/**
	 * Returns the missing keys so far, and forgets them.
	 */
	public static synchronized Set<String> take() {
		Set<String> keys = new TreeSet<>(MISSING);
		MISSING.clear();
		return keys;
	}
}
