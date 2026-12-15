package io.github.stivengjekaj.originofspawns.client.render.museum;

import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import org.jspecify.annotations.Nullable;

import io.github.stivengjekaj.originofspawns.museum.CaseModels;
import io.github.stivengjekaj.originofspawns.museum.SpecimenData;
import io.github.stivengjekaj.originofspawns.museum.SpecimenJarBlockEntity;
import io.github.stivengjekaj.originofspawns.museum.SpecimenJars;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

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
 * Draws the caught mob inside a placed specimen jar: small, and turning slowly, as in the display case.
 */
public class SpecimenJarRenderer implements BlockEntityRenderer<SpecimenJarBlockEntity, SpecimenJarRenderer.State> {
	/** The mob fits in a box of 4 pixels inside the glass. */
	private static final float BOX = 4.0F / 16.0F;

	public static class State extends BlockEntityRenderState {
		public @Nullable EntityRenderState mob;
		public float yaw;
		public float scale;
	}

	private record Model(SpecimenData data, Entity entity) {
	}

	private final EntityRenderDispatcher entities;
	private final Map<SpecimenJarBlockEntity, Model> models = new WeakHashMap<>();

	public SpecimenJarRenderer(BlockEntityRendererProvider.Context context) {
		entities = context.entityRenderer();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(SpecimenJarBlockEntity jar, State state, float partialTick, Vec3 camera,
			ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
		BlockEntityRenderer.super.extractRenderState(jar, state, partialTick, camera, crumbling);
		state.mob = null;
		Entity entity = model(jar);
		if (entity == null || jar.getLevel() == null) {
			return;
		}
		state.mob = entities.extractEntity(entity, partialTick);
		state.mob.lightCoords = state.lightCoords;
		float size = Math.max(entity.getBbWidth(), entity.getBbHeight());
		state.scale = size <= 0.0F ? 1.0F : BOX / size;
		long time = jar.getLevel().getGameTime() % CaseModels.TURN_TICKS;
		state.yaw = (time + partialTick) * 360.0F / CaseModels.TURN_TICKS;
	}

	private @Nullable Entity model(SpecimenJarBlockEntity jar) {
		SpecimenData data = jar.data();
		if (!data.hasMob() || jar.getLevel() == null) {
			models.remove(jar);
			return null;
		}
		Model model = models.get(jar);
		if (model == null || !model.data().equals(data)) {
			Entity entity = CaseModels.create(jar.getLevel(), SpecimenJars.with(new ItemStack(ModItems.SPECIMEN_JAR), data));
			if (entity == null) {
				models.remove(jar);
				return null;
			}
			model = new Model(data, entity);
			models.put(jar, model);
		}
		return model.entity();
	}

	@Override
	public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.mob == null) {
			return;
		}
		pose.pushPose();
		pose.translate(0.5F, 1.5F / 16.0F, 0.5F);
		pose.rotateDegrees(Axis.YP, state.yaw);
		pose.scale(state.scale, state.scale, state.scale);
		entities.submit(state.mob, camera, 0.0, 0.0, 0.0, pose, collector);
		pose.popPose();
	}
}
