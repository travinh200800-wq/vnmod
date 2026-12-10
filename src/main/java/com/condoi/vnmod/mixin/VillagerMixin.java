package com.condoi.vnmod.mixin;

import com.condoi.vnmod.feature.trader.VillagerBuffaloSummonHandler;
import com.condoi.vnmod.feature.trader.VillagerTeaSocialHandler;
import com.condoi.vnmod.feature.xiangqi.VillagerXiangqiHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Integrates sidewalk iced-tea social breaks and Xiangqi chess matches into villager server AI ticks.
 */
@Mixin(Villager.class)
public abstract class VillagerMixin {
	//? if >=1.21.2 {
	@Inject(method = "customServerAiStep", at = @At("TAIL"))
	private void vnmod$tickTeaSocial(ServerLevel level, CallbackInfo ci) {
		Villager villager = (Villager) (Object) this;
		VillagerTeaSocialHandler.tickVillager(villager, level);
		VillagerXiangqiHandler.tickVillager(villager, level);
		VillagerBuffaloSummonHandler.tickVillager(villager, level);
	}
	//?} else {
	/*@Inject(method = "customServerAiStep", at = @At("TAIL"))
	private void vnmod$tickTeaSocial(CallbackInfo ci) {
		Villager villager = (Villager) (Object) this;
		if (villager.level() instanceof ServerLevel level) {
			VillagerTeaSocialHandler.tickVillager(villager, level);
			VillagerXiangqiHandler.tickVillager(villager, level);
			VillagerBuffaloSummonHandler.tickVillager(villager, level);
		VillagerBuffaloSummonHandler.tickVillager(villager, level);
		}
	}
	*///?}

	@Inject(method = "setTradingPlayer", at = @At("HEAD"))
	private void vnmod$stopTeaWhenTrading(Player player, CallbackInfo ci) {
		if (player != null) {
			Villager villager = (Villager) (Object) this;
			VillagerTeaSocialHandler.endSession(villager);
			VillagerXiangqiHandler.endSession(villager);
		}
	}

	@Inject(method = "die", at = @At("HEAD"))
	private void vnmod$cleanupTeaSessionOnDie(DamageSource damageSource, CallbackInfo ci) {
		Villager villager = (Villager) (Object) this;
		VillagerTeaSocialHandler.endSession(villager);
		VillagerXiangqiHandler.endSession(villager);
		VillagerBuffaloSummonHandler.cleanup(villager);
	}
}