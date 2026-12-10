package com.condoi.vnmod.client.teaset;

import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.PlasticTableBlock;
import com.condoi.vnmod.feature.teaset.block.PlasticTableBlock.TablePart;
import com.condoi.vnmod.feature.teaset.blockentity.PlasticTableBlockEntity;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
//?} else if >=1.21.5 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
*///?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?}
//? if >=26.1 {
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else if >=1.21.9 {
/*import net.minecraft.client.renderer.state.CameraRenderState;
*///?}

/**
 * Dynamic renderer for each half of the 2-block {@link PlasticTableBlockEntity},
 * drawing either a full Tea Tray setup OR tabletop props (Plate, 20L Water Jug, Thermos, Pipe, Jar) & 4 drinks.
 */
//? if >=1.21.9 {
public class PlasticTableRenderer implements BlockEntityRenderer<PlasticTableBlockEntity, TeaTrayRenderState> {
	@Override
	public int getViewDistance() {
		return 36;
	}

	private static final float[][] DIRECT_DRINK_OFFSETS = {
			{ -4.2f / 16.0f, -4.0f / 16.0f },
			{  3.8f / 16.0f, -4.0f / 16.0f },
			{ -4.2f / 16.0f,  4.0f / 16.0f },
			{  3.8f / 16.0f,  4.0f / 16.0f }
	};

	//? if >=26.1 {
	private final BlockModelResolver blockModelResolver;
	//?}

	public PlasticTableRenderer(BlockEntityRendererProvider.Context context) {
		//? if >=26.1 {
		this.blockModelResolver = context.blockModelResolver();
		//?}
	}

	@Override
	public TeaTrayRenderState createRenderState() {
		return new TeaTrayRenderState();
	}

	@Override
	public void extractRenderState(
			PlasticTableBlockEntity blockEntity,
			TeaTrayRenderState state,
			float partialTick,
			Vec3 cameraPos,
			CrumblingOverlay crumblingOverlay
	) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPos, crumblingOverlay);
		BlockState blockState = blockEntity.getBlockState();
		state.hasTray = blockEntity.hasTray();
		state.tableFacing = blockState.getValue(PlasticTableBlock.FACING);
		state.tableRightHalf = blockState.getValue(PlasticTableBlock.PART) == TablePart.RIGHT;

		//? if >=26.1 {
		if (state.hasTray) {
			blockModelResolver.update(state.trayModel, TeaSetFeature.TEA_TRAY.defaultBlockState(), TeaTrayRenderHelper.displayContext());
			TeaTrayRenderHelper.extractStorage(blockModelResolver, blockEntity.getStorage(), state);
			state.hasProp = false;
			state.hasPlateGlass = false;
			state.propModel.clear();
			state.plateGlassModel.clear();
			for (var dm : state.directDrinkModels) {
				dm.clear();
			}
		} else {
			state.trayModel.clear();
			state.teapotModel.clear();
			for (var cupModel : state.cupModels) {
				cupModel.clear();
			}

			BlockState propState = blockEntity.getPropRenderState();
			if (propState != null) {
				state.hasProp = true;
				blockModelResolver.update(state.propModel, propState, TeaTrayRenderHelper.displayContext());
			} else {
				state.hasProp = false;
				state.propModel.clear();
			}

			if (blockEntity.hasPlateGlassCup()) {
				state.hasPlateGlass = true;
				blockModelResolver.update(state.plateGlassModel,
						GlassCupItem.toBlockState(blockEntity.getPlateGlassCup()),
						TeaTrayRenderHelper.displayContext());
			} else {
				state.hasPlateGlass = false;
				state.plateGlassModel.clear();
			}

			for (int i = 0; i < PlasticTableBlockEntity.MAX_DIRECT_DRINKS; i++) {
				ItemStack drink = blockEntity.getDirectDrinkAt(i);
				if (!drink.isEmpty()) {
					blockModelResolver.update(state.directDrinkModels[i],
							TeaTrayRenderHelper.resolveCupBlockState(drink),
							TeaTrayRenderHelper.displayContext());
				} else {
					state.directDrinkModels[i].clear();
				}
			}
		}
		//?} else {
		/*if (state.hasTray) {
			state.trayState = TeaSetFeature.TEA_TRAY.defaultBlockState();
			TeaTrayRenderHelper.extractStorage(blockEntity.getStorage(), state);
			state.hasProp = false;
			state.hasPlateGlass = false;
			state.propState = null;
			state.plateGlassState = null;
			for (int i = 0; i < state.directDrinkStates.length; i++) {
				state.directDrinkStates[i] = null;
			}
		} else {
			state.trayState = null;
			state.teapotState = null;
			for (int i = 0; i < state.cupStates.length; i++) {
				state.cupStates[i] = null;
			}

			BlockState propState = blockEntity.getPropRenderState();
			state.hasProp = propState != null;
			state.propState = propState;

			if (blockEntity.hasPlateGlassCup()) {
				state.hasPlateGlass = true;
				state.plateGlassState = GlassCupItem.toBlockState(blockEntity.getPlateGlassCup());
			} else {
				state.hasPlateGlass = false;
				state.plateGlassState = null;
			}

			for (int i = 0; i < PlasticTableBlockEntity.MAX_DIRECT_DRINKS; i++) {
				ItemStack drink = blockEntity.getDirectDrinkAt(i);
				state.directDrinkStates[i] = !drink.isEmpty()
						? TeaTrayRenderHelper.resolveCupBlockState(drink)
						: null;
			}
		}
		*///?}
	}

	@Override
	public void submit(
			TeaTrayRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			CameraRenderState cameraRenderState
	) {
		poseStack.pushPose();
		poseStack.translate(0.0f, 1.0f, 0.0f);
		var facingRot = TeaTrayRenderHelper.facingRotation(state.tableFacing);
		if (facingRot != null) {
			poseStack.rotateAround(facingRot, 0.5f, 0.0f, 0.5f);
		}
		// Slight center offset matching left [1..16] and right [0..15] tabletop halves
		float halfShiftX = state.tableRightHalf ? -0.5f / 16.0f : 0.5f / 16.0f;
		poseStack.translate(halfShiftX, 0.0f, 0.0f);

		//? if >=26.1 {
		if (state.hasTray) {
			state.trayModel.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			TeaTrayRenderHelper.submitContents(state, poseStack, collector);
		} else {
			if (state.hasProp && !state.propModel.isEmpty()) {
				state.propModel.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
				if (state.hasPlateGlass && !state.plateGlassModel.isEmpty()) {
					poseStack.pushPose();
					poseStack.translate(0.0f, 0.4f / 16.0f, 0.0f);
					state.plateGlassModel.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
					poseStack.popPose();
				}
			}

			for (int i = 0; i < state.directDrinkModels.length; i++) {
				if (state.directDrinkModels[i].isEmpty()) {
					continue;
				}
				poseStack.pushPose();
				poseStack.translate(DIRECT_DRINK_OFFSETS[i][0], 0.0f, DIRECT_DRINK_OFFSETS[i][1]);
				state.directDrinkModels[i].submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
				poseStack.popPose();
			}
		}
		//?} else {
		/*if (state.hasTray) {
			if (state.trayState != null) {
				collector.submitBlock(poseStack, state.trayState, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			}
			TeaTrayRenderHelper.submitContents(state, poseStack, collector);
		} else {
			if (state.hasProp && state.propState != null) {
				collector.submitBlock(poseStack, state.propState, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
				if (state.hasPlateGlass && state.plateGlassState != null) {
					poseStack.pushPose();
					poseStack.translate(0.0f, 0.4f / 16.0f, 0.0f);
					collector.submitBlock(poseStack, state.plateGlassState, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
					poseStack.popPose();
				}
			}

			for (int i = 0; i < state.directDrinkStates.length; i++) {
				if (state.directDrinkStates[i] == null) {
					continue;
				}
				poseStack.pushPose();
				poseStack.translate(DIRECT_DRINK_OFFSETS[i][0], 0.0f, DIRECT_DRINK_OFFSETS[i][1]);
				collector.submitBlock(poseStack, state.directDrinkStates[i], state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
				poseStack.popPose();
			}
		}
		*///?}
		poseStack.popPose();
	}
}
//?} else if >=1.21.5 {
/*public class PlasticTableRenderer implements BlockEntityRenderer<PlasticTableBlockEntity> {
	@Override
	public int getViewDistance() {
		return 36;
	}

	public PlasticTableRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public void render(
			PlasticTableBlockEntity blockEntity,
			float partialTick,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay,
			Vec3 cameraPos
	) {
		TeaTrayRenderHelper.renderPlasticTable(blockEntity, poseStack, bufferSource, packedLight, packedOverlay);
	}
}
*///?} else {
/*public class PlasticTableRenderer implements BlockEntityRenderer<PlasticTableBlockEntity> {
	@Override
	public int getViewDistance() {
		return 36;
	}

	public PlasticTableRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public void render(
			PlasticTableBlockEntity blockEntity,
			float partialTick,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay
	) {
		TeaTrayRenderHelper.renderPlasticTable(blockEntity, poseStack, bufferSource, packedLight, packedOverlay);
	}
}
*///?}
