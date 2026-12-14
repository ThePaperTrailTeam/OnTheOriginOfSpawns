package io.github.stivengjekaj.originofspawns.client.screen;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Convergence;
import io.github.stivengjekaj.originofspawns.evolution.Convergences;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.evolution.MobInfo;
import io.github.stivengjekaj.originofspawns.notebook.Knowledge;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPayload;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * The Beagle Notebook. It has a tab for each species, and a tab for convergent evolution in the head of the page. Each species has a page
 * of genes and a page of families. The tab of a species that is extinct in a biome category has a mark.
 */
public class NotebookScreen extends Screen {
	private static final int PAPER = 0xFFE9DFC4;
	private static final int INK = 0xFF3B2F22;
	private static final int RED_INK = 0xFF8C2A1E;
	private static final int FADED_INK = 0xFF8A7A62;
	private static final int ROW_HEIGHT = 11;
	private static final int PADDING = 8;
	private static final int COLUMN_GAP = 6;
	private static final int TAB_HEIGHT = 16;
	private static final int MAX_PAGE_WIDTH = 360;
	private static final int MAX_PAGE_HEIGHT = 210;
	private static final int ARROW_WIDTH = 14;
	private static final int TAB_GAP = 2;
	private static final int FAMILY_COLUMNS = 4;
	private static final Component UNKNOWN = Component.literal("???");

	/**
	 * The open tabs. The notebook opens on the same tabs the next time.
	 */
	private static int lastSpecies;
	/**
	 * The first species tab in view. The arrows and the mouse wheel move the tab row.
	 */
	private static int tabStart;
	private static Section lastSection = Section.GENES;

	/**
	 * The two pages of a species.
	 */
	public enum Section {
		GENES,
		FAMILIES
	}

	private final List<NotebookPayload.Page> pages;
	private final List<Convergences.Match> convergences;
	private int left;
	private int top;
	private int pageWidth = MAX_PAGE_WIDTH;
	private int pageHeight = MAX_PAGE_HEIGHT;
	/**
	 * The first species tab after the tabs in view.
	 */
	private int tabEnd;
	/**
	 * True when the open species tab must come into view at the next layout.
	 */
	private boolean revealOpenTab = true;
	private int scroll;
	private int maxScroll;

	private final PlayerPage playerPage;

	public NotebookScreen(NotebookPayload payload) {
		this(payload, false);
	}

	/**
	 * @param openPlayer true to open the Player tab, for example after the first start
	 */
	public NotebookScreen(NotebookPayload payload, boolean openPlayer) {
		super(Component.translatable("item.originofspawns.beagle_notebook"));
		this.pages = payload.pages();
		this.convergences = payload.convergences();
		this.playerPage = new PlayerPage(this, payload.knowledge());
		if (lastSpecies > pages.size() + 1) {
			lastSpecies = 0;
		}
		if (openPlayer) {
			lastSpecies = playerIndex();
		}
	}

	/**
	 * Returns the index of the Player tab. It comes after the Convergence tab.
	 */
	public int playerIndex() {
		return pages.size() + 1;
	}

	/**
	 * Returns the page of the player. A test uses it.
	 */
	public PlayerPage playerPage() {
		return playerPage;
	}

	int left() {
		return left;
	}

	int top() {
		return top;
	}

	int pageWidth() {
		return pageWidth;
	}

	int pageHeight() {
		return pageHeight;
	}

	net.minecraft.client.gui.Font font() {
		return font;
	}

	<T extends net.minecraft.client.gui.components.events.GuiEventListener & net.minecraft.client.gui.components.Renderable
			& net.minecraft.client.gui.narration.NarratableEntry> T add(T widget) {
		return addRenderableWidget(widget);
	}

	void rebuild() {
		rebuildWidgets();
	}

	/**
	 * Returns the tab of a species, or 0 if the notebook has no page for it.
	 */
	public int speciesIndex(Identifier species) {
		for (int i = 0; i < pages.size(); i++) {
			if (pages.get(i).species().equals(species)) {
				return i;
			}
		}
		return 0;
	}

	/**
	 * Returns the matches of convergent evolution on the Convergence page. A test uses it.
	 */
	public List<Convergences.Match> convergences() {
		return convergences;
	}

	/**
	 * Returns the index of the Convergence tab. It comes after the tabs of the species.
	 */
	public int convergenceIndex() {
		return pages.size();
	}

	public void show(int species, Section section) {
		lastSpecies = Math.clamp(species, 0, playerIndex());
		lastSection = section;
		scroll = 0;
		revealOpenTab = true;
		rebuildWidgets();
	}

	@Override
	protected void init() {
		// The page is smaller on a small screen, so that the tabs above it stay in view.
		pageWidth = Math.min(MAX_PAGE_WIDTH, width - 8);
		pageHeight = Math.min(MAX_PAGE_HEIGHT, height - TAB_HEIGHT - 8);
		left = (width - pageWidth) / 2;
		top = (height - pageHeight + TAB_HEIGHT) / 2;
		addSpeciesTabs();
		// The Convergence tab sits in the head of the page, so that it stays in view when the species tabs are wider
		// than the screen.
		Component convergenceName = Component.translatable("screen.originofspawns.notebook.convergence");
		int convergenceWidth = font.width(convergenceName) + 12;
		int convergenceX = left + pageWidth - PADDING - convergenceWidth;
		Button convergenceTab = Button.builder(convergenceName, button -> show(convergenceIndex(), lastSection))
				.bounds(convergenceX, top + PADDING - 4, convergenceWidth, TAB_HEIGHT).build();
		convergenceTab.active = lastSpecies != convergenceIndex();
		addRenderableWidget(convergenceTab);
		Component playerName = Component.translatable("screen.originofspawns.notebook.player");
		int playerWidth = font.width(playerName) + 12;
		int playerX = convergenceX - 2 - playerWidth;
		Button playerTab = Button.builder(playerName, button -> show(playerIndex(), lastSection))
				.bounds(playerX, top + PADDING - 4, playerWidth, TAB_HEIGHT).build();
		playerTab.active = lastSpecies != playerIndex();
		addRenderableWidget(playerTab);
		if (lastSpecies == playerIndex()) {
			playerPage.init(playerX - 6);
			return;
		}
		if (lastSpecies == convergenceIndex() || pages.isEmpty()) {
			return;
		}
		int sectionX = playerX - 6;
		for (Section section : List.of(Section.FAMILIES, Section.GENES)) {
			Component name = sectionName(section);
			int tabWidth = font.width(name) + 12;
			sectionX -= tabWidth;
			Button tab = Button.builder(name, button -> show(lastSpecies, section))
					.bounds(sectionX, top + PADDING - 4, tabWidth, TAB_HEIGHT).build();
			tab.active = section != lastSection;
			addRenderableWidget(tab);
			sectionX -= 2;
		}
	}

	/**
	 * Adds the species tabs that fit in the row above the page. When all tabs do not fit, two arrows at the ends of
	 * the row page the tabs.
	 */
	private void addSpeciesTabs() {
		int total = 0;
		for (NotebookPayload.Page page : pages) {
			total += tabWidth(page) + TAB_GAP;
		}
		boolean arrows = total - TAB_GAP > pageWidth;
		int rowLeft = left + (arrows ? ARROW_WIDTH + TAB_GAP : 0);
		int rowRight = left + pageWidth - (arrows ? ARROW_WIDTH + TAB_GAP : 0);
		if (!arrows) {
			tabStart = 0;
		}
		tabStart = Math.clamp(tabStart, 0, Math.max(pages.size() - 1, 0));
		if (revealOpenTab && lastSpecies < pages.size()) {
			if (lastSpecies < tabStart) {
				tabStart = lastSpecies;
			} else if (lastSpecies >= endFrom(tabStart, rowRight - rowLeft)) {
				tabStart = startBefore(lastSpecies + 1, rowRight - rowLeft);
			}
		}
		revealOpenTab = false;
		tabEnd = endFrom(tabStart, rowRight - rowLeft);
		int x = rowLeft;
		for (int i = tabStart; i < tabEnd; i++) {
			Component name = tabName(pages.get(i));
			int index = i;
			Button tab = Button.builder(name, button -> show(index, lastSection))
					.bounds(x, top - TAB_HEIGHT, tabWidth(pages.get(i)), TAB_HEIGHT).build();
			tab.active = i != lastSpecies;
			addRenderableWidget(tab);
			x += tabWidth(pages.get(i)) + TAB_GAP;
		}
		if (arrows) {
			int width = rowRight - rowLeft;
			Button back = Button.builder(Component.literal("<"), button -> pageTabs(startBefore(tabStart, width)))
					.bounds(left, top - TAB_HEIGHT, ARROW_WIDTH, TAB_HEIGHT).build();
			back.active = tabStart > 0;
			addRenderableWidget(back);
			Button next = Button.builder(Component.literal(">"), button -> pageTabs(tabEnd))
					.bounds(left + pageWidth - ARROW_WIDTH, top - TAB_HEIGHT, ARROW_WIDTH, TAB_HEIGHT).build();
			next.active = tabEnd < pages.size();
			addRenderableWidget(next);
		}
	}

	private int tabWidth(NotebookPayload.Page page) {
		return font.width(tabName(page)) + 12;
	}

	/**
	 * Returns the first tab after the tabs that fit in the width from the start tab. At least one tab fits.
	 */
	private int endFrom(int start, int width) {
		int used = 0;
		int end = start;
		while (end < pages.size() && (end == start || used + tabWidth(pages.get(end)) <= width)) {
			used += tabWidth(pages.get(end)) + TAB_GAP;
			end++;
		}
		return end;
	}

	/**
	 * Returns the first tab of the tabs that fit in the width and end just before the end tab.
	 */
	private int startBefore(int end, int width) {
		int used = 0;
		int start = end;
		while (start > 0 && (start == end || used + tabWidth(pages.get(start - 1)) <= width)) {
			used += tabWidth(pages.get(start - 1)) + TAB_GAP;
			start--;
		}
		return start;
	}

	/**
	 * Moves the tab row so that it starts at the tab.
	 */
	public void pageTabs(int start) {
		tabStart = Math.clamp(start, 0, Math.max(pages.size() - 1, 0));
		rebuildWidgets();
	}

	/**
	 * Returns the first species tab in view, and the first tab after the tabs in view. A test uses it.
	 */
	public int[] visibleTabs() {
		return new int[] {tabStart, tabEnd};
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		graphics.fill(left, top, left + pageWidth, top + pageHeight, PAPER);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		if (lastSpecies == playerIndex()) {
			playerPage.draw(graphics);
			return;
		}
		if (lastSpecies == convergenceIndex()) {
			drawConvergence(graphics);
			return;
		}
		if (pages.isEmpty()) {
			graphics.text(font, Component.translatable("screen.originofspawns.notebook.no_species"),
					left + PADDING, top + PADDING, FADED_INK, false);
			return;
		}
		NotebookPayload.Page page = pages.get(lastSpecies);
		graphics.text(font, speciesName(page.species()), left + PADDING, top + PADDING, INK, false);
		if (!page.extinct().isEmpty()) {
			Component extinct = Component.translatable("screen.originofspawns.notebook.extinct",
					Component.literal(String.join(", ", page.extinct().stream()
							.map(category -> categoryName(category).getString()).toList())));
			graphics.text(font, extinct, left + PADDING + font.width(speciesName(page.species())) + COLUMN_GAP,
					top + PADDING, RED_INK, false);
		}
		int y = top + PADDING + TAB_HEIGHT + 4;
		if (lastSection == Section.GENES) {
			drawGenes(graphics, page, y);
		} else {
			drawFamilies(graphics, page, y);
		}
	}

	private void drawGenes(GuiGraphicsExtractor graphics, NotebookPayload.Page page, int y) {
		Map<Identifier, Map<BiomeCategory, Float>> rows = new LinkedHashMap<>();
		for (NotebookPayload.Entry entry : page.entries()) {
			rows.computeIfAbsent(entry.gene(), gene -> new EnumMap<>(BiomeCategory.class))
					.put(entry.category(), entry.frequency());
		}
		if (rows.isEmpty()) {
			graphics.text(font, Component.translatable("screen.originofspawns.notebook.no_genes"),
					left + PADDING, y, FADED_INK, false);
			return;
		}
		List<Component> names = rows.keySet().stream().map(MobInfo::geneName).toList();
		int nameWidth = names.stream().mapToInt(font::width).max().orElse(0) + COLUMN_GAP;
		int columnWidth = (pageWidth - PADDING * 2 - nameWidth) / BiomeCategory.values().length;
		for (BiomeCategory category : BiomeCategory.values()) {
			int x = left + PADDING + nameWidth + category.ordinal() * columnWidth;
			boolean extinct = page.extinct().contains(category);
			graphics.text(font, extinct ? markExtinct(categoryName(category)) : categoryName(category), x, y,
					extinct ? RED_INK : FADED_INK, false);
		}
		y += ROW_HEIGHT + 2;
		// The rows scroll with the mouse wheel when the species has more genes than the page holds.
		int bottom = top + pageHeight - PADDING;
		int visibleRows = (bottom - y) / ROW_HEIGHT;
		maxScroll = Math.max(rows.size() - visibleRows, 0);
		scroll = Math.clamp(scroll, 0, maxScroll);
		int row = 0;
		for (Map<BiomeCategory, Float> frequencies : rows.values()) {
			if (row < scroll || row >= scroll + visibleRows) {
				row++;
				continue;
			}
			graphics.text(font, names.get(row++), left + PADDING, y, INK, false);
			for (BiomeCategory category : BiomeCategory.values()) {
				int percent = Math.round(frequencies.getOrDefault(category, 0.0F) * 100.0F);
				int x = left + PADDING + nameWidth + category.ordinal() * columnWidth;
				graphics.text(font, percent + "%", x, y, percent > 0 ? INK : FADED_INK, false);
			}
			y += ROW_HEIGHT;
		}
		if (maxScroll > 0) {
			int trackTop = top + PADDING + TAB_HEIGHT + 4 + ROW_HEIGHT + 2;
			int track = bottom - trackTop;
			int thumb = Math.max(track * visibleRows / rows.size(), 8);
			int thumbTop = trackTop + (track - thumb) * scroll / maxScroll;
			graphics.fill(left + pageWidth - 4, thumbTop, left + pageWidth - 2, thumbTop + thumb, FADED_INK);
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		// The mouse wheel over the tab row moves the tabs one at a time.
		if (mouseY >= top - TAB_HEIGHT && mouseY < top && scrollY != 0.0) {
			if (scrollY < 0.0 && tabEnd < pages.size() || scrollY > 0.0 && tabStart > 0) {
				pageTabs(tabStart - (int) Math.signum(scrollY));
			}
			return true;
		}
		if (lastSection == Section.GENES && maxScroll > 0) {
			scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, maxScroll);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	/**
	 * Scrolls the gene rows. A test uses it.
	 */
	public void scrollTo(int row) {
		scroll = row;
	}

	private void drawFamilies(GuiGraphicsExtractor graphics, NotebookPayload.Page page, int y) {
		long found = page.families().stream().filter(NotebookPayload.FamilyEntry::found).count();
		long seen = page.families().stream().filter(entry -> entry.knowledge() == Knowledge.SEEN).count();
		graphics.text(font, Component.translatable("screen.originofspawns.notebook.found", found, seen, page.families().size()),
				left + PADDING, y, FADED_INK, false);
		y += ROW_HEIGHT + 2;
		int columnWidth = (pageWidth - PADDING * 2) / FAMILY_COLUMNS;
		for (FamilyResult.Kind kind : List.of(FamilyResult.Kind.PURE, FamilyResult.Kind.MINOR, FamilyResult.Kind.HYBRID,
				FamilyResult.Kind.NEUTRAL)) {
			List<NotebookPayload.FamilyEntry> entries = page.families().stream()
					.filter(entry -> entry.kind() == kind).toList();
			if (entries.isEmpty()) {
				continue;
			}
			graphics.text(font, Component.translatable("screen.originofspawns.notebook.kind." + kind.getSerializedName()),
					left + PADDING, y, INK, false);
			y += ROW_HEIGHT;
			for (int i = 0; i < entries.size(); i++) {
				NotebookPayload.FamilyEntry entry = entries.get(i);
				int x = left + PADDING + (i % FAMILY_COLUMNS) * columnWidth;
				// A known family is in ink. A seen family is in faded ink. An unknown family is "???".
				Component name = entry.knowledge() == Knowledge.NONE ? UNKNOWN : Component.translatable(entry.key());
				graphics.text(font, name, x + 4, y, entry.found() ? INK : FADED_INK, false);
				if (i % FAMILY_COLUMNS == FAMILY_COLUMNS - 1 || i == entries.size() - 1) {
					y += ROW_HEIGHT;
				}
			}
			y += 2;
		}
	}

	/**
	 * Draws the Convergence page: each match of the world now, with the two genes. The server sends only the species
	 * that the player discovered.
	 */
	private void drawConvergence(GuiGraphicsExtractor graphics) {
		graphics.text(font, Component.translatable("screen.originofspawns.notebook.convergence.title"), left + PADDING,
				top + PADDING, INK, false);
		int y = top + PADDING + TAB_HEIGHT + 4;
		if (convergences.isEmpty()) {
			graphics.text(font, Component.translatable("screen.originofspawns.notebook.convergence.none"), left + PADDING, y,
					FADED_INK, false);
			return;
		}
		int bottom = top + pageHeight - PADDING;
		for (Convergences.Match match : convergences) {
			if (y + ROW_HEIGHT * 2 > bottom) {
				break;
			}
			graphics.text(font, Component.translatable("screen.originofspawns.notebook.convergence.match",
					Extinction.plural(match.firstSpecies()), Extinction.plural(match.secondSpecies()),
					Extinction.biomes(match.category()), Convergence.pressureText(match.pressure())), left + PADDING, y, INK, false);
			y += ROW_HEIGHT;
			graphics.text(font, Component.translatable("screen.originofspawns.notebook.convergence.genes",
					MobInfo.geneName(match.firstGene()), MobInfo.geneName(match.secondGene())), left + PADDING + 8, y,
					FADED_INK, false);
			y += ROW_HEIGHT + 3;
		}
	}

	/**
	 * Returns the name of the tab of a species, with a mark when the species is extinct in a category.
	 */
	private static Component tabName(NotebookPayload.Page page) {
		Component name = speciesName(page.species());
		return page.extinct().isEmpty() ? name : markExtinct(name);
	}

	private static Component markExtinct(Component name) {
		return Component.translatable("screen.originofspawns.notebook.extinct_mark", name);
	}

	private static Component speciesName(Identifier species) {
		return Component.translatable("entity." + species.getNamespace() + "." + species.getPath());
	}

	private static Component sectionName(Section section) {
		return Component.translatable("screen.originofspawns.notebook.section." + section.name().toLowerCase(java.util.Locale.ROOT));
	}

	private static Component categoryName(BiomeCategory category) {
		return Component.translatable("biome_category.originofspawns." + category.getSerializedName() + ".short");
	}

	@Override
	public void tick() {
		if (lastSpecies == playerIndex()) {
			playerPage.tick();
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
