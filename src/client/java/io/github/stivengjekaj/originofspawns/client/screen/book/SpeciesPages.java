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
import io.github.stivengjekaj.originofspawns.notebook.Knowledge;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPayload;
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
	private static final int SKETCH_HEIGHT = 84;
	private static final int ROW_HEIGHT = 11;
	private static final int TREE_ROW = 22;
	private static final int SPLIT_ROW = 14;
	private static final int CHART_HEIGHT = 112;
	private static final int CHART_WIDTH = 80;
	private static final int SKETCH_GENES = 5;

	private final NotebookScreen screen;
	private LivingEntity sketch;
	private String sketchKey = "";
	private float yaw = 30.0F;
	private boolean dragging;
	private int scroll;
	private int maxScroll;
	private String selectedFamily;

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
	}

	private static RegistryAccess access() {
		return Minecraft.getInstance().level.registryAccess();
	}

	private int sketchTop() {
		return screen.leftBodyTop();
	}

	// The left page.

	public void init() {
		NotebookPayload.Page page = screen.speciesPage();
		if (page == null) {
			return;
		}
		int x = screen.leftX();
		int y = sketchTop() + SKETCH_HEIGHT + 4;
		int gap = 2;
		int columns = 3;
		int width = (screen.pageWidth() - gap * (columns - 1)) / columns;
		// The sketch takes the drag. Its button only shows the hint.
		screen.hit(x, sketchTop(), screen.pageWidth(), SKETCH_HEIGHT,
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
		if (screen.speciesTab() == NotebookScreen.SpeciesTab.FAMILIES) {
			initFamilies(page);
		}
	}

	private boolean inSketch(double mouseX, double mouseY) {
		return mouseX >= screen.leftX() && mouseX < screen.leftX() + screen.pageWidth() && mouseY >= sketchTop()
				&& mouseY < sketchTop() + SKETCH_HEIGHT;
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

	private void drawSketch(GuiGraphicsExtractor graphics, Font font, NotebookPayload.Page page) {
		int x = screen.leftX();
		int y = sketchTop();
		int width = screen.pageWidth();
		BookArt.frame(graphics, x, y, width, SKETCH_HEIGHT, BookArt.FADED_INK);
		LivingEntity entity = sketch(page);
		if (entity != null) {
			drawEntity(graphics, entity, x + 1, y + 1, x + width - 1, y + SKETCH_HEIGHT - 1);
		}
		int below = y + SKETCH_HEIGHT + 32;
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
	 * Draws the mob in the box, turned by the yaw of the sketch.
	 */
	private void drawEntity(GuiGraphicsExtractor graphics, LivingEntity entity, int x0, int y0, int x1, int y1) {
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
		return FirstStartScreen.data().knownGenes.contains(gene);
	}

	private static Component geneName(Identifier gene) {
		return knownGene(gene) ? MobInfo.geneName(gene) : Component.literal("???");
	}

	// The Genes tab: a bar for each category, with the genes in the order of the selected category.

	private void drawGenes(GuiGraphicsExtractor graphics, Font font, NotebookPayload.Page page, int mouseX, int mouseY) {
		int x = screen.rightX();
		int y = screen.contentTop();
		int width = screen.pageWidth();
		int count = BiomeCategory.values().length;
		int cell = 12;
		int nameWidth = width - cell * count - 2;
		List<Map.Entry<Identifier, Float>> rows = ranked(page, screen.category());
		Map<Identifier, Map<BiomeCategory, Float>> all = new HashMap<>();
		for (NotebookPayload.Entry entry : page.entries()) {
			all.computeIfAbsent(entry.gene(), gene -> new EnumMap<>(BiomeCategory.class)).put(entry.category(), entry.frequency());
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
				for (BiomeCategory category : BiomeCategory.values()) {
					tip.append("\n").append(Component.translatable("biome_category.originofspawns."
							+ category.getSerializedName() + ".short")).append(": " + Math.round(
							all.get(gene).getOrDefault(category, 0.0F) * 100.0F) + "%");
				}
				graphics.setTooltipForNextFrame(font, tip, mouseX, mouseY);
			}
			graphics.text(font, BookArt.fit(font, geneName(gene).getString(), nameWidth), x, rowY,
					known ? BookArt.INK : BookArt.PENCIL, false);
			for (BiomeCategory category : BiomeCategory.values()) {
				int cx = x + nameWidth + 2 + category.ordinal() * cell + 1;
				float frequency = all.get(gene).getOrDefault(category, 0.0F);
				BookArt.line(graphics, cx, rowY + 6, cx + cell - 3, rowY + 6, BookArt.PENCIL);
				int length = Math.round(frequency * (cell - 2));
				if (length > 0) {
					graphics.fill(cx, rowY + 3, cx + length, rowY + 7,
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

	// The Families tab: the family tree.

	/**
	 * One family of the tree: its result, and its place.
	 */
	private record Node(FamilyResult result, int x, int y, int width, int height) {
		String key() {
			return result.translationKey();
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

	private int treeRowY(int index) {
		return screen.contentTop() + 6 + index * TREE_ROW;
	}

	private List<Node> nodes(NotebookPayload.Page page) {
		List<Identifier> majors = majors(page);
		int x = screen.rightX();
		int width = screen.pageWidth();
		List<Node> nodes = new ArrayList<>();
		for (int i = 0; i < majors.size(); i++) {
			int y = treeRowY(i);
			nodes.add(new Node(new FamilyResult(FamilyResult.Kind.PURE, Optional.of(majors.get(i)), Optional.empty()),
					x + 14, y - 5, 74, 11));
			int twig = 0;
			for (Identifier sub : majors) {
				if (!sub.equals(majors.get(i))) {
					nodes.add(new Node(new FamilyResult(FamilyResult.Kind.MINOR, Optional.of(majors.get(i)), Optional.of(sub)),
							x + 92 + twig * 8, y, 6, 6));
					twig++;
				}
			}
		}
		int link = 0;
		for (int i = 0; i < majors.size(); i++) {
			for (int j = i + 1; j < majors.size(); j++) {
				int lx = x + width - 30 + link * 3;
				nodes.add(new Node(new FamilyResult(FamilyResult.Kind.HYBRID, Optional.of(majors.get(i)),
						Optional.of(majors.get(j))), lx, treeRowY(i), 2, treeRowY(j) - treeRowY(i) + 1));
				link++;
			}
		}
		return nodes;
	}

	private void initFamilies(NotebookPayload.Page page) {
		for (Node node : nodes(page)) {
			Knowledge knowledge = knowledge(page, node.key());
			Component tip = knowledge == Knowledge.NONE ? Component.literal("???") : Component.translatable(node.key());
			screen.hit(node.x(), node.y(), node.width(), node.height(), tip, button -> {
				selectedFamily = node.key();
				screen.rebuild();
			});
		}
	}

	private void drawFamilies(GuiGraphicsExtractor graphics, Font font, NotebookPayload.Page page, int mouseX, int mouseY) {
		int x = screen.rightX();
		List<Identifier> majors = majors(page);
		if (majors.isEmpty()) {
			graphics.text(font, Component.translatable("screen.originofspawns.notebook.no_genes"), x, screen.contentTop(),
					BookArt.PENCIL, false);
			return;
		}
		int top = treeRowY(0);
		int bottom = treeRowY(majors.size() - 1);
		BookArt.line(graphics, x + 4, top, x + 4, bottom, BookArt.INK);
		graphics.fill(x + 2, (top + bottom) / 2 - 1, x + 6, (top + bottom) / 2 + 2, BookArt.INK);
		for (Node node : nodes(page)) {
			Knowledge knowledge = knowledge(page, node.key());
			int color = knowledge == Knowledge.NONE ? BookArt.PENCIL : BookArt.INK;
			boolean selected = node.key().equals(selectedFamily);
			switch (node.result().kind()) {
				case PURE -> {
					int y = node.y() + 5;
					BookArt.line(graphics, x + 4, y, x + 13, y, BookArt.INK);
					if (knowledge == Knowledge.NONE) {
						BookArt.line(graphics, x + 14, y, x + 88, y, BookArt.PENCIL);
					} else {
						graphics.text(font, BookArt.fit(font, Component.translatable(node.key()).getString(), 72), x + 16,
								node.y() + 1, selected ? BookArt.RED_INK : BookArt.INK, false);
					}
					BookArt.line(graphics, x + 89, y, x + screen.pageWidth() - 32, y, color);
				}
				case MINOR -> BookArt.line(graphics, node.x(), node.y(), node.x() + 3, node.y() + 4,
						selected ? BookArt.RED_INK : color);
				default -> {
					BookArt.line(graphics, node.x(), node.y(), node.x(), node.y() + node.height() - 1,
							selected ? BookArt.RED_INK : color);
					BookArt.line(graphics, node.x() - 1, node.y(), node.x() + 1, node.y(), selected ? BookArt.RED_INK : color);
					BookArt.line(graphics, node.x() - 1, node.y() + node.height() - 1, node.x() + 1,
							node.y() + node.height() - 1, selected ? BookArt.RED_INK : color);
				}
			}
		}
		int y = treeRowY(majors.size() - 1) + 12;
		BookArt.line(graphics, x, y, x + screen.pageWidth() - 1, y, BookArt.PENCIL);
		y += 4;
		if (selectedFamily == null) {
			BookArt.wrapped(graphics, font, Component.translatable("screen.originofspawns.notebook.families.pick"), x, y,
					screen.pageWidth(), BookArt.PENCIL, 3);
			return;
		}
		drawFamily(graphics, font, page, majors, y);
	}

	/**
	 * Draws the selected family: its name, the effects of its tiers, and its genes.
	 */
	private void drawFamily(GuiGraphicsExtractor graphics, Font font, NotebookPayload.Page page, List<Identifier> majors,
			int y) {
		int x = screen.rightX();
		int width = screen.pageWidth();
		Node node = nodes(page).stream().filter(one -> one.key().equals(selectedFamily)).findFirst().orElse(null);
		Knowledge knowledge = knowledge(page, selectedFamily);
		if (node == null || knowledge == Knowledge.NONE) {
			graphics.text(font, "???", x, y, BookArt.PENCIL, false);
			return;
		}
		graphics.text(font, Component.translatable(selectedFamily), x, y, BookArt.INK, false);
		y += 10;
		Registry<Family> families = access().lookupOrThrow(ModRegistries.FAMILY);
		FamilyResult result = node.result();
		List<Component> lines = new ArrayList<>();
		switch (result.kind()) {
			case PURE -> tierLines(lines, families, result.first().orElseThrow(), 3);
			case MINOR -> {
				tierLines(lines, families, result.first().orElseThrow(), 2);
				tierLines(lines, families, result.second().orElseThrow(), 1);
			}
			default -> {
				tierLines(lines, families, result.first().orElseThrow(), 2);
				tierLines(lines, families, result.second().orElseThrow(), 2);
			}
		}
		int bottom = screen.contentBottom() - 19;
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
				names.add(knowledge == Knowledge.KNOWN ? geneName(entry.getKey()).getString() : "???");
			}
		}
		BookArt.wrapped(graphics, font, Component.translatable("screen.originofspawns.notebook.families.genes",
				String.join(", ", names)), x, Math.min(y, bottom), width, BookArt.INK, 2);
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
		for (var effect : effects.buffs()) {
			lines.add(EffectText.of(effect).copy().withColor(BookArt.INK));
		}
		for (var effect : effects.debuffs()) {
			lines.add(EffectText.of(effect).copy().withColor(BookArt.RED_INK));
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
		int right = left + CHART_WIDTH;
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
		// The lines, and their labels at their ends, apart from each other.
		List<int[]> ends = new ArrayList<>();
		for (int gene = 0; gene < history.genes().size(); gene++) {
			int color = BookArt.LINE_INKS[gene % BookArt.LINE_INKS.length];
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
			ends.add(new int[] {gene, py});
		}
		ends.sort(Comparator.comparingInt(end -> end[1]));
		int labelX = right + 4;
		int next = top - 4;
		for (int[] end : ends) {
			int labelY = Math.max(end[1] - 4, next);
			labelY = Math.min(labelY, bottom - 4);
			next = labelY + 9;
			int color = BookArt.LINE_INKS[end[0] % BookArt.LINE_INKS.length];
			BookArt.line(graphics, right + 1, end[1], labelX - 1, labelY + 4, color);
			Identifier gene = history.genes().get(end[0]);
			graphics.text(font, BookArt.fit(font, geneName(gene).getString(), x + screen.pageWidth() - labelX), labelX,
					labelY, color, false);
		}
		BookArt.wrapped(graphics, font, Component.translatable("screen.originofspawns.notebook.history.note"), x,
				bottom + 16, screen.pageWidth(), BookArt.PENCIL, 3);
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
