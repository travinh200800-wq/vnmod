package com.condoi.vnmod.feature.tobacco.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.item.FireStarterItem;
import com.condoi.vnmod.feature.teaset.item.WaterJugItem;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.InteractionResultHolder;
*///?}
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?} else {
/*import java.util.List;
*///?}
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/**
 * Traditional Vietnamese bamboo water pipe (điếu cày).
 * Shift+Right-Click on a surface places it down as a block; normal Right-Click refills water,
 * packs shredded rustic tobacco, or smokes it directly in hand.
 */
public class BambooPipeItem extends BlockItem {
	public static final int MAX_WATER = 8;
	private static final int SMOKE_DURATION_TICKS = 40;
	private static final int COOLDOWN_TICKS = 30;
	private static final String TAG_WATER = "Water";
	private static final String TAG_LOADED = "Loaded";

	public BambooPipeItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player != null && player.isShiftKeyDown()) {
			return super.useOn(context);
		}
		return InteractionResult.PASS;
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
		ItemStack pipeStack = player.getItemInHand(hand);

		// 1. Refill water from a water source block
		BlockHitResult fluidHit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
		if (fluidHit.getType() == HitResult.Type.BLOCK) {
			BlockPos pos = fluidHit.getBlockPos();
			if (level.getFluidState(pos).is(FluidTags.WATER)) {
				if (!level.isClientSide()) {
					setWater(pipeStack, MAX_WATER);
					level.playSound(null, player.getX(), player.getY(), player.getZ(),
							SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 0.7f, 1.25f);
					sendActionBar(player, Component.translatable("message.vnmod.bamboo_pipe.refilled", MAX_WATER, MAX_WATER));
				}
				return InteractionResult.SUCCESS;
			}
		}

		int water = getWater(pipeStack);

		// 2. Refill water with offhand water bottle or Water Jug (1 unit)
		InteractionHand otherHand = (hand == InteractionHand.MAIN_HAND) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		ItemStack otherStack = player.getItemInHand(otherHand);
		if (water < MAX_WATER && otherStack.is(TeaSetFeature.WATER_JUG_20L.asItem())) {
			boolean consume = !ModRegistry.isCreative(player);
			if (WaterJugItem.getWater(otherStack) < WaterJugItem.PIPE_COST) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.empty"));
				}
				return InteractionResult.FAIL;
			}
			if (!level.isClientSide() && (!consume || WaterJugItem.tryConsume(otherStack, WaterJugItem.PIPE_COST))) {
				setWater(pipeStack, MAX_WATER);
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.8f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.bamboo_pipe.refilled", MAX_WATER, MAX_WATER));
			}
			return InteractionResult.SUCCESS;
		}
		if (water < MAX_WATER && otherStack.is(Items.POTION)) {
			if (!level.isClientSide()) {
				setWater(pipeStack, MAX_WATER);
				if (!ModRegistry.isCreative(player)) {
					otherStack.shrink(1);
					ModRegistry.giveItem(player, new ItemStack(Items.GLASS_BOTTLE));
				}
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.8f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.bamboo_pipe.refilled", MAX_WATER, MAX_WATER));
			}
			return InteractionResult.SUCCESS;
		}

		// 3. Check water level
		if (water <= 0) {
			if (!level.isClientSide()) {
				sendActionBar(player, Component.translatable("message.vnmod.bamboo_pipe.no_water"));
			}
			return InteractionResult.FAIL;
		}

		// 4. Load shredded rustic tobacco (loose or from pouch) if not yet loaded
		if (!isLoaded(pipeStack)) {
			if (!hasTobaccoAvailable(player, otherStack)) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.bamboo_pipe.no_tobacco"));
				}
				return InteractionResult.FAIL;
			}
			if (!level.isClientSide()) {
				consumeOneTobacco(player, otherStack);
				setLoaded(pipeStack, true);
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.BUNDLE_INSERT, SoundSource.PLAYERS, 0.8f, 1.1f);
				sendActionBar(player, Component.translatable("message.vnmod.bamboo_pipe.loaded"));
			}
			return InteractionResult.SUCCESS;
		}

		// 5. Smoke! (requires lighter or matchbox)
		if (!FireStarterItem.hasFireStarter(player)) {
			if (!level.isClientSide()) {
				sendActionBar(player, Component.translatable("message.vnmod.smoking.need_lighter"));
			}
			return InteractionResult.FAIL;
		}

		if (!level.isClientSide()) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 0.55f, 1.1f);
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
		if (level instanceof ServerLevel serverLevel && remainingUseDuration % 5 == 0) {
			serverLevel.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(),
					SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.PLAYERS, 0.5f, 0.85f + serverLevel.getRandom().nextFloat() * 0.25f);
			Vec3 mouthPos = getMouthParticleOrigin(livingEntity, 0.4);
			serverLevel.sendParticles(ParticleTypes.SMOKE, mouthPos.x, mouthPos.y, mouthPos.z, 2, 0.05, 0.05, 0.05, 0.015);
		}
		super.onUseTick(level, livingEntity, stack, remainingUseDuration);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
		if (livingEntity instanceof Player player && !FireStarterItem.consumeFireStarterCharge(player)) {
			return stack;
		}

		if (level instanceof ServerLevel serverLevel) {
			applySmokeEffects(serverLevel, livingEntity);
		}

		if (livingEntity instanceof Player player) {
			ModRegistry.addCooldown(player, stack, COOLDOWN_TICKS);
			if (!ModRegistry.isCreative(player)) {
				setWater(stack, Math.max(0, getWater(stack) - 1));
			}
		}
		setLoaded(stack, false);
		return stack;
	}

	public static void applySmokeEffects(ServerLevel serverLevel, LivingEntity livingEntity) {
		Vec3 exhalePos = getMouthParticleOrigin(livingEntity, 0.55);
		serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, exhalePos.x, exhalePos.y, exhalePos.z, 12, 0.14, 0.14, 0.14, 0.025);
		serverLevel.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, exhalePos.x, exhalePos.y, exhalePos.z, 4, 0.1, 0.1, 0.1, 0.03);
		serverLevel.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(),
				SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.PLAYERS, 0.8f, 0.9f);
		serverLevel.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(),
				SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.35f, 1.4f);

		livingEntity.addEffect(new MobEffectInstance(ModRegistry.nauseaEffect(), 120, 0));
		livingEntity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0));
		livingEntity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 240, 1));
		livingEntity.addEffect(new MobEffectInstance(MobEffects.SPEED, 240, 1));
		livingEntity.addEffect(new MobEffectInstance(MobEffects.HASTE, 300, 1));
		livingEntity.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 200, 0));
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
		addTooltipLines(stack, tooltip);
	}
	//?} else {
	/*@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			List<Component> tooltip,
			TooltipFlag flag
	) {
		addTooltipLines(stack, tooltip::add);
	}
	*///?}

	private static void addTooltipLines(ItemStack stack, Consumer<Component> tooltip) {
		int water = getWater(stack);
		boolean loaded = isLoaded(stack);
		tooltip.accept(Component.translatable("tooltip.vnmod.bamboo_pipe.water", water, MAX_WATER));
		tooltip.accept(Component.translatable(loaded
				? "tooltip.vnmod.bamboo_pipe.loaded_yes"
				: "tooltip.vnmod.bamboo_pipe.loaded_no"));
		tooltip.accept(Component.translatable("tooltip.vnmod.bamboo_pipe.guide"));
		tooltip.accept(Component.translatable("tooltip.vnmod.bamboo_pipe.place"));
	}

	private static boolean hasTobaccoAvailable(Player player, ItemStack preferredStack) {
		if (isUsableTobaccoSource(preferredStack)) {
			return true;
		}
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			if (isUsableTobaccoSource(player.getInventory().getItem(i))) {
				return true;
			}
		}
		return false;
	}

	private static void consumeOneTobacco(Player player, ItemStack preferredStack) {
		if (ModRegistry.isCreative(player)) {
			return;
		}
		if (tryConsumeFromStack(preferredStack)) {
			return;
		}
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			if (player.getInventory().getItem(i).is(TobaccoFeature.RUSTIC_TOBACCO_SHREDDED)) {
				player.getInventory().getItem(i).shrink(1);
				return;
			}
		}
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack slotStack = player.getInventory().getItem(i);
			if (slotStack.is(TobaccoFeature.RUSTIC_TOBACCO_POUCH) && RusticTobaccoPouchItem.tryConsumeOne(slotStack)) {
				return;
			}
		}
	}

	private static boolean isUsableTobaccoSource(ItemStack stack) {
		return stack.is(TobaccoFeature.RUSTIC_TOBACCO_SHREDDED)
				|| (stack.is(TobaccoFeature.RUSTIC_TOBACCO_POUCH) && RusticTobaccoPouchItem.getStored(stack) > 0);
	}

	private static boolean tryConsumeFromStack(ItemStack stack) {
		if (stack.is(TobaccoFeature.RUSTIC_TOBACCO_SHREDDED) && !stack.isEmpty()) {
			stack.shrink(1);
			return true;
		}
		return stack.is(TobaccoFeature.RUSTIC_TOBACCO_POUCH) && RusticTobaccoPouchItem.tryConsumeOne(stack);
	}

	public static int getWater(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data == null ? 0 : ModRegistry.getInt(data.copyTag(), TAG_WATER, 0);
	}

	public static void setWater(ItemStack stack, int water) {
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_WATER, Math.clamp(water, 0, MAX_WATER)));
	}

	public static boolean isLoaded(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data != null && ModRegistry.getBool(data.copyTag(), TAG_LOADED, false);
	}

	public static void setLoaded(ItemStack stack, boolean loaded) {
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(TAG_LOADED, loaded));
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}

	private static Vec3 getMouthParticleOrigin(LivingEntity entity, double forwardOffset) {
		Vec3 look = entity.getLookAngle().normalize();
		return entity.getEyePosition().add(look.scale(forwardOffset)).add(0.0, -0.1, 0.0);
	}
}
