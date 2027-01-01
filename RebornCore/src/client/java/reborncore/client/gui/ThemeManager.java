/*
 * This file is part of RebornCore, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2024 TeamReborn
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

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.resource.v1.reloader.SimpleReloadListener;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

import java.util.Objects;

public class ThemeManager extends SimpleReloadListener<Theme> {
	private static Theme theme = null;

	@Override
	protected Theme prepare(SharedState state) {
		Resource resource = state.resourceManager().getResource(Identifier.fromNamespaceAndPath("reborncore", "theme.json"))
			.orElseThrow(() -> new IllegalStateException("Failed to find reborn core theme.json"));

		try (var reader = resource.openAsReader()) {
			JsonElement element = JsonParser.parseReader(reader);
			return Theme.CODEC.parse(JsonOps.INSTANCE, element).getOrThrow(JsonParseException::new);
		} catch (Exception e) {
			throw new IllegalStateException("Failed to parse reborn core theme.json", e);
		}
	}

	@Override
	protected void apply(Theme theme, SharedState state) {
		ThemeManager.theme = theme;
	}

	public static Theme getTheme() {
		return Objects.requireNonNull(theme, "Theme not loaded");
	}
}
