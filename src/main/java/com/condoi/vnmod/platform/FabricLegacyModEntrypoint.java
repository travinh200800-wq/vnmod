//? if fabric && <26.1 {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.feature.teaset.network.OpenTeaCartChestPayload;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;

// Fabric entrypoint for Minecraft 1.21.1 - 1.21.11.
public final class FabricLegacyModEntrypoint extends BaseFabricPlatform {
	@Override
	public void registerPoiType(Identifier id, int maxTickets, int validRange, Block... blocks) {
		PointOfInterestHelper.register(id, maxTickets, validRange, blocks);
	}

	@Override
	public CreativeModeTab.Builder createCreativeTabBuilder() {
		return FabricItemGroup.builder();
	}

	@Override
	protected void registerServerboundPayloads() {
		PayloadTypeRegistry.playC2S().register(OpenTeaCartChestPayload.TYPE, OpenTeaCartChestPayload.CODEC);
	}
}
*///?}
