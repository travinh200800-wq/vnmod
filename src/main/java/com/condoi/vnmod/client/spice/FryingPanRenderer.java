package com.condoi.vnmod.client.spice;

import com.condoi.vnmod.feature.spice.blockentity.FryingPanBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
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
 * Dynamic 3D sizzling food renderer for {@link FryingPanBlockEntity} (also reused by TeaCartRenderer).
 */
//? if >=1.21.9 {
public class FryingPanRenderer implements BlockEntityRenderer<FryingPanBlockEntity, FryingPanRenderer.State> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	public static final float SCALE = 0.34f;
	public static final float[][] SLOTS = {
			{ 0.38f, 0.11f, 0.38f,  15.0f },
			{ 0.62f, 0.12f, 0.38f, -25.0f },
			{ 0.38f, 0.12f, 0.62f, 145.0f },
			{ 0.62f, 0.11f, 0.62f, -155.0f }
	};

	private final ItemModelResolver itemModelResolver;

	public FryingPanRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(
			FryingPanBlockEntity be,
			State state,
			float partialTick,
			Vec3 cameraPos,
			CrumblingOverlay crumblingOverlay
	) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPos, crumblingOverlay);
		for (int i = 0; i < 4; i++) {
			ItemStack stack = be.getDisplayStack(i);
			if (!stack.isEmpty()) {
				state.present[i] = true;
				itemModelResolver.updateForTopItem(
						state.items[i], stack, ItemDisplayContext.FIXED, be.getLevel(), null, (int) be.getBlockPos().asLong() + i);
			} else {
				state.present[i] = false;
				state.items[i].clear();
			}
		}
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
		for (int i = 0; i < 4; i++) {
			if (!state.present[i] || state.items[i].isEmpty()) continue;
			poseStack.pushPose();
			poseStack.translate(SLOTS[i][0], SLOTS[i][1], SLOTS[i][2]);
			poseStack.rotateAround(Axis.YP.rotationDegrees(SLOTS[i][3]), 0.0f, 0.0f, 0.0f);
			poseStack.rotateAround(Axis.XP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE, SCALE, SCALE);
			state.items[i].submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}

	public static class State extends BlockEntityRenderState {
		public final boolean[] present = new boolean[4];
		public final ItemStackRenderState[] items = new ItemStackRenderState[]{
				new ItemStackRenderState(), new ItemStackRenderState(),
				new ItemStackRenderState(), new ItemStackRenderState()
		};
	}
}
//?} else if >=1.21.5 {
/*public class FryingPanRenderer implements BlockEntityRenderer<FryingPanBlockEntity> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	public static final float SCALE = 0.34f;
	public static final float[][] SLOTS = {
			{ 0.38f, 0.11f, 0.38f,  15.0f },
			{ 0.62f, 0.12f, 0.38f, -25.0f },
			{ 0.38f, 0.12f, 0.62f, 145.0f },
			{ 0.62f, 0.11f, 0.62f, -155.0f }
	};

	public FryingPanRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public void render(FryingPanBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, Vec3 cameraPos) {
		var renderer = Minecraft.getInstance().getItemRenderer();
		for (int i = 0; i < 4; i++) {
			ItemStack stack = be.getDisplayStack(i);
			if (stack.isEmpty()) continue;
			poseStack.pushPose();
			poseStack.translate(SLOTS[i][0], SLOTS[i][1], SLOTS[i][2]);
			poseStack.rotateAround(Axis.YP.rotationDegrees(SLOTS[i][3]), 0.0f, 0.0f, 0.0f);
			poseStack.rotateAround(Axis.XP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE, SCALE, SCALE);
			renderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, be.getLevel(), i);
			poseStack.popPose();
		}
	}
}
*///?} else {
/*public class FryingPanRenderer implements BlockEntityRenderer<FryingPanBlockEntity> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	public static final float SCALE = 0.34f;
	public static final float[][] SLOTS = {
			{ 0.38f, 0.11f, 0.38f,  15.0f },
			{ 0.62f, 0.12f, 0.38f, -25.0f },
			{ 0.38f, 0.12f, 0.62f, 145.0f },
			{ 0.62f, 0.11f, 0.62f, -155.0f }
	};

	public FryingPanRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public void render(FryingPanBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
		var renderer = Minecraft.getInstance().getItemRenderer();
		for (int i = 0; i < 4; i++) {
			ItemStack stack = be.getDisplayStack(i);
			if (stack.isEmpty()) continue;
			poseStack.pushPose();
			poseStack.translate(SLOTS[i][0], SLOTS[i][1], SLOTS[i][2]);
			poseStack.rotateAround(Axis.YP.rotationDegrees(SLOTS[i][3]), 0.0f, 0.0f, 0.0f);
			poseStack.rotateAround(Axis.XP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE, SCALE, SCALE);
			renderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, be.getLevel(), i);
			poseStack.popPose();
		}
	}
}
*///?}
