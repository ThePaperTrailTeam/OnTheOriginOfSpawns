package io.github.stivengjekaj.originofspawns.export;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Random;

import javax.imageio.ImageIO;

/**
 * The poster of the export: 1920 x 1080 pixels in the style of a plate of a natural history book, with the 10 species
 * that changed the most. It uses only code and the face icons, so a server with no screen can make it.
 */
public final class Poster {
	public static final int WIDTH = 1920;
	public static final int HEIGHT = 1080;
	public static final int PLATE_WIDTH = 320;
	public static final int PLATE_HEIGHT = 410;
	public static final int GAP = 40;
	public static final int PER_ROW = 5;
	public static final int MAX_SPECIES = 10;
	public static final int FACE = 192;
	static final Color PAPER = new Color(0xF4EEDC);
	static final Color INK = new Color(0x3B2A1A);
	static final Color FRAME = new Color(0x6F4D1B);
	static final Color PLATE_FRAME = new Color(0x9C795A);
	private static final int[] ROW_TOPS = {180, 610};
	/** The width of the text on a plate. */
	static final int PLATE_TEXT = PLATE_WIDTH - 24;
	/** The scales of the name, the main gene, and the main family at most. */
	private static final int[] LINE_SCALES = {4, 3, 3};
	/**
	 * The top of the caption: in the middle of the space between the plates of the second row (they end at y 1020)
	 * and the inner frame line (it starts at y 1054).
	 */
	public static final int CAPTION_Y = 1027;
	/** The top of the inner frame line at the bottom. */
	public static final int INNER_FRAME_BOTTOM = HEIGHT - 24 - 2;
	private static final String OTHER_FACE = "/assets/originofspawns/textures/gui/notebook/face/other_mod.png";

	private Poster() {
	}

	/**
	 * Draws the poster of the species, the highest change score first.
	 */
	public static BufferedImage draw(String world, long firstDay, long today, List<ExportData.SpeciesEntry> species) {
		BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
		Graphics2D graphics = image.createGraphics();
		graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		paper(graphics, world.hashCode());
		// The outer frame: a double line in a band of 24 pixels.
		frame(graphics, 12, 12, WIDTH - 24, HEIGHT - 24, 4, FRAME);
		frame(graphics, 24, 24, WIDTH - 48, HEIGHT - 48, 2, FRAME);
		PixelFont.drawCentered(graphics, "On the Origin of Spawns", WIDTH / 2, 60, 8, INK);
		String subtitle = world + ", day " + Math.max(0L, firstDay) + " to day " + today;
		PixelFont.drawFitted(graphics, subtitle, WIDTH / 2, 130, 4, WIDTH - 200, INK);
		List<ExportData.SpeciesEntry> shown = species.subList(0, Math.min(MAX_SPECIES, species.size()));
		int rows = (shown.size() + PER_ROW - 1) / PER_ROW;
		// Each kind of line has one scale on all plates: the largest scale at which the line of each plate fits.
		int[] scales = lineScales(shown);
		for (int i = 0; i < shown.size(); i++) {
			int row = i / PER_ROW;
			int inRow = Math.min(PER_ROW, shown.size() - row * PER_ROW);
			int rowWidth = inRow * PLATE_WIDTH + (inRow - 1) * GAP;
			int x = (WIDTH - rowWidth) / 2 + (i % PER_ROW) * (PLATE_WIDTH + GAP);
			// One row of plates goes to the middle of the space of the two rows.
			int y = rows == 1 ? (ROW_TOPS[0] + ROW_TOPS[1] + PLATE_HEIGHT) / 2 - PLATE_HEIGHT / 2 : ROW_TOPS[row];
			plate(graphics, shown.get(i), i + 1, x, y, scales);
		}
		String caption = shown.size() == 1 ? "Plate I. The species that changed the most."
				: "Plate I. The " + words(shown.size()) + " species that changed the most.";
		PixelFont.drawCentered(graphics, caption, WIDTH / 2, CAPTION_Y, 3, INK);
		graphics.dispose();
		return image;
	}

	private static String words(int count) {
		String[] names = {"zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten"};
		return count < names.length ? names[count] : String.valueOf(count);
	}

	/**
	 * Fills the paper with a light noise of 3 values, in cells of 4 pixels.
	 */
	private static void paper(Graphics2D graphics, long seed) {
		Color[] tones = {PAPER, new Color(0xEFE8D3), new Color(0xF7F2E3)};
		Random random = new Random(seed);
		for (int y = 0; y < HEIGHT; y += 4) {
			for (int x = 0; x < WIDTH; x += 4) {
				int pick = random.nextInt(10);
				graphics.setColor(pick < 7 ? tones[0] : pick < 9 ? tones[1] : tones[2]);
				graphics.fillRect(x, y, 4, 4);
			}
		}
	}

	private static void frame(Graphics2D graphics, int x, int y, int width, int height, int line, Color color) {
		graphics.setColor(color);
		graphics.fillRect(x, y, width, line);
		graphics.fillRect(x, y + height - line, width, line);
		graphics.fillRect(x, y, line, height);
		graphics.fillRect(x + width - line, y, line, height);
	}

	/**
	 * Returns the scales of the name, the main gene, and the main family: for each, the largest scale at which the line
	 * of each plate fits. A line that does not fit at scale 2 is cut.
	 */
	public static int[] lineScales(List<ExportData.SpeciesEntry> shown) {
		int[] scales = LINE_SCALES.clone();
		for (ExportData.SpeciesEntry species : shown) {
			scales[0] = Math.min(scales[0], PixelFont.fit(species.name(), LINE_SCALES[0], PLATE_TEXT));
			scales[1] = Math.min(scales[1], PixelFont.fit(species.mainGene(), LINE_SCALES[1], PLATE_TEXT));
			scales[2] = Math.min(scales[2], PixelFont.fit(species.mainFamily(), LINE_SCALES[2], PLATE_TEXT));
		}
		return scales;
	}

	private static void plate(Graphics2D graphics, ExportData.SpeciesEntry species, int number, int x, int y,
			int[] scales) {
		frame(graphics, x, y, PLATE_WIDTH, PLATE_HEIGHT, 3, PLATE_FRAME);
		int center = x + PLATE_WIDTH / 2;
		PixelFont.drawCentered(graphics, roman(number), center, y + 16, 3, INK);
		BufferedImage face = face(species);
		if (face != null) {
			graphics.drawImage(face, center - FACE / 2, y + 48, FACE, FACE, null);
		}
		PixelFont.drawFitted(graphics, species.name(), center, y + 258, scales[0], PLATE_TEXT, INK);
		PixelFont.drawFitted(graphics, species.mainGene(), center, y + 306, scales[1], PLATE_TEXT, INK);
		PixelFont.drawFitted(graphics, species.mainFamily(), center, y + 346, scales[2], PLATE_TEXT, FRAME);
	}

	/**
	 * Returns the face icon of the species, or the gray face of a mob of another mod.
	 */
	public static BufferedImage face(ExportData.SpeciesEntry species) {
		BufferedImage face = species.face().map(Poster::read).orElse(null);
		return face != null ? face : read(OTHER_FACE);
	}

	static BufferedImage read(String path) {
		try (InputStream stream = Poster.class.getResourceAsStream(path)) {
			return stream == null ? null : ImageIO.read(stream);
		} catch (IOException exception) {
			return null;
		}
	}

	/**
	 * Returns the roman number: I, II, III, and on.
	 */
	public static String roman(int number) {
		return io.github.stivengjekaj.originofspawns.player.Offspring.roman(number);
	}
}
