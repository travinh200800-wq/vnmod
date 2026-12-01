//? if >=1.21.9 {
package com.condoi.vnmod.client.teaset;

import com.condoi.vnmod.feature.teaset.blockentity.PlasticTableBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.TeaTrayStorage;
//? if >=26.1 {
import net.minecraft.client.renderer.block.BlockModelRenderState;
//?} else {
/*import net.minecraft.world.level.block.state.BlockState;
*///?}
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;

/**
 * Shared render state for rendering an aluminum tea tray, teapot, up to 8 cups/glasses,
 * and direct tabletop props on the 2-block red plastic table.
 */
public class TeaTrayRenderState extends BlockEntityRenderState {
	public boolean hasTray = true;
	public Direction tableFacing = Direction.NORTH;
	public boolean tableRightHalf = false;
	public boolean hasProp = false;
	public boolean hasPlateGlass = false;
	//? if >=26.1 {
	public final BlockModelRenderState trayModel = new BlockModelRenderState();
	public final BlockModelRenderState teapotModel = new BlockModelRenderState();
	public final BlockModelRenderState propModel = new BlockModelRenderState();
	public final BlockModelRenderState plateGlassModel = new BlockModelRenderState();
	public final BlockModelRenderState[] cupModels = new BlockModelRenderState[TeaTrayStorage.MAX_CUPS];
	public final BlockModelRenderState[] directDrinkModels = new BlockModelRenderState[PlasticTableBlockEntity.MAX_DIRECT_DRINKS];

	public TeaTrayRenderState() {
		for (int i = 0; i < cupModels.length; i++) {
			cupModels[i] = new BlockModelRenderState();
		}
		for (int i = 0; i < directDrinkModels.length; i++) {
			directDrinkModels[i] = new BlockModelRenderState();
		}
	}
	//?} else {
	/*public BlockState trayState;
	public BlockState teapotState;
	public BlockState propState;
	public BlockState plateGlassState;
	public final BlockState[] cupStates = new BlockState[TeaTrayStorage.MAX_CUPS];
	public final BlockState[] directDrinkStates = new BlockState[PlasticTableBlockEntity.MAX_DIRECT_DRINKS];
	*///?}
}
//?}
