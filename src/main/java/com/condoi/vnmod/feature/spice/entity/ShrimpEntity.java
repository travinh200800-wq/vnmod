package com.condoi.vnmod.feature.spice.entity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
//? if >=1.21.11 {
import net.minecraft.world.entity.animal.fish.AbstractFish;
//?} else {
/*import net.minecraft.world.entity.animal.AbstractFish;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}

/**
 * Con Tom (Vietnamese River & Sea Shrimp):
 * - Spawns naturally in rivers, swamps, beaches, and oceans.
 * - Breedable by feeding Seagrass, Kelp, Rice Seeds (Thoc Giong), or Brown Rice (Gao Lut)!
 * - Baby shrimp grow into adults in 5 minutes (feeding speeds up growth).
 */
public class ShrimpEntity extends AbstractFish {
	private static final EntityDataAccessor<Boolean> DATA_BABY =
			SynchedEntityData.defineId(ShrimpEntity.class, EntityDataSerializers.BOOLEAN);

	private static final int LOVE_DURATION = 600;
	private static final int BREED_COOLDOWN = 2400;
	private static final int BABY_GROW_TICKS = 6000;

	private int inLoveTicks = 0;
	private int breedCooldown = 0;
	private int babyTicks = 0;

	public ShrimpEntity(EntityType<? extends ShrimpEntity> type, Level level) {
		super(type, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_BABY, false);
	}

	public boolean isShrimpBaby() {
		return this.entityData.get(DATA_BABY);
	}

	public void setShrimpBaby(boolean baby) {
		this.entityData.set(DATA_BABY, baby);
		this.babyTicks = baby ? BABY_GROW_TICKS : 0;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return AbstractFish.createAttributes()
				.add(Attributes.MAX_HEALTH, 4.0)
				.add(Attributes.MOVEMENT_SPEED, 0.75);
	}

	public static boolean isBreedingFood(ItemStack stack) {
		return stack.is(Items.SEAGRASS)
				|| stack.is(Items.KELP)
				|| stack.is(SpiceFeature.RICE_SEEDS)
				|| stack.is(SpiceFeature.BROWN_RICE);
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (isBreedingFood(stack)) {
			if (!level().isClientSide()) {
				if (isShrimpBaby()) {
					// Feed baby shrimp to grow faster!
					babyTicks = Math.max(0, babyTicks - 1200);
					if (babyTicks <= 0) {
						setShrimpBaby(false);
					}
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					if (level() instanceof ServerLevel sl) {
						sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.25, getZ(), 5, 0.2, 0.15, 0.2, 0.02);
					}
					return InteractionResult.SUCCESS;
				}
				if (breedCooldown <= 0 && inLoveTicks <= 0) {
					inLoveTicks = LOVE_DURATION;
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					if (level() instanceof ServerLevel sl) {
						sl.sendParticles(ParticleTypes.HEART, getX(), getY() + 0.3, getZ(), 4, 0.2, 0.15, 0.2, 0.02);
					}
					return InteractionResult.SUCCESS;
				}
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			return;
		}
		if (isShrimpBaby()) {
			babyTicks--;
			if (babyTicks <= 0) {
				setShrimpBaby(false);
			}
			return;
		}
		if (breedCooldown > 0) {
			breedCooldown--;
		}
		if (inLoveTicks > 0) {
			inLoveTicks--;
			if (inLoveTicks % 15 == 0 && level() instanceof ServerLevel sl) {
				sl.sendParticles(ParticleTypes.HEART, getX(), getY() + 0.3, getZ(), 1, 0.18, 0.12, 0.18, 0.01);
			}
			if (inLoveTicks % 10 == 0) {
				tryBreedNearby();
			}
		}
	}

	private void tryBreedNearby() {
		if (!(level() instanceof ServerLevel sl)) return;
		List<ShrimpEntity> partners = sl.getEntitiesOfClass(
				ShrimpEntity.class,
				getBoundingBox().inflate(5.0),
				other -> other != this && other.isAlive() && !other.isShrimpBaby() && other.inLoveTicks > 0
		);
		if (partners.isEmpty()) return;

		ShrimpEntity mate = partners.get(0);
		this.inLoveTicks = 0;
		mate.inLoveTicks = 0;
		this.breedCooldown = BREED_COOLDOWN;
		mate.breedCooldown = BREED_COOLDOWN;

		int babies = 1 + (sl.getRandom().nextInt(3) == 0 ? 1 : 0);
		for (int i = 0; i < babies; i++) {
			ShrimpEntity baby = ModRegistry.createEntity(SpiceFeature.SHRIMP_ENTITY, sl);
			if (baby != null) {
				baby.setShrimpBaby(true);
				baby.setPos((getX() + mate.getX()) * 0.5, (getY() + mate.getY()) * 0.5 + 0.1, (getZ() + mate.getZ()) * 0.5);
				sl.addFreshEntity(baby);
			}
		}
		sl.playSound(null, blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 0.5f, 1.4f);
		sl.sendParticles(ParticleTypes.HEART, getX(), getY() + 0.35, getZ(), 7, 0.3, 0.2, 0.3, 0.02);
	}

	//? if >=1.21.6 {
	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("ShrimpBaby", isShrimpBaby());
		output.putInt("ShrimpBabyTicks", babyTicks);
		output.putInt("ShrimpCooldown", breedCooldown);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		boolean baby = input.getBooleanOr("ShrimpBaby", false);
		this.entityData.set(DATA_BABY, baby);
		this.babyTicks = input.getIntOr("ShrimpBabyTicks", baby ? BABY_GROW_TICKS : 0);
		this.breedCooldown = input.getIntOr("ShrimpCooldown", 0);
	}
	//?} else {
	/*@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putBoolean("ShrimpBaby", isShrimpBaby());
		tag.putInt("ShrimpBabyTicks", babyTicks);
		tag.putInt("ShrimpCooldown", breedCooldown);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		boolean baby = ModRegistry.getBool(tag, "ShrimpBaby", false);
		this.entityData.set(DATA_BABY, baby);
		this.babyTicks = ModRegistry.getInt(tag, "ShrimpBabyTicks", baby ? BABY_GROW_TICKS : 0);
		this.breedCooldown = ModRegistry.getInt(tag, "ShrimpCooldown", 0);
	}
	*///?}

	@Override
	public ItemStack getBucketItemStack() {
		return new ItemStack(Items.WATER_BUCKET);
	}

	@Override
	protected SoundEvent getFlopSound() {
		return SoundEvents.COD_FLOP;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.COD_AMBIENT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.COD_DEATH;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.COD_HURT;
	}
}
