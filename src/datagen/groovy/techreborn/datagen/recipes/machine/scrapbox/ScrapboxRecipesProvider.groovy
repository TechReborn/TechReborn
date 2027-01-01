/*
 * This file is part of TechReborn, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2024 TechReborn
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

package techreborn.datagen.recipes.machine.scrapbox

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.minecraft.core.HolderLookup
import net.minecraft.world.item.Items
import net.minecraft.world.level.ItemLike
import techreborn.datagen.recipes.TechRebornRecipesProvider
import techreborn.init.TRContent

import java.util.concurrent.CompletableFuture

class ScrapboxRecipesProvider extends TechRebornRecipesProvider {
	private static final List<ItemLike> OUTPUT = [
		//sapling
		Items.ACACIA_SAPLING,
		Items.BAMBOO,
		Items.BIRCH_SAPLING,
		Items.CHERRY_SAPLING,
		Items.DARK_OAK_SAPLING,
		Items.JUNGLE_SAPLING,
		Items.MANGROVE_PROPAGULE,
		Items.OAK_SAPLING,
		Items.PALE_OAK_SAPLING,
		TRContent.RUBBER_SAPLING,
		Items.SPRUCE_SAPLING,
		//nugget
		TRContent.Nuggets.ALUMINUM,
		TRContent.Nuggets.BRASS,
		TRContent.Nuggets.BRONZE,
		TRContent.Nuggets.CHROME,
		Items.COPPER_NUGGET,
		TRContent.Nuggets.DIAMOND,
		TRContent.Nuggets.ELECTRUM,
		TRContent.Nuggets.EMERALD,
		Items.GOLD_NUGGET,
		TRContent.Nuggets.HOT_TUNGSTENSTEEL,
		TRContent.Nuggets.INVAR,
		TRContent.Nuggets.IRIDIUM,
		Items.IRON_NUGGET,
		TRContent.Nuggets.LEAD,
		TRContent.Nuggets.NICKEL,
		TRContent.Nuggets.PLATINUM,
		TRContent.Nuggets.REFINED_IRON,
		TRContent.Nuggets.SILVER,
		TRContent.Nuggets.STEEL,
		TRContent.Nuggets.TIN,
		TRContent.Nuggets.TITANIUM,
		TRContent.Nuggets.TUNGSTEN,
		TRContent.Nuggets.TUNGSTENSTEEL,
		TRContent.Nuggets.ZINC,
		//gem
		Items.AMETHYST_SHARD,
		Items.DIAMOND,
		Items.EMERALD,
		Items.LAPIS_LAZULI,
		TRContent.Gems.PERIDOT,
		Items.QUARTZ,
		TRContent.Gems.RED_GARNET,
		TRContent.Gems.RUBY,
		TRContent.Gems.SAPPHIRE,
		TRContent.Gems.YELLOW_GARNET,
		//dust
		TRContent.Dusts.ALMANDINE,
		TRContent.Dusts.ALUMINUM,
		TRContent.Dusts.ANDESITE,
		TRContent.Dusts.ANDRADITE,
		TRContent.Dusts.ASHES,
		TRContent.Dusts.BASALT,
		TRContent.Dusts.BAUXITE,
		TRContent.Dusts.BRASS,
		TRContent.Dusts.BRONZE,
		TRContent.Dusts.CALCITE,
		TRContent.Dusts.CHARCOAL,
		TRContent.Dusts.CHROME,
		TRContent.Dusts.CINNABAR,
		TRContent.Dusts.CLAY,
		TRContent.Dusts.COAL,
		TRContent.Dusts.DARK_ASHES,
		TRContent.Dusts.DIAMOND,
		TRContent.Dusts.DIORITE,
		TRContent.Dusts.ELECTRUM,
		TRContent.Dusts.EMERALD,
		TRContent.Dusts.ENDER_EYE,
		TRContent.Dusts.ENDER_PEARL,
		TRContent.Dusts.ENDSTONE,
		TRContent.Dusts.FLINT,
		TRContent.Dusts.GALENA,
		Items.GLOWSTONE_DUST,
		TRContent.Dusts.GRANITE,
		TRContent.Dusts.GROSSULAR,
		TRContent.Dusts.INVAR,
		TRContent.Dusts.LAZURITE,
		TRContent.Dusts.MAGNESIUM,
		TRContent.Dusts.MANGANESE,
		TRContent.Dusts.MARBLE,
		TRContent.Dusts.NETHERRACK,
		TRContent.Dusts.NICKEL,
		TRContent.Dusts.OBSIDIAN,
		TRContent.Dusts.OLIVINE,
		TRContent.Dusts.PERIDOT,
		TRContent.Dusts.PHOSPHOROUS,
		TRContent.Dusts.PLATINUM,
		TRContent.Dusts.PYRITE,
		TRContent.Dusts.PYROPE,
		TRContent.Dusts.QUARTZ,
		TRContent.Dusts.RED_GARNET,
		Items.REDSTONE,
		TRContent.Dusts.RUBY,
		TRContent.Dusts.SALTPETER,
		TRContent.Dusts.SAPPHIRE,
		TRContent.Dusts.SAW,
		TRContent.Dusts.SODALITE,
		TRContent.Dusts.SPESSARTINE,
		TRContent.Dusts.SPHALERITE,
		TRContent.Dusts.STEEL,
		TRContent.Dusts.SULFUR,
		TRContent.Dusts.TITANIUM,
		TRContent.Dusts.UVAROVITE,
		TRContent.Dusts.YELLOW_GARNET,
		TRContent.Dusts.ZINC,
		//raw
		Items.RAW_COPPER,
		Items.RAW_GOLD,
		Items.RAW_IRON,
		TRContent.RawMetals.LEAD,
		TRContent.RawMetals.SILVER,
		TRContent.RawMetals.TIN,
		TRContent.RawMetals.URANIUM,
		//small dust
		TRContent.SmallDusts.ALMANDINE,
		TRContent.SmallDusts.ANDESITE,
		TRContent.SmallDusts.ANDRADITE,
		TRContent.SmallDusts.ASHES,
		TRContent.SmallDusts.BASALT,
		TRContent.SmallDusts.BAUXITE,
		TRContent.SmallDusts.CALCITE,
		TRContent.SmallDusts.CHARCOAL,
		TRContent.SmallDusts.CHROME,
		TRContent.SmallDusts.CINNABAR,
		TRContent.SmallDusts.CLAY,
		TRContent.SmallDusts.COAL,
		TRContent.SmallDusts.DARK_ASHES,
		TRContent.SmallDusts.DIAMOND,
		TRContent.SmallDusts.DIORITE,
		TRContent.SmallDusts.ELECTRUM,
		TRContent.SmallDusts.EMERALD,
		TRContent.SmallDusts.ENDER_EYE,
		TRContent.SmallDusts.ENDER_PEARL,
		TRContent.SmallDusts.ENDSTONE,
		TRContent.SmallDusts.FLINT,
		TRContent.SmallDusts.GALENA,
		TRContent.SmallDusts.GLOWSTONE,
		TRContent.SmallDusts.GRANITE,
		TRContent.SmallDusts.GROSSULAR,
		TRContent.SmallDusts.INVAR,
		TRContent.SmallDusts.LAZURITE,
		TRContent.SmallDusts.MAGNESIUM,
		TRContent.SmallDusts.MANGANESE,
		TRContent.SmallDusts.MARBLE,
		TRContent.SmallDusts.NETHERRACK,
		TRContent.SmallDusts.NICKEL,
		TRContent.SmallDusts.OBSIDIAN,
		TRContent.SmallDusts.OLIVINE,
		TRContent.SmallDusts.PERIDOT,
		TRContent.SmallDusts.PHOSPHOROUS,
		TRContent.SmallDusts.PLATINUM,
		TRContent.SmallDusts.PYRITE,
		TRContent.SmallDusts.PYROPE,
		TRContent.SmallDusts.QUARTZ,
		TRContent.SmallDusts.RED_GARNET,
		TRContent.SmallDusts.REDSTONE,
		TRContent.SmallDusts.RUBY,
		TRContent.SmallDusts.SALTPETER,
		TRContent.SmallDusts.SAPPHIRE,
		TRContent.SmallDusts.SAW,
		TRContent.SmallDusts.SODALITE,
		TRContent.SmallDusts.SPESSARTINE,
		TRContent.SmallDusts.SPHALERITE,
		TRContent.SmallDusts.STEEL,
		TRContent.SmallDusts.SULFUR,
		TRContent.SmallDusts.TITANIUM,
		TRContent.SmallDusts.TUNGSTEN,
		TRContent.SmallDusts.UVAROVITE,
		TRContent.SmallDusts.YELLOW_GARNET,
		TRContent.SmallDusts.ZINC,
		//misc
		TRContent.Cells.EMPTY,
		Items.CHARCOAL,
		Items.CLAY,
		Items.COAL,
		Items.FLINT,
		Items.GUNPOWDER,
		Items.PLAYER_HEAD,
		Items.PLAYER_HEAD,
		Items.PLAYER_HEAD,
		Items.PLAYER_HEAD,
		TRContent.Parts.RUBBER,
		TRContent.Parts.SAP,
	]

	ScrapboxRecipesProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, registriesFuture)
	}

	@Override
	void generateRecipes() {
		OUTPUT.each { outputItem ->
			offerScrapboxRecipe {
				power 10
				time 20
				ingredients TRContent.SCRAP_BOX
				outputs outputItem
			}
		}
	}
}
