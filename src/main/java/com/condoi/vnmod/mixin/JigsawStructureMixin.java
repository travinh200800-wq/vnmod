package com.condoi.vnmod.mixin;

import com.condoi.vnmod.feature.trader.worldgen.VillageStructureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

/**
 * Expands vanilla villages (depth and radius) so larger streets spawn more houses, beds,
 * and villagers for lively sidewalk tea & tobacco commerce.
 */
@Mixin(JigsawStructure.class)
public abstract class JigsawStructureMixin {
	//? if >=1.21.9 {
	@Redirect(
			method = "findGenerationPoint",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/levelgen/structure/pools/JigsawPlacement;addPieces(Lnet/minecraft/world/level/levelgen/structure/Structure$GenerationContext;Lnet/minecraft/core/Holder;Ljava/util/Optional;ILnet/minecraft/core/BlockPos;ZLjava/util/Optional;Lnet/minecraft/world/level/levelgen/structure/structures/JigsawStructure$MaxDistance;Lnet/minecraft/world/level/levelgen/structure/pools/alias/PoolAliasLookup;Lnet/minecraft/world/level/levelgen/structure/pools/DimensionPadding;Lnet/minecraft/world/level/levelgen/structure/templatesystem/LiquidSettings;)Ljava/util/Optional;"
			)
	)
	private Optional<Structure.GenerationStub> vnmod$expandVillageSize(
			Structure.GenerationContext context,
			Holder<StructureTemplatePool> startPool,
			Optional<Identifier> startJigsawName,
			int maxDepth,
			BlockPos startPos,
			boolean useExpansionHack,
			Optional<Heightmap.Types> projectStartToHeightmap,
			JigsawStructure.MaxDistance maxDistanceFromCenter,
			PoolAliasLookup poolAliasLookup,
			DimensionPadding dimensionPadding,
			LiquidSettings liquidSettings
	) {
		if (VillageStructureManager.isExpandableVillage(startPool)) {
			maxDepth = Math.max(maxDepth, 9);
			maxDistanceFromCenter = new JigsawStructure.MaxDistance(
					Math.max(maxDistanceFromCenter.horizontal(), 112),
					Math.max(maxDistanceFromCenter.vertical(), 96)
			);
		}
		return JigsawPlacement.addPieces(
				context, startPool, startJigsawName, maxDepth, startPos,
				useExpansionHack, projectStartToHeightmap, maxDistanceFromCenter,
				poolAliasLookup, dimensionPadding, liquidSettings
		);
	}
	//?} else {
	/*@Redirect(
			method = "findGenerationPoint",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/levelgen/structure/pools/JigsawPlacement;addPieces(Lnet/minecraft/world/level/levelgen/structure/Structure$GenerationContext;Lnet/minecraft/core/Holder;Ljava/util/Optional;ILnet/minecraft/core/BlockPos;ZLjava/util/Optional;ILnet/minecraft/world/level/levelgen/structure/pools/alias/PoolAliasLookup;Lnet/minecraft/world/level/levelgen/structure/pools/DimensionPadding;Lnet/minecraft/world/level/levelgen/structure/templatesystem/LiquidSettings;)Ljava/util/Optional;"
			)
	)
	private Optional<Structure.GenerationStub> vnmod$expandVillageSize(
			Structure.GenerationContext context,
			Holder<StructureTemplatePool> startPool,
			Optional<Identifier> startJigsawName,
			int maxDepth,
			BlockPos startPos,
			boolean useExpansionHack,
			Optional<Heightmap.Types> projectStartToHeightmap,
			int maxDistanceFromCenter,
			PoolAliasLookup poolAliasLookup,
			DimensionPadding dimensionPadding,
			LiquidSettings liquidSettings
	) {
		if (VillageStructureManager.isExpandableVillage(startPool)) {
			maxDepth = Math.max(maxDepth, 9);
			maxDistanceFromCenter = Math.max(maxDistanceFromCenter, 112);
		}
		return JigsawPlacement.addPieces(
				context, startPool, startJigsawName, maxDepth, startPos,
				useExpansionHack, projectStartToHeightmap, maxDistanceFromCenter,
				poolAliasLookup, dimensionPadding, liquidSettings
		);
	}
	*///?}
}
