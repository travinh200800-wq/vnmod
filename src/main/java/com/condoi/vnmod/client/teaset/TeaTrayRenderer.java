package com.condoi.vnmod.client.teaset;

import com.condoi.vnmod.feature.teaset.blockentity.TeaTrayBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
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
//? if >=1.21.5 {
import net.minecraft.world.phys.Vec3;
//?}
//? if >=1.21.9 {
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
//?}

/**
 * Dynamic renderer for standalone {@link TeaTrayBlockEntity}, drawing teapot and per-cup tea levels.
 */
//? if >=1.21.9 {
public class TeaTrayRenderer implements BlockEntityRenderer<TeaTrayBlockEntity, TeaTrayRenderState> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	//? if >=26.1 {
	private final BlockModelResolver blockModelResolver;
	//?}

	public TeaTrayRenderer(BlockEntityRendererProvider.Context context) {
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
			TeaTrayBlockEntity blockEntity,
			TeaTrayRenderState state,
			float partialTick,
			Vec3 cameraPos,
			CrumblingOverlay crumblingOverlay
	) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPos, crumblingOverlay);
		state.hasTray = true;
		//? if >=26.1 {
		state.trayModel.clear();
		TeaTrayRenderHelper.extractStorage(blockModelResolver, blockEntity.getStorage(), state);
		//?} else {
		/*state.trayState = null;
		TeaTrayRenderHelper.extractStorage(blockEntity.getStorage(), state);
		*///?}
	}

	@Override
	public void submit(
			TeaTrayRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			CameraRenderState cameraRenderState
	) {
		TeaTrayRenderHelper.submitContents(state, poseStack, collector);
	}
}
//?} else if >=1.21.5 {
/*public class TeaTrayRenderer implements BlockEntityRenderer<TeaTrayBlockEntity> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	public TeaTrayRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public void render(
			TeaTrayBlockEntity blockEntity,
			float partialTick,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay,
			Vec3 cameraPos
	) {
		TeaTrayRenderHelper.renderContents(blockEntity.getStorage(), poseStack, bufferSource, packedLight, packedOverlay);
	}
}
*///?} else {
/*public class TeaTrayRenderer implements BlockEntityRenderer<TeaTrayBlockEntity> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	public TeaTrayRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public void render(
			TeaTrayBlockEntity blockEntity,
			float partialTick,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay
	) {
		TeaTrayRenderHelper.renderContents(blockEntity.getStorage(), poseStack, bufferSource, packedLight, packedOverlay);
	}
}
*///?}
