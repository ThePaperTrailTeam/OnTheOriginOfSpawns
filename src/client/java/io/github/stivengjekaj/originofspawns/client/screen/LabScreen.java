package io.github.stivengjekaj.originofspawns.client.screen;

import io.github.stivengjekaj.originofspawns.museum.LabBlock;
import io.github.stivengjekaj.originofspawns.museum.LabMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * The screen of the lab: the fossil, emerald, star, and egg slots, the progress bar, and the Revive and Restore
 * buttons. Code draws all of it.
 */
public class LabScreen extends AbstractContainerScreen<LabMenu> {
	private static final int WIDTH = 176;
	private static final int HEIGHT = 166;
	private static final int PANEL = 0xFFC6C6C6;
	private static final int LIGHT_EDGE = 0xFFFFFFFF;
	private static final int DARK_EDGE = 0xFF555555;
	private static final int SLOT = 0xFF8B8B8B;
	private static final int BAR = 0xFF373737;
	private static final int BAR_FILL = 0xFF7BD66A;
	private Button revive;
	private Button restore;

	public LabScreen(LabMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, WIDTH, HEIGHT);
		inventoryLabelY = LabMenu.INVENTORY_Y - 11;
	}

	@Override
	protected void init() {
		super.init();
		revive = Button.builder(Component.translatable("screen.originofspawns.lab.revive"),
				button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, LabMenu.REVIVE_BUTTON))
				.bounds(leftPos + 52, topPos + 50, 44, 16).build();
		restore = Button.builder(Component.translatable("screen.originofspawns.lab.restore"),
				button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, LabMenu.RESTORE_BUTTON))
				.bounds(leftPos + 98, topPos + 50, 52, 16).build();
		addRenderableWidget(revive);
		addRenderableWidget(restore);
		updateButtons();
	}

	private void updateButtons() {
		if (revive != null) {
			revive.active = menu.mode() != LabBlock.Mode.REVIVE;
			restore.active = menu.mode() != LabBlock.Mode.RESTORE && menu.restoreReady();
		}
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		updateButtons();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractBackground(graphics, mouseX, mouseY, a);
		int x = leftPos;
		int y = topPos;
		graphics.fill(x, y, x + WIDTH, y + HEIGHT, DARK_EDGE);
		graphics.fill(x, y, x + WIDTH - 1, y + HEIGHT - 1, LIGHT_EDGE);
		graphics.fill(x + 1, y + 1, x + WIDTH - 1, y + HEIGHT - 1, PANEL);
		for (Slot slot : menu.slots) {
			int sx = x + slot.x - 1;
			int sy = y + slot.y - 1;
			graphics.fill(sx, sy, sx + 18, sy + 18, LIGHT_EDGE);
			graphics.fill(sx, sy, sx + 17, sy + 17, DARK_EDGE);
			graphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, SLOT);
		}
		graphics.fill(x + 80, y + 26, x + 120, y + 34, BAR);
		graphics.fill(x + 80, y + 26, x + 80 + Math.round(40 * menu.progress()), y + 34, BAR_FILL);
	}
}
