package io.github.stivengjekaj.originofspawns.client.render;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * The strength of the faded mark of each vestigial gene, from {@code assets/originofspawns/vestigial_strength.json}.
 * The file gives a default and a strength for each gene path. The strength is the part of the full mark, from 0 to 1.
 */
public final class VestigialStrength {
	/** The strength when the file has no value. */
	public static final float DEFAULT = 0.35F;
	/** The scale of a model part of a vestigial gene. */
	public static final float MODEL_SCALE = 0.6F;

	private static Map<String, Float> strengths;
	private static float fallback = DEFAULT;

	private VestigialStrength() {
	}

	/**
	 * Returns the strength of the faded mark of the gene.
	 */
	public static float of(Identifier gene) {
		if (strengths == null) {
			load();
		}
		return strengths.getOrDefault(gene.getPath(), fallback);
	}

	/**
	 * Forgets the file, so that the next call reads it again. A resource reload calls it.
	 */
	public static void clear() {
		strengths = null;
	}

	private static void load() {
		strengths = new HashMap<>();
		fallback = DEFAULT;
		var resource = Minecraft.getInstance().getResourceManager().getResource(OriginOfSpawns.id("vestigial_strength.json"));
		if (resource.isEmpty()) {
			return;
		}
		try (Reader reader = resource.get().openAsReader()) {
			JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
			if (json.has("default")) {
				fallback = json.get("default").getAsFloat();
			}
			if (json.has("genes")) {
				json.getAsJsonObject("genes").entrySet().forEach(entry -> strengths.put(entry.getKey(),
						entry.getValue().getAsFloat()));
			}
		} catch (IOException | RuntimeException exception) {
			OriginOfSpawns.LOGGER.warn("Cannot read the vestigial strengths: {}", exception.getMessage());
		}
	}
}
