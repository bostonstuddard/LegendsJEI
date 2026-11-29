package com.legendsrpg.jei.mixin;

import com.legendsrpg.jei.data.ItemStackFactory;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.gui.bookmarks.BookmarkManager;
import mezz.jei.gui.bookmarks.BookmarkFactory;
import mezz.jei.gui.bookmarks.BookmarkList;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BookmarkManager.class, remap = false)
public abstract class JeiBookmarkManagerMixin {
    @Shadow @Final private IIngredientManager ingredientManager;
    @Shadow @Final private BookmarkFactory bookmarkFactory;
    @Shadow @Final private BookmarkList bookmarkList;

    @Inject(method = "add(Lmezz/jei/api/ingredients/ITypedIngredient;)Z", at = @At("HEAD"), cancellable = true)
    private void legendsrpg$addCanonicalItem(ITypedIngredient<?> ingredient, CallbackInfoReturnable<Boolean> callback) {
        ingredient.getItemStack().ifPresent(stack -> {
            ItemStack canonical = ItemStackFactory.canonicalBookmarkStack(stack);
            if (!canonical.isEmpty()) {
                callback.setReturnValue(ingredientManager.createTypedIngredient(VanillaTypes.ITEM_STACK, canonical, false)
                    .map(bookmarkFactory::create).map(bookmarkList::add).orElse(false));
            } else if (ItemStackFactory.isUnbookmarkableGuiElement(stack)) {
                callback.setReturnValue(false);
            }
        });
    }
}
