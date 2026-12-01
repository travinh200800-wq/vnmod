package com.condoi.vnmod.feature.tobacco.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.item.FireStarterItem;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.InteractionResultHolder;
*///?}
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

/**
 * Smokable cigarette item supporting multiple tobacco blends/flavors via {@link Profile}.
 */
public class CigaretteItem extends Item {
	private static final int SMOKE_DURATION_TICKS = 32;
	private static final int COOLDOWN_TICKS = 20;
	private static final int NAUSEA_DURATION_TICKS = 100;

	public record EffectSpec(Holder<MobEffect> effect, int durationTicks, int amplifier) {
		public MobEffectInstance createInstance() {
			return new MobEffectInstance(effect, durationTicks, amplifier);
		}
	}

	public record Profile(String effectTooltipKey, List<EffectSpec> effects, int chainSmokeThresholdTicks) {
	}

	private final Profile profile;

	public CigaretteItem(Properties properties, Profile profile) {
		super(properties);
		this.profile = profile;
	}

	//? if >=1.21.2 {
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		return handleUse(level, player, hand);
	}
	//?} else {
	/*@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		return ModRegistry.toUseResult(player.getItemInHand(hand), handleUse(level, player, hand));
	}
	*///?}

	private InteractionResult handleUse(Level level, Player player, InteractionHand hand) {
		if (!FireStarterItem.hasFireStarter(player)) {
			if (player instanceof ServerPlayer serverPlayer) {
				serverPlayer.sendSystemMessage(Component.translatable("message.vnmod.smoking.need_lighter"), true);
			}
			return InteractionResult.FAIL;
		}

		if (!level.isClientSide()) {
			level.playSound(
					null,
					player.getX(),
					player.getY(),
					player.getZ(),
					SoundEvents.FLINTANDSTEEL_USE,
					SoundSource.PLAYERS,
					0.45f,
					1.3f + level.getRandom().nextFloat() * 0.2f
			);
		}
		player.startUsingItem(hand);
		return InteractionResult.CONSUME;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity) {
		return SMOKE_DURATION_TICKS;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.TOOT_HORN;
	}

	@Override
	public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
		if (level instanceof ServerLevel serverLevel && remainingUseDuration % 6 == 0) {
			Vec3 mouthPos = getMouthParticleOrigin(livingEntity, 0.38);
			serverLevel.sendParticles(
					ParticleTypes.SMOKE,
					mouthPos.x,
					mouthPos.y,
					mouthPos.z,
					1,
					0.04,
					0.04,
					0.04,
					0.01
			);
		}
		super.onUseTick(level, livingEntity, stack, remainingUseDuration);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
		if (livingEntity instanceof Player player && !FireStarterItem.consumeFireStarterCharge(player)) {
			return stack;
		}

		if (level instanceof ServerLevel serverLevel) {
			Vec3 exhalePos = getMouthParticleOrigin(livingEntity, 0.45);
			serverLevel.sendParticles(
					ParticleTypes.CAMPFIRE_COSY_SMOKE,
					exhalePos.x,
					exhalePos.y,
					exhalePos.z,
					6,
					0.08,
					0.08,
					0.08,
					0.015
			);
			serverLevel.playSound(
					null,
					livingEntity.getX(),
					livingEntity.getY(),
					livingEntity.getZ(),
					SoundEvents.FIRE_EXTINGUISH,
					SoundSource.PLAYERS,
					0.2f,
					1.7f
			);

			if (!profile.effects().isEmpty()) {
				Holder<MobEffect> primaryEffect = profile.effects().getFirst().effect();
				MobEffectInstance existing = livingEntity.getEffect(primaryEffect);
				if (existing != null && existing.getDuration() > profile.chainSmokeThresholdTicks()) {
					livingEntity.addEffect(new MobEffectInstance(com.condoi.vnmod.core.ModRegistry.nauseaEffect(), NAUSEA_DURATION_TICKS, 0));
				}
			}

			for (EffectSpec spec : profile.effects()) {
				livingEntity.addEffect(spec.createInstance());
			}
		}

		if (livingEntity instanceof Player player) {
			ModRegistry.addCooldown(player, stack, COOLDOWN_TICKS);
		}

		stack.consume(1, livingEntity);
		return stack;
	}

	//? if >=1.21.5 {
	@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			TooltipDisplay display,
			Consumer<Component> tooltip,
			TooltipFlag flag
	) {
		addTooltipLines(tooltip);
	}
	//?} else {
	/*@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			List<Component> tooltip,
			TooltipFlag flag
	) {
		addTooltipLines(tooltip::add);
	}
	*///?}

	private void addTooltipLines(Consumer<Component> tooltip) {
		tooltip.accept(Component.translatable(profile.effectTooltipKey()));
		tooltip.accept(Component.translatable("tooltip.vnmod.cigarette.warning"));
	}

	private static Vec3 getMouthParticleOrigin(LivingEntity entity, double forwardOffset) {
		Vec3 look = entity.getLookAngle().normalize();
		return entity.getEyePosition().add(look.scale(forwardOffset)).add(0.0, -0.1, 0.0);
	}
}
