package io.github.stivengjekaj.originofspawns.definition;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

/**
 * The colors of the gene families on the charts: the notebook History chart and the export. Each color has a contrast
 * of 3 to 1 or more on the paper of the notebook.
 */
public final class FamilyColors {
	/** The paper of the notebook and of the export page. */
	public static final int PAPER = 0xF4EEDC;
	/** The color of a line when the inks for the families with no color run out: the theme "Bone". */
	public static final int BONE = 0x5D5D5D;
	/** The inks of the families with no color, one for each such family of a chart, in order. */
	public static final int[] LINE_INKS = {0x3B2F22, 0x8C2A1E, 0x2E4A7A, 0x3E6B35, 0x6A3E78};
	/** The smallest contrast of a line on the paper. */
	public static final double MIN_CONTRAST = 3.0;
	/** A color as text, "#rrggbb". */
	public static final Codec<Integer> HEX = Codec.STRING.comapFlatMap(text -> text.matches("#[0-9a-fA-F]{6}")
			? DataResult.success(Integer.parseInt(text.substring(1), 16))
			: DataResult.error(() -> "Not a color of the form #rrggbb: " + text), FamilyColors::hex);

	private FamilyColors() {
	}

	/**
	 * Returns the color as text, "#rrggbb".
	 */
	public static String hex(int rgb) {
		return String.format("#%06x", rgb & 0xFFFFFF);
	}

	private static double luminance(int rgb) {
		double sum = 0.0;
		double[] weights = {0.2126, 0.7152, 0.0722};
		for (int i = 0; i < 3; i++) {
			double channel = ((rgb >> (16 - 8 * i)) & 0xFF) / 255.0;
			channel = channel <= 0.03928 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
			sum += weights[i] * channel;
		}
		return sum;
	}

	/**
	 * Returns the contrast of two colors, from 1 to 21.
	 */
	public static double contrast(int first, int second) {
		double a = luminance(first);
		double b = luminance(second);
		return (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
	}

	private static int scale(int rgb, double factor) {
		int r = (int) Math.round(((rgb >> 16) & 0xFF) * factor);
		int g = (int) Math.round(((rgb >> 8) & 0xFF) * factor);
		int b = (int) Math.round((rgb & 0xFF) * factor);
		return (r << 16) | (g << 8) | b;
	}

	/**
	 * Returns the color, darker in steps of 10% until it has a contrast of 3 to 1 or more on the paper.
	 */
	public static int readable(int rgb) {
		int color = rgb & 0xFFFFFF;
		while (contrast(color, PAPER) < MIN_CONTRAST) {
			color = scale(color, 0.9);
		}
		return color;
	}

	/**
	 * Returns a darker color of the same hue, for a second line of the same family.
	 */
	public static int darker(int rgb) {
		return readable(scale(rgb, 0.65));
	}

	/**
	 * Returns the color of a family, if it has one.
	 */
	public static java.util.Optional<Integer> of(Registry<Family> families, Identifier family) {
		Family found = family == null ? null : families.getValue(family);
		return found == null ? java.util.Optional.empty() : found.color();
	}

	/**
	 * Returns the color of each line, in order. A line takes the color of its family. A family with no color takes the
	 * next of the {@link #LINE_INKS}, and the gray of the theme "Bone" when they run out. A line with no family is gray.
	 * A second line of the same family takes a darker color of the same hue.
	 *
	 * @param familyOf the family of the item of a line, or null if it has none
	 */
	public static <T> List<Integer> lines(List<T> items, Function<T, Identifier> familyOf, Registry<Family> families) {
		List<Integer> colors = new ArrayList<>();
		Map<Identifier, Integer> last = new HashMap<>();
		int inks = 0;
		for (T item : items) {
			Identifier family = familyOf.apply(item);
			Integer before = family == null ? null : last.get(family);
			int color;
			if (before != null) {
				color = darker(before);
			} else if (family == null) {
				color = BONE;
			} else {
				var own = of(families, family);
				if (own.isPresent()) {
					color = readable(own.get());
				} else {
					color = inks < LINE_INKS.length ? readable(LINE_INKS[inks]) : BONE;
					inks++;
				}
			}
			if (family != null) {
				last.put(family, color);
			}
			colors.add(color);
		}
		return colors;
	}
}
