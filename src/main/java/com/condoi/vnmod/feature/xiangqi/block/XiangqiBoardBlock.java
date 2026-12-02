package com.condoi.vnmod.feature.xiangqi.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.xiangqi.blockentity.XiangqiBoardBlockEntity;
import com.condoi.vnmod.feature.xiangqi.item.XiangqiBoardItem;
import com.condoi.vnmod.feature.xiangqi.logic.XiangqiBoardState;
import com.condoi.vnmod.feature.xiangqi.logic.XiangqiPiece;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
 *///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

public class XiangqiBoardBlock extends BaseEntityBlock {
    //? if <26.3 {
	/*public static final MapCodec<XiangqiBoardBlock> CODEC = simpleCodec(XiangqiBoardBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = Block.box(0.5, 0.0, 0.0, 15.5, 1.8, 16.0);

    public XiangqiBoardBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new XiangqiBoardBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    private static void sendActionBar(Player player, String text) {
        if (player instanceof ServerPlayer sp) {
            sp.sendSystemMessage(Component.literal(text), true);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof XiangqiBoardBlockEntity be)) {
            return InteractionResult.PASS;
        }

        // Shift + Chuột phải để xếp lại bàn cờ mới
        if (player.isShiftKeyDown()) {
            be.resetGame();
            level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.8f, 1.0f);
            sendActionBar(player, "§eĐã xếp lại bàn Cờ Tướng mới (Lượt Đỏ đi trước)");
            return InteractionResult.SUCCESS;
        }

        int clickedIdx = hitToBoardIndex(pos, state.getValue(FACING), hit.getLocation());
        if (clickedIdx < 0) return InteractionResult.PASS;

        XiangqiBoardState game = be.getGameState();
        if (game.isGameOver()) {
            sendActionBar(player, "§eVán cờ đã kết thúc! (Shift+Chuột phải để xếp bàn mới)");
            return InteractionResult.SUCCESS;
        }

        int selected = be.getSelectedIndex();
        byte clickedPiece = game.get(clickedIdx);

        // 1. Nếu chưa chọn quân -> chọn quân thuộc lượt hiện tại
        if (selected == -1) {
            if (clickedPiece != XiangqiPiece.EMPTY && XiangqiPiece.isRed(clickedPiece) == game.isRedTurn()) {
                be.setSelectedIndex(clickedIdx);
                level.playSound(null, pos, SoundEvents.WOOD_STEP, SoundSource.BLOCKS, 0.6f, 1.3f);
                sendActionBar(player, "§6Đang cầm: " + XiangqiPiece.vietnameseName(clickedPiece));
            }
            return InteractionResult.SUCCESS;
        }

        // 2. Bấm lại chính quân đang chọn -> bỏ chọn
        if (selected == clickedIdx) {
            be.setSelectedIndex(-1);
            level.playSound(null, pos, SoundEvents.WOOD_STEP, SoundSource.BLOCKS, 0.5f, 0.9f);
            return InteractionResult.SUCCESS;
        }

        // 3. Bấm sang quân khác cùng phe -> đổi quân chọn
        if (clickedPiece != XiangqiPiece.EMPTY && XiangqiPiece.isRed(clickedPiece) == game.isRedTurn()) {
            be.setSelectedIndex(clickedIdx);
            level.playSound(null, pos, SoundEvents.WOOD_STEP, SoundSource.BLOCKS, 0.6f, 1.3f);
            sendActionBar(player, "§6Đổi sang: " + XiangqiPiece.vietnameseName(clickedPiece));
            return InteractionResult.SUCCESS;
        }

        // 4. Thử đi quân tới ô đích (không nhắc chiếu, ăn thẳng Tướng là thắng)
        boolean movedRedSide = game.isRedTurn();
        if (game.makeMove(selected, clickedIdx)) {
            be.onHumanMoved(player, movedRedSide);
            be.setSelectedIndex(-1);
            level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.9f, 1.1f);

            if (!game.hasGeneral(false)) {
                sendActionBar(player, "§cĐỎ THẮNG! §e(Shift+Chuột phải để xếp bàn mới)");
            } else if (!game.hasGeneral(true)) {
                sendActionBar(player, "§7ĐEN THẮNG! §e(Shift+Chuột phải để xếp bàn mới)");
            } else {
                String turnText = game.isRedTurn() ? "§cĐỏ" : "§7Đen";
                sendActionBar(player, "§fĐến lượt " + turnText);
            }
        } else {
            sendActionBar(player, "§cNước đi không hợp lệ!");
        }
        return InteractionResult.SUCCESS;
    }

    /** Khi đập bàn cờ -> lưu toàn bộ thế cờ & số quân còn lại vào ItemStack rơi ra */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        ItemStack drop = new ItemStack(this);
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof XiangqiBoardBlockEntity chessBe) {
            CompoundTag tag = new CompoundTag();
            tag.putByteArray("Board", chessBe.getGameState().getRawBoard().clone());
            tag.putBoolean("RedTurn", chessBe.getGameState().isRedTurn());
            tag.putInt("LastFrom", chessBe.getGameState().getLastFrom());
            tag.putInt("LastTo", chessBe.getGameState().getLastTo());
            drop.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
        return List.of(drop);
    }

    /** Khi đặt bàn cờ xuống -> khôi phục đúng thế cờ & số quân đã lưu */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null && level.getBlockEntity(pos) instanceof XiangqiBoardBlockEntity chessBe) {
            CompoundTag tag = customData.copyTag();
            byte[] board = XiangqiBoardItem.getBoardBytes(tag);
            if (board.length == XiangqiBoardState.SIZE) {
                chessBe.getGameState().loadRawBoard(board);
                chessBe.getGameState().setRedTurn(ModRegistry.getBool(tag, "RedTurn", true));
                chessBe.getGameState().setLastMove(
                        ModRegistry.getInt(tag, "LastFrom", -1),
                        ModRegistry.getInt(tag, "LastTo", -1)
                );
                chessBe.syncToClient();
            }
        }
    }

    private static int hitToBoardIndex(BlockPos pos, Direction facing, Vec3 hitPos) {
        double lx = hitPos.x - pos.getX();
        double lz = hitPos.z - pos.getZ();

        double rx, rz;
        switch (facing) {
            case SOUTH -> { rx = 1.0 - lx; rz = 1.0 - lz; }
            case EAST  -> { rx = lz;       rz = 1.0 - lx; }
            case WEST  -> { rx = 1.0 - lz; rz = lx;       }
            default    -> { rx = lx;       rz = lz;       }
        }

        double mx = rx * 16.0;
        double mz = rz * 16.0;

        int col = (int) Math.round((mx - 2.3125) / 1.421875);
        int row = (int) Math.round((mz - 1.6015625) / 1.421875);

        if (col < 0 || col >= XiangqiBoardState.COLS || row < 0 || row >= XiangqiBoardState.ROWS) {
            return -1;
        }
        return XiangqiBoardState.index(col, row);
    }
}