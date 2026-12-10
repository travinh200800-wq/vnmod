package com.condoi.vnmod.mixin.client;

import com.condoi.vnmod.client.perf.VnClientPerfHelper;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Distance & wall/cave occlusion culling for ALL game entities (vanilla + modded).
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRenderCullMixin<T extends Entity> {
	//? if >=26.3 {
	@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true, require = 0)
	private void vnmod$cullEntity(T entity, Frustum frustum, double camX, double camY, double camZ, float partialTick, CallbackInfoReturnable<Boolean> cir) {
		if (VnClientPerfHelper.shouldCullEntity(entity, camX, camY, camZ)) {
			cir.setReturnValue(false);
		}
	}
	//?} else {
	/*@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true, require = 0)
	private void vnmod$cullEntity(T entity, Frustum frustum, double camX, double camY, double camZ, CallbackInfoReturnable<Boolean> cir) {
		if (VnClientPerfHelper.shouldCullEntity(entity, camX, camY, camZ)) {
			cir.setReturnValue(false);
		}
	}
	*///?}
}
