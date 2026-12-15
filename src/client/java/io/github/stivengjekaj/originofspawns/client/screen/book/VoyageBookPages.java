package io.github.stivengjekaj.originofspawns.client.screen.book;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.FeatherColor;
import io.github.stivengjekaj.originofspawns.galapagos.IsleShape;
import io.github.stivengjekaj.originofspawns.notebook.VoyagePages;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * The two tabs of the Voyage chapter. The Galapagos tab lists the isles that the player stood on, and shows the map
 * and the finches of one isle. The Finches tab shows the 6 beaks and the plate of their heads.
 */
public class VoyageBookPages {
	public static final String KEYS = "screen.originofspawns.notebook.";
	private static final int LINE_HEIGHT = 10;
	/** A head on the plate is 64 x 40 pixels. */
	public static final int HEAD_WIDTH = 64;
	public static final int HEAD_HEIGHT = 40;
	private static final int HEAD_GAP = 8;
	private static final int NAME_HEIGHT = 9;
	/** The map has 1 pixel for each 2 blocks. */
	private static final int MAP_SCALE = 2;
	private static final int MAP_WIDTH = 64;
	private static final int MAP_HEIGHT = 40;

	private static int selectedIsle;
	private static Beak selectedBeak = Beak.GROUND;
	private static final Map<String, boolean[][]> MAPS = new HashMap<>();

	private final NotebookScreen screen;

	public VoyageBookPages(NotebookScreen screen) {
		this.screen = screen;
	}

	private VoyagePages pages() {
		VoyagePages pages = screen.voyage();
		return pages == null ? VoyagePages.EMPTY : pages;
	}

	/**
	 * Returns the head drawing of the beak, or the empty head when the player did not see the beak.
	 */
	public static Identifier head(Beak beak, boolean seen) {
		return OriginOfSpawns.id("textures/gui/notebook/finch/" + (seen ? beak.getSerializedName() : "empty") + ".png");
	}

	public static Component finchName(Beak beak) {
		return Component.translatable("finch.originofspawns." + beak.getSerializedName());
	}

	/**
	 * Returns the name of an isle, for example "Rock isle 1".
	 */
	public static Component isleName(VoyagePages.IsleView view) {
		String kind = view.isle().kind().getSerializedName();
		return view.isle().kind() == io.github.stivengjekaj.originofspawns.galapagos.IsleKind.MAIN
				? Component.translatable(KEYS + "galapagos.isle.main")
				: Component.translatable(KEYS + "galapagos.isle." + kind, view.isle().index());
	}

	/**
	 * Returns the isles by their groups, in the order of the pages.
	 */
	private Map<String, List<Integer>> groups() {
		Map<String, List<Integer>> groups = new LinkedHashMap<>();
		List<VoyagePages.IsleView> isles = pages().isles();
		for (int i = 0; i < isles.size(); i++) {
			var isle = isles.get(i).isle();
			groups.computeIfAbsent(isle.groupX() + "," + isle.groupZ(), key -> new ArrayList<>()).add(i);
		}
		return groups;
	}

	// The Galapagos tab.

	public void initGalapagos() {
		List<VoyagePages.IsleView> isles = pages().isles();
		if (selectedIsle >= isles.size()) {
			selectedIsle = 0;
		}
		int y = screen.leftBodyTop() + 12;
		for (List<Integer> group : groups().values()) {
			y += LINE_HEIGHT;
			for (int index : group) {
				int isle = index;
				screen.hit(screen.leftX(), y, screen.pageWidth(), LINE_HEIGHT - 1, null, button -> {
					if (isle != selectedIsle) {
						screen.turnPage();
					}
					selectedIsle = isle;
					screen.rebuild();
				});
				y += LINE_HEIGHT;
			}
			y += 4;
		}
		if (!isles.isEmpty()) {
			VoyagePages.IsleView view = isles.get(selectedIsle);
			int line = screen.contentTop() + 12 + MAP_HEIGHT + 2 * BookArt.PLATE_BORDER + 4 + 12;
			for (Beak beak : seenShares(view).keySet()) {
				screen.hit(screen.rightX(), line, screen.pageWidth(), LINE_HEIGHT - 1, null, button -> {
					selectedBeak = beak;
					screen.showVoyage(NotebookScreen.VoyageTab.FINCHES);
				});
				line += LINE_HEIGHT;
			}
		}
	}

	/**
	 * Returns the shares of the beaks that the player saw, in the order of the beaks.
	 */
	private Map<Beak, Float> seenShares(VoyagePages.IsleView view) {
		Map<Beak, Float> shares = new LinkedHashMap<>();
		for (Beak beak : Beak.values()) {
			if (pages().beaks().containsKey(beak)) {
				shares.put(beak, view.shares().getOrDefault(beak, 0.0F));
			}
		}
		return shares;
	}

	public void drawGalapagos(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Font font = screen.font();
		screen.title(graphics, Component.translatable(KEYS + "galapagos.title"));
		int x = screen.leftX();
		int y = screen.leftBodyTop();
		BookArt.line(graphics, x, y + 4, x + screen.pageWidth(), y + 4, BookArt.FADED_INK);
		y += 12;
		List<VoyagePages.IsleView> isles = pages().isles();
		for (List<Integer> group : groups().values()) {
			var first = isles.get(group.getFirst()).isle();
			graphics.text(font, Component.translatable(KEYS + "galapagos.group", first.groupX(), first.groupZ()), x, y,
					BookArt.INK, false);
			y += LINE_HEIGHT;
			for (int index : group) {
				int color = index == selectedIsle ? BookArt.INK : BookArt.FADED_INK;
				graphics.text(font, isleName(isles.get(index)), x + 6, y, color, false);
				if (index == selectedIsle) {
					graphics.text(font, ">", x + screen.pageWidth() - 6, y, BookArt.INK, false);
				}
				y += LINE_HEIGHT;
			}
			y += 4;
		}
		graphics.text(font, Component.translatable(KEYS + "galapagos.count", groups().size(), isles.size()), x,
				screen.contentBottom() - 12, BookArt.FADED_INK, false);
		if (!isles.isEmpty()) {
			drawIsle(graphics, font, isles.get(selectedIsle));
		}
	}

	private void drawIsle(GuiGraphicsExtractor graphics, Font font, VoyagePages.IsleView view) {
		int rx = screen.rightX();
		int width = screen.pageWidth();
		int y = screen.contentTop();
		graphics.text(font, isleName(view), rx, y, BookArt.INK, false);
		y += 12;
		int plateWidth = MAP_WIDTH + 2 * BookArt.PLATE_BORDER;
		int plateX = rx + (width - plateWidth) / 2;
		BookArt.nineSlice(graphics, BookArt.PLATE, BookArt.PLATE_SIZE, BookArt.PLATE_SIZE, BookArt.PLATE_BORDER, plateX, y,
				plateWidth, MAP_HEIGHT + 2 * BookArt.PLATE_BORDER);
		drawMap(graphics, view, plateX + BookArt.PLATE_BORDER, y + BookArt.PLATE_BORDER);
		y += MAP_HEIGHT + 2 * BookArt.PLATE_BORDER + 4;
		graphics.text(font, Component.translatable(KEYS + "galapagos.finches_here"), rx, y, BookArt.INK, false);
		y += 12;
		Map<Beak, Float> shares = seenShares(view);
		if (shares.isEmpty()) {
			y = BookArt.wrapped(graphics, font, Component.translatable(KEYS + "galapagos.finches_none"), rx, y, width,
					BookArt.PENCIL, 2);
		} else {
			float others = 1.0F;
			for (Map.Entry<Beak, Float> entry : shares.entrySet()) {
				line(graphics, font, finchName(entry.getKey()), entry.getValue(), rx, y, width);
				others -= entry.getValue();
				y += LINE_HEIGHT;
			}
			if (others > 0.005F) {
				line(graphics, font, Component.translatable(KEYS + "galapagos.others"), others, rx, y, width);
				y += LINE_HEIGHT;
			}
		}
		y += 4;
		if (!view.others().isEmpty()) {
			graphics.text(font, Component.translatable(KEYS + "galapagos.other_pools"), rx, y, BookArt.INK, false);
			y += LINE_HEIGHT;
			List<String> names = view.others().stream().map(species -> Extinction.plural(species).getString()).toList();
			y = BookArt.wrapped(graphics, font, Component.literal(capital(String.join(", ", names))), rx, y, width,
					BookArt.FADED_INK, 2) + 4;
		}
		y = BookArt.wrapped(graphics, font, Component.translatable(KEYS + "galapagos.note."
				+ view.isle().kind().getSerializedName()), rx, y, width, BookArt.PENCIL, 3) + 2;
		if (groups().values().stream().anyMatch(group -> group.size() > 1)) {
			BookArt.wrapped(graphics, font, Component.translatable(KEYS + "galapagos.note.change"), rx, y, width, BookArt.PENCIL, 2);
		}
	}

	private static void line(GuiGraphicsExtractor graphics, Font font, Component name, float share, int x, int y, int width) {
		graphics.text(font, name, x, y, BookArt.INK, false);
		String percent = Math.round(share * 100.0F) + "%";
		graphics.text(font, percent, x + width - font.width(percent), y, BookArt.FADED_INK, false);
	}

	/**
	 * Draws the ink map of the isle from its shape: the coast in ink, the slopes in pencil dots.
	 */
	private static void drawMap(GuiGraphicsExtractor graphics, VoyagePages.IsleView view, int x, int y) {
		boolean[][] land = MAPS.computeIfAbsent(view.id(), id -> land(view.isle().shape()));
		for (int px = 0; px < MAP_WIDTH; px++) {
			for (int py = 0; py < MAP_HEIGHT; py++) {
				if (!land[px][py]) {
					continue;
				}
				boolean coast = px == 0 || py == 0 || px == MAP_WIDTH - 1 || py == MAP_HEIGHT - 1
						|| !land[px - 1][py] || !land[px + 1][py] || !land[px][py - 1] || !land[px][py + 1];
				if (coast) {
					graphics.fill(x + px, y + py, x + px + 1, y + py + 1, BookArt.INK);
				} else if ((px + py) % 3 == 0) {
					graphics.fill(x + px, y + py, x + px + 1, y + py + 1, BookArt.PENCIL);
				}
			}
		}
	}

	/**
	 * Returns the land of the isle on the map: true where the ground is over the sea.
	 */
	public static boolean[][] land(IsleShape shape) {
		SimplexNoise noise = new SimplexNoise(RandomSource.create(shape.seed()));
		boolean[][] land = new boolean[MAP_WIDTH][MAP_HEIGHT];
		for (int px = 0; px < MAP_WIDTH; px++) {
			for (int py = 0; py < MAP_HEIGHT; py++) {
				int bx = shape.centerX() + (px - MAP_WIDTH / 2) * MAP_SCALE;
				int bz = shape.centerZ() + (py - MAP_HEIGHT / 2) * MAP_SCALE;
				land[px][py] = shape.heightAt(noise, bx, bz) >= 0.0F;
			}
		}
		return land;
	}

	// The Finches tab.

	public void initFinches() {
		int top = screen.leftBodyTop() + 12;
		for (Beak beak : Beak.values()) {
			if (!pages().beaks().containsKey(beak)) {
				continue;
			}
			screen.hit(screen.leftX(), top + beak.ordinal() * LINE_HEIGHT, screen.pageWidth(), LINE_HEIGHT - 1, null, button -> {
				selectedBeak = beak;
				screen.rebuild();
			});
		}
		if (!pages().beaks().containsKey(selectedBeak)) {
			pages().beaks().keySet().stream().min(Enum::compareTo).ifPresent(beak -> selectedBeak = beak);
		}
	}

	public void drawFinches(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Font font = screen.font();
		screen.title(graphics, Component.translatable(KEYS + "finches.title"));
		int x = screen.leftX();
		int width = screen.pageWidth();
		int y = screen.leftBodyTop();
		BookArt.line(graphics, x, y + 4, x + width, y + 4, BookArt.FADED_INK);
		y += 12;
		Map<Beak, List<FeatherColor>> beaks = pages().beaks();
		for (Beak beak : Beak.values()) {
			boolean seen = beaks.containsKey(beak);
			Component name = seen ? finchName(beak) : Component.translatable(KEYS + "finches.unknown");
			graphics.text(font, name, x, y, !seen ? BookArt.PENCIL : beak == selectedBeak ? BookArt.INK : BookArt.FADED_INK,
					false);
			if (seen && beak == selectedBeak) {
				graphics.text(font, ">", x + width - 6, y, BookArt.INK, false);
			}
			y += LINE_HEIGHT;
		}
		y += 2;
		BookArt.line(graphics, x, y, x + width, y, BookArt.FADED_INK);
		y += 5;
		if (beaks.containsKey(selectedBeak)) {
			String id = selectedBeak.getSerializedName();
			y = BookArt.wrapped(graphics, font, Component.translatable(KEYS + "finches.food." + id), x, y, width, BookArt.INK, 3);
			y = BookArt.wrapped(graphics, font, Component.translatable(KEYS + "finches.lives",
					Component.translatable(KEYS + "finches.lives." + id)), x, y + 2, width, BookArt.FADED_INK, 3);
			List<String> colors = beaks.get(selectedBeak).stream()
					.map(color -> Component.translatable("finch.originofspawns.color." + color.getSerializedName()).getString())
					.toList();
			BookArt.wrapped(graphics, font, Component.translatable(KEYS + "finches.feathers", String.join(", ", colors)), x,
					y + 4, width, BookArt.FADED_INK, 2);
		}
		graphics.text(font, Component.translatable(KEYS + "finches.count", beaks.size()), x, screen.contentBottom() - 12,
				BookArt.FADED_INK, false);
		drawPlate(graphics, font, beaks);
	}

	private void drawPlate(GuiGraphicsExtractor graphics, Font font, Map<Beak, List<FeatherColor>> beaks) {
		int rx = screen.rightX();
		int width = screen.pageWidth();
		int y = screen.contentTop();
		boolean full = beaks.size() >= Beak.values().length;
		graphics.text(font, Component.translatable(KEYS + (full ? "finches.plate_full" : "finches.plate")), rx, y,
				full ? BookArt.GOLD_INK : BookArt.INK, false);
		y += 12;
		int plateX = rx + (width - (2 * HEAD_WIDTH + HEAD_GAP)) / 2;
		Beak[] order = Beak.values();
		for (int i = 0; i < order.length; i++) {
			int column = i % 2;
			int row = i / 2;
			int hx = plateX + column * (HEAD_WIDTH + HEAD_GAP);
			int hy = y + row * (HEAD_HEIGHT + NAME_HEIGHT);
			boolean seen = beaks.containsKey(order[i]);
			BookArt.picture(graphics, head(order[i], seen), hx, hy, HEAD_WIDTH, HEAD_HEIGHT);
			Component name = seen ? Component.translatable("finch.originofspawns.short." + order[i].getSerializedName())
					: Component.translatable(KEYS + "finches.unknown");
			String text = BookArt.fit(font, name.getString(), HEAD_WIDTH + HEAD_GAP - 2);
			graphics.text(font, text, hx + (HEAD_WIDTH - font.width(text)) / 2, hy + HEAD_HEIGHT, BookArt.FADED_INK, false);
		}
		y += 3 * (HEAD_HEIGHT + NAME_HEIGHT) + 4;
		BookArt.wrapped(graphics, font, Component.translatable(KEYS + (full ? "finches.note.full" : "finches.note.partial")),
				rx, y, width, BookArt.PENCIL, 3);
	}

	/**
	 * Returns the textures that the chapter draws, for the client check of missing textures.
	 */
	public static List<Identifier> textures() {
		List<Identifier> textures = new ArrayList<>();
		for (Beak beak : Beak.values()) {
			textures.add(head(beak, true));
		}
		textures.add(head(Beak.GROUND, false));
		textures.add(BookArt.ribbon("voyage", false));
		textures.add(BookArt.ribbon("voyage", true));
		return textures;
	}

	private static String capital(String text) {
		return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
	}
}
