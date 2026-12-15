package io.github.stivengjekaj.originofspawns.client.render;

import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.visual.GeneVisual;

import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * Reads the visual recipes of genes from the resource packs.
 * The file {@code assets/<namespace>/gene_visuals/<name>.json} is the visual of the gene {@code <namespace>:<name>}.
 */
public class GeneVisuals extends SimpleJsonResourceReloadListener<GeneVisual> {
	private static Map<Identifier, GeneVisual> visuals = Map.of();

	public GeneVisuals() {
		super(GeneVisual.CODEC, FileToIdConverter.json("gene_visuals"));
	}

	@Override
	protected void apply(Map<Identifier, GeneVisual> loaded, ResourceManager manager, ProfilerFiller profiler) {
		visuals = Map.copyOf(loaded);
		GeneTextures.clear();
	}

	/**
	 * Returns the visual of a gene, or null if the gene does not change how the mob looks.
	 */
	public static GeneVisual get(Identifier gene) {
		return visuals.get(gene);
	}

	/**
	 * Gives each gene the visual of the species when one exists: the file
	 * {@code assets/<namespace>/gene_visuals/<species>/<name>.json} goes before {@code gene_visuals/<name>.json}. A
	 * species with other texels, such as the donkey with no mane, uses it.
	 */
	public static List<Identifier> forSpecies(List<Identifier> genes, net.minecraft.world.entity.EntityType<?> type) {
		String species = net.minecraft.world.entity.EntityType.getKey(type).getPath() + "/";
		return genes.stream().map(id -> {
			Identifier vestigial = io.github.stivengjekaj.originofspawns.evolution.CarriedGenes.vestigialOf(id);
			Identifier own = (vestigial != null ? vestigial : id).withPrefix(species);
			if (!visuals.containsKey(own)) {
				return id;
			}
			return vestigial != null
					? own.withPrefix(io.github.stivengjekaj.originofspawns.evolution.CarriedGenes.VESTIGIAL_PREFIX) : own;
		}).toList();
	}
}
