/*
 * This file is part of TechReborn, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2020 TechReborn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package techreborn.blockentity.machine.multiblock;

import reborncore.common.screen.builder.SyncedObjectTypes;

import reborncore.common.blockentity.MultiblockWriter;
import reborncore.common.recipes.RecipeCrafter;
import reborncore.common.screen.BuiltScreenHandler;
import reborncore.common.screen.BuiltScreenHandlerProvider;
import reborncore.common.screen.builder.ScreenHandlerBuilder;
import reborncore.common.util.RebornInventory;
import techreborn.blockentity.machine.GenericMachineBlockEntity;
import techreborn.blocks.misc.BlockMachineCasing;
import techreborn.config.TechRebornConfig;
import techreborn.init.ModRecipes;
import techreborn.init.TRBlockEntities;
import techreborn.init.TRContent;

import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class IndustrialBlastFurnaceBlockEntity extends GenericMachineBlockEntity implements BuiltScreenHandlerProvider {

	private int cachedHeat;

	public IndustrialBlastFurnaceBlockEntity(BlockPos pos, BlockState state) {
		super(TRBlockEntities.INDUSTRIAL_BLAST_FURNACE, pos, state, "IndustrialBlastFurnace", TechRebornConfig.industrialBlastFurnaceMaxInput.get(), TechRebornConfig.industrialBlastFurnaceMaxEnergy.get(), TRContent.Machine.INDUSTRIAL_BLAST_FURNACE.block, 4);
		final int[] inputs = new int[]{0, 1};
		final int[] outputs = new int[]{2, 3};
		this.inventory = new RebornInventory<>(5, "IndustrialBlastFurnaceBlockEntity", 64, this);
		this.crafter = new RecipeCrafter(ModRecipes.BLAST_FURNACE, this, 2, 2, this.inventory, inputs, outputs);
	}

	@Override
	public boolean hasMultiblock() {
		return true;
	}

	@Override
	public void writeMultiblock(MultiblockWriter writer) {
		Block basic = TRContent.MachineBlocks.BASIC.getCasing();
		Block advanced = TRContent.MachineBlocks.ADVANCED.getCasing();
		Block industrial = TRContent.MachineBlocks.INDUSTRIAL.getCasing();
		BlockState lava = Blocks.LAVA.defaultBlockState();

		BiPredicate<BlockGetter, BlockPos> casing = (view, pos) -> {
			Block block = view.getBlockState(pos).getBlock();
			return basic == block || advanced == block || industrial == block;
		};

		BiPredicate<BlockGetter, BlockPos> maybeLava = (view, pos) -> {
			BlockState state = view.getBlockState(pos);
			return state == lava || state.getBlock() == Blocks.AIR;
		};

		BlockState state = basic.defaultBlockState();
		writer.translate(1, 0, -1)
				.fill(0, 0, 0, 3, 1, 3, casing, state)
				.ring(Direction.Axis.Y, 3, 1, 3, casing, state, maybeLava, lava)
				.ring(Direction.Axis.Y, 3, 2, 3, casing, state, maybeLava, lava)
				.fill(0, 3, 0, 3, 4, 3, casing, state);
	}

	public int getHeat() {
		if (!isShapeValid()) {
			return 0;
		}

		BlockPos center = worldPosition.relative(getFacing().getOpposite(), 2);
		int heat = 0;
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 3, 1))) {
			heat += BlockMachineCasing.getHeatFromState(level.getBlockState(pos));
		}

		if (level.getBlockState(center.above()).is(Blocks.LAVA) && level.getBlockState(center.above(2)).is(Blocks.LAVA)) {
			heat += 500;
		}
		return heat;
	}

	public void setHeat(final int heat) {
		cachedHeat = heat;
	}

	public int getCachedHeat() {
		return cachedHeat;
	}

	// IContainerProvider
	@Override
	public BuiltScreenHandler createScreenHandler(int syncID, final Player player) {
		return new ScreenHandlerBuilder("blastfurnace").player(player.getInventory()).inventory().hotbar().addInventory()
				.blockEntity(this).slot(0, 50, 27).slot(1, 50, 47).outputSlot(2, 93, 37).outputSlot(3, 113, 37)
				.energySlot(4, 8, 72).syncEnergyValue().syncCrafterValue()
				.sync(SyncedObjectTypes.INT, this::getHeat, this::setHeat)
				.syncShapeValue().addInventory().create(this, syncID);
	}

}
