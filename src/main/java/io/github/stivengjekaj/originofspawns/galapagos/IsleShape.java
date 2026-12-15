package io.github.stivengjekaj.originofspawns.galapagos;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * The shape of one isle: the height of its ground above the sea at each column. Noise moves the edge and the slopes,
 * so no two isles are the same. The slope is gentle near the beach and steep near the top.
 *
 * @param kind the kind of isle
 * @param centerX the x of the center
 * @param centerZ the z of the center
 * @param radius the mean radius to the edge of the beach
 * @param height the height of the top above the sea
 * @param beach the width of the beach ring
 * @param seed the seed of the noise
 * @param cliffAngle the angle of the cliff side of a rock isle, in radians, or NaN for no cliff
 * @param pad the flat pad of the camp, or null
 */
public record IsleShape(IsleKind kind, int centerX, int centerZ, int radius, int height, int beach, long seed,
		float cliffAngle, Pad pad) {
	/** The edge of an isle moves this part of the radius in and out with the noise. */
	public static final float EDGE_NOISE = 0.2F;
	/** Under the sea, the shelf goes down 0.6 blocks for each block out from the edge. */
	public static final float SHELF_SLOPE = 0.6F;
	/** The cliff of a rock isle stands this many blocks over the sea at its edge. */
	public static final float CLIFF = 5.0F;

	/**
	 * A flat place for the camp: the ground of the rectangle is at the height.
	 */
	public record Pad(int minX, int minZ, int maxX, int maxZ, int height) {
		public boolean contains(int x, int z) {
			return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
		}

		/** Returns the distance from the rectangle, 0 inside it. */
		public double distance(int x, int z) {
			int dx = Math.max(0, Math.max(minX - x, x - maxX));
			int dz = Math.max(0, Math.max(minZ - z, z - maxZ));
			return Math.sqrt(dx * dx + dz * dz);
		}
	}

	private SimplexNoise noise() {
		return new SimplexNoise(RandomSource.create(seed));
	}

	/**
	 * Returns the largest distance of the edge from the center, for the bounding box and for the spacing of isles.
	 */
	public int maxRadius() {
		return Mth.ceil(radius * (1.0F + EDGE_NOISE)) + 1;
	}

	/**
	 * Returns the radius of the edge in the direction of the angle.
	 */
	public float edge(double angle) {
		return edge(noise(), angle);
	}

	private float edge(SimplexNoise noise, double angle) {
		double value = 0.5 * noise.get(Math.cos(angle) * 1.3, Math.sin(angle) * 1.3) * 0.7
				+ 0.5 * noise.get(Math.cos(angle) * 3.1 + 7.0, Math.sin(angle) * 3.1 + 7.0) * 0.3;
		return (float) (radius * (1.0 + EDGE_NOISE * value));
	}

	/**
	 * Returns the height of the ground above the sea level at the column. A value of 0 is the beach at the sea level.
	 * A negative value is the shelf under the sea.
	 */
	public float heightAt(int x, int z) {
		return heightAt(noise(), x, z);
	}

	/**
	 * Returns {@link #heightAt} with a noise that the caller made one time, for a fast loop.
	 */
	public float heightAt(SimplexNoise noise, int x, int z) {
		double dx = x + 0.5 - centerX;
		double dz = z + 0.5 - centerZ;
		double distance = Math.sqrt(dx * dx + dz * dz);
		double angle = Math.atan2(dz, dx);
		float edge = edge(noise, angle);
		float t = (float) (distance / edge);
		boolean cliff = !Float.isNaN(cliffAngle) && Math.abs(Mth.wrapDegrees((float) Math.toDegrees(angle - cliffAngle))) < 45.0F;
		float land;
		if (cliff) {
			// On the cliff side, the slope stays high to the edge and then falls into the sea.
			land = t < 1.0F ? slope(t, edge) + CLIFF * Mth.clamp((t - 0.5F) / 0.5F, 0.0F, 1.0F)
					: -2.0F - (t - 1.0F) * edge * SHELF_SLOPE * 2.0F;
		} else if (t <= 1.0F) {
			land = slope(t, edge);
		} else {
			land = -(t - 1.0F) * edge * SHELF_SLOPE;
		}
		if (land > 1.0F) {
			// Small bumps on the slopes, so they are not smooth cones.
			// No bump in the top blocks, so the top keeps the height of the isle at each place in the world.
			float room = Mth.clamp((height - 1.0F - land) / 3.0F, 0.0F, 1.0F);
			land += (float) 0.5 * noise.get(x * 0.15, z * 0.15) * 1.2F * room;
			land = Math.max(1.0F, land);
		}
		if (pad != null) {
			double from = pad.distance(x, z);
			if (from < 3.0) {
				float flat = pad.height;
				land = from <= 0.0 ? flat : (float) Mth.lerp(from / 3.0, flat, land);
			}
		}
		return land;
	}

	private float slope(float t, float edge) {
		float beachPart = Math.min(0.5F, beach / Math.max(1.0F, edge));
		float top = 1.0F - beachPart;
		if (t >= top) {
			// The beach ring: from 1 block above the sea at its inner side to the sea level at the edge.
			return (1.0F - t) / beachPart;
		}
		float up = (top - t) / top;
		return 1.0F + (height - 1.0F) * (float) Math.pow(up, 1.6);
	}

	/**
	 * Returns true when the column is in the area of the isle: in its edge radius and 8 blocks more, the radius of
	 * its local pool.
	 */
	public boolean holds(int x, int z, int margin) {
		double dx = x + 0.5 - centerX;
		double dz = z + 0.5 - centerZ;
		double distance = Math.sqrt(dx * dx + dz * dz);
		return distance <= edge(Math.atan2(dz, dx)) + margin;
	}
}
