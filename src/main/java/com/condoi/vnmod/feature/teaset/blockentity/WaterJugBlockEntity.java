package com.condoi.vnmod.feature.teaset.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.item.WaterJugItem;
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
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * BlockEntity for a placed 20L filtered water jug preserving its remaining liters across break/place.
 */
public class WaterJugBlockEntity extends BlockEntity {
	private static final String TAG_WATER = "WaterLiters";

	private int water = WaterJugItem.MAX_WATER;

	public WaterJugBlockEntity(BlockPos pos, BlockState state) {
		super(TeaSetFeature.WATER_JUG_BE, pos, state);
	}

	public int getWater() {
		return water;
	}

	public void setWater(int liters) {
		this.water = Mth.clamp(liters, 0, WaterJugItem.MAX_WATER);
		setChanged();
	}

	public boolean tryConsume(int liters) {
		if (water < liters) {
			return false;
		}
		water -= liters;
		setChanged();
		return true;
	}

	public int addWater(int liters) {
		int added = Math.min(liters, WaterJugItem.MAX_WATER - water);
		if (added > 0) {
			water += added;
			setChanged();
		}
		return added;
	}

	public void loadFromStack(ItemStack stack) {
		this.water = WaterJugItem.getWater(stack);
		setChanged();
	}

	public ItemStack toItemStack() {
		ItemStack stack = new ItemStack(TeaSetFeature.WATER_JUG_20L);
		WaterJugItem.setWater(stack, water);
		return stack;
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		water = Mth.clamp(input.getIntOr(TAG_WATER, WaterJugItem.MAX_WATER), 0, WaterJugItem.MAX_WATER);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt(TAG_WATER, water);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		water = Mth.clamp(ModRegistry.getInt(tag, TAG_WATER, WaterJugItem.MAX_WATER), 0, WaterJugItem.MAX_WATER);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt(TAG_WATER, water);
	}
	*///?}

	//? if >=1.21.5 {
	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		applyWaterFromData(components.get(DataComponents.CUSTOM_DATA));
	}
	//?} else {
	/*@Override
	protected void applyImplicitComponents(BlockEntity.DataComponentInput components) {
		super.applyImplicitComponents(components);
		applyWaterFromData(components.get(DataComponents.CUSTOM_DATA));
	}
	*///?}

	private void applyWaterFromData(CustomData data) {
		if (data != null && data.copyTag().contains(TAG_WATER)) {
			water = Mth.clamp(ModRegistry.getInt(data.copyTag(), TAG_WATER, WaterJugItem.MAX_WATER), 0, WaterJugItem.MAX_WATER);
		} else {
			water = WaterJugItem.MAX_WATER;
		}
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder builder) {
		super.collectImplicitComponents(builder);
		CompoundTag tag = new CompoundTag();
		tag.putInt(TAG_WATER, water);
		builder.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
	}
}
