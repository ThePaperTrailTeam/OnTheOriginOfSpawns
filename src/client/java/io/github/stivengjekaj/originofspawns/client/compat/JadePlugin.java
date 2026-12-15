package io.github.stivengjekaj.originofspawns.client.compat;

import java.util.ArrayList;
import java.util.List;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.client.MobInfoOptions;
import io.github.stivengjekaj.originofspawns.client.render.MobInfoHud;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.MobInfo;
import io.github.stivengjekaj.originofspawns.evolution.WorldGenes;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * Shows the mob info of this mod in the Jade panel, under the vanilla health line. Jade loads this plugin only when
 * it is present. While Jade is present, the own panel of this mod does not draw a mob.
 */
public class JadePlugin implements IWailaPlugin {
	public static final Identifier MOB_INFO = OriginOfSpawns.id("mob_info");
	/** The Jade panel shows this many genes, then "+N more". */
	public static final int MAX_GENES = 4;

	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.addConfig(MOB_INFO, true);
		registration.registerEntityComponent(Provider.INSTANCE, Mob.class);
	}

	/**
	 * Returns the Jade lines of the mob: the family and its kind, the genes, at most 4, then "+N more", the parasite,
	 * the vestigial marks in gray, and for a boss the world gene in gold. The lines show only what the player knows.
	 */
	public static List<Component> lines(Mob mob) {
		Minecraft minecraft = Minecraft.getInstance();
		CarriedGenes carried = mob.getAttached(ModAttachments.GENES);
		if (carried == null || minecraft.player == null || !MobInfo.shows(mob, minecraft.player)) {
			return List.of();
		}
		MobInfo info = MobInfoHud.info(minecraft, carried);
		List<Component> lines = new ArrayList<>();
		lines.add(info.kind().<Component>map(kind -> Component.empty().append(info.family()).append(" (").append(kind)
				.append(")")).orElse(info.family()));
		io.github.stivengjekaj.originofspawns.client.render.MobInfoHud.pedigree(mob).ifPresent(lines::add);
		List<MobInfo.Line> genes = info.genes().stream().filter(line -> !line.vestigial()).toList();
		for (MobInfo.Line line : genes.subList(0, Math.min(MAX_GENES, genes.size()))) {
			lines.add(line.dominant() ? line.name().copy().withStyle(ChatFormatting.YELLOW) : line.name());
		}
		if (genes.size() > MAX_GENES) {
			lines.add(Component.translatable("mob_info.originofspawns.more", genes.size() - MAX_GENES)
					.withStyle(ChatFormatting.GRAY));
		}
		if (genes.isEmpty()) {
			lines.add(Component.translatable("mob_info.originofspawns.no_genes").withStyle(ChatFormatting.GRAY));
		}
		var parasite = mob.getAttached(ModAttachments.PARASITE);
		if (parasite != null) {
			lines.add(Component.translatable("mob_info.originofspawns.parasite", Component.translatable(
					"screen.originofspawns.notebook.parasites.kind." + parasite.kind().getSerializedName())));
		}
		for (MobInfo.Line line : info.genes()) {
			if (line.vestigial()) {
				lines.add(line.name().copy().withStyle(ChatFormatting.DARK_GRAY));
			}
		}
		Identifier world = mob.getAttached(WorldGenes.WORLD_GENE);
		if (world != null) {
			boolean known = io.github.stivengjekaj.originofspawns.client.screen.FirstStartScreen.data().knownGenes
					.contains(world);
			lines.add(Component.translatable("mob_info.originofspawns.world_gene", known ? MobInfo.geneName(world)
					: Component.literal("?")).withStyle(ChatFormatting.GOLD));
		}
		if (mob.getAttachedOrElse(io.github.stivengjekaj.originofspawns.museum.Labs.REVIVED, false)) {
			lines.add(Component.translatable("mob_info.originofspawns.revived"));
		}
		return lines;
	}

	enum Provider implements IEntityComponentProvider {
		INSTANCE;

		@Override
		public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
			if (!config.get(MOB_INFO) || !MobInfoOptions.visible(Minecraft.getInstance())
					|| !(accessor.getEntity() instanceof Mob mob)) {
				return;
			}
			lines(mob).forEach(tooltip::add);
		}

		@Override
		public Identifier getUid() {
			return MOB_INFO;
		}
	}
}
