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

import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.behavior.AssignProfessionFromJobSite;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.TradeSets;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.phys.Vec3;
import techreborn.config.TechRebornConfig;
import techreborn.init.TRContent;

import static techreborn.test.client.ClientTestHarness.INTERACTION_POS;
import static techreborn.test.client.ClientTestHarness.level;

final class VillagerTests {
	static void run(ClientTestHarness test) {
		checkProfession(test, "metallurgist", TRContent.Machine.IRON_ALLOY_FURNACE.block,
			7, TRContent.Parts.ADVANCED_CIRCUIT.getStack(3));
		checkProfession(test, "electrician", TRContent.Machine.SOLID_FUEL_GENERATOR.block,
			30, new ItemStack(TRContent.LITHIUM_ION_BATTERY));
		test.onServer(server -> {
			var tradeSets = server.registryAccess().lookupOrThrow(Registries.TRADE_SET);
			var commonTrades = tradeSets.getValueOrThrow(TradeSets.WANDERING_TRADER_COMMON);
			var sapling = Identifier.parse("techreborn:wandering_trader/rubber_sapling");
			if (commonTrades.trades().stream().noneMatch(trade -> trade.is(sapling))) {
				throw new AssertionError("Wandering traders cannot sell rubber saplings");
			}
			checkHouses(server, "metallurgist", TechRebornConfig.enableMetallurgistGeneration.get());
			checkHouses(server, "electrician", TechRebornConfig.enableElectricianGeneration.get());
		});
	}

	private static void checkProfession(ClientTestHarness test, String name, Block workstation, int emeralds, ItemStack result) {
		test.setBlock(INTERACTION_POS, workstation);
		test.onServer(server -> {
			var level = level(server);
			var site = level.getPoiManager().getType(INTERACTION_POS)
				.orElseThrow(() -> new AssertionError("No job site for " + name));
			if (!VillagerProfession.ALL_ACQUIRABLE_JOBS.test(site)) {
				throw new AssertionError("Unemployed villagers cannot acquire the " + name + " job site");
			}
			var villager = new Villager(EntityTypes.VILLAGER, level);
			villager.setPos(Vec3.atCenterOf(INTERACTION_POS.east()));
			villager.getBrain().setMemory(MemoryModuleType.POTENTIAL_JOB_SITE, GlobalPos.of(level.dimension(), INTERACTION_POS));
			AssignProfessionFromJobSite.create().tryStart(level, villager, level.getGameTime());
			if (!villager.getVillagerData().profession().is(Identifier.parse("techreborn:" + name))) {
				throw new AssertionError("Villager did not become a " + name);
			}

			var offers = villager.getOffers();
			for (int rank = 1; rank < VillagerData.MAX_VILLAGER_LEVEL; rank++) {
				if (offers.size() != rank * 2) {
					throw new AssertionError("Unexpected number of " + name + " offers at level " + rank);
				}
				villager.setVillagerXp(VillagerData.getMaxXpPerLevel(rank) - 1);
				villager.notifyTrade(offers.getLast());
			}
			var cost = new ItemStack(Items.EMERALD, emeralds);
			boolean hasMasterTrade = offers.stream().anyMatch(offer -> ItemStack.matches(offer.getBaseCostA(), cost)
				&& ItemStack.matches(offer.getResult(), result));
			if (!hasMasterTrade) {
				throw new AssertionError("Missing master " + name + " trade for " + result);
			}
		});
		test.setBlock(INTERACTION_POS, Blocks.AIR);
	}

	private static void checkHouses(MinecraftServer server, String name, boolean enabled) {
		var pools = server.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
		for (String type : List.of("desert", "plains", "savanna", "snowy", "taiga")) {
			String path = "village/" + type + "/houses";
			var pool = pools.getOptional(Identifier.withDefaultNamespace(path)).orElseThrow();
			var house = Identifier.parse("techreborn:" + path + "/" + type + "_" + name);
			boolean present = pool.getShuffledTemplates(level(server).getRandom()).stream()
				.anyMatch(element -> element instanceof SinglePoolElement single && house.equals(single.getTemplateLocation()));
			if (present != enabled) {
				throw new AssertionError("Unexpected village pool membership for " + house);
			}
			if (present && server.getStructureTemplateManager().get(house).isEmpty()) {
				throw new AssertionError("Missing village template for " + house);
			}
		}
	}
}
