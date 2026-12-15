package io.github.stivengjekaj.originofspawns.test;

import com.google.gson.JsonParser;

import io.github.stivengjekaj.originofspawns.visual.ParasiteSpecks;
import io.github.stivengjekaj.originofspawns.visual.TextureBaker;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Checks the speck bake of the parasites on a texture that the test makes: the cover, the value step of each speck
 * pixel, the eyes and the clear pixels that take no speck, and the same specks for the same seed.
 */
public class ParasiteSpecksTest {
	private static final int SIZE = 32;
	private static final int GRAY = 0xFF808080;
	private static final String KIND = """
			{ "palette": { "light": "#9c795a", "dark": "#523c18" }, "stamps": [["LL", "LD"], ["L.", "LD"]],
			  "turn": true, "cover": 0.04, "strength": 0.7, "hosts": ["cow"], "min_pixels": { "calf": 200 } }
			""";

	/**
	 * Makes a gray texture. The first row is the eyes, and the second row is clear.
	 */
	private static TextureBaker.Image texture() {
		int[] pixels = new int[SIZE * SIZE];
		java.util.Arrays.fill(pixels, GRAY);
		for (int x = 0; x < SIZE; x++) {
			pixels[x + SIZE] = 0x00808080;
		}
		return new TextureBaker.Image(SIZE, SIZE, pixels);
	}

	/**
	 * Makes a region map with the torso (region 3) on each pixel, and the eyes material (3) on the first row.
	 */
	private static TextureBaker.Image regionMap() {
		int[] pixels = new int[SIZE * SIZE];
		java.util.Arrays.fill(pixels, 0xFF030000);
		for (int x = 0; x < SIZE; x++) {
			pixels[x] = 0xFF030300;
		}
		return new TextureBaker.Image(SIZE, SIZE, pixels);
	}

	private static ParasiteSpecks.Kind kind() {
		return ParasiteSpecks.Kind.parse(JsonParser.parseString(KIND).getAsJsonObject());
	}

	@GameTest
	public void theSpecksCoverTheirPartAndStepInValue(GameTestHelper helper) {
		TextureBaker.Image texture = texture();
		int specks = ParasiteSpecks.bake(texture, regionMap(), kind(), 3L, "cow");
		int eligible = SIZE * (SIZE - 2);
		helper.assertTrue(specks >= Math.round(0.04 * eligible) && specks <= Math.round(0.04 * eligible) + 4,
				"the specks cover 4% of the pixels: " + specks + " of " + eligible);
		int changed = 0;
		for (int i = 0; i < texture.pixels().length; i++) {
			int pixel = texture.pixels()[i];
			if (pixel != texture().pixels()[i]) {
				changed++;
				helper.assertTrue(i >= 2 * SIZE, "no speck on the eyes or on a clear pixel");
				double step = Math.abs(luma(pixel) - luma(GRAY));
				helper.assertTrue(step >= 24.0, "each speck pixel steps 24 or more in value: " + step);
			}
		}
		helper.assertValueEqual(changed, specks, "the count of changed pixels");
		helper.succeed();
	}

	@GameTest
	public void theSameSeedGivesTheSameSpecks(GameTestHelper helper) {
		TextureBaker.Image first = texture();
		TextureBaker.Image second = texture();
		TextureBaker.Image other = texture();
		ParasiteSpecks.bake(first, regionMap(), kind(), 7L, "cow");
		ParasiteSpecks.bake(second, regionMap(), kind(), 7L, "cow");
		ParasiteSpecks.bake(other, regionMap(), kind(), 8L, "cow");
		helper.assertTrue(java.util.Arrays.equals(first.pixels(), second.pixels()), "the same seed, the same specks");
		helper.assertFalse(java.util.Arrays.equals(first.pixels(), other.pixels()), "another seed, other places");
		helper.succeed();
	}

	@GameTest
	public void aSmallHostGetsItsFewestPixels(GameTestHelper helper) {
		int specks = ParasiteSpecks.bake(texture(), regionMap(), kind(), 3L, "calf");
		helper.assertTrue(specks >= 200, "the minimum of the host: " + specks);
		helper.succeed();
	}

	private static double luma(int rgb) {
		return 0.299 * (rgb >> 16 & 0xFF) + 0.587 * (rgb >> 8 & 0xFF) + 0.114 * (rgb & 0xFF);
	}
}
