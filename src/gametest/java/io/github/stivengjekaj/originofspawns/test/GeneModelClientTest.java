package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.client.render.GeneModelLayer;
import io.github.stivengjekaj.originofspawns.client.render.GeneModels;
import io.github.stivengjekaj.originofspawns.client.render.GeneVisuals;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;
import io.github.stivengjekaj.originofspawns.visual.GeneModel;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

/**
 * Checks that the game can draw each gene model on each species of its gene: the renderer of the species has the gene
 * model layer, and its model has each bone that the gene model uses. With no layer or no bone, the game draws nothing
 * and gives no error.
 */
public class GeneModelClientTest implements FabricClientGameTest {
	/**
	 * The species with no gene model layer on purpose. The renderer of the dragon has no layers, so DragonGeneModels
	 * draws its gene models. A tadpole shows no genes until it is a frog.
	 */
	private static final Set<EntityType<?>> NO_LAYER = Set.of(EntityTypes.ENDER_DRAGON, EntityTypes.TADPOLE);

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			List<String> faults = context.computeOnClient(GeneModelClientTest::faults);
			if (!faults.isEmpty()) {
				throw new AssertionError(faults.size() + " gene models do not draw:\n" + String.join("\n", faults));
			}
		}
	}

	private static List<String> faults(Minecraft client) {
		List<String> faults = new ArrayList<>();
		int checked = 0;
		for (var gene : client.level.registryAccess().lookupOrThrow(ModRegistries.GENE).listElements().toList()) {
			for (var species : gene.value().species()) {
				EntityType<?> type = species.value();
				Identifier id = GeneVisuals.forSpecies(List.of(gene.key().identifier()), type).getFirst();
				var visual = GeneVisuals.get(id);
				if (visual == null || visual.model().isEmpty() || NO_LAYER.contains(type)) {
					continue;
				}
				checked++;
				String name = id + " on " + EntityType.getKey(type);
				GeneModels.Baked model = GeneModels.get(visual.model().get());
				if (model == null) {
					faults.add(name + ": no model " + visual.model().get());
					continue;
				}
				GeneModelLayer<?, ?> layer = layer(client, type);
				if (layer == null) {
					faults.add(name + ": the renderer has no gene model layer");
					continue;
				}
				for (GeneModel.Bone bone : GeneModel.Bone.values()) {
					if ((model.parts().containsKey(bone) || model.glowing().containsKey(bone)) && !layer.hasBone(bone)) {
						faults.add(name + ": the mob has no bone " + bone.getSerializedName());
					}
				}
			}
		}
		if (checked == 0) {
			faults.add("the test found no gene model");
		}
		System.out.println("GeneModelClientTest checked " + checked + " gene models");
		return faults;
	}

	private static GeneModelLayer<?, ?> layer(Minecraft client, EntityType<?> type) {
		Entity entity = type.create(client.level, EntitySpawnReason.COMMAND);
		if (!(client.getEntityRenderDispatcher().getRenderer(entity) instanceof LivingEntityRenderer<?, ?, ?> renderer)) {
			return null;
		}
		try {
			var field = LivingEntityRenderer.class.getDeclaredField("layers");
			field.setAccessible(true);
			for (Object layer : (List<?>) field.get(renderer)) {
				if (layer instanceof GeneModelLayer<?, ?> found) {
					return found;
				}
			}
			return null;
		} catch (ReflectiveOperationException exception) {
			throw new AssertionError(exception);
		}
	}
}
