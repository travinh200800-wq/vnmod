package com.condoi.vnmod.client.teaset;

import com.condoi.vnmod.client.spice.CookingPotRenderer;
import com.condoi.vnmod.client.spice.FryingPanRenderer;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.CookingPotBlock;
import com.condoi.vnmod.feature.spice.blockentity.CookingPotBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.FryingPanBlockEntity;
import com.condoi.vnmod.feature.teaset.block.TeaCartBlock;
import com.condoi.vnmod.feature.teaset.blockentity.TeaCartBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.TeaTrayStorage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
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
 * Dynamic renderer for showcase cups, seated cooking pot (+ boiled potatoes),
 * and up to 2 directly roasting sweet potatoes on {@link TeaCartBlockEntity}.
 */
//? if >=1.21.9 {
public class TeaCartRenderer implements BlockEntityRenderer<TeaCartBlockEntity, TeaCartRenderer.CartRenderState> {
	@Override
	public int getViewDistance() {
		return 36;
	}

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
	private static final float STOVE_X = 5.5f / 16.0f;
	private static final float STOVE_Y = 19.2f / 16.0f;
	private static final float STOVE_Z = 8.0f / 16.0f;
	private static final float POT_SCALE = 0.56f;
	private static final float ROAST_SCALE = 0.25f;
	private static final float BOARD_X = 22.5f / 16.0f;
	private static final float BOARD_Y = 15.0f / 16.0f;
	private static final float BOARD_Z = 11.75f / 16.0f;
	private static final float BOARD_SCALE = 0.48f;
	private static final float[][] ROAST_SLOTS = {
			{ 5.5f / 16.0f, 19.6f / 16.0f, 6.7f / 16.0f,  18.0f },
			{ 5.5f / 16.0f, 19.6f / 16.0f, 9.3f / 16.0f, -162.0f }
	};

	//? if >=26.1 {
	private final BlockModelResolver blockModelResolver;
	//?}
	private final ItemModelResolver itemModelResolver;

	public TeaCartRenderer(BlockEntityRendererProvider.Context context) {
		//? if >=26.1 {
		this.blockModelResolver = context.blockModelResolver();
		//?}
		this.itemModelResolver = context.itemModelResolver();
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

		state.hasPot = blockEntity.hasCookingPot();
		if (state.hasPot) {
			CookingPotBlockEntity.PotState pot = blockEntity.getPotState();
			BlockState potBlockState = SpiceFeature.COOKING_POT.defaultBlockState()
					.setValue(CookingPotBlock.STAGE, pot.getStage());
			//? if >=26.1 {
			blockModelResolver.update(state.potModel, potBlockState, TeaTrayRenderHelper.displayContext());
			//?} else {
			/*state.potState = potBlockState;
			*///?}
			int potFilled = 0;
			for (int i = 0; i < CookingPotBlockEntity.MAX_SLOTS && potFilled < CookingPotRenderer.VISIBLE_SLOTS; i++) {
				ItemStack item = pot.getDisplayStack(i);
				if (!item.isEmpty()) {
					state.potItemPresent[potFilled] = true;
					itemModelResolver.updateForTopItem(
							state.potItems[potFilled], item, ItemDisplayContext.NONE,
							blockEntity.getLevel(), null, (int) blockEntity.getBlockPos().asLong() + potFilled);
					potFilled++;
				}
			}
			for (int i = potFilled; i < CookingPotRenderer.VISIBLE_SLOTS; i++) {
				state.potItemPresent[i] = false;
				state.potItems[i].clear();
			}
		} else {
			//? if >=26.1 {
			state.potModel.clear();
			//?} else {
			/*state.potState = null;
			*///?}
			for (int i = 0; i < CookingPotRenderer.VISIBLE_SLOTS; i++) {
				state.potItemPresent[i] = false;
				state.potItems[i].clear();
			}
		}

		state.hasPan = blockEntity.hasFryingPan();
		if (state.hasPan) {
			BlockState panBlockState = SpiceFeature.FRYING_PAN.defaultBlockState();
			//? if >=26.1 {
			blockModelResolver.update(state.panModel, panBlockState, TeaTrayRenderHelper.displayContext());
			//?} else {
			/*state.panState = panBlockState;
			*///?}
			FryingPanBlockEntity.PanState pan = blockEntity.getPanState();
			for (int i = 0; i < FryingPanBlockEntity.MAX_SLOTS; i++) {
				ItemStack item = pan.getDisplayStack(i);
				if (!item.isEmpty()) {
					state.panItemPresent[i] = true;
					itemModelResolver.updateForTopItem(
							state.panItems[i], item, ItemDisplayContext.FIXED,
							blockEntity.getLevel(), null, (int) blockEntity.getBlockPos().asLong() + 10 + i);
				} else {
					state.panItemPresent[i] = false;
					state.panItems[i].clear();
				}
			}
		} else {
			//? if >=26.1 {
			state.panModel.clear();
			//?} else {
			/*state.panState = null;
			*///?}
			for (int i = 0; i < FryingPanBlockEntity.MAX_SLOTS; i++) {
				state.panItemPresent[i] = false;
				state.panItems[i].clear();
			}
		}

		state.hasBoard = blockEntity.hasCuttingBoard();
		state.boardHeightPx = blockEntity.getCuttingBoardHeightPx();
		state.boardItemFlat = (blockEntity.getBoardItemCode() == 1 || blockEntity.getBoardItemCode() == 2 || blockEntity.getBoardItemCode() == 3);
		if (state.hasBoard) {
			BlockState bState = blockEntity.getCuttingBoardBlockState();
			//? if >=26.1 {
			if (bState != null) {
				blockModelResolver.update(state.boardModel, bState, TeaTrayRenderHelper.displayContext());
			} else {
				state.boardModel.clear();
			}
			//?} else {
			/*state.boardState = bState;
			*///?}
			ItemStack bItem = blockEntity.getCuttingBoardItemStack();
			if (!bItem.isEmpty()) {
				state.boardItemPresent = true;
				itemModelResolver.updateForTopItem(
						state.boardItem, bItem, state.boardItemFlat ? ItemDisplayContext.FIXED : ItemDisplayContext.NONE,
						blockEntity.getLevel(), null, (int) blockEntity.getBlockPos().asLong() + 77);
			} else {
				state.boardItemPresent = false;
				state.boardItem.clear();
			}
		} else {
			//? if >=26.1 {
			state.boardModel.clear();
			//?} else {
			/*state.boardState = null;
			*///?}
			state.boardItemPresent = false;
			state.boardItem.clear();
		}

		for (int i = 0; i < TeaCartBlockEntity.MAX_ROAST_SLOTS; i++) {
			ItemStack item = blockEntity.getRoastDisplayStack(i);
			if (!item.isEmpty()) {
				state.roastPresent[i] = true;
				itemModelResolver.updateForTopItem(
						state.roastItems[i], item, ItemDisplayContext.FIXED,
						blockEntity.getLevel(), null, (int) blockEntity.getBlockPos().asLong() + 10 + i);
			} else {
				state.roastPresent[i] = false;
				state.roastItems[i].clear();
			}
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

		if (state.hasPot) {
			poseStack.pushPose();
			poseStack.translate(STOVE_X, STOVE_Y, STOVE_Z);
			poseStack.scale(POT_SCALE, POT_SCALE, POT_SCALE);
			poseStack.translate(-0.5f, 0.0f, -0.5f);
			//? if >=26.1 {
			if (!state.potModel.isEmpty()) {
				state.potModel.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			}
			//?} else {
			/*if (state.potState != null) {
				collector.submitBlock(poseStack, state.potState, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			}
			*///?}
			for (int i = 0; i < CookingPotRenderer.VISIBLE_SLOTS; i++) {
				if (!state.potItemPresent[i] || state.potItems[i].isEmpty()) {
					continue;
				}
				poseStack.pushPose();
				poseStack.translate(CookingPotRenderer.SLOTS[i][0], CookingPotRenderer.SLOTS[i][1] + 0.5f * CookingPotRenderer.SCALE, CookingPotRenderer.SLOTS[i][2]);
				poseStack.rotateAround(Axis.YP.rotationDegrees(CookingPotRenderer.SLOTS[i][3]), 0.0f, 0.0f, 0.0f);
				poseStack.scale(CookingPotRenderer.SCALE, CookingPotRenderer.SCALE, CookingPotRenderer.SCALE);
				state.potItems[i].submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
				poseStack.popPose();
			}
			poseStack.popPose();
		}

		if (state.hasPan) {
			poseStack.pushPose();
			poseStack.translate(STOVE_X, STOVE_Y, STOVE_Z);
			poseStack.scale(POT_SCALE, POT_SCALE, POT_SCALE);
			poseStack.translate(-0.5f, 0.0f, -0.5f);
			//? if >=26.1 {
			if (!state.panModel.isEmpty()) {
				state.panModel.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			}
			//?} else {
			/*if (state.panState != null) {
				collector.submitBlock(poseStack, state.panState, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			}
			*///?}
			for (int i = 0; i < FryingPanBlockEntity.MAX_SLOTS; i++) {
				if (!state.panItemPresent[i] || state.panItems[i].isEmpty()) continue;
				poseStack.pushPose();
				poseStack.translate(FryingPanRenderer.SLOTS[i][0], FryingPanRenderer.SLOTS[i][1], FryingPanRenderer.SLOTS[i][2]);
				poseStack.rotateAround(Axis.YP.rotationDegrees(FryingPanRenderer.SLOTS[i][3]), 0.0f, 0.0f, 0.0f);
				poseStack.rotateAround(Axis.XP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
				poseStack.scale(FryingPanRenderer.SCALE, FryingPanRenderer.SCALE, FryingPanRenderer.SCALE);
				state.panItems[i].submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
				poseStack.popPose();
			}
			poseStack.popPose();
		}

		for (int i = 0; i < TeaCartBlockEntity.MAX_ROAST_SLOTS; i++) {
			if (!state.roastPresent[i] || state.roastItems[i].isEmpty()) {
				continue;
			}
			poseStack.pushPose();
			poseStack.translate(ROAST_SLOTS[i][0], ROAST_SLOTS[i][1], ROAST_SLOTS[i][2]);
			poseStack.rotateAround(Axis.YP.rotationDegrees(ROAST_SLOTS[i][3]), 0.0f, 0.0f, 0.0f);
			poseStack.rotateAround(Axis.XP.rotationDegrees(78.0f), 0.0f, 0.0f, 0.0f);
			poseStack.scale(ROAST_SCALE, ROAST_SCALE, ROAST_SCALE);
			state.roastItems[i].submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}

		if (state.hasBoard) {
			poseStack.pushPose();
			poseStack.translate(BOARD_X, BOARD_Y, BOARD_Z);
			poseStack.scale(BOARD_SCALE, BOARD_SCALE, BOARD_SCALE);
			poseStack.translate(-0.5f, 0.0f, -0.5f);
			//? if >=26.1 {
			if (!state.boardModel.isEmpty()) {
				state.boardModel.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			}
			//?} else {
			/*if (state.boardState != null) {
				collector.submitBlock(poseStack, state.boardState, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			}
			*///?}
			if (state.boardItemPresent && !state.boardItem.isEmpty()) {
				poseStack.pushPose();
				if (state.boardItemFlat) {
					poseStack.translate(0.5f, state.boardHeightPx / 16.0f + 0.02f, 0.5f);
					poseStack.rotateAround(Axis.XP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
					poseStack.scale(0.55f, 0.55f, 0.55f);
				} else {
					poseStack.translate(0.5f, state.boardHeightPx / 16.0f + 0.5f * 0.68f, 0.5f);
					poseStack.scale(0.68f, 0.68f, 0.68f);
				}
				state.boardItem.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
				poseStack.popPose();
			}
			poseStack.popPose();
		}

		poseStack.popPose();
	}

	public static class CartRenderState extends BlockEntityRenderState {
		public Direction facing = Direction.NORTH;
		public boolean hasPot = false;
		public boolean hasPan = false;
		public boolean hasBoard = false;
		public float boardHeightPx = 1.8f;
		//? if >=26.1 {
		public final BlockModelRenderState boardModel = new BlockModelRenderState();
		//?} else {
		/*public BlockState boardState;
		*///?}
		public boolean boardItemPresent = false;
		public boolean boardItemFlat = false;
		public final ItemStackRenderState boardItem = new ItemStackRenderState();
		//? if >=26.1 {
		public final BlockModelRenderState panModel = new BlockModelRenderState();
		//?} else {
		/*public BlockState panState;
		*///?}
		public final boolean[] panItemPresent = new boolean[FryingPanBlockEntity.MAX_SLOTS];
		public final ItemStackRenderState[] panItems = new ItemStackRenderState[]{
				new ItemStackRenderState(), new ItemStackRenderState(),
				new ItemStackRenderState(), new ItemStackRenderState()
		};
		public final boolean[] potItemPresent = new boolean[CookingPotRenderer.VISIBLE_SLOTS];
		public final ItemStackRenderState[] potItems = new ItemStackRenderState[]{
				new ItemStackRenderState(), new ItemStackRenderState(),
				new ItemStackRenderState(), new ItemStackRenderState(),
				new ItemStackRenderState(), new ItemStackRenderState(),
				new ItemStackRenderState(), new ItemStackRenderState()
		};
		public final boolean[] roastPresent = new boolean[TeaCartBlockEntity.MAX_ROAST_SLOTS];
		public final ItemStackRenderState[] roastItems = new ItemStackRenderState[]{
				new ItemStackRenderState(), new ItemStackRenderState()
		};
		//? if >=26.1 {
		public final BlockModelRenderState[] cupModels = new BlockModelRenderState[SHOWCASE_CUPS.length];
		public final BlockModelRenderState potModel = new BlockModelRenderState();

		public CartRenderState() {
			for (int i = 0; i < cupModels.length; i++) {
				cupModels[i] = new BlockModelRenderState();
			}
		}
		//?} else {
		/*public final BlockState[] cupStates = new BlockState[SHOWCASE_CUPS.length];
		public BlockState potState;
		*///?}
	}
}
//?} else if >=1.21.5 {
/*public class TeaCartRenderer implements BlockEntityRenderer<TeaCartBlockEntity> {
	@Override
	public int getViewDistance() {
		return 36;
	}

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
	@Override
	public int getViewDistance() {
		return 36;
	}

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
