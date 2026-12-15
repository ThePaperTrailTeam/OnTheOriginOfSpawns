package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.List;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.museum.DisplayCaseBlockEntity;
import io.github.stivengjekaj.originofspawns.museum.Museums;
import io.github.stivengjekaj.originofspawns.society.Studies;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.levelgen.structure.pools.LegacySinglePoolElement;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

/**
 * Checks the museum: it is in each village type at about one village in eight. The hall has 11 cases and the compact
 * form of desert and snowy villages has 6, 2 of them for fossils of the record, with the lectern and the storage chest.
 */
public class MuseumTest {
	private static final int VILLAGES = 150;

	@GameTest(maxTicks = 400)
	public void aboutOneVillageInEightHasAMuseum(GameTestHelper helper) {
		List<String> rates = new ArrayList<>();
		for (String type : Studies.TYPES) {
			int villages = 0;
			int museums = 0;
			for (int i = 0; villages < VILLAGES && i < VILLAGES * 3; i++) {
				var start = StudyVillages.generate(helper.getLevel(), type, new ChunkPos(3000 + i * 40, 3000));
				if (!start.isValid()) {
					continue;
				}
				villages++;
				if (start.getPieces().stream().anyMatch(piece -> piece instanceof PoolElementStructurePiece pool
						&& pool.getElement() instanceof LegacySinglePoolElement element
						&& element.getTemplateLocation().equals(Museums.template(type)))) {
					museums++;
				}
			}
			rates.add(type + " " + museums + "/" + villages);
		}
		OriginOfSpawns.LOGGER.info("Villages with a museum: {}", String.join(", ", rates));
		for (String rate : rates) {
			String[] parts = rate.split("[ /]");
			double value = Double.parseDouble(parts[1]) / Double.parseDouble(parts[2]);
			helper.assertTrue(value > 0.05 && value < 0.22, "about one village in eight has a museum: " + rates);
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void theMuseumHasItsCasesItsLecternAndItsChest(GameTestHelper helper) {
		check(helper, "plains", 11, -2000);
		check(helper, "desert", 6, -2100);
		helper.succeed();
	}

	private static void check(GameTestHelper helper, String type, int expectedCases, int offset) {
		var level = helper.getLevel();
		var template = level.getStructureTemplateManager().getOrCreate(Museums.template(type));
		BlockPos origin = helper.absolutePos(BlockPos.ZERO).offset(0, 0, offset);
		template.placeInWorld(level, origin, origin, new StructurePlaceSettings(), level.getRandom(), 2);
		int cases = 0;
		int marked = 0;
		int chests = 0;
		int lecterns = 0;
		for (BlockPos pos : BlockPos.betweenClosed(origin, origin.offset(template.getSize()).offset(-1, -1, -1))) {
			var entity = level.getBlockEntity(pos);
			if (entity instanceof DisplayCaseBlockEntity display) {
				cases++;
				if (display.fillFromRecord()) {
					marked++;
					Museums.fill(level, display);
					helper.assertFalse(display.fillFromRecord(), "a case fills one time");
				}
			} else if (entity instanceof ChestBlockEntity chest && chest.getLootTable() != null) {
				helper.assertValueEqual(chest.getLootTable().identifier().toString(), "originofspawns:chests/museum_storage",
						"the storage chest");
				chests++;
			} else if (entity instanceof LecternBlockEntity lectern && lectern.hasBook()
					&& level.getBlockState(pos).getValue(net.minecraft.world.level.block.LecternBlock.HAS_BOOK)) {
				lecterns++;
			}
		}
		helper.assertValueEqual(cases, expectedCases, type + ": the cases and the case of the curator");
		helper.assertValueEqual(marked, 2, type + ": 2 cases for fossils of the record");
		helper.assertValueEqual(chests, 1, type + ": one storage chest");
		helper.assertValueEqual(lecterns, 1, type + ": a lectern with a book");
	}
}
