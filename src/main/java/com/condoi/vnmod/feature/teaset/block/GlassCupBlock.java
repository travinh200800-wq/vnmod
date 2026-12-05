package com.condoi.vnmod.feature.teaset.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.item.AluminumTeapotItem;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import com.condoi.vnmod.feature.teaset.item.TeacupItem;
import com.condoi.vnmod.feature.teaset.item.WaterJugItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Glass cup block (Ly Thủy Tinh) supporting 3-use ice + filtered water + sugar + hot tea mixing:
 * Ice (lasts 3 pours) + Filtered Water (from 20L jug) + 1 Hot Tea -> Trà Đá; + Sugar -> Trà Đường.
 */
public class GlassCupBlock extends Block {
	public enum GlassLiquid implements StringRepresentable {
		NONE("none"),
		WATER("water"),
		SUGAR("sugar"),
		TEA("tea"),
		SWEET_TEA("sweet_tea"),
		HOT_SOY_MILK("hot_soy_milk"),
		COLD_SOY_MILK("cold_soy_milk");

		private final String name;

		GlassLiquid(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public static final int MAX_ICE_USES = 3;

	public record MixOutcome(boolean changed, int iceUses, GlassLiquid liquid, Component message) {
	}

	public static final IntegerProperty ICE_USES = IntegerProperty.create("ice_uses", 0, MAX_ICE_USES);
	public static final EnumProperty<GlassLiquid> LIQUID = EnumProperty.create("liquid", GlassLiquid.class);
	private static final VoxelShape SHAPE = Block.box(6.2, 0.0, 6.2, 9.8, 4.4, 9.8);

	public GlassCupBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any()
				.setValue(ICE_USES, 0)
				.setValue(LIQUID, GlassLiquid.NONE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ICE_USES, LIQUID);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		ItemStack stack = context.getItemInHand();
		return defaultBlockState()
				.setValue(ICE_USES, GlassCupItem.getIceUses(stack))
				.setValue(LIQUID, GlassCupItem.getLiquid(stack));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		return handleItemUse(stack, state, level, pos, player, hand, hitResult);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		return ModRegistry.toItemInteraction(handleItemUse(stack, state, level, pos, player, hand, hitResult));
	}
	*///?}

	private InteractionResult handleItemUse(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		int iceUses = state.getValue(ICE_USES);
		GlassLiquid liquid = state.getValue(LIQUID);
		MixOutcome outcome = tryMixIngredient(level, pos, player, hand, stack, iceUses, liquid);
		if (outcome == null) {
			return ModRegistry.tryWithEmptyHand();
		}
		if (!level.isClientSide()) {
			if (outcome.changed()) {
				level.setBlock(pos, state.setValue(ICE_USES, outcome.iceUses()).setValue(LIQUID, outcome.liquid()), Block.UPDATE_ALL);
			}
			if (outcome.message() != null) {
				sendActionBar(player, outcome.message());
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			BlockHitResult hitResult
	) {
		GlassLiquid liquid = state.getValue(LIQUID);
		if (liquid == GlassLiquid.NONE) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			int iceUses = state.getValue(ICE_USES);
			GlassCupItem.drinkEffects(level, player, iceUses > 0, liquid);
			int nextIce = GlassCupItem.afterDrinkIceUses(iceUses);
			level.setBlock(pos, state.setValue(ICE_USES, nextIce).setValue(LIQUID, GlassLiquid.NONE), Block.UPDATE_ALL);
		}
		return InteractionResult.SUCCESS;
	}

	/**
	 * Shared mixing helper reused across standalone GlassCupBlock, PlateBlock, TeaTray, PlasticTable, and TeaCart.
	 * Returns null when the held item is unrelated to glass mixing.
	 */
	public static MixOutcome tryMixIngredient(
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			ItemStack stack,
			int iceUses,
			GlassLiquid liquid
	) {
		boolean consume = !ModRegistry.isCreative(player);

		// 1. Add Ice (Ice / Packed Ice / Blue Ice) -> grants 3 iced pours
		if (stack.is(Items.ICE) || stack.is(Items.PACKED_ICE) || stack.is(Items.BLUE_ICE)) {
			if (iceUses >= MAX_ICE_USES) {
				return new MixOutcome(false, iceUses, liquid, Component.translatable("message.vnmod.glass_cup.already_ice"));
			}
			if (!level.isClientSide()) {
				if (consume) {
					stack.shrink(1);
				}
				level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.7f, 1.3f);
			}
			return new MixOutcome(true, MAX_ICE_USES, liquid, Component.translatable("message.vnmod.glass_cup.added_ice"));
		}

		// 2. Pour filtered water from 20L Water Jug or Water Bottle
		if (stack.is(TeaSetFeature.WATER_JUG_20L.asItem())) {
			if (liquid != GlassLiquid.NONE) {
				return new MixOutcome(false, iceUses, liquid, Component.translatable("message.vnmod.glass_cup.has_liquid"));
			}
			if (WaterJugItem.getWater(stack) <= 0) {
				return new MixOutcome(false, iceUses, liquid, Component.translatable("message.vnmod.water_jug.empty"));
			}
			if (!level.isClientSide()) {
				if (consume) {
					WaterJugItem.tryConsume(stack, 1);
				}
				level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.25f);
			}
			return new MixOutcome(true, iceUses, GlassLiquid.WATER, Component.translatable("message.vnmod.glass_cup.added_water"));
		}

		if (stack.is(Items.POTION)) {
			if (liquid != GlassLiquid.NONE) {
				return new MixOutcome(false, iceUses, liquid, Component.translatable("message.vnmod.glass_cup.has_liquid"));
			}
			if (!level.isClientSide()) {
				if (consume) {
					stack.shrink(1);
					ModRegistry.giveItem(player, new ItemStack(Items.GLASS_BOTTLE));
				}
				level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.25f);
			}
			return new MixOutcome(true, iceUses, GlassLiquid.WATER, Component.translatable("message.vnmod.glass_cup.added_water"));
		}

		// 3. Add Sugar (Water -> Sugar Water, Iced Tea -> Sweet Iced Tea)
		if (stack.is(Items.SUGAR)) {
			if (liquid == GlassLiquid.NONE) {
				return new MixOutcome(false, iceUses, liquid, Component.translatable("message.vnmod.glass_cup.need_water_first"));
			}
			if (liquid == GlassLiquid.SUGAR || liquid == GlassLiquid.SWEET_TEA) {
				return new MixOutcome(false, iceUses, liquid, Component.translatable("message.vnmod.glass_cup.already_sweet"));
			}
			GlassLiquid next = (liquid == GlassLiquid.WATER) ? GlassLiquid.SUGAR : GlassLiquid.SWEET_TEA;
			if (!level.isClientSide()) {
				if (consume) {
					stack.shrink(1);
				}
				level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.5f, 1.4f);
			}
			Component msg = Component.translatable(next == GlassLiquid.SWEET_TEA
					? "message.vnmod.glass_cup.made_sweet_tea"
					: "message.vnmod.glass_cup.added_sugar");
			return new MixOutcome(true, iceUses, next, msg);
		}

		// 4. Pour 1 serving of hot brewed tea (Teacup OR Aluminum Teapot):
		// accepts filtered/sugar water OR a glass with leftover ice (direct refill!)
		boolean isFilledTeacup = stack.is(TeaSetFeature.TEACUP.asItem()) && TeacupItem.isFilled(stack);
		boolean isBrewedTeapot = stack.is(TeaSetFeature.ALUMINUM_TEAPOT.asItem()) && AluminumTeapotItem.getServings(stack) > 0;
		if (isFilledTeacup || isBrewedTeapot) {
			boolean canPourOnRemainingIce = (liquid == GlassLiquid.NONE && iceUses > 0);
			if (liquid != GlassLiquid.WATER && liquid != GlassLiquid.SUGAR && !canPourOnRemainingIce) {
				return new MixOutcome(false, iceUses, liquid, Component.translatable(
						liquid == GlassLiquid.NONE
								? "message.vnmod.glass_cup.need_water_for_tea"
								: "message.vnmod.glass_cup.has_liquid"));
			}
			if (!level.isClientSide()) {
				if (isFilledTeacup) {
					if (consume) {
						stack.shrink(1);
						ModRegistry.giveItem(player, new ItemStack(TeaSetFeature.TEACUP));
					}
				} else {
					if (consume) {
						AluminumTeapotItem.setServings(stack, AluminumTeapotItem.getServings(stack) - 1);
					}
				}
				level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.15f);
			}
			GlassLiquid next = (liquid == GlassLiquid.SUGAR) ? GlassLiquid.SWEET_TEA : GlassLiquid.TEA;
			Component msg = Component.translatable(next == GlassLiquid.SWEET_TEA
					? "message.vnmod.glass_cup.made_sweet_tea"
					: "message.vnmod.glass_cup.made_iced_tea");
			return new MixOutcome(true, iceUses, next, msg);
		}

		return null;
	}

	public static boolean canPourHotTea(ItemStack cup, boolean allowColdEmptyGlass) {
		if (!cup.is(TeaSetFeature.GLASS_CUP.asItem())) {
			return false;
		}
		GlassLiquid liq = GlassCupItem.getLiquid(cup);
		return liq == GlassLiquid.WATER
				|| liq == GlassLiquid.SUGAR
				|| (liq == GlassLiquid.NONE && (GlassCupItem.hasIce(cup) || allowColdEmptyGlass));
	}

	public static ItemStack pourHotTeaIntoGlass(ItemStack cup) {
		GlassLiquid next = (GlassCupItem.getLiquid(cup) == GlassLiquid.SUGAR)
				? GlassLiquid.SWEET_TEA
				: GlassLiquid.TEA;
		return GlassCupItem.createStack(GlassCupItem.getIceUses(cup), next);
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
