package io.github.stivengjekaj.originofspawns.client.screen;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.InheritedGene;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPayload;
import io.github.stivengjekaj.originofspawns.player.PlayerActionPayload;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerNames;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

/**
 * The pages of the first start: the quote, the inheritance, the pick of the inherited gene, the pick of the school,
 * and for the host of a new world the pick of lineage mode. Escape closes the notebook, and the pages come back the
 * next time, until the player picks the gene and the school. A host that leaves the page of lineage mode keeps the
 * mode off.
 */
public class FirstStartScreen extends Screen {
	static final int PAPER = 0xFFE9DFC4;
	static final int INK = 0xFF3B2F22;
	static final int FADED_INK = 0xFF8A7A62;
	static final int SELECTED = 0x40A07840;
	private static final int PAGE_WIDTH = 360;
	private static final int PAGE_HEIGHT = 210;
	private static final int PADDING = 12;
	private static final int ROW_HEIGHT = 30;
	private static final int BUTTON_WIDTH = 60;
	/**
	 * The order of the player families and their inherited genes on page 3.
	 */
	static final List<String> GENES = List.of("masons_reach", "battle_blood", "long_stride", "stone_sense", "green_thumb");

	private final NotebookPayload payload;
	private int page;
	private int left;
	private int top;
	private int pageWidth;
	private int pageHeight;
	private Optional<Identifier> chosen = Optional.empty();

	public FirstStartScreen(NotebookPayload payload) {
		super(Component.translatable("item.originofspawns.beagle_notebook"));
		this.payload = payload;
		// A player that picked the gene but not the school comes back to the school page.
		this.page = data().inherited.isPresent() ? 3 : 0;
	}

	/**
	 * Returns the page of now, from 0 to 4. A test uses it.
	 */
	public int page() {
		return page;
	}

	/**
	 * Shows a page, from 0 to 4. A test uses it.
	 */
	public void show(int page) {
		this.page = Math.clamp(page, 0, 4);
		rebuildWidgets();
	}

	/**
	 * Marks an inherited gene as the choice, before the pick. A test uses it.
	 */
	public void choose(Identifier gene) {
		chosen = Optional.of(gene);
		rebuildWidgets();
	}

	/**
	 * Returns the evolution data of the local player, or empty data before the server sends it.
	 */
	public static PlayerEvolution data() {
		var player = Minecraft.getInstance().player;
		PlayerEvolution data = player == null ? null : player.getAttached(ModAttachments.PLAYER);
		return data == null ? new PlayerEvolution() : data;
	}

	@Override
	protected void init() {
		pageWidth = Math.min(PAGE_WIDTH, width - 8);
		pageHeight = Math.min(PAGE_HEIGHT, height - 8);
		left = (width - pageWidth) / 2;
		top = (height - pageHeight) / 2;
		int buttonY = top + pageHeight - PADDING - 16;
		int right = left + pageWidth - PADDING - BUTTON_WIDTH;
		if (page > 0 && page < 3) {
			addRenderableWidget(Button.builder(Component.translatable("screen.originofspawns.first_start.back"),
					button -> show(page - 1)).bounds(left + PADDING, buttonY, BUTTON_WIDTH, 16).build());
		}
		if (page < 2) {
			addRenderableWidget(Button.builder(Component.translatable("screen.originofspawns.first_start.next"),
					button -> show(page + 1)).bounds(right, buttonY, BUTTON_WIDTH, 16).build());
		}
		if (page == 2) {
			int y = top + PADDING + 16;
			for (String gene : GENES) {
				Identifier id = OriginOfSpawns.id(gene);
				Button row = Button.builder(Component.empty(), button -> choose(id))
						.bounds(left + PADDING, y, pageWidth - PADDING * 2, ROW_HEIGHT - 2).build();
				row.setAlpha(0.0F);
				addRenderableWidget(row);
				y += ROW_HEIGHT;
			}
			Button pick = Button.builder(Component.translatable("screen.originofspawns.first_start.pick"),
					button -> chosen.ifPresent(id -> send(PlayerActionPayload.Action.INHERITED, id.toString())))
					.bounds(right, buttonY, BUTTON_WIDTH, 16).build();
			pick.active = chosen.isPresent();
			addRenderableWidget(pick);
		}
		if (page == 4) {
			int columnWidth = (pageWidth - PADDING * 3) / 2;
			int y = top + pageHeight - PADDING - 16;
			// "Off" comes first: a player in a first world picks it.
			addRenderableWidget(Button.builder(Component.translatable("screen.originofspawns.first_start.lineage.off"),
					button -> pickMode(false)).bounds(left + PADDING, y, columnWidth, 16).build());
			addRenderableWidget(Button.builder(Component.translatable("screen.originofspawns.first_start.lineage.on"),
					button -> pickMode(true)).bounds(left + PADDING * 2 + columnWidth, y, columnWidth, 16).build());
		}
		if (page == 3) {
			int columnWidth = (pageWidth - PADDING * 3) / 2;
			int y = top + pageHeight - PADDING - 16;
			for (PlayerEvolution.School school : PlayerEvolution.School.values()) {
				int x = left + PADDING + school.ordinal() * (columnWidth + PADDING);
				addRenderableWidget(Button.builder(Component.translatable("school.originofspawns." + school.getSerializedName()),
						button -> send(PlayerActionPayload.Action.SCHOOL, school.getSerializedName()))
						.bounds(x, y, columnWidth, 16).build());
			}
		}
	}

	/**
	 * Picks lineage mode for the world, and opens the notebook. A test uses it.
	 */
	public void pickMode(boolean on) {
		send(PlayerActionPayload.Action.LINEAGE_MODE, on ? "on" : "off");
		Minecraft.getInstance().gui.setScreen(new NotebookScreen(payload, true));
	}

	/**
	 * Returns true when the first start needs the page of lineage mode.
	 */
	public static boolean asksMode(NotebookPayload payload) {
		return payload.familyTree().asksMode();
	}

	private static void send(PlayerActionPayload.Action action, String value) {
		ClientPlayNetworking.send(new PlayerActionPayload(action, 0, value));
	}

	@Override
	public void tick() {
		// The server confirms a pick through the player data. Then the next page opens.
		PlayerEvolution data = data();
		if (page == 2 && data.inherited.isPresent()) {
			show(3);
		} else if (page == 3 && data.school.isPresent()) {
			if (asksMode(payload)) {
				show(4);
			} else {
				Minecraft.getInstance().gui.setScreen(new NotebookScreen(payload, true));
			}
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		graphics.fill(left, top, left + pageWidth, top + pageHeight, PAPER);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		switch (page) {
			case 0 -> drawQuote(graphics);
			case 1 -> drawInheritance(graphics);
			case 2 -> drawGenes(graphics);
			case 3 -> drawSchools(graphics);
			default -> drawLineageMode(graphics);
		}
	}

	private int wrapped(GuiGraphicsExtractor graphics, Component text, int x, int y, int width, int color, boolean center) {
		for (FormattedCharSequence line : font.split(text, width)) {
			if (center) {
				graphics.text(font, line, x + (width - font.width(line)) / 2, y, color, false);
			} else {
				graphics.text(font, line, x, y, color, false);
			}
			y += font.lineHeight + 2;
		}
		return y;
	}

	private void drawQuote(GuiGraphicsExtractor graphics) {
		int width = pageWidth - PADDING * 6;
		int y = top + pageHeight / 3;
		y = wrapped(graphics, Component.translatable("screen.originofspawns.first_start.quote"), left + PADDING * 3, y,
				width, INK, true);
		y = wrapped(graphics, Component.translatable("screen.originofspawns.first_start.source"), left + PADDING * 3, y + 8,
				width, FADED_INK, true);
		// One line says what the mod does, under the quote.
		wrapped(graphics, Component.translatable("screen.originofspawns.first_start.summary"), left + PADDING * 3, y + 16,
				width, INK, true);
	}

	private void drawInheritance(GuiGraphicsExtractor graphics) {
		graphics.text(font, Component.translatable("screen.originofspawns.first_start.inheritance.title"),
				left + PADDING, top + PADDING, INK, false);
		wrapped(graphics, Component.translatable("screen.originofspawns.first_start.inheritance"), left + PADDING,
				top + PADDING + 20, pageWidth - PADDING * 2, INK, false);
	}

	private void drawGenes(GuiGraphicsExtractor graphics) {
		graphics.text(font, Component.translatable("screen.originofspawns.first_start.pick_gene"), left + PADDING,
				top + PADDING, INK, false);
		var genes = Minecraft.getInstance().player.registryAccess().lookupOrThrow(ModRegistries.INHERITED_GENE);
		int y = top + PADDING + 16;
		for (String name : GENES) {
			Identifier id = OriginOfSpawns.id(name);
			InheritedGene gene = genes.getValue(id);
			if (chosen.filter(id::equals).isPresent()) {
				graphics.fill(left + PADDING, y, left + pageWidth - PADDING, y + ROW_HEIGHT - 2, SELECTED);
			}
			int x = left + PADDING + 2;
			if (gene != null) {
				Identifier family = gene.family().identifier();
				icon(graphics, "family", family.getPath(), x, y + 6);
				graphics.text(font, Component.translatable(PlayerNames.familyKey(family)), x + 20, y + 2, INK, false);
			}
			icon(graphics, "inherited", name, x + 90, y + 6);
			graphics.text(font, Component.translatable(PlayerNames.inheritedKey(id)), x + 110, y + 2, INK, false);
			List<FormattedCharSequence> lines = font.split(Component.translatable(PlayerNames.inheritedKey(id) + ".desc"),
					pageWidth - PADDING * 2 - 112);
			int lineY = y + 12;
			for (FormattedCharSequence line : lines.subList(0, Math.min(2, lines.size()))) {
				graphics.text(font, line, x + 110, lineY, FADED_INK, false);
				lineY += font.lineHeight;
			}
			y += ROW_HEIGHT;
		}
	}

	private void drawSchools(GuiGraphicsExtractor graphics) {
		graphics.text(font, Component.translatable("screen.originofspawns.first_start.pick_school"), left + PADDING,
				top + PADDING, INK, false);
		int columnWidth = (pageWidth - PADDING * 3) / 2;
		for (PlayerEvolution.School school : PlayerEvolution.School.values()) {
			int x = left + PADDING + school.ordinal() * (columnWidth + PADDING);
			int y = top + PADDING + 24;
			graphics.text(font, Component.translatable("school.originofspawns." + school.getSerializedName()), x, y, INK, false);
			int bottom = wrapped(graphics, Component.translatable("screen.originofspawns.first_start." + school.getSerializedName()), x,
					y + 16, columnWidth, INK, false);
			wrapped(graphics, Component.translatable("screen.originofspawns.first_start.first_slot"), x, bottom + 6,
					columnWidth, FADED_INK, false);
		}
	}

	private void drawLineageMode(GuiGraphicsExtractor graphics) {
		graphics.text(font, Component.translatable("screen.originofspawns.first_start.lineage.title"), left + PADDING,
				top + PADDING, INK, false);
		int y = wrapped(graphics, Component.translatable("screen.originofspawns.first_start.lineage"), left + PADDING,
				top + PADDING + 20, pageWidth - PADDING * 2, INK, false);
		wrapped(graphics, Component.translatable("screen.originofspawns.first_start.lineage.first_world"), left + PADDING,
				y + 6, pageWidth - PADDING * 2, FADED_INK, false);
	}

	/**
	 * Draws a player icon of 16 by 16 pixels from {@code textures/gui/player/<kind>/<name>.png}.
	 */
	static void icon(GuiGraphicsExtractor graphics, String kind, String name, int x, int y) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, OriginOfSpawns.id("textures/gui/player/" + kind + "/" + name + ".png"),
				x, y, 0.0F, 0.0F, 16, 16, 16, 16);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
