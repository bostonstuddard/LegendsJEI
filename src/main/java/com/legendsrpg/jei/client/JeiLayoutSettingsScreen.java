package com.legendsrpg.jei.client;

import com.legendsrpg.jei.config.JeiClientConfigEditor;
import com.legendsrpg.jei.config.LegendsConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

public final class JeiLayoutSettingsScreen extends Screen {
	private static final int PANEL_WIDTH = 430;
	private static final int PANEL_HEIGHT = 350;
	private final Screen parent;
	private Button viewer;
	private Button rawPages;
	private Button overlayButtons;
	private Button defaultPage;
	private Button centerSearch;
	private Button lookupHistory;
	private Button ingredientBackground;
	private Button bookmarkBackground;
	private Button pageNavigation;
	private Button bookmarksFront;
	private Button recipeGuiHeight;
	private Button ingredientRows;
	private Button ingredientColumns;
	private Button bookmarkRows;
	private Button bookmarkColumns;
	private Button lowMemory;
	private Component status = Component.literal("Changes are written directly to JEI's config.");
	private int statusColor = 0xffaeb8c2;
	private int panelWidth;
	private int panelHeight;
	private int panelLeft;
	private int panelTop;
	private int panelBottom;
	private int columnWidth;
	private int rowGap;

	public JeiLayoutSettingsScreen(Screen parent) {
		super(Component.literal("JEI Layout Settings"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		updateGeometry();
		int rightColumn = panelLeft + 24 + columnWidth;

		viewer = addToggle(panelLeft + 16, rowY(0), columnWidth, this::viewerText, () -> {
			JeiRuntimeController.toggle();
			setStatus(true, LegendsConfig.get().enabled() ? "LegendsRPG viewer enabled." : "LegendsRPG viewer disabled; JEI restored.");
		});
		rawPages = addToggle(rightColumn, rowY(0), columnWidth, this::rawPagesText, JeiRuntimeController::toggleRawRecipes);
		overlayButtons = addToggle(panelLeft + 16, rowY(1), columnWidth, this::overlayButtonsText, () -> {
			LegendsConfig.get().toggleShowJeiButtons();
			setStatus(true, "JEI overlay buttons updated.");
		});
		defaultPage = addToggle(rightColumn, rowY(1), columnWidth, this::defaultPageText, () -> {
			LegendsConfig.get().cycleDefaultRecipePage();
			setStatus(true, "Default LegendsRPG page updated.");
		});

		centerSearch = addToggle(panelLeft + 16, rowY(2), columnWidth, this::centerSearchText, () -> toggle("appearance", "centerSearch", true));
		lookupHistory = addToggle(rightColumn, rowY(2), columnWidth, this::lookupHistoryText, () -> toggle("lookupHistory", "enabled", false));
		ingredientBackground = addToggle(panelLeft + 16, rowY(3), columnWidth, this::ingredientBackgroundText, () -> toggle("ingredientList", "drawBackground", true));
		bookmarkBackground = addToggle(rightColumn, rowY(3), columnWidth, this::bookmarkBackgroundText, () -> toggle("bookmarkList", "drawBackground", false));
		pageNavigation = addToggle(panelLeft + 16, rowY(4), columnWidth, this::pageNavigationText, this::cycleNavigation);
		bookmarksFront = addToggle(rightColumn, rowY(4), columnWidth, this::bookmarksFrontText, () -> toggle("bookmarks", "addBookmarksToFrontEnabled", true));

		recipeGuiHeight = addToggle(panelLeft + 16, rowY(5), panelWidth - 32, this::recipeGuiHeightText,
			() -> cycleInt("appearance", "recipeGuiHeight", 350, 175, 600, 25));
		ingredientRows = addToggle(panelLeft + 16, rowY(6), columnWidth, this::ingredientRowsText,
			() -> cycleInt("ingredientList", "maxRows", 12, 1, 24, 1));
		ingredientColumns = addToggle(rightColumn, rowY(6), columnWidth, this::ingredientColumnsText,
			() -> cycleInt("ingredientList", "maxColumns", 9, 2, 24, 1));
		bookmarkRows = addToggle(panelLeft + 16, rowY(7), columnWidth, this::bookmarkRowsText,
			() -> cycleInt("bookmarkList", "maxRows", 2, 1, 16, 1));
		bookmarkColumns = addToggle(rightColumn, rowY(7), columnWidth, this::bookmarkColumnsText,
			() -> cycleInt("bookmarkList", "maxColumns", 9, 2, 24, 1));
		lowMemory = addToggle(panelLeft + 16, rowY(8), panelWidth - 32, this::lowMemoryText,
			() -> toggle("performance", "lowMemorySlowSearchEnabled", false));

		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
			.bounds(panelLeft + panelWidth / 2 - 55, panelBottom - 23, 110, 20).build());
		refresh();
	}

	private void updateGeometry() {
		panelWidth = Math.min(PANEL_WIDTH, Math.max(220, this.width - 16));
		panelHeight = Math.min(PANEL_HEIGHT, Math.max(202, this.height - 8));
		panelLeft = (this.width - panelWidth) / 2;
		panelTop = Math.max(4, (this.height - panelHeight) / 2);
		panelBottom = panelTop + panelHeight;
		columnWidth = Math.max(80, (panelWidth - 40) / 2);
		int availableForRows = panelHeight - 48 - 18 - 29;
		rowGap = Math.max(18, Math.min(27, availableForRows / 8));
	}

	private int rowY(int row) {
		return panelTop + 48 + row * rowGap;
	}

	private Button addToggle(int x, int y, int width, Supplier<Component> label, Runnable action) {
		return this.addRenderableWidget(Button.builder(label.get(), button -> {
			action.run();
			refresh();
		}).bounds(x, y, width, 18).build());
	}

	private void toggle(String section, String key, boolean fallback) {
		boolean success = JeiClientConfigEditor.toggleBoolean(section, key, fallback);
		setStatus(success, success ? "Saved. Reopen the inventory if JEI does not refresh immediately." : "Could not save the JEI config.");
	}

	private void cycleInt(String section, String key, int fallback, int minimum, int maximum, int step) {
		int current = JeiClientConfigEditor.getInt(section, key, fallback);
		int next = current + step;
		if (next > maximum || next < minimum) next = minimum;
		boolean success = JeiClientConfigEditor.setInt(section, key, next);
		setStatus(success, success ? "Size saved. Reopen the inventory to apply the layout." : "Could not save the JEI config.");
	}

	private void cycleNavigation() {
		String current = JeiClientConfigEditor.get("ingredientList", "buttonNavigationVisibility", "AUTO_HIDE");
		String next = switch (current.toUpperCase()) {
			case "ENABLED" -> "AUTO_HIDE";
			case "AUTO_HIDE" -> "DISABLED";
			default -> "ENABLED";
		};
		boolean success = JeiClientConfigEditor.set("ingredientList", "buttonNavigationVisibility", next);
		setStatus(success, success ? "Page navigation saved." : "Could not save the JEI config.");
	}

	private void setStatus(boolean success, String message) {
		status = Component.literal(message);
		statusColor = success ? 0xff79d279 : 0xffff6b6b;
	}

	private void refresh() {
		if (centerSearch == null) return;
		viewer.setMessage(viewerText());
		rawPages.setMessage(rawPagesText());
		overlayButtons.setMessage(overlayButtonsText());
		defaultPage.setMessage(defaultPageText());
		centerSearch.setMessage(centerSearchText());
		lookupHistory.setMessage(lookupHistoryText());
		ingredientBackground.setMessage(ingredientBackgroundText());
		bookmarkBackground.setMessage(bookmarkBackgroundText());
		pageNavigation.setMessage(pageNavigationText());
		bookmarksFront.setMessage(bookmarksFrontText());
		recipeGuiHeight.setMessage(recipeGuiHeightText());
		ingredientRows.setMessage(ingredientRowsText());
		ingredientColumns.setMessage(ingredientColumnsText());
		bookmarkRows.setMessage(bookmarkRowsText());
		bookmarkColumns.setMessage(bookmarkColumnsText());
		lowMemory.setMessage(lowMemoryText());
		boolean enabled = LegendsConfig.get().enabled();
		rawPages.active = enabled;
		overlayButtons.active = enabled;
		defaultPage.active = enabled;
	}

	private Component viewerText() { return onOff("Viewer", LegendsConfig.get().enabled()); }
	private Component rawPagesText() { return onOff("Raw Pages", LegendsConfig.get().rawRecipesEnabled()); }
	private Component overlayButtonsText() { return onOff("JEI Overlay Buttons", LegendsConfig.get().showJeiButtons()); }
	private Component defaultPageText() {
		return Component.literal("Default Page: " + LegendsConfig.get().defaultRecipePageDisplayName()).withStyle(ChatFormatting.AQUA);
	}
	private Component centerSearchText() { return onOff("Centered Search", JeiClientConfigEditor.getBoolean("appearance", "centerSearch", true)); }
	private Component lookupHistoryText() { return onOff("Lookup History", JeiClientConfigEditor.getBoolean("lookupHistory", "enabled", false)); }
	private Component ingredientBackgroundText() { return onOff("Item Background", JeiClientConfigEditor.getBoolean("ingredientList", "drawBackground", true)); }
	private Component bookmarkBackgroundText() { return onOff("Favorite Background", JeiClientConfigEditor.getBoolean("bookmarkList", "drawBackground", false)); }
	private Component bookmarksFrontText() { return onOff("Newest Favorites First", JeiClientConfigEditor.getBoolean("bookmarks", "addBookmarksToFrontEnabled", true)); }
	private Component lowMemoryText() { return onOff("Low-Memory Search (slower)", JeiClientConfigEditor.getBoolean("performance", "lowMemorySlowSearchEnabled", false)); }
	private Component recipeGuiHeightText() { return number("Recipe Window Height", JeiClientConfigEditor.getInt("appearance", "recipeGuiHeight", 350), " px"); }
	private Component ingredientRowsText() { return number("Item Rows", JeiClientConfigEditor.getInt("ingredientList", "maxRows", 12), ""); }
	private Component ingredientColumnsText() { return number("Item Columns", JeiClientConfigEditor.getInt("ingredientList", "maxColumns", 9), ""); }
	private Component bookmarkRowsText() { return number("Favorite Rows", JeiClientConfigEditor.getInt("bookmarkList", "maxRows", 2), ""); }
	private Component bookmarkColumnsText() { return number("Favorite Columns", JeiClientConfigEditor.getInt("bookmarkList", "maxColumns", 9), ""); }
	private Component pageNavigationText() {
		return Component.literal("Page Buttons: " + JeiClientConfigEditor.get("ingredientList", "buttonNavigationVisibility", "AUTO_HIDE"))
			.withStyle(ChatFormatting.AQUA);
	}

	private static Component onOff(String label, boolean value) {
		return Component.literal(label + ": " + (value ? "ON" : "OFF"))
			.withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED);
	}

	private static Component number(String label, int value, String suffix) {
		return Component.literal(label + ": " + value + suffix).withStyle(ChatFormatting.AQUA);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		ThemePalette palette = ThemePalette.current();
		int right = panelLeft + panelWidth;
		graphics.fillGradient(0, 0, this.width, this.height, palette.screenTop(), palette.screenBottom());
		graphics.fill(panelLeft, panelTop, right, panelBottom, palette.panel());
		graphics.outline(panelLeft, panelTop, panelWidth, panelHeight, palette.outline());
		graphics.fill(panelLeft, panelTop, right, panelTop + 3, palette.stripe());
		graphics.fill(panelLeft + 12, panelTop + 43, right - 12, panelTop + 44, palette.divider());
		graphics.fill(panelLeft + 12, panelBottom - 28, right - 12, panelBottom - 27, palette.divider());
		graphics.centeredText(this.font, "JEI Layout Settings", this.width / 2, panelTop + 10, palette.secondary());
		graphics.centeredText(this.font, "Viewer behavior, backgrounds, navigation, and sizing.", this.width / 2, panelTop + 26, palette.muted());
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		int statusY = panelBottom - 39;
		if (rowY(8) + 18 < statusY - 2) {
			graphics.centeredText(this.font, status, this.width / 2, statusY, statusColor);
		}
	}

	@Override
	public void onClose() {
		if (this.minecraft != null) this.minecraft.gui.setScreen(parent);
	}
}
