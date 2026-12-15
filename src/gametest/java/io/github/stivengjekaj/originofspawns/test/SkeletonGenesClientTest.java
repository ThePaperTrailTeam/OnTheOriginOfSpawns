package io.github.stivengjekaj.originofspawns.test;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.List;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;

import io.github.stivengjekaj.originofspawns.client.render.GeneModelLayer;
import io.github.stivengjekaj.originofspawns.client.render.GeneTextures;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.SlimeOuterLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.GhastRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Shows skeletons with genes, and checks that the skeleton species get the textures with the gene marks. From left
 * to right: a plain skeleton, a skeleton with Venomtip and High Ground, a skeleton with Barrage and Soulfire, a
 * stray with Venomtip and gray cloth, and a wither skeleton with the Executioner hood and Ember Eyes. The gene models
 * of the wither skeleton must grow with its larger body. A bogged with Venomtip and gray cloth
 * stands at the far left. After the screenshot, a parched with a test gene checks the parched region map and the
 * gene model layer.
 */
public class SkeletonGenesClientTest implements FabricClientGameTest {
	private static Identifier gene(String name) {
		return Identifier.fromNamespaceAndPath("originofspawns", name);
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			// At night the skeletons do not burn.
			singleplayer.getServer().runCommand("time set midnight");
			context.runOnClient(client -> client.options.gamma().set(1.0));
			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				player.connection.teleport(player.getX(), player.getY(), player.getZ(), 0.0F, 15.0F);
				Vec3 front = player.position().add(0.0, 0.0, 3.5);
				spawn(player, EntityTypes.SKELETON, front.add(2.4, 0.0, 0.0), List.of());
				spawn(player, EntityTypes.SKELETON, front.add(1.2, 0.0, 0.0), List.of(gene("venomtip"), gene("high_ground")));
				spawn(player, EntityTypes.SKELETON, front, List.of(gene("barrage"), gene("soulfire")));
				spawn(player, EntityTypes.STRAY, front.add(-1.2, 0.0, 0.0), List.of(gene("venomtip"),
						Identifier.fromNamespaceAndPath("originofspawns_test", "test_cloth_dye")));
				spawn(player, EntityTypes.WITHER_SKELETON, front.add(-2.6, 0.0, 0.4), List.of(gene("executioner"), gene("ember_eyes")));
				spawn(player, EntityTypes.PARCHED, front.add(-3.8, 0.0, 0.8), List.of(gene("venomtip")));
				spawn(player, EntityTypes.BOGGED, front.add(3.6, 0.0, 0.4), List.of(gene("venomtip"),
						Identifier.fromNamespaceAndPath("originofspawns_test", "test_cloth_dye")));
			});
			context.waitTicks(40);
			context.takeScreenshot("skeleton_genes");
			for (String texture : List.of("skeleton", "stray", "stray_overlay", "wither_skeleton", "bogged",
					"bogged_overlay", "parched")) {
				Identifier base = Identifier.withDefaultNamespace("textures/entity/skeleton/" + texture + ".png");
				if (!context.computeOnClient(client -> GeneTextures.wasBakedFrom(base))) {
					throw new AssertionError("No gene marks on " + base);
				}
			}
			checkMarkAndModel(context, singleplayer, EntityTypes.PARCHED, "test_parched_mark",
					Identifier.withDefaultNamespace("textures/entity/skeleton/parched.png"), "parched");
			checkMarkAndModel(context, singleplayer, EntityTypes.CREEPER, "test_creeper_mark",
					Identifier.withDefaultNamespace("textures/entity/creeper/creeper.png"), "creeper");
			checkMarkAndModel(context, singleplayer, EntityTypes.SPIDER, "test_spider_mark",
					Identifier.withDefaultNamespace("textures/entity/spider/spider.png"), "spider");
			checkMarkAndModel(context, singleplayer, EntityTypes.CAVE_SPIDER, "test_cave_spider_mark",
					Identifier.withDefaultNamespace("textures/entity/spider/cave_spider.png"), "spider");
			checkMarkAndModel(context, singleplayer, EntityTypes.PILLAGER, "test_pillager_mark",
					Identifier.withDefaultNamespace("textures/entity/illager/pillager.png"), "illager");
			checkMarkAndModel(context, singleplayer, EntityTypes.VINDICATOR, "test_vindicator_mark",
					Identifier.withDefaultNamespace("textures/entity/illager/vindicator.png"), "illager");
			checkMarkAndModel(context, singleplayer, EntityTypes.EVOKER, "test_evoker_mark",
					Identifier.withDefaultNamespace("textures/entity/illager/evoker.png"), "illager");
			// The witch gene model sits on the hat, a part of the head.
			checkMarkAndModel(context, singleplayer, EntityTypes.WITCH, "test_witch_mark",
					Identifier.withDefaultNamespace("textures/entity/witch/witch.png"), "witch");
			checkMarkAndModel(context, singleplayer, EntityTypes.ENDERMAN, "test_enderman_mark",
					Identifier.withDefaultNamespace("textures/entity/enderman/enderman.png"), "enderman");
			// The endermite gene model sits on segment1, the body.
			checkMarkAndModel(context, singleplayer, EntityTypes.ENDERMITE, "test_endermite_mark",
					Identifier.withDefaultNamespace("textures/entity/endermite/endermite.png"), "endermite");
			// The silverfish gene model sits on the first back layer, a part of the root.
			checkMarkAndModel(context, singleplayer, EntityTypes.SILVERFISH, "test_silverfish_mark",
					Identifier.withDefaultNamespace("textures/entity/silverfish/silverfish.png"), "silverfish");
			// The creaking gene model sits on the right arm, a part of the upper body.
			checkMarkAndModel(context, singleplayer, EntityTypes.CREAKING, "test_creaking_mark",
					Identifier.withDefaultNamespace("textures/entity/creaking/creaking.png"), "creaking");
			// The ravager gene model sits on the right horn, a part of the head in the neck.
			checkMarkAndModel(context, singleplayer, EntityTypes.RAVAGER, "test_ravager_mark",
					Identifier.withDefaultNamespace("textures/entity/illager/ravager.png"), "ravager");
			// The wolf gene model sits on the upper body, the mane of the wolf.
			checkMarkAndModel(context, singleplayer, EntityTypes.WOLF, "test_wolf_mark",
					Identifier.withDefaultNamespace("textures/entity/wolf/wolf.png"), "wolf");
			// The renderer of a wolf swaps to the baby model for a baby, so the baby wolves come in a second check.
			checkWolfTextures(context, singleplayer, "wild", "tame", "angry", "armor");
			checkWolfTextures(context, singleplayer, "baby");
			// The polar bear gene model sits on the body. The renderer swaps to the cub model for a cub, so the cub
			// comes in a check of its own after the adult.
			checkMarkAndModel(context, singleplayer, EntityTypes.POLAR_BEAR, "test_bear_mark",
					Identifier.withDefaultNamespace("textures/entity/bear/polarbear.png"), "polar_bear");
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.POLAR_BEAR, "test_bear_mark",
					Identifier.withDefaultNamespace("textures/entity/bear/polarbear_baby.png"));
			// The goat gene model sits on the body. The baby goat comes after the adult, as the polar bear cub.
			checkMarkAndModel(context, singleplayer, EntityTypes.GOAT, "test_goat_mark",
					Identifier.withDefaultNamespace("textures/entity/goat/goat.png"), "goat");
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.GOAT, "test_goat_mark",
					Identifier.withDefaultNamespace("textures/entity/goat/goat_baby.png"));
			// One cow region map serves the cow and the mooshroom. A calf has its own texture and gets no marks.
			checkMarkAndModel(context, singleplayer, EntityTypes.COW, "test_cow_mark",
					Identifier.withDefaultNamespace("textures/entity/cow/cow_temperate.png"), "cow");
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.COW, "test_cow_mark",
					Identifier.withDefaultNamespace("textures/entity/cow/cow_temperate_baby.png"));
			checkMarkAndModel(context, singleplayer, EntityTypes.MOOSHROOM, "test_cow_mark",
					Identifier.withDefaultNamespace("textures/entity/cow/mooshroom_red.png"), "cow");
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.MOOSHROOM, "test_cow_mark",
					Identifier.withDefaultNamespace("textures/entity/cow/mooshroom_red_baby.png"));
			// The sheep has marks on its skin and on its wool, before the dye. A lamb gets none.
			checkMark(context, singleplayer, EntityTypes.SHEEP, "test_sheep_mark",
					Identifier.withDefaultNamespace("textures/entity/sheep/sheep.png"), "sheep", false);
			checkSheepWoolUsesTheGeneTexture(context);
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.SHEEP, "test_sheep_mark",
					Identifier.withDefaultNamespace("textures/entity/sheep/sheep_baby.png"));
			checkMark(context, singleplayer, EntityTypes.PIG, "test_pig_mark",
					Identifier.withDefaultNamespace("textures/entity/pig/pig_temperate.png"), "pig", false);
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.PIG, "test_pig_mark",
					Identifier.withDefaultNamespace("textures/entity/pig/pig_temperate_baby.png"));
			checkMarkAndModel(context, singleplayer, EntityTypes.CHICKEN, "test_chicken_mark",
					Identifier.withDefaultNamespace("textures/entity/chicken/chicken_temperate.png"), "chicken");
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.CHICKEN, "test_chicken_mark",
					Identifier.withDefaultNamespace("textures/entity/chicken/chicken_temperate_baby.png"));
			// One horse region map serves the horse, the donkey, and the mule. A new horse has the white coat.
			checkMark(context, singleplayer, EntityTypes.HORSE, "test_horse_mark",
					Identifier.withDefaultNamespace("textures/entity/horse/horse_white.png"), "horse", false);
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.HORSE, "test_horse_mark",
					Identifier.withDefaultNamespace("textures/entity/horse/horse_white_baby.png"));
			checkMark(context, singleplayer, EntityTypes.DONKEY, "test_horse_mark",
					Identifier.withDefaultNamespace("textures/entity/horse/donkey.png"), "horse", false);
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.DONKEY, "test_horse_mark",
					Identifier.withDefaultNamespace("textures/entity/horse/donkey_baby.png"));
			checkMark(context, singleplayer, EntityTypes.MULE, "test_horse_mark",
					Identifier.withDefaultNamespace("textures/entity/horse/mule.png"), "horse", false);
			checkMarkAndModel(context, singleplayer, EntityTypes.CAMEL, "test_camel_mark",
					Identifier.withDefaultNamespace("textures/entity/camel/camel.png"), "camel");
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.CAMEL, "test_camel_mark",
					Identifier.withDefaultNamespace("textures/entity/camel/camel_baby.png"));
			// A cat from the command has the black variant. The ocelot uses the cat region map.
			checkMarkAndModel(context, singleplayer, EntityTypes.CAT, "test_cat_mark",
					Identifier.withDefaultNamespace("textures/entity/cat/cat_black.png"), "cat");
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.CAT, "test_cat_mark",
					Identifier.withDefaultNamespace("textures/entity/cat/cat_black_baby.png"));
			checkMarkAndModel(context, singleplayer, EntityTypes.OCELOT, "test_ocelot_mark",
					Identifier.withDefaultNamespace("textures/entity/cat/ocelot.png"), "cat");
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.OCELOT, "test_ocelot_mark",
					Identifier.withDefaultNamespace("textures/entity/cat/ocelot_baby.png"));
			// A rabbit from the command has the brown variant. The test model sits on a haunch, a part of the hind leg.
			checkMarkAndModel(context, singleplayer, EntityTypes.RABBIT, "test_rabbit_mark",
					Identifier.withDefaultNamespace("textures/entity/rabbit/rabbit_brown.png"), "rabbit");
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.RABBIT, "test_rabbit_mark",
					Identifier.withDefaultNamespace("textures/entity/rabbit/rabbit_brown_baby.png"));
			// A fox from the command has the red variant.
			checkMarkAndModel(context, singleplayer, EntityTypes.FOX, "test_fox_mark",
					Identifier.withDefaultNamespace("textures/entity/fox/fox.png"), "fox");
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.FOX, "test_fox_mark",
					Identifier.withDefaultNamespace("textures/entity/fox/fox_baby.png"));
			checkMarkAndModel(context, singleplayer, EntityTypes.TURTLE, "test_turtle_mark",
					Identifier.withDefaultNamespace("textures/entity/turtle/turtle.png"), "turtle");
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.TURTLE, "test_turtle_mark",
					Identifier.withDefaultNamespace("textures/entity/turtle/turtle_baby.png"));
			// An axolotl from the command has the lucy variant. No axolotl gene has a model.
			checkMark(context, singleplayer, EntityTypes.AXOLOTL, "test_axolotl_mark",
					Identifier.withDefaultNamespace("textures/entity/axolotl/axolotl_lucy.png"), "axolotl", false);
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.AXOLOTL, "test_axolotl_mark",
					Identifier.withDefaultNamespace("textures/entity/axolotl/axolotl_lucy_baby.png"));
			// A frog from the command has the temperate variant. A frog has no baby; the tadpole shows no marks.
			checkMarkAndModel(context, singleplayer, EntityTypes.FROG, "test_frog_mark",
					Identifier.withDefaultNamespace("textures/entity/frog/frog_temperate.png"), "frog");
			checkMark(context, singleplayer, EntityTypes.SNIFFER, "test_sniffer_mark",
					Identifier.withDefaultNamespace("textures/entity/sniffer/sniffer.png"), "sniffer", false);
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.SNIFFER, "test_sniffer_mark",
					Identifier.withDefaultNamespace("textures/entity/sniffer/snifflet.png"));
			checkMarkAndModel(context, singleplayer, EntityTypes.ARMADILLO, "test_armadillo_mark",
					Identifier.withDefaultNamespace("textures/entity/armadillo/armadillo.png"), "armadillo");
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.ARMADILLO, "test_armadillo_mark",
					Identifier.withDefaultNamespace("textures/entity/armadillo/armadillo_baby.png"));
			checkMark(context, singleplayer, EntityTypes.NAUTILUS, "test_nautilus_mark",
					Identifier.withDefaultNamespace("textures/entity/nautilus/nautilus.png"), "nautilus", false);
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.NAUTILUS, "test_nautilus_mark",
					Identifier.withDefaultNamespace("textures/entity/nautilus/nautilus_baby.png"));
			checkMark(context, singleplayer, EntityTypes.SULFUR_CUBE, "test_sulfur_cube_mark",
					Identifier.withDefaultNamespace("textures/entity/sulfur_cube/sulfur_cube_outer.png"), "sulfur_cube", false);
			// The inner layers of a sulfur cube go on its inner texture.
			Identifier inner = Identifier.withDefaultNamespace("textures/entity/sulfur_cube/sulfur_cube_inner.png");
			if (context.computeOnClient(client -> GeneTextures.textureFor(inner,
					List.of(Identifier.fromNamespaceAndPath("originofspawns_test", "test_sulfur_cube_mark")), GeneTextures.Layout.ADULT,
					io.github.stivengjekaj.originofspawns.visual.VisualLayer.Target.INNER)).equals(inner)) {
				throw new AssertionError("The inner layer of the sulfur cube does not change its inner texture");
			}
			// A villager has its marks on the skin and on the type of its biome, under its profession.
			checkMark(context, singleplayer, EntityTypes.VILLAGER, "test_villager_mark",
					Identifier.withDefaultNamespace("textures/entity/villager/villager.png"), "villager", false);
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.VILLAGER, "test_villager_mark",
					Identifier.withDefaultNamespace("textures/entity/villager/villager_baby.png"));
			Identifier plains = Identifier.withDefaultNamespace("textures/entity/villager/type/plains.png");
			String typeFailure = context.computeOnClient(client -> checkRegionMark(client, plains,
					GeneTextures.textureFor(plains, List.of(Identifier.fromNamespaceAndPath("originofspawns_test",
							"test_villager_mark")), GeneTextures.Layout.ADULT), "villager"));
			if (typeFailure != null) {
				throw new AssertionError("The villager type texture: " + typeFailure);
			}
			// A zombie villager has the villager marks in its own colors, from the visuals in zombie_villager/.
			checkMark(context, singleplayer, EntityTypes.ZOMBIE_VILLAGER, "test_villager_mark",
					Identifier.withDefaultNamespace("textures/entity/zombie_villager/zombie_villager.png"), "zombie_villager",
					false);
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.ZOMBIE_VILLAGER, "test_villager_mark",
					Identifier.withDefaultNamespace("textures/entity/zombie_villager/zombie_villager_baby.png"));
			Identifier zombiePlains = Identifier.withDefaultNamespace("textures/entity/zombie_villager/type/plains.png");
			String zombieTypeFailure = context.computeOnClient(client -> checkRegionMark(client, zombiePlains,
					GeneTextures.textureFor(zombiePlains, List.of(Identifier.fromNamespaceAndPath("originofspawns_test",
							"zombie_villager/test_villager_mark")), GeneTextures.Layout.ADULT), "zombie_villager"));
			if (zombieTypeFailure != null) {
				throw new AssertionError("The zombie villager type texture: " + zombieTypeFailure);
			}
			// The marks of a wandering trader cover its hood too. It has no baby.
			checkMark(context, singleplayer, EntityTypes.WANDERING_TRADER, "test_wandering_trader_mark",
					Identifier.withDefaultNamespace("textures/entity/wandering_trader/wandering_trader.png"),
					"wandering_trader", false);
			// A cod has no baby.
			checkMark(context, singleplayer, EntityTypes.COD, "test_cod_mark",
					Identifier.withDefaultNamespace("textures/entity/fish/cod.png"), "cod", false);
			// The 3 sizes of the salmon share one texture. A salmon has no baby.
			checkMark(context, singleplayer, EntityTypes.SALMON, "test_salmon_mark",
					Identifier.withDefaultNamespace("textures/entity/fish/salmon.png"), "salmon", false);
			// One tropical fish region map serves both shapes. The marks go on the base texture, under the pattern.
			for (String shape : List.of("tropical_a", "tropical_b")) {
				Identifier fishBase = Identifier.withDefaultNamespace("textures/entity/fish/" + shape + ".png");
				String fishFailure = context.computeOnClient(client -> checkRegionMark(client, fishBase,
						GeneTextures.textureFor(fishBase, List.of(Identifier.fromNamespaceAndPath("originofspawns_test",
								"test_tropical_fish_mark")), GeneTextures.Layout.ADULT), "tropical_fish"));
				if (fishFailure != null) {
					throw new AssertionError("The tropical fish texture " + shape + ": " + fishFailure);
				}
			}
			// The 3 puff states of the pufferfish share one texture. It has no baby.
			checkMark(context, singleplayer, EntityTypes.PUFFERFISH, "test_pufferfish_mark",
					Identifier.withDefaultNamespace("textures/entity/fish/pufferfish.png"), "pufferfish", false);
			// One set of marks serves the squid and the glow squid. The babies come after the adults.
			checkMark(context, singleplayer, EntityTypes.SQUID, "test_squid_mark",
					Identifier.withDefaultNamespace("textures/entity/squid/squid.png"), "squid", false);
			checkMark(context, singleplayer, EntityTypes.GLOW_SQUID, "test_squid_mark",
					Identifier.withDefaultNamespace("textures/entity/squid/glow_squid.png"), "squid", false);
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.SQUID, "test_squid_mark",
					Identifier.withDefaultNamespace("textures/entity/squid/squid_baby.png"));
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.GLOW_SQUID, "test_squid_mark",
					Identifier.withDefaultNamespace("textures/entity/squid/glow_squid_baby.png"));
			// A bat has no baby.
			checkMark(context, singleplayer, EntityTypes.BAT, "test_bat_mark",
					Identifier.withDefaultNamespace("textures/entity/bat/bat.png"), "bat", false);
			// The 5 parrot colors share one layout, so one set of marks serves each color.
			for (String color : List.of("red_blue", "blue", "green", "yellow_blue", "grey")) {
				Identifier parrotBase = Identifier.withDefaultNamespace("textures/entity/parrot/parrot_" + color + ".png");
				String parrotFailure = context.computeOnClient(client -> checkRegionMark(client, parrotBase,
						GeneTextures.textureFor(parrotBase, List.of(Identifier.fromNamespaceAndPath("originofspawns_test",
								"test_parrot_mark")), GeneTextures.Layout.ADULT), "parrot"));
				if (parrotFailure != null) {
					throw new AssertionError("The parrot texture " + color + ": " + parrotFailure);
				}
			}
			// An allay has no baby.
			checkMark(context, singleplayer, EntityTypes.ALLAY, "test_allay_mark",
					Identifier.withDefaultNamespace("textures/entity/allay/allay.png"), "allay", false);
			// The elder guardian has its own texture. Its long spines grow from the vanilla spikes.
			checkMarkAndModel(context, singleplayer, EntityTypes.ELDER_GUARDIAN, "test_elder_guardian_mark",
					Identifier.withDefaultNamespace("textures/entity/guardian/guardian_elder.png"), "elder_guardian");
			// The wither has the marks on its normal texture, and a crown on its center head.
			checkMarkAndModel(context, singleplayer, EntityTypes.WITHER, "test_wither_mark",
					Identifier.withDefaultNamespace("textures/entity/wither/wither.png"), "wither");
			// The warden has the marks on its texture and a gene model on its tendril. Its glow mask clears the spots.
			checkMarkAndModel(context, singleplayer, EntityTypes.WARDEN, "test_warden_mark",
					Identifier.withDefaultNamespace("textures/entity/warden/warden.png"), "warden");
			checkGlowMask(context);
			checkDragon(context, singleplayer);
			checkSpiderEyes(context, singleplayer);
			checkFinch(context, singleplayer);
			checkParasiteSpecks(context, singleplayer);
			// A strider with no AI does not get cold.
			checkMarkAndModel(context, singleplayer, EntityTypes.STRIDER, "test_strider_mark",
					Identifier.withDefaultNamespace("textures/entity/strider/strider.png"), "strider");
			// The dolphin gene model sits on the body. The baby dolphin comes after the adult.
			checkMarkAndModel(context, singleplayer, EntityTypes.DOLPHIN, "test_dolphin_mark",
					Identifier.withDefaultNamespace("textures/entity/dolphin/dolphin.png"), "dolphin");
			checkBabyHasNoMarks(context, singleplayer, EntityTypes.DOLPHIN, "test_dolphin_mark",
					Identifier.withDefaultNamespace("textures/entity/dolphin/dolphin_baby.png"));
			// The panda marks go on the texture of each of the 7 personalities. The baby pandas come after the adults.
			checkPandaTextures(context, singleplayer, false);
			checkPandaTextures(context, singleplayer, true);
			// The llama marks go on the texture of each of the 4 colors. The baby llamas come after the adults.
			checkLlamaTextures(context, singleplayer, false);
			checkLlamaTextures(context, singleplayer, true);
			// The iron golem gene model sits on the body. The golem has no baby.
			checkMarkAndModel(context, singleplayer, EntityTypes.IRON_GOLEM, "test_iron_golem_mark",
					Identifier.withDefaultNamespace("textures/entity/iron_golem/iron_golem.png"), "iron_golem");
			// No bee gene changes the model. The bee marks go on its plain, angry, nectar, and angry nectar textures.
			checkBeeTextures(context, singleplayer, false);
			checkBeeTextures(context, singleplayer, true);
			// No shulker gene changes the model, so the shulker check has no gene model.
			checkMark(context, singleplayer, EntityTypes.SHULKER, "test_shulker_mark",
					Identifier.withDefaultNamespace("textures/entity/shulker/shulker.png"), "shulker", false);
			// The slime gene model sits on the inner cube, and the magma cube gene model on the inside cube.
			checkMarkAndModel(context, singleplayer, EntityTypes.SLIME, "test_slime_mark",
					Identifier.withDefaultNamespace("textures/entity/slime/slime.png"), "slime");
			checkSlimeGelUsesTheGeneTexture(context);
			checkMarkAndModel(context, singleplayer, EntityTypes.MAGMA_CUBE, "test_magma_cube_mark",
					Identifier.withDefaultNamespace("textures/entity/slime/magmacube.png"), "magma_cube");
			// The piglin gene models sit on the right ear, a part of the head. The hoglin gene models sit on the mane,
			// a part of the body.
			checkMarkAndModel(context, singleplayer, EntityTypes.PIGLIN, "test_piglin_mark",
					Identifier.withDefaultNamespace("textures/entity/piglin/piglin.png"), "piglin");
			checkMarkAndModel(context, singleplayer, EntityTypes.PIGLIN_BRUTE, "test_brute_mark",
					Identifier.withDefaultNamespace("textures/entity/piglin/piglin_brute.png"), "piglin");
			checkMarkAndModel(context, singleplayer, EntityTypes.ZOMBIFIED_PIGLIN, "test_zombified_piglin_mark",
					Identifier.withDefaultNamespace("textures/entity/piglin/zombified_piglin.png"), "piglin");
			checkMarkAndModel(context, singleplayer, EntityTypes.HOGLIN, "test_hoglin_mark",
					Identifier.withDefaultNamespace("textures/entity/hoglin/hoglin.png"), "hoglin");
			checkMarkAndModel(context, singleplayer, EntityTypes.ZOGLIN, "test_zoglin_mark",
					Identifier.withDefaultNamespace("textures/entity/hoglin/zoglin.png"), "hoglin");
			// The phantom gene model sits on the left wing tip, three parts below the root.
			checkMarkAndModel(context, singleplayer, EntityTypes.PHANTOM, "test_phantom_mark",
					Identifier.withDefaultNamespace("textures/entity/phantom/phantom.png"), "phantom");
			// The ghast gene model sits on the first tentacle. The face of a shot is a second texture, and it gets the
			// marks too.
			checkMarkAndModel(context, singleplayer, EntityTypes.GHAST, "test_ghast_mark",
					Identifier.withDefaultNamespace("textures/entity/ghast/ghast.png"), "ghast");
			checkGhastShootingFace(context);
			// The blaze gene model sits on the first rod.
			checkMarkAndModel(context, singleplayer, EntityTypes.BLAZE, "test_blaze_mark",
					Identifier.withDefaultNamespace("textures/entity/blaze/blaze.png"), "blaze");
			// The breeze gene model sits on the first wind rod, two parts below the body. The wind gets its own marks.
			checkMarkAndModel(context, singleplayer, EntityTypes.BREEZE, "test_breeze_mark",
					Identifier.withDefaultNamespace("textures/entity/breeze/breeze.png"), "breeze");
			checkBreezeWindUsesTheGeneTexture(context);
			// The guardian gene model sits on the last tail part, four parts below the root.
			checkMarkAndModel(context, singleplayer, EntityTypes.GUARDIAN, "test_guardian_mark",
					Identifier.withDefaultNamespace("textures/entity/guardian/guardian.png"), "guardian");
			// The camel husk gene model sits on the head, a part of the body.
			checkMarkAndModel(context, singleplayer, EntityTypes.CAMEL_HUSK, "test_camel_husk_mark",
					Identifier.withDefaultNamespace("textures/entity/camel/camel_husk.png"), "camel_husk");
			// The zombie nautilus gene model sits on the shell, a part of the root.
			checkMarkAndModel(context, singleplayer, EntityTypes.ZOMBIE_NAUTILUS, "test_zombie_nautilus_mark",
					Identifier.withDefaultNamespace("textures/entity/nautilus/zombie_nautilus.png"), "zombie_nautilus");
			// The horse gene models sit on the head, a part of the neck in head_parts.
			checkMarkAndModel(context, singleplayer, EntityTypes.ZOMBIE_HORSE, "test_zombie_horse_mark",
					Identifier.withDefaultNamespace("textures/entity/horse/horse_zombie.png"), "zombie_horse");
			checkMarkAndModel(context, singleplayer, EntityTypes.SKELETON_HORSE, "test_skeleton_horse_mark",
					Identifier.withDefaultNamespace("textures/entity/horse/horse_skeleton.png"), "skeleton_horse");
			checkArmModelOnlyWhileTheArmsAreApart(context, singleplayer);
			checkEndermanArmModelFollowsTheCarryPose(context, singleplayer);
			checkEvokerArmModelOnlyWhileItCasts(context, singleplayer);
		}
	}

	/**
	 * Spawns a mob with a test gene after the screenshot, so the screenshot does not change. The gene darkens each
	 * pixel that has a region in the region map of the species, and it has a gene model. The check reads the texture
	 * that the renderer of the mob gives, and it records the parts that the gene model layer draws.
	 */
	private static void checkMarkAndModel(ClientGameTestContext context, TestSingleplayerContext singleplayer,
			EntityType<? extends Mob> type, String gene, Identifier base, String regionMap) {
		checkMark(context, singleplayer, type, gene, base, regionMap, true);
	}

	/**
	 * Checks that a mob with the mark gene gets the texture with the marks of the region map. With {@code model}, it also
	 * checks that the gene model layer draws the gene model.
	 */
	private static void checkMark(ClientGameTestContext context, TestSingleplayerContext singleplayer,
			EntityType<? extends Mob> type, String gene, Identifier base, String regionMap, boolean model) {
		Identifier mark = Identifier.fromNamespaceAndPath("originofspawns_test", gene);
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			spawn(player, type, player.position().add(0.0, 0.0, 2.0), List.of(mark));
		});
		context.waitTicks(20);
		String failure = context.computeOnClient(client -> {
			Mob mob = client.level.getEntitiesOfClass(Mob.class, client.player.getBoundingBox().inflate(8.0),
					other -> {
						CarriedGenes genes = other.getAttached(ModAttachments.GENES);
						return other.getType() == type && genes != null && genes.genes().contains(mark);
					}).stream().findFirst().orElse(null);
			if (mob == null) {
				return "The client has no " + type + " with the test gene";
			}
			EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
			EntityRenderState state = dispatcher.extractEntity(mob, 1.0F);
			if (!(dispatcher.getRenderer(mob) instanceof LivingEntityRenderer<?, ?, ?> renderer)) {
				return "The renderer of " + type + " is not a living entity renderer";
			}
			Identifier baked = textureOf(renderer, state);
			if (baked.equals(base)) {
				return "The renderer of " + type + " gives the base texture, with no gene marks";
			}
			String texture = checkRegionMark(client, base, baked, regionMap);
			if (texture != null) {
				return texture;
			}
			if (!model) {
				return null;
			}
			int drawn = drawnModelParts(renderer, state);
			return drawn > 0 ? null : "The gene model layer draws no part of the gene model on " + type;
		});
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Checks that the wolf marks go on the wild, the tame, and the angry texture of each of the 9 variants. A wolf in
	 * armor draws no gene model, and a baby wolf keeps its vanilla texture.
	 */
	private static void checkWolfTextures(ClientGameTestContext context, TestSingleplayerContext singleplayer,
			String... states) {
		Identifier mark = Identifier.fromNamespaceAndPath("originofspawns_test", "test_wolf_mark");
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			var variants = player.level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.WOLF_VARIANT)
					.listElements().toList();
			for (int v = 0; v < variants.size(); v++) {
				for (int s = 0; s < states.length; s++) {
					var wolf = EntityTypes.WOLF.create(player.level(), EntitySpawnReason.COMMAND);
					wolf.setNoAi(true);
					wolf.setPersistenceRequired();
					wolf.setPos(player.position().add(v - 4.0, 0.0, 4.0 + s));
					wolf.setComponent(net.minecraft.core.component.DataComponents.WOLF_VARIANT, variants.get(v));
					wolf.setAttached(ModAttachments.GENES, new CarriedGenes(List.of(mark)));
					switch (states[s]) {
						case "tame" -> wolf.tame(player);
						// An anger with no target stays: the anger at a creative player stops at once.
						case "angry" -> wolf.setTimeToRemainAngry(100000L);
						case "armor" -> {
							wolf.tame(player);
							wolf.setItemSlot(net.minecraft.world.entity.EquipmentSlot.BODY,
									new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WOLF_ARMOR));
						}
						case "baby" -> wolf.setBaby(true);
						default -> {
						}
					}
					wolf.setCustomName(net.minecraft.network.chat.Component.literal(v + ":" + states[s]));
					player.level().addFreshEntity(wolf);
				}
			}
		});
		context.waitTicks(20);
		String failure = context.computeOnClient(client -> {
			var wolves = client.level.getEntitiesOfClass(net.minecraft.world.entity.animal.wolf.Wolf.class,
					client.player.getBoundingBox().inflate(16.0), wolf -> wolf.getCustomName() != null);
			int checked = 0;
			for (var wolf : wolves) {
				String state = wolf.getCustomName().getString().split(":")[1];
				EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
				EntityRenderState render = dispatcher.extractEntity(wolf, 1.0F);
				LivingEntityRenderer<?, ?, ?> renderer = (LivingEntityRenderer<?, ?, ?>) dispatcher.getRenderer(wolf);
				Identifier base = wolf.getTexture();
				Identifier baked = textureOf(renderer, render);
				if (state.equals("baby")) {
					if (!baked.equals(base)) {
						return "A baby wolf gets gene marks on " + base;
					}
				} else {
					String suffix = state.equals("tame") || state.equals("armor") ? "_tame" : state.equals("angry") ? "_angry" : "";
					if (!base.getPath().endsWith(suffix + ".png")) {
						return "The " + state + " wolf has the texture " + base;
					}
					if (baked.equals(base)) {
						return "The " + state + " wolf gets no gene marks on " + base;
					}
					String texture = checkRegionMark(client, base, baked, "wolf");
					if (texture != null) {
						return texture + " on " + base;
					}
				}
				int drawn = drawnModelParts(renderer, render);
				if ((drawn > 0) != (state.equals("wild") || state.equals("tame") || state.equals("angry"))) {
					return "The " + state + " wolf draws " + drawn + " gene model parts";
				}
				checked++;
			}
			int expected = 9 * states.length;
			return checked == expected ? null : "The client checked " + checked + " wolves, not " + expected;
		});
		// The wolves go away, so that the next checks do not see them.
		singleplayer.getServer().runOnServer(server -> server.getPlayerList().getPlayers().getFirst().level()
				.getEntitiesOfClass(net.minecraft.world.entity.animal.wolf.Wolf.class,
						server.getPlayerList().getPlayers().getFirst().getBoundingBox().inflate(16.0),
						wolf -> wolf.getCustomName() != null)
				.forEach(net.minecraft.world.entity.Entity::discard));
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Checks that a baby with a mark gene keeps its vanilla texture and draws no gene model. The marks fit only the adult
	 * texture.
	 */
	private static void checkBabyHasNoMarks(ClientGameTestContext context, TestSingleplayerContext singleplayer,
			EntityType<? extends Mob> type, String gene, Identifier babyTexture) {
		Identifier mark = Identifier.fromNamespaceAndPath("originofspawns_test", gene);
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			Mob baby = type.create(player.level(), EntitySpawnReason.COMMAND);
			baby.setNoAi(true);
			baby.setPersistenceRequired();
			baby.setBaby(true);
			baby.setPos(player.position().add(0.0, 0.0, 3.0));
			baby.setAttached(ModAttachments.GENES, new CarriedGenes(List.of(mark)));
			baby.setCustomName(net.minecraft.network.chat.Component.literal("baby"));
			player.level().addFreshEntity(baby);
		});
		context.waitTicks(20);
		String failure = context.computeOnClient(client -> {
			Mob baby = client.level.getEntitiesOfClass(Mob.class, client.player.getBoundingBox().inflate(8.0),
					mob -> mob.getType() == type && mob.isBaby() && mob.getCustomName() != null).stream().findFirst().orElse(null);
			if (baby == null) {
				return "The client has no baby " + type;
			}
			EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
			EntityRenderState render = dispatcher.extractEntity(baby, 1.0F);
			LivingEntityRenderer<?, ?, ?> renderer = (LivingEntityRenderer<?, ?, ?>) dispatcher.getRenderer(baby);
			Identifier texture = textureOf(renderer, render);
			if (!texture.equals(babyTexture)) {
				return "A baby " + type + " gets the texture " + texture;
			}
			int drawn = drawnModelParts(renderer, render);
			return drawn == 0 ? null : "A baby " + type + " draws " + drawn + " gene model parts";
		});
		singleplayer.getServer().runOnServer(server -> server.getPlayerList().getPlayers().getFirst().level()
				.getEntitiesOfClass(Mob.class, server.getPlayerList().getPlayers().getFirst().getBoundingBox().inflate(16.0),
						mob -> mob.getType() == type && mob.getCustomName() != null)
				.forEach(net.minecraft.world.entity.Entity::discard));
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Checks that the bee marks go on the plain, the angry, the nectar, and the angry nectar texture of an adult, and
	 * that a baby keeps its vanilla texture. The renderer swaps to the baby model for a baby, so the babies come in a
	 * check of their own.
	 */
	private static void checkBeeTextures(ClientGameTestContext context, TestSingleplayerContext singleplayer, boolean baby) {
		Identifier mark = Identifier.fromNamespaceAndPath("originofspawns_test", "test_bee_mark");
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			for (int i = 0; i < 4; i++) {
				var bee = EntityTypes.BEE.create(player.level(), EntitySpawnReason.COMMAND);
				bee.setNoAi(true);
				bee.setNoGravity(true);
				bee.setPersistenceRequired();
				bee.setBaby(baby);
				bee.setPos(player.position().add(i - 1.5, 1.0, 3.0));
				bee.setAttached(ModAttachments.GENES, new CarriedGenes(List.of(mark)));
				// An anger with no target stays: the anger at a creative player stops at once.
				if ((i & 1) != 0) {
					bee.setTimeToRemainAngry(100000L);
				}
				((io.github.stivengjekaj.originofspawns.mixin.BeeAccessor) bee).originofspawns$setHasNectar((i & 2) != 0);
				bee.setCustomName(net.minecraft.network.chat.Component.literal("bee " + i));
				player.level().addFreshEntity(bee);
			}
		});
		context.waitTicks(20);
		String failure = context.computeOnClient(client -> {
			var bees = client.level.getEntitiesOfClass(net.minecraft.world.entity.animal.bee.Bee.class,
					client.player.getBoundingBox().inflate(8.0), bee -> bee.getCustomName() != null);
			java.util.Set<Identifier> bases = new java.util.HashSet<>();
			for (var bee : bees) {
				EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
				EntityRenderState render = dispatcher.extractEntity(bee, 1.0F);
				LivingEntityRenderer<?, ?, ?> renderer = (LivingEntityRenderer<?, ?, ?>) dispatcher.getRenderer(bee);
				var state = (net.minecraft.client.renderer.entity.state.BeeRenderState) render;
				String name = "textures/entity/bee/bee" + (state.isAngry ? "_angry" : "") + (state.hasNectar ? "_nectar" : "")
						+ (baby ? "_baby" : "") + ".png";
				Identifier base = Identifier.withDefaultNamespace(name);
				bases.add(base);
				Identifier baked = textureOf(renderer, render);
				if (baby) {
					if (!baked.equals(base)) {
						return "A baby bee gets gene marks on " + base;
					}
					continue;
				}
				if (baked.equals(base)) {
					return "The bee gets no gene marks on " + base;
				}
				String texture = checkRegionMark(client, base, baked, "bee");
				if (texture != null) {
					return texture + " on " + base;
				}
			}
			return bases.size() == 4 ? null : "The client saw " + bases.size() + " bee textures, not 4: " + bases;
		});
		singleplayer.getServer().runOnServer(server -> server.getPlayerList().getPlayers().getFirst().level()
				.getEntitiesOfClass(net.minecraft.world.entity.animal.bee.Bee.class,
						server.getPlayerList().getPlayers().getFirst().getBoundingBox().inflate(16.0),
						bee -> bee.getCustomName() != null)
				.forEach(net.minecraft.world.entity.Entity::discard));
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Checks that the panda marks go on the texture of each of the 7 personalities, and that the gene model layer draws
	 * the gene model. A baby panda keeps its vanilla texture and draws no gene model.
	 */
	private static void checkPandaTextures(ClientGameTestContext context, TestSingleplayerContext singleplayer, boolean baby) {
		Identifier mark = Identifier.fromNamespaceAndPath("originofspawns_test", "test_panda_mark");
		var personalities = net.minecraft.world.entity.animal.panda.Panda.Gene.values();
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			for (int i = 0; i < personalities.length; i++) {
				var panda = EntityTypes.PANDA.create(player.level(), EntitySpawnReason.COMMAND);
				panda.setNoAi(true);
				panda.setPersistenceRequired();
				panda.setBaby(baby);
				panda.setPos(player.position().add(i * 1.5 - 4.5, 0.0, 4.0));
				panda.setMainGene(personalities[i]);
				panda.setHiddenGene(personalities[i]);
				panda.setAttached(ModAttachments.GENES, new CarriedGenes(List.of(mark)));
				panda.setCustomName(net.minecraft.network.chat.Component.literal("panda " + i));
				player.level().addFreshEntity(panda);
			}
		});
		context.waitTicks(20);
		String failure = context.computeOnClient(client -> {
			var pandas = client.level.getEntitiesOfClass(net.minecraft.world.entity.animal.panda.Panda.class,
					client.player.getBoundingBox().inflate(8.0), panda -> panda.getCustomName() != null);
			java.util.Set<Identifier> bases = new java.util.HashSet<>();
			for (var panda : pandas) {
				EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
				EntityRenderState render = dispatcher.extractEntity(panda, 1.0F);
				LivingEntityRenderer<?, ?, ?> renderer = (LivingEntityRenderer<?, ?, ?>) dispatcher.getRenderer(panda);
				String name = panda.getVariant().getSerializedName();
				Identifier base = Identifier.withDefaultNamespace(baby
						? "textures/entity/panda/" + (name.equals("normal") ? "" : name + "_") + "panda_baby.png"
						: "textures/entity/panda/panda" + (name.equals("normal") ? "" : "_" + name) + ".png");
				bases.add(base);
				Identifier baked = textureOf(renderer, render);
				int drawn = drawnModelParts(renderer, render);
				if (baby) {
					if (!baked.equals(base)) {
						return "A baby panda gets the texture " + baked + ", not " + base;
					}
					if (drawn != 0) {
						return "A baby panda draws " + drawn + " gene model parts";
					}
					continue;
				}
				if (baked.equals(base)) {
					return "The panda gets no gene marks on " + base;
				}
				String texture = checkRegionMark(client, base, baked, "panda");
				if (texture != null) {
					return texture + " on " + base;
				}
				if (drawn == 0) {
					return "The gene model layer draws no part of the gene model on the panda " + name;
				}
			}
			return bases.size() == personalities.length ? null
					: "The client saw " + bases.size() + " panda textures, not " + personalities.length + ": " + bases;
		});
		singleplayer.getServer().runOnServer(server -> server.getPlayerList().getPlayers().getFirst().level()
				.getEntitiesOfClass(net.minecraft.world.entity.animal.panda.Panda.class,
						server.getPlayerList().getPlayers().getFirst().getBoundingBox().inflate(16.0),
						panda -> panda.getCustomName() != null)
				.forEach(net.minecraft.world.entity.Entity::discard));
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Checks that the llama marks go on the texture of each of the 4 colors, and that the gene model layer draws the gene
	 * model. A baby llama keeps its vanilla texture and draws no gene model.
	 */
	private static void checkLlamaTextures(ClientGameTestContext context, TestSingleplayerContext singleplayer, boolean baby) {
		Identifier mark = Identifier.fromNamespaceAndPath("originofspawns_test", "test_llama_mark");
		var colors = net.minecraft.world.entity.animal.equine.Llama.Variant.values();
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			for (int i = 0; i < colors.length; i++) {
				var llama = EntityTypes.LLAMA.create(player.level(), EntitySpawnReason.COMMAND);
				llama.setNoAi(true);
				llama.setPersistenceRequired();
				llama.setBaby(baby);
				llama.setPos(player.position().add(i * 2.0 - 3.0, 0.0, 4.0));
				llama.setComponent(net.minecraft.core.component.DataComponents.LLAMA_VARIANT, colors[i]);
				llama.setAttached(ModAttachments.GENES, new CarriedGenes(List.of(mark)));
				llama.setCustomName(net.minecraft.network.chat.Component.literal("llama " + i));
				player.level().addFreshEntity(llama);
			}
		});
		context.waitTicks(20);
		String failure = context.computeOnClient(client -> {
			var llamas = client.level.getEntitiesOfClass(net.minecraft.world.entity.animal.equine.Llama.class,
					client.player.getBoundingBox().inflate(8.0), llama -> llama.getCustomName() != null);
			java.util.Set<Identifier> bases = new java.util.HashSet<>();
			for (var llama : llamas) {
				EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
				EntityRenderState render = dispatcher.extractEntity(llama, 1.0F);
				LivingEntityRenderer<?, ?, ?> renderer = (LivingEntityRenderer<?, ?, ?>) dispatcher.getRenderer(llama);
				String name = llama.getVariant().getSerializedName();
				Identifier base = Identifier.withDefaultNamespace("textures/entity/llama/llama_" + name
						+ (baby ? "_baby" : "") + ".png");
				bases.add(base);
				Identifier baked = textureOf(renderer, render);
				int drawn = drawnModelParts(renderer, render);
				if (baby) {
					if (!baked.equals(base)) {
						return "A baby llama gets the texture " + baked + ", not " + base;
					}
					if (drawn != 0) {
						return "A baby llama draws " + drawn + " gene model parts";
					}
					continue;
				}
				if (baked.equals(base)) {
					return "The llama gets no gene marks on " + base;
				}
				String texture = checkRegionMark(client, base, baked, "llama");
				if (texture != null) {
					return texture + " on " + base;
				}
				if (drawn == 0) {
					return "The gene model layer draws no part of the gene model on the llama " + name;
				}
			}
			return bases.size() == colors.length ? null
					: "The client saw " + bases.size() + " llama textures, not " + colors.length + ": " + bases;
		});
		singleplayer.getServer().runOnServer(server -> server.getPlayerList().getPlayers().getFirst().level()
				.getEntitiesOfClass(net.minecraft.world.entity.animal.equine.Llama.class,
						server.getPlayerList().getPlayers().getFirst().getBoundingBox().inflate(16.0),
						llama -> llama.getCustomName() != null)
				.forEach(net.minecraft.world.entity.Entity::discard));
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Checks that the wind layer of the breeze with the mark gene draws with the wind texture with the wind layers of
	 * the gene, not with the plain wind texture.
	 */
	private static void checkBreezeWindUsesTheGeneTexture(ClientGameTestContext context) {
		Identifier mark = Identifier.fromNamespaceAndPath("originofspawns_test", "test_breeze_mark");
		Identifier wind = Identifier.withDefaultNamespace("textures/entity/breeze/breeze_wind.png");
		String failure = context.computeOnClient(client -> {
			var breeze = client.level.getEntitiesOfClass(net.minecraft.world.entity.monster.breeze.Breeze.class,
					client.player.getBoundingBox().inflate(8.0), other -> other.getAttached(ModAttachments.GENES) != null
							&& other.getAttached(ModAttachments.GENES).genes().contains(mark)).stream().findFirst().orElse(null);
			if (breeze == null) {
				return "The client has no breeze with the test gene";
			}
			EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
			var state = (net.minecraft.client.renderer.entity.state.BreezeRenderState) dispatcher.extractEntity(breeze, 1.0F);
			Identifier baked = GeneTextures.textureFor(wind, state.getData(GeneTextures.GENES), GeneTextures.Layout.ADULT,
					io.github.stivengjekaj.originofspawns.visual.VisualLayer.Target.WIND);
			if (baked.equals(wind)) {
				return "The gene of the breeze gives no wind texture";
			}
			List<Object> types = new java.util.ArrayList<>();
			Object[] collector = new Object[1];
			collector[0] = Proxy.newProxyInstance(SubmitNodeCollector.class.getClassLoader(),
					new Class<?>[] {SubmitNodeCollector.class}, (proxy, method, args) -> {
						if (method.getName().equals("submitModel")) {
							for (Object arg : args) {
								if (arg instanceof RenderType) {
									types.add(arg);
								}
							}
						}
						return method.getReturnType().isInstance(proxy) ? proxy : null;
					});
			var renderer = (LivingEntityRenderer<?, ?, ?>) dispatcher.getRenderer(breeze);
			for (RenderLayer<?, ?> layer : layersOf(renderer)) {
				if (layer instanceof net.minecraft.client.renderer.entity.layers.BreezeWindLayer windLayer) {
					windLayer.submit(new PoseStack(), (SubmitNodeCollector) collector[0], LightCoordsUtil.FULL_BRIGHT, state,
							0.0F, 0.0F);
				}
			}
			if (types.isEmpty()) {
				return "The breeze wind layer draws nothing";
			}
			return String.valueOf(types.getFirst()).contains(baked.toString()) ? null
					: "The breeze wind draws with " + types.getFirst() + ", not with the baked texture " + baked;
		});
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Checks that a ghast with the mark gene that shoots gets the shooting texture with the gene marks.
	 */
	private static void checkGhastShootingFace(ClientGameTestContext context) {
		Identifier mark = Identifier.fromNamespaceAndPath("originofspawns_test", "test_ghast_mark");
		Identifier shooting = Identifier.withDefaultNamespace("textures/entity/ghast/ghast_shooting.png");
		String failure = context.computeOnClient(client -> {
			Ghast ghast = client.level.getEntitiesOfClass(Ghast.class, client.player.getBoundingBox().inflate(8.0),
					other -> other.getAttached(ModAttachments.GENES) != null
							&& other.getAttached(ModAttachments.GENES).genes().contains(mark)).stream().findFirst().orElse(null);
			if (ghast == null) {
				return "The client has no ghast with the test gene";
			}
			EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
			GhastRenderState state = (GhastRenderState) dispatcher.extractEntity(ghast, 1.0F);
			state.isCharging = true;
			Identifier baked = textureOf((LivingEntityRenderer<?, ?, ?>) dispatcher.getRenderer(ghast), state);
			if (baked.equals(shooting)) {
				return "The ghast that shoots has the plain shooting texture, with no gene marks";
			}
			return checkRegionMark(client, shooting, baked, "ghast");
		});
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Checks that the outer gel of the slime with the mark gene draws with the baked texture, not with the plain slime
	 * texture. The vanilla gel layer names the plain texture.
	 */
	private static void checkSlimeGelUsesTheGeneTexture(ClientGameTestContext context) {
		Identifier mark = Identifier.fromNamespaceAndPath("originofspawns_test", "test_slime_mark");
		String failure = context.computeOnClient(client -> {
			Slime slime = client.level.getEntitiesOfClass(Slime.class, client.player.getBoundingBox().inflate(8.0),
					other -> other.getType() == EntityTypes.SLIME && other.getAttached(ModAttachments.GENES) != null
							&& other.getAttached(ModAttachments.GENES).genes().contains(mark)).stream().findFirst().orElse(null);
			if (slime == null) {
				return "The client has no slime with the test gene";
			}
			EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
			EntityRenderState state = dispatcher.extractEntity(slime, 1.0F);
			var renderer = (LivingEntityRenderer<?, ?, ?>) dispatcher.getRenderer(slime);
			Identifier baked = textureOf(renderer, state);
			List<Object> types = new java.util.ArrayList<>();
			Object[] collector = new Object[1];
			collector[0] = Proxy.newProxyInstance(SubmitNodeCollector.class.getClassLoader(),
					new Class<?>[] {SubmitNodeCollector.class}, (proxy, method, args) -> {
						if (method.getName().equals("submitModel")) {
							for (Object arg : args) {
								if (arg instanceof RenderType) {
									types.add(arg);
								}
							}
						}
						return method.getReturnType().isInstance(proxy) ? proxy : null;
					});
			for (RenderLayer<?, ?> layer : layersOf(renderer)) {
				if (layer instanceof SlimeOuterLayer gel) {
					gel.submit(new PoseStack(), (SubmitNodeCollector) collector[0], LightCoordsUtil.FULL_BRIGHT,
							(SlimeRenderState) state, 0.0F, 0.0F);
				}
			}
			if (types.isEmpty()) {
				return "The slime gel layer draws nothing";
			}
			return types.getFirst() == RenderTypes.entityTranslucent(baked) ? null
					: "The slime gel draws with " + types.getFirst() + ", not with the baked texture " + baked;
		});
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Checks that the wool layer of the sheep with the mark gene draws with the baked wool texture, not with the plain
	 * wool texture.
	 */
	private static void checkSheepWoolUsesTheGeneTexture(ClientGameTestContext context) {
		Identifier mark = Identifier.fromNamespaceAndPath("originofspawns_test", "test_sheep_mark");
		Identifier wool = Identifier.withDefaultNamespace("textures/entity/sheep/sheep_wool.png");
		String failure = context.computeOnClient(client -> {
			var sheep = client.level.getEntitiesOfClass(net.minecraft.world.entity.animal.sheep.Sheep.class,
					client.player.getBoundingBox().inflate(8.0), other -> other.getAttached(ModAttachments.GENES) != null
							&& other.getAttached(ModAttachments.GENES).genes().contains(mark) && !other.isBaby())
					.stream().findFirst().orElse(null);
			if (sheep == null) {
				return "The client has no sheep with the test gene";
			}
			// A black sheep shows the test: the marks go on after the dye, so they do not turn black.
			sheep.setColor(net.minecraft.world.item.DyeColor.BLACK);
			EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
			EntityRenderState state = dispatcher.extractEntity(sheep, 1.0F);
			var renderer = (LivingEntityRenderer<?, ?, ?>) dispatcher.getRenderer(sheep);
			int black = net.minecraft.client.color.ColorLerper.Type.SHEEP.getColor(net.minecraft.world.item.DyeColor.BLACK);
			Identifier baked = GeneTextures.tintedTextureFor(wool, List.of(mark), GeneTextures.Layout.ADULT,
					io.github.stivengjekaj.originofspawns.visual.VisualLayer.Target.OUTER, black);
			if (baked.equals(wool)) {
				return "The wool of the test gene has no outer marks";
			}
			if (!(client.getTextureManager().getTexture(baked) instanceof net.minecraft.client.renderer.texture.DynamicTexture dynamic)) {
				return "The tinted wool is not a baked texture";
			}
			int brightest = 0;
			for (int y = 0; y < dynamic.getPixels().getHeight(); y++) {
				for (int x = 0; x < dynamic.getPixels().getWidth(); x++) {
					int pixel = dynamic.getPixels().getPixel(x, y);
					if (ARGB.alpha(pixel) > 0) {
						brightest = Math.max(brightest, Math.max(ARGB.red(pixel), Math.max(ARGB.green(pixel), ARGB.blue(pixel))));
					}
				}
			}
			// Black dye times the brightest wool pixel stays under 40. A mark that the dye does not tint is brighter.
			if (brightest < 60) {
				return "The marks on black wool are near black: the brightest pixel is " + brightest;
			}
			List<Object> types = new java.util.ArrayList<>();
			Object[] collector = new Object[1];
			collector[0] = Proxy.newProxyInstance(SubmitNodeCollector.class.getClassLoader(),
					new Class<?>[] {SubmitNodeCollector.class}, (proxy, method, args) -> {
						if (method.getName().equals("submitModel")) {
							for (Object arg : args) {
								if (arg instanceof RenderType) {
									types.add(arg);
								}
							}
						}
						return method.getReturnType().isInstance(proxy) ? proxy : null;
					});
			for (RenderLayer<?, ?> layer : layersOf(renderer)) {
				if (layer instanceof net.minecraft.client.renderer.entity.layers.SheepWoolLayer fleece) {
					fleece.submit(new PoseStack(), (SubmitNodeCollector) collector[0], LightCoordsUtil.FULL_BRIGHT,
							(net.minecraft.client.renderer.entity.state.SheepRenderState) state, 0.0F, 0.0F);
				}
			}
			return types.contains(RenderTypes.entityCutout(baked)) ? null
					: "The sheep wool draws with " + types + ", not with the baked texture " + baked;
		});
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Spawns two vindicators with a gene model on the right arm. One attacks, so its arms are apart. The other has its
	 * arms crossed, and the crossed arms are a different part. Only the vindicator that attacks shows the model.
	 */
	private static void checkArmModelOnlyWhileTheArmsAreApart(ClientGameTestContext context,
			TestSingleplayerContext singleplayer) {
		Identifier gene = Identifier.fromNamespaceAndPath("originofspawns_test", "test_vindicator_arm");
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			spawn(player, EntityTypes.VINDICATOR, player.position().add(1.5, 0.0, 2.0), List.of(gene));
			spawn(player, EntityTypes.VINDICATOR, player.position().add(-1.5, 0.0, 2.0), List.of(gene));
			player.level().getEntitiesOfClass(Vindicator.class, player.getBoundingBox().inflate(8.0),
					vindicator -> vindicator.getX() > player.getX() && vindicator.getAttached(ModAttachments.GENES) != null
							&& vindicator.getAttached(ModAttachments.GENES).genes().contains(gene))
					.forEach(vindicator -> vindicator.setAggressive(true));
		});
		context.waitTicks(20);
		String failure = context.computeOnClient(client -> {
			List<Vindicator> vindicators = client.level.getEntitiesOfClass(Vindicator.class,
					client.player.getBoundingBox().inflate(8.0), vindicator -> {
						CarriedGenes genes = vindicator.getAttached(ModAttachments.GENES);
						return genes != null && genes.genes().contains(gene);
					});
			if (vindicators.size() != 2) {
				return "The client has " + vindicators.size() + " vindicators with the arm gene, not 2";
			}
			EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
			for (Vindicator vindicator : vindicators) {
				EntityRenderState state = dispatcher.extractEntity(vindicator, 1.0F);
				var renderer = (LivingEntityRenderer<?, ?, ?>) dispatcher.getRenderer(vindicator);
				poseModel(renderer, state);
				int drawn = drawnModelParts(renderer, state);
				if (vindicator.isAggressive() && drawn == 0) {
					return "The vindicator that attacks shows no arm model";
				}
				if (!vindicator.isAggressive() && drawn > 0) {
					return "The vindicator with crossed arms shows the arm model";
				}
			}
			return null;
		});
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Spawns two evokers with a gene model on the right arm. One casts a spell, so its arms are up and apart. The other
	 * has its arms crossed. Only the evoker that casts shows the model.
	 */
	private static void checkEvokerArmModelOnlyWhileItCasts(ClientGameTestContext context,
			TestSingleplayerContext singleplayer) {
		Identifier gene = Identifier.fromNamespaceAndPath("originofspawns_test", "test_evoker_arm");
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			spawn(player, EntityTypes.EVOKER, player.position().add(1.5, 0.0, 3.0), List.of(gene));
			spawn(player, EntityTypes.EVOKER, player.position().add(-1.5, 0.0, 3.0), List.of(gene));
			player.level().getEntitiesOfClass(Evoker.class, player.getBoundingBox().inflate(8.0),
					evoker -> evoker.getX() > player.getX() && evoker.getAttached(ModAttachments.GENES) != null
							&& evoker.getAttached(ModAttachments.GENES).genes().contains(gene))
					.forEach(SkeletonGenesClientTest::castFangs);
		});
		context.waitTicks(20);
		String failure = context.computeOnClient(client -> {
			List<Evoker> evokers = client.level.getEntitiesOfClass(Evoker.class,
					client.player.getBoundingBox().inflate(8.0), evoker -> {
						CarriedGenes genes = evoker.getAttached(ModAttachments.GENES);
						return genes != null && genes.genes().contains(gene);
					});
			if (evokers.size() != 2) {
				return "The client has " + evokers.size() + " evokers with the arm gene, not 2";
			}
			EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
			for (Evoker evoker : evokers) {
				EntityRenderState state = dispatcher.extractEntity(evoker, 1.0F);
				var renderer = (LivingEntityRenderer<?, ?, ?>) dispatcher.getRenderer(evoker);
				poseModel(renderer, state);
				int drawn = drawnModelParts(renderer, state);
				if (evoker.isCastingSpell() && drawn == 0) {
					return "The evoker that casts shows no arm model";
				}
				if (!evoker.isCastingSpell() && drawn > 0) {
					return "The evoker with crossed arms shows the arm model";
				}
			}
			return evokers.stream().anyMatch(Evoker::isCastingSpell) ? null : "No evoker casts a spell on the client";
		});
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Spawns two endermen with a gene model on the right arm. One carries a block, so its arms are raised. The gene
	 * model moves with the arm, so its pose is not the pose of the other one. The check also asks that the gene model
	 * layer comes after the vanilla eye layer, so a glowing plate in front of the eyes draws after the eyes.
	 */
	private static void checkEndermanArmModelFollowsTheCarryPose(ClientGameTestContext context,
			TestSingleplayerContext singleplayer) {
		Identifier gene = Identifier.fromNamespaceAndPath("originofspawns_test", "test_enderman_arm");
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			spawn(player, EntityTypes.ENDERMAN, player.position().add(1.5, 0.0, 4.0), List.of(gene));
			spawn(player, EntityTypes.ENDERMAN, player.position().add(-1.5, 0.0, 4.0), List.of(gene));
			player.level().getEntitiesOfClass(Enderman.class, player.getBoundingBox().inflate(8.0),
					enderman -> enderman.getX() > player.getX() && enderman.getAttached(ModAttachments.GENES) != null
							&& enderman.getAttached(ModAttachments.GENES).genes().contains(gene))
					.forEach(enderman -> enderman.setCarriedBlock(Blocks.DIRT.defaultBlockState()));
		});
		context.waitTicks(20);
		String failure = context.computeOnClient(client -> {
			List<Enderman> endermen = client.level.getEntitiesOfClass(Enderman.class,
					client.player.getBoundingBox().inflate(8.0), enderman -> {
						CarriedGenes genes = enderman.getAttached(ModAttachments.GENES);
						return genes != null && genes.genes().contains(gene);
					});
			if (endermen.size() != 2) {
				return "The client has " + endermen.size() + " endermen with the arm gene, not 2";
			}
			EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
			List<org.joml.Matrix4f> carry = null;
			List<org.joml.Matrix4f> free = null;
			for (Enderman enderman : endermen) {
				EntityRenderState state = dispatcher.extractEntity(enderman, 1.0F);
				var renderer = (LivingEntityRenderer<?, ?, ?>) dispatcher.getRenderer(enderman);
				String order = layerOrder(renderer);
				if (order != null) {
					return order;
				}
				poseModel(renderer, state);
				List<org.joml.Matrix4f> poses = drawnPoses(renderer, state);
				if (poses.isEmpty()) {
					return "The gene model layer draws no arm model on the enderman";
				}
				if (enderman.getCarriedBlock() != null) {
					carry = poses;
				} else {
					free = poses;
				}
			}
			if (carry == null || free == null) {
				return "The client does not see the carried block of the enderman";
			}
			return carry.getFirst().equals(free.getFirst(), 1.0E-4F)
					? "The arm model does not move with the raised arm of the enderman that carries a block" : null;
		});
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Returns a failure if the gene model layer of the renderer comes before the vanilla eye layer, or null.
	 */
	@SuppressWarnings("rawtypes")
	private static String layerOrder(LivingEntityRenderer<?, ?, ?> renderer) {
		List<RenderLayer> layers = layersOf(renderer);
		int eyes = -1;
		int genes = -1;
		for (int i = 0; i < layers.size(); i++) {
			if (layers.get(i) instanceof net.minecraft.client.renderer.entity.layers.EyesLayer<?, ?>) {
				eyes = i;
			} else if (layers.get(i) instanceof GeneModelLayer<?, ?>) {
				genes = i;
			}
		}
		return eyes >= 0 && genes > eyes ? null : "The gene model layer is at " + genes + ", the eye layer at " + eyes;
	}

	/**
	 * Returns the poses of the parts that the gene model layer draws, from the start of the layer.
	 */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static List<org.joml.Matrix4f> drawnPoses(LivingEntityRenderer<?, ?, ?> renderer, EntityRenderState state) {
		List<org.joml.Matrix4f> poses = new java.util.ArrayList<>();
		Object[] collector = new Object[1];
		collector[0] = Proxy.newProxyInstance(SubmitNodeCollector.class.getClassLoader(),
				new Class<?>[] {SubmitNodeCollector.class}, (proxy, method, args) -> {
					if (method.getName().equals("submitModelPart") && args[1] instanceof PoseStack stack) {
						poses.add(new org.joml.Matrix4f(stack.last().pose()));
					}
					return method.getReturnType().isInstance(proxy) ? proxy : null;
				});
		for (RenderLayer layer : layersOf(renderer)) {
			if (layer instanceof GeneModelLayer<?, ?> geneLayer) {
				((GeneModelLayer) geneLayer).submit(new PoseStack(), (SubmitNodeCollector) collector[0],
						LightCoordsUtil.FULL_BRIGHT, (LivingEntityRenderState) state, 0.0F, 0.0F);
			}
		}
		return poses;
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static List<RenderLayer> layersOf(LivingEntityRenderer<?, ?, ?> renderer) {
		try {
			Field field = LivingEntityRenderer.class.getDeclaredField("layers");
			field.setAccessible(true);
			return (List<RenderLayer>) field.get(renderer);
		} catch (ReflectiveOperationException exception) {
			throw new AssertionError("Cannot read the layers of the renderer", exception);
		}
	}

	/**
	 * Shows the fang spell on the evoker. The spell enum is not public, so the check sets the synced value of the spell.
	 * The evoker has no AI, so no goal ends the spell.
	 */
	private static void castFangs(Evoker evoker) {
		try {
			var field = net.minecraft.world.entity.monster.illager.SpellcasterIllager.class
					.getDeclaredField("DATA_SPELL_CASTING_ID");
			field.setAccessible(true);
			@SuppressWarnings("unchecked")
			var data = (net.minecraft.network.syncher.EntityDataAccessor<Byte>) field.get(null);
			evoker.getEntityData().set(data, (byte) 2);
		} catch (ReflectiveOperationException exception) {
			throw new AssertionError("Cannot set the spell of the evoker", exception);
		}
	}

	/**
	 * Poses the model of the renderer for the state, as the renderer does before it draws its layers.
	 */
	@SuppressWarnings("unchecked")
	private static <S extends LivingEntityRenderState> void poseModel(LivingEntityRenderer<?, ?, ?> renderer,
			EntityRenderState state) {
		((net.minecraft.client.model.EntityModel<S>) renderer.getModel()).setupAnim((S) state);
	}

	@SuppressWarnings("unchecked")
	private static <S extends LivingEntityRenderState> Identifier textureOf(LivingEntityRenderer<?, ?, ?> renderer,
			EntityRenderState state) {
		return ((LivingEntityRenderer<?, S, ?>) renderer).getTextureLocation((S) state);
	}

	/**
	 * Compares the baked texture with the base texture. A pixel with a region in the region map is black. A pixel with
	 * no region has the base color.
	 *
	 * @return the failure, or null if each pixel is correct
	 */
	private static String checkRegionMark(Minecraft client, Identifier base, Identifier baked, String name) {
		Identifier regionMap = Identifier.fromNamespaceAndPath("originofspawns", "textures/region/" + name + ".png");
		try (NativeImage source = read(client, base); NativeImage regions = read(client, regionMap)) {
			if (!(client.getTextureManager().getTexture(baked) instanceof DynamicTexture dynamic)) {
				return "The baked texture " + baked + " is not a dynamic texture";
			}
			NativeImage result = dynamic.getPixels();
			int covered = 0;
			for (int y = 0; y < source.getHeight(); y++) {
				for (int x = 0; x < source.getWidth(); x++) {
					int label = regions.getPixel(x * regions.getWidth() / source.getWidth(),
							y * regions.getHeight() / source.getHeight());
					int pixel = result.getPixel(x, y);
					if (ARGB.alpha(label) != 0) {
						covered++;
						if ((pixel & 0xFFFFFF) != 0) {
							return "The pixel " + x + ", " + y + " has a region but it is not black";
						}
					} else if (pixel != source.getPixel(x, y)) {
						return "The pixel " + x + ", " + y + " has no region but it changed";
					}
				}
			}
			return covered > 0 ? null : "The region map " + name + " covers no pixel";
		} catch (IOException exception) {
			return "Cannot read a texture: " + exception;
		}
	}

	private static NativeImage read(Minecraft client, Identifier texture) throws IOException {
		try (InputStream stream = client.getResourceManager().open(texture)) {
			return NativeImage.read(stream);
		}
	}

	/**
	 * Sends the render state of the mob to its gene model layer, and counts the model parts that the layer draws.
	 */
	@SuppressWarnings({"unchecked", "rawtypes"})
	private static int drawnModelParts(LivingEntityRenderer<?, ?, ?> renderer, EntityRenderState state) {
		List<RenderLayer> layers;
		try {
			Field field = LivingEntityRenderer.class.getDeclaredField("layers");
			field.setAccessible(true);
			layers = (List<RenderLayer>) field.get(renderer);
		} catch (ReflectiveOperationException exception) {
			throw new AssertionError("Cannot read the layers of the renderer", exception);
		}
		int[] parts = {0};
		Object[] collector = new Object[1];
		collector[0] = Proxy.newProxyInstance(SubmitNodeCollector.class.getClassLoader(),
				new Class<?>[] {SubmitNodeCollector.class}, (proxy, method, args) -> {
					if (method.getName().equals("submitModelPart")) {
						parts[0]++;
					}
					return method.getReturnType().isInstance(proxy) ? proxy : null;
				});
		for (RenderLayer layer : layers) {
			if (layer instanceof GeneModelLayer<?, ?> geneLayer) {
				((GeneModelLayer) geneLayer).submit(new PoseStack(), (SubmitNodeCollector) collector[0],
						LightCoordsUtil.FULL_BRIGHT, (LivingEntityRenderState) state, 0.0F, 0.0F);
			}
		}
		return parts[0];
	}

	private static void spawn(ServerPlayer player, EntityType<? extends Mob> type, Vec3 pos, List<Identifier> genes) {
		Mob mob = type.create(player.level(), EntitySpawnReason.COMMAND);
		mob.setNoAi(true);
		mob.setPersistenceRequired();
		mob.setPos(pos);
		mob.setYRot(180.0F);
		mob.setYHeadRot(180.0F);
		mob.setYBodyRot(180.0F);
		mob.setAttached(ModAttachments.GENES, new CarriedGenes(genes));
		player.level().addFreshEntity(mob);
	}

	/**
	 * Checks that the glow mask of a gene clears the glow of the pulsating spots of a warden.
	 */
	private static void checkGlowMask(ClientGameTestContext context) {
		String failure = context.computeOnClient(client -> {
			Identifier spots = Identifier.withDefaultNamespace("textures/entity/warden/warden_pulsating_spots_1.png");
			Identifier mark = Identifier.fromNamespaceAndPath("originofspawns_test", "test_warden_mark");
			if (GeneTextures.maskedGlowFor(spots, List.of()) != spots) {
				return "The spots change with no gene";
			}
			Identifier masked = GeneTextures.maskedGlowFor(spots, List.of(mark));
			if (masked == spots) {
				return "The glow mask does not change the spots";
			}
			if (!(client.getTextureManager().getTexture(masked) instanceof DynamicTexture dynamic)) {
				return "The masked spots are not a baked texture";
			}
			try (InputStream stream = client.getResourceManager().open(spots); NativeImage vanilla = NativeImage.read(stream)) {
				int glowing = 0;
				for (int y = 0; y < vanilla.getHeight(); y++) {
					for (int x = 0; x < vanilla.getWidth(); x++) {
						if (ARGB.alpha(vanilla.getPixel(x, y)) > 0) {
							glowing++;
							if (ARGB.alpha(dynamic.getPixels().getPixel(x, y)) > 0) {
								return "A spot under the mask still glows at " + x + ", " + y;
							}
						}
					}
				}
				return glowing > 0 ? null : "The vanilla spots have no glow";
			} catch (java.io.IOException exception) {
				return "Cannot read the spots: " + exception;
			}
		});
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Checks that the ender dragon renderer draws the dragon with the gene marks and draws its gene model. The renderer
	 * of the dragon is not a living entity renderer, so the check calls its submit with a collector that records.
	 */
	private static void checkDragon(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
		Identifier mark = Identifier.fromNamespaceAndPath("originofspawns_test", "test_dragon_mark");
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			spawn(player, EntityTypes.ENDER_DRAGON, player.position().add(0.0, 4.0, 12.0), List.of(mark));
		});
		context.waitTicks(20);
		String failure = context.computeOnClient(client -> {
			var dragon = client.level.getEntitiesOfClass(net.minecraft.world.entity.boss.enderdragon.EnderDragon.class,
					client.player.getBoundingBox().inflate(32.0)).stream().findFirst().orElse(null);
			if (dragon == null) {
				return "The client has no ender dragon";
			}
			EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
			var state = (net.minecraft.client.renderer.entity.state.EnderDragonRenderState) dispatcher.extractEntity(dragon, 1.0F);
			Identifier[] texture = {null};
			int[] parts = {0};
			int[] glows = {0};
			SubmitNodeCollector collector = (SubmitNodeCollector) Proxy.newProxyInstance(SubmitNodeCollector.class.getClassLoader(),
					new Class<?>[] {SubmitNodeCollector.class}, (proxy, method, args) -> {
						if (method.getName().equals("submitModelPart")) {
							parts[0]++;
						} else if (method.getName().equals("submitModel") && args.length > 4
								&& args[3] instanceof net.minecraft.client.renderer.rendertype.RenderType
								&& args[4] instanceof Integer light && light == net.minecraft.util.LightCoordsUtil.FULL_BRIGHT) {
							glows[0]++;
						} else if (method.getName().equals("submitModel") && args.length > 3 && args[3] instanceof Identifier id
								&& texture[0] == null) {
							texture[0] = id;
						}
						return method.getReturnType().isInstance(proxy) ? proxy : null;
					});
			@SuppressWarnings("unchecked")
			var renderer = (net.minecraft.client.renderer.entity.EntityRenderer<net.minecraft.world.entity.boss.enderdragon.EnderDragon,
					net.minecraft.client.renderer.entity.state.EnderDragonRenderState>) dispatcher.getRenderer(dragon);
			renderer.submit(state, new PoseStack(), collector, new net.minecraft.client.renderer.state.level.CameraRenderState());
			Identifier base = Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon.png");
			if (texture[0] == null || texture[0].equals(base)) {
				return "The dragon renderer draws the base texture, with no gene marks";
			}
			String region = checkRegionMark(client, base, texture[0], "ender_dragon");
			if (region != null) {
				return region;
			}
			if (parts[0] == 0) {
				return "The dragon renderer draws no part of the gene model";
			}
			// The same dragon with no genes draws only the vanilla glow at full light. The gene adds its glow layer.
			int withGene = glows[0];
			glows[0] = 0;
			state.setData(GeneTextures.GENES, List.of());
			renderer.submit(state, new PoseStack(), collector, new net.minecraft.client.renderer.state.level.CameraRenderState());
			return withGene == glows[0] + 1 ? null
					: "The glow layer of the gene draws " + (withGene - glows[0]) + " times at full light, not 1 time";
		});
		singleplayer.getServer().runOnServer(server -> server.overworld().getEntities(EntityTypes.ENDER_DRAGON, dragon -> true)
				.forEach(net.minecraft.world.entity.Entity::discard));
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Checks that the glow mask of a spider gene replaces the red vanilla eyes, and that its glow layer draws one more
	 * time at full light. The check calls the submit of the spider renderer with a collector that records.
	 */
	private static void checkSpiderEyes(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
		Identifier mark = Identifier.fromNamespaceAndPath("originofspawns_test", "test_spider_eyes");
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			spawn(player, EntityTypes.SPIDER, player.position().add(0.0, 0.0, 4.0), List.of(mark));
		});
		context.waitTicks(20);
		String failure = context.computeOnClient(client -> {
			var spider = client.level.getEntitiesOfClass(net.minecraft.world.entity.monster.spider.Spider.class,
					client.player.getBoundingBox().inflate(16.0)).stream().findFirst().orElse(null);
			if (spider == null) {
				return "The client has no spider";
			}
			EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
			var state = dispatcher.extractEntity(spider, 1.0F);
			List<String> types = new java.util.ArrayList<>();
			int[] glows = {0};
			SubmitNodeCollector collector = (SubmitNodeCollector) Proxy.newProxyInstance(SubmitNodeCollector.class.getClassLoader(),
					new Class<?>[] {SubmitNodeCollector.class}, (proxy, method, args) -> {
						if (method.getName().equals("submitModel") && args.length > 4
								&& args[3] instanceof net.minecraft.client.renderer.rendertype.RenderType type) {
							types.add(type.toString());
							if (args[4] instanceof Integer light && light == net.minecraft.util.LightCoordsUtil.FULL_BRIGHT) {
								glows[0]++;
							}
						}
						return method.getReturnType().isInstance(proxy) ? proxy : null;
					});
			@SuppressWarnings("unchecked")
			var renderer = (net.minecraft.client.renderer.entity.EntityRenderer<net.minecraft.world.entity.Entity,
					net.minecraft.client.renderer.entity.state.EntityRenderState>) dispatcher.getRenderer(spider);
			renderer.submit(state, new PoseStack(), collector, new net.minecraft.client.renderer.state.level.CameraRenderState());
			List<String> withGene = List.copyOf(types);
			int glowsWithGene = glows[0];
			types.clear();
			glows[0] = 0;
			state.setData(GeneTextures.GENES, List.of());
			renderer.submit(state, new PoseStack(), collector, new net.minecraft.client.renderer.state.level.CameraRenderState());
			if (types.stream().noneMatch(type -> type.contains("spider_eyes"))) {
				return "A plain spider draws no vanilla eyes: " + types;
			}
			if (withGene.stream().anyMatch(type -> type.contains("spider_eyes"))) {
				return "The glow mask does not replace the vanilla eyes: " + withGene;
			}
			return glowsWithGene == glows[0] + 1 ? null
					: "The glow layer of the gene draws " + (glowsWithGene - glows[0]) + " times at full light, not 1 time";
		});
		singleplayer.getServer().runOnServer(server -> server.overworld().getEntities(EntityTypes.SPIDER, spider -> true)
				.forEach(net.minecraft.world.entity.Entity::discard));
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Checks that a finch draws with the texture of its feather color and shows only the part of its beak, and that a
	 * baby finch draws with its own model.
	 */
	private static void checkFinch(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			var finch = io.github.stivengjekaj.originofspawns.registry.ModEntities.FINCH.create(player.level(),
					EntitySpawnReason.COMMAND);
			finch.setNoAi(true);
			finch.setPersistenceRequired();
			finch.setPos(player.position().add(0.0, 0.0, 3.0));
			finch.setBeak(io.github.stivengjekaj.originofspawns.finch.Beak.CACTUS);
			finch.setColor(io.github.stivengjekaj.originofspawns.finch.FeatherColor.OLIVE);
			player.level().addFreshEntity(finch);
			var baby = io.github.stivengjekaj.originofspawns.registry.ModEntities.FINCH.create(player.level(),
					EntitySpawnReason.COMMAND);
			baby.setNoAi(true);
			baby.setPersistenceRequired();
			baby.setBaby(true);
			baby.setPos(player.position().add(1.0, 0.0, 3.0));
			baby.setBeak(io.github.stivengjekaj.originofspawns.finch.Beak.TREE);
			player.level().addFreshEntity(baby);
		});
		context.waitTicks(20);
		String failure = context.computeOnClient(client -> {
			var finches = client.level.getEntitiesOfClass(io.github.stivengjekaj.originofspawns.finch.Finch.class,
					client.player.getBoundingBox().inflate(16.0));
			var adult = finches.stream().filter(finch -> !finch.isBaby()).findFirst().orElse(null);
			var baby = finches.stream().filter(net.minecraft.world.entity.LivingEntity::isBaby).findFirst().orElse(null);
			if (adult == null || baby == null) {
				return "The client has no adult and baby finch: " + finches.size();
			}
			if (adult.beak() != io.github.stivengjekaj.originofspawns.finch.Beak.CACTUS) {
				return "The client did not get the beak: " + adult.beak();
			}
			EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
			if (!(dispatcher.getRenderer(adult) instanceof io.github.stivengjekaj.originofspawns.client.render.finch.FinchRenderer renderer)) {
				return "The finch has no finch renderer";
			}
			var state = (io.github.stivengjekaj.originofspawns.client.render.finch.FinchRenderState) dispatcher.extractEntity(adult, 1.0F);
			Identifier texture = renderer.getTextureLocation(state);
			if (!texture.getPath().endsWith("finch/olive.png") || client.getResourceManager().getResource(texture).isEmpty()) {
				return "The olive finch has no olive texture: " + texture;
			}
			var model = new io.github.stivengjekaj.originofspawns.client.render.finch.FinchModel(
					client.getEntityModels().bakeLayer(io.github.stivengjekaj.originofspawns.client.render.finch.FinchRenderer.LAYER));
			model.setupAnim(state);
			for (var beak : io.github.stivengjekaj.originofspawns.finch.Beak.values()) {
				if (model.beakPart(beak).visible != (beak == io.github.stivengjekaj.originofspawns.finch.Beak.CACTUS)) {
					return "The " + beak + " part has the wrong visibility";
				}
			}
			int[] models = {0};
			SubmitNodeCollector collector = (SubmitNodeCollector) Proxy.newProxyInstance(SubmitNodeCollector.class.getClassLoader(),
					new Class<?>[] {SubmitNodeCollector.class}, (proxy, method, args) -> {
						if (method.getName().equals("submitModel")) {
							models[0]++;
						}
						return method.getReturnType().isInstance(proxy) ? proxy : null;
					});
			var babyState = (io.github.stivengjekaj.originofspawns.client.render.finch.FinchRenderState) dispatcher.extractEntity(baby, 1.0F);
			renderer.submit(babyState, new PoseStack(), collector, new net.minecraft.client.renderer.state.level.CameraRenderState());
			return models[0] > 0 ? null : "The baby finch draws no model";
		});
		singleplayer.getServer().runOnServer(server -> server.overworld().getEntities(
				io.github.stivengjekaj.originofspawns.registry.ModEntities.FINCH, finch -> true)
				.forEach(net.minecraft.world.entity.Entity::discard));
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	/**
	 * Checks that a cow with a parasite draws with a texture that has specks, and that the cured cow draws with the
	 * vanilla texture again.
	 */
	private static void checkParasiteSpecks(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			spawn(player, EntityTypes.COW, player.position().add(0.0, 0.0, 4.0), List.of());
			server.overworld().getEntities(EntityTypes.COW, cow -> true).forEach(cow ->
					io.github.stivengjekaj.originofspawns.evolution.Parasites.infect(cow, server.overworld()));
		});
		context.waitTicks(10);
		String failure = context.computeOnClient(client -> {
			var cow = client.level.getEntitiesOfClass(net.minecraft.world.entity.animal.cow.Cow.class,
					client.player.getBoundingBox().inflate(16.0)).stream().findFirst().orElse(null);
			if (cow == null) {
				return "The client has no cow";
			}
			if (!cow.hasAttached(ModAttachments.PARASITE)) {
				return "The client does not know the parasite of the cow";
			}
			var state = client.getEntityRenderDispatcher().extractEntity(cow, 1.0F);
			List<Identifier> genes = state.getData(GeneTextures.GENES);
			if (genes == null || genes.stream().noneMatch(id -> id.getPath().startsWith(GeneTextures.PARASITE_PREFIX))) {
				return "The render state of the cow has no parasite: " + genes;
			}
			Identifier base = Identifier.withDefaultNamespace("textures/entity/cow/cow_temperate.png");
			Identifier speckled = GeneTextures.textureFor(base, genes, GeneTextures.Layout.ADULT);
			return speckled.equals(base) ? "The texture of the cow with a parasite has no specks" : null;
		});
		singleplayer.getServer().runOnServer(server -> server.overworld().getEntities(EntityTypes.COW, cow -> true)
				.forEach(net.minecraft.world.entity.Entity::discard));
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}
}
