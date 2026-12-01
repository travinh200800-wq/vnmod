package com.condoi.vnmod.feature.trader.worldgen;

import com.condoi.vnmod.core.ModRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Dynamically injects the Tea & Tobacco Trader shop (1 per village) and
 * sidewalk iced-tea stalls (3-4 per expanded village) into vanilla village house pools
 * while prioritizing inhabited buildings over bare street props so more villagers spawn.
 */
public final class VillageStructureManager {
	private static final String SHOP_ID = ModRegistry.id("village/trader_shop").toString();
	private static final String STALL_ID = ModRegistry.id("village/tea_stall").toString();

	private VillageStructureManager() {
	}

	public static boolean isExpandableVillage(Holder<StructureTemplatePool> startPool) {
		return startPool.unwrapKey()
				.map(ResourceKey::identifier)
				.map(id -> "minecraft".equals(id.getNamespace())
						&& id.getPath().startsWith("village/")
						&& !id.getPath().contains("/zombie/"))
				.orElse(false);
	}

	public static List<StructurePoolElement> injectVillageStructures(
			Registry<StructureTemplatePool> pools,
			StructureTemplatePool targetPool,
			List<? super PoolElementStructurePiece> existingPieces,
			List<StructurePoolElement> shuffledVanilla
	) {
		Optional<ResourceKey<StructureTemplatePool>> poolKey = pools.getResourceKey(targetPool);
		if (poolKey.isEmpty()) {
			return shuffledVanilla;
		}
		Identifier id = poolKey.get().identifier();
		String path = id.getPath();
		if (!"minecraft".equals(id.getNamespace())
				|| !path.startsWith("village/")
				|| !path.endsWith("/houses")
				|| path.contains("/zombie/")) {
			return shuffledVanilla;
		}

		int shopsPlaced = 0;
		int stallsPlaced = 0;
		for (Object obj : existingPieces) {
			if (obj instanceof PoolElementStructurePiece piece) {
				String repr = piece.getElement().toString();
				if (repr.contains(SHOP_ID)) {
					shopsPlaced++;
				} else if (repr.contains(STALL_ID)) {
					stallsPlaced++;
				}
			}
		}

		int targetStalls = 3;
		if (!existingPieces.isEmpty() && existingPieces.getFirst() instanceof PoolElementStructurePiece root) {
			BoundingBox box = root.getBoundingBox();
			int hash = Math.abs(box.minX() * 31 + box.minZ());
			targetStalls = 3 + (hash & 1); // 3 or 4 stalls per expanded village
		}

		List<StructurePoolElement> result = prioritizeInhabitedBuildings(shuffledVanilla);
		int pieceCount = existingPieces.size();

		if (shopsPlaced < 1) {
			StructurePoolElement shop = StructurePoolElement.single(SHOP_ID)
					.apply(StructureTemplatePool.Projection.RIGID);
			result.add(0, shop);
		} else if (stallsPlaced < targetStalls) {
			StructurePoolElement stall = StructurePoolElement.single(STALL_ID)
					.apply(StructureTemplatePool.Projection.RIGID);
			if (pieceCount >= 5 || (pieceCount & 1) == 1) {
				result.add(0, stall);
			} else {
				result.add(Math.min(2, result.size()), stall);
			}
		}

		return result;
	}

	/**
	 * Places real villager houses & job buildings ahead of empty street props (lamps/pens/stables)
	 * while preserving vanilla random order inside each tier.
	 */
	private static List<StructurePoolElement> prioritizeInhabitedBuildings(List<StructurePoolElement> shuffled) {
		List<StructurePoolElement> houses = new ArrayList<>(shuffled.size());
		List<StructurePoolElement> props = new ArrayList<>();
		for (StructurePoolElement elem : shuffled) {
			String name = elem.toString();
			boolean isNonHouseProp = name.contains("lamp")
					|| name.contains("stable")
					|| name.contains("animal_pen")
					|| name.contains("accessory")
					|| name.contains("farm");
			if (isNonHouseProp) {
				props.add(elem);
			} else {
				houses.add(elem);
			}
		}
		houses.addAll(props);
		return houses;
	}
}
