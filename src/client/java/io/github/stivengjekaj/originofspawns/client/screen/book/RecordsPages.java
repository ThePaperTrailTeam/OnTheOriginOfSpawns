package io.github.stivengjekaj.originofspawns.client.screen.book;

import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.client.screen.FirstStartScreen;
import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.notebook.Records;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The Records chapter: the 12 advancements of the mod as pages of the book. A record that the player has shows its
 * in-game day. Other records are in pencil.
 */
public class RecordsPages {
	/**
	 * The icons of the records, the same as the icons of the advancements.
	 */
	private static final Map<String, Item> ICONS = Map.ofEntries(
			Map.entry(Records.VARIATION_UNDER_NATURE, Items.SPYGLASS),
			Map.entry(Records.STRUGGLE_FOR_EXISTENCE, Items.IRON_SWORD),
			Map.entry(Records.NATURAL_SELECTION, Items.ZOMBIE_HEAD),
			Map.entry(Records.LAWS_OF_VARIATION, Items.PIGLIN_HEAD),
			Map.entry(Records.DIFFICULTIES_ON_THEORY, Items.SKELETON_SKULL),
			Map.entry(Records.INSTINCT, Items.EGG),
			Map.entry(Records.HYBRIDISM, Items.MULE_SPAWN_EGG),
			Map.entry(Records.GEOLOGICAL_SUCCESSION, Items.BONE),
			Map.entry(Records.GEOGRAPHICAL_DISTRIBUTION, Items.FILLED_MAP),
			Map.entry(Records.MUTUAL_AFFINITIES, Items.COMPASS),
			Map.entry(Records.EXTINCTION, Items.WITHER_SKELETON_SKULL),
			Map.entry(Records.RECAPITULATION, Items.WRITTEN_BOOK));
	private static final int ROW_HEIGHT = 13;

	private static String selected = Records.ALL.getFirst();

	private final NotebookScreen screen;

	public RecordsPages(NotebookScreen screen) {
		this.screen = screen;
	}

	/**
	 * Shows a record on the right page. A test uses it.
	 */
	public static void select(String record) {
		selected = record;
	}

	public void init() {
		for (int i = 0; i < Records.ALL.size(); i++) {
			String record = Records.ALL.get(i);
			screen.hit(screen.leftX(), screen.leftBodyTop() + i * ROW_HEIGHT, screen.pageWidth(), ROW_HEIGHT - 1, null,
					button -> {
						if (!record.equals(selected)) {
							screen.turnPage();
						}
						selected = record;
						screen.rebuild();
					});
		}
	}

	/**
	 * The left page lists the records. The right page shows the selected record.
	 */
	public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Font font = screen.font();
		screen.title(graphics, Component.translatable("screen.originofspawns.notebook.chapter.records"));
		Map<String, Long> got = FirstStartScreen.data().notes.records();
		List<String> all = Records.ALL;
		int x = screen.leftX();
		for (int i = 0; i < all.size(); i++) {
			String record = all.get(i);
			int y = screen.leftBodyTop() + i * ROW_HEIGHT;
			boolean has = got.containsKey(record);
			if (record.equals(selected) || mouseX >= x && mouseX < x + screen.pageWidth() && mouseY >= y
					&& mouseY < y + ROW_HEIGHT - 1) {
				graphics.fill(x - 2, y - 1, x + screen.pageWidth(), y + ROW_HEIGHT - 1, BookArt.HIGHLIGHT);
			}
			graphics.text(font, has ? "\u2713" : "-", x, y + 1, has ? BookArt.INK : BookArt.PENCIL, false);
			Component title = Component.translatable("advancements.originofspawns." + record + ".title");
			graphics.text(font, BookArt.fit(font, title.getString(), screen.pageWidth() - 10), x + 10, y + 1,
					has ? BookArt.INK : BookArt.PENCIL, false);
		}
		drawRecord(graphics, font, selected, got.get(selected));
	}

	private void drawRecord(GuiGraphicsExtractor graphics, Font font, String record, Long day) {
		int x = screen.rightX();
		int y = screen.contentTop();
		int width = screen.pageWidth();
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(2.0F, 2.0F);
		graphics.item(new ItemStack(ICONS.getOrDefault(record, Items.BOOK)), 0, 0);
		graphics.pose().popMatrix();
		if (day == null) {
			// A record that the player does not have yet is pale, as a note in pencil.
			graphics.fill(x, y, x + 32, y + 32, 0xA0E9DFC4);
		}
		int textY = BookArt.wrapped(graphics, font, Component.translatable("advancements.originofspawns." + record + ".title"),
				x + 38, y + 4, width - 38, day != null ? BookArt.INK : BookArt.PENCIL, 3);
		y = Math.max(y + 40, textY + 6);
		BookArt.line(graphics, x, y - 3, x + width - 1, y - 3, BookArt.PENCIL);
		y = BookArt.wrapped(graphics, font, Component.translatable("advancements.originofspawns." + record + ".description"),
				x, y + 2, width, BookArt.FADED_INK, 4) + 6;
		Component note = day != null ? Component.translatable("screen.originofspawns.notebook.records.day", day)
				: Component.translatable("screen.originofspawns.notebook.records.not_yet");
		graphics.text(font, note, x, y, day != null ? BookArt.INK : BookArt.PENCIL, false);
		Component chapter = Component.translatable("screen.originofspawns.notebook.records.chapter." + record);
		BookArt.wrapped(graphics, font, chapter, x, screen.contentBottom() - 20, width, BookArt.PENCIL, 2);
	}
}
