package io.github.stivengjekaj.originofspawns.fossil;

import java.util.ArrayList;
import java.util.List;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * The fossils that a player found, for the Fossils chapter of the notebook. A fossil counts one time for each player:
 * the same entry of the record that the player picks up again adds nothing.
 */
public final class FoundFossils {
	public static final AttachmentType<List<FossilData>> FOUND = AttachmentRegistry.create(OriginOfSpawns.id("found_fossils"),
			builder -> builder.persistent(FossilData.CODEC.listOf()).copyOnDeath());

	private FoundFossils() {
	}

	public static void register() {
	}

	public static List<FossilData> of(ServerPlayer player) {
		return player.getAttachedOrElse(FOUND, List.of());
	}

	/**
	 * Returns the fossil as the record keeps it: with no lost state and no sequenced mark.
	 */
	private static FossilData key(FossilData data) {
		return new FossilData(data.species(), data.place(), data.day(), data.kind(), data.genes(), data.family(), data.beak(),
				data.color(), false, false);
	}

	/**
	 * Notes the fossil in the hands or the inventory of the player. A new fossil goes in the list, with a message for
	 * the first fossil of a species and for a lost fossil. A fossil that a sequencer read keeps that mark.
	 *
	 * @return true if the fossil is new to the player
	 */
	public static boolean pickUp(ServerPlayer player, ItemStack stack) {
		FossilData data = stack.get(ModComponents.FOSSIL);
		if (data == null) {
			return false;
		}
		List<FossilData> found = of(player);
		FossilData key = key(data);
		for (int i = 0; i < found.size(); i++) {
			if (key(found.get(i)).equals(key)) {
				if ((data.sequenced() && !found.get(i).sequenced()) || data.lost() != found.get(i).lost()) {
					List<FossilData> changed = new ArrayList<>(found);
					FossilData old = found.get(i);
					changed.set(i, new FossilData(key.species(), key.place(), key.day(), key.kind(), key.genes(), key.family(),
							key.beak(), key.color(), old.sequenced() || data.sequenced(), data.lost()));
					player.setAttached(FOUND, List.copyOf(changed));
				}
				return false;
			}
		}
		boolean newSpecies = found.stream().noneMatch(old -> old.species().equals(data.species())
				&& old.beak().equals(data.beak()));
		List<FossilData> added = new ArrayList<>(found);
		added.add(data);
		player.setAttached(FOUND, List.copyOf(added));
		if (newSpecies) {
			Component name = data.beak().isPresent() ? FossilItem.speciesName(data)
					: io.github.stivengjekaj.originofspawns.evolution.Extinction.plural(data.species());
			player.sendSystemMessage(Component.translatable("message.originofspawns.fossil.new_species", name), true);
		} else if (data.lost()) {
			player.sendSystemMessage(Component.translatable("message.originofspawns.fossil.lost",
					Component.translatable(data.family().translationKey())), true);
		}
		return true;
	}
}
