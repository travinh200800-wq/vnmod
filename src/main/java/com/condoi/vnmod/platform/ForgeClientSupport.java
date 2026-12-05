//? if forge && >=1.21.6 {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.client.VnModClient;
import com.condoi.vnmod.client.spice.ShrimpRenderer;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

final class ForgeClientSupport {
	private ForgeClientSupport() {
	}

	static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(TeaSetFeature.SEAT_ENTITY, NoopRenderer::new);
		event.registerEntityRenderer(SpiceFeature.SHRIMP_ENTITY, ShrimpRenderer::new);
		VnModClient.registerBlockEntityRenderers(event::registerBlockEntityRenderer);
	}

	static boolean handleAttackInteraction(InputEvent.InteractionKeyMappingTriggered event, boolean alreadyAttack) {
		Minecraft mc = Minecraft.getInstance();
		if ((alreadyAttack || event.getKeyMapping() == mc.options.keyAttack)
				&& VnModClient.hasControlDown()
				&& mc.player != null
				&& mc.hitResult instanceof BlockHitResult blockHit
				&& blockHit.getType() == HitResult.Type.BLOCK
				&& mc.player.level().getBlockState(blockHit.getBlockPos()).is(TeaSetFeature.TEA_CART)) {
			ForgeModEntrypoint.INSTANCE.sendOpenTeaCartChest(blockHit.getBlockPos());
			event.setSwingHand(false);
			return true;
		}
		return false;
	}

	static boolean handleLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
		return event.getLevel().isClientSide()
				&& VnModClient.hasControlDown()
				&& event.getLevel().getBlockState(event.getPos()).is(TeaSetFeature.TEA_CART);
	}
}
*///?}
