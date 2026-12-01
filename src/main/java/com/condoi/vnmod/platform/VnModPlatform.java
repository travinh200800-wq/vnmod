package com.condoi.vnmod.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Loader abstraction separating Fabric, NeoForge, and Forge lifecycle, registry,
 * networking, loot, worldgen, and client hooks from shared VNMod gameplay code.
 */
public interface VnModPlatform {
	String loaderName();

	<T extends Block> T registerBlock(Identifier id, T block);

	<T extends Item> T registerItem(Identifier id, T item);

	<T extends BlockEntity> BlockEntityType<T> registerBlockEntity(
			Identifier id,
			BiFunction<BlockPos, BlockState, T> factory,
			Block... blocks
	);

	<T extends Entity> EntityType<T> registerEntity(Identifier id, EntityType<T> type);

	void registerPoiType(Identifier id, int maxTickets, int validRange, Block... blocks);

	VillagerProfession registerVillagerProfession(
			ResourceKey<VillagerProfession> key,
			VillagerProfession profession
	);

	CreativeModeTab registerCreativeTab(Identifier id, CreativeModeTab tab);

	CreativeModeTab.Builder createCreativeTabBuilder();

	void registerCompostable(ItemLike item, float chance);

	void initLootModifiers();

	void initWorldgen();

	void registerServerHooks();

	void sendOpenTeaCartChest(BlockPos pos);

	void registerClientHooks();

	default boolean isClientLoaded() {
		return false;
	}

	/**
	 * Gives or drops an item into a player's inventory safely across MC versions.
	 */
	default void giveItem(net.minecraft.world.entity.player.Player player, ItemStack stack) {
		//? if >=26.3 {
		player.getInventory().placeItemBackInInventory(stack, net.minecraft.util.Prediction.SERVER_ONLY);
		//?} else {
		/*player.getInventory().placeItemBackInInventory(stack);
		*///?}
	}
}
