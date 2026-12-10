package com.condoi.vnmod.client.spice;

import com.condoi.vnmod.feature.spice.block.CookingPotBlock;
import com.condoi.vnmod.feature.spice.blockentity.CookingPotBlockEntity;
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
 * Dynamic 3D item renderer for {@link CookingPotBlockEntity}: renders up to 8 visible submerged 3D items
 * inside the pot water using ItemDisplayContext.NONE so items never float above the pot rim.
 */
//? if >=1.21.9 {
public class CookingPotRenderer implements BlockEntityRenderer<CookingPotBlockEntity, CookingPotRenderer.State> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	public static final int VISIBLE_SLOTS = 8;
	public static final float SCALE = 0.42f;
	// { x, bottomSurfaceY, z, yRot } — bottomSurfaceY is converted via +0.5f * SCALE so y=0 of 3D model rests inside pot water!
	public static final float[][] SLOTS = {
			{ 0.41f, 0.11f, 0.41f,   20.0f },
			{ 0.59f, 0.11f, 0.41f,  -30.0f },
			{ 0.41f, 0.11f, 0.59f,  150.0f },
			{ 0.59f, 0.11f, 0.59f, -140.0f },
			{ 0.50f, 0.19f, 0.39f,   75.0f },
			{ 0.61f, 0.19f, 0.50f,  -85.0f },
			{ 0.50f, 0.19f, 0.61f,  110.0f },
			{ 0.39f, 0.19f, 0.50f,  -15.0f }
	};

	private final ItemModelResolver itemModelResolver;

	public CookingPotRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(
			CookingPotBlockEntity be,
			State state,
			float partialTick,
			Vec3 cameraPos,
			CrumblingOverlay crumblingOverlay
	) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPos, crumblingOverlay);
		state.hasSteamer = be.getBlockState().hasProperty(CookingPotBlock.STEAMER) && be.getBlockState().getValue(CookingPotBlock.STEAMER);
		boolean hasLid = (be.getBlockState().hasProperty(CookingPotBlock.LID) && be.getBlockState().getValue(CookingPotBlock.LID))
				|| (be.getBlockState().hasProperty(CookingPotBlock.STAGE) && (be.getBlockState().getValue(CookingPotBlock.STAGE) == CookingPotBlock.PotStage.SOY_MILK || be.getBlockState().getValue(CookingPotBlock.STAGE) == CookingPotBlock.PotStage.BROKEN_RICE));
		int filled = 0;
		for (int i = 0; !hasLid && i < CookingPotBlockEntity.MAX_SLOTS && filled < VISIBLE_SLOTS; i++) {
			ItemStack stack = be.getDisplayStack(i);
			if (!stack.isEmpty()) {
				state.present[filled] = true;
				itemModelResolver.updateForTopItem(
						state.items[filled], stack, ItemDisplayContext.NONE, be.getLevel(), null, (int) be.getBlockPos().asLong() + filled);
				filled++;
			}
		}
		for (int i = filled; i < VISIBLE_SLOTS; i++) {
			state.present[i] = false;
			state.items[i].clear();
		}
	}

	@Override
	public void submit(
			State state,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			CameraRenderState cameraRenderState
	) {
		for (int i = 0; i < VISIBLE_SLOTS; i++) {
			if (!state.present[i] || state.items[i].isEmpty()) continue;
			poseStack.pushPose();
			float yOff = state.hasSteamer ? 0.43f : 0.0f;
			poseStack.translate(SLOTS[i][0], SLOTS[i][1] + yOff + 0.5f * SCALE, SLOTS[i][2]);
			poseStack.rotateAround(Axis.YP.rotationDegrees(SLOTS[i][3]), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE, SCALE, SCALE);
			state.items[i].submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}

	public static class State extends BlockEntityRenderState {
		public boolean hasSteamer = false;
		public final boolean[] present = new boolean[VISIBLE_SLOTS];
		public final ItemStackRenderState[] items = new ItemStackRenderState[]{
				new ItemStackRenderState(), new ItemStackRenderState(),
				new ItemStackRenderState(), new ItemStackRenderState(),
				new ItemStackRenderState(), new ItemStackRenderState(),
				new ItemStackRenderState(), new ItemStackRenderState()
		};
	}
}
//?} else if >=1.21.5 {
/*public class CookingPotRenderer implements BlockEntityRenderer<CookingPotBlockEntity> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	public static final int VISIBLE_SLOTS = 8;
	public static final float SCALE = 0.42f;
	public static final float[][] SLOTS = {
			{ 0.41f, 0.11f, 0.41f,   20.0f },
			{ 0.59f, 0.11f, 0.41f,  -30.0f },
			{ 0.41f, 0.11f, 0.59f,  150.0f },
			{ 0.59f, 0.11f, 0.59f, -140.0f },
			{ 0.50f, 0.19f, 0.39f,   75.0f },
			{ 0.61f, 0.19f, 0.50f,  -85.0f },
			{ 0.50f, 0.19f, 0.61f,  110.0f },
			{ 0.39f, 0.19f, 0.50f,  -15.0f }
	};

	public CookingPotRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public void render(CookingPotBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, Vec3 cameraPos) {
		var renderer = Minecraft.getInstance().getItemRenderer();
		boolean hasLid = (be.getBlockState().hasProperty(CookingPotBlock.LID) && be.getBlockState().getValue(CookingPotBlock.LID))
				|| (be.getBlockState().hasProperty(CookingPotBlock.STAGE) && (be.getBlockState().getValue(CookingPotBlock.STAGE) == CookingPotBlock.PotStage.SOY_MILK || be.getBlockState().getValue(CookingPotBlock.STAGE) == CookingPotBlock.PotStage.BROKEN_RICE));
		int filled = 0;
		for (int i = 0; !hasLid && i < CookingPotBlockEntity.MAX_SLOTS && filled < VISIBLE_SLOTS; i++) {
			ItemStack stack = be.getDisplayStack(i);
			if (stack.isEmpty()) continue;
			poseStack.pushPose();
			float yOff = (be.getBlockState().hasProperty(CookingPotBlock.STEAMER) && be.getBlockState().getValue(CookingPotBlock.STEAMER)) ? 0.43f : 0.0f;
			poseStack.translate(SLOTS[filled][0], SLOTS[filled][1] + yOff + 0.5f * SCALE, SLOTS[filled][2]);
			poseStack.rotateAround(Axis.YP.rotationDegrees(SLOTS[filled][3]), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE, SCALE, SCALE);
			renderer.renderStatic(stack, ItemDisplayContext.NONE, packedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, be.getLevel(), filled);
			poseStack.popPose();
			filled++;
		}
	}
}
*///?} else {
/*public class CookingPotRenderer implements BlockEntityRenderer<CookingPotBlockEntity> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	public static final int VISIBLE_SLOTS = 8;
	public static final float SCALE = 0.42f;
	public static final float[][] SLOTS = {
			{ 0.41f, 0.11f, 0.41f,   20.0f },
			{ 0.59f, 0.11f, 0.41f,  -30.0f },
			{ 0.41f, 0.11f, 0.59f,  150.0f },
			{ 0.59f, 0.11f, 0.59f, -140.0f },
			{ 0.50f, 0.19f, 0.39f,   75.0f },
			{ 0.61f, 0.19f, 0.50f,  -85.0f },
			{ 0.50f, 0.19f, 0.61f,  110.0f },
			{ 0.39f, 0.19f, 0.50f,  -15.0f }
	};

	public CookingPotRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public void render(CookingPotBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
		var renderer = Minecraft.getInstance().getItemRenderer();
		boolean hasLid = (be.getBlockState().hasProperty(CookingPotBlock.LID) && be.getBlockState().getValue(CookingPotBlock.LID))
				|| (be.getBlockState().hasProperty(CookingPotBlock.STAGE) && (be.getBlockState().getValue(CookingPotBlock.STAGE) == CookingPotBlock.PotStage.SOY_MILK || be.getBlockState().getValue(CookingPotBlock.STAGE) == CookingPotBlock.PotStage.BROKEN_RICE));
		int filled = 0;
		for (int i = 0; !hasLid && i < CookingPotBlockEntity.MAX_SLOTS && filled < VISIBLE_SLOTS; i++) {
			ItemStack stack = be.getDisplayStack(i);
			if (stack.isEmpty()) continue;
			poseStack.pushPose();
			float yOff = (be.getBlockState().hasProperty(CookingPotBlock.STEAMER) && be.getBlockState().getValue(CookingPotBlock.STEAMER)) ? 0.43f : 0.0f;
			poseStack.translate(SLOTS[filled][0], SLOTS[filled][1] + yOff + 0.5f * SCALE, SLOTS[filled][2]);
			poseStack.rotateAround(Axis.YP.rotationDegrees(SLOTS[filled][3]), 0.0f, 0.0f, 0.0f);
			poseStack.scale(SCALE, SCALE, SCALE);
			renderer.renderStatic(stack, ItemDisplayContext.NONE, packedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, be.getLevel(), filled);
			poseStack.popPose();
			filled++;
		}
	}
}
*///?}
