package io.github.stivengjekaj.originofspawns.test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.client.screen.LabScreen;
import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.client.screen.SequencerScreen;
import io.github.stivengjekaj.originofspawns.evolution.ArmsRaces;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.Parasites;
import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilItem;
import io.github.stivengjekaj.originofspawns.fossil.FossilKind;
import io.github.stivengjekaj.originofspawns.fossil.FoundFossils;
import io.github.stivengjekaj.originofspawns.finch.FeatherColor;
import io.github.stivengjekaj.originofspawns.finch.Finch;
import io.github.stivengjekaj.originofspawns.galapagos.BeagleStructure;
import io.github.stivengjekaj.originofspawns.galapagos.GalapagosLayout;
import io.github.stivengjekaj.originofspawns.galapagos.GalapagosTemplatePiece;
import io.github.stivengjekaj.originofspawns.galapagos.IsleKind;
import io.github.stivengjekaj.originofspawns.galapagos.IslePiece;
import io.github.stivengjekaj.originofspawns.museum.DisplayCaseBlockEntity;
import io.github.stivengjekaj.originofspawns.museum.LabBlockEntity;
import io.github.stivengjekaj.originofspawns.museum.Museums;
import io.github.stivengjekaj.originofspawns.museum.SequencerBlockEntity;
import io.github.stivengjekaj.originofspawns.museum.SpecimenData;
import io.github.stivengjekaj.originofspawns.museum.SpecimenJarBlock;
import io.github.stivengjekaj.originofspawns.museum.SpecimenJarBlockEntity;
import io.github.stivengjekaj.originofspawns.museum.SpecimenJars;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModEntities;
import io.github.stivengjekaj.originofspawns.registry.ModItems;
import io.github.stivengjekaj.originofspawns.society.Naturalist;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.Vec3;

/**
 * Takes the pictures of the wiki pages "Mobs against mobs", "The voyage", and "Fossils and the museum". It runs only
 * when the environment
 * variable ORIGINOFSPAWNS_WIKI_SCENES is set, and writes the pictures to build/wiki_scenes.
 *
 * <p>It builds a sea on the flat test world, places a Galapagos and the wreck of the Beagle in it, and poses a finch
 * of each beak and a cow with a parasite. It places a museum with full cases and a curator, and a bench with a
 * sequencer, a lab, and jars. Then it gives the world an arms race of wolves against skeletons and opens the Arms
 * races, Parasites, and Fossils pages of the notebook, the sequencer, and the lab.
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
			museum(context, singleplayer, center.offset(-SEA_REACH - 120, 0, 0));
			bench(context, singleplayer, center.offset(-SEA_REACH - 120, 0, 40));
			setHud(context, false);
			notebook(context, singleplayer);
			machines(context, singleplayer, center.offset(-SEA_REACH - 120, 0, 40));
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
		context.runOnClient(client -> ((NotebookScreen) client.gui.screen()).show(NotebookScreen.Chapter.FOSSILS));
		context.waitTicks(5);
		shoot(context, "book_fossils", false);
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
		zombiePool(server);
		player.setAttached(FoundFossils.FOUND, List.of(
				fossilData("zombie", "temperate", 5L, FossilKind.COMMON, "horde", true, false),
				fossilData("zombie", "temperate", 25L, FossilKind.COMMON, "tank", false, false),
				fossilData("zombie", "temperate", 40L, FossilKind.LAST, "stalker", true, true),
				fossilData("skeleton", "cold", 15L, FossilKind.BOUNDARY, null, false, false)));
		// A change inside the attachment does not sync. A new attachment syncs, so the client knows the first start.
		player.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.PLAYER, PlayerEvolution.of(player).copy());
	}

	/** The genes of the zombie fossils of the scenes, by family. The horde and the tank live on, the stalker is lost. */
	private static final Map<String, List<String>> ZOMBIE_GENES = Map.of(
			"horde", List.of("packcaller", "rally", "grave_call"),
			"tank", List.of("ironhide", "stoneblood", "thickskull"),
			"stalker", List.of("nightborn", "lurker", "hush"));

	private static FossilData fossilData(String species, String place, long day, FossilKind kind, String family,
			boolean sequenced, boolean lost) {
		FamilyResult result = family == null ? FamilyResult.NEUTRAL : new FamilyResult(FamilyResult.Kind.MAJOR,
				Optional.of(OriginOfSpawns.id(species + "/" + family)), Optional.empty());
		List<Identifier> genes = species.equals("zombie") && family != null
				? ZOMBIE_GENES.get(family).stream().map(OriginOfSpawns::id).toList() : List.of();
		return new FossilData(Identifier.withDefaultNamespace(species), place, day, kind, genes, result, Optional.empty(),
				Optional.empty(), sequenced, lost);
	}

	private static ItemStack fossil(String species, String place, long day, FossilKind kind, String family, boolean lost) {
		return FossilItem.of(fossilData(species, place, day, kind, family, lost, lost));
	}

	/**
	 * Makes the horde and the tank genes common in the zombies of the temperate biomes, and the stalker genes rare, so
	 * that only the stalker fossils are lost.
	 */
	private static void zombiePool(MinecraftServer server) {
		GenePools pools = GenePools.get(server);
		Identifier zombie = Identifier.withDefaultNamespace("zombie");
		ZOMBIE_GENES.forEach((family, genes) -> genes.forEach(gene -> pools.setFrequency(zombie, BiomeCategory.TEMPERATE,
				OriginOfSpawns.id(gene), family.equals("stalker") ? 0.01F : 0.3F)));
	}

	private static ItemStack jar(ServerLevel level, EntityType<? extends Mob> type, BlockPos at) {
		Mob mob = type.create(level, EntitySpawnReason.COMMAND);
		mob.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
		level.addFreshEntity(mob);
		return SpecimenJars.with(new ItemStack(ModItems.SPECIMEN_JAR), SpecimenJars.catchMob(level, mob, SpecimenData.EMPTY));
	}

	/**
	 * Places the plains museum on the flat ground, fills its cases with fossils and jars, and puts a curator at the
	 * lectern. Then it takes the museum from the street, the hall from the door, and the label of a case.
	 */
	private static void museum(ClientGameTestContext context, TestSingleplayerContext singleplayer, BlockPos origin) {
		singleplayer.getServer().runOnServer(s -> {
			ServerLevel level = s.overworld();
			zombiePool(s);
			var template = level.getStructureTemplateManager().getOrCreate(Museums.template("plains"));
			for (int x = -6; x < template.getSize().getX() + 6; x++) {
				for (int z = -6; z < template.getSize().getZ() + 6; z++) {
					level.getChunk(origin.offset(x, 0, z));
				}
			}
			template.placeInWorld(level, origin, origin, new StructurePlaceSettings(), level.getRandom(), FLAGS);
			// A village turns its jigsaw blocks into their final state. Here the jigsaw stays, so the ground takes its place.
			for (BlockPos pos : BlockPos.betweenClosed(origin, origin.offset(template.getSize()).offset(-1, -1, -1))) {
				if (level.getBlockState(pos).is(Blocks.JIGSAW)) {
					level.setBlock(pos, pos.getY() <= origin.getY() ? Blocks.GRASS_BLOCK.defaultBlockState()
							: Blocks.AIR.defaultBlockState(), FLAGS);
				}
			}
			// The cases, from the front of the hall to the back. A set of 3 zombie families stands in the front row.
			List<ItemStack> items = new ArrayList<>(List.of(
					fossil("zombie", "temperate", 5L, FossilKind.COMMON, "horde", false),
					fossil("zombie", "temperate", 25L, FossilKind.COMMON, "tank", false),
					fossil("zombie", "temperate", 40L, FossilKind.LAST, "stalker", true),
					fossil("skeleton", "cold", 15L, FossilKind.BOUNDARY, "marksman", false),
					jar(level, EntityTypes.CHICKEN, origin.above(20)),
					fossil("spider", "hot", 10L, FossilKind.COMMON, "weaver", false),
					jar(level, EntityTypes.RABBIT, origin.above(20)),
					fossil("creeper", "wet", 30L, FossilKind.COMMON, null, false),
					fossil("cow", "temperate", 20L, FossilKind.COMMON, null, false),
					jar(level, EntityTypes.FROG, origin.above(20))));
			List<DisplayCaseBlockEntity> cases = new ArrayList<>();
			for (BlockPos pos : BlockPos.betweenClosed(origin, origin.offset(template.getSize()).offset(-1, -1, -1))) {
				if (level.getBlockEntity(pos) instanceof DisplayCaseBlockEntity display) {
					cases.add(display);
				}
			}
			// The front row has the low x. The case of the curator is at the back, at x 12.
			cases.sort(java.util.Comparator.comparingInt((DisplayCaseBlockEntity c) -> c.getBlockPos().getX())
					.thenComparingInt(c -> c.getBlockPos().getZ()));
			for (DisplayCaseBlockEntity display : cases) {
				display.clearFillFromRecord();
				if (display.getBlockPos().getX() - origin.getX() < 12 && !items.isEmpty()) {
					display.setItem(items.removeFirst());
				}
			}
			Villager curator = EntityTypes.VILLAGER.create(level, EntitySpawnReason.COMMAND);
			var professions = level.registryAccess().lookupOrThrow(Registries.VILLAGER_PROFESSION);
			curator.setVillagerData(curator.getVillagerData().withProfession(professions.getOrThrow(Naturalist.KEY)).withLevel(3));
			curator.setNoAi(true);
			curator.snapTo(origin.getX() + 9.5, origin.getY() + 1.0, origin.getZ() + 12.5, 180.0F, 0.0F);
			curator.setYHeadRot(200.0F);
			curator.setYBodyRot(200.0F);
			level.addFreshEntity(curator);
		});
		Vec3 door = new Vec3(origin.getX() + 2.0, origin.getY() + 2.5, origin.getZ() + 7.5);
		look(context, singleplayer, door.add(-11.0, 4.5, -7.0), door.add(4.0, 0.0, 0.0), 300);
		shoot(context, "museum_outside", true);
		context.runOnClient(client -> client.options.fov().set(85));
		Vec3 hall = new Vec3(origin.getX() + 9.0, origin.getY() + 1.2, origin.getZ() + 7.5);
		look(context, singleplayer, new Vec3(origin.getX() + 3.5, origin.getY() + 4.2, origin.getZ() + 1.5), hall);
		shoot(context, "museum_hall", true);
		context.runOnClient(client -> client.options.fov().set(50));
		Vec3 front = new Vec3(origin.getX() + 6.5, origin.getY() + 1.5, origin.getZ() + 4.5);
		look(context, singleplayer, front.add(-2.6, 0.9, 0.0), front);
		shoot(context, "museum_case", true);
		// A spectator does not aim at blocks, so the label needs a player in creative mode that flies.
		singleplayer.getServer().runOnServer(s -> {
			ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
			player.setGameMode(GameType.CREATIVE);
			player.getAbilities().flying = true;
			player.onUpdateAbilities();
			// The mob info panel shows while the player holds the notebook.
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BEAGLE_NOTEBOOK));
		});
		setHud(context, false);
		look(context, singleplayer, front.add(-2.6, 0.9, 0.0), front, 40);
		shoot(context, "museum_case_label", true);
		setHud(context, true);
		singleplayer.getServer().runOnServer(s -> s.getPlayerList().getPlayers().getFirst().setGameMode(GameType.SPECTATOR));
		context.runOnClient(client -> client.options.fov().set(70));
	}

	/**
	 * Places a sequencer, a lab, and 3 jars on a bench, and takes a picture of them.
	 */
	private static void bench(ClientGameTestContext context, TestSingleplayerContext singleplayer, BlockPos at) {
		singleplayer.getServer().runOnServer(s -> {
			ServerLevel level = s.overworld();
			for (int x = -3; x <= 3; x++) {
				for (int z = -2; z <= 2; z++) {
					level.setBlock(at.offset(x, 0, z), Blocks.POLISHED_ANDESITE.defaultBlockState(), FLAGS);
				}
			}
			level.setBlock(at.offset(-1, 1, 0), ModBlocks.SEQUENCER.defaultBlockState(), FLAGS);
			level.setBlock(at.offset(1, 1, 0), ModBlocks.LAB.defaultBlockState(), FLAGS);
			level.setBlock(at.offset(0, 1, 1), ModBlocks.DISPLAY_CASE.defaultBlockState(), FLAGS);
			if (level.getBlockEntity(at.offset(0, 1, 1)) instanceof DisplayCaseBlockEntity display) {
				display.setItem(fossil("zombie", "temperate", 40L, FossilKind.LAST, "stalker", true));
			}
			int each = 0;
			for (var type : List.of(EntityTypes.CHICKEN, EntityTypes.RABBIT, EntityTypes.BEE)) {
				BlockPos pos = at.offset(-2 + each * 2, 1, 2);
				ItemStack stack = jar(level, type, pos.above(20));
				SpecimenData data = SpecimenJars.data(stack);
				level.setBlock(pos, ModBlocks.SPECIMEN_JAR.defaultBlockState().setValue(SpecimenJarBlock.CONTENTS, data.contents()),
						FLAGS);
				if (level.getBlockEntity(pos) instanceof SpecimenJarBlockEntity placed) {
					placed.setData(data);
				}
				each++;
			}
		});
		context.runOnClient(client -> client.options.fov().set(50));
		Vec3 target = new Vec3(at.getX() + 0.5, at.getY() + 1.4, at.getZ() + 1.0);
		look(context, singleplayer, target.add(0.0, 2.4, 5.2), target);
		shoot(context, "museum_bench", true);
		context.runOnClient(client -> client.options.fov().set(70));
	}

	/**
	 * Opens the sequencer with a fossil and the lab with a fossil and emeralds, and takes a picture of each screen
	 * while it works.
	 */
	private static void machines(ClientGameTestContext context, TestSingleplayerContext singleplayer, BlockPos at) {
		BlockPos sequencer = at.offset(-1, 1, 0);
		BlockPos lab = at.offset(1, 1, 0);
		singleplayer.getServer().runOnServer(s -> {
			ServerLevel level = s.overworld();
			ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
			player.setGameMode(GameType.CREATIVE);
			player.connection.teleport(at.getX() + 0.5, at.getY() + 1.0, at.getZ() - 2.5, 0.0F, 30.0F);
			if (level.getBlockEntity(sequencer) instanceof SequencerBlockEntity machine) {
				machine.setItem(SequencerBlockEntity.IN, fossil("zombie", "temperate", 40L, FossilKind.LAST, "stalker", true));
				machine.setItem(SequencerBlockEntity.DUST, new ItemStack(Items.REDSTONE, 12));
				machine.setReader(player.getUUID());
				player.openMenu(machine);
			}
		});
		context.waitForScreen(SequencerScreen.class);
		context.waitTicks(200);
		shoot(context, "screen_sequencer", false);
		context.setScreen(() -> null);
		singleplayer.getServer().runOnServer(s -> {
			ServerLevel level = s.overworld();
			ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
			if (level.getBlockEntity(lab) instanceof LabBlockEntity machine) {
				machine.setItem(LabBlockEntity.FOSSIL, fossil("zombie", "temperate", 40L, FossilKind.LAST, "stalker", true));
				machine.setItem(LabBlockEntity.EMERALDS, new ItemStack(Items.EMERALD, 16));
				machine.setItem(LabBlockEntity.STAR, new ItemStack(Items.NETHER_STAR));
				player.openMenu(machine);
			}
		});
		context.waitForScreen(LabScreen.class);
		context.waitTicks(1200);
		shoot(context, "screen_lab", false);
		context.setScreen(() -> null);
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
