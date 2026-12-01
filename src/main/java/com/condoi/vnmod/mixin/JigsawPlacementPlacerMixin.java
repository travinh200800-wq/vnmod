package com.condoi.vnmod.mixin;

import com.condoi.vnmod.feature.trader.worldgen.VillageStructureManager;
import net.minecraft.core.Registry;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

/**
 * Hooks vanilla JigsawPlacement.Placer to place 1 Tea & Tobacco Shop and 2-3 sidewalk tea stalls per village.
 */
@Mixin(targets = "net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement$Placer")
public abstract class JigsawPlacementPlacerMixin {
	@Shadow
	@Final
	private Registry<StructureTemplatePool> pools;

	@Shadow
	@Final
	private List<? super PoolElementStructurePiece> pieces;

	@Redirect(
			method = "tryPlacingChildren",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/levelgen/structure/pools/StructureTemplatePool;getShuffledTemplates(Lnet/minecraft/util/RandomSource;)Ljava/util/List;",
					ordinal = 0
			)
	)
	private List<StructurePoolElement> vnmod$injectVillageStructures(StructureTemplatePool pool, RandomSource random) {
		List<StructurePoolElement> vanilla = pool.getShuffledTemplates(random);
		return VillageStructureManager.injectVillageStructures(this.pools, pool, this.pieces, vanilla);
	}
}
