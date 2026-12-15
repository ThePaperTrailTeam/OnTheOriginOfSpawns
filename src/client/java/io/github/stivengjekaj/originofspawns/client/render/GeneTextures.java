package io.github.stivengjekaj.originofspawns.client.render;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.platform.NativeImage;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.visual.BabyLayout;
import io.github.stivengjekaj.originofspawns.visual.GeneVisual;
import io.github.stivengjekaj.originofspawns.visual.ParasiteSpecks;
import io.github.stivengjekaj.originofspawns.visual.TextureBaker;
import io.github.stivengjekaj.originofspawns.visual.VisualLayer;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/**
 * Makes and keeps the textures of mobs with genes. Each mix of a base texture and genes gets one texture.
 */
public final class GeneTextures {
	/**
	 * The genes of the mob in a render state.
	 */
	public static final RenderStateDataKey<List<Identifier>> GENES = RenderStateDataKey.create(() -> "originofspawns:genes");

	/**
	 * The opacity of a translucent mob in a render state, from 0 to 1. It is not set for a normal mob.
	 */
	public static final RenderStateDataKey<Float> OPACITY = RenderStateDataKey.create(() -> "originofspawns:opacity");

	/**
	 * True in the render state of a mob with split limbs, such as the drowned.
	 */
	public static final RenderStateDataKey<Boolean> SPLIT_LIMBS = RenderStateDataKey.create(() -> "originofspawns:split_limbs");

	/**
	 * The texture layouts that the gene marks fit.
	 */
	public enum Layout {
		/**
		 * The zombie layout. The left limbs mirror the right limbs.
		 */
		ADULT,
		/**
		 * The left limbs have their own texture areas, as for the drowned.
		 */
		SPLIT_LIMBS,
		/**
		 * The baby zombie layout.
		 */
		BABY
	}

	private static final Map<String, Identifier> BAKED = new HashMap<>();
	private static final Map<Identifier, TextureBaker.Image> IMAGES = new HashMap<>();
	private static final Map<String, TextureBaker.Image> LAYOUT_IMAGES = new HashMap<>();
	private static final Map<Identifier, TextureBaker.Image> BAKED_IMAGES = new HashMap<>();
	private static final Map<Identifier, Identifier> ADULT_LAYOUT = new HashMap<>();
	private static int nextId;

	private GeneTextures() {
	}

	/**
	 * Returns the texture for a mob with these genes. It is the base texture if no gene changes how the mob looks.
	 */
	public static Identifier textureFor(Identifier base, List<Identifier> genes) {
		return textureFor(base, genes, false);
	}

	/**
	 * Returns the texture for a mob with these genes. A baby gets the marks moved to the baby layout of its texture.
	 */
	public static Identifier textureFor(Identifier base, List<Identifier> genes, boolean baby) {
		return textureFor(base, genes, baby ? Layout.BABY : Layout.ADULT);
	}

	/**
	 * Returns the texture for a mob with these genes, with the marks moved to the layout of its texture.
	 */
	public static Identifier textureFor(Identifier base, List<Identifier> genes, Layout layout) {
		return textureFor(base, genes, layout, VisualLayer.Target.BODY);
	}

	/**
	 * Returns the texture for a mob with these genes, with the layers that have the target. The outer target is for
	 * the outer layer of a mob, such as the cloth of the stray.
	 */
	public static Identifier textureFor(Identifier base, List<Identifier> genes, Layout layout, VisualLayer.Target target) {
		if (genes == null || genes.isEmpty()) {
			return base;
		}
		List<Identifier> visible = new ArrayList<>();
		List<Identifier> faded = new ArrayList<>();
		Identifier parasite = null;
		for (Identifier id : genes) {
			if (id.getPath().startsWith(PARASITE_PREFIX)) {
				parasite = id;
				continue;
			}
			Identifier vestigial = io.github.stivengjekaj.originofspawns.evolution.CarriedGenes.vestigialOf(id);
			Identifier gene = vestigial != null ? vestigial : id;
			GeneVisual visual = GeneVisuals.get(gene);
			if (visual != null && (target == VisualLayer.Target.BODY
					|| visual.layers().stream().anyMatch(layer -> layer.target() == target))) {
				(vestigial != null ? faded : visible).add(gene);
			}
		}
		// The specks of a parasite go on the body, and on the outer layer of the drowned.
		if (parasite != null && target != VisualLayer.Target.BODY && !parasite.getPath().contains("/drowned/")) {
			parasite = null;
		}
		if (visible.isEmpty() && faded.isEmpty() && parasite == null) {
			return base;
		}
		visible.sort(null);
		faded.sort(null);
		String key = base + "|" + layout + "|" + target + "|" + visible + (faded.isEmpty() ? "" : "|faded " + faded)
				+ (parasite == null ? "" : "|" + parasite);
		Identifier baked = BAKED.get(key);
		if (baked == null) {
			baked = parasite != null || !faded.isEmpty() ? bakeFaded(base, visible, faded, layout, target, parasite)
					: bake(base, visible, layout, target);
			BAKED.put(key, baked);
		}
		return baked;
	}

	/** The path prefix of a parasite in the gene list of a render state. */
	public static final String PARASITE_PREFIX = "parasite/";
	/** The speck variants of each kind and host. Each mob takes one by its UUID. */
	public static final int SPECK_VARIANTS = 8;
	private static final Map<String, ParasiteSpecks.Kind> SPECK_KINDS = new HashMap<>();
	private static final Map<String, Identifier> REGION_MAPS = new HashMap<>();

	/**
	 * Returns the id of a parasite in the gene list of a render state: the kind, the host, and the speck variant.
	 */
	public static Identifier parasiteId(io.github.stivengjekaj.originofspawns.evolution.Parasites.Kind kind,
			net.minecraft.world.entity.EntityType<?> type, java.util.UUID uuid) {
		int variant = Math.floorMod(uuid.hashCode(), SPECK_VARIANTS);
		return OriginOfSpawns.id(PARASITE_PREFIX + kind.getSerializedName() + "/"
				+ net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath() + "/" + variant);
	}

	private static void bakeSpecks(TextureBaker.Image texture, Identifier parasite, Layout layout) {
		String[] parts = parasite.getPath().split("/");
		if (parts.length < 4) {
			return;
		}
		ParasiteSpecks.Kind kind = SPECK_KINDS.computeIfAbsent(parts[1], GeneTextures::loadSpecks);
		Identifier regionMapId = REGION_MAPS.computeIfAbsent(parts[2], GeneTextures::regionMapOf);
		TextureBaker.Image regionMap = layoutImage(regionMapId, layout);
		if (kind == null || regionMap == null) {
			return;
		}
		ParasiteSpecks.bake(texture, regionMap, kind, Long.parseLong(parts[3]), parts[2]);
	}

	private static ParasiteSpecks.Kind loadSpecks(String kind) {
		var resource = Minecraft.getInstance().getResourceManager()
				.getResource(OriginOfSpawns.id("parasite_visuals/" + kind + ".json"));
		if (resource.isEmpty()) {
			return null;
		}
		try (java.io.Reader reader = resource.get().openAsReader()) {
			return ParasiteSpecks.Kind.parse(com.google.gson.JsonParser.parseReader(reader).getAsJsonObject());
		} catch (IOException | RuntimeException exception) {
			OriginOfSpawns.LOGGER.warn("Cannot read the specks of {}", kind, exception);
			return null;
		}
	}

	/**
	 * Returns the region map of a species: the one that the gene visuals of its genes use, or the humanoid map.
	 */
	private static Identifier regionMapOf(String host) {
		var level = Minecraft.getInstance().level;
		if (level != null) {
			var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
					.getValue(Identifier.withDefaultNamespace(host));
			var genes = level.registryAccess().lookup(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE);
			if (genes.isPresent()) {
				for (var entry : genes.get().entrySet().stream()
						.sorted(java.util.Comparator.comparing(each -> each.getKey().identifier().toString())).toList()) {
					GeneVisual visual = entry.getValue().carriedBy(type) ? GeneVisuals.get(entry.getKey().identifier()) : null;
					if (visual != null) {
						return visual.regionMap();
					}
				}
			}
		}
		return GeneVisual.HUMANOID;
	}

	/**
	 * Bakes the marks of the genes, then the marks of the vestigial genes at their strength: each faded pixel is the
	 * pixel before the mark, moved to the pixel with the mark by the strength of the gene.
	 */
	private static Identifier bakeFaded(Identifier base, List<Identifier> genes, List<Identifier> faded, Layout layout,
			VisualLayer.Target target, Identifier parasite) {
		TextureBaker.Image source = image(base);
		if (source == null) {
			return base;
		}
		TextureBaker.Image texture = new TextureBaker.Image(source.width(), source.height(), source.pixels().clone());
		bakeOnto(texture, genes, layout, target);
		for (Identifier gene : faded) {
			TextureBaker.Image marked = new TextureBaker.Image(texture.width(), texture.height(), texture.pixels().clone());
			bakeOnto(marked, List.of(gene), layout, target);
			float strength = VestigialStrength.of(gene);
			int[] before = texture.pixels();
			int[] after = marked.pixels();
			for (int i = 0; i < before.length; i++) {
				if (before[i] != after[i]) {
					before[i] = net.minecraft.util.ARGB.srgbLerp(strength, before[i], after[i]);
				}
			}
		}
		if (parasite != null) {
			bakeSpecks(texture, parasite, layout);
		}
		return register(texture);
	}

	private static void bakeOnto(TextureBaker.Image texture, List<Identifier> genes, Layout layout, VisualLayer.Target target) {
		List<TextureBaker.GeneLayers> layers = new ArrayList<>();
		for (Identifier id : genes) {
			GeneVisual visual = GeneVisuals.get(id);
			TextureBaker.Image regionMap = layoutImage(visual.regionMap(), layout);
			if (regionMap != null) {
				layers.add(new TextureBaker.GeneLayers(regionMap, visual.layers(), id.hashCode()));
			}
		}
		TextureBaker.bakeAll(texture, layers, id -> layoutPattern(id, layout), target);
	}

	/**
	 * Returns the texture for a mob with these genes, with the layers that have the target, on the base texture that
	 * the tint colors first. The gene layers go on after the tint, so they read on a dark tint. Draw the result with no
	 * tint. With no visible gene, it returns the base, and the caller draws the base with the tint.
	 */
	public static Identifier tintedTextureFor(Identifier base, List<Identifier> genes, Layout layout,
			VisualLayer.Target target, int tint) {
		if (textureFor(base, genes, layout, target) == base) {
			return base;
		}
		List<Identifier> visible = new ArrayList<>();
		for (Identifier id : genes) {
			GeneVisual visual = GeneVisuals.get(id);
			if (visual != null && visual.layers().stream().anyMatch(layer -> layer.target() == target)) {
				visible.add(id);
			}
		}
		visible.sort(null);
		String key = base + "|" + layout + "|" + target + "|" + visible + "|tint " + tint;
		Identifier baked = BAKED.get(key);
		if (baked == null) {
			baked = bake(base, visible, layout, target, tint);
			BAKED.put(key, baked);
		}
		return baked;
	}

	private static Identifier bake(Identifier base, List<Identifier> genes, Layout layout, VisualLayer.Target target) {
		return bake(base, genes, layout, target, -1);
	}

	private static Identifier bake(Identifier base, List<Identifier> genes, Layout layout, VisualLayer.Target target,
			int tint) {
		TextureBaker.Image source = image(base);
		if (source == null) {
			return base;
		}
		int[] pixels = source.pixels().clone();
		if (tint != -1) {
			for (int i = 0; i < pixels.length; i++) {
				pixels[i] = net.minecraft.util.ARGB.multiply(pixels[i], tint);
			}
		}
		TextureBaker.Image texture = new TextureBaker.Image(source.width(), source.height(), pixels);
		List<TextureBaker.GeneLayers> layers = new ArrayList<>();
		for (Identifier id : genes) {
			GeneVisual visual = GeneVisuals.get(id);
			TextureBaker.Image regionMap = layoutImage(visual.regionMap(), layout);
			if (regionMap != null) {
				layers.add(new TextureBaker.GeneLayers(regionMap, visual.layers(), id.hashCode()));
			}
		}
		TextureBaker.bakeAll(texture, layers, id -> layoutPattern(id, layout), target);
		return register(texture);
	}

	/**
	 * Returns the glow texture with no glow on the pixels of the glow masks of the genes. A pixel of a mask with an
	 * alpha above 0 clears the glow at the same place. A mask of another size scales to the glow texture. With no mask,
	 * it returns the glow texture.
	 */
	public static Identifier maskedGlowFor(Identifier glow, List<Identifier> genes) {
		if (genes == null || genes.isEmpty()) {
			return glow;
		}
		List<Identifier> masks = new ArrayList<>();
		for (Identifier id : genes) {
			GeneVisual visual = GeneVisuals.get(id);
			if (visual != null) {
				visual.glowMask().ifPresent(masks::add);
			}
		}
		if (masks.isEmpty()) {
			return glow;
		}
		masks.sort(null);
		String key = glow + "|mask " + masks;
		Identifier baked = BAKED.get(key);
		if (baked == null) {
			baked = glow;
			TextureBaker.Image source = image(glow);
			if (source != null) {
				int[] pixels = source.pixels().clone();
				for (Identifier maskId : masks) {
					TextureBaker.Image mask = image(maskId);
					if (mask == null) {
						continue;
					}
					for (int y = 0; y < source.height(); y++) {
						for (int x = 0; x < source.width(); x++) {
							int alpha = mask.get(x * mask.width() / source.width(), y * mask.height() / source.height()) >>> 24;
							if (alpha > 0) {
								pixels[x + y * source.width()] = 0;
							}
						}
					}
				}
				baked = register(new TextureBaker.Image(source.width(), source.height(), pixels));
			}
			BAKED.put(key, baked);
		}
		return baked;
	}

	/**
	 * Returns a texture in the adult layout with the pixels of a baby texture, for gene models that use the texture of
	 * the mob. Their cubes have adult UVs.
	 */
	public static Identifier adultLayoutOf(Identifier babyTexture) {
		return ADULT_LAYOUT.computeIfAbsent(babyTexture, id -> {
			TextureBaker.Image baby = textureImage(id);
			return baby == null ? id : register(BabyLayout.toAdult(baby));
		});
	}

	/**
	 * Returns an image in the zombie layout, moved to a different layout.
	 */
	private static TextureBaker.Image layoutImage(Identifier texture, Layout layout) {
		TextureBaker.Image adult = image(texture);
		if (adult == null || layout == Layout.ADULT) {
			return adult;
		}
		return LAYOUT_IMAGES.computeIfAbsent(texture + "|" + layout,
				key -> layout == Layout.BABY ? BabyLayout.toBaby(adult) : BabyLayout.toSplitLimbs(adult));
	}

	/**
	 * Returns a pattern for a layout. A pattern with the size of a whole mob texture is a mark in the zombie layout, so
	 * it moves to the layout. A smaller pattern is a tile, and it stays as it is.
	 */
	private static TextureBaker.Image layoutPattern(Identifier texture, Layout layout) {
		TextureBaker.Image pattern = image(texture);
		return pattern != null && pattern.width() >= 64 && pattern.height() >= 64 ? layoutImage(texture, layout) : pattern;
	}

	/**
	 * Reads a texture that is a baked gene texture or a resource.
	 */
	private static final Map<Identifier, Identifier> BONE = new HashMap<>();

	/**
	 * Returns a copy of the texture in the colors of bone, for a fossil statue. The light value of each pixel picks a
	 * bone color, so the marks of the genes stay as darker values. Returns the texture itself if it cannot be read.
	 */
	public static Identifier boneTextureFor(Identifier texture) {
		Identifier known = BONE.get(texture);
		if (known != null) {
			return known;
		}
		TextureBaker.Image source = textureImage(texture);
		if (source == null) {
			return texture;
		}
		int[] pixels = new int[source.pixels().length];
		for (int i = 0; i < pixels.length; i++) {
			int argb = source.pixels()[i];
			float light = (0.3F * ((argb >> 16) & 0xFF) + 0.59F * ((argb >> 8) & 0xFF) + 0.11F * (argb & 0xFF)) / 255.0F;
			float value = 0.45F + 0.55F * light;
			pixels[i] = (argb & 0xFF000000) | Math.round(0xE6 * value) << 16 | Math.round(0xDC * value) << 8
					| Math.round(0xC3 * value);
		}
		Identifier id = register(new TextureBaker.Image(source.width(), source.height(), pixels));
		BONE.put(texture, id);
		return id;
	}

	private static TextureBaker.Image textureImage(Identifier texture) {
		TextureBaker.Image baked = BAKED_IMAGES.get(texture);
		return baked != null ? baked : image(texture);
	}

	private static Identifier register(TextureBaker.Image texture) {
		NativeImage result = new NativeImage(texture.width(), texture.height(), false);
		for (int y = 0; y < texture.height(); y++) {
			for (int x = 0; x < texture.width(); x++) {
				result.setPixel(x, y, texture.get(x, y));
			}
		}
		Identifier id = OriginOfSpawns.id("gene_texture/" + nextId++);
		Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(id::toString, result));
		BAKED_IMAGES.put(id, texture);
		return id;
	}

	/**
	 * Reads a texture as ARGB pixels, or returns null if it does not exist.
	 */
	private static TextureBaker.Image image(Identifier texture) {
		return IMAGES.computeIfAbsent(texture, id -> {
			try (InputStream stream = Minecraft.getInstance().getResourceManager().open(id);
					NativeImage image = NativeImage.read(stream)) {
				int[] pixels = new int[image.getWidth() * image.getHeight()];
				for (int y = 0; y < image.getHeight(); y++) {
					for (int x = 0; x < image.getWidth(); x++) {
						pixels[x + y * image.getWidth()] = image.getPixel(x, y);
					}
				}
				return new TextureBaker.Image(image.getWidth(), image.getHeight(), pixels);
			} catch (IOException exception) {
				OriginOfSpawns.LOGGER.warn("Cannot read texture {}", id, exception);
				return null;
			}
		});
	}

	/**
	 * Returns true if one of the genes has a visual with this model change.
	 */
	/**
	 * Returns true if a texture with gene marks was baked from this base texture.
	 */
	public static boolean wasBakedFrom(Identifier base) {
		return BAKED.keySet().stream().anyMatch(key -> key.startsWith(base + "|"));
	}

	public static boolean hasModel(List<Identifier> genes, Identifier model) {
		if (genes == null) {
			return false;
		}
		for (Identifier id : genes) {
			GeneVisual visual = GeneVisuals.get(id);
			if (visual != null && visual.model().filter(model::equals).isPresent()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Releases all baked textures. The next frame bakes them again.
	 */
	public static void clear() {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft != null && minecraft.getTextureManager() != null) {
			BAKED.values().forEach(minecraft.getTextureManager()::release);
			ADULT_LAYOUT.values().forEach(minecraft.getTextureManager()::release);
			BONE.values().forEach(minecraft.getTextureManager()::release);
		}
		BAKED.clear();
		BONE.clear();
		VestigialStrength.clear();
		SPECK_KINDS.clear();
		REGION_MAPS.clear();
		IMAGES.clear();
		LAYOUT_IMAGES.clear();
		BAKED_IMAGES.clear();
		ADULT_LAYOUT.clear();
	}
}
