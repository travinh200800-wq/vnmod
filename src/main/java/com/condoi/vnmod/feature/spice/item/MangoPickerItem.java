package com.condoi.vnmod.feature.spice.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.CoconutFruitBlock;
import com.condoi.vnmod.feature.spice.block.MangoFruitBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.InteractionResultHolder;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Cây Hái Xoài (Long Vietnamese Bamboo Mango Picker Pole with basket/hook):
 * Reaches up to 8.5 blocks to poke hanging mangoes right off tall mango trees!
 */
public class MangoPickerItem extends Item {
	public MangoPickerItem(Properties properties) {
		super(properties);
	}

	private boolean tryPokeMango(Level level, Player player) {
		Vec3 eye = player.getEyePosition();
		Vec3 look = player.getLookAngle();
		Vec3 end = eye.add(look.scale(8.5));
		BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
		if (hit.getType() != HitResult.Type.BLOCK) return false;

		BlockPos hitPos = hit.getBlockPos();
		BlockState st = level.getBlockState(hitPos);
		// Also check 1 block below if the player clicked the mango leaves right above a hanging mango!
		if (!st.is(SpiceFeature.MANGO_FRUIT) && level.getBlockState(hitPos.below()).is(SpiceFeature.MANGO_FRUIT)) {
			hitPos = hitPos.below();
			st = level.getBlockState(hitPos);
		}
		if (st.is(SpiceFeature.COCONUT_FRUIT)) {
			if (!level.isClientSide()) {
				int count = st.getValue(CoconutFruitBlock.COUNT);
				Containers.dropItemStack(level, hitPos.getX() + 0.5, hitPos.getY() + 0.1, hitPos.getZ() + 0.5,
						new ItemStack(CoconutFruitBlock.getCoconutItemForAge(st.getValue(CoconutFruitBlock.AGE)), count));
				level.removeBlock(hitPos, false);
				if (level instanceof ServerLevel sl) {
					sl.sendParticles(ParticleTypes.COMPOSTER, hitPos.getX() + 0.5, hitPos.getY() + 0.5, hitPos.getZ() + 0.5, 6, 0.25, 0.2, 0.25, 0.02);
				}
				level.playSound(null, player.blockPosition(), SoundEvents.BAMBOO_HIT, SoundSource.PLAYERS, 0.7f, 1.2f);
			}
			return true;
		}
		if (!st.is(SpiceFeature.MANGO_FRUIT) || st.getValue(MangoFruitBlock.AGE) <= 0) {
			return false;
		}
		if (!level.isClientSide()) {
			ItemStack fruit = MangoFruitBlock.harvestMango(level, hitPos, st);
			if (!fruit.isEmpty()) {
				Containers.dropItemStack(level, hitPos.getX() + 0.5, hitPos.getY() + 0.1, hitPos.getZ() + 0.5, fruit);
				if (level instanceof ServerLevel sl) {
					sl.sendParticles(ParticleTypes.COMPOSTER, hitPos.getX() + 0.5, hitPos.getY() + 0.5, hitPos.getZ() + 0.5, 6, 0.25, 0.2, 0.25, 0.02);
				}
				level.playSound(null, player.blockPosition(), SoundEvents.BAMBOO_HIT, SoundSource.PLAYERS, 0.7f, 1.3f);
			}
		}
		return true;
	}

	//? if >=1.21.2 {
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (tryPokeMango(level, player)) {
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}
	//?} else {
	/*@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (tryPokeMango(level, player)) {
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
		}
		return InteractionResultHolder.pass(stack);
	}
	*///?}
}
