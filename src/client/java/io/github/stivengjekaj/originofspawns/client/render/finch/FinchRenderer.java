package io.github.stivengjekaj.originofspawns.client.render.finch;

import java.util.EnumMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.finch.FeatherColor;
import io.github.stivengjekaj.originofspawns.finch.Finch;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Draws the finch with the texture of its feather color and the model part of its beak. A baby uses its own model
 * and the texture of the adult.
 */
public class FinchRenderer extends MobRenderer<Finch, FinchRenderState, FinchModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(OriginOfSpawns.id("finch"), "main");
	public static final ModelLayerLocation BABY_LAYER = new ModelLayerLocation(OriginOfSpawns.id("finch_baby"), "main");
	private static final Map<FeatherColor, Identifier> TEXTURES = new EnumMap<>(FeatherColor.class);

	static {
		for (FeatherColor color : FeatherColor.values()) {
			TEXTURES.put(color, OriginOfSpawns.id("textures/entity/finch/" + color.getSerializedName() + ".png"));
		}
	}

	private final FinchModel adult;
	private final FinchModel baby;

	public FinchRenderer(EntityRendererProvider.Context context) {
		super(context, new FinchModel(context.bakeLayer(LAYER)), 0.2F);
		this.adult = this.model;
		this.baby = new FinchModel(context.bakeLayer(BABY_LAYER));
	}

	public static Identifier texture(FeatherColor color) {
		return TEXTURES.get(color);
	}

	@Override
	public void submit(FinchRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		this.model = state.isBaby ? baby : adult;
		super.submit(state, poseStack, collector, camera);
	}

	@Override
	public Identifier getTextureLocation(FinchRenderState state) {
		return texture(state.color);
	}

	@Override
	public FinchRenderState createRenderState() {
		return new FinchRenderState();
	}

	@Override
	public void extractRenderState(Finch finch, FinchRenderState state, float partialTicks) {
		super.extractRenderState(finch, state, partialTicks);
		state.beak = finch.beak();
		state.color = finch.color();
		float flap = Mth.lerp(partialTicks, finch.oFlap, finch.flap);
		float flapSpeed = Mth.lerp(partialTicks, finch.oFlapSpeed, finch.flapSpeed);
		state.flapAngle = (Mth.sin(flap) + 1.0F) * flapSpeed;
		state.flying = finch.isFlying();
	}
}
