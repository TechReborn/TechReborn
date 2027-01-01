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

package techreborn.blockentity.generator;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;
import reborncore.api.IToolDrop;
import reborncore.api.blockentity.InventoryProvider;
import reborncore.common.blockentity.MachineBaseBlockEntity;
import reborncore.common.blocks.BlockMachineBase;
import reborncore.common.crafting.RecipeUtils;
import reborncore.common.fluid.FluidUtils;
import reborncore.common.fluid.FluidValue;
import reborncore.common.powerSystem.PowerAcceptorBlockEntity;
import reborncore.common.util.RebornInventory;
import reborncore.common.util.Tank;
import techreborn.recipe.recipes.FluidGeneratorRecipe;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class BaseFluidGeneratorBlockEntity extends PowerAcceptorBlockEntity implements IToolDrop, InventoryProvider {
	private final int euTick;
	private final RecipeType<FluidGeneratorRecipe> recipeType;
	private int ticksSinceLastChange;
	public final Tank tank;
	public final RebornInventory<?> inventory;
	protected long lastOutput = 0;
	private FluidGeneratorRecipe currentRecipe = null;

	/*
	 * We use this to keep track of fractional fluid units, allowing us to hit
	 * our eu/bucket targets while still only ever removing integer fluid unit
	 * amounts.
	 */
	double pendingWithdraw = 0.0;

	public BaseFluidGeneratorBlockEntity(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState state, RecipeType<FluidGeneratorRecipe> type, String blockEntityName, FluidValue tankCapacity, int euTick) {
		super(blockEntityType, pos, state);
		tank = new Tank(blockEntityName, tankCapacity);
		inventory = new RebornInventory<>(3, blockEntityName, 64, this);
		this.euTick = euTick;
		this.recipeType = type;
		this.ticksSinceLastChange = 0;
	}

	@Override
	public void tick(Level level, BlockPos pos, BlockState state, MachineBaseBlockEntity blockEntity) {
		super.tick(level, pos, state, blockEntity);
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}

		ticksSinceLastChange++;

		// Check cells input slot 2 time per second
		if (ticksSinceLastChange >= 10) {
			ItemStack inputStack = inventory.getItem(0);
			if (!inputStack.isEmpty()) {
				if (FluidUtils.containsMatchingFluid(inputStack, f -> getRecipeForFluid(f) != null)) {
					FluidUtils.drainContainers(tank, inventory, 0, 1);
				} else {
					FluidUtils.fillContainers(tank, inventory, 0, 1);
				}
			}

			ticksSinceLastChange = 0;
		}

		if (!tank.getFluidAmount().isEmpty()) {
			if (currentRecipe == null || !FluidUtils.fluidEquals(currentRecipe.getFluid(), tank.getFluid()))
				currentRecipe = getRecipeForFluid(tank.getFluid());

			if (currentRecipe != null) {
				final int euPerBucket = currentRecipe.power() * 1000;

				// Make sure to calculate the fluid used per tick based on the underlying fluid unit (droplets)
				final float fluidPerTick = euTick / (euPerBucket / (float) FluidConstants.BUCKET);

				if (tryAddingEnergy(euTick)) {
					pendingWithdraw += fluidPerTick;
					final int currentWithdraw = (int) pendingWithdraw;
					pendingWithdraw -= currentWithdraw;
					tank.modifyFluid(fluidInstance -> fluidInstance.subtractAmount(new FluidValue(currentWithdraw)));
					lastOutput = serverLevel.getGameTime();
				}
			}
		}

		if (serverLevel.getGameTime() - lastOutput < 30 && !isActive()) {
			serverLevel.setBlockAndUpdate(pos, serverLevel.getBlockState(pos).setValue(BlockMachineBase.ACTIVE, true));
		} else if (serverLevel.getGameTime() - lastOutput > 30 && isActive()) {
			serverLevel.setBlockAndUpdate(pos, serverLevel.getBlockState(pos).setValue(BlockMachineBase.ACTIVE, false));
		}
	}

	public int getProgressScaled(int scale) {
		if (isActive()) {
			return ticksSinceLastChange * scale;
		}
		return 0;
	}

	protected boolean tryAddingEnergy(int amount) {
		if (getFreeSpace() > 0) {
			addEnergy(amount);
			return true;
		}

		return false;
	}

	public List<FluidGeneratorRecipe> getRecipes() {
		return RecipeUtils.getRecipes(level, recipeType);
	}

	@Nullable
	public FluidGeneratorRecipe getRecipeForFluid(Fluid fluid) {
		for (FluidGeneratorRecipe recipe : getRecipes()) {
			if (recipe.getFluid() == fluid) {
				return recipe;
			}
		}

		return null;
	}

	@Override
	public long getBaseMaxOutput() {
		return euTick;
	}

	@Override
	public long getBaseMaxInput() {
		return 0;
	}

	@Override
	public boolean canAcceptEnergy(@Nullable Direction side) {
		return false;
	}

	@Override
	public RebornInventory<?> getInventory() {
		return inventory;
	}

	@Override
	public void loadAdditional(ValueInput view) {
		super.loadAdditional(view);
		tank.read(view);
	}

	@Override
	public void saveAdditional(ValueOutput view) {
		super.saveAdditional(view);
		tank.write(view);
	}

	@Override
	public boolean canBeUpgraded() {
		return false;
	}

	public int getTicksSinceLastChange() {
		return ticksSinceLastChange;
	}

	public void setTicksSinceLastChange(int ticksSinceLastChange) {
		this.ticksSinceLastChange = ticksSinceLastChange;
	}

	public FluidValue getTankAmount() {
		return tank.getFluidAmount();
	}

	public void setTankAmount(FluidValue amount) {
		tank.setFluidAmount(amount);
	}

	@Nullable
	@Override
	public Tank getTank() {
		return tank;
	}
}
