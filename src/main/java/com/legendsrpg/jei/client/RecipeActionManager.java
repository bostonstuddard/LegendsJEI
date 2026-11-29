package com.legendsrpg.jei.client;

import com.legendsrpg.jei.config.LegendsConfig;
import com.legendsrpg.jei.data.RecipeSnapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public final class RecipeActionManager {
	private RecipeActionManager() {}

	public static boolean isFavorite(String key) {
		return LegendsConfig.get().isFavorite(key);
	}

	public static boolean isPinned(String key) {
		RecipeSnapshot pinned = LegendsConfig.get().pinnedRecipe();
		return pinned != null && pinned.key().equals(key);
	}

	public static void toggleFavorite(RecipeSnapshot snapshot) {
		if (!LegendsConfig.get().enabled() || snapshot == null || snapshot.key().isBlank()) return;
		LegendsConfig.get().toggleFavorite(snapshot.key());
	}

	public static void togglePinned(RecipeSnapshot snapshot) {
		if (!LegendsConfig.get().enabled() || snapshot == null || snapshot.key().isBlank()) return;
		LegendsConfig config = LegendsConfig.get();
		if (isPinned(snapshot.key())) {
			config.setPinnedRecipe(null);
		} else {
			config.setPinnedRecipe(snapshot);
		}
	}

	public static void clearPinned() {
		LegendsConfig.get().setPinnedRecipe(null);
	}

	public static boolean canOpenFavoriteTree() {
		Minecraft client = Minecraft.getInstance();
		return LegendsConfig.get().enabled()
			&& client.player != null
			&& client.level != null
			&& LegendsConfig.get().favoriteCount() > 0;
	}

	public static boolean openFavoriteTree(RecipeSnapshot preferredRoot) {
		Minecraft client = Minecraft.getInstance();
		if (!LegendsConfig.get().enabled() || client.player == null || client.level == null) return false;
		if (preferredRoot == null && LegendsConfig.get().favoriteCount() == 0) return false;
		Screen parent = client.gui.screen();
		if (parent instanceof AbstractContainerScreen<?> && client.player != null) {
			client.player.closeContainer();
			parent = null;
		}
		client.gui.setScreen(new FavoriteRecipeTreeScreen(parent, preferredRoot));
		return true;
	}
}
