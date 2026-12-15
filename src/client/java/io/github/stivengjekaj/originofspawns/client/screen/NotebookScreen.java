package io.github.stivengjekaj.originofspawns.client.screen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import io.github.stivengjekaj.originofspawns.client.screen.book.BookArt;
import io.github.stivengjekaj.originofspawns.client.screen.book.ContentsPages;
import io.github.stivengjekaj.originofspawns.client.screen.book.RecordsPages;
import io.github.stivengjekaj.originofspawns.client.screen.book.SpeciesPages;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Convergence;
import io.github.stivengjekaj.originofspawns.evolution.Convergences;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.evolution.MobInfo;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

/**
 * The Beagle Notebook: an open book with two pages. The ribbons at the top are the chapters: Contents, Species,
 * Player, Convergence, and Records. The paper tabs at the right edge are the pages of a chapter. The left page lists,
 * and the right page shows.
 */
public class NotebookScreen extends Screen {
	/**
	 * The size of the book when the window has room for it.
	 */
	public static final int BOOK_WIDTH = 368;
	public static final int BOOK_HEIGHT = 224;
	/**
	 * The margin of the content in the paper of a page.
	 */
	private static final int MARGIN = 8;
	/**
	 * The space at the top of the left page for the hanging ribbons.
	 */
	/** The open ribbon ends this far under the top of the content. */
	private static final int RIBBON_SPACE = 20;
	/** The title line under the ribbons. */
	private static final int TITLE_HEIGHT = 13;
	private static final int RIBBON_STEP = 13;
	private static final int RIBBON_X = 24;
	private static final int TAB_STEP = 18;
	private static final int TAB_Y = 26;
	private static final int MATCH_HEIGHT = 34;

	/**
	 * The chapters of the book, in the order of the ribbons.
	 */
	public enum Chapter {
		CONTENTS,
		SPECIES,
		PLAYER,
		CONVERGENCE,
		RECORDS,
		WORLD,
		BREEDING,
		LINEAGE,
		VOYAGE,
		FOSSILS;

		public String key() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	/**
	 * The page tabs of the Species chapter.
	 */
	public enum SpeciesTab {
		GENES,
		FAMILIES,
		HISTORY,
		TREE
	}

	private static Chapter chapter = Chapter.CONTENTS;
	private static int species;
	private static SpeciesTab speciesTab = SpeciesTab.GENES;

	/**
	 * The page tabs of the World chapter.
	 */
	public enum WorldTab {
		HISTORY,
		ARMS_RACES,
		RED_QUEEN,
		PARASITES
	}

	private static WorldTab worldTab = WorldTab.HISTORY;

	/**
	 * The page tabs of the Breeding chapter.
	 */
	public enum BreedingTab {
		PEDIGREE,
		FAMILY_TREE
	}

	private static BreedingTab breedingTab = BreedingTab.PEDIGREE;

	/**
	 * The page tabs of the Voyage chapter.
	 */
	public enum VoyageTab {
		GALAPAGOS,
		FINCHES
	}

	private static VoyageTab voyageTab = VoyageTab.GALAPAGOS;
	private final io.github.stivengjekaj.originofspawns.notebook.FossilPages fossils;
	private final io.github.stivengjekaj.originofspawns.notebook.RedQueenPage redQueen;
	private final io.github.stivengjekaj.originofspawns.notebook.LineagePages lineage;
	private final io.github.stivengjekaj.originofspawns.notebook.FamilyTreePages familyTree;
	private final io.github.stivengjekaj.originofspawns.client.screen.book.LineageBookPages lineagePages;
	private final io.github.stivengjekaj.originofspawns.client.screen.book.RedQueenPages redQueenPages;
	private final io.github.stivengjekaj.originofspawns.client.screen.book.FossilBookPages fossilPages;
	private static BiomeCategory category = BiomeCategory.TEMPERATE;
	private static int contentsSpread;
	private static int convergenceSpread;

	/**
	 * The notebook of another player that is open now, or null for the notebook of the player.
	 */
	private static NotebookPayload.ReadOnly readOnly;

	private final List<NotebookPayload.Page> pages;
	private final List<Convergences.Match> convergences;
	private final int knowledge;
	private final long today;
	private final java.util.Optional<io.github.stivengjekaj.originofspawns.evolution.Seasons.Season> season;
	private final PlayerPage playerPage;
	private final ContentsPages contents;
	private final SpeciesPages speciesPages;
	private final RecordsPages records;
	private final io.github.stivengjekaj.originofspawns.client.screen.book.WorldHistoryPages worldHistory;
	private final io.github.stivengjekaj.originofspawns.client.screen.book.ArmsRacePages armsRaces;
	private final io.github.stivengjekaj.originofspawns.client.screen.book.ParasitePages parasitePages;
	private final io.github.stivengjekaj.originofspawns.notebook.WorldPages world;
	private final io.github.stivengjekaj.originofspawns.notebook.PedigreePages pedigree;
	private final io.github.stivengjekaj.originofspawns.client.screen.book.PedigreeView pedigreeView;
	private final io.github.stivengjekaj.originofspawns.client.screen.book.FamilyTreeBookPages familyTreePages;
	private final io.github.stivengjekaj.originofspawns.notebook.VoyagePages voyage;
	private final io.github.stivengjekaj.originofspawns.client.screen.book.VoyageBookPages voyagePages;
	private int bookX;
	private int bookY;
	private int bookWidth = BOOK_WIDTH;
	private int bookHeight = BOOK_HEIGHT;

	public NotebookScreen(NotebookPayload payload) {
		this(payload, false);
	}

	/**
	 * @param openPlayer true to open the Player chapter, for example after the first start
	 */
	public NotebookScreen(NotebookPayload payload, boolean openPlayer) {
		super(Component.translatable("item.originofspawns.beagle_notebook"));
		readOnly = payload.readOnly().orElse(null);
		this.pages = payload.pages();
		this.convergences = payload.convergences();
		this.knowledge = payload.knowledge();
		this.today = payload.today();
		this.season = payload.season();
		this.playerPage = new PlayerPage(this, payload.knowledge());
		this.contents = new ContentsPages(this);
		this.speciesPages = new SpeciesPages(this);
		this.records = new RecordsPages(this);
		this.world = payload.world();
		this.pedigree = payload.pedigree();
		this.pedigreeView = new io.github.stivengjekaj.originofspawns.client.screen.book.PedigreeView(this);
		this.familyTreePages = new io.github.stivengjekaj.originofspawns.client.screen.book.FamilyTreeBookPages(this);
		this.worldHistory = new io.github.stivengjekaj.originofspawns.client.screen.book.WorldHistoryPages(this);
		this.armsRaces = new io.github.stivengjekaj.originofspawns.client.screen.book.ArmsRacePages(this);
		this.parasitePages = new io.github.stivengjekaj.originofspawns.client.screen.book.ParasitePages(this);
		this.voyage = payload.voyage();
		this.fossils = payload.fossils();
		this.redQueen = payload.redQueen();
		this.lineage = payload.lineage();
		this.familyTree = payload.familyTree();
		this.lineagePages = new io.github.stivengjekaj.originofspawns.client.screen.book.LineageBookPages(this);
		this.redQueenPages = new io.github.stivengjekaj.originofspawns.client.screen.book.RedQueenPages(this);
		this.fossilPages = new io.github.stivengjekaj.originofspawns.client.screen.book.FossilBookPages(this);
		this.voyagePages = new io.github.stivengjekaj.originofspawns.client.screen.book.VoyageBookPages(this);
		if (!visible(chapter)) {
			chapter = Chapter.CONTENTS;
		}
		if (species >= pages.size()) {
			species = 0;
		}
		if (openPlayer) {
			chapter = Chapter.PLAYER;
			PlayerPage.startFirstPerk();
		}
	}

	/**
	 * Returns the notebook of another player that is open now, or null.
	 */
	public static NotebookPayload.ReadOnly readOnly() {
		return readOnly;
	}

	/**
	 * Returns the genes that the open notebook knows.
	 */
	public static java.util.Set<Identifier> knownGenes() {
		return readOnly != null ? readOnly.pages().genes() : FirstStartScreen.data().knownGenes;
	}

	/**
	 * Returns true if the open notebook observed the species.
	 */
	public static boolean observedSpecies(Identifier species) {
		return readOnly != null ? readOnly.pages().observed().containsKey(species)
				: FirstStartScreen.data().notes.observed().containsKey(species);
	}

	@Override
	public void removed() {
		super.removed();
		if (readOnly == null) {
			net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(
					new io.github.stivengjekaj.originofspawns.notebook.BeagleNotebookItem.ClosedPayload());
		}
	}

	public List<NotebookPayload.Page> pages() {
		return pages;
	}

	public int knowledge() {
		return knowledge;
	}

	/**
	 * Returns the season of the world, with a season mod.
	 */
	public java.util.Optional<io.github.stivengjekaj.originofspawns.evolution.Seasons.Season> season() {
		return season;
	}

	public long today() {
		return today;
	}

	/**
	 * Returns true if the notebook has a page for the species.
	 */
	public boolean hasSpecies(Identifier id) {
		return pages.stream().anyMatch(page -> page.species().equals(id));
	}

	/**
	 * Returns the index of the species, or 0 if the notebook has no page for it.
	 */
	public int speciesIndex(Identifier id) {
		for (int i = 0; i < pages.size(); i++) {
			if (pages.get(i).species().equals(id)) {
				return i;
			}
		}
		return 0;
	}

	public List<Convergences.Match> convergences() {
		return convergences;
	}

	public PlayerPage playerPage() {
		return playerPage;
	}

	public SpeciesPages speciesPages() {
		return speciesPages;
	}

	public Chapter chapter() {
		return chapter;
	}

	public SpeciesTab speciesTab() {
		return speciesTab;
	}

	public BiomeCategory category() {
		return category;
	}

	/**
	 * Returns the page of the open species, or null when the notebook has no species.
	 */
	public NotebookPayload.Page speciesPage() {
		return pages.isEmpty() ? null : pages.get(Math.clamp(species, 0, pages.size() - 1));
	}

	/**
	 * Opens a chapter.
	 */
	public void show(Chapter next) {
		if (next != chapter) {
			chapter = next;
			turnPage();
		}
		rebuildWidgets();
	}

	/**
	 * Opens the Species chapter on a species and a tab.
	 */
	public void showSpecies(int index, SpeciesTab tab) {
		int next = Math.clamp(index, 0, Math.max(pages.size() - 1, 0));
		if (chapter != Chapter.SPECIES || next != species || tab != speciesTab) {
			turnPage();
		}
		if (next != species) {
			speciesPages.reset();
		}
		chapter = Chapter.SPECIES;
		species = next;
		speciesTab = tab;
		rebuildWidgets();
	}

	public void selectCategory(BiomeCategory next) {
		category = next;
		speciesPages.reset();
		rebuildWidgets();
	}

	public void showContentsSpread(int spread) {
		if (spread != contentsSpread) {
			turnPage();
		}
		contentsSpread = spread;
		rebuildWidgets();
	}

	public int contentsSpread() {
		return contentsSpread;
	}

	public void showConvergenceSpread(int spread) {
		if (spread != convergenceSpread) {
			turnPage();
		}
		convergenceSpread = spread;
		rebuildWidgets();
	}

	/**
	 * Plays the vanilla sound of a book page.
	 */
	public void turnPage() {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
	}

	public Font font() {
		return font;
	}

	public int bookX() {
		return bookX;
	}

	public int bookY() {
		return bookY;
	}

	public int bookWidth() {
		return bookWidth;
	}

	public int bookHeight() {
		return bookHeight;
	}

	/**
	 * Returns the width of the content area of one page.
	 */
	public int pageWidth() {
		return (bookWidth - BookArt.BOOK_BORDER * 2 - BookArt.FOLD_WIDTH) / 2 - MARGIN * 2;
	}

	public int leftX() {
		return bookX + BookArt.BOOK_BORDER + MARGIN;
	}

	public int rightX() {
		return bookX + bookWidth / 2 + BookArt.FOLD_WIDTH / 2 + MARGIN;
	}

	/**
	 * Returns the y of the title of the left page: its own line under the ribbons.
	 */
	public int titleY() {
		return contentTop() + RIBBON_SPACE + 1;
	}

	public int contentTop() {
		return bookY + BookArt.BOOK_BORDER + MARGIN;
	}

	/**
	 * Returns the top of the body of the left page, under the ribbons and the title.
	 */
	public int leftBodyTop() {
		return contentTop() + RIBBON_SPACE + TITLE_HEIGHT;
	}

	public int contentBottom() {
		return bookY + bookHeight - BookArt.BOOK_BORDER - MARGIN;
	}

	/**
	 * Adds a button that the chapter draws itself. The button only takes the clicks and shows the tooltip.
	 */
	public Button hit(int x, int y, int width, int height, Component tooltip, Consumer<Button> action) {
		Button button = Button.builder(tooltip == null ? Component.empty() : tooltip, action::accept)
				.bounds(x, y, width, height).build();
		button.setAlpha(0.0F);
		if (tooltip != null) {
			button.setTooltip(Tooltip.create(tooltip));
		}
		return addRenderableWidget(button);
	}

	public Button add(Button button) {
		return addRenderableWidget(button);
	}

	public void rebuild() {
		rebuildWidgets();
	}

	@Override
	protected void init() {
		int tabsOut = 0;
		for (Component label : tabLabels()) {
			tabsOut = Math.max(tabsOut, font.width(label) + 10);
		}
		bookWidth = Math.min(BOOK_WIDTH, width - 8 - tabsOut);
		bookHeight = Math.min(BOOK_HEIGHT, height - 8);
		// An even width keeps the fold in the middle.
		bookWidth -= bookWidth % 2;
		bookX = (width - bookWidth - tabsOut) / 2;
		bookY = (height - bookHeight) / 2;
		for (Chapter one : Chapter.values()) {
			if (!visible(one)) {
				continue;
			}
			int height = one == chapter ? BookArt.RIBBON_OPEN_HEIGHT : BookArt.RIBBON_HEIGHT;
			hit(ribbonX(one), bookY - 2, BookArt.RIBBON_WIDTH, height,
					Component.translatable("screen.originofspawns.notebook.chapter." + one.key()), button -> show(one));
		}
		List<Component> labels = tabLabels();
		for (int i = 0; i < labels.size(); i++) {
			int index = i;
			hit(tabX(), tabY(i), tabWidth(labels.get(i), i == openTab()), BookArt.TAB_HEIGHT, null,
					button -> openTab(index));
		}
		switch (chapter) {
			case CONTENTS -> contents.init();
			case SPECIES -> speciesPages.init();
			case PLAYER -> playerPage.init();
			case CONVERGENCE -> initConvergence();
			case RECORDS -> records.init();
			case WORLD -> {
				switch (shownWorldTab()) {
					case HISTORY -> worldHistory.init();
					case ARMS_RACES -> armsRaces.init();
					case RED_QUEEN -> redQueenPages.init();
					case PARASITES -> parasitePages.init();
				}
			}
			case BREEDING -> {
				if (shownBreedingTab() == BreedingTab.FAMILY_TREE) {
					familyTreePages.init();
				} else {
					pedigreeView.init();
				}
			}
			case LINEAGE -> lineagePages.init();
			case VOYAGE -> {
				if (shownVoyageTab() == VoyageTab.GALAPAGOS) {
					voyagePages.initGalapagos();
				} else {
					voyagePages.initFinches();
				}
			}
			case FOSSILS -> fossilPages.init();
		}
	}

	/**
	 * Returns true if the ribbon of the chapter shows: the chapter has at least one page that the player unlocked. A
	 * ribbon that does not show keeps its place.
	 */
	public boolean visible(Chapter one) {
		return switch (one) {
			case WORLD -> !worldTabs().isEmpty();
			case BREEDING -> !breedingTabs().isEmpty();
			case VOYAGE -> voyage != null && voyage.any();
			case FOSSILS -> fossils != null && fossils.any();
			case LINEAGE -> lineage != null && !lineage.lines().isEmpty();
			default -> true;
		};
	}

	public io.github.stivengjekaj.originofspawns.notebook.PedigreePages pedigree() {
		return pedigree;
	}

	public io.github.stivengjekaj.originofspawns.notebook.WorldPages world() {
		return world;
	}

	/**
	 * Returns the Breeding tabs that have a page now: the pedigree with at least one bred line, and the family tree in
	 * a world with lineage mode.
	 */
	public List<BreedingTab> breedingTabs() {
		List<BreedingTab> tabs = new java.util.ArrayList<>();
		if (pedigree != null && !pedigree.lines().isEmpty()) {
			tabs.add(BreedingTab.PEDIGREE);
		}
		if (familyTree != null && familyTree.shows()) {
			tabs.add(BreedingTab.FAMILY_TREE);
		}
		return tabs;
	}

	public BreedingTab shownBreedingTab() {
		List<BreedingTab> tabs = breedingTabs();
		return tabs.contains(breedingTab) || tabs.isEmpty() ? breedingTab : tabs.getFirst();
	}

	/**
	 * Opens the Breeding chapter on a tab.
	 */
	public void showBreeding(BreedingTab tab) {
		if (tab != breedingTab || chapter != Chapter.BREEDING) {
			breedingTab = tab;
			chapter = Chapter.BREEDING;
			turnPage();
		}
		rebuildWidgets();
	}

	public io.github.stivengjekaj.originofspawns.notebook.FamilyTreePages familyTree() {
		return familyTree;
	}

	public io.github.stivengjekaj.originofspawns.notebook.LineagePages lineage() {
		return lineage;
	}

	public io.github.stivengjekaj.originofspawns.notebook.RedQueenPage redQueen() {
		return redQueen;
	}

	public io.github.stivengjekaj.originofspawns.notebook.FossilPages fossils() {
		return fossils;
	}

	public io.github.stivengjekaj.originofspawns.notebook.VoyagePages voyage() {
		return voyage;
	}

	/**
	 * Returns the Voyage tabs that have a page: the Galapagos after the first isle, and the Finches after the first
	 * finch that the player saw.
	 */
	public List<VoyageTab> voyageTabs() {
		List<VoyageTab> tabs = new java.util.ArrayList<>();
		if (voyage != null && !voyage.isles().isEmpty()) {
			tabs.add(VoyageTab.GALAPAGOS);
		}
		if (voyage != null && !voyage.beaks().isEmpty()) {
			tabs.add(VoyageTab.FINCHES);
		}
		return tabs;
	}

	/**
	 * Returns the Voyage tab to show: the chosen tab, or the first tab with a page.
	 */
	public VoyageTab shownVoyageTab() {
		List<VoyageTab> tabs = voyageTabs();
		return tabs.contains(voyageTab) || tabs.isEmpty() ? voyageTab : tabs.getFirst();
	}

	/**
	 * Opens the Voyage chapter on a tab.
	 */
	public void showVoyage(VoyageTab tab) {
		if (tab != voyageTab || chapter != Chapter.VOYAGE) {
			voyageTab = tab;
			chapter = Chapter.VOYAGE;
			turnPage();
		}
		rebuildWidgets();
	}

	/**
	 * Returns the World tabs that have a page now: the history with at least one entry, the arms races when the player
	 * saw a race or the history is open, the Red Queen from day 3, and the parasites after the first parasite that the
	 * player saw.
	 */
	public List<WorldTab> worldTabs() {
		List<WorldTab> tabs = new java.util.ArrayList<>();
		if (world == null) {
			return tabs;
		}
		if (!world.history().isEmpty()) {
			tabs.add(WorldTab.HISTORY);
		}
		if (!world.races().isEmpty() || world.unseenRaces() > 0 || !world.history().isEmpty()) {
			tabs.add(WorldTab.ARMS_RACES);
		}
		if (redQueen != null && redQueen.open()) {
			tabs.add(WorldTab.RED_QUEEN);
		}
		if (!world.parasites().isEmpty()) {
			tabs.add(WorldTab.PARASITES);
		}
		return tabs;
	}

	/**
	 * Returns the World tab to show: the chosen tab, or the first tab with a page.
	 */
	public WorldTab shownWorldTab() {
		List<WorldTab> tabs = worldTabs();
		return tabs.contains(worldTab) || tabs.isEmpty() ? worldTab : tabs.getFirst();
	}

	/**
	 * Opens the World chapter on a tab.
	 */
	public void showWorld(WorldTab tab) {
		if (tab != worldTab || chapter != Chapter.WORLD) {
			worldTab = tab;
			chapter = Chapter.WORLD;
			turnPage();
		}
		rebuildWidgets();
	}

	public io.github.stivengjekaj.originofspawns.client.screen.book.WorldHistoryPages worldHistory() {
		return worldHistory;
	}

	/**
	 * Selects a category with no rebuild, before the screen opens another page.
	 */
	public void selectCategoryQuietly(BiomeCategory next) {
		category = next;
	}

	private int ribbonX(Chapter one) {
		return bookX + RIBBON_X + RIBBON_STEP * one.ordinal();
	}

	/**
	 * Returns the labels of the page tabs of the open chapter.
	 */
	private List<Component> tabLabels() {
		return switch (chapter) {
			case SPECIES -> Arrays.stream(SpeciesTab.values()).map(tab -> (Component) Component.translatable(
					"screen.originofspawns.notebook.tab." + tab.name().toLowerCase(Locale.ROOT))).toList();
			case PLAYER -> Arrays.stream(PlayerPage.Section.values()).map(tab -> (Component) Component.translatable(
					"screen.originofspawns.notebook.player." + tab.name().toLowerCase(Locale.ROOT))).toList();
			case WORLD -> worldTabs().stream().map(tab -> (Component) Component.translatable("screen.originofspawns.notebook.tab."
					+ (tab == WorldTab.HISTORY ? "world_history" : tab.name().toLowerCase(Locale.ROOT)))).toList();
			case BREEDING -> breedingTabs().stream().map(tab -> (Component) Component.translatable(
					"screen.originofspawns.notebook.tab." + tab.name().toLowerCase(Locale.ROOT))).toList();
			case LINEAGE -> lineage.lines().stream().map(line -> (Component) Component.translatable(
					"screen.originofspawns.notebook.tab.lineage." + line.boss().getPath())).toList();
			case VOYAGE -> voyageTabs().stream().map(tab -> (Component) Component.translatable("screen.originofspawns.notebook.tab."
					+ tab.name().toLowerCase(Locale.ROOT))).toList();
			default -> List.of();
		};
	}

	private int openTab() {
		return switch (chapter) {
			case SPECIES -> speciesTab.ordinal();
			case PLAYER -> playerPage.section().ordinal();
			case WORLD -> Math.max(0, worldTabs().indexOf(shownWorldTab()));
			case BREEDING -> Math.max(0, breedingTabs().indexOf(shownBreedingTab()));
			case LINEAGE -> lineagePages.boss();
			case VOYAGE -> Math.max(0, voyageTabs().indexOf(shownVoyageTab()));
			default -> -1;
		};
	}

	private void openTab(int index) {
		if (chapter == Chapter.SPECIES) {
			showSpecies(species, SpeciesTab.values()[index]);
		} else if (chapter == Chapter.PLAYER) {
			playerPage.show(PlayerPage.Section.values()[index]);
		} else if (chapter == Chapter.WORLD && index < worldTabs().size()) {
			showWorld(worldTabs().get(index));
		} else if (chapter == Chapter.BREEDING && index < breedingTabs().size()) {
			showBreeding(breedingTabs().get(index));
		} else if (chapter == Chapter.LINEAGE) {
			lineagePages.showBoss(index);
		} else if (chapter == Chapter.VOYAGE && index < voyageTabs().size()) {
			showVoyage(voyageTabs().get(index));
		}
	}

	private int tabX() {
		return bookX + bookWidth - BookArt.BOOK_BORDER;
	}

	private int tabY(int index) {
		return bookY + TAB_Y + TAB_STEP * index;
	}

	private int tabWidth(Component label, boolean open) {
		return BookArt.BOOK_BORDER + font.width(label) + 6 + (open ? 4 : 0);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		// The tabs go under the edge of the book, so the book draws over their left side.
		List<Component> labels = tabLabels();
		for (int i = 0; i < labels.size(); i++) {
			boolean open = i == openTab();
			BookArt.nineSlice(graphics, open ? BookArt.TAB_OPEN : BookArt.TAB, BookArt.TAB_WIDTH, BookArt.TAB_HEIGHT,
					BookArt.TAB_BORDER, tabX(), tabY(i), tabWidth(labels.get(i), open), BookArt.TAB_HEIGHT);
		}
		BookArt.nineSlice(graphics, BookArt.BOOK, BookArt.BOOK_SIZE, BookArt.BOOK_SIZE, BookArt.BOOK_BORDER, bookX, bookY,
				bookWidth, bookHeight);
		BookArt.tile(graphics, BookArt.FOLD, BookArt.FOLD_WIDTH, BookArt.FOLD_HEIGHT, 0, 0, BookArt.FOLD_WIDTH,
				BookArt.FOLD_HEIGHT, bookX + bookWidth / 2 - BookArt.FOLD_WIDTH / 2, bookY, BookArt.FOLD_WIDTH, bookHeight);
		for (Chapter one : Chapter.values()) {
			if (!visible(one)) {
				continue;
			}
			boolean open = one == chapter;
			int height = open ? BookArt.RIBBON_OPEN_HEIGHT : BookArt.RIBBON_HEIGHT;
			BookArt.tile(graphics, BookArt.ribbon(one.key(), open), BookArt.RIBBON_WIDTH,
					height, 0, 0, BookArt.RIBBON_WIDTH, height, ribbonX(one), bookY - 2, BookArt.RIBBON_WIDTH, height);
		}
		for (int i = 0; i < labels.size(); i++) {
			boolean open = i == openTab();
			graphics.text(font, labels.get(i), tabX() + BookArt.BOOK_BORDER + (open ? 3 : 1), tabY(i) + 3,
					open ? BookArt.INK : BookArt.FADED_INK, false);
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		switch (chapter) {
			case CONTENTS -> contents.draw(graphics, mouseX, mouseY);
			case SPECIES -> speciesPages.draw(graphics, mouseX, mouseY, partialTick);
			case PLAYER -> playerPage.draw(graphics);
			case CONVERGENCE -> drawConvergence(graphics);
			case RECORDS -> records.draw(graphics, mouseX, mouseY);
			case WORLD -> {
				switch (shownWorldTab()) {
					case HISTORY -> worldHistory.draw(graphics, mouseX, mouseY);
					case ARMS_RACES -> armsRaces.draw(graphics, mouseX, mouseY);
					case RED_QUEEN -> redQueenPages.draw(graphics, mouseX, mouseY);
					case PARASITES -> parasitePages.draw(graphics, mouseX, mouseY);
				}
			}
			case BREEDING -> {
				if (shownBreedingTab() == BreedingTab.FAMILY_TREE) {
					familyTreePages.draw(graphics, mouseX, mouseY);
				} else {
					pedigreeView.draw(graphics, mouseX, mouseY);
				}
			}
			case LINEAGE -> lineagePages.draw(graphics, mouseX, mouseY);
			case VOYAGE -> {
				if (shownVoyageTab() == VoyageTab.GALAPAGOS) {
					voyagePages.drawGalapagos(graphics, mouseX, mouseY);
				} else {
					voyagePages.drawFinches(graphics, mouseX, mouseY);
				}
			}
			case FOSSILS -> fossilPages.draw(graphics, mouseX, mouseY);
		}
	}

	/**
	 * Draws the title of the left page on its own line under the ribbons, over the full width of the page.
	 */
	public void title(GuiGraphicsExtractor graphics, Component title) {
		lastTitle = title;
		graphics.text(font, title, leftX(), titleY(), BookArt.INK, false);
	}

	/** The title of the last drawn page. A test reads it. */
	public static Component lastTitle = Component.empty();

	/**
	 * Returns true if the title fits on the line of the left page. A test uses it.
	 */
	public boolean titleFits(Component title) {
		return font.width(title) <= pageWidth() + MARGIN;
	}

	/**
	 * Adds the arrows that turn the spreads of a chapter, at the bottom corners of the pages.
	 */
	public void pageArrows(int spread, int spreads, IntConsumer turn) {
		if (spreads <= 1) {
			return;
		}
		int y = contentBottom() - 10;
		Button back = Button.builder(Component.literal("<"), button -> turn.accept(spread - 1))
				.bounds(leftX(), y, 14, 12).build();
		back.active = spread > 0;
		addRenderableWidget(back);
		Button next = Button.builder(Component.literal(">"), button -> turn.accept(spread + 1))
				.bounds(rightX() + pageWidth() - 14, y, 14, 12).build();
		next.active = spread < spreads - 1;
		addRenderableWidget(next);
	}

	// The Convergence chapter: the matches of the world now, on the left page and then on the right page.

	private int matchesPerPage() {
		return Math.max(1, (contentBottom() - leftBodyTop() - 14) / MATCH_HEIGHT);
	}

	private List<List<Convergences.Match>> convergenceSpreads() {
		int perSpread = matchesPerPage() * 2;
		List<List<Convergences.Match>> spreads = new ArrayList<>();
		for (int i = 0; i < convergences.size(); i += perSpread) {
			spreads.add(convergences.subList(i, Math.min(i + perSpread, convergences.size())));
		}
		return spreads;
	}

	private void initConvergence() {
		int spreads = convergenceSpreads().size();
		convergenceSpread = Math.clamp(convergenceSpread, 0, Math.max(spreads - 1, 0));
		pageArrows(convergenceSpread, spreads, this::showConvergenceSpread);
	}

	private void drawConvergence(GuiGraphicsExtractor graphics) {
		title(graphics, Component.translatable("screen.originofspawns.notebook.chapter.convergence"));
		List<List<Convergences.Match>> spreads = convergenceSpreads();
		if (spreads.isEmpty()) {
			BookArt.wrapped(graphics, font, Component.translatable("screen.originofspawns.notebook.convergence.none"),
					leftX(), leftBodyTop(), pageWidth(), BookArt.PENCIL, 4);
			return;
		}
		List<Convergences.Match> matches = spreads.get(Math.clamp(convergenceSpread, 0, spreads.size() - 1));
		int perPage = matchesPerPage();
		for (int i = 0; i < matches.size(); i++) {
			boolean left = i < perPage;
			int x = left ? leftX() : rightX();
			int y = left ? leftBodyTop() + i * MATCH_HEIGHT : contentTop() + (i - perPage) * MATCH_HEIGHT;
			Convergences.Match match = matches.get(i);
			int under = BookArt.wrapped(graphics, font, Component.translatable(
					"screen.originofspawns.notebook.convergence.match", Extinction.plural(match.firstSpecies()),
					Extinction.plural(match.secondSpecies()), Extinction.biomes(match.category()),
					Convergence.pressureText(match.pressure())), x, y, pageWidth(), BookArt.INK, 2);
			graphics.text(font, Component.translatable("screen.originofspawns.notebook.convergence.genes",
					MobInfo.geneName(match.firstGene()), MobInfo.geneName(match.secondGene())), x + 6, under,
					BookArt.FADED_INK, false);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (chapter == Chapter.SPECIES && speciesPages.mouseClicked(event.x(), event.y())) {
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (chapter == Chapter.SPECIES && speciesPages.mouseDragged(dx)) {
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		speciesPages.mouseReleased();
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (chapter == Chapter.SPECIES && speciesPages.mouseScrolled(scrollY)) {
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public void tick() {
		if (chapter == Chapter.PLAYER) {
			playerPage.tick();
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
