package com.legendsrpg.jei.mixin;

import com.legendsrpg.jei.LegendsRpgJeiClient;
import com.legendsrpg.jei.data.ItemStackFactory;
import com.legendsrpg.jei.config.LegendsConfig;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "mezz.jei.library.plugins.vanilla.ingredients.ItemStackHelper", remap = false)
public abstract class JeiItemStackHelperMixin {
	@Inject(method = "getDisplayModId(Lnet/minecraft/world/item/ItemStack;)Ljava/lang/String;", at = @At("HEAD"), cancellable = true, remap = false)
	private void legendsrpg$useLegendsModName(ItemStack ingredient, CallbackInfoReturnable<String> callback) {
		if (!LegendsConfig.get().enabled()) return;
		if (ItemStackFactory.isLegendsItem(ingredient)) {
			callback.setReturnValue(LegendsRpgJeiClient.MOD_ID);
		}
	}

	@Inject(
		method = "getUid(Lnet/minecraft/world/item/ItemStack;Lmezz/jei/api/ingredients/subtypes/UidContext;)Ljava/lang/Object;",
		at = @At("HEAD"),
		cancellable = true,
		remap = false
	)
	private void legendsrpg$uidForStack(ItemStack ingredient, UidContext context, CallbackInfoReturnable<Object> callback) {
		if (!LegendsConfig.get().enabled()) return;
		String id = ItemStackFactory.customItemId(ingredient);
		if (id != null && !id.isBlank()) {
			callback.setReturnValue("legendsrpg:" + id);
		}
	}

	@Inject(
		method = "getUid(Lmezz/jei/api/ingredients/ITypedIngredient;Lmezz/jei/api/ingredients/subtypes/UidContext;)Ljava/lang/Object;",
		at = @At("HEAD"),
		cancellable = true,
		remap = false
	)
	private void legendsrpg$uidForTypedStack(
		ITypedIngredient<ItemStack> ingredient,
		UidContext context,
		CallbackInfoReturnable<Object> callback
	) {
		if (!LegendsConfig.get().enabled()) return;
		String id = ItemStackFactory.customItemId(ingredient.getIngredient());
		if (id != null && !id.isBlank()) {
			callback.setReturnValue("legendsrpg:" + id);
		}
	}
}
