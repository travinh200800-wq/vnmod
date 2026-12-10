package com.condoi.vnmod.mixin.client;

import com.condoi.vnmod.client.perf.VnClientPerfHelper;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Polls F9 key on client tick to cycle VNMod Performance Presets live in-game.
 */
@Mixin(Minecraft.class)
public abstract class ClientPerfTickMixin {
	@Inject(method = "tick", at = @At("TAIL"), require = 0)
	private void vnmod$pollPerfHotkey(CallbackInfo ci) {
		VnClientPerfHelper.onClientTick((Minecraft) (Object) this);
	}
}
