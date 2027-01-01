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

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;

// Run tests using ./gradlew runClientGametest
public class TechRebornClientTests implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		TestWorldSave worldSave;
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			ClientTestHarness test = new ClientTestHarness(context, singleplayer.getServer());
			UuMatterCraftingTests.run(test);
			test.prepareWorld();
			WorldGenerationTests.run(test);
			VillagerTests.run(test);
			RealGuiInteractionTests.run(test);
			AdvancedMiningToolTests.run(test);
			PoweredGearTests.run(test);
			UtilityItemInteractionTests.run(test);
			NuclearReactorTests.run(test);
			ElectricItemTests.run(test);
			EnvironmentalGeneratorTests.run(test);
			WorldInteractionMachineTests.run(test);
			MobilityAndDetectionTests.run(test);
			StorageUnitTests.run(test);
			EnergyBoundaryTests.run(test);
			UpgradeAndEnergyTests.run(test);
			FluidAndGeneratorTests.run(test);
			AutomationAndMovementTests.run(test);
			MachineInteractionTests.run(test);
			MachineProcessingTests.run(test);
			EnergyNetworkTests.run(test);
			MultiblockMachineTests.run(test);
			AdvancedMultiblockTests.run(test);
			AdvancedProcessingChainTests.run(test);
			PersistenceTests.prepare(test);
			worldSave = singleplayer.getWorldSave();
		}
		try (TestSingleplayerContext singleplayer = worldSave.open()) {
			PersistenceTests.verify(new ClientTestHarness(context, singleplayer.getServer()));
		}
	}
}
