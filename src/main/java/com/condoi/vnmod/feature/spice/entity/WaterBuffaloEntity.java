package com.condoi.vnmod.feature.spice.entity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}

/**
 * Con Trau Nuoc chuan Viet Nam (Massive Rideable Water Buffalo):
 * - Truly imposing size (1.85 x 2.15 hitbox, 1.72x scale, 36 HP), authentic sculpted anatomy & smooth crescent horns.
 * - Rich animations: 2-segment knee-bending walk, idle breathing, grazing + chewing jaw, horn-butt attack,
 *   ear flicks, tail swish, and river swimming.
 * - Rideable bareback or faster with a Saddle (shows red-gold Vietnamese blanket + hemp nose-rope!).
 */
public class WaterBuffaloEntity extends PathfinderMob {
	public static final SoundEvent SOUND_AMBIENT = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("vnmod", "entity.water_buffalo.ambient"));
	public static final SoundEvent SOUND_HURT = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("vnmod", "entity.water_buffalo.hurt"));
	public static final SoundEvent SOUND_DEATH = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("vnmod", "entity.water_buffalo.death"));
	public static final SoundEvent SOUND_STEP = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("vnmod", "entity.water_buffalo.step"));

	public static final int STAGE_CALF_HORNLESS = 0; // Nghé non chưa có sừng
	public static final int STAGE_CALF_HORNED = 1;   // Nghé choai có sừng nhỏ
	public static final int STAGE_ADULT = 2;         // Trâu trưởng thành

	private static final EntityDataAccessor<Integer> DATA_GROWTH_STAGE =
			SynchedEntityData.defineId(WaterBuffaloEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> DATA_SADDLED =
			SynchedEntityData.defineId(WaterBuffaloEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> DATA_GRAZE_TICKS =
			SynchedEntityData.defineId(WaterBuffaloEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_ATTACK_TICKS =
			SynchedEntityData.defineId(WaterBuffaloEntity.class, EntityDataSerializers.INT);

	private static final int LOVE_DURATION = 600;
	private static final int BREED_COOLDOWN = 4800;
	private static final int STAGE_GROW_TICKS = 6000; // 5 phút mỗi giai đoạn (cho ăn để lớn nhanh!)

	private int inLoveTicks = 0;
	private int breedCooldown = 0;
	private int growthTicks = 0;
	private boolean villageGuardian = false;
	private BlockPos homeVillagePos = null;

	public WaterBuffaloEntity(EntityType<? extends WaterBuffaloEntity> type, Level level) {
		super(type, level);
		this.setPathfindingMalus(PathType.WATER, 0.0f);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_GROWTH_STAGE, STAGE_ADULT);
		builder.define(DATA_SADDLED, false);
		builder.define(DATA_GRAZE_TICKS, 0);
		builder.define(DATA_ATTACK_TICKS, 0);
	}

	public int getGrowthStage() {
		return this.entityData.get(DATA_GROWTH_STAGE);
	}

	public void setGrowthStage(int stage) {
		int clamped = Math.max(STAGE_CALF_HORNLESS, Math.min(STAGE_ADULT, stage));
		this.entityData.set(DATA_GROWTH_STAGE, clamped);
		this.growthTicks = clamped < STAGE_ADULT ? STAGE_GROW_TICKS : 0;
		if (clamped < STAGE_ADULT && isSaddled()) {
			setSaddled(false);
		}
	}

	public boolean isBuffaloBaby() {
		return getGrowthStage() < STAGE_ADULT;
	}

	public void setBuffaloBaby(boolean baby) {
		setGrowthStage(baby ? STAGE_CALF_HORNLESS : STAGE_ADULT);
	}

	public boolean isSaddled() {
		return this.entityData.get(DATA_SADDLED);
	}

	public void setSaddled(boolean saddled) {
		this.entityData.set(DATA_SADDLED, saddled);
	}

	public boolean isVillageGuardian() {
		return this.villageGuardian;
	}

	public void setVillageGuardian(boolean guardian, BlockPos homePos) {
		this.villageGuardian = guardian;
		this.homeVillagePos = homePos != null ? homePos.immutable() : null;
	}

	public int getGrazeTicks() {
		return this.entityData.get(DATA_GRAZE_TICKS);
	}

	public int getAttackAnimTicks() {
		return this.entityData.get(DATA_ATTACK_TICKS);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 85.0)
				.add(Attributes.ARMOR, 4.0)
				.add(Attributes.MOVEMENT_SPEED, 0.31)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.85)
				.add(Attributes.ATTACK_DAMAGE, 11.0)
				.add(Attributes.FOLLOW_RANGE, 28.0)
				.add(Attributes.STEP_HEIGHT, 1.25)
				//? if >=1.21.2 {
				.add(Attributes.TEMPT_RANGE, 10.0)
				//?}
				;
	}

	public static boolean isFavoriteFood(ItemStack stack) {
		return stack.is(Items.WHEAT)
				|| stack.is(Items.HAY_BLOCK)
				|| (SpiceFeature.RICE_PANICLE != null && stack.is(SpiceFeature.RICE_PANICLE))
				|| (SpiceFeature.RICE_SEEDS != null && stack.is(SpiceFeature.RICE_SEEDS));
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.45) {
			@Override
			public boolean canUse() {
				return WaterBuffaloEntity.this.isBuffaloBaby() && !WaterBuffaloEntity.this.isVehicle() && super.canUse();
			}
		});
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.38, true) {
			@Override
			public boolean canUse() {
				return !WaterBuffaloEntity.this.isBuffaloBaby() && !WaterBuffaloEntity.this.isVehicle() && super.canUse();
			}
		});
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.15, WaterBuffaloEntity::isFavoriteFood, false));
		this.goalSelector.addGoal(4, new RandomStrollGoal(this, 0.85));
		this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 7.0f));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		// Adult water buffaloes fiercely charge Pillagers, Vindicators, Evokers, Ravagers & all Raiders!
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Raider.class, true) {
			@Override
			public boolean canUse() {
				return !WaterBuffaloEntity.this.isBuffaloBaby() && !WaterBuffaloEntity.this.isVehicle() && super.canUse();
			}
		});
		// Village-summoned Guardian Buffaloes also protect villagers from hostile monsters (skipping Creepers like Iron Golems!)
		//? if >=1.21.2 {
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
				(target, sl) -> !(target instanceof Creeper)) {
		//?} else {
		/*this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
				target -> !(target instanceof Creeper)) {
		*///?}
			@Override
			public boolean canUse() {
				return WaterBuffaloEntity.this.villageGuardian
						&& !WaterBuffaloEntity.this.isBuffaloBaby()
						&& !WaterBuffaloEntity.this.isVehicle()
						&& super.canUse();
			}
		});
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	// Trigger horn-butt animation on attack!
	//? if >=1.21.2 {
	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		this.entityData.set(DATA_ATTACK_TICKS, 12);
		boolean hit = super.doHurtTarget(level, target);
		if (hit && target instanceof LivingEntity living) {
			double dx = living.getX() - this.getX();
			double dz = living.getZ() - this.getZ();
			double dist = Math.max(0.01, Math.hypot(dx, dz));
			living.push((dx / dist) * 0.55, 0.36, (dz / dist) * 0.55);
			this.playSound(SOUND_AMBIENT, 0.9f, 0.85f);
		}
		return hit;
	}
	//?} else {
	/*@Override
	public boolean doHurtTarget(Entity target) {
		this.entityData.set(DATA_ATTACK_TICKS, 12);
		boolean hit = super.doHurtTarget(target);
		if (hit && target instanceof LivingEntity living) {
			double dx = living.getX() - this.getX();
			double dz = living.getZ() - this.getZ();
			double dist = Math.max(0.01, Math.hypot(dx, dz));
			living.push((dx / dist) * 0.55, 0.36, (dz / dist) * 0.55);
			this.playSound(SOUND_AMBIENT, 0.9f, 0.85f);
		}
		return hit;
	}
	*///?}

	@Override
	public boolean dismountsUnderwater() {
		return false;
	}

	@Override
	public LivingEntity getControllingPassenger() {
		Entity first = this.getFirstPassenger();
		return first instanceof Player player ? player : null;
	}

	@Override
	protected void positionRider(Entity passenger, MoveFunction callback) {
		if (this.hasPassenger(passenger)) {
			float rad = this.yBodyRot * ((float) Math.PI / 180.0f);
			double backOffset = 0.14;
			double rx = this.getX() + Math.sin(rad) * backOffset;
			double rz = this.getZ() - Math.cos(rad) * backOffset;
			double ry = this.getY() + (isBuffaloBaby() ? 1.05 : 1.92);
			callback.accept(passenger, rx, ry, rz);
		}
	}

	@Override
	protected void tickRidden(Player player, Vec3 travelVector) {
		super.tickRidden(player, travelVector);
		this.setRot(player.getYRot(), player.getXRot() * 0.5f);
		this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();

		if (this.isInWater()) {
			Vec3 dm = this.getDeltaMovement();
			if (dm.y < 0.045) {
				this.setDeltaMovement(dm.x, 0.06, dm.z);
			}
		}
	}

	@Override
	protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
		float strafe = player.xxa * 0.5f;
		float forward = player.zza;
		if (forward <= 0.0f) {
			forward *= 0.3f;
		}
		return new Vec3(strafe, 0.0, forward);
	}

	@Override
	protected float getRiddenSpeed(Player player) {
		float base = isSaddled() ? 0.35f : 0.26f;
		return this.isInWater() ? base * 1.18f : base;
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (stack.is(Items.SADDLE) && !isBuffaloBaby() && !isSaddled()) {
			if (!level().isClientSide()) {
				setSaddled(true);
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				level().playSound(null, blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.NEUTRAL, 0.9f, 0.9f);
			}
			return InteractionResult.SUCCESS;
		}

		if (player.isSecondaryUseActive() && stack.isEmpty() && isSaddled() && !isVehicle()) {
			if (!level().isClientSide()) {
				setSaddled(false);
				ModRegistry.giveItem(player, new ItemStack(Items.SADDLE));
				level().playSound(null, blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.NEUTRAL, 0.7f, 1.15f);
			}
			return InteractionResult.SUCCESS;
		}

		if (stack.is(Items.BUCKET) && !isBuffaloBaby()) {
			player.playSound(SoundEvents.COW_MILK, 1.0f, 0.85f);
			ItemStack filled = ItemUtils.createFilledResult(stack, player, Items.MILK_BUCKET.getDefaultInstance());
			player.setItemInHand(hand, filled);
			return InteractionResult.SUCCESS;
		}

		if (isFavoriteFood(stack)) {
			if (!level().isClientSide()) {
				boolean isHay = stack.is(Items.HAY_BLOCK);
				this.entityData.set(DATA_GRAZE_TICKS, 24); // Happy chewing animation when fed!
				if (getHealth() < getMaxHealth()) {
					heal(isHay ? 16.0f : 7.0f);
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					if (level() instanceof ServerLevel sl) {
						sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1.4, getZ(), 6, 0.55, 0.35, 0.55, 0.02);
					}
					playSound(SoundEvents.GENERIC_EAT.value(), 0.9f, 0.8f);
					return InteractionResult.SUCCESS;
				}
				if (isBuffaloBaby()) {
					growthTicks = Math.max(0, growthTicks - (isHay ? 3000 : 1500));
					if (growthTicks <= 0) {
						setGrowthStage(getGrowthStage() + 1);
						playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.55f, 1.15f);
					}
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					if (level() instanceof ServerLevel sl) {
						sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.9, getZ(), 6, 0.35, 0.25, 0.35, 0.02);
					}
					playSound(SoundEvents.GENERIC_EAT.value(), 0.9f, 1.15f);
					return InteractionResult.SUCCESS;
				}
				if (breedCooldown <= 0 && inLoveTicks <= 0) {
					inLoveTicks = LOVE_DURATION;
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					if (level() instanceof ServerLevel sl) {
						sl.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.6, getZ(), 6, 0.5, 0.35, 0.5, 0.02);
					}
					playSound(SoundEvents.GENERIC_EAT.value(), 0.9f, 0.8f);
					return InteractionResult.SUCCESS;
				}
			}
			return InteractionResult.SUCCESS;
		}

		if (!stack.is(Items.LEAD) && !isBuffaloBaby() && !isVehicle() && !player.isSecondaryUseActive()) {
			if (!level().isClientSide()) {
				player.setYRot(this.getYRot());
				player.setXRot(this.getXRot());
				ModRegistry.startRiding(player, this);
			}
			return InteractionResult.SUCCESS;
		}

		return super.mobInteract(player, hand);
	}

	@Override
	public void die(DamageSource source) {
		if (!level().isClientSide() && isSaddled() && level() instanceof ServerLevel sl) {
			setSaddled(false);
			//? if >=1.21.2 {
			this.spawnAtLocation(sl, Items.SADDLE);
			//?} else {
			/*this.spawnAtLocation(Items.SADDLE);
			*///?}
		}
		super.die(source);
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			return;
		}

		// Tick synced horn-butt attack animation
		int atk = getAttackAnimTicks();
		if (atk > 0) {
			this.entityData.set(DATA_ATTACK_TICKS, atk - 1);
		}

		// Tick & trigger natural grazing / grass-chewing animation when calm on grass/mud
		int graze = getGrazeTicks();
		if (graze > 0) {
			if (isVehicle() || getTarget() != null || getDeltaMovement().horizontalDistanceSqr() > 0.015) {
				this.entityData.set(DATA_GRAZE_TICKS, 0);
			} else {
				this.entityData.set(DATA_GRAZE_TICKS, graze - 1);
			}
		} else if (!isVehicle() && !isInWater() && getTarget() == null && tickCount % 40 == 0
				&& getDeltaMovement().horizontalDistanceSqr() < 0.002 && random.nextInt(5) == 0) {
			BlockState below = level().getBlockState(blockPosition().below());
			if (below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.MUD)) {
				this.entityData.set(DATA_GRAZE_TICKS, 65); // ~3.2s grazing & chewing!
			}
		}

		if (isBuffaloBaby()) {
			growthTicks--;
			if (growthTicks <= 0) {
				setGrowthStage(getGrowthStage() + 1);
				if (level() instanceof ServerLevel sl) {
					sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1.0, getZ(), 8, 0.4, 0.3, 0.4, 0.02);
				}
			}
			// Calves gently follow nearest adult water buffalo in the herd!
			if (tickCount % 30 == 0 && level() instanceof ServerLevel sl && getTarget() == null) {
				List<WaterBuffaloEntity> adults = sl.getEntitiesOfClass(
						WaterBuffaloEntity.class,
						getBoundingBox().inflate(14.0),
						other -> other != this && other.isAlive() && !other.isBuffaloBaby()
				);
				if (!adults.isEmpty()) {
					WaterBuffaloEntity parent = adults.get(0);
					if (distanceToSqr(parent) > 16.0) {
						getNavigation().moveTo(parent, 1.12);
					}
				}
			}
			return;
		}
		if (breedCooldown > 0) {
			breedCooldown--;
		}
		if (inLoveTicks > 0) {
			inLoveTicks--;
			if (inLoveTicks % 15 == 0 && level() instanceof ServerLevel sl) {
				sl.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.65, getZ(), 1, 0.45, 0.3, 0.45, 0.01);
			}
			if (inLoveTicks % 12 == 0) {
				tryBreedNearby();
			}
		}

		// Village-summoned Guardian Buffaloes stay near their home village when idle
		if (villageGuardian && homeVillagePos != null && !isVehicle() && getTarget() == null && tickCount % 80 == 0) {
			double distSq = distanceToSqr(homeVillagePos.getX() + 0.5, homeVillagePos.getY(), homeVillagePos.getZ() + 0.5);
			if (distSq > 34.0 * 34.0) {
				getNavigation().moveTo(homeVillagePos.getX() + 0.5, homeVillagePos.getY(), homeVillagePos.getZ() + 0.5, 1.05);
			}
		}
	}

	private void tryBreedNearby() {
		if (!(level() instanceof ServerLevel sl)) return;
		List<WaterBuffaloEntity> partners = sl.getEntitiesOfClass(
				WaterBuffaloEntity.class,
				getBoundingBox().inflate(10.0),
				other -> other != this && other.isAlive() && !other.isBuffaloBaby() && other.inLoveTicks > 0
		);
		if (partners.isEmpty()) return;

		WaterBuffaloEntity mate = partners.get(0);
		if (distanceToSqr(mate) > 14.5) {
			getNavigation().moveTo(mate, 1.18);
			return;
		}

		this.inLoveTicks = 0;
		mate.inLoveTicks = 0;
		this.breedCooldown = BREED_COOLDOWN;
		mate.breedCooldown = BREED_COOLDOWN;

		WaterBuffaloEntity calf = ModRegistry.createEntity(SpiceFeature.WATER_BUFFALO_ENTITY, sl);
		if (calf != null) {
			calf.setGrowthStage(STAGE_CALF_HORNLESS); // Nghé non chưa có sừng!
			calf.setPos((getX() + mate.getX()) * 0.5, (getY() + mate.getY()) * 0.5 + 0.1, (getZ() + mate.getZ()) * 0.5);
			sl.addFreshEntity(calf);
		}
		ExperienceOrb.award(sl, position(), 2 + random.nextInt(4));
		sl.playSound(null, blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 0.65f, 1.1f);
		sl.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.7, getZ(), 10, 0.6, 0.4, 0.6, 0.02);
	}

	//? if >=1.21.6 {
	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("BuffaloStage", getGrowthStage());
		output.putBoolean("BuffaloSaddled", isSaddled());
		output.putInt("BuffaloGrowthTicks", growthTicks);
		output.putInt("BuffaloCooldown", breedCooldown);
		output.putBoolean("BuffaloGuardian", villageGuardian);
		if (homeVillagePos != null) {
			output.putInt("BuffaloHomeX", homeVillagePos.getX());
			output.putInt("BuffaloHomeY", homeVillagePos.getY());
			output.putInt("BuffaloHomeZ", homeVillagePos.getZ());
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		int stage = input.getIntOr("BuffaloStage", STAGE_ADULT);
		this.entityData.set(DATA_GROWTH_STAGE, Math.max(STAGE_CALF_HORNLESS, Math.min(STAGE_ADULT, stage)));
		this.entityData.set(DATA_SADDLED, input.getBooleanOr("BuffaloSaddled", false));
		this.growthTicks = input.getIntOr("BuffaloGrowthTicks", stage < STAGE_ADULT ? STAGE_GROW_TICKS : 0);
		this.breedCooldown = input.getIntOr("BuffaloCooldown", 0);
		this.villageGuardian = input.getBooleanOr("BuffaloGuardian", false);
		if (this.villageGuardian) {
			int hx = input.getIntOr("BuffaloHomeX", Integer.MIN_VALUE);
			if (hx != Integer.MIN_VALUE) {
				this.homeVillagePos = new BlockPos(hx, input.getIntOr("BuffaloHomeY", 64), input.getIntOr("BuffaloHomeZ", 0));
			}
		}
	}
	//?} else {
	/*@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("BuffaloStage", getGrowthStage());
		tag.putBoolean("BuffaloSaddled", isSaddled());
		tag.putInt("BuffaloGrowthTicks", growthTicks);
		tag.putInt("BuffaloCooldown", breedCooldown);
		tag.putBoolean("BuffaloGuardian", villageGuardian);
		if (homeVillagePos != null) {
			tag.putInt("BuffaloHomeX", homeVillagePos.getX());
			tag.putInt("BuffaloHomeY", homeVillagePos.getY());
			tag.putInt("BuffaloHomeZ", homeVillagePos.getZ());
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		int stage = ModRegistry.getInt(tag, "BuffaloStage", STAGE_ADULT);
		this.entityData.set(DATA_GROWTH_STAGE, Math.max(STAGE_CALF_HORNLESS, Math.min(STAGE_ADULT, stage)));
		this.entityData.set(DATA_SADDLED, ModRegistry.getBool(tag, "BuffaloSaddled", false));
		this.growthTicks = ModRegistry.getInt(tag, "BuffaloGrowthTicks", stage < STAGE_ADULT ? STAGE_GROW_TICKS : 0);
		this.breedCooldown = ModRegistry.getInt(tag, "BuffaloCooldown", 0);
		this.villageGuardian = ModRegistry.getBool(tag, "BuffaloGuardian", false);
		if (this.villageGuardian && tag.contains("BuffaloHomeX")) {
			this.homeVillagePos = new BlockPos(
					ModRegistry.getInt(tag, "BuffaloHomeX", 0),
					ModRegistry.getInt(tag, "BuffaloHomeY", 64),
					ModRegistry.getInt(tag, "BuffaloHomeZ", 0)
			);
		}
	}
	*///?}

	@Override
	public float getVoicePitch() {
		int st = getGrowthStage();
		return super.getVoicePitch() * (st == STAGE_CALF_HORNLESS ? 1.48f : (st == STAGE_CALF_HORNED ? 1.20f : 0.98f));
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SOUND_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SOUND_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SOUND_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState block) {
		this.playSound(SOUND_STEP, 0.35f, 0.92f + this.random.nextFloat() * 0.14f);
	}
}
