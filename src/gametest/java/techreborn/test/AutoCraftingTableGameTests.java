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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import techreborn.blockentity.machine.tier1.AutoCraftingTableBlockEntity;
import techreborn.init.ModFluids;
import techreborn.init.TRContent;

public class AutoCraftingTableGameTests {
	private static final BlockPos TABLE_POS = new BlockPos(0, 1, 0);
	private static final int OUTPUT_SLOT = AutoCraftingTableBlockEntity.CRAFTING_AREA;
	private static final int EXTRA_OUTPUT_SLOT = AutoCraftingTableBlockEntity.CRAFTING_AREA + 1;
	private static final int[] RING_SLOTS = {0, 1, 2, 3, 5, 6, 7, 8};

	@GameTest(maxTicks = 100)
	public void carbonFiberFromCellsReturnsEmptyCells(GameTestHelper helper) {
		AutoCraftingTableBlockEntity table = setupTable(helper);
		fillRing(table, TRContent.Cells.CARBON.asItem(), 1);

		helper.runAfterDelay(20, () -> {
			assertStack(helper, table.inventory.getItem(OUTPUT_SLOT), TRContent.Parts.CARBON_FIBER.asItem(), 1, "main output");
			assertStack(helper, table.inventory.getItem(EXTRA_OUTPUT_SLOT), TRContent.Cells.EMPTY.asItem(), 8, "extra output");
			assertRingEmpty(helper, table);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 100)
	public void carbonFiberFromBucketsReturnsEmptyBucketsWithoutDoubling(GameTestHelper helper) {
		AutoCraftingTableBlockEntity table = setupTable(helper);
		fillRing(table, ModFluids.CARBON.getBucket(), 1);

		helper.runAfterDelay(20, () -> {
			assertStack(helper, table.inventory.getItem(OUTPUT_SLOT), TRContent.Parts.CARBON_FIBER.asItem(), 1, "main output");
			assertStack(helper, table.inventory.getItem(EXTRA_OUTPUT_SLOT), Items.BUCKET, 8, "extra output");
			assertRingEmpty(helper, table);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 100)
	public void multipleCraftsAccumulateEmptyCellsAndStopAtMaxStackSize(GameTestHelper helper) {
		AutoCraftingTableBlockEntity table = setupTable(helper);
		// Empty cells stack to 16; 3 carbon cells per slot can craft 2 times (16 empty cells) then must block.
		fillRing(table, TRContent.Cells.CARBON.asItem(), 3);

		helper.runAfterDelay(40, () -> {
			assertStack(helper, table.inventory.getItem(OUTPUT_SLOT), TRContent.Parts.CARBON_FIBER.asItem(), 2, "main output");
			assertStack(helper, table.inventory.getItem(EXTRA_OUTPUT_SLOT), TRContent.Cells.EMPTY.asItem(), 16, "extra output");
			assertRingCounts(helper, table, TRContent.Cells.CARBON.asItem(), 1);
			helper.assertValueEqual(table.getProgress(), 0, "progress while extra output full");

			// Simulating extracting the 16 Empty Cells should allow the 3rd craft to resume and finish cleanly.
			table.inventory.setItem(EXTRA_OUTPUT_SLOT, ItemStack.EMPTY);
			helper.runAfterDelay(20, () -> {
				assertStack(helper, table.inventory.getItem(OUTPUT_SLOT), TRContent.Parts.CARBON_FIBER.asItem(), 3, "main output after resume");
				assertStack(helper, table.inventory.getItem(EXTRA_OUTPUT_SLOT), TRContent.Cells.EMPTY.asItem(), 8, "extra output after resume");
				assertRingEmpty(helper, table);
				helper.succeed();
			});
		});
	}

	@GameTest(maxTicks = 100)
	public void partialExtraOutputOverflowBlocksWithoutConsumingCells(GameTestHelper helper) {
		AutoCraftingTableBlockEntity table = setupTable(helper);
		fillRing(table, TRContent.Cells.CARBON.asItem(), 1);
		// 12 + 8 = 20 > 16 max stack size for Empty Cells
		table.inventory.setItem(EXTRA_OUTPUT_SLOT, TRContent.Cells.EMPTY.getStack(12));

		helper.runAfterDelay(30, () -> {
			helper.assertTrue(table.inventory.getItem(OUTPUT_SLOT).isEmpty(), "Expected main output to remain empty");
			assertStack(helper, table.inventory.getItem(EXTRA_OUTPUT_SLOT), TRContent.Cells.EMPTY.asItem(), 12, "extra output");
			assertRingCounts(helper, table, TRContent.Cells.CARBON.asItem(), 1);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 100)
	public void incompatibleExtraOutputBlocksWithoutConsumingCells(GameTestHelper helper) {
		AutoCraftingTableBlockEntity table = setupTable(helper);
		fillRing(table, TRContent.Cells.CARBON.asItem(), 1);
		table.inventory.setItem(EXTRA_OUTPUT_SLOT, new ItemStack(Items.DIAMOND));

		helper.runAfterDelay(30, () -> {
			helper.assertTrue(table.inventory.getItem(OUTPUT_SLOT).isEmpty(), "Expected main output to remain empty");
			assertStack(helper, table.inventory.getItem(EXTRA_OUTPUT_SLOT), Items.DIAMOND, 1, "extra output");
			assertRingCounts(helper, table, TRContent.Cells.CARBON.asItem(), 1);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 100)
	public void mixedDistinctRemaindersBlockWithoutConsumingInputs(GameTestHelper helper) {
		AutoCraftingTableBlockEntity table = setupTable(helper);
		// 4 Carbon Cells + 4 Carbon Buckets yield 2 distinct remainder types (Empty Cell and Empty Bucket).
		for (int i = 0; i < 4; i++) {
			table.inventory.setItem(RING_SLOTS[i], TRContent.Cells.CARBON.getStack());
		}
		for (int i = 4; i < 8; i++) {
			table.inventory.setItem(RING_SLOTS[i], new ItemStack(ModFluids.CARBON.getBucket()));
		}

		helper.runAfterDelay(30, () -> {
			helper.assertTrue(table.inventory.getItem(OUTPUT_SLOT).isEmpty(), "Expected main output to remain empty");
			helper.assertTrue(table.inventory.getItem(EXTRA_OUTPUT_SLOT).isEmpty(), "Expected extra output to remain empty");
			for (int i = 0; i < 4; i++) {
				assertStack(helper, table.inventory.getItem(RING_SLOTS[i]), TRContent.Cells.CARBON.asItem(), 1, "cell slot " + RING_SLOTS[i]);
			}
			for (int i = 4; i < 8; i++) {
				assertStack(helper, table.inventory.getItem(RING_SLOTS[i]), ModFluids.CARBON.getBucket(), 1, "bucket slot " + RING_SLOTS[i]);
			}
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 100)
	public void nonRemainderRecipeNotBlockedByExistingExtraOutput(GameTestHelper helper) {
		AutoCraftingTableBlockEntity table = setupTable(helper);
		// Carbon Fiber from 4 Coal Dust has no crafting remainder.
		for (int slot : new int[]{1, 3, 5, 7}) {
			table.inventory.setItem(slot, TRContent.Dusts.COAL.getStack());
		}
		table.inventory.setItem(EXTRA_OUTPUT_SLOT, TRContent.Cells.EMPTY.getStack(8));

		helper.runAfterDelay(20, () -> {
			assertStack(helper, table.inventory.getItem(OUTPUT_SLOT), TRContent.Parts.CARBON_FIBER.asItem(), 1, "main output");
			assertStack(helper, table.inventory.getItem(EXTRA_OUTPUT_SLOT), TRContent.Cells.EMPTY.asItem(), 8, "extra output");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 100)
	public void lockedModeWithCarbonCellsPreservesTemplateAndReturnsCells(GameTestHelper helper) {
		AutoCraftingTableBlockEntity table = setupTable(helper);
		table.locked = true;
		fillRing(table, TRContent.Cells.CARBON.asItem(), 2);

		helper.runAfterDelay(30, () -> {
			assertStack(helper, table.inventory.getItem(OUTPUT_SLOT), TRContent.Parts.CARBON_FIBER.asItem(), 1, "main output");
			assertStack(helper, table.inventory.getItem(EXTRA_OUTPUT_SLOT), TRContent.Cells.EMPTY.asItem(), 8, "extra output");
			assertRingCounts(helper, table, TRContent.Cells.CARBON.asItem(), 1);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 100)
	public void carbonFiberFromBucketsOverflowBlocksWithoutConsuming(GameTestHelper helper) {
		AutoCraftingTableBlockEntity table = setupTable(helper);
		fillRing(table, ModFluids.CARBON.getBucket(), 1);
		// 12 + 8 = 20 > 16 max stack size for Empty Buckets
		table.inventory.setItem(EXTRA_OUTPUT_SLOT, new ItemStack(Items.BUCKET, 12));

		helper.runAfterDelay(30, () -> {
			helper.assertTrue(table.inventory.getItem(OUTPUT_SLOT).isEmpty(), "Expected main output to remain empty");
			assertStack(helper, table.inventory.getItem(EXTRA_OUTPUT_SLOT), Items.BUCKET, 12, "extra output");
			assertRingCounts(helper, table, ModFluids.CARBON.getBucket(), 1);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 100)
	public void singleFluidCellRecipeReturnsOneEmptyCell(GameTestHelper helper) {
		AutoCraftingTableBlockEntity table = setupTable(helper);
		// Water Coolant Cell 10k: 4 Tin Ingots + 1 Water Cell -> 2 Water Coolant Cells + 1 Empty Cell
		for (int slot : new int[]{1, 3, 5, 7}) {
			table.inventory.setItem(slot, TRContent.Ingots.TIN.getStack());
		}
		table.inventory.setItem(4, TRContent.Cells.WATER.getStack());

		helper.runAfterDelay(20, () -> {
			assertStack(helper, table.inventory.getItem(OUTPUT_SLOT), TRContent.NuclearReactorComponents.WATER_COOLANT_CELL_10K.asItem(), 2, "main output");
			assertStack(helper, table.inventory.getItem(EXTRA_OUTPUT_SLOT), TRContent.Cells.EMPTY.asItem(), 1, "extra output");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 100)
	public void multiFluidCellRecipeReturnsMergedEmptyCells(GameTestHelper helper) {
		AutoCraftingTableBlockEntity table = setupTable(helper);
		// NaK Coolant Cell 60k: ['TST', 'PCP', 'TST'] -> 2 Sodium Cells + 2 Potassium Cells + 4 Tin + 1 Water Coolant Cell 10k -> 4 Empty Cells
		for (int slot : new int[]{0, 2, 6, 8}) {
			table.inventory.setItem(slot, TRContent.Ingots.TIN.getStack());
		}
		table.inventory.setItem(1, TRContent.Cells.SODIUM.getStack());
		table.inventory.setItem(7, TRContent.Cells.SODIUM.getStack());
		table.inventory.setItem(3, TRContent.Cells.POTASSIUM.getStack());
		table.inventory.setItem(5, TRContent.Cells.POTASSIUM.getStack());
		table.inventory.setItem(4, TRContent.NuclearReactorComponents.WATER_COOLANT_CELL_10K.getStack());

		helper.runAfterDelay(20, () -> {
			assertStack(helper, table.inventory.getItem(OUTPUT_SLOT), TRContent.NuclearReactorComponents.NAK_COOLANT_CELL_60K.asItem(), 1, "main output");
			assertStack(helper, table.inventory.getItem(EXTRA_OUTPUT_SLOT), TRContent.Cells.EMPTY.asItem(), 4, "extra output");
			helper.succeed();
		});
	}

	private static AutoCraftingTableBlockEntity setupTable(GameTestHelper helper) {
		helper.setBlock(TABLE_POS, TRContent.Machine.AUTO_CRAFTING_TABLE.block);
		helper.setBlock(TABLE_POS.above(), TRContent.SolarPanels.CREATIVE.block);
		AutoCraftingTableBlockEntity table = helper.getBlockEntity(TABLE_POS, AutoCraftingTableBlockEntity.class);
		table.setEnergy(table.getMaxStoredPower());
		for (int slot = 0; slot < table.getUpgradeInventory().getContainerSize(); slot++) {
			table.getUpgradeInventory().setItem(slot, new ItemStack(TRContent.Upgrades.OVERCLOCKER));
		}
		table.setChanged();
		return table;
	}

	private static void fillRing(AutoCraftingTableBlockEntity table, Item item, int count) {
		for (int slot : RING_SLOTS) {
			table.inventory.setItem(slot, new ItemStack(item, count));
		}
		table.setChanged();
	}

	private static void assertStack(GameTestHelper helper, ItemStack actual, Item expectedItem, int expectedCount, String label) {
		helper.assertTrue(
			actual.is(expectedItem) && actual.getCount() == expectedCount,
			"Expected " + expectedCount + "x " + expectedItem + " in " + label + ", got " + actual.getCount() + "x " + actual.getItem()
		);
	}

	private static void assertRingEmpty(GameTestHelper helper, AutoCraftingTableBlockEntity table) {
		for (int slot : RING_SLOTS) {
			helper.assertTrue(table.inventory.getItem(slot).isEmpty(), "Expected crafting slot " + slot + " to be empty");
		}
	}

	private static void assertRingCounts(GameTestHelper helper, AutoCraftingTableBlockEntity table, Item expectedItem, int expectedCount) {
		for (int slot : RING_SLOTS) {
			assertStack(helper, table.inventory.getItem(slot), expectedItem, expectedCount, "crafting slot " + slot);
		}
	}
}
