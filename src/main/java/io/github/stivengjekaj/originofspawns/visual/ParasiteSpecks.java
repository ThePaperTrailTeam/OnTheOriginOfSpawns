package io.github.stivengjekaj.originofspawns.visual;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Bakes the specks of a parasite kind on a mob texture, as {@code tools/parasite_specks.py} does. The speck file of a
 * kind is {@code assets/originofspawns/parasite_visuals/<kind>.json}. The steps:
 * <ol>
 * <li>A pixel can take a speck when the region map has a region there, the material is not the eyes, the region is not
 * the eye sockets, and the texture pixel has an alpha of 128 or more. With "regions", the region must be one of them.</li>
 * <li>On a dark host (mean luma under 64), each speck pixel uses the light color. On a light host (over 176), it uses
 * the dark color. The light and mid pixels then move 60% as far as the dark pixels.</li>
 * <li>Each region takes its share of the target, by its size. A stamp goes in only where all its pixels can take a
 * speck and have none yet. The code tries at most 40 times the target.</li>
 * <li>The value guard: a speck pixel steps 24 or more in luma from the host pixel.</li>
 * <li>Each speck pixel moves "strength" of the way from the host pixel to its color.</li>
 * </ol>
 */
public final class ParasiteSpecks {
	private static final int EYES = 3;
	private static final int EYE_SOCKETS = 13;
	private static final double DARK_HOST = 64.0;
	private static final double LIGHT_HOST = 176.0;
	private static final double STEP = 24.0;
	private static final Map<String, Integer> REGION_IDS = Map.ofEntries(Map.entry("face", 1), Map.entry("scalp", 2),
			Map.entry("torso", 3), Map.entry("arms", 4), Map.entry("hands", 5), Map.entry("legs", 6),
			Map.entry("lower_legs", 7), Map.entry("feet", 8), Map.entry("ribs", 9), Map.entry("spine", 10),
			Map.entry("pelvis", 11), Map.entry("joints", 12), Map.entry("eye_sockets", 13));

	/**
	 * One pixel of a stamp: its place and its role, "L", "M", or "D".
	 */
	public record Cell(int dx, int dy, char role) {
	}

	/**
	 * The data of a kind from its speck file.
	 */
	public record Kind(int light, int mid, int dark, List<List<Cell>> stamps, double cover, double strength,
			Set<Integer> regions, Map<String, Integer> minPixels) {
		/**
		 * Reads a speck file.
		 */
		public static Kind parse(JsonObject json) {
			JsonObject palette = json.getAsJsonObject("palette");
			int light = color(palette.get("light").getAsString());
			int dark = color(palette.get("dark").getAsString());
			int mid = palette.has("mid") ? color(palette.get("mid").getAsString()) : light;
			boolean turn = json.has("turn") && json.get("turn").getAsBoolean();
			List<List<Cell>> stamps = new ArrayList<>();
			for (JsonElement stamp : json.getAsJsonArray("stamps")) {
				List<String> rows = new ArrayList<>();
				stamp.getAsJsonArray().forEach(row -> rows.add(row.getAsString()));
				List<Cell> cells = cells(rows);
				if (turn) {
					for (List<Cell> shape : turns(cells)) {
						if (!stamps.contains(shape)) {
							stamps.add(shape);
						}
					}
				} else {
					stamps.add(cells);
				}
			}
			Set<Integer> regions = new java.util.HashSet<>();
			if (json.has("regions")) {
				for (JsonElement region : json.getAsJsonArray("regions")) {
					regions.add(REGION_IDS.get(region.getAsString()));
				}
			}
			Map<String, Integer> minPixels = new HashMap<>();
			if (json.has("min_pixels")) {
				json.getAsJsonObject("min_pixels").entrySet().forEach(entry -> minPixels.put(entry.getKey(),
						entry.getValue().getAsInt()));
			}
			return new Kind(light, mid, dark, stamps, json.has("cover") ? json.get("cover").getAsDouble() : 0.04,
					json.has("strength") ? json.get("strength").getAsDouble() : 0.7, regions, minPixels);
		}

		/**
		 * Returns the hosts of a speck file.
		 */
		public static List<String> hosts(JsonObject json) {
			List<String> hosts = new ArrayList<>();
			JsonArray array = json.getAsJsonArray("hosts");
			if (array != null) {
				array.forEach(host -> hosts.add(host.getAsString()));
			}
			return hosts;
		}
	}

	private ParasiteSpecks() {
	}

	private static int color(String hex) {
		return Integer.parseInt(hex.substring(1), 16);
	}

	private static List<Cell> cells(List<String> rows) {
		List<Cell> cells = new ArrayList<>();
		for (int y = 0; y < rows.size(); y++) {
			for (int x = 0; x < rows.get(y).length(); x++) {
				char role = rows.get(y).charAt(x);
				if (role != '.') {
					cells.add(new Cell(x, y, role));
				}
			}
		}
		return cells;
	}

	/**
	 * Returns the stamp in its 4 quarter turns and their mirrors, each one moved so that its smallest x and y are 0.
	 */
	static List<List<Cell>> turns(List<Cell> stamp) {
		List<List<Cell>> out = new ArrayList<>();
		for (boolean flip : new boolean[] {false, true}) {
			for (int quarter = 0; quarter < 4; quarter++) {
				List<Cell> current = new ArrayList<>();
				for (Cell cell : stamp) {
					int x = flip ? -cell.dx() : cell.dx();
					int y = cell.dy();
					for (int i = 0; i < quarter; i++) {
						int turned = -y;
						y = x;
						x = turned;
					}
					current.add(new Cell(x, y, cell.role()));
				}
				int minX = current.stream().mapToInt(Cell::dx).min().orElse(0);
				int minY = current.stream().mapToInt(Cell::dy).min().orElse(0);
				List<Cell> shape = new ArrayList<>(current.stream().map(cell -> new Cell(cell.dx() - minX, cell.dy() - minY,
						cell.role())).toList());
				shape.sort(java.util.Comparator.comparingInt(Cell::dx).thenComparingInt(Cell::dy).thenComparingInt(Cell::role));
				if (!out.contains(shape)) {
					out.add(shape);
				}
			}
		}
		return out;
	}

	static double luma(int rgb) {
		return 0.299 * (rgb >> 16 & 0xFF) + 0.587 * (rgb >> 8 & 0xFF) + 0.114 * (rgb & 0xFF);
	}

	/**
	 * Bakes the specks on the texture, in place. The texture pixels are ARGB.
	 *
	 * @param regionMap the region map of the host. The red channel is the region, the green channel the material
	 * @param seed the seed of the random places
	 * @param host the species path, for the fewest pixels of a small host
	 * @return the count of speck pixels
	 */
	public static int bake(TextureBaker.Image texture, TextureBaker.Image regionMap, Kind kind, long seed, String host) {
		int w = texture.width();
		int h = texture.height();
		int[] px = texture.pixels();
		Map<Integer, List<Integer>> byRegion = new TreeMap<>();
		Set<Integer> cells = new java.util.HashSet<>();
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int map = regionMap.get(x * regionMap.width() / w, y * regionMap.height() / h);
				int region = map >> 16 & 0xFF;
				int material = map >> 8 & 0xFF;
				if ((map >>> 24) == 0 || material == EYES || region == EYE_SOCKETS || (px[x + y * w] >>> 24) < 128) {
					continue;
				}
				if (!kind.regions().isEmpty() && !kind.regions().contains(region)) {
					continue;
				}
				byRegion.computeIfAbsent(region, key -> new ArrayList<>()).add(x + y * w);
				cells.add(x + y * w);
			}
		}
		if (cells.isEmpty()) {
			return 0;
		}
		double total = Math.max(kind.cover() * cells.size(), kind.minPixels().getOrDefault(host, 0));
		double mean = cells.stream().mapToDouble(index -> luma(px[index])).average().orElse(128.0);
		Map<Character, Integer> colors = new LinkedHashMap<>(Map.of('L', kind.light(), 'M', kind.mid(), 'D', kind.dark()));
		Map<Character, Double> strength = new HashMap<>(Map.of('L', kind.strength(), 'M', kind.strength(), 'D', kind.strength()));
		if (mean < DARK_HOST || mean > LIGHT_HOST) {
			int one = mean < DARK_HOST ? kind.light() : kind.dark();
			colors.replaceAll((role, color) -> one);
			strength.put('L', kind.strength() * 0.6);
			strength.put('M', kind.strength() * 0.6);
		}
		List<Integer> palette = List.of(kind.light(), kind.mid(), kind.dark());
		Random random = new Random(seed);
		Set<Integer> specks = new java.util.HashSet<>();
		for (Map.Entry<Integer, List<Integer>> entry : byRegion.entrySet()) {
			List<Integer> found = entry.getValue();
			long target = Math.round(total * found.size() / cells.size());
			int placed = 0;
			int tries = 0;
			while (placed < target && tries < 40 * Math.max(1, target)) {
				tries++;
				int start = found.get(random.nextInt(found.size()));
				List<Cell> stamp = kind.stamps().get(random.nextInt(kind.stamps().size()));
				int x0 = start % w;
				int y0 = start / w;
				boolean fits = true;
				for (Cell cell : stamp) {
					int x = x0 + cell.dx();
					int y = y0 + cell.dy();
					if (x >= w || y >= h || !cells.contains(x + y * w) || specks.contains(x + y * w)) {
						fits = false;
						break;
					}
				}
				if (!fits) {
					continue;
				}
				for (Cell cell : stamp) {
					int index = x0 + cell.dx() + (y0 + cell.dy()) * w;
					int pixel = px[index];
					double k = strength.get(cell.role());
					int color = guard(colors.get(cell.role()), pixel, k, palette);
					px[index] = pixel & 0xFF000000 | mix(pixel >> 16 & 0xFF, color >> 16 & 0xFF, k) << 16
							| mix(pixel >> 8 & 0xFF, color >> 8 & 0xFF, k) << 8 | mix(pixel & 0xFF, color & 0xFF, k);
					specks.add(index);
				}
				placed += stamp.size();
			}
		}
		return specks.size();
	}

	private static int mix(int from, int to, double k) {
		return (int) Math.round(from + (to - from) * k);
	}

	/**
	 * Returns a color whose luma steps {@link #STEP} or more from the host pixel after the move of the strength.
	 */
	static int guard(int color, int host, double strength, List<Integer> palette) {
		double need = (STEP + 1.0) / strength;
		double h = luma(host);
		if (Math.abs(luma(color) - h) >= need) {
			return color;
		}
		int farthest = palette.stream().max(java.util.Comparator.comparingDouble(each -> Math.abs(luma(each) - h))).orElse(color);
		if (Math.abs(luma(farthest) - h) >= need) {
			return farthest;
		}
		double goal = Math.max(8.0, Math.min(247.0, h >= 128.0 ? h - need : h + need));
		int r = farthest >> 16 & 0xFF;
		int g = farthest >> 8 & 0xFF;
		int b = farthest & 0xFF;
		if (h < 128.0 && luma(farthest) < 1.0) {
			int v = (int) Math.round(goal);
			return v << 16 | v << 8 | v;
		}
		if (h >= 128.0) {
			double k = goal / Math.max(1.0, luma(farthest));
			return clamp(r * k) << 16 | clamp(g * k) << 8 | clamp(b * k);
		}
		double t = (goal - luma(farthest)) / Math.max(1.0, 255.0 - luma(farthest));
		return clamp(r + (255 - r) * t) << 16 | clamp(g + (255 - g) * t) << 8 | clamp(b + (255 - b) * t);
	}

	private static int clamp(double value) {
		return (int) Math.max(0, Math.min(255, Math.round(value)));
	}
}
