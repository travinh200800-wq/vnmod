package com.condoi.vnmod.feature.spice;

import com.condoi.vnmod.core.block.PepperCropBlock;
import com.condoi.vnmod.core.block.VnCropBlock;
import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.block.RiceCropBlock;
import com.condoi.vnmod.feature.spice.entity.ShrimpEntity;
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

/**
 * Spawns natural, easy-to-find mature wild clumps of all 15 Vietnamese spice, tree & sweet potato plants
 * strictly on lush GRASS_BLOCK (never coarse_dirt, sand, or water) when new Overworld chunks generate.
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

		// Natural wild flooded rice patches along shallow river/swamp water edges!
		if (SpiceFeature.RICE_CROP != null && random.nextInt(3) == 0) {
			spawnWildRicePatch(chunk, random);
		}

		// ~1 in 3 Overworld chunks spawns 1 neat natural clump of a Vietnamese plant
		if (random.nextInt(3) != 0) {
			return;
		}

		int species = random.nextInt(21);
		BlockState plantState = pickMatureState(species);
		if (plantState == null) {
			return;
		}

		int attempts;
		int maxPlaced;
		int radius;
		if (species == 8) {
			attempts = 10;
			maxPlaced = 2 + random.nextInt(2);
			radius = 5;
		} else if (species == 9 || species == 10) {
			attempts = 14;
			maxPlaced = 3 + random.nextInt(3);
			radius = 4;
		} else {
			attempts = 20;
			maxPlaced = 6 + random.nextInt(5);
			radius = 4;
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
			chunk.markUnsaved();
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
		for (int attempt = 0; attempt < 24 && placed < 7; attempt++) {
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

	private static BlockState pickMatureState(int idx) {
		return switch (idx) {
			case 0 -> matureCrop(SpiceFeature.CHILI_CROP);
			case 1 -> matureCrop(SpiceFeature.SHALLOT_CROP);
			case 2 -> matureCrop(SpiceFeature.GARLIC_CROP);
			case 3 -> matureCrop(SpiceFeature.GINGER_CROP);
			case 4 -> matureCrop(SpiceFeature.LEMONGRASS_CROP);
			case 5 -> matureCrop(SpiceFeature.GALANGAL_CROP);
			case 6 -> matureCrop(SpiceFeature.TURMERIC_CROP);
			case 7 -> matureCrop(SpiceFeature.CHIVES_CROP);
			case 8 -> matureCrop(SpiceFeature.LIME_TREE);
			case 9 -> SpiceFeature.PEPPER_CROP != null
					? SpiceFeature.PEPPER_CROP.defaultBlockState().setValue(PepperCropBlock.AGE, 4)
					: null;
			case 10 -> matureCrop(SpiceFeature.PINK_PEPPER_CROP);
			case 11 -> matureCrop(SpiceFeature.YELLOW_SWEET_POTATO_CROP);
			case 12 -> matureCrop(SpiceFeature.PURPLE_SWEET_POTATO_CROP);
			case 13 -> matureCrop(SpiceFeature.WHITE_SWEET_POTATO_CROP);
			case 14 -> matureCrop(SpiceFeature.HONEY_SWEET_POTATO_CROP);
			case 15 -> matureCrop(SpiceFeature.CORN_CROP);
			case 16 -> matureCrop(SpiceFeature.SOYBEAN_CROP);
			case 17 -> matureCrop(SpiceFeature.PEANUT_CROP);
			case 18 -> matureCrop(SpiceFeature.MUNG_BEAN_CROP);
			case 19 -> matureCrop(SpiceFeature.BLACK_BEAN_CROP);
			case 20 -> matureCrop(SpiceFeature.RED_BEAN_CROP);
			default -> null;
		};
	}

	private static BlockState matureCrop(Block block) {
		if (block == null) {
			return null;
		}
		return block.defaultBlockState().setValue(VnCropBlock.AGE, VnCropBlock.MAX_AGE);
	}
}
