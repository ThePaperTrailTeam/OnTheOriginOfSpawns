package io.github.stivengjekaj.originofspawns.evolution;

import java.util.Optional;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/**
 * The pedigree of a bred mob: its parents, its generation, and its line.
 *
 * @param first the first parent
 * @param second the second parent
 * @param generation one more than the higher generation of the parents. A mob from the pool has generation 0
 * @param line the name of the line of the mob, if it has one
 * @param breeder the player that named the line
 */
public record Pedigree(Optional<UUID> first, Optional<UUID> second, int generation, Optional<String> line,
		Optional<UUID> breeder) {
	/** A name tag on a bred mob of this generation or more starts a line. */
	public static final int LINE_GENERATION = 2;

	public static final Codec<Pedigree> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			UUIDUtil.CODEC.optionalFieldOf("first").forGetter(Pedigree::first),
			UUIDUtil.CODEC.optionalFieldOf("second").forGetter(Pedigree::second),
			Codec.intRange(0, Integer.MAX_VALUE).fieldOf("generation").forGetter(Pedigree::generation),
			Codec.STRING.optionalFieldOf("line").forGetter(Pedigree::line),
			UUIDUtil.CODEC.optionalFieldOf("breeder").forGetter(Pedigree::breeder)
	).apply(instance, Pedigree::new));

	/**
	 * Returns the generation of the entity: the generation of its pedigree, or 0 for a mob from the pool.
	 */
	public static int generationOf(Entity entity) {
		Pedigree pedigree = entity == null ? null : entity.getAttached(ModAttachments.PEDIGREE);
		return pedigree == null ? 0 : pedigree.generation();
	}

	/**
	 * Gives a bred baby its pedigree. It takes the line of a parent with a line, the first parent first.
	 */
	public static void onBorn(Mob baby, ServerLevel level, UUID firstId, UUID secondId) {
		Entity first = level.getEntity(firstId);
		Entity second = level.getEntity(secondId);
		Pedigree from = lineParent(first, second);
		Pedigree pedigree = new Pedigree(Optional.of(firstId), Optional.of(secondId),
				Math.max(generationOf(first), generationOf(second)) + 1,
				from == null ? Optional.empty() : from.line(), from == null ? Optional.empty() : from.breeder());
		baby.setAttached(ModAttachments.PEDIGREE, pedigree);
		// The parents go in the records too, so that the tree shows a parent from the pool.
		BreedingLines lines = BreedingLines.get(level.getServer());
		for (Entity parent : new Entity[] {first, second}) {
			if (parent instanceof Mob mob && lines.find(mob.getUUID()).isEmpty()) {
				lines.record(mob, level);
			}
		}
	}

	private static Pedigree lineParent(Entity first, Entity second) {
		for (Entity parent : new Entity[] {first, second}) {
			Pedigree pedigree = parent == null ? null : parent.getAttached(ModAttachments.PEDIGREE);
			if (pedigree != null && pedigree.line().isPresent()) {
				return pedigree;
			}
		}
		return null;
	}

	/**
	 * Starts a line when a player names a bred mob of generation {@link #LINE_GENERATION} or more. A mob that is
	 * already in a line keeps its line.
	 *
	 * @return true if the name started a line
	 */
	public static boolean onNamed(Mob mob, Player player) {
		Pedigree pedigree = mob.getAttached(ModAttachments.PEDIGREE);
		if (pedigree == null || pedigree.generation() < LINE_GENERATION || pedigree.line().isPresent()
				|| mob.getCustomName() == null) {
			return false;
		}
		String name = mob.getCustomName().getString();
		mob.setAttached(ModAttachments.PEDIGREE, new Pedigree(pedigree.first(), pedigree.second(), pedigree.generation(),
				Optional.of(name), Optional.of(player.getUUID())));
		if (mob.level() instanceof ServerLevel level) {
			BreedingLines.get(level.getServer()).add(mob, level);
		}
		player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
				"message.originofspawns.pedigree.new_line", name));
		return true;
	}
}
