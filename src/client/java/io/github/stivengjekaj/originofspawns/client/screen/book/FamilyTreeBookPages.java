package io.github.stivengjekaj.originofspawns.client.screen.book;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.notebook.FamilyTreePages;
import io.github.stivengjekaj.originofspawns.notebook.WorldPages;
import io.github.stivengjekaj.originofspawns.player.Offspring;
import io.github.stivengjekaj.originofspawns.player.PlayerLineages;
import io.github.stivengjekaj.originofspawns.player.PlayerNames;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * The Family Tree tab of the Breeding chapter: the generations of a lineage of the player on the left page, joined by
 * an ink line, and the selected generation on the right page.
 */
public class FamilyTreeBookPages {
	private static final String KEYS = WorldPages.KEYS + "family_tree.";
	private static final int LINE = 10;
	private static final int FACE = BookArt.PORTRAIT_SIZE;
	/** The head goes inside the portrait frame, 2 pixels from its edge. */
	private static final int HEAD = 16;

	private static int lineIndex = -1;
	private static int generation = -1;

	private final NotebookScreen screen;

	public FamilyTreeBookPages(NotebookScreen screen) {
		this.screen = screen;
	}

	/**
	 * Selects a generation of the lineage of now. A test uses it.
	 */
	public static void select(int index) {
		lineIndex = -1;
		generation = index;
	}

	private FamilyTreePages tree() {
		return screen.familyTree();
	}

	/**
	 * Returns the shown lineage: the lineage of now when the player did not pick an older one.
	 */
	private int lineIndex() {
		int size = tree().lines().size();
		return lineIndex < 0 || lineIndex >= size ? size - 1 : lineIndex;
	}

	private PlayerLineages.Line line() {
		return tree().lines().get(lineIndex());
	}

	private int generation(PlayerLineages.Line line) {
		return generation < 0 || generation >= line.generations().size() ? line.generations().size() - 1 : generation;
	}

	private int listTop() {
		return screen.leftBodyTop() + 16;
	}

	private int listBottom() {
		return screen.contentBottom() - 12;
	}

	/**
	 * One line under the name of a generation, and if it names a perk that came from a mutation.
	 */
	private record Under(String text, boolean mutation) {
	}

	/**
	 * Returns the lines under the name of a generation: one for each perk that went on, or one for "living" or "No
	 * perks".
	 */
	private static List<Under> under(PlayerLineages.Line line, int index) {
		PlayerLineages.Generation one = line.generations().get(index);
		if (one.living()) {
			return List.of(new Under(Component.translatable(KEYS + "living").getString(), false));
		}
		if (one.passed().isEmpty()) {
			return List.of(new Under(Component.translatable(KEYS + "no_perks").getString(), false));
		}
		List<Identifier> mutations = nextMutations(line, index);
		return one.passed().stream().map(perk -> new Under(Component.translatable(PlayerNames.perkKey(perk)).getString(),
				mutations.contains(perk))).toList();
	}

	/**
	 * Draws a perk name in the width, with the mutation mark after it when the perk came from a mutation.
	 */
	private static void perkText(GuiGraphicsExtractor graphics, Font font, String text, boolean mutation, int x, int y,
			int width, int color) {
		int room = mutation ? width - BookArt.MUTATION_SIZE - 3 : width;
		String shown = BookArt.fit(font, text, room);
		graphics.text(font, shown, x, y, color, false);
		if (mutation) {
			BookArt.picture(graphics, BookArt.MUTATION, x + font.width(shown) + 2, y + 1, BookArt.MUTATION_SIZE,
					BookArt.MUTATION_SIZE);
		}
	}

	/**
	 * Returns the height of the row of a generation: the name, one line for each perk under it, and a gap. A row is
	 * never lower than the face.
	 */
	private static int rowHeight(PlayerLineages.Line line, int index) {
		return Math.max(FACE + 2, LINE * (1 + under(line, index).size())) + 4;
	}

	/**
	 * Returns the index of the first shown generation: the last generations that fit, and always the selected one.
	 */
	private int firstShown(PlayerLineages.Line line) {
		int selected = generation(line);
		int space = listBottom() - listTop();
		int first = line.generations().size();
		int used = 0;
		while (first > 0 && used + rowHeight(line, first - 1) <= space) {
			first--;
			used += rowHeight(line, first);
		}
		first = Math.min(first, line.generations().size() - 1);
		if (selected < first) {
			first = selected;
		}
		return Math.max(0, first);
	}

	/**
	 * Returns the index after the last shown generation.
	 */
	private int lastShown(PlayerLineages.Line line, int first) {
		int y = listTop();
		int last = first;
		while (last < line.generations().size() && (last == first || y + rowHeight(line, last) <= listBottom())) {
			y += rowHeight(line, last);
			last++;
		}
		return last;
	}

	private int rowTop(PlayerLineages.Line line, int first, int index) {
		int y = listTop();
		for (int i = first; i < index; i++) {
			y += rowHeight(line, i);
		}
		return y;
	}

	public void init() {
		if (tree().lines().isEmpty()) {
			return;
		}
		PlayerLineages.Line line = line();
		int first = firstShown(line);
		int last = lastShown(line, first);
		for (int i = first; i < last; i++) {
			int index = i;
			screen.hit(screen.leftX(), rowTop(line, first, i), screen.pageWidth(), rowHeight(line, i) - 2, null,
					ignored -> {
						if (index != generation(line)) {
							screen.turnPage();
						}
						generation = index;
						screen.rebuild();
					});
		}
		if (tree().lines().size() > 1) {
			int y = screen.contentBottom() - 9;
			screen.hit(screen.leftX(), y, 10, 10, null, ignored -> pickLine(lineIndex() - 1));
			screen.hit(screen.leftX() + screen.pageWidth() - 10, y, 10, 10, null, ignored -> pickLine(lineIndex() + 1));
		}
	}

	private void pickLine(int index) {
		int next = Math.clamp(index, 0, tree().lines().size() - 1);
		if (next != lineIndex()) {
			lineIndex = next;
			generation = -1;
			screen.turnPage();
		}
		screen.rebuild();
	}

	/**
	 * Returns the name of a generation: "Alex", "Alex II", or "Alex (lineage 2) II".
	 */
	private Component name(PlayerLineages.Line line, PlayerLineages.Generation one) {
		return Offspring.name(tree().name(), line.number(), one.number());
	}

	public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Font font = screen.font();
		screen.title(graphics, Component.translatable(KEYS + "title"));
		if (tree().lines().isEmpty()) {
			return;
		}
		PlayerLineages.Line line = line();
		int x = screen.leftX();
		int width = screen.pageWidth();
		int y = screen.leftBodyTop();
		graphics.text(font, Component.translatable(KEYS + "lineage", line.number()), x, y, BookArt.INK, false);
		BookArt.line(graphics, x, y + 11, x + width - 1, y + 11, BookArt.PENCIL);
		int first = firstShown(line);
		int last = lastShown(line, first);
		int selected = generation(line);
		for (int i = first; i < last; i++) {
			PlayerLineages.Generation one = line.generations().get(i);
			int row = rowTop(line, first, i);
			int height = rowHeight(line, i);
			if (mouseX >= x && mouseX < x + width && mouseY >= row && mouseY < row + height - 2) {
				graphics.fill(x - 2, row - 1, x + width, row + height - 3, BookArt.HIGHLIGHT);
			}
			// The ink line joins this generation to the next. Its art is 3 pixels wide, and it tiles down.
			if (i + 1 < last) {
				BookArt.tile(graphics, BookArt.TREE_LINE, 3, 9, 0, 0, 3, 9, x + FACE / 2 - 1, row + FACE, 3,
						height - FACE);
			}
			BookArt.picture(graphics, BookArt.PORTRAIT, x, row, FACE, FACE);
			var player = Minecraft.getInstance().player;
			if (player != null) {
				PlayerFaceExtractor.extractRenderState(graphics, player.getSkin(), x + 2, row + 2, HEAD);
			}
			int color = i == selected ? BookArt.INK : BookArt.FADED_INK;
			graphics.text(font, BookArt.fit(font, name(line, one).getString(), width - FACE - 12), x + FACE + 4, row,
					color, false);
			int lineY = row + LINE;
			for (Under text : under(line, i)) {
				perkText(graphics, font, text.text(), text.mutation(), x + FACE + 4, lineY, width - FACE - 4, BookArt.PENCIL);
				lineY += LINE;
			}
			if (i == selected) {
				graphics.text(font, ">", x + width - 6, row, BookArt.INK, false);
			}
		}
		if (tree().lines().size() > 1) {
			int bottom = screen.contentBottom() - 9;
			Component pages = Component.translatable(KEYS + "lineage", line.number());
			graphics.text(font, "<", x + 2, bottom, lineIndex() > 0 ? BookArt.INK : BookArt.PENCIL, false);
			graphics.text(font, pages, x + (width - font.width(pages)) / 2, bottom, BookArt.FADED_INK, false);
			graphics.text(font, ">", x + width - 8, bottom, lineIndex() + 1 < tree().lines().size() ? BookArt.INK
					: BookArt.PENCIL, false);
		}
		drawGeneration(graphics, font, line, selected);
	}

	private static List<Identifier> nextMutations(PlayerLineages.Line line, int index) {
		return index + 1 < line.generations().size() ? line.generations().get(index + 1).mutations() : List.of();
	}

	private void drawGeneration(GuiGraphicsExtractor graphics, Font font, PlayerLineages.Line line, int index) {
		PlayerLineages.Generation one = line.generations().get(index);
		boolean living = one.living() && index == line.generations().size() - 1;
		int x = screen.rightX();
		int width = screen.pageWidth();
		int y = screen.contentTop() + 2;
		graphics.text(font, BookArt.fit(font, name(line, one).getString(), width), x, y, BookArt.INK, false);
		y += 11;
		Component days = living ? Component.translatable(KEYS + "days_living", one.born())
				: Component.translatable(KEYS + "days", one.born(), one.died());
		graphics.text(font, days, x, y, BookArt.FADED_INK, false);
		y += 11;
		Optional<Identifier> inherited = living ? tree().inheritedNow() : one.inherited();
		int tier = living ? tree().tierNow() : one.tier();
		family(inherited).ifPresent(family -> graphics.text(font, BookArt.fit(font, Component.translatable(KEYS
				+ "family", family, tier).getString(), width), x, screen.contentTop() + 24, BookArt.FADED_INK, false));
		y += inherited.isPresent() ? 11 : 0;
		BookArt.line(graphics, x, y, x + width - 1, y, BookArt.PENCIL);
		y += 4;
		graphics.text(font, Component.translatable(KEYS + (living ? "perks_now" : "perks_at_death")), x, y, BookArt.INK,
				false);
		y += 10;
		List<Identifier> perks = living ? tree().perksNow() : one.perks();
		if (perks.isEmpty()) {
			graphics.text(font, Component.translatable(KEYS + "no_perks"), x + 4, y, BookArt.FADED_INK, false);
			y += 10;
		}
		for (Identifier perk : perks) {
			perkText(graphics, font, Component.translatable(PlayerNames.perkKey(perk)).getString(),
					one.mutations().contains(perk), x + 4, y, width - 4, BookArt.FADED_INK);
			y += 10;
		}
		if (perks.stream().anyMatch(one.mutations()::contains)) {
			// The legend: the mark, then "a mutation".
			BookArt.picture(graphics, BookArt.MUTATION, x, y + 1, BookArt.MUTATION_SIZE, BookArt.MUTATION_SIZE);
			graphics.text(font, Component.translatable(KEYS + "mutation"), x + BookArt.MUTATION_SIZE + 3, y,
					BookArt.PENCIL, false);
			y += 10;
		}
		y += 2;
		if (!living) {
			BookArt.line(graphics, x, y, x + width - 1, y, BookArt.PENCIL);
			y += 4;
			graphics.text(font, Component.translatable(KEYS + "cause"), x, y, BookArt.INK, false);
			y += 10;
			y = BookArt.wrapped(graphics, font, cause(one), x, y, width, BookArt.FADED_INK, 2) + 2;
		}
		boolean last = line.ended() && index == line.generations().size() - 1;
		if (last) {
			graphics.text(font, Component.translatable(KEYS + "lineage_ended"), x, y, BookArt.RED_INK, false);
			y += 11;
		}
		String note = living ? "living" : last ? "last" : one.number() == 1 ? "first" : "middle";
		int lines = Math.clamp((screen.contentBottom() - y + 1) / (font.lineHeight + 1), 0, 3);
		BookArt.wrapped(graphics, font, Component.translatable(KEYS + "note." + note), x, y, width, BookArt.PENCIL, lines);
	}

	/**
	 * Returns the cause of death: "Slain by a zombie of the Stalker family." when the killer had a family, or the
	 * vanilla death message.
	 */
	private static Component cause(PlayerLineages.Generation one) {
		if (one.killer().isPresent() && one.killerFamily().isPresent()) {
			String mob = BuiltInRegistries.ENTITY_TYPE.getOptional(one.killer().get())
					.map(type -> type.getDescription().getString().toLowerCase(Locale.ROOT)).orElse("?");
			String article = !mob.isEmpty() && "aeiou".indexOf(mob.charAt(0)) >= 0 ? "an " : "a ";
			return Component.translatable(KEYS + "cause.mob", article + mob,
					Component.translatable(one.killerFamily().get()));
		}
		return Component.literal(one.death().orElse("?"));
	}

	/**
	 * Returns the name of the family of the inherited gene.
	 */
	private static Optional<Component> family(Optional<Identifier> inherited) {
		var player = Minecraft.getInstance().player;
		if (inherited.isEmpty() || player == null) {
			return Optional.empty();
		}
		var gene = player.registryAccess().lookupOrThrow(ModRegistries.INHERITED_GENE).getValue(inherited.get());
		return gene == null ? Optional.empty()
				: Optional.of(Component.translatable(PlayerNames.familyKey(gene.family().identifier())));
	}
}
