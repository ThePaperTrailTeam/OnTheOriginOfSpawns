package io.github.stivengjekaj.originofspawns.player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.definition.InheritedGene;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

/**
 * The effects of a player: its inherited gene at its tier, its classes, its perks, and its epigenetic buff. The
 * effects use the gene effect types of the mobs, so the same rules act on the player.
 */
public final class PlayerEffects {
	/**
	 * The start of the ids of the attribute modifiers of the player effects.
	 */
	private static final String PREFIX = "player/";

	private PlayerEffects() {
	}

	/**
	 * Returns the groups of effects of the player. An entry that the data packs no longer have is skipped.
	 */
	public static List<GeneEffects.Source> sources(Player player) {
		PlayerEvolution data = player.getAttached(ModAttachments.PLAYER);
		if (data == null) {
			return List.of();
		}
		RegistryAccess access = player.level().registryAccess();
		List<GeneEffects.Source> sources = new ArrayList<>();
		data.inherited.ifPresent(id -> {
			InheritedGene gene = access.lookupOrThrow(ModRegistries.INHERITED_GENE).getValue(id);
			if (gene != null) {
				sources.add(new GeneEffects.Source(PREFIX + "inherited", gene.tier(data.inheritedTier)));
			}
		});
		PlayerClasses.addSources(player, data, access, sources);
		PlayerPerks.addSources(player, data, access, sources);
		Epigenetics.addSources(player, data, sources);
		return sources;
	}

	public static Stream<GeneEffect> of(Player player) {
		return sources(player).stream().flatMap(source -> source.effects().stream());
	}

	/**
	 * Puts the attribute changes of the player effects on the player, and takes away the changes that no longer act.
	 * An {@code attribute_when} change acts only while its state is true.
	 */
	public static void refreshAttributes(Player player) {
		Map<Identifier, Change> wanted = new HashMap<>();
		for (GeneEffects.Source source : sources(player)) {
			for (int index = 0; index < source.effects().size(); index++) {
				Identifier id = GeneEffects.modifierId(source.source(), index);
				switch (source.effects().get(index)) {
					case GeneEffect.AttributeChange change ->
							wanted.put(id, new Change(change.attribute(), change.amount(), change.operation()));
					case GeneEffect.AttributeWhen when when GeneCombat.test(player, when.when()) ->
							wanted.put(id, new Change(when.attribute(), when.amount(), when.operation()));
					default -> {
					}
				}
			}
		}
		float healthBefore = player.getHealth();
		for (Holder<Attribute> attribute : net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE.asHolderIdMap()) {
			AttributeInstance instance = player.getAttribute(attribute);
			if (instance != null) {
				removeOld(instance, wanted);
			}
		}
		wanted.forEach((id, change) -> {
			AttributeInstance instance = player.getAttribute(change.attribute());
			if (instance == null) {
				return;
			}
			AttributeModifier modifier = instance.getModifier(id);
			if (modifier == null || modifier.amount() != change.amount() || modifier.operation() != change.operation()) {
				instance.removeModifier(id);
				instance.addTransientModifier(new AttributeModifier(id, change.amount(), change.operation()));
			}
		});
		if (player.getHealth() > player.getMaxHealth()) {
			player.setHealth(player.getMaxHealth());
		} else if (healthBefore != player.getHealth()) {
			player.setHealth(healthBefore);
		}
	}

	private static void removeOld(AttributeInstance instance, Map<Identifier, Change> wanted) {
		for (AttributeModifier modifier : List.copyOf(instance.getModifiers())) {
			Identifier id = modifier.id();
			if (id.getNamespace().equals(OriginOfSpawns.MOD_ID) && id.getPath().startsWith(PREFIX)
					&& (!wanted.containsKey(id) || !wanted.get(id).attribute().equals(instance.getAttribute()))) {
				instance.removeModifier(id);
			}
		}
	}

	private record Change(Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation) {
	}
}
