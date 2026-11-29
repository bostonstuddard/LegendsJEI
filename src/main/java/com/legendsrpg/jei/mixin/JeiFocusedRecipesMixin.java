package com.legendsrpg.jei.mixin;

import com.legendsrpg.jei.client.FavoriteRecipeIndex;
import com.legendsrpg.jei.config.LegendsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(targets = "mezz.jei.gui.recipes.lookups.FocusedRecipes", remap = false)
public abstract class JeiFocusedRecipesMixin {
	@Shadow private List<Object> recipes;

	@Inject(method = "getRecipes", at = @At("RETURN"), cancellable = true, remap = false)
	@SuppressWarnings("unchecked")
	private void legendsrpg$prioritizeFavoriteRecipes(CallbackInfoReturnable<List<?>> callback) {
		if (!LegendsConfig.get().enabled()) return;
		List<?> recipes = callback.getReturnValue();
		List<?> prioritized = FavoriteRecipeIndex.prioritize(recipes);
		if (prioritized != recipes) {
			// Store the sorted list in JEI's own cache as well as returning it. This
			// prevents later reads from falling back to the original recipe order.
			this.recipes = (List<Object>) prioritized;
			callback.setReturnValue(prioritized);
		}
	}
}
