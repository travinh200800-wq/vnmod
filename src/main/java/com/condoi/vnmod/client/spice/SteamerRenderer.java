package com.condoi.vnmod.client.spice;

import com.condoi.vnmod.feature.spice.block.SteamerBlock;
import com.condoi.vnmod.feature.spice.blockentity.SteamerBlockEntity;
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
 * Renders steamed items inside an open Bamboo Steamer (Y = 0.14).
 */
//? if >=1.21.9 {
public class SteamerRenderer implements BlockEntityRenderer<SteamerBlockEntity, SteamerRenderer.State> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	public static final float SCALE = 0.36f;
	public static final float RACK_Y = 0.14f;
	public static final float[][] SLOTS = {
			{ 0.37f, RACK_Y, 0.37f,  15.0f },
			{ 0.63f, RACK_Y, 0.37f, -20.0f },
			{ 0.37f, RACK_Y, 0.63f, 160.0f },
			{ 0.63f, RACK_Y, 0.63f, -155.0f }
	};

	private final ItemModelResolver itemModelResolver;

	public SteamerRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(
			SteamerBlockEntity be,
			State state,
			float partialTick,
			Vec3 cameraPos,
			CrumblingOverlay crumblingOverlay
	) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPos, crumblingOverlay);
		boolean open = be.getBlockState().hasProperty(SteamerBlock.OPEN) && be.getBlockState().getValue(SteamerBlock.OPEN);
		for (int i = 0; i < 4; i++) {
			ItemStack stack = open ? be.getDisplayStack(i) : ItemStack.EMPTY;
			if (!stack.isEmpty()) {
				state.present[i] = true;
				itemModelResolver.updateForTopItem(
						state.items[i], stack, ItemDisplayContext.NONE, be.getLevel(), null, (int) be.getBlockPos().asLong() + i);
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
			poseStack.translate(SLOTS[i][0], SLOTS[i][1] + 0.5f * SCALE, SLOTS[i][2]);
			poseStack.rotateAround(Axis.YP.rotationDegrees(SLOTS[i][3]), 0.0f, 0.0f, 0.0f);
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
/*public class SteamerRenderer implements BlockEntityRenderer<SteamerBlockEntity> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	public static final float SCALE = 0.36f;
	public static final float RACK_Y = 0.14f;
	public static final float[][] SLOTS = {
			{ 0.37f, RACK_Y, 0.37f,  15.0f },
			{ 0.63f, RACK_Y, 0.37f, -20.0f },
			{ 0.37f, RACK_Y, 0.63f, 160.0f },
			{ 0.63f, RACK_Y, 0.63f, -155.0f }
	};

	public SteamerRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public void render(SteamerBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, Vec3 cameraPos) {
		if (be.getBlockState().hasProperty(SteamerBlock.OPEN) && !be.getBlockState().getValue(SteamerBlock.OPEN)) return;
		var renderer = Minecraft.getInstance().getItemRenderer();
		for (int i = 0; i < 4; i++) {
			ItemStack stack = be.getDisplayStack(i);
			if (stack.isEmpty()) continue;
			poseStack.pushPose();
			poseStack.translate(SLOTS[i][0], SLOTS[i][1] + 0.5f * SCALE, SLOTS[i][2]);
			poseStack.rotateAround(Axis.YP.rotationDegrees(SLOTS[i][3]), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE, SCALE, SCALE);
			renderer.renderStatic(stack, ItemDisplayContext.NONE, packedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, be.getLevel(), i);
			poseStack.popPose();
		}
	}
}
*///?} else {
/*public class SteamerRenderer implements BlockEntityRenderer<SteamerBlockEntity> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	public static final float SCALE = 0.36f;
	public static final float RACK_Y = 0.14f;
	public static final float[][] SLOTS = {
			{ 0.37f, RACK_Y, 0.37f,  15.0f },
			{ 0.63f, RACK_Y, 0.37f, -20.0f },
			{ 0.37f, RACK_Y, 0.63f, 160.0f },
			{ 0.63f, RACK_Y, 0.63f, -155.0f }
	};

	public SteamerRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public void render(SteamerBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
		if (be.getBlockState().hasProperty(SteamerBlock.OPEN) && !be.getBlockState().getValue(SteamerBlock.OPEN)) return;
		var renderer = Minecraft.getInstance().getItemRenderer();
		for (int i = 0; i < 4; i++) {
			ItemStack stack = be.getDisplayStack(i);
			if (stack.isEmpty()) continue;
			poseStack.pushPose();
			poseStack.translate(SLOTS[i][0], SLOTS[i][1] + 0.5f * SCALE, SLOTS[i][2]);
			poseStack.rotateAround(Axis.YP.rotationDegrees(SLOTS[i][3]), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE, SCALE, SCALE);
			renderer.renderStatic(stack, ItemDisplayContext.NONE, packedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, be.getLevel(), i);
			poseStack.popPose();
		}
	}
}
*///?}
