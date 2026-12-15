package io.github.stivengjekaj.originofspawns.client.screen.book;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

/**
 * Draws the parts of the book: the tiled art, the ink lines, and the text. The art parts tile. They do not stretch.
 */
public final class BookArt {
	public static final int INK = 0xFF3B2F22;
	public static final int FADED_INK = 0xFF7A6A52;
	public static final int PENCIL = 0xFF948E84;
	public static final int RED_INK = 0xFF8C2A1E;
	/** The gold ink of the event markers. */
	public static final int GOLD_INK = 0xFF9A7418;
	public static final int HIGHLIGHT = 0x30704A20;
	/**
	 * The light track behind a bar.
	 */
	public static final int TRACK = 0xFFD9CCB0;
	/**
	 * The ink colors of the lines of a chart, one for each line.
	 */
	public static final int[] LINE_INKS = {0xFF3B2F22, 0xFF8C2A1E, 0xFF2E4A7A, 0xFF3E6B35, 0xFF6A3E78};

	public static final Identifier BOOK = texture("book");
	public static final Identifier FOLD = texture("fold");
	public static final Identifier TAB = texture("tab");
	public static final Identifier TAB_OPEN = texture("tab_open");
	public static final int BOOK_BORDER = 10;
	public static final int BOOK_SIZE = 84;
	public static final int FOLD_WIDTH = 12;
	public static final int FOLD_HEIGHT = 64;
	public static final int TAB_WIDTH = 24;
	public static final int TAB_HEIGHT = 14;
	public static final int TAB_BORDER = 4;
	public static final int RIBBON_WIDTH = 9;
	public static final int RIBBON_HEIGHT = 26;
	public static final int RIBBON_OPEN_HEIGHT = 38;

	private static final Map<Identifier, Boolean> EXISTS = new HashMap<>();

	private BookArt() {
	}

	/**
	 * Returns the texture of a ribbon. A chapter with no ribbon art yet uses the ribbon of the Records chapter.
	 */
	public static Identifier ribbon(String chapter, boolean open) {
		Identifier texture = texture("ribbon_" + chapter + (open ? "_open" : ""));
		return exists(texture) ? texture : texture("ribbon_records" + (open ? "_open" : ""));
	}

	public static Identifier texture(String name) {
		return OriginOfSpawns.id("textures/gui/notebook/" + name + ".png");
	}

	/**
	 * Returns true if the resource packs have the texture.
	 */
	public static boolean exists(Identifier texture) {
		return EXISTS.computeIfAbsent(texture,
				id -> Minecraft.getInstance().getResourceManager().getResource(id).isPresent());
	}

	/**
	 * Fills an area with a part of a texture. The part repeats. It does not stretch.
	 */
	public static void tile(GuiGraphicsExtractor graphics, Identifier texture, int textureWidth, int textureHeight,
			int u, int v, int partWidth, int partHeight, int x, int y, int width, int height) {
		for (int dy = 0; dy < height; dy += partHeight) {
			int h = Math.min(partHeight, height - dy);
			for (int dx = 0; dx < width; dx += partWidth) {
				int w = Math.min(partWidth, width - dx);
				graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x + dx, y + dy, u, v, w, h, textureWidth,
						textureHeight);
			}
		}
	}

	/**
	 * Draws a 9-slice texture. The corners stay. The edges and the middle tile.
	 */
	public static void nineSlice(GuiGraphicsExtractor graphics, Identifier texture, int textureWidth, int textureHeight,
			int border, int x, int y, int width, int height) {
		int midW = textureWidth - border * 2;
		int midH = textureHeight - border * 2;
		int innerW = width - border * 2;
		int innerH = height - border * 2;
		int right = textureWidth - border;
		int bottom = textureHeight - border;
		tile(graphics, texture, textureWidth, textureHeight, 0, 0, border, border, x, y, border, border);
		tile(graphics, texture, textureWidth, textureHeight, right, 0, border, border, x + width - border, y, border, border);
		tile(graphics, texture, textureWidth, textureHeight, 0, bottom, border, border, x, y + height - border, border, border);
		tile(graphics, texture, textureWidth, textureHeight, right, bottom, border, border, x + width - border,
				y + height - border, border, border);
		tile(graphics, texture, textureWidth, textureHeight, border, 0, midW, border, x + border, y, innerW, border);
		tile(graphics, texture, textureWidth, textureHeight, border, bottom, midW, border, x + border, y + height - border,
				innerW, border);
		tile(graphics, texture, textureWidth, textureHeight, 0, border, border, midH, x, y + border, border, innerH);
		tile(graphics, texture, textureWidth, textureHeight, right, border, border, midH, x + width - border, y + border,
				border, innerH);
		tile(graphics, texture, textureWidth, textureHeight, border, border, midW, midH, x + border, y + border, innerW,
				innerH);
	}

	public static void icon(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int size) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, size, size, 16, 16, 16, 16);
	}

	/**
	 * Draws a line of ink, 1 pixel wide, with no smooth edges.
	 */
	public static void line(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int color) {
		if (x0 == x1) {
			graphics.fill(x0, Math.min(y0, y1), x0 + 1, Math.max(y0, y1) + 1, color);
			return;
		}
		if (y0 == y1) {
			graphics.fill(Math.min(x0, x1), y0, Math.max(x0, x1) + 1, y0 + 1, color);
			return;
		}
		int dx = Math.abs(x1 - x0);
		int dy = -Math.abs(y1 - y0);
		int sx = x0 < x1 ? 1 : -1;
		int sy = y0 < y1 ? 1 : -1;
		int error = dx + dy;
		int x = x0;
		int y = y0;
		while (true) {
			graphics.fill(x, y, x + 1, y + 1, color);
			if (x == x1 && y == y1) {
				return;
			}
			int twice = 2 * error;
			if (twice >= dy) {
				error += dy;
				x += sx;
			}
			if (twice <= dx) {
				error += dx;
				y += sy;
			}
		}
	}

	/**
	 * Draws a frame of ink lines, with short ticks at the corners, as on a field note.
	 */
	public static void frame(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
		graphics.outline(x, y, width, height, color);
		line(graphics, x - 2, y, x - 1, y, color);
		line(graphics, x, y - 2, x, y - 1, color);
		line(graphics, x + width, y + height - 1, x + width + 1, y + height - 1, color);
		line(graphics, x + width - 1, y + height, x + width - 1, y + height + 1, color);
	}

	/**
	 * Draws text in lines that fit the width.
	 *
	 * @return the y under the last line
	 */
	public static int wrapped(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int width, int color,
			int maxLines) {
		List<FormattedCharSequence> lines = font.split(text, width);
		for (int i = 0; i < Math.min(lines.size(), maxLines); i++) {
			graphics.text(font, lines.get(i), x, y, color, false);
			y += font.lineHeight + 1;
		}
		return y;
	}

	/**
	 * Returns the text cut to the width, with a dot at the end when it is cut.
	 */
	public static String fit(Font font, String text, int width) {
		if (font.width(text) <= width) {
			return text;
		}
		return font.plainSubstrByWidth(text, width - font.width(".")) + ".";
	}
}
