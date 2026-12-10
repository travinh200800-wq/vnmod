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
 * Dynamically injects handcrafted Vietnamese village structures and diverse farms (both flooded paddy
 * rice & classic Minecraft crops) into expanded vanilla villages, with more houses and villagers.
 */
public final class VillageStructureManager {
	private static final String SHOP_ID = ModRegistry.id("village/trader_shop").toString();
	private static final String COM_TAM_ID = ModRegistry.id("village/com_tam_shop").toString();
	private static final String SPICE_SHOP_ID = ModRegistry.id("village/spice_shop").toString();
	private static final String TOFU_WORKSHOP_ID = ModRegistry.id("village/tofu_workshop").toString();
	private static final String ORCHARD_HOUSE_ID = ModRegistry.id("village/orchard_house").toString();
	private static final String FISH_SAUCE_HOUSE_ID = ModRegistry.id("village/fish_sauce_house").toString();
	private static final String STALL_ID = ModRegistry.id("village/tea_stall").toString();

	private static final String RICE_FARM_ID = ModRegistry.id("village/vn_rice_farm").toString();
	private static final String CLASSIC_FARM_ID = ModRegistry.id("village/vn_classic_farm").toString();
	private static final String SPICE_GARDEN_ID = ModRegistry.id("village/vn_spice_garden").toString();
	private static final String MELON_FARM_ID = ModRegistry.id("village/vn_melon_pumpkin_farm").toString();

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
		int spicePlaced = 0;
		int tofuPlaced = 0;
		int orchardPlaced = 0;
		int fishSaucePlaced = 0;
		int stallsPlaced = 0;
		int riceFarmsPlaced = 0;
		int classicFarmsPlaced = 0;
		int spiceGardensPlaced = 0;
		int melonFarmsPlaced = 0;

		for (Object obj : existingPieces) {
			if (obj instanceof PoolElementStructurePiece piece) {
				String repr = piece.getElement().toString();
				if (repr.contains(SHOP_ID)) shopsPlaced++;
				else if (repr.contains(COM_TAM_ID)) comTamPlaced++;
				else if (repr.contains(SPICE_SHOP_ID)) spicePlaced++;
				else if (repr.contains(TOFU_WORKSHOP_ID)) tofuPlaced++;
				else if (repr.contains(ORCHARD_HOUSE_ID)) orchardPlaced++;
				else if (repr.contains(FISH_SAUCE_HOUSE_ID)) fishSaucePlaced++;
				else if (repr.contains(STALL_ID)) stallsPlaced++;
				else if (repr.contains(RICE_FARM_ID)) riceFarmsPlaced++;
				else if (repr.contains(CLASSIC_FARM_ID)) classicFarmsPlaced++;
				else if (repr.contains(SPICE_GARDEN_ID)) spiceGardensPlaced++;
				else if (repr.contains(MELON_FARM_ID)) melonFarmsPlaced++;
			}
		}

		int hash = 0;
		if (!existingPieces.isEmpty() && existingPieces.getFirst() instanceof PoolElementStructurePiece root) {
			BoundingBox box = root.getBoundingBox();
			hash = Math.abs(box.minX() * 31 + box.minZ() * 17);
		}
		int targetStalls = 2 + (hash & 1); // 2 or 3 sidewalk tea stalls in bigger villages

		List<StructurePoolElement> result = prioritizeInhabitedBuildingsAndFarms(shuffledVanilla);

		// Rotate craft-house & farm order per village so every village feels lively and unique!
		String[] craftOrder = switch (hash % 4) {
			case 0 -> new String[]{SPICE_SHOP_ID, TOFU_WORKSHOP_ID, ORCHARD_HOUSE_ID, FISH_SAUCE_HOUSE_ID};
			case 1 -> new String[]{ORCHARD_HOUSE_ID, SPICE_SHOP_ID, FISH_SAUCE_HOUSE_ID, TOFU_WORKSHOP_ID};
			case 2 -> new String[]{TOFU_WORKSHOP_ID, FISH_SAUCE_HOUSE_ID, SPICE_SHOP_ID, ORCHARD_HOUSE_ID};
			default -> new String[]{FISH_SAUCE_HOUSE_ID, ORCHARD_HOUSE_ID, TOFU_WORKSHOP_ID, SPICE_SHOP_ID};
		};
		int[] craftCounts = new int[]{
				countOf(craftOrder[0], spicePlaced, tofuPlaced, orchardPlaced, fishSaucePlaced),
				countOf(craftOrder[1], spicePlaced, tofuPlaced, orchardPlaced, fishSaucePlaced),
				countOf(craftOrder[2], spicePlaced, tofuPlaced, orchardPlaced, fishSaucePlaced),
				countOf(craftOrder[3], spicePlaced, tofuPlaced, orchardPlaced, fishSaucePlaced)
		};

		// Priority wave 1: Core shops + flooded rice paddy + classic Minecraft farm
		if (comTamPlaced < 1) {
			result.add(0, singleRigid(COM_TAM_ID));
		} else if (riceFarmsPlaced < 1) {
			result.add(0, singleRigid(RICE_FARM_ID));
		} else if (classicFarmsPlaced < 1) {
			result.add(0, singleRigid(CLASSIC_FARM_ID));
		} else if (shopsPlaced < 1) {
			result.add(0, singleRigid(SHOP_ID));
		} else {
			// Priority wave 2: All 4 Vietnamese craft houses
			boolean injected = false;
			for (int i = 0; i < 4; i++) {
				if (craftCounts[i] < 1) {
					result.add(0, singleRigid(craftOrder[i]));
					injected = true;
					break;
				}
			}
			// Priority wave 3: Additional diverse farms (spice garden, melon/pumpkin/sugarcane) & tea stalls
			if (!injected) {
				if (spiceGardensPlaced < 1) {
					result.add(0, singleRigid(SPICE_GARDEN_ID));
				} else if (melonFarmsPlaced < 1) {
					result.add(0, singleRigid(MELON_FARM_ID));
				} else if (stallsPlaced < targetStalls) {
					result.add(Math.min(1, result.size()), singleRigid(STALL_ID));
				} else if (riceFarmsPlaced < 2) {
					result.add(Math.min(2, result.size()), singleRigid(RICE_FARM_ID));
				} else if (classicFarmsPlaced < 2) {
					result.add(Math.min(2, result.size()), singleRigid(CLASSIC_FARM_ID));
				} else if (craftCounts[0] < 2) {
					// Add a second residential craft house so bigger villages stay densely populated
					result.add(Math.min(2, result.size()), singleRigid(craftOrder[0]));
				}
			}
		}

		return result;
	}

	private static int countOf(String id, int spice, int tofu, int orchard, int fishSauce) {
		if (id.equals(SPICE_SHOP_ID)) return spice;
		if (id.equals(TOFU_WORKSHOP_ID)) return tofu;
		if (id.equals(ORCHARD_HOUSE_ID)) return orchard;
		return fishSauce;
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
