/*
 * This file is part of RebornCore, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2021 TeamReborn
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

package reborncore.common.recipes;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import reborncore.common.blocks.BlockMachineBase;
import reborncore.common.crafting.RebornRecipe;
import reborncore.common.crafting.RecipeUtils;
import reborncore.common.crafting.SizedIngredient;
import reborncore.common.powerSystem.PowerAcceptorBlockEntity;
import reborncore.common.util.RebornInventory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RecipeCrafter {
	@Nullable
	public static ICrafterSoundHandler soundHandler = (firstRun, blockEntity) -> {};

	private final RecipeType<? extends RebornRecipe> recipeType;
	protected final PowerAcceptorBlockEntity machine;
	protected final RebornInventory<?> inventory;
	private final int[] inputSlots;
	private final int[] outputSlots;
	private final ItemStack[] previousInputs;
	private final List<RecipeMatch> matches = new ArrayList<>();
	private @Nullable RecipeManager recipeManager;
	private @Nullable RebornRecipe currentRecipe;

	public int currentTickTime;
	public int currentNeededTicks = 1;

	private record RecipeMatch(RebornRecipe recipe, int[] consumed, List<ItemStack> outputs) {
	}

	public RecipeCrafter(RecipeType<? extends RebornRecipe> recipeType, PowerAcceptorBlockEntity machine,
			RebornInventory<?> inventory, int[] inputSlots, int[] outputSlots) {
		this.recipeType = recipeType;
		this.machine = machine;
		this.inventory = inventory;
		this.inputSlots = inputSlots.clone();
		this.outputSlots = outputSlots.clone();
		this.previousInputs = new ItemStack[inputSlots.length];
	}

	public int[] getInputSlots() {
		return inputSlots.clone();
	}

	public void updateEntity() {
		if (!(machine.getLevel() instanceof ServerLevel level)) {
			return;
		}

		updateMatches(level.recipeAccess());

		RecipeMatch match = selectMatch();
		if (match == null) {
			currentRecipe = null;
			currentTickTime = 0;
			setActive(false);
			return;
		}

		if (currentRecipe != match.recipe()) {
			currentRecipe = match.recipe();
			currentTickTime = 0;
		}
		double speed = Math.min(machine.getSpeedMultiplier(), 0.99);
		currentNeededTicks = Math.max((int) (currentRecipe.time() * (1.0 - speed)), 1);
		long energy = Math.min(machine.getEuPerTick(currentRecipe.power()), machine.getMaxStoredPower());
		setActive(currentTickTime > 0 && energy <= machine.getStored());

		if (currentTickTime >= currentNeededTicks) {
			completeCraft(match);
		} else if (machine.tryUseExact(energy)) {
			currentTickTime++;
			if ((currentTickTime == 1 || currentTickTime % 10 == 0) && soundHandler != null && !machine.isMuffled()) {
				soundHandler.playSound(false, machine);
			}
		}
	}

	private void updateMatches(RecipeManager manager) {
		if (manager == recipeManager && !inputsChanged()) {
			return;
		}
		if (manager != recipeManager) {
			currentRecipe = null;
			recipeManager = manager;
		}

		for (int i = 0; i < inputSlots.length; i++) {
			previousInputs[i] = inventory.getItem(inputSlots[i]).copy();
		}
		matches.clear();
		collectMatches(manager, currentRecipe);
	}

	private boolean inputsChanged() {
		for (int i = 0; i < inputSlots.length; i++) {
			if (!ItemStack.matches(previousInputs[i], inventory.getItem(inputSlots[i]))) {
				return true;
			}
		}
		return false;
	}

	protected void collectMatches(RecipeManager manager, @Nullable RebornRecipe activeRecipe) {
		int[] consumed = new int[inputSlots.length];
		for (var entry : manager.getAllOfType(recipeType)) {
			tryMatch(entry.value(), consumed);
		}
	}

	protected final void tryMatch(RebornRecipe recipe, int[] consumed) {
		// Bound the search by the machine's input layout, even for data pack recipes.
		if (recipe.ingredients().size() > inputSlots.length) {
			return;
		}
		if (reserveInputs(recipe.ingredients(), 0, consumed)) {
			addMatch(recipe, consumed.clone());
			Arrays.fill(consumed, 0);
		}
	}

	// A broad ingredient can take the only stack matching a later, more specific ingredient.
	// Undo that reservation and try another slot if the rest of the recipe cannot match.
	private boolean reserveInputs(List<SizedIngredient> ingredients, int index, int[] consumed) {
		if (index == ingredients.size()) {
			return true;
		}

		SizedIngredient ingredient = ingredients.get(index);
		if (ingredient.count() <= 0) {
			return false;
		}
		for (int i = 0; i < inputSlots.length; i++) {
			ItemStack stack = previousInputs[i];
			if (stack.getCount() - consumed[i] < ingredient.count() || !ingredient.test(stack)) {
				continue;
			}
			consumed[i] += ingredient.count();
			if (reserveInputs(ingredients, index + 1, consumed)) {
				return true;
			}
			consumed[i] -= ingredient.count();
		}
		return false;
	}

	protected final void addMatch(RebornRecipe recipe, int[] consumed) {
		if (recipe.outputs().size() <= outputSlots.length) {
			List<ItemStack> outputs = recipe.outputs().stream().map(ItemStackTemplate::create).toList();
			matches.add(new RecipeMatch(recipe, consumed, outputs));
		}
	}

	private @Nullable RecipeMatch selectMatch() {
		if (matches.isEmpty() || (machine.hasMultiblock() && !machine.isShapeValid())) {
			return null;
		}

		// Prefer a combination over a recipe that uses just one of its inputs.
		RecipeMatch best = null;
		for (RecipeMatch match : matches) {
			RebornRecipe recipe = match.recipe();
			if (best != null && recipe.ingredients().size() <= best.recipe().ingredients().size()) {
				continue;
			}
			boolean fullyPowered = recipe == currentRecipe && currentTickTime >= currentNeededTicks;
			if (!fullyPowered && recipe.power() > machine.getEnergy()) {
				continue;
			}
			if (recipe.canCraft(machine) && canFitOutputs(match)) {
				best = match;
			}
		}
		return best;
	}

	private boolean canFitOutputs(RecipeMatch match) {
		for (int i = 0; i < match.outputs().size(); i++) {
			ItemStack output = match.outputs().get(i);
			ItemStack existing = inventory.getItem(outputSlots[i]);
			if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, output)) {
				return false;
			}
			if (existing.getCount() + output.getCount() > inventory.getMaxStackSize(output)) {
				return false;
			}
		}
		return true;
	}

	private void completeCraft(RecipeMatch match) {
		if (!match.recipe().onCraft(machine)) {
			return;
		}

		for (int i = 0; i < inputSlots.length; i++) {
			int count = match.consumed()[i];
			if (count > 0) {
				inventory.shrinkSlot(inputSlots[i], count);
			}
		}
		for (int i = 0; i < match.outputs().size(); i++) {
			fitStack(match.outputs().get(i), outputSlots[i]);
		}
		currentTickTime = 0;
		currentRecipe = null;
		// Automation can refill a consumed stack before the next tick.
		recipeManager = null;
	}

	protected void fitStack(ItemStack output, int slot) {
		int count = inventory.getItem(slot).getCount() + output.getCount();
		inventory.setItem(slot, output.copyWithCount(count));
	}

	private void setActive(boolean active) {
		BlockPos pos = machine.getBlockPos();
		BlockState state = machine.getBlockState();
		if (state.getBlock() instanceof BlockMachineBase block && active != state.getValue(BlockMachineBase.ACTIVE)) {
			block.setActive(active, machine.getLevel(), pos);
			machine.getLevel().sendBlockUpdated(pos, state, machine.getLevel().getBlockState(pos), 3);
		}
	}

	public boolean isStackValidInput(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		for (var entry : RecipeUtils.getRecipeEntries(machine.getLevel(), recipeType)) {
			for (SizedIngredient ingredient : entry.value().ingredients()) {
				if (ingredient.ingredient().test(stack)) {
					return true;
				}
			}
		}
		return false;
	}

	public void read(ValueInput view) {
		// Older worlds used "Crater".
		view.child("Crafter").or(() -> view.child("Crater"))
			.ifPresent(data -> currentTickTime = data.getIntOr("currentTickTime", 0));

		if (machine.getLevel() != null && machine.getLevel().isClientSide()) {
			machine.getLevel().sendBlockUpdated(machine.getBlockPos(), machine.getBlockState(), machine.getBlockState(), 3);
		}
	}

	public void write(ValueOutput view) {
		view.child("Crafter").putDouble("currentTickTime", currentTickTime);
	}
}
