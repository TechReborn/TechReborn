/*
 * This file is part of RebornCore, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2021 TeamReborn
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

package reborncore.common.blockentity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;

class IoConfigurationTest {
	@Test
	void upgradesNumberedSlots() throws Exception {
		CompoundTag old = TagParser.parseCompoundFully("""
			{size:1,slot_0:{
				slotID:2, input:1b, output:0b, filter:1b, priority:65,
				side_0:{side:0,slot:2,config:{config:2}},
				side_1:{side:1,slot:2,config:{config:1}},
				side_2:{side:2,slot:2,config:{config:0}},
				side_3:{side:3,slot:2,config:{config:0}},
				side_4:{side:4,slot:2,config:{config:0}},
				side_5:{side:5,slot:2,config:{config:0}}
			}}
			""");
		var configuration = LegacyIoConfiguration.SLOTS.parse(NbtOps.INSTANCE, old).getOrThrow();
		CompoundTag saved = new CompoundTag();
		saved.store("slotConfig", SlotConfiguration.CODEC, configuration);
		assertTrue(saved.getCompoundOrEmpty("slotConfig").contains("slots"));

		var restored = saved.read("slotConfig", SlotConfiguration.CODEC).orElseThrow();
		var slot = restored.getSlotDetails(2);
		assertTrue(slot.autoInput());
		assertTrue(slot.filter());
		assertNull(slot.first);
		assertEquals(Direction.EAST, slot.last);
		assertEquals(SlotConfiguration.ExtractConfig.OUTPUT, slot.getSideDetail(Direction.DOWN).getSlotIO().getIoConfig());
		assertEquals(2, slot.getSideDetail(Direction.UP).getSlotID());
	}

	@Test
	void upgradesNumberedFluidSides() throws Exception {
		CompoundTag old = TagParser.parseCompoundFully("""
			{input:0b,output:1b,
				side_0:{side:0,config:0},side_1:{side:1,config:1},side_2:{side:2,config:2},
				side_3:{side:3,config:3},side_4:{side:4,config:3},side_5:{side:5,config:3}}
			""");
		var configuration = LegacyIoConfiguration.FLUID.parse(NbtOps.INSTANCE, old).getOrThrow();
		CompoundTag saved = new CompoundTag();
		saved.store("fluidConfig", FluidConfiguration.CODEC, configuration);
		CompoundTag sides = saved.getCompoundOrEmpty("fluidConfig").getCompoundOrEmpty("sides");
		assertEquals("input", sides.getStringOr("up", ""));
		var restored = saved.read("fluidConfig", FluidConfiguration.CODEC).orElseThrow();
		assertTrue(restored.autoOutput());
		assertFalse(restored.autoInput());
		assertEquals(FluidConfiguration.ExtractConfig.OUTPUT, restored.getSideDetail(Direction.NORTH).getIoConfig());
		assertEquals(FluidConfiguration.ExtractConfig.ALL, restored.getSideDetail(Direction.EAST).getIoConfig());
	}

	@Test
	void copiesSlotsBetweenMatchingMachines() {
		var slot = new SlotConfiguration.SlotConfigHolder(0);
		slot.setOutput(true);
		String text = new SlotConfiguration(List.of(slot)).toClipboardString("furnace");

		var target = new SlotConfiguration(List.of(new SlotConfiguration.SlotConfigHolder(0)));
		assertThrows(UnsupportedOperationException.class, () -> target.loadFromClipboard(text, "grinder"));
		target.loadFromClipboard(text, "furnace");
		assertTrue(target.getSlotDetails(0).autoOutput());
	}

	@Test
	void rejectsSlotsOutsideTheTargetInventory() {
		var source = new SlotConfiguration(List.of(new SlotConfiguration.SlotConfigHolder(1)));
		var target = new SlotConfiguration(List.of(new SlotConfiguration.SlotConfigHolder(0)));
		String text = source.toClipboardString("furnace");

		assertThrows(UnsupportedOperationException.class, () -> target.loadFromClipboard(text, "furnace"));
	}

	@Test
	void invalidClipboardDoesNotOverwriteExistingSlots() {
		var holder = new SlotConfiguration.SlotConfigHolder(0);
		var configuration = new SlotConfiguration(List.of(holder));
		String malformed = """
			{machine:"furnace",data:{slots:[{slot:0,input:1b,sides:{}},{slot:1,sides:{up:"invalid"}}]}}
			""";
		assertThrows(UnsupportedOperationException.class, () -> configuration.loadFromClipboard(malformed, "furnace"));
		assertFalse(configuration.getSlotDetails(0).autoInput());
	}
}
