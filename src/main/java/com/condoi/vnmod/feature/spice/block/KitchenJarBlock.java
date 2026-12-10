package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.KitchenJarBlockEntity;
import com.condoi.vnmod.feature.spice.item.BastingBrushItem;
import com.condoi.vnmod.feature.spice.item.KitchenJarItem;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.GlassLiquid;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Unified 3D Glass Kitchen Jar block (Hũ Thủy Tinh / Hũ Dầu Ăn / Hũ Mỡ Hành):
 * - Single block & item using {@link #CONTENTS} blockstate property + {@link KitchenJarBlockEntity} uses.
 * - Always preserves exact contents & uses NBT when mined, broken, pushed, or Shift+Right-Clicked!
 */
public class KitchenJarBlock extends Block implements EntityBlock {
	public enum JarContents implements StringRepresentable {
		EMPTY("empty"),
		OIL("oil"),
		SCALLION_OIL("scallion_oil"),
		SHRIMP_PASTE("shrimp_paste"),
		SOY_MILK("soy_milk"),
		CHILI_SAUCE("chili_sauce"),
		CHILI_SALT("chili_salt"),
		SHRIMP_CHILI_SALT("shrimp_chili_salt"),
		COCONUT_MILK("coconut_milk");

		private final String name;

		JarContents(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public static final EnumProperty<JarContents> CONTENTS = EnumProperty.create("contents", JarContents.class);
	private static final VoxelShape SHAPE = Block.box(4.5, 0.0, 4.5, 11.5, 10.0, 11.5);

	public KitchenJarBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any().setValue(CONTENTS, JarContents.EMPTY));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CONTENTS);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new KitchenJarBlockEntity(pos, state);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof KitchenJarBlockEntity be) {
			JarContents contents = KitchenJarItem.getContents(stack);
			if (state.getValue(CONTENTS) != contents) {
				level.setBlock(pos, state.setValue(CONTENTS, contents), Block.UPDATE_ALL);
			}
			be.setUses(KitchenJarItem.getUses(stack));
		}
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		return handleItemUse(stack, state, level, pos, player, hand);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		return ModRegistry.toItemInteraction(handleItemUse(stack, state, level, pos, player, hand));
	}
	*///?}

	private InteractionResult handleItemUse(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
		// Fill placed Empty Glass Jar with Muối Ớt or Muối Ớt Tôm!
		if (state.getValue(CONTENTS) == JarContents.EMPTY && (stack.is(SpiceFeature.CHILI_SALT) || stack.is(SpiceFeature.SHRIMP_CHILI_SALT))) {
			if (!level.isClientSide() && level.getBlockEntity(pos) instanceof KitchenJarBlockEntity be) {
				boolean isShrimp = stack.is(SpiceFeature.SHRIMP_CHILI_SALT);
				JarContents target = isShrimp ? JarContents.SHRIMP_CHILI_SALT : JarContents.CHILI_SALT;
				int maxUses = isShrimp ? KitchenJarItem.SHRIMP_CHILI_SALT_MAX_USES : KitchenJarItem.CHILI_SALT_MAX_USES;
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				level.setBlock(pos, state.setValue(CONTENTS, target), Block.UPDATE_ALL);
				be.setUses(maxUses);
				level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.7f, 1.25f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable(isShrimp
							? "message.vnmod.jar.filled_shrimp_chili_salt"
							: "message.vnmod.jar.filled_chili_salt"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		// Pour Cold Soy Milk Cup from placed Soy Milk Jar using an empty Glass Cup!
		if (state.getValue(CONTENTS) == JarContents.SOY_MILK
				&& stack.is(TeaSetFeature.GLASS_CUP.asItem())
				&& GlassCupItem.getLiquid(stack) == GlassLiquid.NONE) {
			if (!level.isClientSide() && level.getBlockEntity(pos) instanceof KitchenJarBlockEntity be) {
				int rem = be.getUses() > 0 ? be.getUses() : KitchenJarItem.SOY_MILK_MAX_USES;
				if (!ModRegistry.isCreative(player)) {
					stack.shrink(1);
					rem--;
					if (rem <= 0) {
						be.setUses(0);
						level.setBlock(pos, state.setValue(CONTENTS, JarContents.EMPTY), Block.UPDATE_ALL);
					} else {
						be.setUses(rem);
					}
				}
				int ice = Math.max(1, GlassCupItem.getIceUses(stack));
				ModRegistry.giveItem(player, GlassCupItem.createStack(ice, GlassLiquid.COLD_SOY_MILK));
				level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.75f, 1.2f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.soy_milk_jar.poured_cold", Math.max(0, rem)), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		if (state.getValue(CONTENTS) == JarContents.SCALLION_OIL
				&& stack.is(SpiceFeature.BASTING_BRUSH)
				&& !BastingBrushItem.isCoated(stack)) {
			if (!level.isClientSide() && level.getBlockEntity(pos) instanceof KitchenJarBlockEntity be) {
				int cur = be.getUses() > 0 ? be.getUses() : KitchenJarItem.SCALLION_OIL_MAX_USES;
				BastingBrushItem.setCoated(stack, true);
				if (!ModRegistry.isCreative(player)) {
					int next = cur - 1;
					if (next <= 0) {
						be.setUses(0);
						level.setBlock(pos, state.setValue(CONTENTS, JarContents.EMPTY), Block.UPDATE_ALL);
					} else {
						be.setUses(next);
					}
				}
				level.playSound(null, pos, SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, 0.7f, 1.3f);
				if (level instanceof ServerLevel sl) {
					sl.sendParticles(ParticleTypes.COMPOSTER, pos.getX() + 0.5, pos.getY() + 0.65, pos.getZ() + 0.5, 4, 0.1, 0.05, 0.1, 0.01);
				}
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.brush.dipped"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}
		return ModRegistry.tryWithEmptyHand();
	}

	public static InteractionResult handleShiftPickup(Player player, Level level, BlockPos pos, InteractionHand hand) {
		if (hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof KitchenJarBlock)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof KitchenJarBlockEntity be) {
			ItemStack jarStack = be.toJarItem(state);
			be.markPickedUp();
			level.removeBlock(pos, false);
			ModRegistry.giveItem(player, jarStack);
			level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.65f, 1.25f);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		return handleShiftPickup(player, level, pos, InteractionHand.MAIN_HAND);
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof KitchenJarBlockEntity be && !be.isPickedUp()) {
			boolean hasContents = state.getValue(CONTENTS) != JarContents.EMPTY;
			if (!ModRegistry.isCreative(player) || hasContents) {
				ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, be.toJarItem(state));
				drop.setDefaultPickUpDelay();
				level.addFreshEntity(drop);
			}
			be.markPickedUp();
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	//? if <1.21.5 {
	/*@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof KitchenJarBlockEntity be && !be.isPickedUp()) {
			be.markPickedUp();
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5, be.toJarItem(state));
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	*///?}
}
