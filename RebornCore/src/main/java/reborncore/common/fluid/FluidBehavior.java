/*
 * This file is part of RebornCore, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2026 TeamReborn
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

import net.minecraft.world.level.material.Fluid;

/**
 * Entity interactions for a fluid, independent of how its blocks spread.
 * Lower drag multipliers retain less velocity. Flow scale controls the push from currents.
 */
public enum FluidBehavior {
	DEFAULT,
	GAS,
	WATER_LIKE(0.8F, 0.99, 0.014),
	LIGHT_LIQUID(0.77F, 0.98, 0.012),
	VISCOUS_LIQUID(0.7F, 0.95, 0.007),
	SLURRY(0.55F, 0.9, 0.003);

	private final float drag;
	private final double itemMovementMultiplier;
	final double flowScale;

	FluidBehavior() {
		this(1, 0, 0);
	}

	FluidBehavior(float drag, double itemMovementMultiplier, double flowScale) {
		this.drag = drag;
		this.itemMovementMultiplier = itemMovementMultiplier;
		this.flowScale = flowScale;
	}

	public boolean isLiquid() {
		return this != DEFAULT && this != GAS;
	}

	public boolean isSwimmable() {
		return this == WATER_LIKE;
	}

	Fluid.Properties properties() {
		Fluid.Properties properties = Fluid.Properties.of();
		if (this == GAS) {
			return properties.drag(0.91F).fallDistanceMultiplier(1).allowSprintingIn();
		}
		if (isLiquid()) {
			properties.drag(drag).itemEntityMovementMultiplier(itemMovementMultiplier)
				.canDrownIn().allowMovingDown().supportsBoats();
			if (isSwimmable()) {
				properties.allowSprintingIn();
			}
		}
		return properties;
	}
}
