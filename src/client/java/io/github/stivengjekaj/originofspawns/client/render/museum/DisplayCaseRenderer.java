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
		/** The head of a boss fossil, in the place of the whole mob. */
		public final net.minecraft.client.renderer.item.ItemStackRenderState head =
				new net.minecraft.client.renderer.item.ItemStackRenderState();
		public boolean showsHead;
		public float yaw;
		public float scale;
	}

	private record Model(ItemStack item, Entity entity) {
	}

	private final EntityRenderDispatcher entities;
	private final net.minecraft.client.renderer.item.ItemModelResolver items;
	private final Map<DisplayCaseBlockEntity, Model> models = new WeakHashMap<>();

	public DisplayCaseRenderer(BlockEntityRendererProvider.Context context) {
		entities = context.entityRenderer();
		items = context.itemModelResolver();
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
		state.showsHead = false;
		ItemStack head = bossHead(display.item());
		if (!head.isEmpty()) {
			// A boss fossil shows its head only: a skull in the colors of bone, or the head of the dragon.
			items.updateForTopItem(state.head, head, net.minecraft.world.item.ItemDisplayContext.FIXED, display.getLevel(), null, 0);
			state.showsHead = true;
			state.yaw = -display.getBlockState().getValue(DisplayCaseBlock.FACING).toYRot();
			return;
		}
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

	/**
	 * Returns the head item of a boss fossil, or an empty stack for any other item.
	 */
	public static ItemStack bossHead(ItemStack item) {
		var fossil = item.get(io.github.stivengjekaj.originofspawns.registry.ModComponents.FOSSIL);
		if (fossil == null) {
			return ItemStack.EMPTY;
		}
		String species = fossil.species().toString();
		return switch (species) {
			case "minecraft:ender_dragon" -> new ItemStack(net.minecraft.world.item.Items.DRAGON_HEAD);
			case "minecraft:wither" -> new ItemStack(net.minecraft.world.item.Items.SKELETON_SKULL);
			default -> ItemStack.EMPTY;
		};
	}

	@Override
	public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.showsHead) {
			pose.pushPose();
			pose.translate(0.5F, 4.0F / 16.0F + 0.3F, 0.5F);
			pose.rotateDegrees(Axis.YP, state.yaw + 180.0F);
			pose.scale(0.6F, 0.6F, 0.6F);
			state.head.submit(pose, collector, state.lightCoords, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
					0);
			pose.popPose();
			return;
		}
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
