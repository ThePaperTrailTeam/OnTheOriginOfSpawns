package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The named lines of the breeders of the world, with each mob of each line. The world keeps a mob of a line after it
 * dies, so that the Pedigree chapter of the notebook can show three generations.
 */
public final class BreedingLines extends SavedData {
	/**
	 * One mob of a line.
	 *
	 * @param day the game day when the mob joined the line
	 */
	public record Member(UUID breeder, String line, UUID id, Identifier species, int generation, Optional<UUID> first,
			Optional<UUID> second, List<Identifier> genes, long day) {
		public static final Codec<Member> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				UUIDUtil.CODEC.fieldOf("breeder").forGetter(Member::breeder),
				Codec.STRING.fieldOf("line").forGetter(Member::line),
				UUIDUtil.CODEC.fieldOf("id").forGetter(Member::id),
				Identifier.CODEC.fieldOf("species").forGetter(Member::species),
				Codec.INT.fieldOf("generation").forGetter(Member::generation),
				UUIDUtil.CODEC.optionalFieldOf("first").forGetter(Member::first),
				UUIDUtil.CODEC.optionalFieldOf("second").forGetter(Member::second),
				Identifier.CODEC.listOf().optionalFieldOf("genes", List.of()).forGetter(Member::genes),
				Codec.LONG.fieldOf("day").forGetter(Member::day)
		).apply(instance, Member::new));
	}

	public static final Codec<BreedingLines> CODEC = Member.CODEC.listOf()
			.xmap(BreedingLines::new, lines -> List.copyOf(lines.members));

	public static final SavedDataType<BreedingLines> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("breeding_lines"), BreedingLines::new, CODEC, null);

	private static final long TICKS_PER_DAY = 24000L;

	private final List<Member> members = new ArrayList<>();

	public BreedingLines() {
	}

	private BreedingLines(List<Member> members) {
		this.members.addAll(members);
	}

	public static BreedingLines get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/**
	 * Adds the mob to the line of its pedigree, or updates it. A mob with no line is not added.
	 */
	public void add(Mob mob, ServerLevel level) {
		Pedigree pedigree = mob.getAttached(ModAttachments.PEDIGREE);
		if (pedigree == null || pedigree.line().isEmpty() || pedigree.breeder().isEmpty()) {
			return;
		}
		CarriedGenes genes = mob.getAttached(ModAttachments.GENES);
		Member member = new Member(pedigree.breeder().get(), pedigree.line().get(), mob.getUUID(),
				BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()), pedigree.generation(), pedigree.first(),
				pedigree.second(), genes == null ? List.of() : List.copyOf(genes.genes()),
				level.getServer().overworld().getGameTime() / TICKS_PER_DAY);
		members.removeIf(old -> old.id().equals(member.id()));
		members.add(member);
		setDirty();
	}

	/**
	 * Returns the mobs of a line of a breeder, the oldest generation first.
	 */
	public List<Member> line(UUID breeder, String line) {
		return members.stream().filter(member -> member.breeder().equals(breeder) && member.line().equals(line))
				.sorted(java.util.Comparator.comparingInt(Member::generation)).toList();
	}

	/**
	 * Returns the names of the lines of a breeder, in order.
	 */
	public List<String> lines(UUID breeder) {
		return members.stream().filter(member -> member.breeder().equals(breeder)).map(Member::line).distinct()
				.sorted().toList();
	}
}
