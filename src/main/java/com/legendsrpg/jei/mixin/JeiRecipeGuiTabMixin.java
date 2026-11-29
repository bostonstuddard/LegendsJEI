package com.legendsrpg.jei.mixin;

import com.legendsrpg.jei.client.ThemePalette;
import com.legendsrpg.jei.config.LegendsConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import mezz.jei.common.util.ImmutableRect2i;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "mezz.jei.gui.recipes.RecipeGuiTab", remap = false)
public abstract class JeiRecipeGuiTabMixin {
	@Shadow @Final protected ImmutableRect2i area;

	@Inject(method = "draw", at = @At("HEAD"), cancellable = true, remap = false)
	private void legendsrpg$drawThemedTab(boolean selected, GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo callback) {
		if (!LegendsConfig.get().enabled()) return;
		ThemePalette palette = ThemePalette.current();
		int fill = selected ? palette.header() : palette.slot();
		int outline = selected ? palette.stripe() : palette.slotOutline();
		int x = area.getX();
		int y = area.getY();
		int width = 24;
		int height = 24;

		graphics.fill(x + 1, y + 1, x + width - 1, y + height, fill);
		graphics.fill(x + 2, y, x + width - 2, y + 1, outline);
		graphics.fill(x, y + 2, x + 1, y + height, outline);
		graphics.fill(x + width - 1, y + 2, x + width, y + height, outline);
		if (!selected) {
			graphics.fill(x + 1, y + height - 1, x + width - 1, y + height, outline);
		}
		callback.cancel();
	}
}
