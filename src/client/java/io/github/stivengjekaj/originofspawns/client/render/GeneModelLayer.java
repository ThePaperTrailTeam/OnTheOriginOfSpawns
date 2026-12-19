package io.github.stivengjekaj.originofspawns.client.render;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;

import io.github.stivengjekaj.originofspawns.client.mixin.ModelPartAccessor;
import io.github.stivengjekaj.originofspawns.visual.BabyLayout;
import io.github.stivengjekaj.originofspawns.visual.GeneModel;
import io.github.stivengjekaj.originofspawns.visual.GeneVisual;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

/**
 * Draws the gene models of a mob, such as a zombie, a skeleton, or a creeper. Each part moves with its bone.
 */
public class GeneModelLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
	private final RenderLayerParent<S, M> parent;

	public GeneModelLayer(RenderLayerParent<S, M> parent) {
		super(parent);
		this.parent = parent;
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, S state,
			float yRot, float xRot) {
		List<Identifier> genes = state.getData(GeneTextures.GENES);
		if (genes == null || genes.isEmpty() || state.isInvisible) {
			return;
		}
		// Wolf armor covers the body and the mane, so the gene models of a wolf stay under it.
		if (state instanceof net.minecraft.client.renderer.entity.state.WolfRenderState wolf && !wolf.bodyArmorItem.isEmpty()) {
			return;
		}
		int overlay = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
		for (Identifier id : genes) {
			Identifier vestigial = io.github.stivengjekaj.originofspawns.evolution.CarriedGenes.vestigialOf(id);
			GeneVisual visual = GeneVisuals.get(vestigial != null ? vestigial : id);
			// A vestigial gene shows its model only when the model is its whole look. Then the model is smaller.
			if (visual == null || visual.model().isEmpty() || vestigial != null && !visual.layers().isEmpty()) {
				continue;
			}
			float scale = vestigial != null ? VestigialStrength.MODEL_SCALE : 1.0F;
			GeneModels.Baked model = GeneModels.get(visual.model().get());
			if (model == null) {
				continue;
			}
			Identifier texture = model.mobTexture() ? mobTexture(state) : model.texture().orElse(null);
			if (texture != null && model.mobTexture() && state.isBaby) {
				texture = GeneTextures.adultLayoutOf(texture);
			}
			if (texture == null) {
				continue;
			}
			Identifier drawn = texture;
			model.parts().forEach((bone, part) -> submit(poseStack, collector, bone, part, drawn, light, overlay, state.isBaby,
					scale));
			model.glowing().forEach((bone, part) -> submit(poseStack, collector, bone, part, drawn, LightCoordsUtil.FULL_BRIGHT,
					overlay, state.isBaby, scale));
		}
	}

	private void submit(PoseStack poseStack, SubmitNodeCollector collector, GeneModel.Bone bone, ModelPart part,
			Identifier texture, int light, int overlay, boolean baby, float scale) {
		List<ModelPart> path = bonePath(bone);
		// A bone that the pose hides, such as the arm of an illager with crossed arms, hides its gene models too.
		if (path.isEmpty() || path.stream().anyMatch(each -> !each.visible)) {
			return;
		}
		poseStack.pushPose();
		// The root of some models has its own pose. The wither skeleton has a root that is 1.2 times larger.
		getParentModel().root().translateAndRotate(poseStack);
		for (ModelPart each : path) {
			each.translateAndRotate(poseStack);
		}
		if (baby) {
			// The parts are in adult bone coordinates. This moves and scales them onto the smaller baby bone.
			float[] change = BabyLayout.boneChange(bone);
			poseStack.translate(change[0] / 16.0F, change[1] / 16.0F, change[2] / 16.0F);
			poseStack.scale(change[3], change[4], change[5]);
			poseStack.translate(-change[6] / 16.0F, -change[7] / 16.0F, -change[8] / 16.0F);
		}
		if (scale != 1.0F) {
			poseStack.scale(scale, scale, scale);
		}
		collector.submitModelPart(part, poseStack, RenderTypes.entityCutout(texture), light, overlay, null);
		poseStack.popPose();
	}

	/**
	 * Returns the texture that the mob uses now, with the marks of its genes.
	 */
	@SuppressWarnings("unchecked")
	private Identifier mobTexture(S state) {
		return parent instanceof LivingEntityRenderer<?, ?, ?> renderer
				? ((LivingEntityRenderer<?, S, ?>) renderer).getTextureLocation(state)
				: null;
	}

	/**
	 * Returns true if the mob model has the bone, so that this layer can draw a gene model on it. A test uses it.
	 */
	public boolean hasBone(GeneModel.Bone bone) {
		return !bonePath(bone).isEmpty();
	}

	/**
	 * Returns the parts from the root to the bone, or an empty list if the model has no such part. Most bones are a
	 * child of the root. Others are deeper in the tree of parts: the hat of the witch and the ears of a piglin are
	 * children of the head, the mane of a hoglin is a child of the body, and the wing tip of a phantom is a child of
	 * the wing base, which is a child of the body. The path goes through each part above the bone.
	 */
	private List<ModelPart> bonePath(GeneModel.Bone bone) {
		ModelPart part = bone(bone);
		if (part != null) {
			return List.of(part);
		}
		List<ModelPart> path = new ArrayList<>();
		return findPath(getParentModel().root(), bone.getSerializedName(), path) ? path : List.of();
	}

	/**
	 * Looks for the part with the name below the parent, and adds the parts on the way to the path.
	 *
	 * @return true if it found the part
	 */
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

	/**
	 * Returns the part of the mob model for the bone, or null if the model has no such part. A humanoid model gives
	 * its own fields. Another model, such as the creeper or the spider, gives the child of its root with the name of
	 * the bone. A model with no part of that name, such as the spider, uses {@code body0} for the body and
	 * {@code body1} for the abdomen.
	 */
	private ModelPart bone(GeneModel.Bone bone) {
		M model = getParentModel();
		if (model instanceof HumanoidModel<?> humanoid) {
			return switch (bone) {
				case HEAD -> humanoid.head;
				case BODY -> humanoid.body;
				case RIGHT_ARM -> humanoid.rightArm;
				case LEFT_ARM -> humanoid.leftArm;
				case RIGHT_LEG -> humanoid.rightLeg;
				case LEFT_LEG -> humanoid.leftLeg;
				default -> null;
			};
		}
		ModelPart root = model.root();
		String name = bone.getSerializedName();
		if (!root.hasChild(name)) {
			name = switch (bone) {
				case BODY -> "body0";
				case ABDOMEN -> "body1";
				default -> name;
			};
		}
		return root.hasChild(name) ? root.getChild(name) : null;
	}
}
