package com.legendsrpg.jei.data;

import java.util.List;

public record ShopRecipeData(
	String id,
	String sourceKey,
	String source,
	String costText,
	String variant,
	List<String> changed,
	String catalyst,
	List<IngredientDefinition> inputs,
	boolean anyOf,
	List<String> unresolved,
	List<String> shopRequirements,
	List<String> tradeRequirements,
	int researchLevel,
	IngredientDefinition output
) {
	public boolean expert() { return "Expert".equals(variant); }

	public String subtitle() {
		if (anyOf) return "Choose one payment item";
		return variant.isEmpty() ? "Purchase recipe" : variant + " price";
	}

	public ShopRecipeData {
		variant = variant == null ? "" : variant;
		changed = changed == null ? List.of() : List.copyOf(changed);
		inputs = inputs == null ? List.of() : List.copyOf(inputs);
		unresolved = unresolved == null ? List.of() : List.copyOf(unresolved);
		shopRequirements = shopRequirements == null ? List.of() : List.copyOf(shopRequirements);
		tradeRequirements = tradeRequirements == null ? List.of() : List.copyOf(tradeRequirements);
		researchLevel = Math.max(0, researchLevel);
	}
}
