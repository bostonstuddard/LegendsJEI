package com.legendsrpg.jei.client;

import com.legendsrpg.jei.config.BundledConfigDefaults;
import com.legendsrpg.jei.config.LegendsConfig;
import com.legendsrpg.jei.update.UpdateManager;
import com.legendsrpg.jei.update.UpdaterConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public final class LegendsSettingsScreen extends Screen {
	private static final int PANEL_WIDTH = 430;
	private static final int PANEL_HEIGHT = 270;
	private final Screen parent;
	private Button sideButton;
	private Button abbreviateButton;
	private Button themeButton;
	private Button layoutButton;
	private Button recipeTreeButton;
	private Button clearPinnedButton;
	private Button resetFavoritesButton;
	private Button restoreDefaultsButton;
	private Button updateChannelButton;
	private Button pinServerButton;
	private ScaleSlider scaleSlider;
	private Component statusMessage = Component.empty();
	private int statusColor = 0xff8fa3b5;
	private int panelWidth;
	private int panelHeight;
	private int panelLeft;
	private int panelTop;
	private int panelBottom;
	private int columnWidth;
	private int rowGap;

	public LegendsSettingsScreen(Screen parent) {
		super(Component.literal("LegendsRPG + JEI Settings"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		super.init();
		updateGeometry();
		int rightColumn = panelLeft + 24 + columnWidth;

		sideButton = addButton(0, false, sideText(), button -> {
			LegendsConfig.get().togglePinnedHudSide();
			refreshButtons();
		});

		abbreviateButton = addButton(0, true, abbreviateText(), button -> {
			LegendsConfig.get().toggleAbbreviatePinnedAmounts();
			refreshButtons();
		});

		themeButton = addButton(1, false, themeText(), button -> {
			LegendsConfig.get().cycleTheme();
			refreshButtons();
			statusMessage = Component.literal("Theme applied to JEI and the recipe viewer.");
			statusColor = 0xffffcf63;
		});

		layoutButton = this.addRenderableWidget(Button.builder(
			Component.literal("JEI Layout...").withStyle(ChatFormatting.AQUA),
			button -> this.minecraft.gui.setScreen(new JeiLayoutSettingsScreen(this))
		).bounds(rightColumn, rowY(1), columnWidth, 18).build());

		scaleSlider = this.addRenderableWidget(new ScaleSlider(panelLeft + 16, rowY(2), panelWidth - 32, 18));

		recipeTreeButton = addButton(3, false, Component.literal("Recipe Tree").withStyle(ChatFormatting.AQUA),
			button -> RecipeActionManager.openFavoriteTree(null));

		clearPinnedButton = addButton(3, true, pinnedText(), button -> {
			RecipeActionManager.clearPinned();
			refreshButtons();
			statusMessage = Component.literal("Pinned recipe cleared.");
			statusColor = 0xff79d279;
		});

		resetFavoritesButton = addButton(4, false, favoritesText(), button -> confirmResetFavorites());
		restoreDefaultsButton = addButton(4, true,
			Component.literal("Restore Defaults...").withStyle(ChatFormatting.YELLOW),
			button -> confirmRestoreDefaults());

		updateChannelButton = addButton(5, false, updateChannelText(), button -> {
			UpdaterConfig.get().toggleChannel();
			UpdateManager.checkForUpdates();
			refreshButtons();
			statusMessage = Component.literal("Updater channel changed to " + UpdaterConfig.get().channelDisplayName() + ".");
			statusColor = 0xff79d279;
		});

		pinServerButton = addButton(5, true, pinServerText(), button -> {
			LegendsConfig.get().togglePinLegendsServer();
			refreshButtons();
			statusMessage = Component.literal(LegendsConfig.get().pinLegendsServer()
				? "LegendsRPG will be pinned on the multiplayer list."
				: "Server-list pin disabled.");
			statusColor = 0xff79d279;
		});

		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
			.bounds(panelLeft + panelWidth / 2 - 55, panelBottom - 23, 110, 20).build());

		refreshButtons();
	}

	private Button addButton(int row, boolean right, Component message, Button.OnPress press) {
		int x = right ? panelLeft + 24 + columnWidth : panelLeft + 16;
		return this.addRenderableWidget(Button.builder(message, press)
			.bounds(x, rowY(row), columnWidth, 18).build());
	}

	private void updateGeometry() {
		panelWidth = Math.min(PANEL_WIDTH, Math.max(220, this.width - 16));
		panelHeight = Math.min(PANEL_HEIGHT, Math.max(220, this.height - 8));
		panelLeft = (this.width - panelWidth) / 2;
		panelTop = Math.max(4, (this.height - panelHeight) / 2);
		panelBottom = panelTop + panelHeight;
		columnWidth = Math.max(80, (panelWidth - 40) / 2);
		int availableForRows = panelHeight - 48 - 18 - 29;
		rowGap = Math.max(18, Math.min(26, availableForRows / 5));
	}

	private int rowY(int row) {
		return panelTop + 48 + row * rowGap;
	}

	@Override
	public void tick() {
		super.tick();
		refreshActionStates();
	}

	private void refreshButtons() {
		sideButton.setMessage(sideText());
		abbreviateButton.setMessage(abbreviateText());
		themeButton.setMessage(themeText());
		if (updateChannelButton != null) updateChannelButton.setMessage(updateChannelText());
		if (pinServerButton != null) pinServerButton.setMessage(pinServerText());
		refreshActionStates();
		if (scaleSlider != null) scaleSlider.syncFromConfig();
	}

	private void refreshActionStates() {
		boolean enabled = LegendsConfig.get().enabled();
		boolean inWorld = this.minecraft != null && this.minecraft.player != null && this.minecraft.level != null;
		if (sideButton != null) sideButton.active = enabled;
		if (abbreviateButton != null) abbreviateButton.active = enabled;
		if (themeButton != null) themeButton.active = enabled;
		if (layoutButton != null) layoutButton.active = true;
		if (scaleSlider != null) scaleSlider.active = enabled;
		if (recipeTreeButton != null) recipeTreeButton.active = enabled && inWorld && LegendsConfig.get().favoriteCount() > 0;
		if (clearPinnedButton != null) {
			clearPinnedButton.setMessage(pinnedText());
			clearPinnedButton.active = enabled && LegendsConfig.get().pinnedRecipe() != null;
		}
		if (resetFavoritesButton != null) {
			resetFavoritesButton.setMessage(favoritesText());
			resetFavoritesButton.active = enabled && LegendsConfig.get().favoriteCount() > 0;
		}
		if (restoreDefaultsButton != null) restoreDefaultsButton.active = enabled;
		if (pinServerButton != null) pinServerButton.active = enabled;
	}

	private void confirmRestoreDefaults() {
		if (this.minecraft == null) return;
		this.minecraft.gui.setScreen(new LegendsConfirmScreen(
			this,
			Component.literal("Restore LegendsRPG + JEI Defaults?"),
			Component.literal("This replaces your viewer and JEI layout settings."),
			this::restoreDefaults
		));
	}

	private void confirmResetFavorites() {
		if (this.minecraft == null) return;
		this.minecraft.gui.setScreen(new LegendsConfirmScreen(
			this,
			Component.literal("Reset All Favorite Recipes?"),
			Component.literal("This removes all " + LegendsConfig.get().favoriteCount() + " saved favorites."),
			() -> {
				LegendsConfig.get().clearFavorites();
				statusMessage = Component.literal("All recipe favorites cleared.");
				statusColor = 0xff79d279;
				refreshActionStates();
			}
		));
	}

	private void restoreDefaults() {
		BundledConfigDefaults.RestoreResult result = BundledConfigDefaults.restoreAll();
		LegendsConfig.reload();
		JeiRuntimeController.apply();
		if (result.successful()) {
			statusMessage = Component.literal("Defaults restored — reopen the inventory to refresh JEI.");
			statusColor = 0xff79d279;
		} else {
			statusMessage = Component.literal("Restore failed; check the game log.");
			statusColor = 0xffff6b6b;
		}
		refreshButtons();
	}

	private Component sideText() {
		return LegendsConfig.get().pinnedHudOnLeft()
			? Component.literal("Pinned HUD: LEFT").withStyle(ChatFormatting.AQUA)
			: Component.literal("Pinned HUD: RIGHT").withStyle(ChatFormatting.AQUA);
	}

	private Component abbreviateText() {
		return LegendsConfig.get().abbreviatePinnedAmounts()
			? Component.literal("Pinned Amounts: K/M").withStyle(ChatFormatting.LIGHT_PURPLE)
			: Component.literal("Pinned Amounts: Exact").withStyle(ChatFormatting.LIGHT_PURPLE);
	}

	private Component themeText() {
		return Component.literal("Theme: " + LegendsConfig.get().themeDisplayName()).withStyle(ChatFormatting.GOLD);
	}

	private Component updateChannelText() {
		return Component.literal("Updates: " + UpdaterConfig.get().channelDisplayName()).withStyle(
			UpdaterConfig.CHANNEL_DEV.equals(UpdaterConfig.get().channel()) ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GREEN
		);
	}

	private Component pinServerText() {
		return LegendsConfig.get().pinLegendsServer()
			? Component.literal("Pin Server: ON").withStyle(ChatFormatting.GREEN)
			: Component.literal("Pin Server: OFF").withStyle(ChatFormatting.RED);
	}

	private Component pinnedText() {
		return LegendsConfig.get().pinnedRecipe() == null
			? Component.literal("Pinned Recipe: None").withStyle(ChatFormatting.GRAY)
			: Component.literal("Clear Pinned Recipe").withStyle(ChatFormatting.AQUA);
	}

	private Component favoritesText() {
		int count = LegendsConfig.get().favoriteCount();
		return count == 0
			? Component.literal("Favorites: None").withStyle(ChatFormatting.GRAY)
			: Component.literal("Reset Favorites (" + count + ")").withStyle(ChatFormatting.RED);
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

		super.extractRenderState(graphics, mouseX, mouseY, delta);

		graphics.centeredText(this.font, Component.literal("LegendsRPG + JEI").withStyle(ChatFormatting.GOLD), this.width / 2, panelTop + 10, palette.secondary());
		graphics.centeredText(this.font, "Core viewer tools — JEI display options are under JEI Layout.", this.width / 2, panelTop + 26, palette.muted());

		int statusY = panelBottom - 39;
		if (rowY(5) + 18 < statusY - 2) {
			Component status = statusMessage.getString().isBlank()
				? Component.literal("Favorites saved: " + LegendsConfig.get().favoriteCount())
				: statusMessage;
			graphics.centeredText(this.font, status, this.width / 2, statusY, statusMessage.getString().isBlank() ? palette.muted() : statusColor);
		}
	}

	@Override
	public void onClose() {
		if (this.minecraft != null) this.minecraft.gui.setScreen(parent);
	}

	private final class ScaleSlider extends AbstractSliderButton {
		private ScaleSlider(int x, int y, int width, int height) {
			super(x, y, width, height, Component.empty(), sliderValueFor(LegendsConfig.get().pinnedHudScale()));
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			this.setMessage(Component.literal(String.format(Locale.US, "HUD Scale: %.1fx", configValueFor(this.value))));
		}

		@Override
		protected void applyValue() {
			LegendsConfig.get().setPinnedHudScale(configValueFor(this.value));
			updateMessage();
		}

		private static double configValueFor(double slider) {
			return 0.1D + (slider * 1.9D);
		}

		private static double sliderValueFor(double config) {
			return (Math.max(0.1D, Math.min(2.0D, config)) - 0.1D) / 1.9D;
		}

		private void syncFromConfig() {
			this.value = sliderValueFor(LegendsConfig.get().pinnedHudScale());
			updateMessage();
		}
	}
}
