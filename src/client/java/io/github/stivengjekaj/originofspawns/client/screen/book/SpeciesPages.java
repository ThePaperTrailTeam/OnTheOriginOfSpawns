package io.github.stivengjekaj.originofspawns.client.screen.book;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import io.github.stivengjekaj.originofspawns.client.screen.FirstStartScreen;
import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.definition.Family;
import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.evolution.MobInfo;
import io.github.stivengjekaj.originofspawns.notebook.EffectText;
import io.github.stivengjekaj.originofspawns.notebook.Knowledge;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPayload;
import io.github.stivengjekaj.originofspawns.notebook.WorldPages;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/**
 * The Species chapter. The left page is a field sketch of the typical mob of the selected category, with the
 * category buttons, the family of the sketch, and the prediction. The right page has the tabs Genes, Families, History,
 * and Tree.
 */
public class SpeciesPages {
	private static final int SKETCH_HEIGHT = 74;
	private static final int SKETCH_MIN_HEIGHT = 44;
	private static final int ROW_HEIGHT = 11;
	private static final int TREE_ROW = 10;
	private static final int SPLIT_ROW = 14;
	private static final int CHART_HEIGHT = 96;
	private static final int SKETCH_GENES = 5;

	private final NotebookScreen screen;
	private LivingEntity sketch;
	private String sketchKey = "";
	private float yaw = 30.0F;
	private boolean dragging;
	private int scroll;
	private int maxScroll;
	private String selectedFamily;
	private int familyPage;
	/** The id of the local pool that the Genes tab shows, or 0 for the pool of the category. */
	private static int local;

	public SpeciesPages(NotebookScreen screen) {
		this.screen = screen;
	}

	/**
	 * Forgets the sketch, the scroll, and the selected family, for a new species or category.
	 */
	public void reset() {
		sketchKey = "";
		scroll = 0;
		selectedFamily = null;
		familyPage = 0;
	}

	private static RegistryAccess access() {
		return Minecraft.getInstance().level.registryAccess();
	}

	private int sketchTop() {
		return screen.leftBodyTop();
	}

	/**
	 * Returns the height from the bottom of the sketch to the family line: the category buttons and the local pools.
	 */
	private int underSketch(NotebookPayload.Page page) {
		return 32 + (locals(page).isEmpty() ? 0 : 13);
	}

	/**
	 * Returns the height of the sketch. A long prediction under it makes the sketch smaller, so that no line is cut.
	 */
	private int sketchHeight(NotebookPayload.Page page) {
		Font font = screen.font();
		int lines = font.split(page.prediction(screen.category()), screen.pageWidth()).size();
		int room = screen.contentBottom() - sketchTop() - underSketch(page) - 10 - lines * (font.lineHeight + 1);
		return Math.clamp(room, SKETCH_MIN_HEIGHT, SKETCH_HEIGHT);
	}

	// The left page.

	public void init() {
		NotebookPayload.Page page = screen.speciesPage();
		if (page == null) {
			return;
		}
		int x = screen.leftX();
		int sketchHeight = sketchHeight(page);
		int y = sketchTop() + sketchHeight + 4;
		int gap = 2;
		int columns = 3;
		int width = (screen.pageWidth() - gap * (columns - 1)) / columns;
		// The sketch takes the drag. Its button only shows the hint.
		screen.hit(x, sketchTop(), screen.pageWidth(), sketchHeight,
				Component.translatable("screen.originofspawns.notebook.sketch.turn"), ignored -> {
				});
		for (BiomeCategory category : BiomeCategory.values()) {
			boolean extinct = page.extinct().contains(category);
			Component label = Component.translatable("biome_category.originofspawns." + category.getSerializedName() + ".short");
			Button button = Button.builder(extinct ? Component.translatable("screen.originofspawns.notebook.extinct_mark", label)
					: label, ignored -> screen.selectCategory(category))
					.bounds(x + (category.ordinal() % columns) * (width + gap), y + (category.ordinal() / columns) * 13, width,
							12).build();
			button.active = category != screen.category();
			button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(
					Component.translatable("biome_category.originofspawns." + category.getSerializedName() + ".biomes")));
			screen.add(button);
		}
		List<WorldPages.Local> locals = locals(page);
		if (locals.stream().noneMatch(pool -> pool.id() == local)) {
			local = 0;
		}
		int localY = y + 2 * 13;
		for (int i = 0; i < locals.size(); i++) {
			WorldPages.Local pool = locals.get(i);
			MutableComponent tip = pool.place().copy();
			markers(page, pool.category(), pool.id()).forEach(marker -> tip.append("\n").append(marker));
			Button button = Button.builder(Component.literal(String.valueOf(i + 1)), ignored -> {
				local = local == pool.id() ? 0 : pool.id();
				screen.showSpecies(screen.speciesIndex(page.species()), NotebookScreen.SpeciesTab.GENES);
			}).bounds(x + i * 15, localY, 14, 12).build();
			button.active = pool.id() != local || screen.speciesTab() != NotebookScreen.SpeciesTab.GENES;
			button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(tip));
			screen.add(button);
		}
		if (screen.speciesTab() == NotebookScreen.SpeciesTab.FAMILIES) {
			initFamilies(page);
		}
		if (screen.speciesTab() == NotebookScreen.SpeciesTab.HISTORY) {
			initFossilPoints(page);
		}
		if (screen.speciesTab() == NotebookScreen.SpeciesTab.HISTORY && screen.visible(NotebookScreen.Chapter.WORLD)) {
			screen.add(Button.builder(Component.translatable(WorldPages.KEYS + "world_history.back_link"), ignored -> {
				WorldHistoryPages.select(WorldHistoryPages.Filter.SPECIES, 0);
				screen.show(NotebookScreen.Chapter.WORLD);
			}).bounds(screen.rightX(), screen.contentBottom() - 12, screen.pageWidth(), 12).build());
		}
	}

	/**
	 * Returns the local pools of the species, at most 8.
	 */
	private List<WorldPages.Local> locals(NotebookPayload.Page page) {
		return screen.world().locals().stream().filter(pool -> pool.species().equals(page.species())).limit(8).toList();
	}

	/**
	 * Returns the texts of the markers of a pool: the pool of the category, or a local pool.
	 */
	private List<Component> markers(NotebookPayload.Page page, BiomeCategory category, int pool) {
		return screen.world().markers().stream().filter(marker -> marker.species().equals(page.species())
				&& marker.category() == category && marker.local() == pool).map(WorldPages.Marker::text).toList();
	}

	/**
	 * Shows a local pool in the Genes tab, or the pool of the category with 0. A test uses it.
	 */
	public static void selectLocal(int id) {
		local = id;
	}

	private boolean inSketch(double mouseX, double mouseY) {
		NotebookPayload.Page page = screen.speciesPage();
		return page != null && mouseX >= screen.leftX() && mouseX < screen.leftX() + screen.pageWidth()
				&& mouseY >= sketchTop() && mouseY < sketchTop() + sketchHeight(page);
	}

	public boolean mouseClicked(double mouseX, double mouseY) {
		dragging = inSketch(mouseX, mouseY);
		return dragging;
	}

	public boolean mouseDragged(double dx) {
		if (!dragging) {
			return false;
		}
		yaw = (yaw + (float) dx * 2.0F) % 360.0F;
		return true;
	}

	public void mouseReleased() {
		dragging = false;
	}

	public boolean mouseScrolled(double scrollY) {
		if (screen.speciesTab() != NotebookScreen.SpeciesTab.GENES || maxScroll <= 0) {
			return false;
		}
		scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, maxScroll);
		return true;
	}

	/**
	 * Shows a family of the tree, by the key of its name. A test uses it.
	 */
	public void selectFamily(String key) {
		selectedFamily = key;
	}

	/**
	 * Shows a page of the family tree. A test uses it.
	 */
	public void showFamilyPage(int page) {
		selectedFamily = null;
		familyPage = page;
	}

	/**
	 * Turns the sketch. A test uses it.
	 */
	public void turn(float degrees) {
		yaw = degrees;
	}

	/**
	 * Returns the genes of the species with their frequency in the category, the highest first.
	 */
	private static List<Map.Entry<Identifier, Float>> ranked(NotebookPayload.Page page, BiomeCategory category) {
		Map<Identifier, Float> frequencies = new HashMap<>();
		for (NotebookPayload.Entry entry : page.entries()) {
			if (entry.category() == category) {
				frequencies.put(entry.gene(), entry.frequency());
			}
		}
		List<Map.Entry<Identifier, Float>> ranked = new ArrayList<>(frequencies.entrySet());
		ranked.sort(Map.Entry.<Identifier, Float>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()));
		return ranked;
	}

	/**
	 * Returns the genes of the sketch: the 5 genes with the highest frequency in the category, and the family that
	 * they give.
	 */
	public static CarriedGenes sketchGenes(NotebookPayload.Page page, BiomeCategory category, Registry<Gene> genes) {
		List<Identifier> top = ranked(page, category).stream().filter(entry -> entry.getValue() > 0.0F)
				.limit(SKETCH_GENES).map(Map.Entry::getKey).toList();
		List<FamilyResult.TaggedGene> tagged = new ArrayList<>();
		for (Identifier id : top) {
			Gene gene = genes.getValue(id);
			if (gene != null) {
				tagged.add(new FamilyResult.TaggedGene(gene.family(), gene.subFamily(), ranked(page, category).stream()
						.filter(entry -> entry.getKey().equals(id)).findFirst().map(Map.Entry::getValue).orElse(0.0F)));
			}
		}
		return new CarriedGenes(top, FamilyResult.of(tagged));
	}

	private LivingEntity sketch(NotebookPayload.Page page) {
		String key = page.species() + "/" + screen.category();
		if (key.equals(sketchKey)) {
			return sketch;
		}
		sketchKey = key;
		sketch = null;
		EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(page.species());
		Entity entity = type.create(Minecraft.getInstance().level, EntitySpawnReason.LOAD);
		if (entity instanceof LivingEntity living) {
			// The sketch is not in the world, but the renderers read the id of an entity.
			living.setId(-1);
			living.setAttached(ModAttachments.GENES, sketchGenes(page, screen.category(),
					access().lookupOrThrow(ModRegistries.GENE)));
			sketch = living;
		}
		return sketch;
	}

	public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		Font font = screen.font();
		NotebookPayload.Page page = screen.speciesPage();
		if (page == null) {
			screen.title(graphics, Component.translatable("screen.originofspawns.notebook.chapter.species"));
			graphics.text(font, Component.translatable("screen.originofspawns.notebook.no_species"), screen.leftX(),
					screen.leftBodyTop(), BookArt.PENCIL, false);
			return;
		}
		Component name = ContentsPages.name(page.species());
		screen.title(graphics, page.extinct().isEmpty() ? name
				: Component.translatable("screen.originofspawns.notebook.extinct_mark", name));
		drawSketch(graphics, font, page);
		switch (screen.speciesTab()) {
			case GENES -> drawGenes(graphics, font, page, mouseX, mouseY);
			case FAMILIES -> drawFamilies(graphics, font, page, mouseX, mouseY);
			case HISTORY -> drawHistory(graphics, font, page);
			case TREE -> drawTree(graphics, font, page);
		}
	}

	/**
	 * Returns true when the notebook records each family and each gene of the species, as SpeciesCompletion says.
	 */
	private boolean complete(NotebookPayload.Page page) {
		if (page.families().isEmpty()) {
			return false;
		}
		for (NotebookPayload.FamilyEntry family : page.families()) {
			if (family.knowledge() != Knowledge.KNOWN) {
				return false;
			}
		}
		return page.entries().stream().allMatch(entry -> knownGene(entry.gene()));
	}

	/**
	 * Returns a frequency as a percent: a whole number, or one decimal with the perk Natural Philosopher.
	 */
	public static String percent(float frequency) {
		var data = io.github.stivengjekaj.originofspawns.client.screen.FirstStartScreen.data();
		if (data != null && io.github.stivengjekaj.originofspawns.player.PlayerPerks.perkStrength(data,
				io.github.stivengjekaj.originofspawns.player.PlayerPerks.NATURAL_PHILOSOPHER) > 0.0) {
			return String.format(java.util.Locale.ROOT, "%.1f%%", frequency * 100.0F);
		}
		return Math.round(frequency * 100.0F) + "%";
	}

	private void drawSketch(GuiGraphicsExtractor graphics, Font font, NotebookPayload.Page page) {
		int x = screen.leftX();
		int y = sketchTop();
		int width = screen.pageWidth();
		int sketchHeight = sketchHeight(page);
		boolean complete = complete(page);
		// A complete species has the gold frame, and the seal and the word "Complete" at the right end of the title
		// line, where the model of the mob does not cover them.
		if (complete) {
			BookArt.nineSlice(graphics, BookArt.COMPLETE_FRAME, BookArt.PLATE_SIZE, BookArt.PLATE_SIZE,
					BookArt.PLATE_BORDER, x, y, width, sketchHeight);
			Component word = Component.translatable("screen.originofspawns.notebook.complete");
			int titleY = screen.titleY();
			int titleEnd = x + font.width(NotebookScreen.lastTitle) + 4;
			int wordX = x + width - font.width(word);
			// A long name leaves room for the seal only.
			boolean withWord = wordX - BookArt.SEAL_SIZE - 2 >= titleEnd;
			int sealX = withWord ? wordX - BookArt.SEAL_SIZE - 2 : x + width - BookArt.SEAL_SIZE;
			BookArt.picture(graphics, BookArt.COMPLETE_SEAL, sealX, titleY - 2, BookArt.SEAL_SIZE, BookArt.SEAL_SIZE);
			if (withWord) {
				graphics.text(font, word, wordX, titleY, BookArt.GOLD_INK, false);
			}
		} else {
			BookArt.frame(graphics, x, y, width, sketchHeight, BookArt.FADED_INK);
		}
		LivingEntity entity = sketch(page);
		if (entity != null) {
			drawEntity(graphics, entity, yaw, x + 1, y + 1, x + width - 1, y + sketchHeight - 1);
		}
		int below = y + sketchHeight + underSketch(page);
		CarriedGenes genes = entity != null ? entity.getAttached(ModAttachments.GENES) : null;
		Component family = Component.literal("???");
		if (genes != null) {
			String key = genes.family().translationKey();
			Knowledge knowledge = knowledge(page, key);
			if (genes.family().kind() == FamilyResult.Kind.NEUTRAL || knowledge != Knowledge.NONE) {
				family = Component.translatable(key);
			}
		}
		graphics.text(font, Component.translatable("screen.originofspawns.notebook.sketch.family", family), x, below,
				BookArt.INK, false);
		BookArt.wrapped(graphics, font, page.prediction(screen.category()), x, below + 11, width, BookArt.FADED_INK,
				Math.max(1, (screen.contentBottom() - below - 11 + 1) / (font.lineHeight + 1)));
	}

	/**
	 * Draws the mob in the box, turned by the yaw.
	 */
	public static void drawEntity(GuiGraphicsExtractor graphics, LivingEntity entity, float yaw, int x0, int y0, int x1,
			int y1) {
		EntityRenderer<? super LivingEntity, ?> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);
		EntityRenderState state = renderer.createRenderState(entity, 1.0F);
		state.shadowPieces.clear();
		state.outlineColor = 0;
		float width = entity.getBbWidth();
		float height = entity.getBbHeight();
		if (state instanceof LivingEntityRenderState living) {
			living.bodyRot = 180.0F + yaw;
			living.yRot = 0.0F;
			living.xRot = 0.0F;
			living.boundingBoxWidth = living.boundingBoxWidth / living.scale;
			living.boundingBoxHeight = living.boundingBoxHeight / living.scale;
			living.scale = 1.0F;
		}
		float size = Math.min((x1 - x0) * 0.6F / Math.max(width, 0.5F), (y1 - y0) * 0.8F / Math.max(height, 0.5F));
		Quaternionf tilt = new Quaternionf().rotateX((float) Math.toRadians(-10.0));
		Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(tilt);
		graphics.entity(state, size, new Vector3f(0.0F, state.boundingBoxHeight / 2.0F + 0.0625F, 0.0F), rotation, tilt,
				x0, y0, x1, y1);
	}

	private static Knowledge knowledge(NotebookPayload.Page page, String key) {
		return page.families().stream().filter(entry -> entry.key().equals(key)).map(NotebookPayload.FamilyEntry::knowledge)
				.findFirst().orElse(Knowledge.NONE);
	}

	private static boolean knownGene(Identifier gene) {
		return NotebookScreen.knownGenes().contains(gene);
	}

	private static Component geneName(Identifier gene) {
		return knownGene(gene) ? MobInfo.geneName(gene) : Component.literal("???");
	}

	// The Genes tab: a bar for each category, with the genes in the order of the selected category.

	/** The gray of a vestigial gene. */
	private static final int VESTIGIAL_INK = 0xFF9A9A9A;

	private void drawGenes(GuiGraphicsExtractor graphics, Font font, NotebookPayload.Page page, int mouseX, int mouseY) {
		Optional<WorldPages.Local> pool = locals(page).stream().filter(one -> one.id() == local).findFirst();
		if (pool.isPresent()) {
			drawLocalGenes(graphics, font, page, pool.get());
			return;
		}
		int x = screen.rightX();
		int y = screen.contentTop();
		for (Component marker : markers(page, screen.category(), 0)) {
			y = BookArt.wrapped(graphics, font, Component.literal("[" + marker.getString() + "]"), x, y, screen.pageWidth(),
					BookArt.GOLD_INK, 2);
		}
		Component parasite = page.parasite(screen.category());
		if (!parasite.getString().isEmpty()) {
			y = BookArt.wrapped(graphics, font, parasite, x, y, screen.pageWidth(), BookArt.RED_INK, 3) + 2;
		}
		int width = screen.pageWidth();
		int count = BiomeCategory.values().length;
		int cell = 12;
		int nameWidth = width - cell * count - 2;
		List<Map.Entry<Identifier, Float>> rows = ranked(page, screen.category());
		Map<Identifier, Map<BiomeCategory, Float>> all = new HashMap<>();
		Map<Identifier, Long> vestigial = new HashMap<>();
		for (NotebookPayload.Entry entry : page.entries()) {
			all.computeIfAbsent(entry.gene(), gene -> new EnumMap<>(BiomeCategory.class)).put(entry.category(), entry.frequency());
			if (entry.vestigial() && entry.category() == screen.category()) {
				vestigial.put(entry.gene(), entry.vestigialEnd());
			}
		}
		graphics.text(font, Component.translatable("screen.originofspawns.notebook.section.genes"), x, y, BookArt.FADED_INK,
				false);
		for (BiomeCategory category : BiomeCategory.values()) {
			int cx = x + nameWidth + 2 + category.ordinal() * cell;
			String letter = Component.translatable("biome_category.originofspawns." + category.getSerializedName() + ".short")
					.getString().substring(0, 1);
			boolean selected = category == screen.category();
			graphics.text(font, letter, cx + 3, y, selected ? BookArt.INK : BookArt.FADED_INK, false);
			if (selected) {
				BookArt.line(graphics, cx + 1, y + 9, cx + cell - 2, y + 9, BookArt.INK);
			}
		}
		y += 13;
		if (rows.isEmpty()) {
			graphics.text(font, Component.translatable("screen.originofspawns.notebook.no_genes"), x, y, BookArt.PENCIL, false);
			return;
		}
		int visible = (screen.contentBottom() - y) / ROW_HEIGHT;
		maxScroll = Math.max(0, rows.size() - visible);
		scroll = Math.clamp(scroll, 0, maxScroll);
		for (int i = scroll; i < Math.min(rows.size(), scroll + visible); i++) {
			Identifier gene = rows.get(i).getKey();
			boolean known = knownGene(gene);
			int rowY = y + (i - scroll) * ROW_HEIGHT;
			if (mouseX >= x && mouseX < x + width && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT) {
				graphics.fill(x - 2, rowY - 1, x + width, rowY + ROW_HEIGHT - 1, BookArt.HIGHLIGHT);
				MutableComponent tip = geneName(gene).copy();
				if (vestigial.containsKey(gene)) {
					tip.append("\n").append(Component.translatable("screen.originofspawns.notebook.vestigial.until",
							vestigial.get(gene)));
				}
				for (BiomeCategory category : BiomeCategory.values()) {
					tip.append("\n").append(Component.translatable("biome_category.originofspawns."
							+ category.getSerializedName() + ".short")).append(": " + percent(
							all.get(gene).getOrDefault(category, 0.0F)));
				}
				graphics.setTooltipForNextFrame(font, tip, mouseX, mouseY);
			}
			// A vestigial gene is gray, with the word "vestigial".
			Component shown = vestigial.containsKey(gene)
					? Component.translatable("screen.originofspawns.notebook.vestigial", geneName(gene)) : geneName(gene);
			graphics.text(font, BookArt.fit(font, shown.getString(), nameWidth), x, rowY,
					vestigial.containsKey(gene) ? VESTIGIAL_INK : known ? BookArt.INK : BookArt.PENCIL, false);
			for (BiomeCategory category : BiomeCategory.values()) {
				int cx = x + nameWidth + 2 + category.ordinal() * cell + 1;
				float frequency = all.get(gene).getOrDefault(category, 0.0F);
				// A bar of 3 pixels on a light track of the same size.
				graphics.fill(cx, rowY + 3, cx + cell - 2, rowY + 6, BookArt.TRACK);
				int length = Math.round(frequency * (cell - 2));
				if (length > 0) {
					graphics.fill(cx, rowY + 3, cx + length, rowY + 6,
							category == screen.category() ? BookArt.INK : BookArt.FADED_INK);
				}
			}
		}
		if (maxScroll > 0) {
			int track = screen.contentBottom() - y;
			int thumb = Math.max(8, track * visible / rows.size());
			int top = y + (track - thumb) * scroll / maxScroll;
			graphics.fill(x + width + 2, top, x + width + 3, top + thumb, BookArt.FADED_INK);
		}
	}

	/**
	 * Draws the genes of a local pool: its place, its markers, its invasion, and a bar for each gene.
	 */
	private void drawLocalGenes(GuiGraphicsExtractor graphics, Font font, NotebookPayload.Page page, WorldPages.Local pool) {
		int x = screen.rightX();
		int y = screen.contentTop();
		int width = screen.pageWidth();
		y = BookArt.wrapped(graphics, font, pool.place(), x, y, width, BookArt.INK, 2);
		for (Component marker : markers(page, pool.category(), pool.id())) {
			y = BookArt.wrapped(graphics, font, Component.literal("[" + marker.getString() + "]"), x, y, width,
					BookArt.GOLD_INK, 2);
		}
		if (pool.invasion().isPresent()) {
			graphics.text(font, Component.translatable(WorldPages.KEYS + "event.invasion.title"), x, y + 2, BookArt.FADED_INK,
					false);
			y = BookArt.wrapped(graphics, font, pool.invasion().get(), x, y + 12, width, BookArt.INK, 3);
		}
		y += 4;
		int bar = 40;
		for (int i = 0; i < pool.genes().size() && y + ROW_HEIGHT <= screen.contentBottom(); i++) {
			Identifier gene = pool.genes().get(i);
			float frequency = pool.frequencies().get(i);
			graphics.text(font, BookArt.fit(font, geneName(gene).getString(), width - bar - 26), x, y,
					knownGene(gene) ? BookArt.INK : BookArt.PENCIL, false);
			int bx = x + width - bar - 24;
			graphics.fill(bx, y + 3, bx + bar, y + 6, BookArt.TRACK);
			graphics.fill(bx, y + 3, bx + Math.round(frequency * bar), y + 6, BookArt.INK);
			graphics.text(font, percent(frequency), bx + bar + 3, y, BookArt.FADED_INK, false);
			y += ROW_HEIGHT;
		}
	}

	// The Families tab: the family tree.

	/**
	 * The kinds of lines of the tree.
	 */
	private enum RowKind {
		ROOT,
		MAJOR,
		MINOR,
		HEADER,
		HYBRID
	}

	/**
	 * One line of the tree. The root and the header have no family.
	 */
	private record Row(RowKind kind, FamilyResult result) {
		String key() {
			return result == null ? "" : result.translationKey();
		}

		int height() {
			return kind == RowKind.MAJOR || kind == RowKind.HEADER ? TREE_ROW + 2 : TREE_ROW;
		}
	}

	private List<Identifier> majors(NotebookPayload.Page page) {
		EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(page.species());
		List<Identifier> families = new ArrayList<>();
		access().lookupOrThrow(ModRegistries.FAMILY).entrySet().forEach(entry -> {
			if (entry.getValue().species().stream().anyMatch(holder -> holder.value() == type)) {
				families.add(entry.getKey().identifier());
			}
		});
		families.sort(null);
		return families;
	}

	/**
	 * Returns the lines of the tree on its pages. A major and its minors stay on one page.
	 */
	private List<List<Row>> treePages(NotebookPayload.Page page) {
		List<Identifier> majors = majors(page);
		List<List<Row>> blocks = new ArrayList<>();
		blocks.add(List.of(new Row(RowKind.ROOT, null)));
		for (Identifier major : majors) {
			List<Row> block = new ArrayList<>();
			block.add(new Row(RowKind.MAJOR, new FamilyResult(FamilyResult.Kind.PURE, Optional.of(major), Optional.empty())));
			for (Identifier sub : majors) {
				if (!sub.equals(major)) {
					block.add(new Row(RowKind.MINOR, new FamilyResult(FamilyResult.Kind.MINOR, Optional.of(major),
							Optional.of(sub))));
				}
			}
			blocks.add(block);
		}
		List<Row> hybrids = new ArrayList<>();
		for (int i = 0; i < majors.size(); i++) {
			for (int j = i + 1; j < majors.size(); j++) {
				hybrids.add(new Row(RowKind.HYBRID, new FamilyResult(FamilyResult.Kind.HYBRID, Optional.of(majors.get(i)),
						Optional.of(majors.get(j)))));
			}
		}
		if (!hybrids.isEmpty()) {
			blocks.add(List.of(new Row(RowKind.HEADER, null), hybrids.getFirst()));
			hybrids.subList(1, hybrids.size()).forEach(row -> blocks.add(List.of(row)));
		}
		int capacity = screen.contentBottom() - 14 - screen.contentTop();
		List<List<Row>> pages = new ArrayList<>();
		List<Row> current = new ArrayList<>();
		int used = 0;
		for (List<Row> block : blocks) {
			int height = block.stream().mapToInt(Row::height).sum();
			if (used + height > capacity && !current.isEmpty()) {
				pages.add(current);
				current = new ArrayList<>();
				used = 0;
			}
			current.addAll(block);
			used += height;
		}
		if (!current.isEmpty()) {
			pages.add(current);
		}
		return pages;
	}

	private void initFamilies(NotebookPayload.Page page) {
		int x = screen.rightX();
		int width = screen.pageWidth();
		if (selectedFamily != null) {
			screen.add(Button.builder(Component.translatable("screen.originofspawns.notebook.families.back"), ignored -> {
				selectedFamily = null;
				screen.turnPage();
				screen.rebuild();
			}).bounds(x, screen.contentBottom() - 12, 40, 12).build());
			return;
		}
		List<List<Row>> pages = treePages(page);
		familyPage = Math.clamp(familyPage, 0, pages.size() - 1);
		if (pages.size() > 1) {
			Button back = Button.builder(Component.literal("<"), ignored -> turnFamilyPage(-1))
					.bounds(x, screen.contentBottom() - 12, 14, 12).build();
			back.active = familyPage > 0;
			screen.add(back);
			Button next = Button.builder(Component.literal(">"), ignored -> turnFamilyPage(1))
					.bounds(x + width - 14, screen.contentBottom() - 12, 14, 12).build();
			next.active = familyPage < pages.size() - 1;
			screen.add(next);
		}
		int y = screen.contentTop();
		for (Row row : pages.get(familyPage)) {
			if (row.result() != null) {
				int indent = indent(row);
				screen.hit(x + indent, y, width - indent, row.height() - 1, null, ignored -> {
					selectedFamily = row.key();
					screen.turnPage();
					screen.rebuild();
				});
			}
			y += row.height();
		}
	}

	private void turnFamilyPage(int step) {
		familyPage += step;
		screen.turnPage();
		screen.rebuild();
	}

	private static int indent(Row row) {
		return switch (row.kind()) {
			case MAJOR -> 10;
			case MINOR -> 22;
			default -> 0;
		};
	}

	/**
	 * Returns the name of a family on the tree: its name if the player knows or saw it, else "???".
	 */
	private static Component treeName(NotebookPayload.Page page, Row row) {
		if (row.kind() == RowKind.HYBRID) {
			// A hybrid shows the two majors that it links.
			Component a = majorName(page, row.result().first().orElseThrow());
			Component b = majorName(page, row.result().second().orElseThrow());
			return Component.translatable("screen.originofspawns.notebook.families.link", a, b);
		}
		return knowledge(page, row.key()) == Knowledge.NONE ? Component.literal("???") : Component.translatable(row.key());
	}

	private static Component majorName(NotebookPayload.Page page, Identifier major) {
		String key = new FamilyResult(FamilyResult.Kind.PURE, Optional.of(major), Optional.empty()).translationKey();
		return knowledge(page, key) == Knowledge.NONE ? Component.literal("???") : Component.translatable(key);
	}

	private void drawFamilies(GuiGraphicsExtractor graphics, Font font, NotebookPayload.Page page, int mouseX, int mouseY) {
		int x = screen.rightX();
		int width = screen.pageWidth();
		if (majors(page).isEmpty()) {
			graphics.text(font, Component.translatable("screen.originofspawns.notebook.no_genes"), x, screen.contentTop(),
					BookArt.PENCIL, false);
			return;
		}
		if (selectedFamily != null) {
			drawFamily(graphics, font, page);
			return;
		}
		List<List<Row>> pages = treePages(page);
		List<Row> rows = pages.get(Math.clamp(familyPage, 0, pages.size() - 1));
		int y = screen.contentTop();
		int trunkTop = -1;
		int lastMajor = -1;
		int majorY = -1;
		int lastMinor = -1;
		for (Row row : rows) {
			int mid = y + 4;
			boolean known = row.result() != null && knowledge(page, row.key()) != Knowledge.NONE;
			int color = known ? BookArt.INK : BookArt.PENCIL;
			int indent = indent(row);
			if (row.result() != null && mouseX >= x + indent && mouseX < x + width && mouseY >= y
					&& mouseY < y + row.height() - 1) {
				graphics.fill(x + indent - 1, y - 1, x + width, y + row.height() - 2, BookArt.HIGHLIGHT);
			}
			switch (row.kind()) {
				case ROOT -> {
					graphics.text(font, ContentsPages.name(page.species()), x, y, BookArt.INK, false);
					trunkTop = y + 9;
				}
				case MAJOR -> {
					if (majorY >= 0 && lastMinor >= 0) {
						BookArt.line(graphics, x + 14, majorY + 9, x + 14, lastMinor, BookArt.FADED_INK);
					}
					BookArt.line(graphics, x + 2, mid, x + 8, mid, BookArt.INK);
					graphics.text(font, BookArt.fit(font, treeName(page, row).getString(), width - 12), x + 10, y,
							known ? BookArt.INK : BookArt.PENCIL, false);
					if (!known) {
						BookArt.line(graphics, x + 10 + font.width("???") + 2, mid, x + width - 2, mid, BookArt.PENCIL);
					}
					lastMajor = mid;
					majorY = y;
					lastMinor = -1;
					if (trunkTop < 0) {
						trunkTop = y;
					}
				}
				case MINOR -> {
					BookArt.line(graphics, x + 14, mid, x + 20, mid, color);
					graphics.text(font, BookArt.fit(font, treeName(page, row).getString(), width - 24), x + 22, y,
							known ? BookArt.FADED_INK : BookArt.PENCIL, false);
					lastMinor = mid;
				}
				case HEADER -> graphics.text(font, Component.translatable("screen.originofspawns.notebook.families.hybrids"),
						x, y + 2, BookArt.FADED_INK, false);
				case HYBRID -> {
					graphics.fill(x + 2, mid - 1, x + 5, mid + 2, color);
					graphics.text(font, BookArt.fit(font, treeName(page, row).getString(), width - 8), x + 8, y,
							known ? BookArt.INK : BookArt.PENCIL, false);
				}
			}
			y += row.height();
		}
		if (majorY >= 0 && lastMinor >= 0) {
			BookArt.line(graphics, x + 14, majorY + 9, x + 14, lastMinor, BookArt.FADED_INK);
		}
		if (lastMajor >= 0) {
			BookArt.line(graphics, x + 2, Math.max(trunkTop, screen.contentTop()), x + 2, lastMajor, BookArt.INK);
		}
		if (pages.size() > 1) {
			Component number = Component.literal((familyPage + 1) + " / " + pages.size());
			graphics.text(font, number, x + (width - font.width(number)) / 2, screen.contentBottom() - 10, BookArt.FADED_INK,
					false);
		}
	}

	/**
	 * Draws the selected family: its name, the texts of its tiers, and its genes.
	 */
	private void drawFamily(GuiGraphicsExtractor graphics, Font font, NotebookPayload.Page page) {
		int x = screen.rightX();
		int width = screen.pageWidth();
		int y = screen.contentTop();
		Row row = treePages(page).stream().flatMap(List::stream).filter(one -> one.key().equals(selectedFamily))
				.findFirst().orElse(null);
		Knowledge knowledge = knowledge(page, selectedFamily);
		if (row == null || knowledge == Knowledge.NONE) {
			graphics.text(font, "???", x, y, BookArt.PENCIL, false);
			return;
		}
		y = BookArt.wrapped(graphics, font, Component.translatable(selectedFamily), x, y, width, BookArt.INK, 2);
		if (row.kind() == RowKind.HYBRID) {
			y = BookArt.wrapped(graphics, font, treeName(page, row), x, y, width, BookArt.FADED_INK, 2);
		}
		y += 3;
		Registry<Family> families = access().lookupOrThrow(ModRegistries.FAMILY);
		FamilyResult result = row.result();
		List<Component> lines = new ArrayList<>();
		switch (row.kind()) {
			case MAJOR -> {
				tierLines(lines, families, result.first().orElseThrow(), 3);
				tierLines(lines, families, result.first().orElseThrow(), 2);
			}
			case MINOR -> {
				tierLines(lines, families, result.first().orElseThrow(), 2);
				tierLines(lines, families, result.second().orElseThrow(), 1);
			}
			default -> {
				tierLines(lines, families, result.first().orElseThrow(), 2);
				tierLines(lines, families, result.second().orElseThrow(), 2);
			}
		}
		int bottom = screen.contentBottom() - 34;
		for (Component line : lines) {
			if (y + 9 > bottom) {
				break;
			}
			y = BookArt.wrapped(graphics, font, line, x, y, width, BookArt.FADED_INK, (bottom - y) / (font.lineHeight + 1));
		}
		Registry<Gene> genes = access().lookupOrThrow(ModRegistries.GENE);
		List<String> names = new ArrayList<>();
		for (Map.Entry<Identifier, Float> entry : ranked(page, screen.category())) {
			Gene gene = genes.getValue(entry.getKey());
			if (gene != null && (result.first().filter(gene.family()::equals).isPresent()
					|| result.second().filter(gene.family()::equals).isPresent())) {
				names.add(knowledge == Knowledge.KNOWN && knownGene(entry.getKey()) ? geneName(entry.getKey()).getString() : "");
			}
		}
		long unknown = names.stream().filter(String::isEmpty).count();
		List<String> shown = new ArrayList<>(names.stream().filter(name -> !name.isEmpty()).toList());
		if (unknown > 0) {
			shown.add(Component.translatable("screen.originofspawns.notebook.families.unknown_genes", unknown).getString());
		}
		BookArt.wrapped(graphics, font, Component.translatable("screen.originofspawns.notebook.families.genes",
				String.join(", ", shown)), x, bottom + 2, width, BookArt.INK, 2);
	}

	/**
	 * Adds the lines of one tier of a family: a head, the buff in ink, and the debuff in red ink. The text comes from
	 * the language keys {@code <family key>.tier<N>.buff} and {@code .debuff}. A family with no keys, for example of a
	 * data pack, gets the text that the code makes from its effects.
	 */
	private static void tierLines(List<Component> lines, Registry<Family> families, Identifier id, int tier) {
		Family family = families.getValue(id);
		String key = new FamilyResult(FamilyResult.Kind.PURE, Optional.of(id), Optional.empty()).translationKey()
				+ ".tier" + tier;
		lines.add(Component.translatable("screen.originofspawns.notebook.families.tier",
				Component.translatable(new FamilyResult(FamilyResult.Kind.PURE, Optional.of(id), Optional.empty())
						.translationKey()), tier).withColor(BookArt.FADED_INK));
		net.minecraft.locale.Language language = net.minecraft.locale.Language.getInstance();
		if (language.has(key + ".buff") || language.has(key + ".debuff")) {
			if (language.has(key + ".buff")) {
				lines.add(Component.translatable(key + ".buff").withColor(BookArt.INK));
			}
			if (language.has(key + ".debuff")) {
				lines.add(Component.translatable(key + ".debuff").withColor(BookArt.RED_INK));
			}
			return;
		}
		if (family == null) {
			return;
		}
		Family.Tier effects = family.tiers().get(tier - 1);
		// An effect that changes nothing, such as the cost of a top tier that has none, has no line.
		for (var effect : effects.buffs()) {
			if (!EffectText.isNone(effect)) {
				lines.add(EffectText.of(effect).copy().withColor(BookArt.INK));
			}
		}
		for (var effect : effects.debuffs()) {
			if (!EffectText.isNone(effect)) {
				lines.add(EffectText.of(effect).copy().withColor(BookArt.RED_INK));
			}
		}
	}

	// The History tab: the chart of the 5 top genes over the last days.

	private void drawHistory(GuiGraphicsExtractor graphics, Font font, NotebookPayload.Page page) {
		int x = screen.rightX();
		int y = screen.contentTop();
		NotebookPayload.History history = page.history().stream().filter(line -> line.category() == screen.category())
				.findFirst().orElse(null);
		if (history == null || history.days() == 0 || history.genes().isEmpty()) {
			BookArt.wrapped(graphics, font, Component.translatable("screen.originofspawns.notebook.history.none"), x, y,
					screen.pageWidth(), BookArt.PENCIL, 3);
			return;
		}
		int left = x + 16;
		int top = y + 4;
		int right = x + screen.pageWidth() - 3;
		int bottom = top + CHART_HEIGHT;
		int days = history.days();
		// The gray bands of the extinct days.
		int start = -1;
		for (int day = 0; day <= days; day++) {
			boolean extinct = day < days && history.extinct().get(day);
			if (extinct && start < 0) {
				start = day;
			} else if (!extinct && start >= 0) {
				int x0 = dayX(start, days, left, right) - 1;
				int x1 = dayX(day - 1, days, left, right) + 2;
				graphics.fill(x0, top, x1, bottom, 0x40707070);
				Component word = Component.translatable("screen.originofspawns.notebook.history.extinct");
				if (font.width(word) <= x1 - x0) {
					graphics.text(font, word, (x0 + x1 - font.width(word)) / 2, top + 2, BookArt.FADED_INK, false);
				} else {
					graphics.text(font, "†", (x0 + x1) / 2 - 2, top + 2, BookArt.FADED_INK, false);
				}
				start = -1;
			}
		}
		// The axes, with a mark at 50%.
		BookArt.line(graphics, left - 1, top, left - 1, bottom, BookArt.INK);
		BookArt.line(graphics, left - 1, bottom, right, bottom, BookArt.INK);
		for (int i = left; i < right; i += 3) {
			graphics.fill(i, (top + bottom) / 2, i + 1, (top + bottom) / 2 + 1, BookArt.PENCIL);
		}
		graphics.text(font, "100", x - 2, top - 3, BookArt.FADED_INK, false);
		graphics.text(font, "50", x + 3, (top + bottom) / 2 - 4, BookArt.FADED_INK, false);
		graphics.text(font, "0", x + 9, bottom - 4, BookArt.FADED_INK, false);
		Component first = Component.translatable("screen.originofspawns.notebook.history.day", history.firstDay());
		Component last = Component.translatable("screen.originofspawns.notebook.history.day", history.firstDay() + days - 1);
		graphics.text(font, first, left, bottom + 3, BookArt.FADED_INK, false);
		graphics.text(font, last, right - font.width(last), bottom + 3, BookArt.FADED_INK, false);
		drawFossilPoints(graphics, page, history, left, right, bottom);
		// The lines, with a dot at the end of each. The legend under the chart gives the full names.
		int legend = bottom + 16;
		// Each line has the color of its family. A second line of one family has a darker color of the same hue.
		var access = net.minecraft.client.Minecraft.getInstance().level.registryAccess();
		var geneRegistry = access.lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE);
		List<Integer> colors = io.github.stivengjekaj.originofspawns.definition.FamilyColors.lines(history.genes(), id -> {
			var found = geneRegistry.getValue(id);
			return found == null ? null : found.family();
		}, access.lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.FAMILY));
		for (int gene = 0; gene < history.genes().size(); gene++) {
			int color = 0xFF000000 | colors.get(gene);
			int px = -1;
			int py = -1;
			for (int day = 0; day < days; day++) {
				int dx = dayX(day, days, left, right);
				int dy = bottom - Math.round(history.value(gene, day) * (bottom - top));
				if (px >= 0) {
					BookArt.line(graphics, px, py, dx, dy, color);
				} else {
					graphics.fill(dx, dy, dx + 1, dy + 1, color);
				}
				px = dx;
				py = dy;
			}
			graphics.fill(px - 1, py - 1, px + 2, py + 2, color);
			graphics.fill(x, legend + 3, x + 10, legend + 5, color);
			Identifier id = history.genes().get(gene);
			legend = BookArt.wrapped(graphics, font, geneName(id), x + 14, legend, screen.pageWidth() - 14,
					knownGene(id) ? color : BookArt.PENCIL, 2) + 1;
		}
	}

	// The fossil points: one bone mark on the chart for each fossil that the player found of the species in the category.

	private static final int BONE_MARK = 0xFF6B5B45;

	private List<io.github.stivengjekaj.originofspawns.fossil.FossilData> fossilPoints(NotebookPayload.Page page) {
		var fossils = screen.fossils();
		if (fossils == null) {
			return List.of();
		}
		return fossils.fossils().stream().filter(fossil -> fossil.species().equals(page.species())
				&& fossil.category().filter(screen.category()::equals).isPresent()).toList();
	}

	/**
	 * Returns the x of the point of a fossil. A fossil from before the first day of the chart stands at its left edge.
	 */
	private static int fossilX(io.github.stivengjekaj.originofspawns.fossil.FossilData fossil, NotebookPayload.History history,
			int left, int right) {
		long day = fossil.day() - history.firstDay();
		return dayX((int) Math.clamp(day, 0L, history.days() - 1L), history.days(), left, right);
	}

	private NotebookPayload.History history(NotebookPayload.Page page) {
		return page.history().stream().filter(line -> line.category() == screen.category()).findFirst().orElse(null);
	}

	private void initFossilPoints(NotebookPayload.Page page) {
		NotebookPayload.History history = history(page);
		if (history == null || history.days() == 0 || history.genes().isEmpty()) {
			return;
		}
		int left = screen.rightX() + 16;
		int right = screen.rightX() + screen.pageWidth() - 3;
		int bottom = screen.contentTop() + 4 + CHART_HEIGHT;
		for (var fossil : fossilPoints(page)) {
			int px = fossilX(fossil, history, left, right);
			Component tip = Component.translatable(FossilBookPages.KEYS + "entry", fossil.day(),
					Component.translatable(FossilBookPages.KEYS + "category." + screen.category().getSerializedName()),
					Component.translatable(fossil.family().translationKey()));
			screen.hit(px - 2, bottom - 7, 5, 5, tip, ignored -> {
				FossilBookPages.select(page.species());
				screen.show(NotebookScreen.Chapter.FOSSILS);
			});
		}
	}

	private void drawFossilPoints(GuiGraphicsExtractor graphics, NotebookPayload.Page page, NotebookPayload.History history,
			int left, int right, int bottom) {
		for (var fossil : fossilPoints(page)) {
			int px = fossilX(fossil, history, left, right);
			graphics.fill(px - 1, bottom - 6, px + 2, bottom - 3, fossil.lost() ? BookArt.GOLD_INK : BONE_MARK);
		}
	}

	private static int dayX(int day, int days, int left, int right) {
		return days <= 1 ? left : left + Math.round(day * (right - 1 - left) / (float) (days - 1));
	}

	// The Tree tab: the day of the split of each family in the category.

	private void drawTree(GuiGraphicsExtractor graphics, Font font, NotebookPayload.Page page) {
		int x = screen.rightX();
		int width = screen.pageWidth();
		int top = screen.contentTop();
		int axis = screen.contentBottom() - 12;
		long today = Math.max(1L, screen.today());
		Map<String, Long> splits = new LinkedHashMap<>();
		page.splits().stream().filter(split -> split.category() == screen.category())
				.sorted(Comparator.comparingLong(NotebookPayload.Split::day).thenComparing(NotebookPayload.Split::family))
				.forEach(split -> splits.put(split.family(), split.day()));
		// The names stand in a column at the left. The time line runs from day 0 to today at the right.
		int labels = 58;
		int x0 = x + labels + 2;
		int x1 = x + width - 2;
		int trunk = top + 4;
		graphics.text(font, BookArt.fit(font, ContentsPages.name(page.species()).getString(), labels), x, trunk - 4,
				BookArt.INK, false);
		BookArt.line(graphics, x0, trunk, x1, trunk, BookArt.INK);
		graphics.fill(x0 - 1, trunk - 1, x0 + 2, trunk + 2, BookArt.INK);
		BookArt.line(graphics, x0, axis, x1, axis, BookArt.FADED_INK);
		BookArt.line(graphics, x0, axis, x0, axis + 2, BookArt.FADED_INK);
		BookArt.line(graphics, x1, axis, x1, axis + 2, BookArt.FADED_INK);
		graphics.text(font, Component.translatable("screen.originofspawns.notebook.history.day", 0), x0, axis + 4,
				BookArt.FADED_INK, false);
		Component now = Component.translatable("screen.originofspawns.notebook.history.day", today);
		graphics.text(font, now, x1 - font.width(now) + 1, axis + 4, BookArt.FADED_INK, false);
		if (splits.isEmpty()) {
			BookArt.wrapped(graphics, font, Component.translatable("screen.originofspawns.notebook.tree.none"), x, trunk + 10,
					width, BookArt.PENCIL, 3);
			return;
		}
		int rows = Math.max(1, (axis - trunk - 8) / SPLIT_ROW);
		int row = 0;
		for (Map.Entry<String, Long> split : splits.entrySet()) {
			if (row >= rows) {
				graphics.text(font, Component.translatable("screen.originofspawns.notebook.tree.more", splits.size() - rows),
						x, axis - 9, BookArt.PENCIL, false);
				break;
			}
			int y = trunk + (row + 1) * SPLIT_ROW;
			int dx = x0 + Math.round(Math.min(split.getValue(), today) * (x1 - x0) / (float) today);
			Knowledge knowledge = knowledge(page, split.getKey());
			int color = knowledge == Knowledge.NONE ? BookArt.PENCIL : BookArt.INK;
			BookArt.line(graphics, dx, trunk, dx, y, color);
			BookArt.line(graphics, dx, y, x1, y, color);
			graphics.fill(dx - 1, y - 1, dx + 2, y + 2, color);
			if (knowledge != Knowledge.NONE) {
				graphics.text(font, BookArt.fit(font, Component.translatable(split.getKey()).getString(), labels), x, y - 4,
						BookArt.INK, false);
			} else {
				graphics.text(font, "???", x, y - 4, BookArt.PENCIL, false);
			}
			row++;
		}
	}
}
