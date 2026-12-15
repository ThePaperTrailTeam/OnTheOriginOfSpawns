package io.github.stivengjekaj.originofspawns.client.screen.book;

import java.util.ArrayList;
import java.util.List;

import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.evolution.MobInfo;
import io.github.stivengjekaj.originofspawns.notebook.WorldPages;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;

/**
 * The Arms races tab of the World chapter: the active races and the races of the last 30 days on the left page, and
 * the selected race with its lead chart on the right page.
 */
public class ArmsRacePages {
	private static final String KEYS = WorldPages.KEYS + "arms_races.";
	private static final int LINE_HEIGHT = 12;
	private static final int FACE = 16;
	private static final int CHART_HEIGHT = 40;
	private static final int CHART_DAYS = 30;
	/** The lead from -5 to 5 is even. */
	private static final int EVEN = 5;
	/** A short name over 8 letters is cut, with a period at the end. */
	private static final int SHORT = 8;

	private static int selected;

	private final NotebookScreen screen;

	public ArmsRacePages(NotebookScreen screen) {
		this.screen = screen;
	}

	/**
	 * Returns the races in the order of the page: the active races, then the ended races.
	 */
	public List<WorldPages.Race> races() {
		List<WorldPages.Race> all = new ArrayList<>(screen.world().races().stream().filter(WorldPages.Race::active).toList());
		all.addAll(screen.world().races().stream().filter(race -> !race.active()).toList());
		return all;
	}

	public void init() {
		List<WorldPages.Race> races = races();
		selected = Math.clamp(selected, 0, Math.max(0, races.size() - 1));
		for (int i = 0; i < races.size(); i++) {
			int index = i;
			screen.hit(screen.leftX(), rowY(races, i), screen.pageWidth(), LINE_HEIGHT - 1, null, ignored -> {
				if (index != selected) {
					screen.turnPage();
				}
				selected = index;
				screen.rebuild();
			});
		}
	}

	private int rowY(List<WorldPages.Race> races, int index) {
		long active = races.stream().filter(WorldPages.Race::active).count();
		int top = screen.leftBodyTop() + 12;
		return top + index * LINE_HEIGHT + (index >= active ? 14 : 0);
	}

	public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Font font = screen.font();
		screen.title(graphics, Component.translatable(KEYS + "title"));
		List<WorldPages.Race> races = races();
		int x = screen.leftX();
		long active = races.stream().filter(WorldPages.Race::active).count();
		if (races.isEmpty()) {
			BookArt.wrapped(graphics, font, Component.translatable(KEYS + "empty"), x, screen.leftBodyTop(), screen.pageWidth(),
					BookArt.PENCIL, 6);
		} else {
			if (active > 0) {
				graphics.text(font, Component.translatable(KEYS + "now"), x, screen.leftBodyTop(), BookArt.FADED_INK, false);
			}
			if (active < races.size()) {
				graphics.text(font, Component.translatable(KEYS + "ended"), x, rowY(races, (int) active) - 12,
						BookArt.FADED_INK, false);
			}
			for (int i = 0; i < races.size(); i++) {
				WorldPages.Race race = races.get(i);
				int y = rowY(races, i);
				int color = i == selected ? BookArt.INK : BookArt.FADED_INK;
				graphics.text(font, Component.translatable(KEYS + "short", shortName(race.killer()), shortName(race.prey())),
						x, y + 2, color, false);
				if (i == selected) {
					graphics.text(font, ">", x + screen.pageWidth() - 6, y + 2, BookArt.INK, false);
				}
			}
		}
		int unseen = screen.world().unseenRaces();
		if (unseen > 0) {
			BookArt.wrapped(graphics, font, unseen == 1 ? Component.translatable(KEYS + "unseen.one")
					: Component.translatable(KEYS + "unseen", unseen), x, screen.contentBottom() - 30, screen.pageWidth(),
					BookArt.PENCIL, 4);
		}
		if (!races.isEmpty()) {
			drawRace(graphics, font, races.get(selected));
		}
	}

	private void drawRace(GuiGraphicsExtractor graphics, Font font, WorldPages.Race race) {
		int rx = screen.rightX();
		int width = screen.pageWidth();
		int y = screen.contentTop();
		Component killers = Extinction.plural(race.killer());
		Component preys = Extinction.plural(race.prey());
		graphics.text(font, BookArt.fit(font, capital(Component.translatable(KEYS + "versus", killers, preys).getString()),
				width), rx, y, BookArt.INK, false);
		y += 10;
		Component place = race.active() ? Component.translatable(KEYS + "place_day", Extinction.biomes(race.category()),
				race.start()) : Component.translatable(KEYS + "ended_day", Extinction.biomes(race.category()), race.start(),
				race.end());
		graphics.text(font, BookArt.fit(font, place.getString(), width), rx, y, BookArt.FADED_INK, false);
		y += 12;
		face(graphics, race.killer(), rx + 8, y);
		BookArt.picture(graphics, BookArt.VERSUS, rx + width / 2 - 8, y + 3, 17, 9);
		face(graphics, race.prey(), rx + width - 8 - FACE, y);
		y += FACE + 4;
		graphics.text(font, Component.translatable(KEYS + "kills", race.kills()), rx, y, BookArt.INK, false);
		y += 12;
		drawChart(graphics, race, rx, y, width);
		y += CHART_HEIGHT + 4;
		int lead = race.lead();
		Component leadText = Math.abs(lead) <= EVEN ? Component.translatable(KEYS + "lead.even")
				: lead > 0 ? Component.translatable(KEYS + "lead.killer", killers, lead)
				: Component.translatable(KEYS + "lead.prey", preys, -lead);
		y = BookArt.wrapped(graphics, font, leadText, rx, y, width, BookArt.INK, 2) + 2;
		y = BookArt.wrapped(graphics, font, genes(capital(killers.getString()), race.killerGenes()), rx, y, width,
				BookArt.FADED_INK, 2) + 2;
		Component prey = race.preyGenes().isEmpty()
				? Component.translatable(KEYS + "no_counter", capital(preys.getString()))
				: genes(capital(preys.getString()), race.preyGenes());
		y = BookArt.wrapped(graphics, font, prey, rx, y, width, BookArt.FADED_INK, 2) + 4;
		String note = !race.active() ? "ended" : Math.abs(lead) <= EVEN ? "even" : lead > 0 ? "killer" : "prey";
		BookArt.wrapped(graphics, font, Component.translatable(KEYS + "note." + note), rx, y, width, BookArt.PENCIL, 2);
	}

	/**
	 * Draws the lead of the last 30 days: a middle line at 0, the line up when the killer leads, and down when the prey
	 * leads.
	 */
	private static void drawChart(GuiGraphicsExtractor graphics, WorldPages.Race race, int x, int y, int width) {
		BookArt.nineSlice(graphics, BookArt.PLATE, BookArt.PLATE_SIZE, BookArt.PLATE_SIZE, BookArt.PLATE_BORDER, x, y, width,
				CHART_HEIGHT);
		int middle = y + CHART_HEIGHT / 2;
		BookArt.line(graphics, x + 1, middle, x + width - 2, middle, BookArt.PENCIL);
		List<Integer> leads = race.leads().subList(Math.max(0, race.leads().size() - CHART_DAYS), race.leads().size());
		int lastX = -1;
		int lastY = 0;
		for (int i = 0; i < leads.size(); i++) {
			int px = x + 2 + (leads.size() == 1 ? 0 : i * (width - 5) / (leads.size() - 1));
			int py = middle - leads.get(i) * (CHART_HEIGHT / 2 - 2) / 100;
			if (lastX >= 0) {
				BookArt.line(graphics, lastX, lastY, px, py, BookArt.INK);
			}
			lastX = px;
			lastY = py;
		}
	}

	private static Component genes(String side, List<Identifier> genes) {
		var known = NotebookScreen.knownGenes();
		List<String> names = genes.stream().map(gene -> known.contains(gene) ? MobInfo.geneName(gene).getString() : "???")
				.toList();
		return Component.translatable(KEYS + "genes", side, String.join(", ", names));
	}

	private static void face(GuiGraphicsExtractor graphics, Identifier species, int x, int y) {
		ItemStack egg = BuiltInRegistries.ENTITY_TYPE.getOptional(species).flatMap(SpawnEggItem::byId)
				.map(holder -> new ItemStack(holder.value())).orElse(new ItemStack(Items.EGG));
		graphics.item(egg, x, y);
	}

	/**
	 * Returns the short name of a species: its plural name, cut after 8 letters with a period.
	 */
	static String shortName(Identifier species) {
		String name = capital(Extinction.plural(species).getString());
		return name.length() > SHORT ? name.substring(0, SHORT - 2) + "." : name;
	}

	private static String capital(String text) {
		return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
	}
}
