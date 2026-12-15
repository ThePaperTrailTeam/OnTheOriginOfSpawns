package io.github.stivengjekaj.originofspawns.client.render.finch;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import io.github.stivengjekaj.originofspawns.finch.Beak;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * The model of the finch. Its parts come from the files that the Modeller writes:
 * {@code entity_models/finch.json} and {@code finch_baby.json}. The head holds the parts of the 6 beaks, and the
 * model shows only the beak of the finch.
 */
public class FinchModel extends EntityModel<FinchRenderState> {
	private final ModelPart head;
	private final ModelPart body;
	private final ModelPart tail;
	private final ModelPart leftWing;
	private final ModelPart rightWing;
	private final ModelPart leftLeg;
	private final ModelPart rightLeg;
	private final Map<Beak, ModelPart> beaks = new HashMap<>();

	public FinchModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.body = root.getChild("body");
		this.tail = root.getChild("tail");
		this.leftWing = root.getChild("left_wing");
		this.rightWing = root.getChild("right_wing");
		this.leftLeg = root.getChild("left_leg");
		this.rightLeg = root.getChild("right_leg");
		for (Beak beak : Beak.values()) {
			beaks.put(beak, head.getChild(beak.getSerializedName()));
		}
	}

	/**
	 * Builds the layer from a model file on the class path.
	 */
	public static LayerDefinition createLayer(String file) {
		String path = "/assets/originofspawns/entity_models/" + file + ".json";
		try (InputStream stream = FinchModel.class.getResourceAsStream(path)) {
			if (stream == null) {
				throw new IllegalStateException("No finch model at " + path);
			}
			JsonObject json = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
			return createLayer(json);
		} catch (java.io.IOException exception) {
			throw new IllegalStateException("Cannot read the finch model " + path, exception);
		}
	}

	/**
	 * Builds the layer from the bones of a model file. A bone with no parent goes on the root. The pivot is in the
	 * space of the parent, the rotation is in degrees, and the inflate of a cube is for each axis.
	 */
	public static LayerDefinition createLayer(JsonObject json) {
		MeshDefinition mesh = new MeshDefinition();
		Map<String, PartDefinition> parts = new HashMap<>();
		parts.put("", mesh.getRoot());
		List<JsonElement> pending = new java.util.ArrayList<>(json.getAsJsonArray("bones").asList());
		// A bone can come before its parent in the file, so the loop adds the bones whose parent is ready.
		while (!pending.isEmpty()) {
			boolean added = false;
			for (JsonElement element : List.copyOf(pending)) {
				JsonObject bone = element.getAsJsonObject();
				String parent = bone.get("parent").isJsonNull() ? "" : bone.get("parent").getAsString();
				PartDefinition parentPart = parts.get(parent);
				if (parentPart == null) {
					continue;
				}
				CubeListBuilder cubes = CubeListBuilder.create();
				for (JsonElement cubeElement : bone.getAsJsonArray("cubes")) {
					JsonObject cube = cubeElement.getAsJsonObject();
					float[] uv = floats(cube.getAsJsonArray("uv"));
					float[] from = floats(cube.getAsJsonArray("from"));
					float[] size = floats(cube.getAsJsonArray("size"));
					float[] inflate = cube.has("inflate") ? floats(cube.getAsJsonArray("inflate")) : new float[3];
					cubes.texOffs((int) uv[0], (int) uv[1]).mirror(cube.has("mirror") && cube.get("mirror").getAsBoolean())
							.addBox(from[0], from[1], from[2], size[0], size[1], size[2],
									new CubeDeformation(inflate[0], inflate[1], inflate[2]));
				}
				float[] pivot = floats(bone.getAsJsonArray("pivot"));
				float[] rotation = floats(bone.getAsJsonArray("rotation"));
				PartDefinition part = parentPart.addOrReplaceChild(bone.get("name").getAsString(), cubes,
						PartPose.offsetAndRotation(pivot[0], pivot[1], pivot[2], rotation[0] * Mth.DEG_TO_RAD,
								rotation[1] * Mth.DEG_TO_RAD, rotation[2] * Mth.DEG_TO_RAD));
				parts.put(bone.get("name").getAsString(), part);
				pending.remove(element);
				added = true;
			}
			if (!added) {
				throw new IllegalStateException("A finch bone has a parent that does not exist: " + pending);
			}
		}
		return LayerDefinition.create(mesh, json.get("texture_width").getAsInt(), json.get("texture_height").getAsInt());
	}

	private static float[] floats(JsonArray array) {
		float[] values = new float[array.size()];
		for (int index = 0; index < values.length; index++) {
			values[index] = array.get(index).getAsFloat();
		}
		return values;
	}

	/**
	 * Returns the part of the beak, for the tests.
	 */
	public ModelPart beakPart(Beak beak) {
		return beaks.get(beak);
	}

	@Override
	public void setupAnim(FinchRenderState state) {
		super.setupAnim(state);
		for (Map.Entry<Beak, ModelPart> entry : beaks.entrySet()) {
			entry.getValue().visible = entry.getKey() == state.beak;
		}
		head.xRot = state.xRot * Mth.DEG_TO_RAD;
		head.yRot = state.yRot * Mth.DEG_TO_RAD;
		if (state.flying) {
			leftLeg.xRot += (float) (Math.PI * 2.0 / 9.0);
			rightLeg.xRot += (float) (Math.PI * 2.0 / 9.0);
		} else {
			leftLeg.xRot += Mth.cos(state.walkAnimationPos * 0.6662F) * 1.4F * state.walkAnimationSpeed;
			rightLeg.xRot += Mth.cos(state.walkAnimationPos * 0.6662F + (float) Math.PI) * 1.4F * state.walkAnimationSpeed;
		}
		float bob = state.flapAngle * 0.3F;
		head.y += bob;
		body.y += bob;
		tail.y += bob;
		leftWing.y += bob;
		rightWing.y += bob;
		leftLeg.y += bob;
		rightLeg.y += bob;
		leftWing.zRot = -0.0873F - state.flapAngle;
		rightWing.zRot = 0.0873F + state.flapAngle;
	}
}
