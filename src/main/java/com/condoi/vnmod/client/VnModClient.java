package com.condoi.vnmod.client;

import com.condoi.vnmod.VnMod;
import com.condoi.vnmod.client.teaset.PlasticTableRenderer;
import com.condoi.vnmod.client.teaset.PlateRenderer;
import com.condoi.vnmod.client.teaset.TeaCartRenderer;
import com.condoi.vnmod.client.teaset.TeaTrayRenderer;
import com.condoi.vnmod.client.spice.CookingPotRenderer;
import com.condoi.vnmod.client.spice.FirewoodPileRenderer;
import com.condoi.vnmod.client.xiangqi.XiangqiBoardRenderer;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.core.ModFeature;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.xiangqi.XiangqiFeature;
import com.condoi.vnmod.platform.VnModPlatform;
//? if >=1.21.9 {
import net.minecraft.client.Minecraft;
//?} else {
/*import net.minecraft.client.gui.screens.Screen;
 *///?}
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
//? if >=1.21.9 {
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
//?}
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Loader-independent client bootstrap for Vietnam Mod.
 */
public final class VnModClient {
	@FunctionalInterface
	public interface BlockEntityRendererRegistrar {
		//? if >=1.21.9 {
		<T extends BlockEntity, S extends BlockEntityRenderState> void register(
				BlockEntityType<? extends T> type,
				BlockEntityRendererProvider<T, S> provider
		);
		//?} else {
		/*<T extends BlockEntity> void register(
				BlockEntityType<? extends T> type,
				BlockEntityRendererProvider<T> provider
		);
		*///?}
	}

	private VnModClient() {
	}

	public static void init(VnModPlatform platform) {
		for (ModFeature feature : VnMod.FEATURES) {
			feature.registerClient();
		}
		platform.registerClientHooks();
	}

	public static void registerBlockEntityRenderers(BlockEntityRendererRegistrar registrar) {
		registrar.register(TeaSetFeature.TEA_TRAY_BE, TeaTrayRenderer::new);
		registrar.register(TeaSetFeature.PLATE_BE, PlateRenderer::new);
		registrar.register(TeaSetFeature.PLASTIC_TABLE_BE, PlasticTableRenderer::new);
		registrar.register(TeaSetFeature.TEA_CART_BE, TeaCartRenderer::new);
		registrar.register(XiangqiFeature.XIANGQI_BOARD_BE, XiangqiBoardRenderer::new);
		registrar.register(SpiceFeature.FIREWOOD_PILE_BE, FirewoodPileRenderer::new);
		registrar.register(SpiceFeature.COOKING_POT_BE, CookingPotRenderer::new);
	}

	public static boolean hasControlDown() {
		//? if >=1.21.9 {
		return Minecraft.getInstance().hasControlDown();
		//?} else {
		/*return Screen.hasControlDown();
		 *///?}
	}
}