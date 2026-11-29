package com.legendsrpg.jei.mixin;

import com.legendsrpg.jei.client.ThemePalette;
import com.legendsrpg.jei.config.LegendsConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "mezz.jei.common.gui.elements.ScalableDrawable", remap = false)
public abstract class JeiScalableDrawableMixin {
	@Shadow private Identifier spriteId;

	@Inject(
		method = "draw(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIII)V",
		at = @At("HEAD"),
		cancellable = true,
		remap = false,
		require = 0
	)
	private void legendsrpg$drawThemedBackground(GuiGraphicsExtractor graphics, int x, int y, int width, int height, CallbackInfo callback) {
		if (!LegendsConfig.get().enabled()) return;
		if (!"jei".equals(spriteId.getNamespace())) return;
		String path = spriteId.getPath();
		int slash = path.lastIndexOf('/');
		if (slash >= 0) path = path.substring(slash + 1);
		ThemePalette palette = ThemePalette.current();
		switch (path) {
			case "gui_background_v2", "ingredient_list_background_v2", "bookmark_list_background_v2" -> {
				drawPanel(graphics, x, y, width, height, palette.panel(), palette.outline(), palette.header(), palette.stripe());
				callback.cancel();
			}
			case "single_recipe_background_v2", "recipe_preview_background_v2" -> {
				drawPanel(graphics, x, y, width, height, palette.inner(), palette.innerOutline(), palette.inner(), palette.divider());
				callback.cancel();
			}
			case "search_background_v2" -> {
				graphics.fill(x, y, x + width, y + height, palette.search());
				drawOutline(graphics, x, y, width, height, palette.outline());
				callback.cancel();
			}
			case "ingredient_list_slot_background_v2", "bookmark_list_slot_background_v2", "recipe_catalyst_slot_background_v2" -> {
				graphics.fill(x, y, x + width, y + height, palette.slot());
				drawOutline(graphics, x, y, width, height, palette.slotOutline());
				callback.cancel();
			}
			case "scrollbar_background_v2" -> {
				graphics.fill(x, y, x + width, y + height, palette.scrollbar());
				drawOutline(graphics, x, y, width, height, palette.innerOutline());
				callback.cancel();
			}
			case "scrollbar_marker_v2" -> {
				graphics.fill(x, y, x + width, y + height, palette.scrollbarMarker());
				drawOutline(graphics, x, y, width, height, palette.outline());
				callback.cancel();
			}
			case "tab_selected" -> {
				drawTab(graphics, x, y, width, height, palette.header(), palette.stripe(), true);
				callback.cancel();
			}
			case "tab_unselected" -> {
				drawTab(graphics, x, y, width, height, palette.slot(), palette.slotOutline(), false);
				callback.cancel();
			}
			case "catalyst_tab_v2", "recipe_options_tab_v2" -> {
				drawSideTab(graphics, x, y, width, height, palette.header(), palette.outline(), palette.stripe());
				callback.cancel();
			}
			case "button_pressed_v2" -> {
				graphics.fill(x, y, x + width, y + height, palette.slot());
				drawOutline(graphics, x, y, width, height, palette.slotOutline());
				callback.cancel();
			}
			case "button_pressed_highlight_v2" -> {
				graphics.fill(x, y, x + width, y + height, palette.divider());
				drawOutline(graphics, x, y, width, height, palette.stripe());
				callback.cancel();
			}
			default -> { }
		}
	}

	private static void drawPanel(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int fill, int outline, int header, int stripe) {
		graphics.fill(x, y, x + width, y + height, fill);
		if (height > 8) graphics.fill(x + 2, y + 2, x + width - 2, y + Math.min(height - 2, 24), header);
		graphics.fill(x, y, x + width, y + Math.min(3, height), stripe);
		drawOutline(graphics, x, y, width, height, outline);
	}

	private static void drawTab(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int fill, int outline, boolean selected) {
		graphics.fill(x + 1, y + 1, x + width - 1, y + height, fill);
		graphics.fill(x + 2, y, x + width - 2, y + 1, outline);
		graphics.fill(x, y + 2, x + 1, y + height, outline);
		graphics.fill(x + width - 1, y + 2, x + width, y + height, outline);
		if (!selected) graphics.fill(x + 1, y + height - 1, x + width - 1, y + height, outline);
	}

	private static void drawSideTab(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int fill, int outline, int accent) {
		graphics.fill(x, y, x + width, y + height, fill);
		drawOutline(graphics, x, y, width, height, outline);
		graphics.fill(x, y, x + Math.min(3, width), y + height, accent);
	}

	private static void drawOutline(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
		if (width <= 0 || height <= 0) return;
		graphics.fill(x, y, x + width, y + 1, color);
		graphics.fill(x, y + height - 1, x + width, y + height, color);
		graphics.fill(x, y + 1, x + 1, y + height - 1, color);
		graphics.fill(x + width - 1, y + 1, x + width, y + height - 1, color);
	}
}
