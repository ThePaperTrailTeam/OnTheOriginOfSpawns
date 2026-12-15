package io.github.stivengjekaj.originofspawns.client.screen.book;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.client.screen.FirstStartScreen;
import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.notebook.Knowledge;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPayload;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerKnowledge;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * The Contents chapter: the species in their groups, each with its face and its name, and the knowledge percentage.
 * The list goes on over the spreads of the chapter.
 */
public class ContentsPages {
	private static final int ENTRY_HEIGHT = 18;
	private static final int HEADER_HEIGHT = 13;
	private static final int KNOWLEDGE_HEIGHT = 24;
	/** The row of the export button under the knowledge text. */
	private static final int EXPORT_ROW = 19;
	private static final int EXPORT_HEIGHT = 16;
	/** The line of the day and the season, with a season mod. */
	private static final int SEASON_ROW = 21;
	/** The small scale of the Red Queen with its value under it. */
	private static final int SCALE_BOX = 26;

	/**
	 * The groups of the species, in the order of the book.
	 */
	public static final Map<String, List<String>> GROUPS = groups();

	private static Map<String, List<String>> groups() {
		Map<String, List<String>> groups = new LinkedHashMap<>();
		groups.put("undead", List.of("zombie", "husk", "drowned", "skeleton", "stray", "bogged", "parched",
				"skeleton_horse", "zombie_horse", "camel_husk", "zombie_nautilus"));
		groups.put("creepers", List.of("creeper", "spider", "cave_spider", "silverfish", "endermite"));
		groups.put("illagers", List.of("pillager", "vindicator", "evoker", "witch"));
		groups.put("nether", List.of("piglin", "piglin_brute", "zombified_piglin", "hoglin", "zoglin", "blaze", "ghast",
				"magma_cube", "wither_skeleton"));
		groups.put("sky_and_sea", List.of("phantom", "breeze", "guardian", "slime"));
		groups.put("end", List.of("enderman", "shulker"));
		groups.put("odd_beasts", List.of("ravager", "creaking"));
		groups.put("neutral", List.of("wolf", "polar_bear", "bee", "goat", "dolphin", "panda", "llama", "iron_golem"));
		groups.put("farm", List.of("cow", "mooshroom", "sheep", "pig", "chicken", "horse", "donkey", "mule", "camel", "cat",
				"ocelot", "rabbit", "fox", "turtle", "axolotl", "frog", "tadpole", "sniffer", "armadillo", "strider", "nautilus",
				"sulfur_cube"));
		groups.put("water_life", List.of("cod", "salmon", "pufferfish", "tropical_fish", "squid", "glow_squid"));
		groups.put("small_flyers", List.of("allay", "bat", "parrot"));
		groups.put("villagers", List.of("villager", "zombie_villager", "wandering_trader"));
		groups.put("bosses", List.of("elder_guardian", "warden", "wither", "ender_dragon"));
		groups.put("galapagos", List.of("originofspawns:finch"));
		return groups;
	}

	/**
	 * Returns the group of a species, or "other". A name with no namespace in {@link #GROUPS} is a species of the
	 * game.
	 */
	public static String groupOf(net.minecraft.resources.Identifier species) {
		for (Map.Entry<String, List<String>> group : GROUPS.entrySet()) {
			for (String name : group.getValue()) {
				if (matches(name, species)) {
					return group.getKey();
				}
			}
		}
		return "other";
	}

	private static boolean matches(String name, net.minecraft.resources.Identifier species) {
		return name.contains(":") ? species.toString().equals(name)
				: species.getNamespace().equals("minecraft") && species.getPath().equals(name);
	}

	/**
	 * One line of the list: a group header, or a species with the index of its page.
	 */
	private record Item(String group, int page) {
		boolean header() {
			return group != null;
		}
	}

	/**
	 * One page of a spread: its top, and its items.
	 */
	private record Page(boolean left, List<Item> items) {
	}

	private final NotebookScreen screen;

	public ContentsPages(NotebookScreen screen) {
		this.screen = screen;
	}

	/**
	 * Returns the items in the order of the groups. A species with no group goes in the group "Other".
	 */
	private List<Item> items() {
		List<NotebookPayload.Page> pages = screen.pages();
		List<Item> items = new ArrayList<>();
		List<Integer> placed = new ArrayList<>();
		for (Map.Entry<String, List<String>> group : GROUPS.entrySet()) {
			List<Integer> members = new ArrayList<>();
			for (String path : group.getValue()) {
				for (int i = 0; i < pages.size(); i++) {
					if (matches(path, pages.get(i).species())) {
						members.add(i);
					}
				}
			}
			if (!members.isEmpty()) {
				items.add(new Item(group.getKey(), -1));
				members.forEach(index -> items.add(new Item(null, index)));
				placed.addAll(members);
			}
		}
		List<Integer> other = new ArrayList<>();
		for (int i = 0; i < pages.size(); i++) {
			if (!placed.contains(i)) {
				other.add(i);
			}
		}
		if (!other.isEmpty()) {
			items.add(new Item("other", -1));
			other.forEach(index -> items.add(new Item(null, index)));
		}
		return items;
	}

	/**
	 * Puts the items on the pages. The first left page starts under the knowledge. A header never ends a page.
	 */
	private List<Page> layout() {
		List<Page> pages = new ArrayList<>();
		List<Item> items = items();
		int index = 0;
		boolean left = true;
		boolean first = true;
		while (index < items.size() || pages.isEmpty()) {
			int top = left ? screen.leftBodyTop() + (first ? knowledgeHeight() : 0) : screen.contentTop();
			int bottom = screen.contentBottom() - 12;
			List<Item> page = new ArrayList<>();
			int y = top;
			while (index < items.size()) {
				Item item = items.get(index);
				int height = item.header() ? HEADER_HEIGHT : ENTRY_HEIGHT;
				boolean lonelyHeader = item.header() && y + HEADER_HEIGHT + ENTRY_HEIGHT > bottom;
				if (y + height > bottom || lonelyHeader) {
					break;
				}
				page.add(item);
				y += height;
				index++;
			}
			pages.add(new Page(left, page));
			left = !left;
			first = false;
			if (page.isEmpty() && index < items.size() && pages.size() > 200) {
				break;
			}
		}
		if (pages.size() % 2 == 1) {
			pages.add(new Page(false, List.of()));
		}
		return pages;
	}

	private int spreads(List<Page> pages) {
		return pages.size() / 2;
	}

	public void init() {
		List<Page> pages = layout();
		int spread = Math.clamp(screen.contentsSpread(), 0, spreads(pages) - 1);
		if (spread == 0 && exportShows()) {
			screen.hit(screen.leftX(), exportY(), exportWidth(), EXPORT_HEIGHT, null, button ->
					net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(
							new io.github.stivengjekaj.originofspawns.player.PlayerActionPayload(
									io.github.stivengjekaj.originofspawns.player.PlayerActionPayload.Action.EXPORT, 0, "")));
		}
		if (spread == 0 && scaleShows()) {
			screen.hit(scaleX(), scaleY(), RedQueenPages.SMALL_WIDTH, SCALE_BOX, null,
					button -> screen.showWorld(NotebookScreen.WorldTab.RED_QUEEN));
		}
		screen.pageArrows(spread, spreads(pages), screen::showContentsSpread);
		for (int side = 0; side < 2; side++) {
			Page page = pages.get(spread * 2 + side);
			int x = page.left() ? screen.leftX() : screen.rightX();
			int y = pageTop(page, spread);
			for (Item item : page.items()) {
				if (!item.header() && observed(screen.pages().get(item.page()))) {
					int index = item.page();
					screen.hit(x, y, screen.pageWidth(), ENTRY_HEIGHT - 1, null,
							button -> screen.showSpecies(index, NotebookScreen.SpeciesTab.GENES));
				}
				y += item.header() ? HEADER_HEIGHT : ENTRY_HEIGHT;
			}
		}
	}

	/**
	 * Returns true when the small scale of the Red Queen shows: in the notebook of the player, when the Red Queen tab
	 * is open.
	 */
	private boolean scaleShows() {
		return NotebookScreen.readOnly() == null && screen.redQueen() != null && screen.redQueen().open();
	}

	/**
	 * Returns true when the first page shows the button "Export the world": in the notebook of the player.
	 */
	private boolean exportShows() {
		return NotebookScreen.readOnly() == null;
	}

	/**
	 * Returns the height of the knowledge text on the first page, with the export button under it.
	 */
	private int knowledgeHeight() {
		return KNOWLEDGE_HEIGHT + (exportShows() ? EXPORT_ROW + (screen.season().isPresent() ? SEASON_ROW : 0) : 0);
	}

	private int exportY() {
		return screen.leftBodyTop() + KNOWLEDGE_HEIGHT - 3;
	}

	private int exportWidth() {
		return 4 + 9 + 3 + screen.font().width(Component.translatable("screen.originofspawns.notebook.export")) + 5;
	}

	/**
	 * Draws the button "Export the world": the frame art, gold under the mouse, the icon, and the text.
	 */
	private void drawExport(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
		if (!exportShows()) {
			return;
		}
		int x = screen.leftX();
		int y = exportY();
		int width = exportWidth();
		boolean hover = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + EXPORT_HEIGHT;
		BookArt.nineSlice(graphics, BookArt.texture(hover ? "export/button_hover" : "export/button"), 24, 16, 4, x, y,
				width, EXPORT_HEIGHT);
		BookArt.picture(graphics, BookArt.texture("export/icon"), x + 4, y + 2, 9, 11);
		graphics.text(font, Component.translatable("screen.originofspawns.notebook.export"), x + 16, y + 4,
				hover ? BookArt.GOLD_INK : BookArt.INK, false);
		// With a season mod, the day and the season show under the button.
		screen.season().ifPresent(season -> {
			Component text = Component.translatable("screen.originofspawns.notebook.day_season", screen.today(),
					Component.translatable("season.originofspawns." + season.name()), season.mod());
			BookArt.wrapped(graphics, font, text, x, y + EXPORT_HEIGHT + 3, screen.pageWidth(), BookArt.FADED_INK, 2);
		});
	}

	/**
	 * Returns the top of the small scale: at the right end of the title line, with its value just over the body.
	 */
	private int scaleY() {
		return screen.leftBodyTop() - SCALE_BOX - 1;
	}

	private int scaleX() {
		return screen.leftX() + screen.pageWidth() - RedQueenPages.SMALL_WIDTH;
	}

	/**
	 * Draws the small scale of the Red Queen at the right end of the title line, with the value under it.
	 */
	private void drawScale(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
		int x = scaleX();
		int y = scaleY();
		if (mouseX >= x && mouseX < x + RedQueenPages.SMALL_WIDTH && mouseY >= y && mouseY < y + SCALE_BOX) {
			graphics.fill(x - 1, y - 1, x + RedQueenPages.SMALL_WIDTH + 1, y + SCALE_BOX, BookArt.HIGHLIGHT);
		}
		float meter = screen.redQueen().history().isEmpty() ? 0.0F : screen.redQueen().meter();
		RedQueenPages.drawSmall(graphics, x, y, meter);
		String value = screen.redQueen().history().isEmpty() ? "?"
				: io.github.stivengjekaj.originofspawns.notebook.RedQueenPage.signed(meter);
		graphics.text(font, value, x + (RedQueenPages.SMALL_WIDTH - font.width(value)) / 2, y + RedQueenPages.SMALL_HEIGHT + 1,
				BookArt.FADED_INK, false);
	}

	private int pageTop(Page page, int spread) {
		return page.left() ? screen.leftBodyTop() + (spread == 0 ? knowledgeHeight() : 0) : screen.contentTop();
	}

	/**
	 * Returns true if the player observed the species, or knows or saw a family of it.
	 */
	public static boolean observed(NotebookPayload.Page page) {
		return NotebookScreen.observedSpecies(page.species()) || page.families().stream()
				.anyMatch(family -> family.kind() != FamilyResult.Kind.NEUTRAL && family.knowledge() != Knowledge.NONE);
	}

	/**
	 * Returns the face of the species, or its silhouette when the player did not observe it.
	 */
	public static Identifier face(Identifier species, boolean observed) {
		return BookArt.texture("face/" + (observed ? "" : "unknown/") + species.getPath());
	}

	public static Component name(Identifier species) {
		return Component.translatable("entity." + species.getNamespace() + "." + species.getPath());
	}

	public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Font font = screen.font();
		screen.title(graphics, Component.translatable("screen.originofspawns.notebook.chapter.contents"));
		List<Page> pages = layout();
		int spread = Math.clamp(screen.contentsSpread(), 0, spreads(pages) - 1);
		if (spread == 0 && NotebookScreen.readOnly() != null) {
			BookArt.wrapped(graphics, font, Component.translatable("screen.originofspawns.notebook.read_only",
					NotebookScreen.readOnly().owner()), screen.leftX(), screen.leftBodyTop(), screen.pageWidth(), BookArt.RED_INK, 2);
		} else if (spread == 0) {
			int knowledge = screen.knowledge();
			int next = Math.max(PlayerKnowledge.slotsFor(knowledge), FirstStartScreen.data().openSlots) + 1;
			Component text = next > PlayerEvolution.PERK_SLOTS
					? Component.translatable("screen.originofspawns.notebook.player.knowledge_full", knowledge)
					: Component.translatable("screen.originofspawns.notebook.player.knowledge", knowledge,
							PlayerKnowledge.percentFor(next));
			int textWidth = screen.pageWidth();
			BookArt.wrapped(graphics, font, text, screen.leftX(), screen.leftBodyTop(), textWidth, BookArt.INK, 2);
			BookArt.line(graphics, screen.leftX(), screen.leftBodyTop() + knowledgeHeight() - 5,
					screen.leftX() + textWidth - 1, screen.leftBodyTop() + knowledgeHeight() - 5, BookArt.PENCIL);
			drawExport(graphics, font, mouseX, mouseY);
			if (scaleShows()) {
				drawScale(graphics, font, mouseX, mouseY);
			}
		}
		for (int side = 0; side < 2; side++) {
			Page page = pages.get(spread * 2 + side);
			int x = page.left() ? screen.leftX() : screen.rightX();
			int y = pageTop(page, spread);
			for (Item item : page.items()) {
				if (item.header()) {
					graphics.text(font, Component.translatable("screen.originofspawns.notebook.group." + item.group()), x,
							y + 3, BookArt.FADED_INK, false);
					y += HEADER_HEIGHT;
					continue;
				}
				NotebookPayload.Page species = screen.pages().get(item.page());
				boolean observed = observed(species);
				if (observed && mouseX >= x && mouseX < x + screen.pageWidth() && mouseY >= y && mouseY < y + ENTRY_HEIGHT - 1) {
					graphics.fill(x - 2, y, x + screen.pageWidth(), y + ENTRY_HEIGHT - 1, BookArt.HIGHLIGHT);
				}
				Identifier face = face(species.species(), observed);
				if (BookArt.exists(face)) {
					BookArt.icon(graphics, face, x + 4, y, 16);
				} else {
					graphics.outline(x + 4, y, 16, 16, BookArt.PENCIL);
				}
				Component name = observed ? name(species.species()) : Component.literal("???");
				if (observed && !species.extinct().isEmpty()) {
					name = Component.translatable("screen.originofspawns.notebook.extinct_mark", name);
				}
				graphics.text(font, name, x + 24, y + 5, observed ? BookArt.INK : BookArt.PENCIL, false);
				y += ENTRY_HEIGHT;
			}
		}
	}
}
