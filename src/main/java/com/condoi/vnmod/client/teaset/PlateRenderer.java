package com.condoi.vnmod.client.teaset;

import com.condoi.vnmod.feature.teaset.blockentity.PlateBlockEntity;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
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
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else if >=1.21.9 {
/*import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.level.block.state.BlockState;
*///?}

/**
 * Dynamic renderer for {@link PlateBlockEntity}, rendering an optional glass cup on top of the porcelain plate.
 */
//? if >=1.21.9 {
public class PlateRenderer implements BlockEntityRenderer<PlateBlockEntity, PlateRenderer.PlateRenderState> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	private static final float CUP_OFFSET_Y = 0.4f / 16.0f;

	//? if >=26.1 {
	private final BlockModelResolver blockModelResolver;
	//?}

	public PlateRenderer(BlockEntityRendererProvider.Context context) {
		//? if >=26.1 {
		this.blockModelResolver = context.blockModelResolver();
		//?}
	}

	@Override
	public PlateRenderState createRenderState() {
		return new PlateRenderState();
	}

	@Override
	public void extractRenderState(
			PlateBlockEntity blockEntity,
			PlateRenderState state,
			float partialTick,
			Vec3 cameraPos,
			CrumblingOverlay crumblingOverlay
	) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPos, crumblingOverlay);
		//? if >=26.1 {
		if (blockEntity.hasGlassCup()) {
			state.hasGlassCup = true;
			blockModelResolver.update(state.glassCupModel,
					GlassCupItem.toBlockState(blockEntity.getGlassCup()),
					TeaTrayRenderHelper.displayContext());
		} else {
			state.hasGlassCup = false;
			state.glassCupModel.clear();
		}
		//?} else {
		/*if (blockEntity.hasGlassCup()) {
			state.hasGlassCup = true;
			state.glassCupState = GlassCupItem.toBlockState(blockEntity.getGlassCup());
		} else {
			state.hasGlassCup = false;
			state.glassCupState = null;
		}
		*///?}
	}

	@Override
	public void submit(
			PlateRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			CameraRenderState cameraRenderState
	) {
		//? if >=26.1 {
		if (!state.hasGlassCup || state.glassCupModel.isEmpty()) {
			return;
		}
		poseStack.pushPose();
		poseStack.translate(0.0f, CUP_OFFSET_Y, 0.0f);
		state.glassCupModel.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
		//?} else {
		/*if (!state.hasGlassCup || state.glassCupState == null) {
			return;
		}
		poseStack.pushPose();
		poseStack.translate(0.0f, CUP_OFFSET_Y, 0.0f);
		collector.submitBlock(poseStack, state.glassCupState, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
		*///?}
	}

	public static class PlateRenderState extends BlockEntityRenderState {
		public boolean hasGlassCup = false;
		//? if >=26.1 {
		public final BlockModelRenderState glassCupModel = new BlockModelRenderState();
		//?} else {
		/*public BlockState glassCupState;
		*///?}
	}
}
//?} else if >=1.21.5 {
/*public class PlateRenderer implements BlockEntityRenderer<PlateBlockEntity> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	public PlateRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public void render(
			PlateBlockEntity blockEntity,
			float partialTick,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay,
			Vec3 cameraPos
	) {
		TeaTrayRenderHelper.renderPlate(blockEntity, poseStack, bufferSource, packedLight, packedOverlay);
	}
}
*///?} else {
/*public class PlateRenderer implements BlockEntityRenderer<PlateBlockEntity> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	public PlateRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public void render(
			PlateBlockEntity blockEntity,
			float partialTick,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay
	) {
		TeaTrayRenderHelper.renderPlate(blockEntity, poseStack, bufferSource, packedLight, packedOverlay);
	}
}
*///?}
