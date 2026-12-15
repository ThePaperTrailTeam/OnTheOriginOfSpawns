package io.github.stivengjekaj.originofspawns.client.render.finch;

import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.FeatherColor;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/**
 * The render state of a finch: its beak, its feather color, and its flight.
 */
public class FinchRenderState extends LivingEntityRenderState {
	public Beak beak = Beak.GROUND;
	public FeatherColor color = FeatherColor.BROWN;
	public float flapAngle;
	public boolean flying;
}
