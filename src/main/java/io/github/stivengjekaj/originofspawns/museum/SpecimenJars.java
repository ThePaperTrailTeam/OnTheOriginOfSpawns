package io.github.stivengjekaj.originofspawns.museum;

import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.fossil.FossilPicker;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalEntityTypeTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

import org.jspecify.annotations.Nullable;

/**
 * The rules of the specimen jar: which mobs fit, how a mob goes in, and how it comes out.
 */
public final class SpecimenJars {
	/** A mob fits when its hit box is this many blocks wide and high, or less. */
	public static final float MAX_SIZE = 1.0F;

	private SpecimenJars() {
	}

	public static SpecimenData data(ItemStack stack) {
		return stack.getOrDefault(ModComponents.SPECIMEN, SpecimenData.EMPTY);
	}

	/**
	 * Puts the data in the stack. A jar with water or a mob stacks to 1, and its icon shows its contents.
	 */
	public static ItemStack with(ItemStack stack, SpecimenData data) {
		if (data.contents() == SpecimenData.Contents.EMPTY) {
			stack.remove(ModComponents.SPECIMEN);
			// Set the stack size of the item again. A remove would hide the size of the item and give 1.
			stack.set(DataComponents.MAX_STACK_SIZE, stack.getPrototype().getOrDefault(DataComponents.MAX_STACK_SIZE, 1));
			stack.remove(DataComponents.CUSTOM_MODEL_DATA);
		} else {
			stack.set(ModComponents.SPECIMEN, data);
			stack.set(DataComponents.MAX_STACK_SIZE, 1);
			stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(java.util.List.of(), java.util.List.of(),
					java.util.List.of(data.contents().getSerializedName()), java.util.List.of()));
		}
		return stack;
	}

	/**
	 * Returns true for a water mob: a mob that cannot breathe out of water, an axolotl, a tadpole, or a nautilus.
	 */
	public static boolean waterMob(Entity entity) {
		return entity instanceof net.minecraft.world.entity.animal.fish.WaterAnimal || entity instanceof Axolotl
				|| entity instanceof Tadpole || entity.getType() == EntityTypes.NAUTILUS;
	}

	/**
	 * Returns the reason that the mob does not fit the jar, or null when it fits. A baby counts with the size of its
	 * adult.
	 */
	public static @Nullable String noFit(LivingEntity mob, Player player, SpecimenData jar) {
		EntityType<?> type = mob.getType();
		if (type.getDimensions().width() > MAX_SIZE || type.getDimensions().height() > MAX_SIZE) {
			return "size";
		}
		if (type.builtInRegistryHolder().is(ConventionalEntityTypeTags.BOSSES) || mob instanceof Player) {
			return "boss";
		}
		if (mob instanceof Enemy && mob instanceof Mob hostile && hostile.getTarget() instanceof Player) {
			return "hostile";
		}
		if (mob instanceof OwnableEntity owned && owned.getOwnerReference() != null
				&& !owned.getOwnerReference().getUUID().equals(player.getUUID())) {
			return "owner";
		}
		if (waterMob(mob) != jar.water()) {
			return "water";
		}
		return null;
	}

	/**
	 * Puts the mob in the jar: the jar keeps its full data, the day, and the place, and the mob leaves the world. It
	 * does not die, so no pool counts it.
	 */
	public static SpecimenData catchMob(ServerLevel level, LivingEntity mob, SpecimenData jar) {
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
		mob.saveWithoutId(output);
		CarriedGenes genes = mob.getAttachedOrElse(ModAttachments.GENES, CarriedGenes.NONE);
		SpecimenData filled = new SpecimenData(jar.water(), Optional.of(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType())),
				output.buildResult(), genes, Evolution.today(level.getServer()), FossilPicker.place(level, mob.blockPosition()));
		mob.discard();
		return filled;
	}

	/**
	 * Lets the mob of the jar out at the place, with all its data. It is not a new spawn, so it keeps its genes.
	 *
	 * @return the mob, or null
	 */
	public static @Nullable Entity release(ServerLevel level, SpecimenData jar, BlockPos pos, float yaw) {
		if (jar.type().isEmpty()) {
			return null;
		}
		EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(jar.type().get());
		Entity entity = type == null ? null : type.create(level, EntitySpawnReason.BUCKET);
		if (entity == null) {
			return null;
		}
		entity.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), jar.entity()));
		entity.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0.0F);
		level.addFreshEntity(entity);
		return entity;
	}

	/**
	 * Returns the jar after its mob left: a jar of water for a water mob, else an empty jar.
	 */
	public static SpecimenData afterRelease(SpecimenData jar) {
		return jar.water() ? SpecimenData.WATER : SpecimenData.EMPTY;
	}
}
