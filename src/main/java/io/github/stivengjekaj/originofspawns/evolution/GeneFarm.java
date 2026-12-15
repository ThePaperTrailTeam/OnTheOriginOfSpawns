package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.List;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * The gene effects of the farm animals: milk, drops, growth, panic, and the guard of the young.
 */
public final class GeneFarm {
	private GeneFarm() {
	}

	/**
	 * Registers the events of the farm genes.
	 */
	public static void register() {
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.MOB_CONVERSION.register(
				(previous, converted, params) -> {
					// The babies of a sulfur cube split take genes from the pool, unless the cube has a split heir gene.
					if (params.type() == net.minecraft.world.entity.ConversionType.SPLIT_ON_DEATH
							&& previous instanceof net.minecraft.world.entity.monster.cubemob.SulfurCube
							&& GeneEffects.of(previous).noneMatch(GeneEffect.SplitHeir.class::isInstance)) {
						return;
					}
					keepGenes(previous, converted);
				});
		net.fabricmc.fabric.api.loot.v3.LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> {
			// A parasite of a farm animal takes one item of its main drop, at a kill or a shear.
			if (context.getOptional(LootContextParams.THIS_ENTITY) instanceof Mob host && Parasites.takesMainDrop(host)
					&& (context.hasParameter(LootContextParams.DAMAGE_SOURCE) || context.hasParameter(LootContextParams.TOOL))) {
				long key = host.level().getGameTime();
				if (!Long.valueOf(key).equals(host.getAttached(ModAttachments.PARASITE_LOOT_TICK))) {
					host.setAttached(ModAttachments.PARASITE_LOOT_TICK, key);
					Parasites.takeMainDrop(host, drops);
				}
			}
			if (context.hasParameter(LootContextParams.DAMAGE_SOURCE)
					&& context.getOptional(LootContextParams.ATTACKING_ENTITY) instanceof Mob killer) {
				keepKillDrop(killer, drops);
				if (context.getOptional(LootContextParams.THIS_ENTITY) instanceof net.minecraft.world.entity.LivingEntity prey) {
					preyKilled(killer, prey, drops);
				}
				fetchKills(killer, context.getLevel(), drops);
			}
			if (context.getOptional(LootContextParams.THIS_ENTITY) instanceof Mob mob && mob.hasAttached(ModAttachments.GENES)) {
				// A loot table can hold other loot tables, and the event fires for each of them. The genes act one time.
				boolean death = context.hasParameter(LootContextParams.DAMAGE_SOURCE);
				if (!death && !context.hasParameter(LootContextParams.TOOL)) {
					giftDrops(mob, drops);
					return;
				}
				long key = mob.level().getGameTime() * 2L + (death ? 1L : 0L);
				Long last = mob.getAttached(ModAttachments.LOOT_TICK);
				if (last != null && last == key) {
					return;
				}
				mob.setAttached(ModAttachments.LOOT_TICK, key);
				if (death) {
					deathDrops(mob, context.getLevel(), drops);
				} else {
					shearDrops(mob, drops);
				}
			}
		});
	}

	/**
	 * Changes the death drops of the mob with its drop effects.
	 */
	public static void deathDrops(Mob mob, ServerLevel level, List<ItemStack> drops) {
		int fat = mob.getAttachedOrElse(ModAttachments.FATTENING, 0);
		if (fat > 0) {
			GeneEffects.of(mob).filter(GeneEffect.Fattening.class::isInstance).map(GeneEffect.Fattening.class::cast)
					.findFirst().ifPresent(fattening -> {
						ItemStack item = new ItemStack(fattening.item());
						drops.add((mob.isOnFire() ? smelted(level, item) : item).copyWithCount(Math.min(fat, fattening.max())));
					});
		}
		List<GeneEffect.Drops> effects = new ArrayList<>();
		GeneEffects.of(mob).filter(GeneEffect.Drops.class::isInstance).forEach(effect -> effects.add((GeneEffect.Drops) effect));
		for (GeneEffect.Drops effect : effects) {
			ItemStack item = new ItemStack(effect.item());
			ItemStack dropped = mob.isOnFire() ? smelted(level, item) : item;
			if (effect.count() > 0) {
				if (mob.getRandom().nextFloat() < effect.chance()) {
					drops.add(dropped.copyWithCount(effect.count()));
				}
			} else {
				int total = 0;
				for (ItemStack stack : drops) {
					if (ItemStack.isSameItem(stack, item) || ItemStack.isSameItem(stack, dropped)) {
						total += stack.getCount();
					}
				}
				int remove = Math.min(-effect.count(), total - 1);
				for (ItemStack stack : drops) {
					if (remove <= 0) {
						break;
					}
					if (ItemStack.isSameItem(stack, item) || ItemStack.isSameItem(stack, dropped)) {
						int taken = Math.min(remove, stack.getCount());
						stack.shrink(taken);
						remove -= taken;
					}
				}
				drops.removeIf(ItemStack::isEmpty);
			}
		}
	}

	/**
	 * Changes the items that the shears give with the shear drop effects of the mob: more or fewer of the first item. The
	 * shears still give at least one.
	 */
	public static void shearDrops(Mob mob, List<ItemStack> drops) {
		if (drops.isEmpty()) {
			return;
		}
		ItemStack first = drops.getFirst().copy();
		if (mob instanceof net.minecraft.world.entity.animal.sheep.Sheep sheep && mob.level() instanceof ServerLevel level) {
			int second = GeneEffects.of(mob).filter(GeneEffect.ShearSecondColor.class::isInstance)
					.mapToInt(effect -> ((GeneEffect.ShearSecondColor) effect).count()).sum();
			if (second > 0) {
				drops.add(new ItemStack(net.minecraft.world.item.Items.WOOL.pick(secondColor(sheep, level)), second));
			}
		}
		int change = 0;
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.ShearDrops shear && (shear.chance() >= 1.0F || mob.getRandom().nextFloat() < shear.chance())) {
				change += shear.count();
			}
		}
		if (change > 0) {
			drops.add(first.copyWithCount(change));
		} else if (change < 0) {
			int total = drops.stream().filter(stack -> ItemStack.isSameItemSameComponents(stack, first)).mapToInt(ItemStack::getCount).sum();
			int remove = Math.min(-change, total - 1);
			for (ItemStack stack : drops) {
				if (remove <= 0) {
					break;
				}
				if (ItemStack.isSameItemSameComponents(stack, first)) {
					int taken = Math.min(remove, stack.getCount());
					stack.shrink(taken);
					remove -= taken;
				}
			}
			drops.removeIf(ItemStack::isEmpty);
		}
	}

	/**
	 * Returns the item that a furnace makes from the item, or the item if no furnace recipe takes it.
	 */
	static ItemStack smelted(ServerLevel level, ItemStack item) {
		SingleRecipeInput input = new SingleRecipeInput(item);
		return level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, level)
				.map(recipe -> recipe.value().assemble(input)).filter(result -> !result.isEmpty()).orElse(item);
	}

	/**
	 * Returns true if the milk cooldown of the mob stops a milking now.
	 */
	public static boolean milkBlocked(Mob mob) {
		double seconds = GeneEffects.of(mob).filter(GeneEffect.MilkCooldown.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.MilkCooldown) effect).seconds()).max().orElse(0.0);
		Long last = mob.getAttached(ModAttachments.MILKED_AT);
		return seconds > 0.0 && last != null && mob.level().getGameTime() - last < seconds * 20.0;
	}

	/**
	 * Changes the milk bucket or the stew that a player gets from the mob, before the game puts it in the hand. The
	 * milk effect goes on the item. With the extra milk chance, a second empty container of the stack also fills, and the
	 * player gets a second filled item.
	 *
	 * @param empty the stack of empty containers in the hand. The game takes one of them after this call
	 * @param filled the filled item
	 * @return the filled item, with the milk effect
	 */
	public static ItemStack milk(Mob mob, Player player, ItemStack empty, ItemStack filled) {
		if (!mob.hasAttached(ModAttachments.GENES)) {
			return filled;
		}
		mob.setAttached(ModAttachments.MILKED_AT, mob.level().getGameTime());
		List<GeneEffect.MilkEffect> milkEffects = new ArrayList<>();
		GeneEffects.of(mob).filter(GeneEffect.MilkEffect.class::isInstance)
				.forEach(effect -> milkEffects.add((GeneEffect.MilkEffect) effect));
		ItemStack result = milkEffects.isEmpty() ? filled : withEffects(filled, milkEffects);
		double chance = GeneEffects.of(mob).filter(GeneEffect.ExtraMilk.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.ExtraMilk) effect).chance()).max().orElse(0.0);
		boolean creative = player.hasInfiniteMaterials();
		if (chance > 0.0 && (creative || empty.getCount() >= 2) && mob.getRandom().nextDouble() < chance) {
			if (!creative) {
				empty.shrink(1);
			}
			ItemStack second = result.copy();
			if (!player.getInventory().add(second)) {
				player.drop(second, false, net.minecraft.util.Prediction.SERVER_ONLY);
			}
		}
		return result;
	}

	/**
	 * Returns a copy of the item that also gives the effects when a player eats or drinks it. The vanilla effects of the
	 * item come first, so the milk first removes all effects.
	 */
	public static ItemStack withEffects(ItemStack item, List<GeneEffect.MilkEffect> effects) {
		Consumable consumable = item.get(DataComponents.CONSUMABLE);
		if (consumable == null) {
			return item;
		}
		List<MobEffectInstance> instances = new ArrayList<>();
		for (GeneEffect.MilkEffect effect : effects) {
			instances.add(new MobEffectInstance(effect.effect(), Math.round(effect.seconds() * 20.0F), effect.amplifier()));
		}
		List<ConsumeEffect> consumeEffects = new ArrayList<>(consumable.onConsumeEffects());
		consumeEffects.add(new ApplyStatusEffectsConsumeEffect(instances));
		ItemStack copy = item.copy();
		copy.set(DataComponents.CONSUMABLE, new Consumable(consumable.consumeSeconds(), consumable.animation(),
				consumable.sound(), consumable.hasConsumeParticles(), consumeEffects));
		return copy;
	}

	/**
	 * Runs the farm effects that act each tick.
	 */
	public static void tick(Mob mob, ServerLevel level) {
		if (mob instanceof net.minecraft.world.entity.animal.armadillo.Armadillo armadillo) {
			armadilloTick(armadillo, level);
		}
		if (mob instanceof net.minecraft.world.entity.animal.sniffer.Sniffer sniffer) {
			scaleDigWait(sniffer);
		}
		if (mob instanceof net.minecraft.world.entity.animal.frog.Frog frog && mob.hasAttached(ModAttachments.EGG_PARENTS)
				&& !frog.getBrain().hasMemoryValue(net.minecraft.world.entity.ai.memory.MemoryModuleType.IS_PREGNANT)) {
			onFrogspawnLaid(frog, level);
		}
		if (mob instanceof net.minecraft.world.entity.animal.axolotl.Axolotl axolotl && axolotl.isPlayingDead()) {
			mob.setAttached(ModAttachments.PLAYED_DEAD_AT, level.getGameTime());
		}
		if (mob.tickCount % 10 == 0 && mob.hasAttached(ModAttachments.GENES)) {
			ownerTick(mob, level);
		}
		if (mob.tickCount % 10 == 0 && mob instanceof net.minecraft.world.entity.animal.fox.Fox fox) {
			for (GeneEffect effect : GeneEffects.of(mob).toList()) {
				if (effect instanceof GeneEffect.LightSleep light) {
					lightSleep(fox, level, light);
				} else if (effect instanceof GeneEffect.DenCache) {
					denCache(fox, level, level.getOverworldClockTime());
				}
			}
		}
		if (mob.tickCount % 10 == 0) {
			GeneEffects.of(mob).filter(GeneEffect.StealDrops.class::isInstance).map(GeneEffect.StealDrops.class::cast)
					.max(java.util.Comparator.comparingDouble(GeneEffect.StealDrops::radius))
					.ifPresent(steal -> stealDrops(mob, level, steal));
		}
		if (mob.tickCount % 10 == 0 && mob.getAttachedOrElse(ModAttachments.FETCHING, false)) {
			fetchTick(mob, level);
		}
		if (mob.tickCount % 5 == 0) {
			GeneEffects.of(mob).filter(GeneEffect.DigIn.class::isInstance).map(GeneEffect.DigIn.class::cast).findFirst()
					.ifPresent(dig -> digIn(mob, level, dig));
		}
		if (mob.tickCount % 20 == 0 && mob instanceof net.minecraft.world.entity.monster.cubemob.SulfurCube cube) {
			sulfurTick(cube, level);
		}
		if (mob.tickCount % 20 == 0) {
			GeneEffects.of(mob).filter(GeneEffect.ChargeSwimmers.class::isInstance).map(GeneEffect.ChargeSwimmers.class::cast)
					.max(java.util.Comparator.comparingDouble(GeneEffect.ChargeSwimmers::radius))
					.ifPresent(charge -> chargeSwimmers(mob, level, charge));
		}
		if (mob.tickCount % 20 == 0) {
			Founders.everySecond(mob, level);
			GeneVillager.everySecond(mob, level);
			GeneTrader.everySecond(mob, level);
			GeneWild.everySecond(mob, level);
			GeneBoss.everySecond(mob, level);
			for (GeneEffect effect : GeneEffects.of(mob).toList()) {
				if (effect instanceof GeneEffect.RiderEffect rider && GeneCombat.test(mob, rider.when())) {
					for (net.minecraft.world.entity.Entity passenger : mob.getPassengers()) {
						if (passenger instanceof Player player) {
							player.addEffect(new MobEffectInstance(rider.effect(), Math.round(rider.seconds() * 20.0F)), mob);
						}
					}
				} else if (effect instanceof GeneEffect.BugLick lick) {
					bugLick(mob, level, lick);
				} else if (effect instanceof GeneEffect.MobAura aura && mob.tickCount % (20 * aura.intervalSeconds()) == 0
						&& GeneCombat.test(mob, aura.when())) {
					mobAura(mob, level, aura);
				} else if (effect instanceof GeneEffect.HealAura aura && mob.tickCount % Math.max(20,
						Math.round(aura.intervalSeconds() * 20.0F)) == 0 && GeneCombat.test(mob, aura.when())) {
					GeneVillager.healAura(mob, level, aura);
				}
			}
		}
		if (mob.tickCount % 10 == 0) {
			for (GeneEffect effect : GeneEffects.of(mob).toList()) {
				switch (effect) {
					case GeneEffect.Shove shove -> shove(mob, level, shove);
					case GeneEffect.MossSpread moss -> mossSpread(mob, level, moss);
					case GeneEffect.ScentFind scent when mob.tickCount % 40 == 0 -> scentFind(mob, level, scent);
					default -> {
					}
				}
			}
		}
		if (mob.tickCount % 60 == 0) {
			GeneEffects.of(mob).filter(GeneEffect.CroakLure.class::isInstance).map(GeneEffect.CroakLure.class::cast)
					.max(java.util.Comparator.comparingDouble(GeneEffect.CroakLure::radius))
					.ifPresent(lure -> croakLure(mob, level, lure));
		}
		if (mob.tickCount % 20 == 0) {
			GeneEffects.of(mob).filter(GeneEffect.WaterGraze.class::isInstance).map(GeneEffect.WaterGraze.class::cast)
					.findFirst().ifPresent(graze -> waterGraze(mob, level, graze));
		}
		if (mob.tickCount % 20 == 0) {
			GeneEffects.of(mob).filter(GeneEffect.Conspicuous.class::isInstance).map(GeneEffect.Conspicuous.class::cast)
					.forEach(conspicuous -> conspicuous(mob, level, conspicuous));
		}
		if (mob.tickCount % 10 == 0) {
			GeneEffects.of(mob).filter(GeneEffect.Scare.class::isInstance).map(GeneEffect.Scare.class::cast)
					.forEach(scare -> scare(mob, level, scare));
		}
		if (mob.tickCount % 20 == 0 && mob instanceof net.minecraft.world.entity.animal.camel.Camel camel) {
			GeneEffects.of(mob).filter(GeneEffect.SitRate.class::isInstance).map(GeneEffect.SitRate.class::cast).findFirst()
					.ifPresent(rate -> GeneBehaviors.extraSit(camel, rate, mob.getRandom().nextDouble()));
		}
		GeneEffects.of(mob).filter(GeneEffect.Acceleration.class::isInstance).map(GeneEffect.Acceleration.class::cast)
				.max(java.util.Comparator.comparingDouble(GeneEffect.Acceleration::seconds))
				.ifPresent(acceleration -> accelerate(mob, acceleration));
		if (mob.tickCount % 40 == 0) {
			GeneEffects.of(mob).filter(GeneEffect.Homing.class::isInstance).map(GeneEffect.Homing.class::cast).findFirst()
					.ifPresent(homing -> home(mob, homing));
		}
		if (mob.tickCount % 20 == 0) {
			updateBarding(mob);
		}
		if (mob.tickCount % 5 == 0 && mob.getControllingPassenger() instanceof Player) {
			GeneEffects.of(mob).filter(GeneEffect.RamPath.class::isInstance).map(GeneEffect.RamPath.class::cast).findFirst()
					.ifPresent(ram -> ramPath(mob, level, ram, mob.getDeltaMovement()));
		}
		if (mob.tickCount % 10 == 0) {
			for (GeneEffect effect : GeneEffects.of(mob).toList()) {
				if (effect instanceof GeneEffect.AlarmCall alarm) {
					alarmCall(mob, level, alarm);
				} else if (effect instanceof GeneEffect.DawnCall dawn) {
					dawnCall(mob, level, dawn, level.getOverworldClockTime());
				}
			}
		}
		if (mob.tickCount % 20 == 0 && !mob.isBaby()) {
			GeneEffects.of(mob).filter(GeneEffect.Roost.class::isInstance).map(GeneEffect.Roost.class::cast).findFirst()
					.ifPresent(roost -> roost(mob, level, roost, GeneCombat.test(mob, GeneEffect.When.NIGHT)));
		}
		if (mob.tickCount % 20 == 0 && !mob.isBaby()) {
			GeneEffects.of(mob).filter(GeneEffect.TimedDrop.class::isInstance).map(GeneEffect.TimedDrop.class::cast)
					.filter(drop -> GeneCombat.test(mob, drop.when())).min(java.util.Comparator.comparingDouble(GeneEffect.TimedDrop::intervalSeconds))
					.ifPresent(drop -> timedDrop(mob, level, drop));
		}
		if (mob.tickCount % 10 == 0) {
			for (GeneEffect effect : GeneEffects.of(mob).toList()) {
				if (effect instanceof GeneEffect.Glean glean) {
					glean(mob, level, glean);
				} else if (effect instanceof GeneEffect.TrampleFarmland) {
					trample(mob, level);
				}
			}
		}
		if (mob.tickCount % 20 == 0 && !mob.isBaby()) {
			GeneEffects.of(mob).filter(GeneEffect.DigUp.class::isInstance).map(GeneEffect.DigUp.class::cast)
					.min(java.util.Comparator.comparingDouble(GeneEffect.DigUp::intervalSeconds))
					.ifPresent(dig -> digUp(mob, level, dig, false));
		}
		if (mob.hasAttached(ModAttachments.PANIC_JUMP)) {
			panicJump(mob);
		}
		if (mob.tickCount % 10 == 0) {
			GeneEffects.of(mob).filter(GeneEffect.TemptCall.class::isInstance).map(GeneEffect.TemptCall.class::cast)
					.findFirst().ifPresent(call -> temptCall(mob, level, call));
		}
		if (mob.getRemainingFireTicks() > 0) {
			GeneEffects.of(mob).filter(GeneEffect.BurnLimit.class::isInstance)
					.mapToInt(effect -> Math.round(((GeneEffect.BurnLimit) effect).seconds() * 20.0F)).min()
					.ifPresent(limit -> {
						if (mob.getRemainingFireTicks() > limit) {
							mob.setRemainingFireTicks(limit);
						}
					});
		}
		if (mob.tickCount % 10 == 0 && !mob.isBaby()) {
			GeneEffects.of(mob).filter(GeneEffect.GuardYoung.class::isInstance).map(GeneEffect.GuardYoung.class::cast)
					.findFirst().ifPresent(guard -> guardYoung(mob, level, guard));
		}
		if (mob.tickCount % 20 == 0 && !mob.isBaby()) {
			GeneEffects.of(mob).filter(GeneEffect.GrowthAura.class::isInstance).map(GeneEffect.GrowthAura.class::cast)
					.max(java.util.Comparator.comparingDouble(GeneEffect.GrowthAura::multiplier))
					.ifPresent(aura -> growthAura(mob, level, aura));
			GeneEffects.of(mob).filter(GeneEffect.CropGrowth.class::isInstance).map(GeneEffect.CropGrowth.class::cast)
					.filter(growth -> GeneCombat.test(mob, growth.when()))
					.forEach(growth -> io.github.stivengjekaj.originofspawns.player.PlayerActivities.growCrops(
							mob.blockPosition(), level, growth));
		}
	}

	/**
	 * Makes the babies of the same species in the radius of the aura grow faster for one second.
	 */
	public static void growthAura(Mob mob, ServerLevel level, GeneEffect.GrowthAura aura) {
		long second = level.getGameTime() / 20L;
		net.minecraft.world.phys.Vec3 center = mob.position();
		if (aura.atWorkstation()) {
			var jobSite = net.minecraft.world.entity.ai.memory.MemoryModuleType.JOB_SITE;
			if (!mob.getBrain().hasMemoryValue(jobSite)) {
				return;
			}
			var site = mob.getBrain().getMemory(jobSite);
			if (site.isEmpty() || site.get().dimension() != level.dimension()) {
				return;
			}
			center = net.minecraft.world.phys.Vec3.atCenterOf(site.get().pos());
		}
		net.minecraft.world.phys.Vec3 from = center;
		for (net.minecraft.world.entity.AgeableMob baby : level.getEntitiesOfClass(net.minecraft.world.entity.AgeableMob.class,
				new net.minecraft.world.phys.AABB(center, center).inflate(aura.radius()),
				other -> (aura.allAnimals() ? other instanceof net.minecraft.world.entity.animal.Animal
						: other.getType() == mob.getType()) && other.getAge() < 0
						&& other.position().distanceTo(from) <= aura.radius())) {
			Long last = baby.getAttached(ModAttachments.GROWTH_AURA_AT);
			if (last != null && last == second) {
				continue;
			}
			baby.setAttached(ModAttachments.GROWTH_AURA_AT, second);
			baby.setAge(Math.min(0, baby.getAge() + Math.round(20.0F * (aura.multiplier() - 1.0F))));
		}
	}

	/**
	 * Makes a bred baby start younger, by the calf growth of its parents. The game calls it before the baby joins the
	 * world.
	 */
	public static void onBred(Mob first, Mob second, net.minecraft.world.entity.AgeableMob baby) {
		if (baby instanceof net.minecraft.world.entity.animal.sheep.Sheep lamb) {
			// The second color is the natural color of the parent whose color the lamb does not have.
			net.minecraft.world.item.DyeColor a = naturalColor(first);
			net.minecraft.world.item.DyeColor b = naturalColor(second);
			lamb.setAttached(ModAttachments.SECOND_COLOR, a == lamb.getColor() ? b : a);
		}
		double multiplier = growthMultiplier(java.util.stream.Stream.of(first, second).flatMap(GeneEffects::of).toList());
		if (multiplier != 1.0 && baby.getAge() < 0) {
			baby.setAge((int) Math.round(baby.getAge() / multiplier));
		}
	}

	/**
	 * Returns the calf growth multiplier of the effects of the parents: the largest one over 1, else the smallest one.
	 */
	public static double growthMultiplier(List<GeneEffect> effects) {
		double[] values = effects.stream().filter(GeneEffect.CalfGrowth.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.CalfGrowth) effect).multiplier()).toArray();
		double max = java.util.Arrays.stream(values).max().orElse(1.0);
		return max > 1.0 ? max : java.util.Arrays.stream(values).min().orElse(1.0);
	}

	/**
	 * Returns the growth from food for a baby, with its calf growth.
	 *
	 * @param seconds the growth in seconds that the food gives in vanilla
	 */
	public static int foodGrowth(net.minecraft.world.entity.AgeableMob baby, int seconds) {
		double multiplier = GeneEffects.of(baby).filter(GeneEffect.CalfGrowth.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.CalfGrowth) effect).foodMultiplier()).max().orElse(1.0);
		return (int) Math.round(seconds * multiplier);
	}

	/**
	 * A vanilla mob panics while its last hurt is this many ticks old or less.
	 */
	public static final int PANIC_TICKS = 40;
	private static final Identifier PANIC_SPEED = Identifier.fromNamespaceAndPath("originofspawns", "panic_call");

	/**
	 * Changes the answer of the panic goal of a mob: a mob with a longer panic time panics longer after a hurt, and a mob
	 * that a panic call reached panics until the call ends.
	 *
	 * @param panics the answer of the vanilla goal
	 */
	public static boolean shouldPanic(net.minecraft.world.entity.PathfinderMob mob, boolean panics) {
		long time = mob.level().getGameTime();
		Long until = mob.getAttached(ModAttachments.PANIC_UNTIL);
		if (until != null && time >= until) {
			mob.removeAttached(ModAttachments.PANIC_UNTIL);
			var speed = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
			if (speed != null) {
				speed.removeModifier(PANIC_SPEED);
			}
			until = null;
		}
		if (panics && calmNearTempter(mob)) {
			return false;
		}
		if (panics) {
			Long previous = mob.getAttached(ModAttachments.PANIC_AT);
			if (previous == null || time - previous > PANIC_TICKS) {
				rollPanicJump(mob);
			}
			mob.setAttached(ModAttachments.PANIC_AT, time);
			return true;
		}
		if (until != null) {
			return true;
		}
		Long at = mob.getAttached(ModAttachments.PANIC_AT);
		if (at == null || !mob.hasAttached(ModAttachments.GENES)) {
			return false;
		}
		double multiplier = GeneEffects.of(mob).filter(GeneEffect.PanicTime.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.PanicTime) effect).multiplier()).max().orElse(1.0);
		return time - at <= PANIC_TICKS * multiplier;
	}

	/**
	 * Runs the panic call of a mob that something hurt.
	 */
	public static void onHurt(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.damagesource.DamageSource source) {
		if (entity instanceof Mob mob && source.is(net.minecraft.world.damagesource.DamageTypes.DROWN)
				&& mob.level() instanceof ServerLevel feverLevel) {
			GeneEffects.of(mob).filter(GeneEffect.FeverRun.class::isInstance).map(GeneEffect.FeverRun.class::cast)
					.findFirst().ifPresent(fever -> feverRun(mob, feverLevel, fever));
		}
		if (source.getEntity() instanceof Mob attacker && !(entity instanceof Player)
				&& entity.level() instanceof ServerLevel huntLevel) {
			GeneEffects.of(attacker).filter(GeneEffect.PackHunt.class::isInstance).map(GeneEffect.PackHunt.class::cast)
					.findFirst().ifPresent(pack -> packHunt(attacker, huntLevel, entity, pack));
		}
		if (entity instanceof Player player && source.getEntity() instanceof Mob attacker
				&& player.level() instanceof ServerLevel guardLevel) {
			guardPlayer(player, guardLevel, attacker);
		}
		if (entity instanceof Mob mob && mob.isInWater()) {
			GeneEffects.of(mob).filter(GeneEffect.DiveOnHurt.class::isInstance).map(GeneEffect.DiveOnHurt.class::cast)
					.findFirst().ifPresent(dive -> diveOnHurt(mob, dive));
		}
		if (entity.getVehicle() instanceof Mob mount && source.getEntity() instanceof Mob attacker && attacker != mount
				&& mount.level() instanceof ServerLevel mountLevel) {
			GeneEffects.of(mount).filter(GeneEffect.RiderGuard.class::isInstance).map(GeneEffect.RiderGuard.class::cast)
					.findFirst().ifPresent(guard -> {
						attacker.hurtServer(mountLevel, mountLevel.damageSources().mobAttack(mount), guard.damage());
						net.minecraft.world.phys.Vec3 away = attacker.position().subtract(mount.position()).multiply(1.0, 0.0, 1.0);
						if (away.lengthSqr() > 1.0E-6) {
							attacker.setDeltaMovement(attacker.getDeltaMovement().add(away.normalize().scale(guard.push())).add(0.0, 0.2, 0.0));
							attacker.needsSync = true;
						}
					});
		}
		if (entity instanceof Mob hurt && hurt.hasAttached(ModAttachments.GENES)) {
			hurt.setAttached(ModAttachments.HURT_AT, hurt.level().getGameTime());
		}
		if (!(entity instanceof Mob mob) || !(mob.level() instanceof ServerLevel level) || !mob.hasAttached(ModAttachments.GENES)) {
			return;
		}
		if (GeneEffects.of(mob).anyMatch(effect -> effect instanceof GeneEffect.SpeedAfter speed && speed.action() == GeneEffect.Action.HURT
				|| effect instanceof GeneEffect.AttributeAfter attribute && attribute.action() == GeneEffect.Action.HURT
				|| effect instanceof GeneEffect.SelfEffectAfter self && self.action() == GeneEffect.Action.HURT)) {
			GeneBehaviors.selfEffectAfter(mob, GeneEffect.Action.HURT);
		}
		GeneEffects.of(mob).filter(GeneEffect.PanicCall.class::isInstance).map(GeneEffect.PanicCall.class::cast)
				.findFirst().ifPresent(call -> panicCall(mob, level, call));
		if (source.getEntity() instanceof net.minecraft.world.entity.LivingEntity attacker && source.getDirectEntity() == attacker) {
			for (GeneEffect effect : GeneEffects.of(mob).toList()) {
				if (effect instanceof GeneEffect.PeckBack peck && peck.attackers().contains(attacker.getType().builtInRegistryHolder())
						&& mob.getRandom().nextFloat() < peck.chance()) {
					attacker.hurtServer(level, level.damageSources().mobAttack(mob), peck.damage());
				}
			}
		}
		GeneEffects.of(mob).filter(GeneEffect.FleeFlight.class::isInstance).map(GeneEffect.FleeFlight.class::cast)
				.max(java.util.Comparator.comparingDouble(GeneEffect.FleeFlight::blocks))
				.ifPresent(flight -> fleeFlight(mob, flight, source.getEntity()));
	}

	static void panicCall(Mob mob, ServerLevel level, GeneEffect.PanicCall call) {
		long until = level.getGameTime() + Math.round(call.seconds() * 20.0F);
		for (net.minecraft.world.entity.PathfinderMob other : level.getEntitiesOfClass(net.minecraft.world.entity.PathfinderMob.class,
				mob.getBoundingBox().inflate(call.radius()), other -> other.getType() == mob.getType()
						&& other.distanceTo(mob) <= call.radius() && !NeutralMobs.isTame(other))) {
			other.setAttached(ModAttachments.PANIC_UNTIL, until);
			var speed = other.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
			if (speed != null && call.speed() > 0.0F) {
				speed.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(PANIC_SPEED,
						call.speed(), net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
			}
		}
	}

	/**
	 * The distance in which a guard hits the hostile mob that it charges.
	 */
	public static final double GUARD_REACH = 2.5;

	/**
	 * Looks for a hostile mob near a baby of the same species, and charges it. In reach, it hits the hostile mob and
	 * pushes it away, and its cooldown starts.
	 */
	public static void guardYoung(Mob mob, ServerLevel level, GeneEffect.GuardYoung guard) {
		long time = level.getGameTime();
		Long last = mob.getAttached(ModAttachments.GUARD_AT);
		if (last != null && time - last < guard.cooldownSeconds() * 20.0F) {
			return;
		}
		Mob threat = null;
		double best = Double.MAX_VALUE;
		for (net.minecraft.world.entity.AgeableMob baby : level.getEntitiesOfClass(net.minecraft.world.entity.AgeableMob.class,
				mob.getBoundingBox().inflate(guard.range()), other -> other.getType() == mob.getType() && other.isBaby())) {
			for (Mob enemy : level.getEntitiesOfClass(Mob.class, baby.getBoundingBox().inflate(guard.radius()),
					other -> other instanceof net.minecraft.world.entity.monster.Enemy && other.isAlive()
							&& other.distanceTo(baby) <= guard.radius())) {
				double distance = enemy.distanceToSqr(mob);
				if (distance < best) {
					best = distance;
					threat = enemy;
				}
			}
		}
		if (threat == null) {
			return;
		}
		if (mob.distanceTo(threat) <= GUARD_REACH) {
			threat.hurtServer(level, level.damageSources().mobAttack(mob), guard.damage());
			net.minecraft.world.phys.Vec3 away = threat.position().subtract(mob.position()).multiply(1.0, 0.0, 1.0);
			if (away.lengthSqr() > 1.0E-6) {
				threat.setDeltaMovement(threat.getDeltaMovement().add(away.normalize().scale(0.8)).add(0.0, 0.3, 0.0));
				threat.needsSync = true;
			}
			mob.setAttached(ModAttachments.GUARD_AT, time);
		} else if (mob instanceof net.minecraft.world.entity.PathfinderMob walker && !mob.isNoAi()) {
			walker.getNavigation().moveTo(threat, 1.6);
		}
	}

	/**
	 * A mob that converts into a species that carries all its genes keeps them, for example a sheared mooshroom that
	 * becomes a cow. It also keeps its pedigree. A mob with a gene that the new species cannot carry keeps nothing: the
	 * new mob gets its genes as a new mob does.
	 */
	public static void keepGenes(Mob previous, Mob converted) {
		CarriedGenes old = previous.getAttached(ModAttachments.GENES);
		if (old == null || !(converted.level() instanceof ServerLevel level)) {
			return;
		}
		var registry = level.registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE);
		boolean all = old.genes().stream().allMatch(id -> registry.getOptional(id)
				.map(gene -> gene.carriedBy(converted.getType())).orElse(false));
		if (!all) {
			return;
		}
		CarriedGenes rolled = converted.getAttached(ModAttachments.GENES);
		if (rolled != null) {
			GeneEffects.removeAttributes(converted, GeneEffects.sources(level.registryAccess(), rolled));
		}
		CarriedGenes kept = Evolution.carry(level, converted, old.genes());
		converted.setAttached(ModAttachments.GENES, kept);
		GeneEffects.applyAttributes(converted, GeneEffects.sources(level.registryAccess(), kept));
		Pedigree pedigree = previous.getAttached(ModAttachments.PEDIGREE);
		if (pedigree != null) {
			converted.setAttached(ModAttachments.PEDIGREE, pedigree);
		}
	}

	/**
	 * Records the natural color of a sheep when it first joins the world.
	 */
	public static void onLoad(Mob mob) {
		if (mob instanceof net.minecraft.world.entity.animal.sheep.Sheep sheep && !sheep.hasAttached(ModAttachments.NATURAL_COLOR)) {
			sheep.setAttached(ModAttachments.NATURAL_COLOR, sheep.getColor());
		}
	}

	/**
	 * Runs before a sheep eats grass. A sheep that must eat more meals keeps its wool short. When the wool grows back, the
	 * wool color effects act.
	 *
	 * @return true if the wool does not grow back from this meal
	 */
	public static boolean beforeRegrow(net.minecraft.world.entity.animal.sheep.Sheep sheep) {
		if (!sheep.isSheared() || !sheep.hasAttached(ModAttachments.GENES)) {
			return false;
		}
		int needed = GeneEffects.of(sheep).filter(GeneEffect.RegrowMeals.class::isInstance)
				.mapToInt(effect -> ((GeneEffect.RegrowMeals) effect).count()).max().orElse(1);
		int meals = sheep.getAttachedOrElse(ModAttachments.MEALS, 0) + 1;
		if (meals < needed) {
			sheep.setAttached(ModAttachments.MEALS, meals);
			return true;
		}
		sheep.removeAttached(ModAttachments.MEALS);
		regrowColor(sheep);
		return false;
	}

	/**
	 * Lets the wool of a sheared sheep grow back at once when a player feeds it, with the feed regrow effect.
	 */
	public static void onFed(net.minecraft.world.entity.animal.sheep.Sheep sheep) {
		if (sheep.isSheared() && sheep.hasAttached(ModAttachments.GENES)
				&& GeneEffects.of(sheep).anyMatch(GeneEffect.FeedRegrow.class::isInstance)) {
			sheep.removeAttached(ModAttachments.MEALS);
			regrowColor(sheep);
			sheep.setSheared(false);
		}
	}

	/**
	 * Gives the wool that grows back the color of the wool color effects. The first effect that hits its chance counts.
	 */
	static void regrowColor(net.minecraft.world.entity.animal.sheep.Sheep sheep) {
		for (GeneEffect effect : GeneEffects.of(sheep).toList()) {
			if (effect instanceof GeneEffect.WoolColor wool && sheep.getRandom().nextFloat() < wool.chance()) {
				sheep.setColor(wool.color().orElse(sheep.getAttachedOrElse(ModAttachments.NATURAL_COLOR, sheep.getColor())));
				return;
			}
		}
	}

	/**
	 * Returns the bound of the random roll that starts the meal of a grazing mob, with its graze rate. A smaller bound
	 * makes the meal come more often.
	 */
	public static int grazeBound(Mob mob, int bound) {
		if (!mob.hasAttached(ModAttachments.GENES)) {
			return bound;
		}
		double multiplier = GeneEffects.of(mob).filter(GeneEffect.GrazeRate.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.GrazeRate) effect).multiplier()).max().orElse(1.0);
		return Math.max(1, (int) Math.round(bound / multiplier));
	}

	/**
	 * Turns the grass blocks around a grass block that the mob ate to dirt, with the graze strip effects. Only grass
	 * blocks change.
	 */
	public static void stripGrass(Mob mob, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos eaten) {
		if (!mob.hasAttached(ModAttachments.GENES)) {
			return;
		}
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (!(effect instanceof GeneEffect.GrazeStrip strip)) {
				continue;
			}
			for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(
					eaten.offset(-strip.radius(), 0, -strip.radius()), eaten.offset(strip.radius(), 0, strip.radius()))) {
				if (!pos.equals(eaten) && level.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)
						&& mob.getRandom().nextFloat() < strip.chance()) {
					level.setBlock(pos.immutable(), net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 2);
				}
			}
		}
	}

	/**
	 * Returns true if a player that holds the food of the mob is in the radius of its calm effect.
	 */
	static boolean calmNearTempter(Mob mob) {
		if (!(mob instanceof net.minecraft.world.entity.animal.Animal animal) || !mob.hasAttached(ModAttachments.GENES)) {
			return false;
		}
		double radius = GeneEffects.of(mob).filter(GeneEffect.CalmNearTempter.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.CalmNearTempter) effect).radius()).max().orElse(0.0);
		return radius > 0.0 && !mob.level().getEntitiesOfClass(Player.class, mob.getBoundingBox().inflate(radius),
				player -> player.distanceTo(mob) <= radius && !player.isSpectator()
						&& (animal.isFood(player.getMainHandItem()) || animal.isFood(player.getOffhandItem()))).isEmpty();
	}

	/**
	 * Returns the player that the tempt goal of the mob follows now, or null.
	 */
	public static Player tempter(Mob mob) {
		for (var goal : ((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) mob).originofspawns$goalSelector().getAvailableGoals()) {
			if (goal.isRunning() && goal.getGoal() instanceof net.minecraft.world.entity.ai.goal.TemptGoal tempt) {
				return ((io.github.stivengjekaj.originofspawns.mixin.TemptGoalAccessor) tempt).originofspawns$player();
			}
		}
		return null;
	}

	/**
	 * Makes the mobs of the species near a tempted mob walk to the player that tempts it.
	 */
	public static void temptCall(Mob mob, ServerLevel level, GeneEffect.TemptCall call) {
		Player player = tempter(mob);
		if (player == null) {
			return;
		}
		for (net.minecraft.world.entity.PathfinderMob other : level.getEntitiesOfClass(net.minecraft.world.entity.PathfinderMob.class,
				mob.getBoundingBox().inflate(call.radius()), other -> other != mob && other.getType() == mob.getType()
						&& other.distanceTo(mob) <= call.radius() && tempter(other) == null)) {
			if (other.distanceTo(player) > 2.5) {
				other.getNavigation().moveTo(player, 1.0);
			}
		}
	}

	/**
	 * At the start of a panic, gives the mob one jump with the chance of its panic jump effect.
	 */
	static void rollPanicJump(net.minecraft.world.entity.PathfinderMob mob) {
		mob.removeAttached(ModAttachments.PANIC_JUMP);
		if (!mob.hasAttached(ModAttachments.GENES)) {
			return;
		}
		GeneEffects.of(mob).filter(GeneEffect.PanicJump.class::isInstance).map(GeneEffect.PanicJump.class::cast)
				.filter(jump -> mob.getRandom().nextFloat() < jump.chance())
				.max(java.util.Comparator.comparingDouble(GeneEffect.PanicJump::blocks))
				.ifPresent(jump -> mob.setAttached(ModAttachments.PANIC_JUMP, jump.blocks()));
	}

	/**
	 * Uses the panic jump of a mob that runs into a block on the ground while it panics. After the panic, the jump goes.
	 */
	public static void panicJump(Mob mob) {
		Float blocks = mob.getAttached(ModAttachments.PANIC_JUMP);
		Long at = mob.getAttached(ModAttachments.PANIC_AT);
		if (blocks == null) {
			return;
		}
		if (at == null || mob.level().getGameTime() - at > PANIC_TICKS) {
			mob.removeAttached(ModAttachments.PANIC_JUMP);
			return;
		}
		if (mob.horizontalCollision && mob.onGround()) {
			// The speed that lifts a mob this many blocks against the gravity of 0.08 for each tick.
			double speed = Math.sqrt(2.0 * 0.08 * blocks) + 0.04;
			mob.setDeltaMovement(mob.getDeltaMovement().x, speed, mob.getDeltaMovement().z);
			mob.needsSync = true;
			mob.removeAttached(ModAttachments.PANIC_JUMP);
		}
	}

	static net.minecraft.world.item.DyeColor naturalColor(Mob mob) {
		net.minecraft.world.item.DyeColor color = mob.getAttached(ModAttachments.NATURAL_COLOR);
		if (color != null) {
			return color;
		}
		return mob instanceof net.minecraft.world.entity.animal.sheep.Sheep sheep ? sheep.getColor() : net.minecraft.world.item.DyeColor.WHITE;
	}

	/**
	 * Returns the second color of a sheep. A sheep with no parents gets a random natural color of its biome the first
	 * time.
	 */
	public static net.minecraft.world.item.DyeColor secondColor(net.minecraft.world.entity.animal.sheep.Sheep sheep, ServerLevel level) {
		net.minecraft.world.item.DyeColor color = sheep.getAttached(ModAttachments.SECOND_COLOR);
		if (color == null) {
			color = net.minecraft.world.entity.animal.sheep.Sheep.getRandomSheepColor(level, sheep.blockPosition());
			sheep.setAttached(ModAttachments.SECOND_COLOR, color);
		}
		return color;
	}

	/**
	 * Makes a second baby of the two parents with the chance of their extra litter effect, or returns null. The baby has
	 * its parents recorded, so it takes their genes when it joins the world.
	 */
	public static net.minecraft.world.entity.AgeableMob extraLitter(net.minecraft.world.entity.animal.Animal parent,
			net.minecraft.world.entity.animal.Animal partner, ServerLevel level) {
		double chance = java.util.stream.Stream.of(parent, partner).flatMap(GeneEffects::of)
				.filter(GeneEffect.ExtraLitter.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.ExtraLitter) effect).chance()).max().orElse(0.0);
		if (chance <= 0.0 || parent.getRandom().nextDouble() >= chance) {
			return null;
		}
		net.minecraft.world.entity.AgeableMob twin = parent.getBreedOffspring(level, partner);
		if (twin == null) {
			return null;
		}
		twin.setBaby(true);
		Breeding.recordParents(twin, parent, partner);
		onBred(parent, partner, twin);
		return twin;
	}

	/**
	 * Lets the mob dig up an item from the block under it, when its dig time comes. A mob that a player rides does not
	 * dig. The first dig comes at a random part of the interval.
	 *
	 * @param now true to dig now, also before the dig time. A test uses it
	 * @return true if the mob dug up an item
	 */
	public static boolean digUp(Mob mob, ServerLevel level, GeneEffect.DigUp dig, boolean now) {
		long time = level.getGameTime();
		long interval = Math.round(dig.intervalSeconds() * 20.0F);
		Long last = mob.getAttached(ModAttachments.DUG_AT);
		if (last == null && !now) {
			mob.setAttached(ModAttachments.DUG_AT, time - mob.getRandom().nextInt((int) Math.max(1L, interval)));
			return false;
		}
		if (!now && time - last < interval || mob.getControllingPassenger() instanceof Player || !mob.onGround() && !now) {
			return false;
		}
		net.minecraft.core.BlockPos below = mob.blockPosition().below();
		if (!level.getBlockState(below).is(dig.blocks())) {
			return false;
		}
		mob.setAttached(ModAttachments.DUG_AT, time);
		ItemStack item = new ItemStack(dig.items().get(mob.getRandom().nextInt(dig.items().size())));
		mob.spawnAtLocation(level, item);
		mob.playSound(net.minecraft.sounds.SoundEvents.GENERIC_EAT.value(), 1.0F, 1.0F);
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.DigScar scar) {
				level.setBlock(below, net.minecraft.world.level.block.Blocks.COARSE_DIRT.defaultBlockState(), 3);
				List<net.minecraft.core.BlockPos> grass = new ArrayList<>();
				for (net.minecraft.core.Direction side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
					if (level.getBlockState(below.relative(side)).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)) {
						grass.add(below.relative(side));
					}
				}
				net.minecraft.util.Util.shuffle(grass, mob.getRandom());
				for (int i = 0; i < Math.min(scar.strip(), grass.size()); i++) {
					level.setBlock(grass.get(i), net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 3);
				}
			}
		}
		fatten(mob);
		return true;
	}

	/**
	 * Counts one item that the mob dug up or ate from the ground, for its fattening effect.
	 */
	public static void fatten(Mob mob) {
		if (GeneEffects.of(mob).anyMatch(GeneEffect.Fattening.class::isInstance)) {
			mob.setAttached(ModAttachments.FATTENING, mob.getAttachedOrElse(ModAttachments.FATTENING, 0) + 1);
		}
	}

	/**
	 * The distance in which a gleaning mob eats an item.
	 */
	public static final double GLEAN_REACH = 1.5;

	/**
	 * Lets the mob eat the nearest item of its glean tag in reach, or walk to it. A mob that a player rides does not glean.
	 */
	public static void glean(Mob mob, ServerLevel level, GeneEffect.Glean glean) {
		if (mob.getControllingPassenger() instanceof Player) {
			return;
		}
		net.minecraft.world.entity.item.ItemEntity nearest = null;
		double best = Double.MAX_VALUE;
		for (net.minecraft.world.entity.item.ItemEntity item : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
				mob.getBoundingBox().inflate(glean.radius()), item -> item.isAlive() && item.getItem().is(glean.items()))) {
			double distance = item.distanceToSqr(mob);
			if (distance < best) {
				best = distance;
				nearest = item;
			}
		}
		if (nearest == null) {
			return;
		}
		if (mob.distanceTo(nearest) <= GLEAN_REACH) {
			nearest.getItem().shrink(1);
			if (nearest.getItem().isEmpty()) {
				nearest.discard();
			}
			mob.heal(glean.heal());
			mob.playSound(net.minecraft.sounds.SoundEvents.GENERIC_EAT.value(), 1.0F, 1.0F);
			fatten(mob);
		} else if (mob instanceof net.minecraft.world.entity.PathfinderMob walker && !mob.isNoAi()) {
			walker.getNavigation().moveTo(nearest, 1.0);
		}
	}

	/**
	 * Turns the farmland under a mob that walks on it to dirt.
	 */
	public static void trample(Mob mob, ServerLevel level) {
		net.minecraft.core.BlockPos below = net.minecraft.core.BlockPos.containing(mob.getX(), mob.getY() - 0.2, mob.getZ());
		var state = level.getBlockState(below);
		if (mob.onGround() && state.getBlock() instanceof net.minecraft.world.level.block.FarmlandBlock farmland
				&& mob.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4) {
			farmland.turnToBaseBlock(mob, state, level, below);
		}
	}

	/**
	 * Returns the new time to the next egg, after the vanilla time, with the egg rate effects of the mob.
	 */
	public static int eggTime(Mob mob, int vanilla) {
		double multiplier = GeneEffects.of(mob).filter(GeneEffect.EggRate.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.EggRate) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
		return multiplier == 1.0 ? vanilla : Math.max(1, (int) Math.round(vanilla / multiplier));
	}

	/**
	 * Returns true if the mob must wait with its egg, because a baby of its species is in the radius of its effect.
	 */
	public static boolean holdsEgg(Mob mob) {
		double radius = GeneEffects.of(mob).filter(GeneEffect.NoEggNearYoung.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.NoEggNearYoung) effect).radius()).max().orElse(0.0);
		return radius > 0.0 && !mob.level().getEntitiesOfClass(net.minecraft.world.entity.AgeableMob.class,
				mob.getBoundingBox().inflate(radius), other -> other.getType() == mob.getType() && other.isBaby()
						&& other.distanceTo(mob) <= radius).isEmpty();
	}

	/**
	 * The key of the hatch chance in the custom data of an egg.
	 */
	public static final String HATCH_KEY = "originofspawns_hatch";

	/**
	 * Marks the eggs that the mob lays, as a gift of the game, with the hatch chance of its egg hatch effect.
	 */
	public static void giftDrops(Mob mob, List<ItemStack> drops) {
		if (mob instanceof net.minecraft.world.entity.animal.sniffer.Sniffer) {
			digDrops(mob, drops);
		}
		catGift(mob, drops);
		GeneEffects.of(mob).filter(GeneEffect.EggHatch.class::isInstance).map(GeneEffect.EggHatch.class::cast)
				.max(java.util.Comparator.comparingDouble(GeneEffect.EggHatch::chance)).ifPresent(hatch -> {
					for (ItemStack stack : drops) {
						if (stack.is(net.minecraft.tags.ItemTags.EGGS)) {
							net.minecraft.world.item.component.CustomData.update(DataComponents.CUSTOM_DATA, stack,
									tag -> tag.putFloat(HATCH_KEY, hatch.chance()));
						}
					}
				});
	}

	/**
	 * Returns the roll of a thrown egg: 0 hatches a chick. An egg with a hatch chance uses its chance, and a plain egg the
	 * vanilla roll of 1 in the bound.
	 */
	public static int hatchRoll(ItemStack egg, net.minecraft.util.RandomSource random, int bound) {
		var data = egg.get(DataComponents.CUSTOM_DATA);
		if (data != null) {
			var chance = data.copyTag().getFloat(HATCH_KEY);
			if (chance.isPresent()) {
				return random.nextFloat() < chance.get() ? 0 : 1;
			}
		}
		return random.nextInt(bound);
	}

	/**
	 * Drops the item of the timed drop when its time comes. The first time comes at a random part of the interval.
	 *
	 * @return true if the mob dropped the item
	 */
	public static boolean timedDrop(Mob mob, ServerLevel level, GeneEffect.TimedDrop drop) {
		long time = level.getGameTime();
		long interval = Math.round(drop.intervalSeconds() * 20.0F);
		Long last = mob.getAttached(ModAttachments.DROPPED_AT);
		if (last == null) {
			mob.setAttached(ModAttachments.DROPPED_AT, time - mob.getRandom().nextInt((int) Math.max(1L, interval)));
			return false;
		}
		if (time - last < interval) {
			return false;
		}
		mob.setAttached(ModAttachments.DROPPED_AT, time);
		mob.spawnAtLocation(level, new ItemStack(drop.item()));
		return true;
	}

	/**
	 * Sends the mob up by the blocks of its flee flight, and away from the attacker.
	 */
	public static void fleeFlight(Mob mob, GeneEffect.FleeFlight flight, net.minecraft.world.entity.Entity attacker) {
		net.minecraft.world.phys.Vec3 away = attacker == null ? net.minecraft.world.phys.Vec3.ZERO
				: mob.position().subtract(attacker.position()).multiply(1.0, 0.0, 1.0);
		net.minecraft.world.phys.Vec3 push = away.lengthSqr() > 1.0E-6 ? away.normalize().scale(0.4) : net.minecraft.world.phys.Vec3.ZERO;
		double up = Math.sqrt(2.0 * 0.08 * flight.blocks()) + 0.04;
		mob.setDeltaMovement(push.x, up, push.z);
		mob.needsSync = true;
	}

	/**
	 * Changes the slow fall of a chicken with its flight genes. A chicken with no flap falls as other mobs. A gliding
	 * chicken falls slower and moves forward.
	 *
	 * @param slowed the speed after the vanilla slow fall
	 * @param before the speed before the vanilla slow fall
	 */
	public static net.minecraft.world.phys.Vec3 chickenFall(Mob chicken, net.minecraft.world.phys.Vec3 slowed,
			net.minecraft.world.phys.Vec3 before) {
		if (!chicken.hasAttached(ModAttachments.GENES)) {
			return slowed;
		}
		if (GeneEffects.of(chicken).anyMatch(GeneEffect.NoFlap.class::isInstance)) {
			return before;
		}
		var glide = GeneEffects.of(chicken).filter(GeneEffect.Glide.class::isInstance).map(GeneEffect.Glide.class::cast).findFirst();
		if (glide.isEmpty()) {
			return slowed;
		}
		double down = slowed.y * glide.get().fallMultiplier();
		net.minecraft.world.phys.Vec3 facing = net.minecraft.world.phys.Vec3.directionFromRotation(0.0F, chicken.getYRot());
		double forward = -down * glide.get().forward();
		double along = slowed.x * facing.x + slowed.z * facing.z;
		double add = Math.max(0.0, forward - along);
		return new net.minecraft.world.phys.Vec3(slowed.x + facing.x * add, down, slowed.z + facing.z * add);
	}

	static boolean isPerch(net.minecraft.world.level.block.state.BlockState state) {
		return state.is(net.minecraft.tags.BlockTags.FENCES) || state.is(net.minecraft.tags.BlockTags.LEAVES);
	}

	/**
	 * At night, takes the mob up to the nearest perch in the radius: a fence or leaves with air over it. Near the perch,
	 * the mob flies up onto it. By day, a mob on a perch hops down.
	 */
	public static void roost(Mob mob, ServerLevel level, GeneEffect.Roost roost, boolean night) {
		net.minecraft.core.BlockPos under = net.minecraft.core.BlockPos.containing(mob.getX(), mob.getY() - 0.6, mob.getZ());
		boolean perched = isPerch(level.getBlockState(under));
		if (!night) {
			if (perched) {
				net.minecraft.world.phys.Vec3 hop = net.minecraft.world.phys.Vec3.directionFromRotation(0.0F, mob.getYRot()).scale(0.3);
				mob.setDeltaMovement(hop.x, 0.2, hop.z);
				mob.needsSync = true;
			}
			return;
		}
		if (perched) {
			if (mob instanceof net.minecraft.world.entity.PathfinderMob walker) {
				walker.getNavigation().stop();
			}
			return;
		}
		net.minecraft.core.BlockPos best = null;
		double bestDistance = Double.MAX_VALUE;
		int r = (int) Math.ceil(roost.radius());
		for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(mob.blockPosition().offset(-r, -1, -r),
				mob.blockPosition().offset(r, 3, r))) {
			if (isPerch(level.getBlockState(pos)) && level.getBlockState(pos.above()).isAir()
					&& level.getBlockState(pos.above(2)).isAir()) {
				double distance = pos.distToCenterSqr(mob.position());
				if (distance < bestDistance && distance <= roost.radius() * roost.radius() + 9.0) {
					bestDistance = distance;
					best = pos.immutable();
				}
			}
		}
		if (best == null) {
			return;
		}
		double top = level.getBlockState(best).is(net.minecraft.tags.BlockTags.FENCES) ? 1.5 : 1.0;
		double horizontal = Math.hypot(best.getX() + 0.5 - mob.getX(), best.getZ() + 0.5 - mob.getZ());
		if (horizontal <= 1.5) {
			mob.snapTo(best.getX() + 0.5, best.getY() + top, best.getZ() + 0.5, mob.getYRot(), mob.getXRot());
			mob.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
		} else if (mob instanceof net.minecraft.world.entity.PathfinderMob walker && !mob.isNoAi()) {
			walker.getNavigation().moveTo(best.getX() + 0.5, best.getY(), best.getZ() + 0.5, 1.0);
		}
	}

	/**
	 * The ticks between two alarm calls of one mob.
	 */
	public static final long ALARM_TICKS = 60L;

	/**
	 * Lets the mob call when a threat is in its sight. The mobs of its species in the call radius panic.
	 *
	 * @return true if the mob called
	 */
	public static boolean alarmCall(Mob mob, ServerLevel level, GeneEffect.AlarmCall alarm) {
		long time = level.getGameTime();
		Long last = mob.getAttached(ModAttachments.ALARM_AT);
		if (last != null && time - last < ALARM_TICKS) {
			return false;
		}
		double sight = GeneEffects.of(mob).filter(GeneEffect.PredatorSight.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.PredatorSight) effect).blocks()).min().orElse(Double.MAX_VALUE);
		double radius = Math.min(alarm.radius(), sight);
		boolean threat = !level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, mob.getBoundingBox().inflate(radius),
				other -> other.isAlive() && alarm.threats().contains(other.getType().builtInRegistryHolder())
						&& other.distanceTo(mob) <= radius).isEmpty();
		if (!threat) {
			return false;
		}
		mob.setAttached(ModAttachments.ALARM_AT, time);
		mob.playAmbientSound();
		long until = time + Math.round(alarm.seconds() * 20.0F);
		for (net.minecraft.world.entity.PathfinderMob other : level.getEntitiesOfClass(net.minecraft.world.entity.PathfinderMob.class,
				mob.getBoundingBox().inflate(alarm.callRadius()), other -> other.getType() == mob.getType()
						&& other.distanceTo(mob) <= alarm.callRadius())) {
			other.setAttached(ModAttachments.PANIC_UNTIL, until);
		}
		return true;
	}

	/**
	 * Lets the mob call one time at the dawn of each day. Players in the radius hear it.
	 *
	 * @param dayTime the time of the day of the level
	 * @return true if the mob called
	 */
	public static boolean dawnCall(Mob mob, ServerLevel level, GeneEffect.DawnCall dawn, long dayTime) {
		long day = dayTime / 24000L;
		if (dayTime % 24000L >= 200L || mob.getAttachedOrElse(ModAttachments.DAWN_DAY, -1L) == day) {
			return false;
		}
		mob.setAttached(ModAttachments.DAWN_DAY, day);
		// A sound with the volume v reaches 16 times v blocks.
		net.minecraft.sounds.SoundEvent sound = ((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) mob).originofspawns$ambientSound();
		if (sound != null) {
			level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), sound, net.minecraft.sounds.SoundSource.NEUTRAL,
					dawn.radius() / 16.0F, 0.6F);
		}
		return true;
	}

	/**
	 * Pushes the hostile mobs in the path of a fast mob aside and hurts them.
	 *
	 * @param motion the motion of the mob in this tick
	 * @return the number of hostile mobs that the mob pushed
	 */
	public static int ramPath(Mob mob, ServerLevel level, GeneEffect.RamPath ram, net.minecraft.world.phys.Vec3 motion) {
		net.minecraft.world.phys.Vec3 flat = motion.multiply(1.0, 0.0, 1.0);
		if (flat.length() < ram.minSpeed()) {
			return 0;
		}
		net.minecraft.world.phys.Vec3 forward = flat.normalize();
		net.minecraft.world.phys.Vec3 front = mob.position().add(forward.scale(mob.getBbWidth() / 2.0 + 1.0));
		int pushed = 0;
		for (Mob enemy : level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(front, front).inflate(1.2, 1.0, 1.2),
				other -> other instanceof net.minecraft.world.entity.monster.Enemy && other.isAlive() && other != mob)) {
			net.minecraft.world.phys.Vec3 side = new net.minecraft.world.phys.Vec3(-forward.z, 0.0, forward.x);
			if (enemy.position().subtract(mob.position()).dot(side) < 0.0) {
				side = side.scale(-1.0);
			}
			// A push of 0.5 moves a mob about 3 blocks, so the push for the blocks is a sixth of them.
			double strength = ram.blocks() / 6.0;
			// The hurt gives a knockback, so the push aside comes after it.
			enemy.hurtServer(level, level.damageSources().mobAttack(mob), ram.damage());
			enemy.setDeltaMovement(enemy.getDeltaMovement().add(side.scale(strength)).add(0.0, strength * 0.4, 0.0));
			enemy.needsSync = true;
			pushed++;
		}
		return pushed;
	}

	private static final Identifier BARDING = Identifier.fromNamespaceAndPath("originofspawns", "barding");

	/**
	 * Sets the extra armor of the barding effects from the body armor of the mob.
	 */
	public static void updateBarding(Mob mob) {
		var armor = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
		if (armor == null) {
			return;
		}
		double multiplier = GeneEffects.of(mob).filter(GeneEffect.Barding.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.Barding) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
		double[] base = {0.0};
		ItemStack body = mob.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.BODY);
		body.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY)
				.forEach(net.minecraft.world.entity.EquipmentSlotGroup.BODY, (attribute, modifier) -> {
					if (attribute.equals(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR)
							&& modifier.operation() == net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE) {
						base[0] += modifier.amount();
					}
				});
		double extra = base[0] * (multiplier - 1.0);
		if (extra == 0.0) {
			armor.removeModifier(BARDING);
		} else {
			armor.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(BARDING, extra,
					net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
		}
	}

	private static final Identifier ACCELERATION = Identifier.fromNamespaceAndPath("originofspawns", "acceleration");

	/**
	 * The part of the full speed at which a ridden mob with the acceleration effect starts.
	 */
	public static final double START_SPEED = 0.4;

	/**
	 * Slows a ridden mob at the start of its run, and lets it gain its full speed along the time of the effect.
	 */
	public static void accelerate(Mob mob, GeneEffect.Acceleration acceleration) {
		var speed = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
		if (speed == null) {
			return;
		}
		boolean running = mob.getControllingPassenger() instanceof Player && mob.getDeltaMovement().horizontalDistanceSqr() > 0.0025;
		int ticks = running ? mob.getAttachedOrElse(ModAttachments.RUN_TICKS, 0) + 1 : 0;
		mob.setAttached(ModAttachments.RUN_TICKS, ticks);
		double part = Math.min(1.0, START_SPEED + (1.0 - START_SPEED) * ticks / (acceleration.seconds() * 20.0));
		if (!(mob.getControllingPassenger() instanceof Player) || part >= 1.0) {
			speed.removeModifier(ACCELERATION);
		} else {
			speed.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(ACCELERATION,
					part - 1.0, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}
	}

	/**
	 * Keeps the fence where the mob stands on a lead, and walks a tame mob that is far from it back.
	 */
	public static void home(Mob mob, GeneEffect.Homing homing) {
		if (mob.getLeashHolder() instanceof net.minecraft.world.entity.decoration.LeashFenceKnotEntity knot) {
			mob.setAttached(ModAttachments.HOME_FENCE, knot.getPos());
			return;
		}
		net.minecraft.core.BlockPos home = mob.getAttached(ModAttachments.HOME_FENCE);
		boolean tamed = mob instanceof net.minecraft.world.entity.animal.equine.AbstractHorse horse && horse.isTamed()
				|| mob instanceof net.minecraft.world.entity.TamableAnimal pet && pet.isTame();
		if (home == null || mob.isLeashed() || mob.isVehicle() || !tamed
				|| !(mob instanceof net.minecraft.world.entity.PathfinderMob walker)
				|| mob.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(home)) <= homing.blocks()) {
			return;
		}
		// A path can reach only so far, so the mob walks a part of the way at a time.
		net.minecraft.world.phys.Vec3 toward = net.minecraft.world.phys.Vec3.atBottomCenterOf(home).subtract(mob.position());
		net.minecraft.world.phys.Vec3 step = mob.position().add(toward.normalize().scale(Math.min(16.0, toward.length())));
		walker.getNavigation().moveTo(step.x, step.y, step.z, 1.0);
	}

	/**
	 * Returns true if the mount lock of the mob stops a player from getting on it now.
	 */
	public static boolean mountLocked(Mob mob) {
		Long hurt = mob.getAttached(ModAttachments.HURT_AT);
		if (hurt == null) {
			return false;
		}
		double seconds = GeneEffects.of(mob).filter(GeneEffect.MountLock.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.MountLock) effect).seconds()).max().orElse(0.0);
		return mob.level().getGameTime() - hurt < seconds * 20.0;
	}

	/**
	 * Makes the mobs of the scare list in the radius flee from the mob. A phantom loses its target and flies up.
	 *
	 * @return the number of mobs that flee
	 */
	public static int scare(Mob mob, ServerLevel level, GeneEffect.Scare scare) {
		int count = 0;
		for (Mob other : level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(scare.radius()),
				other -> other != mob && other.isAlive() && (scare.mobs().contains(other.getType().builtInRegistryHolder())
						|| scare.hostile() && other instanceof net.minecraft.world.entity.monster.Enemy)
						&& other.distanceTo(mob) <= scare.radius())) {
			count++;
			if (other instanceof net.minecraft.world.entity.monster.Phantom phantom) {
				phantom.setTarget(null);
				net.minecraft.world.phys.Vec3 away = phantom.position().subtract(mob.position()).normalize();
				phantom.setDeltaMovement(away.x * 0.5, 0.5, away.z * 0.5);
				phantom.needsSync = true;
			} else if (other instanceof net.minecraft.world.entity.PathfinderMob walker) {
				if (walker.getTarget() == mob) {
					walker.setTarget(null);
				}
				net.minecraft.world.phys.Vec3 away = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(walker,
						(int) Math.ceil(scare.radius()) + 4, 7, mob.position());
				if (away != null) {
					walker.getNavigation().moveTo(away.x, away.y, away.z, 1.2);
				}
			}
		}
		return count;
	}

	/**
	 * Returns the owner of the mob: the owner of a tame mob, for an ocelot that trusts players the nearest player in 16
	 * blocks, and for a fox the nearest player in 32 blocks that it trusts. Returns null for a mob with no owner.
	 */
	public static Player owner(Mob mob) {
		if (mob instanceof net.minecraft.world.entity.TamableAnimal pet) {
			return pet.getOwner() instanceof Player player ? player : null;
		}
		if (mob instanceof net.minecraft.world.entity.animal.feline.Ocelot ocelot
				&& ((io.github.stivengjekaj.originofspawns.mixin.OcelotInvoker) ocelot).originofspawns$isTrusting()) {
			return mob.level().getNearestPlayer(mob, 16.0);
		}
		if (mob instanceof net.minecraft.world.entity.animal.fox.Fox fox) {
			return mob.level().getNearestPlayer(mob.getX(), mob.getY(), mob.getZ(), 32.0,
					player -> ((io.github.stivengjekaj.originofspawns.mixin.FoxInvoker) fox)
							.originofspawns$trusts((Player) player));
		}
		return null;
	}

	/**
	 * Runs the owner effects of the mob, two times each second.
	 */
	static void ownerTick(Mob mob, ServerLevel level) {
		List<GeneEffect> effects = GeneEffects.of(mob).filter(effect -> effect instanceof GeneEffect.OwnerRegen
				|| effect instanceof GeneEffect.OwnerAura || effect instanceof GeneEffect.NightWander
				|| effect instanceof GeneEffect.DailyGift).toList();
		if (effects.isEmpty()) {
			return;
		}
		Player owner = owner(mob);
		if (owner == null || owner.level() != level) {
			return;
		}
		trackOwnerMove(mob, owner, level.getGameTime());
		for (GeneEffect effect : effects) {
			if (effect instanceof GeneEffect.DailyGift) {
				dailyGift(mob, owner, level, level.getOverworldClockTime());
			} else if (effect instanceof GeneEffect.OwnerRegen regen) {
				ownerRegen(mob, owner, regen, level.getGameTime());
			} else if (effect instanceof GeneEffect.OwnerAura aura) {
				ownerAura(mob, owner, level, aura);
			} else if (effect instanceof GeneEffect.NightWander wander && mob.tickCount % 100 == 0
					&& GeneCombat.test(mob, GeneEffect.When.NIGHT)) {
				nightWander(mob, owner, wander);
			}
		}
	}

	/**
	 * Keeps the time of the last move of the owner, for the effects that need a still owner.
	 */
	static void trackOwnerMove(Mob mob, Player owner, long time) {
		net.minecraft.world.phys.Vec3 last = mob.getAttached(ModAttachments.OWNER_POS);
		if (last == null || last.distanceToSqr(owner.position()) > 0.01) {
			mob.setAttached(ModAttachments.OWNER_POS, owner.position());
			mob.setAttached(ModAttachments.OWNER_MOVED_AT, time);
		}
	}

	/**
	 * Heals the owner in the radius each interval. A still regen needs an owner that did not move for 2 seconds.
	 *
	 * @return true if the owner healed now
	 */
	public static boolean ownerRegen(Mob mob, Player owner, GeneEffect.OwnerRegen regen, long time) {
		if (owner.distanceTo(mob) > regen.radius()
				|| regen.still() && time - mob.getAttachedOrElse(ModAttachments.OWNER_MOVED_AT, time) < 40L) {
			return false;
		}
		Long last = mob.getAttached(ModAttachments.OWNER_HEAL_AT);
		if (last != null && time - last < regen.intervalSeconds() * 20.0F) {
			return false;
		}
		mob.setAttached(ModAttachments.OWNER_HEAL_AT, time);
		owner.heal(regen.amount());
		return true;
	}

	/**
	 * Gives the hostile mobs near the owner the status effect of the aura, one time each cooldown.
	 *
	 * @return the number of hostile mobs that got the effect
	 */
	public static int ownerAura(Mob mob, Player owner, ServerLevel level, GeneEffect.OwnerAura aura) {
		long time = level.getGameTime();
		Long last = mob.getAttached(ModAttachments.OWNER_AURA_AT);
		if (owner.distanceTo(mob) > aura.ownerRange() || last != null && time - last < aura.cooldownSeconds() * 20.0F) {
			return 0;
		}
		int count = 0;
		for (Mob enemy : level.getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(aura.radius()),
				other -> other instanceof net.minecraft.world.entity.monster.Enemy && other.isAlive()
						&& other.distanceTo(owner) <= aura.radius())) {
			enemy.addEffect(new MobEffectInstance(aura.effect(), Math.round(aura.seconds() * 20.0F)), mob);
			count++;
		}
		if (count > 0) {
			mob.setAttached(ModAttachments.OWNER_AURA_AT, time);
		}
		return count;
	}

	/**
	 * Sends a tame mob that does not sit to a random place near its owner, up to the blocks of its night wander.
	 */
	static void nightWander(Mob mob, Player owner, GeneEffect.NightWander wander) {
		if (mob instanceof net.minecraft.world.entity.TamableAnimal pet && pet.isOrderedToSit()
				|| !(mob instanceof net.minecraft.world.entity.PathfinderMob walker)) {
			return;
		}
		double angle = mob.getRandom().nextDouble() * Math.PI * 2.0;
		double distance = wander.blocks() * (0.5 + mob.getRandom().nextDouble() * 0.5);
		walker.getNavigation().moveTo(owner.getX() + Math.cos(angle) * distance, owner.getY(),
				owner.getZ() + Math.sin(angle) * distance, 1.0);
	}

	/**
	 * Gives the owner the wake effects of the cat, when the owner wakes up next to it.
	 */
	public static void onOwnerWakes(Mob cat, Player owner) {
		cat.setAttached(ModAttachments.GIFT_DAY, cat.level() instanceof ServerLevel server
				? server.getOverworldClockTime() / 24000L : 0L);
		GeneEffects.of(cat).filter(GeneEffect.WakeEffect.class::isInstance).map(GeneEffect.WakeEffect.class::cast)
				.forEach(wake -> owner.addEffect(new MobEffectInstance(wake.effect(), Math.round(wake.seconds() * 20.0F),
						wake.amplifier())));
	}

	/**
	 * Keeps one drop of a mob that the killer killed at night, for the next morning gift of a killer with the kill gift
	 * effect.
	 */
	static void keepKillDrop(Mob killer, List<ItemStack> drops) {
		if (drops.isEmpty() || !killer.level().isDarkOutside()
				|| GeneEffects.of(killer).noneMatch(GeneEffect.KillGift.class::isInstance)) {
			return;
		}
		killer.setAttached(ModAttachments.KILL_DROP, drops.get(killer.getRandom().nextInt(drops.size())).copyWithCount(1));
	}

	/**
	 * Changes the morning gift of the mob: a kept kill drop comes first, then a rare gift with its chance.
	 */
	static void catGift(Mob mob, List<ItemStack> drops) {
		ItemStack kept = mob.getAttached(ModAttachments.KILL_DROP);
		if (kept != null && !kept.isEmpty() && GeneEffects.of(mob).anyMatch(GeneEffect.KillGift.class::isInstance)) {
			mob.removeAttached(ModAttachments.KILL_DROP);
			drops.clear();
			drops.add(kept.copy());
			return;
		}
		GeneEffects.of(mob).filter(GeneEffect.RareGift.class::isInstance).map(GeneEffect.RareGift.class::cast)
				.max(java.util.Comparator.comparingDouble(GeneEffect.RareGift::chance)).ifPresent(rare -> {
					if (mob.getRandom().nextFloat() < rare.chance()) {
						drops.clear();
						drops.add(new ItemStack(rare.items().get(mob.getRandom().nextInt(rare.items().size()))));
					}
				});
	}

	/**
	 * Brings the morning gift of the mob to its owner at dawn, if the mob gave no gift this day.
	 *
	 * @return true if the mob brought a gift now
	 */
	public static boolean dailyGift(Mob mob, Player owner, ServerLevel level, long dayTime) {
		long day = dayTime / 24000L;
		if (dayTime % 24000L >= 1000L || mob.getAttachedOrElse(ModAttachments.GIFT_DAY, -1L) == day) {
			return false;
		}
		mob.setAttached(ModAttachments.GIFT_DAY, day);
		mob.dropFromGiftLootTable(level, net.minecraft.world.level.storage.loot.BuiltInLootTables.CAT_MORNING_GIFT,
				(server, stack) -> server.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(server,
						owner.getX(), owner.getY(), owner.getZ(), stack)));
		return true;
	}

	/**
	 * Lets the hunters that see the mob out of their follow range, but in the multiplier times that range, target it
	 * with the chance.
	 *
	 * @return the count of the hunters that target the mob now
	 */
	public static int conspicuous(Mob mob, ServerLevel level, GeneEffect.Conspicuous conspicuous) {
		if (!GeneCombat.test(mob, conspicuous.when())) {
			return 0;
		}
		int count = 0;
		for (Mob hunter : level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(48.0),
				other -> other != mob && other.isAlive() && other.getTarget() == null
						&& conspicuous.hunters().contains(other.getType().builtInRegistryHolder())
						&& !(other instanceof net.minecraft.world.entity.TamableAnimal pet && pet.isTame()))) {
			double range = hunter.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE);
			double distance = hunter.distanceTo(mob);
			if (distance > range && distance <= range * conspicuous.multiplier() && hunter.hasLineOfSight(mob)
					&& !GeneCombat.ignores(hunter, mob) && mob.getRandom().nextFloat() < conspicuous.chance()) {
				hunter.setTarget(mob);
				count++;
			}
		}
		return count;
	}

	/**
	 * Lets the mob dig in when it flees on grass or dirt and a mob targets it.
	 *
	 * @return the count of the mobs that lost the mob as their target
	 */
	public static int digIn(Mob mob, ServerLevel level, GeneEffect.DigIn dig) {
		long now = level.getGameTime();
		Long last = mob.getAttached(ModAttachments.DIG_AT);
		// A fleeing rabbit hops, so the ground can be up to 2 blocks under it.
		net.minecraft.core.BlockPos below = mob.blockPosition().below();
		for (int i = 0; i < 2 && level.getBlockState(below).isAir(); i++) {
			below = below.below();
		}
		if (last != null && now - last < dig.cooldownSeconds() * 20.0F || !GeneCombat.fleeing(mob)
				|| !level.getBlockState(below).is(dig.blocks())) {
			return 0;
		}
		List<Mob> hunters = level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(32.0),
				other -> other.getTarget() == mob);
		if (hunters.isEmpty()) {
			return 0;
		}
		for (Mob hunter : hunters) {
			hunter.setTarget(null);
		}
		mob.setAttached(ModAttachments.DIG_AT, now);
		mob.setAttached(ModAttachments.DUG_IN_UNTIL, now + Math.round(dig.seconds() * 20.0F));
		level.levelEvent(2001, below, net.minecraft.world.level.block.Block.getId(level.getBlockState(below)));
		return hunters.size();
	}

	/**
	 * Gives the player the feed effects of the mob for the item that the player feeds to it.
	 *
	 * @return the count of the effects that the player gets
	 */
	public static int onFed(Mob mob, Player player, ItemStack stack) {
		if (mob.level().isClientSide()) {
			return 0;
		}
		if (mob instanceof net.minecraft.world.entity.animal.Animal animal && animal.isFood(stack) && animal.getAge() == 0
				&& animal.canFallInLove() && !player.hasInfiniteMaterials()) {
			GeneEffects.of(mob).filter(GeneEffect.BreedCost.class::isInstance).map(GeneEffect.BreedCost.class::cast)
					.mapToInt(GeneEffect.BreedCost::count).max().ifPresent(cost -> stack.shrink(Math.min(cost - 1, stack.getCount() - 1)));
		}
		int count = 0;
		for (GeneEffect.FeedEffect feed : GeneEffects.of(mob).filter(GeneEffect.FeedEffect.class::isInstance)
				.map(GeneEffect.FeedEffect.class::cast).toList()) {
			if (stack.is(feed.item())) {
				player.addEffect(new MobEffectInstance(feed.effect(), Math.round(feed.seconds() * 20.0F), feed.amplifier()));
				count++;
			}
		}
		return count;
	}

	/**
	 * Lets a fox with a fetch gene start to carry the item that it picked up, with the chance.
	 */
	public static void onFoxPickUp(Mob fox) {
		GeneEffects.of(fox).filter(GeneEffect.Fetch.class::isInstance).map(GeneEffect.Fetch.class::cast)
				.max(java.util.Comparator.comparingDouble(GeneEffect.Fetch::chance)).ifPresent(fetch -> {
					if (fox.getRandom().nextFloat() < fetch.chance()) {
						fox.setAttached(ModAttachments.FETCHING, true);
					}
				});
	}

	/**
	 * Moves a fetching fox to its owner, and drops the item for the owner when the fox is in 2 blocks.
	 *
	 * @return true if the fox dropped the item now
	 */
	public static boolean fetchTick(Mob fox, ServerLevel level) {
		ItemStack held = fox.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND);
		Player owner = owner(fox);
		if (held.isEmpty()) {
			fox.removeAttached(ModAttachments.FETCHING);
			return false;
		}
		if (owner == null) {
			return false;
		}
		if (fox.distanceTo(owner) > 2.0F) {
			fox.getNavigation().moveTo(owner, 1.2);
			return false;
		}
		giveTo(owner, level, held.copy());
		fox.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
		fox.removeAttached(ModAttachments.FETCHING);
		return true;
	}

	/**
	 * Sends the drops of a mob that the killer killed to the owner of the killer, if the killer has the fetch kills
	 * effect.
	 */
	static void fetchKills(Mob killer, ServerLevel level, List<ItemStack> drops) {
		if (drops.isEmpty() || GeneEffects.of(killer).noneMatch(GeneEffect.FetchKills.class::isInstance)) {
			return;
		}
		Player owner = owner(killer);
		if (owner == null) {
			return;
		}
		for (ItemStack stack : drops) {
			giveTo(owner, level, stack.copy());
		}
		drops.clear();
	}

	/**
	 * Drops the item at the feet of the player. Only that player can pick it up.
	 */
	static void giveTo(Player player, ServerLevel level, ItemStack stack) {
		net.minecraft.world.entity.item.ItemEntity item = new net.minecraft.world.entity.item.ItemEntity(level,
				player.getX(), player.getY(), player.getZ(), stack);
		item.setTarget(player.getUUID());
		level.addFreshEntity(item);
	}

	/**
	 * Moves the mob to the nearest item that a player dropped in the radius, while its mouth is empty.
	 *
	 * @return the item that the mob goes to, or null
	 */
	public static net.minecraft.world.entity.item.ItemEntity stealDrops(Mob mob, ServerLevel level,
			GeneEffect.StealDrops steal) {
		if (!mob.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND).isEmpty() || mob.isSleeping()
				|| mob.getTarget() != null) {
			return null;
		}
		net.minecraft.world.entity.item.ItemEntity item = level.getEntitiesOfClass(
				net.minecraft.world.entity.item.ItemEntity.class, mob.getBoundingBox().inflate(steal.radius()),
				other -> other.isAlive() && other.getOwner() instanceof Player && other.distanceTo(mob) <= steal.radius())
				.stream().min(java.util.Comparator.comparingDouble(other -> other.distanceTo(mob))).orElse(null);
		if (item != null) {
			mob.getNavigation().moveTo(item, 1.2);
		}
		return item;
	}

	/**
	 * Runs the berry genes of the mob after it ate from the berry bush at the position: the extra berries, and the new
	 * bush.
	 *
	 * @return the count of extra berries that dropped
	 */
	public static int onBerriesPicked(Mob mob, net.minecraft.core.BlockPos bush) {
		if (!(mob.level() instanceof ServerLevel level)) {
			return 0;
		}
		int count = 0;
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.BerryDrop drop && mob.getRandom().nextFloat() < drop.chance()) {
				count += drop.count();
			} else if (effect instanceof GeneEffect.SeedSpread spread && mob.getRandom().nextFloat() < spread.chance()) {
				plantBush(mob, level, spread.radius());
			}
		}
		if (count > 0) {
			net.minecraft.world.level.block.Block.popResource(level, bush,
					new ItemStack(net.minecraft.world.item.Items.SWEET_BERRIES, count));
		}
		return count;
	}

	/**
	 * Plants a sweet berry bush of age 0 on a random grass block with air above it, in the radius of the mob.
	 *
	 * @return the place of the new bush, or null
	 */
	public static net.minecraft.core.BlockPos plantBush(Mob mob, ServerLevel level, float radius) {
		int r = (int) Math.ceil(radius);
		for (int i = 0; i < 16; i++) {
			net.minecraft.core.BlockPos pos = mob.blockPosition().offset(mob.getRandom().nextInt(2 * r + 1) - r,
					mob.getRandom().nextInt(3) - 1, mob.getRandom().nextInt(2 * r + 1) - r);
			if (level.getBlockState(pos.below()).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)
					&& level.getBlockState(pos).isAir()) {
				level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.SWEET_BERRY_BUSH.defaultBlockState());
				return pos;
			}
		}
		return null;
	}

	/**
	 * Returns true if the fox can sleep now because of its sleep longer effects: the time is in the extra hours after
	 * dusk. Dusk is the day time 12000.
	 */
	public static boolean sleepsLonger(Mob fox) {
		return fox.level() instanceof ServerLevel level && sleepsLonger(fox, level.getOverworldClockTime());
	}

	/**
	 * Returns true if the fox can sleep at the day time because of its sleep longer effects.
	 */
	public static boolean sleepsLonger(Mob fox, long dayTime) {
		double hours = GeneEffects.of(fox).filter(GeneEffect.SleepLonger.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.SleepLonger) effect).hours()).sum();
		long time = dayTime % 24000L;
		return hours > 0.0 && time >= 12000L && time < 13000L + hours * 1000.0;
	}

	/**
	 * Wakes the sleeping fox when a player that it does not trust is in the radius, also a player that sneaks.
	 *
	 * @return true if the fox woke now
	 */
	public static boolean lightSleep(net.minecraft.world.entity.animal.fox.Fox fox, ServerLevel level,
			GeneEffect.LightSleep light) {
		if (!fox.isSleeping()) {
			return false;
		}
		var invoker = (io.github.stivengjekaj.originofspawns.mixin.FoxInvoker) fox;
		boolean near = level.getEntitiesOfClass(Player.class, fox.getBoundingBox().inflate(light.radius()),
				player -> !player.isSpectator() && !player.isCreative() && player.distanceTo(fox) <= light.radius()
						&& !invoker.originofspawns$trusts(player)).size() > 0;
		if (near) {
			invoker.originofspawns$setSleeping(false);
		}
		return near;
	}

	/**
	 * At dawn, one time each day, the fox leaves the item in its mouth at the bed of the player that it trusts.
	 *
	 * @return true if the fox left the item now
	 */
	public static boolean denCache(net.minecraft.world.entity.animal.fox.Fox fox, ServerLevel level, long dayTime) {
		long day = dayTime / 24000L;
		ItemStack held = fox.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND);
		if (dayTime % 24000L >= 1000L || held.isEmpty() || fox.getAttachedOrElse(ModAttachments.GIFT_DAY, -1L) == day) {
			return false;
		}
		var invoker = (io.github.stivengjekaj.originofspawns.mixin.FoxInvoker) fox;
		for (net.minecraft.server.level.ServerPlayer player : level.players()) {
			var respawn = player.getRespawnConfig();
			if (invoker.originofspawns$trusts(player) && respawn != null
					&& respawn.respawnData().dimension() == level.dimension()) {
				net.minecraft.core.BlockPos bed = respawn.respawnData().pos();
				net.minecraft.world.entity.item.ItemEntity item = new net.minecraft.world.entity.item.ItemEntity(level,
						bed.getX() + 0.5, bed.getY() + 1.0, bed.getZ() + 0.5, held.copy());
				item.setTarget(player.getUUID());
				level.addFreshEntity(item);
				fox.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
				fox.setAttached(ModAttachments.GIFT_DAY, day);
				return true;
			}
		}
		return false;
	}

	/**
	 * Keeps the parents of the eggs that the mob laid at the place, as a nest.
	 */
	public static void onEggsLaid(Mob mother, net.minecraft.core.BlockPos pos) {
		if (!(mother.level() instanceof ServerLevel level)) {
			return;
		}
		Breeding.Parents parents = mother.getAttached(ModAttachments.EGG_PARENTS);
		mother.removeAttached(ModAttachments.EGG_PARENTS);
		List<GeneEffect> effects = GeneEffects.of(mother).toList();
		boolean guarded = effects.stream().anyMatch(GeneEffect.NestGuard.class::isInstance);
		float hatchRate = (float) effects.stream().filter(GeneEffect.HatchRate.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.HatchRate) effect).multiplier()).max().orElse(1.0);
		List<net.minecraft.core.BlockPos> blocks = new ArrayList<>(List.of(pos));
		int extra = 0;
		for (GeneEffect effect : effects) {
			if (effect instanceof GeneEffect.ExtraEggs eggs && mother.getRandom().nextFloat() < eggs.chance()) {
				extra += eggs.count();
			}
		}
		if (extra > 0) {
			net.minecraft.core.BlockPos second = addEggs(level, pos, extra);
			if (second != null) {
				blocks.add(second);
			}
		}
		if (parents != null) {
			for (net.minecraft.core.BlockPos block : blocks) {
				EggNests.get(level.getServer()).put(level, block, parents, guarded, hatchRate);
			}
		}
	}

	/**
	 * Adds the eggs to the egg block at the place. The eggs over 4 go to a new egg block next to it, on sand.
	 *
	 * @return the place of the new egg block, or null
	 */
	public static net.minecraft.core.BlockPos addEggs(ServerLevel level, net.minecraft.core.BlockPos pos, int extra) {
		var state = level.getBlockState(pos);
		if (!state.is(net.minecraft.world.level.block.Blocks.TURTLE_EGG)) {
			return null;
		}
		var eggs = net.minecraft.world.level.block.TurtleEggBlock.EGGS;
		int total = state.getValue(eggs) + extra;
		level.setBlockAndUpdate(pos, state.setValue(eggs, Math.min(4, total)));
		if (total <= 4) {
			return null;
		}
		for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
			net.minecraft.core.BlockPos side = pos.relative(direction);
			if (level.getBlockState(side).isAir() && net.minecraft.world.level.block.TurtleEggBlock.onSand(level, side)) {
				level.setBlockAndUpdate(side, net.minecraft.world.level.block.Blocks.TURTLE_EGG.defaultBlockState()
						.setValue(eggs, Math.min(4, total - 4)));
				return side;
			}
		}
		return null;
	}

	/**
	 * Returns true if the nest at the place is guarded from the entity: the entity is not a player.
	 */
	public static boolean nestGuarded(ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.Entity entity) {
		return !(entity instanceof Player) && EggNests.get(level.getServer()).find(level, pos)
				.map(EggNests.Entry::guarded).orElse(false);
	}

	/**
	 * Returns the hatch rate of the nest at the place.
	 */
	public static float hatchRate(ServerLevel level, net.minecraft.core.BlockPos pos) {
		return EggNests.get(level.getServer()).find(level, pos).map(EggNests.Entry::hatchRate).orElse(1.0F);
	}

	/**
	 * Gives a baby that hatches from the nest at the place the parents of that nest, so that it takes their genes.
	 */
	public static void onHatch(ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.Entity baby) {
		if (!(baby instanceof Mob mob)) {
			return;
		}
		EggNests.get(level.getServer()).find(level, pos).ifPresent(nest -> {
			mob.setAttached(ModAttachments.PARENTS, nest.parents());
			mob.setAttached(ModAttachments.SPAWN_REASON, net.minecraft.world.entity.EntitySpawnReason.BREEDING);
		});
	}

	/**
	 * Forgets the nest at the place when no egg block is there.
	 */
	public static void forgetNest(ServerLevel level, net.minecraft.core.BlockPos pos) {
		var state = level.getBlockState(pos);
		if (!state.is(net.minecraft.world.level.block.Blocks.TURTLE_EGG) && !state.is(net.minecraft.world.level.block.Blocks.FROGSPAWN)
				&& !state.is(net.minecraft.world.level.block.Blocks.SNIFFER_EGG)) {
			EggNests.get(level.getServer()).remove(level, pos);
		}
	}

	/**
	 * Returns the time that the mob needs to dig its nest, times its nest time multipliers.
	 */
	public static int nestTicks(Mob mob, int ticks) {
		double result = ticks;
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.NestTime time) {
				result *= time.multiplier();
			}
		}
		return (int) Math.round(result);
	}

	/**
	 * Lets a hatchling grow faster or slower by its calf growth genes. A hatchling takes its genes when it joins the
	 * world, so its own genes count.
	 */
	public static void afterHatch(net.minecraft.world.entity.Entity baby) {
		if (baby instanceof net.minecraft.world.entity.animal.frog.Tadpole tadpole) {
			double multiplier = growthMultiplier(GeneEffects.of(tadpole).toList());
			if (multiplier > 1.0) {
				((io.github.stivengjekaj.originofspawns.mixin.TadpoleAccessor) tadpole).originofspawns$setAge(
						(int) Math.round(net.minecraft.world.entity.animal.frog.Tadpole.ticksToBeFrog * (1.0 - 1.0 / multiplier)));
			}
			return;
		}
		if (baby instanceof net.minecraft.world.entity.AgeableMob young && young.getAge() < 0) {
			double multiplier = growthMultiplier(GeneEffects.of(young).toList());
			if (multiplier != 1.0) {
				young.setAge((int) Math.round(young.getAge() / multiplier));
			}
		}
	}

	/**
	 * Drops the grow drops of the mob when it grows up.
	 *
	 * @return the count of items that dropped
	 */
	public static int onGrownUp(net.minecraft.world.entity.AgeableMob mob) {
		if (mob.isBaby() || !(mob.level() instanceof ServerLevel level)) {
			return 0;
		}
		int count = 0;
		for (GeneEffect effect : GeneEffects.of(mob).toList()) {
			if (effect instanceof GeneEffect.GrowDrops drops && mob.getRandom().nextFloat() < drops.chance()) {
				mob.spawnAtLocation(level, new ItemStack(drops.item(), drops.count()));
				count += drops.count();
			}
		}
		return count;
	}

	/**
	 * Lets a hurt mob in water eat from seagrass or kelp in 2 blocks and heal, one time in each interval.
	 *
	 * @return true if the mob ate now
	 */
	public static boolean waterGraze(Mob mob, ServerLevel level, GeneEffect.WaterGraze graze) {
		long now = level.getGameTime();
		Long last = mob.getAttached(ModAttachments.GRAZED_AT);
		if (!mob.isInWater() || mob.getHealth() >= mob.getMaxHealth()
				|| last != null && now - last < graze.intervalSeconds() * 20.0F) {
			return false;
		}
		for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(
				mob.blockPosition().offset(-2, -2, -2), mob.blockPosition().offset(2, 2, 2))) {
			var state = level.getBlockState(pos);
			if (state.is(net.minecraft.world.level.block.Blocks.SEAGRASS) || state.is(net.minecraft.world.level.block.Blocks.TALL_SEAGRASS)
					|| state.is(net.minecraft.world.level.block.Blocks.KELP) || state.is(net.minecraft.world.level.block.Blocks.KELP_PLANT)) {
				mob.heal(graze.amount());
				mob.setAttached(ModAttachments.GRAZED_AT, now);
				level.levelEvent(2001, pos, net.minecraft.world.level.block.Block.getId(state));
				return true;
			}
		}
		return false;
	}

	/**
	 * Sends the mob down in the water: a push down, and a path to the place the blocks under it.
	 */
	public static void diveOnHurt(Mob mob, GeneEffect.DiveOnHurt dive) {
		net.minecraft.world.phys.Vec3 motion = mob.getDeltaMovement();
		mob.setDeltaMovement(motion.x, Math.min(motion.y, -0.2 * dive.speed()), motion.z);
		mob.needsSync = true;
		mob.getNavigation().moveTo(mob.getX(), mob.getY() - dive.blocks(), mob.getZ(), dive.speed());
	}

	/**
	 * Moves the home beach of each bred turtle with the breed home effect to the place where it bred, if a player bred
	 * it.
	 *
	 * @return the count of turtles with a new home
	 */
	public static int onTurtlesBred(net.minecraft.world.entity.animal.Animal first, net.minecraft.world.entity.animal.Animal second) {
		if (first.getLoveCause() == null && second.getLoveCause() == null) {
			return 0;
		}
		int count = 0;
		for (net.minecraft.world.entity.animal.Animal parent : List.of(first, second)) {
			if (parent instanceof net.minecraft.world.entity.animal.turtle.Turtle turtle
					&& GeneEffects.of(turtle).anyMatch(GeneEffect.BreedHome.class::isInstance)) {
				turtle.setHomePos(turtle.blockPosition());
				count++;
			}
		}
		return count;
	}

	/**
	 * Sends the mobs of the species of the hunter in the radius, that have no target, to attack the prey.
	 *
	 * @return the count of mobs that attack now
	 */
	public static int packHunt(Mob hunter, ServerLevel level, net.minecraft.world.entity.LivingEntity prey,
			GeneEffect.PackHunt pack) {
		int count = 0;
		for (Mob other : level.getEntitiesOfClass(Mob.class, hunter.getBoundingBox().inflate(pack.radius()),
				other -> other != hunter && other != prey && other.getType() == hunter.getType() && other.getTarget() == null
						&& other.distanceTo(hunter) <= pack.radius())) {
			other.setTarget(prey);
			count++;
		}
		return count;
	}

	/**
	 * Sends the mobs with the guard players effect that have the player in their radius to attack the mob that hurt
	 * the player.
	 *
	 * @return the count of mobs that attack now
	 */
	public static int guardPlayer(Player player, ServerLevel level, Mob attacker) {
		int count = 0;
		for (Mob guard : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32.0),
				other -> other != attacker && other.hasAttached(ModAttachments.GENES))) {
			var guardEffect = GeneEffects.of(guard).filter(GeneEffect.GuardPlayers.class::isInstance)
					.map(GeneEffect.GuardPlayers.class::cast).findFirst();
			if (guardEffect.isPresent() && guard.distanceTo(player) <= guardEffect.get().radius()
					&& guard.getTarget() != attacker) {
				guard.setTarget(attacker);
				count++;
			}
		}
		return count;
	}

	/**
	 * Keeps the parents of the frogspawn that the frog just laid next to it, as a nest, with its extra tadpoles.
	 *
	 * @return the place of the frogspawn, or null
	 */
	public static net.minecraft.core.BlockPos onFrogspawnLaid(Mob frog, ServerLevel level) {
		Breeding.Parents parents = frog.getAttached(ModAttachments.EGG_PARENTS);
		frog.removeAttached(ModAttachments.EGG_PARENTS);
		for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(
				frog.blockPosition().offset(-2, -2, -2), frog.blockPosition().offset(2, 1, 2))) {
			if (level.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.FROGSPAWN)
					&& EggNests.get(level.getServer()).find(level, pos).isEmpty()) {
				int extra = 0;
				for (GeneEffect effect : GeneEffects.of(frog).toList()) {
					if (effect instanceof GeneEffect.ExtraEggs eggs && frog.getRandom().nextFloat() < eggs.chance()) {
						extra += eggs.count();
					}
				}
				EggNests.get(level.getServer()).put(level, pos, parents, false, 1.0F, extra);
				return pos.immutable();
			}
		}
		return null;
	}

	/**
	 * Returns the count of babies more that hatch from the nest at the place.
	 */
	public static int extraHatch(ServerLevel level, net.minecraft.core.BlockPos pos) {
		return EggNests.get(level.getServer()).find(level, pos).map(EggNests.Entry::extra).orElse(0);
	}

	/**
	 * Runs the prey genes of the killer on the drops of the prey: the heal and the medium cube drops of extra prey, the
	 * kill drop bonus, and the ember charge.
	 */
	static void preyKilled(Mob killer, net.minecraft.world.entity.LivingEntity prey, List<ItemStack> drops) {
		var type = prey.getType().builtInRegistryHolder();
		for (GeneEffect effect : GeneEffects.of(killer).toList()) {
			if (effect instanceof GeneEffect.ExtraPrey extra && extra.mobs().contains(type)) {
				killer.heal(extra.heal());
				if (prey instanceof net.minecraft.world.entity.monster.cubemob.AbstractCubeMob cube && cube.getSize() == 2
						&& extra.maxSize() >= 2) {
					drops.add(new ItemStack(cube instanceof net.minecraft.world.entity.monster.cubemob.MagmaCube
							? froglightOf(killer) : net.minecraft.world.item.Items.SLIME_BALL, 2));
				}
			} else if (effect instanceof GeneEffect.KillDropBonus bonus && bonus.mobs().contains(type)
					&& killer.getRandom().nextFloat() < bonus.chance()) {
				for (ItemStack stack : drops) {
					stack.grow(bonus.count());
				}
			} else if (effect instanceof GeneEffect.EmberCharge ember && ember.mobs().contains(type)) {
				killer.setAttached(ModAttachments.EMBER_HITS, ember.hits());
			}
		}
	}

	/**
	 * Returns the froglight of the color of the frog: ochre for a temperate frog, pearlescent for a warm frog, and
	 * verdant for a cold frog.
	 */
	public static net.minecraft.world.item.Item froglightOf(Mob mob) {
		if (mob instanceof net.minecraft.world.entity.animal.frog.Frog frog) {
			if (frog.getVariant().is(net.minecraft.world.entity.animal.frog.FrogVariants.WARM)) {
				return net.minecraft.world.item.Items.PEARLESCENT_FROGLIGHT;
			}
			if (frog.getVariant().is(net.minecraft.world.entity.animal.frog.FrogVariants.COLD)) {
				return net.minecraft.world.item.Items.VERDANT_FROGLIGHT;
			}
		}
		return net.minecraft.world.item.Items.OCHRE_FROGLIGHT;
	}

	/**
	 * Moves the small slimes and the small magma cubes in the radius a step to the mob.
	 *
	 * @return the count of cubes that move now
	 */
	public static int croakLure(Mob mob, ServerLevel level, GeneEffect.CroakLure lure) {
		int count = 0;
		for (var cube : level.getEntitiesOfClass(net.minecraft.world.entity.monster.cubemob.AbstractCubeMob.class,
				mob.getBoundingBox().inflate(lure.radius()), cube -> cube.getSize() == 1 && cube.distanceTo(mob) <= lure.radius()
						&& cube.distanceTo(mob) > 1.5F)) {
			net.minecraft.world.phys.Vec3 to = mob.position().subtract(cube.position()).multiply(1.0, 0.0, 1.0).normalize();
			cube.setDeltaMovement(cube.getDeltaMovement().add(to.scale(0.3)).add(0.0, cube.onGround() ? 0.3 : 0.0, 0.0));
			cube.setYRot((float) (Math.atan2(to.z, to.x) * 180.0 / Math.PI) - 90.0F);
			cube.needsSync = true;
			count++;
		}
		return count;
	}

	/**
	 * The key of the parents and the hatch rate of a sniffer egg item in its custom data.
	 */
	public static final String EGG_KEY = "originofspawns_egg";

	/**
	 * Writes the parents and the hatch rate on the egg item that the sniffer laid, and lays a second egg with the extra
	 * eggs effects.
	 */
	public static void onSnifferEgg(Mob mother, Mob partner, net.minecraft.world.entity.Entity egg, ServerLevel level) {
		if (!(egg instanceof net.minecraft.world.entity.item.ItemEntity item)) {
			return;
		}
		Breeding.Parents parents = Breeding.Parents.ofEgg(mother, partner);
		float hatchRate = (float) GeneEffects.of(mother).filter(GeneEffect.HatchRate.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.HatchRate) effect).multiplier()).max().orElse(1.0);
		var tag = new net.minecraft.nbt.CompoundTag();
		Breeding.Parents.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, parents).result()
				.ifPresent(encoded -> tag.put("parents", encoded));
		tag.putFloat("hatch_rate", hatchRate);
		ItemStack stack = item.getItem();
		net.minecraft.world.item.component.CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> data.put(EGG_KEY, tag));
		item.setItem(stack);
		int extra = 0;
		for (GeneEffect effect : GeneEffects.of(mother).toList()) {
			if (effect instanceof GeneEffect.ExtraEggs eggs && mother.getRandom().nextFloat() < eggs.chance()) {
				extra += eggs.count();
			}
		}
		for (int i = 0; i < extra; i++) {
			var twin = new net.minecraft.world.entity.item.ItemEntity(level, item.getX(), item.getY(), item.getZ(), stack.copy());
			twin.setDefaultPickUpDelay();
			level.addFreshEntity(twin);
		}
	}

	/**
	 * Keeps the parents of an egg item that a player placed as an egg block, as a nest.
	 */
	public static void onEggPlaced(ServerLevel level, net.minecraft.core.BlockPos pos, ItemStack stack) {
		var data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return;
		}
		var tag = data.copyTag().getCompound(EGG_KEY).orElse(null);
		if (tag == null || tag.get("parents") == null) {
			return;
		}
		Breeding.Parents.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, tag.get("parents")).result()
				.ifPresent(parents -> EggNests.get(level.getServer()).put(level, pos, parents, false,
						tag.getFloatOr("hatch_rate", 1.0F)));
	}

	/**
	 * Returns the wait of one hatch stage of a sniffer egg with the hatch rate of its nest. The nest exists only after
	 * the first stage starts, so the two later stages are shorter, and the whole hatch takes the vanilla time divided
	 * by the hatch rate.
	 */
	public static int hatchStageDelay(ServerLevel level, net.minecraft.core.BlockPos pos, int delay) {
		float rate = EggNests.get(level.getServer()).find(level, pos).map(EggNests.Entry::hatchRate).orElse(1.0F);
		if (rate <= 1.0F) {
			return delay;
		}
		// The first stage takes s, the two later stages take s / x each: s + 2 s / x = 3 s / rate.
		double rest = 3.0 / rate - 1.0;
		return rest <= 0.05 ? 1 : (int) Math.max(1, Math.round(delay * rest / 2.0));
	}

	/**
	 * Multiplies a new dig wait of the sniffer by its dig wait genes, one time for each wait.
	 *
	 * @return true if the wait changed now
	 */
	public static boolean scaleDigWait(net.minecraft.world.entity.animal.sniffer.Sniffer sniffer) {
		var brain = sniffer.getBrain();
		var cooldown = net.minecraft.world.entity.ai.memory.MemoryModuleType.SNIFF_COOLDOWN;
		if (!brain.hasMemoryValue(cooldown)) {
			sniffer.removeAttached(ModAttachments.DIG_SCALED);
			return false;
		}
		if (sniffer.getAttachedOrElse(ModAttachments.DIG_SCALED, false)) {
			return false;
		}
		sniffer.setAttached(ModAttachments.DIG_SCALED, true);
		double multiplier = 1.0;
		for (GeneEffect effect : GeneEffects.of(sniffer).toList()) {
			if (effect instanceof GeneEffect.DigWait wait) {
				multiplier *= wait.multiplier();
			}
		}
		if (multiplier == 1.0) {
			return false;
		}
		long left = brain.getTimeUntilExpiry(cooldown);
		brain.setMemoryWithExpiry(cooldown, net.minecraft.util.Unit.INSTANCE, Math.max(1L, Math.round(left * multiplier)));
		return true;
	}

	/**
	 * Changes the items of a sniffer dig with its dig loot genes: a pitcher pod in place of a torchflower seed, a second
	 * item, and a pottery sherd.
	 */
	static void digDrops(Mob sniffer, List<ItemStack> drops) {
		var random = sniffer.getRandom();
		for (GeneEffect effect : GeneEffects.of(sniffer).toList()) {
			if (!(effect instanceof GeneEffect.DigLoot loot)) {
				continue;
			}
			if (loot.pitcherWeight() > 1.0F) {
				// A torchflower seed turns into a pitcher pod with the chance that makes the pods weight times as common.
				float swap = (loot.pitcherWeight() - 1.0F) / (loot.pitcherWeight() + 1.0F);
				for (int i = 0; i < drops.size(); i++) {
					if (drops.get(i).is(net.minecraft.world.item.Items.TORCHFLOWER_SEEDS) && random.nextFloat() < swap) {
						drops.set(i, new ItemStack(net.minecraft.world.item.Items.PITCHER_POD, drops.get(i).getCount()));
					}
				}
			}
			if (random.nextFloat() < loot.doubleChance() && !drops.isEmpty()) {
				drops.add(new ItemStack(random.nextBoolean() ? net.minecraft.world.item.Items.TORCHFLOWER_SEEDS
						: net.minecraft.world.item.Items.PITCHER_POD));
			}
			if (random.nextFloat() < loot.sherdChance()) {
				List<net.minecraft.world.item.Item> sherds = net.minecraft.core.registries.BuiltInRegistries.ITEM.stream()
						.filter(item -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getPath()
								.endsWith("_pottery_sherd")).toList();
				if (!sherds.isEmpty()) {
					drops.add(new ItemStack(sherds.get(random.nextInt(sherds.size()))));
				}
			}
		}
	}

	/**
	 * Shoves the nearest hostile mob in the radius away from the mob, one time in each cooldown.
	 *
	 * @return the mob that the shove moved, or null
	 */
	public static Mob shove(Mob mob, ServerLevel level, GeneEffect.Shove shove) {
		long now = level.getGameTime();
		Long last = mob.getAttached(ModAttachments.SHOVE_AT);
		if (last != null && now - last < shove.cooldownSeconds() * 20.0F) {
			return null;
		}
		Mob target = level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(shove.radius()),
				other -> other instanceof net.minecraft.world.entity.monster.Enemy && other.isAlive()
						&& other.distanceTo(mob) <= shove.radius())
				.stream().min(java.util.Comparator.comparingDouble(other -> other.distanceTo(mob))).orElse(null);
		if (target == null) {
			return null;
		}
		mob.setAttached(ModAttachments.SHOVE_AT, now);
		net.minecraft.world.phys.Vec3 away = target.position().subtract(mob.position()).multiply(1.0, 0.0, 1.0);
		if (away.lengthSqr() < 1.0E-4) {
			away = new net.minecraft.world.phys.Vec3(1.0, 0.0, 0.0);
		}
		// A push of 0.3 for each block, as a knockback.
		target.setDeltaMovement(away.normalize().scale(shove.push() * 0.3).add(0.0, 0.3, 0.0));
		target.needsSync = true;
		return target;
	}

	/**
	 * Turns the dirt or stone block under the mob to moss, one time in each interval, if the block has sky above the
	 * mob or the mob is in a cave.
	 *
	 * @return true if a block turned to moss now
	 */
	public static boolean mossSpread(Mob mob, ServerLevel level, GeneEffect.MossSpread moss) {
		long now = level.getGameTime();
		long last = mob.getAttachedOrElse(ModAttachments.MOSS_AT, -1L);
		if (last < 0L) {
			mob.setAttached(ModAttachments.MOSS_AT, now);
			return false;
		}
		if (now - last < moss.intervalSeconds() * 20.0F) {
			return false;
		}
		net.minecraft.core.BlockPos below = mob.blockPosition().below();
		var state = level.getBlockState(below);
		boolean ground = state.is(net.minecraft.tags.BlockTags.DIRT) || state.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)
				|| state.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD);
		boolean open = level.canSeeSky(mob.blockPosition()) || mob.getY() < level.getSeaLevel();
		mob.setAttached(ModAttachments.MOSS_AT, now);
		if (ground && open) {
			level.setBlockAndUpdate(below, net.minecraft.world.level.block.Blocks.MOSS_BLOCK.defaultBlockState());
			return true;
		}
		return false;
	}

	/**
	 * Sends an idle sniffer to the nearest suspicious sand or gravel in the radius, and lets it sniff there.
	 *
	 * @return the place of the block that it found, or null
	 */
	public static net.minecraft.core.BlockPos scentFind(Mob mob, ServerLevel level, GeneEffect.ScentFind scent) {
		if (!(mob instanceof net.minecraft.world.entity.animal.sniffer.Sniffer sniffer)) {
			return null;
		}
		int r = (int) Math.ceil(scent.radius());
		net.minecraft.core.BlockPos found = null;
		double best = Double.MAX_VALUE;
		for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(
				mob.blockPosition().offset(-r, -4, -r), mob.blockPosition().offset(r, 4, r))) {
			var state = level.getBlockState(pos);
			if (state.is(net.minecraft.world.level.block.Blocks.SUSPICIOUS_SAND)
					|| state.is(net.minecraft.world.level.block.Blocks.SUSPICIOUS_GRAVEL)) {
				double distance = pos.distToCenterSqr(mob.position());
				if (distance < best && distance <= scent.radius() * scent.radius()) {
					best = distance;
					found = pos.immutable();
				}
			}
		}
		if (found == null) {
			return null;
		}
		if (best > 6.25) {
			mob.getNavigation().moveTo(found.getX() + 0.5, found.getY() + 1.0, found.getZ() + 0.5, 1.0);
		} else {
			mob.getNavigation().stop();
			mob.getLookControl().setLookAt(found.getX() + 0.5, found.getY() + 0.5, found.getZ() + 0.5);
			sniffer.transitionTo(net.minecraft.world.entity.animal.sniffer.Sniffer.State.SNIFFING);
		}
		return found;
	}

	/**
	 * Keeps the unroll time of an armadillo, and makes its roll longer with its roll time genes, one time for each roll,
	 * when the danger goes.
	 *
	 * @return true if the roll got longer now
	 */
	public static boolean armadilloTick(net.minecraft.world.entity.animal.armadillo.Armadillo armadillo, ServerLevel level) {
		var state = armadillo.getState();
		if (state == net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState.UNROLLING) {
			armadillo.setAttached(ModAttachments.UNROLL_AT, level.getGameTime());
		}
		if (state == net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState.IDLE) {
			armadillo.removeAttached(ModAttachments.ROLL_EXTENDED);
			return false;
		}
		var danger = net.minecraft.world.entity.ai.memory.MemoryModuleType.DANGER_DETECTED_RECENTLY;
		double multiplier = GeneEffects.of(armadillo).filter(GeneEffect.RollTime.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.RollTime) effect).multiplier()).max().orElse(1.0);
		if (multiplier <= 1.0 || state != net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState.SCARED
				|| armadillo.getAttachedOrElse(ModAttachments.ROLL_EXTENDED, false)
				|| !armadillo.getBrain().hasMemoryValue(danger)) {
			return false;
		}
		long left = armadillo.getBrain().getTimeUntilExpiry(danger);
		// The danger memory lasts 80 ticks after the last danger. The armadillo unrolls near its end.
		if (left > net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState.UNROLLING.animationDuration() + 2) {
			return false;
		}
		armadillo.setAttached(ModAttachments.ROLL_EXTENDED, true);
		armadillo.getBrain().setMemoryWithExpiry(danger, true, left + Math.round(80.0 * (multiplier - 1.0)));
		return true;
	}

	/**
	 * Drops the brush drops of an armadillo after a brush gave its scute.
	 */
	public static void onBrushed(Mob armadillo) {
		if (armadillo.level() instanceof ServerLevel level) {
			GeneEffects.of(armadillo).filter(GeneEffect.BrushDrops.class::isInstance).map(GeneEffect.BrushDrops.class::cast)
					.forEach(brush -> armadillo.spawnAtLocation(level,
							new ItemStack(net.minecraft.world.item.Items.ARMADILLO_SCUTE, brush.count())));
		}
	}

	/**
	 * Sends the mob to the nearest of the mobs in the radius, and hits it when it is in 1.5 blocks.
	 *
	 * @return the mob that took a hit now, or null
	 */
	public static net.minecraft.world.entity.LivingEntity bugLick(Mob mob, ServerLevel level, GeneEffect.BugLick lick) {
		var bug = level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, mob.getBoundingBox().inflate(lick.radius()),
				other -> other.isAlive() && lick.mobs().contains(other.getType().builtInRegistryHolder())
						&& other.distanceTo(mob) <= lick.radius())
				.stream().min(java.util.Comparator.comparingDouble(other -> other.distanceTo(mob))).orElse(null);
		if (bug == null) {
			return null;
		}
		if (bug.distanceTo(mob) > 1.5F) {
			mob.getNavigation().moveTo(bug, 1.2);
			return null;
		}
		bug.hurtServer(level, level.damageSources().mobAttack(mob), lick.damage());
		return bug;
	}

	/**
	 * Gives the effect to the mobs of the aura in its radius.
	 *
	 * @return the count of mobs that got the effect now
	 */
	public static int mobAura(Mob mob, ServerLevel level, GeneEffect.MobAura aura) {
		int count = 0;
		for (var other : level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
				mob.getBoundingBox().inflate(aura.radius()), other -> other != mob
						&& aura.mobs().contains(other.getType().builtInRegistryHolder()) && other.distanceTo(mob) <= aura.radius())) {
			other.addEffect(new MobEffectInstance(aura.effect(), Math.round(aura.seconds() * 20.0F), aura.amplifier()), mob);
			count++;
		}
		return count;
	}

	/**
	 * Decides what an armadillo with a den run gene does when a threat makes it roll up: it runs to den ground in the
	 * radius, or digs in when it stands on den ground.
	 *
	 * @return true if the armadillo rolls up as in vanilla
	 */
	public static boolean denRun(Mob armadillo) {
		if (!(armadillo.level() instanceof ServerLevel level)) {
			return true;
		}
		GeneEffect.DenRun run = GeneEffects.of(armadillo).filter(GeneEffect.DenRun.class::isInstance)
				.map(GeneEffect.DenRun.class::cast).findFirst().orElse(null);
		if (run == null) {
			return true;
		}
		net.minecraft.core.BlockPos below = armadillo.blockPosition().below();
		if (level.getBlockState(below).is(run.blocks())) {
			for (Mob hunter : level.getEntitiesOfClass(Mob.class, armadillo.getBoundingBox().inflate(32.0),
					other -> other.getTarget() == armadillo)) {
				hunter.setTarget(null);
			}
			armadillo.setAttached(ModAttachments.DUG_IN_UNTIL, level.getGameTime() + Math.round(run.seconds() * 20.0F));
			level.levelEvent(2001, below, net.minecraft.world.level.block.Block.getId(level.getBlockState(below)));
			return true;
		}
		int r = (int) Math.ceil(run.radius());
		net.minecraft.core.BlockPos found = null;
		double best = Double.MAX_VALUE;
		for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(
				armadillo.blockPosition().offset(-r, -2, -r), armadillo.blockPosition().offset(r, 1, r))) {
			if (level.getBlockState(pos).is(run.blocks()) && level.getBlockState(pos.above()).isAir()) {
				double distance = pos.distToCenterSqr(armadillo.position());
				if (distance < best && distance <= run.radius() * run.radius()) {
					best = distance;
					found = pos.immutable();
				}
			}
		}
		if (found == null) {
			return true;
		}
		armadillo.getNavigation().moveTo(found.getX() + 0.5, found.getY() + 1.0, found.getZ() + 0.5, 1.5);
		return false;
	}

	/**
	 * Gives the mob Speed, and sends it to the nearest lava in the radius.
	 *
	 * @return the place of the lava, or null
	 */
	public static net.minecraft.core.BlockPos feverRun(Mob mob, ServerLevel level, GeneEffect.FeverRun fever) {
		mob.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.SPEED, Math.round(fever.seconds() * 20.0F)));
		int r = (int) Math.ceil(fever.radius());
		net.minecraft.core.BlockPos found = null;
		double best = Double.MAX_VALUE;
		for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(
				mob.blockPosition().offset(-r, -3, -r), mob.blockPosition().offset(r, 3, r))) {
			if (level.getFluidState(pos).is(net.minecraft.tags.FluidTags.LAVA)) {
				double distance = pos.distToCenterSqr(mob.position());
				if (distance < best && distance <= fever.radius() * fever.radius()) {
					best = distance;
					found = pos.immutable();
				}
			}
		}
		if (found != null) {
			mob.getNavigation().moveTo(found.getX() + 0.5, found.getY(), found.getZ() + 0.5, 1.3);
		}
		return found;
	}

	/**
	 * Makes a wild mob angry at the nearest player that swims in the radius.
	 *
	 * @return the player, or null
	 */
	public static Player chargeSwimmers(Mob mob, ServerLevel level, GeneEffect.ChargeSwimmers charge) {
		if (mob instanceof net.minecraft.world.entity.TamableAnimal pet && pet.isTame()) {
			return null;
		}
		Player swimmer = level.getNearestPlayer(mob.getX(), mob.getY(), mob.getZ(), charge.radius(),
				player -> player instanceof Player other && other.isInWater() && !other.isCreative() && !other.isSpectator());
		if (swimmer != null) {
			mob.getBrain().setMemoryWithExpiry(net.minecraft.world.entity.ai.memory.MemoryModuleType.ANGRY_AT,
					swimmer.getUUID(), 400L);
		}
		return swimmer;
	}

	/**
	 * Gives the player that got off the mob the dismount effects of the mob.
	 */
	public static void onDismount(net.minecraft.world.entity.Entity vehicle, net.minecraft.world.entity.Entity passenger) {
		if (vehicle instanceof Mob mob && passenger instanceof Player player && !mob.level().isClientSide()) {
			GeneEffects.of(mob).filter(GeneEffect.DismountEffect.class::isInstance).map(GeneEffect.DismountEffect.class::cast)
					.forEach(dismount -> player.addEffect(new MobEffectInstance(dismount.effect(),
							Math.round(dismount.seconds() * 20.0F)), mob));
		}
	}

	/**
	 * Runs the sulfur cube genes each second: the block power and the contact burn.
	 */
	public static void sulfurTick(net.minecraft.world.entity.monster.cubemob.SulfurCube cube, ServerLevel level) {
		ItemStack block = cube.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.BODY);
		for (GeneEffect effect : GeneEffects.of(cube).toList()) {
			if (effect instanceof GeneEffect.BlockPower power && !block.isEmpty()) {
				for (var archetype : cube.matchingArchetypes(block)) {
					for (var entry : archetype.attributeModifiers()) {
						var attribute = cube.getAttribute(entry.attribute());
						var modifier = entry.modifier();
						if (attribute != null) {
							attribute.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
									modifier.id(), modifier.amount() * power.multiplier(), modifier.operation()));
						}
					}
				}
			} else if (effect instanceof GeneEffect.ContactBurn burn && block.isEmpty()) {
				for (var other : level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
						cube.getBoundingBox().inflate(0.2), other -> other != cube && other.isAlive())) {
					other.hurtServer(level, level.damageSources().hotFloor(), burn.damage());
				}
			}
		}
	}

	/**
	 * Returns true if the shears take the block out now. With shear cuts, each cut before the last only plays the sound.
	 */
	public static boolean shearCut(Mob cube) {
		int cuts = GeneEffects.of(cube).filter(GeneEffect.ShearCuts.class::isInstance)
				.mapToInt(effect -> ((GeneEffect.ShearCuts) effect).cuts()).max().orElse(1);
		int done = cube.getAttachedOrElse(ModAttachments.SHEAR_CUTS, 0) + 1;
		if (done < cuts) {
			cube.setAttached(ModAttachments.SHEAR_CUTS, done);
			cube.playSound(net.minecraft.sounds.SoundEvents.SHEEP_SHEAR);
			return false;
		}
		cube.removeAttached(ModAttachments.SHEAR_CUTS);
		return true;
	}

	/**
	 * Drops the block of an explosive sulfur cube with a seal gene when it explodes.
	 */
	public static void sealBlock(Mob cube) {
		ItemStack block = cube.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.BODY);
		if (!block.isEmpty() && cube.level() instanceof ServerLevel level
				&& GeneEffects.of(cube).anyMatch(GeneEffect.SealBlock.class::isInstance)) {
			cube.spawnAtLocation(level, block.copy());
			cube.setItemSlot(net.minecraft.world.entity.EquipmentSlot.BODY, ItemStack.EMPTY);
		}
	}
}
