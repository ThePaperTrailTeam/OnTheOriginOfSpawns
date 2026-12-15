package io.github.stivengjekaj.originofspawns.client.screen.book;

import java.util.List;

import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.MobInfo;
import io.github.stivengjekaj.originofspawns.notebook.LineagePages;
import io.github.stivengjekaj.originofspawns.notebook.WorldPages;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;

/**
 * The Lineage chapter: a tab for each boss in whose defeat the player took part. The left page lists the fights of
 * the boss, and the right page shows the selected fight with a sketch of the boss and its genes.
 */
public class LineageBookPages {
	private static final String KEYS = WorldPages.KEYS + "lineage.";
	private static final int LINE_HEIGHT = 12;
	private static final int SKETCH_HEIGHT = 56;
	private static final float SKETCH_YAW = 30.0F;

	private static int boss;
	private static int fight = -1;

	private final NotebookScreen screen;
	private LivingEntity sketch;
	private String sketchKey = "";

	public LineageBookPages(NotebookScreen screen) {
		this.screen = screen;
	}

	public int boss() {
		return Math.clamp(boss, 0, Math.max(0, screen.lineage().lines().size() - 1));
	}

	/**
	 * Opens the tab of a boss on its last fight.
	 */
	public void showBoss(int index) {
		if (index != boss) {
			boss = index;
			fight = -1;
			screen.turnPage();
		}
		screen.rebuild();
	}

	private LineagePages.Line line() {
		List<LineagePages.Line> lines = screen.lineage().lines();
		return lines.isEmpty() ? null : lines.get(boss());
	}

	/**
	 * Returns the selected fight: the last fight when the player did not pick one.
	 */
	private int fight(LineagePages.Line line) {
		return fight < 0 || fight >= line.fights().size() ? line.fights().size() - 1 : fight;
	}

	/**
	 * Returns the index of the first fight on the left page. The page shows the last fights that fit.
	 */
	private int firstShown(LineagePages.Line line) {
		return Math.max(0, line.fights().size() - rows());
	}

	private int rows() {
		return Math.max(1, (screen.contentBottom() - 34 - listTop()) / LINE_HEIGHT);
	}

	private int listTop() {
		return screen.leftBodyTop() + 16;
	}

	public void init() {
		LineagePages.Line line = line();
		if (line == null) {
			return;
		}
		int first = firstShown(line);
		for (int i = first; i < line.fights().size(); i++) {
			int index = i;
			screen.hit(screen.leftX(), listTop() + (i - first) * LINE_HEIGHT, screen.pageWidth(), LINE_HEIGHT - 1, null,
					ignored -> {
						if (index != fight(line)) {
							screen.turnPage();
						}
						fight = index;
						screen.rebuild();
					});
		}
	}

	public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		LineagePages.Line line = line();
		if (line == null) {
			return;
		}
		Font font = screen.font();
		screen.title(graphics, Component.translatable(KEYS + "title." + line.boss().getPath()));
		int x = screen.leftX();
		int width = screen.pageWidth();
		int y = screen.leftBodyTop();
		graphics.text(font, Component.translatable(KEYS + "level", line.level()), x, y, BookArt.INK, false);
		BookArt.line(graphics, x, y + 11, x + width - 1, y + 11, BookArt.PENCIL);
		int first = firstShown(line);
		int selected = fight(line);
		for (int i = first; i < line.fights().size(); i++) {
			LineagePages.FightPage one = line.fights().get(i);
			int row = listTop() + (i - first) * LINE_HEIGHT;
			if (mouseX >= x && mouseX < x + width && mouseY >= row && mouseY < row + LINE_HEIGHT - 1) {
				graphics.fill(x - 2, row, x + width, row + LINE_HEIGHT - 1, BookArt.HIGHLIGHT);
			}
			int color = i == selected ? BookArt.INK : BookArt.FADED_INK;
			graphics.text(font, Component.translatable(KEYS + "fight", i + 1, one.day()), x, row + 2, color, false);
			Component result = Component.translatable(KEYS + "result." + (one.won() ? "won" : "fell"));
			int resultX = x + width - 8 - font.width(result);
			graphics.text(font, result, resultX, row + 2, color, false);
			if (i == selected) {
				graphics.text(font, ">", x + width - 6, row + 2, BookArt.INK, false);
			}
		}
		int below = listTop() + (line.fights().size() - first) * LINE_HEIGHT + 2;
		graphics.text(font, Component.translatable(KEYS + "next", line.level()), x, below, BookArt.FADED_INK, false);
		int bottom = screen.contentBottom() - 20;
		BookArt.line(graphics, x, bottom - 4, x + width - 1, bottom - 4, BookArt.PENCIL);
		Component next = !line.enabled() ? Component.translatable(KEYS + "no_genes")
				: line.level() >= line.maxLevel() ? Component.translatable(KEYS + "next_genes.max")
				: Component.translatable(KEYS + "next_genes", line.level());
		BookArt.wrapped(graphics, font, next, x, bottom, width, BookArt.INK, 2);
		if (!line.fights().isEmpty()) {
			drawFight(graphics, font, line, selected);
		}
	}

	private void drawFight(GuiGraphicsExtractor graphics, Font font, LineagePages.Line line, int index) {
		LineagePages.FightPage one = line.fights().get(index);
		int x = screen.rightX();
		int width = screen.pageWidth();
		int y = screen.contentTop() + 2;
		graphics.text(font, Component.translatable(KEYS + "fight", index + 1, one.day()), x, y, BookArt.INK, false);
		y += 12;
		BookArt.frame(graphics, x, y, width, SKETCH_HEIGHT, BookArt.FADED_INK);
		LivingEntity entity = sketch(line.boss(), index, one.genes());
		if (entity != null) {
			SpeciesPages.drawEntity(graphics, entity, SKETCH_YAW, x + 1, y + 1, x + width - 1, y + SKETCH_HEIGHT - 1);
		}
		y += SKETCH_HEIGHT + 4;
		Component family = one.family().<Component>map(Component::translatable)
				.map(name -> Component.translatable(KEYS + "family", name))
				.orElse(Component.translatable(KEYS + "family.none"));
		graphics.text(font, BookArt.fit(font, family.getString(), width), x, y, BookArt.INK, false);
		y += 11;
		if (one.genes().isEmpty()) {
			graphics.text(font, Component.translatable(KEYS + "no_genes"), x, y, BookArt.FADED_INK, false);
			y += 11;
		} else {
			graphics.text(font, Component.translatable(KEYS + "genes"), x, y, BookArt.INK, false);
			y += 10;
			for (Identifier gene : one.genes()) {
				boolean world = one.world().filter(gene::equals).isPresent();
				Component name = world ? Component.translatable(KEYS + "world_gene", MobInfo.geneName(gene))
						: MobInfo.geneName(gene);
				graphics.text(font, BookArt.fit(font, name.getString(), width - 4), x + 4, y,
						world ? BookArt.GOLD_INK : BookArt.FADED_INK, false);
				y += 10;
			}
		}
		y += 3;
		if (one.worldCause().isPresent()) {
			Identifier cause = one.worldCause().get();
			y = BookArt.wrapped(graphics, font, Component.translatable(KEYS + "world_cause",
					io.github.stivengjekaj.originofspawns.evolution.WorldGenes.cause(cause)), x, y, width, BookArt.INK, 2) + 3;
		}
		String note = one.won() ? "won" : one.world().isPresent() ? "world" : one.level() == 0 ? "first" : "more";
		int lines = Math.clamp((screen.contentBottom() - y + 1) / (font.lineHeight + 1), 0, 3);
		BookArt.wrapped(graphics, font, Component.translatable(KEYS + "note." + note), x, y, width, BookArt.PENCIL, lines);
	}

	/**
	 * Returns a model of the boss with the genes of the fight. It is not in the world.
	 */
	private LivingEntity sketch(Identifier boss, int index, List<Identifier> genes) {
		String key = boss + "/" + index;
		if (key.equals(sketchKey)) {
			return sketch;
		}
		sketchKey = key;
		sketch = null;
		var type = BuiltInRegistries.ENTITY_TYPE.getOptional(boss);
		if (type.isEmpty() || Minecraft.getInstance().level == null) {
			return null;
		}
		Entity entity = type.get().create(Minecraft.getInstance().level, EntitySpawnReason.LOAD);
		if (entity instanceof LivingEntity living) {
			// The renderers read the id of an entity.
			living.setId(-1);
			living.setAttached(ModAttachments.GENES, new CarriedGenes(genes));
			sketch = living;
		}
		return sketch;
	}
}
