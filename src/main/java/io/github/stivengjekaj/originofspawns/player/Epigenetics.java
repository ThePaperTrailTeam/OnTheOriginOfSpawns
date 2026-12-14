package io.github.stivengjekaj.originofspawns.player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

/**
 * The epigenetics of a player: its play time in each biome category gives it the buff of the category where it
 * lives.
 */
public final class Epigenetics {
	/**
	 * The play time of one bucket of the history: 1 minute.
	 */
	public static final int BUCKET_TICKS = 1200;
	/**
	 * The number of buckets in the history: 6 hours.
	 */
	public static final int HISTORY_BUCKETS = 360;
	/**
	 * The buckets in one category that give its buff: 3 hours.
	 */
	public static final int BUFF_BUCKETS = 180;
	/**
	 * The play time away from its category after which the buff fades: 1 hour.
	 */
	public static final long FADE_TICKS = 72_000L;
	/**
	 * The damage types of lava.
	 */
	public static final TagKey<DamageType> LAVA = TagKey.create(Registries.DAMAGE_TYPE, OriginOfSpawns.id("lava"));

	/**
	 * The biome categories, with their buffs.
	 */
	public enum Category {
		HOT(List.of(new GeneEffect.DamageTaken(DamageTypeTags.IS_FIRE, 0.85F))),
		COLD(List.of(new GeneEffect.FreezeRate(0.5F))),
		WET(List.of(new GeneEffect.AttributeChange(Attributes.OXYGEN_BONUS, 0.3, AttributeModifier.Operation.ADD_VALUE))),
		TEMPERATE(List.of(new GeneEffect.NaturalHealing(1.05F, 1.0F))),
		NETHER(List.of(new GeneEffect.DamageTaken(LAVA, 0.85F))),
		END(List.of(new GeneEffect.DamageTaken(DamageTypeTags.IS_FALL, 0.8F)));

		private final List<GeneEffect> buff;

		Category(List<GeneEffect> buff) {
			this.buff = buff;
		}

		public List<GeneEffect> buff() {
			return buff;
		}

		public String key() {
			return name().toLowerCase(Locale.ROOT);
		}

		public static Optional<Category> of(String key) {
			for (Category category : values()) {
				if (category.key().equals(key)) {
					return Optional.of(category);
				}
			}
			return Optional.empty();
		}
	}

	private Epigenetics() {
	}

	/**
	 * Returns the biome category at the player. The dimension comes first, then water biomes, then the temperature.
	 */
	public static Category category(Player player) {
		Level level = player.level();
		if (level.dimension() == Level.NETHER) {
			return Category.NETHER;
		}
		if (level.dimension() == Level.END) {
			return Category.END;
		}
		Holder<Biome> biome = level.getBiome(player.blockPosition());
		if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER) || biome.is(ConventionalBiomeTags.IS_SWAMP)) {
			return Category.WET;
		}
		float temperature = biome.value().getBaseTemperature();
		if (temperature < 0.2F) {
			return Category.COLD;
		}
		if (temperature >= 1.0F) {
			return Category.HOT;
		}
		return Category.TEMPERATE;
	}

	static void addSources(Player player, PlayerEvolution data, List<GeneEffects.Source> sources) {
		data.epigenetics.buff().flatMap(Category::of)
				.ifPresent(category -> sources.add(new GeneEffects.Source("player/epigenetics", category.buff())));
	}

	/**
	 * Returns the minutes of play in each category in the history, the last 6 hours.
	 */
	public static Map<Category, Integer> minutes(PlayerEvolution data) {
		Map<Category, Integer> minutes = new LinkedHashMap<>();
		for (Category category : Category.values()) {
			minutes.put(category, 0);
		}
		for (String key : data.epigenetics.history()) {
			Category.of(key).ifPresent(category -> minutes.merge(category, 1, Integer::sum));
		}
		return minutes;
	}

	public static void everySecond(ServerPlayer player, PlayerEvolution data) {
		tick(data, category(player), 20);
	}

	/**
	 * Counts the play ticks in the category, and gives or takes the buff.
	 */
	public static void tick(PlayerEvolution data, Category category, int ticks) {
		PlayerEvolution.Epigenetics epigenetics = data.epigenetics;
		Map<String, Integer> current = new HashMap<>(epigenetics.current());
		current.merge(category.key(), ticks, Integer::sum);
		List<String> history = epigenetics.history();
		if (current.values().stream().mapToInt(Integer::intValue).sum() >= BUCKET_TICKS) {
			String most = current.entrySet().stream().max(Map.Entry.comparingByValue()).orElseThrow().getKey();
			history = new ArrayList<>(history);
			history.add(most);
			if (history.size() > HISTORY_BUCKETS) {
				history = new ArrayList<>(history.subList(history.size() - HISTORY_BUCKETS, history.size()));
			}
			current.clear();
			data.dirty = true;
		}
		Optional<String> buff = epigenetics.buff();
		long away = buff.isPresent() && !buff.get().equals(category.key()) ? epigenetics.away() + ticks : 0L;
		if (away >= FADE_TICKS) {
			buff = Optional.empty();
			away = 0L;
			data.dirty = true;
		}
		data.epigenetics = new PlayerEvolution.Epigenetics(history, current, buff, away);
		// The buff goes to the category with the most time, if it has 3 hours and the player is in it now.
		Map<Category, Integer> minutes = minutes(data);
		int count = minutes.get(category);
		int buffCount = buff.flatMap(Category::of).map(minutes::get).orElse(0);
		if (count >= BUFF_BUCKETS && !buff.equals(Optional.of(category.key())) && count > buffCount) {
			data.epigenetics = new PlayerEvolution.Epigenetics(history, current, Optional.of(category.key()), 0L);
			data.dirty = true;
		}
	}
}
