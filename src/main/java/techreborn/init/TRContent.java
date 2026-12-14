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

package techreborn.init;

import com.google.common.base.Preconditions;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.fabricmc.fabric.api.tag.convention.v2.TagUtil;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WeatheringCopperCollection;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.jspecify.annotations.Nullable;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import reborncore.api.blockentity.IUpgrade;
import reborncore.common.fluid.FluidValue;
import reborncore.common.misc.TagConvertible;
import reborncore.common.powerSystem.PowerAcceptorBlockEntity;
import reborncore.common.powerSystem.RcEnergyTier;
import techreborn.TechReborn;
import techreborn.blockentity.GuiType;
import techreborn.blockentity.generator.LightningRodBlockEntity;
import techreborn.blockentity.generator.PlasmaGeneratorBlockEntity;
import techreborn.blockentity.generator.advanced.*;
import techreborn.blockentity.generator.basic.SolidFuelGeneratorBlockEntity;
import techreborn.blockentity.generator.basic.WaterMillBlockEntity;
import techreborn.blockentity.generator.basic.WindMillBlockEntity;
import techreborn.blockentity.machine.misc.ChargeOMatBlockEntity;
import techreborn.blockentity.machine.misc.DrainBlockEntity;
import techreborn.blockentity.machine.multiblock.*;
import techreborn.blockentity.machine.tier0.block.BlockBreakerBlockEntity;
import techreborn.blockentity.machine.tier0.block.BlockPlacerBlockEntity;
import techreborn.blockentity.machine.tier1.*;
import techreborn.blockentity.machine.tier2.FishingStationBlockEntity;
import techreborn.blockentity.machine.tier2.LaunchpadBlockEntity;
import techreborn.blockentity.machine.tier2.PumpBlockEntity;
import techreborn.blockentity.machine.tier3.ChunkLoaderBlockEntity;
import techreborn.blockentity.machine.tier3.IndustrialCentrifugeBlockEntity;
import techreborn.blockentity.machine.tier3.MatterFabricatorBlockEntity;
import techreborn.blockentity.storage.energy.AdjustableSUBlockEntity;
import techreborn.blocks.GenericMachineBlock;
import techreborn.blocks.cable.CableBlock;
import techreborn.blocks.cable.WeatheringCableBlock;
import techreborn.blocks.generator.BlockFusionCoil;
import techreborn.blocks.generator.BlockFusionControlComputer;
import techreborn.blocks.generator.BlockSolarPanel;
import techreborn.blocks.generator.GenericGeneratorBlock;
import techreborn.blocks.generator.nuclear.NuclearReactorBlock;
import techreborn.blocks.generator.nuclear.ReactorChamberBlock;
import techreborn.blocks.lighting.LampBlock;
import techreborn.blocks.machine.tier0.IronAlloyFurnaceBlock;
import techreborn.blocks.machine.tier0.IronFurnaceBlock;
import techreborn.blocks.machine.tier1.PlayerDetectorBlock;
import techreborn.blocks.machine.tier1.ResinBasinBlock;
import techreborn.blocks.misc.*;
import techreborn.blocks.storage.energy.*;
import techreborn.blocks.storage.fluid.TankUnitBlock;
import techreborn.blocks.storage.item.StorageUnitBlock;
import techreborn.blocks.transformers.BlockEVTransformer;
import techreborn.blocks.transformers.BlockHVTransformer;
import techreborn.blocks.transformers.BlockLVTransformer;
import techreborn.blocks.transformers.BlockMVTransformer;
import techreborn.config.TechRebornConfig;
import techreborn.entities.EntityNukePrimed;
import techreborn.events.ModRegistry;
import techreborn.items.CellItem;
import techreborn.items.UpgradeItem;
import techreborn.items.UpgraderItem;
import techreborn.items.armor.NanoSuitItem;
import techreborn.items.armor.QuantumSuitItem;
import techreborn.items.reactor.CoolantCellItem;
import techreborn.items.reactor.DepletedFuelRodItem;
import techreborn.items.reactor.FuelRodItem;
import techreborn.items.reactor.HeatExchangerItem;
import techreborn.items.reactor.HeatVentItem;
import techreborn.items.reactor.NeutronReflectorItem;
import techreborn.items.reactor.ReactorPlatingItem;
import techreborn.utils.InitUtils;
import techreborn.world.OreDistribution;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Stream;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public class TRContent {
	public static final Marker DATAGEN = MarkerFactory.getMarker("datagen");
	public static final BlockSetType RUBBER_WOOD_SET_TYPE = BlockSetType.DEFAULT_WOOD;
	public static final WoodType RUBBER_WOOD_TYPE = WoodTypeBuilder.copyOf(WoodType.OAK).build(Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "rubber_wood"), RUBBER_WOOD_SET_TYPE);

	// Misc Blocks
	public static Block COMPUTER_CUBE;
	public static Block NUKE;
	public static Block REFINED_IRON_FENCE;
	public static Block REINFORCED_GLASS;
	public static Block RUBBER_LEAVES;
	public static Block RUBBER_LOG;
	public static Block RUBBER_SLAB;
	public static Block RUBBER_STAIR;
	public static Block RUBBER_PLANKS;
	public static Block RUBBER_SAPLING;
	public static Block RUBBER_FENCE;
	public static Block RUBBER_FENCE_GATE;
	public static Block RUBBER_TRAPDOOR;
	public static Block RUBBER_BUTTON;
	public static Block RUBBER_PRESSURE_PLATE;
	public static Block RUBBER_DOOR;
	public static Block RUBBER_LOG_STRIPPED;
	public static Block RUBBER_WOOD;
	public static Block STRIPPED_RUBBER_WOOD;
	public static Block POTTED_RUBBER_SAPLING;
	public static Block COPPER_WALL;

	// Armor
	public static Item CLOAKING_DEVICE;
	public static Item LAPOTRONIC_ORBPACK;
	public static Item LITHIUM_ION_BATPACK;

	// Battery
	public static Item ENERGY_CRYSTAL;
	public static Item LAPOTRON_CRYSTAL;
	public static Item LAPOTRONIC_ORB;
	public static Item LITHIUM_ION_BATTERY;
	public static Item RED_CELL_BATTERY;

	// Tools
	public static Item TREE_TAP;
	public static Item WRENCH;
	public static Item PAINTING_TOOL;

	public static Item BASIC_CHAINSAW;
	public static Item BASIC_DRILL;
	public static Item BASIC_JACKHAMMER;
	public static Item ELECTRIC_TREE_TAP;

	public static Item ADVANCED_CHAINSAW;
	public static Item ADVANCED_DRILL;
	public static Item ADVANCED_JACKHAMMER;
	public static Item ROCK_CUTTER;

	public static Item INDUSTRIAL_CHAINSAW;
	public static Item INDUSTRIAL_DRILL;
	public static Item INDUSTRIAL_JACKHAMMER;
	public static Item NANOSABER;
	public static Item OMNI_TOOL;

	public static Item DEBUG_TOOL;

	// Other
	public static Item FREQUENCY_TRANSMITTER;
	public static Item GPS;
	public static Item SCRAP_BOX;
	public static Item MANUAL;

	/**
	 * @deprecated Use {@link Cells#EMPTY} instead. This field is kept for backward compatibility.
	 */
	@Deprecated
	public static Item CELL;

	//Quantum Suit
	public static QuantumSuitItem QUANTUM_HELMET;
	public static QuantumSuitItem QUANTUM_CHESTPLATE;
	public static QuantumSuitItem QUANTUM_LEGGINGS;
	public static QuantumSuitItem QUANTUM_BOOTS;

	public static NanoSuitItem NANO_HELMET;
	public static NanoSuitItem NANO_CHESTPLATE;
	public static NanoSuitItem NANO_LEGGINGS;
	public static NanoSuitItem NANO_BOOTS;
	// Gem armor & tools
	public static Item BRONZE_SWORD;
	public static Item BRONZE_PICKAXE;
	public static Item BRONZE_SPADE;
	public static Item BRONZE_AXE;
	public static Item BRONZE_HOE;
	public static Item BRONZE_HELMET;
	public static Item BRONZE_CHESTPLATE;
	public static Item BRONZE_LEGGINGS;
	public static Item BRONZE_BOOTS;
	public static Item RUBY_SWORD;
	public static Item RUBY_PICKAXE;
	public static Item RUBY_SPADE;
	public static Item RUBY_AXE;
	public static Item RUBY_HOE;
	public static Item RUBY_HELMET;
	public static Item RUBY_CHESTPLATE;
	public static Item RUBY_LEGGINGS;
	public static Item RUBY_BOOTS;
	public static Item SAPPHIRE_SWORD;
	public static Item SAPPHIRE_PICKAXE;
	public static Item SAPPHIRE_SPADE;
	public static Item SAPPHIRE_AXE;
	public static Item SAPPHIRE_HOE;
	public static Item SAPPHIRE_HELMET;
	public static Item SAPPHIRE_CHESTPLATE;
	public static Item SAPPHIRE_LEGGINGS;
	public static Item SAPPHIRE_BOOTS;
	public static Item PERIDOT_SWORD;
	public static Item PERIDOT_PICKAXE;
	public static Item PERIDOT_SPADE;
	public static Item PERIDOT_AXE;
	public static Item PERIDOT_HOE;
	public static Item PERIDOT_HELMET;
	public static Item PERIDOT_CHESTPLATE;
	public static Item PERIDOT_LEGGINGS;
	public static Item PERIDOT_BOOTS;
	public static Item SILVER_HELMET;
	public static Item SILVER_CHESTPLATE;
	public static Item SILVER_LEGGINGS;
	public static Item SILVER_BOOTS;
	public static Item STEEL_HELMET;
	public static Item STEEL_CHESTPLATE;
	public static Item STEEL_LEGGINGS;
	public static Item STEEL_BOOTS;

	public final static class BlockTags {
		public static final TagKey<Block> RUBBER_LOGS = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "rubber_logs"));
		public static final TagKey<Block> OMNI_TOOL_MINEABLE = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "mineable/omni_tool"));
		public static final TagKey<Block> JACKHAMMER_MINEABLE = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "mineable/jackhammer"));
		public static final TagKey<Block> DRILL_MINEABLE = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "mineable/drill"));
		public static final TagKey<Block> NONE_SOLID_COVERS = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "none_solid_covers"));

		private BlockTags() {
		}
	}

	public final static class ItemTags {
		public static final TagKey<Item> RUBBER_LOGS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "rubber_logs"));
		public static final TagKey<Item> INGOTS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "ingots"));
		public static final TagKey<Item> ORES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "ores"));
		public static final TagKey<Item> STORAGE_BLOCK = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "storage_blocks"));
		public static final TagKey<Item> DUSTS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "dusts"));
		public static final TagKey<Item> RAW_METALS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "raw_metals"));
		public static final TagKey<Item> SMALL_DUSTS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "small_dusts"));
		public static final TagKey<Item> GEMS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "gems"));
		public static final TagKey<Item> NUGGETS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "nuggets"));
		public static final TagKey<Item> PLATES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "plates"));
		public static final TagKey<Item> STORAGE_UNITS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "storage_units"));
		public static final TagKey<Item> BRONZE_TOOL_MATERIALS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TagUtil.C_TAG_NAMESPACE, "bronze_tool_materials"));
		public static final TagKey<Item> RUBY_TOOL_MATERIALS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TagUtil.C_TAG_NAMESPACE, "ruby_tool_materials"));
		public static final TagKey<Item> SAPPHIRE_TOOL_MATERIALS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TagUtil.C_TAG_NAMESPACE, "sapphire_tool_materials"));
		public static final TagKey<Item> PERIDOT_TOOL_MATERIALS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TagUtil.C_TAG_NAMESPACE, "peridot_tool_materials"));
		public static final TagKey<Item> TRIM_TEMPLATES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "trim_templates"));
		public static final TagKey<Item> CALCITE_DUST_MATERIAL = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "calcite_dust_material"));
		public static final TagKey<Item> CALCITE_SMALL_DUST_MATERIAL = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "calcite_small_dust_material"));
		public static final TagKey<Item> GRAVEL_MATERIAL = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "gravel_material"));
		public static final TagKey<Item> PLANTBALL_MATERIAL = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "plantball_material"));
		private ItemTags() {
		}
	}

	public interface ItemInfo extends ItemLike {
		String getName();
	}

	public interface BlockInfo extends ItemLike {
		String getName();
		Block getBlock();
	}

	public interface FamilyBlockInfo extends BlockInfo {
		Block getSlabBlock();
		Block getStairsBlock();
		Block getWallBlock();
	}

	public interface MachineBlockInfo {
		String getName();
		Block getFrame();
		Block getCasing();
	}

	public enum SolarPanels implements BlockInfo {
		BASIC(RcEnergyTier.MICRO, TechRebornConfig.basicGenerationRateD.get(), TechRebornConfig.basicGenerationRateN.get()),
		ADVANCED(RcEnergyTier.LOW, TechRebornConfig.advancedGenerationRateD.get(), TechRebornConfig.advancedGenerationRateN.get()),
		INDUSTRIAL(RcEnergyTier.MEDIUM, TechRebornConfig.industrialGenerationRateD.get(), TechRebornConfig.industrialGenerationRateN.get()),
		ULTIMATE(RcEnergyTier.HIGH, TechRebornConfig.ultimateGenerationRateD.get(), TechRebornConfig.ultimateGenerationRateN.get()),
		QUANTUM(RcEnergyTier.EXTREME, TechRebornConfig.quantumGenerationRateD.get(), TechRebornConfig.quantumGenerationRateN.get()),
		CREATIVE(RcEnergyTier.INFINITE, Integer.MAX_VALUE / 100, Integer.MAX_VALUE / 100);

		public final String name;
		public final Block block;

		// Generation of EU during Day
		public final int generationRateD;
		// Generation of EU during Night
		public final int generationRateN;
		// Internal EU storage of solar panel
		public final int internalCapacity;
		public final RcEnergyTier powerTier;

		SolarPanels(RcEnergyTier tier, int generationRateD, int generationRateN) {
			name = this.toString().toLowerCase(Locale.ROOT);
			powerTier = tier;
			block = new BlockSolarPanel(this, name + "_solar_panel");
			this.generationRateD = generationRateD;
			this.generationRateN = generationRateN;

			internalCapacity = generationRateD * TechRebornConfig.solarInternalCapacityMultiplier.get();

			InitUtils.setup(block, name + "_solar_panel");
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public Item asItem() {
			return block.asItem();
		}

		@Override
		public Block getBlock() {
			return block;
		}
	}

	public enum StorageUnit implements BlockInfo {
		BUFFER(1, false),
		CRUDE(TechRebornConfig.crudeStorageUnitMaxStorage.get(), true),
		BASIC(TechRebornConfig.basicStorageUnitMaxStorage.get(), true),
		ADVANCED(TechRebornConfig.advancedStorageUnitMaxStorage.get(), true),
		INDUSTRIAL(TechRebornConfig.industrialStorageUnitMaxStorage.get(), true),
		QUANTUM(TechRebornConfig.quantumStorageUnitMaxStorage.get(), false),
		CREATIVE(Integer.MAX_VALUE, false);

		public final String name;
		public final Block block;
		public final Item upgrader;

		// How many items it can hold
		public final int capacity;


		StorageUnit(int capacity, boolean upgradable) {
			name = this.toString().toLowerCase(Locale.ROOT);
			block = new StorageUnitBlock(this, name.equals("buffer") ? "storage_buffer" : name + "_storage_unit");
			this.capacity = capacity;

			if (name.equals("buffer"))
				InitUtils.setup(block, "storage_buffer");
			else
				InitUtils.setup(block, name + "_storage_unit");
			if (upgradable) {
				if (name.equals("buffer"))
					upgrader = InitUtils.setup(new UpgraderItem("storage_buffer_upgrader"), "storage_buffer_upgrader");
				else
					upgrader = InitUtils.setup(new UpgraderItem(name + "_unit_upgrader"), name + "_unit_upgrader");
			}
			else
				upgrader = null;
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public Block getBlock() {
			return block;
		}

		public Block asBlock() {
			return block;
		}

		@Override
		public Item asItem() {
			return block.asItem();
		}

		public Optional<Item> getUpgrader() {
			return Optional.ofNullable(upgrader);
		}

		public static Optional<StorageUnit> getUpgradableFor(UpgraderItem item) {
			if (item == null)
				return Optional.empty();
			for (StorageUnit unit : StorageUnit.values()) {
				if (item.equals(unit.getUpgrader().orElse(null)))
					return Optional.of(unit);
			}
			return Optional.empty();
		}
	}

	public enum TankUnit implements BlockInfo {
		BASIC(TechRebornConfig.basicTankUnitCapacity.get()),
		ADVANCED(TechRebornConfig.advancedTankUnitMaxStorage.get()),
		INDUSTRIAL(TechRebornConfig.industrialTankUnitCapacity.get()),
		QUANTUM(TechRebornConfig.quantumTankUnitCapacity.get()),
		CREATIVE(Integer.MAX_VALUE / 1000);

		public final String name;
		public final Block block;

		// How many blocks it can hold
		public final FluidValue capacity;


		TankUnit(int capacity) {
			name = this.toString().toLowerCase(Locale.ROOT);
			block = new TankUnitBlock(this, name + "_tank_unit");
			this.capacity = FluidValue.BUCKET.multiply(capacity);

			InitUtils.setup(block, name + "_tank_unit");
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public Block getBlock() {
			return block;
		}

		public Block asBlock() {
			return block;
		}

		@Override
		public Item asItem() {
			return block.asItem();
		}

		public Optional<Item> getUpgrader() {
			try {
				return StorageUnit.valueOf(name()).getUpgrader();
			}
			catch (IllegalArgumentException ex) {
				return Optional.empty();
			}
		}

		public static Optional<TankUnit> getUpgradableFor(UpgraderItem item) {
			if (item == null)
				return Optional.empty();
			for (TankUnit unit : TankUnit.values()) {
				if (item.equals(unit.getUpgrader().orElse(null)))
					return Optional.of(unit);
			}
			return Optional.empty();
		}
	}

	public enum Cables implements BlockInfo {
		COPPER(128, 12.0, true, RcEnergyTier.MEDIUM, true),
		TIN(32, 12.0, true, RcEnergyTier.LOW),
		GOLD(512, 12.0, true, RcEnergyTier.HIGH),
		HV(2048, 12.0, true, RcEnergyTier.EXTREME),
		GLASSFIBER(8192, 12.0, false, RcEnergyTier.INSANE),
		INSULATED_COPPER(128, 10.0, false, RcEnergyTier.MEDIUM, true),
		INSULATED_GOLD(512, 10.0, false, RcEnergyTier.HIGH),
		INSULATED_HV(2048, 10.0, false, RcEnergyTier.EXTREME),
		SUPERCONDUCTOR(Integer.MAX_VALUE / 4, 10.0, false, RcEnergyTier.INFINITE);


		public final String name;
		public final CableBlock block;
		private final List<CableBlock> blocks;
		public final @Nullable WeatheringCopperCollection<CableBlock> variants;

		/**
		 * @deprecated Use {@link #getTransferRate()} instead to respect the config dynamically.
		 */
		@Deprecated
		public final int transferRate;
		public final int defaultTransferRate;
		public final double cableThickness;
		public final boolean canKill;
		public final boolean defaultCanKill;
		public final RcEnergyTier tier;


		Cables(int transferRate, double cableThickness, boolean canKill, RcEnergyTier tier) {
			this(transferRate, cableThickness, canKill, tier, false);
		}

		Cables(int transferRate, double cableThickness, boolean canKill, RcEnergyTier tier, boolean oxidizable) {
			name = this.toString().toLowerCase(Locale.ROOT);
			this.transferRate = transferRate;
			this.defaultTransferRate = transferRate;
			this.cableThickness = cableThickness / 2 / 16;
			this.canKill = canKill;
			this.defaultCanKill = canKill;
			this.tier = tier;
			if (oxidizable) {
				var variantsByName = WeatheringCopperCollection.PREFIXES.map(prefix -> name + "_" + prefix + "cable");
				variants = variantsByName.apply(
					ids -> WeatheringCopperCollection.zipMap(ids, WeatheringCopperCollection.STATES,
						(id, age) -> InitUtils.setup(new WeatheringCableBlock(this, id, age), id)),
					ids -> WeatheringCopperCollection.zipMap(ids, WeatheringCopperCollection.STATES,
						(id, age) -> InitUtils.setup(new CableBlock(this, id, age), id))
				);
				block = variants.weathering().unaffected();
				blocks = variants.asList();
			} else {
				variants = null;
				String id = name + "_cable";
				block = InitUtils.setup(new CableBlock(this, id), id);
				blocks = List.of(block);
			}
		}

		public static Stream<CableBlock> blockStream() {
			return Arrays.stream(values()).flatMap(cable -> cable.blocks.stream());
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public CableBlock getBlock() {
			return block;
		}

		public int getTransferRate() {
			return switch (this) {
				case COPPER -> TechRebornConfig.copperCableTransferRate.get();
				case TIN -> TechRebornConfig.tinCableTransferRate.get();
				case GOLD -> TechRebornConfig.goldCableTransferRate.get();
				case HV -> TechRebornConfig.hvCableTransferRate.get();
				case GLASSFIBER -> TechRebornConfig.glassfiberCableTransferRate.get();
				case INSULATED_COPPER -> TechRebornConfig.insulatedCopperCableTransferRate.get();
				case INSULATED_GOLD -> TechRebornConfig.insulatedGoldCableTransferRate.get();
				case INSULATED_HV -> TechRebornConfig.insulatedHvCableTransferRate.get();
				case SUPERCONDUCTOR -> TechRebornConfig.superconductorCableTransferRate.get();
			};
		}

		public ItemStack getStack() {
			return new ItemStack(block);
		}

		@Override
		public Item asItem() {
			return block.asItem();
		}
	}



	private final static Map<Ores, Ores> deepslateMap = new HashMap<>();

	private final static Map<Ores, Ores> unDeepslateMap = new HashMap<>();

	public enum Ores implements BlockInfo, TagConvertible<Item> {
		// when changing ores also change data/minecraft/tags/blocks for correct mining level
		BAUXITE(OreDistribution.BAUXITE),
		CINNABAR(OreDistribution.CINNABAR),
		GALENA(OreDistribution.GALENA),
		IRIDIUM(OreDistribution.IRIDIUM, true),
		LEAD(OreDistribution.LEAD),
		PERIDOT(OreDistribution.PERIDOT),
		PYRITE(OreDistribution.PYRITE),
		RUBY(OreDistribution.RUBY),
		SAPPHIRE(OreDistribution.SAPPHIRE),
		SHELDONITE(OreDistribution.SHELDONITE),
		SILVER(OreDistribution.SILVER),
		SODALITE(OreDistribution.SODALITE),
		SPHALERITE(OreDistribution.SPHALERITE),
		TIN(OreDistribution.TIN),
		TUNGSTEN(OreDistribution.TUNGSTEN, true),
		URANIUM(OreDistribution.URANIUM),

		DEEPSLATE_BAUXITE(BAUXITE),
		DEEPSLATE_GALENA(GALENA),
		DEEPSLATE_IRIDIUM(IRIDIUM),
		DEEPSLATE_LEAD(LEAD),
		DEEPSLATE_PERIDOT(PERIDOT),
		DEEPSLATE_RUBY(RUBY),
		DEEPSLATE_SAPPHIRE(SAPPHIRE),
		DEEPSLATE_SHELDONITE(SHELDONITE),
		DEEPSLATE_SILVER(SILVER),
		DEEPSLATE_SODALITE(SODALITE),
		DEEPSLATE_TIN(TIN),
		DEEPSLATE_TUNGSTEN(TUNGSTEN),
		DEEPSLATE_URANIUM(URANIUM);

		public final String name;
		public final Block block;
		public final OreDistribution distribution;
		private final boolean industrial;
		private final TagKey<Item> tag;

		Ores(OreDistribution distribution, UniformInt experienceDroppedFallback, boolean industrial) {
			name = this.toString().toLowerCase(Locale.ROOT);
			block = new DropExperienceBlock(distribution != null ? distribution.experienceDropped : experienceDroppedFallback, TRBlockSettings.ore(name.startsWith("deepslate"), name + "_ore"));
			this.industrial = industrial;
			InitUtils.setup(block, name + "_ore");
			tag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "ores/" +
					(name.startsWith("deepslate_") ? name.substring(name.indexOf('_')+1): name)));
			this.distribution = distribution;
		}

		Ores(OreDistribution distribution, boolean industrial) {
			this(distribution, null, industrial);
		}

		Ores(OreDistribution distribution) {
			this(distribution, false);
		}

		Ores(TRContent.Ores stoneOre) {
			this(null, stoneOre.distribution != null ? stoneOre.distribution.experienceDropped : null, stoneOre.industrial);
			deepslateMap.put(stoneOre, this);
			unDeepslateMap.put(this, stoneOre);
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public Item asItem() {
			return block.asItem();
		}

		@Override
		public Block getBlock() {
			return block;
		}

		public boolean isIndustrial() {
			return industrial;
		}

		@Override
		public TagKey<Item> asTag() {
			return tag;
		}

		public TRContent.@Nullable Ores getDeepslate() {
			Preconditions.checkArgument(!isDeepslate());
			return deepslateMap.get(this);
		}

		public TRContent.Ores getUnDeepslate() {
			Preconditions.checkArgument(isDeepslate());
			return unDeepslateMap.get(this);
		}

		public boolean isDeepslate() {
			return name.startsWith("deepslate_");
		}
	}

	/**
	 * The base tag name for chrome items. "chromium" is proper spelling, but changing the enum constant names or
	 * directly registry names will result in item loss upon updating. Hence, only the base tag is changed, where needed.
	 */
	public static final String CHROME_TAG_NAME_BASE = "chromium";

	public enum StorageBlocks implements FamilyBlockInfo, TagConvertible<Item> {
		ADVANCED_ALLOY(5f, 6f),
		ALUMINUM(),
		BRASS(),
		BRONZE(5f, 6f),
		CHROME(false, 5f, 6f, CHROME_TAG_NAME_BASE),
		ELECTRUM(),
		HOT_TUNGSTENSTEEL(true, 5f, 6f),
		INVAR(),
		IRIDIUM(5f, 6f),
		IRIDIUM_REINFORCED_STONE(30f, 800f),
		IRIDIUM_REINFORCED_TUNGSTENSTEEL(50f, 1200f),
		LEAD(),
		NICKEL(5f, 6f),
		PERIDOT(5f, 6f),
		PLATINUM(5f, 6f),
		RAW_IRIDIUM(2f, 2f),
		RAW_LEAD(2f, 2f),
		RAW_SILVER(2f, 2f),
		RAW_TIN(2f, 2f),
		RAW_TUNGSTEN(2f, 2f),
		RAW_URANIUM(2f, 2f),
		RED_GARNET(5f, 6f),
		REFINED_IRON(5f, 6f),
		RUBY(5f, 6f),
		SAPPHIRE(5f, 6f),
		SILVER(5f, 6f),
		STEEL(5f, 6f),
		TIN(),
		TITANIUM(5f, 6f),
		TUNGSTEN(5f, 6f),
		TUNGSTENSTEEL(30f, 800f),
		YELLOW_GARNET(5f, 6f),
		ZINC(5f, 6f);

		public final String name;
		private final Block block;
		private final StairBlock stairsBlock;
		private final SlabBlock slabBlock;
		private final WallBlock wallBlock;
		private final TagKey<Item> tag;

		StorageBlocks(boolean isHot, float hardness, float resistance, String tagNameBase) {
			name = this.toString().toLowerCase(Locale.ROOT);
			block = new BlockStorage(isHot, hardness, resistance, name + "_storage_block");
			InitUtils.setup(block, name + "_storage_block");
			tag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "storage_blocks/" + Objects.requireNonNullElse(tagNameBase, name)));

			stairsBlock = new TechRebornStairsBlock(block.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(block).setId(TRBlockSettings.key(name + "_storage_block_stairs")));
			InitUtils.setup(stairsBlock, name + "_storage_block_stairs");

			slabBlock = new SlabBlock(BlockBehaviour.Properties.ofFullCopy(block).setId(TRBlockSettings.key(name + "_storage_block_slab")));
			InitUtils.setup(slabBlock, name + "_storage_block_slab");

			wallBlock = new WallBlock(BlockBehaviour.Properties.ofFullCopy(block).setId(TRBlockSettings.key(name + "_storage_block_wall")));
			InitUtils.setup(wallBlock, name + "_storage_block_wall");
		}

		StorageBlocks(boolean isHot, float hardness, float resistance) {
			this(isHot, hardness, resistance, null);
		}

		StorageBlocks(float hardness, float resistance) {
			this(false, hardness, resistance, null);
		}

		StorageBlocks() {
			this(false, 3f, 6f);
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public Item asItem() {
			return block.asItem();
		}

		@Override
		public TagKey<Item> asTag() {
			return tag;
		}

		@Override
		public Block getBlock() {
			return block;
		}

		@Override
		public StairBlock getStairsBlock() {
			return stairsBlock;
		}

		@Override
		public SlabBlock getSlabBlock() {
			return slabBlock;
		}

		@Override
		public WallBlock getWallBlock() {
			return wallBlock;
		}

		public static Stream<Block> blockStream() {
			return Arrays.stream(values())
					.map(StorageBlocks::allBlocks)
					.flatMap(Collection::stream);
		}

		private List<Block> allBlocks() {
			return List.of(block, stairsBlock, slabBlock, wallBlock);
		}
	}

	public enum MachineBlocks implements MachineBlockInfo {
		BASIC(1020 / 25),
		ADVANCED(1700 / 25),
		INDUSTRIAL(2380 / 25);

		public final String name;
		public final Block frame;
		public final Block casing;

		MachineBlocks(int casingHeatCapacity) {
			name = this.toString().toLowerCase(Locale.ROOT);
			frame = new BlockMachineFrame(name + "_machine_frame");
			InitUtils.setup(frame, name + "_machine_frame");
			casing = new BlockMachineCasing(casingHeatCapacity, name + "_machine_casing");
			InitUtils.setup(casing, name + "_machine_casing");
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public Block getFrame() {
			return frame;
		}

		@Override
		public Block getCasing() {
			return casing;
		}

		public static ItemLike[] getCasings() {
			return Arrays.stream(MachineBlocks.values())
					.map((Function<MachineBlocks, ItemLike>) machineBlocks -> machineBlocks.casing)
					.toArray(ItemLike[]::new);
		}
	}


	public enum Machine implements BlockInfo {
		ALLOY_SMELTER(new GenericMachineBlock(GuiType.ALLOY_SMELTER, AlloySmelterBlockEntity::new, "alloy_smelter")),
		ASSEMBLY_MACHINE(new GenericMachineBlock(GuiType.ASSEMBLING_MACHINE, AssemblingMachineBlockEntity::new, "assembly_machine")),
		AUTO_CRAFTING_TABLE(new GenericMachineBlock(GuiType.AUTO_CRAFTING_TABLE, AutoCraftingTableBlockEntity::new, "auto_crafting_table")),
		CHEMICAL_REACTOR(new GenericMachineBlock(GuiType.CHEMICAL_REACTOR, ChemicalReactorBlockEntity::new, "chemical_reactor")),
		COMPRESSOR(new GenericMachineBlock(GuiType.COMPRESSOR, CompressorBlockEntity::new, "compressor")),
		DISTILLATION_TOWER(new GenericMachineBlock(GuiType.DISTILLATION_TOWER, DistillationTowerBlockEntity::new, "distillation_tower")),
		EXTRACTOR(new GenericMachineBlock(GuiType.EXTRACTOR, ExtractorBlockEntity::new, "extractor")),
		RESIN_BASIN(new ResinBasinBlock(ResinBasinBlockEntity::new, "resin_basin")),
		FLUID_REPLICATOR(new GenericMachineBlock(GuiType.FLUID_REPLICATOR, FluidReplicatorBlockEntity::new, "fluid_replicator")),
		GRINDER(new GenericMachineBlock(GuiType.GRINDER, GrinderBlockEntity::new, "grinder")),
		ELECTRIC_FURNACE(new GenericMachineBlock(GuiType.ELECTRIC_FURNACE, ElectricFurnaceBlockEntity::new, "electric_furnace")),
		IMPLOSION_COMPRESSOR(new GenericMachineBlock(GuiType.IMPLOSION_COMPRESSOR, ImplosionCompressorBlockEntity::new, "implosion_compressor")),
		INDUSTRIAL_BLAST_FURNACE(new GenericMachineBlock(GuiType.BLAST_FURNACE, IndustrialBlastFurnaceBlockEntity::new, "industrial_blast_furnace")),
		INDUSTRIAL_CENTRIFUGE(new GenericMachineBlock(GuiType.CENTRIFUGE, IndustrialCentrifugeBlockEntity::new, "industrial_centrifuge")),
		INDUSTRIAL_ELECTROLYZER(new GenericMachineBlock(GuiType.INDUSTRIAL_ELECTROLYZER, IndustrialElectrolyzerBlockEntity::new, "industrial_electrolyzer")),
		INDUSTRIAL_GRINDER(new GenericMachineBlock(GuiType.INDUSTRIAL_GRINDER, IndustrialGrinderBlockEntity::new, "industrial_grinder")),
		INDUSTRIAL_SAWMILL(new GenericMachineBlock(GuiType.SAWMILL, IndustrialSawmillBlockEntity::new, "industrial_sawmill")),
		IRON_ALLOY_FURNACE(new IronAlloyFurnaceBlock("iron_alloy_furnace")),
		IRON_FURNACE(new IronFurnaceBlock("iron_furnace")),
		MATTER_FABRICATOR(new GenericMachineBlock(GuiType.MATTER_FABRICATOR, MatterFabricatorBlockEntity::new, "matter_fabricator")),
		RECYCLER(new GenericMachineBlock(GuiType.RECYCLER, RecyclerBlockEntity::new, "recycler")),
		ROLLING_MACHINE(new GenericMachineBlock(GuiType.ROLLING_MACHINE, RollingMachineBlockEntity::new, "rolling_machine")),
		SCRAPBOXINATOR(new GenericMachineBlock(GuiType.SCRAPBOXINATOR, ScrapboxinatorBlockEntity::new, "scrapboxinator")),
		VACUUM_FREEZER(new GenericMachineBlock(GuiType.VACUUM_FREEZER, VacuumFreezerBlockEntity::new, "vacuum_freezer")),
		SOLID_CANNING_MACHINE(new GenericMachineBlock(GuiType.SOLID_CANNING_MACHINE, SolidCanningMachineBlockEntity::new, "solid_canning_machine")),
		WIRE_MILL(new GenericMachineBlock(GuiType.WIRE_MILL, WireMillBlockEntity::new, "wire_mill")),
		GREENHOUSE_CONTROLLER(new GenericMachineBlock(GuiType.GREENHOUSE_CONTROLLER, GreenhouseControllerBlockEntity::new, "greenhouse_controller")),
		BLOCK_BREAKER(new GenericMachineBlock(GuiType.BLOCK_BREAKER, BlockBreakerBlockEntity::new, "block_breaker")),
		BLOCK_PLACER(new GenericMachineBlock(GuiType.BLOCK_PLACER, BlockPlacerBlockEntity::new, "block_placer")),
		LAUNCHPAD(new GenericMachineBlock(GuiType.LAUNCHPAD, LaunchpadBlockEntity::new, "launchpad")),
		ELEVATOR(new GenericMachineBlock(GuiType.ELEVATOR, ElevatorBlockEntity::new, "elevator")),
		FISHING_STATION(new GenericMachineBlock(GuiType.FISHING_STATION, FishingStationBlockEntity::new, "fishing_station")),

		DIESEL_GENERATOR(new GenericGeneratorBlock(GuiType.DIESEL_GENERATOR, DieselGeneratorBlockEntity::new, "diesel_generator")),
		DRAGON_EGG_SYPHON(new GenericGeneratorBlock(null, DragonEggSyphonBlockEntity::new, "dragon_egg_syphon")),
		FUSION_COIL(new BlockFusionCoil("fusion_coil")),
		FUSION_CONTROL_COMPUTER(new BlockFusionControlComputer("fusion_control_computer")),
		GAS_TURBINE(new GenericGeneratorBlock(GuiType.GAS_TURBINE, GasTurbineBlockEntity::new, "gas_turbine")),
		LIGHTNING_ROD(new GenericGeneratorBlock(null, LightningRodBlockEntity::new, "lightning_rod")),
		PLASMA_GENERATOR(new GenericGeneratorBlock(GuiType.PLASMA_GENERATOR, PlasmaGeneratorBlockEntity::new, "plasma_generator")),
		SEMI_FLUID_GENERATOR(new GenericGeneratorBlock(GuiType.SEMIFLUID_GENERATOR, SemiFluidGeneratorBlockEntity::new, "semi_fluid_generator")),
		SOLID_FUEL_GENERATOR(new GenericGeneratorBlock(GuiType.GENERATOR, SolidFuelGeneratorBlockEntity::new, "solid_fuel_generator")),
		THERMAL_GENERATOR(new GenericGeneratorBlock(GuiType.THERMAL_GENERATOR, ThermalGeneratorBlockEntity::new, "thermal_generator")),
		WATER_MILL(new GenericGeneratorBlock(null, WaterMillBlockEntity::new, "water_mill")),
		WIND_MILL(new GenericGeneratorBlock(null, WindMillBlockEntity::new, "wind_mill")),
		NUCLEAR_REACTOR(new NuclearReactorBlock("nuclear_reactor")),
		REACTOR_CHAMBER(new ReactorChamberBlock("reactor_chamber")),

		DRAIN(new GenericMachineBlock(null, DrainBlockEntity::new, "drain")),
		PUMP(new GenericMachineBlock(GuiType.PUMP, PumpBlockEntity::new, "pump")),
		ADJUSTABLE_SU(new AdjustableSUBlock("adjustable_su")),
		CHARGE_O_MAT(new GenericMachineBlock(GuiType.CHARGEBENCH, ChargeOMatBlockEntity::new, "charge_o_mat")),
		INTERDIMENSIONAL_SU(new InterdimensionalSUBlock("interdimensional_su")),
		LAPOTRONIC_SU(new LapotronicSUBlock("lapotronic_su")),
		LSU_STORAGE(new LSUStorageBlock("lsu_storage")),
		LOW_VOLTAGE_SU(new LowVoltageSUBlock("low_voltage_su")),
		MEDIUM_VOLTAGE_SU(new MediumVoltageSUBlock("medium_voltage_su")),
		HIGH_VOLTAGE_SU(new HighVoltageSUBlock("high_voltage_su")),
		LV_TRANSFORMER(new BlockLVTransformer("lv_transformer")),
		MV_TRANSFORMER(new BlockMVTransformer("mv_transformer")),
		HV_TRANSFORMER(new BlockHVTransformer("hv_transformer")),
		EV_TRANSFORMER(new BlockEVTransformer("ev_transformer")),

		ALARM(new BlockAlarm("alarm")),
		CHUNK_LOADER(new GenericMachineBlock(GuiType.CHUNK_LOADER, ChunkLoaderBlockEntity::new, "chunk_loader")),
		LAMP_INCANDESCENT(new LampBlock(4, 10, 8, "lamp_incandescent")),
		LAMP_LED(new LampBlock(1, 1, 12, "lamp_led")),
		PLAYER_DETECTOR(new PlayerDetectorBlock("player_detector")),;

		public final String name;
		public final Block block;

		<B extends Block> Machine(B block) {
			this.name = this.toString().toLowerCase(Locale.ROOT);
			this.block = block;
			InitUtils.setup(block, name);
		}

		@Override
		public String getName() {
			return name;
		}

		public ItemStack getStack() {
			return new ItemStack(block);
		}

		@Override
		public Item asItem() {
			return block.asItem();
		}

		@Override
		public Block getBlock() {
			return block;
		}
	}

	public enum NuclearReactorComponents implements ItemInfo, TagConvertible<Item> {
		// Fuel pellets
		URANIUM_FUEL_PELLET(new Item(TRItemSettings.item("uranium_fuel_pellet"))),

		// Empty fuel rod
		EMPTY_FUEL_ROD(new Item(TRItemSettings.item("empty_fuel_rod"))),

		// Uranium fuel rods - last 20,000 seconds, 5 base EU, 4 base heat
		URANIUM_FUEL_ROD(new FuelRodItem("uranium_fuel_rod", 20_000, 1, 5, 4)),
		DUAL_URANIUM_FUEL_ROD(new FuelRodItem("dual_uranium_fuel_rod", 20_000, 2, 5, 4)),
		QUAD_URANIUM_FUEL_ROD(new FuelRodItem("quad_uranium_fuel_rod", 20_000, 4, 5, 4)),

		// Depleted fuel rods
		DEPLETED_URANIUM_FUEL_ROD(new DepletedFuelRodItem("depleted_uranium_fuel_rod", 1)),
		DUAL_DEPLETED_URANIUM_FUEL_ROD(new DepletedFuelRodItem("dual_depleted_uranium_fuel_rod", 2)),
		QUAD_DEPLETED_URANIUM_FUEL_ROD(new DepletedFuelRodItem("quad_depleted_uranium_fuel_rod", 4)),

		// Coolant cells - store heat
		WATER_COOLANT_CELL_10K(new CoolantCellItem("water_coolant_cell_10k", 10_000)),
		WATER_COOLANT_CELL_30K(new CoolantCellItem("water_coolant_cell_30k", 30_000)),
		WATER_COOLANT_CELL_60K(new CoolantCellItem("water_coolant_cell_60k", 60_000)),

		HELIUM_COOLANT_CELL_60K(new CoolantCellItem("helium_coolant_cell_60k", 60_000)),
		HELIUM_COOLANT_CELL_180K(new CoolantCellItem("helium_coolant_cell_180k", 180_000)),
		HELIUM_COOLANT_CELL_360K(new CoolantCellItem("helium_coolant_cell_360k", 360_000)),

		NAK_COOLANT_CELL_60K(new CoolantCellItem("nak_coolant_cell_60k", 60_000)),
		NAK_COOLANT_CELL_180K(new CoolantCellItem("nak_coolant_cell_180k", 180_000)),
		NAK_COOLANT_CELL_360K(new CoolantCellItem("nak_coolant_cell_360k", 360_000)),

		// Heat vents - dissipate heat
		// Parameters: heatStorage, selfVent, reactorVent, componentVent
		HEAT_VENT(new HeatVentItem("heat_vent", 1000, 6, 0, 0)),
		ADVANCED_HEAT_VENT(new HeatVentItem("advanced_heat_vent", 1000, 12, 0, 0)),
		REACTOR_HEAT_VENT(new HeatVentItem("reactor_heat_vent", 1000, 5, 5, 0)),
		OVERCLOCKED_HEAT_VENT(new HeatVentItem("overclocked_heat_vent", 1000, 20, 36, 0)),
		COMPONENT_HEAT_VENT(new HeatVentItem("component_heat_vent", 0, 0, 0, 4)),

		// Heat exchangers - transfer heat between components and reactor
		// Parameters: heatStorage, componentTransfer, reactorTransfer
		HEAT_EXCHANGER(new HeatExchangerItem("heat_exchanger", 2500, 12, 4)),
		ADVANCED_HEAT_EXCHANGER(new HeatExchangerItem("advanced_heat_exchanger", 10000, 24, 8)),
		REACTOR_HEAT_EXCHANGER(new HeatExchangerItem("reactor_heat_exchanger", 5000, 0, 72)),
		COMPONENT_HEAT_EXCHANGER(new HeatExchangerItem("component_heat_exchanger", 5000, 36, 0)),

		// Neutron reflectors - reflect pulses back to fuel rods
		NEUTRON_REFLECTOR(new NeutronReflectorItem("neutron_reflector", 30_000)),
		THICK_NEUTRON_REFLECTOR(new NeutronReflectorItem("thick_neutron_reflector", 120_000)),
		IRIDIUM_NEUTRON_REFLECTOR(new NeutronReflectorItem("iridium_neutron_reflector", -1)), // -1 = infinite durability

		// Reactor plating - increases max heat capacity
		REACTOR_PLATING(new ReactorPlatingItem("reactor_plating", 1000, 0.95f)),
		HEAT_CAPACITY_REACTOR_PLATING(new ReactorPlatingItem("heat_capacity_reactor_plating", 1700, 0.99f)),
		CONTAINMENT_REACTOR_PLATING(new ReactorPlatingItem("containment_reactor_plating", 500, 0.9f));

		private final String name;
		private final Item item;
		private final TagKey<Item> tag;

		NuclearReactorComponents(Item item) {
			this.item = item;
			this.name = this.toString().toLowerCase(Locale.ROOT);
			InitUtils.setup(item, name);
			tag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "reactor_components/" + name));
		}

		public Item getItem() {
			return item;
		}

		@Override
		public String getName() {
			return name;
		}

		public ItemStack getStack() {
			return new ItemStack(item);
		}

		public ItemStack getStack(int amount) {
			return new ItemStack(item, amount);
		}

		@Override
		public Item asItem() {
			return item;
		}

		@Override
		public TagKey<Item> asTag() {
			return tag;
		}
	}

	public enum Cells implements ItemInfo {
		EMPTY("cell", Fluids.EMPTY),
		WATER("water_cell", Fluids.WATER),
		LAVA("lava_cell", Fluids.LAVA),
		BERYLLIUM("beryllium_cell", ModFluids.BERYLLIUM),
		CALCIUM("calcium_cell", ModFluids.CALCIUM),
		CALCIUM_CARBONATE("calcium_carbonate_cell", ModFluids.CALCIUM_CARBONATE),
		CARBON("carbon_cell", ModFluids.CARBON),
		CARBON_FIBER("carbon_fiber_cell", ModFluids.CARBON_FIBER),
		CHLORITE("chlorite_cell", ModFluids.CHLORITE),
		COMPRESSED_AIR("compressed_air_cell", ModFluids.COMPRESSED_AIR),
		DEUTERIUM("deuterium_cell", ModFluids.DEUTERIUM),
		DIESEL("diesel_cell", ModFluids.DIESEL),
		ELECTROLYZED_WATER("electrolyzed_water_cell", ModFluids.ELECTROLYZED_WATER),
		GLYCERYL("glyceryl_cell", ModFluids.GLYCERYL),
		HELIUM("helium_cell", ModFluids.HELIUM),
		HELIUM3("helium3_cell", ModFluids.HELIUM3),
		HELIUMPLASMA("heliumplasma_cell", ModFluids.HELIUMPLASMA),
		HYDROGEN("hydrogen_cell", ModFluids.HYDROGEN),
		LITHIUM("lithium_cell", ModFluids.LITHIUM),
		MERCURY("mercury_cell", ModFluids.MERCURY),
		METHANE("methane_cell", ModFluids.METHANE),
		NITRO_CARBON("nitro_carbon_cell", ModFluids.NITRO_CARBON),
		NITRO_DIESEL("nitro_diesel_cell", ModFluids.NITRO_DIESEL),
		NITROCOAL_FUEL("nitrocoal_fuel_cell", ModFluids.NITROCOAL_FUEL),
		NITROFUEL("nitrofuel_cell", ModFluids.NITROFUEL),
		NITROGEN("nitrogen_cell", ModFluids.NITROGEN),
		NITROGEN_DIOXIDE("nitrogen_dioxide_cell", ModFluids.NITROGEN_DIOXIDE),
		OIL("oil_cell", ModFluids.OIL),
		POTASSIUM("potassium_cell", ModFluids.POTASSIUM),
		SILICON("silicon_cell", ModFluids.SILICON),
		SODIUM("sodium_cell", ModFluids.SODIUM),
		SODIUM_SULFIDE("sodium_sulfide_cell", ModFluids.SODIUM_SULFIDE),
		SODIUM_PERSULFATE("sodium_persulfate_cell", ModFluids.SODIUM_PERSULFATE),
		SULFUR("sulfur_cell", ModFluids.SULFUR),
		SULFURIC_ACID("sulfuric_acid_cell", ModFluids.SULFURIC_ACID),
		TRITIUM("tritium_cell", ModFluids.TRITIUM),
		WOLFRAMIUM("wolframium_cell", ModFluids.WOLFRAMIUM),
		BIOFUEL("biofuel_cell", ModFluids.BIOFUEL),
		FLUORINE("fluorine_cell", ModFluids.FLUORINE),
		NITRIC_ACID("nitric_acid_cell", ModFluids.NITRIC_ACID),
		URANIUM_HEXAFLUORIDE("uranium_hexafluoride_cell", ModFluids.URANIUM_HEXAFLUORIDE);

		private final String name;
		private final CellItem item;
		private final Fluid fluid;

		private static final Map<Fluid, Cells> BY_FLUID = new IdentityHashMap<>();

		static {
			for (Cells cell : values()) {
				BY_FLUID.put(cell.fluid, cell);
			}
		}

		Cells(String name, Fluid fluid) {
			this.name = name;
			this.fluid = fluid;
			this.item = new CellItem(name, fluid);
			InitUtils.setup(item, name);
		}

		Cells(String name, ModFluids modFluid) {
			this(name, modFluid.getFluid());
		}

		public static Cells getCellByFluid(Fluid fluid) {
			return BY_FLUID.getOrDefault(fluid, EMPTY);
		}

		public CellItem getCellItem() {
			return item;
		}

		public Fluid getFluid() {
			return fluid;
		}

		@Override
		public String getName() {
			return name;
		}

		public ItemStack getStack() {
			return new ItemStack(item);
		}

		public ItemStack getStack(int amount) {
			return new ItemStack(item, amount);
		}

		@Override
		public Item asItem() {
			return item;
		}
	}

	static {
		// Initialize the CELL backward-compat field after Cells enum is loaded
		CELL = Cells.EMPTY.asItem();
	}

	public enum Dusts implements ItemInfo, TagConvertible<Item> {
		ALMANDINE, ALUMINUM, AMETHYST, ANDESITE, ANDRADITE, ASHES, BASALT, BAUXITE, BRASS, BRONZE, CALCITE, CHARCOAL, CHROME(CHROME_TAG_NAME_BASE),
		CINNABAR, CLAY, COAL, DARK_ASHES, DIAMOND, DIORITE, ELECTRUM, EMERALD, ENDER_EYE, ENDER_PEARL, ENDSTONE,
		FLINT, GALENA, GRANITE, GROSSULAR, INVAR, LAZURITE, MAGNESIUM, MANGANESE, MARBLE, NETHERRACK,
		NICKEL, OBSIDIAN, OLIVINE, PERIDOT, PHOSPHOROUS, PLATINUM, PYRITE, PYROPE, QUARTZ, RED_GARNET, RUBY, SALTPETER,
		SAPPHIRE, SAW, SODALITE, SPESSARTINE, SPHALERITE, STEEL, SULFUR, TITANIUM, URANIUM, URANIUM_235, URANIUM_238, UVAROVITE, YELLOW_GARNET, ZINC;

		public final String name;
		private final Item item;
		private final TagKey<Item> tag;

		Dusts(String tagNameBase) {
			name = this.toString().toLowerCase(Locale.ROOT);
			item = new Item(TRItemSettings.item(name + "_dust"));
			InitUtils.setup(item, name + "_dust");
			tag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "dusts/" + Objects.requireNonNullElse(tagNameBase, name)));
		}

		Dusts() {
			this(null);
		}

		@Override
		public String getName() {
			return name;
		}

		public ItemStack getStack() {
			return new ItemStack(item);
		}

		public ItemStack getStack(int amount) {
			return new ItemStack(item, amount);
		}

		@Override
		public Item asItem() {
			return item;
		}

		@Override
		public TagKey<Item> asTag() {
			return tag;
		}
	}

	public enum RawMetals implements ItemInfo, TagConvertible<Item> {
		IRIDIUM, LEAD, SILVER, TIN, TUNGSTEN, URANIUM;

		public final String name;
		private final Item item;
		private final @Nullable Ores ore;
		private final @Nullable StorageBlocks storageBlock;
		private final TagKey<Item> tag;

		RawMetals() {
			name = this.toString().toLowerCase(Locale.ROOT);
			item = new Item(TRItemSettings.item("raw_" + name));
			Ores oreVariant = null;
			try {
				oreVariant = Ores.valueOf(this.toString());
			}
			catch (IllegalArgumentException ex) {
				if (InitUtils.isDatagenRunning())
					TechReborn.LOGGER.warn(DATAGEN, "Raw metal {} has no ore block equivalent!", name);
			}
			ore = oreVariant;
			StorageBlocks blockVariant = null;
			try {
				blockVariant = StorageBlocks.valueOf("RAW_" + this.toString());
			}
			catch (IllegalArgumentException ex) {
				if (InitUtils.isDatagenRunning())
					TechReborn.LOGGER.warn(DATAGEN, "Raw metal {} has no storage block equivalent!", name);
			}
			storageBlock = blockVariant;
			InitUtils.setup(item, "raw_" + name);
			tag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "raw_materials/" + name));
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public Item asItem() {
			return item;
		}

		@Override
		public TagKey<Item> asTag() {
			return tag;
		}

		@Nullable
		public StorageBlocks getStorageBlock() {
			return storageBlock;
		}

		@Nullable
		public Ores getOre() {
			return ore;
		}

		/**
		 * Returns a map that maps the raw metals to their storage block equivalent.
		 * @return A non {@code null} map mapping the raw metals to their storage block equivalent.
		 * If a storage block equivalent doesn't exist, the raw metal will not be in the keys of this map.
		 */
		public static Map<RawMetals, StorageBlocks> getRM2SBMap() {
			return getMap(values(), RawMetals::getStorageBlock);
		}

		/**
		 * Returns a map that maps the raw metals to their ore block equivalent.
		 * @return A non {@code null} map mapping the raw metals to their ore block equivalent.
		 * If an ore block equivalent doesn't exist, the raw metal will not be in the keys of this map.
		 */
		public static Map<RawMetals, Ores> getRM2OBMap() {
			return getMap(values(), RawMetals::getOre);
		}
	}

	public enum SmallDusts implements ItemInfo, TagConvertible<Item> {
		ALMANDINE, ANDESITE, ANDRADITE, ASHES, BASALT, BAUXITE, CALCITE, CHARCOAL, CHROME(CHROME_TAG_NAME_BASE),
		CINNABAR, CLAY, COAL, DARK_ASHES, DIAMOND, DIORITE, ELECTRUM, EMERALD, ENDER_EYE, ENDER_PEARL, ENDSTONE,
		FLINT, GALENA, GLOWSTONE(Items.GLOWSTONE_DUST), GRANITE, GROSSULAR, INVAR, LAZURITE, MAGNESIUM, MANGANESE, MARBLE,
		NETHERRACK, NICKEL, OBSIDIAN, OLIVINE, PERIDOT, PHOSPHOROUS, PLATINUM, PYRITE, PYROPE, QUARTZ, REDSTONE(Items.REDSTONE),
		RED_GARNET, RUBY, SALTPETER, SAPPHIRE, SAW, SODALITE, SPESSARTINE, SPHALERITE, STEEL, SULFUR, TITANIUM,
		TUNGSTEN(RawMetals.TUNGSTEN), URANIUM, URANIUM_235, URANIUM_238, UVAROVITE, YELLOW_GARNET, ZINC;

		public final String name;
		private final Item item;
		private final @Nullable ItemLike dust;
		private final TagKey<Item> tag;

		SmallDusts(@Nullable String tagNameBase, @Nullable ItemLike dustVariant) {
			name = this.toString().toLowerCase(Locale.ROOT);
			item = new Item(TRItemSettings.item(name + "_small_dust"));
			if (dustVariant == null)
				try {
					dustVariant = Dusts.valueOf(this.toString());
				}
				catch (IllegalArgumentException ex) {
					if (InitUtils.isDatagenRunning())
						TechReborn.LOGGER.warn(DATAGEN, "Small dust {} has no dust equivalent!", name);
				}
			dust = dustVariant;
			InitUtils.setup(item, name + "_small_dust");
			tag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "small_dusts/" + Objects.requireNonNullElse(tagNameBase, name)));
		}

		SmallDusts(String tagNameBase) {
			this(tagNameBase, null);
		}

		SmallDusts(ItemLike dustVariant) {
			this(null, dustVariant);
		}

		SmallDusts() {
			this(null, null);
		}

		@Override
		public String getName() {
			return name;
		}

		public ItemStack getStack() {
			return new ItemStack(item);
		}

		public ItemStack getStack(int amount) {
			return new ItemStack(item, amount);
		}

		@Override
		public Item asItem() {
			return item;
		}

		@Override
		public TagKey<Item> asTag() {
			return tag;
		}

		@Nullable
		public ItemLike getDust() {
			return dust;
		}

		/**
		 * Returns a map that maps the small dusts to their dust equivalent,
		 * as it was specified in the enum. Note that the dust equivalent
		 * doesn't have to be a TR dust (see redstone and glowstone dust)
		 * and also not a dust at all (see tungsten).
		 * @return A non {@code null} map mapping the small dusts to their dust equivalent.
		 * If a dust equivalent doesn't exist, the small dust will not be in the keys of this map.
		 */
		public static Map<SmallDusts, ItemLike> getSD2DMap() {
			return getMap(values(), SmallDusts::getDust);
		}
	}

	public enum Gems implements ItemInfo, TagConvertible<Item> {
		PERIDOT, RED_GARNET, RUBY, SAPPHIRE, YELLOW_GARNET;

		public final String name;
		private final Item item;
		private final @Nullable Dusts dust;
		private final @Nullable Ores ore;
		private final @Nullable StorageBlocks storageBlock;
		private final TagKey<Item> tag;

		Gems() {
			name = this.toString().toLowerCase(Locale.ROOT);
			item = new Item(TRItemSettings.item(name + "_gem"));
			Dusts dustVariant = null;
			try {
				dustVariant = Dusts.valueOf(this.toString());
			}
			catch (IllegalArgumentException ex) {
				if (InitUtils.isDatagenRunning())
					TechReborn.LOGGER.warn(DATAGEN, "Gem {} has no dust item equivalent!", name);
			}
			dust = dustVariant;
			Ores oreVariant = null;
			try {
				oreVariant = Ores.valueOf(this.toString());
			}
			catch (IllegalArgumentException ex) {
				if (InitUtils.isDatagenRunning())
					TechReborn.LOGGER.info(DATAGEN, "Gem {} has no ore block equivalent.", name);
			}
			ore = oreVariant;
			StorageBlocks blockVariant = null;
			try {
				blockVariant = StorageBlocks.valueOf(this.toString());
			}
			catch (IllegalArgumentException ex) {
				TechReborn.LOGGER.warn(DATAGEN, "Gem {} has no storage block equivalent!", name);
			}
			storageBlock = blockVariant;
			InitUtils.setup(item, name + "_gem");
			tag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "gems/" + name));
		}

		@Override
		public String getName() {
			return name;
		}

		public ItemStack getStack() {
			return new ItemStack(item);
		}

		public ItemStack getStack(int amount) {
			return new ItemStack(item, amount);
		}

		@Override
		public Item asItem() {
			return item;
		}

		@Override
		public TagKey<Item> asTag() {
			return tag;
		}

		@Nullable
		public Dusts getDust() {
			return dust;
		}

		@Nullable
		public Ores getOre() {
			return ore;
		}

		@Nullable
		public StorageBlocks getStorageBlock() {
			return storageBlock;
		}

		/**
		 * Returns a map that maps the gems to their dust item equivalent.
		 * @return A non {@code null} map mapping the gems to their dust item equivalent.
		 * If a dust item equivalent doesn't exist, the gem will not be in the keys of this map.
		 */
		public static Map<Gems, Dusts> getG2DMap() {
			return getMap(values(), Gems::getDust);
		}

		/**
		 * Returns a map that maps the gems to their storage block equivalent.
		 * @return A non {@code null} map mapping the gems to their storage block equivalent.
		 * If a storage block equivalent doesn't exist, the gem will not be in the keys of this map.
		 */
		public static Map<Gems, StorageBlocks> getG2SBMap() {
			return getMap(values(), Gems::getStorageBlock);
		}
	}


	public enum Ingots implements ItemInfo, TagConvertible<Item> {
		ADVANCED_ALLOY, ALUMINUM, BRASS, BRONZE, CHROME(CHROME_TAG_NAME_BASE), ELECTRUM, HOT_TUNGSTENSTEEL, INDUSTRIAL_ALLOY, INVAR, IRIDIUM_ALLOY, IRIDIUM,
		LEAD, MIXED_METAL, NICKEL, PLATINUM, REFINED_IRON, SILVER, STEEL, TIN, TITANIUM, TUNGSTEN, TUNGSTENSTEEL, ZINC;

		public final String name;
		private final Item item;
		private final @Nullable Dusts dust;
		private final @Nullable StorageBlocks storageBlock;
		private final TagKey<Item> tag;

		Ingots(@Nullable String tagNameBase) {
			name = this.toString().toLowerCase(Locale.ROOT);
			item = new Item(TRItemSettings.item(name + "_ingot"));
			Dusts dustVariant = null;
			try {
				dustVariant = Dusts.valueOf(this.toString());
			}
			catch (IllegalArgumentException ex) {
				try {
					RawMetals.valueOf(this.toString());
					if (InitUtils.isDatagenRunning())
						TechReborn.LOGGER.info(DATAGEN, "Ingot {} has no dust item equivalent, but a raw metal.", name);
				}
				catch (IllegalArgumentException ex2) {
					if (InitUtils.isDatagenRunning())
						TechReborn.LOGGER.warn(DATAGEN, "Ingot {} has no dust item equivalent AND no raw metal!", name);
				}
			}
			dust = dustVariant;
			StorageBlocks blockVariant = null;
			try {
				blockVariant = StorageBlocks.valueOf(this.toString());
			}
			catch (IllegalArgumentException ex) {
				if (InitUtils.isDatagenRunning())
					TechReborn.LOGGER.warn(DATAGEN, "Ingot {} has no storage block equivalent!", name);
			}
			storageBlock = blockVariant;
			InitUtils.setup(item, name + "_ingot");
			tag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "ingots/" + Objects.requireNonNullElse(tagNameBase, name)));
		}

		Ingots() {
			this(null);
		}

		@Override
		public String getName() {
			return name;
		}

		public ItemStack getStack() {
			return new ItemStack(item);
		}

		public ItemStack getStack(int amount) {
			return new ItemStack(item, amount);
		}

		@Override
		public Item asItem() {
			return item;
		}

		@Override
		public TagKey<Item> asTag() {
			return tag;
		}

		@Nullable
		public Dusts getDust() {
			return dust;
		}

		@Nullable
		public StorageBlocks getStorageBlock() {
			return storageBlock;
		}

		/**
		 * Returns a map that maps the ingots to their dust item equivalent.
		 * @return A non {@code null} map mapping the ingots to their dust item equivalent.
		 * If a dust item equivalent doesn't exist, the ingot will not be in the keys of this map.
		 */
		public static Map<Ingots, Dusts> getI2DMap() {
			return getMap(values(), Ingots::getDust);
		}

		/**
		 * Returns a map that maps the ingots to their storage block equivalent.
		 * @return A non {@code null} map mapping the ingots to their storage block equivalent.
		 * If a storage block equivalent doesn't exist, the raw metal will not be in the keys of this map.
		 */
		public static Map<Ingots, ItemLike> getI2SBMap() {
			return getMap(values(), Ingots::getStorageBlock);
		}
	}

	public enum Nuggets implements ItemInfo, TagConvertible<Item> {
		ALUMINUM, BRASS, BRONZE, CHROME(CHROME_TAG_NAME_BASE), DIAMOND(Items.DIAMOND, true),
		ELECTRUM, EMERALD(Items.EMERALD, true), HOT_TUNGSTENSTEEL, INVAR, IRIDIUM, LEAD,
		NETHERITE, /* We do NOT link to the netherite ingot here, because we want custom conversion recipes! */
		NICKEL, PLATINUM, REFINED_IRON, SILVER, STEEL, TIN, TITANIUM, TUNGSTEN, TUNGSTENSTEEL, ZINC;

		public final String name;
		private final Item item;
		private final @Nullable ItemLike ingot;
		private final boolean ofGem;
		private final TagKey<Item> tag;

		Nuggets(@Nullable String tagNameBase, @Nullable ItemLike ingotVariant, boolean ofGem) {
			name = this.toString().toLowerCase(Locale.ROOT);
			item = new Item(TRItemSettings.item(name + "_nugget"));
			if (ingotVariant == null)
				try {
					ingotVariant = Ingots.valueOf(this.toString());
				}
				catch (IllegalArgumentException ex) {
					if (InitUtils.isDatagenRunning())
						TechReborn.LOGGER.warn(DATAGEN, "Nugget {} has no ingot equivalent!", name);
				}
			ingot = ingotVariant;
			this.ofGem = ofGem;
			InitUtils.setup(item, name + "_nugget");
			tag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "nuggets/" + Objects.requireNonNullElse(tagNameBase, name)));
		}

		Nuggets(@Nullable ItemLike ingotVariant, boolean ofGem) {
			this(null, ingotVariant, ofGem);
		}

		Nuggets(String tagNameBase) {
			this(tagNameBase, null, false);
		}

		Nuggets() {
			this(null, false);
		}

		@Override
		public String getName() {
			return name;
		}

		public ItemStack getStack() {
			return new ItemStack(item);
		}

		public ItemStack getStack(int amount) {
			return new ItemStack(item, amount);
		}

		@Override
		public Item asItem() {
			return item;
		}

		@Override
		public TagKey<Item> asTag() {
			return tag;
		}

		@Nullable
		public ItemLike getIngot() {
			return ingot;
		}

		public boolean isOfGem() {
			return false;
		}

		/**
		 * Returns a map that maps the nuggets to their ingot equivalent,
		 * as it was specified in the enum. Note that the ingot equivalent
		 * doesn't have to be an ingot at all (see emerald and diamond).
		 * @return A non {@code null} map mapping the nuggets to their ingot equivalent.
		 * If an ingot equivalent doesn't exist, the raw metal will not be in the keys of this map.
		 */
		public static Map<Nuggets, ItemLike> getN2IMap() {
			return getMap(values(), Nuggets::getIngot);
		}
	}

	public enum Parts implements ItemInfo {
		CARBON_FIBER,
		CARBON_MESH,

		ELECTRONIC_CIRCUIT,
		ADVANCED_CIRCUIT,
		INDUSTRIAL_CIRCUIT,

		MACHINE_PARTS,
		BASIC_DISPLAY,
		DIGITAL_DISPLAY,

		DATA_STORAGE_CORE,
		DATA_STORAGE_CHIP,
		ENERGY_FLOW_CHIP,
		SUPERCONDUCTOR,

		DIAMOND_SAW_BLADE,
		DIAMOND_GRINDING_HEAD,
		TUNGSTEN_GRINDING_HEAD,

		CUPRONICKEL_HEATING_COIL,
		KANTHAL_HEATING_COIL,
		NICHROME_HEATING_COIL,

		RUBBER,
		SAP,
		SCRAP,
		UU_MATTER,
		PLANTBALL,
		COMPRESSED_PLANTBALL,
		SPONGE_PIECE,
		TEMPLATE_TEMPLATE,

		SYNTHETIC_REDSTONE_CRYSTAL;

		public final String name;
		public final Item item;

		Parts() {
			name = this.toString().toLowerCase(Locale.ROOT);
			item = new Item(TRItemSettings.item(name));
			InitUtils.setup(item, name);
		}

		@Override
		public String getName() {
			return name;
		}

		public ItemStack getStack() {
			return new ItemStack(item);
		}

		public ItemStack getStack(int amount) {
			return new ItemStack(item, amount);
		}

		@Override
		public Item asItem() {
			return item;
		}
	}

	public enum Plates implements ItemInfo, TagConvertible<Item> {
		ADVANCED_ALLOY,
		ALUMINUM,
		BRASS,
		BRONZE,
		CARBON(Parts.CARBON_MESH),
		CHROME(CHROME_TAG_NAME_BASE),
		COAL(Dusts.COAL, Items.COAL_BLOCK),
		COPPER(Items.COPPER_INGOT, Items.COPPER_BLOCK.weathering().unaffected()),
		DIAMOND(Dusts.DIAMOND, Items.DIAMOND_BLOCK),
		ELECTRUM,
		EMERALD(Dusts.EMERALD, Items.EMERALD_BLOCK),
		GOLD(Items.GOLD_INGOT, Items.GOLD_BLOCK),
		INDUSTRIAL_ALLOY(true),
		INVAR,
		IRIDIUM_ALLOY(true),
		IRIDIUM,
		IRON(Items.IRON_INGOT, Items.IRON_BLOCK),
		LAPIS(Items.LAPIS_BLOCK),
		LAZURITE(Dusts.LAZURITE),
		LEAD,
		MAGNALIUM,
		NICKEL,
		OBSIDIAN(Dusts.OBSIDIAN, Items.OBSIDIAN),
		PERIDOT,
		PLATINUM,
		QUARTZ(Dusts.QUARTZ),
		RED_GARNET,
		REDSTONE(Items.REDSTONE_BLOCK),
		REFINED_IRON,
		RUBY,
		SAPPHIRE,
		SILICON,
		SILVER,
		STEEL,
		TIN,
		TITANIUM,
		TUNGSTEN,
		TUNGSTENSTEEL,
		WOOD,
		YELLOW_GARNET,
		ZINC;

		public final String name;
		private final Item item;
		private final ItemLike source;
		private final ItemLike sourceBlock;
		private final boolean industrial;
		private final TagKey<Item> tag;

		Plates(ItemLike source, ItemLike sourceBlock, boolean industrial, String tagNameBase) {
			name = this.toString().toLowerCase(Locale.ROOT);
			item = new Item(TRItemSettings.item(name + "_plate"));
			ItemLike sourceVariant = null;
			if (source != null) {
				sourceVariant = source;
			}
			else {
				try {
					sourceVariant = Ingots.valueOf(this.toString());
				}
				catch (IllegalArgumentException ex) {
					try {
						sourceVariant = Gems.valueOf(this.toString());
					}
					catch (IllegalArgumentException ex2) {
						if (InitUtils.isDatagenRunning())
							TechReborn.LOGGER.warn(DATAGEN, "Plate {} has no identifiable source!", name);
					}
				}
			}
			if (sourceBlock != null) {
				this.sourceBlock = sourceBlock;
			}
			else {
				if (sourceVariant instanceof Gems gem)
					this.sourceBlock = gem.getStorageBlock();
				else if (sourceVariant instanceof Ingots ingot)
					this.sourceBlock = ingot.getStorageBlock();
				else {
					if (InitUtils.isDatagenRunning())
						TechReborn.LOGGER.info(DATAGEN, "Plate {} has no identifiable source block.", name);
					this.sourceBlock = null;
				}
			}
			if (sourceVariant instanceof Gems gem)
				this.source = gem.getDust();
			else
				this.source = sourceVariant;
			this.industrial = industrial;
			InitUtils.setup(item, name + "_plate");

			if (tagNameBase == null) {
				tagNameBase = name;
			}

			tag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "plates/" + tagNameBase));
		}

		Plates(String tagNameBase) {
			this(null, null, false, tagNameBase);
		}

		Plates(ItemLike source, ItemLike sourceBlock) {
			this(source, sourceBlock, false, null);
		}

		Plates(ItemLike source) {
			this(source, null, false, null);
		}

		Plates(boolean industrial) {
			this(null, null, industrial, null);
		}

		Plates() {
			this(null, null, false, null);
		}

		@Override
		public String getName() {
			return name;
		}

		public ItemStack getStack() {
			return new ItemStack(item);
		}

		public ItemStack getStack(int amount) {
			return new ItemStack(item, amount);
		}

		@Override
		public Item asItem() {
			return item;
		}

		public ItemLike getSource() {
			return source;
		}

		public ItemLike getSourceBlock() {
			return sourceBlock;
		}

		public boolean isIndustrial() {
			return industrial;
		}

		@Override
		public TagKey<Item> asTag() {
			return tag;
		}
	}

	public enum Upgrades implements ItemInfo {
		OVERCLOCKER((blockEntity, handler, stack) -> {
			PowerAcceptorBlockEntity powerAcceptor = null;
			if (blockEntity instanceof PowerAcceptorBlockEntity) {
				powerAcceptor = (PowerAcceptorBlockEntity) blockEntity;
			}
			if (handler != null) {
				handler.addSpeedMultiplier(TechRebornConfig.overclockerSpeed.get());
				handler.addPowerMultiplier(TechRebornConfig.overclockerPower.get());
			}
			if (powerAcceptor != null) {
				powerAcceptor.extraPowerInput += powerAcceptor.getMaxInput(null);
				powerAcceptor.extraPowerStorage += powerAcceptor.getBaseMaxPower();
			}
		}),
		TRANSFORMER((blockEntity, handler, stack) -> {
			PowerAcceptorBlockEntity powerAcceptor = null;
			if (blockEntity instanceof PowerAcceptorBlockEntity) {
				powerAcceptor = (PowerAcceptorBlockEntity) blockEntity;
			}
			if (powerAcceptor != null) {
				powerAcceptor.extraTier += 1;
			}
		}),
		ENERGY_STORAGE((blockEntity, handler, stack) -> {
			PowerAcceptorBlockEntity powerAcceptor = null;
			if (blockEntity instanceof PowerAcceptorBlockEntity) {
				powerAcceptor = (PowerAcceptorBlockEntity) blockEntity;
			}
			if (powerAcceptor != null) {
				powerAcceptor.extraPowerStorage += TechRebornConfig.energyStoragePower.get();
			}
		}),
		SUPERCONDUCTOR((blockEntity, handler, stack) -> {
			AdjustableSUBlockEntity aesu = null;
			if (blockEntity instanceof AdjustableSUBlockEntity) {
				aesu = (AdjustableSUBlockEntity) blockEntity;
			}
			if (aesu != null) {
				aesu.superconductors += TechRebornConfig.superConductorCount.get();
			}
		}),
		MUFFLER((blockEntity, handler, stack) -> {
			blockEntity.muffle();
		});

		public final String name;
		public final Item item;

		Upgrades(IUpgrade upgrade) {
			name = this.toString().toLowerCase(Locale.ROOT);
			item = new UpgradeItem(name + "_upgrade", upgrade);
			InitUtils.setup(item, name + "_upgrade");
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public Item asItem() {
			return item;
		}

		public static Upgrades fromItem(UpgradeItem item) {
			for (Upgrades upgrade : values()) {
				if (upgrade.item == item) {
					return upgrade;
				}
			}

			throw new IllegalArgumentException("Item is not an upgrade item");
		}
	}

	public static final EntityType<EntityNukePrimed> ENTITY_NUKE = EntityType.Builder.of((EntityType.EntityFactory<EntityNukePrimed>) EntityNukePrimed::new, MobCategory.MISC)
		.sized(1f, 1f)
		.clientTrackingRange(10)
		.build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "nuke")));

	private static <K, V> Map<K, V> getMap(K[] values, Function<K, @Nullable V> getter) {
		Map<K, V> map = new HashMap<>();
		for (K key : values) {
			V value = getter.apply(key);
			if (value != null) {
				map.put(key, value);
			}
		}
		return map;
	}

	public static void register() {
		ModRegistry.register();
		TRItemGroup.register();

		Registry.register(BuiltInRegistries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "nuke"), ENTITY_NUKE);
	}
}
