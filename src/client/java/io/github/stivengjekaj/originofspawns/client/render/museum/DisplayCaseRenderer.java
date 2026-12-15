package io.github.stivengjekaj.originofspawns.client.render.museum;

import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import org.jspecify.annotations.Nullable;

import io.github.stivengjekaj.originofspawns.museum.CaseModels;
import io.github.stivengjekaj.originofspawns.museum.DisplayCaseBlock;
import io.github.stivengjekaj.originofspawns.museum.DisplayCaseBlockEntity;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the mob in a display case: a specimen alive and turning, or a fossil as a statue in the colors of bone.
 */
public class DisplayCaseRenderer implements BlockEntityRenderer<DisplayCaseBlockEntity, DisplayCaseRenderer.State> {
	/** Marks the render state of a fossil model. The render type mixin draws it with a texture in the colors of bone. */
	public static final RenderStateDataKey<Boolean> FOSSIL = RenderStateDataKey.create(() -> "originofspawns:fossil");

	public static class State extends BlockEntityRenderState {
		public @Nullable EntityRenderState mob;
		public float yaw;
		public float scale;
	}

	private record Model(ItemStack item, Entity entity) {
	}

	private final EntityRenderDispatcher entities;
	private final Map<DisplayCaseBlockEntity, Model> models = new WeakHashMap<>();

	public DisplayCaseRenderer(BlockEntityRendererProvider.Context context) {
		entities = context.entityRenderer();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(DisplayCaseBlockEntity display, State state, float partialTick, Vec3 camera,
			ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
		BlockEntityRenderer.super.extractRenderState(display, state, partialTick, camera, crumbling);
		state.mob = null;
		Entity entity = model(display);
		if (entity == null) {
			return;
		}
		boolean fossil = DisplayCaseBlockEntity.kindOf(display.item()) == DisplayCaseBlock.Kind.FOSSIL;
		state.mob = entities.extractEntity(entity, partialTick);
		state.mob.lightCoords = state.lightCoords;
		state.mob.setData(FOSSIL, fossil ? Boolean.TRUE : null);
		state.scale = CaseModels.scale(entity);
		float front = -display.getBlockState().getValue(DisplayCaseBlock.FACING).toYRot();
		if (fossil || display.getLevel() == null) {
			state.yaw = front;
		} else {
			long time = display.getLevel().getGameTime() % CaseModels.TURN_TICKS;
			state.yaw = front + (time + partialTick) * 360.0F / CaseModels.TURN_TICKS;
		}
	}

	private @Nullable Entity model(DisplayCaseBlockEntity display) {
		ItemStack item = display.item();
		if (item.isEmpty() || display.getLevel() == null) {
			models.remove(display);
			return null;
		}
		Model model = models.get(display);
		if (model == null || !ItemStack.matches(model.item(), item)) {
			Entity entity = CaseModels.create(display.getLevel(), item);
			if (entity == null) {
				models.remove(display);
				return null;
			}
			model = new Model(item.copy(), entity);
			models.put(display, model);
		}
		return model.entity();
	}

	@Override
	public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.mob == null) {
			return;
		}
		pose.pushPose();
		pose.translate(0.5F, 4.0F / 16.0F + 0.02F, 0.5F);
		pose.rotateDegrees(Axis.YP, state.yaw);
		pose.scale(state.scale, state.scale, state.scale);
		entities.submit(state.mob, camera, 0.0, 0.0, 0.0, pose, collector);
		pose.popPose();
	}
}
