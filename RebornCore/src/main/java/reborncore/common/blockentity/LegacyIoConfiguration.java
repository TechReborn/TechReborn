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

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.function.Function;

// Older worlds used numbered compounds and numeric IO modes.
final class LegacyIoConfiguration {
	static final Codec<SlotConfiguration> SLOTS = withLegacyReader(SlotConfiguration.CODEC, LegacyIoConfiguration::readSlots);
	static final Codec<FluidConfiguration> FLUID = withLegacyReader(FluidConfiguration.CODEC, LegacyIoConfiguration::readFluid);

	private LegacyIoConfiguration() {
	}

	private static <T> Codec<T> withLegacyReader(Codec<T> current, Function<CompoundTag, DataResult<T>> legacy) {
		return Codec.either(current, CompoundTag.CODEC).comapFlatMap(
			value -> value.map(DataResult::success, legacy), Either::left);
	}

	private static DataResult<SlotConfiguration> readSlots(CompoundTag tag) {
		int size = tag.getIntOr("size", -1);
		if (size < 0 || size >= tag.size()) {
			return DataResult.error(() -> "Invalid legacy slot count");
		}

		List<SlotConfiguration.SlotConfigHolder> slots = new ArrayList<>();
		for (int index = 0; index < size; index++) {
			CompoundTag slot = tag.getCompoundOrEmpty("slot_" + index);
			int id = slot.getIntOr("slotID", -1);
			if (id < 0) {
				return DataResult.error(() -> "Missing legacy slot ID");
			}
			var holder = new SlotConfiguration.SlotConfigHolder(id);
			holder.setInput(slot.getBooleanOr("input", false));
			holder.setOutput(slot.getBooleanOr("output", false));
			holder.setFilter(slot.getBooleanOr("filter", false));
			if (slot.contains("priority")) {
				int priority = slot.getIntOr("priority", -1);
				if (priority < 0 || priority / 10 > 6 || priority % 10 > 6) {
					return DataResult.error(() -> "Invalid legacy slot priority");
				}
				holder.setPriority(priority);
			}

			for (Direction side : Direction.values()) {
				CompoundTag config = slot.getCompoundOrEmpty("side_" + side.ordinal()).getCompoundOrEmpty("config");
				int mode = config.getIntOr("config", -1);
				if (mode < 0 || mode >= SlotConfiguration.ExtractConfig.values().length) {
					return DataResult.error(() -> "Invalid legacy slot mode for " + side);
				}
				holder.getSideDetail(side).getSlotIO().ioConfig = SlotConfiguration.ExtractConfig.values()[mode];
			}
			slots.add(holder);
		}
		return DataResult.success(new SlotConfiguration(slots));
	}

	private static DataResult<FluidConfiguration> readFluid(CompoundTag tag) {
		var modes = new EnumMap<Direction, FluidConfiguration.ExtractConfig>(Direction.class);
		for (Direction side : Direction.values()) {
			int mode = tag.getCompoundOrEmpty("side_" + side.ordinal()).getIntOr("config", -1);
			if (mode < 0 || mode >= FluidConfiguration.ExtractConfig.values().length) {
				return DataResult.error(() -> "Invalid legacy fluid mode for " + side);
			}
			modes.put(side, FluidConfiguration.ExtractConfig.values()[mode]);
		}
		return DataResult.success(FluidConfiguration.fromModes(modes,
			tag.getBooleanOr("input", false), tag.getBooleanOr("output", false)));
	}
}
