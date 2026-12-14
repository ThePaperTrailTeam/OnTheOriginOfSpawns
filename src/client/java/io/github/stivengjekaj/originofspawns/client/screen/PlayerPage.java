package io.github.stivengjekaj.originofspawns.client.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

/**
 * The Player tab of the notebook. The Slots page shows the inherited gene, the families, the knowledge, the school, the
 * epigenetic buff, and the 7 perk slots. The Perks page lists the 30 perks with their XP cost.
 */
public class PlayerPage {
	private static final int INK = FirstStartScreen.INK;
	private static final int FADED_INK = FirstStartScreen.FADED_INK;
	private static final int PADDING = 8;
	private static final int TAB_HEIGHT = 16;
	private static final int SLOT_HEIGHT = 20;
	private static final int PERK_HEIGHT = 15;
	private static final int PERK_COLUMNS = 3;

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

	private final NotebookScreen screen;
	private final int knowledge;
	private String shown = "";

	PlayerPage(NotebookScreen screen, int knowledge) {
		this.screen = screen;
		this.knowledge = knowledge;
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

	void init(int tabsRight) {
		int x = tabsRight;
		Font font = screen.font();
		for (Section one : List.of(Section.PERKS, Section.SLOTS)) {
			Component name = Component.translatable("screen.originofspawns.notebook.player." + one.name().toLowerCase(java.util.Locale.ROOT));
			int width = font.width(name) + 12;
			x -= width;
			Button tab = Button.builder(name, button -> show(one))
					.bounds(x, screen.top() + PADDING - 4, width, TAB_HEIGHT).build();
			tab.active = one != section;
			screen.add(tab);
			x -= 2;
		}
		PlayerEvolution data = data();
		if (section == Section.SLOTS) {
			initSlots(data);
		} else {
			initPerks(data);
		}
	}

	private int slotsLeft() {
		return screen.left() + screen.pageWidth() / 2;
	}

	private int bodyTop() {
		return screen.top() + PADDING + TAB_HEIGHT + 4;
	}

	private void initSlots(PlayerEvolution data) {
		boolean darwin = data.school.orElse(null) == PlayerEvolution.School.DARWIN;
		int right = screen.left() + screen.pageWidth() - PADDING;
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

	private void initPerks(PlayerEvolution data) {
		boolean darwin = data.school.orElse(null) == PlayerEvolution.School.DARWIN;
		int columnWidth = (screen.pageWidth() - PADDING * 2) / PERK_COLUMNS;
		List<Identifier> ids = sortedPerks();
		int top = bodyTop() + 12;
		for (int i = 0; i < ids.size(); i++) {
			Identifier id = ids.get(i);
			Perk perk = perks().getValue(id);
			int x = screen.left() + PADDING + (i / rows(ids)) * columnWidth;
			int y = top + (i % rows(ids)) * PERK_HEIGHT;
			Component name = Component.translatable(PlayerNames.perkKey(id)).append(" " + perk.xpCost());
			Button button = Button.builder(name, ignored -> {
				send(PlayerActionPayload.Action.PUT, selectedSlot, id.toString());
				selectedSlot = -1;
				show(Section.SLOTS);
			}).bounds(x + 14, y, columnWidth - 16, PERK_HEIGHT - 1).build();
			button.active = !darwin && selectedSlot >= 0 && PlayerPerks.isOpen(data, selectedSlot)
					&& data.slots.get(selectedSlot).perk().isEmpty() && !data.slots.stream()
							.anyMatch(slot -> slot.perk().filter(id::equals).isPresent());
			button.setTooltip(Tooltip.create(perkText(id, true)));
			screen.add(button);
		}
	}

	private static int rows(List<Identifier> ids) {
		return (ids.size() + PERK_COLUMNS - 1) / PERK_COLUMNS;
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
		return ids;
	}

	/**
	 * Returns the name, the gain, the cost, the XP cost, and the forbidden pair of a perk.
	 */
	private static Component perkText(Identifier id, boolean withXp) {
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
		int left = screen.left() + PADDING;
		graphics.text(font, Component.translatable("screen.originofspawns.notebook.player"), left, screen.top() + PADDING,
				INK, false);
		PlayerEvolution data = data();
		if (section == Section.SLOTS) {
			drawSummary(graphics, font, data, left);
			drawSlots(graphics, font, data);
		} else {
			drawPerks(graphics, font);
		}
	}

	private void drawSummary(GuiGraphicsExtractor graphics, Font font, PlayerEvolution data, int left) {
		var access = Minecraft.getInstance().player.registryAccess();
		int width = slotsLeft() - left - 6;
		int y = bodyTop();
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
			graphics.text(font, progress, left + 20, y + 9, FADED_INK, false);
		}
		y += 22;
		Optional<Identifier> main = PlayerClasses.mainFamily(data, access);
		y = familyLine(graphics, font, "main_family", main, left, y);
		y = familyLine(graphics, font, "second_family", data.secondFamily, left, y);
		int next = Math.max(PlayerKnowledge.slotsFor(knowledge), data.openSlots) + 1;
		Component knowledgeText = next > PlayerEvolution.PERK_SLOTS
				? Component.translatable("screen.originofspawns.notebook.player.knowledge_full", knowledge)
				: Component.translatable("screen.originofspawns.notebook.player.knowledge", knowledge,
						PlayerKnowledge.percentFor(next));
		y = line(graphics, font, knowledgeText, left, y, width, INK);
		Component school = data.school.map(one -> (Component) Component.translatable("school.originofspawns."
				+ one.getSerializedName())).orElse(Component.translatable("screen.originofspawns.notebook.player.none"));
		y = line(graphics, font, Component.translatable("screen.originofspawns.notebook.player.school", school), left, y,
				width, INK);
		Component buff = data.epigenetics.buff().map(key -> (Component) Component.translatable(
				"biome_category.originofspawns." + key)).orElse(Component.translatable("screen.originofspawns.notebook.player.none"));
		y = line(graphics, font, Component.translatable("screen.originofspawns.notebook.player.buff", buff), left, y,
				width, INK);
		// The six categories in two rows of three, so that no name and its time break apart.
		int cellWidth = width / 3;
		int cell = 0;
		for (Map.Entry<Epigenetics.Category, Integer> entry : Epigenetics.minutes(data).entrySet()) {
			Component text = Component.translatable("screen.originofspawns.notebook.player.minutes",
					Component.translatable("biome_category.originofspawns." + entry.getKey().key() + ".short"),
					entry.getValue());
			graphics.text(font, text, left + (cell % 3) * cellWidth, y + (cell / 3) * (font.lineHeight + 1), FADED_INK, false);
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
		return y + 18;
	}

	private static int line(GuiGraphicsExtractor graphics, Font font, Component text, int left, int y, int width, int color) {
		for (var part : font.split(text, width)) {
			graphics.text(font, part, left, y, color, false);
			y += font.lineHeight + 1;
		}
		return y + 3;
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
						PlayerKnowledge.percentFor(index + 1)), x, y + 5, FADED_INK, false);
			} else if (slot.perk().isPresent()) {
				Identifier id = slot.perk().get();
				FirstStartScreen.icon(graphics, "perk", id.getPath(), x, y + 1);
				MutableComponent name = Component.translatable(PlayerNames.perkKey(id));
				double strength = PlayerPerks.strength(data, slot);
				if (strength < 1.0) {
					name.append(" ").append(Component.translatable("screen.originofspawns.notebook.player.strength",
							(int) Math.round(strength * 100.0)));
				}
				graphics.text(font, name, x + 20, y + 5, INK, false);
			} else if (darwin) {
				List<Identifier> offer = data.offers.getOrDefault(PlayerPerks.offerKey(index), List.<Identifier>of()).stream()
						.filter(PlayerPage::named).toList();
				for (int i = 0; i < offer.size(); i++) {
					FirstStartScreen.icon(graphics, "perk", offer.get(i).getPath(), x + i * 20 + 1, y + 1);
				}
			}
		}
	}

	private void drawPerks(GuiGraphicsExtractor graphics, Font font) {
		int y = bodyTop();
		graphics.text(font, Component.translatable("screen.originofspawns.notebook.player.pick_slot"),
				screen.left() + PADDING, y, FADED_INK, false);
		List<Identifier> ids = sortedPerks();
		int columnWidth = (screen.pageWidth() - PADDING * 2) / PERK_COLUMNS;
		for (int i = 0; i < ids.size(); i++) {
			int x = screen.left() + PADDING + (i / rows(ids)) * columnWidth;
			int iconY = y + 12 + (i % rows(ids)) * PERK_HEIGHT;
			graphics.blit(RenderPipelines.GUI_TEXTURED, io.github.stivengjekaj.originofspawns.OriginOfSpawns.id(
					"textures/gui/player/perk/" + ids.get(i).getPath() + ".png"), x, iconY + 1, 0.0F, 0.0F, 12, 12, 16, 16,
					16, 16);
		}
	}
}
