package com.legendsrpg.jei.mixin;

import com.legendsrpg.jei.config.LegendsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "mezz.jei.library.startup.JeiStarter", remap = false)
public abstract class JeiStarterMixin {
	@Inject(method = "writeChatMessage", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private static void legendsrpg$hideServerRecipeWarning(Minecraft minecraft, Component message, CallbackInfo callback) {
		// LegendsRPG intentionally provides its own client-side recipe data.
		// Keep JEI's client recipe fallback, but hide its misleading join warning.
		if (LegendsConfig.get().enabled()) callback.cancel();
	}
}
