package com.condoi.vnmod.feature.spice.block;
import net.minecraft.server.level.ServerPlayer;
import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
//? if >=1.21.5 {
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
//?} else {
/*import net.minecraft.world.level.block.LeavesBlock;
*///?}
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * True 3D Banana Crown Block (Tán Lá Chuối 3D):
 * - Break with Silk Touch (Mềm Mại) -> drops 1 Tán Lá Chuối block
 * - Break or right-click natural crown with 3 mod knives (Small/Slicing/Cleaver) or any Sword -> drops 5-9 Lá Chuối
 * - Break with bare hand or any other item -> vanishes (drops nothing!)
 */
//? if >=1.21.5 {
public class BananaLeavesBlock extends TintedParticleLeavesBlock {
	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

	public BananaLeavesBlock(Properties properties) {
		super(0.01f, properties);
	}
//?} else {
/*public class BananaLeavesBlock extends LeavesBlock {
	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

	public BananaLeavesBlock(Properties properties) {
		super(properties);
	}
*///?}

	private static boolean isKnifeOrSword(ItemStack stack) {
		if (stack.isEmpty()) return false;
		return stack.is(SpiceFeature.SMALL_KITCHEN_KNIFE)
				|| stack.is(SpiceFeature.SLICING_KNIFE)
				|| stack.is(SpiceFeature.CLEAVER_KNIFE)
				|| stack.is(ItemTags.SWORDS);
	}

	static boolean hasSilkTouch(Level level, ItemStack stack) {
		if (stack.isEmpty()) return false;
		var holder = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.SILK_TOUCH).orElse(null);
		return holder != null && EnchantmentHelper.getItemEnchantmentLevel(holder, stack) > 0;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	//? if >=26.3 {
	@Override
	public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack tool) {
		super.playerDestroy(level, player, pos, state, blockEntity, tool);
		//?} else {
	/*@Override
	public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack tool) {
		super.playerDestroy(level, player, pos, state, blockEntity, tool);
	*///?}
		if (level.isClientSide() || ModRegistry.isCreative(player)) {
			return;
		}
		if (hasSilkTouch(level, tool)) {
			Block.popResource(level, pos, new ItemStack(SpiceFeature.BANANA_LEAVES_ITEM, 1));
		} else if (!state.getValue(PERSISTENT) && isKnifeOrSword(tool)) {
			int leavesCount = 5 + level.getRandom().nextInt(5); // 5-9 lá chuối
			Block.popResource(level, pos, new ItemStack(SpiceFeature.BANANA_LEAF, leavesCount));
		}
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!state.getValue(PERSISTENT) && isKnifeOrSword(stack)) {
			if (!level.isClientSide() && level instanceof ServerLevel sl) {
				int leavesCount = 5 + sl.getRandom().nextInt(5); // 5-9 lá chuối
				Block.popResource(sl, pos, new ItemStack(SpiceFeature.BANANA_LEAF, leavesCount));
				sl.removeBlock(pos, false);
				sl.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.9f, 1.0f);
				if (!ModRegistry.isCreative(player) && stack.isDamageableItem()) {
					stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
				}
			}
			return InteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!state.getValue(PERSISTENT) && isKnifeOrSword(stack)) {
			if (!level.isClientSide() && level instanceof ServerLevel sl) {
				int leavesCount = 5 + sl.getRandom().nextInt(5);
				Block.popResource(sl, pos, new ItemStack(SpiceFeature.BANANA_LEAF, leavesCount));
				sl.removeBlock(pos, false);
				sl.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.9f, 1.0f);
				if (!ModRegistry.isCreative(player) && stack.isDamageableItem()) {
					stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
				}
			}
			return ItemInteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}
	*///?}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return super.isRandomlyTicking(state) || !state.getValue(PERSISTENT);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		super.randomTick(state, level, pos, random);
		if (!level.getBlockState(pos).is(this)) {
			return;
		}
		if (state.getValue(PERSISTENT) || random.nextInt(120) != 0) {
			return;
		}
		BlockPos topTrunk = pos.below();
		if (!level.getBlockState(topTrunk).is(SpiceFeature.BANANA_TRUNK)) {
			return;
		}
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			BlockPos check = topTrunk.relative(dir);
			if (level.getBlockState(check).is(SpiceFeature.BANANA_BUNCH)) {
				return;
			}
		}
		Direction[] dirs = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
		Direction chosen = dirs[random.nextInt(dirs.length)];
		BlockPos hangPos = topTrunk.relative(chosen);
		if (level.getBlockState(hangPos).isAir() && level.getBlockState(hangPos.below()).isAir()) {
			level.setBlock(hangPos, SpiceFeature.BANANA_BUNCH.defaultBlockState()
					.setValue(BananaBunchBlock.AGE, 0)
					.setValue(BananaBunchBlock.FACING, chosen), Block.UPDATE_ALL);
		}
	}
}
