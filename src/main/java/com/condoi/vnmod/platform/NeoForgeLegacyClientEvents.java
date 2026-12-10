//? if neoforge && <1.21.4 {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.VnMod;
import com.condoi.vnmod.client.VnModClient;
import com.condoi.vnmod.client.spice.ShrimpRenderer;
import com.condoi.vnmod.client.spice.WaterBuffaloRenderer;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class NeoForgeLegacyClientEvents {
	@EventBusSubscriber(modid = VnMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static final class ModEvents {
		@SubscribeEvent
		public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
			event.registerEntityRenderer(TeaSetFeature.SEAT_ENTITY, NoopRenderer::new);
			event.registerEntityRenderer(SpiceFeature.SHRIMP_ENTITY, ShrimpRenderer::new);
			event.registerEntityRenderer(SpiceFeature.WATER_BUFFALO_ENTITY, WaterBuffaloRenderer::new);
			VnModClient.registerBlockEntityRenderers(event::registerBlockEntityRenderer);
			ForgeLikeBlockRenderLayers.register();
		}
	}

	@EventBusSubscriber(modid = VnMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
	public static final class GameEvents {
		@SubscribeEvent
		public static void onClientPreAttack(InputEvent.InteractionKeyMappingTriggered event) {
			if (event.isAttack()) {
				Minecraft mc = Minecraft.getInstance();
				if (VnModClient.hasControlDown()
						&& mc.player != null
						&& mc.hitResult instanceof BlockHitResult blockHit
						&& blockHit.getType() == HitResult.Type.BLOCK
						&& mc.player.level().getBlockState(blockHit.getBlockPos()).is(TeaSetFeature.TEA_CART)) {
					NeoForgeModEntrypoint.INSTANCE.sendOpenTeaCartChest(blockHit.getBlockPos());
					event.setSwingHand(false);
					event.setCanceled(true);
				}
			}
		}

		@SubscribeEvent
		public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
			if (event.getLevel().isClientSide()
					&& VnModClient.hasControlDown()
					&& event.getLevel().getBlockState(event.getPos()).is(TeaSetFeature.TEA_CART)) {
				event.setCanceled(true);
			}
		}
	}
}
*///?}
