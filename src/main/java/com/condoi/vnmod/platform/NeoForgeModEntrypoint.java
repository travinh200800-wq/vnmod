//? if neoforge {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.VnMod;
import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.VnModLootModifiers;
import com.condoi.vnmod.core.VnModWorldgen;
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
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

@Mod(VnMod.MOD_ID)
public final class NeoForgeModEntrypoint implements VnModPlatform {
	public static NeoForgeModEntrypoint INSTANCE;

	private final Map<Identifier, Block> pendingBlocks = new LinkedHashMap<>();
	private final Map<Identifier, Item> pendingItems = new LinkedHashMap<>();
	private final Map<Identifier, BlockEntityType<?>> pendingBlockEntities = new LinkedHashMap<>();
	private final Map<Identifier, EntityType<?>> pendingEntities = new LinkedHashMap<>();
	private final Map<Identifier, PoiType> pendingPois = new LinkedHashMap<>();
	private final Map<Identifier, VillagerProfession> pendingProfessions = new LinkedHashMap<>();
	private final Map<Identifier, CreativeModeTab> pendingTabs = new LinkedHashMap<>();
	private final Map<ItemLike, Float> pendingCompostables = new LinkedHashMap<>();

	public NeoForgeModEntrypoint(IEventBus modEventBus, ModContainer container) {
		INSTANCE = this;
		ModRegistry.setPlatform(this);
		modEventBus.addListener(this::onRegister);
		modEventBus.addListener(this::onCommonSetup);
		modEventBus.addListener(this::onRegisterPayloads);
		modEventBus.addListener(this::onEntityAttributes);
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

	private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar("1");
		registrar.playToServer(OpenTeaCartChestPayload.TYPE, OpenTeaCartChestPayload.CODEC, (payload, context) ->
				context.enqueueWork(() -> {
					if (context.player() instanceof ServerPlayer serverPlayer) {
						TeaSetFeature.handleOpenTeaCartChest(serverPlayer, payload.pos());
					}
				})
		);
	}

	@Override
	public String loaderName() {
		return "neoforge";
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
		NeoForge.EVENT_BUS.addListener((LootTableLoadEvent event) -> {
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
		// Handled via data/vnmod/neoforge/biome_modifier/add_wild_crops.json
	}

	@Override
	public void registerServerHooks() {
		NeoForge.EVENT_BUS.addListener((ChunkEvent.Load event) -> {
			if (event.getLevel() instanceof ServerLevel serverLevel && event.getChunk() instanceof LevelChunk chunk) {
				if (event.isNewChunk()) {
					WildSpiceSpawner.onChunkGenerate(serverLevel, chunk);
				}
				for (BlockEntity be : chunk.getBlockEntities().values()) {
					TeaSetFeature.handleBlockEntityLoad(be, serverLevel);
				}
			}
		});

		NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock event) -> {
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
		var connection = Minecraft.getInstance().getConnection();
		if (connection != null) {
			connection.send(new ServerboundCustomPayloadPacket(new OpenTeaCartChestPayload(pos)));
		}
	}

	@Override
	public void registerClientHooks() {
	}
}
*/
//? }
