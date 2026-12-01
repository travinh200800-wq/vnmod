//? if forge && >=26.3 {
/*package com.condoi.vnmod.platform;

import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;

import java.util.function.Predicate;

public final class ForgeClientEvents {
	private ForgeClientEvents() {
	}

	public static void register(BusGroup modBus) {
		EntityRenderersEvent.RegisterRenderers.BUS.addListener(ForgeClientSupport::registerRenderers);
		InputEvent.InteractionKeyMappingTriggered.Attack.BUS.addListener(
				(Predicate<InputEvent.InteractionKeyMappingTriggered.Attack>) event ->
						ForgeClientSupport.handleAttackInteraction(event, true)
		);
		PlayerInteractEvent.LeftClickBlock.BUS.addListener(
				(Predicate<PlayerInteractEvent.LeftClickBlock>) ForgeClientSupport::handleLeftClickBlock
		);
	}
}
*///?} else if forge && >=1.21.11 {
/*package com.condoi.vnmod.platform;

import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;

import java.util.function.Predicate;

public final class ForgeClientEvents {
	private ForgeClientEvents() {
	}

	public static void register(BusGroup modBus) {
		EntityRenderersEvent.RegisterRenderers.BUS.addListener(ForgeClientSupport::registerRenderers);
		InputEvent.InteractionKeyMappingTriggered.BUS.addListener(
				(Predicate<InputEvent.InteractionKeyMappingTriggered>) event ->
						ForgeClientSupport.handleAttackInteraction(event, false)
		);
		PlayerInteractEvent.LeftClickBlock.BUS.addListener(
				(Predicate<PlayerInteractEvent.LeftClickBlock>) ForgeClientSupport::handleLeftClickBlock
		);
	}
}
*///?} else if forge && >=1.21.6 && <1.21.11 {
/*package com.condoi.vnmod.platform;

import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;

import java.util.function.Predicate;

public final class ForgeClientEvents {
	private ForgeClientEvents() {
	}

	public static void register(BusGroup modBus) {
		EntityRenderersEvent.RegisterRenderers.getBus(modBus).addListener(ForgeClientSupport::registerRenderers);
		InputEvent.InteractionKeyMappingTriggered.BUS.addListener(
				(Predicate<InputEvent.InteractionKeyMappingTriggered>) event ->
						ForgeClientSupport.handleAttackInteraction(event, false)
		);
		PlayerInteractEvent.LeftClickBlock.BUS.addListener(
				(Predicate<PlayerInteractEvent.LeftClickBlock>) ForgeClientSupport::handleLeftClickBlock
		);
	}
}
*///?}
