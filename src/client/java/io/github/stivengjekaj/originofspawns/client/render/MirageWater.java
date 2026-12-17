package io.github.stivengjekaj.originofspawns.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Mirage Water of the husk: a false pool of water at the feet of the husk that a far player sees in the day. It is
 * a client effect only. It is not a block, and the server sends nothing for it. Each client uses the distance of its
 * own player.
 */
public final class MirageWater {
	/** The gene that makes the pool. */
	public static final Identifier GENE = OriginOfSpawns.id("mirage_water");
	/** The pool of one husk in one frame, or none. */
	public static final RenderStateDataKey<Pool> POOL = RenderStateDataKey.create(() -> "originofspawns:mirage_water");
	/** In this many blocks, the player sees no pool. */
	public static final double GONE = 7.0;
	/** From this many blocks on, the player sees the full pool. */
	public static final double FULL = 10.0;
	/** Over this many blocks, the player sees no pool. */
	public static final double FAR = 24.0;
	/** The radius of the pool, in blocks. */
	public static final float RADIUS = 1.5F;
	/** The smaller radius of a pool next to an edge, so that the pool does not hang in the air. */
	public static final float EDGE_RADIUS = 0.5F;
	/** The alpha in the middle of the full pool. */
	public static final float ALPHA = 0.8F;
	/** The wave of the alpha: up and down by this much, one wave each 2 seconds. */
	public static final float WAVE = 0.1F;
	/** The alpha at the edge, as a part of the alpha in the middle. */
	public static final float EDGE_ALPHA = 0.4F;
	/** The pool lies this much over the top of the ground. */
	public static final float HEIGHT = 0.05F;
	/** The still water texture of the game. Its frames are squares in one long strip. */
	private static final Identifier WATER = Identifier.withDefaultNamespace("textures/block/water_still.png");
	private static final int FRAMES = 32;
	private static final int SEGMENTS = 24;

	/**
	 * The pool of a husk.
	 *
	 * @param alpha the alpha in the middle, with the fade and the wave
	 * @param color the water color of the biome, mixed half with the sky
	 * @param radius the radius in blocks
	 * @param far the angle of the side of the pool away from the player, in the space of the model, in radians
	 * @param frame the frame of the water texture
	 */
	public record Pool(float alpha, int color, float radius, float far, int frame) {
	}

	private MirageWater() {
	}

	/**
	 * Returns the part of the full look at this distance of the player: 0 in 7 blocks, rising in a straight line to 1
	 * at 10 blocks, 1 up to 24 blocks, and 0 over 24 blocks.
	 */
	public static float fade(double distance) {
		if (distance < GONE || distance > FAR) {
			return 0.0F;
		}
		if (distance >= FULL) {
			return 1.0F;
		}
		return (float) ((distance - GONE) / (FULL - GONE));
	}

	/**
	 * Returns true if the block is a ground that the pool shows on: sand, terracotta, or sandstone.
	 */
	public static boolean ground(BlockState state) {
		return state.is(BlockTags.SAND) || state.is(BlockTags.TERRACOTTA) || state.is(BlockTags.BADLANDS_TERRACOTTA)
				|| net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().contains("sandstone");
	}

	/**
	 * Returns the pool of the husk for the player now, or null when the player sees none.
	 */
	public static Pool of(Entity husk, float partialTick) {
		CarriedGenes genes = husk.getAttached(ModAttachments.GENES);
		Minecraft minecraft = Minecraft.getInstance();
		if (genes == null || !genes.genes().contains(GENE) || minecraft.player == null || husk.isInWater()) {
			return null;
		}
		Level level = husk.level();
		BlockPos feet = husk.blockPosition();
		BlockPos below = feet.below();
		if (!level.isBrightOutside() || level.getBrightness(LightLayer.SKY, feet) < 12 || level.isRainingAt(feet)
				|| !ground(level.getBlockState(below))) {
			return null;
		}
		double distance = minecraft.player.position().distanceTo(husk.position());
		float fade = fade(distance);
		if (fade <= 0.0F) {
			return null;
		}
		float alpha = alpha(fade, (level.getGameTime() + partialTick) / 40.0F);
		int water = level.getBiome(feet).value().getWaterColor();
		int sky = net.minecraft.util.ARGB.colorFromVector3f(level.environmentAttributes().getValue(
				net.minecraft.world.attribute.EnvironmentAttributes.SKY_COLOR, husk.position(), null)) & 0xFFFFFF;
		int color = mix(water, sky);
		float body = husk instanceof net.minecraft.world.entity.LivingEntity living ? living.yBodyRot : husk.getYRot();
		float far = farAngle(husk.getX() - minecraft.player.getX(), husk.getZ() - minecraft.player.getZ(), body);
		int frame = (int) ((level.getGameTime() / 2L) % FRAMES);
		return new Pool(alpha, color, flat(level, below) ? RADIUS : EDGE_RADIUS, far, frame);
	}

	/**
	 * Returns the alpha in the middle of the pool: the full alpha with its wave, times the fade of the distance.
	 *
	 * @param fade the fade of the distance, from 0 to 1
	 * @param time the time in waves, one wave each unit
	 */
	public static float alpha(float fade, float time) {
		return Math.max(0.0F, (ALPHA + WAVE * Mth.sin(time * Mth.TWO_PI)) * fade);
	}

	/**
	 * Returns the angle in the space of the model that points away from the player. The renderer of a living entity
	 * turns the model by 180 degrees minus the body turn on the y axis, and then flips x and y. This angle undoes both
	 * steps.
	 *
	 * @param dx the x of the husk minus the x of the player
	 * @param dz the z of the husk minus the z of the player
	 * @param body the body turn of the husk, in degrees
	 */
	public static float farAngle(double dx, double dz, float body) {
		double world = Math.atan2(dz, dx);
		double turn = Math.toRadians(180.0F - body);
		return (float) (Math.PI - world - turn);
	}

	/**
	 * Returns true if the ground around the husk is flat: each block under the full pool is a solid top at the same
	 * height. Else the pool keeps to the block under the husk.
	 */
	private static boolean flat(Level level, BlockPos below) {
		for (int x = -1; x <= 1; x++) {
			for (int z = -1; z <= 1; z++) {
				BlockPos pos = below.offset(x, 0, z);
				if (!level.getBlockState(pos).isFaceSturdy(level, pos, net.minecraft.core.Direction.UP)
						|| !level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * Returns the two colors mixed half and half.
	 */
	public static int mix(int first, int second) {
		int r = (((first >> 16) & 0xFF) + ((second >> 16) & 0xFF)) / 2;
		int g = (((first >> 8) & 0xFF) + ((second >> 8) & 0xFF)) / 2;
		int b = ((first & 0xFF) + (second & 0xFF)) / 2;
		return (r << 16) | (g << 8) | b;
	}

	/**
	 * Draws the pool in the space of the model of the husk: a flat disc at the feet, alpha in the middle down to a part of it at
	 * the edge, and a band at the far side 30% brighter. The model space has y down, with the feet at y 1.501.
	 */
	public static void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, Pool pool) {
		float y = 1.501F - HEIGHT;
		float v0 = (float) pool.frame() / FRAMES;
		float v1 = (float) (pool.frame() + 1) / FRAMES;
		collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WATER), (pose, consumer) -> {
			for (int i = 0; i < SEGMENTS; i++) {
				float a0 = Mth.TWO_PI * i / SEGMENTS;
				float a1 = Mth.TWO_PI * (i + 1) / SEGMENTS;
				int edge = color(pool, (a0 + a1) / 2.0F);
				vertex(consumer, pose, 0.0F, y, 0.0F, pool.color(), pool.alpha(), 0.5F, (v0 + v1) / 2.0F, light);
				vertex(consumer, pose, Mth.cos(a0) * pool.radius(), y, Mth.sin(a0) * pool.radius(), edge, pool.alpha() * EDGE_ALPHA,
						0.5F + Mth.cos(a0) / 2.0F, v0 + (0.5F + Mth.sin(a0) / 2.0F) * (v1 - v0), light);
				vertex(consumer, pose, Mth.cos(a1) * pool.radius(), y, Mth.sin(a1) * pool.radius(), edge, pool.alpha() * EDGE_ALPHA,
						0.5F + Mth.cos(a1) / 2.0F, v0 + (0.5F + Mth.sin(a1) / 2.0F) * (v1 - v0), light);
				// The quad shape needs a fourth corner. It closes on the middle.
				vertex(consumer, pose, 0.0F, y, 0.0F, pool.color(), pool.alpha(), 0.5F, (v0 + v1) / 2.0F, light);
				// The same piece in the other turn, so that the disc shows from each side.
				vertex(consumer, pose, 0.0F, y, 0.0F, pool.color(), pool.alpha(), 0.5F, (v0 + v1) / 2.0F, light);
				vertex(consumer, pose, Mth.cos(a1) * pool.radius(), y, Mth.sin(a1) * pool.radius(), edge, pool.alpha() * EDGE_ALPHA,
						0.5F + Mth.cos(a1) / 2.0F, v0 + (0.5F + Mth.sin(a1) / 2.0F) * (v1 - v0), light);
				vertex(consumer, pose, Mth.cos(a0) * pool.radius(), y, Mth.sin(a0) * pool.radius(), edge, pool.alpha() * EDGE_ALPHA,
						0.5F + Mth.cos(a0) / 2.0F, v0 + (0.5F + Mth.sin(a0) / 2.0F) * (v1 - v0), light);
				vertex(consumer, pose, 0.0F, y, 0.0F, pool.color(), pool.alpha(), 0.5F, (v0 + v1) / 2.0F, light);
			}
		});
	}

	/**
	 * Returns the color at the edge in this direction: 30% brighter on the far side from the player.
	 */
	private static int color(Pool pool, float angle) {
		float away = Mth.cos(angle - pool.far());
		if (away < 0.85F) {
			return pool.color();
		}
		int r = Math.min(255, (int) (((pool.color() >> 16) & 0xFF) * 1.3F));
		int g = Math.min(255, (int) (((pool.color() >> 8) & 0xFF) * 1.3F));
		int b = Math.min(255, (int) ((pool.color() & 0xFF) * 1.3F));
		return (r << 16) | (g << 8) | b;
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, int color, float alpha,
			float u, float v, int light) {
		consumer.addVertex(pose, x, y, z).setColor(((int) (alpha * 255.0F) << 24) | color).setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, -1.0F, 0.0F);
	}

	/**
	 * Draws the pool of a husk render state, if it has one.
	 */
	public static void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, LivingEntityRenderState state) {
		Pool pool = state.getData(POOL);
		if (pool != null) {
			submit(poseStack, collector, light, pool);
		}
	}
}
