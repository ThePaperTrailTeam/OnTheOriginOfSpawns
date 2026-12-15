package io.github.stivengjekaj.originofspawns.client.screen.book;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.MobInfo;
import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.notebook.PedigreePages;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;

/**
 * The Pedigree tab of the Breeding chapter: the lines of the player on the left page, and the tree of 3 generations
 * of the selected line on the right page.
 */
public class PedigreeView {
	private static final String KEYS = "screen.originofspawns.notebook.pedigree.";
	private static final int ENTRY_HEIGHT = 20;
	private static final int FACE = 16;
	private static final int ROW_STEP = 20;
	/** The x of each node in the tree, as a part of the width, and its row: the mob, the parents, the grandparents. */
	private static final float[] NODE_X = {0.5F, 0.25F, 0.75F, 0.125F, 0.375F, 0.625F, 0.875F};
	private static final int[] NODE_ROW = {0, 1, 1, 2, 2, 2, 2};

	private static int selected;
	private static int node;
	private static Identifier trait;

	private final NotebookScreen screen;

	public PedigreeView(NotebookScreen screen) {
		this.screen = screen;
	}

	/**
	 * Selects a line and a node of its tree. A test uses it.
	 */
	public static void select(int line, int treeNode) {
		selected = line;
		node = treeNode;
		trait = null;
	}

	private List<PedigreePages.Line> lines() {
		return screen.pedigree().lines();
	}

	/**
	 * Returns the y of an entry of the list. The shared lines come under the header "From the Royal Society".
	 */
	private int entryY(int index) {
		List<PedigreePages.Line> lines = lines();
		int y = screen.leftBodyTop() + index * ENTRY_HEIGHT;
		for (int i = 0; i <= index && i < lines.size(); i++) {
			if (lines.get(i).breeder().isPresent()) {
				return y + SHARED_HEADER;
			}
		}
		return y;
	}

	private static final int SHARED_HEADER = 12;

	private Optional<PedigreePages.Line> line() {
		List<PedigreePages.Line> lines = lines();
		return lines.isEmpty() ? Optional.empty() : Optional.of(lines.get(Math.clamp(selected, 0, lines.size() - 1)));
	}

	/**
	 * Returns the trait that the tree shows: the chosen gene, or the gene of the named mob with the most carriers.
	 */
	public static Identifier trait(PedigreePages.Line line) {
		List<Identifier> genes = line.tree().getFirst().map(PedigreePages.Node::genes).orElse(List.of());
		if (trait != null && genes.contains(trait)) {
			return trait;
		}
		Identifier best = null;
		long most = -1L;
		for (Identifier gene : genes) {
			long carriers = line.tree().stream().filter(one -> one.isPresent() && one.get().genes().contains(gene)).count();
			if (carriers > most) {
				most = carriers;
				best = gene;
			}
		}
		return best;
	}

	/**
	 * Returns the carriers of the trait in each row of the tree, oldest row first: the number that carry it and the
	 * number of known mobs.
	 */
	public static Map<Integer, int[]> shares(PedigreePages.Line line, Identifier gene) {
		Map<Integer, int[]> shares = new LinkedHashMap<>();
		for (int row = 2; row >= 0; row--) {
			int carry = 0;
			int known = 0;
			for (int i = 0; i < NODE_ROW.length; i++) {
				if (NODE_ROW[i] == row && line.tree().get(i).isPresent()) {
					known++;
					if (gene != null && line.tree().get(i).get().genes().contains(gene)) {
						carry++;
					}
				}
			}
			if (known > 0) {
				shares.put(line.generation() - row, new int[] {carry, known});
			}
		}
		return shares;
	}

	/**
	 * Returns the key of the pencil note: rising, steady, or falling, by the share of the trait from the oldest row to
	 * the newest.
	 */
	public static String note(Map<Integer, int[]> shares) {
		List<int[]> rows = new ArrayList<>(shares.values());
		if (rows.size() < 2) {
			return "steady";
		}
		float first = (float) rows.getFirst()[0] / rows.getFirst()[1];
		float last = (float) rows.getLast()[0] / rows.getLast()[1];
		return last > first ? "rising" : last < first ? "falling" : "steady";
	}

	public void init() {
		List<PedigreePages.Line> lines = lines();
		for (int i = 0; i < lines.size(); i++) {
			int index = i;
			screen.hit(screen.leftX(), entryY(i), screen.pageWidth(), ENTRY_HEIGHT - 1, null, ignored -> {
				if (index != selected) {
					screen.turnPage();
				}
				select(index, 0);
				screen.rebuild();
			});
		}
		line().ifPresent(line -> {
			Identifier gene = trait(line);
			int x = screen.rightX();
			int top = screen.contentTop() + 22;
			if (gene != null) {
				screen.add(Button.builder(Component.translatable(KEYS + "trait", MobInfo.geneName(gene)), ignored -> {
					List<Identifier> genes = line.tree().getFirst().map(PedigreePages.Node::genes).orElse(List.of());
					trait = genes.get((genes.indexOf(gene) + 1) % genes.size());
					screen.rebuild();
				}).bounds(x, top, screen.pageWidth(), 12).build());
			}
			for (int i = 0; i < NODE_X.length; i++) {
				if (line.tree().get(i).isPresent()) {
					int index = i;
					screen.hit(nodeX(i) - FACE / 2, nodeY(i), FACE, FACE, null, ignored -> {
						node = index;
						screen.rebuild();
					});
				}
			}
		});
	}

	private int treeTop() {
		return screen.contentTop() + 38;
	}

	private int nodeX(int index) {
		return screen.rightX() + Math.round(NODE_X[index] * screen.pageWidth());
	}

	private int nodeY(int index) {
		return treeTop() + NODE_ROW[index] * ROW_STEP;
	}

	public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Font font = screen.font();
		screen.title(graphics, Component.translatable(KEYS + "title"));
		List<PedigreePages.Line> lines = lines();
		int x = screen.leftX();
		int y = screen.leftBodyTop();
		if (lines.isEmpty()) {
			BookArt.wrapped(graphics, font, Component.translatable(KEYS + "empty"), x, y, screen.pageWidth(), BookArt.PENCIL, 6);
			return;
		}
		for (int i = 0; i < lines.size(); i++) {
			PedigreePages.Line line = lines.get(i);
			int rowY = entryY(i);
			if (line.breeder().isPresent() && (i == 0 || lines.get(i - 1).breeder().isEmpty())) {
				BookArt.line(graphics, x, rowY - SHARED_HEADER - 1, x + screen.pageWidth(), rowY - SHARED_HEADER - 1,
						BookArt.FADED_INK);
				graphics.text(font, Component.translatable(KEYS + "shared"), x, rowY - SHARED_HEADER + 1, BookArt.FADED_INK,
						false);
			}
			face(graphics, line.species(), x, rowY, false, false);
			int color = i == selected ? BookArt.INK : BookArt.FADED_INK;
			String title = line.breeder().map(breeder -> Component.translatable(KEYS + "by", line.name(), breeder).getString())
					.orElse(line.name());
			graphics.text(font, BookArt.fit(font, title, screen.pageWidth() - 30), x + 20, rowY, color, false);
			graphics.text(font, Component.translatable(KEYS + "entry", speciesName(line.species()), line.generation()), x + 20,
					rowY + 9, BookArt.FADED_INK, false);
			if (i == selected) {
				graphics.text(font, ">", x + screen.pageWidth() - 6, rowY, BookArt.INK, false);
			}
		}
		PedigreePages.Line line = line().orElseThrow();
		int rx = screen.rightX();
		int ry = screen.contentTop();
		graphics.text(font, BookArt.fit(font, Component.translatable(KEYS + "line", line.name()).getString(),
				screen.pageWidth()), rx, ry, BookArt.INK, false);
		graphics.text(font, Component.translatable(KEYS + "species_generation", speciesName(line.species()),
				line.generation()), rx, ry + 10, BookArt.FADED_INK, false);
		Identifier gene = trait(line);
		for (int i = 1; i < NODE_X.length; i++) {
			int parent = (i - 1) / 2;
			if (line.tree().get(i).isPresent()) {
				BookArt.line(graphics, nodeX(parent), nodeY(parent) + FACE, nodeX(i), nodeY(i), BookArt.FADED_INK);
			}
		}
		for (int i = 0; i < NODE_X.length; i++) {
			Optional<PedigreePages.Node> one = line.tree().get(i);
			if (one.isEmpty()) {
				continue;
			}
			int fx = nodeX(i) - FACE / 2;
			int fy = nodeY(i);
			if (gene != null && one.get().genes().contains(gene)) {
				BookArt.frame(graphics, fx - 2, fy - 2, FACE + 4, FACE + 4, BookArt.GOLD_INK);
			}
			if (i == node) {
				graphics.fill(fx - 1, fy - 1, fx + FACE + 1, fy + FACE + 1, BookArt.HIGHLIGHT);
			}
			face(graphics, one.get().species(), fx, fy, one.get().dead(), one.get().generation() == 0);
			graphics.text(font, String.valueOf(one.get().generation()), fx + FACE - 3, fy + FACE - 6, BookArt.INK, false);
		}
		int ly = treeTop() + 2 * ROW_STEP + FACE + 4;
		Map<Integer, int[]> shares = shares(line, gene);
		for (Map.Entry<Integer, int[]> entry : shares.entrySet()) {
			int[] share = entry.getValue();
			Component text = share[1] == 1 && entry.getKey() == line.generation()
					? Component.translatable(KEYS + (share[0] > 0 ? "share.self" : "share.none"), entry.getKey())
					: share[0] == 0 ? Component.translatable(KEYS + "share.none", entry.getKey())
					: Component.translatable(KEYS + "share", entry.getKey(), share[0], share[1]);
			graphics.text(font, text, rx, ly, BookArt.FADED_INK, false);
			ly += 9;
		}
		Optional<PedigreePages.Node> shown = line.tree().get(Math.clamp(node, 0, NODE_X.length - 1));
		if (shown.isPresent()) {
			Component name = node == 0 ? Component.literal(line.name()) : Component.translatable(shown.get().generation() == 0
					? KEYS + "wild_parent" : KEYS + "entry", speciesName(shown.get().species()), shown.get().generation());
			graphics.text(font, BookArt.fit(font, Component.translatable(KEYS + "genes_of", name).getString(),
					screen.pageWidth()), rx, ly + 2, BookArt.INK, false);
			List<Component> names = shown.get().genes().stream().map(MobInfo::geneName).toList();
			Component list = names.isEmpty() ? Component.literal("-") : Component.literal(String.join(", ",
					names.stream().map(Component::getString).toList()));
			ly = BookArt.wrapped(graphics, font, list, rx, ly + 12, screen.pageWidth(), BookArt.FADED_INK, 2) - 2;
		}
		BookArt.wrapped(graphics, font, Component.translatable(KEYS + "note." + note(shares)), rx, ly + 2,
				screen.pageWidth(), BookArt.PENCIL, Math.max(1, (screen.contentBottom() - ly - 2) / (font.lineHeight + 1)));
	}

	private static Component speciesName(Identifier species) {
		return BuiltInRegistries.ENTITY_TYPE.getOptional(species).map(type -> type.getDescription())
				.orElse(Component.literal(species.getPath()));
	}

	/**
	 * Draws the face of a species: its spawn egg. A dead mob is gray with a cross. A mob from the pool is in pencil.
	 */
	private static void face(GuiGraphicsExtractor graphics, Identifier species, int x, int y, boolean dead, boolean wild) {
		ItemStack egg = BuiltInRegistries.ENTITY_TYPE.getOptional(species).flatMap(SpawnEggItem::byId)
				.map(holder -> new ItemStack(holder.value())).orElse(new ItemStack(Items.EGG));
		graphics.item(egg, x, y);
		if (dead || wild) {
			graphics.fill(x, y, x + FACE, y + FACE, dead ? 0x90808080 : 0x60E8DCC0);
		}
		if (dead) {
			BookArt.line(graphics, x + 3, y + 3, x + FACE - 4, y + FACE - 4, BookArt.RED_INK);
			BookArt.line(graphics, x + FACE - 4, y + 3, x + 3, y + FACE - 4, BookArt.RED_INK);
		}
	}
}
