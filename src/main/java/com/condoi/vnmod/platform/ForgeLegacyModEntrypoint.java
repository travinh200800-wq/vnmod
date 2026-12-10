//? if forge && <1.21.6 {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.VnMod;
import com.condoi.vnmod.client.VnModClient;
import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.VnModLootModifiers;
import com.condoi.vnmod.core.VnModWorldgen;
import com.condoi.vnmod.client.spice.ShrimpRenderer;
import com.condoi.vnmod.client.spice.WaterBuffaloRenderer;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.WildSpiceSpawner;
import com.condoi.vnmod.feature.spice.entity.ShrimpEntity;
import com.condoi.vnmod.feature.spice.entity.WaterBuffaloEntity;
import com.condoi.vnmod.feature.spice.block.FirewoodPileBlock;
import com.condoi.vnmod.feature.spice.block.KitchenJarBlock;
import com.condoi.vnmod.feature.tobacco.block.BambooPipeBlock;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.network.OpenTeaCartChestPayload;
import com.google.common.collect.ImmutableSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

@Mod(VnMod.MOD_ID)
public final class ForgeLegacyModEntrypoint implements VnModPlatform {
	public static ForgeLegacyModEntrypoint INSTANCE;

	private static final SimpleChannel CHANNEL = ChannelBuilder
			.named(ModRegistry.id("main"))
			.networkProtocolVersion(1)
			.simpleChannel()
			.messageBuilder(OpenTeaCartChestPayload.class, NetworkDirection.PLAY_TO_SERVER)
			.codec(OpenTeaCartChestPayload.CODEC)
			.consumerMainThread((payload, ctx) -> {
				ServerPlayer sender = ctx.getSender();
				if (sender != null) {
					TeaSetFeature.handleOpenTeaCartChest(sender, payload.pos());
				}
			})
			.add();

	private final Map<Identifier, Block> pendingBlocks = new LinkedHashMap<>();
	private final Map<Identifier, Item> pendingItems = new LinkedHashMap<>();
	private final Map<Identifier, BlockEntityType<?>> pendingBlockEntities = new LinkedHashMap<>();
	private final Map<Identifier, EntityType<?>> pendingEntities = new LinkedHashMap<>();
	private final Map<Identifier, PoiType> pendingPois = new LinkedHashMap<>();
	private final Map<Identifier, VillagerProfession> pendingProfessions = new LinkedHashMap<>();
	private final Map<Identifier, CreativeModeTab> pendingTabs = new LinkedHashMap<>();
	private final Map<ItemLike, Float> pendingCompostables = new LinkedHashMap<>();

*///?}
//? if forge && >=1.21.1 && <1.21.6 {
/*	public ForgeLegacyModEntrypoint(FMLJavaModLoadingContext context) {
		initModBus(context.getModEventBus());
	}
*///?} else if forge && <1.21.1 {
/*	@SuppressWarnings("removal")
	public ForgeLegacyModEntrypoint() {
		initModBus(FMLJavaModLoadingContext.get().getModEventBus());
	}
*///?}
//? if forge && <1.21.6 {
/*

	private void initModBus(IEventBus modBus) {
		INSTANCE = this;
		ModRegistry.setPlatform(this);
		modBus.addListener(this::onRegister);
		modBus.addListener(this::onCommonSetup);
	}

	private void onRegister(RegisterEvent event) {
		ResourceKey<?> key = event.getRegistryKey();
		if (key.equals(Registries.BLOCK)) {
			VnMod.initFeatures();
			event.register(Registries.BLOCK, helper -> pendingBlocks.forEach(helper::register));
		} else if (key.equals(Registries.ITEM)) {
			event.register(Registries.ITEM, helper -> pendingItems.forEach(helper::register));
		} else if (key.equals(Registries.BLOCK_ENTITY_TYPE)) {
			event.register(Registries.BLOCK_ENTITY_TYPE, helper -> pendingBlockEntities.forEach(helper::register));
		} else if (key.equals(Registries.ENTITY_TYPE)) {
			event.register(Registries.ENTITY_TYPE, helper -> pendingEntities.forEach(helper::register));
		} else if (key.equals(Registries.POINT_OF_INTEREST_TYPE)) {
			event.register(Registries.POINT_OF_INTEREST_TYPE, helper -> pendingPois.forEach(helper::register));
		} else if (key.equals(Registries.VILLAGER_PROFESSION)) {
			event.register(Registries.VILLAGER_PROFESSION, helper -> pendingProfessions.forEach(helper::register));
		} else if (key.equals(Registries.CREATIVE_MODE_TAB)) {
			event.register(Registries.CREATIVE_MODE_TAB, helper -> pendingTabs.forEach(helper::register));
		}
	}

	private void onEntityAttributes(EntityAttributeCreationEvent event) {
		event.put(SpiceFeature.SHRIMP_ENTITY, ShrimpEntity.createAttributes().build());
		event.put(SpiceFeature.WATER_BUFFALO_ENTITY, WaterBuffaloEntity.createAttributes().build());
	}

	private void onCommonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> pendingCompostables.forEach(ModRegistry::putCompostable));
		VnModLootModifiers.init();
		VnModWorldgen.init();
		registerServerHooks();
	}

	@Override
	public String loaderName() {
		return "forge";
	}

	@Override
	public <T extends Block> T registerBlock(Identifier id, T block) {
		pendingBlocks.put(id, block);
		return block;
	}

	@Override
	public <T extends Item> T registerItem(Identifier id, T item) {
		pendingItems.put(id, item);
		return item;
	}

	@Override
	public <T extends BlockEntity> BlockEntityType<T> registerBlockEntity(
			Identifier id,
			BiFunction<BlockPos, BlockState, T> factory,
			Block... blocks
	) {
		BlockEntityType<T> type = ModRegistry.createBlockEntityType(factory, blocks);
		pendingBlockEntities.put(id, type);
		return type;
	}

	@Override
	public <T extends Entity> EntityType<T> registerEntity(Identifier id, EntityType<T> type) {
		pendingEntities.put(id, type);
		return type;
	}

	@Override
	public void registerPoiType(Identifier id, int maxTickets, int validRange, Block... blocks) {
		List<BlockState> states = new ArrayList<>();
		for (Block block : blocks) {
			states.addAll(block.getStateDefinition().getPossibleStates());
		}
		pendingPois.put(id, new PoiType(ImmutableSet.copyOf(states), maxTickets, validRange));
	}

	@Override
	public VillagerProfession registerVillagerProfession(
			ResourceKey<VillagerProfession> key,
			VillagerProfession profession
	) {
		pendingProfessions.put(key.identifier(), profession);
		return profession;
	}

	@Override
	public CreativeModeTab registerCreativeTab(Identifier id, CreativeModeTab tab) {
		pendingTabs.put(id, tab);
		return tab;
	}

	@Override
	public CreativeModeTab.Builder createCreativeTabBuilder() {
		return CreativeModeTab.builder();
	}

	@Override
	public void registerCompostable(ItemLike item, float chance) {
		pendingCompostables.put(item, chance);
	}

	@Override
	public void initLootModifiers() {
		MinecraftForge.EVENT_BUS.addListener((LootTableLoadEvent event) -> {
			ResourceKey<net.minecraft.world.level.storage.loot.LootTable> key =
					ResourceKey.create(Registries.LOOT_TABLE, event.getName());
			var rules = VnModLootModifiers.isGrassLootTable(key)
					? VnModLootModifiers.getGrassDropRules()
					: (VnModLootModifiers.isPigLootTable(key)
							? VnModLootModifiers.getPigDropRules()
							: List.<VnModLootModifiers.GrassDropRule>of());
			for (var rule : rules) {
				LootPool.Builder pool = ModRegistry.lootPoolWithOneRoll()
						.when(LootItemRandomChanceCondition.randomChance(rule.chance()))
						.add(LootItem.lootTableItem(rule.drop()));
				event.getTable().addPool(pool.build());
			}
		});
	}

	@Override
	public void initWorldgen() {
	}

	@Override
	public void registerServerHooks() {
		MinecraftForge.EVENT_BUS.addListener((ChunkEvent.Load event) -> {
			if (event.getLevel() instanceof ServerLevel serverLevel && event.getChunk() instanceof LevelChunk chunk) {
				if (event.isNewChunk()) {
					WildSpiceSpawner.onChunkGenerate(serverLevel, chunk);
				}
				for (BlockEntity be : chunk.getBlockEntities().values()) {
					TeaSetFeature.handleBlockEntityLoad(be, serverLevel);
				}
			}
		});

		MinecraftForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock event) -> {
			InteractionResult jarPickup = KitchenJarBlock.handleShiftPickup(
					event.getEntity(), event.getLevel(), event.getPos(), event.getHand());
			if (jarPickup != InteractionResult.PASS) {
				event.setCanceled(true);
				event.setCancellationResult(jarPickup);
				return;
			}
			InteractionResult pipePickup = BambooPipeBlock.handleShiftPickup(
					event.getEntity(), event.getLevel(), event.getPos(), event.getHand());
			if (pipePickup != InteractionResult.PASS) {
				event.setCanceled(true);
				event.setCancellationResult(pipePickup);
				return;
			}
			InteractionResult firewoodRes = FirewoodPileBlock.handleRightClickPlace(
					event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
			if (firewoodRes != InteractionResult.PASS) {
				event.setCanceled(true);
				event.setCancellationResult(firewoodRes);
				return;
			}
			if (event.getHand() != InteractionHand.MAIN_HAND) {
				return;
			}
			InteractionResult result = TeaSetFeature.handleSunflowerRightClick(
					event.getEntity(), event.getLevel(), event.getPos());
			if (result != InteractionResult.PASS) {
				event.setCanceled(true);
				event.setCancellationResult(result);
			}
		});
	}

	@Override
	public void sendOpenTeaCartChest(BlockPos pos) {
		CHANNEL.send(new OpenTeaCartChestPayload(pos), PacketDistributor.SERVER.noArg());
	}

	@Override
	public void registerClientHooks() {
	}

	@Mod.EventBusSubscriber(modid = VnMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static final class ClientModEvents {
		@SubscribeEvent
		public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
			event.registerEntityRenderer(TeaSetFeature.SEAT_ENTITY, NoopRenderer::new);
			event.registerEntityRenderer(SpiceFeature.SHRIMP_ENTITY, ShrimpRenderer::new);
			event.registerEntityRenderer(SpiceFeature.WATER_BUFFALO_ENTITY, WaterBuffaloRenderer::new);
			VnModClient.registerBlockEntityRenderers(event::registerBlockEntityRenderer);
			ForgeLikeBlockRenderLayers.register();
		}
	}

	@Mod.EventBusSubscriber(modid = VnMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
	public static final class ClientGameEvents {
		@SubscribeEvent
		public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
			if (event.getLevel().isClientSide()
					&& VnModClient.hasControlDown()
					&& event.getLevel().getBlockState(event.getPos()).is(TeaSetFeature.TEA_CART)) {
				if (event.getHand() == InteractionHand.MAIN_HAND) {
					INSTANCE.sendOpenTeaCartChest(event.getPos());
				}
				event.setCancellationResult(InteractionResult.SUCCESS);
				event.setCanceled(true);
			}
		}
	}
}
*///?}
