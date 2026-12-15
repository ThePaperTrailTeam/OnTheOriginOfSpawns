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

	/** The plate frame of the charts and the sketches: 24 x 24, a 9-slice with a border of 4. */
	public static final Identifier PLATE = texture("plate");
	/** The gold frame of a complete species, a 9-slice as the plate. */
	public static final Identifier COMPLETE_FRAME = texture("complete/frame");
	public static final Identifier COMPLETE_SEAL = texture("complete/seal");
	public static final int SEAL_SIZE = 11;
	/** The frame of the portrait of a generation, 20 x 20. The head goes at (2, 2). */
	public static final Identifier PORTRAIT = texture("family_tree/portrait");
	public static final int PORTRAIT_SIZE = 20;
	/** The ink line that joins 2 generations, 3 x 9. It tiles down. */
	public static final Identifier TREE_LINE = texture("family_tree/line");
	/** The red fork after a perk that came from a mutation, 5 x 5. */
	public static final Identifier MUTATION = texture("family_tree/mutation");
	public static final int MUTATION_SIZE = 5;
	public static final int PLATE_SIZE = 24;
	public static final int PLATE_BORDER = 4;
	/** The "v" between the 2 faces of the right page of an arms race: 17 x 9. */
	public static final Identifier VERSUS = texture("arms_race/vs");
	/** The small "v" between the 2 faces of a list line: 7 x 8. */
	public static final Identifier VERSUS_SMALL = texture("arms_race/vs_small");

	/**
	 * Returns the icon of a kind of World history entry, or null for a kind with no icon.
	 */
	public static Identifier eventIcon(String kind) {
		String name = switch (kind) {
			case "extinct" -> "extinction";
			case "back" -> "return";
			case "bottleneck", "founder", "invasion", "drift", "mass_extinction", "radiation" -> kind;
			default -> null;
		};
		return name == null ? null : texture("event/" + name);
	}

	/**
	 * Returns the box of a parasite kind in the list, or the pencil box of an unseen kind.
	 */
	public static Identifier parasiteBox(String kind, boolean seen) {
		return texture("parasite/" + (seen ? kind : "unknown"));
	}

	/**
	 * Returns the sketch of a parasite kind: 48 x 28.
	 */
	public static Identifier parasiteSketch(String kind) {
		return texture("parasite/" + kind + "_sketch");
	}

	/**
	 * Returns each texture of the notebook pages of milestones 7 and 8, for the check that none is missing.
	 */
	public static java.util.List<Identifier> milestone8Textures() {
		java.util.List<Identifier> all = new java.util.ArrayList<>(java.util.List.of(PLATE, VERSUS, VERSUS_SMALL,
				parasiteBox("", false)));
		for (String kind : java.util.List.of("bottleneck", "founder", "invasion", "drift", "mass_extinction", "radiation",
				"extinct", "back")) {
			all.add(eventIcon(kind));
		}
		for (var kind : io.github.stivengjekaj.originofspawns.evolution.Parasites.Kind.values()) {
			all.add(parasiteBox(kind.getSerializedName(), true));
			all.add(parasiteSketch(kind.getSerializedName()));
		}
		return all;
	}

	/**
	 * Draws a whole texture at its size.
	 */
	public static void picture(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int width, int height) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, width, height, width, height, width, height);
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

	/** The texts that {@link #fit} cut since a test last took them. */
	private static final java.util.Set<String> CUTS = new java.util.TreeSet<>();

	/**
	 * Returns the texts that were cut, and forgets them. A test uses it.
	 */
	public static synchronized java.util.Set<String> takeCuts() {
		java.util.Set<String> cuts = new java.util.TreeSet<>(CUTS);
		CUTS.clear();
		return cuts;
	}

	/**
	 * Returns the text cut to the width, with a dot at the end when it is cut.
	 */
	public static String fit(Font font, String text, int width) {
		if (font.width(text) <= width) {
			return text;
		}
		synchronized (BookArt.class) {
			CUTS.add(text);
		}
		return font.plainSubstrByWidth(text, width - font.width(".")) + ".";
	}
}
