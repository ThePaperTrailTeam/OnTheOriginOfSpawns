package io.github.stivengjekaj.originofspawns.export;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * A pixel font of 5 x 7 cells that the poster draws with code, so a server with no screen and no fonts can make the
 * poster. It has the capital letters, the digits, and the common signs. A small letter shows as its capital.
 */
public final class PixelFont {
	public static final int WIDTH = 5;
	public static final int HEIGHT = 7;
	private static final Map<Character, String[]> GLYPHS = new HashMap<>();

	static {
		glyph('A', ".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#");
		glyph('B', "####.", "#...#", "#...#", "####.", "#...#", "#...#", "####.");
		glyph('C', ".###.", "#...#", "#....", "#....", "#....", "#...#", ".###.");
		glyph('D', "####.", "#...#", "#...#", "#...#", "#...#", "#...#", "####.");
		glyph('E', "#####", "#....", "#....", "####.", "#....", "#....", "#####");
		glyph('F', "#####", "#....", "#....", "####.", "#....", "#....", "#....");
		glyph('G', ".###.", "#...#", "#....", "#.###", "#...#", "#...#", ".####");
		glyph('H', "#...#", "#...#", "#...#", "#####", "#...#", "#...#", "#...#");
		glyph('I', ".###.", "..#..", "..#..", "..#..", "..#..", "..#..", ".###.");
		glyph('J', "..###", "...#.", "...#.", "...#.", "...#.", "#..#.", ".##..");
		glyph('K', "#...#", "#..#.", "#.#..", "##...", "#.#..", "#..#.", "#...#");
		glyph('L', "#....", "#....", "#....", "#....", "#....", "#....", "#####");
		glyph('M', "#...#", "##.##", "#.#.#", "#.#.#", "#...#", "#...#", "#...#");
		glyph('N', "#...#", "#...#", "##..#", "#.#.#", "#..##", "#...#", "#...#");
		glyph('O', ".###.", "#...#", "#...#", "#...#", "#...#", "#...#", ".###.");
		glyph('P', "####.", "#...#", "#...#", "####.", "#....", "#....", "#....");
		glyph('Q', ".###.", "#...#", "#...#", "#...#", "#.#.#", "#..#.", ".##.#");
		glyph('R', "####.", "#...#", "#...#", "####.", "#.#..", "#..#.", "#...#");
		glyph('S', ".####", "#....", "#....", ".###.", "....#", "....#", "####.");
		glyph('T', "#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#..");
		glyph('U', "#...#", "#...#", "#...#", "#...#", "#...#", "#...#", ".###.");
		glyph('V', "#...#", "#...#", "#...#", "#...#", "#...#", ".#.#.", "..#..");
		glyph('W', "#...#", "#...#", "#...#", "#.#.#", "#.#.#", "#.#.#", ".#.#.");
		glyph('X', "#...#", "#...#", ".#.#.", "..#..", ".#.#.", "#...#", "#...#");
		glyph('Y', "#...#", "#...#", ".#.#.", "..#..", "..#..", "..#..", "..#..");
		glyph('Z', "#####", "....#", "...#.", "..#..", ".#...", "#....", "#####");
		glyph('0', ".###.", "#...#", "#..##", "#.#.#", "##..#", "#...#", ".###.");
		glyph('1', "..#..", ".##..", "..#..", "..#..", "..#..", "..#..", ".###.");
		glyph('2', ".###.", "#...#", "....#", "...#.", "..#..", ".#...", "#####");
		glyph('3', "#####", "...#.", "..#..", "...#.", "....#", "#...#", ".###.");
		glyph('4', "...#.", "..##.", ".#.#.", "#..#.", "#####", "...#.", "...#.");
		glyph('5', "#####", "#....", "####.", "....#", "....#", "#...#", ".###.");
		glyph('6', "..##.", ".#...", "#....", "####.", "#...#", "#...#", ".###.");
		glyph('7', "#####", "....#", "...#.", "..#..", ".#...", ".#...", ".#...");
		glyph('8', ".###.", "#...#", "#...#", ".###.", "#...#", "#...#", ".###.");
		glyph('9', ".###.", "#...#", "#...#", ".####", "....#", "...#.", ".##..");
		glyph(' ', ".....", ".....", ".....", ".....", ".....", ".....", ".....");
		glyph('.', ".....", ".....", ".....", ".....", ".....", ".##..", ".##..");
		glyph(',', ".....", ".....", ".....", ".....", ".##..", "..#..", ".#...");
		glyph(':', ".....", ".##..", ".##..", ".....", ".##..", ".##..", ".....");
		glyph('\'', "..#..", "..#..", ".#...", ".....", ".....", ".....", ".....");
		glyph('-', ".....", ".....", ".....", "#####", ".....", ".....", ".....");
		glyph('%', "##..#", "##..#", "...#.", "..#..", ".#...", "#..##", "#..##");
		glyph('(', "...#.", "..#..", ".#...", ".#...", ".#...", "..#..", "...#.");
		glyph(')', ".#...", "..#..", "...#.", "...#.", "...#.", "..#..", ".#...");
		glyph('/', "....#", "....#", "...#.", "..#..", ".#...", "#....", "#....");
		glyph('!', "..#..", "..#..", "..#..", "..#..", "..#..", ".....", "..#..");
		glyph('?', ".###.", "#...#", "....#", "...#.", "..#..", ".....", "..#..");
		glyph('&', ".##..", "#..#.", "#.#..", ".#...", "#.#.#", "#..#.", ".##.#");
		glyph('+', ".....", "..#..", "..#..", "#####", "..#..", "..#..", ".....");
	}

	private PixelFont() {
	}

	private static void glyph(char letter, String... rows) {
		GLYPHS.put(letter, rows);
	}

	/**
	 * Returns true if the font has the character, after the change to a capital.
	 */
	public static boolean has(char letter) {
		return GLYPHS.containsKey(Character.toUpperCase(letter));
	}

	/**
	 * Returns the width of the text in pixels at the scale. Each cell has one free column after it.
	 */
	public static int width(String text, int scale) {
		return text.isEmpty() ? 0 : text.length() * (WIDTH + 1) * scale - scale;
	}

	/** The smallest scale that a reader can read on the poster. */
	public static final int MIN_SCALE = 2;

	/**
	 * Returns the largest scale, at most the given one and at least 2, at which the text fits the width.
	 */
	public static int fit(String text, int scale, int width) {
		int fit = scale;
		while (fit > MIN_SCALE && width(text, fit) > width) {
			fit--;
		}
		return fit;
	}

	/**
	 * Returns the text cut with a period at the end, so that it fits the width at the scale.
	 */
	public static String cut(String text, int scale, int width) {
		if (width(text, scale) <= width) {
			return text;
		}
		String cut = text;
		while (!cut.isEmpty() && width(cut + ".", scale) > width) {
			cut = cut.substring(0, cut.length() - 1);
		}
		return cut.replaceAll("[\\s,.:;-]+$", "") + ".";
	}

	/**
	 * Draws the text centered on the x, at the largest scale up to the given one that fits the width. Text that does
	 * not fit at scale 2 is cut.
	 */
	public static void drawFitted(Graphics2D graphics, String text, int centerX, int y, int scale, int width,
			Color color) {
		int fit = fit(text, scale, width);
		drawCentered(graphics, cut(text, fit, width), centerX, y, fit, color);
	}

	/**
	 * Draws the text with its top left corner at the point. A character that the font does not have shows as a
	 * space.
	 */
	public static void draw(Graphics2D graphics, String text, int x, int y, int scale, Color color) {
		graphics.setColor(color);
		String upper = text.toUpperCase(Locale.ROOT);
		for (int i = 0; i < upper.length(); i++) {
			String[] rows = GLYPHS.getOrDefault(upper.charAt(i), GLYPHS.get(' '));
			int left = x + i * (WIDTH + 1) * scale;
			for (int row = 0; row < HEIGHT; row++) {
				for (int column = 0; column < WIDTH; column++) {
					if (rows[row].charAt(column) == '#') {
						graphics.fillRect(left + column * scale, y + row * scale, scale, scale);
					}
				}
			}
		}
	}

	/**
	 * Draws the text centered on the x.
	 */
	public static void drawCentered(Graphics2D graphics, String text, int centerX, int y, int scale, Color color) {
		draw(graphics, text, centerX - width(text, scale) / 2, y, scale, color);
	}
}
