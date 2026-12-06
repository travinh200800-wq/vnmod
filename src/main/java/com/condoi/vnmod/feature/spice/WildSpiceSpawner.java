package com.condoi.vnmod.feature.spice;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.block.PepperCropBlock;
import com.condoi.vnmod.core.block.VnCropBlock;
import com.condoi.vnmod.feature.spice.block.RiceCropBlock;
import com.condoi.vnmod.feature.spice.block.WoodEarMushroomBlock;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import com.condoi.vnmod.feature.spice.entity.ShrimpEntity;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Spawns natural, sparse mature wild clumps of ALL Vietnamese crops (including any crops added in the future)
 * strictly on lush GRASS_BLOCK (plus wild flooded rice along shallow water edges), Salt Ore veins, and wild Shrimp pods.
 */
public final class WildSpiceSpawner {
	private WildSpiceSpawner() {
	}

	public static void onChunkGenerate(ServerLevel level, LevelChunk chunk) {
		if (level.dimension() != Level.OVERWORLD) {
			return;
		}

		ChunkPos cpos = chunk.getPos();
		long seed = level.getSeed() ^ (cpos.getMinBlockX() * 341873128712L + cpos.getMinBlockZ() * 132897987541L);
		RandomSource random = RandomSource.create(seed);

		// Guaranteed natural Salt Ore & Deepslate Salt Ore veins in every Overworld chunk!
		if (SpiceFeature.SALT_ORE != null && SpiceFeature.DEEPSLATE_SALT_ORE != null) {
			spawnSaltOreVeins(chunk, random);
		}

		// Guaranteed natural Shrimp pods in rivers, swamps, beaches, and oceans!
		if (SpiceFeature.SHRIMP_ENTITY != null && random.nextInt(3) == 0) {
			spawnWildShrimpPod(level, chunk, random);
		}

		// Sparse natural wild flooded rice patches along shallow river/swamp water edges (~1 in 6 chunks)
		if (SpiceFeature.RICE_CROP != null && random.nextInt(6) == 0) {
			spawnWildRicePatch(chunk, random);
		}

		// Sparse natural Wood Ear Mushrooms (Nấm Mèo) growing on Overworld tree trunks (~1 in 5 chunks)
		if (SpiceFeature.WOOD_EAR_MUSHROOM_CROP != null && random.nextInt(2) == 0) {
			spawnWildWoodEarMushrooms(chunk, random);
		}

		// Sparse natural land crop clump (~1 in 7 Overworld chunks) covering ALL registered crops
		if (random.nextInt(7) != 0) {
			return;
		}

		List<Block> weightedPool = buildWeightedLandCropPool();
		if (weightedPool.isEmpty()) {
			return;
		}

		Block chosen = weightedPool.get(random.nextInt(weightedPool.size()));
		BlockState plantState = matureStateOf(chosen);
		if (plantState == null) {
			return;
		}

		int attempts;
		int maxPlaced;
		int radius = 3;
		if (chosen == SpiceFeature.LIME_TREE) {
			attempts = 6;
			maxPlaced = 1 + random.nextInt(2); // 1-2 trees
		} else if (chosen == SpiceFeature.PEPPER_CROP
				|| chosen == SpiceFeature.PINK_PEPPER_CROP
				|| chosen == TeaSetFeature.TEA_BUSH
				|| chosen == TobaccoFeature.TOBACCO_CROP
				|| chosen == TobaccoFeature.RUSTIC_TOBACCO_CROP) {
			attempts = 8;
			maxPlaced = 2 + random.nextInt(2); // 2-3 bushes/vines
		} else {
			attempts = 10;
			maxPlaced = 2 + random.nextInt(3); // 2-4 plants
		}

		int centerLocalX = 4 + random.nextInt(8);
		int centerLocalZ = 4 + random.nextInt(8);
		int minX = cpos.getMinBlockX();
		int minZ = cpos.getMinBlockZ();

		int placed = 0;
		for (int i = 0; i < attempts && placed < maxPlaced; i++) {
			int lx = Math.max(0, Math.min(15, centerLocalX + random.nextInt(radius * 2 + 1) - radius));
			int lz = Math.max(0, Math.min(15, centerLocalZ + random.nextInt(radius * 2 + 1) - radius));
			int wx = minX + lx;
			int wz = minZ + lz;

			int y = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, lx, lz);
			BlockPos pos = new BlockPos(wx, y, wz);
			if (chunk.getBlockState(pos).is(Blocks.GRASS_BLOCK)) {
				pos = pos.above();
			}

			BlockState floor = chunk.getBlockState(pos.below());
			if (!floor.is(Blocks.GRASS_BLOCK)) {
				continue;
			}

			BlockState existing = chunk.getBlockState(pos);
			if (!existing.isAir() && !existing.is(Blocks.SHORT_GRASS) && !existing.is(Blocks.FERN)) {
				continue;
			}

			//? if >=1.21.5 {
			chunk.setBlockState(pos, plantState, 0);
			//?} else {
			/*chunk.setBlockState(pos, plantState, false);
			*///?}
			placed++;
		}
	}

	/**
	 * Dynamically collects EVERY land crop in VNMOD (including all newly added & future VnCropBlock subclasses).
	 * Crops without legacy JSON placed_features get weight 2 so every species appears at a balanced rate.
	 */
	private static List<Block> buildWeightedLandCropPool() {
		Set<Block> unique = new LinkedHashSet<>();

		// Auto-discovered VnCropBlock instances (covers all existing & future crops automatically!)
		for (Block block : VnCropBlock.getAllRegisteredCrops()) {
			if (block != null && !(block instanceof RiceCropBlock)) {
				unique.add(block);
			}
		}

		// Explicit fallback for PepperCropBlock (does not extend VnCropBlock)
		if (SpiceFeature.PEPPER_CROP != null) {
			unique.add(SpiceFeature.PEPPER_CROP);
		}

		List<Block> weighted = new ArrayList<>(unique.size() * 2);
		for (Block block : unique) {
			weighted.add(block);
			if (!hasLegacyJsonPlacedFeature(block)) {
				// Newer/future crops without a JSON placed_feature get weight 2 to match legacy JSON crops
				weighted.add(block);
			}
		}
		return weighted;
	}

	private static boolean hasLegacyJsonPlacedFeature(Block block) {
		return block == TeaSetFeature.TEA_BUSH
				|| block == TobaccoFeature.TOBACCO_CROP
				|| block == TobaccoFeature.RUSTIC_TOBACCO_CROP
				|| block == SpiceFeature.CHILI_CROP
				|| block == SpiceFeature.SHALLOT_CROP
				|| block == SpiceFeature.GARLIC_CROP
				|| block == SpiceFeature.GINGER_CROP
				|| block == SpiceFeature.LEMONGRASS_CROP
				|| block == SpiceFeature.GALANGAL_CROP
				|| block == SpiceFeature.TURMERIC_CROP
				|| block == SpiceFeature.CHIVES_CROP
				|| block == SpiceFeature.LIME_TREE
				|| block == SpiceFeature.PEPPER_CROP
				|| block == SpiceFeature.PINK_PEPPER_CROP;
	}

	private static BlockState matureStateOf(Block block) {
		if (block == null) {
			return null;
		}
		if (block instanceof PepperCropBlock) {
			return block.defaultBlockState().setValue(PepperCropBlock.AGE, 4);
		}
		if (block instanceof VnCropBlock) {
			return block.defaultBlockState().setValue(VnCropBlock.AGE, VnCropBlock.MAX_AGE);
		}
		return block.defaultBlockState();
	}

	private static void spawnSaltOreVeins(LevelChunk chunk, RandomSource random) {
		ChunkPos cpos = chunk.getPos();
		int minX = cpos.getMinBlockX();
		int minZ = cpos.getMinBlockZ();
		BlockState saltOre = SpiceFeature.SALT_ORE.defaultBlockState();
		BlockState deepSaltOre = SpiceFeature.DEEPSLATE_SALT_ORE.defaultBlockState();
		int totalPlaced = 0;

		// 8 stone-layer veins per chunk (Y = 0..96 — caves, cliffs, mountains, riverbanks, mines)
		for (int v = 0; v < 8; v++) {
			int cx = random.nextInt(16);
			int cz = random.nextInt(16);
			int cy = random.nextInt(96);
			int size = 6 + random.nextInt(6);
			totalPlaced += placeOreBlob(chunk, minX, minZ, cx, cy, cz, size, saltOre, false, random);
		}

		// 5 deepslate-layer veins per chunk (Y = -56..-1)
		for (int v = 0; v < 5; v++) {
			int cx = random.nextInt(16);
			int cz = random.nextInt(16);
			int cy = -56 + random.nextInt(55);
			int size = 5 + random.nextInt(5);
			totalPlaced += placeOreBlob(chunk, minX, minZ, cx, cy, cz, size, deepSaltOre, true, random);
		}

		// 2 guaranteed shallow/cliffside pockets right below surface stone (easy to spot in caves & cliffs!)
		for (int v = 0; v < 2; v++) {
			int cx = random.nextInt(16);
			int cz = random.nextInt(16);
			int surfaceY = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz);
			int cy = Math.max(20, Math.min(surfaceY - 3, 92));
			totalPlaced += placeOreBlob(chunk, minX, minZ, cx, cy, cz, 6 + random.nextInt(5), saltOre, false, random);
		}

		if (totalPlaced > 0) {
			//? if >=1.21.2 {
			chunk.markUnsaved();
			//?} else {
			/*chunk.setUnsaved(true);
			*///?}
		}
	}

	private static int placeOreBlob(
			LevelChunk chunk,
			int minX,
			int minZ,
			int startLx,
			int startY,
			int startLz,
			int size,
			BlockState oreState,
			boolean deepslateLayer,
			RandomSource random
	) {
		int lx = startLx;
		int y = startY;
		int lz = startLz;
		int placed = 0;
		for (int i = 0; i < size; i++) {
			BlockPos pos = new BlockPos(minX + lx, y, minZ + lz);
			BlockState existing = chunk.getBlockState(pos);
			boolean replaceable = deepslateLayer
					? (existing.is(Blocks.DEEPSLATE) || existing.is(Blocks.TUFF))
					: (existing.is(Blocks.STONE) || existing.is(Blocks.ANDESITE) || existing.is(Blocks.DIORITE)
							|| existing.is(Blocks.GRANITE) || existing.is(Blocks.SANDSTONE) || existing.is(Blocks.CALCITE));
			if (replaceable) {
				//? if >=1.21.5 {
				chunk.setBlockState(pos, oreState, 0);
				//?} else {
				/*chunk.setBlockState(pos, oreState, false);
				*///?}
				placed++;
			}
			lx = Math.max(0, Math.min(15, lx + random.nextInt(3) - 1));
			y = Math.max(-58, Math.min(96, y + random.nextInt(3) - 1));
			lz = Math.max(0, Math.min(15, lz + random.nextInt(3) - 1));
		}
		return placed;
	}

	private static void spawnWildShrimpPod(ServerLevel level, LevelChunk chunk, RandomSource random) {
		ChunkPos cpos = chunk.getPos();
		int minX = cpos.getMinBlockX();
		int minZ = cpos.getMinBlockZ();
		int spawned = 0;
		int target = 2 + random.nextInt(4);
		for (int attempt = 0; attempt < 16 && spawned < target; attempt++) {
			int lx = random.nextInt(16);
			int lz = random.nextInt(16);
			int wx = minX + lx;
			int wz = minZ + lz;
			int surfaceY = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, lx, lz);
			BlockPos waterPos = new BlockPos(wx, surfaceY - 1, wz);
			BlockState st = chunk.getBlockState(waterPos);
			if (!st.is(Blocks.WATER)) {
				waterPos = waterPos.below();
				st = chunk.getBlockState(waterPos);
			}
			if (!st.is(Blocks.WATER)) continue;
			ShrimpEntity shrimp = ModRegistry.createEntity(SpiceFeature.SHRIMP_ENTITY, level);
			if (shrimp != null) {
				shrimp.setPos(wx + 0.5, waterPos.getY() + 0.4, wz + 0.5);
				level.addFreshEntity(shrimp);
				spawned++;
			}
		}
	}

	private static void spawnWildRicePatch(LevelChunk chunk, RandomSource random) {
		int minX = chunk.getPos().getMinBlockX();
		int minZ = chunk.getPos().getMinBlockZ();
		int cx = 2 + random.nextInt(12);
		int cz = 2 + random.nextInt(12);
		BlockState ripeRice = SpiceFeature.RICE_CROP.defaultBlockState()
				.setValue(VnCropBlock.AGE, VnCropBlock.MAX_AGE)
				.setValue(RiceCropBlock.WATERLOGGED, true);
		int placed = 0;
		for (int attempt = 0; attempt < 14 && placed < 4; attempt++) {
			int lx = Math.max(0, Math.min(15, cx + random.nextInt(7) - 3));
			int lz = Math.max(0, Math.min(15, cz + random.nextInt(7) - 3));
			int wx = minX + lx;
			int wz = minZ + lz;
			int y = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, lx, lz);
			BlockPos waterPos = new BlockPos(wx, y - 1, wz);
			BlockState existing = chunk.getBlockState(waterPos);
			if (!existing.is(Blocks.WATER) || !existing.getFluidState().isSource()) continue;
			if (!chunk.getBlockState(waterPos.above()).isAir()) continue;
			if (!RiceCropBlock.isPaddySoil(chunk.getBlockState(waterPos.below()))) continue;
			//? if >=1.21.5 {
			chunk.setBlockState(waterPos, ripeRice, 0);
			//?} else {
			/*chunk.setBlockState(waterPos, ripeRice, false);
			*///?}
			placed++;
		}
	}

	private static void spawnWildWoodEarMushrooms(LevelChunk chunk, RandomSource random) {
		int minX = chunk.getPos().getMinBlockX();
		int minZ = chunk.getPos().getMinBlockZ();
		int placed = 0;
		int maxClusters = 2 + random.nextInt(3); // 2-4 clusters on wild tree trunks in forested chunks
		Direction[] sides = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP, Direction.DOWN};
		for (int attempt = 0; attempt < 64 && placed < maxClusters; attempt++) {
			int lx = 1 + random.nextInt(14);
			int lz = 1 + random.nextInt(14);
			int wx = minX + lx;
			int wz = minZ + lz;
			int topY = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, lx, lz);
			// Scan downwards along the exposed vertical tree trunk (below canopy leaves!)
			for (int dy = 1; dy <= 7 && placed < maxClusters; dy++) {
				BlockPos logPos = new BlockPos(wx, topY - dy, wz);
				if (!chunk.getBlockState(logPos).is(BlockTags.LOGS)) {
					continue;
				}
				// Try a random starting direction and cycle through all 6 faces until an open air side is found
				int start = random.nextInt(sides.length);
				for (int d = 0; d < sides.length; d++) {
					Direction side = sides[(start + d) % sides.length];
					BlockPos attachPos = logPos.relative(side);
					int ax = attachPos.getX() - minX;
					int az = attachPos.getZ() - minZ;
					if (ax < 0 || ax > 15 || az < 0 || az > 15) continue;
					if (!chunk.getBlockState(attachPos).isAir()) continue;
					BlockState mushroom = SpiceFeature.WOOD_EAR_MUSHROOM_CROP.defaultBlockState()
							.setValue(WoodEarMushroomBlock.FACING, side.getOpposite())
							.setValue(WoodEarMushroomBlock.AGE, WoodEarMushroomBlock.MAX_AGE);
					//? if >=1.21.5 {
					chunk.setBlockState(attachPos, mushroom, 0);
					//?} else {
					/*chunk.setBlockState(attachPos, mushroom, false);
					*///?}
					placed++;
					break;
				}
				break;
			}
		}
		if (placed > 0) {
			//? if >=1.21.2 {
			chunk.markUnsaved();
			//?} else {
			/*chunk.setUnsaved(true);
			*///?}
		}
	}
}
