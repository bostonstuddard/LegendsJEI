package com.legendsrpg.jei.mixin;

import com.legendsrpg.jei.config.LegendsConfig;
import mezz.jei.api.gui.buttons.IIconButtonController;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "mezz.jei.gui.elements.IconButton", remap = false)
public abstract class JeiIconButtonMixin {
	@Shadow @Final private IIconButtonController controller;

	@Inject(method = "draw", at = @At("HEAD"), cancellable = true, remap = false)
	private void legendsrpg$hideOverlayButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback) {
		if (legendsrpg$shouldHide()) callback.cancel();
	}

	@Inject(method = "drawTooltips", at = @At("HEAD"), cancellable = true, remap = false)
	private void legendsrpg$hideOverlayButtonTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo callback) {
		if (legendsrpg$shouldHide()) callback.cancel();
	}

	@Inject(method = "isVisible", at = @At("HEAD"), cancellable = true, remap = false)
	private void legendsrpg$hideOverlayButtonInput(CallbackInfoReturnable<Boolean> callback) {
		if (legendsrpg$shouldHide()) callback.setReturnValue(false);
	}

	private boolean legendsrpg$shouldHide() {
		if (!LegendsConfig.get().enabled() || LegendsConfig.get().showJeiButtons()) return false;
		String name = controller.getClass().getName();
		return name.equals("mezz.jei.gui.overlay.ConfigButtonController")
			|| name.equals("mezz.jei.gui.overlay.bookmarks.BookmarkButtonController")
			|| name.equals("mezz.jei.gui.overlay.bookmarks.history.LookupHistoryButtonController");
	}
}
