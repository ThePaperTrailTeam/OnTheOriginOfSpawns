package io.github.stivengjekaj.originofspawns.client.screen;

import io.github.stivengjekaj.originofspawns.client.screen.book.BookArt;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPayload;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The 3 pages of field notes of the author of a notebook from the voyage, in the voice of Darwin. The last page opens
 * the notebook of the reader.
 */
public class VoyagePagesScreen extends Screen {
	/** The number of pages of the author. */
	public static final int PAGES = 3;
	private static final int MARGIN = 12;

	private final String author;
	private final NotebookPayload notebook;
	private int spread;
	private int bookX;
	private int bookY;

	public VoyagePagesScreen(String author, NotebookPayload notebook) {
		super(Component.translatable("notebook.originofspawns.voyage.title", author));
		this.author = author;
		this.notebook = notebook;
	}

	public int spread() {
		return spread;
	}

	@Override
	protected void init() {
		bookX = (width - NotebookScreen.BOOK_WIDTH) / 2;
		bookY = (height - NotebookScreen.BOOK_HEIGHT) / 2;
		int bottom = bookY + NotebookScreen.BOOK_HEIGHT - BookArt.BOOK_BORDER - 16;
		Button back = Button.builder(Component.literal("<"), button -> turn(spread - 1))
				.bounds(bookX + BookArt.BOOK_BORDER + MARGIN, bottom, 14, 12).build();
		back.active = spread > 0;
		addRenderableWidget(back);
		if (spread == 0) {
			addRenderableWidget(Button.builder(Component.literal(">"), button -> turn(spread + 1))
					.bounds(bookX + NotebookScreen.BOOK_WIDTH - BookArt.BOOK_BORDER - MARGIN - 14, bottom, 14, 12).build());
		} else {
			addRenderableWidget(Button.builder(Component.translatable("notebook.originofspawns.voyage.own"),
					button -> openNotebook()).bounds(bookX + NotebookScreen.BOOK_WIDTH - BookArt.BOOK_BORDER - MARGIN - 110,
					bottom, 110, 12).build());
		}
	}

	private void turn(int to) {
		spread = Math.max(0, Math.min(1, to));
		rebuildWidgets();
	}

	/**
	 * Opens the notebook of the reader, after the pages of the author.
	 */
	public void openNotebook() {
		minecraft.gui.setScreen(new NotebookScreen(notebook));
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		BookArt.nineSlice(graphics, BookArt.BOOK, BookArt.BOOK_SIZE, BookArt.BOOK_SIZE, BookArt.BOOK_BORDER, bookX, bookY,
				NotebookScreen.BOOK_WIDTH, NotebookScreen.BOOK_HEIGHT);
		BookArt.tile(graphics, BookArt.FOLD, BookArt.FOLD_WIDTH, BookArt.FOLD_HEIGHT, 0, 0, BookArt.FOLD_WIDTH,
				BookArt.FOLD_HEIGHT, bookX + NotebookScreen.BOOK_WIDTH / 2 - BookArt.FOLD_WIDTH / 2, bookY, BookArt.FOLD_WIDTH,
				NotebookScreen.BOOK_HEIGHT);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		int pageWidth = (NotebookScreen.BOOK_WIDTH - BookArt.BOOK_BORDER * 2 - BookArt.FOLD_WIDTH) / 2 - MARGIN * 2;
		int leftX = bookX + BookArt.BOOK_BORDER + MARGIN;
		int rightX = bookX + NotebookScreen.BOOK_WIDTH / 2 + BookArt.FOLD_WIDTH / 2 + MARGIN;
		int top = bookY + BookArt.BOOK_BORDER + 8;
		int first = spread * 2 + 1;
		page(graphics, first, leftX, top, pageWidth);
		if (first + 1 <= PAGES) {
			page(graphics, first + 1, rightX, top, pageWidth);
		} else {
			graphics.text(font, Component.translatable("notebook.originofspawns.voyage.signed", author), rightX, top + 40,
					BookArt.FADED_INK, false);
		}
	}

	private void page(GuiGraphicsExtractor graphics, int number, int x, int y, int width) {
		String key = "notebook.originofspawns.voyage.page" + number;
		graphics.text(font, Component.translatable(key + ".place"), x, y, BookArt.RED_INK, false);
		BookArt.wrapped(graphics, font, Component.translatable(key + ".text"), x, y + font.lineHeight + 6, width,
				BookArt.INK, 16);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
