package io.github.stivengjekaj.originofspawns.galapagos;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * One isle of a Galapagos: a mound of tuff, basalt, sand, and dry grass from the sea floor up, with its plants. Each
 * isle is one piece with its own bounding box.
 */
public class IslePiece extends StructurePiece {
	private final IsleShape shape;
	private final int index;
	private final String isleId;
	private final int seaLevel;

	/**
	 * A plant of the isle at a column: a sweet berry bush, a cactus, or a dead bush.
	 */
	public record Plant(int x, int z, BlockState state, int size, boolean flower) {
	}

	public IslePiece(IsleShape shape, int index, String isleId, int seaLevel, int floor) {
		super(ModStructures.ISLE_PIECE, 0, box(shape, seaLevel, floor));
		this.shape = shape;
		this.index = index;
		this.isleId = isleId;
		this.seaLevel = seaLevel;
	}

	public IslePiece(CompoundTag tag) {
		super(ModStructures.ISLE_PIECE, tag);
		IsleShape.Pad pad = tag.getBooleanOr("HasPad", false)
				? new IsleShape.Pad(tag.getIntOr("PadMinX", 0), tag.getIntOr("PadMinZ", 0), tag.getIntOr("PadMaxX", 0),
						tag.getIntOr("PadMaxZ", 0), tag.getIntOr("PadHeight", 0))
				: null;
		this.shape = new IsleShape(IsleKind.byName(tag.getStringOr("Kind", "main")).orElse(IsleKind.MAIN),
				tag.getIntOr("CX", 0), tag.getIntOr("CZ", 0), tag.getIntOr("Radius", 20), tag.getIntOr("Height", 10),
				tag.getIntOr("Beach", 3), tag.getLongOr("Seed", 0L), tag.getFloatOr("Cliff", Float.NaN), pad);
		this.index = tag.getIntOr("Index", 1);
		this.isleId = tag.getStringOr("IsleId", "");
		this.seaLevel = tag.getIntOr("Sea", 63);
	}

	private static BoundingBox box(IsleShape shape, int seaLevel, int floor) {
		int reach = shape.maxRadius() + 12;
		return new BoundingBox(shape.centerX() - reach, Math.min(floor, seaLevel - 40), shape.centerZ() - reach,
				shape.centerX() + reach, seaLevel + shape.height() + 12, shape.centerZ() + reach);
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
		tag.putString("Kind", shape.kind().getSerializedName());
		tag.putInt("CX", shape.centerX());
		tag.putInt("CZ", shape.centerZ());
		tag.putInt("Radius", shape.radius());
		tag.putInt("Height", shape.height());
		tag.putInt("Beach", shape.beach());
		tag.putLong("Seed", shape.seed());
		tag.putFloat("Cliff", shape.cliffAngle());
		if (shape.pad() != null) {
			tag.putBoolean("HasPad", true);
			tag.putInt("PadMinX", shape.pad().minX());
			tag.putInt("PadMinZ", shape.pad().minZ());
			tag.putInt("PadMaxX", shape.pad().maxX());
			tag.putInt("PadMaxZ", shape.pad().maxZ());
			tag.putInt("PadHeight", shape.pad().height());
		}
		tag.putInt("Index", index);
		tag.putString("IsleId", isleId);
		tag.putInt("Sea", seaLevel);
	}

	public IsleShape shape() {
		return shape;
	}

	public IsleKind kind() {
		return shape.kind();
	}

	public int index() {
		return index;
	}

	/**
	 * Returns the id of the isle in the pools: the start chunk of its Galapagos, its kind, and its number.
	 */
	public String isleId() {
		return isleId;
	}

	/**
	 * Returns the y of the top block of the ground at the column.
	 */
	public static int topY(int seaLevel, float land) {
		return seaLevel - 1 + Mth.floor(land);
	}

	@Override
	public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
			RandomSource random, BoundingBox chunkBB, net.minecraft.world.level.ChunkPos chunkPos, BlockPos referencePos) {
		SimplexNoise noise = new SimplexNoise(RandomSource.create(shape.seed()));
		SimplexNoise patches = new SimplexNoise(RandomSource.create(shape.seed() ^ 0x5DEECE66DL));
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = Math.max(chunkBB.minX(), boundingBox.minX()); x <= Math.min(chunkBB.maxX(), boundingBox.maxX()); x++) {
			for (int z = Math.max(chunkBB.minZ(), boundingBox.minZ()); z <= Math.min(chunkBB.maxZ(), boundingBox.maxZ()); z++) {
				float land = shape.heightAt(noise, x, z);
				int top = topY(seaLevel, land);
				int floor = floor(level, pos, x, z, Math.min(top, seaLevel - 1));
				if (top <= floor) {
					continue;
				}
				double patch = 0.5 * patches.get(x * 0.12, z * 0.12);
				long hash = Mth.getSeed(x, 0, z) ^ shape.seed();
				for (int y = floor + 1; y <= top; y++) {
					pos.set(x, y, z);
					level.setBlock(pos, block(land, top - y, y, patch, hash), 2);
				}
				if (top >= seaLevel - 1) {
					decorate(level, pos, x, z, top, land, hash);
				}
			}
		}
		for (Plant plant : plants()) {
			if (chunkBB.isInside(plant.x(), chunkBB.minY(), plant.z())) {
				placePlant(level, pos, plant, topY(seaLevel, shape.heightAt(noise, plant.x(), plant.z())));
			}
		}
		BlockPos bed = fossilBed();
		if (bed != null && chunkBB.isInside(bed.getX(), chunkBB.minY(), bed.getZ())) {
			placeFossilBed(level, bed, topY(seaLevel, shape.heightAt(noise, bed.getX(), bed.getZ())));
		}
		for (BlockPos flock : flocks()) {
			if (chunkBB.isInside(flock.getX(), chunkBB.minY(), flock.getZ())) {
				spawnFlock(level, flock, topY(seaLevel, shape.heightAt(noise, flock.getX(), flock.getZ())) + 1);
			}
		}
	}

	/**
	 * Returns the column of the fossil bed of the isle: in its beach, or null when the seed finds no beach.
	 */
	public BlockPos fossilBed() {
		RandomSource random = RandomSource.create(shape.seed() * 7L + 3L);
		SimplexNoise noise = new SimplexNoise(RandomSource.create(shape.seed()));
		for (int attempt = 0; attempt < 40; attempt++) {
			double angle = random.nextDouble() * Math.PI * 2.0;
			double distance = shape.edge(angle) - 1.0 - random.nextDouble() * shape.beach();
			int x = Mth.floor(shape.centerX() + Math.cos(angle) * distance);
			int z = Mth.floor(shape.centerZ() + Math.sin(angle) * distance);
			float land = shape.heightAt(noise, x, z);
			if (land >= 0.0F && land <= 1.5F) {
				return new BlockPos(x, 0, z);
			}
		}
		return null;
	}

	/**
	 * Puts 1 to 3 blocks of suspicious sand 1 to 3 blocks under the beach. A player brushes fossils of the record of
	 * the isle out of them.
	 */
	private void placeFossilBed(WorldGenLevel level, BlockPos column, int top) {
		RandomSource random = RandomSource.create(shape.seed() ^ column.asLong());
		var replace = net.minecraft.core.HolderSet.direct(Blocks.SAND.builtInRegistryHolder(), Blocks.GRAVEL.builtInRegistryHolder(),
				Blocks.SMOOTH_BASALT.builtInRegistryHolder(), Blocks.BASALT.builtInRegistryHolder(), Blocks.TUFF.builtInRegistryHolder());
		BlockPos center = new BlockPos(column.getX(), top - 1 - random.nextInt(3), column.getZ());
		int count = 1 + random.nextInt(3);
		int placed = 0;
		for (int attempt = 0; attempt < 12 && placed < count; attempt++) {
			BlockPos pos = attempt == 0 ? center : center.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
			if (io.github.stivengjekaj.originofspawns.fossil.FossilBedFeature.place(level, pos,
					Blocks.SUSPICIOUS_SAND.defaultBlockState(), replace, random.nextLong())) {
				placed++;
			}
		}
	}

	/**
	 * Returns the places of the 1 or 2 flocks of finches that the isle gets when the world makes it.
	 */
	public List<BlockPos> flocks() {
		RandomSource random = RandomSource.create(shape.seed() * 13L + 5L);
		SimplexNoise noise = new SimplexNoise(RandomSource.create(shape.seed()));
		List<BlockPos> places = new ArrayList<>();
		int count = 1 + random.nextInt(2);
		for (int attempt = 0; attempt < 40 && places.size() < count; attempt++) {
			double angle = random.nextDouble() * Math.PI * 2.0;
			double distance = random.nextDouble() * shape.radius() * 0.7;
			int x = Mth.floor(shape.centerX() + Math.cos(angle) * distance);
			int z = Mth.floor(shape.centerZ() + Math.sin(angle) * distance);
			if (shape.heightAt(noise, x, z) > 1.5F) {
				places.add(new BlockPos(x, 0, z));
			}
		}
		return places;
	}

	/**
	 * Puts a flock of 3 to 6 finches at the place. Their beaks come from the start table of the kind of isle, because
	 * the live pool of the isle is not ready while the world makes the chunk.
	 */
	private void spawnFlock(WorldGenLevel level, BlockPos place, int y) {
		RandomSource random = RandomSource.create(shape.seed() ^ place.asLong());
		var shares = io.github.stivengjekaj.originofspawns.finch.BeakPools.start(shape.kind());
		io.github.stivengjekaj.originofspawns.finch.Finch leader = null;
		int size = 3 + random.nextInt(4);
		for (int each = 0; each < size; each++) {
			var finch = io.github.stivengjekaj.originofspawns.registry.ModEntities.FINCH.create(level.getLevel(),
					net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
			if (finch == null) {
				return;
			}
			finch.snapTo(place.getX() + 0.5 + random.nextInt(3) - 1, y, place.getZ() + 0.5 + random.nextInt(3) - 1,
					random.nextFloat() * 360.0F, 0.0F);
			finch.setBeak(shares.pick(random));
			finch.setColor(io.github.stivengjekaj.originofspawns.finch.FeatherColor.pick(random));
			finch.setLeader(leader);
			if (leader == null) {
				leader = finch;
			}
			level.addFreshEntityWithPassengers(finch);
		}
	}

	/**
	 * Finds the sea floor under the column: the first block from the top down that is not water and not air.
	 */
	private int floor(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int from) {
		for (int y = from; y > boundingBox.minY(); y--) {
			BlockState state = level.getBlockState(pos.set(x, y, z));
			if (!state.isAir() && state.getFluidState().isEmpty() && !state.is(Blocks.SEAGRASS) && !state.is(Blocks.TALL_SEAGRASS)
					&& !state.is(Blocks.KELP) && !state.is(Blocks.KELP_PLANT)) {
				return y;
			}
		}
		return boundingBox.minY();
	}

	/**
	 * Returns the block of the isle at a height. The depth is the number of blocks under the top of the column.
	 */
	private BlockState block(float land, int depth, int y, double patch, long hash) {
		boolean rock = shape.kind() == IsleKind.ROCK;
		if (y < seaLevel - 4) {
			return patch > 0.1 ? Blocks.BASALT.defaultBlockState() : Blocks.TUFF.defaultBlockState();
		}
		if (y < seaLevel - 1 || land < 0.0F) {
			if (rock) {
				return patch > 0.0 ? Blocks.BASALT.defaultBlockState() : Blocks.TUFF.defaultBlockState();
			}
			return patch > 0.45 ? Blocks.GRAVEL.defaultBlockState() : Blocks.SAND.defaultBlockState();
		}
		if (land <= 1.5F) {
			// The beach ring, at the sea level and 1 block above.
			if (rock) {
				return patch > 0.2 ? Blocks.GRAVEL.defaultBlockState() : Blocks.SMOOTH_BASALT.defaultBlockState();
			}
			return Blocks.SAND.defaultBlockState();
		}
		if (land <= shape.height() / 2.0F && !rock) {
			// The low slope: dry soil over the tuff.
			if (depth > 2) {
				return Blocks.TUFF.defaultBlockState();
			}
			if (shape.kind() == IsleKind.CACTUS) {
				return (hash & 3) == 0 ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.SAND.defaultBlockState();
			}
			return depth == 0 && (hash & 1) == 0 ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.DIRT.defaultBlockState();
		}
		if (rock) {
			int pick = (int) ((hash >>> 8) & 7);
			return pick < 3 ? Blocks.BASALT.defaultBlockState()
					: pick < 5 ? Blocks.SMOOTH_BASALT.defaultBlockState() : Blocks.TUFF.defaultBlockState();
		}
		return patch > 0.55 ? Blocks.BASALT.defaultBlockState() : Blocks.TUFF.defaultBlockState();
	}

	/**
	 * Puts the small plants on a column of the low slope: dry grass, and leaf litter on the scrub isles.
	 */
	private void decorate(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int top, float land, long hash) {
		if (land <= 1.5F || land > shape.height() / 2.0F || shape.kind() == IsleKind.ROCK) {
			return;
		}
		pos.set(x, top + 1, z);
		if (!level.getBlockState(pos).isAir()) {
			return;
		}
		int roll = (int) ((hash >>> 16) & 127);
		BlockState below = level.getBlockState(pos.below());
		if (!below.is(Blocks.DIRT) && !below.is(Blocks.COARSE_DIRT) && !below.is(Blocks.SAND)) {
			return;
		}
		if (shape.kind() == IsleKind.SCRUB && roll < 20) {
			level.setBlock(pos, Blocks.LEAF_LITTER.defaultBlockState(), 2);
		} else if (roll < 30) {
			level.setBlock(pos, Blocks.SHORT_DRY_GRASS.defaultBlockState(), 2);
		} else if (roll < 36 && !below.is(Blocks.SAND)) {
			level.setBlock(pos, Blocks.TALL_DRY_GRASS.defaultBlockState(), 2);
		}
	}

	/**
	 * Returns the plants of the isle: sweet berry bushes, cacti, and dead bushes, at places that its seed fixes.
	 */
	public List<Plant> plants() {
		RandomSource random = RandomSource.create(shape.seed() * 31L + 17L);
		List<Plant> plants = new ArrayList<>();
		switch (shape.kind()) {
			case MAIN -> {
				add(plants, random, 4 + random.nextInt(5), Blocks.SWEET_BERRY_BUSH.defaultBlockState()
						.setValue(SweetBerryBushBlock.AGE, 3), 1, false, false);
				add(plants, random, 3 + random.nextInt(4), Blocks.CACTUS.defaultBlockState(), 2, false, false);
			}
			case ROCK -> {
				add(plants, random, 2 + random.nextInt(3), Blocks.SWEET_BERRY_BUSH.defaultBlockState()
						.setValue(SweetBerryBushBlock.AGE, 3), 1, false, true);
				add(plants, random, 1 + random.nextInt(3), Blocks.DEAD_BUSH.defaultBlockState(), 1, false, true);
			}
			case CACTUS -> {
				int top = (int) (Math.PI * shape.radius() * shape.radius() * 0.6);
				for (int each = 0; each < Math.max(2, top / 30); each++) {
					add(plants, random, 1, Blocks.CACTUS.defaultBlockState(), 1 + random.nextInt(3),
							random.nextFloat() < 0.3F, false);
				}
				add(plants, random, 3 + random.nextInt(3), Blocks.DEAD_BUSH.defaultBlockState(), 1, false, false);
			}
			case SCRUB -> add(plants, random, 2 + random.nextInt(3), Blocks.DEAD_BUSH.defaultBlockState(), 1, false, false);
		}
		return plants;
	}

	private void add(List<Plant> plants, RandomSource random, int count, BlockState state, int size, boolean flower,
			boolean anyHeight) {
		SimplexNoise noise = new SimplexNoise(RandomSource.create(shape.seed()));
		for (int each = 0; each < count; each++) {
			for (int attempt = 0; attempt < 20; attempt++) {
				double angle = random.nextDouble() * Math.PI * 2.0;
				double distance = random.nextDouble() * shape.radius() * 0.85;
				int x = Mth.floor(shape.centerX() + Math.cos(angle) * distance);
				int z = Mth.floor(shape.centerZ() + Math.sin(angle) * distance);
				float land = shape.heightAt(noise, x, z);
				boolean low = land > 1.5F && (anyHeight || land <= shape.height() / 2.0F);
				boolean taken = plants.stream().anyMatch(plant -> Math.abs(plant.x() - x) <= 1 && Math.abs(plant.z() - z) <= 1);
				if (low && !taken && (shape.pad() == null || shape.pad().distance(x, z) > 2.0)) {
					plants.add(new Plant(x, z, state, size, flower));
					break;
				}
			}
		}
	}

	private void placePlant(WorldGenLevel level, BlockPos.MutableBlockPos pos, Plant plant, int top) {
		pos.set(plant.x(), top, plant.z());
		if (plant.state().is(Blocks.CACTUS)) {
			level.setBlock(pos, Blocks.SAND.defaultBlockState(), 2);
			for (int up = 1; up <= plant.size(); up++) {
				level.setBlock(pos.set(plant.x(), top + up, plant.z()), plant.state().setValue(CactusBlock.AGE, 0), 2);
			}
			if (plant.flower()) {
				level.setBlock(pos.set(plant.x(), top + plant.size() + 1, plant.z()), Blocks.CACTUS_FLOWER.defaultBlockState(), 2);
			}
			return;
		}
		if (plant.state().is(Blocks.SWEET_BERRY_BUSH)) {
			level.setBlock(pos, Blocks.DIRT.defaultBlockState(), 2);
		} else if (plant.state().is(Blocks.DEAD_BUSH)) {
			level.setBlock(pos, Blocks.COARSE_DIRT.defaultBlockState(), 2);
		}
		level.setBlock(pos.set(plant.x(), top + 1, plant.z()), plant.state(), 2);
	}
}
