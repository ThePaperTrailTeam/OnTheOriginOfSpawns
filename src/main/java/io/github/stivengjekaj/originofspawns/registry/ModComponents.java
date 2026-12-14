package io.github.stivengjekaj.originofspawns.registry;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.notebook.NotebookCopy;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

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

	private ModComponents() {
	}

	/**
	 * Loads the class, so that the components are in the registry.
	 */
	public static void register() {
	}
}
