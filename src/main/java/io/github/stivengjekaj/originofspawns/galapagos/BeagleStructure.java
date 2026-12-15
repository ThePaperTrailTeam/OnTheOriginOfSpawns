package io.github.stivengjekaj.originofspawns.galapagos;

import java.util.Optional;

import com.mojang.serialization.MapCodec;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import org.jspecify.annotations.Nullable;

/**
 * The HMS Beagle: a large wreck on its side in shallow water near a beach. Its deck and masts look to the beach.
 */
public class BeagleStructure extends Structure {
	public static final MapCodec<BeagleStructure> CODEC = simpleCodec(BeagleStructure::new);
	public static final Identifier WRECK = OriginOfSpawns.id("beagle/wreck");
	/** The template stands with its bottom row this many blocks under the sea level. */
	public static final int DEPTH = 7;
	/** The least water over the sea floor at the start. */
	public static final int MIN_WATER = 4;
	/** The most water over the sea floor at the start. */
	public static final int MAX_WATER = 9;
	/** A beach must be in this many blocks of the start. */
	public static final int BEACH_DISTANCE = 24;

	public BeagleStructure(StructureSettings settings) {
		super(settings);
	}

	/**
	 * Returns the angle to the nearest beach in 24 blocks, of 8 directions, or null.
	 */
	public static @Nullable Double beachAngle(GenerationContext context, int x, int z, int sea) {
		for (int distance = 8; distance <= BEACH_DISTANCE; distance += 8) {
			for (int direction = 0; direction < 8; direction++) {
				double angle = direction * Math.PI / 4.0;
				int bx = x + (int) Math.round(Math.cos(angle) * distance);
				int bz = z + (int) Math.round(Math.sin(angle) * distance);
				if (context.biomeResolver().getNoiseBiome(QuartPos.fromBlock(bx), QuartPos.fromBlock(sea),
						QuartPos.fromBlock(bz)).is(BiomeTags.IS_BEACH)) {
					return angle;
				}
			}
		}
		return null;
	}

	@Override
	public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		ChunkPos chunk = context.chunkPos();
		int sea = context.chunkGenerator().getSeaLevel();
		// The structure tries 8 places in the chunk.
		for (int attempt = 0; attempt < 8; attempt++) {
			int x = chunk.getBlockX(context.random().nextInt(16));
			int z = chunk.getBlockZ(context.random().nextInt(16));
			int floor = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(),
					context.randomState());
			int water = sea - floor;
			if (water < MIN_WATER || water > MAX_WATER) {
				continue;
			}
			Double beach = beachAngle(context, x, z, sea);
			if (beach == null) {
				continue;
			}
			Rotation rotation = GalapagosLayout.facing(beach);
			BlockPos center = new BlockPos(x, sea - DEPTH, z);
			return Optional.of(new GenerationStub(center, builder -> builder.addPiece(new GalapagosTemplatePiece(
					context.structureTemplateManager(), WRECK, center, sea - DEPTH, rotation))));
		}
		return Optional.empty();
	}

	@Override
	public StructureType<?> type() {
		return ModStructures.BEAGLE;
	}
}
