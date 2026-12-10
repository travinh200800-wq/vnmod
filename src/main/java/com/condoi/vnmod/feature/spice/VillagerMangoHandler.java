package com.condoi.vnmod.feature.spice;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
//? if >=1.21.11 {
import net.minecraft.world.entity.npc.villager.Villager;
//?} else {
/*import net.minecraft.world.entity.npc.Villager;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Manages baby villager mango-stealing behavior directly on the Villager entity:
 * 1) Spotting a player while picking mangoes -> immediately panics and sprints away!
 * 2) 100% pickup guarantee -> after knocking down a mango, always runs over and collects it
 *    (even after the MangoFruitBlock resets or disappears)!
 * 3) Natural raid cooldown (45-75s) so baby villagers don't camp under mango trees all day.
 */
public final class VillagerMangoHandler {
	private static final double PLAYER_SPOT_RADIUS = 10.0;
	private static final int FLEE_DURATION_TICKS = 90;
	private static final int PICKUP_MAX_TICKS = 140;
	private static final int RAID_COOLDOWN_MIN = 300;  // 15s
	private static final int RAID_COOLDOWN_SPAN = 200; // +0..10s

	private static final class MangoState {
		int cooldownTicks = 0;
		int fleeTicks = 0;
		Vec3 fleeFrom = null;
		UUID targetMangoEntityId = null;
		BlockPos dropAnchor = null;
		int pickupTicks = 0;
		boolean activelyPoking = false;
		int pokingTimeout = 0;
	}

	private static final Map<Villager, MangoState> STATES = new WeakHashMap<>();

	private VillagerMangoHandler() {
	}

	public static boolean canStartOrContinuePoking(Villager chibi, ServerLevel level, BlockPos fruitPos) {
		if (!chibi.isAlive() || !chibi.isBaby()) return false;
		MangoState st = STATES.computeIfAbsent(chibi, k -> new MangoState());

		// Baby villagers sneak out to pick mangoes at noon & afternoon (4500..12800)
		//? if >=26.1 {
		long tod = Math.floorMod(level.getOverworldClockTime(), 24000L);
		//?} else {
		/*long tod = Math.floorMod(level.getDayTime(), 24000L);
		*///?}
		if (tod < 4500L || tod > 12800L) {
			return false;
		}

		// Never poke while fleeing, collecting a dropped mango, or on cooldown
		if (st.fleeTicks > 0 || st.pickupTicks > 0 || st.cooldownTicks > 0) {
			return false;
		}

		// If a player spots the baby villager while picking mangoes -> PANIC & RUN AWAY!
		Player spotter = findNearestWatchingPlayer(level, chibi, PLAYER_SPOT_RADIUS);
		if (spotter != null) {
			triggerFlee(chibi, level, st, spotter);
			return false;
		}

		st.activelyPoking = true;
		st.pokingTimeout = 30;
		return true;
	}

	public static void onMangoDropped(Villager chibi, ServerLevel level, BlockPos fruitPos, ItemEntity droppedEntity) {
		MangoState st = STATES.computeIfAbsent(chibi, k -> new MangoState());
		st.activelyPoking = false;
		st.pokingTimeout = 0;
		st.targetMangoEntityId = droppedEntity != null ? droppedEntity.getUUID() : null;
		st.dropAnchor = fruitPos.immutable();
		st.pickupTicks = PICKUP_MAX_TICKS;
		// Set cooldown right away so after collecting this mango, the kid goes off to play!
		st.cooldownTicks = RAID_COOLDOWN_MIN + chibi.getRandom().nextInt(RAID_COOLDOWN_SPAN);
	}

	public static void clearState(Villager villager) {
		STATES.remove(villager);
	}

	public static void tickVillager(Villager villager, ServerLevel level) {
		if (!villager.isAlive() || !villager.isBaby()) {
			return;
		}
		MangoState st = STATES.get(villager);
		if (st == null) {
			return;
		}

		if (st.cooldownTicks > 0) {
			st.cooldownTicks--;
		}
		if (st.pokingTimeout > 0) {
			st.pokingTimeout--;
			if (st.pokingTimeout == 0) {
				st.activelyPoking = false;
			}
		}

		// 1. PRIORITY: 100% Pickup of knocked-down mango!
		if (st.pickupTicks > 0) {
			st.pickupTicks--;
			ItemEntity target = findDroppedMango(level, villager, st);
			if (target == null || !target.isAlive()) {
				st.pickupTicks = 0;
				st.targetMangoEntityId = null;
				st.dropAnchor = null;
			} else {
				double distSq = villager.distanceToSqr(target);
				// Collect immediately when close OR force-collect near end of window for 100% pickup guarantee
				if (distSq <= 5.5 || st.pickupTicks <= 20) {
					collectMango(villager, level, target);
					st.pickupTicks = 0;
					st.targetMangoEntityId = null;
					st.dropAnchor = null;
					// After grabbing the loot, check if a player caught them -> sprint away with the mango!
					Player spotter = findNearestWatchingPlayer(level, villager, PLAYER_SPOT_RADIUS);
					if (spotter != null) {
						triggerFlee(villager, level, st, spotter);
					}
					return;
				}
				if ((level.getGameTime() & 3L) == 0L) {
					villager.getNavigation().moveTo(target.getX(), target.getY(), target.getZ(), 0.92);
					villager.getLookControl().setLookAt(target.getX(), target.getY() + 0.2, target.getZ(), 45.0f, 60.0f);
				}
				return;
			}
		}

		// 2. If actively poking and a player walks near -> FLEE!
		if (st.activelyPoking && (level.getGameTime() & 3L) == 0L) {
			Player spotter = findNearestWatchingPlayer(level, villager, PLAYER_SPOT_RADIUS);
			if (spotter != null) {
				triggerFlee(villager, level, st, spotter);
			}
		}

		// 3. Active flee sprint away from player
		if (st.fleeTicks > 0) {
			st.fleeTicks--;
			if (st.fleeFrom != null && (level.getGameTime() % 10L) == 0L) {
				Vec3 away = villager.position().subtract(st.fleeFrom);
				double horizLen = Math.hypot(away.x, away.z);
				double dx = horizLen > 0.01 ? away.x / horizLen : 1.0;
				double dz = horizLen > 0.01 ? away.z / horizLen : 0.0;
				double destX = villager.getX() + dx * 12.0;
				double destZ = villager.getZ() + dz * 12.0;
				villager.getNavigation().moveTo(destX, villager.getY(), destZ, 1.05);
			}
			if (st.fleeTicks == 0) {
				st.fleeFrom = null;
			}
		}
	}

	private static void triggerFlee(Villager chibi, ServerLevel level, MangoState st, Player spotter) {
		st.activelyPoking = false;
		st.pokingTimeout = 0;
		st.fleeTicks = FLEE_DURATION_TICKS;
		st.fleeFrom = spotter.position();
		st.cooldownTicks = Math.max(st.cooldownTicks, RAID_COOLDOWN_MIN + chibi.getRandom().nextInt(RAID_COOLDOWN_SPAN));

		// Put away the mango picker pole while running!
		if (chibi.getMainHandItem().is(SpiceFeature.MANGO_PICKER)) {
			chibi.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		}

		Vec3 away = chibi.position().subtract(spotter.position());
		double horizLen = Math.hypot(away.x, away.z);
		double dx = horizLen > 0.01 ? away.x / horizLen : 1.0;
		double dz = horizLen > 0.01 ? away.z / horizLen : 0.0;
		chibi.getNavigation().moveTo(chibi.getX() + dx * 14.0, chibi.getY(), chibi.getZ() + dz * 14.0, 1.08);
		level.playSound(null, chibi.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 0.85f, 1.55f);
		level.sendParticles(ParticleTypes.SPLASH, chibi.getX(), chibi.getY() + 1.0, chibi.getZ(), 8, 0.25, 0.25, 0.25, 0.05);
	}

	private static Player findNearestWatchingPlayer(ServerLevel level, Villager chibi, double radius) {
		AABB box = chibi.getBoundingBox().inflate(radius, 6.0, radius);
		List<Player> players = level.getEntitiesOfClass(Player.class, box,
				p -> p.isAlive() && !p.isSpectator() && !p.isShiftKeyDown());
		if (players.isEmpty()) return null;
		Player best = null;
		double bestDist = Double.MAX_VALUE;
		for (Player p : players) {
			double d = p.distanceToSqr(chibi);
			if (d < bestDist) {
				bestDist = d;
				best = p;
			}
		}
		return best;
	}

	private static ItemEntity findDroppedMango(ServerLevel level, Villager chibi, MangoState st) {
		if (st.targetMangoEntityId != null && level.getEntity(st.targetMangoEntityId) instanceof ItemEntity ie && ie.isAlive()) {
			return ie;
		}
		BlockPos center = st.dropAnchor != null ? st.dropAnchor : chibi.blockPosition();
		AABB box = new AABB(center).inflate(9.0, 10.0, 9.0);
		List<ItemEntity> mangoes = level.getEntitiesOfClass(ItemEntity.class, box,
				ie -> ie.isAlive() && (ie.getItem().is(SpiceFeature.GREEN_MANGO) || ie.getItem().is(SpiceFeature.RIPE_MANGO)));
		return mangoes.isEmpty() ? null : mangoes.get(0);
	}

	private static void collectMango(Villager chibi, ServerLevel level, ItemEntity target) {
		ItemStack picked = target.getItem().copy();
		target.discard();
		if (chibi.getMainHandItem().is(SpiceFeature.MANGO_PICKER)) {
			chibi.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		}
		chibi.setItemInHand(InteractionHand.OFF_HAND, picked);
		chibi.getInventory().addItem(picked.copy());
		level.playSound(null, chibi.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.85f, 1.35f);
		level.sendParticles(ParticleTypes.HAPPY_VILLAGER, chibi.getX(), chibi.getY() + 1.1, chibi.getZ(), 6, 0.3, 0.2, 0.3, 0.02);
	}
}
