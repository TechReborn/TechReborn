/*
 * This file is part of TechReborn, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2026 TechReborn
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

package techreborn.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import techreborn.blockentity.machine.GenericMachineBlockEntity;
import techreborn.init.TRContent;

public class RecipeCrafterTests {
	private static final BlockPos POS = new BlockPos(0, 1, 0);

	@GameTest
	public void overlappingIngredients(GameTestHelper helper) {
		helper.setBlock(POS, TRContent.Machine.ALLOY_SMELTER.block);
		var smelter = helper.getBlockEntity(POS, GenericMachineBlockEntity.class);
		smelter.setEnergy(smelter.getMaxStoredPower());
		smelter.inventory.setItem(0, new ItemStack(Items.OAK_PLANKS, 2));

		helper.runAfterDelay(5, () -> {
			helper.assertTrue(smelter.inventory.getItem(0).getCount() == 2 && smelter.inventory.getItem(2).isEmpty(),
				"Two oak planks cannot satisfy both the plank and the two oak planks");
			smelter.inventory.setItem(1, new ItemStack(Items.BIRCH_PLANKS));
		});
		helper.succeedWhen(() -> {
			helper.assertTrue(smelter.inventory.getItem(2).is(Items.STICK), "Expected a stick");
			helper.assertTrue(smelter.inventory.getItem(0).isEmpty() && smelter.inventory.getItem(1).isEmpty(),
				"The smelter must use birch for the generic plank and reserve both oak planks");
		});
	}

	@GameTest
	public void exactEnergy(GameTestHelper helper) {
		helper.setBlock(POS, TRContent.Machine.ALLOY_SMELTER.block);
		var smelter = helper.getBlockEntity(POS, GenericMachineBlockEntity.class);
		smelter.setEnergy(2);
		smelter.inventory.setItem(0, new ItemStack(Items.OAK_PLANKS, 4));
		helper.succeedWhen(() -> {
			helper.assertTrue(smelter.inventory.getItem(2).is(Items.STICK), "Two ticks of power should finish the recipe");
			helper.assertTrue(smelter.inventory.getItem(0).getCount() == 1, "Expected three planks consumed from one stack");
			helper.assertTrue(smelter.getStored() == 0, "The recipe should use exactly two energy");
		});
	}

	@GameTest(maxTicks = 40)
	public void recycler(GameTestHelper helper) {
		helper.setBlock(POS, TRContent.Machine.RECYCLER.block);
		var recycler = helper.getBlockEntity(POS, GenericMachineBlockEntity.class);
		recycler.setEnergy(recycler.getMaxStoredPower());
		recycler.inventory.setItem(0, new ItemStack(Items.COBBLESTONE));
		helper.succeedWhen(() -> helper.assertTrue(recycler.inventory.getItem(0).isEmpty(), "Recycler did not consume cobblestone"));
	}

	@GameTest(maxTicks = 60)
	public void consecutiveScrapBoxes(GameTestHelper helper) {
		helper.setBlock(POS, TRContent.Machine.SCRAPBOXINATOR.block);
		var machine = helper.getBlockEntity(POS, GenericMachineBlockEntity.class);
		machine.setEnergy(machine.getMaxStoredPower());
		machine.inventory.setItem(0, new ItemStack(TRContent.SCRAP_BOX, 2));
		helper.runAfterDelay(30, () -> {
			helper.assertTrue(machine.inventory.getItem(0).getCount() == 1, "Expected one remaining scrap box");
			helper.assertTrue(!machine.inventory.getItem(1).isEmpty(), "Missing first scrap box output");
			machine.inventory.setItem(1, ItemStack.EMPTY);
		});
		helper.succeedWhen(() -> {
			helper.assertTrue(machine.inventory.getItem(0).isEmpty(), "Second scrap box was not consumed");
			helper.assertTrue(!machine.inventory.getItem(1).isEmpty(), "Missing second scrap box output");
		});
	}
}
