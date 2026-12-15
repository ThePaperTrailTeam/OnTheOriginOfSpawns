package io.github.stivengjekaj.originofspawns.evolution;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

/**
 * The genes and the family of one mob. A mob gets them one time, when it first joins a world.
 *
 * @param vestigial the vestigial genes that the mob shows as faded marks. They have no effect, and they do not count
 *        for the family, the tiers, or the gene cap
 */
public record CarriedGenes(List<Identifier> genes, FamilyResult family, List<Identifier> vestigial) {
	public static final CarriedGenes NONE = new CarriedGenes(List.of(), FamilyResult.NEUTRAL);
	/** The path prefix of a vestigial gene in the gene list of a render state. */
	public static final String VESTIGIAL_PREFIX = "vestigial/";

	/**
	 * Reads the old format too: a plain list of genes, from version 0.1.0-alpha.
	 */
	public static final Codec<CarriedGenes> CODEC = Codec.withAlternative(
			RecordCodecBuilder.create(instance -> instance.group(
					Identifier.CODEC.listOf().fieldOf("genes").forGetter(CarriedGenes::genes),
					FamilyResult.CODEC.optionalFieldOf("family", FamilyResult.NEUTRAL).forGetter(CarriedGenes::family),
					Identifier.CODEC.listOf().optionalFieldOf("vestigial", List.of()).forGetter(CarriedGenes::vestigial)
			).apply(instance, CarriedGenes::new)),
			Identifier.CODEC.listOf().xmap(CarriedGenes::new, CarriedGenes::genes));

	public static final StreamCodec<RegistryFriendlyByteBuf, CarriedGenes> STREAM_CODEC = StreamCodec.composite(
			Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()).cast(), CarriedGenes::genes,
			FamilyResult.STREAM_CODEC, CarriedGenes::family,
			Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()).cast(), CarriedGenes::vestigial,
			CarriedGenes::new);

	public CarriedGenes(List<Identifier> genes) {
		this(genes, FamilyResult.NEUTRAL);
	}

	public CarriedGenes(List<Identifier> genes, FamilyResult family) {
		this(genes, family, List.of());
	}

	public CarriedGenes {
		genes = List.copyOf(genes);
		vestigial = List.copyOf(vestigial);
	}

	/**
	 * Returns a copy with the vestigial genes.
	 */
	public CarriedGenes withVestigial(List<Identifier> faded) {
		return new CarriedGenes(genes, family, faded);
	}

	/**
	 * Returns the genes for the render state: the genes, then each vestigial gene with the path prefix
	 * {@link #VESTIGIAL_PREFIX}, so that the renderer draws it faded.
	 */
	public List<Identifier> forVisuals() {
		if (vestigial.isEmpty()) {
			return genes;
		}
		List<Identifier> all = new java.util.ArrayList<>(genes);
		vestigial.forEach(id -> all.add(Identifier.fromNamespaceAndPath(id.getNamespace(), VESTIGIAL_PREFIX + id.getPath())));
		return all;
	}

	/**
	 * Returns the gene of a render state id with the vestigial prefix, or null for a normal gene.
	 */
	public static Identifier vestigialOf(Identifier id) {
		return id.getPath().startsWith(VESTIGIAL_PREFIX)
				? Identifier.fromNamespaceAndPath(id.getNamespace(), id.getPath().substring(VESTIGIAL_PREFIX.length())) : null;
	}
}
