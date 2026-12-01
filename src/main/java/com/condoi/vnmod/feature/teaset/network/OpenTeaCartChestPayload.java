package com.condoi.vnmod.feature.teaset.network;

import com.condoi.vnmod.VnMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Client-to-server payload sent when the player presses Ctrl + Left-Click on a {@code vnmod:tea_cart}
 * to open its built-in 27-slot Shulker-like storage compartment.
 */
public record OpenTeaCartChestPayload(BlockPos pos) implements CustomPacketPayload {
	public static final Type<OpenTeaCartChestPayload> TYPE =
			new Type<>(Identifier.fromNamespaceAndPath(VnMod.MOD_ID, "open_tea_cart_chest"));

	public static final StreamCodec<RegistryFriendlyByteBuf, OpenTeaCartChestPayload> CODEC =
			StreamCodec.composite(BlockPos.STREAM_CODEC, OpenTeaCartChestPayload::pos, OpenTeaCartChestPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
