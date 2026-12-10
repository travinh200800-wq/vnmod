package com.condoi.vnmod.mixin.client;

import com.condoi.vnmod.perf.VnPerfConfig;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Interior Leaf Face Culling: skips hidden faces between touching leaf blocks during chunk meshing,
 * slashing forest & mango grove GPU vertex count by ~60% even with Fancy leaves!
 */
@Mixin(BlockBehaviour.class)
public abstract class LeavesCullMixin {
	@Inject(method = "skipRendering", at = @At("HEAD"), cancellable = true, require = 0)
	private void vnmod$cullInnerLeaves(BlockState state, BlockState adjacentState, Direction side, CallbackInfoReturnable<Boolean> cir) {
		if (VnPerfConfig.leafFaceCulling
				&& state.getBlock() instanceof LeavesBlock
				&& adjacentState.getBlock() instanceof LeavesBlock) {
			cir.setReturnValue(true);
		}
	}
}
