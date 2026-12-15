package io.github.stivengjekaj.originofspawns.galapagos;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/**
 * The structure types and the piece types of the Galapagos and the Beagle.
 */
public final class ModStructures {
	public static final StructurePieceType ISLE_PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE,
			OriginOfSpawns.id("galapagos_isle"), (StructurePieceType.ContextlessType) IslePiece::new);
	public static final StructurePieceType TEMPLATE_PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE,
			OriginOfSpawns.id("template"), (StructurePieceType.StructureTemplateType) GalapagosTemplatePiece::new);
	public static final StructureType<GalapagosStructure> GALAPAGOS = Registry.register(BuiltInRegistries.STRUCTURE_TYPE,
			OriginOfSpawns.id("galapagos"), () -> GalapagosStructure.CODEC);

	public static final StructureType<BeagleStructure> BEAGLE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE,
			OriginOfSpawns.id("beagle"), () -> BeagleStructure.CODEC);
	public static final ResourceKey<Structure> BEAGLE_KEY = ResourceKey.create(Registries.STRUCTURE,
			OriginOfSpawns.id("beagle"));

	public static final ResourceKey<Structure> GALAPAGOS_KEY = ResourceKey.create(Registries.STRUCTURE,
			OriginOfSpawns.id("galapagos"));

	private ModStructures() {
	}

	public static void register() {
	}
}
