package com.condoi.vnmod.client.teaset;

import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.AluminumTeapotBlock;
import com.condoi.vnmod.feature.teaset.block.TeacupBlock;
import com.condoi.vnmod.feature.teaset.blockentity.TeaTrayStorage;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import com.condoi.vnmod.feature.teaset.item.TeacupItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
//? if >=26.1 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.texture.OverlayTexture;
//?} else if >=1.21.9 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;
*///?} else {
/*import com.condoi.vnmod.client.spice.CookingPotRenderer;
import com.condoi.vnmod.client.spice.FryingPanRenderer;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.CookingPotBlock;
import com.condoi.vnmod.feature.spice.blockentity.CookingPotBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.FryingPanBlockEntity;
import com.condoi.vnmod.feature.teaset.block.PlasticTableBlock;
import com.condoi.vnmod.feature.teaset.block.PlasticTableBlock.TablePart;
import com.condoi.vnmod.feature.teaset.block.TeaCartBlock;
import com.condoi.vnmod.feature.teaset.blockentity.PlasticTableBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.PlateBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.TeaCartBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
*///?}
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;

/**
 * Shared extraction and submission helper for {@link TeaTrayRenderer}, {@link PlasticTableRenderer}, and {@link TeaCartRenderer}.
 */
public final class TeaTrayRenderHelper {
	//? if >=26.1 {
	private static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();
	//?}
	private static final float TRAY_FLOOR_Y = 0.6f / 16.0f;

	private static final Quaternionf ROT_90 = Axis.YP.rotationDegrees(-90.0f);
	private static final Quaternionf ROT_180 = Axis.YP.rotationDegrees(180.0f);
	private static final Quaternionf ROT_270 = Axis.YP.rotationDegrees(90.0f);

	private record CupSlot(float dx, float dz, Quaternionf rotation) {
	}

	private static final CupSlot[] CUP_SLOTS = {
			new CupSlot(0.0f, 4.9f / 16.0f, null),
			new CupSlot(-4.9f / 16.0f, 0.0f, ROT_90),
			new CupSlot(4.9f / 16.0f, 0.0f, ROT_270),
			new CupSlot(0.0f, -4.9f / 16.0f, ROT_180),
			new CupSlot(-4.8f / 16.0f, 4.8f / 16.0f, null),
			new CupSlot(4.8f / 16.0f, 4.8f / 16.0f, ROT_270),
			new CupSlot(-4.8f / 16.0f, -4.8f / 16.0f, ROT_90),
			new CupSlot(4.8f / 16.0f, -4.8f / 16.0f, ROT_180)
	};

	private TeaTrayRenderHelper() {
	}

	//? if >=26.1 {
	public static BlockDisplayContext displayContext() {
		return BLOCK_DISPLAY_CONTEXT;
	}
	//?}

	public static Quaternionf facingRotation(Direction facing) {
		return switch (facing) {
			case EAST -> ROT_90;
			case SOUTH -> ROT_180;
			case WEST -> ROT_270;
			default -> null;
		};
	}

	public static BlockState resolveCupBlockState(ItemStack cup) {
		if (cup.is(TeaSetFeature.GLASS_CUP.asItem())) {
			return GlassCupItem.toBlockState(cup);
		}
		return TeaSetFeature.TEACUP.defaultBlockState().setValue(TeacupBlock.FILLED, TeacupItem.isFilled(cup));
	}

	//? if >=26.1 {
	public static void extractStorage(BlockModelResolver resolver, TeaTrayStorage storage, TeaTrayRenderState state) {
		if (storage.hasTeapot()) {
			BlockState potState = TeaSetFeature.ALUMINUM_TEAPOT.defaultBlockState()
					.setValue(AluminumTeapotBlock.FILLED, storage.hasBrewedTea());
			resolver.update(state.teapotModel, potState, BLOCK_DISPLAY_CONTEXT);
		} else {
			state.teapotModel.clear();
		}

		for (int i = 0; i < TeaTrayStorage.MAX_CUPS; i++) {
			if (storage.hasCupAt(i)) {
				resolver.update(state.cupModels[i], resolveCupBlockState(storage.getCupStackAt(i)), BLOCK_DISPLAY_CONTEXT);
			} else {
				state.cupModels[i].clear();
			}
		}
	}

	public static void submitContents(TeaTrayRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
		if (!state.teapotModel.isEmpty()) {
			poseStack.pushPose();
			poseStack.translate(0.0f, TRAY_FLOOR_Y, 0.0f);
			state.teapotModel.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}

		for (int i = 0; i < CUP_SLOTS.length; i++) {
			if (state.cupModels[i].isEmpty()) {
				continue;
			}
			CupSlot slot = CUP_SLOTS[i];
			poseStack.pushPose();
			poseStack.translate(slot.dx(), TRAY_FLOOR_Y, slot.dz());
			if (slot.rotation() != null) {
				poseStack.rotateAround(slot.rotation(), 0.5f, 0.0f, 0.5f);
			}
			state.cupModels[i].submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}
	//?} else if >=1.21.9 {
	/*public static void extractStorage(TeaTrayStorage storage, TeaTrayRenderState state) {
		if (storage.hasTeapot()) {
			state.teapotState = TeaSetFeature.ALUMINUM_TEAPOT.defaultBlockState()
					.setValue(AluminumTeapotBlock.FILLED, storage.hasBrewedTea());
		} else {
			state.teapotState = null;
		}

		for (int i = 0; i < TeaTrayStorage.MAX_CUPS; i++) {
			state.cupStates[i] = storage.hasCupAt(i)
					? resolveCupBlockState(storage.getCupStackAt(i))
					: null;
		}
	}

	public static void submitContents(TeaTrayRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
		if (state.teapotState != null) {
			poseStack.pushPose();
			poseStack.translate(0.0f, TRAY_FLOOR_Y, 0.0f);
			collector.submitBlock(poseStack, state.teapotState, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}

		for (int i = 0; i < CUP_SLOTS.length; i++) {
			if (state.cupStates[i] == null) {
				continue;
			}
			CupSlot slot = CUP_SLOTS[i];
			poseStack.pushPose();
			poseStack.translate(slot.dx(), TRAY_FLOOR_Y, slot.dz());
			if (slot.rotation() != null) {
				poseStack.rotateAround(slot.rotation(), 0.5f, 0.0f, 0.5f);
			}
			collector.submitBlock(poseStack, state.cupStates[i], state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}
	*///?} else {
	/*public static void renderSingleBlock(
			BlockState state,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay
	) {
		Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
				state, poseStack, bufferSource, packedLight, packedOverlay);
	}

	public static void renderContents(
			TeaTrayStorage storage,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay
	) {
		if (storage.hasTeapot()) {
			BlockState potState = TeaSetFeature.ALUMINUM_TEAPOT.defaultBlockState()
					.setValue(AluminumTeapotBlock.FILLED, storage.hasBrewedTea());
			poseStack.pushPose();
			poseStack.translate(0.0f, TRAY_FLOOR_Y, 0.0f);
			renderSingleBlock(potState, poseStack, bufferSource, packedLight, packedOverlay);
			poseStack.popPose();
		}

		for (int i = 0; i < CUP_SLOTS.length && i < TeaTrayStorage.MAX_CUPS; i++) {
			if (!storage.hasCupAt(i)) {
				continue;
			}
			CupSlot slot = CUP_SLOTS[i];
			poseStack.pushPose();
			poseStack.translate(slot.dx(), TRAY_FLOOR_Y, slot.dz());
			if (slot.rotation() != null) {
				poseStack.rotateAround(slot.rotation(), 0.5f, 0.0f, 0.5f);
			}
			renderSingleBlock(resolveCupBlockState(storage.getCupStackAt(i)), poseStack, bufferSource, packedLight, packedOverlay);
			poseStack.popPose();
		}
	}

	private static final float[][] LEGACY_DIRECT_DRINK_OFFSETS = {
			{ -4.2f / 16.0f, -4.0f / 16.0f },
			{  3.8f / 16.0f, -4.0f / 16.0f },
			{ -4.2f / 16.0f,  4.0f / 16.0f },
			{  3.8f / 16.0f,  4.0f / 16.0f }
	};

	private static final float[][] LEGACY_CART_CUPS = {
			{ 12.5f / 16.0f, -4.2f / 16.0f },
			{ 16.1f / 16.0f, -4.2f / 16.0f },
			{ 12.5f / 16.0f, -1.6f / 16.0f },
			{ 16.1f / 16.0f, -1.6f / 16.0f }
	};

	public static void renderPlasticTable(
			PlasticTableBlockEntity blockEntity,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay
	) {
		BlockState blockState = blockEntity.getBlockState();
		Direction facing = blockState.getValue(PlasticTableBlock.FACING);
		boolean rightHalf = blockState.getValue(PlasticTableBlock.PART) == TablePart.RIGHT;

		poseStack.pushPose();
		poseStack.translate(0.0f, 1.0f, 0.0f);
		Quaternionf facingRot = facingRotation(facing);
		if (facingRot != null) {
			poseStack.rotateAround(facingRot, 0.5f, 0.0f, 0.5f);
		}
		float halfShiftX = rightHalf ? -0.5f / 16.0f : 0.5f / 16.0f;
		poseStack.translate(halfShiftX, 0.0f, 0.0f);

		if (blockEntity.hasTray()) {
			renderSingleBlock(TeaSetFeature.TEA_TRAY.defaultBlockState(), poseStack, bufferSource, packedLight, packedOverlay);
			renderContents(blockEntity.getStorage(), poseStack, bufferSource, packedLight, packedOverlay);
		} else {
			BlockState propState = blockEntity.getPropRenderState();
			if (propState != null) {
				renderSingleBlock(propState, poseStack, bufferSource, packedLight, packedOverlay);
				if (blockEntity.hasPlateGlassCup()) {
					poseStack.pushPose();
					poseStack.translate(0.0f, 0.4f / 16.0f, 0.0f);
					renderSingleBlock(GlassCupItem.toBlockState(blockEntity.getPlateGlassCup()),
							poseStack, bufferSource, packedLight, packedOverlay);
					poseStack.popPose();
				}
			}

			for (int i = 0; i < PlasticTableBlockEntity.MAX_DIRECT_DRINKS; i++) {
				ItemStack drink = blockEntity.getDirectDrinkAt(i);
				if (drink.isEmpty()) {
					continue;
				}
				poseStack.pushPose();
				poseStack.translate(LEGACY_DIRECT_DRINK_OFFSETS[i][0], 0.0f, LEGACY_DIRECT_DRINK_OFFSETS[i][1]);
				renderSingleBlock(resolveCupBlockState(drink), poseStack, bufferSource, packedLight, packedOverlay);
				poseStack.popPose();
			}
		}
		poseStack.popPose();
	}

	public static void renderPlate(
			PlateBlockEntity blockEntity,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay
	) {
		if (!blockEntity.hasGlassCup()) {
			return;
		}
		poseStack.pushPose();
		poseStack.translate(0.0f, 0.4f / 16.0f, 0.0f);
		renderSingleBlock(GlassCupItem.toBlockState(blockEntity.getGlassCup()),
				poseStack, bufferSource, packedLight, packedOverlay);
		poseStack.popPose();
	}

	private static final float[][] LEGACY_CART_ROAST_SLOTS = {
			{ 5.5f / 16.0f, 19.6f / 16.0f, 6.7f / 16.0f,  18.0f },
			{ 5.5f / 16.0f, 19.6f / 16.0f, 9.3f / 16.0f, -162.0f }
	};

	public static void renderTeaCart(
			TeaCartBlockEntity blockEntity,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay
	) {
		Direction facing = blockEntity.getBlockState().getValue(TeaCartBlock.FACING);
		Quaternionf facingRot = facingRotation(facing);
		TeaTrayStorage storage = blockEntity.getCupStorage();

		poseStack.pushPose();
		if (facingRot != null) {
			poseStack.rotateAround(facingRot, 0.5f, 0.0f, 0.5f);
		}
		for (int i = 0; i < LEGACY_CART_CUPS.length; i++) {
			if (!storage.hasCupAt(i)) {
				continue;
			}
			poseStack.pushPose();
			poseStack.translate(LEGACY_CART_CUPS[i][0], 15.0f / 16.0f, LEGACY_CART_CUPS[i][1]);
			renderSingleBlock(resolveCupBlockState(storage.getCupStackAt(i)), poseStack, bufferSource, packedLight, packedOverlay);
			poseStack.popPose();
		}

		var itemRenderer = Minecraft.getInstance().getItemRenderer();
		if (blockEntity.hasCookingPot()) {
			CookingPotBlockEntity.PotState pot = blockEntity.getPotState();
			BlockState potBlockState = SpiceFeature.COOKING_POT.defaultBlockState()
					.setValue(CookingPotBlock.STAGE, pot.getStage());
			poseStack.pushPose();
			poseStack.translate(5.5f / 16.0f, 19.2f / 16.0f, 8.0f / 16.0f);
			poseStack.scale(0.56f, 0.56f, 0.56f);
			poseStack.translate(-0.5f, 0.0f, -0.5f);
			renderSingleBlock(potBlockState, poseStack, bufferSource, packedLight, packedOverlay);
			for (int i = 0; i < CookingPotBlockEntity.MAX_SLOTS; i++) {
				ItemStack stack = pot.getDisplayStack(i);
				if (stack.isEmpty()) {
					continue;
				}
				poseStack.pushPose();
				poseStack.translate(CookingPotRenderer.SLOTS[i][0], CookingPotRenderer.SLOTS[i][1], CookingPotRenderer.SLOTS[i][2]);
				poseStack.rotateAround(Axis.YP.rotationDegrees(CookingPotRenderer.SLOTS[i][3]), 0.0f, 0.0f, 0.0f);
				poseStack.rotateAround(Axis.XP.rotationDegrees(78.0f), 0.0f, 0.0f, 0.0f);
				poseStack.scale(CookingPotRenderer.SCALE, CookingPotRenderer.SCALE, CookingPotRenderer.SCALE);
				itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
						poseStack, bufferSource, blockEntity.getLevel(), i);
				poseStack.popPose();
			}
			poseStack.popPose();
		}

		if (blockEntity.hasCuttingBoard()) {
			BlockState boardState = blockEntity.getCuttingBoardBlockState();
			if (boardState != null) {
				poseStack.pushPose();
				poseStack.translate(22.5f / 16.0f, 15.0f / 16.0f, 11.75f / 16.0f);
				poseStack.scale(0.48f, 0.48f, 0.48f);
				poseStack.translate(-0.5f, 0.0f, -0.5f);
				renderSingleBlock(boardState, poseStack, bufferSource, packedLight, packedOverlay);
				ItemStack bItem = blockEntity.getCuttingBoardItemStack();
				if (!bItem.isEmpty()) {
					boolean flat = (blockEntity.getBoardItemCode() == 1 || blockEntity.getBoardItemCode() == 3);
					poseStack.pushPose();
					poseStack.translate(0.5f, (blockEntity.getCuttingBoardHeightPx() + (flat ? 0.5f : 0.35f)) / 16.0f, 0.5f);
					if (flat) {
						poseStack.rotateAround(Axis.XP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
					}
					poseStack.scale(0.55f, 0.55f, 0.55f);
					itemRenderer.renderStatic(bItem, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
							poseStack, bufferSource, blockEntity.getLevel(), 77);
					poseStack.popPose();
				}
				poseStack.popPose();
			}
		}

		if (blockEntity.hasFryingPan()) {
			FryingPanBlockEntity.PanState pan = blockEntity.getPanState();
			poseStack.pushPose();
			poseStack.translate(5.5f / 16.0f, 19.2f / 16.0f, 8.0f / 16.0f);
			poseStack.scale(0.56f, 0.56f, 0.56f);
			poseStack.translate(-0.5f, 0.0f, -0.5f);
			renderSingleBlock(SpiceFeature.FRYING_PAN.defaultBlockState(), poseStack, bufferSource, packedLight, packedOverlay);
			for (int i = 0; i < FryingPanBlockEntity.MAX_SLOTS; i++) {
				ItemStack stack = pan.getDisplayStack(i);
				if (stack.isEmpty()) continue;
				poseStack.pushPose();
				poseStack.translate(FryingPanRenderer.SLOTS[i][0], FryingPanRenderer.SLOTS[i][1], FryingPanRenderer.SLOTS[i][2]);
				poseStack.rotateAround(Axis.YP.rotationDegrees(FryingPanRenderer.SLOTS[i][3]), 0.0f, 0.0f, 0.0f);
				poseStack.rotateAround(Axis.XP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
				poseStack.scale(FryingPanRenderer.SCALE, FryingPanRenderer.SCALE, FryingPanRenderer.SCALE);
				itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
						poseStack, bufferSource, blockEntity.getLevel(), i);
				poseStack.popPose();
			}
			poseStack.popPose();
		}

		for (int i = 0; i < TeaCartBlockEntity.MAX_ROAST_SLOTS; i++) {
			ItemStack stack = blockEntity.getRoastDisplayStack(i);
			if (stack.isEmpty()) {
				continue;
			}
			poseStack.pushPose();
			poseStack.translate(LEGACY_CART_ROAST_SLOTS[i][0], LEGACY_CART_ROAST_SLOTS[i][1], LEGACY_CART_ROAST_SLOTS[i][2]);
			poseStack.rotateAround(Axis.YP.rotationDegrees(LEGACY_CART_ROAST_SLOTS[i][3]), 0.0f, 0.0f, 0.0f);
			poseStack.rotateAround(Axis.XP.rotationDegrees(78.0f), 0.0f, 0.0f, 0.0f);
			poseStack.scale(0.25f, 0.25f, 0.25f);
			itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
					poseStack, bufferSource, blockEntity.getLevel(), 10 + i);
			poseStack.popPose();
		}
		poseStack.popPose();
	}
	*///?}
}
