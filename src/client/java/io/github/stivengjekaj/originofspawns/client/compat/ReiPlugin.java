package io.github.stivengjekaj.originofspawns.client.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.plugin.common.displays.DefaultInformationDisplay;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The REI plugin: the categories of the sequencer and the lab, and an info page for each item of the mod. Each category
 * is a display only, with no transfer of items. REI loads the plugin only when it is present. REI shows the vanilla
 * crafting recipes of the mod with no code.
 */
public class ReiPlugin implements REIClientPlugin {
	public static final CategoryIdentifier<Shown> SEQUENCER = CategoryIdentifier.of(OriginOfSpawns.id("sequencer"));
	public static final CategoryIdentifier<Shown> REVIVE = CategoryIdentifier.of(OriginOfSpawns.id("lab_revive"));
	public static final CategoryIdentifier<Shown> RESTORE = CategoryIdentifier.of(OriginOfSpawns.id("lab_restore"));
	private static final String KEYS = "rei.originofspawns.";

	@Override
	public void registerCategories(CategoryRegistry registry) {
		registry.add(new TextCategory(SEQUENCER, "sequencer", ModItems.SEQUENCER));
		registry.add(new TextCategory(REVIVE, "lab_revive", ModItems.LAB));
		registry.add(new TextCategory(RESTORE, "lab_restore", ModItems.LAB));
		registry.addWorkstations(SEQUENCER, EntryStacks.of(ModItems.SEQUENCER));
		registry.addWorkstations(REVIVE, EntryStacks.of(ModItems.LAB));
		registry.addWorkstations(RESTORE, EntryStacks.of(ModItems.LAB));
	}

	@Override
	public void registerDisplays(DisplayRegistry registry) {
		EntryIngredient sample = EntryIngredient.of(EntryStacks.of(ModItems.FOSSIL), EntryStacks.of(ModItems.SPECIMEN_JAR),
				EntryStacks.of(Items.ROTTEN_FLESH));
		registry.add(new Shown(SEQUENCER, List.of(sample, EntryIngredients.of(Items.REDSTONE)),
				List.of(EntryIngredient.of(EntryStacks.of(ModItems.FOSSIL), EntryStacks.of(ModItems.SPECIMEN_JAR))),
				"sequencer.text"));
		registry.add(new Shown(REVIVE, List.of(EntryIngredients.of(ModItems.FOSSIL), EntryIngredients.of(Items.EMERALD, 8)),
				List.of(EntryIngredients.of(Items.ZOMBIE_SPAWN_EGG)), "lab_revive.text"));
		registry.add(new Shown(RESTORE, List.of(EntryIngredients.of(ModItems.FOSSIL), EntryIngredients.of(Items.NETHER_STAR),
				EntryIngredients.of(Items.EMERALD, 8)), List.of(), "lab_restore.text"));
		for (Item item : List.of(ModItems.SPECIMEN_JAR, ModItems.DISPLAY_CASE, ModItems.FOSSIL, ModItems.BEAGLE_NOTEBOOK,
				ModItems.FIELD_NOTES, ModItems.RARE_FIELD_NOTES, ModItems.FINCH_SPAWN_EGG)) {
			String path = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getPath();
			registry.add(DefaultInformationDisplay.createFromEntry(EntryStacks.of(item), new ItemStack(item).getHoverName())
					.line(Component.translatable(KEYS + "info." + path)));
		}
	}

	/**
	 * A display of a category: its inputs, its outputs, and its text.
	 */
	public static final class Shown extends BasicDisplay {
		private final CategoryIdentifier<Shown> category;
		private final String text;

		public Shown(CategoryIdentifier<Shown> category, List<EntryIngredient> inputs, List<EntryIngredient> outputs,
				String text) {
			super(inputs, outputs, Optional.empty());
			this.category = category;
			this.text = text;
		}

		public Component text() {
			return Component.translatable(KEYS + text);
		}

		@Override
		public CategoryIdentifier<?> getCategoryIdentifier() {
			return category;
		}

		@Override
		public DisplaySerializer<? extends me.shedaniel.rei.api.common.display.Display> getSerializer() {
			// A display of the client only: REI does not send it.
			return null;
		}
	}

	/**
	 * A category with a row of inputs, an arrow, the outputs, and a line of text under them.
	 */
	public static final class TextCategory implements DisplayCategory<Shown> {
		/** The width of the panel. */
		public static final int PANEL_WIDTH = 150;
		/** The lines of text under the row. */
		public static final int TEXT_LINES = 2;
		/** The width of the panel that the text keeps free at its two sides together. */
		public static final int TEXT_MARGIN = 12;
		private static final int LINE_HEIGHT = 10;

		private final CategoryIdentifier<Shown> id;
		private final String key;
		private final Item icon;

		TextCategory(CategoryIdentifier<Shown> id, String key, Item icon) {
			this.id = id;
			this.key = key;
			this.icon = icon;
		}

		@Override
		public CategoryIdentifier<? extends Shown> getCategoryIdentifier() {
			return id;
		}

		@Override
		public Component getTitle() {
			return Component.translatable(KEYS + key);
		}

		@Override
		public Renderer getIcon() {
			return EntryStacks.of(icon);
		}

		@Override
		public int getDisplayWidth(Shown display) {
			return PANEL_WIDTH;
		}

		@Override
		public int getDisplayHeight() {
			return 34 + TEXT_LINES * LINE_HEIGHT + 4;
		}

		@Override
		public List<Widget> setupDisplay(Shown display, Rectangle bounds) {
			List<Widget> widgets = new ArrayList<>();
			widgets.add(Widgets.createRecipeBase(bounds));
			int x = bounds.x + 8;
			int y = bounds.y + 8;
			for (EntryIngredient input : display.getInputEntries()) {
				widgets.add(Widgets.createSlot(new Point(x, y)).entries(input).markInput());
				x += 20;
			}
			widgets.add(Widgets.createArrow(new Point(x + 4, y)));
			x += 34;
			if (display.getOutputEntries().isEmpty()) {
				widgets.add(Widgets.createLabel(new Point(x + 30, y + 5), Component.translatable(KEYS + "no_item")));
			}
			for (EntryIngredient output : display.getOutputEntries()) {
				widgets.add(Widgets.createResultSlotBackground(new Point(x, y)));
				widgets.add(Widgets.createSlot(new Point(x, y)).entries(output).disableBackground().markOutput());
				x += 26;
			}
			int lineY = bounds.y + 34;
			for (Component line : textLines(Minecraft.getInstance().font, display.text(), bounds.width - TEXT_MARGIN)) {
				widgets.add(Widgets.createLabel(new Point(bounds.getCenterX(), lineY), line));
				lineY += LINE_HEIGHT;
			}
			return widgets;
		}
	}

	/**
	 * Returns the text in lines that fit the width. The panel has room for {@link TextCategory#TEXT_LINES} lines.
	 */
	public static List<Component> textLines(Font font, Component text, int width) {
		return font.getSplitter().splitLines(text, width, Style.EMPTY).stream()
				.map(line -> (Component) Component.literal(line.getString())).toList();
	}
}
