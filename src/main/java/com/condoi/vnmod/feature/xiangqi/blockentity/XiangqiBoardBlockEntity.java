package com.condoi.vnmod.feature.xiangqi.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.xiangqi.VillagerXiangqiHandler;
import com.condoi.vnmod.feature.xiangqi.XiangqiBoardRegistry;
import com.condoi.vnmod.feature.xiangqi.XiangqiFeature;
import com.condoi.vnmod.feature.xiangqi.logic.XiangqiBoardState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

import java.util.UUID;

public class XiangqiBoardBlockEntity extends BlockEntity {
    private final XiangqiBoardState state = new XiangqiBoardState();
    private int selectedIndex = -1;

    private UUID redPlayerId;
    private UUID blackPlayerId;
    private boolean redIsHuman;
    private boolean blackIsHuman;
    private int moveCount;
    private boolean rentalPaid;

    public XiangqiBoardBlockEntity(BlockPos pos, BlockState blockState) {
        super(XiangqiFeature.XIANGQI_BOARD_BE, pos, blockState);
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        if (level instanceof ServerLevel serverLevel) {
            XiangqiBoardRegistry.trackBoard(serverLevel, worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level != null) {
            XiangqiBoardRegistry.untrackBoard(level, worldPosition);
        }
        super.setRemoved();
    }

    public XiangqiBoardState getGameState() {
        return state;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int idx) {
        this.selectedIndex = idx;
        syncToClient();
    }

    public UUID getRedPlayerId() {
        return redPlayerId;
    }

    public UUID getBlackPlayerId() {
        return blackPlayerId;
    }

    public boolean isRedHuman() {
        return redIsHuman;
    }

    public boolean isBlackHuman() {
        return blackIsHuman;
    }

    public boolean hasHumanPlayer() {
        return redIsHuman || blackIsHuman;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public void incrementMoveCount() {
        this.moveCount++;
    }

    public boolean isRentalPaid() {
        return rentalPaid;
    }

    public void setRentalPaid(boolean rentalPaid) {
        this.rentalPaid = rentalPaid;
    }

    public void cleanupDisconnectedPlayers(ServerLevel level) {
        if (redPlayerId != null && !VillagerXiangqiHandler.isEntityValidParticipant(level, redPlayerId, worldPosition)) {
            redPlayerId = null;
            redIsHuman = false;
        }
        if (blackPlayerId != null && !VillagerXiangqiHandler.isEntityValidParticipant(level, blackPlayerId, worldPosition)) {
            blackPlayerId = null;
            blackIsHuman = false;
        }
    }

    public boolean hasOpenAiSlot() {
        if (state.isGameOver()) return false;
        return redPlayerId == null || blackPlayerId == null;
    }

    public boolean assignVillagerSlot(UUID villagerId) {
        if (villagerId.equals(redPlayerId) || villagerId.equals(blackPlayerId)) return true;
        if (redPlayerId == null) {
            redPlayerId = villagerId;
            redIsHuman = false;
            return true;
        }
        if (blackPlayerId == null) {
            blackPlayerId = villagerId;
            blackIsHuman = false;
            return true;
        }
        return false;
    }

    public void releasePlayer(UUID id) {
        if (id != null && id.equals(redPlayerId)) {
            redPlayerId = null;
            redIsHuman = false;
        }
        if (id != null && id.equals(blackPlayerId)) {
            blackPlayerId = null;
            blackIsHuman = false;
        }
    }

    /** Khi Player đi một nước cờ -> tự nhận phe vừa đi và giữ dân làng ở phe đối diện */
    public void onHumanMoved(Player player, boolean movedRedSide) {
        UUID pid = player.getUUID();
        this.moveCount++;
        if (movedRedSide) {
            if (redPlayerId != null && !redIsHuman && blackPlayerId == null) {
                blackPlayerId = redPlayerId;
                blackIsHuman = false;
            }
            redPlayerId = pid;
            redIsHuman = true;
            if (pid.equals(blackPlayerId)) {
                blackPlayerId = null;
                blackIsHuman = false;
            }
        } else {
            if (blackPlayerId != null && !blackIsHuman && redPlayerId == null) {
                redPlayerId = blackPlayerId;
                redIsHuman = false;
            }
            blackPlayerId = pid;
            blackIsHuman = true;
            if (pid.equals(redPlayerId)) {
                redPlayerId = null;
                redIsHuman = false;
            }
        }
    }

    public void resetGame() {
        state.reset();
        selectedIndex = -1;
        moveCount = 0;
        rentalPaid = false;
        syncToClient();
    }

    public void resetGameKeepPlayers() {
        state.reset();
        selectedIndex = -1;
        moveCount = 0;
        rentalPaid = false;
        UUID tmpId = redPlayerId;
        boolean tmpHuman = redIsHuman;
        redPlayerId = blackPlayerId;
        redIsHuman = blackIsHuman;
        blackPlayerId = tmpId;
        blackIsHuman = tmpHuman;
        syncToClient();
    }

    public void syncToClient() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    //? if >=1.21.6 {
    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("Board", com.mojang.serialization.Codec.BYTE_BUFFER, java.nio.ByteBuffer.wrap(state.getRawBoard()));
        output.putBoolean("RedTurn", state.isRedTurn());
        output.putInt("Selected", selectedIndex);
        output.putInt("LastFrom", state.getLastFrom());
        output.putInt("LastTo", state.getLastTo());
        output.putInt("MoveCount", moveCount);
        output.putBoolean("RentalPaid", rentalPaid);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.read("Board", com.mojang.serialization.Codec.BYTE_BUFFER).ifPresent(buf -> {
            byte[] arr = new byte[buf.remaining()];
            buf.get(arr);
            state.loadRawBoard(arr);
        });
        state.setRedTurn(input.getBooleanOr("RedTurn", true));
        selectedIndex = input.getIntOr("Selected", -1);
        state.setLastMove(input.getIntOr("LastFrom", -1), input.getIntOr("LastTo", -1));
        moveCount = input.getIntOr("MoveCount", 0);
        rentalPaid = input.getBooleanOr("RentalPaid", false);
    }
    //?} else {
	/*@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putByteArray("Board", state.getRawBoard());
		tag.putBoolean("RedTurn", state.isRedTurn());
		tag.putInt("Selected", selectedIndex);
		tag.putInt("LastFrom", state.getLastFrom());
		tag.putInt("LastTo", state.getLastTo());
		tag.putInt("MoveCount", moveCount);
		tag.putBoolean("RentalPaid", rentalPaid);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		byte[] loadedBoard = com.condoi.vnmod.feature.xiangqi.item.XiangqiBoardItem.getBoardBytes(tag);
		if (loadedBoard.length == XiangqiBoardState.SIZE) {
			state.loadRawBoard(loadedBoard);
		}
		state.setRedTurn(ModRegistry.getBool(tag, "RedTurn", true));
		selectedIndex = ModRegistry.getInt(tag, "Selected", -1);
		state.setLastMove(
				ModRegistry.getInt(tag, "LastFrom", -1),
				ModRegistry.getInt(tag, "LastTo", -1)
		);
		moveCount = ModRegistry.getInt(tag, "MoveCount", 0);
		rentalPaid = ModRegistry.getBool(tag, "RentalPaid", false);
	}
	*///?}

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}