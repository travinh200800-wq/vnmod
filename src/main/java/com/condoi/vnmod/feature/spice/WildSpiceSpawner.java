package com.condoi.vnmod.feature.spice;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.block.PepperCropBlock;
import com.condoi.vnmod.core.block.VnCropBlock;
import com.condoi.vnmod.feature.spice.block.BananaBunchBlock;
import com.condoi.vnmod.feature.spice.block.BananaSaplingBlock;
import com.condoi.vnmod.feature.spice.block.CoconutFruitBlock;
import com.condoi.vnmod.feature.spice.block.CoconutSaplingBlock;
import com.condoi.vnmod.feature.spice.block.PandanPlantBlock;
import com.condoi.vnmod.feature.spice.block.DongLeafPlantBlock;
import com.condoi.vnmod.feature.spice.block.MangoFruitBlock;
import com.condoi.vnmod.feature.spice.block.RiceCropBlock;
import com.condoi.vnmod.feature.spice.block.WoodEarMushroomBlock;
import com.condoi.vnmod.feature.spice.entity.ShrimpEntity;
import com.condoi.vnmod.feature.spice.entity.WaterBuffaloEntity;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Spawns natural wild clumps of ALL Vietnamese crops (including all later-added crops):
 * - Wild flooded Paddy Rice (Lúa Nước) in shallow rivers & swamps (waterlogged=true over mud)
 * - Mature wild Mango Trees (Cây Xoài trưởng thành) in forests, jungles, plains & savannas
 * - All registered land crops, herbs, spices, beans, corn, sweet potatoes, lime trees, pepper vines
 * - Wood Ear Mushrooms on forest tree trunks, Salt Ore veins, and wild river Shrimp pods
 */
public final class WildSpiceSpawner {
	private static volatile List<Block> cachedLandCropPool;

	private WildSpiceSpawner() {
	}

	private static void setChunkBlock(LevelChunk chunk, BlockPos pos, BlockState state) {
		//? if >=1.21.5 {
		chunk.setBlockState(pos, state, 0);
		//?} else {
		/*chunk.setBlockState(pos, state, false);
		*///?}
	}

	private static void markDirty(LevelChunk chunk) {
		//? if >=1.21.2 {
		chunk.markUnsaved();
		//?} else {
		/*chunk.setUnsaved(true);
		*///?}
	}

	public static void onChunkGenerate(ServerLevel level, LevelChunk chunk) {
		if (level.dimension() != Level.OVERWORLD) {
			return;
		}

		ChunkPos cpos = chunk.getPos();
		long seed = level.getSeed() ^ (cpos.getMinBlockX() * 341873128712L + cpos.getMinBlockZ() * 132897987541L);
		RandomSource random = RandomSource.create(seed);

		// 1. Guaranteed natural Salt Ore & Deepslate Salt Ore veins
		if (SpiceFeature.SALT_ORE != null && SpiceFeature.DEEPSLATE_SALT_ORE != null) {
			spawnSaltOreVeins(chunk, random);
		}

		// 2. Wild Shrimp pods in rivers, swamps, beaches, and oceans
		if (SpiceFeature.SHRIMP_ENTITY != null && random.nextInt(8) == 0) {
			spawnWildShrimpPod(level, chunk, random);
		}
		// 2b. Wild Water Buffalo herds (Dan Trau Nuoc) in plains, rivers, swamps & savannas
		if (SpiceFeature.WATER_BUFFALO_ENTITY != null && random.nextInt(8) == 0) {
			spawnWildWaterBuffaloHerd(level, chunk, random);
		}

		// 3. Natural wild flooded Paddy Rice along shallow river & swamp banks (~1 in 2 water chunks)
		if (SpiceFeature.RICE_CROP != null && random.nextInt(2) == 0) {
			spawnWildRicePatch(chunk, random);
		}

		// 4. Mature wild Mango Trees in forests, jungles, plains & savannas!
		if (SpiceFeature.MANGO_LOG != null && SpiceFeature.MANGO_LEAVES != null && SpiceFeature.MANGO_FRUIT != null) {
			spawnWildMangoTree(level, chunk, random);
		}

		// 4b. Tall wild Banana Trees (Cây Chuối Cao) & Dong Leaf patches (Cây Lá Dong)!
		if (SpiceFeature.BANANA_TRUNK != null && SpiceFeature.BANANA_LEAVES != null && SpiceFeature.BANANA_BUNCH != null) {
			spawnWildBananaTree(level, chunk, random);
		}
		if (SpiceFeature.COCONUT_LOG != null && SpiceFeature.COCONUT_LEAVES != null && SpiceFeature.COCONUT_FRUIT != null) {
			spawnWildCoconutTree(level, chunk, random);
		}
		if (SpiceFeature.DONG_LEAF_PLANT != null) {
			spawnWildDongPatch(level, chunk, random);
		}
		if (SpiceFeature.PANDAN_PLANT != null) {
			spawnWildPandanPatch(level, chunk, random);
		}

		// 5. Wild Wood Ear Mushrooms on tree trunks (~1 in 2 forested chunks)
		if (SpiceFeature.WOOD_EAR_MUSHROOM_CROP != null && random.nextInt(2) == 0) {
			spawnWildWoodEarMushrooms(chunk, random);
		}

		// 6. Natural wild land crop clumps (~1 in 3 Overworld chunks, covering ALL registered crops!)
		if (random.nextInt(3) != 0) {
			return;
		}

		List<Block> weightedPool = buildWeightedLandCropPool();
		if (weightedPool.isEmpty()) {
			return;
		}

		int clumps = random.nextInt(3) == 0 ? 2 : 1;
		boolean anyPlaced = false;
		for (int c = 0; c < clumps; c++) {
			Block chosen = weightedPool.get(random.nextInt(weightedPool.size()));
			BlockState plantState = matureStateOf(chosen);
			if (plantState == null) {
				continue;
			}
			if (placeLandCropClump(chunk, cpos, chosen, plantState, random) > 0) {
				anyPlaced = true;
			}
		}
		if (anyPlaced) {
			markDirty(chunk);
		}
	}

	private static int placeLandCropClump(LevelChunk chunk, ChunkPos cpos, Block chosen, BlockState plantState, RandomSource random) {
		int attempts;
		int maxPlaced;
		int radius = 3;
		if (chosen == SpiceFeature.LIME_TREE) {
			attempts = 6;
			maxPlaced = 1 + random.nextInt(2);
		} else if (chosen == SpiceFeature.PEPPER_CROP
				|| chosen == SpiceFeature.PINK_PEPPER_CROP
				|| chosen == TeaSetFeature.TEA_BUSH
				|| chosen == TobaccoFeature.TOBACCO_CROP
				|| chosen == TobaccoFeature.RUSTIC_TOBACCO_CROP) {
			attempts = 8;
			maxPlaced = 2 + random.nextInt(2);
		} else {
			attempts = 10;
			maxPlaced = 2 + random.nextInt(3);
		}

		int centerLocalX = 3 + random.nextInt(10);
		int centerLocalZ = 3 + random.nextInt(10);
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

			setChunkBlock(chunk, pos, plantState);
			placed++;
		}
		return placed;
	}

	/**
	 * Spawns a full mature spreading Mango Tree (Cây Xoài trưởng thành) safely within the chunk
	 * in forests, jungles, savannas, and plains.
	 */
	private static void spawnWildMangoTree(ServerLevel level, LevelChunk chunk, RandomSource random) {
		int minX = chunk.getPos().getMinBlockX();
		int minZ = chunk.getPos().getMinBlockZ();
		int lx = 6 + random.nextInt(4); // keep x in [6..9] so 4-block canopy fits inside [0..15] chunk!
		int lz = 6 + random.nextInt(4);
		int wx = minX + lx;
		int wz = minZ + lz;
		int y = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, lx, lz);
		BlockPos basePos = new BlockPos(wx, y, wz);
		if (chunk.getBlockState(basePos).is(Blocks.GRASS_BLOCK)) {
			basePos = basePos.above();
		}

		// Fast pre-roll BEFORE expensive 3D biome lookup (skips 80% of chunks with zero biome cost!)
		if (random.nextInt(5) != 0) return;
		if (!chunk.getBlockState(basePos.below()).is(Blocks.GRASS_BLOCK)) return;

		Holder<Biome> biome = level.getBiome(basePos);
		boolean isForestOrJungle = biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_JUNGLE);
		if (!isForestOrJungle) {
			boolean isSavannaOrPlains = biome.is(BiomeTags.IS_SAVANNA)
					|| (!biome.is(BiomeTags.IS_OCEAN) && !biome.is(BiomeTags.IS_RIVER) && !biome.is(BiomeTags.IS_BADLANDS));
			if (!isSavannaOrPlains || random.nextInt(3) != 0) return;
		}

		// Must stand on grass_block with clear sky above trunk
		if (!chunk.getBlockState(basePos.below()).is(Blocks.GRASS_BLOCK)) {
			return;
		}
		for (int dy = 0; dy <= 7; dy++) {
			BlockState cur = chunk.getBlockState(basePos.above(dy));
			if (!cur.isAir() && !cur.is(Blocks.SHORT_GRASS) && !cur.is(Blocks.FERN) && !cur.is(BlockTags.LEAVES)) {
				return;
			}
		}

		int trunkH = 4 + random.nextInt(2);
		BlockState logY = SpiceFeature.MANGO_LOG.defaultBlockState();
		BlockState logX = logY.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
		BlockState logZ = logY.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
		BlockState leaves = SpiceFeature.MANGO_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 2);

		// 1. Main trunk
		for (int ty = 0; ty < trunkH; ty++) {
			setChunkBlock(chunk, basePos.above(ty), logY);
		}

		// 2. 4 spreading branches
		BlockPos fork = basePos.above(trunkH - 1);
		int[][] branchDirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
		for (int[] d : branchDirs) {
			int dx = d[0];
			int dz = d[1];
			BlockState bLog = dx != 0 ? logX : logZ;
			int len = 2 + random.nextInt(2);
			BlockPos cur = fork;
			for (int step = 1; step <= len; step++) {
				cur = cur.offset(dx, step == 1 ? 1 : (random.nextBoolean() ? 1 : 0), dz);
				if (inChunk(cur, minX, minZ)) {
					setChunkBlock(chunk, cur, step == len ? logY : bLog);
				}
				placeChunkLeafCluster(chunk, minX, minZ, cur, step == len ? 2 : 1, leaves, random);
			}
		}

		// 3. Central crown dome
		placeChunkLeafCluster(chunk, minX, minZ, fork.above(2), 2, leaves, random);
		placeChunkLeafCluster(chunk, minX, minZ, fork.above(3), 1, leaves, random);

		// 4. Hang 3-5 natural mangoes underneath outer branch leaves (slow & balanced!)
		int fruitsPlaced = 0;
		int maxFruits = 3 + random.nextInt(3);
		for (int dx = -4; dx <= 4 && fruitsPlaced < maxFruits; dx++) {
			for (int dz = -4; dz <= 4 && fruitsPlaced < maxFruits; dz++) {
				if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) continue;
				for (int dy = trunkH - 1; dy <= trunkH + 2 && fruitsPlaced < maxFruits; dy++) {
					BlockPos leafPos = basePos.offset(dx, dy, dz);
					BlockPos hangPos = leafPos.below();
					if (!inChunk(hangPos, minX, minZ)) continue;
					if (chunk.getBlockState(leafPos).is(SpiceFeature.MANGO_LEAVES)
							&& chunk.getBlockState(hangPos).isAir()
							&& chunk.getBlockState(hangPos.below()).isAir()
							&& random.nextInt(9) == 0) {
						int age = 1 + random.nextInt(2); // green or ripe mango
						setChunkBlock(chunk, hangPos, SpiceFeature.MANGO_FRUIT.defaultBlockState().setValue(MangoFruitBlock.AGE, age));
						fruitsPlaced++;
					}
				}
			}
		}

		markDirty(chunk);
	}

	private static boolean inChunk(BlockPos pos, int minX, int minZ) {
		int rx = pos.getX() - minX;
		int rz = pos.getZ() - minZ;
		return rx >= 0 && rx <= 15 && rz >= 0 && rz <= 15;
	}

	private static void placeChunkLeafCluster(LevelChunk chunk, int minX, int minZ, BlockPos center, int radius, BlockState leaves, RandomSource random) {
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				for (int dy = -1; dy <= 1; dy++) {
					int distSq = dx * dx + dz * dz + dy * dy * 2;
					if (distSq > radius * radius + 1) continue;
					if (distSq == radius * radius + 1 && random.nextBoolean()) continue;
					BlockPos p = center.offset(dx, dy, dz);
					if (inChunk(p, minX, minZ) && chunk.getBlockState(p).isAir()) {
						setChunkBlock(chunk, p, leaves);
					}
				}
			}
		}
	}

	private static List<Block> buildWeightedLandCropPool() {
		List<Block> cached = cachedLandCropPool;
		if (cached != null) return cached;
		Set<Block> unique = new LinkedHashSet<>();

		for (Block block : VnCropBlock.getAllRegisteredCrops()) {
			if (block != null && !(block instanceof RiceCropBlock)) {
				unique.add(block);
			}
		}

		if (SpiceFeature.PEPPER_CROP != null) {
			unique.add(SpiceFeature.PEPPER_CROP);
		}

		List<Block> weighted = new ArrayList<>(unique.size() * 2);
		for (Block block : unique) {
			weighted.add(block);
			if (!hasLegacyJsonPlacedFeature(block)) {
				weighted.add(block);
			}
		}
		cachedLandCropPool = weighted;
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

		for (int v = 0; v < 8; v++) {
			int cx = random.nextInt(16);
			int cz = random.nextInt(16);
			int cy = random.nextInt(96);
			int size = 6 + random.nextInt(6);
			totalPlaced += placeOreBlob(chunk, minX, minZ, cx, cy, cz, size, saltOre, false, random);
		}

		for (int v = 0; v < 5; v++) {
			int cx = random.nextInt(16);
			int cz = random.nextInt(16);
			int cy = -56 + random.nextInt(55);
			int size = 5 + random.nextInt(5);
			totalPlaced += placeOreBlob(chunk, minX, minZ, cx, cy, cz, size, deepSaltOre, true, random);
		}

		for (int v = 0; v < 2; v++) {
			int cx = random.nextInt(16);
			int cz = random.nextInt(16);
			int surfaceY = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz);
			int cy = Math.max(20, Math.min(surfaceY - 3, 92));
			totalPlaced += placeOreBlob(chunk, minX, minZ, cx, cy, cz, 6 + random.nextInt(5), saltOre, false, random);
		}

		if (totalPlaced > 0) {
			markDirty(chunk);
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
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int i = 0; i < size; i++) {
			pos.set(minX + lx, y, minZ + lz);
			BlockState existing = chunk.getBlockState(pos);
			boolean replaceable = deepslateLayer
					? (existing.is(Blocks.DEEPSLATE) || existing.is(Blocks.TUFF))
					: (existing.is(Blocks.STONE) || existing.is(Blocks.ANDESITE) || existing.is(Blocks.DIORITE)
							|| existing.is(Blocks.GRANITE) || existing.is(Blocks.SANDSTONE) || existing.is(Blocks.CALCITE));
			if (replaceable) {
				setChunkBlock(chunk, pos, oreState);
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
		int target = 2 + random.nextInt(2);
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

	/**
	 * Spawns authentic wild flooded Paddy Rice (Lúa Nước) in 1-block shallow water along rivers,
	 * riverbanks, and swamps. Converts riverbed sand/gravel directly beneath each stalk into Mud
	 * so wild paddy clusters thrive naturally along river edges!
	 */
	private static void spawnWildRicePatch(LevelChunk chunk, RandomSource random) {
		int minX = chunk.getPos().getMinBlockX();
		int minZ = chunk.getPos().getMinBlockZ();
		BlockState ripeRice = ((SpiceFeature.GLUTINOUS_RICE_CROP != null && random.nextInt(100) < 35) ? SpiceFeature.GLUTINOUS_RICE_CROP : SpiceFeature.RICE_CROP).defaultBlockState()
				.setValue(VnCropBlock.AGE, VnCropBlock.MAX_AGE)
				.setValue(RiceCropBlock.WATERLOGGED, true);
		int placed = 0;
		int maxPlaced = 5 + random.nextInt(5); // lush 5-9 stalk wild river paddy cluster
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		int waterMisses = 0;
		for (int attempt = 0; attempt < 26 && placed < maxPlaced; attempt++) {
			int lx = 1 + random.nextInt(14);
			int lz = 1 + random.nextInt(14);
			int wx = minX + lx;
			int wz = minZ + lz;
			int y = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, lx, lz);
			cursor.set(wx, y - 1, wz);
			BlockState existing = chunk.getBlockState(cursor);
			if (!existing.is(Blocks.WATER) || !existing.getFluidState().isSource()) {
				if (placed == 0 && ++waterMisses >= 8) break; // fast bailout on dry land chunks
				continue;
			}
			BlockPos waterPos = cursor.immutable();
			if (!chunk.getBlockState(waterPos.above()).isAir()) continue;
			BlockState floor = chunk.getBlockState(waterPos.below());
			boolean isRiverbed = RiceCropBlock.isPaddySoil(floor)
					|| floor.is(Blocks.SAND)
					|| floor.is(Blocks.GRAVEL)
					|| floor.is(Blocks.GRASS_BLOCK);
			if (!isRiverbed) continue;
			if (!RiceCropBlock.isPaddySoil(floor)) {
				setChunkBlock(chunk, waterPos.below(), Blocks.MUD.defaultBlockState());
			}
			setChunkBlock(chunk, waterPos, ripeRice);
			placed++;
		}
		if (placed > 0) {
			markDirty(chunk);
		}
	}

	private static void spawnWildWoodEarMushrooms(LevelChunk chunk, RandomSource random) {
		int minX = chunk.getPos().getMinBlockX();
		int minZ = chunk.getPos().getMinBlockZ();
		int placed = 0;
		int maxClusters = 2 + random.nextInt(3);
		Direction[] sides = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP, Direction.DOWN};
		BlockPos.MutableBlockPos logPos = new BlockPos.MutableBlockPos();
		int misses = 0;
		for (int attempt = 0; attempt < 28 && placed < maxClusters; attempt++) {
			int lx = 1 + random.nextInt(14);
			int lz = 1 + random.nextInt(14);
			int wx = minX + lx;
			int wz = minZ + lz;
			int topY = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, lx, lz);
			if (topY <= 62) {
				if (placed == 0 && ++misses >= 8) break;
				continue;
			}
			boolean foundLog = false;
			for (int dy = 1; dy <= 6 && placed < maxClusters; dy++) {
				logPos.set(wx, topY - dy, wz);
				if (!chunk.getBlockState(logPos).is(BlockTags.LOGS)) {
					continue;
				}
				foundLog = true;
				int start = random.nextInt(sides.length);
				for (int d = 0; d < sides.length; d++) {
					Direction side = sides[(start + d) % sides.length];
					BlockPos attachPos = logPos.relative(side);
					if (!inChunk(attachPos, minX, minZ)) continue;
					if (!chunk.getBlockState(attachPos).isAir()) continue;
					BlockState mushroom = SpiceFeature.WOOD_EAR_MUSHROOM_CROP.defaultBlockState()
							.setValue(WoodEarMushroomBlock.FACING, side.getOpposite())
							.setValue(WoodEarMushroomBlock.AGE, WoodEarMushroomBlock.MAX_AGE);
					setChunkBlock(chunk, attachPos, mushroom);
					placed++;
					break;
				}
				break;
			}
			if (!foundLog && placed == 0 && ++misses >= 10) break;
		}
		if (placed > 0) {
			markDirty(chunk);
		}
	}

	/**
	 * Spawns a natural wild herd of 2-3 Vietnamese Water Buffaloes (Dan Trau Nuoc)
	 * on grassy/muddy ground near rivers, swamps, plains, or savannas (works across Fabric/Forge/NeoForge).
	 */
	private static void spawnWildWaterBuffaloHerd(ServerLevel level, LevelChunk chunk, RandomSource random) {
		int cx = chunk.getPos().getMinBlockX() + 4 + random.nextInt(8);
		int cz = chunk.getPos().getMinBlockZ() + 4 + random.nextInt(8);
		int cy = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx & 15, cz & 15);
		if (cy < 58 || cy > 118) return;

		BlockPos center = new BlockPos(cx, cy, cz);
		var biome = level.getBiome(center);
		boolean suitable = biome.is(Biomes.PLAINS)
				|| biome.is(Biomes.SUNFLOWER_PLAINS)
				|| biome.is(Biomes.SWAMP)
				|| biome.is(Biomes.MANGROVE_SWAMP)
				|| biome.is(Biomes.MEADOW)
				|| biome.is(BiomeTags.IS_RIVER)
				|| biome.is(BiomeTags.IS_SAVANNA);
		if (!suitable) return;

		int herdSize = 2 + random.nextInt(3);
		int spawned = 0;
		for (int attempt = 0; attempt < 12 && spawned < herdSize; attempt++) {
			int bx = cx + random.nextInt(7) - 3;
			int bz = cz + random.nextInt(7) - 3;
			int by = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx & 15, bz & 15);
			BlockPos pos = new BlockPos(bx, by, bz);
			BlockState below = chunk.getBlockState(pos.below());
			BlockState at = chunk.getBlockState(pos);
			BlockState above = chunk.getBlockState(pos.above());
			boolean goodGround = below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.MUD)
					|| below.is(Blocks.DIRT) || below.is(Blocks.CLAY);
			boolean openSpace = (at.isAir() || at.is(Blocks.WATER)) && above.isAir();
			if (!goodGround || !openSpace) continue;

			WaterBuffaloEntity buffalo = ModRegistry.createEntity(SpiceFeature.WATER_BUFFALO_ENTITY, level);
			if (buffalo != null) {
				buffalo.setPos(bx + 0.5, by, bz + 0.5);
				buffalo.setYRot(random.nextFloat() * 360.0f);
				// Wild herds naturally include calves: Stage 0 (Nghe chua sung) & Stage 1 (Nghe co sung nho)!
				if (spawned >= 2) {
					int roll = random.nextInt(3);
					if (roll == 0) {
						buffalo.setGrowthStage(WaterBuffaloEntity.STAGE_CALF_HORNLESS);
					} else if (roll == 1) {
						buffalo.setGrowthStage(WaterBuffaloEntity.STAGE_CALF_HORNED);
					}
				}
				level.addFreshEntity(buffalo);
				spawned++;
			}
		}
	}

	private static boolean isReplaceableForPlant(BlockState state) {
		return state.isAir()
				|| state.canBeReplaced()
				|| state.is(Blocks.SHORT_GRASS)
				|| state.is(Blocks.TALL_GRASS)
				|| state.is(Blocks.FERN)
				|| state.is(Blocks.LARGE_FERN);
	}

	private static boolean isWarmOrGreenBiome(Holder<Biome> biome) {
		return !biome.is(BiomeTags.IS_OCEAN)
				&& !biome.is(BiomeTags.IS_DEEP_OCEAN)
				&& !biome.is(BiomeTags.IS_BADLANDS)
				&& !biome.is(BiomeTags.IS_BEACH)
				&& !biome.is(BiomeTags.IS_NETHER)
				&& !biome.is(BiomeTags.IS_END)
				&& !biome.is(Biomes.DESERT)
				&& !biome.is(Biomes.SNOWY_PLAINS)
				&& !biome.is(Biomes.ICE_SPIKES)
				&& !biome.is(Biomes.FROZEN_RIVER)
				&& !biome.is(Biomes.SNOWY_TAIGA);
	}

	private static void spawnWildBananaTree(ServerLevel level, LevelChunk chunk, RandomSource random) {
		// Natural Vietnamese Banana Groves (Bụi Chuối tự nhiên): ~1 in 5 Overworld green chunks!
		if (random.nextInt(5) != 0) return;
		ChunkPos cp = chunk.getPos();
		int minX = cp.getMinBlockX();
		int minZ = cp.getMinBlockZ();

		boolean placedAny = false;
		int treesToPlace = random.nextInt(3) == 0 ? 2 : 1; // 1-2 mature banana plants per grove
		for (int attempt = 0; attempt < 5 && treesToPlace > 0; attempt++) {
			int lx = 3 + random.nextInt(10);
			int lz = 3 + random.nextInt(10);
			int x = minX + lx;
			int z = minZ + lz;
			int y = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, lx, lz);
			if (y < 58 || y > 145) continue;

			BlockPos basePos = new BlockPos(x, y, z);
			if (BananaSaplingBlock.isValidBananaSoil(chunk.getBlockState(basePos))) {
				basePos = basePos.above();
			}
			BlockPos ground = basePos.below();
			if (!BananaSaplingBlock.isValidBananaSoil(chunk.getBlockState(ground))) continue;
			if (!isWarmOrGreenBiome(level.getBiome(ground))) continue;

			int trunkH = 2 + random.nextInt(2); // 2-3 blocks slender pseudostem + 3D crown
			boolean clear = true;
			for (int dy = 0; dy <= trunkH + 1; dy++) {
				BlockState s = chunk.getBlockState(basePos.above(dy));
				if (!(dy == 0 ? isReplaceableForPlant(s) : (s.isAir() || s.is(BlockTags.LEAVES)))) {
					clear = false;
					break;
				}
			}
			if (!clear) continue;

			BlockState trunk = SpiceFeature.BANANA_TRUNK.defaultBlockState();
			BlockState crown = SpiceFeature.BANANA_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 1);
			for (int ty = 0; ty < trunkH; ty++) {
				setBlockInChunk(chunk, basePos.above(ty), trunk, minX, minZ);
			}
			BlockPos top = basePos.above(trunkH);
			setBlockInChunk(chunk, top, crown, minX, minZ);

			Direction[] dirs = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
			Direction chosen = dirs[random.nextInt(dirs.length)];
			BlockPos hangPos = basePos.above(trunkH - 1).relative(chosen);
			if (inChunk(hangPos, minX, minZ) && isReplaceableForPlant(chunk.getBlockState(hangPos))) {
				int age = random.nextBoolean() ? 1 : 0; // Mix of green & ripe bunches in the wild
				setBlockInChunk(chunk, hangPos, SpiceFeature.BANANA_BUNCH.defaultBlockState()
						.setValue(BananaBunchBlock.AGE, age)
						.setValue(BananaBunchBlock.FACING, chosen), minX, minZ);
			}

			// Spawn 2-3 baby banana shoots (mầm chuối) around wild mature trunk on valid soil!
			int targetShoots = 2 + random.nextInt(2);
			int spawned = 0;
			for (int tries = 0; tries < 10 && spawned < targetShoots; tries++) {
				int dx = random.nextInt(5) - 2;
				int dz = random.nextInt(5) - 2;
				if (dx == 0 && dz == 0) continue;
				for (int dy = 1; dy >= -1; dy--) {
					BlockPos shootPos = basePos.offset(dx, dy, dz);
					if (inChunk(shootPos, minX, minZ)
							&& isReplaceableForPlant(chunk.getBlockState(shootPos))
							&& BananaSaplingBlock.isValidBananaSoil(chunk.getBlockState(shootPos.below()))) {
						setBlockInChunk(chunk, shootPos, SpiceFeature.BANANA_SAPLING.defaultBlockState(), minX, minZ);
						spawned++;
						break;
					}
				}
			}
			placedAny = true;
			treesToPlace--;
		}
		if (placedAny) {
			markDirty(chunk);
		}
	}

	private static void spawnWildCoconutTree(ServerLevel level, LevelChunk chunk, RandomSource random) {
		// Natural wild Coconut Palms (Cây Dừa tự nhiên) along beaches, warm coasts & riverbanks (~1 in 6 chunks)
		if (random.nextInt(6) != 0) return;
		ChunkPos cp = chunk.getPos();
		int minX = cp.getMinBlockX();
		int minZ = cp.getMinBlockZ();
		boolean placedAny = false;
		int treesToPlace = 1 + (random.nextInt(3) == 0 ? 1 : 0);

		for (int attempt = 0; attempt < 6 && treesToPlace > 0; attempt++) {
			int lx = 3 + random.nextInt(10);
			int lz = 3 + random.nextInt(10);
			int wx = minX + lx;
			int wz = minZ + lz;
			int y = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, lx, lz);
			if (y < 60 || y > 96) continue;

			BlockPos basePos = new BlockPos(wx, y, wz);
			if (CoconutSaplingBlock.isValidCoconutSoil(chunk.getBlockState(basePos))) {
				basePos = basePos.above();
			}
			BlockPos ground = basePos.below();
			if (!CoconutSaplingBlock.isValidCoconutSoil(chunk.getBlockState(ground))) continue;
			if (!isReplaceableForPlant(chunk.getBlockState(basePos))) continue;

			int trunkH = 6 + random.nextInt(3);
			Direction[] dirs = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
			Direction leanDir = dirs[random.nextInt(dirs.length)];
			int lean1 = 3;
			int lean2 = trunkH - 2;
			BlockState trunk = SpiceFeature.COCONUT_LOG.defaultBlockState();
			BlockState leaf1 = SpiceFeature.COCONUT_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 1);
			BlockState leaf2 = SpiceFeature.COCONUT_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 2);

			BlockPos topTrunk = basePos;
			for (int dy = 0; dy < trunkH; dy++) {
				BlockPos cur = basePos.above(dy);
				if (dy >= lean1) cur = cur.relative(leanDir);
				if (dy >= lean2) cur = cur.relative(leanDir);
				if (!inChunk(cur, minX, minZ)) break;
				setBlockInChunk(chunk, cur, trunk, minX, minZ);
				topTrunk = cur;
			}

			BlockPos crownPos = topTrunk.above();
			setLeafInChunk(chunk, crownPos, leaf1, minX, minZ);
			setLeafInChunk(chunk, crownPos.above(), leaf1, minX, minZ);
			for (Direction d : dirs) {
				setLeafInChunk(chunk, crownPos.relative(d, 1), leaf1, minX, minZ);
				setLeafInChunk(chunk, crownPos.relative(d, 1).above(), leaf2, minX, minZ);
				setLeafInChunk(chunk, crownPos.relative(d, 2), leaf2, minX, minZ);
				setLeafInChunk(chunk, crownPos.relative(d, 3), leaf2, minX, minZ);
				setLeafInChunk(chunk, crownPos.relative(d, 3).below(), leaf2, minX, minZ);
				setLeafInChunk(chunk, crownPos.relative(d, 4).below(), leaf2, minX, minZ);
			}
			int[][] diags = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
			for (int[] dg : diags) {
				int dx = dg[0], dz = dg[1];
				setLeafInChunk(chunk, crownPos.offset(dx, 0, dz), leaf1, minX, minZ);
				setLeafInChunk(chunk, crownPos.offset(dx * 2, 0, dz * 2), leaf2, minX, minZ);
				setLeafInChunk(chunk, crownPos.offset(dx * 2, -1, dz * 2), leaf2, minX, minZ);
				setLeafInChunk(chunk, crownPos.offset(dx * 3, -1, dz * 3), leaf2, minX, minZ);
			}

			int clusters = 1 + random.nextInt(2);
			int placed = 0;
			int startIdx = random.nextInt(4);
			for (int i = 0; i < 4 && placed < clusters; i++) {
				Direction d = dirs[(startIdx + i) % 4];
				BlockPos hangPos = topTrunk.relative(d);
				if (inChunk(hangPos, minX, minZ) && isReplaceableForPlant(chunk.getBlockState(hangPos))) {
					int age = random.nextInt(3);
					setBlockInChunk(chunk, hangPos, SpiceFeature.COCONUT_FRUIT.defaultBlockState()
							.setValue(CoconutFruitBlock.AGE, age)
							.setValue(CoconutFruitBlock.COUNT, 1 + random.nextInt(3))
							.setValue(CoconutFruitBlock.FACING, d), minX, minZ);
					placed++;
				}
			}
			placedAny = true;
			treesToPlace--;
		}
		if (placedAny) {
			markDirty(chunk);
		}
	}

	private static void spawnWildDongPatch(ServerLevel level, LevelChunk chunk, RandomSource random) {
		// Natural Wild Dong Leaf Patches (Bụi Lá Dong tự nhiên): ~1 in 4 Overworld green chunks!
		if (random.nextInt(4) != 0) return;
		ChunkPos cp = chunk.getPos();
		int minX = cp.getMinBlockX();
		int minZ = cp.getMinBlockZ();
		int clx = 3 + random.nextInt(10);
		int clz = 3 + random.nextInt(10);
		int cx = minX + clx;
		int cz = minZ + clz;
		int cy = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, clx, clz);
		if (cy < 58 || cy > 145) return;

		BlockPos center = new BlockPos(cx, cy - 1, cz);
		if (!isWarmOrGreenBiome(level.getBiome(center))) return;

		BlockState mature = SpiceFeature.DONG_LEAF_PLANT.defaultBlockState().setValue(DongLeafPlantBlock.AGE, 2);
		BlockState medium = SpiceFeature.DONG_LEAF_PLANT.defaultBlockState().setValue(DongLeafPlantBlock.AGE, 1);
		int targetCount = 4 + random.nextInt(5); // 4-8 Dong plants per natural patch
		int placed = 0;
		for (int tries = 0; tries < 16 && placed < targetCount; tries++) {
			int px = cx + random.nextInt(7) - 3;
			int pz = cz + random.nextInt(7) - 3;
			if (px < minX || px > minX + 15 || pz < minZ || pz > minZ + 15) continue;
			int py = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, px & 15, pz & 15);
			if (py < 58 || py > 145) continue;
			BlockPos p = new BlockPos(px, py, pz);
			if (BananaSaplingBlock.isValidBananaSoil(chunk.getBlockState(p))) {
				p = p.above();
			}
			BlockPos g = p.below();
			if (BananaSaplingBlock.isValidBananaSoil(chunk.getBlockState(g))
					&& isReplaceableForPlant(chunk.getBlockState(p))) {
				setBlockInChunk(chunk, p, random.nextInt(3) == 0 ? medium : mature, minX, minZ);
				placed++;
			}
		}
		if (placed > 0) {
			markDirty(chunk);
		}
	}

	private static void spawnWildPandanPatch(ServerLevel level, LevelChunk chunk, RandomSource random) {
		if (random.nextInt(4) != 0) return;
		ChunkPos cp = chunk.getPos();
		int minX = cp.getMinBlockX();
		int minZ = cp.getMinBlockZ();
		int clx = 3 + random.nextInt(10);
		int clz = 3 + random.nextInt(10);
		int cx = minX + clx;
		int cz = minZ + clz;
		int cy = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, clx, clz);
		if (cy < 58 || cy > 140) return;

		BlockPos center = new BlockPos(cx, cy - 1, cz);
		if (!isWarmOrGreenBiome(level.getBiome(center))) return;

		BlockState mature = SpiceFeature.PANDAN_PLANT.defaultBlockState().setValue(PandanPlantBlock.AGE, 2);
		BlockState medium = SpiceFeature.PANDAN_PLANT.defaultBlockState().setValue(PandanPlantBlock.AGE, 1);
		int targetCount = 3 + random.nextInt(4);
		int placed = 0;
		for (int tries = 0; tries < 14 && placed < targetCount; tries++) {
			int px = cx + random.nextInt(7) - 3;
			int pz = cz + random.nextInt(7) - 3;
			if (px < minX || px > minX + 15 || pz < minZ || pz > minZ + 15) continue;
			int py = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, px & 15, pz & 15);
			if (py < 58 || py > 140) continue;
			BlockPos p = new BlockPos(px, py, pz);
			if (CoconutSaplingBlock.isValidCoconutSoil(chunk.getBlockState(p))) {
				p = p.above();
			}
			BlockPos g = p.below();
			if (CoconutSaplingBlock.isValidCoconutSoil(chunk.getBlockState(g))
					&& isReplaceableForPlant(chunk.getBlockState(p))) {
				setBlockInChunk(chunk, p, random.nextInt(3) == 0 ? medium : mature, minX, minZ);
				placed++;
			}
		}
		if (placed > 0) {
			markDirty(chunk);
		}
	}

	private static void setBlockInChunk(LevelChunk chunk, BlockPos pos, BlockState state, int minX, int minZ) {
		if (inChunk(pos, minX, minZ)) {
			setChunkBlock(chunk, pos, state);
		}
	}

	private static void setLeafInChunk(LevelChunk chunk, BlockPos pos, BlockState state, int minX, int minZ) {
		if (inChunk(pos, minX, minZ) && chunk.getBlockState(pos).isAir()) {
			setBlockInChunk(chunk, pos, state, minX, minZ);
		}
	}

}
