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

package reborncore.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.world.item.ItemStackTemplate;
import org.jspecify.annotations.Nullable;
import reborncore.api.blockentity.IUpgradeable;
import reborncore.client.gui.config.GuiTab;
import reborncore.client.gui.widget.GuiButtonHologram;
import reborncore.common.blockentity.MachineBaseBlockEntity;
import reborncore.common.screen.BuiltScreenHandler;
import reborncore.common.screen.slot.PlayerInventorySlot;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;

public class GuiBase<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> implements RenderTarget {
	public static FluidCellProvider fluidCellProvider = fluid -> ItemStack.EMPTY;
	public static ItemStackTemplate wrenchStack = null;

	public GuiBuilder builder = GuiBuilder.INSTANCE;
	public BlockEntity be;
	@Nullable
	public BuiltScreenHandler builtScreenHandler;
	private final int xSize = 176;
	private final int ySize = 176;

	@Nullable
	private GuiTab selectedTab = null;
	private final List<GuiTab> tabs;
	protected final Theme theme;

	public boolean upgrades;

	public GuiBase(Player player, BlockEntity blockEntity, T screenHandler) {
		this(player, blockEntity, screenHandler, 176, 166);
	}

	public GuiBase(Player player, BlockEntity blockEntity, T screenHandler, int imageWidth, int imageHeight) {
		super(screenHandler, player.getInventory(), Component.literal(I18n.get(blockEntity.getBlockState().getBlock().getDescriptionId())), imageWidth, imageHeight);
		this.be = blockEntity;
		this.builtScreenHandler = (BuiltScreenHandler) screenHandler;
		tabs = GuiTab.TABS.stream()
			.map(factory -> factory.create(this))
			.filter(GuiTab::enabled)
			.toList();
		theme = ThemeManager.getTheme();
	}

	public int getScreenWidth() {
		return imageWidth;
	}

	public void drawSlot(GuiGraphicsExtractor drawContext, int x, int y, Layer layer) {
		if (layer == Layer.BACKGROUND) {
			x += this.leftPos;
			y += this.topPos;
		}
		builder.drawSlot(drawContext, x - 1, y - 1);
	}

	public void drawOutputSlotBar(GuiGraphicsExtractor drawContext, int x, int y, int count, Layer layer) {
		if (layer == Layer.BACKGROUND) {
			x += this.leftPos;
			y += this.topPos;
		}
		builder.drawOutputSlotBar(drawContext, x - 4, y - 4, count);
	}

	public void drawArmourSlots(GuiGraphicsExtractor drawContext, int x, int y, Layer layer) {
		if (layer == Layer.BACKGROUND) {
			x += this.leftPos;
			y += this.topPos;
		}
		builder.drawSlot(drawContext, x - 1, y - 1);
		builder.drawSlot(drawContext, x - 1, y - 1 + 18);
		builder.drawSlot(drawContext, x - 1, y - 1 + 18 + 18);
		builder.drawSlot(drawContext, x - 1, y - 1 + 18 + 18 + 18);
	}

	public void drawOutputSlot(GuiGraphicsExtractor drawContext, int x, int y, Layer layer) {
		if (layer == Layer.BACKGROUND) {
			x += this.leftPos;
			y += this.topPos;
		}
		builder.drawOutputSlot(drawContext, x - 5, y - 5);
	}

	@Override
	public void init() {
		super.init();
		for (GuiTab tab : getTabs()) {
			tab.open();
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor drawContext) {
		drawContext.blit(GuiPipeline.TEXTURED, INVENTORY_LOCATION, leftPos, topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
		boolean drawPlayerSlots = selectedTab == null && drawPlayerSlots();
		updateSlotDraw(drawPlayerSlots);
		builder.drawDefaultBackground(drawContext, leftPos, topPos, xSize, ySize);
		if (drawPlayerSlots) {
			builder.drawPlayerSlots(drawContext, this, leftPos + imageWidth / 2, topPos + 93, true);
		}
		if (tryAddUpgrades() && be instanceof IUpgradeable upgradeable) {
			if (upgradeable.canBeUpgraded()) {
				builder.drawUpgrades(drawContext, this, leftPos - 24, topPos + 6);
				upgrades = true;
			}
		}
		int offset = upgrades ? 86 : 6;
		for (GuiTab slot : tabs) {
			if (slot.enabled()) {
				builder.drawSlotTab(drawContext, this, leftPos - 24, topPos + offset, slot.stack());
				offset += 24;
			}
		}

		final GuiBase<T> gui = this;
		getTab().ifPresent(guiTab -> builder.drawSlotConfigTips(drawContext, gui, leftPos + imageWidth / 2, topPos + 93, guiTab));

	}

	private void updateSlotDraw(boolean doDraw) {
		if (builtScreenHandler == null) {
			return;
		}
		for (Slot slot : builtScreenHandler.slots) {
			if (slot instanceof PlayerInventorySlot) {
				((PlayerInventorySlot) slot).doDraw = doDraw;
			}
		}
	}

	public boolean drawPlayerSlots() {
		return true;
	}

	public boolean tryAddUpgrades() {
		return true;
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor drawContext) {
		drawTitle(drawContext);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor drawContext) {
		super.extractRenderState(drawContext);
		int mouseX = drawContext.mouseX();
		int mouseY = drawContext.mouseY();
		this.extractTooltip(drawContext, mouseX, mouseY);

		drawContext.pose().pushMatrix();
		drawContext.pose().translate(this.leftPos, this.topPos);
		getTab().ifPresent(guiTab -> guiTab.draw(drawContext, mouseX, mouseY));
		drawContext.pose().popMatrix();
	}

	private void extractTooltip(GuiGraphicsExtractor drawContext, int mouseX, int mouseY) {
		SlotWidget hoveredSlot = getHoveredSlot();
		if (isHovering(-25, 6, 24, 80, mouseX, mouseY) && upgrades
				&& hoveredSlot != null && !hoveredSlot.slot().hasItem()) {
			List<Component> list = new ArrayList<>();
			list.add(Component.translatable("reborncore.gui.tooltip.upgrades"));
			drawContext.setComponentTooltipForNextFrame(Minecraft.getInstance().font, list, mouseX, mouseY);
		}
		int offset = upgrades ? 82 : 0;
		for (GuiTab tab : getTabs()) {
			if (isHovering(-26, 6 + offset, 24, 23, mouseX, mouseY)) {
				drawContext.setComponentTooltipForNextFrame(Minecraft.getInstance().font, Collections.singletonList(Component.translatable(tab.name())), mouseX, mouseY);
			}
			offset += 24;
		}
	}

	protected void drawTitle(GuiGraphicsExtractor drawContext) {
		drawCentredText(drawContext, Component.translatable(be.getBlockState().getBlock().getDescriptionId()), 6, theme.titleColor().rgba(), Layer.FOREGROUND);
	}

	public void drawCentredText(GuiGraphicsExtractor drawContext, Component text, int y, int colour, Layer layer) {
		drawText(drawContext, text, (imageWidth / 2 - getFont().width(text) / 2), y, colour, layer);
	}

	public void drawCentredText(GuiGraphicsExtractor drawContext, Component text, int y, int colour, int modifier, Layer layer) {
		drawText(drawContext, text, (imageWidth / 2 - (getFont().width(text)) / 2) + modifier, y, colour, layer);
	}

	public void drawText(GuiGraphicsExtractor drawContext, Component text, int x, int y, int colour, Layer layer) {
		int factorX = 0;
		int factorY = 0;
		if (layer == Layer.BACKGROUND) {
			factorX = this.leftPos;
			factorY = this.topPos;
		}
		drawContext.text(Minecraft.getInstance().font, text, x + factorX, y + factorY, colour, false);
	}

	public GuiButtonHologram addHologramButton(int x, int y, int id, Layer layer) {
		GuiButtonHologram buttonHologram = new GuiButtonHologram(x + this.leftPos, y + this.topPos, var1 -> {
		});
		addWidget(buttonHologram);
		return buttonHologram;
	}

	/**
	 * A {@link SlotGroup} covers the bounding box of all its slots, including the space between them,
	 * and is added before any other widget. Give the other widgets priority so it does not block their clicks.
	 */
	@Override
	public Optional<GuiEventListener> getChildAt(double mouseX, double mouseY) {
		GuiEventListener slotGroup = null;

		for (GuiEventListener child : children()) {
			if (!child.isMouseOver(mouseX, mouseY)) {
				continue;
			}

			if (!(child instanceof SlotGroup)) {
				return Optional.of(child);
			}

			if (slotGroup == null) {
				slotGroup = child;
			}
		}

		return Optional.ofNullable(slotGroup);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent mouse, boolean doubled) {
		if (getTab().map(guiTab -> guiTab.click(mouse.x(), mouse.y(), mouse.button())).orElse(false)) {
			return true;
		}
		return super.mouseClicked(mouse, doubled);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent mouse) {
		getTab().ifPresent(guiTab -> guiTab.mouseReleased(mouse.x(), mouse.y(), mouse.button()));
		int offset = 0;
		if (!upgrades) {
			offset = 80;
		}
		for (GuiTab tab : getTabs()) {
			if (isHovering(-26, 84 - offset, 30, 23, mouse.x(), mouse.y())) {
				if (selectedTab == tab) {
					closeSelectedTab();
				} else {
					setSelectedTab(tab);
				}
				break;
			}
			offset -= 24;
		}

		return super.mouseReleased(mouse);
	}

	@Override
	public boolean keyPressed(KeyEvent key) {
		if (getTab().map(guiTab -> guiTab.keyPress(key)).orElse(false)) {
			return true;
		}
		if (selectedTab != null && key.key() == InputConstants.KEY_ESCAPE) {
			closeSelectedTab();
			return true;
		}
		return super.keyPressed(key);
	}

	@Override
	public void onClose() {
		closeSelectedTab();
		super.onClose();
	}

	public MachineBaseBlockEntity getMachine() {
		return (MachineBaseBlockEntity) be;
	}

	/**
	 * @param rectX      {@code int} Top left corner of region
	 * @param rectY      {@code int} Top left corner of region
	 * @param rectWidth  {@code int} Width of region
	 * @param rectHeight {@code int} Height of region
	 * @param pointX     {@code int} Mouse pointer
	 * @param pointY     {@code int} Mouse pointer
	 * @return {@code boolean} Returns true if mouse pointer is in region specified
	 */
	@Override
	public boolean isPointInRect(int rectX, int rectY, int rectWidth, int rectHeight, double pointX, double pointY) {
		return super.isHovering(rectX, rectY, rectWidth, rectHeight, pointX, pointY);
	}

	public enum Layer {
		BACKGROUND, FOREGROUND
	}

	public interface FluidCellProvider {
		ItemStack provide(Fluid fluid);
	}

	public boolean isConfigEnabled() {
		return be instanceof MachineBaseBlockEntity && builtScreenHandler != null;
	}

	@Override
	public int getGuiLeft() {
		return leftPos;
	}

	@Override
	public int getGuiTop() {
		return topPos;
	}

	public Minecraft getMinecraft() {
		// Just to stop complaints from IDEA
		if (minecraft == null) {
			throw new NullPointerException("Minecraft client is null.");
		}
		return this.minecraft;
	}

	@Override
	public Font getFont() {
		return this.font;
	}

	public Optional<GuiTab> getTab() {
		if (!isConfigEnabled()) {
			return Optional.empty();
		}
		return Optional.ofNullable(selectedTab);
	}

	public boolean isTabOpen() {
		return selectedTab != null;
	}

	@Override
	public boolean hideGuiElements() {
		return selectedTab != null && selectedTab.hideGuiElements();
	}

	private void setSelectedTab(GuiTab tab) {
		Objects.requireNonNull(tab);
		selectedTab = tab;
		selectedTab.open();
	}

	public void closeSelectedTab() {
		if (selectedTab != null) {
			selectedTab.close();
		}

		selectedTab = null;
	}

	public GuiTab getSelectedTab() {
		return selectedTab;
	}

	@Override
	protected boolean hasClickedOutside(double mouseX, double mouseY) {
		// Upgrades are normally outside the bounds, so let's pretend we are within the bounds if there is a slot here.
		return getHoveredSlot() == null && super.hasClickedOutside(mouseX, mouseY);
	}

	public List<GuiTab> getTabs() {
		return tabs;
	}

	public static TextureAtlasSprite getSprite(SpriteId spriteIdentifier) {
		return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(spriteIdentifier.atlasLocation()).getSprite(spriteIdentifier.texture());
	}
}
