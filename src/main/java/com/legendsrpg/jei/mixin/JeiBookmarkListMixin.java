package com.legendsrpg.jei.mixin;

import com.legendsrpg.jei.data.ItemStackFactory;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.gui.bookmarks.BookmarkFactory;
import mezz.jei.gui.bookmarks.IBookmark;
import mezz.jei.gui.bookmarks.IngredientBookmark;
import mezz.jei.common.input.UserInput;
import mezz.jei.gui.overlay.bookmarks.BookmarkOverlay;
import mezz.jei.gui.overlay.elements.IElement;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Mixin(targets = "mezz.jei.gui.bookmarks.BookmarkList", remap = false)
public abstract class JeiBookmarkListMixin {
	@Shadow @Final private IIngredientManager ingredientManager;
	@Shadow @Final private BookmarkFactory bookmarkFactory;
	@Shadow public abstract boolean add(IBookmark value);

	@Inject(method = "onElementBookmarked", at = @At("HEAD"), cancellable = true, remap = false)
	private <T> void legendsrpg$bookmarkCanonicalItem(
		IElement<T> element,
		UserInput input,
		BookmarkOverlay bookmarkOverlay,
		CallbackInfoReturnable<Boolean> callback
	) {
		if (bookmarkOverlay.isMouseOver(input.getMouseX(), input.getMouseY())) return;
		handleIngredientBookmark(element.getTypedIngredient(), callback);
	}

	@ModifyVariable(method = "setFromConfigFile", at = @At("HEAD"), argsOnly = true, remap = false)
	private List<IBookmark> legendsrpg$repairSavedBookmarks(List<IBookmark> bookmarks) {
		List<IBookmark> repaired = new ArrayList<>(bookmarks.size());
		for (IBookmark bookmark : bookmarks) {
			if (!(bookmark instanceof IngredientBookmark<?> ingredientBookmark)) {
				repaired.add(bookmark);
				continue;
			}

			Optional<ItemStack> stack = ingredientBookmark.getIngredient().getItemStack();
			if (stack.isEmpty()) {
				repaired.add(bookmark);
				continue;
			}

			ItemStack canonical = ItemStackFactory.canonicalBookmarkStack(stack.get());
			if (!canonical.isEmpty()) {
				createBookmark(canonical).ifPresent(repaired::add);
			} else if (!ItemStackFactory.isUnbookmarkableGuiElement(stack.get())) {
				repaired.add(bookmark);
			}
		}
		return List.copyOf(repaired);
	}

	private <T> void handleIngredientBookmark(
		ITypedIngredient<T> ingredient,
		CallbackInfoReturnable<Boolean> callback
	) {
		Optional<ItemStack> stack = ingredient.getItemStack();
		if (stack.isEmpty()) return;

		ItemStack canonical = ItemStackFactory.canonicalBookmarkStack(stack.get());
		if (!canonical.isEmpty()) {
			callback.setReturnValue(createBookmark(canonical).map(this::add).orElse(false));
		} else if (ItemStackFactory.isUnbookmarkableGuiElement(stack.get())) {
			callback.setReturnValue(false);
		}
	}

	private Optional<IBookmark> createBookmark(ItemStack stack) {
		return ingredientManager
			.createTypedIngredient(VanillaTypes.ITEM_STACK, stack, false)
			.map(bookmarkFactory::create)
			.map(bookmark -> (IBookmark) bookmark);
	}
}
