package com.condoi.vnmod.client.xiangqi;

import com.condoi.vnmod.VnMod;
import com.condoi.vnmod.feature.xiangqi.block.XiangqiBoardBlock;
import com.condoi.vnmod.feature.xiangqi.blockentity.XiangqiBoardBlockEntity;
import com.condoi.vnmod.feature.xiangqi.logic.XiangqiBoardState;
import com.condoi.vnmod.feature.xiangqi.logic.XiangqiPiece;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
//? if >=1.21.11 {
import net.minecraft.client.renderer.rendertype.RenderTypes;
//?} else {
/*import net.minecraft.client.renderer.RenderType;
 *///?}
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.world.phys.Vec3;
//?} else if >=1.21.5 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
*///?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
 *///?}
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else if >=1.21.9 {
/*import net.minecraft.client.renderer.state.CameraRenderState;
 *///?}

//? if >=1.21.9 {
public class XiangqiBoardRenderer implements BlockEntityRenderer<XiangqiBoardBlockEntity, XiangqiBoardRenderer.XiangqiRenderState> {
	@Override
	public int getViewDistance() {
		return 28;
	}

    private static final Identifier PIECES_TEX = Identifier.fromNamespaceAndPath(VnMod.MOD_ID, "textures/block/xiangqi_pieces.png");

    public XiangqiBoardRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public XiangqiRenderState createRenderState() {
        return new XiangqiRenderState();
    }

    @Override
    public void extractRenderState(
            XiangqiBoardBlockEntity be,
            XiangqiRenderState state,
            float partialTick,
            Vec3 cameraPos,
            CrumblingOverlay crumblingOverlay
    ) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPos, crumblingOverlay);
        System.arraycopy(be.getGameState().getRawBoard(), 0, state.board, 0, XiangqiBoardState.SIZE);
        state.selectedIndex = be.getSelectedIndex();
        state.facing = be.getBlockState().getValue(XiangqiBoardBlock.FACING);
    }

    @Override
    public void submit(
            XiangqiRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            CameraRenderState cameraRenderState
    ) {
        poseStack.pushPose();
        applyBoardRotation(poseStack, state.facing);
        //? if >=1.21.11 {
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(PIECES_TEX), (pose, consumer) ->
                drawAllPieces(pose, consumer, state.board, state.selectedIndex, state.lightCoords));
        //?} else {
		/*collector.submitCustomGeometry(poseStack, RenderType.entityCutout(PIECES_TEX), (pose, consumer) ->
				drawAllPieces(pose, consumer, state.board, state.selectedIndex, state.lightCoords));
		*///?}
        poseStack.popPose();
    }

    public static class XiangqiRenderState extends BlockEntityRenderState {
        public final byte[] board = new byte[XiangqiBoardState.SIZE];
        public int selectedIndex = -1;
        public Direction facing = Direction.NORTH;
    }
//?} else {
/*public class XiangqiBoardRenderer implements BlockEntityRenderer<XiangqiBoardBlockEntity> {
	@Override
	public int getViewDistance() {
		return 28;
	}

	private static final Identifier PIECES_TEX = Identifier.fromNamespaceAndPath(VnMod.MOD_ID, "textures/block/xiangqi_pieces.png");

	public XiangqiBoardRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public void render(
			XiangqiBoardBlockEntity be,
			float partialTick,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay
			//? if >=1.21.5 {
			, Vec3 cameraPos
			//?}
	) {
		poseStack.pushPose();
		applyBoardRotation(poseStack, be.getBlockState().getValue(XiangqiBoardBlock.FACING));
		VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutout(PIECES_TEX));
		drawAllPieces(poseStack.last(), consumer, be.getGameState().getRawBoard(), be.getSelectedIndex(), packedLight);
		poseStack.popPose();
	}
*///?}

    private static void applyBoardRotation(PoseStack poseStack, Direction facing) {
        float yRot = switch (facing) {
            case SOUTH -> 180f;
            case EAST -> -90f;
            case WEST -> 90f;
            default -> 0f;
        };
        if (yRot != 0f) {
            poseStack.rotateAround(Axis.YP.rotationDegrees(yRot), 0.5f, 0.0f, 0.5f);
        }
    }

    private static void drawAllPieces(PoseStack.Pose pose, VertexConsumer vc, byte[] board, int selectedIdx, int light) {
        float baseY = 1.26f / 16.0f;
        float radius = 0.60f / 16.0f;
        float height = 0.42f / 16.0f;
        int segments = 12;

        for (int idx = 0; idx < XiangqiBoardState.SIZE; idx++) {
            byte piece = board[idx];
            if (piece == XiangqiPiece.EMPTY) continue;

            int col = XiangqiBoardState.col(idx);
            int row = XiangqiBoardState.row(idx);

            float cx = (2.3125f + col * 1.421875f) / 16.0f;
            float cz = (1.6015625f + row * 1.421875f) / 16.0f;
            float y0 = baseY + (idx == selectedIdx ? 0.045f : 0.0f);
            float y1 = y0 + height;

            int atlasCol = XiangqiPiece.atlasCol(piece);
            int atlasRow = XiangqiPiece.atlasRow(piece);
            float uMid = (atlasCol + 0.5f) / 8.0f;
            float vMid = (atlasRow + 0.5f) / 2.0f;
            float uRad = (0.5f / 8.0f) * 0.90f;
            float vRad = (0.5f / 2.0f) * 0.90f;

            // UV viền gỗ cạnh bên (cột 7 trên atlas)
            float su0 = 7.0f / 8.0f;
            float su1 = 1.0f;
            float sv0 = atlasRow / 2.0f;
            float sv1 = (atlasRow + 1) / 2.0f;

            for (int i = 0; i < segments; i++) {
                double a0 = (2.0 * Math.PI * i) / segments;
                double a1 = (2.0 * Math.PI * (i + 1)) / segments;
                float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
                float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);

                float x0 = cx + c0 * radius, z0 = cz + s0 * radius;
                float x1 = cx + c1 * radius, z1 = cz + s1 * radius;

                // Mặt trên hình tròn
                quad(pose, vc,
                        cx, y1, cz, uMid, vMid,
                        x1, y1, z1, uMid + c1 * uRad, vMid + s1 * vRad,
                        x0, y1, z0, uMid + c0 * uRad, vMid + s0 * vRad,
                        cx, y1, cz, uMid, vMid,
                        0, 1, 0, light);

                // Cạnh bên hình trụ gỗ
                float nx = (c0 + c1) * 0.5f;
                float nz = (s0 + s1) * 0.5f;
                quad(pose, vc,
                        x0, y1, z0, su0, sv0,
                        x1, y1, z1, su1, sv0,
                        x1, y0, z1, su1, sv1,
                        x0, y0, z0, su0, sv1,
                        nx, 0, nz, light);
            }
        }
    }

    private static void quad(
            PoseStack.Pose pose, VertexConsumer vc,
            float x1, float y1, float z1, float u1, float v1,
            float x2, float y2, float z2, float u2, float v2,
            float x3, float y3, float z3, float u3, float v3,
            float x4, float y4, float z4, float u4, float v4,
            float nx, float ny, float nz, int light
    ) {
        int ov = OverlayTexture.NO_OVERLAY;
        vc.addVertex(pose, x1, y1, z1).setColor(255, 255, 255, 255).setUv(u1, v1).setOverlay(ov).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x2, y2, z2).setColor(255, 255, 255, 255).setUv(u2, v2).setOverlay(ov).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x3, y3, z3).setColor(255, 255, 255, 255).setUv(u3, v3).setOverlay(ov).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x4, y4, z4).setColor(255, 255, 255, 255).setUv(u4, v4).setOverlay(ov).setLight(light).setNormal(pose, nx, ny, nz);
    }
}