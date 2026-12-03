package com.condoi.vnmod.core;

import com.condoi.vnmod.VnMod;
import com.condoi.vnmod.platform.VnModPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
//? if <1.21.2 {
/*import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootPool;
//? if >=26.3 {
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
//?} else {
/*import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
*///?}

import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Shared registration and version/platform compatibility utilities for all VNMod feature modules.
 */
public final class ModRegistry {
	private static VnModPlatform platform;

	private ModRegistry() {
	}

	public static void setPlatform(VnModPlatform p) {
		platform = p;
	}

	public static VnModPlatform platform() {
		if (platform == null) {
			throw new IllegalStateException("VnModPlatform has not been initialized yet");
		}
		return platform;
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(VnMod.MOD_ID, path);
	}

	public static boolean isCreative(Player player) {
		//? if >=1.21.5 {
		return player.hasInfiniteMaterials();
		//?} else {
		/*return player.getAbilities().instabuild;
		*///?}
	}

	public static void giveItem(Player player, ItemStack stack) {
		platform().giveItem(player, stack);
	}

	public static Item.Properties compostableLow(Item.Properties props) {
		//? if >=26.3 {
		return props.compostable(ContextIntProviders.COMPOSTABLE_LOW);
		//?} else {
		/*return props;
		*///?}
	}

	public static Item.Properties compostableMedium(Item.Properties props) {
		//? if >=26.3 {
		return props.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM);
		//?} else {
		/*return props;
		*///?}
	}

	public static <T extends Item> T registerItem(String path, Function<Item.Properties, T> factory) {
		Identifier itemId = id(path);
		//? if >=1.21.2 {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, itemId);
		T item = factory.apply(new Item.Properties().setId(key));
		//?} else {
		/*T item = factory.apply(new Item.Properties());
		*///?}
		return platform().registerItem(itemId, item);
	}

	public static <T extends Block> T registerBlock(
			String path,
			Function<BlockBehaviour.Properties, T> factory,
			BlockBehaviour.Properties properties
	) {
		Identifier blockId = id(path);
		//? if >=1.21.2 {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, blockId);
		T block = factory.apply(properties.setId(key));
		//?} else {
		/*T block = factory.apply(properties);
		*///?}
		return platform().registerBlock(blockId, block);
	}

	public static <T extends Item> T registerCustomBlockItem(String path, Function<Item.Properties, T> factory) {
		Identifier itemId = id(path);
		//? if >=1.21.2 {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, itemId);
		T item = factory.apply(new Item.Properties().setId(key).useBlockDescriptionPrefix());
		//?} else {
		/*T item = factory.apply(new Item.Properties());
		*///?}
		return platform().registerItem(itemId, item);
	}

	public static BlockItem registerBlockItem(String path, Block block, Item.Properties properties) {
		Identifier itemId = id(path);
		//? if >=1.21.2 {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, itemId);
		BlockItem blockItem = new BlockItem(block, properties.setId(key));
		//?} else {
		/*BlockItem blockItem = new BlockItem(block, properties);
		*///?}
		return platform().registerItem(itemId, blockItem);
	}

	public static <T extends Block> T registerBlockWithItem(
			String path,
			Function<BlockBehaviour.Properties, T> factory,
			BlockBehaviour.Properties blockProperties,
			Item.Properties itemProperties
	) {
		T block = registerBlock(path, factory, blockProperties);
		//? if >=1.21.2 {
		registerBlockItem(path, block, itemProperties.useBlockDescriptionPrefix());
		//?} else {
		/*registerBlockItem(path, block, itemProperties);
		*///?}
		return block;
	}

	public static <T extends BlockEntity> BlockEntityType<T> registerBlockEntity(
			String path,
			BiFunction<BlockPos, BlockState, T> factory,
			Block... blocks
	) {
		return platform().registerBlockEntity(id(path), factory, blocks);
	}

	public static <T extends Entity> EntityType<T> registerEntity(
			String path,
			EntityType.EntityFactory<T> factory,
			MobCategory category,
			Consumer<EntityType.Builder<T>> configurator
	) {
		Identifier entityId = id(path);
		EntityType.Builder<T> builder = EntityType.Builder.of(factory, category);
		configurator.accept(builder);
		//? if >=1.21.2 {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, entityId);
		return platform().registerEntity(entityId, builder.build(key));
		//?} else {
		/*return platform().registerEntity(entityId, builder.build(entityId.toString()));
		*///?}
	}

	public static void registerPoiType(Identifier id, int maxTickets, int validRange, Block... blocks) {
		platform().registerPoiType(id, maxTickets, validRange, blocks);
	}

	public static VillagerProfession registerVillagerProfession(
			ResourceKey<VillagerProfession> key,
			VillagerProfession profession
	) {
		return platform().registerVillagerProfession(key, profession);
	}

	public static CreativeModeTab registerCreativeTab(Identifier id, CreativeModeTab tab) {
		return platform().registerCreativeTab(id, tab);
	}

	public static void registerCompostable(ItemLike item, float chance) {
		platform().registerCompostable(item, chance);
	}

	public static LootPool.Builder lootPoolWithOneRoll() {
		//? if >=26.3 {
		return LootPool.lootPool().setRolls(ContextIntProviders.exactly(1));
		//?} else {
		/*return LootPool.lootPool().setRolls(ConstantValue.exactly(1));
		*///?}
	}

	public static void putCompostable(ItemLike item, float chance) {
		//? if <26.3 {
		/*ComposterBlock.COMPOSTABLES.put(item.asItem(), chance);
		*///?}
	}

	public static Stream<ItemStack> nonEmptyItems(ItemContainerContents contents) {
		//? if >=26.1 {
		return contents.nonEmptyItemCopyStream();
		//?} else {
		/*return contents.nonEmptyStream();
		*///?}
	}

	public static Holder<MobEffect> nauseaEffect() {
		//? if >=1.21.5 {
		return MobEffects.NAUSEA;
		//?} else {
		/*return MobEffects.CONFUSION;
		*///?}
	}

	public static boolean getBool(CompoundTag tag, String key, boolean fallback) {
		//? if >=1.21.5 {
		return tag.getBooleanOr(key, fallback);
		//?} else {
		/*return tag.contains(key) ? tag.getBoolean(key) : fallback;
		*///?}
	}

	public static int getInt(CompoundTag tag, String key, int fallback) {
		//? if >=1.21.5 {
		return tag.getIntOr(key, fallback);
		//?} else {
		/*return tag.contains(key) ? tag.getInt(key) : fallback;
		*///?}
	}

	public static String getString(CompoundTag tag, String key, String fallback) {
		//? if >=1.21.5 {
		return tag.getStringOr(key, fallback);
		//?} else {
		/*return tag.contains(key) ? tag.getString(key) : fallback;
		*///?}
	}

	public static CompoundTag getCompound(CompoundTag tag, String key) {
		//? if >=1.21.5 {
		return tag.getCompound(key).orElseGet(CompoundTag::new);
		//?} else {
		/*return tag.getCompound(key);
		*///?}
	}

	//? if !fabric && >=1.21.2 {
	/*public static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
			BiFunction<BlockPos, BlockState, T> factory,
			Block... blocks
	) {
		return new BlockEntityType<>(factory::apply, Set.of(blocks));
	}
	*///?} else if !fabric && <1.21.2 {
	/*public static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
			BiFunction<BlockPos, BlockState, T> factory,
			Block... blocks
	) {
		return BlockEntityType.Builder.<T>of(factory::apply, blocks).build(null);
	}
	*///?}

	public static void hurtAndBreak(ItemStack stack, int amount, LivingEntity entity, InteractionHand hand) {
		//? if >=1.21.9 {
		stack.hurtAndBreak(amount, entity, hand);
		//?} else {
		/*stack.hurtAndBreak(amount, entity, LivingEntity.getSlotForHand(hand));
		*///?}
	}

	public static boolean startRiding(Entity rider, Entity vehicle) {
		//? if >=1.21.9 {
		return rider.startRiding(vehicle, true, true);
		//?} else {
		/*return rider.startRiding(vehicle, true);
		*///?}
	}

	public static void addCooldown(Player player, ItemStack stack, int ticks) {
		//? if >=1.21.2 {
		player.getCooldowns().addCooldown(stack, ticks);
		//?} else {
		/*player.getCooldowns().addCooldown(stack.getItem(), ticks);
		*///?}
	}

	public static <T extends Entity> T createEntity(EntityType<T> type, Level level) {
		//? if >=1.21.2 {
		if (level instanceof ServerLevel serverLevel) {
			return type.create(serverLevel, EntitySpawnReason.TRIGGERED);
		}
		return null;
		//?} else {
		/*return type.create(level);
		*///?}
	}

	public static InteractionResult tryWithEmptyHand() {
		//? if >=1.21.2 {
		return InteractionResult.TRY_WITH_EMPTY_HAND;
		//?} else {
		/*return InteractionResult.PASS;
		*///?}
	}

	//? if <1.21.2 {
	/*public static InteractionResultHolder<ItemStack> toUseResult(ItemStack stack, InteractionResult result) {
		if (result == InteractionResult.CONSUME) {
			return InteractionResultHolder.consume(stack);
		}
		if (result == InteractionResult.SUCCESS) {
			return InteractionResultHolder.success(stack);
		}
		if (result == InteractionResult.FAIL) {
			return InteractionResultHolder.fail(stack);
		}
		return InteractionResultHolder.pass(stack);
	}

	public static ItemInteractionResult toItemInteraction(InteractionResult result) {
		if (result == InteractionResult.CONSUME) {
			return ItemInteractionResult.CONSUME;
		}
		if (result == InteractionResult.SUCCESS) {
			return ItemInteractionResult.SUCCESS;
		}
		if (result == InteractionResult.FAIL) {
			return ItemInteractionResult.FAIL;
		}
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	*///?}
}
