package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.KitchenJarBlock;
import com.condoi.vnmod.feature.spice.block.KitchenJarBlock.JarContents;
import com.condoi.vnmod.feature.spice.item.KitchenJarItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

/**
 * Preserves exact jar contents & remaining uses when placed, picked up, or broken!
 */
public class KitchenJarBlockEntity extends BlockEntity {
	private int uses = 0;
	private boolean pickedUp = false;

	public KitchenJarBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.KITCHEN_JAR_BE, pos, state);
	}

	public int getUses() {
		return uses;
	}

	public boolean isPickedUp() {
		return pickedUp;
	}

	public void markPickedUp() {
		this.pickedUp = true;
	}

	public void setUses(int uses) {
		this.uses = Math.max(0, uses);
		setChanged();
	}

	public ItemStack toJarItem(BlockState state) {
		JarContents contents = state.hasProperty(KitchenJarBlock.CONTENTS)
				? state.getValue(KitchenJarBlock.CONTENTS)
				: JarContents.EMPTY;
		if (contents == JarContents.OIL) {
			int u = uses > 0 ? uses : KitchenJarItem.OIL_MAX_USES;
			return KitchenJarItem.createOilJar(u);
		}
		if (contents == JarContents.SCALLION_OIL) {
			int u = uses > 0 ? uses : KitchenJarItem.SCALLION_OIL_MAX_USES;
			return KitchenJarItem.createScallionOilJar(u);
		}
		if (contents == JarContents.SHRIMP_PASTE) {
			int u = uses > 0 ? uses : KitchenJarItem.SHRIMP_PASTE_MAX_USES;
			return KitchenJarItem.createShrimpPasteJar(u);
		}
		if (contents == JarContents.SOY_MILK) {
			int u = uses > 0 ? uses : KitchenJarItem.SOY_MILK_MAX_USES;
			return KitchenJarItem.createSoyMilkJar(u);
		}
		if (contents == JarContents.CHILI_SAUCE) {
			int u = uses > 0 ? uses : KitchenJarItem.CHILI_SAUCE_MAX_USES;
			return KitchenJarItem.createChiliSauceJar(u);
		}
		if (contents == JarContents.CHILI_SALT) {
			int u = uses > 0 ? uses : KitchenJarItem.CHILI_SALT_MAX_USES;
			return KitchenJarItem.createChiliSaltJar(u);
		}
		if (contents == JarContents.SHRIMP_CHILI_SALT) {
			int u = uses > 0 ? uses : KitchenJarItem.SHRIMP_CHILI_SALT_MAX_USES;
			return KitchenJarItem.createShrimpChiliSaltJar(u);
		}
		return new ItemStack(SpiceFeature.GLASS_JAR_ITEM, 1);
	}

	//? if >=1.21.5 {
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null && !level.isClientSide() && !pickedUp) {
			pickedUp = true;
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, toJarItem(state));
		}
		super.preRemoveSideEffects(pos, state);
	}
	//?}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		uses = input.getIntOr(KitchenJarItem.TAG_USES, 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt(KitchenJarItem.TAG_USES, uses);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		uses = ModRegistry.getInt(tag, KitchenJarItem.TAG_USES, 0);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt(KitchenJarItem.TAG_USES, uses);
	}
	*///?}
}
