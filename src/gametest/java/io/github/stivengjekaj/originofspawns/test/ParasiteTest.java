package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.List;

import io.github.stivengjekaj.originofspawns.definition.DeathCondition;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.Parasites;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModGameRules;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the parasites: the base state, the cure with milk, the counter genes, the jump, the new parasite of a dense
 * group, the gamerule, the parasite death, and the effects of the kinds.
 */
public class ParasiteTest {
	/** The environment of the dense group test, so that its check of the whole level does not reach other tests. */
	private static final String PARASITES = "originofspawns_test:parasites";

	private static <T extends Mob> T mob(GameTestHelper helper, EntityType<T> type, Vec3 pos, String... genes) {
		T mob = type.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		mob.snapTo(helper.absoluteVec(pos), 0.0F, 0.0F);
		mob.setNoAi(true);
		mob.setPersistenceRequired();
		mob.setAttached(ModAttachments.GENES, new CarriedGenes(java.util.Arrays.stream(genes)
				.map(gene -> Identifier.fromNamespaceAndPath("originofspawns_test", gene)).toList()));
		helper.getLevel().addFreshEntity(mob);
		return mob;
	}

	@GameTest
	public void aParasiteWeakensTheMobUntilMilkCuresIt(GameTestHelper helper) {
		var cow = mob(helper, EntityTypes.COW, new Vec3(2.5, 1.0, 2.5));
		double health = cow.getMaxHealth();
		double speed = cow.getAttributeValue(Attributes.MOVEMENT_SPEED);
		helper.assertTrue(Parasites.infect(cow, helper.getLevel()), "the cow catches a parasite");
		helper.assertValueEqual(Parasites.kindOf(cow).orElseThrow(), Parasites.Kind.WARBLE_FLY, "a cow gets the Warble Fly");
		helper.assertTrue(Math.abs(cow.getMaxHealth() - health * 0.8) < 1.0E-4, "20% less maximum health");
		helper.assertTrue(Math.abs(cow.getAttributeValue(Attributes.MOVEMENT_SPEED) - speed * 0.9) < 1.0E-4, "10% slower");
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.MILK_BUCKET));
		Parasites.cureWithMilk(player, cow, InteractionHand.MAIN_HAND, helper.getLevel());
		helper.assertFalse(Parasites.has(cow), "the milk cures the cow");
		helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "the player gets the empty bucket");
		helper.assertTrue(Math.abs(cow.getMaxHealth() - health) < 1.0E-4, "the health comes back");
		helper.succeed();
	}

	@GameTest
	public void aCuredMobCannotCatchAParasiteForOneDay(GameTestHelper helper) {
		var cow = mob(helper, EntityTypes.COW, new Vec3(2.5, 1.0, 2.5));
		long now = helper.getLevel().getGameTime();
		helper.assertTrue(Parasites.infect(cow, helper.getLevel()), "the cow catches a parasite");
		Parasites.cure(cow);
		helper.assertValueEqual(cow.getAttached(ModAttachments.PARASITE_IMMUNE_UNTIL), now + Parasites.IMMUNE_TICKS,
				"the cow is immune for one day");
		helper.assertFalse(Parasites.infect(cow, helper.getLevel()), "an immune cow catches no parasite");
		// The day ends: the immunity ends now.
		cow.setAttached(ModAttachments.PARASITE_IMMUNE_UNTIL, now);
		helper.assertTrue(Parasites.infect(cow, helper.getLevel()), "after the day the cow can catch a parasite again");
		helper.succeed();
	}

	@GameTest
	public void aSpeciesWithNoKindCatchesNoParasite(GameTestHelper helper) {
		var trader = mob(helper, EntityTypes.WANDERING_TRADER, new Vec3(2.5, 1.0, 2.5));
		helper.assertFalse(Parasites.infect(trader, helper.getLevel()), "the wandering trader has no parasite kind");
		helper.succeed();
	}

	@GameTest
	public void eachCounterGeneDividesTheChance(GameTestHelper helper) {
		var plain = mob(helper, EntityTypes.COW, new Vec3(1.5, 1.0, 1.5));
		var one = mob(helper, EntityTypes.COW, new Vec3(3.5, 1.0, 1.5), "test_cow_parasite_a");
		var two = mob(helper, EntityTypes.COW, new Vec3(5.5, 1.0, 1.5), "test_cow_parasite_a", "test_cow_parasite_b");
		helper.assertValueEqual(Parasites.catchChance(plain, 0.1F), 0.1F, "no counter gene");
		helper.assertValueEqual(Parasites.catchChance(one, 0.1F), 0.1F / Parasites.COUNTER_DIVISOR,
				"one counter gene divides the chance");
		helper.assertValueEqual(Parasites.catchChance(two, 0.1F), 0.1F / (Parasites.COUNTER_DIVISOR * Parasites.COUNTER_DIVISOR),
				"two counter genes divide it two times");
		helper.succeed();
	}

	@GameTest
	public void aParasiteJumpsOnlyToItsOwnSpeciesNearby(GameTestHelper helper) {
		var level = helper.getLevel();
		var host = mob(helper, EntityTypes.COW, new Vec3(2.5, 1.0, 2.5));
		var sheep = mob(helper, EntityTypes.SHEEP, new Vec3(3.5, 1.0, 2.5));
		Parasites.infect(host, level);
		helper.assertTrue(Parasites.jump(host, level, 0.0F) == null, "no cow near: the sheep does not catch it");
		var cow = mob(helper, EntityTypes.COW, new Vec3(4.5, 1.0, 2.5));
		helper.assertTrue(Parasites.jump(host, level, Parasites.JUMP_CHANCE + 0.01F) == null, "a roll over the chance is no jump");
		helper.assertValueEqual(Parasites.jump(host, level, Parasites.JUMP_CHANCE - 0.01F), cow,
				"a roll under the chance jumps to the cow");
		helper.assertFalse(Parasites.has(sheep), "the sheep has no parasite");
		helper.succeed();
	}

	@GameTest
	public void theGameruleStopsNewParasites(GameTestHelper helper) {
		var level = helper.getLevel();
		var host = mob(helper, EntityTypes.COW, new Vec3(2.5, 1.0, 2.5));
		var cow = mob(helper, EntityTypes.COW, new Vec3(3.5, 1.0, 2.5));
		Parasites.infect(host, level);
		level.getGameRules().set(ModGameRules.PARASITES, false, level.getServer());
		try {
			helper.assertTrue(Parasites.jump(host, level, 0.0F) == null, "with the gamerule off, no jump");
			helper.assertTrue(Parasites.has(host), "the host keeps its parasite");
		} finally {
			level.getGameRules().set(ModGameRules.PARASITES, true, level.getServer());
		}
		helper.assertFalse(Parasites.has(cow), "the cow stays clean");
		helper.succeed();
	}

	@GameTest(environment = PARASITES, maxTicks = 100)
	public void aDenseGroupCatchesAParasite(GameTestHelper helper) {
		var level = helper.getLevel();
		List<Mob> herd = new ArrayList<>();
		for (int i = 0; i < 12; i++) {
			herd.add(mob(helper, EntityTypes.COW, new Vec3(1.5 + i % 4, 1.0, 1.5 + i / 4)));
		}
		List<Mob> caught = List.of();
		for (int i = 0; i < 300 && caught.isEmpty(); i++) {
			caught = Parasites.checkDenseGroups(level);
		}
		helper.assertValueEqual(caught.size(), 1, "one member of the dense group catches a parasite");
		helper.assertTrue(herd.contains(caught.getFirst()), "a member of the herd");
		helper.assertTrue(Parasites.checkDenseGroups(level).isEmpty(), "a group with a parasite gets no second new one");
		helper.succeed();
	}

	@GameTest
	public void aDeathWithAParasiteCountsForItsPressure(GameTestHelper helper) {
		var level = helper.getLevel();
		var cow = mob(helper, EntityTypes.COW, new Vec3(2.5, 1.0, 2.5));
		helper.assertFalse(Evolution.facts(cow, level.damageSources().generic(), level).contains(DeathCondition.PARASITE),
				"a clean cow");
		Parasites.infect(cow, level);
		helper.assertTrue(Evolution.facts(cow, level.damageSources().generic(), level).contains(DeathCondition.PARASITE),
				"a cow with a parasite");
		helper.succeed();
	}

	@GameTest
	public void sporeBlightJumpsAtTheDeathOfItsHost(GameTestHelper helper) {
		var level = helper.getLevel();
		var host = mob(helper, EntityTypes.SPIDER, new Vec3(2.5, 1.0, 2.5));
		var other = mob(helper, EntityTypes.SPIDER, new Vec3(4.5, 1.0, 2.5));
		Parasites.infect(host, level);
		Parasites.onDeath(host, level);
		helper.assertTrue(Parasites.has(other), "the spore blight jumps to the spider in 4 blocks");
		helper.succeed();
	}

	@GameTest
	public void theKindsChangeTheirHosts(GameTestHelper helper) {
		var level = helper.getLevel();
		var cow = mob(helper, EntityTypes.COW, new Vec3(1.5, 1.0, 1.5));
		var chicken = mob(helper, EntityTypes.CHICKEN, new Vec3(3.5, 1.0, 1.5));
		var creeper = mob(helper, EntityTypes.CREEPER, new Vec3(5.5, 1.0, 1.5));
		var villager = mob(helper, EntityTypes.VILLAGER, new Vec3(1.5, 1.0, 4.5));
		var cod = mob(helper, EntityTypes.COD, new Vec3(3.5, 1.0, 4.5));
		for (Mob mob : List.of(cow, chicken, creeper, villager, cod)) {
			Parasites.infect(mob, level);
		}
		List<ItemStack> drops = new ArrayList<>(List.of(new ItemStack(Items.LEATHER, 2), new ItemStack(Items.BEEF, 1)));
		Parasites.takeMainDrop(cow, drops);
		helper.assertValueEqual(drops.getFirst().getCount(), 1, "the Warble Fly takes one leather");
		helper.assertValueEqual(Parasites.eggTime(chicken, 6000), 12000, "the Feather Louse makes eggs 2 times slower");
		helper.assertValueEqual(Parasites.fuseTicks(creeper, 30), 40, "the Rot Mold makes the fuse 10 ticks longer");
		helper.assertValueEqual(Parasites.restocks(villager, 2), 1, "the Ague takes one restock");
		helper.assertValueEqual(Parasites.dryAir(cod, 100), 99, "the Gill Fluke dries the fish 2 times faster");
		helper.assertValueEqual(Parasites.eggTime(cow, 6000), 6000, "another kind does not change the eggs");
		helper.succeed();
	}
}
