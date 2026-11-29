package com.legendsrpg.jei.client;

import com.legendsrpg.jei.LegendsRpgJeiClient;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class ClientInputState {
	private static KeyMapping settingsKey;
	private static KeyMapping exactPinnedAmountsKey;
	private static KeyMapping favoriteRecipeTreeKey;
	private static KeyMapping clearPinnedRecipeKey;

	private ClientInputState() {}

	public static void register() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(LegendsRpgJeiClient.MOD_ID, "settings"));
		settingsKey = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.legendsrpg_jei.settings", GLFW.GLFW_KEY_K, category)
		);
		exactPinnedAmountsKey = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.legendsrpg_jei.toggle_exact_pinned", GLFW.GLFW_KEY_LEFT_ALT, category)
		);
		favoriteRecipeTreeKey = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.legendsrpg_jei.favorite_recipe_tree", GLFW.GLFW_KEY_J, category)
		);
		clearPinnedRecipeKey = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.legendsrpg_jei.clear_pinned_recipe", GLFW.GLFW_KEY_DELETE, category)
		);
	}

	public static void handleEndTick(net.minecraft.client.Minecraft client) {
		while (settingsKey != null && settingsKey.consumeClick()) {
			client.gui.setScreen(new LegendsSettingsScreen(client.gui.screen()));
		}
		while (favoriteRecipeTreeKey != null && favoriteRecipeTreeKey.consumeClick()) {
			RecipeActionManager.openFavoriteTree(null);
		}
		while (clearPinnedRecipeKey != null && clearPinnedRecipeKey.consumeClick()) {
			RecipeActionManager.clearPinned();
		}
	}

	public static boolean isShiftDown() {
		return net.minecraft.client.Minecraft.getInstance().hasShiftDown();
	}

	public static boolean isPinnedAmountInvertHeld() {
		return exactPinnedAmountsKey != null && exactPinnedAmountsKey.isDown();
	}

	public static String exactPinnedAmountsKeyName() {
		return exactPinnedAmountsKey != null ? exactPinnedAmountsKey.getTranslatedKeyMessage().getString() : "Unbound";
	}
}
