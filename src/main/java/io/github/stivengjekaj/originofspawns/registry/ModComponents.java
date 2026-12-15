package io.github.stivengjekaj.originofspawns.registry;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.notebook.NotebookCopy;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/**
 * The item data of the mod.
 */
public final class ModComponents {
	/**
	 * The owner of a Beagle Notebook.
	 */
	public static final DataComponentType<NotebookCopy.Owner> NOTEBOOK_OWNER = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE, OriginOfSpawns.id("notebook_owner"),
			DataComponentType.<NotebookCopy.Owner>builder().persistent(NotebookCopy.Owner.CODEC)
					.networkSynchronized(NotebookCopy.Owner.STREAM_CODEC).build());
	/**
	 * The pages that a Beagle Notebook carries.
	 */
	public static final DataComponentType<NotebookCopy> NOTEBOOK_PAGES = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE, OriginOfSpawns.id("notebook_pages"),
			DataComponentType.<NotebookCopy>builder().persistent(NotebookCopy.CODEC)
					.networkSynchronized(NotebookCopy.STREAM_CODEC).cacheEncoding().build());

	/**
	 * The author of a Beagle Notebook from the voyage, for example "C. Darwin". The notebook shows the pages of its
	 * author before the pages of the reader.
	 */
	public static final DataComponentType<String> VOYAGE_AUTHOR = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE, OriginOfSpawns.id("voyage_author"),
			DataComponentType.<String>builder().persistent(com.mojang.serialization.Codec.STRING)
					.networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8).build());

	/**
	 * The mob of the past that a fossil holds.
	 */
	public static final DataComponentType<io.github.stivengjekaj.originofspawns.fossil.FossilData> FOSSIL = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE, OriginOfSpawns.id("fossil"),
			DataComponentType.<io.github.stivengjekaj.originofspawns.fossil.FossilData>builder()
					.persistent(io.github.stivengjekaj.originofspawns.fossil.FossilData.CODEC)
					.networkSynchronized(io.github.stivengjekaj.originofspawns.fossil.FossilData.STREAM_CODEC).build());

	/**
	 * What a specimen jar holds: water, or a mob with its data.
	 */
	public static final DataComponentType<io.github.stivengjekaj.originofspawns.museum.SpecimenData> SPECIMEN = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE, OriginOfSpawns.id("specimen"),
			DataComponentType.<io.github.stivengjekaj.originofspawns.museum.SpecimenData>builder()
					.persistent(io.github.stivengjekaj.originofspawns.museum.SpecimenData.CODEC)
					.networkSynchronized(io.github.stivengjekaj.originofspawns.museum.SpecimenData.STREAM_CODEC).build());

	/**
	 * The grade of fossil that a curator trade wants. Only a trade cost has it, never a fossil.
	 */
	public static final DataComponentType<io.github.stivengjekaj.originofspawns.museum.Curators.Grade> FOSSIL_GRADE =
			Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, OriginOfSpawns.id("fossil_grade"),
					DataComponentType.<io.github.stivengjekaj.originofspawns.museum.Curators.Grade>builder()
							.persistent(io.github.stivengjekaj.originofspawns.museum.Curators.Grade.CODEC)
							.networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.fromCodec(
									io.github.stivengjekaj.originofspawns.museum.Curators.Grade.CODEC)).build());

	/**
	 * The species that rare field notes of a curator teach.
	 */
	public static final DataComponentType<Identifier> NOTES_SPECIES = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
			OriginOfSpawns.id("notes_species"), DataComponentType.<Identifier>builder().persistent(Identifier.CODEC)
					.networkSynchronized(Identifier.STREAM_CODEC).build());

	/**
	 * The genes of the mob that dropped the item. The item does not stack with an item with no genes.
	 */
	public static final DataComponentType<io.github.stivengjekaj.originofspawns.museum.DropGenes.Carried> DROP_GENES =
			Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, OriginOfSpawns.id("drop_genes"),
					DataComponentType.<io.github.stivengjekaj.originofspawns.museum.DropGenes.Carried>builder()
							.persistent(io.github.stivengjekaj.originofspawns.museum.DropGenes.Carried.CODEC)
							.networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.fromCodecWithRegistries(
									io.github.stivengjekaj.originofspawns.museum.DropGenes.Carried.CODEC)).build());

	/**
	 * The fossil of a revived spawn egg. The mob from the egg takes its genes.
	 */
	public static final DataComponentType<io.github.stivengjekaj.originofspawns.fossil.FossilData> REVIVED = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE, OriginOfSpawns.id("revived"),
			DataComponentType.<io.github.stivengjekaj.originofspawns.fossil.FossilData>builder()
					.persistent(io.github.stivengjekaj.originofspawns.fossil.FossilData.CODEC)
					.networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.fromCodecWithRegistries(
							io.github.stivengjekaj.originofspawns.fossil.FossilData.CODEC)).build());

	private ModComponents() {
	}

	/**
	 * Loads the class, so that the components are in the registry.
	 */
	public static void register() {
	}
}
