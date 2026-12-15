package io.github.stivengjekaj.originofspawns.client.screen.book;

import java.util.List;
import java.util.Locale;

import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.evolution.RedQueen;
import io.github.stivengjekaj.originofspawns.notebook.RedQueenPage;
import io.github.stivengjekaj.originofspawns.notebook.WorldPages;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * The Red Queen tab of the World chapter: the balance scale of the meter, its value and state on the left page, and
 * the chart of the last 30 days with the inputs on the right page.
 */
public class RedQueenPages {
	private static final String KEYS = WorldPages.KEYS + "red_queen.";
	private static final Identifier POST = BookArt.texture("red_queen/post");
	private static final Identifier BEAM = BookArt.texture("red_queen/beam");
	private static final Identifier PAN = BookArt.texture("red_queen/pan");
	private static final Identifier SMALL_POST = BookArt.texture("red_queen/small_post");
	private static final Identifier SMALL_BEAM = BookArt.texture("red_queen/small_beam");
	private static final Identifier SMALL_PAN = BookArt.texture("red_queen/small_pan");
	private static final Identifier ZOMBIE = BookArt.texture("face/zombie");
	/** The beam tilts 30 degrees at most, at a meter of 100. */
	private static final float MAX_TILT = 30.0F;
	private static final int CHART_HEIGHT = 56;
	private static final int SCALE_HEIGHT = 60;
	private static final int QUOTE_LINES = 3;
	public static final int SMALL_WIDTH = 32;
	public static final int SMALL_HEIGHT = 16;

	private final NotebookScreen screen;

	public RedQueenPages(NotebookScreen screen) {
		this.screen = screen;
	}

	private RedQueenPage page() {
		return screen.redQueen();
	}

	public void init() {
		// The source of the quote shows when the mouse is on the quote.
		screen.hit(screen.leftX(), screen.leftBodyTop(), screen.pageWidth(), QUOTE_LINES * 10, Component.translatable(
				KEYS + "quote_source"), ignored -> { });
		if (activeRaces() > 0 || !screen.world().races().isEmpty()) {
			screen.hit(screen.rightX(), linkY(), screen.font().width(Component.translatable(KEYS + "open_arms_races")),
					10, null, ignored -> screen.showWorld(NotebookScreen.WorldTab.ARMS_RACES));
		}
	}

	private long activeRaces() {
		return screen.world().races().stream().filter(WorldPages.Race::active).count();
	}

	private int chartTop() {
		return screen.contentTop() + 14;
	}

	private int linkY() {
		return chartTop() + CHART_HEIGHT + 8 + 4 * 11 + 6 + 12 + 6 + 11;
	}

	public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Font font = screen.font();
		RedQueenPage page = page();
		screen.title(graphics, Component.translatable(KEYS + "title"));
		int x = screen.leftX();
		int width = screen.pageWidth();
		int y = BookArt.wrapped(graphics, font, Component.translatable(KEYS + "quote"), x, screen.leftBodyTop(), width,
				BookArt.FADED_INK, QUOTE_LINES) + 2;
		if (page.history().isEmpty()) {
			BookArt.wrapped(graphics, font, Component.translatable(KEYS + "waiting"), x, y, width, BookArt.PENCIL, 4);
		} else {
			drawScale(graphics, x + width / 2, y + 25, page.meter());
			y += SCALE_HEIGHT;
			y = BookArt.wrapped(graphics, font, Component.translatable(KEYS + "value." + RedQueenPage.band(page.meter()),
					RedQueenPage.signed(page.meter())), x, y, width, BookArt.INK, 2) + 1;
			BookArt.line(graphics, x, y, x + width - 1, y, BookArt.PENCIL);
			y += 3;
			y = BookArt.wrapped(graphics, font, Component.translatable(KEYS + "state." + state(page.state())), x, y, width,
					BookArt.INK, 2) + 3;
			// The note takes the lines that are left, 3 at most.
			int lines = Math.clamp((screen.contentBottom() - y + 1) / (font.lineHeight + 1), 0, 3);
			BookArt.wrapped(graphics, font, Component.translatable(KEYS + "note." + state(page.state())), x, y, width,
					BookArt.PENCIL, lines);
		}
		drawRight(graphics, font, page, mouseX, mouseY);
	}

	private static String state(RedQueen.State state) {
		return switch (state) {
			case EVEN -> "even";
			case PLAYERS_LEAD -> "players";
			case MOBS_LEAD -> "mobs";
		};
	}

	private void drawRight(GuiGraphicsExtractor graphics, Font font, RedQueenPage page, int mouseX, int mouseY) {
		int x = screen.rightX();
		int width = screen.pageWidth();
		graphics.text(font, Component.translatable(KEYS + "chart"), x, screen.contentTop() + 2, BookArt.INK, false);
		drawChart(graphics, font, page, x, chartTop(), width);
		int y = chartTop() + CHART_HEIGHT + 8;
		graphics.text(font, Component.translatable(KEYS + "input.kills", Math.round(page.kills() * 100.0F)), x, y,
				BookArt.INK, false);
		y += 11;
		graphics.text(font, Component.translatable(KEYS + "input.perks", decimal(page.perks())), x, y, BookArt.INK, false);
		y += 11;
		graphics.text(font, Component.translatable(KEYS + "input.genes", Math.round(page.genes() * 100.0F)), x, y,
				BookArt.INK, false);
		y += 11;
		graphics.text(font, Component.translatable(KEYS + "input.deaths", decimal(page.deaths())), x, y, BookArt.INK,
				false);
		y += 11 + 6;
		Component damage = page.mainDamage().isEmpty() ? Component.translatable(KEYS + "main_damage.none")
				: Component.translatable(KEYS + "main_damage", damageName(page.mainDamage()));
		graphics.text(font, BookArt.fit(font, damage.getString(), width), x, y, BookArt.INK, false);
		y += 12 + 6;
		graphics.text(font, Component.translatable(KEYS + "arms_races", activeRaces()), x, y, BookArt.INK, false);
		Component day = Component.translatable(KEYS + "day", page.today());
		graphics.text(font, day, x + width - font.width(day), screen.contentBottom() - 9, BookArt.FADED_INK, false);
		if (activeRaces() > 0 || !screen.world().races().isEmpty()) {
			Component link = Component.translatable(KEYS + "open_arms_races");
			int linkWidth = font.width(link);
			boolean hover = mouseX >= x && mouseX < x + linkWidth && mouseY >= linkY() && mouseY < linkY() + 10;
			graphics.text(font, link, x, linkY(), hover ? BookArt.RED_INK : BookArt.FADED_INK, false);
			BookArt.line(graphics, x, linkY() + 9, x + linkWidth - 1, linkY() + 9, hover ? BookArt.RED_INK : BookArt.PENCIL);
		}
	}

	/**
	 * Returns the short name of a pressure for the main damage: "arrows", "blades". A pressure with no short name uses
	 * its cause text with no "from".
	 */
	private static String damageName(String pressure) {
		Identifier id = Identifier.tryParse(pressure);
		String path = id == null ? pressure : id.getPath();
		String key = KEYS + "damage." + path;
		if (Language.getInstance().has(key)) {
			return I18n.get(key);
		}
		String cause = "pressure." + (id == null ? "originofspawns" : id.getNamespace()) + "." + path + ".cause";
		return Language.getInstance().has(cause) ? I18n.get(cause).replaceFirst("^from ", "") : path.replace('_', ' ');
	}

	/**
	 * Returns a number with at most one decimal: "5", "0.4".
	 */
	private static String decimal(float value) {
		float round = Math.round(value * 10.0F) / 10.0F;
		return round == Math.floor(round) ? String.valueOf((int) round) : String.format(Locale.ROOT, "%.1f", round);
	}

	/**
	 * Draws the meter of the last 30 days from -100 at the bottom to +100 at the top, with dashed lines at +60 and
	 * -60, dotted lines at +40 and -40, and a band of gold ink under the days of a state.
	 */
	private static void drawChart(GuiGraphicsExtractor graphics, Font font, RedQueenPage page, int x, int y, int width) {
		BookArt.nineSlice(graphics, BookArt.PLATE, BookArt.PLATE_SIZE, BookArt.PLATE_SIZE, BookArt.PLATE_BORDER, x, y, width,
				CHART_HEIGHT);
		int left = x + 2;
		int right = x + width - 3;
		List<Float> history = page.history();
		int days = history.size();
		List<RedQueen.State> states = page.states();
		for (int i = 0; i < states.size() && i < days; i++) {
			int day = days - states.size() + i;
			if (day < 0 || states.get(i) == RedQueen.State.EVEN) {
				continue;
			}
			int from = dayX(day, days, left, right);
			int to = days == 1 ? right : dayX(day, days, left, right) + Math.max(1, (right - left) / (days - 1));
			graphics.fill(from, y + 2, Math.min(to, right + 1), y + CHART_HEIGHT - 2, 0x409A7418);
			graphics.fill(from, y + CHART_HEIGHT - 4, Math.min(to, right + 1), y + CHART_HEIGHT - 2, BookArt.GOLD_INK);
		}
		for (int level : new int[] {60, -60}) {
			int ly = valueY(level, y);
			for (int lx = left; lx <= right; lx += 4) {
				graphics.fill(lx, ly, Math.min(lx + 2, right + 1), ly + 1, BookArt.PENCIL);
			}
		}
		for (int level : new int[] {40, -40}) {
			int ly = valueY(level, y);
			for (int lx = left; lx <= right; lx += 3) {
				graphics.fill(lx, ly, lx + 1, ly + 1, BookArt.PENCIL);
			}
		}
		small(graphics, font, "+60", right - 10, valueY(60, y) - 4);
		small(graphics, font, "-60", right - 10, valueY(-60, y) + 2);
		int lastX = -1;
		int lastY = 0;
		for (int i = 0; i < days; i++) {
			int px = dayX(i, days, left, right);
			int py = valueY(history.get(i), y);
			if (lastX >= 0) {
				BookArt.line(graphics, lastX, lastY, px, py, BookArt.INK);
			} else if (days == 1) {
				graphics.fill(px, py - 1, px + 2, py + 1, BookArt.INK);
			}
			lastX = px;
			lastY = py;
		}
	}

	private static int dayX(int day, int days, int left, int right) {
		return days <= 1 ? left : left + day * (right - left) / (days - 1);
	}

	private static int valueY(float value, int y) {
		float clamped = Math.clamp(value, -100.0F, 100.0F);
		return y + CHART_HEIGHT / 2 - Math.round(clamped * (CHART_HEIGHT / 2 - 3) / 100.0F);
	}

	private static void small(GuiGraphicsExtractor graphics, Font font, String text, int x, int y) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(0.5F, 0.5F);
		graphics.text(font, text, 0, 0, BookArt.FADED_INK, false);
		graphics.pose().popMatrix();
	}

	/**
	 * Returns the tilt of the beam in radians. The side that leads goes down: the players on the left, the mobs on the
	 * right.
	 */
	private static float tilt(float meter) {
		return (float) Math.toRadians(-Math.clamp(meter, -100.0F, 100.0F) / 100.0F * MAX_TILT);
	}

	/**
	 * Draws the balance scale with the middle of its beam at the point: the post, the beam, the player face on the left
	 * pan, and the zombie face on the right pan.
	 */
	private static void drawScale(GuiGraphicsExtractor graphics, int pivotX, int pivotY, float meter) {
		BookArt.picture(graphics, POST, pivotX - 7, pivotY - 1, 15, 33);
		float angle = tilt(meter);
		graphics.pose().pushMatrix();
		graphics.pose().translate(pivotX + 0.5F, pivotY + 0.5F);
		graphics.pose().rotate(angle);
		graphics.pose().translate(-48.5F, -2.5F);
		BookArt.picture(graphics, BEAM, 0, 0, 97, 5);
		graphics.pose().popMatrix();
		for (int side = -1; side <= 1; side += 2) {
			// The end of the beam is 48 pixels from the middle, and 2 pixels over it.
			float endX = side * 48.0F * (float) Math.cos(angle) + 2.0F * (float) Math.sin(angle);
			float endY = side * 48.0F * (float) Math.sin(angle) - 2.0F * (float) Math.cos(angle);
			int panX = pivotX + Math.round(endX) - 11;
			int panY = pivotY + Math.round(endY);
			BookArt.picture(graphics, PAN, panX, panY, 23, 13);
			if (side < 0) {
				var player = Minecraft.getInstance().player;
				if (player != null) {
					PlayerFaceExtractor.extractRenderState(graphics, player.getSkin(), panX + 7, panY + 1, 8);
				}
			} else {
				BookArt.icon(graphics, ZOMBIE, panX + 7, panY + 1, 8);
			}
		}
	}

	/**
	 * Draws the small scale of the Contents chapter, 32 x 16 pixels, at its top left corner.
	 */
	public static void drawSmall(GuiGraphicsExtractor graphics, int x, int y, float meter) {
		int pivotX = x + 16;
		int pivotY = y + 5;
		BookArt.picture(graphics, SMALL_POST, pivotX - 2, pivotY + 1, 5, 10);
		float angle = tilt(meter);
		graphics.pose().pushMatrix();
		graphics.pose().translate(pivotX + 0.5F, pivotY + 0.5F);
		graphics.pose().rotate(angle);
		graphics.pose().translate(-15.5F, -2.5F);
		BookArt.picture(graphics, SMALL_BEAM, 0, 0, 31, 3);
		graphics.pose().popMatrix();
		for (int side = -1; side <= 1; side += 2) {
			float endX = side * 15.0F * (float) Math.cos(angle) + 2.0F * (float) Math.sin(angle);
			float endY = side * 15.0F * (float) Math.sin(angle) - 2.0F * (float) Math.cos(angle);
			BookArt.picture(graphics, SMALL_PAN, pivotX + Math.round(endX) - 4, pivotY + Math.round(endY) + 1, 9, 5);
		}
	}
}
