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

package reborncore.common.fluid;

import net.minecraft.resources.Identifier;

public class FluidSettings {

	private final FluidBehavior behavior;
	private final int fogColor;
	private Identifier flowingTexture = Identifier.parse("reborncore:nope");
	private Identifier stillTexture = Identifier.parse("reborncore:nope");

	public FluidSettings setFlowingTexture(Identifier flowingTexture) {
		this.flowingTexture = flowingTexture;
		return this;
	}

	public FluidSettings setStillTexture(Identifier stillTexture) {
		this.stillTexture = stillTexture;
		return this;
	}

	public Identifier getFlowingTexture() {
		return flowingTexture;
	}

	public Identifier getStillTexture() {
		return stillTexture;
	}

	private FluidSettings(FluidBehavior behavior, int fogColor) {
		this.behavior = behavior;
		this.fogColor = fogColor;
	}

	public FluidBehavior getBehavior() {
		return behavior;
	}

	public int getFogColor() {
		return fogColor;
	}

	/** Creates a fluid with the given interactions and RGB color for submerged cameras. */
	public static FluidSettings create(FluidBehavior behavior, int fogColor) {
		return new FluidSettings(behavior, fogColor);
	}

	public static FluidSettings create() {
		return create(FluidBehavior.DEFAULT, 0);
	}

}
