package io.github.stivengjekaj.originofspawns.notebook;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.evolution.Lineage;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * The pages of the Lineage chapter: one line for each boss in whose defeat the player took part, with all fights of
 * that boss in the world.
 */
public record LineagePages(List<Line> lines) {
	public static final LineagePages EMPTY = new LineagePages(List.of());

	/**
	 * One fight of a boss.
	 *
	 * @param worldCause the pressure that chose the world gene, if the boss had one
	 * @param won true when the boss won the fight
	 */
	public record FightPage(long day, int level, List<Identifier> genes, Optional<Identifier> world,
			Optional<Identifier> worldCause, Optional<String> family, boolean won) {
		public static final Codec<FightPage> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.LONG.fieldOf("day").forGetter(FightPage::day),
				Codec.INT.fieldOf("level").forGetter(FightPage::level),
				Identifier.CODEC.listOf().fieldOf("genes").forGetter(FightPage::genes),
				Identifier.CODEC.optionalFieldOf("world").forGetter(FightPage::world),
				Identifier.CODEC.optionalFieldOf("world_cause").forGetter(FightPage::worldCause),
				Codec.STRING.optionalFieldOf("family").forGetter(FightPage::family),
				Codec.BOOL.fieldOf("won").forGetter(FightPage::won)
		).apply(instance, FightPage::new));
	}

	/**
	 * The line of one boss: its level now, its highest level, and its fights, the oldest first.
	 *
	 * @param enabled false when the gamerule turns boss lineage off
	 */
	public record Line(Identifier boss, int level, int maxLevel, boolean enabled, List<FightPage> fights) {
		public static final Codec<Line> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("boss").forGetter(Line::boss),
				Codec.INT.fieldOf("level").forGetter(Line::level),
				Codec.INT.fieldOf("max_level").forGetter(Line::maxLevel),
				Codec.BOOL.fieldOf("enabled").forGetter(Line::enabled),
				FightPage.CODEC.listOf().fieldOf("fights").forGetter(Line::fights)
		).apply(instance, Line::new));
	}

	public static final Codec<LineagePages> CODEC = Line.CODEC.listOf().xmap(LineagePages::new, LineagePages::lines);

	public static final StreamCodec<RegistryFriendlyByteBuf, LineagePages> STREAM_CODEC =
			ByteBufCodecs.fromCodecWithRegistries(CODEC);

	/**
	 * Makes the lines of the bosses in whose defeat the player took part.
	 */
	public static LineagePages of(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		Lineage lineage = Lineage.get(server);
		var genes = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		List<Line> lines = new ArrayList<>();
		for (Identifier id : lineage.bossesOf(player.getUUID())) {
			var type = BuiltInRegistries.ENTITY_TYPE.getOptional(id);
			var boss = type.flatMap(one -> Lineage.bossOf(server, one));
			if (boss.isEmpty()) {
				continue;
			}
			List<FightPage> fights = lineage.fights(type.get()).stream().map(fight -> new FightPage(fight.day(),
					fight.level(), fight.genes(), fight.world(), fight.world().map(genes::getValue)
							.map(Gene::counters).map(key -> key.identifier()), fight.family(), fight.won())).toList();
			lines.add(new Line(id, lineage.level(type.get()), boss.get().maxLevel(), Lineage.enabled(server), fights));
		}
		return new LineagePages(List.copyOf(lines));
	}
}
