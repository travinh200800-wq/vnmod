package com.condoi.vnmod.client.spice;

import com.condoi.vnmod.feature.spice.block.SmokingRackBlock;
import com.condoi.vnmod.feature.spice.blockentity.SmokingRackBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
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
 * Renders up to 4 buffalo meat strips hanging vertically from the 4 iron hooks
 * under the wall-mounted Giàn Gác Bếp!
 */
//? if >=1.21.9 {
public class SmokingRackRenderer implements BlockEntityRenderer<SmokingRackBlockEntity, SmokingRackRenderer.State> {
	public static final float SCALE = 0.44f;
	public static final float HOOK_Y = 0.43f;
	public static final float HOOK_Z = 10.6f / 16.0f;
	public static final float[] HOOK_XS = {
			2.6f / 16.0f, 6.2f / 16.0f, 9.8f / 16.0f, 13.4f / 16.0f
	};

	private final ItemModelResolver itemModelResolver;

	public SmokingRackRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	private static float facingYaw(Direction dir) {
		return switch (dir) {
			case EAST -> -90.0f;
			case SOUTH -> 180.0f;
			case WEST -> 90.0f;
			default -> 0.0f;
		};
	}

	@Override
	public void extractRenderState(
			SmokingRackBlockEntity be,
			State state,
			float partialTick,
			Vec3 cameraPos,
			CrumblingOverlay crumblingOverlay
	) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPos, crumblingOverlay);
		Direction facing = be.getBlockState().hasProperty(SmokingRackBlock.FACING)
				? be.getBlockState().getValue(SmokingRackBlock.FACING)
				: Direction.NORTH;
		state.yaw = facingYaw(facing);
		for (int i = 0; i < 4; i++) {
			ItemStack stack = be.getDisplayStack(i);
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
			poseStack.translate(0.5f, 0.0f, 0.5f);
			poseStack.rotateAround(Axis.YP.rotationDegrees(state.yaw), 0.0f, 0.0f, 0.0f);
			poseStack.translate(HOOK_XS[i] - 0.5f, HOOK_Y, HOOK_Z - 0.5f);
			// Hang buffalo meat strip vertically straight down from the iron hook!
			poseStack.rotateAround(Axis.XP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE, SCALE, SCALE);
			state.items[i].submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}

	public static class State extends BlockEntityRenderState {
		public float yaw = 0.0f;
		public final boolean[] present = new boolean[4];
		public final ItemStackRenderState[] items = new ItemStackRenderState[]{
				new ItemStackRenderState(), new ItemStackRenderState(),
				new ItemStackRenderState(), new ItemStackRenderState()
		};
	}
}
//?} else if >=1.21.5 {
/*public class SmokingRackRenderer implements BlockEntityRenderer<SmokingRackBlockEntity> {
	public static final float SCALE = 0.44f;
	public static final float HOOK_Y = 0.43f;
	public static final float HOOK_Z = 10.6f / 16.0f;
	public static final float[] HOOK_XS = {
			2.6f / 16.0f, 6.2f / 16.0f, 9.8f / 16.0f, 13.4f / 16.0f
	};

	public SmokingRackRenderer(BlockEntityRendererProvider.Context context) {}

	private static float facingYaw(Direction dir) {
		return switch (dir) {
			case EAST -> -90.0f;
			case SOUTH -> 180.0f;
			case WEST -> 90.0f;
			default -> 0.0f;
		};
	}

	@Override
	public void render(SmokingRackBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, Vec3 cameraPos) {
		var renderer = Minecraft.getInstance().getItemRenderer();
		Direction facing = be.getBlockState().hasProperty(SmokingRackBlock.FACING)
				? be.getBlockState().getValue(SmokingRackBlock.FACING)
				: Direction.NORTH;
		float yaw = facingYaw(facing);
		for (int i = 0; i < 4; i++) {
			ItemStack stack = be.getDisplayStack(i);
			if (stack.isEmpty()) continue;
			poseStack.pushPose();
			poseStack.translate(0.5f, 0.0f, 0.5f);
			poseStack.rotateAround(Axis.YP.rotationDegrees(yaw), 0.0f, 0.0f, 0.0f);
			poseStack.translate(HOOK_XS[i] - 0.5f, HOOK_Y, HOOK_Z - 0.5f);
			poseStack.rotateAround(Axis.XP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE, SCALE, SCALE);
			renderer.renderStatic(stack, ItemDisplayContext.NONE, packedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, be.getLevel(), i);
			poseStack.popPose();
		}
	}
}
*///?} else {
/*public class SmokingRackRenderer implements BlockEntityRenderer<SmokingRackBlockEntity> {
	public static final float SCALE = 0.44f;
	public static final float HOOK_Y = 0.43f;
	public static final float HOOK_Z = 10.6f / 16.0f;
	public static final float[] HOOK_XS = {
			2.6f / 16.0f, 6.2f / 16.0f, 9.8f / 16.0f, 13.4f / 16.0f
	};

	public SmokingRackRenderer(BlockEntityRendererProvider.Context context) {}

	private static float facingYaw(Direction dir) {
		return switch (dir) {
			case EAST -> -90.0f;
			case SOUTH -> 180.0f;
			case WEST -> 90.0f;
			default -> 0.0f;
		};
	}

	@Override
	public void render(SmokingRackBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
		var renderer = Minecraft.getInstance().getItemRenderer();
		Direction facing = be.getBlockState().hasProperty(SmokingRackBlock.FACING)
				? be.getBlockState().getValue(SmokingRackBlock.FACING)
				: Direction.NORTH;
		float yaw = facingYaw(facing);
		for (int i = 0; i < 4; i++) {
			ItemStack stack = be.getDisplayStack(i);
			if (stack.isEmpty()) continue;
			poseStack.pushPose();
			poseStack.translate(0.5f, 0.0f, 0.5f);
			poseStack.rotateAround(Axis.YP.rotationDegrees(yaw), 0.0f, 0.0f, 0.0f);
			poseStack.translate(HOOK_XS[i] - 0.5f, HOOK_Y, HOOK_Z - 0.5f);
			poseStack.rotateAround(Axis.XP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE, SCALE, SCALE);
			renderer.renderStatic(stack, ItemDisplayContext.NONE, packedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, be.getLevel(), i);
			poseStack.popPose();
		}
	}
}
*///?}
