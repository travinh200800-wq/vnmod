package com.condoi.vnmod.client.teaset;

import com.condoi.vnmod.feature.teaset.block.TeaCartBlock;
import com.condoi.vnmod.feature.teaset.blockentity.TeaCartBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.TeaTrayStorage;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;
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
*///?}

/**
 * Dynamic renderer for the up to 4 individual showcase cups inside {@link TeaCartBlockEntity}.
 */
//? if >=1.21.9 {
public class TeaCartRenderer implements BlockEntityRenderer<TeaCartBlockEntity, TeaCartRenderer.CartRenderState> {
	private record CupPos(float dx, float dz) {
	}

	// Shifted +6.5 px along +X to align inside the 2-block cart cabinet
	private static final CupPos[] SHOWCASE_CUPS = {
			new CupPos(12.5f / 16.0f, -4.2f / 16.0f),
			new CupPos(16.1f / 16.0f, -4.2f / 16.0f),
			new CupPos(12.5f / 16.0f, -1.6f / 16.0f),
			new CupPos(16.1f / 16.0f, -1.6f / 16.0f)
	};
	private static final float CUP_Y = 15.0f / 16.0f;

	//? if >=26.1 {
	private final BlockModelResolver blockModelResolver;
	//?}

	public TeaCartRenderer(BlockEntityRendererProvider.Context context) {
		//? if >=26.1 {
		this.blockModelResolver = context.blockModelResolver();
		//?}
	}

	@Override
	public CartRenderState createRenderState() {
		return new CartRenderState();
	}

	@Override
	public void extractRenderState(
			TeaCartBlockEntity blockEntity,
			CartRenderState state,
			float partialTick,
			Vec3 cameraPos,
			CrumblingOverlay crumblingOverlay
	) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPos, crumblingOverlay);
		state.facing = blockEntity.getBlockState().getValue(TeaCartBlock.FACING);
		TeaTrayStorage storage = blockEntity.getCupStorage();
		for (int i = 0; i < SHOWCASE_CUPS.length; i++) {
			//? if >=26.1 {
			if (storage.hasCupAt(i)) {
				BlockState cupState = TeaTrayRenderHelper.resolveCupBlockState(storage.getCupStackAt(i));
				blockModelResolver.update(state.cupModels[i], cupState, TeaTrayRenderHelper.displayContext());
			} else {
				state.cupModels[i].clear();
			}
			//?} else {
			/*state.cupStates[i] = storage.hasCupAt(i)
					? TeaTrayRenderHelper.resolveCupBlockState(storage.getCupStackAt(i))
					: null;
			*///?}
		}
	}

	@Override
	public void submit(
			CartRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			CameraRenderState cameraRenderState
	) {
		Quaternionf facingRot = TeaTrayRenderHelper.facingRotation(state.facing);

		poseStack.pushPose();
		if (facingRot != null) {
			poseStack.rotateAround(facingRot, 0.5f, 0.0f, 0.5f);
		}
		for (int i = 0; i < SHOWCASE_CUPS.length; i++) {
			//? if >=26.1 {
			if (state.cupModels[i].isEmpty()) {
				continue;
			}
			CupPos cupPos = SHOWCASE_CUPS[i];
			poseStack.pushPose();
			poseStack.translate(cupPos.dx(), CUP_Y, cupPos.dz());
			state.cupModels[i].submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
			//?} else {
			/*if (state.cupStates[i] == null) {
				continue;
			}
			CupPos cupPos = SHOWCASE_CUPS[i];
			poseStack.pushPose();
			poseStack.translate(cupPos.dx(), CUP_Y, cupPos.dz());
			collector.submitBlock(poseStack, state.cupStates[i], state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
			*///?}
		}
		poseStack.popPose();
	}

	public static class CartRenderState extends BlockEntityRenderState {
		public Direction facing = Direction.NORTH;
		//? if >=26.1 {
		public final BlockModelRenderState[] cupModels = new BlockModelRenderState[SHOWCASE_CUPS.length];

		public CartRenderState() {
			for (int i = 0; i < cupModels.length; i++) {
				cupModels[i] = new BlockModelRenderState();
			}
		}
		//?} else {
		/*public final BlockState[] cupStates = new BlockState[SHOWCASE_CUPS.length];
		*///?}
	}
}
//?} else if >=1.21.5 {
/*public class TeaCartRenderer implements BlockEntityRenderer<TeaCartBlockEntity> {
	public TeaCartRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public void render(
			TeaCartBlockEntity blockEntity,
			float partialTick,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay,
			Vec3 cameraPos
	) {
		TeaTrayRenderHelper.renderTeaCart(blockEntity, poseStack, bufferSource, packedLight, packedOverlay);
	}
}
*///?} else {
/*public class TeaCartRenderer implements BlockEntityRenderer<TeaCartBlockEntity> {
	public TeaCartRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public void render(
			TeaCartBlockEntity blockEntity,
			float partialTick,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay
	) {
		TeaTrayRenderHelper.renderTeaCart(blockEntity, poseStack, bufferSource, packedLight, packedOverlay);
	}
}
*///?}
