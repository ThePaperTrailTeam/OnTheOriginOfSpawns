package io.github.stivengjekaj.originofspawns.mixin;

import java.util.List;

import com.mojang.datafixers.util.Pair;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Lets the mod add the study to the house pools of the villages.
 */
@Mixin(StructureTemplatePool.class)
public interface StructureTemplatePoolAccessor {
	@Accessor("templates")
	ObjectArrayList<StructurePoolElement> originofspawns$templates();

	@Accessor("rawTemplates")
	List<Pair<StructurePoolElement, Integer>> originofspawns$rawTemplates();

	@Mutable
	@Accessor("rawTemplates")
	void originofspawns$setRawTemplates(List<Pair<StructurePoolElement, Integer>> rawTemplates);
}
