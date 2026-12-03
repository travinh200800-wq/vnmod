//? if fabric && >=26.1 {
package com.condoi.vnmod.platform;

import com.condoi.vnmod.feature.teaset.network.OpenTeaCartChestPayload;
//? if >=26.3 {
import com.google.common.collect.ImmutableSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.BlockState;
//?} else {
/*import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;
*///?}
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;

/**
 * Fabric entrypoint for Minecraft 26.1+.
 */
public final class FabricModEntrypoint extends BaseFabricPlatform {
	@Override
	public void registerPoiType(Identifier id, int maxTickets, int validRange, Block... blocks) {
		//? if >=26.3 {
		ImmutableSet.Builder<BlockState> states = ImmutableSet.builder();
		for (Block block : blocks) {
			states.addAll(block.getStateDefinition().getPossibleStates());
		}
		PoiTypes.register(
				BuiltInRegistries.POINT_OF_INTEREST_TYPE,
				ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, id),
				states.build(),
				maxTickets,
				validRange
		);
		//?} else {
		/*PoiHelper.register(id, maxTickets, validRange, blocks);
		*///?}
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
