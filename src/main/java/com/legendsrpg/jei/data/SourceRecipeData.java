package com.legendsrpg.jei.data;

import java.util.List;

public record SourceRecipeData(
	String id,
	String type,
	String source,
	String detail,
	String chanceText,
	int amount,
	String icon,
	List<String> notes,
	List<IngredientDefinition> inputs,
	List<IngredientDefinition> requirements,
	IngredientDefinition output
) {
	public SourceRecipeData {
		inputs = inputs == null ? List.of() : List.copyOf(inputs);
		requirements = requirements == null ? List.of() : List.copyOf(requirements);
		notes = notes == null ? List.of() : List.copyOf(notes);
		amount = Math.max(1, amount);
	}
}
