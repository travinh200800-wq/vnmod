package com.condoi.vnmod.feature.spice;

import com.condoi.vnmod.core.block.PepperCropBlock;
import com.condoi.vnmod.core.block.VnCropBlock;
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

		// ~1 in 3 Overworld chunks spawns 1 neat natural clump of a Vietnamese plant
		if (random.nextInt(3) != 0) {
			return;
		}

		int species = random.nextInt(16);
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
