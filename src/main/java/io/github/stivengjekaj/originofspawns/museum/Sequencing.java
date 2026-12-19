package io.github.stivengjekaj.originofspawns.museum;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.FeatherColor;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.galapagos.Voyage;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.notebook.Discovery;
import io.github.stivengjekaj.originofspawns.notebook.Knowledge;
import io.github.stivengjekaj.originofspawns.notebook.Records;
import io.github.stivengjekaj.originofspawns.player.PlayerKnowledge;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModEntities;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * What the sequencer reads from an item: the species and the genes of a fossil, of the mob in a jar, or of a mob drop.
 */
public final class Sequencing {
	/**
	 * One read: the species, the genes, and the place of the mob. A drop has no place, and its read takes the place of
	 * the player. A finch has a beak and a feather color, and no genes.
	 */
	public record Read(Identifier species, CarriedGenes genes, Optional<String> place, Optional<Beak> beak,
			Optional<FeatherColor> color) {
		public static final Codec<Read> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("species").forGetter(Read::species),
				CarriedGenes.CODEC.fieldOf("genes").forGetter(Read::genes),
				Codec.STRING.optionalFieldOf("place").forGetter(Read::place),
				Beak.CODEC.optionalFieldOf("beak").forGetter(Read::beak),
				FeatherColor.CODEC.optionalFieldOf("color").forGetter(Read::color)).apply(instance, Read::new));
	}

	private Sequencing() {
	}

	/**
	 * Returns the read of the item, or empty for an item with no genes.
	 */
	public static Optional<Read> read(ItemStack stack) {
		FossilData fossil = stack.get(ModComponents.FOSSIL);
		if (stack.is(ModItems.FOSSIL) && fossil != null) {
			return Optional.of(new Read(fossil.species(), new CarriedGenes(fossil.genes(), fossil.family(),
					java.util.List.of()), Optional.of(fossil.place()), fossil.beak(), fossil.color()));
		}
		if (stack.is(ModItems.SPECIMEN_JAR)) {
			SpecimenData jar = SpecimenJars.data(stack);
			if (!jar.hasMob()) {
				return Optional.empty();
			}
			boolean finch = BuiltInRegistries.ENTITY_TYPE.getKey(ModEntities.FINCH).equals(jar.type().get());
			return Optional.of(new Read(jar.type().get(), jar.genes(), Optional.of(jar.place()),
					finch ? jar.entity().read("Beak", Beak.CODEC) : Optional.empty(),
					finch ? jar.entity().read("Color", FeatherColor.CODEC) : Optional.empty()));
		}
		DropGenes.Carried carried = stack.get(ModComponents.DROP_GENES);
		return carried == null ? Optional.empty()
				: Optional.of(new Read(carried.species(), carried.genes(), Optional.empty(), Optional.empty(),
						Optional.empty()));
	}

	/**
	 * Returns true for an item that goes back to the Out slot after a read: a fossil or a jar. The sequencer uses up a
	 * mob drop.
	 */
	public static boolean keeps(ItemStack stack) {
		return stack.is(ModItems.FOSSIL) || stack.is(ModItems.SPECIMEN_JAR);
	}

	/**
	 * Returns the item after the read: a fossil gets the sequenced mark.
	 */
	public static ItemStack afterRead(ItemStack stack) {
		FossilData fossil = stack.get(ModComponents.FOSSIL);
		if (fossil != null && !fossil.sequenced()) {
			stack.set(ModComponents.FOSSIL, new FossilData(fossil.species(), fossil.place(), fossil.day(), fossil.kind(),
					fossil.genes(), fossil.family(), fossil.beak(), fossil.color(), true, fossil.lost()));
		}
		return stack;
	}

	/**
	 * Gives the read to the player, as blocks/sequencer.md says: what a sight of the mob gives (see
	 * {@link Discovery#watch}), and the genes of the mob as known. The player observes the species in the category of
	 * the place, gets Variation under Nature, and sees the family. An isle place counts as the category of the player. The action bar names the species and
	 * the family.
	 *
	 * <p>A finch has no family. Its read puts the beak on the plate of the player, and the action bar names the beak.
	 */
	public static void give(ServerPlayer player, Read read) {
		BiomeCategory category = read.place().flatMap(BiomeCategory::byName)
				.orElseGet(() -> BiomeCategory.of(player.level().getBiome(player.blockPosition())));
		Records.observe(player, read.species(), category);
		Records.grant(player, Records.VARIATION_UNDER_NATURE);
		// More than a sight: the read makes the genes of the mob known. The family stays at seen.
		PlayerKnowledge.learnGenes(player, read.genes().genes());
		if (read.beak().isPresent()) {
			Beak beak = read.beak().get();
			Voyage.see(player, beak, read.color().orElse(FeatherColor.BROWN));
			PlayerKnowledge.update(player);
			player.sendSystemMessage(Component.translatable("message.originofspawns.sequencer.done", species(read.species()),
					Component.translatable("beak.originofspawns." + beak.getSerializedName())), true);
			return;
		}
		String key = read.genes().family().translationKey();
		DiscoveredFamilies found = player.getAttachedOrElse(ModAttachments.DISCOVERED, DiscoveredFamilies.NONE);
		if (found.knowledge(key) == Knowledge.NONE) {
			player.setAttached(ModAttachments.DISCOVERED, found.withSeen(key));
		}
		PlayerKnowledge.update(player);
		player.sendSystemMessage(Component.translatable("message.originofspawns.sequencer.done", species(read.species()),
				Component.translatable(key)), true);
	}

	public static Component species(Identifier species) {
		return BuiltInRegistries.ENTITY_TYPE.getOptional(species).<Component>map(type -> type.getDescription())
				.orElse(Component.literal(species.toString()));
	}
}
