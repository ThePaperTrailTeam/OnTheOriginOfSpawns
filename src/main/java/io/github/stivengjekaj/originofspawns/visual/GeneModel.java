package io.github.stivengjekaj.originofspawns.visual;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;

/**
 * Extra cubes that a gene adds to the model of a mob. Each cube moves with one bone of the model.
 * The file {@code assets/<namespace>/gene_models/<name>.json} is the model {@code <namespace>:<name>}.
 *
 * @param texture the texture of the cubes. A model with {@code mobTexture} needs no texture
 * @param mobTexture if true, the cubes use the texture of the mob, with the marks of its genes. A swollen copy of a body
 *        part keeps the marks of the other genes this way
 * @param textureWidth the width of the texture, in pixels
 * @param textureHeight the height of the texture, in pixels
 * @param parts the cubes
 */
public record GeneModel(Optional<Identifier> texture, boolean mobTexture, int textureWidth, int textureHeight,
		List<Part> parts) {
	private static final Codec<GeneModel> RAW_CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Identifier.CODEC.optionalFieldOf("texture").forGetter(GeneModel::texture),
			Codec.BOOL.optionalFieldOf("mob_texture", false).forGetter(GeneModel::mobTexture),
			Codec.intRange(1, 4096).optionalFieldOf("texture_width", 64).forGetter(GeneModel::textureWidth),
			Codec.intRange(1, 4096).optionalFieldOf("texture_height", 64).forGetter(GeneModel::textureHeight),
			Part.CODEC.listOf().fieldOf("parts").forGetter(GeneModel::parts)
	).apply(instance, GeneModel::new));

	public static final Codec<GeneModel> CODEC = RAW_CODEC.validate(model -> model.texture().isPresent() || model.mobTexture()
			? DataResult.success(model)
			: DataResult.error(() -> "A gene model needs a texture, or mob_texture set to true"));

	/**
	 * A bone of a humanoid model.
	 */
	public enum Bone implements StringRepresentable {
		HEAD,
		BODY,
		RIGHT_ARM,
		LEFT_ARM,
		RIGHT_LEG,
		LEFT_LEG,
		/**
		 * The four legs of a creeper. A spider also has these legs, at the back and at the front.
		 */
		RIGHT_HIND_LEG,
		LEFT_HIND_LEG,
		RIGHT_FRONT_LEG,
		LEFT_FRONT_LEG,
		/**
		 * The four middle legs of a spider.
		 */
		RIGHT_MIDDLE_HIND_LEG,
		LEFT_MIDDLE_HIND_LEG,
		RIGHT_MIDDLE_FRONT_LEG,
		LEFT_MIDDLE_FRONT_LEG,
		/**
		 * The large back part of the body of a spider. The spider model calls it {@code body1}.
		 */
		ABDOMEN,
		/**
		 * The hat of a witch. It is a part of the head, so it moves with the head.
		 */
		HAT,
		/**
		 * The nose of a witch. It is a part of the head, so it moves with the head.
		 */
		NOSE,
		/**
		 * The crossed arms of a witch. They are one part.
		 */
		ARMS,
		/**
		 * The four parts of an endermite, from the front: the head, the body, the tail, and the tip of the tail.
		 */
		SEGMENT0,
		SEGMENT1,
		SEGMENT2,
		SEGMENT3,
		/**
		 * The last three of the seven parts of a silverfish, from the front. A silverfish also uses the first four
		 * segments: segment0 is the head, and segment5 and segment6 are the tail.
		 */
		SEGMENT4,
		SEGMENT5,
		SEGMENT6,
		/**
		 * The three back layers of a silverfish, from the front. They are parts of the root, as the segments are.
		 */
		LAYER0,
		LAYER1,
		LAYER2,
		/**
		 * The inner cube of a slime, with its eyes and its mouth. The outer gel has the same place as the inner cube.
		 */
		CUBE,
		RIGHT_EYE,
		LEFT_EYE,
		MOUTH,
		/**
		 * The eight layers of a magma cube, from the top, and its inside cube.
		 */
		CUBE0,
		CUBE1,
		CUBE2,
		CUBE3,
		CUBE4,
		CUBE5,
		CUBE6,
		CUBE7,
		INSIDE_CUBE,
		/**
		 * The ears of a piglin or a hoglin. They are parts of the head, so they move with the head.
		 */
		RIGHT_EAR,
		LEFT_EAR,
		/**
		 * The tusks of a hoglin. They are parts of the head.
		 */
		RIGHT_HORN,
		LEFT_HORN,
		/**
		 * The mane of a hoglin. It is a part of the body.
		 */
		MANE,
		/**
		 * The tail and the wings of a phantom, each in two parts. The tip is a part of the base, and the bases are parts
		 * of the body.
		 */
		TAIL_BASE,
		TAIL_TIP,
		LEFT_WING_BASE,
		LEFT_WING_TIP,
		RIGHT_WING_BASE,
		RIGHT_WING_TIP,
		/**
		 * The nine tentacles of a ghast. They are parts of the root.
		 */
		TENTACLE0,
		TENTACLE1,
		TENTACLE2,
		TENTACLE3,
		TENTACLE4,
		TENTACLE5,
		TENTACLE6,
		TENTACLE7,
		TENTACLE8,
		/**
		 * The twelve rods of a blaze, in three rings of four from the top. They are parts of the root, as the head is.
		 */
		PART0,
		PART1,
		PART2,
		PART3,
		PART4,
		PART5,
		PART6,
		PART7,
		PART8,
		PART9,
		PART10,
		PART11,
		/**
		 * The three wind rods of a breeze. They are parts of the rods part, which is a part of the body.
		 */
		ROD_1,
		ROD_2,
		ROD_3,
		/**
		 * The eye of a guardian, and its tail in three parts. The eye and the first tail part are parts of the head,
		 * and each next tail part is a part of the one before it.
		 */
		EYE,
		TAIL0,
		TAIL1,
		TAIL2,
		/**
		 * The twelve spikes of a guardian. They are parts of the head.
		 */
		SPIKE0,
		SPIKE1,
		SPIKE2,
		SPIKE3,
		SPIKE4,
		SPIKE5,
		SPIKE6,
		SPIKE7,
		SPIKE8,
		SPIKE9,
		SPIKE10,
		SPIKE11,
		/**
		 * The shell of a nautilus, and its mouth in three parts. The shell is a part of the root. The mouth parts are
		 * parts of the body, and the design calls them tentacles.
		 */
		SHELL,
		UPPER_MOUTH,
		INNER_MOUTH,
		LOWER_MOUTH,
		/**
		 * The tail of a horse, a part of the body.
		 */
		TAIL,
		/**
		 * The neck of a ravager. Its head is a part of the neck, and the horns and the mouth are parts of the head.
		 */
		NECK,
		/**
		 * The mane of a wolf, the front half of its body. It is a part of the root, and it turns 90 degrees round X.
		 */
		UPPER_BODY,
		/**
		 * The hump of a camel, a part of the body.
		 */
		HUMP,
		/**
		 * The wings of a chicken, parts of the root.
		 */
		RIGHT_WING,
		LEFT_WING,
		/**
		 * The hind legs of a rabbit, parts of the root.
		 */
		RIGHT_HAUNCH,
		LEFT_HAUNCH,
		/**
		 * The six bristles of a strider, parts of the body.
		 */
		RIGHT_TOP_BRISTLE,
		RIGHT_MIDDLE_BRISTLE,
		RIGHT_BOTTOM_BRISTLE,
		LEFT_TOP_BRISTLE,
		LEFT_MIDDLE_BRISTLE,
		LEFT_BOTTOM_BRISTLE,
		/**
		 * The three heads, the shoulders, the ribcage, and the tail of a wither.
		 */
		CENTER_HEAD,
		RIGHT_HEAD,
		LEFT_HEAD,
		SHOULDERS,
		RIBCAGE,
		/**
		 * The two tendrils of a warden, parts of the head.
		 */
		RIGHT_TENDRIL,
		LEFT_TENDRIL,
		/**
		 * The jaw of the ender dragon, a part of the head, and the last part of its tail.
		 */
		JAW,
		TAIL11;

		public static final Codec<Bone> CODEC = StringRepresentable.fromEnum(Bone::values);

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	/**
	 * One cube, in the coordinates of its bone, in pixels.
	 *
	 * @param uv the top left corner of the box UV of the cube in the texture
	 * @param from the corner of the cube with the smallest coordinates
	 * @param size the size of the cube
	 * @param inflate makes the cube larger on each side, without a change to its UV
	 * @param pivot the point that the cube turns around, in the coordinates of its bone
	 * @param rotation the angles of the cube around the X, Y, and Z axes of the pivot, in degrees
	 * @param glow if true, the cube has full light, so that it is bright in the dark
	 */
	public record Part(Bone bone, List<Integer> uv, List<Float> from, List<Float> size, float inflate, boolean mirror,
			List<Float> pivot, List<Float> rotation, boolean glow) {
		private static final List<Float> ZERO = List.of(0.0F, 0.0F, 0.0F);

		public static final Codec<Part> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Bone.CODEC.fieldOf("bone").forGetter(Part::bone),
				Codec.INT.listOf(2, 2).fieldOf("uv").forGetter(Part::uv),
				Codec.FLOAT.listOf(3, 3).fieldOf("from").forGetter(Part::from),
				Codec.FLOAT.listOf(3, 3).fieldOf("size").forGetter(Part::size),
				Codec.FLOAT.optionalFieldOf("inflate", 0.0F).forGetter(Part::inflate),
				Codec.BOOL.optionalFieldOf("mirror", false).forGetter(Part::mirror),
				Codec.FLOAT.listOf(3, 3).optionalFieldOf("pivot", ZERO).forGetter(Part::pivot),
				Codec.FLOAT.listOf(3, 3).optionalFieldOf("rotation", ZERO).forGetter(Part::rotation),
				Codec.BOOL.optionalFieldOf("glow", false).forGetter(Part::glow)
		).apply(instance, Part::new));

		/**
		 * Makes a part with no rotation and no glow.
		 */
		public Part(Bone bone, List<Integer> uv, List<Float> from, List<Float> size, float inflate, boolean mirror) {
			this(bone, uv, from, size, inflate, mirror, ZERO, ZERO, false);
		}
	}
}
