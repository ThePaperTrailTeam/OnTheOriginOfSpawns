package io.github.stivengjekaj.originofspawns.client.screen;

import io.github.stivengjekaj.originofspawns.client.screen.book.BookArt;
import io.github.stivengjekaj.originofspawns.society.RoyalSocietyDeskBlockEntity;
import io.github.stivengjekaj.originofspawns.society.RoyalSocietyDeskMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * The screen of the Royal Society desk, in the style of the notebook: a page of paper in a leather edge, with the 4
 * notebook slots, the new pages of each, the cost, and the Share button.
 */
public class RoyalSocietyDeskScreen extends AbstractContainerScreen<RoyalSocietyDeskMenu> {
	private static final int WIDTH = 176;
	private static final int HEIGHT = 190;
	private static final int EDGE = 6;
	private static final int SLOT_FILL = 0xFFD9CCB0;
	private Button share;

	public RoyalSocietyDeskScreen(RoyalSocietyDeskMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, WIDTH, HEIGHT);
		inventoryLabelY = RoyalSocietyDeskMenu.INVENTORY_Y - 11;
	}

	@Override
	protected void init() {
		super.init();
		share = Button.builder(Component.translatable("screen.originofspawns.desk.share"),
				button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, RoyalSocietyDeskMenu.SHARE_BUTTON))
				.bounds(leftPos + WIDTH - 8 - 56, topPos + 74, 56, 16).build();
		addRenderableWidget(share);
		updateShare();
	}

	private void updateShare() {
		if (share != null) {
			share.active = menu.cost() > 0;
		}
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		updateShare();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractBackground(graphics, mouseX, mouseY, a);
		BookArt.nineSlice(graphics, BookArt.BOOK, BookArt.BOOK_SIZE, BookArt.BOOK_SIZE, BookArt.BOOK_BORDER,
				leftPos - EDGE, topPos - EDGE, WIDTH + EDGE * 2, HEIGHT + EDGE * 2);
		for (Slot slot : menu.slots) {
			int x = leftPos + slot.x - 1;
			int y = topPos + slot.y - 1;
			graphics.fill(x, y, x + 18, y + 18, SLOT_FILL);
			graphics.outline(x, y, 18, 18, slot.index < RoyalSocietyDeskBlockEntity.SLOTS ? BookArt.INK : BookArt.FADED_INK);
		}
		BookArt.line(graphics, leftPos + 8, topPos + RoyalSocietyDeskMenu.INVENTORY_Y - 16, leftPos + WIDTH - 9,
				topPos + RoyalSocietyDeskMenu.INVENTORY_Y - 16, BookArt.PENCIL);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		graphics.text(font, title, titleLabelX, titleLabelY, BookArt.INK, false);
		graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, BookArt.FADED_INK, false);
		graphics.text(font, BookArt.fit(font, Component.translatable("screen.originofspawns.desk.hint").getString(), WIDTH - 16),
				8, 18, BookArt.FADED_INK, false);
		for (int i = 0; i < RoyalSocietyDeskBlockEntity.SLOTS; i++) {
			Slot slot = menu.slots.get(i);
			if (!slot.hasItem()) {
				continue;
			}
			int count = menu.newPages(i);
			Component text = Component.translatable("screen.originofspawns.desk.new_pages", count);
			graphics.text(font, text, slot.x + 8 - font.width(text) / 2, slot.y + 20, count > 0 ? BookArt.INK : BookArt.PENCIL,
					false);
		}
		int cost = menu.cost();
		Component costText = cost > 0 ? Component.translatable("screen.originofspawns.desk.cost", cost)
				: Component.translatable("screen.originofspawns.desk.no_cost");
		graphics.text(font, costText, 8, 78, cost > 0 ? BookArt.INK : BookArt.PENCIL, false);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractRenderState(graphics, mouseX, mouseY, a);
		for (int i = 0; i < RoyalSocietyDeskBlockEntity.SLOTS; i++) {
			Slot slot = menu.slots.get(i);
			int x = leftPos + slot.x;
			int y = topPos + slot.y + 18;
			if (slot.hasItem() && mouseX >= x - 4 && mouseX < x + 20 && mouseY >= y && mouseY < y + 10) {
				graphics.setTooltipForNextFrame(font, Component.translatable("screen.originofspawns.desk.new_pages.tooltip",
						menu.newPages(i)), mouseX, mouseY);
			}
		}
	}
}
