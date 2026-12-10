package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.RiceMortarBlockEntity;
import com.condoi.vnmod.feature.spice.item.RoastedRiceItem;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.List;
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
 * Traditional Vietnamese Stone Rice Mortar (Cối Giã Gạo):
 * 1) Add Rice Seeds / Rice Panicles (up to 16 per batch)
 * 2) Pound with Wooden Pestle -> Brown Rice (Gạo Lứt)
 * 3) Pound again with Wooden Pestle -> White Rice (Gạo Trắng)
 * 4) Right-click empty hand to collect!
 */
public class RiceMortarBlock extends Block implements EntityBlock {
	public enum MortarContent implements StringRepresentable {
		EMPTY("empty"),
		PADDY("paddy"),
		BROWN_RICE("brown_rice"),
		WHITE_RICE("white_rice"),
		GLUTINOUS_PADDY("glutinous_paddy"),
		GLUTINOUS_RICE("glutinous_rice"),
		BROKEN_RICE("broken_rice"),
		RICE_FLOUR("rice_flour"),
		ROASTED_RICE("roasted_rice"),
		THINH("thinh"),
		PEPPER("pepper"),
		GROUND_PEPPER("ground_pepper"),
		COARSE_SALT("coarse_salt"),
		SALT("salt"),
		SOYBEAN("soybean"),
		GROUND_SOYBEAN("ground_soybean"),
		DRIED_CHILI("dried_chili"),
		CHILI_POWDER("chili_powder"),
		FRESH_CHILI("fresh_chili"),
		GROUND_CHILI("ground_chili"),
		CHILI_SALT_MIX("chili_salt_mix"),
		CHILI_SALT("chili_salt"),
		SHRIMP_SALT_MIX("shrimp_salt_mix"),
		RAW_SHRIMP_CHILI_SALT("raw_shrimp_chili_salt"),
		SHRIMP_CHILI_SALT("shrimp_chili_salt"),
		PEANUT_SHELL("peanut_shell"),
		PEANUT_KERNEL("peanut_kernel");

		private final String name;

		MortarContent(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public static final EnumProperty<MortarContent> CONTENT = EnumProperty.create("content", MortarContent.class);
	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 12.6, 14.0);

	public RiceMortarBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any().setValue(CONTENT, MortarContent.EMPTY));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CONTENT);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new RiceMortarBlockEntity(pos, state);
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
		if (!(level.getBlockEntity(pos) instanceof RiceMortarBlockEntity be)) {
			return ModRegistry.tryWithEmptyHand();
		}
		boolean consume = !ModRegistry.isCreative(player);

		// 1. Pound with Wooden Pestle!
		if (stack.is(SpiceFeature.WOODEN_PESTLE)) {
			MortarContent cur = be.getContent();
			if (cur == MortarContent.PADDY || cur == MortarContent.BROWN_RICE || cur == MortarContent.WHITE_RICE || cur == MortarContent.BROKEN_RICE || cur == MortarContent.ROASTED_RICE || cur == MortarContent.PEPPER || cur == MortarContent.COARSE_SALT || cur == MortarContent.SOYBEAN || cur == MortarContent.DRIED_CHILI || cur == MortarContent.FRESH_CHILI || cur == MortarContent.CHILI_SALT_MIX || cur == MortarContent.SHRIMP_SALT_MIX || cur == MortarContent.PEANUT_SHELL || cur == MortarContent.GLUTINOUS_PADDY) {
				if (!level.isClientSide()) {
					int res = be.poundOnce();
					level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.9f, 0.85f + level.getRandom().nextFloat() * 0.2f);
					level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.45f, 0.95f);
					if (level instanceof ServerLevel sl) {
						sl.sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 0.78, pos.getZ() + 0.5, 5, 0.14, 0.08, 0.14, 0.04);
					}
					if (res == 1) {
						level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.5f, 1.25f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.brown_ready", be.getCount()), true);
						}
					} else if (res == 2) {
						level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.45f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.white_ready", be.getCount()), true);
						}
					} else if (res == 3) {
						level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.5f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.thinh_ready", be.getCount()), true);
						}
					} else if (res == 4) {
						level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.4f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.pepper_ready", be.getCount()), true);
						}
					} else if (res == 5) {
						level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.45f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.salt_ready", be.getCount()), true);
						}
					} else if (res == 6) {
						level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.45f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.soybean_ready", be.getCount()), true);
						}
					} else if (res == 7) {
						level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.35f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.broken_rice_ready", be.getCount()), true);
						}
					} else if (res == 8) {
						level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.5f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.rice_flour_ready", be.getCount()), true);
						}
					} else if (res == 9) {
						level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.45f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.chili_powder_ready", be.getCount()), true);
						}
					} else if (res == 10) {
						level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.45f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.ground_chili_ready", be.getCount()), true);
						}
					} else if (res == 11) {
						level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.45f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.chili_salt_ready", be.getCount()), true);
						}
					} else if (res == 12) {
						level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.5f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.shrimp_chili_salt_ready", be.getCount()), true);
						}
					} else if (res == 13) {
						level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.6f, 1.45f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.peanut_shelled", be.getCount()), true);
						}
					} else if (res == -2) {
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.shrimp_salt_missing", be.getMissingShrimpSaltText()), true);
						}
					} else if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.pounding",
								be.getPounds(), RiceMortarBlockEntity.POUNDS_PER_STAGE), true);
					}
				}
				return InteractionResult.SUCCESS;
			}
		}

		// 1b. Warn if trying to pound Hot Roasted Rice directly
		if (RoastedRiceItem.isHot(stack)) {
			if (!level.isClientSide() && player instanceof ServerPlayer sp) {
				sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.need_cool"), true);
			}
			return InteractionResult.SUCCESS;
		}

		// 1c. Multi-ingredient Muối Ớt (Muối + Ớt) & Muối Ớt Tôm (Tôm Khô + Muối + Ớt + Đường + Bột Ngọt)!
		if (be.canAcceptSpiceSaltMix(stack)) {
			if (!level.isClientSide() && be.tryAddSpiceSaltMix(stack, consume)) {
				level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.7f, 1.25f);
				if (player instanceof ServerPlayer sp) {
					MortarContent now = be.getContent();
					if (now == MortarContent.CHILI_SALT_MIX) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.chili_salt_mix_ready"), true);
					} else if (now == MortarContent.SHRIMP_SALT_MIX) {
						if (be.isShrimpSaltReadyToPound()) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.shrimp_salt_mix_ready"), true);
						} else {
							sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.shrimp_salt_missing", be.getMissingShrimpSaltText()), true);
						}
					}
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 2. Add Paddy (Rice Seeds / Panicle), Brown Rice, or Cooled Roasted Rice to pound!
		if (stack.is(SpiceFeature.RICE_SEEDS) || stack.is(SpiceFeature.RICE_PANICLE)
				|| stack.is(SpiceFeature.GLUTINOUS_RICE_SEEDS) || stack.is(SpiceFeature.GLUTINOUS_RICE_PANICLE)
				|| stack.is(SpiceFeature.BROWN_RICE) || stack.is(SpiceFeature.WHITE_RICE) || stack.is(SpiceFeature.BROKEN_RICE)
				|| RoastedRiceItem.isCooled(stack) || stack.is(SpiceFeature.BLACK_PEPPER) || stack.is(SpiceFeature.PINK_PEPPERCORN)
				|| stack.is(SpiceFeature.COARSE_SALT) || stack.is(SpiceFeature.SOYBEAN) || stack.is(SpiceFeature.DRIED_CHILI) || stack.is(SpiceFeature.CHILI_PEPPER) || stack.is(SpiceFeature.SALT) || stack.is(SpiceFeature.DRIED_SHRIMP) || stack.is(SpiceFeature.PEANUT)) {
			if (!level.isClientSide() && be.tryAddInput(stack, consume)) {
				level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.7f, 1.2f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.added",
							be.getCount(), RiceMortarBlockEntity.MAX_BATCH), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		return ModRegistry.tryWithEmptyHand();
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof RiceMortarBlockEntity be) || be.isEmpty()) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			List<ItemStack> items = be.takeAllItems();
			if (!items.isEmpty()) {
				for (ItemStack taken : items) {
					if (!taken.isEmpty()) ModRegistry.giveItem(player, taken);
				}
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7f, 1.15f);
			}
		}
		return InteractionResult.SUCCESS;
	}

	//? if <1.21.5 {
	/*@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof RiceMortarBlockEntity be && !be.isEmpty()) {
			for (ItemStack drop : be.takeAllItems()) {
				if (!drop.isEmpty()) {
					Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
				}
			}
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	*///?}
}
