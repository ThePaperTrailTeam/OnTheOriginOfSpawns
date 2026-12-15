package io.github.stivengjekaj.originofspawns.client.render;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.client.MobInfoOptions;
import io.github.stivengjekaj.originofspawns.client.screen.FirstStartScreen;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.DisplayGenes;
import io.github.stivengjekaj.originofspawns.evolution.MobInfo;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilItem;
import io.github.stivengjekaj.originofspawns.museum.DisplayCaseBlockEntity;
import io.github.stivengjekaj.originofspawns.museum.SpecimenData;
import io.github.stivengjekaj.originofspawns.museum.SpecimenJars;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.notebook.Knowledge;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Shows a small panel at the top of the screen for the mob under the crosshair: its family and its genes. A mob with a
 * display gene shows from {@link DisplayGenes#INFO_RANGE} blocks. The
 * option in {@link MobInfoOptions} turns the panel off, or shows it only with the notebook in the hand.
 */
public class MobInfoHud implements HudElement {
	private static final int BACKGROUND = 0xC0100810;
	private static final int BORDER = 0xFF4A3A5A;
	private static final int TITLE = 0xFFFFFFFF;
	private static final int FADED = 0xFFA0A0A0;
	private static final int DOMINANT = 0xFFE8D27A;
	private static final int VESTIGIAL = 0xFF6E6E6E;
	private static final int PADDING = 4;
	private static final int LINE = 10;
	private static final int TOP = 4;
	/** A player sees the label of a display case from this many blocks. */
	private static final double CASE_RANGE = 6.0;
	/** True when Jade is present. */
	private static final boolean JADE = net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("jade");

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null || minecraft.player == null || !MobInfoOptions.visible(minecraft)) {
			return;
		}
		// While Jade is present, the Jade panel shows the mob info, and Jade sets the range.
		Mob mob = JADE ? null : minecraft.crosshairPickEntity instanceof Mob picked ? picked : farDisplayMob(minecraft);
		if (mob == null) {
			drawCase(graphics, minecraft);
			return;
		}
		if (!MobInfo.shows(mob, minecraft.player)) {
			return;
		}
		CarriedGenes carried = mob.getAttached(ModAttachments.GENES);
		if (carried == null) {
			return;
		}
		List<Component> extra = new java.util.ArrayList<>();
		pedigree(mob).ifPresent(extra::add);
		if (mob.getAttachedOrElse(io.github.stivengjekaj.originofspawns.museum.Labs.REVIVED, false)) {
			extra.add(Component.translatable("mob_info.originofspawns.revived"));
		}
		draw(graphics, minecraft.font, info(minecraft, carried), extra);
	}

	/**
	 * Returns the pedigree line of a bred mob: "Generation 2, the Darwin line", or "Generation 1" with no line. A mob
	 * from the pool has none.
	 */
	public static Optional<Component> pedigree(net.minecraft.world.entity.Entity mob) {
		var pedigree = mob.getAttached(ModAttachments.PEDIGREE);
		if (pedigree == null || pedigree.generation() <= 0) {
			return Optional.empty();
		}
		return Optional.of(pedigree.line().<Component>map(line -> Component.translatable(
				"mob_info.originofspawns.pedigree.line", pedigree.generation(), line))
				.orElse(Component.translatable("mob_info.originofspawns.pedigree", pedigree.generation())));
	}

	/**
	 * Returns the info of the genes that the player knows. The Jade plugin uses it too.
	 */
	public static MobInfo info(Minecraft minecraft, CarriedGenes carried) {
		var genes = minecraft.level.registryAccess().lookup(ModRegistries.GENE);
		Knowledge knowledge = minecraft.player.getAttachedOrElse(ModAttachments.DISCOVERED, DiscoveredFamilies.NONE)
				.knowledge(carried.family().translationKey());
		var knownGenes = FirstStartScreen.data().knownGenes;
		return MobInfo.of(carried, id -> genes.flatMap(registry -> registry.getOptional(id)), knowledge, knownGenes::contains);
	}

	/**
	 * Shows the label of a filled display case under the crosshair in {@link #CASE_RANGE} blocks: the name of the item,
	 * then the family and the genes. A fossil also shows its day and its place, and its genes only when it is sequenced.
	 */
	private static void drawCase(GuiGraphicsExtractor graphics, Minecraft minecraft) {
		if (!(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK
				|| !hit.getBlockPos().closerToCenterThan(minecraft.player.getEyePosition(), CASE_RANGE)
				|| !(minecraft.level.getBlockEntity(hit.getBlockPos()) instanceof DisplayCaseBlockEntity display)) {
			return;
		}
		ItemStack item = display.item();
		FossilData fossil = item.get(ModComponents.FOSSIL);
		if (fossil != null) {
			MobInfo info = info(minecraft, new CarriedGenes(fossil.sequenced() ? fossil.genes() : List.of(), fossil.family(),
					List.of()));
			MobInfo shown = new MobInfo(item.getHoverName(), Optional.empty(), fossil.sequenced() ? info.genes() : List.of());
			List<Component> extra = List.of(info.kind().<Component>map(kind -> Component.empty().append(info.family())
					.append(" (").append(kind).append(")")).orElse(info.family()),
					Component.translatable("item.originofspawns.fossil.day", fossil.day(), FossilItem.placeName(fossil)));
			draw(graphics, minecraft.font, shown, extra);
			return;
		}
		SpecimenData jar = SpecimenJars.data(item);
		if (jar.hasMob()) {
			MobInfo info = info(minecraft, jar.genes());
			Component species = jar.type().flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional)
					.<Component>map(type -> type.getDescription()).orElse(item.getHoverName());
			List<Component> extra = List.of(info.kind().<Component>map(kind -> Component.empty().append(info.family())
					.append(" (").append(kind).append(")")).orElse(info.family()));
			draw(graphics, minecraft.font, new MobInfo(species, Optional.empty(), info.genes()), extra);
		}
	}

	/**
	 * Returns the mob with a display gene under the crosshair in {@link DisplayGenes#INFO_RANGE} blocks, or null. A
	 * block in the way hides the mob.
	 */
	private static Mob farDisplayMob(Minecraft minecraft) {
		var player = minecraft.player;
		Vec3 eye = player.getEyePosition();
		Vec3 end = eye.add(player.getViewVector(1.0F).scale(DisplayGenes.INFO_RANGE));
		var block = minecraft.level.clip(new ClipContext(eye, end, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
		Vec3 stop = block.getType() == HitResult.Type.MISS ? end : block.getLocation();
		var hit = ProjectileUtil.getEntityHitResult(player, eye, stop, player.getBoundingBox().expandTowards(stop.subtract(eye))
				.inflate(1.0), entity -> entity instanceof Mob other && DisplayGenes.hasDisplay(other), eye.distanceToSqr(stop));
		return hit != null && hit.getEntity() instanceof Mob found ? found : null;
	}

	/**
	 * Draws the panel: the title, the extra lines under it, then the genes.
	 */
	private static void draw(GuiGraphicsExtractor graphics, Font font, MobInfo info, List<Component> extra) {
		Component title = info.kind()
				.<Component>map(kind -> Component.empty().append(info.family()).append(" (").append(kind).append(")"))
				.orElse(info.family());
		int width = font.width(title);
		for (Component line : extra) {
			width = Math.max(width, font.width(line));
		}
		for (MobInfo.Line line : info.genes()) {
			width = Math.max(width, font.width(line.name()));
		}
		Optional<Component> empty = info.genes().isEmpty()
				? Optional.of(Component.translatable("mob_info.originofspawns.no_genes"))
				: Optional.empty();
		width = Math.max(width, empty.map(font::width).orElse(0));
		int lines = 1 + extra.size() + Math.max(info.genes().size(), 1);
		int boxWidth = width + PADDING * 2;
		int boxHeight = lines * LINE + PADDING * 2 - 1;
		int left = (graphics.guiWidth() - boxWidth) / 2;
		graphics.fill(left - 1, TOP - 1, left + boxWidth + 1, TOP + boxHeight + 1, BORDER);
		graphics.fill(left, TOP, left + boxWidth, TOP + boxHeight, BACKGROUND);
		int y = TOP + PADDING;
		graphics.text(font, title, left + PADDING, y, TITLE, true);
		y += LINE;
		for (Component line : extra) {
			graphics.text(font, line, left + PADDING, y, FADED, true);
			y += LINE;
		}
		if (empty.isPresent()) {
			graphics.text(font, empty.get(), left + PADDING, y, FADED, true);
			return;
		}
		for (MobInfo.Line line : info.genes()) {
			graphics.text(font, line.name(), left + PADDING, y, line.vestigial() ? VESTIGIAL : line.dominant() ? DOMINANT : FADED,
					true);
			y += LINE;
		}
	}
}
