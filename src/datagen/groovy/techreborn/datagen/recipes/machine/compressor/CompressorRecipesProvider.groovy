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

package techreborn.datagen.recipes.machine.compressor

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.minecraft.world.item.Items
import net.minecraft.core.HolderLookup
import net.minecraft.tags.ItemTags
import reborncore.common.misc.TagConvertible
import techreborn.datagen.TRConventionalTags
import techreborn.datagen.recipes.TechRebornRecipesProvider
import techreborn.init.ModFluids
import techreborn.init.TRContent

import java.util.concurrent.CompletableFuture

class CompressorRecipesProvider extends TechRebornRecipesProvider {
	CompressorRecipesProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, registriesFuture)
	}

	@Override
	void generateRecipes() {
		TRContent.Plates.values().each {plate ->
			if (plate == TRContent.Plates.IRIDIUM_ALLOY || plate == TRContent.Plates.INDUSTRIAL_ALLOY) {
				// Iridium and industrial alloy plates should be gated behind Implosion Compressor
				return
			}
			if (plate.getSource() != null) {
				var ingredient = TagConvertible.convertIf(plate.getSource())
				offerCompressorRecipe {
					ingredients ingredient
					outputs stack(plate, 1)
					power 10
					time 300
					criterion getCriterionName(ingredient), getCriterionConditions(ingredient)
				}
			}
			if (plate.getSourceBlock() != null) {
				var ingredient = TagConvertible.convertIf(plate.getSourceBlock())
				offerCompressorRecipe {
					ingredients ingredient
					outputs stack(plate, 9)
					power 10
					time 300
					source "block"
					criterion getCriterionName(ingredient), getCriterionConditions(ingredient)
				}
			}
		}

		offerCompressorRecipe {
			power 10
			time 300
			ingredients stack(Items.BLAZE_POWDER, 4)
			outputs Items.BLAZE_ROD
		}

		offerCompressorRecipe {
			power 10
			time 300
			ingredients stack(Items.PRISMARINE, 2)
			outputs Items.PRISMARINE_BRICKS
		}

		offerCompressorRecipe {
			power 10
			time 180
			ingredients Items.PRISMARINE_CRYSTALS
			outputs Items.PRISMARINE_SHARD
		}

		offerCompressorRecipe {
			power 10
			time 300
			ingredients stack(Items.SCULK_VEIN, 16)
			outputs Items.SCULK
		}

		offerCompressorRecipe {
			power 10
			time 300
			ingredients ItemTags.PLANKS
			outputs TRContent.Plates.WOOD
		}

		offerCompressorRecipe {
			power 10
			time 300
			ingredient {
				tag(TRConventionalTags.SAW_DUSTS, 2)
			}
			outputs TRContent.Plates.WOOD
			source "dust"
		}

		offerCompressorRecipe {
			power 10
			time 300
			ingredients TRContent.Dusts.CALCITE
			outputs Items.CALCITE
		}

		offerCompressorRecipe {
			power 2
			time 400
			ingredient {
				tag(TRContent.ItemTags.PLANTBALL_MATERIAL, 8)
			}
			outputs TRContent.Parts.COMPRESSED_PLANTBALL
		}

		offerCompressorRecipe {
			power 2
			time 400
			ingredients TRContent.Parts.PLANTBALL
			outputs TRContent.Parts.COMPRESSED_PLANTBALL
		}

		offerCompressorRecipe {
			power 2
			time 400
			ingredients stack(Items.MELON_SLICE, 64)
			outputs TRContent.Parts.COMPRESSED_PLANTBALL
			source "melon"
		}

		offerCompressorRecipe {
			power 10
			time 250
			ingredients TRContent.Cells.EMPTY
			outputs cellStack(ModFluids.COMPRESSED_AIR)
			id "compressor/compressed_air_cell"
		}
		offerCompressorRecipe {
			power 10
			time 300
			ingredients stack(Items.WIND_CHARGE, 4)
			outputs Items.BREEZE_ROD
		}
		offerCompressorRecipe {
			power 10
			time 1000
			ingredients TRContent.StorageBlocks.RAW_IRIDIUM
			outputs Items.HEAVY_CORE
		}
	}
}
