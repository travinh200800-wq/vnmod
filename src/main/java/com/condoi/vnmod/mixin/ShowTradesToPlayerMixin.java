package com.condoi.vnmod.mixin;

import com.condoi.vnmod.feature.trader.VillagerTeaSocialHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.ShowTradesToPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents vanilla trade-display behavior from clearing or replacing the drink cup, glass,
 * bamboo pipe, or cigarette held by a villager during a sidewalk tea social session.
 */
@Mixin(ShowTradesToPlayer.class)
public abstract class ShowTradesToPlayerMixin {
	@Inject(method = "checkExtraStartConditions(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;)Z",
			at = @At("HEAD"), cancellable = true)
	private void vnmod$skipTradeDisplayWhenDrinkingOrSmoking(
			ServerLevel level,
			Villager villager,
			CallbackInfoReturnable<Boolean> cir
	) {
		if (VillagerTeaSocialHandler.isHoldingSocialProp(villager)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "canStillUse(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;J)Z",
			at = @At("HEAD"), cancellable = true)
	private void vnmod$stopTradeDisplayWhenDrinkingOrSmoking(
			ServerLevel level,
			Villager villager,
			long gameTime,
			CallbackInfoReturnable<Boolean> cir
	) {
		if (VillagerTeaSocialHandler.isHoldingSocialProp(villager)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "clearHeldItem", at = @At("HEAD"), cancellable = true)
	private static void vnmod$keepSocialHeldProp(Villager villager, CallbackInfo ci) {
		if (VillagerTeaSocialHandler.isHoldingSocialProp(villager)) {
			ci.cancel();
		}
	}
}
