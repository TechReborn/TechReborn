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

package reborncore.client;

import java.util.Map;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.material.FluidState;
import reborncore.common.fluid.FluidBehavior;
import reborncore.common.fluid.FluidSettings;
import reborncore.common.fluid.RebornFluid;
import reborncore.common.fluid.RebornFluidManager;

public class RebornFluidRenderManager {
	private record Immersion(float visibility, float overlayOpacity) {
	}

	private static final Map<FluidBehavior, Immersion> IMMERSION = Map.of(
		FluidBehavior.GAS, new Immersion(40, 0.05F),
		FluidBehavior.WATER_LIKE, new Immersion(16, 0.1F),
		FluidBehavior.LIGHT_LIQUID, new Immersion(5, 0.2F),
		FluidBehavior.VISCOUS_LIQUID, new Immersion(1.5F, 0.45F),
		FluidBehavior.SLURRY, new Immersion(1, 0.55F)
	);

	public static void setupClient() {
		RebornFluidManager.getFluidStream().forEach(RebornFluidRenderManager::setupFluidRenderer);
		LevelExtractionEvents.END_EXTRACTION.register(RebornFluidRenderManager::applyImmersion);
	}

	private static void applyImmersion(LevelExtractionContext context) {
		var state = context.levelState();
		CameraRenderState camera = state.cameraRenderState;
		FluidState fluidState = context.level().getFluidState(camera.blockPos);
		if (!(fluidState.getType() instanceof RebornFluid fluid)) {
			return;
		}
		var cameraEntity = context.camera().entity();
		if (cameraEntity == null || cameraEntity.isSpectator()) {
			return;
		}

		FluidSettings settings = fluid.getFluidSettings();
		Immersion immersion = IMMERSION.get(settings.getBehavior());
		double surface = camera.blockPos.getY() + fluidState.getHeightForCamera(context.level(), camera.blockPos);
		if (immersion == null || camera.pos.y >= surface) {
			return;
		}

		int color = settings.getFogColor();
		FogData fog = camera.fogData;
		if (immersion.visibility() < fog.environmentalEnd) {
			fog.environmentalStart = 0;
			fog.environmentalEnd = immersion.visibility();
			fog.skyEnd = Math.min(fog.skyEnd, fog.environmentalEnd);
			fog.cloudEnd = Math.min(fog.cloudEnd, fog.environmentalEnd);
			fog.color.set(ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color), 1);
		}
		if (settings.getBehavior().isLiquid()) {
			state.skyRenderState.skybox = DimensionType.Skybox.NONE;
		}
		if (camera.isFirstPerson) {
			state.playerRenderState.waterOverlay = new PlayerRenderState.WaterOverlay(
				ARGB.color(immersion.overlayOpacity(), color), -camera.yRot / 64, camera.xRot / 64);
		}
	}

	private static void setupFluidRenderer(RebornFluid fluid) {
		FluidSettings fluidSettings = fluid.getFluidSettings();
		FluidModel.Unbaked model = new FluidModel.Unbaked(
			new Material(fluidSettings.getStillTexture(), false),
			new Material(fluidSettings.getFlowingTexture(), false),
			null,
			null
		);
		FluidRenderingRegistry.register(fluid, model);
	}
}
