package com.condoi.vnmod.feature.teaset.entity;

import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}

/**
 * Lightweight invisible seat entity used to let players sit on plastic stools.
 * Automatically removes itself when unoccupied or when the supporting stool is broken.
 */
public class SeatEntity extends Entity {
	public SeatEntity(EntityType<? extends SeatEntity> entityType, Level level) {
		super(entityType, level);
		this.noPhysics = true;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide()) {
			if (this.getPassengers().isEmpty() || !this.level().getBlockState(this.blockPosition()).is(TeaSetFeature.PLASTIC_STOOL_RED)) {
				this.discard();
			}
		}
	}

	//? if >=1.21.2 {
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return false;
	}
	//?} else {
	/*@Override
	public boolean hurt(DamageSource source, float amount) {
		return false;
	}
	*///?}

	//? if >=1.21.6 {
	@Override
	protected void readAdditionalSaveData(ValueInput input) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
	}
	//?} else {
	/*@Override
	protected void readAdditionalSaveData(CompoundTag tag) {
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag tag) {
	}
	*///?}
}
