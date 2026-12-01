package com.condoi.vnmod.feature.teaset.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.item.ThermosFlaskItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
//? if >=1.21.5 {
import net.minecraft.core.component.DataComponentGetter;
//?}
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * BlockEntity for a placed Rang Dong thermos flask preserving its boiling-water charges (0..3 teapots).
 */
public class ThermosFlaskBlockEntity extends BlockEntity {
	private static final String TAG_CHARGES = "HotWater";

	private int charges = 0;

	public ThermosFlaskBlockEntity(BlockPos pos, BlockState state) {
		super(TeaSetFeature.THERMOS_FLASK_BE, pos, state);
	}

	public int getCharges() {
		return charges;
	}

	public void setCharges(int charges) {
		this.charges = Mth.clamp(charges, 0, ThermosFlaskItem.MAX_CHARGES);
		setChanged();
	}

	public boolean tryConsumeOne() {
		if (charges <= 0) {
			return false;
		}
		charges--;
		setChanged();
		return true;
	}

	public void loadFromStack(ItemStack stack) {
		this.charges = ThermosFlaskItem.getCharges(stack);
		setChanged();
	}

	public ItemStack toItemStack() {
		ItemStack stack = new ItemStack(TeaSetFeature.THERMOS_FLASK);
		if (charges > 0) {
			ThermosFlaskItem.setCharges(stack, charges);
		}
		return stack;
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		charges = Mth.clamp(input.getIntOr(TAG_CHARGES, 0), 0, ThermosFlaskItem.MAX_CHARGES);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt(TAG_CHARGES, charges);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		charges = Mth.clamp(ModRegistry.getInt(tag, TAG_CHARGES, 0), 0, ThermosFlaskItem.MAX_CHARGES);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt(TAG_CHARGES, charges);
	}
	*///?}

	//? if >=1.21.5 {
	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		applyChargesFromData(components.get(DataComponents.CUSTOM_DATA));
	}
	//?} else {
	/*@Override
	protected void applyImplicitComponents(BlockEntity.DataComponentInput components) {
		super.applyImplicitComponents(components);
		applyChargesFromData(components.get(DataComponents.CUSTOM_DATA));
	}
	*///?}

	private void applyChargesFromData(CustomData data) {
		if (data != null) {
			charges = Mth.clamp(ModRegistry.getInt(data.copyTag(), TAG_CHARGES, 0), 0, ThermosFlaskItem.MAX_CHARGES);
		}
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder builder) {
		super.collectImplicitComponents(builder);
		if (charges > 0) {
			CompoundTag tag = new CompoundTag();
			tag.putInt(TAG_CHARGES, charges);
			builder.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		}
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveCustomOnly(registries);
	}
}
