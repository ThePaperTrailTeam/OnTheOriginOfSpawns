package io.github.stivengjekaj.originofspawns.registry;

import java.util.Set;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.player.GlowLightBlock;
import io.github.stivengjekaj.originofspawns.society.RoyalSocietyDeskBlock;
import io.github.stivengjekaj.originofspawns.society.RoyalSocietyDeskBlockEntity;
import io.github.stivengjekaj.originofspawns.society.RoyalSocietyDeskMenu;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
	public static final ResourceKey<Block> GLOW_LIGHT_KEY = ResourceKey.create(Registries.BLOCK, OriginOfSpawns.id("glow_light"));
	public static final Block GLOW_LIGHT = Registry.register(BuiltInRegistries.BLOCK, GLOW_LIGHT_KEY,
			new GlowLightBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LIGHT).setId(GLOW_LIGHT_KEY).noLootTable()));

	public static final ResourceKey<Block> DESK_KEY = ResourceKey.create(Registries.BLOCK, OriginOfSpawns.id("royal_society_desk"));
	public static final Block DESK = Registry.register(BuiltInRegistries.BLOCK, DESK_KEY,
			new RoyalSocietyDeskBlock(BlockBehaviour.Properties.of().setId(DESK_KEY).mapColor(MapColor.COLOR_BROWN)
					.strength(2.5F).sound(SoundType.WOOD).ignitedByLava().noOcclusion()));
	public static final BlockEntityType<RoyalSocietyDeskBlockEntity> DESK_ENTITY = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, OriginOfSpawns.id("royal_society_desk"),
			new BlockEntityType<>(RoyalSocietyDeskBlockEntity::new, Set.of(DESK)));
	public static final MenuType<RoyalSocietyDeskMenu> DESK_MENU = Registry.register(BuiltInRegistries.MENU,
			OriginOfSpawns.id("royal_society_desk"), new MenuType<>(RoyalSocietyDeskMenu::new, FeatureFlags.VANILLA_SET));

	public static final ResourceKey<Block> SPECIMEN_JAR_KEY = ResourceKey.create(Registries.BLOCK, OriginOfSpawns.id("specimen_jar"));
	public static final Block SPECIMEN_JAR = Registry.register(BuiltInRegistries.BLOCK, SPECIMEN_JAR_KEY,
			new io.github.stivengjekaj.originofspawns.museum.SpecimenJarBlock(BlockBehaviour.Properties.of().setId(SPECIMEN_JAR_KEY)
					.strength(0.3F).sound(SoundType.GLASS).noOcclusion().instabreak()));
	public static final BlockEntityType<io.github.stivengjekaj.originofspawns.museum.SpecimenJarBlockEntity> SPECIMEN_JAR_ENTITY =
			Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, OriginOfSpawns.id("specimen_jar"),
					new BlockEntityType<>(io.github.stivengjekaj.originofspawns.museum.SpecimenJarBlockEntity::new, Set.of(SPECIMEN_JAR)));

	public static final ResourceKey<Block> DISPLAY_CASE_KEY = ResourceKey.create(Registries.BLOCK, OriginOfSpawns.id("display_case"));
	public static final Block DISPLAY_CASE = Registry.register(BuiltInRegistries.BLOCK, DISPLAY_CASE_KEY,
			new io.github.stivengjekaj.originofspawns.museum.DisplayCaseBlock(BlockBehaviour.Properties.of().setId(DISPLAY_CASE_KEY)
					.strength(0.6F).sound(SoundType.GLASS).noOcclusion()));
	public static final BlockEntityType<io.github.stivengjekaj.originofspawns.museum.DisplayCaseBlockEntity> DISPLAY_CASE_ENTITY =
			Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, OriginOfSpawns.id("display_case"),
					new BlockEntityType<>(io.github.stivengjekaj.originofspawns.museum.DisplayCaseBlockEntity::new, Set.of(DISPLAY_CASE)));

	public static final ResourceKey<Block> SEQUENCER_KEY = ResourceKey.create(Registries.BLOCK, OriginOfSpawns.id("sequencer"));
	public static final Block SEQUENCER = Registry.register(BuiltInRegistries.BLOCK, SEQUENCER_KEY,
			new io.github.stivengjekaj.originofspawns.museum.SequencerBlock(BlockBehaviour.Properties.of().setId(SEQUENCER_KEY)
					.strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)
					.lightLevel(state -> state.getValue(io.github.stivengjekaj.originofspawns.museum.SequencerBlock.WORKING) ? 4 : 0)));
	public static final BlockEntityType<io.github.stivengjekaj.originofspawns.museum.SequencerBlockEntity> SEQUENCER_ENTITY =
			Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, OriginOfSpawns.id("sequencer"),
					new BlockEntityType<>(io.github.stivengjekaj.originofspawns.museum.SequencerBlockEntity::new, Set.of(SEQUENCER)));
	public static final MenuType<io.github.stivengjekaj.originofspawns.museum.SequencerMenu> SEQUENCER_MENU = Registry.register(
			BuiltInRegistries.MENU, OriginOfSpawns.id("sequencer"),
			new MenuType<>(io.github.stivengjekaj.originofspawns.museum.SequencerMenu::new, FeatureFlags.VANILLA_SET));

	public static final ResourceKey<Block> LAB_KEY = ResourceKey.create(Registries.BLOCK, OriginOfSpawns.id("lab"));
	public static final Block LAB = Registry.register(BuiltInRegistries.BLOCK, LAB_KEY,
			new io.github.stivengjekaj.originofspawns.museum.LabBlock(BlockBehaviour.Properties.of().setId(LAB_KEY)
					.strength(5.0F, 1200.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)
					.lightLevel(state -> state.getValue(io.github.stivengjekaj.originofspawns.museum.LabBlock.WORKING) ? 7 : 0)));
	public static final BlockEntityType<io.github.stivengjekaj.originofspawns.museum.LabBlockEntity> LAB_ENTITY =
			Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, OriginOfSpawns.id("lab"),
					new BlockEntityType<>(io.github.stivengjekaj.originofspawns.museum.LabBlockEntity::new, Set.of(LAB)));
	public static final MenuType<io.github.stivengjekaj.originofspawns.museum.LabMenu> LAB_MENU = Registry.register(
			BuiltInRegistries.MENU, OriginOfSpawns.id("lab"),
			new MenuType<>(io.github.stivengjekaj.originofspawns.museum.LabMenu::new, FeatureFlags.VANILLA_SET));

	private ModBlocks() {
	}

	/**
	 * Loads the class, so that the blocks are in the registry.
	 */
	public static void register() {
	}
}
