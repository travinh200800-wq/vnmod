package com.condoi.vnmod.feature.teaset.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.DryingTrayBlock;
import com.condoi.vnmod.feature.teaset.block.DryingTrayBlock.DryingContent;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.item.RoastedRiceItem;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

import java.util.List;

/**
 * BlockEntity for the bamboo sun-drying tray (Mẹt Phơi), drying up to 1 stack of
 * tobacco leaves, rustic tobacco leaves, tea leaves, or sunflower seeds in 10 minutes (12,000 ticks) of daylight.
 */
public class DryingTrayBlockEntity extends BlockEntity {
	public static final int DRY_TIME_TICKS = 12000;
	public static final int COOL_TIME_TICKS = 400; // 20s to cool hot roasted rice on tray!
	private static final String TAG_DRY_PROGRESS = "DryProgress";
	private static final String TAG_DRIED = "Dried";

	public record DryingSpec(
			Item freshItem,
			Item driedItem,
			DryingContent freshContent,
			DryingContent driedContent,
			int durationTicks,
			boolean needsSun
	) {
		public DryingSpec(Item freshItem, Item driedItem, DryingContent freshContent, DryingContent driedContent) {
			this(freshItem, driedItem, freshContent, driedContent, DRY_TIME_TICKS, true);
		}
	}

	private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
	private int dryProgress = 0;
	private boolean dried = false;

	public DryingTrayBlockEntity(BlockPos pos, BlockState state) {
		super(TeaSetFeature.DRYING_TRAY_BE, pos, state);
	}

	private static List<DryingSpec> specs() {
		return List.of(
				new DryingSpec(
						TobaccoFeature.FRESH_TOBACCO_LEAF,
						TobaccoFeature.DRIED_TOBACCO_LEAF,
						DryingContent.TOBACCO_FRESH,
						DryingContent.TOBACCO_DRIED
				),
				new DryingSpec(
						TobaccoFeature.FRESH_RUSTIC_TOBACCO_LEAF,
						TobaccoFeature.RUSTIC_TOBACCO_SHREDDED,
						DryingContent.RUSTIC_FRESH,
						DryingContent.RUSTIC_DRIED
				),
				new DryingSpec(
						TeaSetFeature.FRESH_TEA_LEAF,
						TeaSetFeature.DRIED_TEA_LEAVES,
						DryingContent.TEA_FRESH,
						DryingContent.TEA_DRIED
				),
				new DryingSpec(
						TeaSetFeature.FRESH_SUNFLOWER_SEEDS,
						TeaSetFeature.SUNFLOWER_SEEDS,
						DryingContent.SUNFLOWER_FRESH,
						DryingContent.SUNFLOWER_DRIED
				),
				new DryingSpec(
						SpiceFeature.ROASTED_RICE,
						SpiceFeature.ROASTED_RICE,
						DryingContent.ROASTED_RICE_HOT,
						DryingContent.ROASTED_RICE_COOLED,
						COOL_TIME_TICKS,
						false
				),
				new DryingSpec(
						SpiceFeature.WOOD_EAR_MUSHROOM,
						SpiceFeature.DRIED_WOOD_EAR_MUSHROOM,
						DryingContent.WOOD_EAR_FRESH,
						DryingContent.WOOD_EAR_DRIED
				),
				new DryingSpec(
						SpiceFeature.ARROWROOT_STARCH,
						SpiceFeature.GLASS_NOODLES,
						DryingContent.ARROWROOT_STARCH,
						DryingContent.GLASS_NOODLES
				),
				new DryingSpec(
						SpiceFeature.CHILI_PEPPER,
						SpiceFeature.DRIED_CHILI,
						DryingContent.CHILI_FRESH,
						DryingContent.CHILI_DRIED
				),
				new DryingSpec(
						SpiceFeature.WET_RICE_PAPER,
						SpiceFeature.RICE_PAPER,
						DryingContent.RICE_PAPER_WET,
						DryingContent.RICE_PAPER_DRIED,
						300,
						true
				),
				new DryingSpec(
						SpiceFeature.BOILED_SHRIMP,
						SpiceFeature.DRIED_SHRIMP,
						DryingContent.SHRIMP_BOILED,
						DryingContent.SHRIMP_DRIED
				),
				new DryingSpec(
						SpiceFeature.GREEN_PEPPERCORN,
						SpiceFeature.BLACK_PEPPER,
						DryingContent.PEPPER_GREEN,
						DryingContent.PEPPER_BLACK
				)
		);
	}

	public static DryingSpec findSpecForFresh(ItemStack stack) {
		if (stack.isEmpty()) {
			return null;
		}
		if (stack.is(SpiceFeature.ROASTED_RICE) && !RoastedRiceItem.isHot(stack)) {
			return null;
		}
		for (DryingSpec spec : specs()) {
			if (stack.is(spec.freshItem())) {
				return spec;
			}
		}
		return null;
	}

	private DryingSpec findCurrentSpec() {
		ItemStack stack = items.get(0);
		if (stack.isEmpty()) {
			return null;
		}
		for (DryingSpec spec : specs()) {
			if (stack.is(spec.freshItem()) || stack.is(spec.driedItem())) {
				return spec;
			}
		}
		return null;
	}

	public boolean isEmpty() {
		return items.get(0).isEmpty();
	}

	public boolean isDried() {
		return dried && !isEmpty();
	}

	public int getCount() {
		return items.get(0).getCount();
	}

	private int getDurationTicks() {
		DryingSpec spec = findCurrentSpec();
		return spec != null ? spec.durationTicks() : DRY_TIME_TICKS;
	}

	public int getProgressPercent() {
		return Math.min(100, Math.round(dryProgress * 100.0f / getDurationTicks()));
	}

	public int getRemainingSeconds() {
		return Math.max(0, (getDurationTicks() - dryProgress + 19) / 20);
	}

	public boolean canSunDry(Level level, BlockPos pos) {
		//? if >=1.21.5 {
		boolean daytime = level.isBrightOutside();
		//?} else {
		/*boolean daytime = level.isDay();
		*///?}
		return daytime && level.canSeeSky(pos.above()) && !level.isRainingAt(pos.above());
	}

	public boolean tryAddFresh(ItemStack source, boolean consume) {
		DryingSpec spec = findSpecForFresh(source);
		if (spec == null || dried) {
			return false;
		}
		ItemStack current = items.get(0);
		if (current.isEmpty()) {
			int move = Math.min(source.getCount(), spec.freshItem().getDefaultMaxStackSize());
			items.set(0, source.copyWithCount(move));
			if (consume) {
				source.shrink(move);
			}
			dryProgress = 0;
			syncState();
			return true;
		}
		if (ItemStack.isSameItemSameComponents(current, source) && current.getCount() < current.getMaxStackSize()) {
			int move = Math.min(source.getCount(), current.getMaxStackSize() - current.getCount());
			current.grow(move);
			if (consume) {
				source.shrink(move);
			}
			syncState();
			return true;
		}
		return false;
	}

	public ItemStack tryTakeAll() {
		ItemStack current = items.get(0);
		if (current.isEmpty()) {
			return ItemStack.EMPTY;
		}
		items.set(0, ItemStack.EMPTY);
		dryProgress = 0;
		dried = false;
		syncState();
		return current;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, DryingTrayBlockEntity trayBe) {
		if (trayBe.isEmpty() || trayBe.dried) {
			return;
		}
		DryingSpec spec = trayBe.findCurrentSpec();
		if (spec == null) {
			return;
		}
		if (spec.needsSun() && !trayBe.canSunDry(level, pos)) {
			return;
		}

		trayBe.dryProgress++;
		if (!spec.needsSun() && level instanceof ServerLevel sl && trayBe.dryProgress % 25 == 0) {
			sl.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.22, pos.getZ() + 0.5, 1, 0.14, 0.03, 0.14, 0.01);
		}
		int duration = spec.durationTicks();
		if (trayBe.dryProgress >= duration) {
			int count = trayBe.items.get(0).getCount();
			trayBe.items.set(0, new ItemStack(spec.driedItem(), count));
			trayBe.dried = true;
			trayBe.dryProgress = duration;
			trayBe.syncState();
			level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.4f, 1.3f);
		} else if (trayBe.dryProgress % 200 == 0) {
			trayBe.setChanged();
		}
	}

	private void syncState() {
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState current = getBlockState();
			if (current.getBlock() instanceof DryingTrayBlock) {
				DryingSpec spec = findCurrentSpec();
				DryingContent content = spec == null
						? DryingContent.NONE
						: (dried ? spec.driedContent() : spec.freshContent());
				BlockState updated = current.setValue(DryingTrayBlock.CONTENT, content);
				level.setBlock(worldPosition, updated, Block.UPDATE_ALL);
				level.updateNeighbourForOutputSignal(worldPosition, updated.getBlock());
			}
		}
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items.clear();
		ContainerHelper.loadAllItems(input, items);
		dryProgress = input.getIntOr(TAG_DRY_PROGRESS, 0);
		dried = input.getBooleanOr(TAG_DRIED, false);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putInt(TAG_DRY_PROGRESS, dryProgress);
		output.putBoolean(TAG_DRIED, dried);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		items.clear();
		ContainerHelper.loadAllItems(tag, items, registries);
		dryProgress = ModRegistry.getInt(tag, TAG_DRY_PROGRESS, 0);
		dried = ModRegistry.getBool(tag, TAG_DRIED, false);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, items, registries);
		tag.putInt(TAG_DRY_PROGRESS, dryProgress);
		tag.putBoolean(TAG_DRIED, dried);
	}
	*///?}

	//? if >=1.21.5 {
	@Override
	//?}
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null) {
			Containers.dropContents(level, pos, items);
		}
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveCustomOnly(registries);
	}
}
