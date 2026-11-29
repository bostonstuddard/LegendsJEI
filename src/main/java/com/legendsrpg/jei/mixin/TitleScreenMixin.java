package com.legendsrpg.jei.mixin;

import com.legendsrpg.jei.config.LegendsConfig;
import com.legendsrpg.jei.update.UpdateManager;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TitleScreen.class, priority = 500)
public abstract class TitleScreenMixin extends Screen {
	@Unique private static final int TOTAL_WIDTH = 200;
	@Unique private static final int SPLIT_GAP = 4;
	@Unique private static final int ROW_HEIGHT = 20;
	@Unique private Button legendsrpg$updateButton;
	@Unique private Button legendsrpg$addonButton;
	@Unique private Button legendsrpg$rememberedAddon;
	@Unique private int legendsrpg$addonOriginalX;
	@Unique private int legendsrpg$addonOriginalY;
	@Unique private int legendsrpg$addonOriginalWidth;

	protected TitleScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void legendsrpg$addUpdateButton(CallbackInfo callbackInfo) {
		legendsrpg$addonButton = null;
		legendsrpg$rememberedAddon = null;
		legendsrpg$updateButton = this.addRenderableWidget(Button.builder(
			UpdateManager.getButtonText(),
			button -> legendsrpg$handleUpdateButton()
		).bounds(this.width / 2 - 100, 0, TOTAL_WIDTH, ROW_HEIGHT).build());

		// Mod Menu rearranges the title screen after TitleScreen.init().
		// Wait until render so every configured Mod Menu layout is final.
		legendsrpg$updateButton.visible = false;
		legendsrpg$updateButton.active = false;
	}

	@Inject(method = "extractRenderState", at = @At("HEAD"))
	private void legendsrpg$refreshUpdateButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo callbackInfo) {
		legendsrpg$layoutUpdateButtons();
	}

	@Unique
	private void legendsrpg$layoutUpdateButtons() {
		if (legendsrpg$updateButton == null) return;

		legendsrpg$addonButton = legendsrpg$findAddonButton();

		if (!LegendsConfig.get().enabled()) {
			legendsrpg$updateButton.visible = false;
			legendsrpg$updateButton.active = false;
			legendsrpg$restoreAddonGeometry();
			return;
		}

		int left = (this.width - TOTAL_WIDTH) / 2;
		int updateY = legendsrpg$freeRow(left);
		if (updateY < 0) {
			legendsrpg$updateButton.visible = false;
			legendsrpg$updateButton.active = false;
			legendsrpg$restoreAddonGeometry();
			return;
		}

		legendsrpg$updateButton.visible = true;
		legendsrpg$updateButton.active = UpdateManager.isButtonActive();

		if (legendsrpg$addonButton == null) {
			legendsrpg$updateButton.setMessage(UpdateManager.getButtonText());
			legendsrpg$updateButton.setX(left);
			legendsrpg$updateButton.setY(updateY);
			legendsrpg$updateButton.setWidth(TOTAL_WIDTH);
			return;
		}

		legendsrpg$captureAddonGeometry(legendsrpg$addonButton);
		int buttonWidth = (TOTAL_WIDTH - SPLIT_GAP) / 2;
		legendsrpg$addonButton.setX(left);
		legendsrpg$addonButton.setY(updateY);
		legendsrpg$addonButton.setWidth(buttonWidth);
		legendsrpg$updateButton.setMessage(UpdateManager.getCompactButtonText());
		legendsrpg$updateButton.setX(left + buttonWidth + SPLIT_GAP);
		legendsrpg$updateButton.setY(updateY);
		legendsrpg$updateButton.setWidth(buttonWidth);
	}

	@Unique
	private int legendsrpg$freeRow(int left) {
		// Keep the title logo and footer clear. Prefer the first row below the menu.
		int top = Math.max(4, this.height / 4 + 24);
		int limit = this.height - ROW_HEIGHT - 14;
		int afterMenu = top;
		for (GuiEventListener child : this.children()) {
			if (child instanceof AbstractWidget widget && legendsrpg$occupiesColumn(widget, left)
				&& widget.getY() >= top && widget.getBottom() <= this.height - 14) {
				afterMenu = Math.max(afterMenu, widget.getBottom() + SPLIT_GAP);
			}
		}
		for (int y = Math.min(afterMenu, limit); y >= top; y--) {
			boolean free = true;
			for (GuiEventListener child : this.children()) {
				if (child instanceof AbstractWidget widget && legendsrpg$occupiesColumn(widget, left)
					&& y < widget.getBottom() + SPLIT_GAP && y + ROW_HEIGHT + SPLIT_GAP > widget.getY()) {
					free = false;
					break;
				}
			}
			if (free) return y;
		}
		return -1;
	}

	@Unique
	private boolean legendsrpg$occupiesColumn(AbstractWidget widget, int left) {
		return widget.visible && widget != legendsrpg$updateButton && widget != legendsrpg$addonButton
			&& widget.getX() < left + TOTAL_WIDTH + SPLIT_GAP && widget.getRight() + SPLIT_GAP > left;
	}

	@Unique
	private Button legendsrpg$findAddonButton() {
		if (!FabricLoader.getInstance().isModLoaded("legends-addon")) return null;
		if (legendsrpg$addonButton != null && this.children().contains(legendsrpg$addonButton)) return legendsrpg$addonButton;
		for (GuiEventListener child : this.children()) {
			if (!(child instanceof Button button) || button == legendsrpg$updateButton) continue;
			String text = button.getMessage().getString().toLowerCase();
			if (text.contains("legends addon")) return button;
		}
		return null;
	}

	@Unique
	private void legendsrpg$captureAddonGeometry(Button button) {
		if (button == legendsrpg$rememberedAddon) return;
		legendsrpg$rememberedAddon = button;
		legendsrpg$addonOriginalX = button.getX();
		legendsrpg$addonOriginalY = button.getY();
		legendsrpg$addonOriginalWidth = button.getWidth();
	}

	@Unique
	private void legendsrpg$restoreAddonGeometry() {
		Button button = legendsrpg$findAddonButton();
		if (button == null || button != legendsrpg$rememberedAddon) return;
		button.setX(legendsrpg$addonOriginalX);
		button.setY(legendsrpg$addonOriginalY);
		button.setWidth(legendsrpg$addonOriginalWidth);
	}

	@Unique
	private void legendsrpg$handleUpdateButton() {
		if (this.minecraft == null) return;
		if (!UpdateManager.canDownloadUpdate()) {
			UpdateManager.checkForUpdates();
			return;
		}

		var manifest = UpdateManager.getAvailableManifest();
		if (manifest == null) return;
		Screen returnScreen = (Screen) (Object) this;
		Component title = Component.literal("Update LegendsRPG JEI?");
		Component message = Component.literal("Update " + UpdateManager.getInstalledVersion() + " → " + manifest.version() + "? Minecraft will close after the download is verified.");
		this.minecraft.gui.setScreen(new ConfirmScreen(
			confirmed -> {
				this.minecraft.gui.setScreen(returnScreen);
				if (confirmed) UpdateManager.downloadAndInstall(this.minecraft);
			},
			title,
			message,
			Component.literal("Download & Close"),
			Component.literal("Cancel")
		));
	}
}
