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

package reborncore.client.gui.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import reborncore.client.gui.GuiBase;
import reborncore.client.gui.GuiSprites;

public class GuiButtonHologram extends Button {
	private final GuiBase<?> gui;

	public GuiButtonHologram(GuiBase<?> gui, int x, int y) {
		super(gui.getGuiLeft() + x, gui.getGuiTop() + y, 20, 12,
			Component.translatable("reborncore.gui.tooltip.hologram"),
			button -> {
				var machine = gui.getMachine();
				machine.renderMultiblock = !machine.renderMultiblock;
			}, DEFAULT_NARRATION);
		this.gui = gui;
		setTooltip(Tooltip.create(getMessage()));
	}

	@Override
	public boolean isVisible() {
		return super.isVisible() && !gui.isTabOpen();
	}

	@Override
	public void extractContents(GuiGraphicsExtractor graphics) {
		var sprite = gui.getMachine().renderMultiblock ? GuiSprites.BUTTON_HOLOGRAM_ENABLED : GuiSprites.BUTTON_HOLOGRAM_DISABLED;
		GuiSprites.drawSpriteStretched(graphics, sprite, getX(), getY(), getWidth(), getHeight());
	}
}
