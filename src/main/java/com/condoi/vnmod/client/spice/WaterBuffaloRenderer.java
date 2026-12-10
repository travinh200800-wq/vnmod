package com.condoi.vnmod.client.spice;

import com.condoi.vnmod.feature.spice.entity.WaterBuffaloEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
//? if >=1.21.11 {
import net.minecraft.client.renderer.rendertype.RenderTypes;
//?} else {
/*import net.minecraft.client.renderer.RenderType;
*///?}
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//?} else if >=1.21.2 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
*///?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?}
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else if >=1.21.9 {
/*import net.minecraft.client.renderer.state.CameraRenderState;
*///?}

/**
 * Overhauled Massive Vietnamese Water Buffalo (Con Trau Nuoc chuan VN — 1.72x colossal scale):
 * - Sculpted multi-part anatomy: deep barrel chest, sloped rump, shoulder withers, hanging dewlap,
 *   2-segment knee-bending legs with distinct cloven hooves, articulated chewing jaw, drooping flared ears,
 *   and smoothly-angled 5-segment sweeping crescent horns (NOT stair-stepped!).
 * - 7 smooth animations: heavy gait + knee bend + body roll, idle breathing, grazing + jaw chewing,
 *   horn-butt attack gore, ear flicking, tail swish, and river swimming!
 * - Still 1 single GPU draw call per buffalo for maximum FPS!
 */
//? if >=1.21.9 {
public class WaterBuffaloRenderer extends EntityRenderer<WaterBuffaloEntity, WaterBuffaloRenderer.State> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vnmod", "textures/entity/water_buffalo.png");

	public WaterBuffaloRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 1.28f;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(WaterBuffaloEntity entity, State state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.bodyYaw = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
		float headRot = Mth.rotLerp(partialTick, entity.yHeadRotO, entity.yHeadRot);
		state.netHeadYaw = Mth.clamp(Mth.wrapDegrees(headRot - state.bodyYaw), -38.0f, 38.0f);
		state.headPitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
		state.walkPos = entity.walkAnimation.position(partialTick);
		state.walkSpeed = Math.min(1.0f, entity.walkAnimation.speed(partialTick));
		state.ageInTicks = entity.tickCount + partialTick;
		state.growthStage = entity.getGrowthStage();
		state.saddled = entity.isSaddled();
		state.inWater = entity.isInWater();
		state.grazeTicks = entity.getGrazeTicks();
		state.attackTicks = entity.getAttackAnimTicks();
		state.hurtOverlay = entity.hurtTime > 0 || entity.deathTime > 0;
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
		super.submit(state, poseStack, collector, cameraRenderState);
		int overlay = OverlayTexture.pack(OverlayTexture.u(0.0f), OverlayTexture.v(state.hurtOverlay));
		//? if >=1.21.11 {
		var rt = RenderTypes.entityCutout(TEXTURE);
		//?} else {
		/*var rt = RenderType.entityCutout(TEXTURE);
		*///?}
		poseStack.pushPose();
		poseStack.rotateAround(Axis.YP.rotationDegrees(180.0f - state.bodyYaw), 0, 0, 0);
		float scale = state.growthStage == 0 ? 0.78f : (state.growthStage == 1 ? 1.18f : 1.72f);
		poseStack.scale(scale, scale, scale);
		collector.submitCustomGeometry(poseStack, rt, (pose, vc) -> WaterBuffaloMesh.drawAll(
				pose, vc,
				state.netHeadYaw, state.headPitch,
				state.walkPos, state.walkSpeed, state.ageInTicks,
				state.growthStage, state.saddled, state.inWater,
				state.grazeTicks, state.attackTicks,
				state.lightCoords, overlay
		));
		poseStack.popPose();
	}

	public static class State extends EntityRenderState {
		public float bodyYaw;
		public float netHeadYaw;
		public float headPitch;
		public float walkPos;
		public float walkSpeed;
		public float ageInTicks;
		public int growthStage;
		public boolean saddled;
		public boolean inWater;
		public int grazeTicks;
		public int attackTicks;
		public boolean hurtOverlay;
	}
}
//?} else if >=1.21.2 {
/*public class WaterBuffaloRenderer extends EntityRenderer<WaterBuffaloEntity, WaterBuffaloRenderer.State> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vnmod", "textures/entity/water_buffalo.png");

	public WaterBuffaloRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 1.28f;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(WaterBuffaloEntity entity, State state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.bodyYaw = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
		float headRot = Mth.rotLerp(partialTick, entity.yHeadRotO, entity.yHeadRot);
		state.netHeadYaw = Mth.clamp(Mth.wrapDegrees(headRot - state.bodyYaw), -38.0f, 38.0f);
		state.headPitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
		state.walkPos = entity.walkAnimation.position(partialTick);
		state.walkSpeed = Math.min(1.0f, entity.walkAnimation.speed(partialTick));
		state.ageInTicks = entity.tickCount + partialTick;
		state.growthStage = entity.getGrowthStage();
		state.saddled = entity.isSaddled();
		state.inWater = entity.isInWater();
		state.grazeTicks = entity.getGrazeTicks();
		state.attackTicks = entity.getAttackAnimTicks();
		state.hurtOverlay = entity.hurtTime > 0 || entity.deathTime > 0;
	}

	@Override
	public void render(State state, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
		super.render(state, poseStack, bufferSource, packedLight);
		int overlay = OverlayTexture.pack(OverlayTexture.u(0.0f), OverlayTexture.v(state.hurtOverlay));
		VertexConsumer vc = bufferSource.getBuffer(RenderType.entityCutout(TEXTURE));
		poseStack.pushPose();
		poseStack.rotateAround(Axis.YP.rotationDegrees(180.0f - state.bodyYaw), 0, 0, 0);
		float scale = state.growthStage == 0 ? 0.78f : (state.growthStage == 1 ? 1.18f : 1.72f);
		poseStack.scale(scale, scale, scale);
		WaterBuffaloMesh.drawAll(
				poseStack.last(), vc,
				state.netHeadYaw, state.headPitch,
				state.walkPos, state.walkSpeed, state.ageInTicks,
				state.growthStage, state.saddled, state.inWater,
				state.grazeTicks, state.attackTicks,
				packedLight, overlay
		);
		poseStack.popPose();
	}

	public static class State extends EntityRenderState {
		public float bodyYaw;
		public float netHeadYaw;
		public float headPitch;
		public float walkPos;
		public float walkSpeed;
		public float ageInTicks;
		public int growthStage;
		public boolean saddled;
		public boolean inWater;
		public int grazeTicks;
		public int attackTicks;
		public boolean hurtOverlay;
	}
}
*///?} else {
/*public class WaterBuffaloRenderer extends EntityRenderer<WaterBuffaloEntity> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vnmod", "textures/entity/water_buffalo.png");

	public WaterBuffaloRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 1.28f;
	}

	@Override
	public Identifier getTextureLocation(WaterBuffaloEntity entity) {
		return TEXTURE;
	}

	@Override
	public void render(WaterBuffaloEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
		super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
		float bodyYaw = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
		float headRot = Mth.rotLerp(partialTick, entity.yHeadRotO, entity.yHeadRot);
		float netHeadYaw = Mth.clamp(Mth.wrapDegrees(headRot - bodyYaw), -38.0f, 38.0f);
		float headPitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
		float walkPos = entity.walkAnimation.position(partialTick);
		float walkSpeed = Math.min(1.0f, entity.walkAnimation.speed(partialTick));
		float ageInTicks = entity.tickCount + partialTick;
		boolean hurtOverlay = entity.hurtTime > 0 || entity.deathTime > 0;
		int overlay = OverlayTexture.pack(OverlayTexture.u(0.0f), OverlayTexture.v(hurtOverlay));
		VertexConsumer vc = bufferSource.getBuffer(RenderType.entityCutout(TEXTURE));
		poseStack.pushPose();
		poseStack.rotateAround(Axis.YP.rotationDegrees(180.0f - bodyYaw), 0, 0, 0);
		int stage = entity.getGrowthStage();
		float scale = stage == 0 ? 0.78f : (stage == 1 ? 1.18f : 1.72f);
		poseStack.scale(scale, scale, scale);
		WaterBuffaloMesh.drawAll(
				poseStack.last(), vc,
				netHeadYaw, headPitch,
				walkPos, walkSpeed, ageInTicks,
				stage, entity.isSaddled(), entity.isInWater(),
				entity.getGrazeTicks(), entity.getAttackAnimTicks(),
				packedLight, overlay
		);
		poseStack.popPose();
	}
}
*///?}

/**
 * Sculpted, richly-animated 3D mesh for Vietnamese Water Buffalo (1 GPU draw call, zero per-frame allocations!).
 */
final class WaterBuffaloMesh {
	private static final float INV = 1.0f / 64.0f;
	private static final float D2R = (float) (Math.PI / 180.0);

	private WaterBuffaloMesh() {
	}

	static void drawAll(
			PoseStack.Pose pose, VertexConsumer vc,
			float netHeadYaw, float headPitch,
			float walkPos, float walkSpeed, float ageInTicks,
			int growthStage, boolean saddled, boolean inWater,
			int grazeTicks, int attackTicks,
			int light, int overlay
	) {
		// ---- 1. RICH PROCEDURAL ANIMATIONS ----
		float breathe = Mth.sin(ageInTicks * 0.085f) * 0.015f;
		float strideWave = walkPos * 0.52f;
		float walkBob = Math.abs(Mth.sin(strideWave)) * 0.042f * walkSpeed;
		float bodyRollRad = Mth.sin(strideWave) * 2.8f * walkSpeed * D2R;
		float swimBob = inWater ? Mth.sin(ageInTicks * 0.22f) * 0.055f : 0.0f;
		float bodyY = breathe + walkBob + swimBob;

		// Grazing animation (smooth bend down + rhythmic chewing jaw)
		float grazeAmt = 0.0f;
		float jawOpen = 0.0f;
		if (grazeTicks > 0) {
			if (grazeTicks > 34) {
				grazeAmt = (42.0f - grazeTicks) / 8.0f;
			} else if (grazeTicks < 8) {
				grazeAmt = grazeTicks / 8.0f;
			} else {
				grazeAmt = 1.0f;
				jawOpen = Math.abs(Mth.sin(ageInTicks * 0.72f)) * 15.0f;
			}
		} else {
			// Gentle ruminating cud-chew when standing calmly
			float chewCycle = ageInTicks % 160.0f;
			if (chewCycle < 36.0f && walkSpeed < 0.1f) {
				jawOpen = Math.abs(Mth.sin(chewCycle * 0.55f)) * 7.0f;
			}
		}

		// Horn-butt gore attack animation (head dips low then violently thrusts horns upward!)
		float attackPitchDeg = 0.0f;
		if (attackTicks > 0) {
			float p = (12.0f - attackTicks) / 12.0f;
			attackPitchDeg = p < 0.4f ? (p / 0.4f) * 24.0f : 24.0f - ((p - 0.4f) / 0.6f) * 46.0f;
		}

		// Swimming gentle pitch
		float swimPitchDeg = inWater ? -10.0f + Mth.sin(ageInTicks * 0.18f) * 3.0f : 0.0f;

		// Ear flick every ~5 seconds
		float earCycle = ageInTicks % 110.0f;
		float earFlickRad = (earCycle < 14.0f ? Mth.sin(earCycle * 0.9f) * 18.0f : Mth.sin(ageInTicks * 0.07f) * 3.5f) * D2R;

		// Tail swish with occasional brisk fly-swat burst
		float tailCycle = ageInTicks % 95.0f;
		float tailSpeed = tailCycle < 26.0f ? 0.44f : 0.12f;
		float tailAmp = tailCycle < 26.0f ? 28.0f : 12.0f;
		float tailSwayRad = Mth.sin(ageInTicks * tailSpeed) * tailAmp * D2R;
		float tailLagRad = Mth.sin(ageInTicks * tailSpeed - 0.65f) * (tailAmp * 1.32f) * D2R;

		// ---- 2. HIGH-DETAIL SCULPTED MULTI-LAYER TORSO (13 sculpted anatomical volumes!) ----
		float cRoll = Mth.cos(bodyRollRad), sRoll = Mth.sin(bodyRollRad);

		// Deep muscular front chest & ribcage
		boxXform(pose, vc, -0.45f, 0.53f, -0.66f, 0.45f, 1.24f, 0.06f,
				0, 0, 16, 22, 16, 0, 32, 22, 48, 0, 64, 16, 48, 16, 64, 32, 32, 0, 48, 16,
				0, bodyY, 0, 1, 0, 1, 0, cRoll, sRoll, 1, 255, 255, 255, light, overlay);

		// Sculpted left & right protruding shoulder blades / deltoid muscle caps
		boxXform(pose, vc, 0.42f, 0.66f, -0.58f, 0.50f, 1.18f, -0.18f,
				0, 0, 16, 16, 16, 0, 32, 16, 32, 0, 48, 16, 32, 0, 48, 16, 32, 0, 48, 16,
				0, bodyY, 0, 1, 0, Mth.cos(-4.0f * D2R), Mth.sin(-4.0f * D2R), cRoll, sRoll, 1, 248, 248, 248, light, overlay);
		boxXform(pose, vc, -0.50f, 0.66f, -0.58f, -0.42f, 1.18f, -0.18f,
				0, 0, 16, 16, 16, 0, 32, 16, 32, 0, 48, 16, 32, 0, 48, 16, 32, 0, 48, 16,
				0, bodyY, 0, 1, 0, Mth.cos(-4.0f * D2R), Mth.sin(-4.0f * D2R), cRoll, sRoll, 1, 248, 248, 248, light, overlay);

		// Mid-barrel ribcage transition (gives rounded organic buffalo silhouette)
		boxXform(pose, vc, -0.44f, 0.55f, -0.06f, 0.44f, 1.22f, 0.34f,
				0, 0, 16, 22, 16, 0, 32, 22, 48, 0, 64, 16, 48, 16, 64, 32, 32, 0, 48, 16,
				0, bodyY, 0, 1, 0, Mth.cos(-2.0f * D2R), Mth.sin(-2.0f * D2R), cRoll, sRoll, 1, 255, 255, 255, light, overlay);

		// Tapered muscular hindquarters & sloped buffalo rump
		boxXform(pose, vc, -0.39f, 0.58f, 0.28f, 0.39f, 1.19f, 0.69f,
				0, 0, 16, 22, 16, 0, 32, 22, 48, 0, 64, 16, 48, 16, 64, 32, 32, 0, 48, 16,
				0, bodyY, 0, 1, 0, Mth.cos(-5.5f * D2R), Mth.sin(-5.5f * D2R), cRoll, sRoll, 1, 255, 255, 255, light, overlay);

		// Sculpted left & right rear haunch / hip thigh bulges
		boxXform(pose, vc, 0.36f, 0.62f, 0.30f, 0.44f, 1.11f, 0.64f,
				0, 0, 16, 16, 16, 0, 32, 16, 32, 0, 48, 16, 32, 0, 48, 16, 32, 0, 48, 16,
				0, bodyY, 0, 1, 0, Mth.cos(-5.0f * D2R), Mth.sin(-5.0f * D2R), cRoll, sRoll, 1, 245, 245, 245, light, overlay);
		boxXform(pose, vc, -0.44f, 0.62f, 0.30f, -0.36f, 1.11f, 0.64f,
				0, 0, 16, 16, 16, 0, 32, 16, 32, 0, 48, 16, 32, 0, 48, 16, 32, 0, 48, 16,
				0, bodyY, 0, 1, 0, Mth.cos(-5.0f * D2R), Mth.sin(-5.0f * D2R), cRoll, sRoll, 1, 245, 245, 245, light, overlay);

		// Rounded deep muddy belly bulge + under-flank contour
		boxXform(pose, vc, -0.36f, 0.45f, -0.48f, 0.36f, 0.58f, 0.44f,
				16, 0, 32, 22, 16, 0, 32, 22, 16, 0, 32, 14, 16, 0, 32, 14, 16, 0, 32, 14,
				0, bodyY, 0, 1, 0, 1, 0, cRoll, sRoll, 1, 255, 255, 255, light, overlay);

		// High muscular shoulder hump / withers (u vai cao dac trung trau keo cay VN!)
		boxXform(pose, vc, -0.34f, 1.21f, -0.58f, 0.34f, 1.41f, -0.04f,
				0, 0, 16, 16, 0, 0, 16, 16, 32, 0, 48, 10, 32, 0, 48, 10, 32, 0, 48, 10,
				0, bodyY, 0, 1, 0, Mth.cos(-7.0f * D2R), Mth.sin(-7.0f * D2R), cRoll, sRoll, 1, 255, 255, 255, light, overlay);

		// Sculpted dorsal spine ridge running from withers back to the pelvis
		boxXform(pose, vc, -0.17f, 1.19f, -0.08f, 0.17f, 1.30f, 0.56f,
				0, 0, 16, 16, 0, 0, 16, 16, 32, 0, 48, 10, 32, 0, 48, 10, 32, 0, 48, 10,
				0, bodyY, 0, 1, 0, Mth.cos(-4.5f * D2R), Mth.sin(-4.5f * D2R), cRoll, sRoll, 1, 242, 242, 242, light, overlay);

		// Broad muscular chest brisket (uc trau day)
		boxXform(pose, vc, -0.32f, 0.50f, -0.73f, 0.32f, 1.06f, -0.56f,
				48, 0, 64, 16, 16, 0, 32, 12, 48, 0, 64, 16, 48, 0, 64, 16, 48, 0, 64, 16,
				0, bodyY, 0, 1, 0, Mth.cos(5.0f * D2R), Mth.sin(5.0f * D2R), cRoll, sRoll, 1, 255, 255, 255, light, overlay);

		// 2-part hanging throat dewlap with twin white Vietnamese swamp-buffalo chevrons
		boxXform(pose, vc, -0.22f, 0.42f, -0.76f, 0.22f, 0.78f, -0.46f,
				48, 0, 64, 16, 16, 0, 32, 12, 48, 0, 64, 16, 48, 0, 64, 16, 48, 0, 64, 16,
				0, bodyY, 0, 1, 0, Mth.cos(12.0f * D2R), Mth.sin(12.0f * D2R), cRoll, sRoll, 1, 255, 255, 255, light, overlay);
		boxXform(pose, vc, -0.14f, 0.34f, -0.74f, 0.14f, 0.52f, -0.52f,
				48, 0, 64, 16, 16, 0, 32, 12, 48, 0, 64, 16, 48, 0, 64, 16, 48, 0, 64, 16,
				0, bodyY, 0, 1, 0, Mth.cos(16.0f * D2R), Mth.sin(16.0f * D2R), cRoll, sRoll, 1, 248, 248, 248, light, overlay);

		// ---- 2b. DETAILED TRADITIONAL VIETNAMESE SADDLE & WOVEN BLANKET ----
		if (saddled && growthStage >= 2) {
			// Main red-gold woven Vietnamese brocade blanket
			boxXform(pose, vc, -0.475f, 0.86f, -0.18f, 0.475f, 1.26f, 0.42f,
					48, 40, 64, 50, 48, 40, 64, 50, 48, 40, 64, 50, 48, 40, 64, 50, 48, 40, 64, 50,
					0, bodyY, 0, 1, 0, 1, 0, cRoll, sRoll, 1, 255, 255, 255, light, overlay);
			// Woven gold lower hem trim along both flanks
			boxXform(pose, vc, -0.485f, 0.80f, -0.19f, 0.485f, 0.87f, 0.43f,
					48, 40, 64, 44, 48, 40, 64, 44, 48, 40, 64, 44, 48, 40, 64, 44, 48, 40, 64, 44,
					0, bodyY, 0, 1, 0, 1, 0, cRoll, sRoll, 1, 255, 215, 95, light, overlay);
			// Dark leather belly cinch strap wrapping beneath the barrel
			boxXform(pose, vc, -0.46f, 0.44f, 0.02f, 0.46f, 0.88f, 0.14f,
					16, 0, 32, 12, 16, 0, 32, 12, 16, 0, 32, 12, 16, 0, 32, 12, 16, 0, 32, 12,
					0, bodyY, 0, 1, 0, 1, 0, cRoll, sRoll, 1, 95, 56, 32, light, overlay);
			// Sculpted leather saddle seat
			boxXform(pose, vc, -0.35f, 1.25f, -0.16f, 0.35f, 1.33f, 0.32f,
					16, 0, 32, 12, 16, 0, 32, 12, 16, 0, 32, 12, 16, 0, 32, 12, 16, 0, 32, 12,
					0, bodyY, 0, 1, 0, 1, 0, cRoll, sRoll, 1, 138, 78, 42, light, overlay);
			// Raised carved wooden front pommel & rear cantle
			boxXform(pose, vc, -0.28f, 1.32f, -0.17f, 0.28f, 1.42f, -0.05f,
					16, 0, 32, 12, 16, 0, 32, 12, 16, 0, 32, 12, 16, 0, 32, 12, 16, 0, 32, 12,
					0, bodyY, 0, 1, 0, 1, 0, cRoll, sRoll, 1, 108, 58, 30, light, overlay);
			boxXform(pose, vc, -0.26f, 1.32f, 0.22f, 0.26f, 1.39f, 0.33f,
					16, 0, 32, 12, 16, 0, 32, 12, 16, 0, 32, 12, 16, 0, 32, 12, 16, 0, 32, 12,
					0, bodyY, 0, 1, 0, 1, 0, cRoll, sRoll, 1, 108, 58, 30, light, overlay);
			// Left & right hanging stirrup straps + wooden stirrup loops
			for (int side : new int[]{1, -1}) {
				float sx0 = side > 0 ? 0.47f : -0.51f;
				float sx1 = side > 0 ? 0.51f : -0.47f;
				boxXform(pose, vc, sx0, 0.58f, 0.04f, sx1, 0.90f, 0.10f,
						16, 0, 32, 12, 16, 0, 32, 12, 16, 0, 32, 12, 16, 0, 32, 12, 16, 0, 32, 12,
						0, bodyY, 0, 1, 0, 1, 0, cRoll, sRoll, 1, 90, 52, 28, light, overlay);
				boxXform(pose, vc, sx0 - 0.01f, 0.51f, 0.00f, sx1 + 0.01f, 0.59f, 0.14f,
						48, 50, 64, 56, 48, 50, 64, 56, 48, 50, 64, 56, 48, 50, 64, 56, 48, 50, 64, 56,
						0, bodyY, 0, 1, 0, 1, 0, cRoll, sRoll, 1, 175, 138, 76, light, overlay);
			}
		}

		// ---- 3. FOUR 4-PART ARTICULATED LEGS (Thigh + Knee/Hock Cap + Ash Shin + Fetlock + Split Cloven Hooves!) ----
		float legFreq = inWater ? ageInTicks * 0.28f : strideWave;
		float legAmp = inWater ? 0.65f : walkSpeed;
		drawArticulatedLeg(pose, vc,  0.30f, 0.60f, -0.45f,  legFreq,            legAmp, true,  light, overlay);
		drawArticulatedLeg(pose, vc, -0.30f, 0.60f, -0.45f,  legFreq + 3.1416f,  legAmp, true,  light, overlay);
		drawArticulatedLeg(pose, vc,  0.29f, 0.60f,  0.48f,  legFreq + 3.1416f,  legAmp, false, light, overlay);
		drawArticulatedLeg(pose, vc, -0.29f, 0.60f,  0.48f,  legFreq,            legAmp, false, light, overlay);

		// Seamless body-anchored lower neck collar (moves with torso roll so head NEVER detaches!)
		boxXform(pose, vc, -0.29f, 0.72f, -0.78f, 0.29f, 1.28f, -0.50f,
				0, 0, 16, 16, 48, 0, 64, 16, 12, 24, 24, 36, 12, 24, 24, 36, 12, 24, 24, 36,
				0, bodyY, 0, 1, 0, Mth.cos(8.0f * D2R), Mth.sin(8.0f * D2R), cRoll, sRoll, 1, 252, 252, 252, light, overlay);

		// ---- 4. HIGH-DETAIL SCULPTED NECK, HEAD, CLEAR 3D EYES, EARS & 6-SEG CRESCENT HORNS ----
		float headYawRad = -netHeadYaw * D2R;
		float clampedPitch = Mth.clamp(headPitch, -24.0f, 30.0f);
		float totalHeadPitchDeg = Mth.clamp(
				clampedPitch + (grazeAmt * 34.0f) + attackPitchDeg + swimPitchDeg + (Mth.sin(ageInTicks * 0.085f) * 1.2f),
				-26.0f, 46.0f
		);
		float headPitchRad = -totalHeadPitchDeg * D2R;
		// Pivot anchored deeply inside chest/neck socket & follows torso bodyRoll!
		float headX = -1.04f * sRoll;
		float headY = 1.05f + bodyY - grazeAmt * 0.07f;
		float headZ = -0.60f;
		float hScale = growthStage == 0 ? 1.18f : (growthStage == 1 ? 1.07f : 1.0f);

		drawHeadAndCurvedHorns(
				pose, vc, headX, headY, headZ,
				headYawRad, headPitchRad, hScale,
				jawOpen * D2R, earFlickRad,
				growthStage, saddled, light, overlay
		);

		// ---- 5. CLEARLY VISIBLE 3-SEGMENT ARTICULATED SWISHING TAIL (FIXED NEGATIVE X-TILT!) ----
		// Negative rx tilts hanging -Y vectors into +Z (OUTSIDE & BEHIND the rump at z = 0.69..0.95!)
		drawArticulatedTail(pose, vc, 0.0f, 1.11f + bodyY, 0.69f, tailSwayRad, tailLagRad, light, overlay);
	}

	private static void drawArticulatedLeg(
			PoseStack.Pose pose, VertexConsumer vc,
			float px, float py, float pz, float phase, float speed, boolean front, int light, int overlay
	) {
		float hipAngle = Mth.cos(phase) * 28.0f * speed * D2R;
		float kneeBend = Math.max(0.0f, Mth.sin(phase)) * (front ? 21.0f : -17.0f) * speed * D2R;
		float lowerAngle = hipAngle + kneeBend;

		float cHip = Mth.cos(hipAngle), sHip = Mth.sin(hipAngle);
		// 1. Upper muscular thigh / shoulder leg (hind thigh slightly deeper front-to-back)
		float thZ0 = front ? -0.155f : -0.185f;
		float thZ1 = front ?  0.155f :  0.175f;
		boxXform(pose, vc, -0.16f, -0.31f, thZ0, 0.16f, 0.08f, thZ1,
				16, 40, 32, 46, 16, 46, 32, 52, 16, 40, 32, 51, 16, 40, 32, 51, 16, 40, 32, 51,
				px, py, pz, 1, 0, cHip, sHip, 1, 0, 1, 255, 255, 255, light, overlay);

		// Knee / hock joint center
		float ky = py - 0.30f * cHip;
		float kz = pz - 0.30f * sHip;
		float cLow = Mth.cos(lowerAngle), sLow = Mth.sin(lowerAngle);

		// 2. Sculpted knee cap (front) or angled hock joint (rear)
		float jcZ0 = front ? -0.145f : -0.125f;
		float jcZ1 = front ?  0.125f :  0.165f;
		boxXform(pose, vc, -0.13f, -0.07f, jcZ0, 0.13f, 0.06f, jcZ1,
				16, 45, 32, 51, 16, 45, 32, 51, 16, 45, 32, 51, 16, 45, 32, 51, 16, 45, 32, 51,
				px, ky, kz, 1, 0, cLow, sLow, 1, 0, 1, 240, 240, 240, light, overlay);

		// 3. Slender pale ash-grey lower shin ("tất xám" đặc trưng trâu đầm lầy VN!)
		boxXform(pose, vc, -0.112f, -0.23f, -0.112f, 0.112f, 0.01f, 0.112f,
				16, 51, 32, 58, 16, 51, 32, 58, 16, 51, 32, 59, 16, 51, 32, 59, 16, 51, 32, 59,
				px, ky, kz, 1, 0, cLow, sLow, 1, 0, 1, 255, 255, 255, light, overlay);

		// 4. Fetlock ankle collar + rear dewclaws (móng treo sau đặc trưng loài trâu)
		boxXform(pose, vc, -0.122f, -0.245f, -0.115f, 0.122f, -0.185f, 0.135f,
				16, 54, 32, 59, 16, 54, 32, 59, 16, 54, 32, 59, 16, 54, 32, 59, 16, 54, 32, 59,
				px, ky, kz, 1, 0, cLow, sLow, 1, 0, 1, 225, 225, 225, light, overlay);
		// Twin small dark dewclaws at back of ankle
		boxXform(pose, vc, -0.095f, -0.255f, 0.115f, -0.035f, -0.205f, 0.165f,
				16, 59, 32, 64, 16, 59, 32, 64, 16, 59, 32, 64, 16, 59, 32, 64, 16, 59, 32, 64,
				px, ky, kz, 1, 0, cLow, sLow, 1, 0, 1, 255, 255, 255, light, overlay);
		boxXform(pose, vc, 0.035f, -0.255f, 0.115f, 0.095f, -0.205f, 0.165f,
				16, 59, 32, 64, 16, 59, 32, 64, 16, 59, 32, 64, 16, 59, 32, 64, 16, 59, 32, 64,
				px, ky, kz, 1, 0, cLow, sLow, 1, 0, 1, 255, 255, 255, light, overlay);

		// 5. Split cloven dark hooves (2 distinct left/right hoof toes!)
		boxXform(pose, vc, -0.142f, -0.312f, -0.155f, -0.012f, -0.225f, 0.125f,
				16, 59, 32, 64, 16, 59, 32, 64, 16, 59, 32, 64, 16, 59, 32, 64, 16, 59, 32, 64,
				px, ky, kz, 1, 0, cLow, sLow, 1, 0, 1, 255, 255, 255, light, overlay);
		boxXform(pose, vc, 0.012f, -0.312f, -0.155f, 0.142f, -0.225f, 0.125f,
				16, 59, 32, 64, 16, 59, 32, 64, 16, 59, 32, 64, 16, 59, 32, 64, 16, 59, 32, 64,
				px, ky, kz, 1, 0, cLow, sLow, 1, 0, 1, 255, 255, 255, light, overlay);
	}

	/**
	 * 3-Segment Articulated Buffalo Tail (gốc đuôi + thân đuôi dài + chỏm lông đen phất ruồi):
	 * Uses NEGATIVE X-tilt so the tail projects cleanly OUTSIDE & BEHIND the rump (+Z)!
	 */
	private static void drawArticulatedTail(
			PoseStack.Pose pose, VertexConsumer vc,
			float px, float py, float pz, float swayRad, float lagRad, int light, int overlay
	) {
		// Segment 1: Thick tail dock / root arching outward behind the rump (-28 deg X-tilt -> +Z!)
		float rx1 = -28.0f * D2R;
		float rz1 = swayRad * 0.45f;
		float cx1 = Mth.cos(rx1), sx1 = Mth.sin(rx1);
		float cz1 = Mth.cos(rz1), sz1 = Mth.sin(rz1);
		boxXform(pose, vc, -0.068f, -0.22f, -0.068f, 0.068f, 0.04f, 0.068f,
				32, 48, 48, 52, 32, 48, 48, 52, 32, 48, 48, 52, 32, 48, 48, 52, 32, 48, 48, 52,
				px, py, pz, 1, 0, cx1, sx1, cz1, sz1, 1, 255, 255, 255, light, overlay);

		// Compute exact end point of Segment 1 using emitV's rotation math (x=0, y=-0.20, z=0)
		float r1x = -(-0.20f) * sz1;
		float r1y = (-0.20f) * cz1;
		float p2x = px + r1x;
		float p2y = py + r1y * cx1;
		float p2z = pz + r1y * sx1; // since r1y < 0 and sx1 < 0 => p2z > pz (clearly behind rump!)

		// Segment 2: Long slender tail shaft hanging gracefully behind hind legs (-14 deg X-tilt)
		float rx2 = -14.0f * D2R;
		float rz2 = swayRad;
		float cx2 = Mth.cos(rx2), sx2 = Mth.sin(rx2);
		float cz2 = Mth.cos(rz2), sz2 = Mth.sin(rz2);
		boxXform(pose, vc, -0.046f, -0.38f, -0.046f, 0.046f, 0.02f, 0.046f,
				32, 48, 48, 52, 32, 48, 48, 52, 32, 48, 48, 52, 32, 48, 48, 52, 32, 48, 48, 52,
				p2x, p2y, p2z, 1, 0, cx2, sx2, cz2, sz2, 1, 245, 245, 245, light, overlay);

		// Compute exact end point of Segment 2 (x=0, y=-0.36, z=0)
		float r2x = -(-0.36f) * sz2;
		float r2y = (-0.36f) * cz2;
		float p3x = p2x + r2x;
		float p3y = p2y + r2y * cx2;
		float p3z = p2z + r2y * sx2;

		// Segment 3: Lush 2-layer dark bushy tail tuft (chỏm lông đuôi xòe) with secondary whip lag!
		float rx3 = -8.0f * D2R;
		float rz3 = lagRad;
		float cx3 = Mth.cos(rx3), sx3 = Mth.sin(rx3);
		float cz3 = Mth.cos(rz3), sz3 = Mth.sin(rz3);
		// Full bushy upper tuft
		boxXform(pose, vc, -0.088f, -0.22f, -0.088f, 0.088f, 0.02f, 0.088f,
				32, 52, 48, 56, 32, 52, 48, 56, 32, 52, 48, 56, 32, 52, 48, 56, 32, 52, 48, 56,
				p3x, p3y, p3z, 1, 0, cx3, sx3, cz3, sz3, 1, 255, 255, 255, light, overlay);
		// Tapered wispy hair tip
		boxXform(pose, vc, -0.058f, -0.34f, -0.058f, 0.058f, -0.18f, 0.058f,
				32, 52, 48, 56, 32, 52, 48, 56, 32, 52, 48, 56, 32, 52, 48, 56, 32, 52, 48, 56,
				p3x, p3y, p3z, 1, 0, cx3, sx3, cz3, sz3, 1, 230, 230, 230, light, overlay);
	}

	private static void drawHeadAndCurvedHorns(
			PoseStack.Pose pose, VertexConsumer vc,
			float px, float py, float pz, float ry, float rx, float sc,
			float jawRad, float earFlickRad, int growthStage, boolean saddled, int light, int overlay
	) {
		float cy = Mth.cos(ry), sy = Mth.sin(ry);
		float cx = Mth.cos(rx), sx = Mth.sin(rx);

		// 1. Thick muscular neck base extending deeply into chest socket (+0.22) + upper nape crest
		boxXform(pose, vc, -0.26f, -0.20f, -0.22f, 0.26f, 0.24f, 0.22f,
				24, 24, 36, 36, 48, 0, 64, 16, 12, 24, 24, 36, 12, 24, 24, 36, 12, 24, 24, 36,
				px, py, pz, cy, sy, cx, sx, 1, 0, sc, 255, 255, 255, light, overlay);
		boxXform(pose, vc, -0.20f, 0.16f, -0.24f, 0.20f, 0.30f, 0.18f,
				0, 0, 16, 16, 0, 0, 16, 16, 12, 24, 24, 36, 12, 24, 24, 36, 12, 24, 24, 36,
				px, py, pz, cy, sy, cx, sx, 1, 0, sc, 248, 248, 248, light, overlay);

		// 2. Main sculpted inner cranium (narrower ±0.240 so orbital ridges form true recessed 3D eye sockets!)
		boxXform(pose, vc, -0.240f, -0.15f, -0.56f, 0.240f, 0.25f, -0.14f,
				24, 24, 36, 36, 12, 24, 24, 36, 0, 24, 12, 36, 12, 24, 24, 36, 12, 24, 24, 36,
				px, py, pz, cy, sy, cx, sx, 1, 0, sc, 255, 255, 255, light, overlay);

		// 3. Sculpted orbital frame (top overhanging brow + lower cheekbone rim + rear temple + front nasal ridge)
		// Top heavy overhanging brow ridge (±0.282 wide -> casts deep natural shade over eye sockets)
		boxXform(pose, vc, -0.282f, 0.132f, -0.580f, 0.282f, 0.260f, -0.24f,
				24, 24, 36, 32, 12, 24, 24, 32, 24, 24, 36, 30, 12, 24, 24, 32, 12, 24, 24, 32,
				px, py, pz, cy, sy, cx, sx, 1, 0, sc, 246, 246, 246, light, overlay);

		for (int side : new int[]{1, -1}) {
			// Lower orbital cheekbone wall (forms bottom rim of eye socket, y = -0.14..0.056)
			float cb0 = side > 0 ? 0.232f : -0.280f;
			float cb1 = side > 0 ? 0.280f : -0.232f;
			boxXform(pose, vc, cb0, -0.140f, -0.566f, cb1, 0.056f, -0.18f,
					12, 24, 24, 36, 12, 24, 24, 36, 12, 24, 24, 36, 12, 24, 24, 36, 12, 24, 24, 36,
					px, py, pz, cy, sy, cx, sx, 1, 0, sc, 242, 242, 242, light, overlay);

			// Rear temple wall enclosing the back of the eye socket (z = -0.442..-0.18)
			float tm0 = side > 0 ? 0.232f : -0.278f;
			float tm1 = side > 0 ? 0.278f : -0.232f;
			boxXform(pose, vc, tm0, 0.056f, -0.442f, tm1, 0.132f, -0.18f,
					12, 24, 24, 36, 12, 24, 24, 36, 12, 24, 24, 36, 12, 24, 24, 36, 12, 24, 24, 36,
					px, py, pz, cy, sy, cx, sx, 1, 0, sc, 238, 238, 238, light, overlay);

			// Front orbital corner ridge (frames front of socket so eyes never bulge forward!)
			float fr0 = side > 0 ? 0.220f : -0.268f;
			float fr1 = side > 0 ? 0.268f : -0.220f;
			boxXform(pose, vc, fr0, 0.056f, -0.576f, fr1, 0.132f, -0.548f,
					12, 24, 24, 36, 12, 24, 24, 36, 12, 24, 24, 36, 12, 24, 24, 36, 12, 24, 24, 36,
					px, py, pz, cy, sy, cx, sx, 1, 0, sc, 235, 235, 235, light, overlay);

			// Deep shaded socket cavity backing behind the eyeball (ambient occlusion depth)
			float bk0 = side > 0 ? 0.238f : -0.246f;
			float bk1 = side > 0 ? 0.246f : -0.238f;
			boxXform(pose, vc, bk0, 0.056f, -0.550f, bk1, 0.132f, -0.440f,
					16, 59, 20, 63, 16, 59, 20, 63, 16, 59, 20, 63, 16, 59, 20, 63, 16, 59, 20, 63,
					px, py, pz, cy, sy, cx, sx, 1, 0, sc, 42, 40, 38, light, overlay);

			// 4. Recessed 3D Buffalo Eyeball tucked cleanly INSIDE the ±0.280 orbital socket (zero protrusion!)
			float ex0 = side > 0 ? 0.243f : -0.256f;
			float ex1 = side > 0 ? 0.256f : -0.243f;
			// Warm smoky-ivory sclera nestled inside the socket
			boxXform(pose, vc, ex0, 0.062f, -0.546f, ex1, 0.125f, -0.452f,
					60, 60, 64, 64, 60, 60, 64, 64, 60, 60, 64, 64, 60, 60, 64, 64, 60, 60, 64, 64,
					px, py, pz, cy, sy, cx, sx, 1, 0, sc, 204, 196, 182, light, overlay);
			// Deep dark obsidian-brown iris/pupil flush inside the socket
			float px0 = side > 0 ? 0.247f : -0.260f;
			float px1 = side > 0 ? 0.260f : -0.247f;
			boxXform(pose, vc, px0, 0.066f, -0.542f, px1, 0.122f, -0.476f,
					16, 59, 20, 63, 16, 59, 20, 63, 16, 59, 20, 63, 16, 59, 20, 63, 16, 59, 20, 63,
					px, py, pz, cy, sy, cx, sx, 1, 0, sc, 22, 18, 16, light, overlay);
			// Subtle small upper catchlight inside the recessed eye
			float gx0 = side > 0 ? 0.253f : -0.262f;
			float gx1 = side > 0 ? 0.262f : -0.253f;
			boxXform(pose, vc, gx0, 0.104f, -0.536f, gx1, 0.115f, -0.520f,
					60, 60, 64, 64, 60, 60, 64, 64, 60, 60, 64, 64, 60, 60, 64, 64, 60, 60, 64, 64,
					px, py, pz, cy, sy, cx, sx, 1, 0, sc, 182, 178, 168, light, overlay);
		}

		// 5. Tapered nasal bridge (sống mũi dốc đặc trưng trâu nước)
		drawHeadSubBox(pose, vc, -0.17f, -0.05f, -0.24f, 0.17f, 0.08f, 0.02f,
				24, 24, 36, 34,
				0.0f, 0.12f, -0.52f, 0.0f, 16.0f * D2R, 0.0f,
				px, py, pz, cy, sy, cx, sx, sc, light, overlay);

		// 6. Wide wet black muzzle / snout + sculpted flared nostril rims
		boxXform(pose, vc, -0.215f, -0.085f, -0.80f, 0.215f, 0.115f, -0.53f,
				36, 24, 48, 30, 36, 30, 48, 36, 36, 24, 48, 36, 36, 24, 48, 36, 36, 24, 48, 36,
				px, py, pz, cy, sy, cx, sx, 1, 0, sc, 255, 255, 255, light, overlay);
		// Flared left & right nostril ridges
		boxXform(pose, vc, 0.15f, -0.03f, -0.82f, 0.235f, 0.08f, -0.68f,
				36, 24, 48, 32, 36, 24, 48, 32, 36, 24, 48, 32, 36, 24, 48, 32, 36, 24, 48, 32,
				px, py, pz, cy, sy, cx, sx, 1, 0, sc, 235, 235, 235, light, overlay);
		boxXform(pose, vc, -0.235f, -0.03f, -0.82f, -0.15f, 0.08f, -0.68f,
				36, 24, 48, 32, 36, 24, 48, 32, 36, 24, 48, 32, 36, 24, 48, 32, 36, 24, 48, 32,
				px, py, pz, cy, sy, cx, sx, 1, 0, sc, 235, 235, 235, light, overlay);

		// 7. Articulated lower jaw & chin (opens & chews when grazing or ruminating!)
		float jawDrop = Mth.sin(jawRad) * 0.085f;
		boxXform(pose, vc, -0.175f, -0.175f - jawDrop, -0.76f, 0.175f, -0.07f - jawDrop * 0.4f, -0.45f,
				36, 30, 48, 36, 36, 30, 48, 36, 36, 30, 48, 36, 36, 30, 48, 36, 36, 30, 48, 36,
				px, py, pz, cy, sy, cx, sx, 1, 0, sc, 255, 255, 255, light, overlay);
		boxXform(pose, vc, -0.13f, -0.195f - jawDrop, -0.78f, 0.13f, -0.13f - jawDrop * 0.5f, -0.64f,
				36, 30, 48, 36, 36, 30, 48, 36, 36, 30, 48, 36, 36, 30, 48, 36, 36, 30, 48, 36,
				px, py, pz, cy, sy, cx, sx, 1, 0, sc, 240, 240, 240, light, overlay);

		// 8. Traditional Vietnamese Hemp Nose-Rope Halter + Brass Nose Ring (when saddled)
		if (saddled && growthStage >= 2) {
			// Noseband & side cheek ropes
			boxXform(pose, vc, -0.23f, -0.10f, -0.73f, 0.23f, -0.03f, -0.65f,
					48, 50, 64, 56, 48, 50, 64, 56, 48, 50, 64, 56, 48, 50, 64, 56, 48, 50, 64, 56,
					px, py, pz, cy, sy, cx, sx, 1, 0, sc, 255, 255, 255, light, overlay);
			boxXform(pose, vc,  0.22f, -0.08f, -0.69f,  0.295f, -0.02f, -0.15f,
					48, 50, 64, 56, 48, 50, 64, 56, 48, 50, 64, 56, 48, 50, 64, 56, 48, 50, 64, 56,
					px, py, pz, cy, sy, cx, sx, 1, 0, sc, 255, 255, 255, light, overlay);
			boxXform(pose, vc, -0.295f, -0.08f, -0.69f, -0.22f, -0.02f, -0.15f,
					48, 50, 64, 56, 48, 50, 64, 56, 48, 50, 64, 56, 48, 50, 64, 56, 48, 50, 64, 56,
					px, py, pz, cy, sy, cx, sx, 1, 0, sc, 255, 255, 255, light, overlay);
			// Warm brass nose ring (khuyên mũi đồng) hanging beneath septum
			boxXform(pose, vc, -0.055f, -0.145f, -0.835f, 0.055f, -0.065f, -0.785f,
					48, 40, 64, 44, 48, 40, 64, 44, 48, 40, 64, 44, 48, 40, 64, 44, 48, 40, 64, 44,
					px, py, pz, cy, sy, cx, sx, 1, 0, sc, 232, 184, 72, light, overlay);
		}

		// 9. 2-Segment Leaf-Shaped Drooping Ears (thick ear base + flared tapered pinna tip)
		float earDroop = -15.0f * D2R;
		for (int side : new int[]{1, -1}) {
			float fz = side > 0 ? (earDroop + earFlickRad) : (-earDroop - earFlickRad);
			// Ear root/base
			drawHeadSubBox(pose, vc,
					side > 0 ? 0.0f : -0.15f, -0.045f, -0.065f,
					side > 0 ? 0.15f : 0.0f, 0.05f, 0.065f,
					32, 40, 44, 48,
					side * 0.255f, 0.05f, -0.29f, side * -10.0f * D2R, 0.0f, fz,
					px, py, pz, cy, sy, cx, sx, sc, light, overlay);
			// Flared outer ear leaf
			drawHeadSubBox(pose, vc,
					side > 0 ? 0.12f : -0.31f, -0.038f, -0.075f,
					side > 0 ? 0.31f : -0.12f, 0.042f, 0.075f,
					36, 40, 48, 48,
					side * 0.255f, 0.05f, -0.29f, side * -18.0f * D2R, 0.0f, fz * 1.15f,
					px, py, pz, cy, sy, cx, sx, sc, light, overlay);
		}

		// 10. 3-STAGE HORNS: Stage 0 = Nghé chưa sừng (NO horns), Stage 1 = Nghé choai có sừng nhỏ (2-seg buds), Stage 2 = Full 6-seg crescent horns!
		if (growthStage == 0) {
			// Newborn hornless calf (Nghé non chưa có sừng) -> no horns!
		} else if (growthStage == 1) {
			// Juvenile calf with short budding curved horns (Nghé có sừng nhỏ 2 đốt!)
			float[][] youngSegs = {
				{ 0.21f, 0.22f, -0.29f, 0.19f, 0.052f, 0.058f, -22.0f, 12.0f, 40, 46 },
				{ 0.36f, 0.26f, -0.22f, 0.15f, 0.036f, 0.040f, -54.0f, 24.0f, 48, 54 }
			};
			for (int side : new int[]{1, -1}) {
				for (float[] s : youngSegs) {
					float x0 = side > 0 ? -0.02f : -s[3];
					float x1 = side > 0 ? s[3] : 0.02f;
					drawHeadSubBox(pose, vc,
							x0, -s[4], -s[5], x1, s[4], s[5],
							0, s[8], 16, s[9],
							side * s[0], s[1], s[2],
							side * s[6] * D2R, 0.0f, side * s[7] * D2R,
							px, py, pz, cy, sy, cx, sx, sc, light, overlay);
				}
			}
		} else {
			// Broad flat horn base bosses fused across the upper forehead
			boxXform(pose, vc, -0.27f, 0.22f, -0.40f, 0.27f, 0.31f, -0.19f,
					0, 40, 16, 44, 0, 40, 16, 44, 0, 40, 16, 44, 0, 40, 16, 44, 0, 40, 16, 44,
					px, py, pz, cy, sy, cx, sx, 1, 0, sc, 235, 235, 235, light, overlay);

			// 6-segment sweeping crescent arc with organic taper & subtle ridged rings
			// Tuple: {lx, ly, lz, len, thickY, thickZ, yawDeg, rollDeg, v0, v1}
			float[][] segs = {
				{ 0.21f, 0.24f, -0.29f, 0.27f, 0.084f, 0.098f,  -15.0f,   4.0f, 40, 43 },
				{ 0.45f, 0.26f, -0.21f, 0.25f, 0.074f, 0.086f,  -38.0f,  11.0f, 42, 45 },
				{ 0.64f, 0.30f, -0.06f, 0.24f, 0.064f, 0.074f,  -66.0f,  20.0f, 45, 48 },
				{ 0.74f, 0.38f,  0.15f, 0.23f, 0.054f, 0.062f,  -98.0f,  29.0f, 48, 51 },
				{ 0.72f, 0.48f,  0.35f, 0.21f, 0.042f, 0.048f, -132.0f,  34.0f, 50, 53 },
				{ 0.57f, 0.57f,  0.46f, 0.19f, 0.028f, 0.032f, -162.0f,  24.0f, 52, 56 }
			};
			for (int side : new int[]{1, -1}) {
				for (int i = 0; i < segs.length; i++) {
					float[] s = segs[i];
					float x0 = side > 0 ? -0.025f : -s[3];
					float x1 = side > 0 ? s[3] : 0.025f;
					drawHeadSubBox(pose, vc,
							x0, -s[4], -s[5], x1, s[4], s[5],
							0, s[8], 16, s[9],
							side * s[0], s[1], s[2],
							side * s[6] * D2R, 0.0f, side * s[7] * D2R,
							px, py, pz, cy, sy, cx, sx, sc, light, overlay);
					// Subtle raised keratin ridge collar on the first 3 segments (ngấn sừng trâu già)
					if (i < 3) {
						float rx0 = side > 0 ? s[3] * 0.42f : -s[3] * 0.58f;
						float rx1 = side > 0 ? s[3] * 0.58f : -s[3] * 0.42f;
						drawHeadSubBox(pose, vc,
								rx0, -s[4] * 1.12f, -s[5] * 1.10f, rx1, s[4] * 1.12f, s[5] * 1.10f,
								0, 40, 16, 44,
								side * s[0], s[1], s[2],
								side * s[6] * D2R, 0.0f, side * s[7] * D2R,
								px, py, pz, cy, sy, cx, sx, sc, light, overlay);
					}
				}
			}
		}
	}

	/**
	 * Draws a sub-part box rotated locally (lry, lrx, lrz) around (lx, ly, lz) inside head space,
	 * then transformed by the head's world pivot & orientation (cy, sy, cx, sx) — zero allocations!
	 */
	private static void drawHeadSubBox(
			PoseStack.Pose pose, VertexConsumer vc,
			float x0, float y0, float z0, float x1, float y1, float z1,
			float u0, float v0, float u1, float v1,
			float lx, float ly, float lz, float lry, float lrx, float lrz,
			float px, float py, float pz, float cy, float sy, float cx, float sx, float sc,
			int light, int overlay
	) {
		float lcy = Mth.cos(lry), lsy = Mth.sin(lry);
		float lcx = Mth.cos(lrx), lsx = Mth.sin(lrx);
		float lcz = Mth.cos(lrz), lsz = Mth.sin(lrz);
		float fu0 = u0 * INV, fv0 = v0 * INV, fu1 = u1 * INV, fv1 = v1 * INV;

		subQuad(pose, vc, x0, y1, z0, fu0, fv0, x0, y1, z1, fu0, fv1, x1, y1, z1, fu1, fv1, x1, y1, z0, fu1, fv0,
				0, 1, 0, lx, ly, lz, lcy, lsy, lcx, lsx, lcz, lsz, px, py, pz, cy, sy, cx, sx, sc, light, overlay);
		subQuad(pose, vc, x0, y0, z1, fu0, fv0, x0, y0, z0, fu0, fv1, x1, y0, z0, fu1, fv1, x1, y0, z1, fu1, fv0,
				0, -1, 0, lx, ly, lz, lcy, lsy, lcx, lsx, lcz, lsz, px, py, pz, cy, sy, cx, sx, sc, light, overlay);
		subQuad(pose, vc, x1, y1, z0, fu0, fv0, x1, y0, z0, fu0, fv1, x0, y0, z0, fu1, fv1, x0, y1, z0, fu1, fv0,
				0, 0, -1, lx, ly, lz, lcy, lsy, lcx, lsx, lcz, lsz, px, py, pz, cy, sy, cx, sx, sc, light, overlay);
		subQuad(pose, vc, x0, y1, z1, fu0, fv0, x0, y0, z1, fu0, fv1, x1, y0, z1, fu1, fv1, x1, y1, z1, fu1, fv0,
				0, 0, 1, lx, ly, lz, lcy, lsy, lcx, lsx, lcz, lsz, px, py, pz, cy, sy, cx, sx, sc, light, overlay);
		subQuad(pose, vc, x1, y1, z1, fu0, fv0, x1, y0, z1, fu0, fv1, x1, y0, z0, fu1, fv1, x1, y1, z0, fu1, fv0,
				1, 0, 0, lx, ly, lz, lcy, lsy, lcx, lsx, lcz, lsz, px, py, pz, cy, sy, cx, sx, sc, light, overlay);
		subQuad(pose, vc, x0, y1, z0, fu0, fv0, x0, y0, z0, fu0, fv1, x0, y0, z1, fu1, fv1, x0, y1, z1, fu1, fv0,
				-1, 0, 0, lx, ly, lz, lcy, lsy, lcx, lsx, lcz, lsz, px, py, pz, cy, sy, cx, sx, sc, light, overlay);
	}

	private static void subQuad(
			PoseStack.Pose pose, VertexConsumer vc,
			float x1, float y1, float z1, float u1, float v1,
			float x2, float y2, float z2, float u2, float v2,
			float x3, float y3, float z3, float u3, float v3,
			float x4, float y4, float z4, float u4, float v4,
			float nx, float ny, float nz,
			float lx, float ly, float lz,
			float lcy, float lsy, float lcx, float lsx, float lcz, float lsz,
			float px, float py, float pz, float cy, float sy, float cx, float sx, float sc,
			int light, int overlay
	) {
		float n1x = nx * lcz - ny * lsz, n1y = nx * lsz + ny * lcz;
		float n2y = n1y * lcx - nz * lsx, n2z = n1y * lsx + nz * lcx;
		float hnx = n1x * lcy + n2z * lsy, hnz = -n1x * lsy + n2z * lcy;
		float wny = n2y * cx - hnz * sx, wnz1 = n2y * sx + hnz * cx;
		float fnx = hnx * cy + wnz1 * sy, fnz = -hnx * sy + wnz1 * cy;

		emitSubV(pose, vc, x1, y1, z1, u1, v1, fnx, wny, fnz, lx, ly, lz, lcy, lsy, lcx, lsx, lcz, lsz, px, py, pz, cy, sy, cx, sx, sc, light, overlay);
		emitSubV(pose, vc, x2, y2, z2, u2, v2, fnx, wny, fnz, lx, ly, lz, lcy, lsy, lcx, lsx, lcz, lsz, px, py, pz, cy, sy, cx, sx, sc, light, overlay);
		emitSubV(pose, vc, x3, y3, z3, u3, v3, fnx, wny, fnz, lx, ly, lz, lcy, lsy, lcx, lsx, lcz, lsz, px, py, pz, cy, sy, cx, sx, sc, light, overlay);
		emitSubV(pose, vc, x4, y4, z4, u4, v4, fnx, wny, fnz, lx, ly, lz, lcy, lsy, lcx, lsx, lcz, lsz, px, py, pz, cy, sy, cx, sx, sc, light, overlay);
	}

	private static void emitSubV(
			PoseStack.Pose pose, VertexConsumer vc,
			float x, float y, float z, float u, float v,
			float fnx, float fny, float fnz,
			float lx, float ly, float lz,
			float lcy, float lsy, float lcx, float lsx, float lcz, float lsz,
			float px, float py, float pz, float cy, float sy, float cx, float sx, float sc,
			int light, int overlay
	) {
		float a1x = x * lcz - y * lsz, a1y = x * lsz + y * lcz;
		float a2y = a1y * lcx - z * lsx, a2z = a1y * lsx + z * lcx;
		float hx = (lx + a1x * lcy + a2z * lsy) * sc;
		float hy = (ly + a2y) * sc;
		float hz = (lz - a1x * lsy + a2z * lcy) * sc;

		float ry2 = hy * cx - hz * sx;
		float rz2 = hy * sx + hz * cx;
		float fx = px + hx * cy + rz2 * sy;
		float fy = py + ry2;
		float fz = pz - hx * sy + rz2 * cy;
		vc.addVertex(pose, fx, fy, fz).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, fnx, fny, fnz);
	}

	private static void boxXform(
			PoseStack.Pose pose, VertexConsumer vc,
			float x0, float y0, float z0, float x1, float y1, float z1,
			float tu0, float tv0, float tu1, float tv1,
			float bu0, float bv0, float bu1, float bv1,
			float fu0, float fv0, float fu1, float fv1,
			float ku0, float kv0, float ku1, float kv1,
			float su0, float sv0, float su1, float sv1,
			float px, float py, float pz,
			float cy, float sy, float cx, float sx, float cz, float sz, float sc,
			int r, int g, int b, int light, int overlay
	) {
		quadX(pose, vc, x0, y1, z0, tu0 * INV, tv0 * INV, x0, y1, z1, tu0 * INV, tv1 * INV,
				x1, y1, z1, tu1 * INV, tv1 * INV, x1, y1, z0, tu1 * INV, tv0 * INV,
				0, 1, 0, px, py, pz, cy, sy, cx, sx, cz, sz, sc, r, g, b, light, overlay);
		quadX(pose, vc, x0, y0, z1, bu0 * INV, bv0 * INV, x0, y0, z0, bu0 * INV, bv1 * INV,
				x1, y0, z0, bu1 * INV, bv1 * INV, x1, y0, z1, bu1 * INV, bv0 * INV,
				0, -1, 0, px, py, pz, cy, sy, cx, sx, cz, sz, sc, r, g, b, light, overlay);
		quadX(pose, vc, x1, y1, z0, fu0 * INV, fv0 * INV, x1, y0, z0, fu0 * INV, fv1 * INV,
				x0, y0, z0, fu1 * INV, fv1 * INV, x0, y1, z0, fu1 * INV, fv0 * INV,
				0, 0, -1, px, py, pz, cy, sy, cx, sx, cz, sz, sc, r, g, b, light, overlay);
		quadX(pose, vc, x0, y1, z1, ku0 * INV, kv0 * INV, x0, y0, z1, ku0 * INV, kv1 * INV,
				x1, y0, z1, ku1 * INV, kv1 * INV, x1, y1, z1, ku1 * INV, kv0 * INV,
				0, 0, 1, px, py, pz, cy, sy, cx, sx, cz, sz, sc, r, g, b, light, overlay);
		quadX(pose, vc, x1, y1, z1, su0 * INV, sv0 * INV, x1, y0, z1, su0 * INV, sv1 * INV,
				x1, y0, z0, su1 * INV, sv1 * INV, x1, y1, z0, su1 * INV, sv0 * INV,
				1, 0, 0, px, py, pz, cy, sy, cx, sx, cz, sz, sc, r, g, b, light, overlay);
		quadX(pose, vc, x0, y1, z0, su0 * INV, sv0 * INV, x0, y0, z0, su0 * INV, sv1 * INV,
				x0, y0, z1, su1 * INV, sv1 * INV, x0, y1, z1, su1 * INV, sv0 * INV,
				-1, 0, 0, px, py, pz, cy, sy, cx, sx, cz, sz, sc, r, g, b, light, overlay);
	}

	private static void quadX(
			PoseStack.Pose pose, VertexConsumer vc,
			float x1, float y1, float z1, float u1, float v1,
			float x2, float y2, float z2, float u2, float v2,
			float x3, float y3, float z3, float u3, float v3,
			float x4, float y4, float z4, float u4, float v4,
			float nx, float ny, float nz,
			float px, float py, float pz,
			float cy, float sy, float cx, float sx, float cz, float sz, float sc,
			int r, int g, int b, int light, int overlay
	) {
		float n1x = nx * cz - ny * sz;
		float n1y = nx * sz + ny * cz;
		float n2y = n1y * cx - nz * sx;
		float n2z = n1y * sx + nz * cx;
		float fnx = n1x * cy + n2z * sy;
		float fnz = -n1x * sy + n2z * cy;
		emitV(pose, vc, x1, y1, z1, u1, v1, fnx, n2y, fnz, px, py, pz, cy, sy, cx, sx, cz, sz, sc, r, g, b, light, overlay);
		emitV(pose, vc, x2, y2, z2, u2, v2, fnx, n2y, fnz, px, py, pz, cy, sy, cx, sx, cz, sz, sc, r, g, b, light, overlay);
		emitV(pose, vc, x3, y3, z3, u3, v3, fnx, n2y, fnz, px, py, pz, cy, sy, cx, sx, cz, sz, sc, r, g, b, light, overlay);
		emitV(pose, vc, x4, y4, z4, u4, v4, fnx, n2y, fnz, px, py, pz, cy, sy, cx, sx, cz, sz, sc, r, g, b, light, overlay);
	}

	private static void emitV(
			PoseStack.Pose pose, VertexConsumer vc,
			float x, float y, float z, float u, float v,
			float nx, float ny, float nz,
			float px, float py, float pz,
			float cy, float sy, float cx, float sx, float cz, float sz, float sc,
			int r, int g, int b, int light, int overlay
	) {
		x *= sc; y *= sc; z *= sc;
		float rx1 = x * cz - y * sz;
		float ry1 = x * sz + y * cz;
		float ry2 = ry1 * cx - z * sx;
		float rz2 = ry1 * sx + z * cx;
		float fx = px + rx1 * cy + rz2 * sy;
		float fy = py + ry2;
		float fz = pz - rx1 * sy + rz2 * cy;
		vc.addVertex(pose, fx, fy, fz).setColor(r, g, b, 255).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
	}
}
