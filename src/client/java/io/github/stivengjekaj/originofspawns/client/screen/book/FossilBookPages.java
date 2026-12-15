package io.github.stivengjekaj.originofspawns.client.screen.book;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.evolution.MobInfo;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilKind;
import io.github.stivengjekaj.originofspawns.notebook.FossilPages;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * The Fossils chapter: the species with fossils on the left page, and the time line and the fossils of one species on
 * the right page.
 */
public class FossilBookPages {
	public static final String KEYS = "screen.originofspawns.notebook.fossils.";
	private static final int LINE_HEIGHT = 10;
	private static final int ROW_HEIGHT = 5;
	private static final int TRACK = 0xFFE4D8BC;
	private static final int BONE = 0xFF6B5B45;
	private static final int BLACK = 0xFF1E1A16;
	private static final BiomeCategory[] ROWS = {BiomeCategory.HOT, BiomeCategory.COLD, BiomeCategory.WET,
			BiomeCategory.TEMPERATE, BiomeCategory.NETHER, BiomeCategory.END};

	private static Identifier selected;
	private final NotebookScreen screen;

	/**
	 * Selects the species to show, for a click on a fossil point of the species chart.
	 */
	public static void select(Identifier species) {
		selected = species;
	}

	public FossilBookPages(NotebookScreen screen) {
		this.screen = screen;
	}

	private FossilPages pages() {
		FossilPages pages = screen.fossils();
		return pages == null ? FossilPages.EMPTY : pages;
	}

	/**
	 * Returns the fossils by species, in the order of their first find.
	 */
	private Map<Identifier, List<FossilData>> bySpecies() {
		Map<Identifier, List<FossilData>> species = new LinkedHashMap<>();
		for (FossilData fossil : pages().fossils()) {
			species.computeIfAbsent(fossil.species(), key -> new ArrayList<>()).add(fossil);
		}
		return species;
	}

	private Identifier shown() {
		Map<Identifier, List<FossilData>> species = bySpecies();
		if (selected == null || !species.containsKey(selected)) {
			selected = species.isEmpty() ? null : species.keySet().iterator().next();
		}
		return selected;
	}

	public void init() {
		int y = screen.leftBodyTop() + 12;
		for (Identifier species : bySpecies().keySet()) {
			screen.hit(screen.leftX(), y, screen.pageWidth(), LINE_HEIGHT - 1, null, button -> {
				if (!species.equals(selected)) {
					screen.turnPage();
				}
				selected = species;
				screen.rebuild();
			});
			y += LINE_HEIGHT;
		}
	}

	public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Font font = screen.font();
		screen.title(graphics, Component.translatable(KEYS + "title"));
		int x = screen.leftX();
		int width = screen.pageWidth();
		int y = screen.leftBodyTop();
		BookArt.line(graphics, x, y + 4, x + width, y + 4, BookArt.FADED_INK);
		y += 12;
		Map<Identifier, List<FossilData>> species = bySpecies();
		if (species.isEmpty()) {
			BookArt.wrapped(graphics, font, Component.translatable(KEYS + "empty"), x, y, width, BookArt.PENCIL, 4);
			return;
		}
		Identifier shown = shown();
		for (Map.Entry<Identifier, List<FossilData>> entry : species.entrySet()) {
			boolean open = entry.getKey().equals(shown);
			BookArt.icon(graphics, ContentsPages.face(entry.getKey(), true), x, y, 8);
			graphics.text(font, capital(Extinction.plural(entry.getKey()).getString()), x + 11, y,
					open ? BookArt.INK : BookArt.FADED_INK, false);
			String count = Component.translatable(KEYS + "entry_count", entry.getValue().size()).getString();
			int countX = x + width - 14 - font.width(count);
			graphics.text(font, count, countX, y, BookArt.FADED_INK, false);
			if (entry.getValue().stream().anyMatch(FossilData::lost)) {
				graphics.fill(countX + font.width(count) + 2, y + 3, countX + font.width(count) + 4, y + 5, BookArt.GOLD_INK);
			}
			if (open) {
				graphics.text(font, ">", x + width - 6, y, BookArt.INK, false);
			}
			y += LINE_HEIGHT;
		}
		int bottom = screen.contentBottom();
		BookArt.line(graphics, x, bottom - 26, x + width, bottom - 26, BookArt.FADED_INK);
		graphics.text(font, Component.translatable(KEYS + "total", pages().fossils().size(), species.size()), x, bottom - 22,
				BookArt.FADED_INK, false);
		long lost = lostFamilies(pages().fossils()).size();
		graphics.text(font, lost == 1 ? Component.translatable(KEYS + "lost_total.one")
				: Component.translatable(KEYS + "lost_total", lost), x, bottom - 12, BookArt.FADED_INK, false);
		drawSpecies(graphics, font, shown, species.get(shown));
	}

	/**
	 * Returns the newest lost fossil of each lost family and place.
	 */
	private static Map<String, FossilData> lostFamilies(List<FossilData> fossils) {
		Map<String, FossilData> lost = new LinkedHashMap<>();
		for (FossilData fossil : fossils) {
			if (fossil.lost()) {
				lost.merge(fossil.species() + "|" + fossil.family().translationKey() + "|" + fossil.place(), fossil,
						(old, now) -> now.day() >= old.day() ? now : old);
			}
		}
		return lost;
	}

	private static Component place(FossilData fossil) {
		return fossil.category().<Component>map(category -> Component.translatable(KEYS + "category."
				+ category.getSerializedName())).orElse(Component.translatable("item.originofspawns.fossil.isle"));
	}

	private static Component family(FossilData fossil) {
		if (fossil.beak().isPresent()) {
			return Component.translatable("finch.originofspawns." + fossil.beak().get().getSerializedName());
		}
		return Component.translatable(fossil.family().translationKey());
	}

	private void drawSpecies(GuiGraphicsExtractor graphics, Font font, Identifier species, List<FossilData> fossils) {
		int x = screen.rightX();
		int width = screen.pageWidth();
		int y = screen.contentTop();
		graphics.text(font, Component.translatable(KEYS + "species_title", ContentsPages.name(species)), x, y, BookArt.INK, false);
		y += 12;
		y = drawTimeLine(graphics, fossils, x, y, width) + 4;
		// The note takes the last 3 lines. The fossils and the lost families share the space above it, and each text
		// that does not fit gives a line "and N more", so no text runs into the note.
		int noteTop = screen.contentBottom() - 30;
		List<FossilData> lost = new ArrayList<>(lostFamilies(fossils).values());
		int lostReserve = lost.isEmpty() ? 0 : height(font, lostLine(lost.getFirst()), width, 3) + 2
				+ (lost.size() > 1 ? LINE_HEIGHT : 0);
		int shown = 0;
		for (FossilData fossil : fossils) {
			Component detail = detail(fossil);
			int needed = LINE_HEIGHT + height(font, detail, width - 4, 2);
			// A fossil that is not the last one keeps a line free for "and N more".
			int more = shown < fossils.size() - 1 ? LINE_HEIGHT : 0;
			if (y + needed + more > noteTop - lostReserve) {
				break;
			}
			Component kind = fossil.kind() == FossilKind.BOUNDARY ? Component.translatable(KEYS + "entry.boundary") : family(fossil);
			graphics.text(font, BookArt.fit(font, Component.translatable(KEYS + "entry", fossil.day(), place(fossil), kind)
					.getString(), width), x, y, fossil.lost() ? BookArt.GOLD_INK : BookArt.INK, false);
			y += LINE_HEIGHT;
			y = BookArt.wrapped(graphics, font, detail, x + 4, y, width - 4, BookArt.FADED_INK, 2);
			shown++;
		}
		if (shown < fossils.size()) {
			graphics.text(font, Component.translatable(KEYS + "more", fossils.size() - shown), x + 4, y, BookArt.PENCIL, false);
			y += LINE_HEIGHT;
		}
		y += 4;
		for (int i = 0; i < lost.size(); i++) {
			Component line = lostLine(lost.get(i));
			int needed = height(font, line, width, 3) + 2;
			int rest = lost.size() - i - 1;
			if (y + needed + (rest > 0 ? LINE_HEIGHT : 0) > noteTop) {
				if (y + LINE_HEIGHT <= noteTop) {
					graphics.text(font, Component.translatable(KEYS + "lost_more", lost.size() - i), x, y, BookArt.INK, false);
					y += LINE_HEIGHT;
				}
				break;
			}
			y = BookArt.wrapped(graphics, font, line, x, y, width, BookArt.INK, 3) + 2;
		}
		lastTextBottom = y;
		lastNoteTop = noteTop;
		String note = fossils.stream().anyMatch(fossil -> fossil.kind() == FossilKind.BOUNDARY) ? "boundary"
				: fossils.stream().anyMatch(FossilData::lost) ? "lost" : fossils.size() >= 3 ? "many" : "one";
		BookArt.wrapped(graphics, font, Component.translatable(KEYS + "note." + note), x, noteTop, width, BookArt.PENCIL, 3);
	}

	/** The bottom of the last text over the note, and the top of the note, of the last page that this screen drew. */
	public static int lastTextBottom;
	public static int lastNoteTop;

	private static Component lostLine(FossilData lost) {
		return Component.translatable(KEYS + "lost_line", family(lost), place(lost), lost.day());
	}

	private static Component detail(FossilData fossil) {
		Component detail = fossil.sequenced() ? genes(fossil) : Component.translatable(KEYS + "entry.unread");
		if (fossil.lost()) {
			return Component.translatable(KEYS + "entry.lost", detail);
		}
		return fossil.kind() == FossilKind.LAST ? Component.translatable(KEYS + "entry.last") : detail;
	}

	/**
	 * Returns the height of a wrapped text, with at most the given count of lines.
	 */
	private static int height(Font font, Component text, int width, int maxLines) {
		return Math.min(maxLines, Math.max(1, font.split(text, width).size())) * LINE_HEIGHT;
	}

	private static String capital(String text) {
		return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
	}

	private static Component genes(FossilData fossil) {
		List<Identifier> genes = fossil.genes();
		if (genes.isEmpty()) {
			return Component.translatable("mob_info.originofspawns.no_genes");
		}
		if (genes.size() <= 2) {
			return Component.literal(String.join(", ", genes.stream().map(gene -> MobInfo.geneName(gene).getString()).toList()));
		}
		return Component.translatable("item.originofspawns.fossil.genes_more", MobInfo.geneName(genes.get(0)),
				MobInfo.geneName(genes.get(1)), genes.size() - 2);
	}

	/**
	 * Draws the time line: one row for each category from day 0 to today, with a mark for each fossil.
	 *
	 * @return the y under the time line
	 */
	private int drawTimeLine(GuiGraphicsExtractor graphics, List<FossilData> fossils, int x, int y, int width) {
		int height = ROWS.length * ROW_HEIGHT;
		graphics.fill(x, y, x + width, y + height, TRACK);
		BookArt.line(graphics, x, y + height, x + width, y + height, BookArt.FADED_INK);
		long today = Math.max(1L, pages().today());
		for (FossilData fossil : fossils) {
			int mx = x + (int) Math.min(width - 2, fossil.day() * (width - 2) / today);
			if (fossil.kind() == FossilKind.BOUNDARY) {
				graphics.fill(mx, y, mx + 1, y + height, BLACK);
				continue;
			}
			Optional<BiomeCategory> category = fossil.category();
			int row = category.map(one -> java.util.Arrays.asList(ROWS).indexOf(one)).orElse(ROWS.length - 1);
			int my = y + row * ROW_HEIGHT + 1;
			graphics.fill(mx, my, mx + 2, my + ROW_HEIGHT - 2, fossil.lost() ? BookArt.GOLD_INK : BONE);
			if (fossil.kind() == FossilKind.LAST) {
				// The crack of a Last fossil.
				graphics.fill(mx, my + 1, mx + 2, my + 2, TRACK);
			}
		}
		return y + height + 2;
	}
}
