/*
 * This file is part of TechReborn, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2022 TechReborn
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

package techreborn.datagen.dynamic

import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.MultiRegistryBootstrap
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.Items
import net.minecraft.world.item.trading.TradeCost
import net.minecraft.world.item.trading.TradeSet
import net.minecraft.world.item.trading.VillagerTrade
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders
import techreborn.TechReborn
import techreborn.init.TRContent
import techreborn.init.TRVillager

class TRVillagerTrades implements MultiRegistryBootstrap {
	static final Identifier WANDERING_TRADER = Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, "wandering_trader")

	static ResourceKey<VillagerTrade> tradeKey(Identifier profession, ItemLike item) {
		def id = profession.withSuffix("/" + BuiltInRegistries.ITEM.getKey(item.asItem()).path)
		return ResourceKey.create(Registries.VILLAGER_TRADE, id)
	}

	@Override
	Set<ResourceKey<? extends Registry<?>>> requestedRegistries() {
		return Set.<ResourceKey<? extends Registry<?>>>of(Registries.VILLAGER_TRADE, Registries.TRADE_SET)
	}

	@Override
	void run(MultiRegistryBootstrap.BootstrapGetter registries) {
		def metallurgist = new Offers(registries, TRVillager.METALLURGIST_POI_KEY.identifier())
		metallurgist.level(1,
			metallurgist.buy(TRContent.RawMetals.TIN, 6, 12, 2),
			metallurgist.buy(TRContent.RawMetals.LEAD, 4, 12, 2),
			metallurgist.sell(TRContent.Parts.RUBBER, 2, 3, 16, 2)
		)
		metallurgist.level(2,
			metallurgist.sell(TRContent.Ingots.BRONZE, 2, 1, 12, 10),
			metallurgist.sell(TRContent.Ingots.BRASS, 5, 1, 12, 10),
			metallurgist.sell(TRContent.Parts.ELECTRONIC_CIRCUIT, 3, 2, 12, 10)
		)
		metallurgist.level(3,
			metallurgist.sell(TRContent.Ingots.ELECTRUM, 7, 3, 12, 20),
			metallurgist.buy(TRContent.Parts.CARBON_FIBER, 3, 12, 20)
		)
		metallurgist.level(4,
			metallurgist.sell(TRContent.Ingots.ADVANCED_ALLOY, 7, 4, 12, 20),
			metallurgist.buy(TRContent.Ingots.NICKEL, 1, 12, 30)
		)
		metallurgist.level(5,
			metallurgist.sell(TRContent.Parts.ADVANCED_CIRCUIT, 7, 3, 12, 30)
		)

		def electrician = new Offers(registries, TRVillager.ELECTRICIAN_POI_KEY.identifier())
		electrician.level(1,
			electrician.buy(TRContent.Parts.RUBBER, 6, 12, 2),
			electrician.buy(Items.COPPER_INGOT, 3, 12, 2),
			electrician.sell(TRContent.Cables.INSULATED_COPPER, 1, 3, 12, 2)
		)
		electrician.level(2,
			electrician.buy(Items.GOLD_INGOT, 4, 12, 10),
			electrician.sell(TRContent.Cables.INSULATED_GOLD, 5, 3, 12, 10),
			electrician.sell(TRContent.Parts.ELECTRONIC_CIRCUIT, 3, 2, 12, 10)
		)
		electrician.level(3,
			electrician.buy(TRContent.RED_CELL_BATTERY, 1, 12, 20),
			electrician.sell(TRContent.Machine.LOW_VOLTAGE_SU, 8, 1, 12, 20),
			electrician.sell(TRContent.Machine.SOLID_FUEL_GENERATOR, 8, 1, 12, 20)
		)
		electrician.level(4,
			electrician.sell(TRContent.Parts.ADVANCED_CIRCUIT, 7, 3, 12, 20),
			electrician.buy(TRContent.Gems.RUBY, 6, 12, 20),
			electrician.sell(TRContent.Cables.GLASSFIBER, 4, 1, 8, 30)
		)
		electrician.level(5,
			electrician.sell(TRContent.Machine.LAMP_LED, 8, 1, 12, 20),
			electrician.sell(TRContent.LITHIUM_ION_BATTERY, 30, 1, 8, 30)
		)

		def trader = new Offers(registries, WANDERING_TRADER)
		trader.sell(TRContent.RUBBER_SAPLING, 5, 1, 8, 1)
	}

	private record Offers(MultiRegistryBootstrap.BootstrapGetter registries, Identifier profession) {
		private Holder<VillagerTrade> buy(ItemLike item, int count, int uses, int xp) {
			return trade(item, new TradeCost(item, count), new ItemStackTemplate(Items.EMERALD), uses, xp)
		}

		private Holder<VillagerTrade> sell(ItemLike item, int price, int count, int uses, int xp) {
			return trade(item, new TradeCost(Items.EMERALD, price), new ItemStackTemplate(item.asItem(), count), uses, xp)
		}

		private Holder<VillagerTrade> trade(ItemLike item, TradeCost cost, ItemStackTemplate result, int uses, int xp) {
			def offer = VillagerTrade.builder(cost, result, uses, xp, 0.05F).build()
			return registries.get(Registries.VILLAGER_TRADE).register(tradeKey(profession, item), offer)
		}

		private void level(int level, Holder<VillagerTrade>... trades) {
			def key = TRVillager.tradeSet(profession, level)
			def sequence = key.identifier().withPrefix("trade_set/")
			registries.get(Registries.TRADE_SET).register(key, new TradeSet(HolderSet.direct(trades), ContextIntProviders.exactly(2), false, Optional.of(sequence)))
		}
	}
}
