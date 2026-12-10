package com.condoi.vnmod.feature.trader;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.entity.WaterBuffaloEntity;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Villager Water Buffalo Guardian summoning — mirrors vanilla Iron Golem summoning rules:
 * - Villager must be an adult who slept within the last 24,000 ticks (1 MC day).
 * - Panic / Raid trigger: 3+ villagers within 10 blocks when threatened by Raiders/Monsters or hurt.
 * - Calm Gossip trigger: 5+ villagers gathered within 10 blocks.
 * - 600-tick (30s) detection cooldown shared across nearby villagers, max 1 guardian within 16 blocks (2 within 32).
 */
public final class VillagerBuffaloSummonHandler {
	private static final long DETECT_COOLDOWN_TICKS = 600L;
	private static final long MAX_TICKS_SINCE_SLEEP = 24000L;
	private static final int PANIC_MIN_VILLAGERS = 3;
	private static final int GOSSIP_MIN_VILLAGERS = 5;

	private static final Map<Villager, Long> LAST_DETECT_TICK = new WeakHashMap<>();

	private VillagerBuffaloSummonHandler() {
	}

	public static void tickVillager(Villager villager, ServerLevel level) {
		if (villager == null || !villager.isAlive() || villager.isBaby() || SpiceFeature.WATER_BUFFALO_ENTITY == null) {
			return;
		}
		// Check once per second (20 ticks) staggered per entity ID for near-zero CPU overhead
		if (((villager.tickCount + villager.getId()) % 20) != 0) {
			return;
		}

		long gameTime = level.getGameTime();
		Long lastDetect = LAST_DETECT_TICK.get(villager);
		if (lastDetect != null && (gameTime - lastDetect) < DETECT_COOLDOWN_TICKS) {
			return;
		}

		// Vanilla Iron Golem prerequisite: villager has slept within the last day (24,000 ticks)
		Optional<Long> lastSlept = villager.getBrain().getMemory(MemoryModuleType.LAST_SLEPT);
		if (lastSlept.isEmpty() || (gameTime - lastSlept.get()) > MAX_TICKS_SINCE_SLEEP) {
			return;
		}

		// Check if an adult Water Buffalo is already protecting this immediate area (16 blocks)
		List<WaterBuffaloEntity> nearBuffaloes = level.getEntitiesOfClass(
				WaterBuffaloEntity.class,
				villager.getBoundingBox().inflate(16.0),
				b -> b.isAlive() && !b.isBuffaloBaby()
		);
		if (!nearBuffaloes.isEmpty()) {
			LAST_DETECT_TICK.put(villager, gameTime);
			return;
		}

		// Determine if villager is panicking (threatened by Raiders/Monsters or recently hurt)
		boolean panicking = isPanicking(villager, level);
		int requiredVillagers = panicking ? PANIC_MIN_VILLAGERS : GOSSIP_MIN_VILLAGERS;

		// Count eligible nearby villagers within 10 blocks (matching vanilla spawnGolemIfNeeded)
		List<Villager> nearbyVillagers = level.getEntitiesOfClass(
				Villager.class,
				villager.getBoundingBox().inflate(10.0),
				v -> v.isAlive() && !v.isBaby() && hasSleptRecently(v, gameTime) && !isOnCooldown(v, gameTime)
		);
		if (nearbyVillagers.size() < requiredVillagers) {
			return;
		}

		// Cap village guardian population to max 2 adult buffaloes within 32 blocks
		List<WaterBuffaloEntity> villageBuffaloes = level.getEntitiesOfClass(
				WaterBuffaloEntity.class,
				villager.getBoundingBox().inflate(32.0),
				b -> b.isAlive() && !b.isBuffaloBaby()
		);
		if (villageBuffaloes.size() >= 2) {
			for (Villager v : nearbyVillagers) {
				LAST_DETECT_TICK.put(v, gameTime);
			}
			return;
		}

		// Find a safe walkable spawn spot within ±8 XZ, ±6 Y (same range as vanilla Iron Golem spawn)
		BlockPos spawnPos = findSafeSpawnPos(level, villager.blockPosition(), level.getRandom());
		if (spawnPos == null) {
			return;
		}

		WaterBuffaloEntity buffalo = ModRegistry.createEntity(SpiceFeature.WATER_BUFFALO_ENTITY, level);
		if (buffalo == null) {
			return;
		}
		buffalo.setGrowthStage(WaterBuffaloEntity.STAGE_ADULT);
		buffalo.setVillageGuardian(true, villager.blockPosition());
		buffalo.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
		buffalo.setYRot(level.getRandom().nextFloat() * 360.0f);
		level.addFreshEntity(buffalo);

		// Visual & sound cue when summoned
		level.playSound(null, spawnPos, WaterBuffaloEntity.SOUND_AMBIENT, SoundSource.NEUTRAL, 1.1f, 0.92f);
		level.sendParticles(ParticleTypes.POOF, spawnPos.getX() + 0.5, spawnPos.getY() + 1.1, spawnPos.getZ() + 0.5, 14, 0.7, 0.6, 0.7, 0.04);
		level.sendParticles(ParticleTypes.HAPPY_VILLAGER, spawnPos.getX() + 0.5, spawnPos.getY() + 1.5, spawnPos.getZ() + 0.5, 8, 0.6, 0.4, 0.6, 0.02);

		// Mark all nearby villagers on 600-tick cooldown (mirrors vanilla alertAllVillagers)
		for (Villager v : nearbyVillagers) {
			LAST_DETECT_TICK.put(v, gameTime);
		}
		LAST_DETECT_TICK.put(villager, gameTime);
	}

	public static void cleanup(Villager villager) {
		if (villager != null) {
			LAST_DETECT_TICK.remove(villager);
		}
	}

	private static boolean hasSleptRecently(Villager v, long gameTime) {
		Optional<Long> slept = v.getBrain().getMemory(MemoryModuleType.LAST_SLEPT);
		return slept.isPresent() && (gameTime - slept.get()) <= MAX_TICKS_SINCE_SLEEP;
	}

	private static boolean isOnCooldown(Villager v, long gameTime) {
		Long last = LAST_DETECT_TICK.get(v);
		return last != null && (gameTime - last) < DETECT_COOLDOWN_TICKS;
	}

	private static boolean isPanicking(Villager villager, ServerLevel level) {
		if (villager.getLastHurtByMob() != null && (villager.tickCount - villager.getLastHurtByMobTimestamp()) < 200) {
			return true;
		}
		if (villager.getBrain().hasMemoryValue(MemoryModuleType.HURT_BY)
				|| villager.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE)) {
			return true;
		}
		// Direct check for nearby Raiders (Pillagers/Vindicators/Ravagers/Evokers) or hostile Monsters within 12 blocks
		List<Raider> raiders = level.getEntitiesOfClass(Raider.class, villager.getBoundingBox().inflate(12.0), Raider::isAlive);
		if (!raiders.isEmpty()) {
			return true;
		}
		List<Monster> monsters = level.getEntitiesOfClass(Monster.class, villager.getBoundingBox().inflate(10.0), Monster::isAlive);
		return !monsters.isEmpty();
	}

	private static BlockPos findSafeSpawnPos(ServerLevel level, BlockPos center, RandomSource random) {
		for (int attempt = 0; attempt < 12; attempt++) {
			int dx = random.nextInt(17) - 8;
			int dz = random.nextInt(17) - 8;
			for (int dy = 6; dy >= -6; dy--) {
				BlockPos pos = center.offset(dx, dy, dz);
				BlockPos below = pos.below();
				BlockState belowState = level.getBlockState(below);
				if (belowState.isAir() || belowState.getCollisionShape(level, below).isEmpty() || belowState.getFluidState().isSource()) {
					continue;
				}
				if (level.getBlockState(pos).isAir()
						&& level.getBlockState(pos.above()).isAir()
						&& level.getBlockState(pos.above(2)).isAir()) {
					return pos;
				}
			}
		}
		return null;
	}
}
