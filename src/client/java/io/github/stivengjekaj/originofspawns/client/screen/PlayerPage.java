package io.github.stivengjekaj.originofspawns.client.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.client.screen.book.BookArt;
import io.github.stivengjekaj.originofspawns.definition.InheritedGene;
import io.github.stivengjekaj.originofspawns.definition.Perk;
import io.github.stivengjekaj.originofspawns.player.Epigenetics;
import io.github.stivengjekaj.originofspawns.player.PlayerActionPayload;
import io.github.stivengjekaj.originofspawns.player.PlayerClasses;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerKnowledge;
import io.github.stivengjekaj.originofspawns.player.PlayerNames;
import io.github.stivengjekaj.originofspawns.player.PlayerPerks;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

/**
 * The Player tab of the notebook. The Slots page shows the inherited gene, the families, the knowledge, the school, the
 * epigenetic buff, and the 7 perk slots. The Perks page lists the 30 perks with their XP cost.
 */
public class PlayerPage {
	private static final int INK = FirstStartScreen.INK;
	private static final int FADED_INK = FirstStartScreen.FADED_INK;
	private static final int SLOT_HEIGHT = 24;
	private static final int PERK_HEIGHT = 9;
	private static final int HINT_HEIGHT = 22;
	private static final int PENCIL = BookArt.PENCIL;

	/**
	 * The two pages of the Player tab.
	 */
	public enum Section {
		SLOTS,
		PERKS
	}

	private static Section section = Section.SLOTS;
	/**
	 * The empty slot that the next perk goes in, or -1.
	 */
	private static int selectedSlot = -1;
	/** True after the first start, until the player puts the first perk in a slot. */
	private static boolean firstPerk;

	private final NotebookScreen screen;
	private final int knowledge;
	private String shown = "";

	PlayerPage(NotebookScreen screen, int knowledge) {
		this.screen = screen;
		this.knowledge = knowledge;
	}

	/**
	 * Opens the Slots page after the first start: the first open empty slot is selected, with the note "Pick your
	 * first perk."
	 */
	public static void startFirstPerk() {
		section = Section.SLOTS;
		PlayerEvolution data = data();
		selectedSlot = -1;
		firstPerk = false;
		if (data == null) {
			return;
		}
		for (int index = 0; index < PlayerEvolution.PERK_SLOTS; index++) {
			if (PlayerPerks.isOpen(data, index) && data.slots.get(index).perk().isEmpty()) {
				selectedSlot = index;
				firstPerk = true;
				return;
			}
		}
	}

	/**
	 * Returns the selected empty slot, or -1. A test uses it.
	 */
	public static int selectedSlot() {
		return selectedSlot;
	}

	/**
	 * Shows a page of the Player tab. A test uses it.
	 */
	public void show(Section section) {
		PlayerPage.section = section;
		screen.rebuild();
	}

	private static PlayerEvolution data() {
		return FirstStartScreen.data();
	}

	private static Registry<Perk> perks() {
		return Minecraft.getInstance().player.registryAccess().lookupOrThrow(ModRegistries.PERK);
	}

	private static void send(PlayerActionPayload.Action action, int slot, String value) {
		ClientPlayNetworking.send(new PlayerActionPayload(action, slot, value));
	}

	/**
	 * Builds the page again when the server changes the data of the player.
	 */
	void tick() {
		String now = PlayerEvolution.CODEC.encodeStart(com.mojang.serialization.JavaOps.INSTANCE, data())
				.result().map(Object::toString).orElse("");
		if (!now.equals(shown)) {
			shown = now;
			screen.rebuild();
		}
	}

	public Section section() {
		return section;
	}

	void init() {
		if (NotebookScreen.readOnly() != null) {
			return;
		}
		PlayerEvolution data = data();
		if (section == Section.SLOTS) {
			initSlots(data);
		} else {
			initPerks(data);
		}
	}

	/**
	 * Returns the x of the slots: the right page.
	 */
	private int slotsLeft() {
		return screen.rightX();
	}

	private int bodyTop() {
		return screen.contentTop();
	}

	private void initSlots(PlayerEvolution data) {
		boolean darwin = data.school.orElse(null) == PlayerEvolution.School.DARWIN;
		int right = screen.rightX() + screen.pageWidth();
		for (int index = 0; index < PlayerEvolution.PERK_SLOTS; index++) {
			int y = bodyTop() + index * SLOT_HEIGHT;
			int x = slotsLeft() + 14;
			int slot = index;
			Optional<Identifier> perk = data.slots.get(index).perk();
			if (!PlayerPerks.isOpen(data, index)) {
				continue;
			}
			if (perk.isPresent()) {
				Button info = Button.builder(Component.empty(), button -> {
				}).bounds(x, y, right - 14 - x, 18).build();
				info.setAlpha(0.0F);
				info.setTooltip(Tooltip.create(perkText(perk.get(), false)));
				screen.add(info);
				screen.add(Button.builder(Component.literal("x"), button -> send(PlayerActionPayload.Action.REMOVE, slot, ""))
						.bounds(right - 12, y + 3, 12, 12).build());
			} else if (darwin) {
				List<Identifier> offer = data.offers.getOrDefault(PlayerPerks.offerKey(index), List.<Identifier>of()).stream()
						.filter(PlayerPage::named).toList();
				for (int i = 0; i < offer.size(); i++) {
					Identifier id = offer.get(i);
					Button pick = Button.builder(Component.empty(), button -> send(PlayerActionPayload.Action.PUT, slot,
							id.toString())).bounds(x + i * 20, y, 18, 18).build();
					pick.setTooltip(Tooltip.create(perkText(id, true)));
					screen.add(pick);
				}
				screen.add(Button.builder(Component.translatable("screen.originofspawns.notebook.player.new_set"),
						button -> send(PlayerActionPayload.Action.REROLL, slot, ""))
						.bounds(x + 64, y + 1, right - x - 64, 16).build());
			} else {
				Component label = Component.translatable(selectedSlot == index
						? "screen.originofspawns.notebook.player.selected" : "screen.originofspawns.notebook.player.empty");
				Button select = Button.builder(label, button -> {
					selectedSlot = slot;
					show(Section.PERKS);
				}).bounds(x, y + 1, right - x, 16).build();
				screen.add(select);
			}
		}
	}

	/**
	 * Returns the place of the perk in the list: the left page first, under the hint, then the right page.
	 */
	private int[] perkPlace(int index) {
		int leftTop = screen.leftBodyTop() + HINT_HEIGHT;
		int leftRows = (screen.contentBottom() - leftTop) / PERK_HEIGHT;
		if (index < leftRows) {
			return new int[] {screen.leftX(), leftTop + index * PERK_HEIGHT};
		}
		return new int[] {screen.rightX(), screen.contentTop() + (index - leftRows) * PERK_HEIGHT};
	}

	/**
	 * Returns true if the player can put the perk in the selected slot now.
	 */
	private static boolean canPick(PlayerEvolution data, Identifier id) {
		boolean darwin = data.school.orElse(null) == PlayerEvolution.School.DARWIN;
		Perk perk = perks().getValue(id);
		boolean last = perk != null && perk.lastTier();
		if (last && !io.github.stivengjekaj.originofspawns.player.SpeciesCompletion.lastTierOpen(data)) {
			return false;
		}
		// A Darwin player picks a perk of the last tier from this list. The offers never hold it.
		return (!darwin || last) && selectedSlot >= 0 && PlayerPerks.isOpen(data, selectedSlot)
				&& data.slots.get(selectedSlot).perk().isEmpty()
				&& data.slots.stream().noneMatch(slot -> slot.perk().filter(id::equals).isPresent());
	}

	private void initPerks(PlayerEvolution data) {
		List<Identifier> ids = sortedPerks();
		for (int i = 0; i < ids.size(); i++) {
			Identifier id = ids.get(i);
			if (id == null) {
				continue;
			}
			int[] place = perkPlace(i);
			screen.hit(place[0], place[1], screen.pageWidth(), PERK_HEIGHT, perkText(id, true), ignored -> {
				if (canPick(data(), id)) {
					send(PlayerActionPayload.Action.PUT, selectedSlot, id.toString());
					selectedSlot = -1;
					firstPerk = false;
					show(Section.SLOTS);
				}
			});
		}
	}

	/**
	 * Returns true if the language files name the perk. A perk with no name, such as a perk of a test data pack, does
	 * not show in the lists.
	 */
	static boolean named(Identifier id) {
		return net.minecraft.locale.Language.getInstance().has(PlayerNames.perkKey(id));
	}

	/**
	 * Returns the perks of the mod first, in the order of their names, then the perks of other data packs.
	 */
	private static List<Identifier> sortedPerks() {
		List<Identifier> ids = new ArrayList<>(perks().keySet());
		ids.removeIf(id -> !named(id));
		ids.sort(java.util.Comparator.comparing((Identifier id) -> !id.getNamespace().equals("originofspawns"))
				.thenComparing(id -> Component.translatable(PlayerNames.perkKey(id)).getString()));
		// The perks of the last tier come last, under the heading "Last tier". The null row is the heading.
		List<Identifier> last = ids.stream().filter(id -> perks().getValue(id).lastTier()).toList();
		if (!last.isEmpty()) {
			ids.removeAll(last);
			ids.add(null);
			ids.addAll(last);
		}
		return ids;
	}

	/**
	 * Returns the name, the gain, the cost, the XP cost, and the forbidden pair of a perk.
	 */
	public static Component perkText(Identifier id, boolean withXp) {
		MutableComponent text = Component.translatable(PlayerNames.perkKey(id));
		text.append("\n").append(Component.translatable("screen.originofspawns.notebook.player.gain",
				Component.translatable(PlayerNames.perkKey(id) + ".gain")));
		text.append("\n").append(Component.translatable("screen.originofspawns.notebook.player.cost",
				Component.translatable(PlayerNames.perkKey(id) + ".cost")));
		Perk perk = perks().getValue(id);
		if (perk != null && withXp) {
			text.append("\n").append(Component.translatable("screen.originofspawns.notebook.player.xp", perk.xpCost()));
			for (var other : perk.incompatibleWith()) {
				text.append("\n").append(Component.translatable("screen.originofspawns.notebook.player.not_with",
						Component.translatable(PlayerNames.perkKey(other.identifier()))));
			}
		}
		return text;
	}

	void draw(GuiGraphicsExtractor graphics) {
		Font font = screen.font();
		screen.title(graphics, Component.translatable("screen.originofspawns.notebook.player"));
		if (NotebookScreen.readOnly() != null) {
			BookArt.wrapped(graphics, font, Component.translatable("screen.originofspawns.notebook.read_only.player"),
					screen.leftX(), screen.leftBodyTop(), screen.pageWidth(), FADED_INK, 3);
			return;
		}
		PlayerEvolution data = data();
		if (section == Section.SLOTS) {
			drawSummary(graphics, font, data, screen.leftX());
			drawSlots(graphics, font, data);
		} else {
			drawPerks(graphics, font);
		}
	}

	private void drawSummary(GuiGraphicsExtractor graphics, Font font, PlayerEvolution data, int left) {
		var access = Minecraft.getInstance().player.registryAccess();
		int width = screen.pageWidth();
		int y = screen.leftBodyTop();
		if (data.inherited.isPresent()) {
			Identifier id = data.inherited.get();
			FirstStartScreen.icon(graphics, "inherited", id.getPath(), left, y);
			graphics.text(font, Component.translatable("screen.originofspawns.notebook.player.tier",
					Component.translatable(PlayerNames.inheritedKey(id)), data.inheritedTier), left + 20, y, INK, false);
			InheritedGene gene = access.lookupOrThrow(ModRegistries.INHERITED_GENE).getValue(id);
			Component progress = gene == null || data.inheritedTier >= 3
					? Component.translatable("screen.originofspawns.notebook.player.max_tier")
					: Component.translatable("screen.originofspawns.notebook.player.progress",
							(long) Math.floor(data.inheritedUse), (long) Math.ceil(gene.uses().get(data.inheritedTier - 1)));
			// A long progress text goes on a second line under the first, with no cut.
			List<FormattedCharSequence> lines = font.split(progress, width - 20);
			for (FormattedCharSequence line : lines) {
				graphics.text(font, line, left + 20, y + 9, FADED_INK, false);
				y += font.lineHeight + 1;
			}
			y -= font.lineHeight + 1;
		}
		y += 20;
		Optional<Identifier> main = PlayerClasses.mainFamily(data, access);
		y = familyLine(graphics, font, "main_family", main, left, y);
		y = familyLine(graphics, font, "second_family", data.secondFamily, left, y);
		int next = data.openSlots + 1;
		Component knowledgeText = next > PlayerEvolution.PERK_SLOTS
				? Component.translatable("screen.originofspawns.notebook.player.knowledge_full", PlayerKnowledge.text(knowledge))
				: Component.translatable("screen.originofspawns.notebook.player.knowledge", PlayerKnowledge.text(knowledge),
						PlayerKnowledge.opensAt(next));
		y = line(graphics, font, knowledgeText, left, y, width, INK);
		Component school = data.school.map(one -> (Component) Component.translatable("school.originofspawns."
				+ one.getSerializedName())).orElse(Component.translatable("screen.originofspawns.notebook.player.none"));
		y = line(graphics, font, Component.translatable("screen.originofspawns.notebook.player.school", school), left, y,
				width, INK);
		Component buff = data.epigenetics.buff().map(key -> (Component) Component.translatable(
				"biome_category.originofspawns." + key)).orElse(Component.translatable("screen.originofspawns.notebook.player.none"));
		y = line(graphics, font, Component.translatable("screen.originofspawns.notebook.player.buff", buff), left, y,
				width, INK);
		// The six categories in three rows of two, so that no name and its time break apart.
		int cellWidth = width / 2;
		int cell = 0;
		for (Map.Entry<Epigenetics.Category, Integer> entry : Epigenetics.minutes(data).entrySet()) {
			Component text = Component.translatable("screen.originofspawns.notebook.player.minutes",
					Component.translatable("biome_category.originofspawns." + entry.getKey().key() + ".short"),
					entry.getValue());
			graphics.text(font, text, left + (cell % 2) * cellWidth, y + (cell / 2) * (font.lineHeight + 1), FADED_INK, false);
			cell++;
		}
	}

	private int familyLine(GuiGraphicsExtractor graphics, Font font, String key, Optional<Identifier> family, int left,
			int y) {
		Component name = family.map(id -> (Component) Component.translatable(PlayerNames.familyKey(id)))
				.orElse(Component.translatable("screen.originofspawns.notebook.player.none"));
		family.ifPresent(id -> FirstStartScreen.icon(graphics, "family", id.getPath(), left, y));
		graphics.text(font, Component.translatable("screen.originofspawns.notebook.player." + key, name), left + 20,
				y + 4, INK, false);
		return y + 17;
	}

	private static int line(GuiGraphicsExtractor graphics, Font font, Component text, int left, int y, int width, int color) {
		for (var part : font.split(text, width)) {
			graphics.text(font, part, left, y, color, false);
			y += font.lineHeight + 1;
		}
		return y + 2;
	}

	/** The space between the name of a perk in a slot and the text at its right. */
	private static final int NAME_GAP = 3;
	/** The width of the remove button of a slot and its gap. */
	private static final int REMOVE_WIDTH = 14;

	/**
	 * Returns the x of the strength percent of a slot: at the right, before the remove button.
	 */
	public static int percentX(Font font, int right, Component percent) {
		return right - REMOVE_WIDTH - font.width(percent);
	}

	/**
	 * Returns the lines of the name of a perk in a slot. The name stops before the percent and the remove button. A
	 * long name goes on 2 lines, and a name longer than 2 lines is cut with a dot.
	 */
	public static List<FormattedCharSequence> nameLines(Font font, Component name, int nameX, int right,
			Component percent) {
		int end = font.width(percent) > 0 ? percentX(font, right, percent) : right - REMOVE_WIDTH;
		int width = end - NAME_GAP - nameX;
		List<FormattedCharSequence> lines = font.split(name, width);
		if (lines.size() <= 2) {
			return lines;
		}
		String rest = name.getString().substring(lineLength(lines.getFirst())).strip();
		return List.of(lines.getFirst(), FormattedCharSequence.forward(BookArt.fit(font, rest, width),
				net.minecraft.network.chat.Style.EMPTY));
	}

	private static int lineLength(FormattedCharSequence line) {
		int[] count = {0};
		line.accept((index, style, codePoint) -> {
			count[0] += Character.charCount(codePoint);
			return true;
		});
		return count[0];
	}

	private void drawSlots(GuiGraphicsExtractor graphics, Font font, PlayerEvolution data) {
		boolean darwin = data.school.orElse(null) == PlayerEvolution.School.DARWIN;
		for (int index = 0; index < PlayerEvolution.PERK_SLOTS; index++) {
			int y = bodyTop() + index * SLOT_HEIGHT;
			int x = slotsLeft();
			graphics.text(font, String.valueOf(index + 2), x, y + 5, FADED_INK, false);
			x += 14;
			PlayerEvolution.Slot slot = data.slots.get(index);
			if (!PlayerPerks.isOpen(data, index)) {
				graphics.text(font, Component.translatable("screen.originofspawns.notebook.player.closed",
						PlayerKnowledge.opensAt(index + 1)), x, y + 5, FADED_INK, false);
			} else if (slot.perk().isPresent()) {
				Identifier id = slot.perk().get();
				FirstStartScreen.icon(graphics, "perk", id.getPath(), x, y + 1);
				Component name = Component.translatable(PlayerNames.perkKey(id));
				double strength = PlayerPerks.strength(data, slot);
				int right = screen.rightX() + screen.pageWidth();
				Component percent = Component.empty();
				if (strength < 1.0) {
					percent = Component.translatable("screen.originofspawns.notebook.player.strength",
							(int) Math.round(strength * 100.0));
					graphics.text(font, percent, percentX(font, right, percent), y + 5, FADED_INK, false);
				}
				List<FormattedCharSequence> lines = nameLines(font, name, x + 20, right, percent);
				int lineY = lines.size() == 1 ? y + 5 : y + 1;
				for (FormattedCharSequence line : lines) {
					graphics.text(font, line, x + 20, lineY, INK, false);
					lineY += font.lineHeight + 1;
				}
			} else if (darwin) {
				List<Identifier> offer = data.offers.getOrDefault(PlayerPerks.offerKey(index), List.<Identifier>of()).stream()
						.filter(PlayerPage::named).toList();
				for (int i = 0; i < offer.size(); i++) {
					FirstStartScreen.icon(graphics, "perk", offer.get(i).getPath(), x + i * 20 + 1, y + 1);
				}
			}
		}
		// After the first start, a pencil note under the slots points to the first perk.
		if (firstPerk && selectedSlot >= 0 && data.slots.get(selectedSlot).perk().isEmpty()) {
			graphics.text(font, BookArt.fit(font, Component.translatable("screen.originofspawns.notebook.player.first_perk")
					.getString(), screen.pageWidth()), slotsLeft(), bodyTop() + PlayerEvolution.PERK_SLOTS * SLOT_HEIGHT + 2,
					PENCIL, false);
		}
	}

	private void drawPerks(GuiGraphicsExtractor graphics, Font font) {
		PlayerEvolution data = data();
		boolean darwin = data.school.orElse(null) == PlayerEvolution.School.DARWIN;
		Component hint = Component.translatable(darwin ? "screen.originofspawns.notebook.player.darwin_hint"
				: "screen.originofspawns.notebook.player.pick_slot");
		BookArt.wrapped(graphics, font, hint, screen.leftX(), screen.leftBodyTop(), screen.pageWidth(), FADED_INK, 2);
		List<Identifier> ids = sortedPerks();
		boolean open = io.github.stivengjekaj.originofspawns.player.SpeciesCompletion.lastTierOpen(data);
		for (int i = 0; i < ids.size(); i++) {
			Identifier id = ids.get(i);
			int[] place = perkPlace(i);
			if (id == null) {
				graphics.text(font, Component.translatable(open ? "screen.originofspawns.notebook.player.last_tier"
						: "screen.originofspawns.notebook.player.last_tier_locked"), place[0], place[1] + 1,
						open ? INK : PENCIL, false);
				continue;
			}
			boolean can = canPick(data, id);
			boolean locked = perks().getValue(id).lastTier() && !open;
			graphics.blit(RenderPipelines.GUI_TEXTURED, io.github.stivengjekaj.originofspawns.OriginOfSpawns.id(
					"textures/gui/player/perk/" + id.getPath() + ".png"), place[0], place[1], 0.0F, 0.0F, 10, 10,
					16, 16, 16, 16);
			Component name = Component.translatable(PlayerNames.perkKey(id));
			graphics.text(font, name, place[0] + 13, place[1] + 1, !locked && (can || selectedSlot < 0) ? INK : PENCIL, false);
			// A Lamarck perk costs no XP, so only a Darwin player sees the cost.
			if (darwin) {
				String xp = String.valueOf(perks().getValue(id).xpCost());
				graphics.text(font, xp, place[0] + screen.pageWidth() - font.width(xp), place[1] + 1, FADED_INK, false);
			}
		}
	}
}
