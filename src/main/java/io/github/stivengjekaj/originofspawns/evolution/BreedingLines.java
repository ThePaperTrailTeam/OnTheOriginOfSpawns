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

	/**
	 * One bred mob, or a parent of a bred mob, for the tree of the Pedigree chapter.
	 *
	 * @param generation the generation, or 0 for a mob from the pool
	 * @param day the game day when the world kept the mob
	 */
	public record Bred(UUID id, Identifier species, int generation, Optional<UUID> first, Optional<UUID> second,
			List<Identifier> genes, long day, boolean dead) {
		public static final Codec<Bred> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				UUIDUtil.CODEC.fieldOf("id").forGetter(Bred::id),
				Identifier.CODEC.fieldOf("species").forGetter(Bred::species),
				Codec.INT.fieldOf("generation").forGetter(Bred::generation),
				UUIDUtil.CODEC.optionalFieldOf("first").forGetter(Bred::first),
				UUIDUtil.CODEC.optionalFieldOf("second").forGetter(Bred::second),
				Identifier.CODEC.listOf().optionalFieldOf("genes", List.of()).forGetter(Bred::genes),
				Codec.LONG.fieldOf("day").forGetter(Bred::day),
				Codec.BOOL.optionalFieldOf("dead", false).forGetter(Bred::dead)
		).apply(instance, Bred::new));
	}

	private static final Codec<BreedingLines> NEW_CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Member.CODEC.listOf().fieldOf("members").forGetter(lines -> List.copyOf(lines.members)),
			Bred.CODEC.listOf().optionalFieldOf("bred", List.of()).forGetter(lines -> List.copyOf(lines.bred))
	).apply(instance, BreedingLines::new));

	/**
	 * The codec of the save. A save of an older version holds only the list of the members.
	 */
	public static final Codec<BreedingLines> CODEC = Codec.withAlternative(NEW_CODEC, Member.CODEC.listOf()
			.xmap(members -> new BreedingLines(members, List.of()), lines -> List.copyOf(lines.members)));

	/** A record of a bred mob that is not in the tree of a line goes after this many days. */
	public static final long KEPT_DAYS = 40L;

	public static final SavedDataType<BreedingLines> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("breeding_lines"), BreedingLines::new, CODEC, null);

	private static final long TICKS_PER_DAY = 24000L;

	private final List<Member> members = new ArrayList<>();
	private final List<Bred> bred = new ArrayList<>();

	public BreedingLines() {
	}

	private BreedingLines(List<Member> members, List<Bred> bred) {
		this.members.addAll(members);
		this.bred.addAll(bred);
	}

	/**
	 * Keeps a record of a bred mob or of a parent of a bred mob: its species, its parents, and its genes.
	 */
	public void record(Mob mob, ServerLevel level) {
		Pedigree pedigree = mob.getAttached(ModAttachments.PEDIGREE);
		CarriedGenes genes = mob.getAttached(ModAttachments.GENES);
		Bred record = new Bred(mob.getUUID(), BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()),
				pedigree == null ? 0 : pedigree.generation(), pedigree == null ? Optional.empty() : pedigree.first(),
				pedigree == null ? Optional.empty() : pedigree.second(), genes == null ? List.of() : List.copyOf(genes.genes()),
				level.getServer().overworld().getGameTime() / TICKS_PER_DAY, false);
		bred.removeIf(old -> old.id().equals(record.id()));
		bred.add(record);
		setDirty();
	}

	/**
	 * Adds a member of a line and a record of a bred mob as they are, for example from a save or a test.
	 */
	public void add(Member member, Bred record) {
		members.removeIf(old -> old.id().equals(member.id()));
		members.add(member);
		add(record);
	}

	/**
	 * Adds a record of a bred mob as it is.
	 */
	public void add(Bred record) {
		bred.removeIf(old -> old.id().equals(record.id()));
		bred.add(record);
		setDirty();
	}

	/**
	 * Marks a mob of a line or a bred mob as dead. Its record stays for the tree.
	 */
	public void markDead(UUID id) {
		for (int i = 0; i < bred.size(); i++) {
			Bred old = bred.get(i);
			if (old.id().equals(id) && !old.dead()) {
				bred.set(i, new Bred(old.id(), old.species(), old.generation(), old.first(), old.second(), old.genes(),
						old.day(), true));
				setDirty();
			}
		}
	}

	/**
	 * Returns the record of a mob: a member of a line, or a bred mob.
	 */
	public Optional<Bred> find(UUID id) {
		Optional<Bred> found = bred.stream().filter(one -> one.id().equals(id)).findFirst();
		if (found.isPresent()) {
			return found;
		}
		return members.stream().filter(member -> member.id().equals(id)).findFirst().map(member -> new Bred(member.id(),
				member.species(), member.generation(), member.first(), member.second(), member.genes(), member.day(), false));
	}

	/**
	 * Returns the tree of a mob: the mob, its 2 parents, and its 4 grandparents, in that order. A missing mob is empty.
	 */
	public List<Optional<Bred>> tree(UUID id) {
		List<Optional<Bred>> tree = new ArrayList<>();
		tree.add(find(id));
		for (int i = 0; i < 3; i++) {
			Optional<Bred> node = tree.get(i);
			tree.add(node.flatMap(Bred::first).flatMap(this::find));
			tree.add(node.flatMap(Bred::second).flatMap(this::find));
		}
		return tree;
	}

	/**
	 * Forgets the records of the bred mobs that are older than {@link #KEPT_DAYS} days and not in the tree of a line.
	 */
	public void prune(long day) {
		java.util.Set<UUID> kept = new java.util.HashSet<>();
		for (Member member : members) {
			tree(member.id()).forEach(node -> node.ifPresent(found -> kept.add(found.id())));
		}
		if (bred.removeIf(one -> day - one.day() > KEPT_DAYS && !kept.contains(one.id()))) {
			setDirty();
		}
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
