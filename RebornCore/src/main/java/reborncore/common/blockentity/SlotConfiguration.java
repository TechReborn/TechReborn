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

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;
import reborncore.common.util.RebornInventory;

import java.util.*;
import java.util.stream.Collectors;

import static reborncore.RebornCore.LOGGER;

public class SlotConfiguration {
	public static final Codec<SlotConfiguration> CODEC = SlotConfigHolder.CODEC.listOf()
		.fieldOf("slots").codec()
		.xmap(SlotConfiguration::new, SlotConfiguration::getSlotDetails);

	public static final StreamCodec<ByteBuf, SlotConfiguration> PACKET_CODEC = SlotConfigHolder.PACKET_CODEC
		.apply(ByteBufCodecs.list())
		.map(SlotConfiguration::new, SlotConfiguration::getSlotDetails);

	private final List<SlotConfigHolder> slotDetails;

	@Nullable
	Container inventory;

	public SlotConfiguration(RebornInventory<?> inventory) {
		this.inventory = inventory;
		this.slotDetails = new ArrayList<>(inventory.getContainerSize());

		for (int i = 0; i < inventory.getContainerSize(); i++) {
			slotDetails.add(new SlotConfigHolder(i));
		}
	}

	SlotConfiguration(List<SlotConfigHolder> slotDetails) {
		this.slotDetails = new ArrayList<>(slotDetails);
		this.inventory = null;
	}

	public void update(MachineBaseBlockEntity machineBase) {
		if (inventory == null && machineBase.getOptionalInventory().isPresent()) {
			inventory = machineBase.getOptionalInventory().get();
		}
		if (inventory != null && slotDetails.size() != inventory.getContainerSize()) {
			for (int i = 0; i < inventory.getContainerSize(); i++) {
				SlotConfigHolder holder = getSlotDetails(i);
				if (holder == null) {
					LOGGER.debug("Fixed slot " + i + " in " + machineBase);
					// hmm, something has gone wrong
					updateSlotDetails(new SlotConfigHolder(i));
				}
			}
		}
		if (!machineBase.getLevel().isClientSide() && machineBase.getLevel().getGameTime() % machineBase.slotTransferSpeed() == 0) {
			getSlotDetails().forEach(slotConfigHolder -> slotConfigHolder.handleItemIO(machineBase));
		}
	}

	public List<SlotConfigHolder> getSlotDetails() {
		return slotDetails;
	}

	/**
	 * Replaces or adds a slot detail for the slot id
	 *
	 * @param slotConfigHolder {@link SlotConfigHolder}
	 * @return {@link SlotConfigHolder} Updated SlotConfigHolder
	 */
	public SlotConfigHolder updateSlotDetails(SlotConfigHolder slotConfigHolder) {
		SlotConfigHolder lookup = getSlotDetails(slotConfigHolder.slotID);
		if (lookup != null) {
			slotDetails.remove(lookup);
		}
		slotDetails.add(slotConfigHolder);
		return slotConfigHolder;
	}

	@Nullable
	public SlotConfigHolder getSlotDetails(int id) {
		for (SlotConfigHolder detail : slotDetails) {
			if (detail.slotID == id) {
				return detail;
			}
		}
		return null;
	}

	public List<SlotConfig> getSlotsForSide(Direction facing) {
		return slotDetails.stream().map(slotConfigHolder -> slotConfigHolder.getSideDetail(facing)).collect(Collectors.toList());
	}

	public static class SlotConfigHolder {
		public static final Codec<SlotConfigHolder> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			ExtraCodecs.NON_NEGATIVE_INT.fieldOf("slot").forGetter(SlotConfigHolder::getSlotID),
			Codec.unboundedMap(Direction.CODEC, ExtractConfig.CODEC).fieldOf("sides").forGetter(SlotConfigHolder::sideModes),
			Codec.BOOL.optionalFieldOf("input", false).forGetter(SlotConfigHolder::autoInput),
			Codec.BOOL.optionalFieldOf("output", false).forGetter(SlotConfigHolder::autoOutput),
			Codec.BOOL.optionalFieldOf("filter", false).forGetter(SlotConfigHolder::filter),
			Direction.CODEC.optionalFieldOf("first").forGetter(holder -> Optional.ofNullable(holder.first)),
			Direction.CODEC.optionalFieldOf("last").forGetter(holder -> Optional.ofNullable(holder.last))
		).apply(instance, SlotConfigHolder::fromModes));

		public static final StreamCodec<ByteBuf, SlotConfigHolder> PACKET_CODEC = StreamCodec.composite(
			ByteBufCodecs.INT, SlotConfigHolder::getSlotID,
			ByteBufCodecs.map(HashMap::new, Direction.STREAM_CODEC, SlotConfig.PACKET_CODEC), SlotConfigHolder::getSideMap,
			ByteBufCodecs.BOOL, SlotConfigHolder::autoInput,
			ByteBufCodecs.BOOL, SlotConfigHolder::autoOutput,
			ByteBufCodecs.BOOL, SlotConfigHolder::filter,
			ByteBufCodecs.INT, SlotConfigHolder::getPriority,
			SlotConfigHolder::new
		);

		int slotID;
		HashMap<Direction, SlotConfig> sideMap;
		boolean input, output, filter;
		@Nullable
		public Direction first, last;

		private SlotConfigHolder(int slotID, HashMap<Direction, SlotConfig> sideMap, boolean input, boolean output, boolean filter, int priority) {
			this.slotID = slotID;
			this.sideMap = sideMap;
			this.input = input;
			this.output = output;
			this.filter = filter;
			setPriority(priority);
		}

		public SlotConfigHolder(int slotID) {
			this.slotID = slotID;
			sideMap = new HashMap<>();
			Arrays.stream(Direction.values()).forEach(facing -> sideMap.put(facing, new SlotConfig(facing, slotID)));
		}

		private static SlotConfigHolder fromModes(int slot, Map<Direction, ExtractConfig> modes, boolean input,
				boolean output, boolean filter, Optional<Direction> first, Optional<Direction> last) {
			SlotConfigHolder holder = new SlotConfigHolder(slot);
			modes.forEach((side, mode) -> holder.sideMap.get(side).slotIO = new SlotIO(mode));
			holder.input = input;
			holder.output = output;
			holder.filter = filter;
			holder.first = first.orElse(null);
			holder.last = last.orElse(null);
			return holder;
		}

		private Map<Direction, ExtractConfig> sideModes() {
			Map<Direction, ExtractConfig> modes = new EnumMap<>(Direction.class);
			sideMap.forEach((side, config) -> modes.put(side, config.getSlotIO().getIoConfig()));
			return modes;
		}

		public SlotConfig getSideDetail(Direction side) {
			Validate.notNull(side, "A none null side must be used");
			SlotConfig slotConfig = sideMap.get(side);
			Validate.notNull(slotConfig, "slotConfig was null for side " + side);
			return slotConfig;
		}

		public void updateSlotConfig(SlotConfig config) {
			SlotConfig toEdit = sideMap.get(config.side);
			toEdit.slotIO = config.slotIO;
		}

		private void handleItemIO(MachineBaseBlockEntity machineBase) {
			if (!input && !output) {
				return;
			}
			if (first != null) {
				handleItemSideIo(machineBase, sideMap.get(first));
			}
			sideMap.forEach((key, config) -> {
				if (key == first || key == last) return;
				handleItemSideIo(machineBase, config);
			});
			if (last != null) {
				handleItemSideIo(machineBase, sideMap.get(last));
			}
		}

		private void handleItemSideIo(MachineBaseBlockEntity machineBase, SlotConfig config) {
			switch (config.getSlotIO().getIoConfig()) {
				case INPUT -> {
					if (input) config.handleItemInput(machineBase);
				}
				case OUTPUT -> {
					if (output) config.handleItemOutput(machineBase);
				}
			}
		}

		public boolean autoInput() {
			return input;
		}

		public boolean autoOutput() {
			return output;
		}

		public boolean filter() {
			return filter;
		}

		public int getPriority() {
			int first = this.first == null ? 6 : this.first.ordinal();
			int last = this.last == null ? 6 : this.last.ordinal();
			return first * 10 + last;
		}

		public void setPriority(int priority) {
			int first = priority / 10;
			int last = priority % 10;
			Direction[] directions = Direction.values();
			this.first = first == 6 ? null : directions[first];
			this.last = last == 6 ? null : directions[last];
		}

		public void setInput(boolean input) {
			this.input = input;
		}

		public void setOutput(boolean output) {
			this.output = output;
		}

		public void setFilter(boolean filter) {
			this.filter = filter;
		}

		public int getSlotID() {
			return slotID;
		}

		public HashMap<Direction, SlotConfig> getSideMap() {
			return sideMap;
		}
	}

	public static class SlotConfig {
		public static final StreamCodec<ByteBuf, SlotConfig> PACKET_CODEC = StreamCodec.composite(
			Direction.STREAM_CODEC, SlotConfig::getSide,
			SlotIO.PACKET_CODEC, SlotConfig::getSlotIO,
			ByteBufCodecs.INT, SlotConfig::getSlotID,
			SlotConfig::new
		);

		private final Direction side;
		private SlotIO slotIO;
		private final int slotID;

		public SlotConfig(Direction side, int slotID) {
			this.side = side;
			this.slotID = slotID;
			this.slotIO = new SlotIO(ExtractConfig.NONE);
		}

		public SlotConfig(Direction side, SlotIO slotIO, int slotID) {
			this.side = side;
			this.slotIO = slotIO;
			this.slotID = slotID;
		}

		public Direction getSide() {
			return side;
		}

		public SlotIO getSlotIO() {
			return slotIO;
		}

		public int getSlotID() {
			return slotID;
		}

		private void handleItemInput(MachineBaseBlockEntity machineBase) {
			RebornInventory<?> inventory = machineBase.getOptionalInventory().get();
			ItemStack targetStack = inventory.getItem(slotID);
			if (targetStack.getMaxStackSize() == targetStack.getCount()) {
				return;
			}

			StorageUtil.move(
					ItemStorage.SIDED.find(machineBase.getLevel(), machineBase.getBlockPos().relative(side), side.getOpposite()),
					ContainerStorage.of(machineBase, null).getSlot(slotID),
					iv -> true,
					4, // Move up to 4 per tick.
					null
			);
		}

		private void handleItemOutput(MachineBaseBlockEntity machineBase) {
			RebornInventory<?> inventory = machineBase.getOptionalInventory().get();
			ItemStack sourceStack = inventory.getItem(slotID);
			if (sourceStack.isEmpty()) {
				return;
			}

			StorageUtil.move(
					ContainerStorage.of(machineBase, null).getSlot(slotID),
					ItemStorage.SIDED.find(machineBase.getLevel(), machineBase.getBlockPos().relative(side), side.getOpposite()),
					iv -> true,
					Long.MAX_VALUE,
					null
			);
		}
	}

	public static class SlotIO {
		public static final StreamCodec<ByteBuf, SlotIO> PACKET_CODEC = StreamCodec.composite(
			ExtractConfig.PACKET_CODEC, SlotIO::getIoConfig,
			SlotIO::new
		);

		ExtractConfig ioConfig;

		public SlotIO(ExtractConfig ioConfig) {
			this.ioConfig = ioConfig;
		}

		public ExtractConfig getIoConfig() {
			return ioConfig;
		}
	}

	public enum ExtractConfig implements StringRepresentable {
		NONE(false, false),
		INPUT(false, true),
		OUTPUT(true, false);

		public static final Codec<ExtractConfig> CODEC = StringRepresentable.fromEnum(ExtractConfig::values);
		public static final StreamCodec<ByteBuf, ExtractConfig> PACKET_CODEC = ByteBufCodecs.INT
			.map(integer -> ExtractConfig.values()[integer], Enum::ordinal);

		boolean extract;
		boolean insert;

		ExtractConfig(boolean extract, boolean insert) {
			this.extract = extract;
			this.insert = insert;
		}

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}

		public boolean isExtract() {
			return extract;
		}

		public boolean isInsert() {
			return insert;
		}

		public ExtractConfig getNext() {
			int i = this.ordinal() + 1;
			if (i >= ExtractConfig.values().length) {
				i = 0;
			}
			return ExtractConfig.values()[i];
		}
	}

	public String toClipboardString(String machineIdent) {
		CompoundTag tag = new CompoundTag();
		tag.putString("machine", machineIdent);
		tag.store("data", CODEC, this);
		return tag.toString();
	}

	public void loadFromClipboard(String text, String machineIdent) {
		CompoundTag tag;
		try {
			tag = TagParser.parseCompoundFully(text);
		} catch (CommandSyntaxException e) {
			throw new UnsupportedOperationException("Invalid slot configuration", e);
		}
		if (!machineIdent.equals(tag.getStringOr("machine", ""))) {
			throw new UnsupportedOperationException("Machine config is not for this machine.");
		}
		SlotConfiguration decoded = CODEC.parse(NbtOps.INSTANCE, tag.getCompoundOrEmpty("data"))
			.getOrThrow(error -> new UnsupportedOperationException("Invalid slot configuration"));
		if (decoded.slotDetails.size() != slotDetails.size() || !decoded.slotIds().equals(slotIds())) {
			throw new UnsupportedOperationException("Slot configuration does not match this inventory.");
		}
		slotDetails.clear();
		slotDetails.addAll(decoded.slotDetails);
	}

	private Set<Integer> slotIds() {
		return slotDetails.stream().map(SlotConfigHolder::getSlotID).collect(Collectors.toSet());
	}

	// DO NOT CALL THIS, use the inventory access on the inventory
	public static boolean canInsertItem(int index, ItemStack itemStackIn, Direction direction, MachineBaseBlockEntity blockEntity) {
		if(itemStackIn.isEmpty()){
			return false;
		}
		SlotConfiguration.SlotConfigHolder slotConfigHolder = blockEntity.getSlotConfiguration().getSlotDetails(index);
		SlotConfiguration.SlotConfig slotConfig = slotConfigHolder.getSideDetail(direction);
		if (slotConfig.getSlotIO().getIoConfig().isInsert()) {
			if (slotConfigHolder.filter()) {
				if(blockEntity instanceof SlotFilter){
					return ((SlotFilter) blockEntity).isStackValid(index, itemStackIn);
				}
			}
			return blockEntity.canPlaceItem(index, itemStackIn);
		}
		return false;
	}

	// DO NOT CALL THIS, use the inventory access on the inventory
	public static boolean canExtractItem(int index, ItemStack stack, Direction direction, MachineBaseBlockEntity blockEntity) {
		SlotConfiguration.SlotConfigHolder slotConfigHolder = blockEntity.getSlotConfiguration().getSlotDetails(index);
		SlotConfiguration.SlotConfig slotConfig = slotConfigHolder.getSideDetail(direction);
		if (slotConfig.getSlotIO().getIoConfig().isExtract()) {
			return true;
		}
		return false;
	}

	public interface SlotFilter {
		boolean isStackValid(int slotID, ItemStack stack);

		int[] getInputSlots();
	}

}
