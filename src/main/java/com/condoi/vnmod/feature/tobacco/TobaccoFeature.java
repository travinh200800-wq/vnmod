package com.condoi.vnmod.feature.tobacco;

import com.condoi.vnmod.core.ModFeature;
import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.block.VnCropBlock;
import com.condoi.vnmod.feature.tobacco.block.BambooPipeBlock;
import com.condoi.vnmod.feature.tobacco.block.TobaccoJarBlock;
import com.condoi.vnmod.feature.tobacco.blockentity.BambooPipeBlockEntity;
import com.condoi.vnmod.feature.tobacco.blockentity.TobaccoJarBlockEntity;
import com.condoi.vnmod.feature.tobacco.item.BambooPipeItem;
import com.condoi.vnmod.feature.tobacco.item.CigaretteItem;
import com.condoi.vnmod.feature.tobacco.item.CigaretteItem.EffectSpec;
import com.condoi.vnmod.feature.tobacco.item.CigaretteItem.Profile;
import com.condoi.vnmod.feature.tobacco.item.CigarettePackItem;
import com.condoi.vnmod.feature.tobacco.item.RusticTobaccoPouchItem;
import com.condoi.vnmod.feature.tobacco.item.TobaccoJarItem;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;
import java.util.function.Supplier;

/**
 * Tobacco & Rustic Tobacco feature module:
 * Wild forest plants -> harvest leaves & seeds -> dry/shred -> roll/pack cigarettes or smoke with bamboo pipe.
 */
public final class TobaccoFeature implements ModFeature {
	public static final TobaccoFeature INSTANCE = new TobaccoFeature();

	private static final int CIGARETTE_STACK_SIZE = 20;

	private static final VoxelShape[] TOBACCO_SHAPES = new VoxelShape[]{
			Block.box(2.5, 0.0, 2.5, 13.5, 5.0, 13.5),
			Block.box(0.5, 0.0, 0.5, 15.5, 11.0, 15.5),
			Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0),
			Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0),
			Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)
	};

	private static final VoxelShape[] RUSTIC_SHAPES = new VoxelShape[]{
			Block.box(3.0, 0.0, 3.0, 13.0, 4.0, 13.0),
			Block.box(1.0, 0.0, 1.0, 15.0, 9.0, 15.0),
			Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0),
			Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0),
			Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)
	};

	// Virginia tobacco (Thuốc lá)
	public static Block TOBACCO_CROP;
	public static Item TOBACCO_SEEDS;
	public static Item FRESH_TOBACCO_LEAF;
	public static Item DRIED_TOBACCO_LEAF;

	// Rustic tobacco (Thuốc lào)
	public static Block RUSTIC_TOBACCO_CROP;
	public static Item RUSTIC_TOBACCO_SEEDS;
	public static Item FRESH_RUSTIC_TOBACCO_LEAF;
	public static Item RUSTIC_TOBACCO_SHREDDED;
	public static Item RUSTIC_TOBACCO_POUCH;
	public static Block TOBACCO_JAR_BLOCK;
	public static BlockEntityType<TobaccoJarBlockEntity> TOBACCO_JAR_BE;
	public static Item TOBACCO_JAR;
	public static Block BAMBOO_PIPE_BLOCK;
	public static BlockEntityType<BambooPipeBlockEntity> BAMBOO_PIPE_BE;
	public static Item BAMBOO_PIPE;

	// Cigarettes & Packs
	public static Item CIGARETTE;
	public static Item CIGARETTE_CLASSIC;
	public static Item CIGARETTE_MENTHOL;
	public static Item CIGARETTE_BERRY;
	public static Item CIGARETTE_BLACK;

	public static Item PACK_RED;
	public static Item PACK_GOLD;
	public static Item PACK_MENTHOL;
	public static Item PACK_BERRY;
	public static Item PACK_BLACK;

	private TobaccoFeature() {
	}

	@Override
	public String id() {
		return "tobacco";
	}

	@Override
	public void register() {
		TOBACCO_CROP = ModRegistry.registerBlock(
				"tobacco_crop",
				props -> new VnCropBlock(props, () -> TOBACCO_SEEDS, () -> FRESH_TOBACCO_LEAF, TOBACCO_SHAPES),
				cropProperties()
		);

		TOBACCO_SEEDS = ModRegistry.registerBlockItem(
				"tobacco_seeds",
				TOBACCO_CROP,
				ModRegistry.compostableLow(new Item.Properties())
		);
		ModRegistry.registerCompostable(TOBACCO_SEEDS, 0.3f);

		FRESH_TOBACCO_LEAF = ModRegistry.registerItem(
				"fresh_tobacco_leaf",
				props -> new Item(ModRegistry.compostableMedium(props))
		);
		ModRegistry.registerCompostable(FRESH_TOBACCO_LEAF, 0.5f);

		DRIED_TOBACCO_LEAF = ModRegistry.registerItem(
				"dried_tobacco_leaf",
				props -> new Item(ModRegistry.compostableLow(props))
		);
		ModRegistry.registerCompostable(DRIED_TOBACCO_LEAF, 0.3f);

		RUSTIC_TOBACCO_CROP = ModRegistry.registerBlock(
				"rustic_tobacco_crop",
				props -> new VnCropBlock(props, () -> RUSTIC_TOBACCO_SEEDS, () -> FRESH_RUSTIC_TOBACCO_LEAF, RUSTIC_SHAPES),
				cropProperties()
		);

		RUSTIC_TOBACCO_SEEDS = ModRegistry.registerBlockItem(
				"rustic_tobacco_seeds",
				RUSTIC_TOBACCO_CROP,
				ModRegistry.compostableLow(new Item.Properties())
		);
		ModRegistry.registerCompostable(RUSTIC_TOBACCO_SEEDS, 0.3f);

		FRESH_RUSTIC_TOBACCO_LEAF = ModRegistry.registerItem(
				"fresh_rustic_tobacco_leaf",
				props -> new Item(ModRegistry.compostableMedium(props))
		);
		ModRegistry.registerCompostable(FRESH_RUSTIC_TOBACCO_LEAF, 0.5f);

		RUSTIC_TOBACCO_SHREDDED = ModRegistry.registerItem(
				"rustic_tobacco_shredded",
				props -> new Item(ModRegistry.compostableLow(props))
		);
		ModRegistry.registerCompostable(RUSTIC_TOBACCO_SHREDDED, 0.3f);

		RUSTIC_TOBACCO_POUCH = ModRegistry.registerItem(
				"rustic_tobacco_pouch",
				props -> new RusticTobaccoPouchItem(props.stacksTo(1))
		);

		TOBACCO_JAR_BLOCK = ModRegistry.registerBlock(
				"tobacco_jar",
				TobaccoJarBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.TERRACOTTA_BROWN)
						.strength(0.9f)
						.noOcclusion()
						.sound(SoundType.DECORATED_POT)
		);

		TOBACCO_JAR_BE = ModRegistry.registerBlockEntity(
				"tobacco_jar",
				TobaccoJarBlockEntity::new,
				TOBACCO_JAR_BLOCK
		);

		TOBACCO_JAR = ModRegistry.registerCustomBlockItem(
				"tobacco_jar",
				props -> new TobaccoJarItem(TOBACCO_JAR_BLOCK, props.stacksTo(1))
		);

		BAMBOO_PIPE_BLOCK = ModRegistry.registerBlock(
				"bamboo_pipe",
				BambooPipeBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.WOOD)
						.strength(0.6f)
						.noOcclusion()
						.sound(SoundType.BAMBOO)
		);

		BAMBOO_PIPE_BE = ModRegistry.registerBlockEntity(
				"bamboo_pipe",
				BambooPipeBlockEntity::new,
				BAMBOO_PIPE_BLOCK
		);

		BAMBOO_PIPE = ModRegistry.registerCustomBlockItem(
				"bamboo_pipe",
				props -> new BambooPipeItem(BAMBOO_PIPE_BLOCK, props.stacksTo(1))
		);

		CIGARETTE = registerCigarette(
				"cigarette",
				new Profile(
						"tooltip.vnmod.cigarette.effect.handrolled",
						List.of(
								new EffectSpec(MobEffects.HASTE, 300, 0),
								new EffectSpec(MobEffects.SPEED, 200, 0)
						),
						400
				)
		);

		CIGARETTE_CLASSIC = registerCigarette(
				"cigarette_classic",
				new Profile(
						"tooltip.vnmod.cigarette.effect.classic",
						List.of(
								new EffectSpec(MobEffects.HASTE, 400, 0),
								new EffectSpec(MobEffects.RESISTANCE, 240, 0)
						),
						400
				)
		);

		CIGARETTE_MENTHOL = registerCigarette(
				"cigarette_menthol",
				new Profile(
						"tooltip.vnmod.cigarette.effect.menthol",
						List.of(
								new EffectSpec(MobEffects.SPEED, 300, 1),
								new EffectSpec(MobEffects.JUMP_BOOST, 300, 0)
						),
						400
				)
		);

		CIGARETTE_BERRY = registerCigarette(
				"cigarette_berry",
				new Profile(
						"tooltip.vnmod.cigarette.effect.berry",
						List.of(
								new EffectSpec(MobEffects.REGENERATION, 160, 0),
								new EffectSpec(MobEffects.SPEED, 300, 0)
						),
						300
				)
		);

		CIGARETTE_BLACK = registerCigarette(
				"cigarette_black",
				new Profile(
						"tooltip.vnmod.cigarette.effect.black",
						List.of(
								new EffectSpec(MobEffects.STRENGTH, 300, 0),
								new EffectSpec(MobEffects.HASTE, 240, 1),
								new EffectSpec(MobEffects.NIGHT_VISION, 400, 0)
						),
						240
				)
		);

		PACK_RED = registerPack("pack_red", () -> CIGARETTE_CLASSIC);
		PACK_GOLD = registerPack("pack_gold", () -> CIGARETTE_CLASSIC);
		PACK_MENTHOL = registerPack("pack_menthol", () -> CIGARETTE_MENTHOL);
		PACK_BERRY = registerPack("pack_berry", () -> CIGARETTE_BERRY);
		PACK_BLACK = registerPack("pack_black", () -> CIGARETTE_BLACK);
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

	private static Item registerCigarette(String id, Profile profile) {
		return ModRegistry.registerItem(
				id,
				props -> new CigaretteItem(props.stacksTo(CIGARETTE_STACK_SIZE), profile)
		);
	}

	private static Item registerPack(String id, Supplier<Item> cigaretteSupplier) {
		return ModRegistry.registerItem(
				id,
				props -> new CigarettePackItem(
						props.stacksTo(1).durability(CigarettePackItem.CAPACITY),
						cigaretteSupplier
				)
		);
	}

	@Override
	public void appendCreativeTabItems(CreativeModeTab.Output output) {
		output.accept(TOBACCO_SEEDS);
		output.accept(FRESH_TOBACCO_LEAF);
		output.accept(DRIED_TOBACCO_LEAF);

		output.accept(RUSTIC_TOBACCO_SEEDS);
		output.accept(FRESH_RUSTIC_TOBACCO_LEAF);
		output.accept(RUSTIC_TOBACCO_SHREDDED);
		output.accept(RUSTIC_TOBACCO_POUCH);
		output.accept(TOBACCO_JAR);
		output.accept(BAMBOO_PIPE);

		output.accept(CIGARETTE);
		output.accept(CIGARETTE_CLASSIC);
		output.accept(CIGARETTE_MENTHOL);
		output.accept(CIGARETTE_BERRY);
		output.accept(CIGARETTE_BLACK);

		output.accept(PACK_RED);
		output.accept(PACK_GOLD);
		output.accept(PACK_MENTHOL);
		output.accept(PACK_BERRY);
		output.accept(PACK_BLACK);
	}
}
