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
import com.condoi.vnmod.feature.spice.block.FirewoodPileBlock;
import com.condoi.vnmod.feature.spice.blockentity.CookingPotBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.FirewoodPileBlockEntity;
import com.condoi.vnmod.feature.spice.item.CookingPotItem;
import com.condoi.vnmod.feature.spice.item.KitchenKnifeItem;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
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

	// Shallot & Scallion (Hành tím & Hành lá)
	public static Block SHALLOT_CROP;
	public static Item SHALLOT_SEEDS;
	public static Item SHALLOT;
	public static Item SCALLION;

	// Garlic (Tỏi)
	public static Block GARLIC_CROP;
	public static Item GARLIC_SEEDS;
	public static Item GARLIC;

	// Ginger (Gừng)
	public static Block GINGER_CROP;
	public static Item GINGER_SEEDS;
	public static Item GINGER;

	// Lemongrass (Sả)
	public static Block LEMONGRASS_CROP;
	public static Item LEMONGRASS_SEEDS;
	public static Item LEMONGRASS;
	public static Item LEMONGRASS_LEAF;

	// Galangal (Riềng)
	public static Block GALANGAL_CROP;
	public static Item GALANGAL_SEEDS;
	public static Item GALANGAL;

	// Turmeric (Nghệ)
	public static Block TURMERIC_CROP;
	public static Item TURMERIC_SEEDS;
	public static Item TURMERIC;

	// Garlic Chives (Hẹ)
	public static Block CHIVES_CROP;
	public static Item CHIVES_SEEDS;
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
	public static Item PINK_PEPPER_SEEDS;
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
	public static Item BURNT_CORN;

	// Firewood & Ember Roasting Pile (Đống Củi / Bếp Than Vùi Khoai)
	public static Block FIREWOOD_PILE;
	public static BlockEntityType<FirewoodPileBlockEntity> FIREWOOD_PILE_BE;

	// Kitchen Cookware & Cutting Boards (Nồi Luộc, Thớt Gỗ, Thớt Gỗ Tròn & Thớt Nhựa)
	public static Block COOKING_POT;
	public static Item COOKING_POT_ITEM;
	public static BlockEntityType<CookingPotBlockEntity> COOKING_POT_BE;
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

		// 2. Shallot & Scallion (Hành tím & Hành lá - thu được cả củ hành lẫn bó hành lá!)
		SHALLOT_CROP = ModRegistry.registerBlock("shallot_crop",
				props -> new ShallotCropBlock(props, () -> SHALLOT_SEEDS, () -> SCALLION, () -> SHALLOT, SHALLOT_SHAPES), cropProperties());
		SHALLOT_SEEDS = registerSeed("shallot_seeds", SHALLOT_CROP, 0.04f);
		SHALLOT = registerFood("shallot", 2, 0.3f, false);
		SCALLION = registerFood("scallion", 1, 0.2f, false);

		// 3. Garlic (Tỏi)
		GARLIC_CROP = ModRegistry.registerBlock("garlic_crop",
				props -> new VnCropBlock(props, () -> GARLIC_SEEDS, () -> GARLIC, GARLIC_SHAPES), cropProperties());
		GARLIC_SEEDS = registerSeed("garlic_seeds", GARLIC_CROP, 0.04f);
		GARLIC = registerFood("garlic", 2, 0.3f, false);

		// 4. Ginger (Gừng)
		GINGER_CROP = ModRegistry.registerBlock("ginger_crop",
				props -> new VnCropBlock(props, () -> GINGER_SEEDS, () -> GINGER, GINGER_SHAPES), cropProperties());
		GINGER_SEEDS = registerSeed("ginger_seeds", GINGER_CROP, 0.03f);
		GINGER = registerFood("ginger", 2, 0.3f, false);

		// 5. Lemongrass (Sả)
		LEMONGRASS_CROP = ModRegistry.registerBlock("lemongrass_crop",
				props -> new ShallotCropBlock(props, () -> LEMONGRASS_SEEDS, () -> LEMONGRASS, () -> LEMONGRASS_LEAF, LEMONGRASS_SHAPES), cropProperties());
		LEMONGRASS_SEEDS = registerSeed("lemongrass_seeds", LEMONGRASS_CROP, 0.03f);
		LEMONGRASS = registerFood("lemongrass", 1, 0.2f, false);
		LEMONGRASS_LEAF = registerFood("lemongrass_leaf", 1, 0.15f, false);

		// 6. Galangal (Riềng)
		GALANGAL_CROP = ModRegistry.registerBlock("galangal_crop",
				props -> new VnCropBlock(props, () -> GALANGAL_SEEDS, () -> GALANGAL, GALANGAL_SHAPES), cropProperties());
		GALANGAL_SEEDS = registerSeed("galangal_seeds", GALANGAL_CROP, 0.03f);
		GALANGAL = registerFood("galangal", 2, 0.3f, false);

		// 7. Turmeric (Nghệ)
		TURMERIC_CROP = ModRegistry.registerBlock("turmeric_crop",
				props -> new VnCropBlock(props, () -> TURMERIC_SEEDS, () -> TURMERIC, TURMERIC_SHAPES), cropProperties());
		TURMERIC_SEEDS = registerSeed("turmeric_seeds", TURMERIC_CROP, 0.03f);
		TURMERIC = registerFood("turmeric", 2, 0.3f, false);

		// 8. Chives (Hẹ)
		CHIVES_CROP = ModRegistry.registerBlock("chives_crop",
				props -> new VnCropBlock(props, () -> CHIVES_SEEDS, () -> CHIVES, CHIVES_SHAPES), cropProperties());
		CHIVES_SEEDS = registerSeed("chives_seeds", CHIVES_CROP, 0.03f);
		CHIVES = registerFood("chives", 1, 0.2f, false);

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
		GREEN_PEPPERCORN = registerFood("green_peppercorn", 1, 0.2f, true);
		RED_PEPPERCORN = registerFood("red_peppercorn", 1, 0.25f, true);
		BLACK_PEPPER = registerFood("black_pepper", 1, 0.2f, false);

		// 11. Pink Pepper Shrub (Cây Tiêu Hồng - giống cây bụi quả hồng riêng biệt)
		PINK_PEPPER_CROP = ModRegistry.registerBlock("pink_pepper_crop",
				props -> new VnCropBlock(props, () -> PINK_PEPPER_SEEDS, () -> PINK_PEPPERCORN, PINK_PEPPER_SHAPES), cropProperties());
		PINK_PEPPER_SEEDS = registerSeed("pink_pepper_seeds", PINK_PEPPER_CROP, 0.025f);
		PINK_PEPPERCORN = registerFood("pink_peppercorn", 1, 0.25f, true);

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
		BURNT_CORN = registerFood("burnt_corn", 2, 0.15f, false);

		// 13. Kitchen Cookware & Cutting Boards (Nồi, Thớt Gỗ, Thớt Gỗ Tròn & Thớt Nhựa)
		COOKING_POT = ModRegistry.registerBlock("cooking_pot", CookingPotBlock::new, potProperties());
		COOKING_POT_ITEM = ModRegistry.registerCustomBlockItem("cooking_pot", props -> new CookingPotItem(COOKING_POT, props));
		COOKING_POT_BE = ModRegistry.registerBlockEntity("cooking_pot", CookingPotBlockEntity::new, COOKING_POT);
		WOODEN_CUTTING_BOARD = ModRegistry.registerBlock("wooden_cutting_board",
				props -> new CuttingBoardBlock(props, 1.8), woodBoardProperties());
		WOODEN_CUTTING_BOARD_ITEM = ModRegistry.registerBlockItem("wooden_cutting_board", WOODEN_CUTTING_BOARD, new Item.Properties());

		ROUND_WOODEN_CUTTING_BOARD = ModRegistry.registerBlock("round_wooden_cutting_board",
				props -> new CuttingBoardBlock(props, 2.4), woodBoardProperties());
		ROUND_WOODEN_CUTTING_BOARD_ITEM = ModRegistry.registerBlockItem("round_wooden_cutting_board", ROUND_WOODEN_CUTTING_BOARD, new Item.Properties());

		PLASTIC_CUTTING_BOARD = ModRegistry.registerBlock("plastic_cutting_board",
				props -> new CuttingBoardBlock(props, 1.2), plasticBoardProperties());
		PLASTIC_CUTTING_BOARD_ITEM = ModRegistry.registerBlockItem("plastic_cutting_board", PLASTIC_CUTTING_BOARD, new Item.Properties());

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
		output.accept(CHILI_SEEDS);
		output.accept(CHILI_PEPPER);
		output.accept(SHALLOT_SEEDS);
		output.accept(SHALLOT);
		output.accept(SCALLION);
		output.accept(GARLIC_SEEDS);
		output.accept(GARLIC);
		output.accept(GINGER_SEEDS);
		output.accept(GINGER);
		output.accept(LEMONGRASS_SEEDS);
		output.accept(LEMONGRASS);
		output.accept(LEMONGRASS_LEAF);
		output.accept(GALANGAL_SEEDS);
		output.accept(GALANGAL);
		output.accept(TURMERIC_SEEDS);
		output.accept(TURMERIC);
		output.accept(CHIVES_SEEDS);
		output.accept(CHIVES);
		output.accept(LIME_SEEDS);
		output.accept(LIME_SAPLING);
		output.accept(LIME);
		output.accept(LIME_LEAF);
		output.accept(PEPPER_SEEDS);
		output.accept(GREEN_PEPPERCORN);
		output.accept(RED_PEPPERCORN);
		output.accept(BLACK_PEPPER);
		output.accept(PINK_PEPPER_SEEDS);
		output.accept(PINK_PEPPERCORN);
		output.accept(YELLOW_SWEET_POTATO);
		output.accept(PURPLE_SWEET_POTATO);
		output.accept(WHITE_SWEET_POTATO);
		output.accept(HONEY_SWEET_POTATO);
		output.accept(SWEET_POTATO_LEAVES);
		output.accept(CORN_SEEDS);
		output.accept(CORN);
	}

	public void appendFoodTabItems(CreativeModeTab.Output output) {
		output.accept(ROASTED_YELLOW_SWEET_POTATO);
		output.accept(ROASTED_PURPLE_SWEET_POTATO);
		output.accept(ROASTED_WHITE_SWEET_POTATO);
		output.accept(ROASTED_HONEY_SWEET_POTATO);
		output.accept(BURNT_SWEET_POTATO);
		output.accept(BOILED_YELLOW_SWEET_POTATO);
		output.accept(BOILED_PURPLE_SWEET_POTATO);
		output.accept(BOILED_WHITE_SWEET_POTATO);
		output.accept(BOILED_HONEY_SWEET_POTATO);
		output.accept(BOILED_CORN);
		output.accept(ROASTED_CORN);
		output.accept(BURNT_CORN);
	}

	public void appendKitchenwareTabItems(CreativeModeTab.Output output) {
		output.accept(COOKING_POT_ITEM);
		output.accept(WOODEN_CUTTING_BOARD_ITEM);
		output.accept(ROUND_WOODEN_CUTTING_BOARD_ITEM);
		output.accept(PLASTIC_CUTTING_BOARD_ITEM);
		output.accept(SMALL_KITCHEN_KNIFE);
		output.accept(SLICING_KNIFE);
		output.accept(CLEAVER_KNIFE);
	}
}
