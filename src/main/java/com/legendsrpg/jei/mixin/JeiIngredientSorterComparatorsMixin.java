package com.legendsrpg.jei.mixin;

import com.legendsrpg.jei.client.LegendsItemSort;
import com.legendsrpg.jei.config.LegendsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Comparator;
import java.util.List;

@Mixin(targets = "mezz.jei.gui.ingredients.IngredientSorterComparators", remap = false)
public abstract class JeiIngredientSorterComparatorsMixin {
	@SuppressWarnings({"rawtypes", "unchecked"})
	@Inject(
		method = "getComparator(Ljava/util/List;)Ljava/util/Comparator;",
		at = @At("RETURN"),
		cancellable = true,
		remap = false
	)
	private void legendsrpg$sortCustomItems(List<?> stages, CallbackInfoReturnable<Comparator> callback) {
		if (!LegendsConfig.get().enabled()) return;
		Comparator original = callback.getReturnValue();
		if (original == null) return;
		Comparator<Object> fallback = (left, right) -> original.compare(left, right);
		callback.setReturnValue((Comparator<Object>) (left, right) -> LegendsItemSort.compareElements(left, right, fallback));
	}
}
