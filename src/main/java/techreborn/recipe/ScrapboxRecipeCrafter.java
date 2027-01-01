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

package techreborn.recipe;

import com.google.common.collect.Iterables;
import net.minecraft.world.item.crafting.RecipeManager;
import org.jspecify.annotations.Nullable;
import reborncore.common.crafting.RebornRecipe;
import reborncore.common.powerSystem.PowerAcceptorBlockEntity;
import reborncore.common.recipes.RecipeCrafter;
import reborncore.common.util.RebornInventory;
import techreborn.init.ModRecipes;

public class ScrapboxRecipeCrafter extends RecipeCrafter {
	public ScrapboxRecipeCrafter(PowerAcceptorBlockEntity machine, RebornInventory<?> inventory) {
		super(ModRecipes.SCRAPBOX, machine, inventory, new int[]{0}, new int[]{1});
	}

	@Override
	protected void collectMatches(RecipeManager manager, @Nullable RebornRecipe activeRecipe) {
		if (activeRecipe != null) {
			tryMatch(activeRecipe, new int[1]);
			return;
		}
		var recipes = manager.getAllOfType(ModRecipes.SCRAPBOX);
		if (!recipes.isEmpty() && !inventory.getItem(0).isEmpty()) {
			int index = machine.getLevel().getRandom().nextInt(recipes.size());
			tryMatch(Iterables.get(recipes, index).value(), new int[1]);
		}
	}
}
