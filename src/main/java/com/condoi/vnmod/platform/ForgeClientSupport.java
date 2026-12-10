//? if forge && >=1.21.6 {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.client.VnModClient;
import com.condoi.vnmod.client.spice.ShrimpRenderer;
import com.condoi.vnmod.client.spice.WaterBuffaloRenderer;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

final class ForgeClientSupport {
	private ForgeClientSupport() {
	}

	static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(TeaSetFeature.SEAT_ENTITY, NoopRenderer::new);
		event.registerEntityRenderer(SpiceFeature.SHRIMP_ENTITY, ShrimpRenderer::new);
		event.registerEntityRenderer(SpiceFeature.WATER_BUFFALO_ENTITY, WaterBuffaloRenderer::new);
		VnModClient.registerBlockEntityRenderers(event::registerBlockEntityRenderer);
	}

	static boolean handleRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		if (event.getLevel().isClientSide()
				&& VnModClient.hasControlDown()
				&& event.getLevel().getBlockState(event.getPos()).is(TeaSetFeature.TEA_CART)) {
			if (event.getHand() == InteractionHand.MAIN_HAND) {
				ForgeModEntrypoint.INSTANCE.sendOpenTeaCartChest(event.getPos());
			}
			event.setCancellationResult(InteractionResult.SUCCESS);
			return true;
		}
		return false;
	}
}
*///?}
