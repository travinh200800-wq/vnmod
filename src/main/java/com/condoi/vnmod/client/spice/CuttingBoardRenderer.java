package com.condoi.vnmod.client.spice;

import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.CuttingBoardBlock;
import com.condoi.vnmod.feature.spice.blockentity.CuttingBoardBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.phys.Vec3;
//?} else if >=1.21.5 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
*///?} else {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
*///?}
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else if >=1.21.9 {
/*import net.minecraft.client.renderer.state.CameraRenderState;
*///?}

/**
 * Dynamic 3D renderer for ingredients lying flush on {@link CuttingBoardBlockEntity}.
 * Uses ItemDisplayContext.NONE for custom 3D models (bottom at y=0 -> flush on board surface)
 * and ItemDisplayContext.FIXED + rotateX(90) for 2D flat items.
 */
//? if >=1.21.9 {
public class CuttingBoardRenderer implements BlockEntityRenderer<CuttingBoardBlockEntity, CuttingBoardRenderer.State> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	private static final float SCALE_3D = 0.68f;
	private static final float SCALE_2D = 0.56f;

	private final ItemModelResolver itemModelResolver;

	public CuttingBoardRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	public static boolean isCustom3dModel(ItemStack stack) {
		return stack.is(SpiceFeature.ROASTED_CORN)
				|| stack.is(SpiceFeature.SCALLION_OIL_ROASTED_CORN)
				|| stack.is(SpiceFeature.BOILED_PORK_SKIN)
				|| stack.is(SpiceFeature.SHREDDED_PORK_SKIN)
				|| stack.is(SpiceFeature.PORK_SKIN)
				|| stack.is(SpiceFeature.BI_HEO);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(
			CuttingBoardBlockEntity be,
			State state,
			float partialTick,
			Vec3 cameraPos,
			CrumblingOverlay crumblingOverlay
	) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPos, crumblingOverlay);
		BlockState bs = be.getBlockState();
		state.heightY = bs.getBlock() instanceof CuttingBoardBlock cb ? (float) (cb.getHeightPx() / 16.0) : (2.0f / 16.0f);
		state.facing = bs.hasProperty(CuttingBoardBlock.FACING) ? bs.getValue(CuttingBoardBlock.FACING) : Direction.NORTH;
		ItemStack stack = be.getDisplayStack();
		if (!stack.isEmpty()) {
			state.present = true;
			state.is3d = isCustom3dModel(stack);
			ItemDisplayContext ctx = state.is3d ? ItemDisplayContext.NONE : ItemDisplayContext.FIXED;
			itemModelResolver.updateForTopItem(
					state.item, stack, ctx, be.getLevel(), null, (int) be.getBlockPos().asLong());
		} else {
			state.present = false;
			state.item.clear();
		}
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
		if (!state.present || state.item.isEmpty()) return;
		poseStack.pushPose();
		if (state.is3d) {
			// Bottom of [0..16] model sits at -0.5 * SCALE_3D, so +0.5 * SCALE_3D rests 100% flush on heightY
			poseStack.translate(0.5f, state.heightY + 0.5f * SCALE_3D, 0.5f);
			poseStack.rotateAround(Axis.YP.rotationDegrees(-state.facing.toYRot()), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE_3D, SCALE_3D, SCALE_3D);
		} else {
			poseStack.translate(0.5f, state.heightY + 0.02f, 0.5f);
			poseStack.rotateAround(Axis.YP.rotationDegrees(-state.facing.toYRot()), 0.0f, 0.0f, 0.0f);
			poseStack.rotateAround(Axis.XP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE_2D, SCALE_2D, SCALE_2D);
		}
		state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}

	public static class State extends BlockEntityRenderState {
		public boolean present;
		public boolean is3d;
		public float heightY = 2.0f / 16.0f;
		public Direction facing = Direction.NORTH;
		public final ItemStackRenderState item = new ItemStackRenderState();
	}
}
//?} else if >=1.21.5 {
/*public class CuttingBoardRenderer implements BlockEntityRenderer<CuttingBoardBlockEntity> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	private static final float SCALE_3D = 0.68f;
	private static final float SCALE_2D = 0.56f;

	public CuttingBoardRenderer(BlockEntityRendererProvider.Context context) {}

	public static boolean isCustom3dModel(ItemStack stack) {
		return stack.is(SpiceFeature.ROASTED_CORN)
				|| stack.is(SpiceFeature.SCALLION_OIL_ROASTED_CORN)
				|| stack.is(SpiceFeature.BOILED_PORK_SKIN)
				|| stack.is(SpiceFeature.SHREDDED_PORK_SKIN)
				|| stack.is(SpiceFeature.PORK_SKIN)
				|| stack.is(SpiceFeature.BI_HEO);
	}

	@Override
	public void render(CuttingBoardBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, Vec3 cameraPos) {
		ItemStack stack = be.getDisplayStack();
		if (stack.isEmpty()) return;
		BlockState bs = be.getBlockState();
		float heightY = bs.getBlock() instanceof CuttingBoardBlock cb ? (float) (cb.getHeightPx() / 16.0) : (2.0f / 16.0f);
		Direction facing = bs.hasProperty(CuttingBoardBlock.FACING) ? bs.getValue(CuttingBoardBlock.FACING) : Direction.NORTH;
		boolean is3d = isCustom3dModel(stack);
		poseStack.pushPose();
		if (is3d) {
			poseStack.translate(0.5f, heightY + 0.5f * SCALE_3D, 0.5f);
			poseStack.rotateAround(Axis.YP.rotationDegrees(-facing.toYRot()), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE_3D, SCALE_3D, SCALE_3D);
		} else {
			poseStack.translate(0.5f, heightY + 0.02f, 0.5f);
			poseStack.rotateAround(Axis.YP.rotationDegrees(-facing.toYRot()), 0.0f, 0.0f, 0.0f);
			poseStack.rotateAround(Axis.XP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE_2D, SCALE_2D, SCALE_2D);
		}
		Minecraft.getInstance().getItemRenderer().renderStatic(stack, is3d ? ItemDisplayContext.NONE : ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, be.getLevel(), 0);
		poseStack.popPose();
	}
}
*///?} else {
/*public class CuttingBoardRenderer implements BlockEntityRenderer<CuttingBoardBlockEntity> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	private static final float SCALE_3D = 0.68f;
	private static final float SCALE_2D = 0.56f;

	public CuttingBoardRenderer(BlockEntityRendererProvider.Context context) {}

	public static boolean isCustom3dModel(ItemStack stack) {
		return stack.is(SpiceFeature.ROASTED_CORN)
				|| stack.is(SpiceFeature.SCALLION_OIL_ROASTED_CORN)
				|| stack.is(SpiceFeature.BOILED_PORK_SKIN)
				|| stack.is(SpiceFeature.SHREDDED_PORK_SKIN)
				|| stack.is(SpiceFeature.PORK_SKIN)
				|| stack.is(SpiceFeature.BI_HEO);
	}

	@Override
	public void render(CuttingBoardBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
		ItemStack stack = be.getDisplayStack();
		if (stack.isEmpty()) return;
		BlockState bs = be.getBlockState();
		float heightY = bs.getBlock() instanceof CuttingBoardBlock cb ? (float) (cb.getHeightPx() / 16.0) : (2.0f / 16.0f);
		Direction facing = bs.hasProperty(CuttingBoardBlock.FACING) ? bs.getValue(CuttingBoardBlock.FACING) : Direction.NORTH;
		boolean is3d = isCustom3dModel(stack);
		poseStack.pushPose();
		if (is3d) {
			poseStack.translate(0.5f, heightY + 0.5f * SCALE_3D, 0.5f);
			poseStack.rotateAround(Axis.YP.rotationDegrees(-facing.toYRot()), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE_3D, SCALE_3D, SCALE_3D);
		} else {
			poseStack.translate(0.5f, heightY + 0.02f, 0.5f);
			poseStack.rotateAround(Axis.YP.rotationDegrees(-facing.toYRot()), 0.0f, 0.0f, 0.0f);
			poseStack.rotateAround(Axis.XP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE_2D, SCALE_2D, SCALE_2D);
		}
		Minecraft.getInstance().getItemRenderer().renderStatic(stack, is3d ? ItemDisplayContext.NONE : ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, be.getLevel(), 0);
		poseStack.popPose();
	}
}
*///?}
