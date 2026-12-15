package io.github.stivengjekaj.originofspawns.notebook;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import io.github.stivengjekaj.originofspawns.evolution.BreedingLines;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

/**
 * The Pedigree pages of the notebook: the named lines of the player, each with a tree of 3 generations.
 */
public record PedigreePages(List<Line> lines) {
	public static final PedigreePages NONE = new PedigreePages(List.of());

	/**
	 * One mob of a tree.
	 *
	 * @param generation the generation, or 0 for a mob from the pool
	 */
	public record Node(Identifier species, int generation, List<Identifier> genes, boolean dead) {
		public static final StreamCodec<RegistryFriendlyByteBuf, Node> STREAM_CODEC = StreamCodec.composite(
				Identifier.STREAM_CODEC.cast(), Node::species,
				ByteBufCodecs.VAR_INT.cast(), Node::generation,
				Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()).cast(), Node::genes,
				ByteBufCodecs.BOOL.cast(), Node::dead,
				Node::new);
	}

	/**
	 * One line: its name, and the tree of its named mob: the mob, its 2 parents, and its 4 grandparents.
	 */
	public record Line(String name, Identifier species, int generation, List<Optional<Node>> tree,
			Optional<String> breeder) {
		public static final StreamCodec<RegistryFriendlyByteBuf, Line> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8.cast(), Line::name,
				Identifier.STREAM_CODEC.cast(), Line::species,
				ByteBufCodecs.VAR_INT.cast(), Line::generation,
				ByteBufCodecs.optional(Node.STREAM_CODEC).apply(ByteBufCodecs.list()), Line::tree,
				ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), Line::breeder,
				Line::new);
	}

	public static final StreamCodec<RegistryFriendlyByteBuf, PedigreePages> STREAM_CODEC = StreamCodec.composite(
			Line.STREAM_CODEC.apply(ByteBufCodecs.list()), PedigreePages::lines,
			PedigreePages::new);

	/**
	 * Returns the lines of the breeder, and then the lines of other breeders that a share gave. The named mob of a
	 * line is its member with the lowest generation.
	 */
	public static PedigreePages of(MinecraftServer server, UUID breeder, List<NotebookCopy.SharedLine> shared) {
		BreedingLines data = BreedingLines.get(server);
		List<Line> lines = new ArrayList<>();
		for (String name : data.lines(breeder)) {
			line(data, breeder, name, Optional.empty()).ifPresent(lines::add);
		}
		shared.stream().filter(one -> !one.breeder().equals(breeder))
				.sorted(Comparator.comparing(NotebookCopy.SharedLine::breederName).thenComparing(NotebookCopy.SharedLine::name))
				.forEach(one -> line(data, one.breeder(), one.name(), Optional.of(one.breederName())).ifPresent(lines::add));
		return new PedigreePages(lines);
	}

	private static Optional<Line> line(BreedingLines data, UUID breeder, String name, Optional<String> breederName) {
		return data.line(breeder, name).stream()
				.min(Comparator.comparingInt(BreedingLines.Member::generation).thenComparingLong(BreedingLines.Member::day))
				.map(member -> new Line(name, member.species(), member.generation(), data.tree(member.id()).stream()
						.map(node -> node.map(found -> new Node(found.species(), found.generation(), found.genes(), found.dead())))
						.toList(), breederName));
	}
}
