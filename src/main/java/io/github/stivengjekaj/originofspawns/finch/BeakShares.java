package io.github.stivengjekaj.originofspawns.finch;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;

import net.minecraft.util.RandomSource;

/**
 * The shares of the 6 beaks in one pool. The shares make 1. A new finch takes one beak, with its share as the chance.
 */
public final class BeakShares {
	public static final Codec<BeakShares> CODEC = Codec.unboundedMap(Beak.CODEC, Codec.FLOAT)
			.xmap(BeakShares::new, shares -> Map.copyOf(shares.shares));

	/** A death that counts for a beak raises it by this part of its distance to 1. */
	public static final float SELECTION_STEP = 0.001F;
	/** Each day, decay moves each share this part of the way to its start share. */
	public static final float DECAY = 0.01F;

	private final EnumMap<Beak, Float> shares = new EnumMap<>(Beak.class);

	public BeakShares(Map<Beak, Float> shares) {
		for (Beak beak : Beak.values()) {
			this.shares.put(beak, Math.max(0.0F, shares.getOrDefault(beak, 0.0F)));
		}
		normalize();
	}

	/**
	 * Makes shares from 6 values in the order of {@link Beak}.
	 */
	public static BeakShares of(float ground, float largeGround, float cactus, float warbler, float tree, float vampire) {
		EnumMap<Beak, Float> map = new EnumMap<>(Beak.class);
		map.put(Beak.GROUND, ground);
		map.put(Beak.LARGE_GROUND, largeGround);
		map.put(Beak.CACTUS, cactus);
		map.put(Beak.WARBLER, warbler);
		map.put(Beak.TREE, tree);
		map.put(Beak.VAMPIRE, vampire);
		return new BeakShares(map);
	}

	/**
	 * Raises the share of the beak to the least share, if it is lower. The other shares fall in proportion, so the
	 * shares still make 1.
	 */
	public void raise(Beak beak, float least) {
		float now = shares.get(beak);
		if (now >= least) {
			return;
		}
		float rest = 1.0F - now;
		float scale = rest <= 0.0F ? 0.0F : (1.0F - least) / rest;
		for (Beak other : Beak.values()) {
			if (other != beak) {
				shares.put(other, shares.get(other) * scale);
			}
		}
		shares.put(beak, least);
		normalize();
	}

	public BeakShares copy() {
		return new BeakShares(shares);
	}

	public float share(Beak beak) {
		return shares.get(beak);
	}

	public Map<Beak, Float> asMap() {
		return Map.copyOf(shares);
	}

	/**
	 * Picks one beak, with the shares as the chances.
	 */
	public Beak pick(RandomSource random) {
		float roll = random.nextFloat();
		float sum = 0.0F;
		Beak last = Beak.GROUND;
		for (Beak beak : Beak.values()) {
			float share = shares.get(beak);
			if (share <= 0.0F) {
				continue;
			}
			sum += share;
			last = beak;
			if (roll < sum) {
				return beak;
			}
		}
		return last;
	}

	/**
	 * Counts one death for the beaks that fit the place. Each beak rises by the step times its distance to 1, divided
	 * by the number of beaks. The other shares fall in proportion, so the shares still make 1.
	 *
	 * @param speed the speed of evolution, times 3 on the Galapagos
	 */
	public void select(List<Beak> fitting, float speed) {
		if (fitting.isEmpty() || speed <= 0.0F) {
			return;
		}
		float each = Math.min(1.0F, SELECTION_STEP * speed / fitting.size());
		float risen = 0.0F;
		float others = 0.0F;
		for (Beak beak : Beak.values()) {
			float share = shares.get(beak);
			if (fitting.contains(beak)) {
				share += each * (1.0F - share);
				shares.put(beak, share);
				risen += share;
			} else {
				others += share;
			}
		}
		if (risen >= 1.0F || others <= 0.0F) {
			normalize();
			return;
		}
		float scale = (1.0F - risen) / others;
		for (Beak beak : Beak.values()) {
			if (!fitting.contains(beak)) {
				shares.put(beak, shares.get(beak) * scale);
			}
		}
	}

	/**
	 * Moves each share a part of the way to the start share.
	 */
	public void decayTo(BeakShares start, float part) {
		for (Beak beak : Beak.values()) {
			float share = shares.get(beak);
			shares.put(beak, share + part * (start.share(beak) - share));
		}
		normalize();
	}

	/**
	 * Moves each share a part of the way to the share of another pool, as gene flow does.
	 */
	public void flowFrom(BeakShares other, float part) {
		decayTo(other, part);
	}

	private void normalize() {
		float sum = 0.0F;
		for (float share : shares.values()) {
			sum += share;
		}
		if (sum <= 0.0F) {
			for (Beak beak : Beak.values()) {
				shares.put(beak, beak == Beak.VAMPIRE ? 0.0F : 1.0F / (Beak.values().length - 1));
			}
			return;
		}
		for (Beak beak : Beak.values()) {
			shares.put(beak, shares.get(beak) / sum);
		}
	}

	@Override
	public String toString() {
		return shares.toString();
	}
}
