package io.github.stivengjekaj.originofspawns.test;

import java.util.List;

import io.github.stivengjekaj.originofspawns.client.render.GeneModels;
import io.github.stivengjekaj.originofspawns.client.render.GeneTextures;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.visual.GeneModel;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.phys.Vec3;

/**
 * Starts the game, shows zombies with genes, and checks that they get a baked texture.
 */
public class GeneTextureClientTest implements FabricClientGameTest {
	private static final Identifier CINDER = Identifier.fromNamespaceAndPath("originofspawns", "cinder");
	private static final Identifier IRONHIDE = Identifier.fromNamespaceAndPath("originofspawns", "ironhide");
	private static final Identifier BONERUNNER = Identifier.fromNamespaceAndPath("originofspawns", "bonerunner");
	private static final Identifier TEST_GENE = Identifier.fromNamespaceAndPath("originofspawns_test", "test_heat_skin");
	private static final Identifier TEST_PLAIN_GENE = Identifier.fromNamespaceAndPath("originofspawns_test", "test_swift");
	private static final Identifier ZOMBIE_TEXTURE = Identifier.withDefaultNamespace("textures/entity/zombie/zombie.png");

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getServer().runCommand("time set midnight");
			context.runOnClient(client -> client.options.gamma().set(1.0));
			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				player.setYRot(0.0F);
				player.setXRot(10.0F);
				player.connection.teleport(player.getX(), player.getY(), player.getZ(), 0.0F, 10.0F);
				Vec3 front = player.position().add(0.0, 0.0, 3.0);
				spawn(player, front.add(-1.2, 0.0, 0.0), List.of());
				spawn(player, front, List.of(CINDER));
				spawn(player, front.add(1.2, 0.0, 0.0), List.of(CINDER, IRONHIDE));
				spawn(player, front.add(2.4, 0.0, 0.0), List.of(BONERUNNER));
				spawn(player, front.add(-2.4, 0.0, 0.0), List.of(CINDER, IRONHIDE, BONERUNNER));
			});
			context.waitTicks(40);

			boolean synced = context.computeOnClient(client -> client.level.getEntitiesOfClass(Zombie.class,
					client.player.getBoundingBox().inflate(8.0)).stream().anyMatch(zombie -> {
						CarriedGenes genes = zombie.getAttached(ModAttachments.GENES);
						return genes != null && genes.genes().contains(IRONHIDE);
					}));
			if (!synced) {
				throw new AssertionError("The client does not have the genes of the zombie");
			}
			Identifier baked = context.computeOnClient(client -> GeneTextures.textureFor(ZOMBIE_TEXTURE, List.of(TEST_GENE)));
			if (baked.equals(ZOMBIE_TEXTURE)) {
				throw new AssertionError("A gene with a visual gives the vanilla texture");
			}
			Identifier plain = context.computeOnClient(client -> GeneTextures.textureFor(ZOMBIE_TEXTURE, List.of(TEST_PLAIN_GENE)));
			if (!plain.equals(ZOMBIE_TEXTURE)) {
				throw new AssertionError("A gene with no visual changes the texture");
			}
			Identifier again = context.computeOnClient(client -> GeneTextures.textureFor(ZOMBIE_TEXTURE, List.of(TEST_GENE)));
			// The donkey and the mule have no mane, so Ram Charge uses their own visual. The horse keeps the mane mark.
			Identifier ram = Identifier.fromNamespaceAndPath("originofspawns", "ram_charge");
			String species = context.computeOnClient(client -> {
				var donkey = io.github.stivengjekaj.originofspawns.client.render.GeneVisuals.forSpecies(List.of(ram),
						net.minecraft.world.entity.EntityTypes.DONKEY);
				var mule = io.github.stivengjekaj.originofspawns.client.render.GeneVisuals.forSpecies(List.of(ram),
						net.minecraft.world.entity.EntityTypes.MULE);
				var horse = io.github.stivengjekaj.originofspawns.client.render.GeneVisuals.forSpecies(List.of(ram),
						net.minecraft.world.entity.EntityTypes.HORSE);
				Identifier donkeyTexture = Identifier.withDefaultNamespace("textures/entity/horse/donkey.png");
				Identifier donkeyBaked = GeneTextures.textureFor(donkeyTexture, donkey, GeneTextures.Layout.ADULT);
				return donkey + " " + mule + " " + horse + " " + !donkeyBaked.equals(donkeyTexture);
			});
			if (!species.equals("[originofspawns:donkey/ram_charge] [originofspawns:mule/ram_charge] "
					+ "[originofspawns:ram_charge] true")) {
				throw new AssertionError("Ram Charge of the equines: " + species);
			}
			mirageWater(context, singleplayer);
			if (!again.equals(baked)) {
				throw new AssertionError("The same genes give a second texture");
			}
			boolean glowSplit = context.computeOnClient(client -> {
				GeneModels.Baked fuse = GeneModels.get(Identifier.fromNamespaceAndPath("originofspawns_test", "test_fuse"));
				return fuse != null && fuse.parts().get(GeneModel.Bone.BODY).hasChild("part0")
						&& !fuse.parts().get(GeneModel.Bone.BODY).hasChild("part1")
						&& fuse.glowing().get(GeneModel.Bone.BODY).hasChild("part1")
						&& !fuse.glowing().get(GeneModel.Bone.BODY).hasChild("part0");
			});
			if (!glowSplit) {
				throw new AssertionError("The glowing part of a gene model is not apart from the other parts");
			}
			// The screenshot shows the real genes for a person to check. From left to right: Bonerunner,
			// Cinder with Ironhide, Cinder, plain, and all three genes.
			context.takeScreenshot("zombie_genes");
		}
	}

	private static void spawn(ServerPlayer player, Vec3 pos, List<Identifier> genes) {
		Zombie zombie = EntityTypes.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
		zombie.setNoAi(true);
		zombie.setPersistenceRequired();
		zombie.setPos(pos);
		zombie.setYRot(180.0F);
		zombie.setYHeadRot(180.0F);
		zombie.setYBodyRot(180.0F);
		zombie.setAttached(ModAttachments.GENES, new CarriedGenes(genes));
		player.level().addFreshEntity(zombie);
	}

	/**
	 * A husk with Mirage Water on sand at noon: a player 15 blocks away sees the false pool, and a player 5 blocks away
	 * sees none.
	 */
	private static void mirageWater(net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext context,
			net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext singleplayer) {
		String fades = context.computeOnClient(client -> {
			float[] values = {io.github.stivengjekaj.originofspawns.client.render.MirageWater.fade(5.0),
					io.github.stivengjekaj.originofspawns.client.render.MirageWater.fade(8.5),
					io.github.stivengjekaj.originofspawns.client.render.MirageWater.fade(15.0),
					io.github.stivengjekaj.originofspawns.client.render.MirageWater.fade(30.0)};
			return java.util.Arrays.toString(values);
		});
		if (!fades.equals("[0.0, 0.5, 1.0, 0.0]")) {
			throw new AssertionError("The fade of the Mirage Water pool: " + fades);
		}
		// At 15 blocks, the low point of the wave is still clear to see.
		float low = io.github.stivengjekaj.originofspawns.client.render.MirageWater.alpha(
				io.github.stivengjekaj.originofspawns.client.render.MirageWater.fade(15.0), 0.75F);
		if (low < 0.65F) {
			throw new AssertionError("The Mirage Water pool at 15 blocks is faint: alpha " + low);
		}
		// The bright edge points away from the player. Put the model point through the turn and the flip of the
		// renderer of a living entity, and compare it with the line from the player to the husk.
		for (float body : new float[] {0.0F, 37.0F, 90.0F, 180.0F, 251.0F}) {
			for (double[] d : new double[][] {{0.0, -15.0}, {15.0, 0.0}, {-6.0, 9.0}, {4.0, 11.0}}) {
				float far = io.github.stivengjekaj.originofspawns.client.render.MirageWater.farAngle(d[0], d[1], body);
				org.joml.Vector3f point = new org.joml.Matrix4f()
						.rotateY((float) Math.toRadians(180.0F - body)).scale(-1.0F, -1.0F, 1.0F)
						.transformDirection(new org.joml.Vector3f((float) Math.cos(far), 0.0F, (float) Math.sin(far)));
				double length = Math.hypot(d[0], d[1]);
				if (Math.abs(point.x - d[0] / length) > 1.0E-4 || Math.abs(point.z - d[1] / length) > 1.0E-4) {
					throw new AssertionError("The bright edge of the Mirage Water pool points to " + point + " for body "
							+ body + " and the line " + java.util.Arrays.toString(d));
				}
			}
		}
		singleplayer.getServer().runCommand("time set noon");
		singleplayer.getServer().runCommand("weather clear");
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			var level = player.level();
			// The husk stands behind the player, away from the zombies of the other checks, and the player turns to it.
			net.minecraft.core.BlockPos feet = net.minecraft.core.BlockPos.containing(player.position().add(0.0, 0.0, -15.0));
			player.connection.teleport(player.getX(), player.getY(), player.getZ(), 180.0F, 25.0F);
			for (int x = -1; x <= 1; x++) {
				for (int z = -1; z <= 1; z++) {
					level.setBlockAndUpdate(feet.offset(x, -1, z), net.minecraft.world.level.block.Blocks.SAND.defaultBlockState());
					level.setBlockAndUpdate(feet.offset(x, 0, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
					level.setBlockAndUpdate(feet.offset(x, 1, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
				}
			}
			var husk = EntityTypes.HUSK.create(level, EntitySpawnReason.COMMAND);
			husk.setNoAi(true);
			husk.setPersistenceRequired();
			husk.setPos(Vec3.atBottomCenterOf(feet));
			husk.setAttached(ModAttachments.GENES, new CarriedGenes(List.of(
					io.github.stivengjekaj.originofspawns.client.render.MirageWater.GENE)));
			level.addFreshEntity(husk);
		});
		context.waitTicks(40);
		String far = context.computeOnClient(client -> {
			var husks = client.level.getEntitiesOfClass(net.minecraft.world.entity.monster.zombie.Husk.class,
					client.player.getBoundingBox().inflate(20.0));
			if (husks.isEmpty()) {
				return "the husk is not on the client";
			}
			var pool = io.github.stivengjekaj.originofspawns.client.render.MirageWater.of(husks.getFirst(), 0.0F);
			if (pool == null) {
				return "a player 15 blocks away sees no pool";
			}
			// The sky part of the pool is the sky color of the world at the husk, not a fixed blue.
			var husk = husks.getFirst();
			int sky = net.minecraft.util.ARGB.colorFromVector3f(client.level.environmentAttributes().getValue(
					net.minecraft.world.attribute.EnvironmentAttributes.SKY_COLOR, husk.position(), null)) & 0xFFFFFF;
			int water = client.level.getBiome(husk.blockPosition()).value().getWaterColor();
			int expected = io.github.stivengjekaj.originofspawns.client.render.MirageWater.mix(water, sky);
			return pool.color() == expected ? null
					: "the pool color is " + Integer.toHexString(pool.color()) + ", not " + Integer.toHexString(expected);
		});
		if (far != null) {
			throw new AssertionError(far);
		}
		context.waitTicks(5);
		context.takeScreenshot("mirage_water");
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			player.connection.teleport(player.getX(), player.getY(), player.getZ() - 10.0, 180.0F, 25.0F);
		});
		context.waitTicks(10);
		context.takeScreenshot("mirage_water_near");
		String near = context.computeOnClient(client -> {
			var husk = client.level.getEntitiesOfClass(net.minecraft.world.entity.monster.zombie.Husk.class,
					client.player.getBoundingBox().inflate(20.0)).getFirst();
			return io.github.stivengjekaj.originofspawns.client.render.MirageWater.of(husk, 0.0F) == null ? null
					: "a player 5 blocks away still sees the pool";
		});
		if (near != null) {
			throw new AssertionError(near);
		}
		// The checks after this one look at the zombies in front of the first place.
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			player.connection.teleport(player.getX(), player.getY(), player.getZ() + 10.0, 0.0F, 10.0F);
		});
		context.waitTicks(10);
	}
}
