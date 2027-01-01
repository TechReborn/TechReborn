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

package techreborn.init;

import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import net.fabricmc.fabric.api.event.registry.DynamicRegistrySetupCallback;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import techreborn.TechReborn;
import techreborn.config.TechRebornConfig;

import java.util.HashMap;
import java.util.List;
import java.util.function.Predicate;

public final class TRVillager {
	public static final ResourceKey<PoiType> METALLURGIST_POI_KEY = jobSite("metallurgist");
	public static final ResourceKey<PoiType> ELECTRICIAN_POI_KEY = jobSite("electrician");

	private TRVillager() {
	}

	private static ResourceKey<PoiType> jobSite(String name) {
		return ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, Identifier.fromNamespaceAndPath(TechReborn.MOD_ID, name));
	}

	public static ResourceKey<TradeSet> tradeSet(Identifier profession, int level) {
		return ResourceKey.create(Registries.TRADE_SET, profession.withSuffix("/level_" + level));
	}

	public static void register() {
		registerProfession(METALLURGIST_POI_KEY, TRContent.Machine.IRON_ALLOY_FURNACE.block, SoundEvents.VILLAGER_WORK_TOOLSMITH);
		registerProfession(ELECTRICIAN_POI_KEY, TRContent.Machine.SOLID_FUEL_GENERATOR.block, ModSounds.CABLE_SHOCK);

		var housePrefixes = new HashMap<Identifier, String>();
		for (String type : List.of("desert", "plains", "savanna", "snowy", "taiga")) {
			String path = "village/" + type + "/houses";
			housePrefixes.put(Identifier.withDefaultNamespace(path), TechReborn.MOD_ID + ":" + path + "/" + type + "_");
		}
		DynamicRegistrySetupCallback.EVENT.register(registries ->
			registries.registerEntryAdded(Registries.TEMPLATE_POOL, (rawId, id, pool) -> {
				String prefix = housePrefixes.get(id);
				if (prefix == null) {
					return;
				}

				if (TechRebornConfig.enableMetallurgistGeneration.get()) {
					addHouse(pool, prefix + "metallurgist");
				}
				if (TechRebornConfig.enableElectricianGeneration.get()) {
					addHouse(pool, prefix + "electrician");
				}
			})
		);
	}

	private static void addHouse(StructureTemplatePool pool, String template) {
		pool.templates.add(StructurePoolElement.single(template).apply(StructureTemplatePool.Projection.RIGID));
	}

	private static void registerProfession(ResourceKey<PoiType> jobSite, Block workstation, SoundEvent sound) {
		PoiTypes.register(jobSite, ImmutableSet.copyOf(workstation.getStateDefinition().getPossibleStates()), 1, 1);
		Identifier id = jobSite.identifier();
		Predicate<Holder<PoiType>> matches = site -> site.is(jobSite);
		var trades = new Int2ObjectArrayMap<ResourceKey<TradeSet>>();
		for (int level = VillagerData.MIN_VILLAGER_LEVEL; level <= VillagerData.MAX_VILLAGER_LEVEL; level++) {
			trades.put(level, tradeSet(id, level));
		}

		Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, id, new VillagerProfession(
			Component.translatable(id.toLanguageKey("entity.minecraft.villager")),
			matches, matches, ImmutableSet.of(), ImmutableSet.of(), sound, trades
		));
	}
}
