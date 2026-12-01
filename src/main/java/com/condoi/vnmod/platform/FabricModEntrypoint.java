//? if fabric && >=26.1 {
package com.condoi.vnmod.platform;

import com.condoi.vnmod.feature.teaset.network.OpenTeaCartChestPayload;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;

/**
 * Fabric entrypoint for Minecraft 26.1+.
 */
public final class FabricModEntrypoint extends BaseFabricPlatform {
	@Override
	public void registerPoiType(Identifier id, int maxTickets, int validRange, Block... blocks) {
		PoiHelper.register(id, maxTickets, validRange, blocks);
	}

	@Override
	public CreativeModeTab.Builder createCreativeTabBuilder() {
		return FabricCreativeModeTab.builder();
	}

	@Override
	protected void registerServerboundPayloads() {
		PayloadTypeRegistry.serverboundPlay().register(OpenTeaCartChestPayload.TYPE, OpenTeaCartChestPayload.CODEC);
	}
}
//? }
