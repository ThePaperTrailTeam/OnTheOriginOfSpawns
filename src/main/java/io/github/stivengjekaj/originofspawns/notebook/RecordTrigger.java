package io.github.stivengjekaj.originofspawns.notebook;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * The trigger {@code originofspawns:record}. The mod fires it with the name of a record, for example
 * {@code natural_selection}, when the player gets that record.
 */
public class RecordTrigger extends SimpleCriterionTrigger<RecordTrigger.TriggerInstance> {
	@Override
	public Codec<TriggerInstance> codec() {
		return TriggerInstance.CODEC;
	}

	public void trigger(ServerPlayer player, String record) {
		trigger(player, instance -> instance.record().equals(record));
	}

	public record TriggerInstance(Optional<Holder<LootItemCondition>> player, String record)
			implements SimpleCriterionTrigger.SimpleInstance {
		public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				LootItemCondition.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
				Codec.STRING.fieldOf("record").forGetter(TriggerInstance::record)
		).apply(instance, TriggerInstance::new));
	}
}
