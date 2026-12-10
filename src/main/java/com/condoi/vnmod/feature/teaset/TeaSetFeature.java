package com.condoi.vnmod.feature.teaset;

import com.condoi.vnmod.core.ModFeature;
import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.block.VnCropBlock;
import com.condoi.vnmod.feature.teaset.block.AluminumTeapotBlock;
import com.condoi.vnmod.feature.teaset.block.DryingTrayBlock;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock;
import com.condoi.vnmod.feature.teaset.block.PlasticStoolBlock;
import com.condoi.vnmod.feature.teaset.block.PlasticTableBlock;
import com.condoi.vnmod.feature.teaset.block.PlateBlock;
import com.condoi.vnmod.feature.teaset.block.TeaBoxBlock;
import com.condoi.vnmod.feature.teaset.block.TeaCartBlock;
import com.condoi.vnmod.feature.teaset.block.TeaTrayBlock;
import com.condoi.vnmod.feature.teaset.block.TeacupBlock;
import com.condoi.vnmod.feature.teaset.block.ThermosFlaskBlock;
import com.condoi.vnmod.feature.teaset.block.WaterJugBlock;
import com.condoi.vnmod.feature.teaset.blockentity.AluminumTeapotBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.DryingTrayBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.PlasticTableBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.PlateBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.TeaBoxBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.TeaCartBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.TeaTrayBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.ThermosFlaskBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.WaterJugBlockEntity;
import com.condoi.vnmod.feature.teaset.entity.SeatEntity;
import com.condoi.vnmod.feature.teaset.item.AluminumTeapotItem;
import com.condoi.vnmod.feature.teaset.item.FireStarterItem;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.GlassLiquid;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import com.condoi.vnmod.feature.teaset.item.TeaBoxItem;
import com.condoi.vnmod.feature.teaset.item.TeaCartItem;
import com.condoi.vnmod.feature.teaset.item.TeacupItem;
import com.condoi.vnmod.feature.teaset.item.ThermosFlaskItem;
import com.condoi.vnmod.feature.teaset.item.WaterJugItem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Vietnamese sidewalk tea & drying culture feature:
 * Tea farming, sun-drying bamboo tray, sunflower seeds & snack plate, fire starters,
 * aluminum teapot + Rang Dong thermos flask, tin tea box, furniture, and sidewalk tea cart.
 */
public final class TeaSetFeature implements ModFeature {
	public static final TeaSetFeature INSTANCE = new TeaSetFeature();

	private static final VoxelShape[] TEA_BUSH_SHAPES = new VoxelShape[]{
			Block.box(4.0, 0.0, 4.0, 12.0, 5.5, 12.0),
			Block.box(3.0, 0.0, 3.0, 13.0, 9.0, 13.0),
			Block.box(2.5, 0.0, 2.5, 13.5, 12.5, 13.5),
			Block.box(1.5, 0.0, 1.5, 14.5, 15.0, 14.5),
			Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0)
	};

	// Tea farming & snacks
	public static Block TEA_BUSH;
	public static Item TEA_SEEDS;
	public static Item FRESH_TEA_LEAF;
	public static Item DRIED_TEA_LEAVES;
	public static Item FRESH_SUNFLOWER_SEEDS;
	public static Item SUNFLOWER_SEEDS;

	// Fire starters & drying/thermos utilities
	public static Item MATCHBOX;
	public static Item GAS_LIGHTER;
	public static Block DRYING_TRAY;
	public static Block PLATE;
	public static Block THERMOS_FLASK;
	public static Block WATER_JUG_20L;
	public static Block GLASS_CUP;

	// Furniture & tea ware
	public static Block PLASTIC_STOOL_RED;
	public static Block PLASTIC_TABLE_RED;
	public static Block TEA_TRAY;
	public static Block ALUMINUM_TEAPOT;
	public static Block TEACUP;
	public static Block TEA_BOX;
	public static Block TEA_CART;

	public static BlockEntityType<DryingTrayBlockEntity> DRYING_TRAY_BE;
	public static BlockEntityType<PlateBlockEntity> PLATE_BE;
	public static BlockEntityType<ThermosFlaskBlockEntity> THERMOS_FLASK_BE;
	public static BlockEntityType<WaterJugBlockEntity> WATER_JUG_BE;
	public static BlockEntityType<TeaTrayBlockEntity> TEA_TRAY_BE;
	public static BlockEntityType<PlasticTableBlockEntity> PLASTIC_TABLE_BE;
	public static BlockEntityType<AluminumTeapotBlockEntity> ALUMINUM_TEAPOT_BE;
	public static BlockEntityType<TeaBoxBlockEntity> TEA_BOX_BE;
	public static BlockEntityType<TeaCartBlockEntity> TEA_CART_BE;
	public static EntityType<SeatEntity> SEAT_ENTITY;

	private TeaSetFeature() {
	}

	@Override
	public String id() {
		return "teaset";
	}

	@Override
	public void register() {
		TEA_BUSH = ModRegistry.registerBlock(
				"tea_bush",
				props -> new VnCropBlock(props, () -> TEA_SEEDS, () -> FRESH_TEA_LEAF, TEA_BUSH_SHAPES),
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.PLANT)
						.noCollision()
						.randomTicks()
						.instabreak()
						.sound(SoundType.CROP)
						//? if >=26.3 {
						.pushReaction(PushReaction.POPPED)
						//?} else {
						/*.pushReaction(PushReaction.DESTROY)
						*///?}
		);

		TEA_SEEDS = ModRegistry.registerBlockItem(
				"tea_seeds",
				TEA_BUSH,
				ModRegistry.compostableLow(new Item.Properties())
		);
		ModRegistry.registerCompostable(TEA_SEEDS, 0.3f);

		FRESH_TEA_LEAF = ModRegistry.registerItem(
				"fresh_tea_leaf",
				props -> new Item(ModRegistry.compostableMedium(props))
		);
		ModRegistry.registerCompostable(FRESH_TEA_LEAF, 0.5f);

		DRIED_TEA_LEAVES = ModRegistry.registerItem(
				"dried_tea_leaves",
				props -> new Item(ModRegistry.compostableLow(props))
		);
		ModRegistry.registerCompostable(DRIED_TEA_LEAVES, 0.3f);

		FRESH_SUNFLOWER_SEEDS = ModRegistry.registerItem(
				"fresh_sunflower_seeds",
				props -> new Item(ModRegistry.compostableLow(props))
		);
		ModRegistry.registerCompostable(FRESH_SUNFLOWER_SEEDS, 0.3f);

		SUNFLOWER_SEEDS = ModRegistry.registerItem(
				"sunflower_seeds",
				props -> new Item(props.food(new FoodProperties.Builder()
						.nutrition(1)
						.saturationModifier(0.2f)
						.alwaysEdible()
						.build()))
		);

		MATCHBOX = ModRegistry.registerItem(
				"matchbox",
				props -> new FireStarterItem(props.stacksTo(1).durability(20), "tooltip.vnmod.matchbox.guide")
		);

		GAS_LIGHTER = ModRegistry.registerItem(
				"gas_lighter",
				props -> new FireStarterItem(props.stacksTo(1).durability(64), "tooltip.vnmod.gas_lighter.guide")
		);

		DRYING_TRAY = ModRegistry.registerBlockWithItem(
				"drying_tray",
				DryingTrayBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.WOOD)
						.strength(0.4f)
						.noOcclusion()
						.sound(SoundType.BAMBOO),
				new Item.Properties()
		);

		PLATE = ModRegistry.registerBlockWithItem(
				"plate",
				PlateBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.SNOW)
						.strength(0.35f)
						.noOcclusion()
						.sound(SoundType.DECORATED_POT),
				new Item.Properties().stacksTo(16)
		);

		THERMOS_FLASK = ModRegistry.registerBlock(
				"thermos_flask",
				ThermosFlaskBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.COLOR_RED)
						.strength(0.8f)
						.noOcclusion()
						.sound(SoundType.METAL)
		);
		ModRegistry.registerCustomBlockItem(
				"thermos_flask",
				props -> new ThermosFlaskItem(THERMOS_FLASK, props.stacksTo(1))
		);

		WATER_JUG_20L = ModRegistry.registerBlock(
				"water_jug_20l",
				WaterJugBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.COLOR_LIGHT_BLUE)
						.strength(0.9f)
						.noOcclusion()
						.sound(SoundType.GLASS)
		);
		ModRegistry.registerCustomBlockItem(
				"water_jug_20l",
				props -> new WaterJugItem(WATER_JUG_20L, props.stacksTo(1))
		);

		GLASS_CUP = ModRegistry.registerBlock(
				"glass_cup",
				GlassCupBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.NONE)
						.strength(0.25f)
						.noOcclusion()
						.sound(SoundType.GLASS)
		);
		ModRegistry.registerCustomBlockItem(
				"glass_cup",
				props -> new GlassCupItem(GLASS_CUP, props.stacksTo(16))
		);

		PLASTIC_STOOL_RED = ModRegistry.registerBlockWithItem(
				"plastic_stool_red",
				PlasticStoolBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.COLOR_RED)
						.strength(0.6f)
						.noOcclusion()
						.sound(SoundType.WOOD),
				new Item.Properties()
		);

		PLASTIC_TABLE_RED = ModRegistry.registerBlockWithItem(
				"plastic_table_red",
				PlasticTableBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.COLOR_RED)
						.strength(0.8f)
						.noOcclusion()
						.sound(SoundType.WOOD),
				new Item.Properties()
		);

		TEA_TRAY = ModRegistry.registerBlockWithItem(
				"tea_tray",
				TeaTrayBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.METAL)
						.strength(0.7f)
						.noOcclusion()
						.sound(SoundType.METAL),
				new Item.Properties()
		);

		ALUMINUM_TEAPOT = ModRegistry.registerBlock(
				"aluminum_teapot",
				AluminumTeapotBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.METAL)
						.strength(0.5f)
						.noOcclusion()
						.sound(SoundType.METAL)
		);
		ModRegistry.registerCustomBlockItem(
				"aluminum_teapot",
				props -> new AluminumTeapotItem(ALUMINUM_TEAPOT, props.stacksTo(1))
		);

		TEACUP = ModRegistry.registerBlock(
				"teacup",
				TeacupBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.SNOW)
						.strength(0.3f)
						.noOcclusion()
						.sound(SoundType.DECORATED_POT)
		);
		ModRegistry.registerCustomBlockItem(
				"teacup",
				props -> new TeacupItem(TEACUP, props.stacksTo(16))
		);

		TEA_BOX = ModRegistry.registerBlock(
				"tea_box",
				TeaBoxBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.COLOR_GREEN)
						.strength(1.0f)
						.noOcclusion()
						.sound(SoundType.METAL)
		);
		ModRegistry.registerCustomBlockItem(
				"tea_box",
				props -> new TeaBoxItem(TEA_BOX, props.stacksTo(1))
		);

		TEA_CART = ModRegistry.registerBlock(
				"tea_cart",
				TeaCartBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.METAL)
						.strength(1.5f)
						.noOcclusion()
						.lightLevel(state -> state.getValue(TeaCartBlock.LIT) ? 12 : 0)
						.sound(SoundType.METAL)
		);
		ModRegistry.registerCustomBlockItem(
				"tea_cart",
				props -> new TeaCartItem(TEA_CART, props.stacksTo(1))
		);

		DRYING_TRAY_BE = ModRegistry.registerBlockEntity("drying_tray", DryingTrayBlockEntity::new, DRYING_TRAY);
		PLATE_BE = ModRegistry.registerBlockEntity("plate", PlateBlockEntity::new, PLATE);
		THERMOS_FLASK_BE = ModRegistry.registerBlockEntity("thermos_flask", ThermosFlaskBlockEntity::new, THERMOS_FLASK);
		WATER_JUG_BE = ModRegistry.registerBlockEntity("water_jug_20l", WaterJugBlockEntity::new, WATER_JUG_20L);
		TEA_TRAY_BE = ModRegistry.registerBlockEntity("tea_tray", TeaTrayBlockEntity::new, TEA_TRAY);
		PLASTIC_TABLE_BE = ModRegistry.registerBlockEntity("plastic_table_red", PlasticTableBlockEntity::new, PLASTIC_TABLE_RED);
		ALUMINUM_TEAPOT_BE = ModRegistry.registerBlockEntity("aluminum_teapot", AluminumTeapotBlockEntity::new, ALUMINUM_TEAPOT);
		TEA_BOX_BE = ModRegistry.registerBlockEntity("tea_box", TeaBoxBlockEntity::new, TEA_BOX);
		TEA_CART_BE = ModRegistry.registerBlockEntity("tea_cart", TeaCartBlockEntity::new, TEA_CART);

		SEAT_ENTITY = ModRegistry.registerEntity(
				"seat",
				SeatEntity::new,
				MobCategory.MISC,
				builder -> builder
						.sized(0.01f, 0.01f)
						.noSummon()
						.fireImmune()
						.clientTrackingRange(5)
						.updateInterval(20)
		);
	}

	public static void handleBlockEntityLoad(BlockEntity blockEntity, ServerLevel serverLevel) {
		if (blockEntity instanceof TeaCartBlockEntity) {
			TeaStallRegistry.trackCart(serverLevel, blockEntity.getBlockPos());
		} else if (blockEntity instanceof TeaTrayBlockEntity || blockEntity instanceof PlasticTableBlockEntity) {
			TeaStallRegistry.trackStallAnchor(serverLevel, blockEntity.getBlockPos());
		}
	}

	public static void handleOpenTeaCartChest(ServerPlayer player, BlockPos targetPos) {
		BlockState targetState = player.level().getBlockState(targetPos);
		BlockPos mainPos = targetState.getBlock() instanceof TeaCartBlock
				? TeaCartBlock.getMainPos(targetPos, targetState)
				: targetPos;
		//? if >=1.21.11 {
		boolean inRange = player.isWithinBlockInteractionRange(targetPos, 1.0);
		//?} else {
		/*boolean inRange = player.canInteractWithBlock(targetPos, 1.0);
		*///?}
		if (!player.isSpectator()
				&& inRange
				&& player.level().getBlockEntity(mainPos) instanceof TeaCartBlockEntity cart) {
			player.openMenu(cart);
			player.level().playSound(null, mainPos, SoundEvents.SHULKER_BOX_OPEN, SoundSource.BLOCKS,
					0.7f, player.level().getRandom().nextFloat() * 0.1f + 0.9f);
		}
	}

	public static InteractionResult handleSunflowerRightClick(Player player, Level level, BlockPos pos) {
		if (player.isSpectator()) {
			return InteractionResult.PASS;
		}
		BlockState state = level.getBlockState(pos);
		if (!state.is(Blocks.SUNFLOWER)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			BlockPos lowerPos = state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
			BlockPos upperPos = lowerPos.above();
			if (level.getBlockState(upperPos).is(Blocks.SUNFLOWER)) {
				level.removeBlock(upperPos, false);
			}
			if (level.getBlockState(lowerPos).is(Blocks.SUNFLOWER)) {
				level.removeBlock(lowerPos, false);
			}
			int count = 3 + level.getRandom().nextInt(3);
			ModRegistry.giveItem(player, new ItemStack(FRESH_SUNFLOWER_SEEDS, count));
			level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 0.9f, 1.15f);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendCreativeTabItems(CreativeModeTab.Output output) {
		output.accept(TEA_SEEDS);
		output.accept(FRESH_TEA_LEAF);
		output.accept(DRIED_TEA_LEAVES);
		output.accept(FRESH_SUNFLOWER_SEEDS);
		output.accept(SUNFLOWER_SEEDS);

		output.accept(MATCHBOX);
		output.accept(GAS_LIGHTER);
		output.accept(THERMOS_FLASK);
		output.accept(WATER_JUG_20L);
		output.accept(GLASS_CUP);
		output.accept(GlassCupItem.createStack(3, GlassLiquid.NONE));
		output.accept(GlassCupItem.createStack(0, GlassLiquid.WATER));
		output.accept(GlassCupItem.createStack(3, GlassLiquid.WATER));
		output.accept(GlassCupItem.createStack(0, GlassLiquid.TEA));
		output.accept(GlassCupItem.createStack(3, GlassLiquid.TEA));
		output.accept(GlassCupItem.createStack(0, GlassLiquid.SWEET_TEA));
		output.accept(GlassCupItem.createStack(3, GlassLiquid.SWEET_TEA));
		output.accept(PLATE);

		output.accept(PLASTIC_STOOL_RED);
		output.accept(PLASTIC_TABLE_RED);
		output.accept(TEA_TRAY);
		output.accept(ALUMINUM_TEAPOT);
		output.accept(TEACUP);
		output.accept(TEA_BOX);
		output.accept(TEA_CART);
	}
}
