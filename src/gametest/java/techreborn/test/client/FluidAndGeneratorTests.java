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

package techreborn.test.client;

import java.util.List;

import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import reborncore.common.fluid.FluidUtils;
import techreborn.blockentity.generator.BaseFluidGeneratorBlockEntity;
import techreborn.blockentity.machine.tier2.PumpBlockEntity;
import techreborn.blockentity.storage.fluid.TankUnitBaseBlockEntity;
import techreborn.init.ModFluids;
import techreborn.init.TRContent;

final class FluidAndGeneratorTests {
	private static final BlockPos MACHINE_POS = ClientTestHarness.INTERACTION_POS;
	private static final List<GeneratorCase> GENERATORS = List.of(
		new GeneratorCase("diesel", TRContent.Machine.DIESEL_GENERATOR.block, TRContent.Cells.DIESEL),
		new GeneratorCase("gas-turbine", TRContent.Machine.GAS_TURBINE.block, TRContent.Cells.HYDROGEN),
		new GeneratorCase("semi-fluid", TRContent.Machine.SEMI_FLUID_GENERATOR.block, TRContent.Cells.BIOFUEL),
		new GeneratorCase("thermal", TRContent.Machine.THERMAL_GENERATOR.block, TRContent.Cells.LAVA),
		new GeneratorCase("plasma", TRContent.Machine.PLASMA_GENERATOR.block, TRContent.Cells.HELIUMPLASMA)
	);

	private FluidAndGeneratorTests() {
	}

	static void run(ClientTestHarness test) {
		testFluidVisibility(test);
		testOilAndCompressedAir(test);
		testItemsFloatInOil(test);
		testContainerChecksDuringTransfer(test);
		testTankCellInteractions(test);
		testPumpCollectsSourceFluid(test);
		testFluidGeneratorLifecycle(test);
		testGeneratorRejectsWrongFluid(test);
	}

	private static void testFluidVisibility(ClientTestHarness test) {
		test.resetTestState();
		BlockPos feet = ClientTestHarness.PLAYER_POS;
		BlockPos target = feet.east(4).above();
		test.setBlock(target, Blocks.GOLD_BLOCK);
		for (ModFluids fluid : List.of(ModFluids.OIL, ModFluids.CARBON, ModFluids.DIESEL,
				ModFluids.ELECTROLYZED_WATER, ModFluids.COMPRESSED_AIR)) {
			test.setBlock(feet, fluid.getBlock());
			test.setBlock(feet.above(), fluid.getBlock());
			test.screenshot(target, "fluid-visibility-" + fluid.getName());
			test.assertLevelRenderState(state -> {
				var overlay = state.playerRenderState.waterOverlay;
				return overlay != null && ARGB.transparent(overlay.color()) == fluid.getFluid().getFluidSettings().getFogColor();
			}, "Wrong submerged overlay in " + fluid);
			if (fluid == ModFluids.OIL) {
				test.assertLevelRenderState(state -> state.cameraRenderState.fogData.environmentalEnd <= 2,
					"Oil should obscure blocks more than two blocks away");
			}
		}

		test.setBlock(feet.above(), Blocks.AIR);
		test.waitTicks(3);
		test.assertLevelRenderState(state -> state.playerRenderState.waterOverlay == null,
			"Fluid overlay remained above the surface");
	}

	private static void testOilAndCompressedAir(ClientTestHarness test) {
		test.resetTestState();
		test.runCommand("gamemode survival @a");
		BlockPos pos = ClientTestHarness.PLAYER_POS;
		test.setBlock(pos, ModFluids.OIL.getBlock());
		test.setBlock(pos.above(), ModFluids.OIL.getBlock());
		test.waitForServer(server -> {
			var player = server.getPlayerList().getPlayers().getFirst();
			return player.isEyeInFluid(ModFluids.OIL.getFluid().getFluidKey())
				&& player.getAirSupply() < player.getMaxAirSupply();
		}, 20, "Submerged player did not lose air in oil");
		test.assertServer(server -> {
			var player = server.getPlayerList().getPlayers().getFirst();
			return player.isInFloatableFluid() && !player.isInSwimmableLiquid();
		}, "Oil should support floating without sprint swimming");

		test.setBlock(pos, ModFluids.COMPRESSED_AIR.getBlock());
		test.setBlock(pos.above(), ModFluids.COMPRESSED_AIR.getBlock());
		test.waitForServer(server -> {
			var player = server.getPlayerList().getPlayers().getFirst();
			return player.isEyeInFluid(ModFluids.COMPRESSED_AIR.getFluid().getFluidKey())
				&& player.getAirSupply() == player.getMaxAirSupply();
		}, 20, "Player did not recover air in compressed air");
		test.waitTicks(3);
		test.jumpWithInput();
		test.assertServer(server -> server.getPlayerList().getPlayers().getFirst().getY() > pos.getY() + 1,
			"Player could not jump a block high in compressed air");
		test.waitForServer(server -> server.getPlayerList().getPlayers().getFirst().onGround(), 30,
			"Player did not land in compressed air");
	}

	private static void testItemsFloatInOil(ClientTestHarness test) {
		test.resetTestState();
		BlockPos pos = MACHINE_POS.east(2);
		test.setBlock(pos, ModFluids.OIL.getBlock());
		double startY = pos.getY() + 0.25;
		test.onServer(server -> {
			var level = ClientTestHarness.level(server);
			level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, startY, pos.getZ() + 0.5,
				new ItemStack(Items.IRON_INGOT), 0, 0, 0));
		});
		test.waitForServer(server -> !ClientTestHarness.level(server).getEntitiesOfClass(ItemEntity.class,
			new AABB(pos), item -> item.getItem().is(Items.IRON_INGOT) && item.getY() > startY).isEmpty(),
			20, "Submerged iron ingot did not rise in oil");
	}

	private static void testContainerChecksDuringTransfer(ClientTestHarness test) {
		test.onServer(server -> {
			ItemStack waterCell = TRContent.Cells.WATER.getStack();
			try (Transaction transaction = Transaction.openOuter()) {
				if (!FluidUtils.isContainerEmpty(TRContent.Cells.EMPTY.getStack())) {
					throw new AssertionError("Empty cell should accept fluid");
				}
				if (FluidUtils.isContainerEmpty(waterCell) || FluidUtils.isContainerEmpty(new ItemStack(Items.STICK))) {
					throw new AssertionError("Only empty fluid containers should be classified as empty");
				}
				if (!FluidUtils.containsMatchingFluid(waterCell, fluid -> fluid == Fluids.WATER)) {
					throw new AssertionError("Expected water in the cell during a transfer");
				}
			}
		});
	}

	private static void testTankCellInteractions(ClientTestHarness test) {
		test.resetTestState();
		test.placeWithInput(MACHINE_POS, TRContent.TankUnit.BASIC.block);
		test.useBlockWithItem(MACHINE_POS, TRContent.Cells.WATER.getStack());
		test.assertServer(server -> {
			TankUnitBaseBlockEntity tank = ClientTestHarness.requireBlockEntity(server, MACHINE_POS,
				TankUnitBaseBlockEntity.class);
			return tank.getTank().getFluid() == Fluids.WATER
				&& tank.getTank().getFluidAmount().equals(reborncore.common.fluid.FluidValue.BUCKET);
		}, "Water cell input did not fill the tank by one bucket");
		test.useBlockWithItem(MACHINE_POS, TRContent.Cells.LAVA.getStack());
		test.assertServer(server -> {
			TankUnitBaseBlockEntity tank = ClientTestHarness.requireBlockEntity(server, MACHINE_POS,
				TankUnitBaseBlockEntity.class);
			return tank.getTank().getFluid() == Fluids.WATER
				&& tank.getTank().getFluidAmount().equals(reborncore.common.fluid.FluidValue.BUCKET);
		}, "Tank accepted an incompatible fluid into existing water");
		test.openUi(MACHINE_POS, TankUnitBaseBlockEntity.class, "fluid-tank-real-cell-input-and-rejection");
	}

	private static void testPumpCollectsSourceFluid(ClientTestHarness test) {
		test.clearTestArea();
		test.placeWithInput(MACHINE_POS, TRContent.Machine.PUMP.block);
		test.setBlock(MACHINE_POS.above(), TRContent.SolarPanels.CREATIVE.block);
		test.setBlock(MACHINE_POS.below(), Blocks.WATER);
		test.onServer(server -> {
			PumpBlockEntity pump = ClientTestHarness.requireBlockEntity(server, MACHINE_POS, PumpBlockEntity.class);
			pump.setRange(PumpBlockEntity.DEFAULT_RANGE - 1);
			pump.setRange(PumpBlockEntity.DEFAULT_RANGE);
		});
		test.waitForServer(server -> {
			PumpBlockEntity pump = ClientTestHarness.requireBlockEntity(server, MACHINE_POS, PumpBlockEntity.class);
			return pump.getTank().getFluid() == Fluids.WATER
				&& pump.getTank().getFluidAmount().equalOrMoreThan(reborncore.common.fluid.FluidValue.BUCKET)
				&& ClientTestHarness.level(server).getBlockState(MACHINE_POS.below()).is(Blocks.COBBLESTONE);
		}, 180, "Pump did not collect and replace a water source");
		test.openUi(MACHINE_POS, PumpBlockEntity.class, "fluid-pump-collected-water-source");
	}

	private static void testFluidGeneratorLifecycle(ClientTestHarness test) {
		for (GeneratorCase generatorCase : GENERATORS) {
			test.clearTestArea();
			test.placeWithInput(MACHINE_POS, generatorCase.block());
			test.onServer(server -> {
				BaseFluidGeneratorBlockEntity generator = ClientTestHarness.requireBlockEntity(server, MACHINE_POS,
					BaseFluidGeneratorBlockEntity.class);
				generator.inventory.setItem(0, generatorCase.fuel().getStack());
				generator.setChanged();
			});
			test.waitForServer(server -> {
				BaseFluidGeneratorBlockEntity generator = ClientTestHarness.requireBlockEntity(server, MACHINE_POS,
					BaseFluidGeneratorBlockEntity.class);
				return generator.getStored() > 0
					&& generator.inventory.getItem(1).is(TRContent.Cells.EMPTY.asItem())
					&& !generator.tank.isEmpty();
			}, 40, generatorCase.name() + " generator did not consume its valid fluid cell");
			test.openUi(MACHINE_POS, BaseFluidGeneratorBlockEntity.class, "generator-" + generatorCase.name() + "-active");
		}
	}

	private static void testGeneratorRejectsWrongFluid(ClientTestHarness test) {
		test.clearTestArea();
		test.setBlock(MACHINE_POS, TRContent.Machine.DIESEL_GENERATOR.block);
		test.onServer(server -> {
			BaseFluidGeneratorBlockEntity generator = ClientTestHarness.requireBlockEntity(server, MACHINE_POS,
				BaseFluidGeneratorBlockEntity.class);
			generator.inventory.setItem(0, TRContent.Cells.WATER.getStack());
			generator.setChanged();
		});
		test.waitTicks(30);
		test.assertServer(server -> {
			BaseFluidGeneratorBlockEntity generator = ClientTestHarness.requireBlockEntity(server, MACHINE_POS,
				BaseFluidGeneratorBlockEntity.class);
			return generator.getStored() == 0
				&& generator.tank.isEmpty()
				&& generator.inventory.getItem(0).is(TRContent.Cells.WATER.asItem());
		}, "Diesel generator accepted water as fuel");
		test.openUi(MACHINE_POS, BaseFluidGeneratorBlockEntity.class, "odd-generator-rejected-water-cell");
	}

	private record GeneratorCase(String name, Block block, TRContent.Cells fuel) {
	}
}
