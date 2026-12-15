package io.github.stivengjekaj.originofspawns.client.screen;

import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.museum.SequencerBlockEntity;
import io.github.stivengjekaj.originofspawns.museum.SequencerMenu;
import io.github.stivengjekaj.originofspawns.museum.Sequencing;
import io.github.stivengjekaj.originofspawns.museum.SpecimenJars;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The screen of the sequencer: the In, Dust, and Out slots, a progress bar, the lens, and the species and the day of
 * the item in the In slot. Code draws all of it.
 */
public class SequencerScreen extends AbstractContainerScreen<SequencerMenu> {
	private static final int WIDTH = 176;
	private static final int HEIGHT = 166;
	private static final int PANEL = 0xFFC6C6C6;
	private static final int LIGHT_EDGE = 0xFFFFFFFF;
	private static final int DARK_EDGE = 0xFF555555;
	private static final int SLOT = 0xFF8B8B8B;
	private static final int BAR = 0xFF373737;
	private static final int BAR_FILL = 0xFF5FD3E8;
	private static final int LENS_OFF = 0xFF2A2F33;
	private static final int LENS_ON = 0xFF8FF0FF;
	private static final int TEXT = 0xFF404040;

	public SequencerScreen(SequencerMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, WIDTH, HEIGHT);
		inventoryLabelY = SequencerMenu.INVENTORY_Y - 11;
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
		graphics.fill(x + 68, y + 30, x + 108, y + 38, BAR);
		graphics.fill(x + 68, y + 30, x + 68 + Math.round(40 * menu.progress()), y + 38, BAR_FILL);
		graphics.fill(x + 80, y + 52, x + 96, y + 68, DARK_EDGE);
		graphics.fill(x + 81, y + 53, x + 95, y + 67, menu.working() ? LENS_ON : LENS_OFF);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractLabels(graphics, mouseX, mouseY);
		ItemStack in = menu.slots.get(SequencerBlockEntity.IN).getItem();
		// The species and the day stand on 2 lines right of the lens, so a long name stays in the panel.
		Sequencing.read(in).ifPresent(read -> {
			int width = WIDTH - 100 - 6;
			graphics.text(font, font.plainSubstrByWidth(Sequencing.species(read.species()).getString(), width), 100, 52,
					TEXT, false);
			day(in).ifPresent(day -> graphics.text(font, Component.translatable("screen.originofspawns.sequencer.day", day),
					100, 62, TEXT, false));
		});
	}

	private static java.util.Optional<Long> day(ItemStack stack) {
		FossilData fossil = stack.get(ModComponents.FOSSIL);
		if (fossil != null) {
			return java.util.Optional.of(fossil.day());
		}
		var jar = SpecimenJars.data(stack);
		return jar.hasMob() ? java.util.Optional.of(jar.day()) : java.util.Optional.empty();
	}
}
