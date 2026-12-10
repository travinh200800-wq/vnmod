package com.condoi.vnmod.mixin.client;

import com.condoi.vnmod.perf.VnPerfConfig;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Distance culling for ALL BlockEntityRenderers (chests, signs, banners, beds, cooking stations, tea carts).
 */
@Mixin(BlockEntityRenderer.class)
public interface BlockEntityCullMixin<T extends BlockEntity> {
	@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true, require = 0)
	private void vnmod$cullBlockEntity(T blockEntity, Vec3 cameraPos, CallbackInfoReturnable<Boolean> cir) {
		if (!VnPerfConfig.blockEntityCulling || blockEntity instanceof BeaconBlockEntity) {
			return;
		}
		if (blockEntity.getBlockPos().distToCenterSqr(cameraPos.x, cameraPos.y, cameraPos.z) > VnPerfConfig.blockEntityMaxDistSq) {
			cir.setReturnValue(false);
		}
	}
}
