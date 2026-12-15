package io.github.stivengjekaj.originofspawns.client.render;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;

import io.github.stivengjekaj.originofspawns.client.mixin.ModelPartAccessor;
import io.github.stivengjekaj.originofspawns.visual.GeneModel;
import io.github.stivengjekaj.originofspawns.visual.GeneVisual;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

/**
 * Draws the gene models on a model whose renderer is not a living entity renderer, such as the ender dragon. The
 * caller sets up the pose of the model first.
 */
public final class DragonGeneModels {
	private DragonGeneModels() {
	}

	/**
	 * Submits the gene models of the genes on the bones of the model.
	 *
	 * @param root the root part of the model, with its pose for this frame
	 * @param mobTexture the texture of the mob, for a gene model that uses it
	 * @return the number of parts that it submitted
	 */
	public static int submit(PoseStack poseStack, SubmitNodeCollector collector, ModelPart root, List<Identifier> genes,
			Identifier mobTexture, int light, int overlay) {
		if (genes == null || genes.isEmpty()) {
			return 0;
		}
		int submitted = 0;
		for (Identifier gene : genes) {
			GeneVisual visual = GeneVisuals.get(gene);
			if (visual == null || visual.model().isEmpty()) {
				continue;
			}
			GeneModels.Baked model = GeneModels.get(visual.model().get());
			if (model == null) {
				continue;
			}
			Identifier texture = model.mobTexture() ? mobTexture : model.texture().orElse(null);
			if (texture == null) {
				continue;
			}
			for (var entry : model.parts().entrySet()) {
				submitted += submitPart(poseStack, collector, root, entry.getKey(), entry.getValue(), texture, light, overlay);
			}
			for (var entry : model.glowing().entrySet()) {
				submitted += submitPart(poseStack, collector, root, entry.getKey(), entry.getValue(), texture,
						LightCoordsUtil.FULL_BRIGHT, overlay);
			}
		}
		return submitted;
	}

	/**
	 * Returns the glow layer textures of the genes, in the order of the genes.
	 */
	public static List<Identifier> glowLayers(List<Identifier> genes) {
		List<Identifier> layers = new ArrayList<>();
		if (genes != null) {
			for (Identifier gene : genes) {
				GeneVisual visual = GeneVisuals.get(gene);
				if (visual != null) {
					visual.glowLayer().ifPresent(layers::add);
				}
			}
		}
		return layers;
	}

	private static int submitPart(PoseStack poseStack, SubmitNodeCollector collector, ModelPart root, GeneModel.Bone bone,
			ModelPart part, Identifier texture, int light, int overlay) {
		List<ModelPart> path = new ArrayList<>();
		if (!findPath(root, bone.getSerializedName(), path) || path.stream().anyMatch(each -> !each.visible)) {
			return 0;
		}
		poseStack.pushPose();
		root.translateAndRotate(poseStack);
		for (ModelPart each : path) {
			each.translateAndRotate(poseStack);
		}
		collector.submitModelPart(part, poseStack, RenderTypes.entityCutout(texture), light, overlay, null);
		poseStack.popPose();
		return 1;
	}

	private static boolean findPath(ModelPart parent, String name, List<ModelPart> path) {
		for (var child : ((ModelPartAccessor) (Object) parent).originofspawns$children().entrySet()) {
			path.add(child.getValue());
			if (child.getKey().equals(name) || findPath(child.getValue(), name, path)) {
				return true;
			}
			path.removeLast();
		}
		return false;
	}
}
