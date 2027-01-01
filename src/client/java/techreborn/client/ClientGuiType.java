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

package techreborn.client;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.entity.BlockEntity;
import techreborn.blockentity.GuiType;
import techreborn.client.gui.*;

final class ClientGuiType {
	private ClientGuiType() {
	}

	static void registerScreens() {
		register(GuiType.AESU, GuiAESU::new);
		register(GuiType.ALLOY_FURNACE, GuiAlloyFurnace::new);
		register(GuiType.ALLOY_SMELTER, GuiAlloySmelter::new);
		register(GuiType.ASSEMBLING_MACHINE, GuiAssemblingMachine::new);
		register(GuiType.LOW_VOLTAGE_SU, GuiBatbox::new);
		register(GuiType.AUTO_CRAFTING_TABLE, GuiAutoCrafting::new);
		register(GuiType.BLAST_FURNACE, GuiBlastFurnace::new);
		register(GuiType.CENTRIFUGE, GuiCentrifuge::new);
		register(GuiType.CHARGEBENCH, GuiChargeBench::new);
		register(GuiType.CHEMICAL_REACTOR, GuiChemicalReactor::new);
		register(GuiType.CHUNK_LOADER, GuiChunkLoader::new);
		register(GuiType.COMPRESSOR, GuiCompressor::new);
		register(GuiType.DIESEL_GENERATOR, GuiDieselGenerator::new);
		register(GuiType.DISTILLATION_TOWER, GuiDistillationTower::new);
		register(GuiType.ELECTRIC_FURNACE, GuiElectricFurnace::new);
		register(GuiType.EXTRACTOR, GuiExtractor::new);
		register(GuiType.GRINDER, GuiGrinder::new);
		register(GuiType.FUSION_CONTROLLER, GuiFusionReactor::new);
		register(GuiType.GAS_TURBINE, GuiGasTurbine::new);
		register(GuiType.GENERATOR, GuiGenerator::new);
		register(GuiType.HIGH_VOLTAGE_SU, GuiMFSU::new);
		register(GuiType.IDSU, GuiIDSU::new);
		register(GuiType.IMPLOSION_COMPRESSOR, GuiImplosionCompressor::new);
		register(GuiType.INDUSTRIAL_ELECTROLYZER, GuiIndustrialElectrolyzer::new);
		register(GuiType.INDUSTRIAL_GRINDER, GuiIndustrialGrinder::new);
		register(GuiType.LESU, GuiLESU::new);
		register(GuiType.MATTER_FABRICATOR, GuiMatterFabricator::new);
		register(GuiType.MEDIUM_VOLTAGE_SU, GuiMFE::new);
		register(GuiType.PLASMA_GENERATOR, GuiPlasmaGenerator::new);
		register(GuiType.IRON_FURNACE, GuiIronFurnace::new);
		register(GuiType.STORAGE_UNIT, GuiStorageUnit::new);
		register(GuiType.TANK_UNIT, GuiTankUnit::new);
		register(GuiType.RECYCLER, GuiRecycler::new);
		register(GuiType.ROLLING_MACHINE, GuiRollingMachine::new);
		register(GuiType.SAWMILL, GuiIndustrialSawmill::new);
		register(GuiType.SCRAPBOXINATOR, GuiScrapboxinator::new);
		register(GuiType.SOLAR_PANEL, GuiSolar::new);
		register(GuiType.SEMIFLUID_GENERATOR, GuiSemifluidGenerator::new);
		register(GuiType.THERMAL_GENERATOR, GuiThermalGenerator::new);
		register(GuiType.VACUUM_FREEZER, GuiVacuumFreezer::new);
		register(GuiType.SOLID_CANNING_MACHINE, GuiSolidCanningMachine::new);
		register(GuiType.WIRE_MILL, GuiWireMill::new);
		register(GuiType.GREENHOUSE_CONTROLLER, GuiGreenhouseController::new);
		register(GuiType.FLUID_REPLICATOR, GuiFluidReplicator::new);
		register(GuiType.PLAYER_DETECTOR, GuiPlayerDetector::new);
		register(GuiType.BLOCK_BREAKER, GuiBlockBreaker::new);
		register(GuiType.BLOCK_PLACER, GuiBlockPlacer::new);
		register(GuiType.LAUNCHPAD, GuiLaunchpad::new);
		register(GuiType.ELEVATOR, GuiElevator::new);
		register(GuiType.FISHING_STATION, GuiFishingStation::new);
		register(GuiType.PUMP, GuiPump::new);
		register(GuiType.NUCLEAR_REACTOR, GuiNuclearReactor::new);
	}

	private static <T extends BlockEntity> void register(GuiType<T> type, GuiFactory<T> factory) {
		Registry.register(BuiltInClientRegistries.MENU_SCREEN, type.getIdentifier(), factory);
	}
}
