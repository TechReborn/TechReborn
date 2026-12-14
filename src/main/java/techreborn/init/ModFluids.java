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

import static reborncore.common.fluid.FluidBehavior.*;

import reborncore.common.fluid.*;
import techreborn.TechReborn;
import techreborn.init.TRContent.BlockInfo;

import java.util.Locale;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum ModFluids implements BlockInfo {
	BERYLLIUM(SLURRY, 0x2A3829),
	CALCIUM(SLURRY, 0x936759),
	CALCIUM_CARBONATE(SLURRY, 0x813D1D),
	CARBON(SLURRY, 0x181916),
	CARBON_FIBER(SLURRY, 0x262626),
	CHLORITE(SLURRY, 0x4C9595),
	COMPRESSED_AIR(GAS, 0xBBBBBB),
	DEUTERIUM(GAS, 0xE2E63F),
	DIESEL(LIGHT_LIQUID, 0xCE9642),
	ELECTROLYZED_WATER(WATER_LIKE, 0x1D1DC4),
	GLYCERYL(VISCOUS_LIQUID, 0x1D796D),
	HELIUM(GAS, 0xF5F57C),
	HELIUM3(GAS, 0xECEC7F),
	HELIUMPLASMA(GAS, 0xF8F4A6),
	HYDROGEN(GAS, 0x314082),
	LITHIUM(VISCOUS_LIQUID, 0x6F9FC9),
	MERCURY(VISCOUS_LIQUID, 0xE5E5E5),
	METHANE(GAS, 0xBB3F86),
	NITRO_CARBON(VISCOUS_LIQUID, 0x803532),
	NITRO_DIESEL(LIGHT_LIQUID, 0xDAB54E),
	NITROCOAL_FUEL(LIGHT_LIQUID, 0x0F2622),
	NITROFUEL(LIGHT_LIQUID, 0xDA9A55),
	NITROGEN(GAS, 0x43C7BA),
	NITROGEN_DIOXIDE(GAS, 0x88DDD4),
	OIL(VISCOUS_LIQUID, 0x0F0F0F),
	POTASSIUM(SLURRY, 0x9AB0B1),
	SILICON(SLURRY, 0x44374B),
	SODIUM(VISCOUS_LIQUID, 0x384D9B),
	SODIUM_SULFIDE(LIGHT_LIQUID, 0xC59526),
	SODIUM_PERSULFATE(LIGHT_LIQUID, 0x356F6F),
	SULFUR(SLURRY, 0xB45C5B),
	SULFURIC_ACID(VISCOUS_LIQUID, 0xD4D4D4),
	TRITIUM(GAS, 0xD54343),
	WOLFRAMIUM(SLURRY, 0x352E3C),
	BIOFUEL(VISCOUS_LIQUID, 0x1E5920),
	FLUORINE(GAS, 0xE6CE3F),
	NITRIC_ACID(LIGHT_LIQUID, 0xCEAD42),
	URANIUM_HEXAFLUORIDE(GAS, 0x3F4C29);

	public final String name;
	private final RebornFluid fluid;

	private final RebornFluidBlock block;
	private final RebornBucketItem bucket;
	private final Identifier identifier;

	ModFluids(FluidBehavior behavior, int fogColor) {
		name = this.toString().toLowerCase(Locale.ROOT);
		this.identifier = Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, name);

		FluidSettings fluidSettings = FluidSettings.create(behavior, fogColor)
			.setStillTexture(identifier.withPath("block/fluids/" + name + "_still"))
			.setFlowingTexture(identifier.withPath("block/fluids/" + name + "_flowing"));

		ResourceKey<Item> bucketId = ResourceKey.create(Registries.ITEM, identifier.withSuffix("_bucket"));
		fluid = new RebornFluid(fluidSettings, this::getBlock, bucketId);
		block = new RebornFluidBlock(fluid, TRBlockSettings.fluid(identifier.getPath()));
		bucket = new RebornBucketItem(fluid, TRItemSettings.item(bucketId.identifier().getPath())
			.craftRemainder(Items.BUCKET)
			.stacksTo(1)
			.dispensed(DispenseBehaviorIds.FILLED_BUCKET));
	}

	public void register() {
		RebornFluidManager.register(fluid, identifier);

		Registry.register(BuiltInRegistries.BLOCK, identifier, block);
		Registry.register(BuiltInRegistries.ITEM, fluid.getBucket(), bucket);
	}

	@Override
	public String getName() {
		return name;
	}

	public RebornFluid getFluid() {
		return fluid;
	}

	@Override
	public RebornFluidBlock getBlock() {
		return block;
	}

	public Identifier getIdentifier() {
		return identifier;
	}

	public RebornBucketItem getBucket() {
		return bucket;
	}

	@Override
	public Item asItem() {
		return getBucket();
	}
}
