package com.legendsrpg.jei.data;

import java.util.List;

public record DropRecipeData(
	String id,
	String mobId,
	String mobName,
	String location,
	String coords,
	String description,
	ItemDefinition icon,
	double chance,
	int amount,
	int maxAmount,
	List<String> notes,
	IngredientDefinition output
) {
	public DropRecipeData {
		maxAmount = Math.max(amount, maxAmount);
		notes = notes == null ? List.of() : List.copyOf(notes);
	}

	public String amountText() {
		return maxAmount == amount ? Integer.toString(amount) : amount + "–" + maxAmount;
	}
}
