package com.condoi.vnmod.client;

import com.condoi.vnmod.VnMod;
import com.condoi.vnmod.client.teaset.PlasticTableRenderer;
import com.condoi.vnmod.client.teaset.PlateRenderer;
import com.condoi.vnmod.client.teaset.TeaCartRenderer;
import com.condoi.vnmod.client.teaset.TeaTrayRenderer;
import com.condoi.vnmod.client.spice.CookingPotRenderer;
import com.condoi.vnmod.client.spice.CuttingBoardRenderer;
import com.condoi.vnmod.client.spice.FryingPanRenderer;
import com.condoi.vnmod.client.spice.FirewoodPileRenderer;
import com.condoi.vnmod.client.spice.CharcoalGrillRenderer;
import com.condoi.vnmod.client.spice.SmokingRackRenderer;
import com.condoi.vnmod.client.spice.SteamerRenderer;
import com.condoi.vnmod.client.xiangqi.XiangqiBoardRenderer;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.core.ModFeature;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.xiangqi.XiangqiFeature;
import com.condoi.vnmod.platform.VnModPlatform;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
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
		registrar.register(SpiceFeature.FRYING_PAN_BE, FryingPanRenderer::new);
		registrar.register(SpiceFeature.CUTTING_BOARD_BE, CuttingBoardRenderer::new);
		registrar.register(SpiceFeature.CHARCOAL_GRILL_BE, CharcoalGrillRenderer::new);
		registrar.register(SpiceFeature.SMOKING_RACK_BE, SmokingRackRenderer::new);
		registrar.register(SpiceFeature.STEAMER_BE, SteamerRenderer::new);
	}

	public static boolean isKeyDown(int key) {
		//? if >=26.3 {
		return InputConstants.isKeyDown(key);
		//?} else if >=1.21.9 {
		/*return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), key);
		*///?} else {
		/*return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), key);
		*///?}
	}

	public static boolean hasControlDown() {
		return isKeyDown(InputConstants.KEY_LCONTROL);
	}
}