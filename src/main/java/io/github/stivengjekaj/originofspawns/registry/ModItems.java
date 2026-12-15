package io.github.stivengjekaj.originofspawns.registry;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.notebook.BeagleNotebookItem;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

public final class ModItems {
	public static final ResourceKey<Item> BEAGLE_NOTEBOOK_KEY =
			ResourceKey.create(Registries.ITEM, OriginOfSpawns.id("beagle_notebook"));
	public static final Item BEAGLE_NOTEBOOK = Registry.register(BuiltInRegistries.ITEM, BEAGLE_NOTEBOOK_KEY,
			new BeagleNotebookItem(new Item.Properties().setId(BEAGLE_NOTEBOOK_KEY).stacksTo(1)));

	public static final ResourceKey<Item> DESK_KEY =
			ResourceKey.create(Registries.ITEM, OriginOfSpawns.id("royal_society_desk"));
	public static final Item DESK = Registry.register(BuiltInRegistries.ITEM, DESK_KEY,
			new net.minecraft.world.item.BlockItem(ModBlocks.DESK, new Item.Properties().setId(DESK_KEY)
					.useBlockDescriptionPrefix()));

	public static final ResourceKey<Item> FIELD_NOTES_KEY =
			ResourceKey.create(Registries.ITEM, OriginOfSpawns.id("field_notes"));
	public static final Item FIELD_NOTES = Registry.register(BuiltInRegistries.ITEM, FIELD_NOTES_KEY,
			new io.github.stivengjekaj.originofspawns.society.FieldNotesItem(new Item.Properties().setId(FIELD_NOTES_KEY)
					.stacksTo(16), false));
	public static final ResourceKey<Item> RARE_FIELD_NOTES_KEY =
			ResourceKey.create(Registries.ITEM, OriginOfSpawns.id("rare_field_notes"));
	public static final Item RARE_FIELD_NOTES = Registry.register(BuiltInRegistries.ITEM, RARE_FIELD_NOTES_KEY,
			new io.github.stivengjekaj.originofspawns.society.FieldNotesItem(new Item.Properties().setId(RARE_FIELD_NOTES_KEY)
					.stacksTo(16).rarity(net.minecraft.world.item.Rarity.RARE), true));

	public static final ResourceKey<Item> FOSSIL_KEY = ResourceKey.create(Registries.ITEM, OriginOfSpawns.id("fossil"));
	public static final Item FOSSIL = Registry.register(BuiltInRegistries.ITEM, FOSSIL_KEY,
			new io.github.stivengjekaj.originofspawns.fossil.FossilItem(new Item.Properties().setId(FOSSIL_KEY).stacksTo(16)));

	public static final ResourceKey<Item> SPECIMEN_JAR_KEY = ResourceKey.create(Registries.ITEM, OriginOfSpawns.id("specimen_jar"));
	public static final Item SPECIMEN_JAR = Registry.register(BuiltInRegistries.ITEM, SPECIMEN_JAR_KEY,
			new io.github.stivengjekaj.originofspawns.museum.SpecimenJarItem(ModBlocks.SPECIMEN_JAR,
					new Item.Properties().setId(SPECIMEN_JAR_KEY).stacksTo(16).useBlockDescriptionPrefix()));

	public static final ResourceKey<Item> DISPLAY_CASE_KEY = ResourceKey.create(Registries.ITEM, OriginOfSpawns.id("display_case"));
	public static final Item DISPLAY_CASE = Registry.register(BuiltInRegistries.ITEM, DISPLAY_CASE_KEY,
			new net.minecraft.world.item.BlockItem(ModBlocks.DISPLAY_CASE, new Item.Properties().setId(DISPLAY_CASE_KEY).useBlockDescriptionPrefix()));

	public static final ResourceKey<Item> SEQUENCER_KEY = ResourceKey.create(Registries.ITEM, OriginOfSpawns.id("sequencer"));
	public static final Item SEQUENCER = Registry.register(BuiltInRegistries.ITEM, SEQUENCER_KEY,
			new net.minecraft.world.item.BlockItem(ModBlocks.SEQUENCER, new Item.Properties().setId(SEQUENCER_KEY)
					.useBlockDescriptionPrefix()));

	public static final ResourceKey<Item> LAB_KEY = ResourceKey.create(Registries.ITEM, OriginOfSpawns.id("lab"));
	public static final Item LAB = Registry.register(BuiltInRegistries.ITEM, LAB_KEY,
			new net.minecraft.world.item.BlockItem(ModBlocks.LAB, new Item.Properties().setId(LAB_KEY).useBlockDescriptionPrefix()));

	public static final ResourceKey<Item> FINCH_SPAWN_EGG_KEY =
			ResourceKey.create(Registries.ITEM, OriginOfSpawns.id("finch_spawn_egg"));
	public static final Item FINCH_SPAWN_EGG = Registry.register(BuiltInRegistries.ITEM, FINCH_SPAWN_EGG_KEY,
			new net.minecraft.world.item.SpawnEggItem(new Item.Properties().setId(FINCH_SPAWN_EGG_KEY)
					.spawnEgg(ModEntities.FINCH)));

	private static final ResourceKey<CreativeModeTab> SPAWN_EGGS =
			ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("spawn_eggs"));

	private static final ResourceKey<CreativeModeTab> FUNCTIONAL =
			ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("functional_blocks"));

	private static final ResourceKey<CreativeModeTab> TOOLS =
			ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("tools_and_utilities"));

	private ModItems() {
	}

	public static void register() {
		CreativeModeTabEvents.modifyOutputEvent(TOOLS).register(output -> {
			output.accept(BEAGLE_NOTEBOOK);
			output.accept(FIELD_NOTES);
			output.accept(RARE_FIELD_NOTES);
			output.accept(SPECIMEN_JAR);
			output.accept(DISPLAY_CASE);
			output.accept(SEQUENCER);
			output.accept(LAB);
		});
		CreativeModeTabEvents.modifyOutputEvent(FUNCTIONAL).register(output -> output.accept(DESK));
		CreativeModeTabEvents.modifyOutputEvent(SPAWN_EGGS).register(output -> output.accept(FINCH_SPAWN_EGG));
	}
}
