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
 * Dynamically injects handcrafted Vietnamese village structures into vanilla village house pools
 * while keeping vanilla village farms intact and adding Vietnamese rice/spice farms:
 *  - trader_shop      (Cửa hàng Trà Thuốc — 1 per village)
 *  - com_tam_shop     (Quán Cơm Tấm Sườn Bì Chả — 1 per village)
 *  - vn_rice_farm     (Ruộng Lúa & Vườn Gia Vị — 1-2 per village)
 *  - spice_shop       (Tiệm Gia Vị & Cối Xay — 1 per village)
 *  - tofu_workshop    (Xưởng Đậu Hũ & Bột Gạo — 1 per village)
 *  - orchard_house    (Nhà Vườn Cây Ăn Trái — 1 per village)
 *  - fish_sauce_house (Nhà Ủ Nước Mắm & Mắm Tôm — 1 per village)
 *  - tea_stall        (Quán Trà Đá Vỉa Hè — 1-2 per village)
 */
public final class VillageStructureManager {
	private static final String SHOP_ID = ModRegistry.id("village/trader_shop").toString();
	private static final String COM_TAM_ID = ModRegistry.id("village/com_tam_shop").toString();
	private static final String RICE_FARM_ID = ModRegistry.id("village/vn_rice_farm").toString();
	private static final String SPICE_SHOP_ID = ModRegistry.id("village/spice_shop").toString();
	private static final String TOFU_WORKSHOP_ID = ModRegistry.id("village/tofu_workshop").toString();
	private static final String ORCHARD_HOUSE_ID = ModRegistry.id("village/orchard_house").toString();
	private static final String FISH_SAUCE_HOUSE_ID = ModRegistry.id("village/fish_sauce_house").toString();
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
		int comTamPlaced = 0;
		int riceFarmsPlaced = 0;
		int spicePlaced = 0;
		int tofuPlaced = 0;
		int orchardPlaced = 0;
		int fishSaucePlaced = 0;
		int stallsPlaced = 0;

		for (Object obj : existingPieces) {
			if (obj instanceof PoolElementStructurePiece piece) {
				String repr = piece.getElement().toString();
				if (repr.contains(SHOP_ID)) shopsPlaced++;
				else if (repr.contains(COM_TAM_ID)) comTamPlaced++;
				else if (repr.contains(RICE_FARM_ID)) riceFarmsPlaced++;
				else if (repr.contains(SPICE_SHOP_ID)) spicePlaced++;
				else if (repr.contains(TOFU_WORKSHOP_ID)) tofuPlaced++;
				else if (repr.contains(ORCHARD_HOUSE_ID)) orchardPlaced++;
				else if (repr.contains(FISH_SAUCE_HOUSE_ID)) fishSaucePlaced++;
				else if (repr.contains(STALL_ID)) stallsPlaced++;
			}
		}

		int hash = 0;
		if (!existingPieces.isEmpty() && existingPieces.getFirst() instanceof PoolElementStructurePiece root) {
			BoundingBox box = root.getBoundingBox();
			hash = Math.abs(box.minX() * 31 + box.minZ() * 17);
		}
		int targetStalls = 1 + (hash & 1); // 1 or 2 sidewalk tea stalls
		int targetRiceFarms = 1 + ((hash >> 1) & 1); // 1 or 2 Vietnamese rice/spice farms

		List<StructurePoolElement> result = prioritizeInhabitedBuildingsAndFarms(shuffledVanilla);

		// Rotate craft-house order deterministically per village so every village feels varied!
		String[] craftOrder = switch (hash % 4) {
			case 0 -> new String[]{SPICE_SHOP_ID, TOFU_WORKSHOP_ID, ORCHARD_HOUSE_ID, FISH_SAUCE_HOUSE_ID};
			case 1 -> new String[]{ORCHARD_HOUSE_ID, SPICE_SHOP_ID, FISH_SAUCE_HOUSE_ID, TOFU_WORKSHOP_ID};
			case 2 -> new String[]{TOFU_WORKSHOP_ID, FISH_SAUCE_HOUSE_ID, SPICE_SHOP_ID, ORCHARD_HOUSE_ID};
			default -> new String[]{FISH_SAUCE_HOUSE_ID, ORCHARD_HOUSE_ID, TOFU_WORKSHOP_ID, SPICE_SHOP_ID};
		};
		int[] craftCounts = new int[4];
		for (int i = 0; i < 4; i++) {
			String cid = craftOrder[i];
			if (cid.equals(SPICE_SHOP_ID)) craftCounts[i] = spicePlaced;
			else if (cid.equals(TOFU_WORKSHOP_ID)) craftCounts[i] = tofuPlaced;
			else if (cid.equals(ORCHARD_HOUSE_ID)) craftCounts[i] = orchardPlaced;
			else craftCounts[i] = fishSaucePlaced;
		}

		if (comTamPlaced < 1) {
			result.add(0, singleRigid(COM_TAM_ID));
		} else if (riceFarmsPlaced < 1) {
			result.add(0, singleRigid(RICE_FARM_ID));
		} else if (shopsPlaced < 1) {
			result.add(0, singleRigid(SHOP_ID));
		} else {
			boolean injectedCraft = false;
			for (int i = 0; i < 4; i++) {
				if (craftCounts[i] < 1) {
					result.add(0, singleRigid(craftOrder[i]));
					injectedCraft = true;
					break;
				}
			}
			if (!injectedCraft) {
				if (riceFarmsPlaced < targetRiceFarms) {
					result.add(Math.min(1, result.size()), singleRigid(RICE_FARM_ID));
				} else if (stallsPlaced < targetStalls) {
					result.add(Math.min(1, result.size()), singleRigid(STALL_ID));
				}
			}
		}

		return result;
	}

	private static StructurePoolElement singleRigid(String structureId) {
		return StructurePoolElement.single(structureId)
				.apply(StructureTemplatePool.Projection.RIGID);
	}

	/**
	 * Keeps real villager houses, job buildings, AND vanilla village farms ahead of bare street lamps/pens.
	 */
	private static List<StructurePoolElement> prioritizeInhabitedBuildingsAndFarms(List<StructurePoolElement> shuffled) {
		List<StructurePoolElement> main = new ArrayList<>(shuffled.size());
		List<StructurePoolElement> props = new ArrayList<>();
		for (StructurePoolElement elem : shuffled) {
			String name = elem.toString();
			boolean isNonHouseProp = name.contains("lamp")
					|| name.contains("stable")
					|| name.contains("animal_pen")
					|| name.contains("accessory");
			if (isNonHouseProp) {
				props.add(elem);
			} else {
				main.add(elem);
			}
		}
		main.addAll(props);
		return main;
	}
}
