package io.github.stivengjekaj.originofspawns.client.screen.book;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.evolution.MobInfo;
import io.github.stivengjekaj.originofspawns.evolution.Parasites;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPayload;
import io.github.stivengjekaj.originofspawns.notebook.WorldPages;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * The Parasites tab of the World chapter: the 10 kinds on the left page, with the kinds that the player saw, and the
 * selected kind on the right page with its hosts, its effect, and the share of a host pool.
 */
public class ParasitePages {
	private static final String KEYS = WorldPages.KEYS + "parasites.";
	private static final int LINE_HEIGHT = 11;
	private static final int BOX = 8;
	/** A share of this part or more shows the note of the crowd. */
	private static final float CROWD_NOTE = 0.2F;
	/** The 4 specks of the sketch, as cells of a 2 x 2 stamp, drawn 4 times larger. */
	private static final int SKETCH_SCALE = 4;

	private static int selected;

	private final NotebookScreen screen;

	public ParasitePages(NotebookScreen screen) {
		this.screen = screen;
	}

	private Optional<WorldPages.Parasite> seen(Parasites.Kind kind) {
		return screen.world().parasites().stream().filter(one -> one.kind().equals(kind.getSerializedName())).findFirst();
	}

	public void init() {
		int top = screen.leftBodyTop();
		Parasites.Kind[] kinds = Parasites.Kind.values();
		for (int i = 0; i < kinds.length; i++) {
			int index = i;
			if (seen(kinds[i]).isEmpty()) {
				continue;
			}
			screen.hit(screen.leftX(), top + i * LINE_HEIGHT, screen.pageWidth(), LINE_HEIGHT - 1, null, ignored -> {
				if (index != selected) {
					screen.turnPage();
				}
				selected = index;
				screen.rebuild();
			});
		}
		if (seen(kinds[selected]).isEmpty()) {
			for (int i = 0; i < kinds.length; i++) {
				if (seen(kinds[i]).isPresent()) {
					selected = i;
					break;
				}
			}
		}
	}

	public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Font font = screen.font();
		screen.title(graphics, Component.translatable(KEYS + "title"));
		int x = screen.leftX();
		int top = screen.leftBodyTop();
		Parasites.Kind[] kinds = Parasites.Kind.values();
		for (int i = 0; i < kinds.length; i++) {
			int y = top + i * LINE_HEIGHT;
			boolean seen = seen(kinds[i]).isPresent();
			if (seen) {
				graphics.fill(x, y, x + BOX, y + BOX, 0xFF808080);
				graphics.fill(x + 2, y + 2, x + 4, y + 4, 0xFF523C18);
				graphics.fill(x + 5, y + 4, x + 7, y + 6, 0xFF523C18);
			} else {
				BookArt.frame(graphics, x, y, BOX, BOX, BookArt.PENCIL);
			}
			Component name = seen ? Component.translatable(KEYS + "kind." + kinds[i].getSerializedName())
					: Component.translatable(KEYS + "unknown");
			int color = !seen ? BookArt.PENCIL : i == selected ? BookArt.INK : BookArt.FADED_INK;
			graphics.text(font, name, x + BOX + 4, y, color, false);
			if (seen && i == selected) {
				graphics.text(font, ">", x + screen.pageWidth() - 6, y, BookArt.INK, false);
			}
		}
		int count = (int) java.util.Arrays.stream(kinds).filter(kind -> seen(kind).isPresent()).count();
		int y = top + kinds.length * LINE_HEIGHT + 4;
		graphics.text(font, Component.translatable(KEYS + "count", count, kinds.length), x, y, BookArt.FADED_INK, false);
		graphics.text(font, Component.translatable(KEYS + "cure"), x, y + 14, BookArt.PENCIL, false);
		seen(kinds[selected]).ifPresent(parasite -> drawKind(graphics, font, kinds[selected], parasite));
	}

	private void drawKind(GuiGraphicsExtractor graphics, Font font, Parasites.Kind kind, WorldPages.Parasite parasite) {
		int rx = screen.rightX();
		int width = screen.pageWidth();
		int y = screen.contentTop();
		String name = kind.getSerializedName();
		graphics.text(font, Component.translatable(KEYS + "kind." + name), rx, y, BookArt.INK, false);
		y += 12;
		// The sketch: 4 specks on a gray patch of host skin, drawn 4 times larger.
		graphics.fill(rx, y, rx + width, y + 24, 0xFF9A9A9A);
		for (int i = 0; i < 4; i++) {
			int sx = rx + 8 + i * (width - 24) / 4;
			int sy = y + 4 + (i % 2) * 8;
			graphics.fill(sx, sy, sx + SKETCH_SCALE * 2, sy + SKETCH_SCALE, 0xFF6E5A44);
			graphics.fill(sx + SKETCH_SCALE, sy + SKETCH_SCALE, sx + SKETCH_SCALE * 2, sy + SKETCH_SCALE * 2, 0xFF3F2E18);
		}
		y += 28;
		y = BookArt.wrapped(graphics, font, Component.translatable(KEYS + "hosts",
				Component.translatable(KEYS + "hosts." + name)), rx, y, width, BookArt.FADED_INK, 2) + 4;
		y = BookArt.wrapped(graphics, font, Component.translatable(KEYS + "effect." + name), rx, y, width, BookArt.INK, 3) + 4;
		List<String> hosts = parasite.seenOn().stream().map(host -> Extinction.plural(host).getString()).toList();
		y = BookArt.wrapped(graphics, font, Component.translatable(KEYS + "seen_on", String.join(", ", hosts)), rx, y,
				width, BookArt.FADED_INK, 2) + 2;
		Optional<WorldPages.Share> share = share(parasite);
		if (share.isPresent()) {
			WorldPages.Share one = share.get();
			y = BookArt.wrapped(graphics, font, Component.translatable(KEYS + "share", capital(Extinction.plural(one.species())
					.getString()), Component.translatable("biome_category.originofspawns." + one.category().getSerializedName()),
					Math.round(one.share() * 100.0F)), rx, y, width, BookArt.INK, 2) + 2;
			var known = NotebookScreen.knownGenes();
			List<String> resist = one.resist().stream().filter(known::contains)
					.map(gene -> MobInfo.geneName(gene).getString()).toList();
			y = BookArt.wrapped(graphics, font, resist.isEmpty() ? Component.translatable(KEYS + "resist.none")
					: Component.translatable(KEYS + "resist", String.join(", ", resist)), rx, y, width, BookArt.FADED_INK, 2) + 4;
		}
		String note = share.isPresent() && share.get().share() >= CROWD_NOTE ? "note.crowd" : "note.cure";
		BookArt.wrapped(graphics, font, Component.translatable(KEYS + note), rx, y, width, BookArt.PENCIL, 2);
	}

	/**
	 * Returns the share to show: the pool of the species that is open in the Species chapter, if it is a host, else the
	 * pool of the first host with the highest share.
	 */
	private Optional<WorldPages.Share> share(WorldPages.Parasite parasite) {
		NotebookPayload.Page page = screen.speciesPage();
		Optional<Identifier> open = page == null ? Optional.empty() : Optional.of(page.species());
		Identifier host = open.filter(parasite.seenOn()::contains).orElse(parasite.seenOn().getFirst());
		return parasite.shares().stream().filter(share -> share.species().equals(host))
				.max(java.util.Comparator.comparingDouble(WorldPages.Share::share));
	}

	private static String capital(String text) {
		return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
	}
}
