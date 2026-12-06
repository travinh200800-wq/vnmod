package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.FishSauceJarBlock;
import com.condoi.vnmod.feature.spice.item.KitchenJarItem;
import com.condoi.vnmod.feature.spice.block.FishSauceJarBlock.JarStage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

/**
 * Lu Sành Ủ Nước Mắm & Mắm Tôm:
 * - Batch 1 (Nước Mắm): 6 Cá tươi + 2 Muối Hột -> 32 Chai Nước Mắm (64 lượt/chai).
 * - Batch 2 (Mắm Tôm): 6 Tôm Sống + 2 Muối Hột -> 16 Hũ Mắm Tôm (32 lượt/hũ).
 * - Ủ 60s trong nhà / 30s phơi nắng ngoài trời.
 */
public class FishSauceJarBlockEntity extends BlockEntity {
	public static final int BATCH_NONE = 0;
	public static final int BATCH_FISH_SAUCE = 1;
	public static final int BATCH_SHRIMP_PASTE = 2;
	public static final int BATCH_MSG = 3;
	public static final int MSG_RAW_BATCH = 8;

	public static final int REQUIRED_MAIN = 6;
	public static final int REQUIRED_SALT = 2;
	public static final int FERMENT_TICKS = 1200;
	public static final int FISH_SAUCE_BOTTLES = 32;
	public static final int SHRIMP_PASTE_JARS = 16;

	private int batchType = BATCH_NONE;
	private int mainCount = 0;
	private int saltCount = 0;
	private int fermentTicks = 0;
	private int outputRemaining = 0;

	public FishSauceJarBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.FISH_SAUCE_JAR_BE, pos, state);
	}

	public int getBatchType() { return batchType; }
	public int getMainCount() { return mainCount; }
	public int getSaltCount() { return saltCount; }
	public int getOutputRemaining() { return outputRemaining; }

	public int getFermentPercent() {
		return Math.min(100, Math.round(fermentTicks * 100.0f / FERMENT_TICKS));
	}

	public JarStage getStage() {
		BlockState st = getBlockState();
		return st.hasProperty(FishSauceJarBlock.STAGE) ? st.getValue(FishSauceJarBlock.STAGE) : JarStage.EMPTY;
	}

	public static boolean isFish(ItemStack stack) {
		return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH);
	}

	public static boolean isShrimp(ItemStack stack) {
		return stack.is(SpiceFeature.RAW_SHRIMP);
	}

	public static boolean isMsgStarch(ItemStack stack) {
		return stack.is(SpiceFeature.RICE_FLOUR) || stack.is(SpiceFeature.ARROWROOT_STARCH);
	}

	public boolean tryAddIngredient(ItemStack stack, boolean consume) {
		JarStage stage = getStage();
		if (stage == JarStage.FERMENTING || stage == JarStage.READY || stage == JarStage.READY_SHRIMP_PASTE || stage == JarStage.READY_MSG) {
			return false;
		}
		boolean added = false;
		if (isFish(stack)) {
			if ((batchType == BATCH_NONE || batchType == BATCH_FISH_SAUCE) && mainCount < REQUIRED_MAIN) {
				batchType = BATCH_FISH_SAUCE;
				mainCount++;
				if (consume) stack.shrink(1);
				added = true;
			}
		} else if (isShrimp(stack)) {
			if ((batchType == BATCH_NONE || batchType == BATCH_SHRIMP_PASTE) && mainCount < REQUIRED_MAIN) {
				batchType = BATCH_SHRIMP_PASTE;
				mainCount++;
				if (consume) stack.shrink(1);
				added = true;
			}
		} else if (stack.is(Items.SUGAR)) {
			if ((batchType == BATCH_NONE || batchType == BATCH_MSG) && mainCount < REQUIRED_MAIN) {
				batchType = BATCH_MSG;
				mainCount++;
				if (consume) stack.shrink(1);
				added = true;
			}
		} else if (isMsgStarch(stack)) {
			if ((batchType == BATCH_NONE || batchType == BATCH_MSG) && saltCount < REQUIRED_SALT) {
				batchType = BATCH_MSG;
				saltCount++;
				if (consume) stack.shrink(1);
				added = true;
			}
		} else if (stack.is(SpiceFeature.COARSE_SALT) && batchType != BATCH_MSG && saltCount < REQUIRED_SALT) {
			saltCount++;
			if (consume) stack.shrink(1);
			added = true;
		}
		if (!added) return false;

		if (batchType != BATCH_NONE && mainCount >= REQUIRED_MAIN && saltCount >= REQUIRED_SALT) {
			fermentTicks = 0;
			updateStage(JarStage.FERMENTING);
		} else {
			updateStage(JarStage.LOADING);
		}
		return true;
	}

	public ItemStack tryCollectOutput() {
		JarStage stage = getStage();
		if ((stage != JarStage.READY && stage != JarStage.READY_SHRIMP_PASTE && stage != JarStage.READY_MSG) || outputRemaining <= 0) {
			return ItemStack.EMPTY;
		}
		ItemStack result = (stage == JarStage.READY_MSG || batchType == BATCH_MSG)
				? new ItemStack(SpiceFeature.RAW_MSG)
				: ((stage == JarStage.READY_SHRIMP_PASTE || batchType == BATCH_SHRIMP_PASTE)
						? KitchenJarItem.createShrimpPasteJar(KitchenJarItem.SHRIMP_PASTE_MAX_USES)
						: new ItemStack(SpiceFeature.FISH_SAUCE_BOTTLE));
		outputRemaining--;
		if (outputRemaining <= 0) {
			batchType = BATCH_NONE;
			mainCount = 0;
			saltCount = 0;
			fermentTicks = 0;
			outputRemaining = 0;
			updateStage(JarStage.EMPTY);
		} else {
			setChanged();
		}
		return result;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, FishSauceJarBlockEntity be) {
		if (!(level instanceof ServerLevel serverLevel)) return;
		if (!state.hasProperty(FishSauceJarBlock.STAGE) || state.getValue(FishSauceJarBlock.STAGE) != JarStage.FERMENTING) {
			return;
		}
		boolean sunny = serverLevel.canSeeSky(pos.above()) && !serverLevel.isRaining();
		be.fermentTicks += sunny ? 2 : 1;

		if (serverLevel.getGameTime() % 30L == 0L) {
			serverLevel.sendParticles(ParticleTypes.BUBBLE_POP,
					pos.getX() + 0.5, pos.getY() + 1.02, pos.getZ() + 0.5, 2, 0.14, 0.03, 0.14, 0.01);
		}
		if (be.fermentTicks >= FERMENT_TICKS) {
			be.fermentTicks = FERMENT_TICKS;
			if (be.batchType == BATCH_SHRIMP_PASTE) {
				be.outputRemaining = SHRIMP_PASTE_JARS;
				be.updateStage(JarStage.READY_SHRIMP_PASTE);
			} else if (be.batchType == BATCH_MSG) {
				be.outputRemaining = MSG_RAW_BATCH;
				be.updateStage(JarStage.READY_MSG);
			} else {
				be.outputRemaining = FISH_SAUCE_BOTTLES;
				be.updateStage(JarStage.READY);
			}
			serverLevel.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.65f, 1.25f);
			serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
					pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 6, 0.2, 0.1, 0.2, 0.02);
		} else if (serverLevel.getGameTime() % 20L == 0L) {
			be.setChanged();
		}
	}

	private void updateStage(JarStage next) {
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState st = getBlockState();
			if (st.hasProperty(FishSauceJarBlock.STAGE) && st.getValue(FishSauceJarBlock.STAGE) != next) {
				level.setBlock(worldPosition, st.setValue(FishSauceJarBlock.STAGE, next), Block.UPDATE_ALL);
			}
		}
	}

	//? if >=1.21.5 {
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null && !level.isClientSide()) {
			JarStage st = state.hasProperty(FishSauceJarBlock.STAGE) ? state.getValue(FishSauceJarBlock.STAGE) : JarStage.EMPTY;
			if (st == JarStage.LOADING) {
				if (mainCount > 0) {
					ItemStack drop = batchType == BATCH_SHRIMP_PASTE
							? new ItemStack(SpiceFeature.RAW_SHRIMP, mainCount)
							: new ItemStack(Items.COD, mainCount);
					Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
				}
				if (saltCount > 0) {
					Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
							new ItemStack(SpiceFeature.COARSE_SALT, saltCount));
				}
			}
		}
		super.preRemoveSideEffects(pos, state);
	}
	//?}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		batchType = input.getIntOr("BatchType", BATCH_NONE);
		mainCount = input.getIntOr("MainCount", input.getIntOr("FishCount", 0));
		saltCount = input.getIntOr("SaltCount", 0);
		fermentTicks = input.getIntOr("FermentTicks", 0);
		outputRemaining = input.getIntOr("OutputRemaining", input.getIntOr("BottlesRemaining", 0));
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("BatchType", batchType);
		output.putInt("MainCount", mainCount);
		output.putInt("SaltCount", saltCount);
		output.putInt("FermentTicks", fermentTicks);
		output.putInt("OutputRemaining", outputRemaining);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		batchType = ModRegistry.getInt(tag, "BatchType", BATCH_NONE);
		mainCount = ModRegistry.getInt(tag, "MainCount", ModRegistry.getInt(tag, "FishCount", 0));
		saltCount = ModRegistry.getInt(tag, "SaltCount", 0);
		fermentTicks = ModRegistry.getInt(tag, "FermentTicks", 0);
		outputRemaining = ModRegistry.getInt(tag, "OutputRemaining", ModRegistry.getInt(tag, "BottlesRemaining", 0));
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("BatchType", batchType);
		tag.putInt("MainCount", mainCount);
		tag.putInt("SaltCount", saltCount);
		tag.putInt("FermentTicks", fermentTicks);
		tag.putInt("OutputRemaining", outputRemaining);
	}
	*///?}
}
