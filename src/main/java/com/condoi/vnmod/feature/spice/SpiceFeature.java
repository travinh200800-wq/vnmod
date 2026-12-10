package com.condoi.vnmod.feature.spice;

import com.condoi.vnmod.core.ModFeature;
import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.VnModLootModifiers;
import com.condoi.vnmod.core.block.LimeTreeBlock;
import com.condoi.vnmod.core.block.PepperCropBlock;
import com.condoi.vnmod.core.block.ShallotCropBlock;
import com.condoi.vnmod.core.block.VnCropBlock;
import com.condoi.vnmod.feature.spice.block.CookingPotBlock;
import com.condoi.vnmod.feature.spice.block.CuttingBoardBlock;
import com.condoi.vnmod.feature.spice.block.FryingPanBlock;
import com.condoi.vnmod.feature.spice.block.KitchenJarBlock;
import com.condoi.vnmod.feature.spice.block.SqueezeBottleBlock;
import com.condoi.vnmod.feature.spice.block.RiceCropBlock;
import com.condoi.vnmod.feature.spice.block.FishSauceBottleBlock;
import com.condoi.vnmod.feature.spice.block.FishSauceJarBlock;
import com.condoi.vnmod.feature.spice.block.TofuPressBlock;
import com.condoi.vnmod.feature.spice.block.WoodEarMushroomBlock;
import com.condoi.vnmod.feature.spice.block.CharcoalGrillBlock;
import com.condoi.vnmod.feature.spice.block.SteamerBlock;
import com.condoi.vnmod.feature.spice.block.RicePaperRackBlock;
import com.condoi.vnmod.feature.spice.block.PlasticPlateBlock;
import com.condoi.vnmod.feature.spice.block.MeatloafBowlBlock;
import com.condoi.vnmod.feature.spice.block.MangoLogBlock;
import com.condoi.vnmod.feature.spice.block.MangoLeavesBlock;
import com.condoi.vnmod.feature.spice.block.MangoFruitBlock;
import com.condoi.vnmod.feature.spice.block.BananaBunchBlock;
import com.condoi.vnmod.feature.spice.block.BananaLeavesBlock;
import com.condoi.vnmod.feature.spice.block.BananaSaplingBlock;
import com.condoi.vnmod.feature.spice.block.BananaTrunkBlock;
import com.condoi.vnmod.feature.spice.block.BanhChungBlock;
import com.condoi.vnmod.feature.spice.block.BanhChungMoldBlock;
import com.condoi.vnmod.feature.spice.block.BanhTetBlock;
import com.condoi.vnmod.feature.spice.block.BanhTetMatBlock;
import com.condoi.vnmod.feature.spice.block.BanhTetPotBlock;
import com.condoi.vnmod.feature.spice.block.PandanPlantBlock;
import com.condoi.vnmod.feature.spice.blockentity.BanhTetMatBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.BanhTetPotBlockEntity;
import com.condoi.vnmod.feature.spice.block.CoconutFruitBlock;
import com.condoi.vnmod.feature.spice.block.CoconutGraterBlock;
import com.condoi.vnmod.feature.spice.block.CoconutLeavesBlock;
import com.condoi.vnmod.feature.spice.block.CoconutLogBlock;
import com.condoi.vnmod.feature.spice.block.CoconutMilkPressBlock;
import com.condoi.vnmod.feature.spice.block.CoconutSaplingBlock;
import com.condoi.vnmod.feature.spice.blockentity.CoconutGraterBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.CoconutMilkPressBlockEntity;
import com.condoi.vnmod.feature.spice.block.DongLeafPlantBlock;
import com.condoi.vnmod.feature.spice.block.MangoSaplingBlock;
import com.condoi.vnmod.feature.spice.block.SmokingRackBlock;
import com.condoi.vnmod.feature.spice.blockentity.SmokingRackBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.MangoFruitBlockEntity;
import com.condoi.vnmod.feature.spice.item.MangoPickerItem;
import com.condoi.vnmod.feature.spice.item.PeelerKnifeItem;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import com.condoi.vnmod.feature.spice.block.RiceMortarBlock;
import com.condoi.vnmod.feature.spice.block.GrindingMillBlock;
import com.condoi.vnmod.feature.spice.block.RiceSackBlock;
import com.condoi.vnmod.feature.spice.blockentity.FishSauceBottleBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.FishSauceJarBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.TofuPressBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.CharcoalGrillBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.SteamerBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.RicePaperRackBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.RiceMortarBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.GrindingMillBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.RiceSackBlockEntity;
import com.condoi.vnmod.feature.spice.item.RiceSackItem;
import com.condoi.vnmod.feature.spice.entity.ShrimpEntity;
import com.condoi.vnmod.feature.spice.entity.WaterBuffaloEntity;
import com.condoi.vnmod.feature.spice.item.FishSauceBottleItem;
import com.condoi.vnmod.feature.spice.item.RoastedRiceItem;
import com.condoi.vnmod.feature.spice.item.TofuItem;
import com.condoi.vnmod.feature.spice.item.ComTamPlateItem;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.GlassLiquid;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import com.condoi.vnmod.feature.spice.block.FirewoodPileBlock;
import com.condoi.vnmod.feature.spice.blockentity.CookingPotBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.CuttingBoardBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.FryingPanBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.KitchenJarBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.SqueezeBottleBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.MeatloafBowlBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.FirewoodPileBlockEntity;
import com.condoi.vnmod.feature.spice.item.CookingPotItem;
import com.condoi.vnmod.feature.spice.item.BastingBrushItem;
import com.condoi.vnmod.feature.spice.item.KitchenJarItem;
import com.condoi.vnmod.feature.spice.item.SqueezeBottleItem;
import com.condoi.vnmod.feature.spice.item.BoiledPeanutItem;
import com.condoi.vnmod.feature.spice.item.KitchenKnifeItem;
import com.condoi.vnmod.feature.spice.item.RiceSeedItem;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Vietnamese plants, herbs & spices feature module (Thực Vật & Gia Vị):
 * Chili, Shallot/Scallion, Garlic, Ginger, Lemongrass, Galangal, Turmeric, Chives,
 * Lime Tree (with seeds, sapling, fruit, and shearable lime leaves),
 * and 3 Pepper varieties (Green, Black, Seasoned Mixed).
 */
public final class SpiceFeature implements ModFeature {
	public static final SpiceFeature INSTANCE = new SpiceFeature();
	private static final VoxelShape[] BEAN_SHAPES = shapes(3, 6, 9, 12, 14);

	private static final VoxelShape[] CHILI_SHAPES = shapes(4.5, 8.5, 12.5, 14.0, 15.0);
	private static final VoxelShape[] SHALLOT_SHAPES = shapes(4.5, 7.5, 10.5, 13.0, 15.0);
	private static final VoxelShape[] GARLIC_SHAPES = shapes(4.2, 7.5, 10.5, 13.0, 15.0);
	private static final VoxelShape[] GINGER_SHAPES = shapes(4.5, 8.0, 11.5, 14.0, 15.5);
	private static final VoxelShape[] LEMONGRASS_SHAPES = shapes(4.5, 7.5, 10.5, 13.5, 15.0);
	private static final VoxelShape[] GALANGAL_SHAPES = shapes(4.5, 8.0, 11.5, 14.0, 15.5);
	private static final VoxelShape[] TURMERIC_SHAPES = shapes(4.2, 7.5, 10.5, 13.0, 14.5);
	private static final VoxelShape[] CHIVES_SHAPES = shapes(4.0, 6.5, 9.5, 12.0, 14.0);
	private static final VoxelShape[] PEPPER_SHAPES = shapes(8.0, 12.0, 16.0, 16.0, 16.0);
	private static final VoxelShape[] PINK_PEPPER_SHAPES = shapes(5.5, 10.0, 14.0, 16.0, 16.0);
	private static final VoxelShape[] SWEET_POTATO_SHAPES = shapes(4.0, 6.0, 8.0, 9.5, 11.0);
	private static final VoxelShape[] CORN_SHAPES = shapes(5, 11, 16, 16, 16);

	private static final VoxelShape[] LIME_TREE_SHAPES = new VoxelShape[]{
			Block.box(5.0, 0.0, 5.0, 11.0, 5.5, 11.0),
			Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0),
			Block.box(1.0, 0.0, 1.0, 15.0, 24.0, 15.0),
			Block.box(1.0, 0.0, 1.0, 15.0, 24.0, 15.0),
			Block.box(1.0, 0.0, 1.0, 15.0, 24.0, 15.0)
	};

	// Chili (Ớt)
	public static Block CHILI_CROP;
	public static Item CHILI_SEEDS;
	public static Item CHILI_PEPPER;
	public static Item DRIED_CHILI;
	public static Item CHILI_POWDER;
	public static Item GROUND_CHILI;
	public static Block CUCUMBER_CROP;
	public static Item CUCUMBER_SEEDS;
	public static Item CUCUMBER;
	public static Item SLICED_CUCUMBER;
	public static Block TOMATO_CROP;
	public static Item TOMATO_SEEDS;
	public static Item TOMATO;
	public static Item SLICED_TOMATO;

	// Shallot & Scallion (Hành tím & Hành lá)
	public static Block SHALLOT_CROP;
	public static Item SHALLOT;
	public static Item SCALLION;
	public static Item CHOPPED_SCALLION;

	// Garlic (Tỏi)
	public static Block GARLIC_CROP;
	public static Item GARLIC;
	public static Item GARLIC_CLOVE;
	public static Item MINCED_GARLIC;

	// Ginger (Gừng)
	public static Block GINGER_CROP;
	public static Item GINGER;

	// Lemongrass (Sả)
	public static Block LEMONGRASS_CROP;
	public static Item LEMONGRASS;
	public static Item LEMONGRASS_LEAF;

	// Galangal (Riềng)
	public static Block GALANGAL_CROP;
	public static Item GALANGAL;

	// Turmeric (Nghệ)
	public static Block TURMERIC_CROP;
	public static Item TURMERIC;

	// Garlic Chives (Hẹ)
	public static Block CHIVES_CROP;
	public static Item CHIVES;

	// Lime Tree (Cây Chanh)
	public static Block LIME_TREE;
	public static Item LIME_SEEDS;
	public static Item LIME_SAPLING;
	public static Item LIME;
	public static Item LIME_LEAF;

	// Unified Pepper Vine (Cây Hồ Tiêu: non = tiêu xanh, chín đỏ = tiêu đỏ, già = tiêu đen)
	public static Block PEPPER_CROP;
	public static Item PEPPER_SEEDS;
	public static Item GREEN_PEPPERCORN;
	public static Item RED_PEPPERCORN;
	public static Item BLACK_PEPPER;

	// Pink Pepper Shrub (Cây Tiêu Hồng - giống ngoại lệ riêng biệt)
	public static Block PINK_PEPPER_CROP;
	public static Item PINK_PEPPERCORN;

	// 4 Sweet Potato Varieties + Shared Rau Lang (Khoai Lang Vàng, Tím, Trắng, Mật & Rau Lang)
	public static Block YELLOW_SWEET_POTATO_CROP;
	public static Item YELLOW_SWEET_POTATO;
	public static Block PURPLE_SWEET_POTATO_CROP;
	public static Item PURPLE_SWEET_POTATO;
	public static Block WHITE_SWEET_POTATO_CROP;
	public static Item WHITE_SWEET_POTATO;
	public static Block HONEY_SWEET_POTATO_CROP;
	public static Item HONEY_SWEET_POTATO;
	public static Item SWEET_POTATO_LEAVES;
	public static Item ROASTED_YELLOW_SWEET_POTATO;
	public static Item ROASTED_PURPLE_SWEET_POTATO;
	public static Item ROASTED_WHITE_SWEET_POTATO;
	public static Item ROASTED_HONEY_SWEET_POTATO;
	public static Item BURNT_SWEET_POTATO;
	public static Item BOILED_YELLOW_SWEET_POTATO;
	public static Item BOILED_PURPLE_SWEET_POTATO;
	public static Item BOILED_WHITE_SWEET_POTATO;
	public static Item BOILED_HONEY_SWEET_POTATO;

	// Vietnamese Corn / Maize (Cây Bắp / Ngô: Sống, Luộc, Nướng, Khét)
	public static Block CORN_CROP;
	public static Item CORN_SEEDS;
	public static Item CORN;
	public static Item BOILED_CORN;
	public static Item ROASTED_CORN;
	public static Item SCALLION_OIL_ROASTED_CORN;
	public static Item BURNT_CORN;

	// Vietnamese Wetland Paddy Rice (Cây Lúa Nước)
	public static Block RICE_CROP;
	public static Item RICE_SEEDS;
	public static Item RICE_PANICLE;
	public static Item BROWN_RICE;
	public static Item WHITE_RICE;
	public static Block GLUTINOUS_RICE_CROP;
	public static Item GLUTINOUS_RICE_SEEDS;
	public static Item GLUTINOUS_RICE_PANICLE;
	public static Item GLUTINOUS_RICE;
	public static Item BROKEN_RICE;
	public static Item COOKED_BROKEN_RICE;
	public static Item ROASTED_RICE;
	public static Item ROASTED_RICE_POWDER;
	public static Item GROUND_PEPPER;
	public static Block SALT_ORE;
	public static Item SALT_ORE_ITEM;
	public static Block DEEPSLATE_SALT_ORE;
	public static Item DEEPSLATE_SALT_ORE_ITEM;
	public static Item RAW_SALT;
	public static Item COARSE_SALT;
	public static Item SALT;
	public static Block FISH_SAUCE_JAR;
	public static Item FISH_SAUCE_JAR_ITEM;
	public static BlockEntityType<FishSauceJarBlockEntity> FISH_SAUCE_JAR_BE;
	public static Block FISH_SAUCE_BOTTLE_BLOCK;
	public static BlockEntityType<FishSauceBottleBlockEntity> FISH_SAUCE_BOTTLE_BE;
	public static Item FISH_SAUCE_BOTTLE;
	public static EntityType<ShrimpEntity> SHRIMP_ENTITY;
	public static Item RAW_SHRIMP;
	public static Item BOILED_SHRIMP;
	public static Item DRIED_SHRIMP;
	public static Item RAW_MSG;
	public static Item MSG;
	public static Item CHILI_SALT;
	public static Item RAW_SHRIMP_CHILI_SALT;
	public static Item SHRIMP_CHILI_SALT;
	public static Item SHRIMP_SPAWN_EGG;
	public static EntityType<WaterBuffaloEntity> WATER_BUFFALO_ENTITY;
	public static Item WATER_BUFFALO_SPAWN_EGG;
	public static Item RAW_BUFFALO_MEAT;
	public static Item COOKED_BUFFALO_MEAT;
	public static Item BUFFALO_HIDE;
	public static Item MARINATED_BUFFALO_MEAT;
	public static Item SMOKED_BUFFALO_JERKY;

	// Vietnamese Beans (Đậu Nành, Đậu Phộng, Đậu Xanh, Đậu Đen, Đậu Đỏ)
	public static Block SOYBEAN_CROP;
	public static Item SOYBEAN;
	public static Block PEANUT_CROP;
	public static Item PEANUT;
	public static Item PEANUT_KERNEL;
	public static Item BOILED_PEANUT;
	public static Item BOILED_PEANUT_KERNEL;
	public static Block MUNG_BEAN_CROP;
	public static Item MUNG_BEAN;
	public static Block BLACK_BEAN_CROP;
	public static Item BLACK_BEAN;
	public static Block RED_BEAN_CROP;
	public static Item RED_BEAN;
	public static Item ROASTED_PEANUT;
	public static Item GROUND_SOYBEAN;
	public static Item TOFU;
	public static Block WOOD_EAR_MUSHROOM_CROP;
	public static Item WOOD_EAR_MUSHROOM;
	public static Item DRIED_WOOD_EAR_MUSHROOM;
	public static Item SLICED_WOOD_EAR_MUSHROOM;

	// Arrowroot & Vietnamese Glass Noodles (Dong Riềng & Miến Dong)
	public static Block ARROWROOT_CROP;
	public static Item ARROWROOT;
	public static Item ARROWROOT_STARCH;
	public static Item GLASS_NOODLES;
	public static Item COOKED_GLASS_NOODLES;
	public static Item CHOPPED_GLASS_NOODLES;

	// Sườn Heo & Chả Trứng (Cơm Tấm Sườn Bì Chả)
	public static Item PORK_RIBS;
	public static Item GRILLED_PORK_RIBS;
	public static Item RAW_EGG_MEATLOAF;
	public static Item STEAMED_EGG_MEATLOAF;
	public static Block CHARCOAL_GRILL;
	public static Item CHARCOAL_GRILL_ITEM;
	public static BlockEntityType<CharcoalGrillBlockEntity> CHARCOAL_GRILL_BE;
	public static Block STEAMER;
	public static Item STEAMER_ITEM;
	public static Item STEAMER_CLOTH;
	public static BlockEntityType<SteamerBlockEntity> STEAMER_BE;

	// Bánh Tráng (Rice Paper) & Dĩa Nhựa Cơm Tấm Sườn Bì Chả
	public static Item RICE_FLOUR;
	public static Item WET_RICE_PAPER;
	public static Item RICE_PAPER;
	public static Block RICE_PAPER_RACK;
	public static Item RICE_PAPER_RACK_ITEM;
	public static BlockEntityType<RicePaperRackBlockEntity> RICE_PAPER_RACK_BE;
	public static Block PLASTIC_PLATE;
	public static Item PLASTIC_PLATE_ITEM;
	public static Block MEATLOAF_BOWL;
	public static Item MEATLOAF_BOWL_ITEM;
	public static BlockEntityType<MeatloafBowlBlockEntity> MEATLOAF_BOWL_BE;
	// Mango Tree, Wood Set & Picker (Cây Xoài, Bộ Gỗ Xoài & Cây Hái Xoài)
	public static Block MANGO_LOG;
	public static Item MANGO_LOG_ITEM;
	public static Block STRIPPED_MANGO_LOG;
	public static Item STRIPPED_MANGO_LOG_ITEM;
	public static Block MANGO_PLANKS;
	public static Item MANGO_PLANKS_ITEM;
	public static Block MANGO_SLAB;
	public static Item MANGO_SLAB_ITEM;
	public static Block MANGO_STAIRS;
	public static Item MANGO_STAIRS_ITEM;
	public static Block MANGO_FENCE;
	public static Item MANGO_FENCE_ITEM;
	public static Block MANGO_FENCE_GATE;
	public static Item MANGO_FENCE_GATE_ITEM;
	public static Block MANGO_DOOR;
	public static Item MANGO_DOOR_ITEM;
	public static Block MANGO_TRAPDOOR;
	public static Item MANGO_TRAPDOOR_ITEM;
	public static Block MANGO_LEAVES;
	public static Item MANGO_LEAVES_ITEM;
	public static Block MANGO_SAPLING;
	public static Item MANGO_SAPLING_ITEM;
	public static Block MANGO_FRUIT;
	public static BlockEntityType<MangoFruitBlockEntity> MANGO_FRUIT_BE;
	// Dong Leaf (Cây Lá Dong) & Tall Banana Tree (Cây Chuối Cao)
	public static Block DONG_LEAF_PLANT;
	public static Item DONG_LEAF_PLANT_ITEM;
	public static Item DONG_LEAF;
	public static Block BANANA_TRUNK;
	public static Item BANANA_TRUNK_ITEM;
	public static Block BANANA_LEAVES;
	public static Item BANANA_LEAVES_ITEM;
	public static Block BANANA_SAPLING;
	public static Item BANANA_SAPLING_ITEM;
	public static Block BANANA_BUNCH;
	public static Item BANANA_BUNCH_ITEM;
	public static Item BANANA_LEAF;
	public static Item BANANA_HAND;
	public static Item BANANA;

	// Coconut Tree, 3D Crown, Fruit, Halved Coconut, Coconut Milk Tools & Coconut Leaf Building Set
	public static Block COCONUT_LOG;
	public static Item COCONUT_LOG_ITEM;
	public static Block STRIPPED_COCONUT_LOG;
	public static Item STRIPPED_COCONUT_LOG_ITEM;
	public static Block COCONUT_PLANKS;
	public static Item COCONUT_PLANKS_ITEM;
	public static Block COCONUT_SLAB;
	public static Item COCONUT_SLAB_ITEM;
	public static Block COCONUT_STAIRS;
	public static Item COCONUT_STAIRS_ITEM;
	public static Block COCONUT_FENCE;
	public static Item COCONUT_FENCE_ITEM;
	public static Block COCONUT_FENCE_GATE;
	public static Item COCONUT_FENCE_GATE_ITEM;
	public static Block COCONUT_DOOR;
	public static Item COCONUT_DOOR_ITEM;
	public static Block COCONUT_TRAPDOOR;
	public static Item COCONUT_TRAPDOOR_ITEM;
	public static Block COCONUT_LEAVES;
	public static Item COCONUT_LEAVES_ITEM;
	public static Block COCONUT_SAPLING;
	public static Item COCONUT_SAPLING_ITEM;
	public static Block COCONUT_FRUIT;
	public static Item COCONUT_LEAF;
	public static Item GREEN_COCONUT;
	public static Item MEDIUM_COCONUT;
	public static Item COCONUT;
	public static Item HALVED_COCONUT;
	public static Item COCONUT_SHELL;
	public static Item GRATED_COCONUT;
	public static Item COCONUT_PULP;
	public static Block COCONUT_LEAF_BLOCK;
	public static Item COCONUT_LEAF_BLOCK_ITEM;
	public static Block COCONUT_LEAF_SLAB;
	public static Item COCONUT_LEAF_SLAB_ITEM;
	public static Block COCONUT_LEAF_STAIRS;
	public static Item COCONUT_LEAF_STAIRS_ITEM;
	public static Block COCONUT_LEAF_FENCE;
	public static Item COCONUT_LEAF_FENCE_ITEM;
	public static Block COCONUT_LEAF_FENCE_GATE;
	public static Item COCONUT_LEAF_FENCE_GATE_ITEM;
	public static Block COCONUT_LEAF_DOOR;
	public static Item COCONUT_LEAF_DOOR_ITEM;
	public static Block COCONUT_LEAF_TRAPDOOR;
	public static Item COCONUT_LEAF_TRAPDOOR_ITEM;
	public static Block COCONUT_GRATER;
	public static Item COCONUT_GRATER_ITEM;
	public static BlockEntityType<CoconutGraterBlockEntity> COCONUT_GRATER_BE;
	public static Block COCONUT_MILK_PRESS;
	public static Item COCONUT_MILK_PRESS_ITEM;
	public static BlockEntityType<CoconutMilkPressBlockEntity> COCONUT_MILK_PRESS_BE;

	// Cây Lá Dứa 3D & Bộ Nấu Bánh Tét (Chiếu Gói Bánh Tét & Nồi To Đế Dày)
	public static Block PANDAN_PLANT;
	public static Item PANDAN_PLANT_ITEM;
	public static Item PANDAN_SHOOT;
	public static Item PANDAN_LEAF;
	public static Block BANH_TET_MAT;
	public static Item BANH_TET_MAT_ITEM;
	public static BlockEntityType<BanhTetMatBlockEntity> BANH_TET_MAT_BE;
	public static Block BANH_TET_POT;
	public static Item BANH_TET_POT_ITEM;
	public static BlockEntityType<BanhTetPotBlockEntity> BANH_TET_POT_BE;
	public static Item RAW_BANH_TET;
	public static Block BANH_TET_BLOCK;
	public static Item BANH_TET;
	public static Item BANH_TET_SLICE;
	public static Block BANH_CHUNG_MOLD;
	public static Item BANH_CHUNG_MOLD_ITEM;
	public static Item RAW_BANH_CHUNG;
	public static Block BANH_CHUNG_BLOCK;
	public static Item BANH_CHUNG;
	public static Item BANH_CHUNG_PIECE;
	// Dedicated Smoking Rack (Giàn Gác Bếp / Hun Khói)
	public static Block SMOKING_RACK;
	public static Item SMOKING_RACK_ITEM;
	public static BlockEntityType<SmokingRackBlockEntity> SMOKING_RACK_BE;
	public static Item GREEN_MANGO;
	public static Item RIPE_MANGO;
	public static Item MANGO_PICKER;
	public static Item PEELER_KNIFE;
	public static Item PEELED_GREEN_MANGO;
	public static Item PEELED_RIPE_MANGO;
	public static Item SLICED_GREEN_MANGO;
	public static Item SLICED_RIPE_MANGO;
	public static Item SHREDDED_GREEN_MANGO;
	public static Item SHREDDED_RIPE_MANGO;
	public static Item COM_TAM_SUON_BI_CHA;
	public static Block TOFU_PRESS;
	public static Item TOFU_PRESS_ITEM;
	public static BlockEntityType<TofuPressBlockEntity> TOFU_PRESS_BE;
	public static Block GRINDING_MILL;
	public static Item GRINDING_MILL_ITEM;
	public static BlockEntityType<GrindingMillBlockEntity> GRINDING_MILL_BE;
	public static Block RICE_MORTAR;
	public static Item RICE_MORTAR_ITEM;
	public static BlockEntityType<RiceMortarBlockEntity> RICE_MORTAR_BE;
	public static Item WOODEN_PESTLE;
	public static Block RICE_SACK;
	public static Item RICE_SACK_ITEM;
	public static BlockEntityType<RiceSackBlockEntity> RICE_SACK_BE;

	// Vietnamese Pork Cuts & Rendered Lard Cracklings (Thịt Nạc, Mỡ Heo, Da Heo, Tóp Mỡ)
	public static Item LEAN_PORK;
	public static Item MINCED_PORK;
	public static Item COOKED_LEAN_PORK;
	public static Item PORK_FAT;
	public static Item PORK_SKIN;
	public static Item BOILED_PORK_SKIN;
	public static Item SHREDDED_PORK_SKIN;
	public static Item BI_HEO;
	public static Item PORK_CRACKLINGS;

	// Firewood & Ember Roasting Pile (Đống Củi / Bếp Than Vùi Khoai)
	public static Block FIREWOOD_PILE;
	public static BlockEntityType<FirewoodPileBlockEntity> FIREWOOD_PILE_BE;

	// Kitchen Cookware & Cutting Boards (Nồi Luộc, Thớt Gỗ, Thớt Gỗ Tròn & Thớt Nhựa)
	public static Block COOKING_POT;
	public static Item COOKING_POT_ITEM;
	public static BlockEntityType<CookingPotBlockEntity> COOKING_POT_BE;
	public static Block FRYING_PAN;
	public static Item FRYING_PAN_ITEM;
	public static BlockEntityType<FryingPanBlockEntity> FRYING_PAN_BE;
	public static BlockEntityType<CuttingBoardBlockEntity> CUTTING_BOARD_BE;
	public static Block GLASS_JAR;
	public static Item GLASS_JAR_ITEM;
	public static Item BASTING_BRUSH;
	public static BlockEntityType<KitchenJarBlockEntity> KITCHEN_JAR_BE;
	public static Block SQUEEZE_BOTTLE;
	public static Item SQUEEZE_BOTTLE_ITEM;
	public static BlockEntityType<SqueezeBottleBlockEntity> SQUEEZE_BOTTLE_BE;
	public static Block WOODEN_CUTTING_BOARD;
	public static Item WOODEN_CUTTING_BOARD_ITEM;
	public static Block ROUND_WOODEN_CUTTING_BOARD;
	public static Item ROUND_WOODEN_CUTTING_BOARD_ITEM;
	public static Block PLASTIC_CUTTING_BOARD;
	public static Item PLASTIC_CUTTING_BOARD_ITEM;
	public static Item SMALL_KITCHEN_KNIFE;
	public static Item SLICING_KNIFE;
	public static Item CLEAVER_KNIFE;


	private SpiceFeature() {
	}

	private static VoxelShape[] shapes(double h0, double h1, double h2, double h3, double h4) {
		return new VoxelShape[]{
				Block.box(5.0, 0.0, 5.0, 11.0, h0, 11.0),
				Block.box(3.5, 0.0, 3.5, 12.5, h1, 12.5),
				Block.box(2.0, 0.0, 2.0, 14.0, h2, 14.0),
				Block.box(1.5, 0.0, 1.5, 14.5, h3, 14.5),
				Block.box(1.0, 0.0, 1.0, 15.0, h4, 15.0)
		};
	}

	@Override
	public String id() {
		return "spice";
	}

	@Override
	public void register() {
		// 1. Chili (Ớt)
		CHILI_CROP = ModRegistry.registerBlock("chili_crop",
				props -> new VnCropBlock(props, () -> CHILI_SEEDS, () -> CHILI_PEPPER, CHILI_SHAPES), cropProperties());
		CHILI_SEEDS = registerSeed("chili_seeds", CHILI_CROP, 0.04f);
		CHILI_PEPPER = registerFood("chili_pepper", 2, 0.3f, true);
		DRIED_CHILI = registerFood("dried_chili", 1, 0.2f, true);
		CHILI_POWDER = ModRegistry.registerItem("chili_powder", Item::new);
		GROUND_CHILI = ModRegistry.registerItem("ground_chili", Item::new);

		// Cucumber (Dưa Leo) & Tomato (Cà Chua)
		CUCUMBER_CROP = ModRegistry.registerBlock("cucumber_crop",
				props -> new VnCropBlock(props, () -> CUCUMBER_SEEDS, () -> CUCUMBER, CHILI_SHAPES), cropProperties());
		CUCUMBER_SEEDS = registerSeed("cucumber_seeds", CUCUMBER_CROP, 0.04f);
		CUCUMBER = registerFood("cucumber", 2, 0.3f, false);
		SLICED_CUCUMBER = registerFood("sliced_cucumber", 1, 0.2f, false);

		TOMATO_CROP = ModRegistry.registerBlock("tomato_crop",
				props -> new VnCropBlock(props, () -> TOMATO_SEEDS, () -> TOMATO, CHILI_SHAPES), cropProperties());
		TOMATO_SEEDS = registerSeed("tomato_seeds", TOMATO_CROP, 0.04f);
		TOMATO = registerFood("tomato", 2, 0.3f, false);
		SLICED_TOMATO = registerFood("sliced_tomato", 1, 0.2f, false);

		// 2. Shallot & Scallion (Hành tím & Hành lá - thu được cả củ hành lẫn bó hành lá!)
		SHALLOT_CROP = ModRegistry.registerBlock("shallot_crop",
				props -> new ShallotCropBlock(props, () -> SHALLOT, () -> SCALLION, () -> SHALLOT, SHALLOT_SHAPES), cropProperties());
		SHALLOT = registerPlantableFood("shallot", SHALLOT_CROP, 2, 0.3f, 0.03f);
		SCALLION = registerPlantableFood("scallion", SHALLOT_CROP, 1, 0.2f, 0.03f);
		CHOPPED_SCALLION = registerFood("chopped_scallion", 1, 0.25f, false);

		// 3. Garlic (Tỏi)
		GARLIC_CROP = ModRegistry.registerBlock("garlic_crop",
				props -> new VnCropBlock(props, () -> GARLIC_CLOVE, () -> GARLIC, GARLIC_SHAPES), cropProperties());
		GARLIC = registerFood("garlic", 2, 0.3f, false);
		GARLIC_CLOVE = registerPlantableFood("garlic_clove", GARLIC_CROP, 1, 0.2f, 0.03f);
		MINCED_GARLIC = registerFood("minced_garlic", 1, 0.2f, false);

		// 4. Ginger (Gừng)
		GINGER_CROP = ModRegistry.registerBlock("ginger_crop",
				props -> new VnCropBlock(props, () -> GINGER, () -> GINGER, GINGER_SHAPES), cropProperties());
		GINGER = registerPlantableFood("ginger", GINGER_CROP, 2, 0.3f, 0.03f);

		// 5. Lemongrass (Sả)
		LEMONGRASS_CROP = ModRegistry.registerBlock("lemongrass_crop",
				props -> new ShallotCropBlock(props, () -> LEMONGRASS, () -> LEMONGRASS, () -> LEMONGRASS_LEAF, LEMONGRASS_SHAPES), cropProperties());
		LEMONGRASS = registerPlantableFood("lemongrass", LEMONGRASS_CROP, 1, 0.2f, 0.03f);
		LEMONGRASS_LEAF = registerFood("lemongrass_leaf", 1, 0.15f, false);

		// 6. Galangal (Riềng)
		GALANGAL_CROP = ModRegistry.registerBlock("galangal_crop",
				props -> new VnCropBlock(props, () -> GALANGAL, () -> GALANGAL, GALANGAL_SHAPES), cropProperties());
		GALANGAL = registerPlantableFood("galangal", GALANGAL_CROP, 2, 0.3f, 0.03f);

		// 7. Turmeric (Nghệ)
		TURMERIC_CROP = ModRegistry.registerBlock("turmeric_crop",
				props -> new VnCropBlock(props, () -> TURMERIC, () -> TURMERIC, TURMERIC_SHAPES), cropProperties());
		TURMERIC = registerPlantableFood("turmeric", TURMERIC_CROP, 2, 0.3f, 0.03f);

		// 8. Chives (Hẹ)
		CHIVES_CROP = ModRegistry.registerBlock("chives_crop",
				props -> new VnCropBlock(props, () -> CHIVES, () -> CHIVES, CHIVES_SHAPES), cropProperties());
		CHIVES = registerPlantableFood("chives", CHIVES_CROP, 1, 0.2f, 0.03f);

		// 9. Lime Tree (Cây Chanh - trồng từ hạt giống hoặc cây giống, cắt kéo lấy lá chanh)
		LIME_TREE = ModRegistry.registerBlock("lime_tree",
				props -> new LimeTreeBlock(props, () -> LIME_SEEDS, () -> LIME, () -> LIME_LEAF, LIME_TREE_SHAPES), treeProperties());
		LIME_SEEDS = registerSeed("lime_seeds", LIME_TREE, 0.03f);
		LIME_SAPLING = ModRegistry.registerBlockItem("lime_sapling", LIME_TREE, ModRegistry.compostableLow(new Item.Properties()));
		ModRegistry.registerCompostable(LIME_SAPLING, 0.3f);
		LIME = registerFood("lime", 2, 0.3f, true);
		LIME_LEAF = registerFood("lime_leaf", 1, 0.15f, false);

		// 10. Unified Pepper Vine (Cây Hồ Tiêu: age 4 = Tiêu Xanh, age 5 = Tiêu Đỏ [chín], age 6 = Tiêu Đen [chín quá])
		PEPPER_CROP = ModRegistry.registerBlock("pepper_crop",
				props -> new PepperCropBlock(
						props,
						() -> PEPPER_SEEDS,
						() -> GREEN_PEPPERCORN,
						() -> RED_PEPPERCORN,
						() -> BLACK_PEPPER,
						PEPPER_SHAPES
				), cropProperties());
		PEPPER_SEEDS = registerSeed("pepper_seeds", PEPPER_CROP, 0.035f);
		GREEN_PEPPERCORN = registerPlantableFood("green_peppercorn", PEPPER_CROP, 1, 0.2f, 0.03f);
		RED_PEPPERCORN = registerPlantableFood("red_peppercorn", PEPPER_CROP, 1, 0.2f, 0.03f);
		BLACK_PEPPER = registerFood("black_pepper", 1, 0.2f, false);

		// 11. Pink Pepper Shrub (Cây Tiêu Hồng - giống cây bụi quả hồng riêng biệt)
		PINK_PEPPER_CROP = ModRegistry.registerBlock("pink_pepper_crop",
				props -> new VnCropBlock(props, () -> PINK_PEPPERCORN, () -> PINK_PEPPERCORN, PINK_PEPPER_SHAPES), cropProperties());
		PINK_PEPPERCORN = registerPlantableFood("pink_peppercorn", PINK_PEPPER_CROP, 1, 0.2f, 0.03f);

		// 12. Sweet Potatoes (Khoai Lang Vàng, Tím, Trắng, Mật — trồng trực tiếp từ củ, hái kèm Rau Lang!)
		SWEET_POTATO_LEAVES = registerFood("sweet_potato_leaves", 1, 0.2f, false);

		YELLOW_SWEET_POTATO_CROP = ModRegistry.registerBlock("yellow_sweet_potato_crop",
				props -> new ShallotCropBlock(props, () -> YELLOW_SWEET_POTATO, () -> YELLOW_SWEET_POTATO, () -> SWEET_POTATO_LEAVES, SWEET_POTATO_SHAPES), cropProperties());
		YELLOW_SWEET_POTATO = registerPlantableFood("yellow_sweet_potato", YELLOW_SWEET_POTATO_CROP, 6, 0.35f, 0.025f);

		PURPLE_SWEET_POTATO_CROP = ModRegistry.registerBlock("purple_sweet_potato_crop",
				props -> new ShallotCropBlock(props, () -> PURPLE_SWEET_POTATO, () -> PURPLE_SWEET_POTATO, () -> SWEET_POTATO_LEAVES, SWEET_POTATO_SHAPES), cropProperties());
		PURPLE_SWEET_POTATO = registerPlantableFood("purple_sweet_potato", PURPLE_SWEET_POTATO_CROP, 6, 0.35f, 0.025f);

		WHITE_SWEET_POTATO_CROP = ModRegistry.registerBlock("white_sweet_potato_crop",
				props -> new ShallotCropBlock(props, () -> WHITE_SWEET_POTATO, () -> WHITE_SWEET_POTATO, () -> SWEET_POTATO_LEAVES, SWEET_POTATO_SHAPES), cropProperties());
		WHITE_SWEET_POTATO = registerPlantableFood("white_sweet_potato", WHITE_SWEET_POTATO_CROP, 6, 0.35f, 0.025f);

		HONEY_SWEET_POTATO_CROP = ModRegistry.registerBlock("honey_sweet_potato_crop",
				props -> new ShallotCropBlock(props, () -> HONEY_SWEET_POTATO, () -> HONEY_SWEET_POTATO, () -> SWEET_POTATO_LEAVES, SWEET_POTATO_SHAPES), cropProperties());
		HONEY_SWEET_POTATO = registerPlantableFood("honey_sweet_potato", HONEY_SWEET_POTATO_CROP, 7, 0.40f, 0.025f);

		ROASTED_YELLOW_SWEET_POTATO = registerFood("roasted_yellow_sweet_potato", 10, 0.60f, false);
		ROASTED_PURPLE_SWEET_POTATO = registerFood("roasted_purple_sweet_potato", 10, 0.60f, false);
		ROASTED_WHITE_SWEET_POTATO = registerFood("roasted_white_sweet_potato", 9, 0.55f, false);
		ROASTED_HONEY_SWEET_POTATO = registerFood("roasted_honey_sweet_potato", 12, 0.68f, false);
		BURNT_SWEET_POTATO = registerFood("burnt_sweet_potato", 3, 0.15f, true);

		FIREWOOD_PILE = ModRegistry.registerBlock("firewood_pile", FirewoodPileBlock::new, firewoodProperties());
		FIREWOOD_PILE_BE = ModRegistry.registerBlockEntity("firewood_pile", FirewoodPileBlockEntity::new, FIREWOOD_PILE);

		BOILED_YELLOW_SWEET_POTATO = registerFood("boiled_yellow_sweet_potato", 10, 0.62f, false);
		BOILED_PURPLE_SWEET_POTATO = registerFood("boiled_purple_sweet_potato", 10, 0.62f, false);
		BOILED_WHITE_SWEET_POTATO = registerFood("boiled_white_sweet_potato", 9, 0.58f, false);
		BOILED_HONEY_SWEET_POTATO = registerFood("boiled_honey_sweet_potato", 12, 0.70f, false);

		// 15. Corn / Maize (Cây Bắp / Ngô - luộc nồi hoặc nướng bếp củi!)
		CORN_CROP = ModRegistry.registerBlock("corn_crop",
				props -> new VnCropBlock(props, () -> CORN_SEEDS, () -> CORN, CORN_SHAPES), cropProperties());
		CORN_SEEDS = registerSeed("corn_seeds", CORN_CROP, 0.04f);
		CORN = registerFood("corn", 3, 0.25f, false);
		BOILED_CORN = registerFood("boiled_corn", 8, 0.62f, false);
		ROASTED_CORN = registerFood("roasted_corn", 9, 0.65f, false);
		SCALLION_OIL_ROASTED_CORN = registerFood("scallion_oil_roasted_corn", 12, 0.78f, false);
		BURNT_CORN = registerFood("burnt_corn", 2, 0.15f, false);

		// 16. Wetland Paddy Rice (Cây Lúa Nước - trồng trong nước nông trên bùn/đất!)
		VoxelShape[] riceShapes = {
				Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0),
				Block.box(1.5, 0.0, 1.5, 14.5, 16.0, 14.5),
				Block.box(1.5, 0.0, 1.5, 14.5, 16.0, 14.5),
				Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0),
				Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0)
		};
		RICE_CROP = ModRegistry.registerBlock("rice_crop",
				props -> new RiceCropBlock(props, () -> RICE_SEEDS, () -> RICE_PANICLE, riceShapes), cropProperties());
		RICE_SEEDS = ModRegistry.registerCustomBlockItem("rice_seeds", props -> new RiceSeedItem(RICE_CROP, props));
		RICE_PANICLE = ModRegistry.registerItem("rice_panicle", Item::new);
		ModRegistry.registerCompostable(RICE_SEEDS, 0.3f);
		ModRegistry.registerCompostable(RICE_PANICLE, 0.65f);
		BROWN_RICE = ModRegistry.registerItem("brown_rice", Item::new);
		WHITE_RICE = ModRegistry.registerItem("white_rice", Item::new);
		GLUTINOUS_RICE_CROP = ModRegistry.registerBlock("glutinous_rice_crop",
				props -> new RiceCropBlock(props, () -> GLUTINOUS_RICE_SEEDS, () -> GLUTINOUS_RICE_PANICLE, riceShapes), cropProperties());
		GLUTINOUS_RICE_SEEDS = ModRegistry.registerCustomBlockItem("glutinous_rice_seeds", props -> new RiceSeedItem(GLUTINOUS_RICE_CROP, props));
		GLUTINOUS_RICE_PANICLE = ModRegistry.registerItem("glutinous_rice_panicle", Item::new);
		ModRegistry.registerCompostable(GLUTINOUS_RICE_SEEDS, 0.3f);
		ModRegistry.registerCompostable(GLUTINOUS_RICE_PANICLE, 0.65f);
		GLUTINOUS_RICE = ModRegistry.registerItem("glutinous_rice", Item::new);
		BROKEN_RICE = ModRegistry.registerItem("broken_rice", Item::new);
		COOKED_BROKEN_RICE = registerFood("cooked_broken_rice", 5, 0.55f, false);
		ROASTED_RICE = ModRegistry.registerItem("roasted_rice", RoastedRiceItem::new);
		ROASTED_RICE_POWDER = ModRegistry.registerItem("roasted_rice_powder", Item::new);
		GROUND_PEPPER = ModRegistry.registerItem("ground_pepper", Item::new);
		SALT_ORE = ModRegistry.registerBlock("salt_ore", Block::new,
				BlockBehaviour.Properties.of().strength(2.5f, 3.0f).sound(SoundType.STONE).requiresCorrectToolForDrops());
		SALT_ORE_ITEM = ModRegistry.registerBlockItem("salt_ore", SALT_ORE, new Item.Properties());
		DEEPSLATE_SALT_ORE = ModRegistry.registerBlock("deepslate_salt_ore", Block::new,
				BlockBehaviour.Properties.of().strength(3.5f, 3.0f).sound(SoundType.DEEPSLATE).requiresCorrectToolForDrops());
		DEEPSLATE_SALT_ORE_ITEM = ModRegistry.registerBlockItem("deepslate_salt_ore", DEEPSLATE_SALT_ORE, new Item.Properties());
		RAW_SALT = ModRegistry.registerItem("raw_salt", Item::new);
		COARSE_SALT = ModRegistry.registerItem("coarse_salt", Item::new);
		SALT = ModRegistry.registerItem("salt", Item::new);
		FISH_SAUCE_JAR = ModRegistry.registerBlock("fish_sauce_jar", FishSauceJarBlock::new,
				BlockBehaviour.Properties.of().strength(2.0f, 5.0f).sound(SoundType.DECORATED_POT).noOcclusion());
		FISH_SAUCE_JAR_ITEM = ModRegistry.registerBlockItem("fish_sauce_jar", FISH_SAUCE_JAR, new Item.Properties());
		FISH_SAUCE_JAR_BE = ModRegistry.registerBlockEntity("fish_sauce_jar", FishSauceJarBlockEntity::new, FISH_SAUCE_JAR);
		FISH_SAUCE_BOTTLE_BLOCK = ModRegistry.registerBlock("fish_sauce_bottle", FishSauceBottleBlock::new,
				BlockBehaviour.Properties.of().strength(0.3f).sound(SoundType.GLASS).noOcclusion());
		FISH_SAUCE_BOTTLE_BE = ModRegistry.registerBlockEntity("fish_sauce_bottle", FishSauceBottleBlockEntity::new, FISH_SAUCE_BOTTLE_BLOCK);
		FISH_SAUCE_BOTTLE = ModRegistry.registerCustomBlockItem("fish_sauce_bottle", props -> new FishSauceBottleItem(FISH_SAUCE_BOTTLE_BLOCK, props));
		SHRIMP_ENTITY = ModRegistry.registerEntity("shrimp", ShrimpEntity::new, MobCategory.WATER_AMBIENT,
				b -> b.sized(0.45f, 0.3f).clientTrackingRange(4));
		RAW_SHRIMP = registerFood("raw_shrimp", 2, 0.25f, false);
		BOILED_SHRIMP = registerFood("boiled_shrimp", 3, 0.4f, false);
		DRIED_SHRIMP = registerFood("dried_shrimp", 2, 0.35f, false);
		RAW_MSG = ModRegistry.registerItem("raw_msg", Item::new);
		MSG = ModRegistry.registerItem("msg", Item::new);
		CHILI_SALT = ModRegistry.registerItem("chili_salt", Item::new);
		RAW_SHRIMP_CHILI_SALT = ModRegistry.registerItem("raw_shrimp_chili_salt", Item::new);
		SHRIMP_CHILI_SALT = ModRegistry.registerItem("shrimp_chili_salt", Item::new);
		//? if >=1.21.9 {
		SHRIMP_SPAWN_EGG = ModRegistry.registerItem("shrimp_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(SHRIMP_ENTITY)));
		//?} else if >=1.21.4 {
		/*SHRIMP_SPAWN_EGG = ModRegistry.registerItem("shrimp_spawn_egg", props -> new SpawnEggItem(SHRIMP_ENTITY, props));
		*///?} else {
		/*SHRIMP_SPAWN_EGG = ModRegistry.registerItem("shrimp_spawn_egg", props -> new SpawnEggItem(SHRIMP_ENTITY, 0xF08660, 0xFFECD6, props));
		*///?}
		WATER_BUFFALO_ENTITY = ModRegistry.registerEntity("water_buffalo", WaterBuffaloEntity::new, MobCategory.CREATURE,
				b -> b.sized(1.85f, 2.15f).clientTrackingRange(10));
		//? if >=1.21.9 {
		WATER_BUFFALO_SPAWN_EGG = ModRegistry.registerItem("water_buffalo_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(WATER_BUFFALO_ENTITY)));
		//?} else if >=1.21.4 {
		/*WATER_BUFFALO_SPAWN_EGG = ModRegistry.registerItem("water_buffalo_spawn_egg", props -> new SpawnEggItem(WATER_BUFFALO_ENTITY, props));
		*///?} else {
		/*WATER_BUFFALO_SPAWN_EGG = ModRegistry.registerItem("water_buffalo_spawn_egg", props -> new SpawnEggItem(WATER_BUFFALO_ENTITY, 0x40464F, 0xB6AD9B, props));
		*///?}
		RAW_BUFFALO_MEAT = registerFood("raw_buffalo_meat", 3, 0.3f, false);
		COOKED_BUFFALO_MEAT = registerFood("cooked_buffalo_meat", 8, 0.8f, false);
		BUFFALO_HIDE = ModRegistry.registerItem("buffalo_hide", Item::new);
		MARINATED_BUFFALO_MEAT = registerFood("marinated_buffalo_meat", 3, 0.35f, false);
		SMOKED_BUFFALO_JERKY = registerFood("smoked_buffalo_jerky", 10, 1.0f, false);

		// Vietnamese Beans (Đậu Nành, Đậu Phộng, Đậu Xanh, Đậu Đen, Đậu Đỏ)
		SOYBEAN_CROP = ModRegistry.registerBlock("soybean_crop",
				props -> new VnCropBlock(props, () -> SOYBEAN, () -> SOYBEAN, BEAN_SHAPES), cropProperties());
		SOYBEAN = registerPlantableFood("soybean", SOYBEAN_CROP, 2, 0.25f, 0.03f);
		PEANUT_CROP = ModRegistry.registerBlock("peanut_crop",
				props -> new VnCropBlock(props, () -> PEANUT_KERNEL, () -> PEANUT, BEAN_SHAPES), cropProperties());
		PEANUT = registerFood("peanut", 2, 0.25f, false);
		PEANUT_KERNEL = registerPlantableFood("peanut_kernel", PEANUT_CROP, 2, 0.25f, 0.03f);
		BOILED_PEANUT = ModRegistry.registerItem("boiled_peanut", BoiledPeanutItem::new);
		BOILED_PEANUT_KERNEL = registerFood("boiled_peanut_kernel", 4, 0.5f, false);
		MUNG_BEAN_CROP = ModRegistry.registerBlock("mung_bean_crop",
				props -> new VnCropBlock(props, () -> MUNG_BEAN, () -> MUNG_BEAN, BEAN_SHAPES), cropProperties());
		MUNG_BEAN = registerPlantableFood("mung_bean", MUNG_BEAN_CROP, 2, 0.25f, 0.03f);
		BLACK_BEAN_CROP = ModRegistry.registerBlock("black_bean_crop",
				props -> new VnCropBlock(props, () -> BLACK_BEAN, () -> BLACK_BEAN, BEAN_SHAPES), cropProperties());
		BLACK_BEAN = registerPlantableFood("black_bean", BLACK_BEAN_CROP, 2, 0.25f, 0.03f);
		RED_BEAN_CROP = ModRegistry.registerBlock("red_bean_crop",
				props -> new VnCropBlock(props, () -> RED_BEAN, () -> RED_BEAN, BEAN_SHAPES), cropProperties());
		RED_BEAN = registerPlantableFood("red_bean", RED_BEAN_CROP, 2, 0.25f, 0.03f);
		ROASTED_PEANUT = registerFood("roasted_peanut", 3, 0.45f, false);
		GROUND_SOYBEAN = ModRegistry.registerItem("ground_soybean", Item::new);
		TOFU = ModRegistry.registerItem("tofu", props -> new TofuItem(props.food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.45f).build())));
		WOOD_EAR_MUSHROOM_CROP = ModRegistry.registerBlock("wood_ear_mushroom_crop", WoodEarMushroomBlock::new,
				BlockBehaviour.Properties.of().noCollision().randomTicks().instabreak().sound(SoundType.FUNGUS));
		WOOD_EAR_MUSHROOM = ModRegistry.registerBlockItem("wood_ear_mushroom", WOOD_EAR_MUSHROOM_CROP,
				new Item.Properties().food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.2f).build()));
		DRIED_WOOD_EAR_MUSHROOM = ModRegistry.registerItem("dried_wood_ear_mushroom", Item::new);
		SLICED_WOOD_EAR_MUSHROOM = ModRegistry.registerItem("sliced_wood_ear_mushroom", Item::new);

		// Arrowroot & Vietnamese Glass Noodles (Dong Riềng & Miến Dong)
		ARROWROOT_CROP = ModRegistry.registerBlock("arrowroot_crop",
				props -> new VnCropBlock(props, () -> ARROWROOT, () -> ARROWROOT, GALANGAL_SHAPES),
				BlockBehaviour.Properties.of().noCollision().randomTicks().instabreak().sound(SoundType.CROP));
		ARROWROOT = registerPlantableFood("arrowroot", ARROWROOT_CROP, 2, 0.3f, 0.03f);
		ARROWROOT_STARCH = ModRegistry.registerItem("arrowroot_starch", Item::new);
		GLASS_NOODLES = ModRegistry.registerItem("glass_noodles", Item::new);
		COOKED_GLASS_NOODLES = registerFood("cooked_glass_noodles", 5, 0.5f, false);
		CHOPPED_GLASS_NOODLES = ModRegistry.registerItem("chopped_glass_noodles", Item::new);

		// Sườn Heo & Chả Trứng (Cơm Tấm Sườn Bì Chả)
		PORK_RIBS = registerFood("pork_ribs", 3, 0.3f, false);
		GRILLED_PORK_RIBS = registerFood("grilled_pork_ribs", 8, 0.85f, false);
		RAW_EGG_MEATLOAF = ModRegistry.registerItem("raw_egg_meatloaf", Item::new);
		STEAMED_EGG_MEATLOAF = registerFood("steamed_egg_meatloaf", 8, 0.85f, false);
		VnModLootModifiers.addPigDrop(PORK_RIBS, 0.85f);
		CHARCOAL_GRILL = ModRegistry.registerBlock("charcoal_grill", CharcoalGrillBlock::new,
				BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.METAL).noOcclusion().lightLevel(st -> st.getValue(CharcoalGrillBlock.LIT) ? 13 : 0));
		CHARCOAL_GRILL_ITEM = ModRegistry.registerBlockItem("charcoal_grill", CHARCOAL_GRILL, new Item.Properties());
		CHARCOAL_GRILL_BE = ModRegistry.registerBlockEntity("charcoal_grill", CharcoalGrillBlockEntity::new, CHARCOAL_GRILL);
		STEAMER = ModRegistry.registerBlock("steamer", SteamerBlock::new,
				BlockBehaviour.Properties.of().strength(1.0f).sound(SoundType.BAMBOO_WOOD).noOcclusion());
		STEAMER_ITEM = ModRegistry.registerBlockItem("steamer", STEAMER, new Item.Properties());
		STEAMER_CLOTH = ModRegistry.registerItem("steamer_cloth", Item::new);
		STEAMER_BE = ModRegistry.registerBlockEntity("steamer", SteamerBlockEntity::new, STEAMER);

		// Bánh Tráng (Rice Paper) & Dĩa Nhựa Cơm Tấm Sườn Bì Chả
		RICE_FLOUR = ModRegistry.registerItem("rice_flour", Item::new);
		WET_RICE_PAPER = registerFood("wet_rice_paper", 2, 0.25f, false);
		RICE_PAPER = registerFood("rice_paper", 2, 0.2f, false);
		RICE_PAPER_RACK = ModRegistry.registerBlock("rice_paper_rack", RicePaperRackBlock::new,
				BlockBehaviour.Properties.of().strength(0.8f).sound(SoundType.BAMBOO_WOOD).noOcclusion());
		RICE_PAPER_RACK_ITEM = ModRegistry.registerBlockItem("rice_paper_rack", RICE_PAPER_RACK, new Item.Properties());
		RICE_PAPER_RACK_BE = ModRegistry.registerBlockEntity("rice_paper_rack", RicePaperRackBlockEntity::new, RICE_PAPER_RACK);
		PLASTIC_PLATE = ModRegistry.registerBlock("plastic_plate", PlasticPlateBlock::new,
				BlockBehaviour.Properties.of().strength(0.4f).sound(SoundType.WOOD).noOcclusion());
		PLASTIC_PLATE_ITEM = ModRegistry.registerBlockItem("plastic_plate", PLASTIC_PLATE, new Item.Properties());
		MEATLOAF_BOWL = ModRegistry.registerBlock("meatloaf_bowl", MeatloafBowlBlock::new,
				BlockBehaviour.Properties.of().strength(0.5f).sound(SoundType.METAL).noOcclusion());
		MEATLOAF_BOWL_ITEM = ModRegistry.registerBlockItem("meatloaf_bowl", MEATLOAF_BOWL, new Item.Properties());
		MEATLOAF_BOWL_BE = ModRegistry.registerBlockEntity("meatloaf_bowl", MeatloafBowlBlockEntity::new, MEATLOAF_BOWL);

		// Mango Tree & Full Wood Set (Cây Xoài & Gỗ Xoài)
		MANGO_LOG = ModRegistry.registerBlock("mango_log", MangoLogBlock::new,
				BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD));
		MANGO_LOG_ITEM = ModRegistry.registerBlockItem("mango_log", MANGO_LOG, new Item.Properties());
		STRIPPED_MANGO_LOG = ModRegistry.registerBlock("stripped_mango_log", RotatedPillarBlock::new,
				BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD));
		STRIPPED_MANGO_LOG_ITEM = ModRegistry.registerBlockItem("stripped_mango_log", STRIPPED_MANGO_LOG, new Item.Properties());
		MANGO_PLANKS = ModRegistry.registerBlock("mango_planks", Block::new,
				BlockBehaviour.Properties.of().strength(2.0f, 3.0f).sound(SoundType.WOOD));
		MANGO_PLANKS_ITEM = ModRegistry.registerBlockItem("mango_planks", MANGO_PLANKS, new Item.Properties());
		MANGO_SLAB = ModRegistry.registerBlock("mango_slab", SlabBlock::new,
				BlockBehaviour.Properties.of().strength(2.0f, 3.0f).sound(SoundType.WOOD));
		MANGO_SLAB_ITEM = ModRegistry.registerBlockItem("mango_slab", MANGO_SLAB, new Item.Properties());
		MANGO_STAIRS = ModRegistry.registerBlock("mango_stairs", props -> new StairBlock(MANGO_PLANKS.defaultBlockState(), props),
				BlockBehaviour.Properties.of().strength(2.0f, 3.0f).sound(SoundType.WOOD));
		MANGO_STAIRS_ITEM = ModRegistry.registerBlockItem("mango_stairs", MANGO_STAIRS, new Item.Properties());
		MANGO_FENCE = ModRegistry.registerBlock("mango_fence", FenceBlock::new,
				BlockBehaviour.Properties.of().strength(2.0f, 3.0f).sound(SoundType.WOOD));
		MANGO_FENCE_ITEM = ModRegistry.registerBlockItem("mango_fence", MANGO_FENCE, new Item.Properties());
		MANGO_FENCE_GATE = ModRegistry.registerBlock("mango_fence_gate", props -> new FenceGateBlock(WoodType.OAK, props),
				BlockBehaviour.Properties.of().strength(2.0f, 3.0f).sound(SoundType.WOOD));
		MANGO_FENCE_GATE_ITEM = ModRegistry.registerBlockItem("mango_fence_gate", MANGO_FENCE_GATE, new Item.Properties());
		MANGO_DOOR = ModRegistry.registerBlock("mango_door", props -> new DoorBlock(BlockSetType.OAK, props),
				BlockBehaviour.Properties.of().strength(3.0f).sound(SoundType.WOOD).noOcclusion());
		MANGO_DOOR_ITEM = ModRegistry.registerBlockItem("mango_door", MANGO_DOOR, new Item.Properties());
		MANGO_TRAPDOOR = ModRegistry.registerBlock("mango_trapdoor", props -> new TrapDoorBlock(BlockSetType.OAK, props),
				BlockBehaviour.Properties.of().strength(3.0f).sound(SoundType.WOOD).noOcclusion());
		MANGO_TRAPDOOR_ITEM = ModRegistry.registerBlockItem("mango_trapdoor", MANGO_TRAPDOOR, new Item.Properties());
		MANGO_LEAVES = ModRegistry.registerBlock("mango_leaves", MangoLeavesBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.PLANT)
						.strength(0.2f)
						.randomTicks()
						.sound(SoundType.GRASS)
						.noOcclusion()
						.isValidSpawn((s, l, p, e) -> false)
						.isSuffocating((s, l, p) -> false)
						//? if >=26.3 {
						.isViewBlocking((s, l, p, a) -> false)
						//?} else {
						/*.isViewBlocking((s, l, p) -> false)
						*///?}
						.ignitedByLava()
						.isRedstoneConductor((s, l, p) -> false)
						//? if >=26.3 {
						.pushReaction(PushReaction.POPPED));
						//?} else {
						/*.pushReaction(PushReaction.DESTROY));
						*///?}
		MANGO_LEAVES_ITEM = ModRegistry.registerBlockItem("mango_leaves", MANGO_LEAVES, new Item.Properties());
		MANGO_SAPLING = ModRegistry.registerBlock("mango_sapling", MangoSaplingBlock::new,
				BlockBehaviour.Properties.of().noCollision().instabreak().sound(SoundType.GRASS).noOcclusion());
		MANGO_SAPLING_ITEM = ModRegistry.registerBlockItem("mango_sapling", MANGO_SAPLING, new Item.Properties());
		MANGO_FRUIT = ModRegistry.registerBlock("mango_fruit", MangoFruitBlock::new,
				BlockBehaviour.Properties.of().strength(0.2f).sound(SoundType.GRASS).noOcclusion());
		MANGO_FRUIT_BE = ModRegistry.registerBlockEntity("mango_fruit", MangoFruitBlockEntity::new, MANGO_FRUIT);

		// Cây Lá Dong (Dong Leaf Plant)
		DONG_LEAF_PLANT = ModRegistry.registerBlock("dong_leaf_plant", DongLeafPlantBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).noOcclusion());
		DONG_LEAF_PLANT_ITEM = ModRegistry.registerBlockItem("dong_leaf_plant", DONG_LEAF_PLANT, new Item.Properties());
		DONG_LEAF = ModRegistry.registerItem("dong_leaf", Item::new);
		ModRegistry.registerCompostable(DONG_LEAF, 0.35f);

		// Cây Chuối Cao (Tall Vietnamese Banana Tree: Thân Chuối, Lá Chuối, Cây Chuối Con, Quầy Chuối, Quả Chuối)
		BANANA_TRUNK = ModRegistry.registerBlock("banana_trunk", BananaTrunkBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.PLANT)
						.strength(0.55f)
						.randomTicks()
						.sound(SoundType.GRASS)
						.noOcclusion()
						.isSuffocating((s, l, p) -> false)
						//? if >=26.3 {
						.isViewBlocking((s, l, p, a) -> false));
						//?} else {
						/*.isViewBlocking((s, l, p) -> false));
						*///?}
		BANANA_TRUNK_ITEM = ModRegistry.registerBlockItem("banana_trunk", BANANA_TRUNK, new Item.Properties());
		BANANA_LEAVES = ModRegistry.registerBlock("banana_leaves", BananaLeavesBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.PLANT)
						.strength(0.2f)
						.randomTicks()
						.sound(SoundType.GRASS)
						.noOcclusion()
						.isValidSpawn((s, l, p, e) -> false)
						.isSuffocating((s, l, p) -> false)
						//? if >=26.3 {
						.isViewBlocking((s, l, p, a) -> false)
						//?} else {
						/*.isViewBlocking((s, l, p) -> false)
						*///?}
						.ignitedByLava()
						.isRedstoneConductor((s, l, p) -> false)
						//? if >=26.3 {
						.pushReaction(PushReaction.POPPED));
						//?} else {
						/*.pushReaction(PushReaction.DESTROY));
						*///?}
		BANANA_LEAVES_ITEM = ModRegistry.registerBlockItem("banana_leaves", BANANA_LEAVES, new Item.Properties());
		BANANA_SAPLING = ModRegistry.registerBlock("banana_sapling", BananaSaplingBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).noOcclusion());
		BANANA_SAPLING_ITEM = ModRegistry.registerBlockItem("banana_sapling", BANANA_SAPLING, new Item.Properties());
		BANANA_BUNCH = ModRegistry.registerBlock("banana_bunch", BananaBunchBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.3f).randomTicks().sound(SoundType.GRASS).noOcclusion());
		BANANA_BUNCH_ITEM = ModRegistry.registerBlockItem("banana_bunch", BANANA_BUNCH, new Item.Properties());
		BANANA_LEAF = ModRegistry.registerItem("banana_leaf", Item::new);
		BANANA_HAND = ModRegistry.registerItem("banana_hand", Item::new);
		BANANA = registerFood("banana", 4, 0.45f, false);
		ModRegistry.registerCompostable(BANANA_LEAF, 0.35f);
		ModRegistry.registerCompostable(BANANA_HAND, 0.5f);
		ModRegistry.registerCompostable(BANANA_SAPLING_ITEM, 0.3f);

		// Cây Dừa 3D (Thân Dừa, Tán Lá Dừa 3D, Mầm Dừa, Trái Dừa, Dừa Chẻ Đôi & Bộ Xây Dựng Lá Dừa)
		COCONUT_LOG = ModRegistry.registerBlock("coconut_log", CoconutLogBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD));
		COCONUT_LOG_ITEM = ModRegistry.registerBlockItem("coconut_log", COCONUT_LOG, new Item.Properties());
		STRIPPED_COCONUT_LOG = ModRegistry.registerBlock("stripped_coconut_log", RotatedPillarBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD));
		STRIPPED_COCONUT_LOG_ITEM = ModRegistry.registerBlockItem("stripped_coconut_log", STRIPPED_COCONUT_LOG, new Item.Properties());
		COCONUT_PLANKS = ModRegistry.registerBlock("coconut_planks", Block::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f, 3.0f).sound(SoundType.WOOD));
		COCONUT_PLANKS_ITEM = ModRegistry.registerBlockItem("coconut_planks", COCONUT_PLANKS, new Item.Properties());
		COCONUT_SLAB = ModRegistry.registerBlock("coconut_slab", SlabBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f, 3.0f).sound(SoundType.WOOD));
		COCONUT_SLAB_ITEM = ModRegistry.registerBlockItem("coconut_slab", COCONUT_SLAB, new Item.Properties());
		COCONUT_STAIRS = ModRegistry.registerBlock("coconut_stairs", props -> new StairBlock(COCONUT_PLANKS.defaultBlockState(), props),
				BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f, 3.0f).sound(SoundType.WOOD));
		COCONUT_STAIRS_ITEM = ModRegistry.registerBlockItem("coconut_stairs", COCONUT_STAIRS, new Item.Properties());
		COCONUT_FENCE = ModRegistry.registerBlock("coconut_fence", FenceBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f, 3.0f).sound(SoundType.WOOD));
		COCONUT_FENCE_ITEM = ModRegistry.registerBlockItem("coconut_fence", COCONUT_FENCE, new Item.Properties());
		COCONUT_FENCE_GATE = ModRegistry.registerBlock("coconut_fence_gate", props -> new FenceGateBlock(WoodType.OAK, props),
				BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f, 3.0f).sound(SoundType.WOOD));
		COCONUT_FENCE_GATE_ITEM = ModRegistry.registerBlockItem("coconut_fence_gate", COCONUT_FENCE_GATE, new Item.Properties());
		COCONUT_DOOR = ModRegistry.registerBlock("coconut_door", props -> new DoorBlock(BlockSetType.OAK, props),
				BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(3.0f).sound(SoundType.WOOD).noOcclusion());
		COCONUT_DOOR_ITEM = ModRegistry.registerBlockItem("coconut_door", COCONUT_DOOR, new Item.Properties());
		COCONUT_TRAPDOOR = ModRegistry.registerBlock("coconut_trapdoor", props -> new TrapDoorBlock(BlockSetType.OAK, props),
				BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(3.0f).sound(SoundType.WOOD).noOcclusion());
		COCONUT_TRAPDOOR_ITEM = ModRegistry.registerBlockItem("coconut_trapdoor", COCONUT_TRAPDOOR, new Item.Properties());
		COCONUT_LEAVES = ModRegistry.registerBlock("coconut_leaves", CoconutLeavesBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.PLANT)
						.strength(0.2f)
						.randomTicks()
						.sound(SoundType.GRASS)
						.noOcclusion()
						.isValidSpawn((s, l, p, e) -> false)
						.isSuffocating((s, l, p) -> false)
						//? if >=26.3 {
						.isViewBlocking((s, l, p, a) -> false)
						//?} else {
						/*.isViewBlocking((s, l, p) -> false)
						*///?}
						.ignitedByLava()
						.isRedstoneConductor((s, l, p) -> false)
						//? if >=26.3 {
						.pushReaction(PushReaction.POPPED));
						//?} else {
						/*.pushReaction(PushReaction.DESTROY));
						*///?}
		COCONUT_LEAVES_ITEM = ModRegistry.registerBlockItem("coconut_leaves", COCONUT_LEAVES, new Item.Properties());
		COCONUT_SAPLING = ModRegistry.registerBlock("coconut_sapling", CoconutSaplingBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).noOcclusion());
		COCONUT_SAPLING_ITEM = ModRegistry.registerBlockItem("coconut_sapling", COCONUT_SAPLING, new Item.Properties());
		COCONUT_FRUIT = ModRegistry.registerBlock("coconut_fruit", CoconutFruitBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.45f).randomTicks().sound(SoundType.WOOD).noOcclusion());

		COCONUT_LEAF = ModRegistry.registerItem("coconut_leaf", Item::new);
		GREEN_COCONUT = ModRegistry.registerItem("green_coconut", Item::new);
		MEDIUM_COCONUT = ModRegistry.registerItem("medium_coconut", Item::new);
		COCONUT = ModRegistry.registerItem("coconut", Item::new);
		HALVED_COCONUT = registerFood("halved_coconut", 3, 0.45f, false);
		COCONUT_SHELL = ModRegistry.registerItem("coconut_shell", Item::new);
		GRATED_COCONUT = registerFood("grated_coconut", 2, 0.35f, false);
		COCONUT_PULP = ModRegistry.registerItem("coconut_pulp", Item::new);
		ModRegistry.registerCompostable(COCONUT_LEAF, 0.35f);
		ModRegistry.registerCompostable(COCONUT_SAPLING_ITEM, 0.3f);
		ModRegistry.registerCompostable(COCONUT_PULP, 0.5f);

		// Bộ Xây Dựng Bằng Lá Dừa (Nhà Lá Miền Tây — giống bộ Gỗ Xoài)
		COCONUT_LEAF_BLOCK = ModRegistry.registerBlock("coconut_leaf_block", Block::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.8f, 1.5f).sound(SoundType.GRASS));
		COCONUT_LEAF_BLOCK_ITEM = ModRegistry.registerBlockItem("coconut_leaf_block", COCONUT_LEAF_BLOCK, new Item.Properties());
		COCONUT_LEAF_SLAB = ModRegistry.registerBlock("coconut_leaf_slab", SlabBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.8f, 1.5f).sound(SoundType.GRASS));
		COCONUT_LEAF_SLAB_ITEM = ModRegistry.registerBlockItem("coconut_leaf_slab", COCONUT_LEAF_SLAB, new Item.Properties());
		COCONUT_LEAF_STAIRS = ModRegistry.registerBlock("coconut_leaf_stairs", props -> new StairBlock(COCONUT_LEAF_BLOCK.defaultBlockState(), props),
				BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.8f, 1.5f).sound(SoundType.GRASS));
		COCONUT_LEAF_STAIRS_ITEM = ModRegistry.registerBlockItem("coconut_leaf_stairs", COCONUT_LEAF_STAIRS, new Item.Properties());
		COCONUT_LEAF_FENCE = ModRegistry.registerBlock("coconut_leaf_fence", FenceBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.8f, 1.5f).sound(SoundType.GRASS));
		COCONUT_LEAF_FENCE_ITEM = ModRegistry.registerBlockItem("coconut_leaf_fence", COCONUT_LEAF_FENCE, new Item.Properties());
		COCONUT_LEAF_FENCE_GATE = ModRegistry.registerBlock("coconut_leaf_fence_gate", props -> new FenceGateBlock(WoodType.OAK, props),
				BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.8f, 1.5f).sound(SoundType.GRASS));
		COCONUT_LEAF_FENCE_GATE_ITEM = ModRegistry.registerBlockItem("coconut_leaf_fence_gate", COCONUT_LEAF_FENCE_GATE, new Item.Properties());
		COCONUT_LEAF_DOOR = ModRegistry.registerBlock("coconut_leaf_door", props -> new DoorBlock(BlockSetType.OAK, props),
				BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(1.0f).sound(SoundType.GRASS).noOcclusion());
		COCONUT_LEAF_DOOR_ITEM = ModRegistry.registerBlockItem("coconut_leaf_door", COCONUT_LEAF_DOOR, new Item.Properties());
		COCONUT_LEAF_TRAPDOOR = ModRegistry.registerBlock("coconut_leaf_trapdoor", props -> new TrapDoorBlock(BlockSetType.OAK, props),
				BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(1.0f).sound(SoundType.GRASS).noOcclusion());
		COCONUT_LEAF_TRAPDOOR_ITEM = ModRegistry.registerBlockItem("coconut_leaf_trapdoor", COCONUT_LEAF_TRAPDOOR, new Item.Properties());

		// Dụng Cụ Làm Nước Cốt Dừa 3D (Bàn Nạo Dừa & Thau Vắt Nước Cốt Dừa)
		COCONUT_GRATER = ModRegistry.registerBlock("coconut_grater", CoconutGraterBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.2f).sound(SoundType.WOOD).noOcclusion());
		COCONUT_GRATER_ITEM = ModRegistry.registerBlockItem("coconut_grater", COCONUT_GRATER, new Item.Properties());
		COCONUT_GRATER_BE = ModRegistry.registerBlockEntity("coconut_grater", CoconutGraterBlockEntity::new, COCONUT_GRATER);
		COCONUT_MILK_PRESS = ModRegistry.registerBlock("coconut_milk_press", CoconutMilkPressBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD).noOcclusion());
		COCONUT_MILK_PRESS_ITEM = ModRegistry.registerBlockItem("coconut_milk_press", COCONUT_MILK_PRESS, new Item.Properties());
		COCONUT_MILK_PRESS_BE = ModRegistry.registerBlockEntity("coconut_milk_press", CoconutMilkPressBlockEntity::new, COCONUT_MILK_PRESS);

		// Cây Lá Dứa 3D (Pandan) & Hệ Nấu Bánh Tét
		PANDAN_PLANT = ModRegistry.registerBlock("pandan_plant", PandanPlantBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).noOcclusion());
		PANDAN_PLANT_ITEM = ModRegistry.registerBlockItem("pandan_plant", PANDAN_PLANT, new Item.Properties());
		PANDAN_SHOOT = ModRegistry.registerCustomBlockItem("pandan_shoot", props -> new BlockItem(PANDAN_PLANT, props));
		ModRegistry.registerCompostable(PANDAN_SHOOT, 0.3f);
		PANDAN_LEAF = ModRegistry.registerItem("pandan_leaf", Item::new);
		ModRegistry.registerCompostable(PANDAN_LEAF, 0.35f);
		BANH_TET_MAT = ModRegistry.registerBlock("banh_tet_mat", BanhTetMatBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.6f).sound(SoundType.WOOL).noOcclusion());
		BANH_TET_MAT_ITEM = ModRegistry.registerBlockItem("banh_tet_mat", BANH_TET_MAT, new Item.Properties());
		BANH_TET_MAT_BE = ModRegistry.registerBlockEntity("banh_tet_mat", BanhTetMatBlockEntity::new, BANH_TET_MAT);
		BANH_TET_POT = ModRegistry.registerBlock("banh_tet_pot", BanhTetPotBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.8f, 6.0f).sound(SoundType.METAL).noOcclusion());
		BANH_TET_POT_ITEM = ModRegistry.registerBlockItem("banh_tet_pot", BANH_TET_POT, new Item.Properties());
		BANH_TET_POT_BE = ModRegistry.registerBlockEntity("banh_tet_pot", BanhTetPotBlockEntity::new, BANH_TET_POT);
		RAW_BANH_TET = ModRegistry.registerItem("raw_banh_tet", Item::new);
		BANH_TET_BLOCK = ModRegistry.registerBlock("banh_tet", BanhTetBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.5f).sound(SoundType.WOOL).noOcclusion());
		BANH_TET = ModRegistry.registerBlockItem("banh_tet", BANH_TET_BLOCK, new Item.Properties());
		BANH_TET_SLICE = registerFood("banh_tet_slice", 7, 0.85f, false);
		BANH_CHUNG_MOLD = ModRegistry.registerBlock("banh_chung_mold", BanhChungMoldBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.2f).sound(SoundType.WOOD).noOcclusion());
		BANH_CHUNG_MOLD_ITEM = ModRegistry.registerBlockItem("banh_chung_mold", BANH_CHUNG_MOLD, new Item.Properties());
		RAW_BANH_CHUNG = ModRegistry.registerItem("raw_banh_chung", Item::new);
		BANH_CHUNG_BLOCK = ModRegistry.registerBlock("banh_chung", BanhChungBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.5f).sound(SoundType.WOOL).noOcclusion());
		BANH_CHUNG = ModRegistry.registerBlockItem("banh_chung", BANH_CHUNG_BLOCK, new Item.Properties());
		BANH_CHUNG_PIECE = registerFood("banh_chung_piece", 8, 0.85f, false);

		// Giàn Gác Bếp / Giàn Hun Khói (Dedicated Smoking Rack above lit Campfire or Firewood Pile)
		SMOKING_RACK = ModRegistry.registerBlock("smoking_rack", SmokingRackBlock::new,
				BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion());
		SMOKING_RACK_ITEM = ModRegistry.registerBlockItem("smoking_rack", SMOKING_RACK, new Item.Properties());
		SMOKING_RACK_BE = ModRegistry.registerBlockEntity("smoking_rack", SmokingRackBlockEntity::new, SMOKING_RACK);
		GREEN_MANGO = registerFood("green_mango", 3, 0.35f, false);
		RIPE_MANGO = registerFood("ripe_mango", 5, 0.6f, false);
		MANGO_PICKER = ModRegistry.registerItem("mango_picker", props -> new MangoPickerItem(props.stacksTo(1)));
		PEELER_KNIFE = ModRegistry.registerItem("peeler_knife", props -> new PeelerKnifeItem(props.stacksTo(1)));
		PEELED_GREEN_MANGO = registerFood("peeled_green_mango", 3, 0.35f, false);
		PEELED_RIPE_MANGO = registerFood("peeled_ripe_mango", 5, 0.6f, false);
		SLICED_GREEN_MANGO = registerFood("sliced_green_mango", 2, 0.25f, false);
		SLICED_RIPE_MANGO = registerFood("sliced_ripe_mango", 3, 0.4f, false);
		SHREDDED_GREEN_MANGO = registerFood("shredded_green_mango", 2, 0.3f, false);
		SHREDDED_RIPE_MANGO = registerFood("shredded_ripe_mango", 3, 0.45f, false);
		COM_TAM_SUON_BI_CHA = ModRegistry.registerItem("com_tam_suon_bi_cha", props -> new ComTamPlateItem(
				props.stacksTo(16).food(new FoodProperties.Builder().nutrition(14).saturationModifier(1.2f).build())));
		TOFU_PRESS = ModRegistry.registerBlock("tofu_press", TofuPressBlock::new,
				BlockBehaviour.Properties.of().strength(1.5f, 3.0f).sound(SoundType.WOOD).noOcclusion());
		TOFU_PRESS_ITEM = ModRegistry.registerBlockItem("tofu_press", TOFU_PRESS, new Item.Properties());
		TOFU_PRESS_BE = ModRegistry.registerBlockEntity("tofu_press", TofuPressBlockEntity::new, TOFU_PRESS);
		GRINDING_MILL = ModRegistry.registerBlock("grinding_mill", GrindingMillBlock::new,
				BlockBehaviour.Properties.of().strength(2.5f, 6.0f).sound(SoundType.METAL).noOcclusion());
		GRINDING_MILL_ITEM = ModRegistry.registerBlockItem("grinding_mill", GRINDING_MILL, new Item.Properties());
		GRINDING_MILL_BE = ModRegistry.registerBlockEntity("grinding_mill", GrindingMillBlockEntity::new, GRINDING_MILL);
		RICE_MORTAR = ModRegistry.registerBlock("rice_mortar", RiceMortarBlock::new,
				BlockBehaviour.Properties.of().strength(2.0f, 6.0f).sound(SoundType.STONE).noOcclusion());
		RICE_MORTAR_ITEM = ModRegistry.registerBlockItem("rice_mortar", RICE_MORTAR, new Item.Properties());
		RICE_MORTAR_BE = ModRegistry.registerBlockEntity("rice_mortar", RiceMortarBlockEntity::new, RICE_MORTAR);
		WOODEN_PESTLE = ModRegistry.registerItem("wooden_pestle", props -> new Item(props.stacksTo(1)));
		RICE_SACK = ModRegistry.registerBlock("rice_sack", RiceSackBlock::new,
				BlockBehaviour.Properties.of().strength(0.8f).sound(SoundType.WOOL).noOcclusion());
		RICE_SACK_ITEM = ModRegistry.registerCustomBlockItem("rice_sack", props -> new RiceSackItem(RICE_SACK, props.stacksTo(16)));
		RICE_SACK_BE = ModRegistry.registerBlockEntity("rice_sack", RiceSackBlockEntity::new, RICE_SACK);

		// 16. Pork Cuts & Rendered Cracklings (Lóc thịt heo trên thớt & thắng tóp mỡ)
		LEAN_PORK = registerFood("lean_pork", 3, 0.30f, false);
		MINCED_PORK = registerFood("minced_pork", 2, 0.25f, false);
		COOKED_LEAN_PORK = registerFood("cooked_lean_pork", 8, 0.70f, false);
		PORK_FAT = registerFood("pork_fat", 2, 0.20f, false);
		PORK_SKIN = registerFood("pork_skin", 1, 0.15f, false);
		BOILED_PORK_SKIN = registerFood("boiled_pork_skin", 3, 0.40f, false);
		SHREDDED_PORK_SKIN = registerFood("shredded_pork_skin", 2, 0.30f, false);
		BI_HEO = registerFood("bi_heo", 5, 0.65f, false);
		PORK_CRACKLINGS = registerFood("pork_cracklings", 5, 0.55f, false);

		// 13. Kitchen Cookware & Cutting Boards (Nồi, Thớt Gỗ, Thớt Gỗ Tròn & Thớt Nhựa)
		COOKING_POT = ModRegistry.registerBlock("cooking_pot", CookingPotBlock::new, potProperties());
		COOKING_POT_ITEM = ModRegistry.registerCustomBlockItem("cooking_pot", props -> new CookingPotItem(COOKING_POT, props));
		COOKING_POT_BE = ModRegistry.registerBlockEntity("cooking_pot", CookingPotBlockEntity::new, COOKING_POT);
		FRYING_PAN = ModRegistry.registerBlock("frying_pan", FryingPanBlock::new, potProperties());
		FRYING_PAN_ITEM = ModRegistry.registerBlockItem("frying_pan", FRYING_PAN, new Item.Properties());
		FRYING_PAN_BE = ModRegistry.registerBlockEntity("frying_pan", FryingPanBlockEntity::new, FRYING_PAN);
		GLASS_JAR = ModRegistry.registerBlock("glass_jar", KitchenJarBlock::new, jarProperties());
		GLASS_JAR_ITEM = ModRegistry.registerCustomBlockItem("glass_jar",
				props -> new KitchenJarItem(GLASS_JAR, props.stacksTo(16)));
		KITCHEN_JAR_BE = ModRegistry.registerBlockEntity("kitchen_jar", KitchenJarBlockEntity::new, GLASS_JAR);
		SQUEEZE_BOTTLE = ModRegistry.registerBlock("squeeze_bottle", SqueezeBottleBlock::new,
				BlockBehaviour.Properties.of().strength(0.25f).sound(SoundType.WOOD).noOcclusion());
		SQUEEZE_BOTTLE_ITEM = ModRegistry.registerItem("squeeze_bottle", props -> new SqueezeBottleItem(SQUEEZE_BOTTLE, props.stacksTo(16)));
		SQUEEZE_BOTTLE_BE = ModRegistry.registerBlockEntity("squeeze_bottle", SqueezeBottleBlockEntity::new, SQUEEZE_BOTTLE);
		BASTING_BRUSH = ModRegistry.registerItem("basting_brush", props -> new BastingBrushItem(props.durability(BastingBrushItem.MAX_USES)));
		WOODEN_CUTTING_BOARD = ModRegistry.registerBlock("wooden_cutting_board",
				props -> new CuttingBoardBlock(props, 1.8), woodBoardProperties());
		WOODEN_CUTTING_BOARD_ITEM = ModRegistry.registerBlockItem("wooden_cutting_board", WOODEN_CUTTING_BOARD, new Item.Properties());

		ROUND_WOODEN_CUTTING_BOARD = ModRegistry.registerBlock("round_wooden_cutting_board",
				props -> new CuttingBoardBlock(props, 2.4), woodBoardProperties());
		ROUND_WOODEN_CUTTING_BOARD_ITEM = ModRegistry.registerBlockItem("round_wooden_cutting_board", ROUND_WOODEN_CUTTING_BOARD, new Item.Properties());

		PLASTIC_CUTTING_BOARD = ModRegistry.registerBlock("plastic_cutting_board",
				props -> new CuttingBoardBlock(props, 1.2), plasticBoardProperties());
		PLASTIC_CUTTING_BOARD_ITEM = ModRegistry.registerBlockItem("plastic_cutting_board", PLASTIC_CUTTING_BOARD, new Item.Properties());
		CUTTING_BOARD_BE = ModRegistry.registerBlockEntity("cutting_board", CuttingBoardBlockEntity::new,
				WOODEN_CUTTING_BOARD, ROUND_WOODEN_CUTTING_BOARD, PLASTIC_CUTTING_BOARD);

		// Kitchen Knives (Dao Bầu, Dao Thái, Dao Phay)
		SMALL_KITCHEN_KNIFE = ModRegistry.registerItem("small_kitchen_knife",
				props -> new KitchenKnifeItem(props.durability(220), 3.5f, 2.2f));
		SLICING_KNIFE = ModRegistry.registerItem("slicing_knife",
				props -> new KitchenKnifeItem(props.durability(350), 5.0f, 1.8f));
		CLEAVER_KNIFE = ModRegistry.registerItem("cleaver_knife",
				props -> new KitchenKnifeItem(props.durability(480), 6.5f, 1.3f));

	}

	private static Item registerSeed(String id, Block crop, float grassChance) {
		Item item = ModRegistry.registerBlockItem(id, crop, ModRegistry.compostableLow(new Item.Properties()));
		ModRegistry.registerCompostable(item, 0.3f);
		VnModLootModifiers.addGrassDrop(item, grassChance);
		return item;
	}

	private static Item registerPlantableFood(String id, Block crop, int nutrition, float saturation, float grassChance) {
		FoodProperties food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
		Item item = ModRegistry.registerBlockItem(id, crop, ModRegistry.compostableMedium(new Item.Properties()).food(food));
		ModRegistry.registerCompostable(item, 0.5f);
		VnModLootModifiers.addGrassDrop(item, grassChance);
		return item;
	}

	private static Item registerFood(String id, int nutrition, float saturation, boolean alwaysEdible) {
		Item item = ModRegistry.registerItem(id, props -> {
			FoodProperties.Builder fb = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation);
			if (alwaysEdible) {
				fb.alwaysEdible();
			}
			return new Item(ModRegistry.compostableMedium(props).food(fb.build()));
		});
		ModRegistry.registerCompostable(item, 0.5f);
		return item;
	}

	private static BlockBehaviour.Properties cropProperties() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT)
				.noCollision()
				.randomTicks()
				.instabreak()
				.sound(SoundType.CROP)
				//? if >=26.3 {
				.pushReaction(PushReaction.POPPED);
				//?} else {
				/*.pushReaction(PushReaction.DESTROY);
				*///?}
	}

	private static BlockBehaviour.Properties treeProperties() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT)
				.strength(1.2f)
				.noOcclusion()
				.randomTicks()
				.sound(SoundType.WOOD);
	}

	private static BlockBehaviour.Properties woodBoardProperties() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD)
				.strength(1.0f)
				.noOcclusion()
				.sound(SoundType.WOOD);
	}

	private static BlockBehaviour.Properties firewoodProperties() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD)
				.strength(0.8f)
				.noOcclusion()
				.sound(SoundType.WOOD)
				.lightLevel(st -> {
					return switch (st.getValue(FirewoodPileBlock.STAGE)) {
						case BURNING_HIGH -> 15;
						case BURNING_LOW  -> 12;
						case EMBERS_HIGH  -> 10;
						case EMBERS_LOW   -> 6;
						default -> 0;
					};
				});
	}

	private static BlockBehaviour.Properties jarProperties() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.NONE)
				.strength(0.4f)
				.noOcclusion()
				.sound(SoundType.GLASS);
	}

	private static BlockBehaviour.Properties potProperties() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.METAL)
				.strength(1.5f)
				.noOcclusion()
				.sound(SoundType.METAL);
	}

	private static BlockBehaviour.Properties plasticBoardProperties() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.QUARTZ)
				.strength(0.6f)
				.noOcclusion()
				.sound(SoundType.STONE);
	}

	@Override
	public void appendCreativeTabItems(CreativeModeTab.Output output) {
		// Tab 2: Cây Trồng & Gia Vị (Hạt giống, cây con, nông sản tươi, lá tươi, gia vị & nước chấm/cốt)
		// --- Rau củ & Cây gia vị ---
		output.accept(CHILI_SEEDS);
		output.accept(CHILI_PEPPER);
		output.accept(CUCUMBER_SEEDS);
		output.accept(CUCUMBER);
		output.accept(TOMATO_SEEDS);
		output.accept(TOMATO);
		output.accept(SHALLOT);
		output.accept(SCALLION);
		output.accept(GARLIC);
		output.accept(GARLIC_CLOVE);
		output.accept(GINGER);
		output.accept(LEMONGRASS);
		output.accept(LEMONGRASS_LEAF);
		output.accept(GALANGAL);
		output.accept(TURMERIC);
		output.accept(CHIVES);
		// --- Cây ăn quả & Lá tươi ---
		output.accept(LIME_SEEDS);
		output.accept(LIME_SAPLING);
		output.accept(LIME);
		output.accept(LIME_LEAF);
		output.accept(MANGO_SAPLING_ITEM);
		output.accept(GREEN_MANGO);
		output.accept(RIPE_MANGO);
		output.accept(BANANA_SAPLING_ITEM);
		output.accept(BANANA_LEAF);
		output.accept(BANANA_BUNCH_ITEM);
		output.accept(BANANA_HAND);
		output.accept(BANANA);
		output.accept(COCONUT_SAPLING_ITEM);
		output.accept(COCONUT_LEAF);
		output.accept(GREEN_COCONUT);
		output.accept(MEDIUM_COCONUT);
		output.accept(COCONUT);
		output.accept(DONG_LEAF);
		output.accept(PANDAN_PLANT_ITEM);
		output.accept(PANDAN_SHOOT);
		output.accept(PANDAN_LEAF);
		// --- Tiêu, Ngũ cốc, Đậu & Củ ---
		output.accept(PEPPER_SEEDS);
		output.accept(GREEN_PEPPERCORN);
		output.accept(RED_PEPPERCORN);
		output.accept(BLACK_PEPPER);
		output.accept(GROUND_PEPPER);
		output.accept(PINK_PEPPERCORN);
		output.accept(YELLOW_SWEET_POTATO);
		output.accept(PURPLE_SWEET_POTATO);
		output.accept(WHITE_SWEET_POTATO);
		output.accept(HONEY_SWEET_POTATO);
		output.accept(SWEET_POTATO_LEAVES);
		output.accept(CORN_SEEDS);
		output.accept(CORN);
		output.accept(RICE_SEEDS);
		output.accept(RICE_PANICLE);
		output.accept(GLUTINOUS_RICE_SEEDS);
		output.accept(GLUTINOUS_RICE_PANICLE);
		output.accept(SOYBEAN);
		output.accept(PEANUT);
		output.accept(MUNG_BEAN);
		output.accept(BLACK_BEAN);
		output.accept(RED_BEAN);
		output.accept(ARROWROOT);
		output.accept(WOOD_EAR_MUSHROOM);
		// --- Muối, Gia vị & Hũ nước sốt/cốt ---
		output.accept(RAW_SALT);
		output.accept(COARSE_SALT);
		output.accept(SALT);
		output.accept(MSG);
		output.accept(CHILI_SALT);
		output.accept(SHRIMP_CHILI_SALT);
		output.accept(FISH_SAUCE_BOTTLE);
		output.accept(KitchenJarItem.createOilJar(KitchenJarItem.OIL_MAX_USES));
		output.accept(KitchenJarItem.createScallionOilJar(KitchenJarItem.SCALLION_OIL_MAX_USES));
		output.accept(KitchenJarItem.createShrimpPasteJar(KitchenJarItem.SHRIMP_PASTE_MAX_USES));
		output.accept(KitchenJarItem.createSoyMilkJar(KitchenJarItem.SOY_MILK_MAX_USES));
		output.accept(KitchenJarItem.createCoconutMilkJar(KitchenJarItem.COCONUT_MILK_MAX_USES));
		output.accept(KitchenJarItem.createChiliSauceJar(KitchenJarItem.CHILI_SAUCE_MAX_USES));
		output.accept(KitchenJarItem.createChiliSaltJar(KitchenJarItem.CHILI_SALT_MAX_USES));
		output.accept(KitchenJarItem.createShrimpChiliSaltJar(KitchenJarItem.SHRIMP_CHILI_SALT_MAX_USES));
		output.accept(SqueezeBottleItem.createChiliSauceBottle(SqueezeBottleItem.CHILI_SAUCE_MAX_USES));
		// --- Sinh vật & Nguyên liệu sống ---
		output.accept(SHRIMP_SPAWN_EGG);
		output.accept(WATER_BUFFALO_SPAWN_EGG);
		output.accept(RAW_BUFFALO_MEAT);
		output.accept(BUFFALO_HIDE);
	}

	public void appendPreppedTabItems(CreativeModeTab.Output output) {
		// Tab 3: Nguyên Liệu Sơ Chế
		output.accept(CHOPPED_SCALLION);
		output.accept(MINCED_GARLIC);
		output.accept(SLICED_CUCUMBER);
		output.accept(SLICED_TOMATO);
		output.accept(PEELED_GREEN_MANGO);
		output.accept(PEELED_RIPE_MANGO);
		output.accept(SLICED_GREEN_MANGO);
		output.accept(SLICED_RIPE_MANGO);
		output.accept(SHREDDED_GREEN_MANGO);
		output.accept(SHREDDED_RIPE_MANGO);
		output.accept(HALVED_COCONUT);
		output.accept(GRATED_COCONUT);
		output.accept(COCONUT_SHELL);
		output.accept(COCONUT_PULP);
		output.accept(PEANUT_KERNEL);
		output.accept(DRIED_CHILI);
		output.accept(CHILI_POWDER);
		output.accept(GROUND_CHILI);
		output.accept(LEAN_PORK);
		output.accept(MINCED_PORK);
		output.accept(PORK_FAT);
		output.accept(PORK_SKIN);
		output.accept(BOILED_PORK_SKIN);
		output.accept(SHREDDED_PORK_SKIN);
		output.accept(PORK_RIBS);
		output.accept(MARINATED_BUFFALO_MEAT);
		output.accept(RAW_SHRIMP);
		output.accept(BOILED_SHRIMP);
		output.accept(DRIED_SHRIMP);
		output.accept(RAW_MSG);
		output.accept(RAW_SHRIMP_CHILI_SALT);
		output.accept(BROWN_RICE);
		output.accept(WHITE_RICE);
		output.accept(GLUTINOUS_RICE);
		output.accept(BROKEN_RICE);
		output.accept(RICE_FLOUR);
		output.accept(WET_RICE_PAPER);
		output.accept(RICE_PAPER);
		output.accept(RoastedRiceItem.createHot(1));
		output.accept(RoastedRiceItem.createCooled(1));
		output.accept(RoastedRiceItem.createBurnt(1));
		output.accept(ROASTED_RICE_POWDER);
		output.accept(GROUND_SOYBEAN);
		output.accept(TofuItem.createRaw(1));
		output.accept(DRIED_WOOD_EAR_MUSHROOM);
		output.accept(SLICED_WOOD_EAR_MUSHROOM);
		output.accept(ARROWROOT_STARCH);
		output.accept(GLASS_NOODLES);
		output.accept(CHOPPED_GLASS_NOODLES);
		output.accept(RAW_EGG_MEATLOAF);
		output.accept(RAW_BANH_TET);
		output.accept(RAW_BANH_CHUNG);
	}

	public void appendFoodTabItems(CreativeModeTab.Output output) {
		// Tab 4: Món Ăn & Thức Uống
		output.accept(COM_TAM_SUON_BI_CHA);
		output.accept(BANH_TET);
		output.accept(BANH_TET_SLICE);
		output.accept(BANH_CHUNG);
		output.accept(BANH_CHUNG_PIECE);
		output.accept(COOKED_BROKEN_RICE);
		output.accept(GRILLED_PORK_RIBS);
		output.accept(BI_HEO);
		output.accept(STEAMED_EGG_MEATLOAF);
		output.accept(TofuItem.createFried(1));
		output.accept(COOKED_LEAN_PORK);
		output.accept(PORK_CRACKLINGS);
		output.accept(COOKED_BUFFALO_MEAT);
		output.accept(SMOKED_BUFFALO_JERKY);
		output.accept(BOILED_PEANUT);
		output.accept(BOILED_PEANUT_KERNEL);
		output.accept(ROASTED_PEANUT);
		output.accept(COOKED_GLASS_NOODLES);
		output.accept(BOILED_CORN);
		output.accept(ROASTED_CORN);
		output.accept(SCALLION_OIL_ROASTED_CORN);
		output.accept(BURNT_CORN);
		output.accept(ROASTED_YELLOW_SWEET_POTATO);
		output.accept(ROASTED_PURPLE_SWEET_POTATO);
		output.accept(ROASTED_WHITE_SWEET_POTATO);
		output.accept(ROASTED_HONEY_SWEET_POTATO);
		output.accept(BURNT_SWEET_POTATO);
		output.accept(BOILED_YELLOW_SWEET_POTATO);
		output.accept(BOILED_PURPLE_SWEET_POTATO);
		output.accept(BOILED_WHITE_SWEET_POTATO);
		output.accept(BOILED_HONEY_SWEET_POTATO);
		output.accept(GlassCupItem.createStack(0, GlassLiquid.HOT_SOY_MILK));
		output.accept(GlassCupItem.createStack(3, GlassLiquid.COLD_SOY_MILK));
	}

	public void appendKitchenwareTabItems(CreativeModeTab.Output output) {
		// Tab 5: Dụng Cụ Chế Biến (Chỉ trạm nấu, dụng cụ, dao & vật chứa rỗng)
		output.accept(COOKING_POT_ITEM);
		output.accept(FRYING_PAN_ITEM);
		output.accept(CHARCOAL_GRILL_ITEM);
		output.accept(STEAMER_ITEM);
		output.accept(STEAMER_CLOTH);
		output.accept(RICE_PAPER_RACK_ITEM);
		output.accept(SMOKING_RACK_ITEM);
		output.accept(TOFU_PRESS_ITEM);
		output.accept(COCONUT_GRATER_ITEM);
		output.accept(COCONUT_MILK_PRESS_ITEM);
		output.accept(BANH_TET_MAT_ITEM);
		output.accept(BANH_CHUNG_MOLD_ITEM);
		output.accept(BANH_TET_POT_ITEM);
		output.accept(RICE_MORTAR_ITEM);
		output.accept(WOODEN_PESTLE);
		output.accept(GRINDING_MILL_ITEM);
		output.accept(FISH_SAUCE_JAR_ITEM);
		output.accept(TeaSetFeature.DRYING_TRAY);
		output.accept(PLASTIC_PLATE_ITEM);
		output.accept(MEATLOAF_BOWL_ITEM);
		output.accept(WOODEN_CUTTING_BOARD_ITEM);
		output.accept(ROUND_WOODEN_CUTTING_BOARD_ITEM);
		output.accept(PLASTIC_CUTTING_BOARD_ITEM);
		output.accept(SMALL_KITCHEN_KNIFE);
		output.accept(SLICING_KNIFE);
		output.accept(CLEAVER_KNIFE);
		output.accept(PEELER_KNIFE);
		output.accept(MANGO_PICKER);
		output.accept(BASTING_BRUSH);
		output.accept(GLASS_JAR_ITEM);
		output.accept(SQUEEZE_BOTTLE_ITEM);
		output.accept(RICE_SACK_ITEM);
		output.accept(RiceSackItem.createWithRice(RiceSackBlock.SackContent.BROWN_RICE, RiceSackItem.MAX_CAPACITY));
		output.accept(RiceSackItem.createWithRice(RiceSackBlock.SackContent.WHITE_RICE, RiceSackItem.MAX_CAPACITY));
	}

	public void appendBuildingTabItems(CreativeModeTab.Output output) {
		// Tab 6: Xây Dựng & Vật Liệu (Bộ Gỗ Xoài, Bộ Lá Dừa Miền Tây, Thân/Tán Cây 3D & Quặng Muối)
		// --- Bộ Gỗ Xoài ---
		output.accept(MANGO_LOG_ITEM);
		output.accept(STRIPPED_MANGO_LOG_ITEM);
		output.accept(MANGO_PLANKS_ITEM);
		output.accept(MANGO_SLAB_ITEM);
		output.accept(MANGO_STAIRS_ITEM);
		output.accept(MANGO_FENCE_ITEM);
		output.accept(MANGO_FENCE_GATE_ITEM);
		output.accept(MANGO_DOOR_ITEM);
		output.accept(MANGO_TRAPDOOR_ITEM);
		output.accept(MANGO_LEAVES_ITEM);
		// --- Bộ Gỗ Dừa ---
		output.accept(COCONUT_LOG_ITEM);
		output.accept(STRIPPED_COCONUT_LOG_ITEM);
		output.accept(COCONUT_PLANKS_ITEM);
		output.accept(COCONUT_SLAB_ITEM);
		output.accept(COCONUT_STAIRS_ITEM);
		output.accept(COCONUT_FENCE_ITEM);
		output.accept(COCONUT_FENCE_GATE_ITEM);
		output.accept(COCONUT_DOOR_ITEM);
		output.accept(COCONUT_TRAPDOOR_ITEM);
		output.accept(COCONUT_LEAVES_ITEM);
		// --- Bộ Nhà Lá Dừa Khô ---
		output.accept(COCONUT_LEAF_BLOCK_ITEM);
		output.accept(COCONUT_LEAF_SLAB_ITEM);
		output.accept(COCONUT_LEAF_STAIRS_ITEM);
		output.accept(COCONUT_LEAF_FENCE_ITEM);
		output.accept(COCONUT_LEAF_FENCE_GATE_ITEM);
		output.accept(COCONUT_LEAF_DOOR_ITEM);
		output.accept(COCONUT_LEAF_TRAPDOOR_ITEM);
		// --- Cây 3D Trang Trí & Quặng ---
		output.accept(BANANA_TRUNK_ITEM);
		output.accept(BANANA_LEAVES_ITEM);
		output.accept(DONG_LEAF_PLANT_ITEM);
		output.accept(SALT_ORE_ITEM);
		output.accept(DEEPSLATE_SALT_ORE_ITEM);
	}
}
