package com.legendsrpg.jei.mixin;

import com.legendsrpg.jei.client.FavoriteRecipeIndex;
import com.legendsrpg.jei.config.LegendsConfig;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.common.transfer.RecipeTransferService;
import mezz.jei.gui.recipes.lookups.ILookupState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

@Mixin(targets = "mezz.jei.gui.recipes.lookups.IngredientLookupState", remap = false)
public abstract class JeiIngredientLookupStateMixin {
	@Shadow @Final private IRecipeManager recipeManager;
	@Shadow @Final private IFocusGroup focuses;
	@Shadow @Final @Mutable private List<IRecipeCategory<?>> recipeCategories;

	@Inject(method = "<init>", at = @At("TAIL"), remap = false)
	private void legendsrpg$prioritizeUsefulCategories(
		IRecipeManager recipeManager,
		IFocusGroup focuses,
		List<IRecipeCategory<?>> recipeCategories,
		CallbackInfo callback
	) {
		if (!LegendsConfig.get().enabled() || this.recipeCategories.size() < 2) return;
		List<IRecipeCategory<?>> sorted = new ArrayList<>(this.recipeCategories);
		Map<IRecipeCategory<?>, Integer> favoriteRanks = new IdentityHashMap<>();
		Map<IRecipeCategory<?>, Integer> defaultRanks = new IdentityHashMap<>();
		for (IRecipeCategory<?> category : sorted) {
			favoriteRanks.put(category, FavoriteRecipeIndex.categoryRank(this.recipeManager, this.focuses, category));
			defaultRanks.put(category, FavoriteRecipeIndex.defaultCategoryPriority(category));
		}
		sorted.sort((left, right) -> {
			// The configured page preference is authoritative. Favorites only choose
			// between categories at the same preference tier (for example, shop tabs).
			int defaultCompare = Integer.compare(defaultRanks.get(left), defaultRanks.get(right));
			if (defaultCompare != 0) return defaultCompare;
			return Integer.compare(favoriteRanks.get(right), favoriteRanks.get(left));
		});
		this.recipeCategories = List.copyOf(sorted);
	}
	@Inject(method = "create", at = @At("RETURN"), remap = false)
	private static void legendsrpg$selectConfiguredFirstPage(
		IRecipeManager recipeManager,
		IFocusGroup focuses,
		List<IRecipeCategory<?>> recipeCategories,
		RecipeTransferService transferManager,
		CallbackInfoReturnable<ILookupState> callback
	) {
		LegendsConfig config = LegendsConfig.get();
		if (!config.enabled() || LegendsConfig.PAGE_ORIGINAL.equals(config.defaultRecipePage())) return;

		ILookupState state = callback.getReturnValue();
		if (state == null || state.getRecipeCategories().isEmpty()) return;

		IRecipeCategory<?> selected = null;
		int selectedPriority = Integer.MAX_VALUE;
		int selectedFavoriteRank = -1;
		for (IRecipeCategory<?> category : state.getRecipeCategories()) {
			int priority = FavoriteRecipeIndex.defaultCategoryPriority(category);
			int favoriteRank = FavoriteRecipeIndex.categoryRank(recipeManager, focuses, category);
			if (priority < selectedPriority || (priority == selectedPriority && favoriteRank > selectedFavoriteRank)) {
				selected = category;
				selectedPriority = priority;
				selectedFavoriteRank = favoriteRank;
			}
		}
		if (selected != null) state.moveToRecipeCategory(selected);
	}

}
