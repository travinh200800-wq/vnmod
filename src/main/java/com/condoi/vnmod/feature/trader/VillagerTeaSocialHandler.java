package com.condoi.vnmod.feature.trader;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.TeaStallRegistry;
import com.condoi.vnmod.feature.teaset.block.PlasticTableBlock;
import com.condoi.vnmod.feature.teaset.block.TeaCartBlock;
import com.condoi.vnmod.feature.teaset.blockentity.AluminumTeapotBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.PlasticTableBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.PlateBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.TeaCartBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.TeaCartBlockEntity.CigaretteSale;
import com.condoi.vnmod.feature.teaset.blockentity.TeaTrayBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.TeaTrayStorage.ServedCup;
import com.condoi.vnmod.feature.teaset.entity.SeatEntity;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import com.condoi.vnmod.feature.teaset.item.TeacupItem;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import com.condoi.vnmod.feature.tobacco.blockentity.TobaccoJarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Coordinates villagers gathering at sidewalk iced-tea stalls (with peak rush in late afternoon & evening):
 * sitting on red plastic stools, waiting briefly, taking or self-pouring a cup from a brewed teapot/tray,
 * optionally smoking a cigarette from the nearest cart chest or rustic tobacco from the nearest jar,
 * and leaving a flat 1 Emerald tip right on the table/stall for the player to collect.
 */
public final class VillagerTeaSocialHandler {
	private enum Phase {
		IDLE,
		WALKING_TO_STOOL,
		WAITING_FOR_TEA,
		DRINKING,
		SMOKING_CIGARETTE,
		SMOKING_PIPE
	}

	private enum DrinkSourceKind {
		NONE,
		TRAY,
		TABLE,
		PLATE,
		POT,
		CART,
		CART_CHEST
	}

	private static final class TeaSession {
		Phase phase = Phase.IDLE;
		BlockPos anchorPos;
		BlockPos stoolPos;
		BlockPos lookPos;
		BlockPos drinkSourcePos;
		DrinkSourceKind drinkSourceKind = DrinkSourceKind.NONE;
		ItemStack activeDrink = ItemStack.EMPTY;
		ItemStack activeSmokeProp = ItemStack.EMPTY;
		boolean returnEmptyCup = false;
		int phaseTicks = 0;
		int waitWarmupTicks = 0;
		int cooldownTicks = 220;
		boolean canPaySmokeTip = false;
		ItemStack savedMainHand = ItemStack.EMPTY;
		boolean holdingProp = false;
	}

	public static boolean isHoldingSocialProp(Villager villager) {
		TeaSession session = SESSIONS.get(villager);
		return session != null && session.phase != Phase.IDLE;
	}

	private static final Map<Villager, TeaSession> SESSIONS = new WeakHashMap<>();
	private static final Map<BlockPos, Long> RESERVED_STOOLS = new ConcurrentHashMap<>();

	private static final double STALL_SEARCH_RADIUS = 48.0;
	private static final double CART_SEARCH_RADIUS = 24.0;
	private static final int STOOL_SCAN_RANGE_XZ = 10;
	private static final int STOOL_SCAN_RANGE_Y = 2;
	private static final double SEAT_Y_OFFSET = 0.42;
	private static final int FLAT_EMERALD_PRICE = 1;

	private VillagerTeaSocialHandler() {
	}

	public static void tickVillager(Villager villager, ServerLevel level) {
		if (!villager.isAlive() || villager.isBaby()) {
			return;
		}

		TeaSession session = SESSIONS.computeIfAbsent(villager, k -> new TeaSession());
		//? if >=26.1 {
		long clockTime = level.getOverworldClockTime();
		//?} else {
		/*long clockTime = level.getDayTime();
		*///?}
		long timeOfDay = Math.floorMod(clockTime, 24000L);
		boolean activeSocialHours = timeOfDay >= 500L && timeOfDay <= 14400L;
		boolean peakEvening = timeOfDay >= 8500L && timeOfDay <= 14400L;

		if (villager.isSleeping()
				|| villager.getTradingPlayer() != null
				|| villager.getLastHurtByMob() != null
				|| !activeSocialHours) {
			if (session.phase != Phase.IDLE) {
				endSession(villager, level, session, 180);
			}
			return;
		}

		switch (session.phase) {
			case IDLE -> tickIdle(villager, level, session, peakEvening);
			case WALKING_TO_STOOL -> tickWalking(villager, level, session);
			case WAITING_FOR_TEA -> tickWaiting(villager, level, session, peakEvening);
			case DRINKING -> tickDrinking(villager, level, session, peakEvening);
			case SMOKING_CIGARETTE, SMOKING_PIPE -> tickSmoking(villager, level, session, peakEvening);
		}
	}

	public static void endSession(Villager villager) {
		TeaSession session = SESSIONS.get(villager);
		if (session != null && session.phase != Phase.IDLE) {
			Level level = villager.level();
			endSession(villager, level instanceof ServerLevel sl ? sl : null, session, 180);
		}
	}

	private static void tickIdle(Villager villager, ServerLevel level, TeaSession session, boolean peakEvening) {
		if (session.cooldownTicks > 0) {
			session.cooldownTicks--;
			return;
		}
		int interval = peakEvening ? 28 : 65;
		if ((villager.getId() + level.getGameTime()) % interval != 0 || !level.hasNearbyAlivePlayer(villager.getX(), villager.getY(), villager.getZ(), 56.0)) {
			return;
		}

		List<BlockPos> anchors = TeaStallRegistry.findNearbyStallAnchors(level, villager.blockPosition(), STALL_SEARCH_RADIUS);
		if (anchors.isEmpty()) {
			session.cooldownTicks = 90;
			return;
		}

		long now = level.getGameTime();
		Iterator<Map.Entry<BlockPos, Long>> it = RESERVED_STOOLS.entrySet().iterator();
		while (it.hasNext()) {
			if (it.next().getValue() < now) {
				it.remove();
			}
		}

		List<BlockPos> sortedAnchors = new ArrayList<>(anchors);
		sortedAnchors.sort((a, b) -> Double.compare(a.distSqr(villager.blockPosition()), b.distSqr(villager.blockPosition())));

		for (BlockPos anchorPos : sortedAnchors) {
			//? if >=26.1 {
			long todNow = Math.floorMod(level.getOverworldClockTime(), 24000L);
			//?} else {
			/*long todNow = Math.floorMod(level.getDayTime(), 24000L);
			*///?}
			boolean isNoon = todNow >= 4500L && todNow < 8500L;
			float chance = peakEvening ? 0.85f : (isNoon ? 0.26f : 0.12f);
			if (villager.getRandom().nextFloat() > chance) {
				continue;
			}

			List<BlockPos> freeStools = findFreeStoolsAround(level, anchorPos, now);
			if (freeStools.isEmpty()) {
				continue;
			}

			BlockPos chosenStool = freeStools.get(villager.getRandom().nextInt(freeStools.size()));
			BlockPos lookTarget = findNearestTableOrCart(level, chosenStool, anchorPos);

			session.phase = Phase.WALKING_TO_STOOL;
			session.anchorPos = anchorPos.immutable();
			session.stoolPos = chosenStool.immutable();
			session.lookPos = lookTarget.immutable();
			session.phaseTicks = 360;
			RESERVED_STOOLS.put(session.stoolPos, now + 400);

			villager.getNavigation().moveTo(
					chosenStool.getX() + 0.5,
					chosenStool.getY(),
					chosenStool.getZ() + 0.5,
					0.58
			);
			return;
		}

		session.cooldownTicks = peakEvening ? 35 : 80;
	}

	private static void tickWalking(Villager villager, ServerLevel level, TeaSession session) {
		session.phaseTicks--;
		if (session.phaseTicks <= 0
				|| session.stoolPos == null
				|| !level.getBlockState(session.stoolPos).is(TeaSetFeature.PLASTIC_STOOL_RED)
				|| !isStoolUnoccupied(level, session.stoolPos)) {
			endSession(villager, level, session, 140);
			return;
		}

		if (villager.blockPosition().distSqr(session.stoolPos) <= 2.75) {
			SeatEntity seat = ModRegistry.createEntity(TeaSetFeature.SEAT_ENTITY, level);
			if (seat == null) {
				endSession(villager, level, session, 140);
				return;
			}
			seat.setPos(
					session.stoolPos.getX() + 0.5,
					session.stoolPos.getY() + SEAT_Y_OFFSET,
					session.stoolPos.getZ() + 0.5
			);
			level.addFreshEntity(seat);
			villager.getNavigation().stop();
			com.condoi.vnmod.core.ModRegistry.startRiding(villager, seat);
			RESERVED_STOOLS.remove(session.stoolPos);

			session.phase = Phase.WAITING_FOR_TEA;
			session.phaseTicks = 160;
			session.waitWarmupTicks = 40 + villager.getRandom().nextInt(30); // settle 2-3.5s
			faceTarget(villager, session.lookPos);
			return;
		}

		if (session.phaseTicks % 20 == 0 || villager.getNavigation().isDone()) {
			villager.getNavigation().moveTo(
					session.stoolPos.getX() + 0.5,
					session.stoolPos.getY(),
					session.stoolPos.getZ() + 0.5,
					0.58
			);
		}
	}

	private static void tickWaiting(Villager villager, ServerLevel level, TeaSession session, boolean peakEvening) {
		if (!isStillSeatedProperly(villager, level, session)) {
			endSession(villager, level, session, 180);
			return;
		}

		faceTarget(villager, session.lookPos);
		if (session.waitWarmupTicks > 0) {
			session.waitWarmupTicks--;
		}

		if (session.waitWarmupTicks == 0 && session.phaseTicks % 20 == 0) {
			if (tryServeFromStall(level, session)) {
				session.savedMainHand = villager.getMainHandItem().copy();
				villager.setItemSlot(EquipmentSlot.MAINHAND, session.activeDrink.copy());
				session.holdingProp = true;
				session.phase = Phase.DRINKING;
				session.phaseTicks = 150 + villager.getRandom().nextInt(70);
				level.playSound(null, villager.blockPosition(), SoundEvents.ITEM_PICKUP,
						SoundSource.NEUTRAL, 0.45f, 1.15f);
				return;
			}
		}

		session.phaseTicks--;
		if (session.phaseTicks <= 0) {
			if (tryStartSmoking(villager, level, session)) {
				return;
			}
			endSession(villager, level, session, nextCooldown(villager, peakEvening));
		}
	}

	private static void tickDrinking(Villager villager, ServerLevel level, TeaSession session, boolean peakEvening) {
		if (!isStillSeatedProperly(villager, level, session)) {
			endSession(villager, level, session, 200);
			return;
		}

		faceTarget(villager, session.lookPos);
		ensureHeldProp(villager, session.activeDrink);

		if (session.phaseTicks % 60 == 0) {
			level.playSound(null, villager.blockPosition(), SoundEvents.GENERIC_DRINK.value(),
					SoundSource.NEUTRAL, 0.25f, 0.95f + villager.getRandom().nextFloat() * 0.15f);
			level.sendParticles(ParticleTypes.CLOUD,
					villager.getX(), villager.getY() + 1.18, villager.getZ(),
					1, 0.08, 0.04, 0.08, 0.005);
		}

		session.phaseTicks--;
		if (session.phaseTicks <= 0) {
			if (session.returnEmptyCup) {
				returnEmptyCupToSource(level, session);
			}
			session.activeDrink = ItemStack.EMPTY;
			session.returnEmptyCup = false;

			// Optionally snack on roasted sunflower seeds (still flat 1 Emerald per customer session)
			consumeNearbySunflowerSeed(level, session.stoolPos, session.anchorPos);

			// Drop flat 1 Emerald directly onto the table/stall where the villager sat!
			BlockPos tipSpot = session.lookPos != null ? session.lookPos : session.stoolPos;
			dropFlatEmeraldTip(level, villager, tipSpot);

			restoreHeldProp(villager, session);

			float smokeChance = peakEvening ? 0.72f : 0.50f;
			if (villager.getRandom().nextFloat() < smokeChance && tryStartSmoking(villager, level, session)) {
				return;
			}

			endSession(villager, level, session, nextCooldown(villager, peakEvening));
		}
	}

	private static void tickSmoking(Villager villager, ServerLevel level, TeaSession session, boolean peakEvening) {
		if (!isStillSeatedProperly(villager, level, session)) {
			endSession(villager, level, session, 200);
			return;
		}

		faceTarget(villager, session.lookPos);
		ensureHeldProp(villager, session.activeSmokeProp);

		if (session.phaseTicks % 24 == 0) {
			if (session.phase == Phase.SMOKING_PIPE) {
				level.playSound(null, villager.blockPosition(), SoundEvents.BUBBLE_COLUMN_BUBBLE_POP,
						SoundSource.NEUTRAL, 0.35f, 1.25f);
				level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
						villager.getX(), villager.getY() + 1.55, villager.getZ(),
						3, 0.12, 0.1, 0.12, 0.02);
			} else {
				level.playSound(null, villager.blockPosition(), SoundEvents.CAMPFIRE_CRACKLE,
						SoundSource.NEUTRAL, 0.25f, 1.3f);
				level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
						villager.getX(), villager.getY() + 1.52, villager.getZ(),
						1, 0.06, 0.05, 0.06, 0.015);
				level.sendParticles(ParticleTypes.SMOKE,
						villager.getX(), villager.getY() + 1.5, villager.getZ(),
						2, 0.05, 0.05, 0.05, 0.01);
			}
		}

		session.phaseTicks--;
		if (session.phaseTicks <= 0) {
			if (session.canPaySmokeTip) {
				BlockPos tipSpot = session.lookPos != null ? session.lookPos : session.stoolPos;
				dropFlatEmeraldTip(level, villager, tipSpot);
			}
			endSession(villager, level, session, nextCooldown(villager, peakEvening));
		}
	}

	private static void dropFlatEmeraldTip(ServerLevel level, Villager villager, BlockPos tipSpot) {
		double dropX = tipSpot.getX() + 0.5 + (villager.getRandom().nextDouble() - 0.5) * 0.3;
		double dropY = tipSpot.getY() + 1.08;
		double dropZ = tipSpot.getZ() + 0.5 + (villager.getRandom().nextDouble() - 0.5) * 0.3;

		ItemEntity emerald = new ItemEntity(level, dropX, dropY, dropZ, new ItemStack(Items.EMERALD, FLAT_EMERALD_PRICE));
		emerald.setDeltaMovement(0.0, 0.12, 0.0);
		emerald.setDefaultPickUpDelay();
		level.addFreshEntity(emerald);

		level.playSound(null, tipSpot, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.5f, 1.25f);
		level.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 0.5f, 1.0f);
		level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
				dropX, dropY + 0.2, dropZ, 4, 0.2, 0.15, 0.2, 0.02);

		BlockPos cartPos = TeaStallRegistry.findNearestPlayerCart(level, tipSpot, CART_SEARCH_RADIUS);
		if (cartPos != null && level.getBlockEntity(cartPos) instanceof TeaCartBlockEntity cart) {
			cart.recordSaleStats(FLAT_EMERALD_PRICE, 1);
		}
	}

	private static boolean tryServeFromStall(ServerLevel level, TeaSession session) {
		BlockPos stoolPos = session.stoolPos;
		if (stoolPos == null) {
			return false;
		}

		// Build strictly local candidates around this villager's seat & the table they sit at
		// so a villager at an empty table never steals tea from another table across the shop.
		Set<BlockPos> localSpots = new LinkedHashSet<>();
		if (session.lookPos != null) {
			localSpots.add(session.lookPos.immutable());
			BlockState lookState = level.getBlockState(session.lookPos);
			if (lookState.is(TeaSetFeature.PLASTIC_TABLE_RED)) {
				localSpots.add(PlasticTableBlock.getOtherHalfPos(session.lookPos, lookState).immutable());
			}
		}
		for (BlockPos pos : BlockPos.betweenClosed(stoolPos.offset(-2, -1, -2), stoolPos.offset(2, 1, 2))) {
			localSpots.add(pos.immutable());
			BlockState posState = level.getBlockState(pos);
			if (posState.is(TeaSetFeature.PLASTIC_TABLE_RED)) {
				localSpots.add(PlasticTableBlock.getOtherHalfPos(pos, posState).immutable());
			}
		}

		// 1. Local Tea Trays
		for (BlockPos pos : localSpots) {
			if (level.getBlockEntity(pos) instanceof TeaTrayBlockEntity tray) {
				ServedCup served = tray.tryServeCustomerCup();
				if (served != null) {
					session.drinkSourcePos = pos.immutable();
					session.drinkSourceKind = DrinkSourceKind.TRAY;
					session.activeDrink = served.drinkStack();
					session.returnEmptyCup = served.vacatesSlot();
					return true;
				}
			}
		}

		// 2. Local Plastic Table halves (tray, direct cups/glasses, or direct teapot)
		for (BlockPos pos : localSpots) {
			if (level.getBlockEntity(pos) instanceof PlasticTableBlockEntity table) {
				ServedCup served = table.tryServeCustomerCup();
				if (served != null) {
					session.drinkSourcePos = pos.immutable();
					session.drinkSourceKind = DrinkSourceKind.TABLE;
					session.activeDrink = served.drinkStack();
					session.returnEmptyCup = served.vacatesSlot();
					return true;
				}
			}
		}

		// 3. Local Plates holding a drinkable glass
		for (BlockPos pos : localSpots) {
			if (level.getBlockEntity(pos) instanceof PlateBlockEntity plate) {
				ItemStack filled = plate.tryTakeDrinkableGlass();
				if (!filled.isEmpty()) {
					session.drinkSourcePos = pos.immutable();
					session.drinkSourceKind = DrinkSourceKind.PLATE;
					session.activeDrink = filled;
					session.returnEmptyCup = true;
					return true;
				}
			}
		}

		// 4. Standalone brewed Aluminum Teapot sitting directly by this seat/counter
		for (BlockPos pos : localSpots) {
			if (level.getBlockEntity(pos) instanceof AluminumTeapotBlockEntity pot && pot.getServings() > 0) {
				pot.setServings(pot.getServings() - 1);
				session.drinkSourcePos = pos.immutable();
				session.drinkSourceKind = DrinkSourceKind.POT;
				session.activeDrink = TeacupItem.createFilledCup();
				session.returnEmptyCup = false;
				return true;
			}
		}

		// 5. Tea Cart showcase or chest — ONLY when this stool is actually seated right by the cart (<= 4 blocks)
		for (BlockPos pos : BlockPos.betweenClosed(stoolPos.offset(-3, -1, -3), stoolPos.offset(3, 1, 3))) {
			BlockState state = level.getBlockState(pos);
			if (!state.is(TeaSetFeature.TEA_CART)) {
				continue;
			}
			BlockPos cartMainPos = TeaCartBlock.getMainPos(pos, state);
			if (!(level.getBlockEntity(cartMainPos) instanceof TeaCartBlockEntity cart)) {
				continue;
			}
			ServedCup served = cart.tryServeCustomerCup();
			if (served != null) {
				session.drinkSourcePos = cartMainPos.immutable();
				session.drinkSourceKind = DrinkSourceKind.CART;
				session.activeDrink = served.drinkStack();
				session.returnEmptyCup = served.vacatesSlot();
				return true;
			}
			ItemStack prepared = cart.drawPreparedDrinkFromChest();
			if (!prepared.isEmpty()) {
				session.drinkSourcePos = cartMainPos.immutable();
				session.drinkSourceKind = DrinkSourceKind.CART_CHEST;
				session.activeDrink = prepared;
				session.returnEmptyCup = true;
				return true;
			}
		}

		return false;
	}

	private static void returnEmptyCupToSource(ServerLevel level, TeaSession session) {
		if (level == null || session.activeDrink.isEmpty() || session.drinkSourcePos == null) {
			return;
		}
		// Keep leftover ice (3-use lifecycle) when returning a finished GlassCup!
		ItemStack emptyCup = session.activeDrink.is(TeaSetFeature.GLASS_CUP.asItem())
				? GlassCupItem.createAfterDrink(session.activeDrink)
				: new ItemStack(TeaSetFeature.TEACUP);

		switch (session.drinkSourceKind) {
			case TRAY -> {
				if (level.getBlockEntity(session.drinkSourcePos) instanceof TeaTrayBlockEntity tray) {
					tray.tryReturnEmptyCup(emptyCup);
				}
			}
			case TABLE -> {
				if (level.getBlockEntity(session.drinkSourcePos) instanceof PlasticTableBlockEntity table) {
					table.tryReturnEmptyCup(emptyCup);
				}
			}
			case PLATE -> {
				if (level.getBlockEntity(session.drinkSourcePos) instanceof PlateBlockEntity plate) {
					plate.tryPlaceGlassCup(emptyCup, false);
				}
			}
			case CART -> {
				if (level.getBlockEntity(session.drinkSourcePos) instanceof TeaCartBlockEntity cart) {
					cart.tryReturnEmptyCup(emptyCup);
				}
			}
			case CART_CHEST -> {
				if (level.getBlockEntity(session.drinkSourcePos) instanceof TeaCartBlockEntity cart) {
					if (!cart.tryReturnEmptyCup(emptyCup)) {
						cart.returnEmptyCupToChest(emptyCup);
					}
				}
			}
			case POT, NONE -> {
			}
		}
	}

	private static boolean tryStartSmoking(Villager villager, ServerLevel level, TeaSession session) {
		boolean preferPipe = villager.getRandom().nextBoolean();
		if (preferPipe && tryStartPipeFromNearestJar(villager, level, session)) {
			return true;
		}
		if (tryStartCigaretteFromNearestChest(villager, level, session)) {
			return true;
		}
		return !preferPipe && tryStartPipeFromNearestJar(villager, level, session);
	}

	private static boolean tryStartPipeFromNearestJar(Villager villager, ServerLevel level, TeaSession session) {
		BlockPos origin = villager.blockPosition();
		BlockPos nearestJarPos = null;
		double bestDist = Double.MAX_VALUE;
		boolean jarOnTable = false;

		for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-5, -1, -5), origin.offset(5, 2, 5))) {
			var be = level.getBlockEntity(pos);
			if (be instanceof TobaccoJarBlockEntity jar && !jar.isEmpty()) {
				double d = pos.distSqr(origin);
				if (d < bestDist) {
					bestDist = d;
					nearestJarPos = pos.immutable();
					jarOnTable = false;
				}
			} else if (be instanceof PlasticTableBlockEntity table
					&& table.getPropStack().is(TobaccoFeature.TOBACCO_JAR)) {
				double d = pos.distSqr(origin);
				if (d < bestDist) {
					bestDist = d;
					nearestJarPos = pos.immutable();
					jarOnTable = true;
				}
			}
		}

		boolean consumed = false;
		BlockPos smokeSourcePos = nearestJarPos;
		if (nearestJarPos != null) {
			if (jarOnTable && level.getBlockEntity(nearestJarPos) instanceof PlasticTableBlockEntity table) {
				consumed = table.tryConsumeTobaccoFromJarProp();
			} else if (!jarOnTable && level.getBlockEntity(nearestJarPos) instanceof TobaccoJarBlockEntity jar) {
				consumed = jar.tryConsumeOne();
			}
		}

		if (!consumed) {
			for (BlockPos cartPos : TeaStallRegistry.findNearbyCarts(level, origin, CART_SEARCH_RADIUS)) {
				if (level.getBlockEntity(cartPos) instanceof TeaCartBlockEntity cart
						&& cart.drawRusticTobaccoFromChest()) {
					consumed = true;
					smokeSourcePos = cartPos;
					break;
				}
			}
		}
		if (!consumed || smokeSourcePos == null) {
			return false;
		}

		beginSmoking(villager, level, session, new ItemStack(TobaccoFeature.BAMBOO_PIPE),
				Phase.SMOKING_PIPE, smokeSourcePos, 1.0f);
		return true;
	}

	private static boolean tryStartCigaretteFromNearestChest(Villager villager, ServerLevel level, TeaSession session) {
		for (BlockPos cartPos : TeaStallRegistry.findNearbyCarts(level, villager.blockPosition(), CART_SEARCH_RADIUS)) {
			if (level.getBlockEntity(cartPos) instanceof TeaCartBlockEntity cart) {
				CigaretteSale sale = cart.drawCigaretteFromChest();
				if (sale != null) {
					beginSmoking(villager, level, session, sale.cigaretteStack(),
							Phase.SMOKING_CIGARETTE, cartPos, 1.15f);
					return true;
				}
			}
		}
		return false;
	}

	private static void beginSmoking(
			Villager villager,
			ServerLevel level,
			TeaSession session,
			ItemStack propStack,
			Phase smokePhase,
			BlockPos sourcePos,
			float pitch
	) {
		session.savedMainHand = villager.getMainHandItem().copy();
		session.activeSmokeProp = propStack.copy();
		villager.setItemSlot(EquipmentSlot.MAINHAND, session.activeSmokeProp.copy());
		session.holdingProp = true;
		session.canPaySmokeTip = true;
		session.phase = smokePhase;
		session.phaseTicks = 120;
		level.playSound(null, sourcePos, SoundEvents.BUNDLE_REMOVE_ONE, SoundSource.BLOCKS, 0.5f, pitch);
	}

	private static void ensureHeldProp(Villager villager, ItemStack expected) {
		if (!expected.isEmpty() && !ItemStack.isSameItemSameComponents(villager.getMainHandItem(), expected)) {
			villager.setItemSlot(EquipmentSlot.MAINHAND, expected.copy());
		}
	}

	private static boolean consumeNearbySunflowerSeed(ServerLevel level, BlockPos stoolPos, BlockPos anchorPos) {
		for (BlockPos pos : BlockPos.betweenClosed(stoolPos.offset(-3, -1, -3), stoolPos.offset(3, 1, 3))) {
			var be = level.getBlockEntity(pos);
			if (be instanceof PlateBlockEntity plate && plate.tryEatOne()) {
				return true;
			}
			if (be instanceof PlasticTableBlockEntity table && table.tryEatOnePlateSeed()) {
				return true;
			}
		}
		if (anchorPos != null) {
			for (BlockPos pos : BlockPos.betweenClosed(anchorPos.offset(-3, -1, -3), anchorPos.offset(3, 1, 3))) {
				var be = level.getBlockEntity(pos);
				if (be instanceof PlateBlockEntity plate && plate.tryEatOne()) {
					return true;
				}
				if (be instanceof PlasticTableBlockEntity table && table.tryEatOnePlateSeed()) {
					return true;
				}
			}
		}
		return false;
	}

	private static boolean isStillSeatedProperly(Villager villager, ServerLevel level, TeaSession session) {
		return villager.isPassenger()
				&& villager.getVehicle() instanceof SeatEntity
				&& session.stoolPos != null
				&& level.getBlockState(session.stoolPos).is(TeaSetFeature.PLASTIC_STOOL_RED);
	}

	private static void restoreHeldProp(Villager villager, TeaSession session) {
		if (session.holdingProp) {
			villager.setItemSlot(EquipmentSlot.MAINHAND, session.savedMainHand);
			session.savedMainHand = ItemStack.EMPTY;
			session.holdingProp = false;
		}
	}

	private static void endSession(Villager villager, ServerLevel level, TeaSession session, int nextCooldown) {
		if (session.stoolPos != null) {
			RESERVED_STOOLS.remove(session.stoolPos);
		}
		if (!session.activeDrink.isEmpty()) {
			if (session.returnEmptyCup) {
				returnEmptyCupToSource(level, session);
			}
			session.activeDrink = ItemStack.EMPTY;
		}
		restoreHeldProp(villager, session);
		if (villager.getVehicle() instanceof SeatEntity seat) {
			villager.stopRiding();
			seat.discard();
		}
		villager.getNavigation().stop();
		session.phase = Phase.IDLE;
		session.anchorPos = null;
		session.stoolPos = null;
		session.lookPos = null;
		session.drinkSourcePos = null;
		session.drinkSourceKind = DrinkSourceKind.NONE;
		session.activeSmokeProp = ItemStack.EMPTY;
		session.returnEmptyCup = false;
		session.phaseTicks = 0;
		session.waitWarmupTicks = 0;
		session.canPaySmokeTip = false;
		session.cooldownTicks = nextCooldown;
	}

	private static int nextCooldown(Villager villager, boolean peakEvening) {
		return peakEvening
				? (120 + villager.getRandom().nextInt(150))
				: (500 + villager.getRandom().nextInt(500));
	}

	private static List<BlockPos> findFreeStoolsAround(ServerLevel level, BlockPos center, long now) {
		List<BlockPos> stools = new ArrayList<>();
		for (BlockPos candidate : BlockPos.betweenClosed(
				center.offset(-STOOL_SCAN_RANGE_XZ, -STOOL_SCAN_RANGE_Y, -STOOL_SCAN_RANGE_XZ),
				center.offset(STOOL_SCAN_RANGE_XZ, STOOL_SCAN_RANGE_Y, STOOL_SCAN_RANGE_XZ))) {
			if (!level.getBlockState(candidate).is(TeaSetFeature.PLASTIC_STOOL_RED)) {
				continue;
			}
			BlockPos immutable = candidate.immutable();
			Long reservedUntil = RESERVED_STOOLS.get(immutable);
			if (reservedUntil != null && reservedUntil >= now) {
				continue;
			}
			if (isStoolUnoccupied(level, immutable)
					&& level.getBlockState(immutable.above()).getCollisionShape(level, immutable.above()).isEmpty()) {
				stools.add(immutable);
			}
		}
		return stools;
	}

	private static boolean isStoolUnoccupied(ServerLevel level, BlockPos stoolPos) {
		return level.getEntitiesOfClass(SeatEntity.class, new AABB(stoolPos)).isEmpty();
	}

	private static BlockPos findNearestTableOrCart(ServerLevel level, BlockPos stoolPos, BlockPos fallbackPos) {
		BlockPos best = fallbackPos;
		double bestDist = stoolPos.distSqr(fallbackPos);
		for (BlockPos pos : BlockPos.betweenClosed(stoolPos.offset(-2, -1, -2), stoolPos.offset(2, 1, 2))) {
			BlockState state = level.getBlockState(pos);
			if (state.is(TeaSetFeature.PLASTIC_TABLE_RED)
					|| state.is(TeaSetFeature.TEA_TRAY)
					|| state.is(TeaSetFeature.TEA_CART)) {
				double d = stoolPos.distSqr(pos);
				if (d < bestDist) {
					bestDist = d;
					best = pos.immutable();
				}
			}
		}
		return best;
	}

	private static void faceTarget(Villager villager, BlockPos target) {
		if (target != null) {
			villager.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 0.6, target.getZ() + 0.5);
		}
	}
}
