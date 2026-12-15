package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.List;

/**
 * Keeps the texts that the screen draws and the sounds that the client plays, so that a client test can check the
 * words of a page and not only take a screenshot of it.
 */
public final class DrawnText {
	private static final List<String> LINES = new ArrayList<>();
	private static final List<net.minecraft.resources.Identifier> SOUNDS = new ArrayList<>();

	private DrawnText() {
	}

	/**
	 * Forgets the texts drawn before now.
	 */
	public static synchronized void clear() {
		LINES.clear();
		SOUNDS.clear();
	}

	/**
	 * Keeps the id of one played sound.
	 */
	public static synchronized void sound(net.minecraft.resources.Identifier id) {
		if (SOUNDS.size() < 1_000) {
			SOUNDS.add(id);
		}
	}

	/**
	 * Returns the ids of the sounds played since the last clear.
	 */
	public static synchronized List<net.minecraft.resources.Identifier> sounds() {
		return List.copyOf(SOUNDS);
	}

	/**
	 * Keeps one drawn text.
	 */
	public static synchronized void add(String text) {
		if (!text.isBlank() && LINES.size() < 10_000) {
			LINES.add(text);
		}
	}

	/**
	 * Returns the texts drawn since the last clear.
	 */
	public static synchronized List<String> lines() {
		return List.copyOf(LINES);
	}

	/**
	 * Returns the words of the list that no drawn text holds.
	 */
	public static synchronized List<String> missing(String... words) {
		// A long text wraps on more lines, so the check also reads all lines as one text.
		String all = normal(String.join(" ", LINES));
		List<String> missing = new ArrayList<>();
		for (String word : words) {
			if (LINES.stream().noneMatch(line -> line.contains(word)) && !all.contains(normal(word))) {
				missing.add(word);
			}
		}
		return missing;
	}

	private static String normal(String text) {
		return text.replaceAll("\\s+", " ").trim();
	}
}
