package com.condoi.vnmod.feature.teaset.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.blockentity.CookingPotBlockEntity;
import com.condoi.vnmod.feature.teaset.TeaEffects;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.AluminumTeapotBlock;
import com.condoi.vnmod.feature.teaset.item.AluminumTeapotItem;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * BlockEntity for a placed aluminum teapot, handling water boiling, tea brewing progress,
 * boiling-water state for thermos refills, and brewed tea servings (0..24 cups).
 */
public class AluminumTeapotBlockEntity extends BlockEntity {
	private static final String TAG_WATER = "Water";
	private static final String TAG_BOILING_WATER = "BoilingWater";
	private static final String TAG_SERVINGS = "TeaServings";
	private static final String TAG_BREWING = "Brewing";
	private static final String TAG_BREW_PROGRESS = "BrewProgress";

	private boolean hasWater = false;
	private boolean hasBoilingWater = false;
	private int servings = 0;
	private boolean brewing = false;
	private int brewProgress = 0;

	public AluminumTeapotBlockEntity(BlockPos pos, BlockState state) {
		super(TeaSetFeature.ALUMINUM_TEAPOT_BE, pos, state);
	}

	public boolean hasWater() {
		return hasWater;
	}

	public void setHasWater(boolean hasWater) {
		this.hasWater = hasWater;
		if (hasWater) {
			this.hasBoilingWater = false;
			this.brewProgress = 0;
		}
		setChanged();
	}

	public boolean hasBoilingWater() {
		return hasBoilingWater;
	}

	public void setHasBoilingWater(boolean hasBoilingWater) {
		this.hasBoilingWater = hasBoilingWater;
		if (hasBoilingWater) {
			this.hasWater = false;
			this.brewing = false;
			this.brewProgress = 0;
		}
		setChanged();
	}

	public int getServings() {
		return servings;
	}

	public boolean isBrewing() {
		return brewing;
	}

	public boolean isHeatingWater() {
		return hasWater && !hasBoilingWater && !brewing && servings == 0 && brewProgress > 0;
	}

	public int getBrewPercent() {
		return Math.min(100, Math.round(brewProgress * 100.0f / AluminumTeapotItem.BREW_TIME_TICKS));
	}

	public void startBrewing() {
		this.brewing = true;
		// Preserve any progress already achieved while boiling plain water
		setChanged();
	}

	public void setServings(int servings) {
		this.servings = Math.clamp(servings, 0, AluminumTeapotItem.MAX_SERVINGS);
		if (this.servings > 0) {
			this.hasWater = false;
			this.hasBoilingWater = false;
			this.brewing = false;
			this.brewProgress = 0;
		}
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState state = getBlockState();
			if (state.getBlock() instanceof AluminumTeapotBlock) {
				boolean shouldBeFilled = this.servings > 0;
				if (state.getValue(AluminumTeapotBlock.FILLED) != shouldBeFilled) {
					level.setBlock(worldPosition, state.setValue(AluminumTeapotBlock.FILLED, shouldBeFilled), Block.UPDATE_ALL);
				}
			}
		}
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, AluminumTeapotBlockEntity potBe) {
		if (potBe.servings > 0 || (!potBe.brewing && !potBe.hasWater)) {
			return;
		}
		if (!CookingPotBlockEntity.isHeated(level, pos)) {
			return;
		}

		potBe.brewProgress++;
		if (potBe.brewProgress % 20 == 0 && potBe.brewProgress < AluminumTeapotItem.BREW_TIME_TICKS) {
			level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.35f, 1.15f);
			if (level instanceof ServerLevel serverLevel) {
				TeaEffects.emitBrewSteam(serverLevel, Vec3.atCenterOf(pos).add(0.0, 0.3, 0.0));
			}
			potBe.setChanged();
		}

		if (potBe.brewProgress >= AluminumTeapotItem.BREW_TIME_TICKS) {
			if (potBe.brewing) {
				potBe.brewing = false;
				potBe.brewProgress = 0;
				potBe.setServings(AluminumTeapotItem.MAX_SERVINGS);
			} else {
				potBe.hasWater = false;
				potBe.hasBoilingWater = true;
				potBe.brewProgress = 0;
				potBe.setChanged();
			}
			level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.85f, 1.15f);
			if (level instanceof ServerLevel serverLevel) {
				TeaEffects.emitBrewSteam(serverLevel, Vec3.atCenterOf(pos).add(0.0, 0.35, 0.0));
			}
		}
	}

	public void loadFromStack(ItemStack stack) {
		this.hasWater = AluminumTeapotItem.hasWater(stack);
		this.hasBoilingWater = AluminumTeapotItem.hasBoilingWater(stack);
		this.servings = AluminumTeapotItem.getServings(stack);
		this.brewing = false;
		this.brewProgress = 0;
		setChanged();
	}

	public ItemStack toItemStack() {
		ItemStack stack = new ItemStack(TeaSetFeature.ALUMINUM_TEAPOT);
		AluminumTeapotItem.setHasWater(stack, hasWater || brewing);
		AluminumTeapotItem.setHasBoilingWater(stack, hasBoilingWater);
		AluminumTeapotItem.setServings(stack, servings);
		return stack;
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		hasWater = input.getBooleanOr(TAG_WATER, false);
		hasBoilingWater = input.getBooleanOr(TAG_BOILING_WATER, false);
		servings = input.getIntOr(TAG_SERVINGS, 0);
		brewing = input.getBooleanOr(TAG_BREWING, false);
		brewProgress = input.getIntOr(TAG_BREW_PROGRESS, 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putBoolean(TAG_WATER, hasWater);
		output.putBoolean(TAG_BOILING_WATER, hasBoilingWater);
		output.putInt(TAG_SERVINGS, servings);
		output.putBoolean(TAG_BREWING, brewing);
		output.putInt(TAG_BREW_PROGRESS, brewProgress);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		hasWater = ModRegistry.getBool(tag, TAG_WATER, false);
		hasBoilingWater = ModRegistry.getBool(tag, TAG_BOILING_WATER, false);
		servings = ModRegistry.getInt(tag, TAG_SERVINGS, 0);
		brewing = ModRegistry.getBool(tag, TAG_BREWING, false);
		brewProgress = ModRegistry.getInt(tag, TAG_BREW_PROGRESS, 0);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putBoolean(TAG_WATER, hasWater);
		tag.putBoolean(TAG_BOILING_WATER, hasBoilingWater);
		tag.putInt(TAG_SERVINGS, servings);
		tag.putBoolean(TAG_BREWING, brewing);
		tag.putInt(TAG_BREW_PROGRESS, brewProgress);
	}
	*///?}

	//? if >=1.21.5 {
	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		applyComponentsFromCustomData(components.get(DataComponents.CUSTOM_DATA));
	}
	//?} else {
	/*@Override
	protected void applyImplicitComponents(BlockEntity.DataComponentInput components) {
		super.applyImplicitComponents(components);
		applyComponentsFromCustomData(components.get(DataComponents.CUSTOM_DATA));
	}
	*///?}

	private void applyComponentsFromCustomData(CustomData data) {
		if (data != null) {
			CompoundTag tag = data.copyTag();
			hasWater = ModRegistry.getBool(tag, TAG_WATER, false);
			hasBoilingWater = ModRegistry.getBool(tag, TAG_BOILING_WATER, false);
			servings = ModRegistry.getInt(tag, TAG_SERVINGS, 0);
		}
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder builder) {
		super.collectImplicitComponents(builder);
		if (hasWater || brewing || hasBoilingWater || servings > 0) {
			CompoundTag tag = new CompoundTag();
			tag.putBoolean(TAG_WATER, hasWater || brewing);
			tag.putBoolean(TAG_BOILING_WATER, hasBoilingWater);
			tag.putInt(TAG_SERVINGS, servings);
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
