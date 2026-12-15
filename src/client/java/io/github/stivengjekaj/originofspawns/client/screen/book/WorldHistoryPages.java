package io.github.stivengjekaj.originofspawns.client.screen.book;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPayload;
import io.github.stivengjekaj.originofspawns.notebook.WorldPages;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * The History tab of the World chapter: the diary of the world, newest first, on the left page, and the selected entry
 * on the right page.
 */
public class WorldHistoryPages {
	/**
	 * The filters of the list.
	 */
	public enum Filter {
		ALL,
		EVENTS,
		SPECIES
	}

	/** The lines of the list on one page. */
	public static final int LINES = 12;
	private static final int LINE_HEIGHT = 10;
	private static final String KEYS = WorldPages.KEYS + "world_history.";

	private static Filter filter = Filter.ALL;
	private static int spread;
	private static int selected;

	private final NotebookScreen screen;

	public WorldHistoryPages(NotebookScreen screen) {
		this.screen = screen;
	}

	/**
	 * Sets the filter and the selected entry. A test uses it.
	 */
	public static void select(Filter next, int entry) {
		filter = next;
		selected = entry;
		spread = entry / LINES;
	}

	/**
	 * Returns the entries that the filter shows, newest first.
	 */
	public List<WorldPages.HistoryEntry> entries() {
		NotebookPayload.Page page = screen.speciesPage();
		Optional<Identifier> species = page == null ? Optional.empty() : Optional.of(page.species());
		List<WorldPages.HistoryEntry> all = screen.world().history();
		return java.util.stream.IntStream.range(0, all.size()).mapToObj(i -> all.get(all.size() - 1 - i))
				.filter(entry -> switch (filter) {
					case ALL -> true;
					case EVENTS -> entry.event();
					case SPECIES -> species.isPresent() && entry.species().equals(species);
				}).toList();
	}

	public void init() {
		int x = screen.leftX();
		int y = screen.leftBodyTop();
		// Each button takes a part of the width by the length of its text, so no text is cut.
		int[] widths = new int[Filter.values().length];
		int total = 0;
		for (Filter one : Filter.values()) {
			widths[one.ordinal()] = screen.font().width(Component.translatable(KEYS + "filter."
					+ one.name().toLowerCase(java.util.Locale.ROOT))) + 8;
			total += widths[one.ordinal()];
		}
		int free = screen.pageWidth() - 2 * (Filter.values().length - 1);
		int left = x;
		for (Filter one : Filter.values()) {
			int width = one.ordinal() == Filter.values().length - 1 ? x + screen.pageWidth() - left
					: widths[one.ordinal()] * free / total;
			int buttonX = left;
			left += width + 2;
			Button button = Button.builder(Component.translatable(KEYS + "filter." + one.name().toLowerCase(java.util.Locale.ROOT)),
					ignored -> {
						filter = one;
						spread = 0;
						selected = 0;
						screen.turnPage();
						screen.rebuild();
					}).bounds(buttonX, y, width, 12).build();
			button.active = one != filter;
			screen.add(button);
		}
		List<WorldPages.HistoryEntry> entries = entries();
		int spreads = Math.max(1, (entries.size() + LINES - 1) / LINES);
		spread = Math.clamp(spread, 0, spreads - 1);
		selected = Math.clamp(selected, 0, Math.max(0, entries.size() - 1));
		int top = y + 16;
		for (int i = spread * LINES; i < Math.min(entries.size(), (spread + 1) * LINES); i++) {
			int index = i;
			screen.hit(x, top + (i - spread * LINES) * LINE_HEIGHT, screen.pageWidth(), LINE_HEIGHT - 1, null, ignored -> {
				if (index != selected) {
					screen.turnPage();
				}
				selected = index;
				screen.rebuild();
			});
		}
		screen.pageArrows(spread, spreads, next -> {
			spread = next;
			selected = next * LINES;
			screen.turnPage();
			screen.rebuild();
		});
		if (!entries.isEmpty()) {
			WorldPages.HistoryEntry entry = entries.get(selected);
			entry.species().ifPresent(species -> {
				int index = screen.speciesIndex(species);
				if (screen.hasSpecies(species)) {
					screen.add(Button.builder(Component.translatable(KEYS + "open_species"), ignored -> {
						entry.category().ifPresent(screen::selectCategoryQuietly);
						screen.showSpecies(index, NotebookScreen.SpeciesTab.GENES);
					}).bounds(screen.rightX(), screen.contentBottom() - 40, screen.pageWidth(), 12).build());
				}
			});
		}
	}

	public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Font font = screen.font();
		screen.title(graphics, Component.translatable(KEYS + "title"));
		List<WorldPages.HistoryEntry> entries = entries();
		int x = screen.leftX();
		int top = screen.leftBodyTop() + 16;
		if (entries.isEmpty()) {
			BookArt.wrapped(graphics, font, Component.translatable(KEYS + (screen.world().history().isEmpty() ? "empty"
					: "empty_filter")), x, top, screen.pageWidth(), BookArt.PENCIL, 6);
		}
		for (int i = spread * LINES; i < Math.min(entries.size(), (spread + 1) * LINES); i++) {
			WorldPages.HistoryEntry entry = entries.get(i);
			int y = top + (i - spread * LINES) * LINE_HEIGHT;
			int color = i == selected ? BookArt.INK : BookArt.FADED_INK;
			Identifier icon = BookArt.eventIcon(entry.kind());
			if (icon != null) {
				BookArt.icon(graphics, icon, x, y, 8);
			}
			graphics.text(font, Component.translatable(KEYS + "day", entry.day()), x + 10, y, color, false);
			graphics.text(font, BookArt.fit(font, Component.translatable(KEYS + "kind." + entry.kind()).getString(),
					screen.pageWidth() - 68), x + 58, y, color, false);
			if (i == selected) {
				graphics.text(font, ">", x + screen.pageWidth() - 6, y, BookArt.INK, false);
			}
		}
		graphics.text(font, Component.translatable(KEYS + "today", screen.today()), x, screen.contentBottom() - 22,
				BookArt.PENCIL, false);
		if (entries.isEmpty()) {
			return;
		}
		WorldPages.HistoryEntry entry = entries.get(selected);
		int rx = screen.rightX();
		int y = screen.contentTop();
		Identifier icon = BookArt.eventIcon(entry.kind());
		if (icon != null) {
			BookArt.icon(graphics, icon, rx + screen.pageWidth() - 16, y - 2, 16);
		}
		graphics.text(font, Component.translatable(KEYS + "day", entry.day()), rx, y, BookArt.INK, false);
		y += 14;
		y = BookArt.wrapped(graphics, font, entry.text(), rx, y, screen.pageWidth(), BookArt.INK, 6) + 6;
		Optional<Component> place = entry.category().map(Extinction::biomes);
		if (place.isPresent()) {
			graphics.text(font, Component.translatable(KEYS + "place", place.get()), rx, y, BookArt.FADED_INK, false);
			y += 12;
		}
		BookArt.wrapped(graphics, font, Component.translatable(KEYS + "note." + noteKey(entry.kind())), rx, y + 4,
				screen.pageWidth(), BookArt.PENCIL, 4);
	}

	/**
	 * Returns the key of the pencil note of a kind of entry.
	 */
	static String noteKey(String kind) {
		return switch (kind) {
			case "arms_race_start", "arms_race_end" -> "arms_race";
			default -> kind;
		};
	}
}
