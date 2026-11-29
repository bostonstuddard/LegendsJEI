package com.legendsrpg.jei.mixin.jei;

import com.legendsrpg.jei.client.PinnedRecipeScreenButton;
import com.legendsrpg.jei.config.LegendsConfig;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "mezz.jei.fabric.startup.EventRegistration", remap = false)
public abstract class JeiCustomButtonClickMixin {
	@Inject(method = "allowMouseClick", at = @At("HEAD"), cancellable = true, remap = false)
	private void legendsrpg$handleCustomButtonsBeforeJei(Screen screen, MouseButtonEvent event, CallbackInfoReturnable<Boolean> callback) {
		boolean supportedScreen = screen.getClass().getName().equals("mezz.jei.gui.recipes.RecipesGui");
		if (!supportedScreen || !LegendsConfig.get().enabled() || event.button() != 0) return;
		int y = PinnedRecipeScreenButton.buttonY(screen.height);
		if (PinnedRecipeScreenButton.inside(event.x(), event.y(), PinnedRecipeScreenButton.treeX(), y)) {
			PinnedRecipeScreenButton.openTreeWithSound();
			callback.setReturnValue(false);
			return;
		}
		if (PinnedRecipeScreenButton.inside(event.x(), event.y(), PinnedRecipeScreenButton.clearX(), y)) {
			PinnedRecipeScreenButton.clearPinnedWithSound();
			callback.setReturnValue(false);
		}
	}
}
