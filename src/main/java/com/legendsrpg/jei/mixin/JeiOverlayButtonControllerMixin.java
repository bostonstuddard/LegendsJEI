package com.legendsrpg.jei.mixin;

import com.legendsrpg.jei.config.LegendsConfig;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
	targets = {
		"mezz.jei.gui.overlay.ConfigButtonController",
		"mezz.jei.gui.overlay.bookmarks.BookmarkButtonController",
		"mezz.jei.gui.overlay.bookmarks.history.LookupHistoryButtonController"
	},
	remap = false
)
public abstract class JeiOverlayButtonControllerMixin {
	@Inject(method = "onPress", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void legendsrpg$disableHiddenButtons(IJeiUserInput input, CallbackInfoReturnable<Boolean> callback) {
		if (LegendsConfig.get().enabled() && !LegendsConfig.get().showJeiButtons()) callback.setReturnValue(false);
	}

	@Inject(method = "getTooltips", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void legendsrpg$disableHiddenButtonTooltips(ITooltipBuilder builder, CallbackInfo callback) {
		if (LegendsConfig.get().enabled() && !LegendsConfig.get().showJeiButtons()) callback.cancel();
	}
}
