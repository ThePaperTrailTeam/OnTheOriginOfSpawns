package io.github.stivengjekaj.originofspawns.galapagos;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

import org.jspecify.annotations.Nullable;

/**
 * Plans a Galapagos: the main island in the middle, a rock isle, and 1 to 3 more isles round it, with 60 degrees or
 * more between two isles and 12 blocks or more of water between their edges. An isle that falls on land tries other
 * angles and kinds. A group with fewer than 3 isles does not generate. The camp goes on the side of the main
 * island that looks away from the other isles.
 */
public final class GalapagosLayout {
	/** The group fits in a square of 160 blocks: no edge of an isle is more than 80 blocks from the center. */
	public static final int MAX_REACH = 80;
	/** The least water between the edges of two isles. */
	public static final int WATER_GAP = 12;
	/** A group has 3 isles or more, with the main island. */
	public static final int MIN_ISLES = 3;
	/** The least angle between two isles round the main island, in degrees. */
	public static final double MIN_ANGLE = 60.0;
	/**
	 * The turns from its own angle that an isle tries, in radians: 0, then 15 and 30 degrees to each side, then the full
	 * circle in steps of 30 degrees.
	 */
	private static final double[] ANGLE_TRIES = angleTries();
	public static final Identifier CAMP = OriginOfSpawns.id("galapagos/camp");
	public static final Identifier CRATER = OriginOfSpawns.id("galapagos/features/crater");
	private static final Identifier[] ACACIAS = {OriginOfSpawns.id("galapagos/features/acacia_small_a"),
			OriginOfSpawns.id("galapagos/features/acacia_small_b")};
	private static final Identifier OAK_BUSH = OriginOfSpawns.id("galapagos/features/oak_bush");
	private static final Identifier[] OUTCROPS = {OriginOfSpawns.id("galapagos/features/outcrop_2"),
			OriginOfSpawns.id("galapagos/features/outcrop_3"), OriginOfSpawns.id("galapagos/features/outcrop_4")};

	/**
	 * The sea floor and the ocean biomes at the places of the isles.
	 */
	public interface Ground {
		int floor(int blockX, int blockZ);

		boolean ocean(int blockX, int blockZ);
	}

	private final List<StructurePiece> pieces;

	private GalapagosLayout(List<StructurePiece> pieces) {
		this.pieces = pieces;
	}

	public List<StructurePiece> pieces() {
		return pieces;
	}

	public void addPieces(StructurePiecesBuilder builder) {
		pieces.forEach(builder::addPiece);
	}

	/**
	 * Returns the isle id of the pools: the chunk of the start, the kind, and the number of the isle of its kind.
	 */
	public static String isleId(ChunkPos start, IsleKind kind, int index) {
		return "galapagos/" + start.x() + "," + start.z() + "/" + kind.getSerializedName() + "/" + index;
	}

	/**
	 * Plans the group, or returns null when the main island or the rock isle is not in an ocean, or when fewer than
	 * {@link #MIN_ISLES} isles find water.
	 */
	public static @Nullable GalapagosLayout plan(RandomSource random, ChunkPos start, int centerX, int centerZ, int sea,
			Ground ground, StructureTemplateManager templates) {
		if (!ground.ocean(centerX, centerZ)) {
			return null;
		}
		IsleShape main = new IsleShape(IsleKind.MAIN, centerX, centerZ, 20 + random.nextInt(5), 14 + random.nextInt(7),
				2 + random.nextInt(3), random.nextLong(), Float.NaN, null);
		int others = 2 + random.nextInt(3);
		List<IsleKind> kinds = new ArrayList<>();
		kinds.add(IsleKind.ROCK);
		Map<IsleKind, Integer> count = new EnumMap<>(IsleKind.class);
		count.put(IsleKind.ROCK, 1);
		while (kinds.size() < others) {
			IsleKind kind = List.of(IsleKind.CACTUS, IsleKind.SCRUB, IsleKind.ROCK).get(random.nextInt(3));
			if (count.getOrDefault(kind, 0) < 2) {
				kinds.add(kind);
				count.merge(kind, 1, Integer::sum);
			}
		}
		double base = random.nextDouble() * Math.PI * 2.0;
		List<IsleShape> isles = new ArrayList<>();
		for (int each = 0; each < kinds.size(); each++) {
			double nominal = base + each * Math.PI * 2.0 / kinds.size() + (random.nextDouble() - 0.5) * Math.PI / 9.0;
			IsleShape isle = null;
			// An isle that falls on land tries other angles, and then the other kinds, before the group drops it.
			List<IsleKind> tries = new ArrayList<>();
			tries.add(kinds.get(each));
			if (kinds.get(each) != IsleKind.ROCK) {
				for (IsleKind other : List.of(IsleKind.CACTUS, IsleKind.SCRUB, IsleKind.ROCK)) {
					if (other != kinds.get(each) && count.getOrDefault(other, 0) < 2) {
						tries.add(other);
					}
				}
			}
			for (IsleKind kind : tries) {
				for (double offset : ANGLE_TRIES) {
					isle = place(random, main, kind, nominal + offset, centerX, centerZ, isles, ground);
					if (isle != null) {
						break;
					}
				}
				if (isle != null) {
					if (kind != kinds.get(each)) {
						count.merge(kinds.get(each), -1, Integer::sum);
						count.merge(kind, 1, Integer::sum);
					}
					break;
				}
			}
			if (isle == null && kinds.get(each) == IsleKind.ROCK) {
				return null;
			}
			if (isle != null) {
				isles.add(isle);
			}
		}
		if (isles.size() + 1 < MIN_ISLES) {
			return null;
		}
		// The camp looks away from the other isles, to the open sea.
		double awayX = 0.0;
		double awayZ = 0.0;
		for (IsleShape isle : isles) {
			double length = Math.max(1.0, Math.hypot(isle.centerX() - centerX, isle.centerZ() - centerZ));
			awayX -= (isle.centerX() - centerX) / length;
			awayZ -= (isle.centerZ() - centerZ) / length;
		}
		double away = Math.atan2(awayZ, awayX);
		Rotation rotation = facing(away);
		float edge = main.edge(away);
		double campDistance = edge - main.beach() - 4.0 - 4.5;
		int campX = centerX + Mth.floor(Math.cos(away) * campDistance);
		int campZ = centerZ + Mth.floor(Math.sin(away) * campDistance);
		boolean turned = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
		int halfX = turned ? 5 : 6;
		int halfZ = turned ? 6 : 5;
		int padHeight = Math.max(2, Mth.floor(main.heightAt(campX, campZ)));
		IsleShape.Pad pad = new IsleShape.Pad(campX - halfX, campZ - halfZ, campX + halfX, campZ + halfZ, padHeight);
		main = new IsleShape(main.kind(), main.centerX(), main.centerZ(), main.radius(), main.height(), main.beach(),
				main.seed(), main.cliffAngle(), pad);

		List<StructurePiece> pieces = new ArrayList<>();
		pieces.add(new IslePiece(main, 1, isleId(start, IsleKind.MAIN, 1), sea, ground.floor(centerX, centerZ)));
		Map<IsleKind, Integer> numbers = new EnumMap<>(IsleKind.class);
		for (IsleShape isle : isles) {
			int number = numbers.merge(isle.kind(), 1, Integer::sum);
			pieces.add(new IslePiece(isle, number, isleId(start, isle.kind(), number), sea,
					ground.floor(isle.centerX(), isle.centerZ())));
		}
		pieces.add(new GalapagosTemplatePiece(templates, CAMP, new BlockPos(campX, 0, campZ),
				IslePiece.topY(sea, padHeight), rotation));
		int top = IslePiece.topY(sea, main.heightAt(centerX, centerZ));
		pieces.add(new GalapagosTemplatePiece(templates, CRATER, new BlockPos(centerX, 0, centerZ), top - 3,
				Rotation.getRandom(random)));
		features(pieces, templates, random, main, sea, ACACIAS, 2 + random.nextInt(2), 2.0F, 0.5F);
		features(pieces, templates, random, main, sea, OUTCROPS, 2 + random.nextInt(2), 0.55F, 0.85F);
		for (IsleShape isle : isles) {
			switch (isle.kind()) {
				case ROCK -> features(pieces, templates, random, isle, sea, OUTCROPS, 2 + random.nextInt(3), 0.2F, 1.0F);
				case SCRUB -> {
					features(pieces, templates, random, isle, sea, ACACIAS, 2 + random.nextInt(3), 0.2F, 1.0F);
					features(pieces, templates, random, isle, sea, new Identifier[] {OAK_BUSH}, 3 + random.nextInt(3),
							0.2F, 1.0F);
				}
				default -> {
				}
			}
		}
		return new GalapagosLayout(pieces);
	}

	private static double[] angleTries() {
		double[] near = {0.0, Math.PI / 12.0, -Math.PI / 12.0, Math.PI / 6.0, -Math.PI / 6.0};
		// The rest of the circle: 60 to 300 degrees, in steps of 30 degrees.
		double[] tries = new double[near.length + 9];
		System.arraycopy(near, 0, tries, 0, near.length);
		for (int step = 0; step < 9; step++) {
			tries[near.length + step] = Math.toRadians(60.0 + step * 30.0);
		}
		return tries;
	}

	/**
	 * Returns an isle of the kind at the angle, or null when its center is not in an ocean or it is nearer than
	 * {@link #MIN_ANGLE} to an isle that is placed.
	 */
	private static @Nullable IsleShape place(RandomSource random, IsleShape main, IsleKind kind, double angle, int centerX,
			int centerZ, List<IsleShape> placed, Ground ground) {
		for (IsleShape other : placed) {
			double between = Math.abs(Mth.wrapDegrees(Math.toDegrees(angle
					- Math.atan2(other.centerZ() - centerZ, other.centerX() - centerX))));
			if (between < MIN_ANGLE) {
				return null;
			}
		}
		int radius = switch (kind) {
			case ROCK -> 8 + random.nextInt(5);
			case CACTUS -> 9 + random.nextInt(5);
			default -> 9 + random.nextInt(5);
		};
		int height = switch (kind) {
			case ROCK -> 8 + random.nextInt(7);
			case CACTUS -> 3 + random.nextInt(4);
			default -> 5 + random.nextInt(5);
		};
		IsleShape probe = new IsleShape(kind, 0, 0, radius, height, 2 + random.nextInt(3), random.nextLong(),
				kind == IsleKind.ROCK ? (float) (random.nextDouble() * Math.PI * 2.0) : Float.NaN, null);
		// 2 blocks more, because the center of the isle goes to a whole block.
		int least = main.maxRadius() + probe.maxRadius() + WATER_GAP + 2;
		int designMin = kind == IsleKind.ROCK ? 45 : 40;
		int distance = Math.max(least, designMin + random.nextInt(31));
		distance = Math.max(least, Math.min(distance, MAX_REACH - probe.maxRadius() - 2));
		int x = centerX + Mth.floor(Math.cos(angle) * distance);
		int z = centerZ + Mth.floor(Math.sin(angle) * distance);
		if (!ground.ocean(x, z)) {
			return null;
		}
		return new IsleShape(kind, x, z, radius, height, probe.beach(), probe.seed(), probe.cliffAngle(), null);
	}

	/**
	 * Returns the rotation that turns the front of a template (+z) to the angle.
	 */
	public static Rotation facing(double angle) {
		double x = Math.cos(angle);
		double z = Math.sin(angle);
		if (Math.abs(z) >= Math.abs(x)) {
			return z > 0.0 ? Rotation.NONE : Rotation.CLOCKWISE_180;
		}
		return x > 0.0 ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90;
	}

	/**
	 * Adds template features on an isle at places where the ground is between two parts of the height of the isle. A
	 * low value under 1 is a part of the height. A low value of 1 or more is a height in blocks.
	 */
	private static void features(List<StructurePiece> pieces, StructureTemplateManager templates, RandomSource random,
			IsleShape isle, int sea, Identifier[] options, int count, float low, float high) {
		SimplexNoise noise = new SimplexNoise(RandomSource.create(isle.seed()));
		float min = low >= 1.0F ? low : 1.5F + low * isle.height();
		float max = high * isle.height();
		List<BlockPos> used = new ArrayList<>();
		for (int each = 0; each < count; each++) {
			for (int attempt = 0; attempt < 24; attempt++) {
				double angle = random.nextDouble() * Math.PI * 2.0;
				double distance = random.nextDouble() * isle.radius() * 0.8;
				int x = isle.centerX() + Mth.floor(Math.cos(angle) * distance);
				int z = isle.centerZ() + Mth.floor(Math.sin(angle) * distance);
				float land = isle.heightAt(noise, x, z);
				boolean free = used.stream().noneMatch(pos -> pos.distManhattan(new BlockPos(x, 0, z)) < 6)
						&& (isle.pad() == null || isle.pad().distance(x, z) > 4.0);
				if (land >= min && land <= max && free) {
					used.add(new BlockPos(x, 0, z));
					pieces.add(new GalapagosTemplatePiece(templates, options[random.nextInt(options.length)],
							new BlockPos(x, 0, z), IslePiece.topY(sea, land), Rotation.getRandom(random)));
					break;
				}
			}
		}
	}
}
