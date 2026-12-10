package com.condoi.vnmod.client.spice;

import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.entity.ShrimpEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
//?} else if >=1.21.2 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
*///?} else {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.Identifier;
*///?}
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else if >=1.21.9 {
/*import net.minecraft.client.renderer.state.CameraRenderState;
*///?}

/**
 * Animated 3D renderer for {@link ShrimpEntity}: renders the sculpted 3D shrimp model
 * with smooth swimming tail-wiggle, water bobbing, and land flopping!
 */
//? if >=1.21.9 {
public class ShrimpRenderer extends EntityRenderer<ShrimpEntity, ShrimpRenderer.State> {
	private static ItemStack cachedShrimpStack;
	private static ItemStack getShrimpStack() { return cachedShrimpStack != null ? cachedShrimpStack : (cachedShrimpStack = new ItemStack(SpiceFeature.RAW_SHRIMP)); }
	private final ItemModelResolver itemModelResolver;

	public ShrimpRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.itemModelResolver = context.getItemModelResolver();
		this.shadowRadius = 0.22f;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(ShrimpEntity entity, State state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.yRot = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
		state.ageInTicks = entity.tickCount + partialTick;
		state.inWater = entity.isInWater();
		state.baby = entity.isShrimpBaby();
		itemModelResolver.updateForTopItem(
				state.model,
				getShrimpStack(),
				ItemDisplayContext.NONE,
				entity.level(),
				entity,
				entity.getId()
		);
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
		super.submit(state, poseStack, collector, cameraRenderState);
		if (state.model.isEmpty()) return;
		poseStack.pushPose();
		float bob = state.inWater ? Mth.sin(state.ageInTicks * 0.22f) * 0.03f : 0.0f;
		float wiggle = Mth.sin(state.ageInTicks * (state.inWater ? 0.45f : 0.9f)) * (state.inWater ? 8.0f : 16.0f);
		poseStack.translate(0.0f, 0.22f + bob, 0.0f);
		poseStack.rotateAround(Axis.YP.rotationDegrees(180.0f - state.yRot + wiggle), 0.0f, 0.0f, 0.0f);
		if (!state.inWater) {
			poseStack.rotateAround(Axis.ZP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
		}
		float sc = state.baby ? 0.48f : 0.85f;
		poseStack.scale(sc, sc, sc);
		state.model.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}

	public static class State extends EntityRenderState {
		public float yRot;
		public float ageInTicks;
		public boolean inWater;
		public boolean baby;
		public final ItemStackRenderState model = new ItemStackRenderState();
	}
}
//?} else if >=1.21.2 {
/*public class ShrimpRenderer extends EntityRenderer<ShrimpEntity, ShrimpRenderer.State> {
	private static ItemStack cachedShrimpStack;
	private static ItemStack getShrimpStack() { return cachedShrimpStack != null ? cachedShrimpStack : (cachedShrimpStack = new ItemStack(SpiceFeature.RAW_SHRIMP)); }
	public ShrimpRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 0.22f;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(ShrimpEntity entity, State state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.yRot = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
		state.ageInTicks = entity.tickCount + partialTick;
		state.inWater = entity.isInWater();
		state.baby = entity.isShrimpBaby();
		state.entityId = entity.getId();
	}

	@Override
	public void render(State state, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
		super.render(state, poseStack, bufferSource, packedLight);
		poseStack.pushPose();
		float bob = state.inWater ? Mth.sin(state.ageInTicks * 0.22f) * 0.03f : 0.0f;
		float wiggle = Mth.sin(state.ageInTicks * (state.inWater ? 0.45f : 0.9f)) * (state.inWater ? 8.0f : 16.0f);
		poseStack.translate(0.0f, 0.22f + bob, 0.0f);
		poseStack.rotateAround(Axis.YP.rotationDegrees(180.0f - state.yRot + wiggle), 0.0f, 0.0f, 0.0f);
		if (!state.inWater) {
			poseStack.rotateAround(Axis.ZP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
		}
		float sc = state.baby ? 0.48f : 0.85f;
		poseStack.scale(sc, sc, sc);
		Minecraft mc = Minecraft.getInstance();
		mc.getItemRenderer().renderStatic(
				getShrimpStack(), ItemDisplayContext.NONE, packedLight, OverlayTexture.NO_OVERLAY,
				poseStack, bufferSource, mc.level, state.entityId);
		poseStack.popPose();
	}

	public static class State extends EntityRenderState {
		public float yRot;
		public float ageInTicks;
		public boolean inWater;
		public boolean baby;
		public int entityId;
	}
}
*///?} else {
/*public class ShrimpRenderer extends EntityRenderer<ShrimpEntity> {
	private static ItemStack cachedShrimpStack;
	private static ItemStack getShrimpStack() { return cachedShrimpStack != null ? cachedShrimpStack : (cachedShrimpStack = new ItemStack(SpiceFeature.RAW_SHRIMP)); }
	public ShrimpRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 0.22f;
	}

	@Override
	public Identifier getTextureLocation(ShrimpEntity entity) {
		return Identifier.fromNamespaceAndPath("vnmod", "textures/block/shrimp_raw_body.png");
	}

	@Override
	public void render(ShrimpEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
		super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
		poseStack.pushPose();
		float age = entity.tickCount + partialTick;
		boolean inWater = entity.isInWater();
		float bob = inWater ? Mth.sin(age * 0.22f) * 0.03f : 0.0f;
		float wiggle = Mth.sin(age * (inWater ? 0.45f : 0.9f)) * (inWater ? 8.0f : 16.0f);
		poseStack.translate(0.0f, 0.22f + bob, 0.0f);
		poseStack.rotateAround(Axis.YP.rotationDegrees(180.0f - Mth.lerp(partialTick, entity.yRotO, entity.getYRot()) + wiggle), 0.0f, 0.0f, 0.0f);
		if (!inWater) {
			poseStack.rotateAround(Axis.ZP.rotationDegrees(90.0f), 0.0f, 0.0f, 0.0f);
		}
		float sc = entity.isShrimpBaby() ? 0.48f : 0.85f;
		poseStack.scale(sc, sc, sc);
		Minecraft.getInstance().getItemRenderer().renderStatic(
				getShrimpStack(), ItemDisplayContext.NONE, packedLight, OverlayTexture.NO_OVERLAY,
				poseStack, bufferSource, entity.level(), entity.getId());
		poseStack.popPose();
	}
}
*///?}
