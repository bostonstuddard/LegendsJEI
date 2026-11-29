package com.legendsrpg.jei.client;

import com.legendsrpg.jei.config.LegendsConfig;
import mezz.jei.gui.recipes.RecipesGui;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

public final class PinnedRecipeScreenButton {
	public static final int SIZE = 20;
	private static final int GAP = 2;
	private static final int BOTTOM_MARGIN = 26;
	public static final String TREE_TOOLTIP = "Open favorite recipe tree";
	public static final String CLEAR_TOOLTIP = "Clear pinned recipe";

	private PinnedRecipeScreenButton() {}

	public static void register() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof RecipesGui) {
				ScreenEvents.afterExtract(screen).register((current, graphics, mouseX, mouseY, delta) ->
					render(graphics, current.height, mouseX, mouseY));
			}
		});
	}

	public static int treeX() {
		return LegendsConfig.get().showJeiButtons() ? 50 : 6;
	}

	public static int clearX() {
		return treeX() + SIZE + GAP;
	}

	public static int buttonY(int screenHeight) {
		return screenHeight - BOTTOM_MARGIN;
	}

	public static Component treeLabel() {
		return Component.literal("◆");
	}

	public static Component clearLabel() {
		return Component.literal("×");
	}

	public static boolean inside(double mouseX, double mouseY, int x, int y) {
		return mouseX >= x && mouseX < x + SIZE && mouseY >= y && mouseY < y + SIZE;
	}

	public static void render(GuiGraphicsExtractor graphics, int screenHeight, int mouseX, int mouseY) {
		if (!LegendsConfig.get().enabled()) return;
		int y = buttonY(screenHeight);
		drawButton(graphics, mouseX, mouseY, treeX(), y, RecipeActionManager.canOpenFavoriteTree(), treeLabel());
		drawButton(graphics, mouseX, mouseY, clearX(), y, LegendsConfig.get().pinnedRecipe() != null, clearLabel());
		Font font = Minecraft.getInstance().font;
		if (inside(mouseX, mouseY, treeX(), y)) {
			drawTooltip(graphics, font, TREE_TOOLTIP, mouseX, mouseY);
		} else if (inside(mouseX, mouseY, clearX(), y)) {
			drawTooltip(graphics, font, CLEAR_TOOLTIP, mouseX, mouseY);
		}
	}

	private static void drawTooltip(GuiGraphicsExtractor graphics, Font font, String text, int mouseX, int mouseY) {
		int width = font.width(text);
		int x = mouseX + 10;
		int y = mouseY - 12;
		graphics.fill(x - 3, y - 3, x + width + 3, y + 12, 0xf0100010);
		graphics.text(font, text, x, y, 0xffffffff, true);
	}

	private static void drawButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int x, int y, boolean active, Component label) {
		boolean hovered = inside(mouseX, mouseY, x, y);
		JeiButtonStyle.draw(graphics, active, hovered, false, x, y, SIZE, SIZE);
		Font font = Minecraft.getInstance().font;
		graphics.centeredText(font, label, x + SIZE / 2, y + 6, active ? 0xffffffff : 0xff777777);
	}

	public static boolean openTreeWithSound() {
		if (!RecipeActionManager.canOpenFavoriteTree()) return false;
		playClickSound();
		return RecipeActionManager.openFavoriteTree(null);
	}

	public static boolean clearPinnedWithSound() {
		if (LegendsConfig.get().pinnedRecipe() == null) return false;
		playClickSound();
		RecipeActionManager.clearPinned();
		return true;
	}

	public static void playClickSound() {
		Minecraft client = Minecraft.getInstance();
		client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
	}
}
