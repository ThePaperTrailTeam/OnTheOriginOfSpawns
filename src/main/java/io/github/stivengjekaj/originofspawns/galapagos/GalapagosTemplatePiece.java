package io.github.stivengjekaj.originofspawns.galapagos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * A piece from a template file: the camp, a tree, a bush, an outcrop, the crater, or the Beagle. The piece turns
 * round the middle of its template, so its center stays at its place. It keeps the air and the water of its template,
 * and it removes no blocks at random. A piece with a sea level, as the Beagle, turns its water above the sea into air.
 */
public class GalapagosTemplatePiece extends TemplateStructurePiece {
	/** The sea level of a piece that keeps all its water. */
	public static final int NO_SEA = Integer.MAX_VALUE;
	private final Rotation rotation;
	private final int sea;

	public GalapagosTemplatePiece(StructureTemplateManager manager, Identifier template, BlockPos center, int groundY,
			Rotation rotation) {
		this(manager, template, center, groundY, rotation, NO_SEA);
	}

	/**
	 * Makes a piece whose water at the sea level and above it becomes air.
	 */
	public GalapagosTemplatePiece(StructureTemplateManager manager, Identifier template, BlockPos center, int groundY,
			Rotation rotation, int sea) {
		super(ModStructures.TEMPLATE_PIECE, 0, manager, template, template.toString(),
				settings(manager, template, rotation, sea), origin(manager, template, center, groundY));
		this.rotation = rotation;
		this.sea = sea;
	}

	public GalapagosTemplatePiece(StructureTemplateManager manager, CompoundTag tag) {
		super(ModStructures.TEMPLATE_PIECE, tag, manager, location -> settings(manager, location,
				tag.read("Rot", Rotation.LEGACY_CODEC).orElse(Rotation.NONE), tag.getIntOr("Sea", NO_SEA)));
		this.rotation = tag.read("Rot", Rotation.LEGACY_CODEC).orElse(Rotation.NONE);
		this.sea = tag.getIntOr("Sea", NO_SEA);
	}

	/**
	 * Returns the middle of the template, the pivot of its rotation.
	 */
	public static BlockPos pivot(StructureTemplateManager manager, Identifier template) {
		Vec3i size = manager.getOrCreate(template).getSize();
		return new BlockPos(size.getX() / 2, 0, size.getZ() / 2);
	}

	private static BlockPos origin(StructureTemplateManager manager, Identifier template, BlockPos center, int groundY) {
		BlockPos pivot = pivot(manager, template);
		return new BlockPos(center.getX() - pivot.getX(), groundY, center.getZ() - pivot.getZ());
	}

	private static StructurePlaceSettings settings(StructureTemplateManager manager, Identifier template, Rotation rotation,
			int sea) {
		StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(rotation).setMirror(Mirror.NONE)
				.setRotationPivot(pivot(manager, template)).addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
		return sea == NO_SEA ? settings : settings.addProcessor(new DryAboveSeaProcessor(sea));
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
		super.addAdditionalSaveData(context, tag);
		tag.store("Rot", Rotation.LEGACY_CODEC, rotation);
		if (sea != NO_SEA) {
			tag.putInt("Sea", sea);
		}
	}

	public String templateName() {
		return templateName;
	}

	@Override
	protected void handleDataMarker(String markerId, BlockPos position, ServerLevelAccessor level, RandomSource random,
			BoundingBox chunkBB) {
	}
}
