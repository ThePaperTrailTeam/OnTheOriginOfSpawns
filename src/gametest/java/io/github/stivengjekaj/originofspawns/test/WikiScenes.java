package io.github.stivengjekaj.originofspawns.test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.evolution.ArmsRaces;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.Parasites;
import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.FeatherColor;
import io.github.stivengjekaj.originofspawns.finch.Finch;
import io.github.stivengjekaj.originofspawns.galapagos.BeagleStructure;
import io.github.stivengjekaj.originofspawns.galapagos.GalapagosLayout;
import io.github.stivengjekaj.originofspawns.galapagos.GalapagosTemplatePiece;
import io.github.stivengjekaj.originofspawns.galapagos.IsleKind;
import io.github.stivengjekaj.originofspawns.galapagos.IslePiece;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.registry.ModEntities;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.phys.Vec3;

/**
 * Takes the pictures of the wiki pages "Mobs against mobs" and "The voyage". It runs only when the environment
 * variable ORIGINOFSPAWNS_WIKI_SCENES is set, and writes the pictures to build/wiki_scenes.
 *
 * <p>It builds a sea on the flat test world, places a Galapagos and the wreck of the Beagle in it, and poses a finch
 * of each beak and a cow with a parasite. Then it gives the world an arms race of wolves against skeletons and opens
 * the Arms races and Parasites tabs of the notebook.
 */
final class WikiScenes {
	private static final Path OUTPUT = projectRoot().resolve("build/wiki_scenes");
	/** The water of the sea is this deep. */
	private static final int DEPTH = 12;
	/** The sea reaches this far from the center of the Galapagos. */
	private static final int SEA_REACH = 200;
	/** The wreck lies this far south of the center of the Galapagos. */
	private static final int BEAGLE_OFFSET = 150;
	/** The flags of a block change: send it to the client and do not update the neighbors. */
	private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
	private static final Identifier WOLF = Identifier.withDefaultNamespace("wolf");
	private static final Identifier SKELETON = Identifier.withDefaultNamespace("skeleton");
	private static final List<Identifier> WOLF_GENES = List.of(Identifier.fromNamespaceAndPath("originofspawns", "alpha_mark"),
			Identifier.fromNamespaceAndPath("originofspawns", "bone_crush"),
			Identifier.fromNamespaceAndPath("originofspawns", "bitten_hide"));
	private static final Identifier HOUNDSHOT = Identifier.fromNamespaceAndPath("originofspawns", "houndshot");

	private WikiScenes() {
	}

	private static Path projectRoot() {
		Path dir = Path.of(System.getProperty("user.dir")).toAbsolutePath();
		while (dir != null && !Files.exists(dir.resolve("gradle.properties"))) {
			dir = dir.getParent();
		}
		return dir == null ? Path.of(System.getProperty("user.dir")) : dir;
	}

	static void run(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			var server = singleplayer.getServer();
			server.runCommand("time set 5000");
			server.runCommand("weather clear");
			server.runCommand("gamerule advance_time false");
			server.runCommand("gamerule advance_weather false");
			server.runCommand("gamerule spawn_monsters false");
			context.runOnClient(client -> {
				client.options.renderDistance().set(12);
				client.options.bobView().set(false);
				client.options.fov().set(70);
			});
			BlockPos center = server.computeOnServer(s -> {
				ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
				player.setGameMode(GameType.SPECTATOR);
				return player.blockPosition().below();
			});
			int ground = center.getY();
			int sea = ground + DEPTH + 1;
			Map<String, Vec3[]> views = server.computeOnServer(s -> build(s.overworld(), center, ground, sea));
			setHud(context, true);
			// The client does not redraw all the chunks after so many block changes. Far away, it drops the chunks, and
			// back near the sea it gets them new from the server.
			Vec3 away = new Vec3(center.getX() + 2000.5, sea + 30.0, center.getZ() + 0.5);
			look(context, singleplayer, away, away.add(0.0, -10.0, 10.0), 100);
			for (var view : views.entrySet()) {
				// The first view needs the time to build the chunks of the whole sea.
				look(context, singleplayer, view.getValue()[0], view.getValue()[1], view.getKey().equals("galapagos") ? 600 : 160);
				shoot(context, view.getKey(), true);
			}
			finches(context, singleplayer, center.offset(SEA_REACH + 40, 0, 0));
			parasite(context, singleplayer, center.offset(SEA_REACH + 90, 0, 30));
			setHud(context, false);
			notebook(context, singleplayer);
		}
	}

	/**
	 * Builds the sea, the Galapagos, and the Beagle, and returns the views of the pictures: the eye and the target.
	 */
	private static Map<String, Vec3[]> build(ServerLevel level, BlockPos center, int ground, int sea) {
		for (int x = -SEA_REACH; x <= SEA_REACH; x++) {
			for (int z = -SEA_REACH; z <= SEA_REACH; z++) {
				BlockPos column = center.offset(x, 0, z);
				level.getChunk(column.getX() >> 4, column.getZ() >> 4);
				level.setBlock(column.atY(ground), Blocks.SAND.defaultBlockState(), FLAGS);
				for (int y = ground + 1; y < sea; y++) {
					level.setBlock(column.atY(y), Blocks.WATER.defaultBlockState(), FLAGS);
				}
			}
		}
		var ocean = new GalapagosLayout.Ground() {
			@Override
			public int floor(int x, int z) {
				return ground;
			}

			@Override
			public boolean ocean(int x, int z) {
				return true;
			}
		};
		GalapagosLayout layout = GalapagosLayout.plan(RandomSource.create(11L), ChunkPos.containing(center), center.getX(),
				center.getZ(), sea, ocean, level.getStructureTemplateManager());
		if (layout == null) {
			throw new AssertionError("The sea of the scenes gives no Galapagos");
		}
		List<StructurePiece> pieces = new ArrayList<>(layout.pieces());
		pieces.sort((a, b) -> Boolean.compare(!(a instanceof IslePiece), !(b instanceof IslePiece)));
		for (StructurePiece piece : pieces) {
			place(level, piece, center);
		}
		BlockPos main = pieces.stream().filter(piece -> piece instanceof IslePiece isle && isle.kind() == IsleKind.MAIN)
				.map(piece -> piece.getBoundingBox().getCenter()).findFirst().orElseThrow();
		BoundingBox camp = pieces.stream().filter(piece -> piece instanceof GalapagosTemplatePiece template
				&& template.templateName().equals(GalapagosLayout.CAMP.toString())).map(StructurePiece::getBoundingBox)
				.findFirst().orElseThrow();

		// The wreck lies south of the isles, with a beach to its south, as a wreck near a coast does.
		BlockPos wreck = center.offset(0, 0, BEAGLE_OFFSET);
		for (int x = -45; x <= 45; x++) {
			for (int z = -30; z <= 48; z++) {
				BlockPos column = wreck.offset(x, 0, z);
				int top = z < 24 ? sea - BeagleStructure.DEPTH - 1 : Math.min(sea + 1, sea - BeagleStructure.DEPTH - 1 + (z - 23));
				for (int y = ground; y <= top; y++) {
					level.setBlock(column.atY(y), Blocks.SAND.defaultBlockState(), FLAGS);
				}
			}
		}
		var beagle = new GalapagosTemplatePiece(level.getStructureTemplateManager(), BeagleStructure.WRECK, wreck,
				sea - BeagleStructure.DEPTH, Rotation.NONE);
		place(level, beagle, wreck);

		BlockPos campMid = camp.getCenter();
		double dx = campMid.getX() - main.getX();
		double dz = campMid.getZ() - main.getZ();
		double length = Math.max(1.0, Math.sqrt(dx * dx + dz * dz));
		Vec3 campTarget = Vec3.atCenterOf(campMid).add(0.0, -1.0, 0.0);
		Vec3 campEye = campTarget.add(dx / length * 13.0 - dz / length * 5.0, 7.0, dz / length * 13.0 + dx / length * 5.0);
		Vec3 groupTarget = new Vec3(center.getX() + 0.5, sea, center.getZ() + 0.5);
		Vec3 wreckTarget = Vec3.atCenterOf(beagle.getBoundingBox().getCenter()).add(0.0, 2.0, 0.0);
		return new java.util.LinkedHashMap<>(Map.of(
				"galapagos", new Vec3[] {groupTarget.add(-70.0, 55.0, 80.0), groupTarget},
				"galapagos_camp", new Vec3[] {campEye, campTarget},
				"beagle", new Vec3[] {wreckTarget.add(-30.0, 16.0, 34.0), wreckTarget}));
	}

	/**
	 * Places a piece in all the chunks of its box, as the world does.
	 */
	private static void place(ServerLevel level, StructurePiece piece, BlockPos reference) {
		BoundingBox box = piece.getBoundingBox();
		for (int chunkX = box.minX() >> 4; chunkX <= box.maxX() >> 4; chunkX++) {
			for (int chunkZ = box.minZ() >> 4; chunkZ <= box.maxZ() >> 4; chunkZ++) {
				ChunkPos chunk = new ChunkPos(chunkX, chunkZ);
				level.getChunk(chunkX, chunkZ);
				piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(),
						new BoundingBox(chunk.getMinBlockX(), level.getMinY(), chunk.getMinBlockZ(), chunk.getMaxBlockX(),
								level.getMaxY(), chunk.getMaxBlockZ()), chunk, reference);
			}
		}
	}

	/**
	 * Poses a finch of each beak on a fence post, seen from the side, and takes a picture of each.
	 */
	private static void finches(ClientGameTestContext context, TestSingleplayerContext singleplayer, BlockPos at) {
		FeatherColor[] colors = {FeatherColor.BROWN, FeatherColor.STREAKED, FeatherColor.BROWN, FeatherColor.OLIVE,
				FeatherColor.STREAKED, FeatherColor.BROWN};
		context.runOnClient(client -> client.options.fov().set(30));
		for (Beak beak : Beak.values()) {
			int index = beak.ordinal();
			BlockPos post = at.offset(index * 6, 1, 0);
			singleplayer.getServer().runOnServer(s -> {
				ServerLevel level = s.overworld();
				level.setBlock(post, Blocks.OAK_FENCE.defaultBlockState(), FLAGS);
				Finch finch = ModEntities.FINCH.create(level, EntitySpawnReason.COMMAND);
				finch.setNoAi(true);
				finch.setBeak(beak);
				finch.setColor(colors[index]);
				finch.snapTo(post.getX() + 0.5, post.getY() + 1.5, post.getZ() + 0.5, 90.0F, 0.0F);
				finch.setYHeadRot(90.0F);
				finch.setYBodyRot(90.0F);
				level.addFreshEntity(finch);
			});
			Vec3 target = new Vec3(post.getX() + 0.5, post.getY() + 1.72, post.getZ() + 0.5);
			look(context, singleplayer, target.add(0.0, 0.35, 1.9), target);
			shoot(context, "finch_" + beak.getSerializedName(), true);
		}
		context.runOnClient(client -> client.options.fov().set(70));
	}

	/**
	 * Poses a cow with a parasite next to a healthy cow, and takes a picture of them.
	 */
	private static void parasite(ClientGameTestContext context, TestSingleplayerContext singleplayer, BlockPos at) {
		singleplayer.getServer().runOnServer(s -> {
			ServerLevel level = s.overworld();
			for (int each = 0; each < 2; each++) {
				Mob cow = EntityTypes.COW.create(level, EntitySpawnReason.COMMAND);
				cow.setNoAi(true);
				cow.snapTo(at.getX() + 0.5 + each * 2.2, at.getY() + 1.0, at.getZ() + 0.5, 90.0F, 0.0F);
				cow.setYHeadRot(90.0F);
				cow.setYBodyRot(90.0F);
				level.addFreshEntity(cow);
				if (each == 0) {
					Parasites.infect(cow, level);
				}
			}
		});
		context.runOnClient(client -> client.options.fov().set(40));
		Vec3 target = new Vec3(at.getX() + 1.6, at.getY() + 1.8, at.getZ() + 0.5);
		look(context, singleplayer, target.add(0.0, 0.6, 3.6), target);
		shoot(context, "parasite_cow", true);
		context.runOnClient(client -> client.options.fov().set(70));
	}

	/**
	 * Gives the world 14 days of an arms race of wolves against skeletons in the cold biomes, and 3 kinds of parasite
	 * that the player saw. Then it opens the notebook at the Arms races and the Parasites tabs.
	 */
	private static void notebook(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
		singleplayer.getServer().runOnServer(WikiScenes::raceAndParasites);
		context.waitTicks(5);
		singleplayer.getServer().runOnServer(s -> {
			ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
			player.setGameMode(GameType.CREATIVE);
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BEAGLE_NOTEBOOK));
			player.getItemInHand(InteractionHand.MAIN_HAND).use(player.level(), player, InteractionHand.MAIN_HAND);
		});
		context.waitForScreen(NotebookScreen.class);
		for (NotebookScreen.WorldTab tab : List.of(NotebookScreen.WorldTab.ARMS_RACES, NotebookScreen.WorldTab.PARASITES)) {
			context.runOnClient(client -> ((NotebookScreen) client.gui.screen()).showWorld(tab));
			context.waitTicks(5);
			shoot(context, "book_world_" + tab.name().toLowerCase(java.util.Locale.ROOT), false);
		}
		context.setScreen(() -> null);
	}

	private static void raceAndParasites(MinecraftServer server) {
		ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
		ServerLevel level = server.overworld();
		GenePools pools = GenePools.get(server);
		ArmsRaces races = ArmsRaces.get(server);
		ArmsRaces.Pair pair = new ArmsRaces.Pair(WOLF, SKELETON, BiomeCategory.COLD);
		Map<Identifier, Float> wolfStart = new java.util.HashMap<>();
		for (Identifier gene : WOLF_GENES) {
			wolfStart.put(gene, Math.max(0.02F, pools.frequency(WOLF, BiomeCategory.COLD, gene)));
			pools.setFrequency(WOLF, BiomeCategory.COLD, gene, wolfStart.get(gene));
		}
		float houndStart = Math.max(0.02F, pools.frequency(SKELETON, BiomeCategory.COLD, HOUNDSHOT));
		pools.setFrequency(SKELETON, BiomeCategory.COLD, HOUNDSHOT, houndStart);
		// The wolves adapt fast at first. The skeletons answer late, but their answer grows each day, so the race swings.
		for (long day = 1; day <= 14; day++) {
			for (int kill = 0; kill < ArmsRaces.START_KILLS; kill++) {
				races.onKill(server, pools, pair, day);
			}
			for (Identifier gene : WOLF_GENES) {
				pools.setFrequency(WOLF, BiomeCategory.COLD, gene, Math.min(0.9F, wolfStart.get(gene) * (1.0F + 0.25F * day)));
			}
			pools.setFrequency(SKELETON, BiomeCategory.COLD, HOUNDSHOT, Math.min(0.9F, houndStart * (1.0F + 0.04F * day * day)));
			races.daily(server, pools, day);
		}
		var evolution = PlayerEvolution.of(player);
		// With an inherited gene and a school, the notebook opens and not the screens of the first start.
		evolution.inherited = java.util.Optional.of(io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("stone_sense"));
		evolution.school = java.util.Optional.of(PlayerEvolution.School.LAMARCK);
		evolution.notes = new PlayerEvolution.Notes(evolution.notes.records(), Map.of(WOLF, List.of("cold"), SKELETON,
				List.of("cold"), Identifier.withDefaultNamespace("cow"), List.of("temperate"),
				Identifier.withDefaultNamespace("chicken"), List.of("temperate"), Identifier.withDefaultNamespace("zombie"),
				List.of("temperate")));
		for (var type : List.of(EntityTypes.COW, EntityTypes.CHICKEN, EntityTypes.ZOMBIE)) {
			Mob mob = type.create(level, EntitySpawnReason.COMMAND);
			mob.setNoAi(true);
			mob.snapTo(player.getX(), player.getY() + 40.0, player.getZ(), 0.0F, 0.0F);
			level.addFreshEntity(mob);
			Parasites.infect(mob, level);
			Parasites.see(player, mob);
			mob.discard();
		}
		// A change inside the attachment does not sync. A new attachment syncs, so the client knows the first start.
		player.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.PLAYER, PlayerEvolution.of(player).copy());
	}

	private static void look(ClientGameTestContext context, TestSingleplayerContext singleplayer, Vec3 eye, Vec3 at) {
		look(context, singleplayer, eye, at, 160);
	}

	private static void look(ClientGameTestContext context, TestSingleplayerContext singleplayer, Vec3 eye, Vec3 at,
			int wait) {
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			double dx = at.x - eye.x;
			double dy = at.y - eye.y;
			double dz = at.z - eye.z;
			float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
			float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
			player.connection.teleport(eye.x, eye.y - player.getEyeHeight(), eye.z, yaw, pitch);
		});
		// The sea changes many chunks at once, so the wait for all chunks to render can time out. A fixed wait is
		// enough for the client to build the chunks in view.
		context.waitTicks(wait);
	}

	private static void shoot(ClientGameTestContext context, String name, boolean wide) {
		TestScreenshotOptions options = TestScreenshotOptions.of(name).disableCounterPrefix().withDestinationDir(OUTPUT);
		context.takeScreenshot(wide ? options.withSize(1600, 900) : options);
	}

	/**
	 * Hides the HUD, as the F1 key does. The HUD has no public setter, so this sets its field.
	 */
	private static void setHud(ClientGameTestContext context, boolean hidden) {
		context.runOnClient(client -> {
			try {
				var field = net.minecraft.client.gui.Hud.class.getDeclaredField("isHidden");
				field.setAccessible(true);
				field.setBoolean(client.gui.hud, hidden);
			} catch (ReflectiveOperationException exception) {
				throw new IllegalStateException("Cannot hide the HUD", exception);
			}
		});
	}
}
