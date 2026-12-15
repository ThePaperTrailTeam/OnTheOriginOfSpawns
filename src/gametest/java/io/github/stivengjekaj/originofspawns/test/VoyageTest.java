package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.FeatherColor;
import io.github.stivengjekaj.originofspawns.galapagos.BeagleStructure;
import io.github.stivengjekaj.originofspawns.galapagos.GalapagosLayout;
import io.github.stivengjekaj.originofspawns.galapagos.GalapagosTemplatePiece;
import io.github.stivengjekaj.originofspawns.galapagos.IsleKind;
import io.github.stivengjekaj.originofspawns.galapagos.IslePiece;
import io.github.stivengjekaj.originofspawns.galapagos.ModStructures;
import io.github.stivengjekaj.originofspawns.galapagos.Voyage;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;

/**
 * Checks the voyage of a player: the 6 beaks give "Variation in a Natural State", a player that stands on an isle of
 * the Galapagos notes it, and a player in the Beagle gets "On the Voyage".
 */
public class VoyageTest {
	private static boolean done(GameTestHelper helper, ServerPlayer player, String record) {
		var advancement = helper.getLevel().getServer().getAdvancements().get(OriginOfSpawns.id(record));
		return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
	}

	@GameTest
	public void sixBeaksFillThePlate(GameTestHelper helper) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		for (Beak beak : Beak.values()) {
			helper.assertFalse(done(helper, player, Voyage.VARIATION_IN_A_NATURAL_STATE), "not before the " + beak);
			var finch = FinchTest.finch(helper, new BlockPos(1 + beak.ordinal(), 1, 1), beak);
			finch.setColor(FeatherColor.OLIVE);
			helper.assertTrue(Voyage.see(player, finch), "the " + beak + " is new");
			helper.assertFalse(Voyage.see(player, finch), "the second sight of the " + beak + " is not new");
		}
		helper.assertTrue(done(helper, player, Voyage.VARIATION_IN_A_NATURAL_STATE), "all 6 beaks give the advancement");
		helper.assertTrue(Voyage.notes(player).beaks().get(Beak.CACTUS).contains(FeatherColor.OLIVE), "the color is noted");
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void aPlayerOnAnIsleNotesItAndAPlayerInTheWaterDoesNot(GameTestHelper helper) {
		var level = helper.getLevel();
		BlockPos center = helper.absolutePos(BlockPos.ZERO).offset(4000, 30, 4000);
		GalapagosLayout layout = IslePoolsTest.attach(level, center, 31L);
		IslePiece cactus = layout.pieces().stream().filter(piece -> piece instanceof IslePiece isle && isle.kind() != IsleKind.MAIN)
				.map(IslePiece.class::cast).findFirst().orElseThrow();
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.snapTo(cactus.shape().centerX() + 0.5, center.getY() + 5, cactus.shape().centerZ() + 0.5, 0.0F, 0.0F);
		player.setOnGround(false);
		helper.assertFalse(Voyage.checkIsle(player), "a player in the air is not on the isle");
		player.setOnGround(true);
		helper.assertTrue(Voyage.checkIsle(player), "a player on the ground of the isle is on it");
		helper.assertTrue(Voyage.notes(player).isles().containsKey(cactus.isleId()), "the isle is noted");
		helper.assertTrue(done(helper, player, Voyage.GALAPAGOS_ARCHIPELAGO), "the first isle gives the advancement");
		player.snapTo(center.getX() + 300.5, center.getY(), center.getZ() + 0.5, 0.0F, 0.0F);
		helper.assertFalse(Voyage.checkIsle(player), "the open sea is no isle");
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void aPlayerInTheBeagleIsOnTheVoyage(GameTestHelper helper) {
		var level = helper.getLevel();
		BlockPos center = helper.absolutePos(BlockPos.ZERO).offset(-4000, 10, -4000);
		var piece = new GalapagosTemplatePiece(level.getStructureTemplateManager(), BeagleStructure.WRECK, center,
				center.getY(), Rotation.NONE);
		var structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValueOrThrow(ModStructures.BEAGLE_KEY);
		ChunkPos start = ChunkPos.containing(center);
		StructureStart structureStart = new StructureStart(structure, start, 0, new PiecesContainer(java.util.List.of(piece)));
		level.getChunk(start.x(), start.z()).setStartForStructure(structure, structureStart);
		BoundingBox box = structureStart.getBoundingBox();
		for (int x = SectionPos.blockToSectionCoord(box.minX()); x <= SectionPos.blockToSectionCoord(box.maxX()); x++) {
			for (int z = SectionPos.blockToSectionCoord(box.minZ()); z <= SectionPos.blockToSectionCoord(box.maxZ()); z++) {
				level.getChunk(x, z).addReferenceForStructure(structure, start.pack());
			}
		}
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.snapTo(box.getCenter().getX() + 0.5, box.getCenter().getY(), box.getCenter().getZ() + 0.5, 0.0F, 0.0F);
		helper.assertTrue(Voyage.checkBeagle(player), "the player is in the wreck");
		helper.assertTrue(done(helper, player, Voyage.ON_THE_VOYAGE), "the wreck gives the advancement");
		player.snapTo(box.maxX() + 40.5, box.getCenter().getY(), box.maxZ() + 40.5, 0.0F, 0.0F);
		helper.assertFalse(Voyage.checkBeagle(player), "a player far from the wreck is not in it");
		helper.succeed();
	}
}
