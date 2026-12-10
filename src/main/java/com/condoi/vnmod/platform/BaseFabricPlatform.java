//? if fabric {
package com.condoi.vnmod.platform;

import com.condoi.vnmod.VnMod;
import com.condoi.vnmod.client.VnModClient;
import com.condoi.vnmod.client.spice.ShrimpRenderer;
import com.condoi.vnmod.client.spice.WaterBuffaloRenderer;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.WildSpiceSpawner;
import com.condoi.vnmod.feature.spice.entity.ShrimpEntity;
import com.condoi.vnmod.feature.spice.entity.WaterBuffaloEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.MobCategory;
import com.condoi.vnmod.feature.spice.block.FirewoodPileBlock;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.network.OpenTeaCartChestPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.function.BiFunction;

/**
 * Shared Fabric loader base implementation across MC 1.21.1 through 26.3.
 */
public abstract class BaseFabricPlatform implements ModInitializer, ClientModInitializer, VnModPlatform {
	@Override
	public void onInitialize() {
		VnMod.init(this);
		FabricDefaultAttributeRegistry.register(SpiceFeature.SHRIMP_ENTITY, ShrimpEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SpiceFeature.WATER_BUFFALO_ENTITY, WaterBuffaloEntity.createAttributes());
	}

	@Override
	public void onInitializeClient() {
		VnModClient.init(this);
	}

	@Override
	public String loaderName() {
		return "fabric";
	}

	@Override
	public <T extends Block> T registerBlock(Identifier id, T block) {
		return Registry.register(BuiltInRegistries.BLOCK, id, block);
	}

	@Override
	public <T extends Item> T registerItem(Identifier id, T item) {
		return Registry.register(BuiltInRegistries.ITEM, id, item);
	}

	@Override
	public <T extends BlockEntity> BlockEntityType<T> registerBlockEntity(
			Identifier id,
			BiFunction<BlockPos, BlockState, T> factory,
			Block... blocks
	) {
		return Registry.register(
				BuiltInRegistries.BLOCK_ENTITY_TYPE,
				id,
				FabricBlockEntityTypeBuilder.<T>create(factory::apply, blocks).build()
		);
	}

	@Override
	public <T extends Entity> EntityType<T> registerEntity(Identifier id, EntityType<T> type) {
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, id, type);
	}

	@Override
	public VillagerProfession registerVillagerProfession(
			ResourceKey<VillagerProfession> key,
			VillagerProfession profession
	) {
		return Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, key, profession);
	}

	@Override
	public CreativeModeTab registerCreativeTab(Identifier id, CreativeModeTab tab) {
		return Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id, tab);
	}

	@Override
	public void registerCompostable(ItemLike item, float chance) {
		com.condoi.vnmod.core.ModRegistry.putCompostable(item, chance);
	}

	@Override
	public void initLootModifiers() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (!source.isBuiltin()) {
				return;
			}
			var rules = com.condoi.vnmod.core.VnModLootModifiers.isGrassLootTable(key)
					? com.condoi.vnmod.core.VnModLootModifiers.getGrassDropRules()
					: (com.condoi.vnmod.core.VnModLootModifiers.isPigLootTable(key)
							? com.condoi.vnmod.core.VnModLootModifiers.getPigDropRules()
							: java.util.List.<com.condoi.vnmod.core.VnModLootModifiers.GrassDropRule>of());
			for (var rule : rules) {
				LootPool.Builder pool = com.condoi.vnmod.core.ModRegistry.lootPoolWithOneRoll()
						.when(LootItemRandomChanceCondition.randomChance(rule.chance()))
						.add(LootItem.lootTableItem(rule.drop()));
				tableBuilder.withPool(pool);
			}
		});
	}

	@Override
	public void initWorldgen() {
		var naturalBiomes = BiomeSelectors.tag(BiomeTags.IS_FOREST)
				.or(BiomeSelectors.tag(BiomeTags.IS_JUNGLE))
				.or(BiomeSelectors.tag(BiomeTags.IS_SAVANNA))
				.or(BiomeSelectors.tag(BiomeTags.IS_TAIGA))
				.or(BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW));

		for (var patch : com.condoi.vnmod.core.VnModWorldgen.ALL_WILD_PLANT_PATCHES) {
			BiomeModifications.addFeature(naturalBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, patch);
		}
		var shrimpBiomes = BiomeSelectors.tag(BiomeTags.IS_RIVER)
				.or(BiomeSelectors.tag(BiomeTags.IS_OCEAN))
				.or(BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP, Biomes.BEACH));
		BiomeModifications.addSpawn(shrimpBiomes, MobCategory.WATER_AMBIENT, SpiceFeature.SHRIMP_ENTITY, 8, 2, 4);
		var buffaloBiomes = BiomeSelectors.includeByKey(
						Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.SWAMP, Biomes.MANGROVE_SWAMP, Biomes.MEADOW)
				.or(BiomeSelectors.tag(BiomeTags.IS_RIVER))
				.or(BiomeSelectors.tag(BiomeTags.IS_SAVANNA));
		BiomeModifications.addSpawn(buffaloBiomes, MobCategory.CREATURE, SpiceFeature.WATER_BUFFALO_ENTITY, 12, 2, 4);
	}

	protected abstract void registerServerboundPayloads();

	@Override
	public void registerServerHooks() {
		ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register(TeaSetFeature::handleBlockEntityLoad);
		//? if >=1.21.3 {
		ServerChunkEvents.CHUNK_GENERATE.register(WildSpiceSpawner::onChunkGenerate);
		//?} else {
		/*ServerChunkEvents.CHUNK_LOAD.register((serverLevel, chunk) -> {
			if (chunk.getInhabitedTime() == 0L) {
				WildSpiceSpawner.onChunkGenerate(serverLevel, chunk);
			}
		});
		*///?}

		registerServerboundPayloads();
		ServerPlayNetworking.registerGlobalReceiver(OpenTeaCartChestPayload.TYPE, (payload, context) ->
				context.server().execute(() -> TeaSetFeature.handleOpenTeaCartChest(context.player(), payload.pos()))
		);

		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			InteractionResult firewoodRes = FirewoodPileBlock.handleRightClickPlace(player, level, hand, hitResult);
			if (firewoodRes != InteractionResult.PASS) {
				return firewoodRes;
			}
			if (hand != InteractionHand.MAIN_HAND) {
				return InteractionResult.PASS;
			}
			return TeaSetFeature.handleSunflowerRightClick(player, level, hitResult.getBlockPos());
		});
	}

	@Override
	public void sendOpenTeaCartChest(BlockPos pos) {
		ClientPlayNetworking.send(new OpenTeaCartChestPayload(pos));
	}

	@Override
	public void registerClientHooks() {
		FabricBlockRenderLayers.register();
		EntityRendererRegistry.register(TeaSetFeature.SEAT_ENTITY, NoopRenderer::new);
		EntityRendererRegistry.register(SpiceFeature.SHRIMP_ENTITY, ShrimpRenderer::new);
		EntityRendererRegistry.register(SpiceFeature.WATER_BUFFALO_ENTITY, WaterBuffaloRenderer::new);
		VnModClient.registerBlockEntityRenderers(BlockEntityRenderers::register);

		ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
			if (VnModClient.hasControlDown()
					&& client.hitResult instanceof BlockHitResult blockHit
					&& blockHit.getType() == HitResult.Type.BLOCK
					&& player.level().getBlockState(blockHit.getBlockPos()).is(TeaSetFeature.TEA_CART)) {
				sendOpenTeaCartChest(blockHit.getBlockPos());
				return true;
			}
			return false;
		});

		AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
			if (level.isClientSide()
					&& VnModClient.hasControlDown()
					&& level.getBlockState(pos).is(TeaSetFeature.TEA_CART)) {
				return InteractionResult.FAIL;
			}
			return InteractionResult.PASS;
		});
	}
}
//? }
